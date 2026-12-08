package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.local.TopicIconKeys

@Immutable
data class TopicVisualStyle(
    val icon: ImageVector,
    val lightAccent: Color,
    val lightContainer: Color,
    val darkAccent: Color,
    val darkContainer: Color
) {
    fun accent(isDark: Boolean): Color = if (isDark) darkAccent else lightAccent
    fun container(isDark: Boolean): Color = if (isDark) darkContainer else lightContainer
}

object TopicVisuals {
    val presets: Map<String, TopicVisualStyle> = mapOf(
        TopicIconKeys.GENERAL to TopicVisualStyle(
            icon = Icons.Rounded.AutoAwesome,
            lightAccent = Color(0xFF4B3FC7),
            lightContainer = Color(0xFFE8E4FF),
            darkAccent = Color(0xFFC7BFFF),
            darkContainer = Color(0xFF322A73)
        ),
        TopicIconKeys.SCIENCE to TopicVisualStyle(
            icon = Icons.Rounded.Science,
            lightAccent = Color(0xFF006B61),
            lightContainer = Color(0xFFC5F2EA),
            darkAccent = Color(0xFF6DDAC9),
            darkContainer = Color(0xFF0F443E)
        ),
        TopicIconKeys.TECH to TopicVisualStyle(
            icon = Icons.Rounded.Memory,
            lightAccent = Color(0xFF1D5FD6),
            lightContainer = Color(0xFFDCE8FF),
            darkAccent = Color(0xFF99BFFF),
            darkContainer = Color(0xFF16356B)
        ),
        TopicIconKeys.MATH to TopicVisualStyle(
            icon = Icons.Rounded.Calculate,
            lightAccent = Color(0xFF994E00),
            lightContainer = Color(0xFFFFE5CC),
            darkAccent = Color(0xFFFFB86B),
            darkContainer = Color(0xFF552D06)
        ),
        TopicIconKeys.HISTORY to TopicVisualStyle(
            icon = Icons.Rounded.AccountBalance,
            lightAccent = Color(0xFFB32645),
            lightContainer = Color(0xFFFFDCE4),
            darkAccent = Color(0xFFFF9FB2),
            darkContainer = Color(0xFF5A1627)
        ),
        TopicIconKeys.GEOGRAPHY to TopicVisualStyle(
            icon = Icons.Rounded.Public,
            lightAccent = Color(0xFF1B7340),
            lightContainer = Color(0xFFD3F3DF),
            darkAccent = Color(0xFF7BE0A3),
            darkContainer = Color(0xFF124628)
        )
    )

    private val fallback = TopicVisualStyle(
        icon = Icons.Rounded.Category,
        lightAccent = Color(0xFF5B48C8),
        lightContainer = Color(0xFFEAE6FF),
        darkAccent = Color(0xFFC7BFFF),
        darkContainer = Color(0xFF352C6D)
    )

    fun resolve(iconKey: String): TopicVisualStyle = presets[iconKey] ?: fallback
}
