package com.semyqofu.exschool.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.semyqofu.exschool.data.DiaryRepository
import com.semyqofu.exschool.data.auth.ThemeMode
import com.semyqofu.exschool.domain.AppError
import com.semyqofu.exschool.domain.DateUtils
import com.semyqofu.exschool.domain.DiarySnapshot
import com.semyqofu.exschool.domain.Homework
import com.semyqofu.exschool.domain.Lesson
import com.semyqofu.exschool.domain.Mark
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class HomeworkMode { DUE, ASSIGNED }
enum class MarksMode { BY_SUBJECT, BY_DATE, FINALS }

data class DiaryUiState(
    val isAuthenticated: Boolean = false,
    val isBootLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSigningIn: Boolean = false,
    val sessionExpired: Boolean = false,
    val errorMessage: String? = null,
    val snapshot: DiarySnapshot = DiarySnapshot(),
    val scheduleDate: String = DateUtils.today(),
    val homeworkDate: String = DateUtils.defaultHomeworkDate(),
    val homeworkMode: HomeworkMode = HomeworkMode.DUE,
    val hideDoneHomeworks: Boolean = false,
    val marksMode: MarksMode = MarksMode.BY_SUBJECT,
    val useMarkWeights: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val showNavLabels: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val extraLessonsLoading: Boolean = false,
    val attendanceLoading: Boolean = false,
    val attendanceLoaded: Boolean = false,
    val attendanceError: String? = null,
    val loadedLessonDates: Set<String> = emptySet(),
    val dynamicLessons: List<Lesson> = emptyList(),
) {
    val allLessons: List<Lesson>
        get() = (snapshot.lessons + dynamicLessons).distinctBy { it.id }

    fun lessonsFor(date: String): List<Lesson> =
        allLessons.filter { it.date == date }.sortedBy { it.beginTime }

    fun homeworksFor(date: String, mode: HomeworkMode = homeworkMode, hideDone: Boolean = hideDoneHomeworks): List<Homework> =
        snapshot.homeworks
            .filter { hw ->
                if (hideDone && hw.isDone) return@filter false
                when (mode) {
                    HomeworkMode.DUE -> hw.dueDate == date
                    HomeworkMode.ASSIGNED -> hw.assignedDate == date
                }
            }
            .sortedBy { it.subject }

    val allMarks: List<Mark> get() = snapshot.marks
}

class DiaryViewModel(
    private val repository: DiaryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<DiaryUiState> = _state.asStateFlow()

    private val requestedRanges = mutableSetOf<String>()

    init {
        if (_state.value.isAuthenticated) {
            refresh(silent = _state.value.snapshot.profile != null)
        }
    }

    private fun initialState(): DiaryUiState {
        val store = repository.store
        val hasSession = repository.hasSession()
        val cached = if (hasSession) repository.loadCached() else null
        return DiaryUiState(
            isAuthenticated = hasSession,
            isBootLoading = hasSession && cached == null,
            snapshot = cached ?: DiarySnapshot(),
            hideDoneHomeworks = store.hideDoneHomeworks,
            themeMode = store.themeMode,
            dynamicColor = store.dynamicColor,
            showNavLabels = store.showNavLabels,
            hapticsEnabled = store.hapticsEnabled,
            loadedLessonDates = cached?.lessons?.mapTo(mutableSetOf()) { it.date }.orEmpty(),
        )
    }

    fun onAppResumed() {
        val current = _state.value
        if (!current.isAuthenticated || current.isRefreshing) return
        val ageMs = System.currentTimeMillis() - current.snapshot.updatedAtMs
        if (current.sessionExpired || ageMs > AUTO_REFRESH_AGE_MS) {
            refresh(silent = true)
        }
    }

    fun tryCompleteLogin(
        wwwCookie: String,
        hostCookies: Map<String, String>,
        silent: Boolean,
        onSuccess: () -> Unit,
        onNotReady: (String?) -> Unit,
    ) {
        if (_state.value.isSigningIn) return
        _state.update { it.copy(isSigningIn = !silent, errorMessage = null) }
        viewModelScope.launch {
            try {
                val valid = repository.probeCookies(wwwCookie)
                if (!valid) {
                    _state.update { it.copy(isSigningIn = false) }
                    onNotReady(
                        if (silent) null
                        else "Вход ещё не завершён. Авторизуйтесь на Госуслугах и нажмите «Готово»."
                    )
                    return@launch
                }
                _state.update { it.copy(isSigningIn = true) }
                val snapshot = repository.verifyAndSaveSession(wwwCookie, hostCookies)
                requestedRanges.clear()
                _state.update {
                    it.copy(
                        isAuthenticated = true,
                        isSigningIn = false,
                        isBootLoading = false,
                        sessionExpired = false,
                        errorMessage = null,
                        snapshot = snapshot,
                        dynamicLessons = emptyList(),
                        loadedLessonDates = snapshot.lessons.mapTo(mutableSetOf()) { l -> l.date },
                    )
                }
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isSigningIn = false) }
                onNotReady(
                    if (silent) null
                    else e.message ?: "Не удалось подтвердить вход"
                )
            }
        }
    }

    fun refresh(silent: Boolean = false) {
        if (!_state.value.isAuthenticated) return
        _state.update {
            it.copy(
                isRefreshing = !silent || it.snapshot.profile == null,
                isBootLoading = it.snapshot.profile == null,
                errorMessage = if (silent) it.errorMessage else null,
            )
        }
        viewModelScope.launch {
            try {
                val snapshot = repository.fetchFullDiary(
                    extraFromIso = _state.value.homeworkDate.takeIf { it < DateUtils.addDays(DateUtils.today(), -20) },
                    extraToIso = _state.value.homeworkDate.takeIf { it > DateUtils.addDays(DateUtils.today(), 20) },
                )
                requestedRanges.clear()
                _state.update {
                    it.copy(
                        isBootLoading = false,
                        isRefreshing = false,
                        sessionExpired = false,
                        errorMessage = null,
                        snapshot = snapshot,
                        dynamicLessons = emptyList(),
                        loadedLessonDates = snapshot.lessons.mapTo(mutableSetOf()) { l -> l.date },
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppError.Unauthorized) {
                _state.update {
                    it.copy(
                        isBootLoading = false,
                        isRefreshing = false,
                        sessionExpired = true,
                        errorMessage = null,
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isBootLoading = false,
                        isRefreshing = false,
                        errorMessage = e.message ?: "Не удалось обновить данные",
                    )
                }
            }
        }
    }

    fun selectScheduleDate(date: String) {
        _state.update { it.copy(scheduleDate = date) }
        ensureWeekLoaded(date)
    }

    fun selectHomeworkDate(date: String) {
        _state.update { it.copy(homeworkDate = date) }
        val today = DateUtils.today()
        if (date < DateUtils.addDays(today, -30) || date > DateUtils.addDays(today, 30)) {
            refresh(silent = true)
        }
    }

    fun setHomeworkMode(mode: HomeworkMode) {
        _state.update { it.copy(homeworkMode = mode) }
    }

    fun toggleHideDoneHomeworks() {
        val next = !_state.value.hideDoneHomeworks
        repository.store.hideDoneHomeworks = next
        _state.update { it.copy(hideDoneHomeworks = next) }
    }

    fun toggleHomeworkDone(id: String) {
        val current = _state.value.snapshot.homeworks.firstOrNull { it.id == id } ?: return
        val nextDone = !current.isDone
        repository.toggleHomeworkDone(id, nextDone)
        _state.update { st ->
            st.copy(
                snapshot = st.snapshot.copy(
                    homeworks = st.snapshot.homeworks.map { hw ->
                        if (hw.id == id) hw.copy(isDone = nextDone) else hw
                    }
                )
            )
        }
    }

    fun setMarksMode(mode: MarksMode) {
        _state.update { it.copy(marksMode = mode) }
    }

    fun toggleMarkWeights() {
        _state.update { it.copy(useMarkWeights = !it.useMarkWeights) }
    }

    fun setThemeMode(mode: ThemeMode) {
        repository.store.themeMode = mode
        _state.update { it.copy(themeMode = mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        repository.store.dynamicColor = enabled
        _state.update { it.copy(dynamicColor = enabled) }
    }

    fun setShowNavLabels(show: Boolean) {
        repository.store.showNavLabels = show
        _state.update { it.copy(showNavLabels = show) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        repository.store.hapticsEnabled = enabled
        _state.update { it.copy(hapticsEnabled = enabled) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun loadFullAttendance(force: Boolean = false) {
        val current = _state.value
        val studentId = current.snapshot.profile?.studentId ?: return
        if (current.attendanceLoading || (current.attendanceLoaded && !force)) return
        _state.update { it.copy(attendanceLoading = true, attendanceError = null) }
        viewModelScope.launch {
            try {
                val absences = repository.fetchYearAttendance(studentId)
                _state.update { st ->
                    st.copy(
                        attendanceLoading = false,
                        attendanceLoaded = true,
                        attendanceError = null,
                        snapshot = st.snapshot.copy(absences = absences),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppError.Unauthorized) {
                _state.update { it.copy(attendanceLoading = false, sessionExpired = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        attendanceLoading = false,
                        attendanceError = e.message ?: "Не удалось загрузить посещаемость",
                    )
                }
            }
        }
    }

    fun logout() {
        repository.logout()
        requestedRanges.clear()
        _state.update {
            DiaryUiState(
                isAuthenticated = false,
                themeMode = it.themeMode,
                dynamicColor = it.dynamicColor,
                showNavLabels = it.showNavLabels,
                hapticsEnabled = it.hapticsEnabled,
            )
        }
    }

    private fun ensureWeekLoaded(date: String) {
        val studentId = _state.value.snapshot.profile?.studentId ?: return
        val weekId = DateUtils.weekIntervalId(date)
        val today = DateUtils.today()
        val inPreloadedWindow = date >= DateUtils.addDays(today, -14) && date <= DateUtils.addDays(today, 21)
        if (inPreloadedWindow || weekId in requestedRanges) return
        requestedRanges.add(weekId)
        val weekDays = DateUtils.weekDays(date)
        _state.update { it.copy(extraLessonsLoading = true) }
        viewModelScope.launch {
            try {
                val lessons = repository.fetchLessonsRange(studentId, weekDays.first(), weekDays.last())
                _state.update { st ->
                    st.copy(
                        extraLessonsLoading = false,
                        dynamicLessons = (st.dynamicLessons + lessons).distinctBy { it.id },
                        loadedLessonDates = st.loadedLessonDates + weekDays,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppError.Unauthorized) {
                requestedRanges.remove(weekId)
                _state.update { it.copy(extraLessonsLoading = false, sessionExpired = true) }
            } catch (_: Exception) {
                requestedRanges.remove(weekId)
                _state.update { it.copy(extraLessonsLoading = false) }
            }
        }
    }

    private companion object {
        const val AUTO_REFRESH_AGE_MS = 5 * 60 * 1000L
    }
}
