@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.semyqofu.exschool.ui.marks

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.exschool.domain.CookieUtils
import com.semyqofu.exschool.domain.DateUtils
import com.semyqofu.exschool.domain.FinalSubjectMarks
import com.semyqofu.exschool.domain.Mark
import com.semyqofu.exschool.domain.SubjectMarksSummary
import com.semyqofu.exschool.ui.DiaryUiState
import com.semyqofu.exschool.ui.MarksMode
import com.semyqofu.exschool.ui.components.EmptyStateCard
import com.semyqofu.exschool.ui.components.GradePill
import com.semyqofu.exschool.ui.components.LocalAppHaptics
import com.semyqofu.exschool.ui.components.LocalFloatingBottomPadding
import com.semyqofu.exschool.ui.components.formatMark
import com.semyqofu.exschool.ui.theme.Spacing

@Composable
fun MarksScreen(
    state: DiaryUiState,
    onSelectMode: (MarksMode) -> Unit,
    onToggleWeights: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSubject by remember { mutableStateOf<SubjectMarksSummary?>(null) }
    var selectedMark by remember { mutableStateOf<Mark?>(null) }
    val haptics = LocalAppHaptics.current

    val overallAverage = remember(state.allMarks, state.useMarkWeights) {
        if (state.useMarkWeights) {
            CookieUtils.weightedAverage(state.allMarks)
        } else {
            val vals = state.allMarks.mapNotNull { it.numericValue }
            if (vals.isEmpty()) null else vals.average()
        }
    }

    val bySubject = remember(state.allMarks, state.useMarkWeights) {
        state.allMarks
            .groupBy { it.subjectId.ifBlank { it.subject } }
            .map { (key, list) ->
                val avg = if (state.useMarkWeights) {
                    CookieUtils.weightedAverage(list)
                } else {
                    val vals = list.mapNotNull { it.numericValue }
                    if (vals.isEmpty()) null else vals.average()
                }
                SubjectMarksSummary(
                    subjectId = key,
                    subject = list.first().subject,
                    average = avg,
                    marks = list.sortedByDescending { it.date },
                )
            }
            .sortedBy { it.subject }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.md),
    ) {
        AverageHeroCard(
            average = overallAverage,
            count = state.allMarks.size,
            useWeights = state.useMarkWeights,
            onToggleWeights = {
                haptics.tick()
                onToggleWeights()
            },
        )
        Spacer(Modifier.height(Spacing.sm))

        val modes = listOf(
            MarksMode.BY_SUBJECT to "Предметы",
            MarksMode.BY_DATE to "По дате",
            MarksMode.FINALS to "Итоговые",
        )
        // M3 Expressive connected button group with shape morphing on selection.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            modes.forEachIndexed { index, (mode, label) ->
                val isSelected = state.marksMode == mode
                ToggleButton(
                    checked = isSelected,
                    onCheckedChange = { checked ->
                        if (checked) {
                            haptics.tick()
                            onSelectMode(mode)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                    colors = ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.primary,
                        checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.height(Spacing.sm))

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f),
        ) {
            if (state.isBootLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingIndicator()
                }
            } else {
                val motion = MaterialTheme.motionScheme
                AnimatedContent(
                    targetState = state.marksMode,
                    transitionSpec = {
                        val fade = motion.defaultEffectsSpec<Float>()
                        fadeIn(fade) togetherWith fadeOut(fade)
                    },
                    label = "marksModeSwitch",
                ) { mode ->
                    when (mode) {
                        MarksMode.BY_SUBJECT -> SubjectsList(
                            subjects = bySubject,
                            onSelectSubject = {
                                haptics.click()
                                selectedSubject = it
                            },
                        )
                        MarksMode.BY_DATE -> MarksByDateList(
                            marks = state.allMarks,
                            onSelectMark = {
                                haptics.click()
                                selectedMark = it
                            },
                        )
                        MarksMode.FINALS -> FinalMarksTable(
                            columns = state.snapshot.finalPeriodColumns,
                            rows = state.snapshot.finalMarks,
                        )
                    }
                }
            }
        }
    }

    selectedSubject?.let { summary ->
        SubjectMarksSheet(
            summary = summary,
            onSelectMark = {
                haptics.click()
                selectedMark = it
            },
            onDismiss = { selectedSubject = null },
        )
    }

    selectedMark?.let { mark ->
        MarkDetailSheet(
            mark = mark,
            onDismiss = { selectedMark = null },
        )
    }
}

@Composable
private fun AverageHeroCard(
    average: Double?,
    count: Int,
    useWeights: Boolean,
    onToggleWeights: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Средний балл", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = average?.let { formatMark(it) } ?: "—",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Всего оценок: $count",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
            }
            FilterChip(
                selected = useWeights,
                onClick = onToggleWeights,
                label = { Text("Веса", style = MaterialTheme.typography.labelLarge) },
                border = null,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    labelColor = MaterialTheme.colorScheme.onSurface,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

@Composable
private fun SubjectsList(
    subjects: List<SubjectMarksSummary>,
    onSelectSubject: (SubjectMarksSummary) -> Unit,
) {
    if (subjects.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyStateCard(title = "Оценок пока нет")
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        contentPadding = PaddingValues(bottom = LocalFloatingBottomPadding.current),
    ) {
        items(subjects, key = { it.subjectId }, contentType = { "subject" }) { summary ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSubject(summary) },
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                            Text(
                                text = summary.subject,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Оценок: ${summary.marks.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        GradePill(
                            text = summary.average?.let { formatMark(it) } ?: "—",
                            numericValue = summary.average,
                            emphasize = true,
                        )
                    }
                    if (summary.marks.isNotEmpty()) {
                        Spacer(Modifier.height(Spacing.sm))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            summary.marks.forEach { m ->
                                GradePill(text = m.valueText, numericValue = m.numericValue, weight = m.weight)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarksByDateList(
    marks: List<Mark>,
    onSelectMark: (Mark) -> Unit,
) {
    if (marks.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyStateCard(title = "Оценок пока нет")
        }
        return
    }
    val grouped = remember(marks) { marks.groupBy { it.date }.toSortedMap(reverseOrder()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        contentPadding = PaddingValues(bottom = LocalFloatingBottomPadding.current),
    ) {
        grouped.forEach { (date, dayMarks) ->
            item(key = "hdr_$date", contentType = "date-header") {
                Text(
                    text = DateUtils.formatDayTitle(date),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = Spacing.xs, start = 4.dp),
                )
            }
            items(dayMarks, key = { it.id }, contentType = { "mark" }) { mark ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectMark(mark) },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                            Text(
                                text = mark.subject,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val detail = mark.workName.ifBlank { mark.workType }
                            if (detail.isNotBlank()) {
                                Text(
                                    text = detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        GradePill(text = mark.valueText, numericValue = mark.numericValue, weight = mark.weight)
                    }
                }
            }
        }
    }
}

@Composable
private fun FinalMarksTable(
    columns: List<Pair<String, String>>,
    rows: List<FinalSubjectMarks>,
) {
    if (rows.isEmpty() || columns.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = "Итоговые оценки пока не выставлены",
                subtitle = "Они появятся здесь по завершении периода",
            )
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val baseCell = if (columns.size <= 2) 64.dp else 54.dp
        val cell = baseCell * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val needScroll = columns.size > 3
        val tableWidth = if (needScroll) maxOf(maxWidth, 168.dp + cell * columns.size) else maxWidth
        val boxMod = if (needScroll) Modifier.fillMaxSize().horizontalScroll(rememberScrollState()) else Modifier.fillMaxSize()

        Box(boxMod) {
            LazyColumn(
                modifier = Modifier.width(tableWidth),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                contentPadding = PaddingValues(bottom = LocalFloatingBottomPadding.current),
            ) {
                item(key = "final_header", contentType = "final-header") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Предмет",
                                modifier = Modifier.weight(1f).padding(end = Spacing.sm),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            columns.forEach { (_, label) ->
                                Text(
                                    text = label,
                                    modifier = Modifier.width(cell),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                items(rows, key = { it.subjectId }, contentType = { "final-row" }) { row ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = row.subject,
                                modifier = Modifier.weight(1f).padding(end = Spacing.sm),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            columns.forEach { (key, _) ->
                                val grade = row.grades[key]
                                Box(modifier = Modifier.width(cell), contentAlignment = Alignment.Center) {
                                    if (grade != null) {
                                        GradePill(
                                            text = grade.valueText,
                                            numericValue = grade.numericValue,
                                            emphasize = true,
                                        )
                                    } else {
                                        Text(
                                            text = "—",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectMarksSheet(
    summary: SubjectMarksSummary,
    onSelectMark: (Mark) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg)
                .padding(bottom = Spacing.xl),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = summary.subject,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f).padding(end = Spacing.sm),
                )
                GradePill(
                    text = summary.average?.let { formatMark(it) } ?: "—",
                    numericValue = summary.average,
                    emphasize = true,
                )
            }
            Spacer(Modifier.height(Spacing.md))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                contentPadding = PaddingValues(bottom = Spacing.md),
            ) {
                items(summary.marks, key = { it.id }) { mark ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectMark(mark) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = DateUtils.formatShortRu(mark.date),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                val detail = mark.workName.ifBlank { mark.workType }.ifBlank { mark.comment }
                                if (detail.isNotBlank()) {
                                    Text(
                                        text = detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            GradePill(text = mark.valueText, numericValue = mark.numericValue, weight = mark.weight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkDetailSheet(mark: Mark, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg)
                .padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = mark.subject,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f).padding(end = Spacing.sm),
                )
                GradePill(
                    text = mark.valueText,
                    numericValue = mark.numericValue,
                    weight = mark.weight,
                    emphasize = true,
                )
            }
            Text("Дата: ${DateUtils.formatShortRu(mark.date)}", style = MaterialTheme.typography.bodyMedium)
            if (mark.workType.isNotBlank()) {
                Text("Тип работы: ${mark.workType}", style = MaterialTheme.typography.bodyMedium)
            }
            if (mark.workName.isNotBlank()) {
                Text("Работа: ${mark.workName}", style = MaterialTheme.typography.bodyMedium)
            }
            if (mark.comment.isNotBlank()) {
                Text("Комментарий: ${mark.comment}", style = MaterialTheme.typography.bodyMedium)
            }
            Text("Вес оценки: ${formatMark(mark.weight)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
