@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.semyqofu.exschool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.semyqofu.exschool.data.DiaryRepository
import com.semyqofu.exschool.data.auth.SessionStore
import com.semyqofu.exschool.data.cache.DiaryCache
import com.semyqofu.exschool.ui.DiaryViewModel
import com.semyqofu.exschool.ui.components.ExpressiveFloatingNavBar
import com.semyqofu.exschool.ui.components.FloatingNavItem
import com.semyqofu.exschool.ui.components.LocalAppHaptics
import com.semyqofu.exschool.ui.components.LocalFloatingBottomPadding
import com.semyqofu.exschool.ui.components.SessionExpiredBanner
import com.semyqofu.exschool.ui.components.rememberAppHaptics
import com.semyqofu.exschool.ui.homeworks.HomeworksScreen
import com.semyqofu.exschool.ui.login.GosuslugiLoginDialog
import com.semyqofu.exschool.ui.login.LoginScreen
import com.semyqofu.exschool.ui.login.clearWebViewCookies
import com.semyqofu.exschool.ui.marks.MarksScreen
import com.semyqofu.exschool.ui.schedule.ScheduleScreen
import com.semyqofu.exschool.ui.settings.AttendanceScreen
import com.semyqofu.exschool.ui.settings.SettingsScreen
import com.semyqofu.exschool.ui.theme.ExschoolTheme
import com.semyqofu.exschool.ui.theme.Spacing

private enum class AppTab(
    val title: String,
    val label: String,
    val iconRes: Int,
) {
    SCHEDULE("Расписание", "Уроки", R.drawable.ic_schedule),
    HOMEWORKS("Домашние задания", "ДЗ", R.drawable.ic_homework),
    MARKS("Оценки", "Оценки", R.drawable.ic_marks),
    SETTINGS("Настройки", "Ещё", R.drawable.ic_settings),
}

private val FloatingItems = AppTab.entries.map { tab ->
    FloatingNavItem(key = tab, label = tab.label, iconRes = tab.iconRes)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = DiaryRepository(
            store = SessionStore(applicationContext),
            cache = DiaryCache(applicationContext),
        )
        setContent {
            val vm: DiaryViewModel = viewModel { DiaryViewModel(repository) }
            val state by vm.state.collectAsStateWithLifecycle()

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                vm.onAppResumed()
            }

            ExschoolTheme(
                themeMode = state.themeMode,
                dynamicColor = state.dynamicColor,
            ) {
                val haptics = rememberAppHaptics(state.hapticsEnabled)
                CompositionLocalProvider(LocalAppHaptics provides haptics) {
                    if (!state.isAuthenticated) {
                        LoginScreen(
                            isSigningIn = state.isSigningIn,
                            errorMessage = state.errorMessage,
                            onTryLogin = vm::tryCompleteLogin,
                        )
                    } else {
                        ExschoolMainShell(
                            state = state,
                            vm = vm,
                            onLogout = {
                                clearWebViewCookies()
                                vm.logout()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExschoolMainShell(
    state: com.semyqofu.exschool.ui.DiaryUiState,
    vm: DiaryViewModel,
    onLogout: () -> Unit,
) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.SCHEDULE) }
    var showAttendance by rememberSaveable { mutableStateOf(false) }
    var showReauthDialog by remember { mutableStateOf(false) }
    val snackbarHost = remember { SnackbarHostState() }
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val haptics = LocalAppHaptics.current

    BackHandler(enabled = showAttendance) {
        haptics.click()
        showAttendance = false
    }

    LaunchedEffect(state.errorMessage) {
        val msg = state.errorMessage ?: return@LaunchedEffect
        snackbarHost.showSnackbar(msg)
        vm.clearError()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val floatingBottomPadding = if (useRail) Spacing.lg else 88.dp + navBottomInset

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.surface,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHost,
                        modifier = Modifier.padding(bottom = if (useRail) 0.dp else 76.dp + navBottomInset),
                    )
                },
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            if (showAttendance) {
                                IconButton(
                                    onClick = {
                                        haptics.click()
                                        showAttendance = false
                                    },
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_back),
                                        contentDescription = "Назад",
                                    )
                                }
                            }
                        },
                        title = {
                            Text(
                                text = if (showAttendance) "Посещаемость" else currentTab.title,
                                style = MaterialTheme.typography.titleLarge,
                            )
                        },
                        actions = {
                            if (showAttendance) {
                                IconButton(
                                    onClick = {
                                        haptics.click()
                                        vm.loadFullAttendance(force = true)
                                    },
                                    enabled = !state.attendanceLoading,
                                ) {
                                    if (state.attendanceLoading) {
                                        LoadingIndicator(modifier = Modifier.size(22.dp))
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_refresh),
                                            contentDescription = "Обновить",
                                        )
                                    }
                                }
                            } else if (currentTab != AppTab.SETTINGS) {
                                IconButton(
                                    onClick = {
                                        haptics.click()
                                        vm.refresh(silent = false)
                                    },
                                    enabled = !state.isRefreshing,
                                ) {
                                    if (state.isRefreshing) {
                                        LoadingIndicator(modifier = Modifier.size(22.dp))
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_refresh),
                                            contentDescription = "Обновить",
                                        )
                                    }
                                }
                            }
                        },
                    )
                },
            ) { innerPadding ->
                CompositionLocalProvider(LocalFloatingBottomPadding provides floatingBottomPadding) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (useRail && !showAttendance) {
                            NavigationRail {
                                AppTab.entries.forEach { tab ->
                                    NavigationRailItem(
                                        selected = currentTab == tab,
                                        onClick = {
                                            haptics.tick()
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                painter = painterResource(tab.iconRes),
                                                contentDescription = tab.label,
                                            )
                                        },
                                        label = if (state.showNavLabels) {
                                            { Text(tab.label, maxLines = 1) }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                            if (state.sessionExpired) {
                                SessionExpiredBanner(
                                    onRefreshLogin = { showReauthDialog = true },
                                    modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                if (showAttendance) {
                                    AttendanceScreen(
                                        state = state,
                                        onLoad = vm::loadFullAttendance,
                                    )
                                } else {
                                    val motion = MaterialTheme.motionScheme
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = {
                                            val effects = motion.defaultEffectsSpec<Float>()
                                            (fadeIn(effects) + scaleIn(initialScale = 0.98f, animationSpec = effects)) togetherWith
                                                fadeOut(effects)
                                        },
                                        label = "tabTransition",
                                    ) { tab ->
                                        when (tab) {
                                            AppTab.SCHEDULE -> ScheduleScreen(
                                                state = state,
                                                onSelectDate = vm::selectScheduleDate,
                                                onRefresh = { vm.refresh(silent = false) },
                                                onOpenHomeworkForDate = { date ->
                                                    vm.selectHomeworkDate(date)
                                                    currentTab = AppTab.HOMEWORKS
                                                },
                                            )
                                            AppTab.HOMEWORKS -> HomeworksScreen(
                                                state = state,
                                                onSelectDate = vm::selectHomeworkDate,
                                                onSelectMode = vm::setHomeworkMode,
                                                onToggleHideDone = vm::toggleHideDoneHomeworks,
                                                onToggleDone = vm::toggleHomeworkDone,
                                                onRefresh = { vm.refresh(silent = false) },
                                            )
                                            AppTab.MARKS -> MarksScreen(
                                                state = state,
                                                onSelectMode = vm::setMarksMode,
                                                onToggleWeights = vm::toggleMarkWeights,
                                                onRefresh = { vm.refresh(silent = false) },
                                            )
                                            AppTab.SETTINGS -> SettingsScreen(
                                                state = state,
                                                onSetThemeMode = vm::setThemeMode,
                                                onSetDynamicColor = vm::setDynamicColor,
                                                onSetShowNavLabels = vm::setShowNavLabels,
                                                onSetHapticsEnabled = vm::setHapticsEnabled,
                                                onOpenAttendance = { showAttendance = true },
                                                onRefreshLogin = { showReauthDialog = true },
                                                onLogout = onLogout,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!useRail && !showAttendance) {
                ExpressiveFloatingNavBar(
                    items = FloatingItems,
                    selectedKey = currentTab,
                    showLabels = state.showNavLabels,
                    onSelect = { currentTab = it },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                )
            }
        }
    }

    if (showReauthDialog) {
        GosuslugiLoginDialog(
            verifying = state.isSigningIn,
            onDismiss = { showReauthDialog = false },
            onTryLogin = { www, hosts, silent, onNotReady ->
                vm.tryCompleteLogin(
                    wwwCookie = www,
                    hostCookies = hosts,
                    silent = silent,
                    onSuccess = { showReauthDialog = false },
                    onNotReady = onNotReady,
                )
            },
        )
    }
}
