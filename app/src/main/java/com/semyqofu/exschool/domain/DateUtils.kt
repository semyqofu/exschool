package com.semyqofu.exschool.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** Pure JVM ISO-8601 date and week interval helpers for Моя школа (`WWYYYY`). */
object DateUtils {

    private val RU_LOCALE = Locale.forLanguageTag("ru-RU")

    fun today(): String = formatIso(Calendar.getInstance())

    fun defaultHomeworkDate(now: Calendar = Calendar.getInstance()): String {
        val dow = now.get(Calendar.DAY_OF_WEEK)
        val delta = when (dow) {
            Calendar.FRIDAY -> 3
            Calendar.SATURDAY -> 2
            else -> 1
        }
        return addDays(formatIso(now), delta)
    }

    fun parseIso(iso: String): Calendar {
        val parts = iso.take(10).split('-')
        val cal = Calendar.getInstance()
        cal.clear()
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: 2026
            val m = (parts[1].toIntOrNull() ?: 1) - 1
            val d = parts[2].toIntOrNull() ?: 1
            cal.set(y, m, d, 12, 0, 0)
        }
        return cal
    }

    fun formatIso(cal: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )

    fun addDays(iso: String, days: Int): String {
        val cal = parseIso(iso)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return formatIso(cal)
    }

    /** Signed calendar day difference (`toIso - fromIso`), computed in UTC to avoid DST off-by-one. */
    fun daysBetween(fromIso: String, toIso: String): Int {
        val diffMs = isoToUtcMillis(toIso) - isoToUtcMillis(fromIso)
        return (diffMs / 86_400_000L).toInt()
    }

    fun utcMillisToIso(millis: Long): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        return formatIso(cal)
    }

    fun isoToUtcMillis(iso: String): Long {
        val parts = iso.take(10).split('-')
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        if (parts.size == 3) {
            cal.set(
                parts[0].toIntOrNull() ?: 2026,
                (parts[1].toIntOrNull() ?: 1) - 1,
                parts[2].toIntOrNull() ?: 1,
                0,
                0,
                0,
            )
        }
        return cal.timeInMillis
    }

    /** ISO-8601 week interval ID (`WWYYYY`), e.g. `2026-12-09` -> `502026`. */
    fun weekIntervalId(iso: String): String {
        val cal = parseIso(iso)
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.minimalDaysInFirstWeek = 4
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val month = cal.get(Calendar.MONTH)
        val year = cal.get(Calendar.YEAR)
        val weekYear = when {
            month == Calendar.JANUARY && week >= 52 -> year - 1
            month == Calendar.DECEMBER && week == 1 -> year + 1
            else -> year
        }
        return String.format(Locale.US, "%02d%04d", week, weekYear)
    }

    fun weekIntervalsForRange(fromIso: String, toIso: String): List<String> {
        val start = addDays(fromIso, -7)
        val end = addDays(toIso, 7)
        val out = LinkedHashSet<String>()
        var cursor = start
        var guard = 0
        while (cursor <= end && guard < 120) {
            out.add(weekIntervalId(cursor))
            cursor = addDays(cursor, 7)
            guard++
        }
        out.add(weekIntervalId(end))
        return out.toList()
    }

    fun schoolYearIntervals(todayIso: String = today()): List<String> {
        val year = todayIso.take(4).toIntOrNull() ?: 2026
        val month = todayIso.drop(5).take(2).toIntOrNull() ?: 9
        val startIso = if (month >= 8) "$year-08-25" else "${year - 1}-08-25"
        val endIso = addDays(todayIso, 7)
        return weekIntervalsForRange(startIso, endIso)
    }

    fun weekDays(iso: String): List<String> {
        val weekday = parseIso(iso).get(Calendar.DAY_OF_WEEK)
        val monday = addDays(iso, -((weekday + 5) % 7))
        return (0..6).map { addDays(monday, it) }
    }

    fun extractTime(datetime: String?): String {
        val text = datetime?.trim().orEmpty()
        return if (text.length >= 16 && (text[10] == ' ' || text[10] == 'T')) text.substring(11, 16) else ""
    }

    fun formatShortRu(iso: String): String {
        if (iso.length < 10) return iso
        return "${iso.substring(8, 10)}.${iso.substring(5, 7)}.${iso.substring(0, 4)}"
    }

    fun formatDayTitle(iso: String): String {
        val fmt = SimpleDateFormat("EEEE, d MMMM", RU_LOCALE)
        return fmt.format(parseIso(iso).time)
    }

    fun formatChipDay(iso: String): String {
        val fmt = SimpleDateFormat("EE d", RU_LOCALE)
        return fmt.format(parseIso(iso).time)
    }

    fun formatWeekRange(startIso: String, endIso: String): String {
        val fmt = SimpleDateFormat("d MMM", RU_LOCALE)
        val s = fmt.format(parseIso(startIso).time).trimEnd('.')
        val e = fmt.format(parseIso(endIso).time).trimEnd('.')
        return "$s – $e"
    }

    fun buildAttendanceWeeks(absences: List<AttendanceLesson>): List<AttendanceWeek> {
        if (absences.isEmpty()) return emptyList()
        return absences
            .distinctBy { it.id }
            .groupBy { weekIntervalId(it.date) }
            .map { (weekId, weekItems) ->
                val sample = weekItems.first().date
                val span = weekDays(sample)
                val days = weekItems
                    .groupBy { it.date }
                    .entries
                    .sortedByDescending { it.key }
                    .map { (day, lessons) ->
                        val sorted = lessons.sortedBy { it.beginTime }
                        AttendanceDay(
                            date = day,
                            lessons = sorted,
                            hasUnexcused = sorted.any { it.isUnexcused },
                        )
                    }
                AttendanceWeek(
                    weekId = weekId,
                    startDate = span.first(),
                    endDate = span.last(),
                    days = days,
                    totalLessons = weekItems.size,
                    unexcusedLessons = weekItems.count { it.isUnexcused },
                )
            }
            .sortedByDescending { it.startDate }
    }

    fun relativeLabel(iso: String, todayIso: String = today()): String? = when (iso) {
        todayIso -> "Сегодня"
        addDays(todayIso, 1) -> "Завтра"
        addDays(todayIso, -1) -> "Вчера"
        addDays(todayIso, 2) -> "Послезавтра"
        else -> null
    }
}
