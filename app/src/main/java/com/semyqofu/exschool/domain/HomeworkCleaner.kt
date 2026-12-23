package com.semyqofu.exschool.domain

import java.util.Locale

/**
 * Smart duplicate-text cleaner for teacher copy-paste mistakes in homework descriptions
 * (doubled/tripled blocks, glued copies without spaces, repeated consecutive lines/paragraphs).
 */
object HomeworkCleaner {

    fun clean(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.length < 8) return trimmed

        // 1. Multi-line block repeated 2-4 times.
        val rawLines = trimmed.lines()
        val nonEmptyIdx = rawLines.indices.filter { rawLines[it].isNotBlank() }
        if (nonEmptyIdx.size >= 2) {
            for (k in listOf(2, 3, 4)) {
                if (nonEmptyIdx.size % k == 0) {
                    val unit = nonEmptyIdx.size / k
                    val first = (0 until unit).map { normalize(rawLines[nonEmptyIdx[it]]) }
                    val repeated = first.joinToString("\n").length >= 8 && (1 until k).all { chunk ->
                        (0 until unit).all { offset ->
                            normalize(rawLines[nonEmptyIdx[chunk * unit + offset]]) == first[offset]
                        }
                    }
                    if (repeated) {
                        return rawLines.subList(0, nonEmptyIdx[unit - 1] + 1).joinToString("\n").trim()
                    }
                }
            }
        }

        // 2. Repeated token sequence (space or newline separated).
        val tokens = Regex("\\S+").findAll(trimmed).toList()
        if (tokens.size >= 4 || (tokens.size >= 2 && trimmed.length >= 12)) {
            for (k in listOf(2, 3, 4)) {
                if (tokens.size % k == 0) {
                    val unit = tokens.size / k
                    val firstLen = tokens[unit - 1].range.last - tokens[0].range.first + 1
                    if (firstLen < 8) continue
                    val repeated = (1 until k).all { chunk ->
                        (0 until unit).all { offset ->
                            val isEdge = offset == unit - 1
                            normalizeToken(tokens[offset].value, isEdge) ==
                                normalizeToken(tokens[chunk * unit + offset].value, isEdge)
                        }
                    }
                    if (repeated) {
                        return trimmed.substring(0, tokens[unit - 1].range.last + 1).trim()
                    }
                }
            }
        }

        // 3. Glued duplicate without whitespace separator (e.g. "...задач.Прочитать...").
        val collapsed = trimmed.replace(Regex("\\s+"), " ")
        if (collapsed.length >= 16) {
            for (k in listOf(2, 3)) {
                if (collapsed.length % k == 0) {
                    val unit = collapsed.length / k
                    val first = collapsed.substring(0, unit)
                    val repeated = (1 until k).all { chunk ->
                        collapsed.substring(chunk * unit, (chunk + 1) * unit).equals(first, ignoreCase = true)
                    }
                    if (repeated) return first.trim()
                }
            }
        }

        // 4. Consecutive identical paragraphs and long lines.
        val paragraphs = trimmed.split(Regex("\\n\\s*\\n+"))
        val dedupedParagraphs = if (paragraphs.size >= 2) {
            val kept = mutableListOf<String>()
            var prev: String? = null
            for (p in paragraphs) {
                val c = p.trim()
                if (c.isEmpty()) continue
                val norm = normalize(c)
                if (norm.length >= 12 && norm == prev) continue
                kept.add(c)
                prev = norm
            }
            kept.joinToString("\n\n")
        } else {
            trimmed
        }

        val lines = dedupedParagraphs.lines()
        if (lines.size >= 2) {
            val keptLines = mutableListOf<String>()
            var prev: String? = null
            for (line in lines) {
                if (line.isBlank()) {
                    keptLines.add(line)
                    continue
                }
                val norm = normalize(line)
                if (norm.length >= 12 && norm == prev) continue
                keptLines.add(line)
                prev = norm
            }
            return keptLines.joinToString("\n").trim()
        }
        return dedupedParagraphs.trim()
    }

    private fun normalize(s: String): String =
        s.lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), " ")
            .trim()
            .trimEnd('.', ',', ';', ':', '!', '?')

    private fun normalizeToken(token: String, stripTrailingPunct: Boolean): String {
        val lower = token.lowercase(Locale.ROOT)
        return if (stripTrailingPunct) lower.trimEnd('.', ',', ';', ':', '!', '?') else lower
    }
}
