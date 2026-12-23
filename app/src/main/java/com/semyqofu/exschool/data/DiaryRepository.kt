package com.semyqofu.exschool.data

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.semyqofu.exschool.data.api.DatamartBlockDto
import com.semyqofu.exschool.data.api.DatamartQuery
import com.semyqofu.exschool.data.api.HomeworkDto
import com.semyqofu.exschool.data.api.LessonDto
import com.semyqofu.exschool.data.api.LkUserDataDto
import com.semyqofu.exschool.data.api.MarkDto
import com.semyqofu.exschool.data.api.MySchoolApi
import com.semyqofu.exschool.data.api.PmarksDto
import com.semyqofu.exschool.data.api.SchoolClassDto
import com.semyqofu.exschool.data.api.StudentDto
import com.semyqofu.exschool.data.auth.SessionRefresher
import com.semyqofu.exschool.data.auth.SessionStore
import com.semyqofu.exschool.data.cache.DiaryCache
import com.semyqofu.exschool.domain.AppError
import com.semyqofu.exschool.domain.AttendanceLesson
import com.semyqofu.exschool.domain.CookieUtils
import com.semyqofu.exschool.domain.DateUtils
import com.semyqofu.exschool.domain.DiarySnapshot
import com.semyqofu.exschool.domain.FinalPeriodGrade
import com.semyqofu.exschool.domain.FinalSubjectMarks
import com.semyqofu.exschool.domain.Homework
import com.semyqofu.exschool.domain.HomeworkAttachment
import com.semyqofu.exschool.domain.HomeworkCleaner
import com.semyqofu.exschool.domain.Lesson
import com.semyqofu.exschool.domain.Mark
import com.semyqofu.exschool.domain.SchoolPeriod
import com.semyqofu.exschool.domain.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * Single clean repository for Gosuslugi / Моя школа account & diary data.
 * Pure Retrofit + Gson + OkHttp; zero WebView usage in data loading.
 */
class DiaryRepository(
    val store: SessionStore,
    private val cache: DiaryCache,
) {
    private val gson: Gson = GsonBuilder().create()

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val api: MySchoolApi = Retrofit.Builder()
        .baseUrl("${CookieUtils.HOST}/")
        .client(http)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(MySchoolApi::class.java)

    private val refreshLock = Any()
    @Volatile private var lastRefreshFailedAt = 0L

    fun loadCached(): DiarySnapshot? {
        val snap = cache.load() ?: return null
        val doneIds = store.getDoneHomeworkIds()
        val fixedMarks = snap.marks.map { m -> m.copy(weight = CookieUtils.normalizeWeightValue(m.weight)) }
        val fixedLessons = snap.lessons.map { l ->
            l.copy(marks = l.marks.map { m -> m.copy(weight = CookieUtils.normalizeWeightValue(m.weight)) })
        }
        return snap.copy(
            lessons = fixedLessons,
            marks = fixedMarks,
            homeworks = snap.homeworks.map { hw ->
                hw.copy(
                    description = HomeworkCleaner.clean(hw.description),
                    isDone = hw.id in doneIds,
                )
            }
        )
    }

    fun hasSession(): Boolean = CookieUtils.looksLikeSession(store.wwwCookie)

    /**
     * Checks whether captured WebView cookies actually belong to an authenticated student session
     * without saving them or touching existing session state.
     */
    suspend fun probeCookies(wwwCookie: String): Boolean = withContext(Dispatchers.IO) {
        if (!CookieUtils.looksLikeSession(wwwCookie)) return@withContext false
        runCatching {
            val res = api.authStudents("student", CookieUtils.baseHeaders(wwwCookie)).execute()
            val ok = res.isSuccessful && !res.body().isNullOrEmpty()
            res.errorBody()?.close()
            ok
        }.getOrDefault(false)
    }

    suspend fun verifyAndSaveSession(wwwCookie: String, hostCookies: Map<String, String>): DiarySnapshot =
        withContext(Dispatchers.IO) {
            store.saveCookies(wwwCookie, hostCookies)
            val snapshot = fetchFullDiaryInternal(forceRefreshSession = false)
            cache.save(snapshot)
            snapshot
        }

    suspend fun refreshSessionOnly(): Boolean = withContext(Dispatchers.IO) {
        tryRefreshSession(force = true)
    }

    suspend fun fetchFullDiary(
        extraFromIso: String? = null,
        extraToIso: String? = null,
    ): DiarySnapshot = withContext(Dispatchers.IO) {
        val snapshot = fetchFullDiaryInternal(
            forceRefreshSession = false,
            extraFromIso = extraFromIso,
            extraToIso = extraToIso,
        )
        cache.save(snapshot)
        snapshot
    }

    suspend fun fetchLessonsRange(studentId: String, fromIso: String, toIso: String): List<Lesson> =
        withContext(Dispatchers.IO) {
            val intervals = DateUtils.weekIntervalsForRange(fromIso, toIso)
            val queries = intervals.flatMap { iv ->
                listOf(
                    DatamartQuery(iv, "student_lessons", studentId),
                    DatamartQuery(iv, "student_marks", studentId),
                    DatamartQuery(iv, "student_homeworks_materials", studentId),
                )
            }
            val blocks = fetchDatamartBatched(queries)
            val doneIds = store.getDoneHomeworkIds()
            val lessons = decodeBlocks(blocks, "student_lessons", LessonDto::class.java)
            val marks = decodeBlocks(blocks, "student_marks", MarkDto::class.java)
            val hws = decodeBlocks(blocks, "student_homeworks_materials", HomeworkDto::class.java)
            mapLessons(lessons, marks, hws, doneIds)
        }

    suspend fun fetchYearAttendance(studentId: String): List<AttendanceLesson> =
        withContext(Dispatchers.IO) {
            val intervals = DateUtils.schoolYearIntervals(DateUtils.today())
            val queries = intervals.map { iv -> DatamartQuery(iv, "student_lessons", studentId) }
            val blocks = fetchDatamartBatched(queries)
            val rawLessons = decodeBlocks(blocks, "student_lessons", LessonDto::class.java)
            val absences = mapAbsences(rawLessons)
            cache.load()?.let { current ->
                cache.save(current.copy(absences = absences))
            }
            absences
        }

    fun toggleHomeworkDone(id: String, done: Boolean) {
        store.setHomeworkDone(id, done)
    }

    fun logout() {
        store.clearSession()
        cache.clear()
        lastRefreshFailedAt = 0L
    }

    private fun fetchFullDiaryInternal(
        forceRefreshSession: Boolean,
        extraFromIso: String? = null,
        extraToIso: String? = null,
    ): DiarySnapshot {
        if (forceRefreshSession || CookieUtils.isAccTokenExpiringSoon(store.wwwCookie)) {
            tryRefreshSession(force = forceRefreshSession)
        }

        val students = execute({ api.authStudents("student", headers()) })
        val active = students.firstOrNull { it.disabled != true } ?: students.firstOrNull()
            ?: throw AppError.NoStudent()
        val studentId = active.studentId?.takeIf { it.isNotBlank() } ?: throw AppError.NoStudent()
        store.studentId = studentId

        val lkUser = runCatching { execute({ api.userData(headers()) }) }.getOrNull()
        val currentYear = runCatching {
            execute({ api.currentYear(headers()) }).currentYear
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: DateUtils.today().take(4)

        val today = DateUtils.today()
        val hwFocus = DateUtils.defaultHomeworkDate()
        val lessonStart = listOfNotNull(DateUtils.addDays(today, -14), extraFromIso).min()
        val lessonEnd = listOfNotNull(DateUtils.addDays(today, 21), extraToIso).max()
        val hwStart = listOfNotNull(DateUtils.addDays(hwFocus, -35), extraFromIso).min()
        val hwEnd = listOfNotNull(DateUtils.addDays(hwFocus, 35), extraToIso).max()

        val lessonIntervals = DateUtils.weekIntervalsForRange(lessonStart, lessonEnd)
        val hwIntervals = DateUtils.weekIntervalsForRange(hwStart, hwEnd)
        val markIntervals = DateUtils.schoolYearIntervals(today)

        val queries = LinkedHashSet<DatamartQuery>().apply {
            add(DatamartQuery(currentYear, "student_classes", studentId))
            add(DatamartQuery(currentYear, "student_pmarks", studentId))
            lessonIntervals.forEach { add(DatamartQuery(it, "student_lessons", studentId)) }
            hwIntervals.forEach { add(DatamartQuery(it, "student_homeworks_materials", studentId)) }
            markIntervals.forEach { add(DatamartQuery(it, "student_marks", studentId)) }
        }.toList()

        val blocks = fetchDatamartBatched(queries)
        val classes = decodeBlocks(blocks, "student_classes", SchoolClassDto::class.java)
        val rawMarks = decodeBlocks(blocks, "student_marks", MarkDto::class.java)
        val rawLessons = decodeBlocks(blocks, "student_lessons", LessonDto::class.java)
        val rawHomeworks = decodeBlocks(blocks, "student_homeworks_materials", HomeworkDto::class.java)
        val rawPmarks = decodeBlocks(blocks, "student_pmarks", PmarksDto::class.java)

        val doneIds = store.getDoneHomeworkIds()
        val profile = mapProfile(active, classes, lkUser, currentYear, today)
        val marks = mapMarks(rawMarks)
        val homeworks = mapHomeworks(rawHomeworks, doneIds)
        val lessons = mapLessons(rawLessons, rawMarks, rawHomeworks, doneIds)
        val (finalColumns, finalMarks) = mapFinalMarks(rawPmarks)
        val existingAbsences = cache.load()?.absences.orEmpty()
        val recentAbsences = mapAbsences(rawLessons)
        val mergedAbsences = (existingAbsences + recentAbsences)
            .distinctBy { it.id }
            .sortedWith(compareByDescending<AttendanceLesson> { it.date }.thenBy { it.beginTime })

        return DiarySnapshot(
            profile = profile,
            currentYear = currentYear,
            lessons = lessons,
            homeworks = homeworks,
            marks = marks,
            finalMarks = finalMarks,
            finalPeriodColumns = finalColumns,
            absences = mergedAbsences,
            updatedAtMs = System.currentTimeMillis(),
        )
    }

    private fun fetchDatamartBatched(items: List<DatamartQuery>): List<DatamartBlockDto> {
        if (items.isEmpty()) return emptyList()
        return items.chunked(DATAMART_BATCH_SIZE).flatMap { batch ->
            execute({ api.datamart(batch, headers()) }, retryOn202 = true)
        }
    }

    private fun headers(): Map<String, String> = CookieUtils.baseHeaders(store.wwwCookie)

    private fun tryRefreshSession(force: Boolean): Boolean {
        val now = System.currentTimeMillis()
        if (!force && now - lastRefreshFailedAt < REFRESH_COOLDOWN_MS) return false
        synchronized(refreshLock) {
            val result = runCatching {
                SessionRefresher.refresh(http, store.wwwCookie, store.hostCookies)
            }.getOrNull()
            if (result != null && result.wwwCookie.isNotBlank()) {
                store.saveCookies(result.wwwCookie, result.hostCookies)
                lastRefreshFailedAt = 0L
                return true
            }
            lastRefreshFailedAt = System.currentTimeMillis()
            return false
        }
    }

    private fun <T> execute(callFactory: () -> Call<T>, retryOn202: Boolean = false): T {
        val maxAttempts = if (retryOn202) 4 else 1
        var attempt = 0
        var authRetried = false
        while (attempt < maxAttempts) {
            attempt++
            val response = try {
                callFactory().execute()
            } catch (e: SocketTimeoutException) {
                throw AppError.Network("Таймаут ответа от gosuslugi.ru", e)
            } catch (e: UnknownHostException) {
                throw AppError.Network(cause = e)
            } catch (e: IOException) {
                throw AppError.Network(cause = e)
            }

            val setCookies = response.headers().values("Set-Cookie")
            CookieUtils.mergeSetCookies(store.wwwCookie, setCookies)?.let { merged ->
                store.wwwCookie = merged
            }

            val code = response.code()
            if (code == 202 && retryOn202 && attempt < maxAttempts) {
                response.errorBody()?.close()
                try {
                    Thread.sleep(350L)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    break
                }
                continue
            }
            if (response.isSuccessful) {
                return response.body() ?: throw AppError.Server(code, "Пустой ответ сервера")
            }
            response.errorBody()?.close()
            if ((code == 401 || code == 403) && !authRetried && tryRefreshSession(force = false)) {
                authRetried = true
                attempt--
                continue
            }
            throw when (code) {
                401, 403 -> AppError.Unauthorized()
                else -> AppError.Server(code)
            }
        }
        throw AppError.Server(202, "Сервер долго формирует данные. Повторите попытку.")
    }

    private fun <T> decodeBlocks(
        blocks: List<DatamartBlockDto>,
        objType: String,
        clazz: Class<T>,
    ): List<T> = blocks.asSequence()
        .filter { it.objType == objType && !it.dataStatus.equals("pending", ignoreCase = true) }
        .flatMap { it.data.orEmpty().asSequence() }
        .mapNotNull { obj: JsonObject -> runCatching { gson.fromJson(obj, clazz) }.getOrNull() }
        .toList()

    private fun mapProfile(
        student: StudentDto,
        classes: List<SchoolClassDto>,
        lk: LkUserDataDto?,
        year: String,
        today: String,
    ): UserProfile {
        val fullName = listOfNotNull(student.lastName, student.firstName, student.middleName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { lk?.formattedName.orEmpty().ifBlank { "Ученик" } }
        val school = classes.firstOrNull { !it.shortName.isNullOrBlank() }
        val className = listOfNotNull(school?.classNum, school?.classLetter)
            .filter { it.isNotBlank() }
            .joinToString("")
        val periods = school?.periods.orEmpty()
            .filter { it.isStudy != false && !it.periodId.isNullOrBlank() }
            .map { p ->
                val start = p.startDate.orEmpty().take(10)
                val end = p.endDate.orEmpty().take(10)
                val rawName = listOfNotNull(p.periodNum?.takeIf { it.isNotBlank() }, p.typeDescription?.takeIf { it.isNotBlank() })
                    .joinToString(" ")
                    .ifBlank { p.typeValue.orEmpty() }
                SchoolPeriod(
                    id = p.periodId.orEmpty(),
                    name = rawName,
                    shortName = CookieUtils.formatPeriodLabel(rawName, p.periodNum),
                    startDate = start,
                    endDate = end,
                    isCurrent = start.isNotBlank() && end.isNotBlank() && today in start..end,
                )
            }
            .sortedBy { it.startDate }
        return UserProfile(
            studentId = student.studentId.orEmpty(),
            fullName = fullName,
            firstName = student.firstName?.takeIf { it.isNotBlank() } ?: fullName.substringBefore(' '),
            schoolName = school?.shortName.orEmpty(),
            className = className,
            region = student.region.orEmpty(),
            email = lk?.email ?: lk?.personEmail.orEmpty(),
            phone = lk?.mobile ?: lk?.personMobilePhone.orEmpty(),
            academicYear = year,
            periods = periods,
        )
    }

    private fun mapMarks(raw: List<MarkDto>): List<Mark> {
        val unique = LinkedHashMap<String, Mark>()
        raw.forEach { m ->
            val id = m.id?.takeIf { it.isNotBlank() }
                ?: m.marksId?.takeIf { it.isNotBlank() }
                ?: m.objId?.takeIf { it.isNotBlank() }
                ?: "${m.subjectId}|${m.markDate}|${m.markValue1}|${m.workName}"
            if (id in unique) return@forEach
            val valueText = m.markValue1?.trim().takeUnless { it.isNullOrBlank() }
                ?: m.markValue2?.trim().orEmpty()
            if (valueText.isBlank()) return@forEach
            val numeric = valueText.replace(',', '.').trimEnd('.', '*').toDoubleOrNull()
            val weight = CookieUtils.normalizeWeight(m.weight)
            unique[id] = Mark(
                id = id,
                subjectId = m.subjectId.orEmpty(),
                subject = m.subjectName?.takeIf { it.isNotBlank() } ?: "Предмет",
                valueText = valueText,
                numericValue = numeric,
                weight = weight,
                date = m.markDate.orEmpty().take(10),
                workType = m.workTypeDescription.orEmpty(),
                workName = m.workName.orEmpty(),
                comment = m.comment.orEmpty(),
                periodId = m.periodId.orEmpty(),
            )
        }
        return unique.values.sortedWith(compareByDescending<Mark> { it.date }.thenBy { it.subject })
    }

    private fun mapHomeworks(raw: List<HomeworkDto>, doneIds: Set<String>): List<Homework> {
        val unique = LinkedHashMap<String, Homework>()
        raw.forEach { h ->
            val id = h.id?.takeIf { it.isNotBlank() }
                ?: h.homeworksId?.takeIf { it.isNotBlank() }
                ?: "${h.subjectId}|${h.planReadyDate}|${h.description}"
            if (id in unique) return@forEach
            val cleaned = HomeworkCleaner.clean(h.description).let { if (it == ".") "" else it }
            val attachments = h.materials.orEmpty().mapNotNull { mat ->
                val url = mat.link?.trim().orEmpty()
                if (url.startsWith("https://") || url.startsWith("http://")) {
                    HomeworkAttachment(name = mat.name?.takeIf { it.isNotBlank() } ?: "Файл", url = url)
                } else null
            }
            if (cleaned.isBlank() && attachments.isEmpty()) return@forEach
            unique[id] = Homework(
                id = id,
                subjectId = h.subjectId.orEmpty(),
                subject = h.subjectName?.takeIf { it.isNotBlank() } ?: "Предмет",
                description = cleaned,
                assignedDate = h.issueDate.orEmpty().take(10),
                dueDate = h.planReadyDate.orEmpty().take(10),
                attachments = attachments,
                isDone = id in doneIds,
            )
        }
        return unique.values.sortedWith(compareBy<Homework> { it.dueDate }.thenBy { it.subject })
    }

    private fun mapLessons(
        rawLessons: List<LessonDto>,
        rawMarks: List<MarkDto>,
        rawHomeworks: List<HomeworkDto>,
        doneIds: Set<String>,
    ): List<Lesson> {
        val marksByLesson = rawMarks.filter { !it.lessonId.isNullOrBlank() }.groupBy { it.lessonId.orEmpty() }
        val hwsByLesson = rawHomeworks.filter { !it.readyLessonId.isNullOrBlank() }.groupBy { it.readyLessonId.orEmpty() }
        val hwsByDateSubject = rawHomeworks.filter { it.readyLessonId.isNullOrBlank() }
            .groupBy { "${it.planReadyDate.orEmpty().take(10)}|${it.subjectId.orEmpty()}" }
        val mappedAllMarks = mapMarks(rawMarks).associateBy { it.id }

        val unique = LinkedHashMap<String, Lesson>()
        rawLessons
            .filter { it.active != false && !it.subjectName.isNullOrBlank() }
            .forEach { l ->
                val date = l.startDatetime.orEmpty().take(10)
                val lessonId = l.lessonId?.takeIf { it.isNotBlank() } ?: l.id?.takeIf { it.isNotBlank() } ?: l.objId.orEmpty()
                val key = lessonId.ifBlank { "$date|${l.startDatetime}|${l.subjectId}" }
                if (key in unique) return@forEach

                val teacher = listOfNotNull(l.lastName, l.firstName, l.patronymic)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                val rawRoom = l.room?.trim()?.takeIf { it.isNotBlank() && it != "-" }.orEmpty()
                val room = if (rawRoom.isNotBlank() && rawRoom.all(Char::isDigit)) "каб. $rawRoom" else rawRoom
                val linkedHws = hwsByLesson[lessonId]
                    ?: hwsByDateSubject["$date|${l.subjectId.orEmpty()}"].orEmpty()
                val hwText = linkedHws
                    .mapNotNull { HomeworkCleaner.clean(it.description).takeIf { t -> t.isNotBlank() && t != "." } }
                    .distinct()
                    .joinToString("\n")
                    .let(HomeworkCleaner::clean)

                val lessonMarks = marksByLesson[lessonId].orEmpty().mapNotNull { m ->
                    val mid = m.id?.takeIf { it.isNotBlank() } ?: m.marksId ?: m.objId
                    mid?.let { mappedAllMarks[it] }
                }

                val isMissed = !l.skippingId.isNullOrBlank() || !l.typeCode.isNullOrBlank()
                val attendance = if (isMissed) {
                    val isUnexcused = l.typeCode.equals("notallowded", ignoreCase = true)
                    l.typeValue?.trim()?.takeIf { it.isNotBlank() && it != "0" && !it.all(Char::isDigit) }
                        ?: if (isUnexcused) "Н" else "УП"
                } else {
                    ""
                }

                unique[key] = Lesson(
                    id = key,
                    date = date,
                    beginTime = DateUtils.extractTime(l.startDatetime),
                    endTime = DateUtils.extractTime(l.endDatetime),
                    subjectId = l.subjectId.orEmpty(),
                    subject = l.subjectName.orEmpty(),
                    teacher = teacher,
                    room = room,
                    theme = l.theme.orEmpty().trim(),
                    homework = hwText,
                    isDistant = l.isDistant == true,
                    attendance = attendance,
                    marks = lessonMarks,
                )
            }
        return unique.values.sortedWith(compareBy<Lesson> { it.date }.thenBy { it.beginTime })
    }

    private fun mapAbsences(rawLessons: List<LessonDto>): List<AttendanceLesson> {
        val unique = LinkedHashMap<String, AttendanceLesson>()
        rawLessons
            .filter { it.active != false && (!it.skippingId.isNullOrBlank() || !it.typeCode.isNullOrBlank()) }
            .forEach { l ->
                val date = (l.skipDate ?: l.startDatetime).orEmpty().take(10)
                if (date.length != 10) return@forEach
                val lessonId = l.lessonId?.takeIf { it.isNotBlank() }
                    ?: l.id?.takeIf { it.isNotBlank() }
                    ?: l.skippingId?.takeIf { it.isNotBlank() }
                    ?: l.objId.orEmpty()
                val id = lessonId.ifBlank { "$date|${l.startDatetime}|${l.subjectId}" }
                if (id in unique) return@forEach
                val isUnexcused = l.typeCode.equals("notallowded", ignoreCase = true)
                val code = l.typeValue?.trim()?.takeIf { it.isNotBlank() && it != "0" && !it.all(Char::isDigit) }
                    ?: if (isUnexcused) "Н" else "УП"
                val reason = l.skippingDescription?.trim()?.takeIf { it.isNotBlank() }
                    ?: l.typeDescription?.trim()?.takeIf { it.isNotBlank() }
                    ?: if (isUnexcused) "Без уважительной причины" else "По уважительной причине"
                unique[id] = AttendanceLesson(
                    id = id,
                    date = date,
                    beginTime = DateUtils.extractTime(l.startDatetime),
                    endTime = DateUtils.extractTime(l.endDatetime),
                    subject = l.subjectName?.takeIf { it.isNotBlank() } ?: "Урок",
                    code = code,
                    reason = reason,
                    isUnexcused = isUnexcused,
                )
            }
        return unique.values.sortedWith(compareByDescending<AttendanceLesson> { it.date }.thenBy { it.beginTime })
    }

    private fun mapFinalMarks(raw: List<PmarksDto>): Pair<List<Pair<String, String>>, List<FinalSubjectMarks>> {
        val columns = LinkedHashMap<String, String>()
        val bySubject = LinkedHashMap<String, MutableMap<String, FinalPeriodGrade>>()
        val names = LinkedHashMap<String, String>()

        raw.flatMap { it.periods.orEmpty() }.forEach { p ->
            val sid = p.subjectId?.takeIf { it.isNotBlank() } ?: p.subjectName?.takeIf { it.isNotBlank() } ?: return@forEach
            val sName = p.subjectName?.takeIf { it.isNotBlank() } ?: return@forEach
            val valueText = p.fact?.takeIf { it.isNotBlank() }
                ?: p.fivepointFact?.let { formatMark(it) }
                ?: p.recentPlan?.takeIf { it.isNotBlank() }
                ?: p.fivepointRecentPlan?.let { formatMark(it) }
                ?: return@forEach
            val numeric = p.fivepointFact ?: p.fivepointRecentPlan ?: valueText.replace(',', '.').toDoubleOrNull()
            val key = p.periodNum?.takeIf { it.isNotBlank() } ?: p.periodId?.takeIf { it.isNotBlank() } ?: return@forEach
            val fullName = listOfNotNull(p.periodNum?.takeIf { it.isNotBlank() }, p.typeDescription?.takeIf { it.isNotBlank() })
                .joinToString(" ")
            val label = CookieUtils.formatPeriodLabel(fullName, p.periodNum ?: p.periodId)
            columns.putIfAbsent(key, label)
            names[sid] = sName
            bySubject.getOrPut(sid) { LinkedHashMap() }[key] = FinalPeriodGrade(
                key = key,
                label = label,
                valueText = valueText,
                numericValue = numeric,
            )
        }

        val subjects = bySubject.entries
            .map { (sid, grades) -> FinalSubjectMarks(sid, names[sid] ?: sid, grades) }
            .sortedBy { it.subject }
        return columns.entries.map { it.key to it.value } to subjects
    }

    private fun formatMark(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString()
        else String.format(java.util.Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')

    private companion object {
        const val DATAMART_BATCH_SIZE = 14
        const val REFRESH_COOLDOWN_MS = 25_000L
    }
}
