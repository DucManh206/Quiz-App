package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

@Immutable
data class AccentPalette(
    val key: String,
    val label: String,
    val lightAccent: Color,
    val lightContainer: Color,
    val darkAccent: Color,
    val darkContainer: Color
) {
    fun accent(isDark: Boolean): Color = if (isDark) darkAccent else lightAccent
    fun container(isDark: Boolean): Color = if (isDark) darkContainer else lightContainer
}

@Immutable
data class IconOption(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val defaultColorKey: String
)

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

object CategoryColorPalettes {
    val all: List<AccentPalette> = listOf(
        AccentPalette(
            key = "indigo",
            label = "Indigo",
            lightAccent = Color(0xFF4B3FC7),
            lightContainer = Color(0xFFE8E4FF),
            darkAccent = Color(0xFFC7BFFF),
            darkContainer = Color(0xFF322A73)
        ),
        AccentPalette(
            key = "teal",
            label = "Teal",
            lightAccent = Color(0xFF006B61),
            lightContainer = Color(0xFFC5F2EA),
            darkAccent = Color(0xFF6DDAC9),
            darkContainer = Color(0xFF0F443E)
        ),
        AccentPalette(
            key = "cobalt",
            label = "Cobalt",
            lightAccent = Color(0xFF1D5FD6),
            lightContainer = Color(0xFFDCE8FF),
            darkAccent = Color(0xFF99BFFF),
            darkContainer = Color(0xFF16356B)
        ),
        AccentPalette(
            key = "amber",
            label = "Amber",
            lightAccent = Color(0xFF994E00),
            lightContainer = Color(0xFFFFE5CC),
            darkAccent = Color(0xFFFFB86B),
            darkContainer = Color(0xFF552D06)
        ),
        AccentPalette(
            key = "crimson",
            label = "Crimson",
            lightAccent = Color(0xFFB32645),
            lightContainer = Color(0xFFFFDCE4),
            darkAccent = Color(0xFFFF9FB2),
            darkContainer = Color(0xFF5A1627)
        ),
        AccentPalette(
            key = "forest",
            label = "Forest",
            lightAccent = Color(0xFF1B7340),
            lightContainer = Color(0xFFD3F3DF),
            darkAccent = Color(0xFF7BE0A3),
            darkContainer = Color(0xFF124628)
        )
    )

    private val byKey = all.associateBy { it.key }

    fun resolve(colorKey: String): AccentPalette = byKey[colorKey] ?: all.first()
}

object TopicVisuals {
    val iconOptions: List<IconOption> = listOf(
        IconOption("general", "Tổng hợp", Icons.Rounded.AutoAwesome, "indigo"),
        IconOption("science", "Khoa học", Icons.Rounded.Science, "teal"),
        IconOption("tech", "Công nghệ", Icons.Rounded.Memory, "cobalt"),
        IconOption("math", "Toán học", Icons.Rounded.Calculate, "amber"),
        IconOption("history", "Lịch sử", Icons.Rounded.AccountBalance, "crimson"),
        IconOption("geography", "Địa lý", Icons.Rounded.Public, "forest"),
        IconOption("book", "Học tập", Icons.Rounded.MenuBook, "indigo"),
        IconOption("star", "Yêu thích", Icons.Rounded.Star, "amber"),
        IconOption("school", "Ôn thi", Icons.Rounded.School, "cobalt")
    )

    private val iconMap = iconOptions.associateBy { it.key }

    fun resolveIcon(iconKey: String): ImageVector =
        iconMap[iconKey]?.icon ?: Icons.Rounded.Category

    fun resolve(iconKey: String, colorKeyOverride: String? = null): TopicVisualStyle {
        val option = iconMap[iconKey]
        val palette = CategoryColorPalettes.resolve(colorKeyOverride ?: option?.defaultColorKey ?: "indigo")
        return TopicVisualStyle(
            icon = option?.icon ?: Icons.Rounded.Category,
            lightAccent = palette.lightAccent,
            lightContainer = palette.lightContainer,
            darkAccent = palette.darkAccent,
            darkContainer = palette.darkContainer
        )
    }

    fun inferKeyForName(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("tổng hợp") -> "general"
            lower.contains("khoa học") || lower.contains("tự nhiên") -> "science"
            lower.contains("công nghệ") || lower.contains("lập trình") -> "tech"
            lower.contains("toán") -> "math"
            lower.contains("lịch sử") || lower.contains("xã hội") -> "history"
            lower.contains("địa lý") -> "geography"
            lower.contains("văn") || lower.contains("sách") || lower.contains("tiếng") -> "book"
            lower.contains("thi") || lower.contains("ôn") -> "school"
            else -> "star"
        }
    }
}
