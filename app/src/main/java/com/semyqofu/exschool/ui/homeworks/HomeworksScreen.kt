@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.semyqofu.exschool.ui.homeworks

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.semyqofu.exschool.R
import com.semyqofu.exschool.domain.DateUtils
import com.semyqofu.exschool.domain.Homework
import com.semyqofu.exschool.ui.DiaryUiState
import com.semyqofu.exschool.ui.HomeworkMode
import com.semyqofu.exschool.ui.components.DaySelector
import com.semyqofu.exschool.ui.components.DaySwipeContainer
import com.semyqofu.exschool.ui.components.EmptyStateCard
import com.semyqofu.exschool.ui.components.LocalAppHaptics
import com.semyqofu.exschool.ui.components.LocalFloatingBottomPadding
import com.semyqofu.exschool.ui.theme.Spacing

@Composable
fun HomeworksScreen(
    state: DiaryUiState,
    onSelectDate: (String) -> Unit,
    onSelectMode: (HomeworkMode) -> Unit,
    onToggleHideDone: () -> Unit,
    onToggleDone: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptics = LocalAppHaptics.current

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = Spacing.md)) {
            DaySelector(
                date = state.homeworkDate,
                onPrev = { onSelectDate(DateUtils.addDays(state.homeworkDate, -1)) },
                onNext = { onSelectDate(DateUtils.addDays(state.homeworkDate, 1)) },
                onDateSelected = onSelectDate,
            )
            Spacer(Modifier.height(Spacing.sm))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                FilterChip(
                    selected = state.hideDoneHomeworks,
                    onClick = {
                        haptics.tick()
                        onToggleHideDone()
                    },
                    label = { Text("Готовые", maxLines = 1) },
                    leadingIcon = if (state.hideDoneHomeworks) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else null,
                )
                FilterChip(
                    selected = state.homeworkMode == HomeworkMode.DUE,
                    onClick = {
                        haptics.tick()
                        onSelectMode(HomeworkMode.DUE)
                    },
                    label = { Text("На день", maxLines = 1) },
                )
                FilterChip(
                    selected = state.homeworkMode == HomeworkMode.ASSIGNED,
                    onClick = {
                        haptics.tick()
                        onSelectMode(HomeworkMode.ASSIGNED)
                    },
                    label = { Text("Задано", maxLines = 1) },
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        haptics.tick()
                        onSelectMode(HomeworkMode.DUE)
                        onSelectDate(DateUtils.defaultHomeworkDate())
                    },
                    label = {
                        Text(
                            if (DateUtils.defaultHomeworkDate() == DateUtils.addDays(DateUtils.today(), 1)) "Завтра" else "Пн",
                            maxLines = 1,
                        )
                    },
                )
            }
        }
        Spacer(Modifier.height(Spacing.xs))

        DaySwipeContainer(
            date = state.homeworkDate,
            onDateChange = onSelectDate,
            contentPadding = PaddingValues(horizontal = Spacing.md),
            modifier = Modifier.weight(1f),
        ) { shownDate ->
            val items = remember(state.snapshot.homeworks, shownDate, state.homeworkMode, state.hideDoneHomeworks) {
                state.homeworksFor(shownDate, state.homeworkMode, state.hideDoneHomeworks)
            }
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.isBootLoading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            LoadingIndicator()
                        }
                    }
                    items.isEmpty() -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(top = Spacing.lg, bottom = LocalFloatingBottomPadding.current),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            EmptyStateCard(
                                title = if (state.homeworkMode == HomeworkMode.DUE) {
                                    "На этот день ничего не задано, можешь прилечь отдохнуть"
                                } else {
                                    "В этот день ничего не задавали"
                                },
                                imageRes = R.drawable.img_homework_empty_pusheen,
                            )
                        }
                    }
                    else -> {
                        SelectionContainer {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(top = Spacing.xs, bottom = LocalFloatingBottomPadding.current),
                            ) {
                                items(
                                    items = items,
                                    key = { it.id },
                                    contentType = { "homework" },
                                ) { hw ->
                                    HomeworkCard(
                                        hw = hw,
                                        onToggleDone = {
                                            haptics.toggle(!hw.isDone)
                                            onToggleDone(hw.id)
                                        },
                                        onCopy = {
                                            haptics.click()
                                            val cm = context.getSystemService(android.content.ClipboardManager::class.java)
                                            cm?.setPrimaryClip(ClipData.newPlainText(hw.subject, hw.description))
                                            Toast.makeText(context, "Скопировано", Toast.LENGTH_SHORT).show()
                                        },
                                        onOpenAttachment = { url ->
                                            haptics.click()
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                            }
                                        },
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

/**
 * Material 3 Expressive Homework Card:
 * shape-morphing container & toggle badge, inset task surface, tonal due-date pill, and tonal copy action.
 */
@Composable
private fun HomeworkCard(
    hw: Homework,
    onToggleDone: () -> Unit,
    onCopy: () -> Unit,
    onOpenAttachment: (String) -> Unit,
) {
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.Dp>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val floatSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    val cardCorner by animateDpAsState(
        targetValue = if (hw.isDone) 30.dp else 22.dp,
        animationSpec = spatialSpec,
        label = "hwCardCorner",
    )
    val cardColor by animateColorAsState(
        targetValue = if (hw.isDone) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = effectsSpec,
        label = "hwCardColor",
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (hw.isDone) 0.78f else 1f,
        animationSpec = floatSpec,
        label = "hwCardAlpha",
    )
    val toggleCorner by animateDpAsState(
        targetValue = if (hw.isDone) 11.dp else 7.dp,
        animationSpec = spatialSpec,
        label = "hwToggleCorner",
    )
    val toggleColor by animateColorAsState(
        targetValue = if (hw.isDone) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        animationSpec = effectsSpec,
        label = "hwToggleColor",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (hw.isDone) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "hwCheckScale",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(cardAlpha),
        shape = RoundedCornerShape(cardCorner),
        color = cardColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleDone),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(22.dp),
                    shape = RoundedCornerShape(toggleCorner),
                    color = toggleColor,
                    border = if (hw.isDone) null else BorderStroke(
                        1.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = if (hw.isDone) "Выполнено" else "Отметить выполненным",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .size(14.dp)
                                .scale(checkScale),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = hw.subject,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (hw.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (hw.dueDate.isNotBlank()) {
                    Spacer(Modifier.width(Spacing.sm))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hw.isDone) {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = if (hw.isDone) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    ) {
                        Text(
                            text = "до ${DateUtils.formatShortRu(hw.dueDate).take(5)}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (hw.description.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = if (hw.isDone) {
                        MaterialTheme.colorScheme.surfaceContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    },
                ) {
                    Text(
                        text = hw.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hw.isDone) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (hw.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            if (hw.attachments.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    hw.attachments.forEach { att ->
                        AssistChip(
                            onClick = { onOpenAttachment(att.url) },
                            label = { Text(att.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_attachment),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (hw.assignedDate.isNotBlank()) {
                        MetaPill("Задано ${DateUtils.formatShortRu(hw.assignedDate).take(5)}")
                    }
                    if (hw.dueDate.isNotBlank()) {
                        MetaPill("Сдать ${DateUtils.formatShortRu(hw.dueDate).take(5)}")
                    }
                }
                if (hw.description.isNotBlank()) {
                    Spacer(Modifier.width(Spacing.sm))
                    FilledTonalIconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_copy),
                            contentDescription = "Копировать",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
