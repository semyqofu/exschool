@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.semyqofu.exschool.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.semyqofu.exschool.R
import com.semyqofu.exschool.domain.AttendanceDay
import com.semyqofu.exschool.domain.AttendanceLesson
import com.semyqofu.exschool.domain.AttendanceWeek
import com.semyqofu.exschool.domain.DateUtils
import com.semyqofu.exschool.ui.DiaryUiState
import com.semyqofu.exschool.ui.components.EmptyStateCard
import com.semyqofu.exschool.ui.components.ErrorStateCard
import com.semyqofu.exschool.ui.components.LocalAppHaptics
import com.semyqofu.exschool.ui.theme.Spacing

@Composable
fun AttendanceScreen(
    state: DiaryUiState,
    onLoad: (force: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        onLoad(false)
    }

    val haptics = LocalAppHaptics.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val weeks = remember(state.snapshot.absences) {
        DateUtils.buildAttendanceWeeks(state.snapshot.absences)
    }
    val totalLessons = remember(weeks) { weeks.sumOf { it.totalLessons } }
    val unexcusedTotal = remember(weeks) { weeks.sumOf { it.unexcusedLessons } }
    val totalDays = remember(weeks) { weeks.sumOf { it.days.size } }
    val expandedWeeks = remember { mutableStateMapOf<String, Boolean>() }

    PullToRefreshBox(
        isRefreshing = state.attendanceLoading && weeks.isNotEmpty(),
        onRefresh = { onLoad(true) },
        modifier = modifier.fillMaxSize(),
    ) {
        when {
            state.attendanceLoading && weeks.isEmpty() -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LoadingIndicator()
                        Spacer(Modifier.height(Spacing.sm))
                        Text(
                            text = "Загружаем посещаемость за учебный год…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            state.attendanceError != null && weeks.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Spacing.md),
                    contentAlignment = Alignment.Center,
                ) {
                    ErrorStateCard(
                        message = state.attendanceError,
                        onRetry = { onLoad(true) },
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = Spacing.xs, bottom = navBottom + Spacing.lg),
                ) {
                    item(key = "attendance_hero", contentType = "hero") {
                        AttendanceSummaryCard(
                            totalLessons = totalLessons,
                            totalDays = totalDays,
                            unexcused = unexcusedTotal,
                            excused = totalLessons - unexcusedTotal,
                        )
                    }

                    if (state.attendanceError != null) {
                        item(key = "attendance_err", contentType = "error") {
                            ErrorStateCard(
                                message = state.attendanceError,
                                onRetry = { onLoad(true) },
                            )
                        }
                    }

                    if (weeks.isEmpty()) {
                        item(key = "attendance_empty", contentType = "empty") {
                            EmptyStateCard(
                                title = "Пропусков нет",
                                subtitle = "Отличная посещаемость за весь учебный год!",
                                modifier = Modifier.padding(top = Spacing.lg),
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = weeks,
                            key = { _, w -> w.weekId },
                            contentType = { _, _ -> "week" },
                        ) { index, week ->
                            val isExpanded = expandedWeeks[week.weekId] ?: (index == 0)
                            AttendanceWeekCard(
                                week = week,
                                expanded = isExpanded,
                                onToggle = {
                                    haptics.tick()
                                    expandedWeeks[week.weekId] = !isExpanded
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceSummaryCard(
    totalLessons: Int,
    totalDays: Int,
    unexcused: Int,
    excused: Int,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column {
                Text(
                    text = "Пропущено уроков",
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = totalLessons.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                SummaryChip(
                    label = "Дней: $totalDays",
                    container = MaterialTheme.colorScheme.surfaceContainerLowest,
                    content = MaterialTheme.colorScheme.onSurface,
                )
                SummaryChip(
                    label = "Уваж.: $excused",
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    content = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                if (unexcused > 0) {
                    SummaryChip(
                        label = "Неуваж.: $unexcused",
                        container = MaterialTheme.colorScheme.errorContainer,
                        content = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryChip(
    label: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = container,
        contentColor = content,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
        )
    }
}

@Composable
private fun AttendanceWeekCard(
    week: AttendanceWeek,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = motion.defaultSpatialSpec(),
        label = "weekChevron",
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = Spacing.md, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateUtils.formatWeekRange(week.startDate, week.endDate),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Дней с пропусками: ${week.days.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val hasUnexcused = week.unexcusedLessons > 0
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasUnexcused) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (hasUnexcused) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                ) {
                    Text(
                        text = pluralLessons(week.totalLessons),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Spacer(Modifier.width(Spacing.sm))
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = if (expanded) "Свернуть" else "Развернуть",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(motion.defaultEffectsSpec()) +
                    expandVertically(animationSpec = motion.defaultSpatialSpec<IntSize>()),
                exit = fadeOut(motion.defaultEffectsSpec()) +
                    shrinkVertically(animationSpec = motion.defaultSpatialSpec<IntSize>()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    week.days.forEach { day ->
                        AttendanceDayBlock(day)
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceDayBlock(day: AttendanceDay) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = DateUtils.formatDayTitle(day.date),
                style = MaterialTheme.typography.labelLarge,
                color = if (day.hasUnexcused) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.weight(1f),
            )
            Text(
                text = pluralLessons(day.lessons.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        day.lessons.forEach { lesson ->
            AttendanceLessonRow(lesson)
        }
    }
}

@Composable
private fun AttendanceLessonRow(lesson: AttendanceLesson) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (lesson.beginTime.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Text(
                        text = lesson.beginTime,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.subject,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = lesson.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(Spacing.sm))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (lesson.isUnexcused) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer
                },
                contentColor = if (lesson.isUnexcused) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onTertiaryContainer
                },
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = 36.dp)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = lesson.code,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

private fun pluralLessons(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> "уроков"
        mod10 == 1 -> "урок"
        mod10 in 2..4 -> "урока"
        else -> "уроков"
    }
    return "$count $word"
}
