package com.example.data.local

import com.example.core.TextNormalizer

object TopicIconKeys {
    const val GENERAL = "general"
    const val SCIENCE = "science"
    const val TECH = "tech"
    const val MATH = "math"
    const val HISTORY = "history"
    const val GEOGRAPHY = "geography"
    const val CUSTOM = "custom"

    fun inferFromName(name: String): String {
        val normalized = TextNormalizer.normalizeKey(name)
        return when {
            normalized.contains("tổng hợp") -> GENERAL
            normalized.contains("khoa học") -> SCIENCE
            normalized.contains("công nghệ") || normalized.contains("lập trình") -> TECH
            normalized.contains("toán") -> MATH
            normalized.contains("lịch sử") -> HISTORY
            normalized.contains("địa lý") -> GEOGRAPHY
            else -> CUSTOM
        }
    }
}
