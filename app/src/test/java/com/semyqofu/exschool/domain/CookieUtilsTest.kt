package com.semyqofu.exschool.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class CookieUtilsTest {

    @Test
    fun `isAllowedLoginUrl strictly allows only https gosuslugi hosts`() {
        assertTrue(CookieUtils.isAllowedLoginUrl("https://www.gosuslugi.ru/school/marks"))
        assertTrue(CookieUtils.isAllowedLoginUrl("https://esia.gosuslugi.ru/login"))
        assertFalse(CookieUtils.isAllowedLoginUrl("http://www.gosuslugi.ru/school/marks"))
        assertFalse(CookieUtils.isAllowedLoginUrl("https://evil.example.com/gosuslugi.ru"))
        assertFalse(CookieUtils.isAllowedLoginUrl("https://notgosuslugi.ru"))
    }

    @Test
    fun `parse format and mergeSetCookies handle updates and deletions`() {
        val initial = "a=1; b=2"
        val merged = CookieUtils.mergeSetCookies(
            initial,
            listOf(
                "b=22; Path=/; Secure",
                "a=; Max-Age=0; Path=/",
                "c=3; Path=/",
            ),
        )
        assertEquals("b=22; c=3", merged)
        assertNull(CookieUtils.mergeSetCookies("b=22; c=3", listOf("b=22; Path=/")))
    }

    @Test
    fun `accTokenExpiresAtMs decodes JWT exp claim`() {
        val payload = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("""{"exp":1800000000}""".toByteArray(Charsets.UTF_8))
        val cookie = "acc_t=hdr.$payload.sig; other=1"
        assertEquals(1_800_000_000_000L, CookieUtils.accTokenExpiresAtMs(cookie))
        assertTrue(CookieUtils.isAccTokenExpiringSoon(cookie, nowMs = 1_799_999_500_000L))
        assertFalse(CookieUtils.isAccTokenExpiringSoon(cookie, nowMs = 1_799_000_000_000L))
    }

    @Test
    fun `formatPeriodLabel formats Russian school periods cleanly`() {
        assertEquals("1 пол.", CookieUtils.formatPeriodLabel("1 полугодие", "1"))
        assertEquals("2 четв.", CookieUtils.formatPeriodLabel("2 четверть", "2"))
        assertEquals("3 трим.", CookieUtils.formatPeriodLabel("3 триместр", "3"))
        assertEquals("1 мод.", CookieUtils.formatPeriodLabel("1 модуль", "1"))
    }

    @Test
    fun `normalizeWeight scales percent-like API weights down by 10`() {
        assertEquals(1.0, CookieUtils.normalizeWeight("10"), 0.0001)
        assertEquals(1.5, CookieUtils.normalizeWeight("15"), 0.0001)
        assertEquals(2.0, CookieUtils.normalizeWeight("20"), 0.0001)
        assertEquals(3.0, CookieUtils.normalizeWeight("30"), 0.0001)
        assertEquals(1.5, CookieUtils.normalizeWeight("1,5"), 0.0001)
        assertEquals(1.0, CookieUtils.normalizeWeight(null), 0.0001)
    }

    @Test
    fun `weightedAverage computes accurate weighted score`() {
        val marks = listOf(
            Mark("1", "s", "Алгебра", "5", 5.0, 2.0, "2026-12-01", "", "", "", ""),
            Mark("2", "s", "Алгебра", "4", 4.0, 1.0, "2026-12-02", "", "", "", ""),
        )
        assertEquals((10.0 + 4.0) / 3.0, CookieUtils.weightedAverage(marks) ?: 0.0, 0.0001)
    }
}
