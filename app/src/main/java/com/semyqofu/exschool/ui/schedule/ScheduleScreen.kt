@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.semyqofu.exschool.ui.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.exschool.domain.DateUtils
import com.semyqofu.exschool.domain.Lesson
import com.semyqofu.exschool.ui.DiaryUiState
import com.semyqofu.exschool.ui.components.DaySelector
import com.semyqofu.exschool.ui.components.DaySwipeContainer
import com.semyqofu.exschool.ui.components.EmptyStateCard
import com.semyqofu.exschool.ui.components.GradePill
import com.semyqofu.exschool.ui.components.LocalAppHaptics
import com.semyqofu.exschool.ui.components.LocalFloatingBottomPadding
import com.semyqofu.exschool.ui.theme.Spacing

@Composable
fun ScheduleScreen(
    state: DiaryUiState,
    onSelectDate: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenHomeworkForDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedLesson by remember { mutableStateOf<Lesson?>(null) }
    val weekDays = remember(state.scheduleDate) { DateUtils.weekDays(state.scheduleDate) }
    val haptics = LocalAppHaptics.current

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = Spacing.md)) {
            DaySelector(
                date = state.scheduleDate,
                onPrev = { onSelectDate(DateUtils.addDays(state.scheduleDate, -1)) },
                onNext = { onSelectDate(DateUtils.addDays(state.scheduleDate, 1)) },
                onDateSelected = onSelectDate,
            )
            Spacer(Modifier.height(Spacing.sm))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                weekDays.forEach { day ->
                    FilterChip(
                        selected = day == state.scheduleDate,
                        onClick = {
                            haptics.tick()
                            onSelectDate(day)
                        },
                        label = { Text(DateUtils.formatChipDay(day), maxLines = 1) },
                    )
                }
            }
        }
        Spacer(Modifier.height(Spacing.xs))

        DaySwipeContainer(
            date = state.scheduleDate,
            onDateChange = onSelectDate,
            contentPadding = PaddingValues(horizontal = Spacing.md),
            modifier = Modifier.weight(1f),
        ) { shownDate ->
            val dayLessons = remember(state.allLessons, shownDate) { state.lessonsFor(shownDate) }
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.isBootLoading || (state.extraLessonsLoading && dayLessons.isEmpty() && shownDate !in state.loadedLessonDates) -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            LoadingIndicator()
                        }
                    }
                    dayLessons.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = Spacing.lg),
                            contentAlignment = Alignment.Center,
                        ) {
                            EmptyStateCard(
                                title = "На этот день уроков нет",
                                subtitle = "Выходной или расписание ещё не опубликовано",
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                            contentPadding = PaddingValues(top = Spacing.xs, bottom = LocalFloatingBottomPadding.current),
                        ) {
                            items(
                                items = dayLessons,
                                key = { it.id },
                                contentType = { "lesson" },
                            ) { lesson ->
                                LessonCard(
                                    lesson = lesson,
                                    onClick = {
                                        haptics.click()
                                        selectedLesson = lesson
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedLesson?.let { lesson ->
        LessonDetailSheet(
            lesson = lesson,
            onOpenHomework = {
                selectedLesson = null
                onOpenHomeworkForDate(lesson.date)
            },
            onDismiss = { selectedLesson = null },
        )
    }
}

@Composable
private fun LessonCard(
    lesson: Lesson,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                modifier = Modifier.width(64.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = lesson.beginTime.ifBlank { "—" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    if (lesson.endTime.isNotBlank()) {
                        Text(
                            text = lesson.endTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f),
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.subject,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = listOfNotNull(
                    lesson.room.takeIf { it.isNotBlank() },
                    lesson.teacher.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (lesson.marks.isNotEmpty() || lesson.attendance.isNotBlank()) {
                Spacer(Modifier.width(Spacing.sm))
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (lesson.attendance.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        ) {
                            Text(
                                text = lesson.attendance,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    lesson.marks.forEach { m ->
                        GradePill(text = m.valueText, numericValue = m.numericValue, weight = m.weight)
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonDetailSheet(
    lesson: Lesson,
    onOpenHomework: () -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalAppHaptics.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg)
                .padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Text(text = lesson.subject, style = MaterialTheme.typography.headlineSmall)
            val timeRange = listOf(lesson.beginTime, lesson.endTime).filter { it.isNotBlank() }.joinToString(" – ")
            Text(
                text = listOfNotNull(DateUtils.formatDayTitle(lesson.date), timeRange.takeIf { it.isNotBlank() })
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (lesson.room.isNotBlank()) {
                DetailRow("Кабинет", lesson.room)
            }
            if (lesson.teacher.isNotBlank()) {
                DetailRow("Учитель", lesson.teacher)
            }
            if (lesson.theme.isNotBlank()) {
                DetailRow("Тема урока", lesson.theme)
            }
            if (lesson.homework.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptics.click()
                            onOpenHomework()
                        },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Домашнее задание", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(lesson.homework, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (lesson.marks.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.xs))
                Text("Оценки за урок", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    lesson.marks.forEach { m ->
                        GradePill(text = m.valueText, numericValue = m.numericValue, weight = m.weight)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
