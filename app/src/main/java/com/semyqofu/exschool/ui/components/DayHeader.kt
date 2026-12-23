@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.semyqofu.exschool.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.semyqofu.exschool.R
import com.semyqofu.exschool.domain.DateUtils
import com.semyqofu.exschool.ui.theme.Spacing
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlin.math.abs

/**
 * M3E Day selector pill with spring animated date transitions and modal DatePicker.
 */
@Composable
fun DaySelector(
    date: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    val haptics = LocalAppHaptics.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    haptics.tick()
                    onPrev()
                },
            ) {
                Icon(painterResource(R.drawable.ic_chevron_left), contentDescription = "Предыдущий день")
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.large)
                    .clickable {
                        haptics.click()
                        showPicker = true
                    }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = date,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        val slide = motion.defaultSpatialSpec<IntOffset>()
                        val fade = motion.slowEffectsSpec<Float>()
                        (
                            slideInHorizontally(slide) { w -> (if (forward) w else -w) / 4 } +
                                fadeIn(fade)
                        ) togetherWith (
                            slideOutHorizontally(slide) { w -> (if (forward) -w else w) / 4 } +
                                fadeOut(fade)
                        )
                    },
                    label = "dayHeaderLabel",
                ) { shown ->
                    val rel = DateUtils.relativeLabel(shown)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = DateUtils.formatDayTitle(shown),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                        if (rel != null) {
                            Text(
                                text = rel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
            IconButton(
                onClick = {
                    haptics.tick()
                    onNext()
                },
            ) {
                Icon(painterResource(R.drawable.ic_chevron_right), contentDescription = "Следующий день")
            }
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.isoToUtcMillis(date),
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.click()
                        pickerState.selectedDateMillis?.let { ms ->
                            onDateSelected(DateUtils.utcMillisToIso(ms))
                        }
                        showPicker = false
                    },
                ) { Text("Выбрать") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptics.click()
                        showPicker = false
                    },
                ) { Text("Отмена") }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

private const val DAY_PAGER_COUNT = 2001
private const val DAY_PAGER_ORIGIN = 1000

/**
 * Interactive HorizontalPager where adjacent days are visibly dragged side-by-side
 * immediately from the very first pixel of a swipe.
 */
@Composable
fun DaySwipeContainer(
    date: String,
    onDateChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable (shownDate: String) -> Unit,
) {
    val haptics by rememberUpdatedState(LocalAppHaptics.current)
    val motion = MaterialTheme.motionScheme
    val originIso = remember { DateUtils.today() }
    val latestDate by rememberUpdatedState(date)
    val latestOnDateChange by rememberUpdatedState(onDateChange)

    fun dateForPage(page: Int): String = DateUtils.addDays(originIso, page - DAY_PAGER_ORIGIN)
    fun pageForDate(iso: String): Int =
        (DAY_PAGER_ORIGIN + DateUtils.daysBetween(originIso, iso)).coerceIn(0, DAY_PAGER_COUNT - 1)

    val pagerState = rememberPagerState(
        initialPage = pageForDate(date),
        pageCount = { DAY_PAGER_COUNT },
    )

    // Pager swipe -> update selected date live + subtle haptic tick (when enabled).
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .drop(1)
            .collect { page ->
                val newDate = dateForPage(page)
                if (newDate != latestDate) {
                    haptics.tick()
                    latestOnDateChange(newDate)
                }
            }
    }

    // External date change (week chip, < / >, DatePicker) -> animate pager smoothly.
    LaunchedEffect(date) {
        val target = pageForDate(date)
        if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
            if (abs(target - pagerState.currentPage) <= 3) {
                pagerState.animateScrollToPage(
                    page = target,
                    animationSpec = motion.defaultSpatialSpec(),
                )
            } else {
                pagerState.scrollToPage(target)
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        pageSpacing = Spacing.md,
        contentPadding = contentPadding,
        modifier = modifier,
    ) { page ->
        Box(modifier = Modifier.fillMaxSize()) {
            content(dateForPage(page))
        }
    }
}
