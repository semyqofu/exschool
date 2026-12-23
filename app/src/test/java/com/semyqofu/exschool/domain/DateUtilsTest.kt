package com.semyqofu.exschool.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class DateUtilsTest {

    @Test
    fun `weekIntervalId computes ISO week and year boundaries`() {
        assertEquals("502026", DateUtils.weekIntervalId("2026-12-09"))
        assertEquals("012026", DateUtils.weekIntervalId("2025-12-31"))
        assertEquals("012026", DateUtils.weekIntervalId("2026-01-01"))
    }

    @Test
    fun `defaultHomeworkDate skips weekend to Monday`() {
        val friday = DateUtils.parseIso("2026-12-11")
        assertEquals("2026-12-14", DateUtils.defaultHomeworkDate(friday))

        val saturday = DateUtils.parseIso("2026-12-12")
        assertEquals("2026-12-14", DateUtils.defaultHomeworkDate(saturday))

        val monday = DateUtils.parseIso("2026-12-14")
        assertEquals("2026-12-15", DateUtils.defaultHomeworkDate(monday))
    }

    @Test
    fun `weekDays starts on Monday and ends on Sunday`() {
        val days = DateUtils.weekDays("2026-12-23") // Wednesday
        assertEquals(7, days.size)
        assertEquals("2026-12-21", days.first())
        assertEquals("2026-12-27", days.last())
        assertEquals(Calendar.MONDAY, DateUtils.parseIso(days.first()).get(Calendar.DAY_OF_WEEK))
    }

    @Test
    fun `relativeLabel handles today tomorrow yesterday and distant dates`() {
        assertEquals("Сегодня", DateUtils.relativeLabel("2026-12-23", "2026-12-23"))
        assertEquals("Завтра", DateUtils.relativeLabel("2026-12-24", "2026-12-23"))
        assertEquals("Вчера", DateUtils.relativeLabel("2026-12-22", "2026-12-23"))
        assertNull(DateUtils.relativeLabel("2026-12-30", "2026-12-23"))
    }

    @Test
    fun `daysBetween computes signed calendar day differences`() {
        assertEquals(0, DateUtils.daysBetween("2026-12-23", "2026-12-23"))
        assertEquals(5, DateUtils.daysBetween("2026-12-23", "2026-12-28"))
        assertEquals(-3, DateUtils.daysBetween("2026-12-23", "2026-12-20"))
        assertEquals(1, DateUtils.daysBetween("2026-12-31", "2027-01-01"))
    }

    @Test
    fun `extractTime handles space and T separators`() {
        assertEquals("08:30", DateUtils.extractTime("2026-12-23 08:30:00"))
        assertEquals("14:15", DateUtils.extractTime("2026-12-23T14:15:00Z"))
        assertEquals("", DateUtils.extractTime("invalid"))
    }

    @Test
    fun `buildAttendanceWeeks groups absences by week and sorts newest first`() {
        val sample = listOf(
            AttendanceLesson("1", "2026-12-16", "08:50", "09:30", "Алгебра", "Н", "Без причины", isUnexcused = true),
            AttendanceLesson("2", "2026-12-16", "08:00", "08:40", "Физика", "УП", "Болезнь", isUnexcused = false),
            AttendanceLesson("3", "2026-12-22", "10:40", "11:20", "История", "УП", "Справка", isUnexcused = false),
        )
        val weeks = DateUtils.buildAttendanceWeeks(sample)
        assertEquals(2, weeks.size)
        assertEquals("2026-12-21", weeks[0].startDate)
        assertEquals(1, weeks[0].totalLessons)
        assertEquals(0, weeks[0].unexcusedLessons)

        assertEquals("2026-12-14", weeks[1].startDate)
        assertEquals(2, weeks[1].totalLessons)
        assertEquals(1, weeks[1].unexcusedLessons)
        assertEquals("Физика", weeks[1].days[0].lessons[0].subject)
        assertEquals("Алгебра", weeks[1].days[0].lessons[1].subject)
    }
}
