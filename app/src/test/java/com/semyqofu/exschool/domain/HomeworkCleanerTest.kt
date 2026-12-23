package com.semyqofu.exschool.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeworkCleanerTest {

    @Test
    fun `cleans doubled physics copy-paste`() {
        val single = "Прочитать § 40, 41, 43, 44. Повторить записи в тетради. Выучить формулы: " +
            "5.2, 5.3, 5.4, 5.5 (из § 40); 5.10, 5.11 (из § 41); 5.14, 5.17 (из § 43); " +
            "5.20, 5.21 и 5.22 (из § 44). Решить задачи: С1 на стр. 139 учебника и № 353, 357, 393 из сборника задач."
        assertEquals(single, HomeworkCleaner.clean("$single $single"))
    }

    @Test
    fun `cleans tripled and glued copies`() {
        val single = "Подготовить сообщение по истории § 12."
        assertEquals(single, HomeworkCleaner.clean("$single $single $single"))
        assertEquals("Прочитать § 40.", HomeworkCleaner.clean("Прочитать § 40.Прочитать § 40."))
    }

    @Test
    fun `cleans multiline repeated block and trailing punctuation mismatch`() {
        assertEquals("Строка 1\nСтрока 2", HomeworkCleaner.clean("Строка 1\nСтрока 2\nСтрока 1\nСтрока 2"))
        assertEquals("Решить № 512 и № 514.", HomeworkCleaner.clean("Решить № 512 и № 514. Решить № 512 и № 514"))
    }

    @Test
    fun `preserves non-duplicated and short text`() {
        val multi = "Повторить обязанности граждан РФ\nПовторить основные определения"
        assertEquals(multi, HomeworkCleaner.clean(multi))
        assertEquals("№ 5, 5", HomeworkCleaner.clean("№ 5, 5"))
    }
}
