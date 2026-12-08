package com.example.core

import java.text.Normalizer
import java.util.Locale

object TextNormalizer {
    private val vietnameseLocale: Locale = Locale.forLanguageTag("vi-VN")

    fun normalizeText(raw: String): String =
        Normalizer.normalize(raw.trim(), Normalizer.Form.NFC)

    fun normalizeKey(raw: String): String =
        normalizeText(raw).lowercase(vietnameseLocale)
}
