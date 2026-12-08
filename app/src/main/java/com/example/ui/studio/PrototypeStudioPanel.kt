package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.state.AppScreen
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkError
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkPrimaryContainer
import com.example.ui.theme.DarkSecondary
import com.example.ui.theme.DarkSuccess
import com.example.ui.theme.DarkSuccessContainer
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DarkWarning
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightError
import com.example.ui.theme.LightPrimary
import com.example.ui.theme.LightPrimaryContainer
import com.example.ui.theme.LightSecondary
import com.example.ui.theme.LightSecondaryContainer
import com.example.ui.theme.LightSuccess
import com.example.ui.theme.LightSuccessContainer
import com.example.ui.theme.LightSurface
import com.example.ui.theme.LightSurfaceVariant
import com.example.ui.theme.LightTertiary
import com.example.ui.theme.LightWarning

@Composable
fun PrototypeStudioContent(
    state: QuizArenaUiState,
    initialTab: Int = 0,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSwitchToPlayer: () -> Unit,
    onSwitchToAdmin: () -> Unit,
    onJumpToScreen: (AppScreen) -> Unit,
    onTriggerLoginError: () -> Unit,
    onTriggerRegisterSuccess: () -> Unit,
    onTriggerLowTime: () -> Unit,
    onTriggerSaveError: () -> Unit,
    onTriggerEmptyHistory: () -> Unit,
    onTriggerZeroQuestionTopic: () -> Unit,
    onTriggerLoadError: () -> Unit,
    onTriggerConfirmDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = modifier.fillMaxWidth()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("studio_tab_controls"),
                text = { Text("Điều khiển", style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("studio_tab_specs"),
                text = { Text("Design Specs", style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedTab == 0) {
                PrototypeControlsTab(
                    state = state,
                    onToggleDarkTheme = onToggleDarkTheme,
                    onSwitchToPlayer = onSwitchToPlayer,
                    onSwitchToAdmin = onSwitchToAdmin,
                    onJumpToScreen = onJumpToScreen,
                    onTriggerLoginError = onTriggerLoginError,
                    onTriggerRegisterSuccess = onTriggerRegisterSuccess,
                    onTriggerLowTime = onTriggerLowTime,
                    onTriggerSaveError = onTriggerSaveError,
                    onTriggerEmptyHistory = onTriggerEmptyHistory,
                    onTriggerZeroQuestionTopic = onTriggerZeroQuestionTopic,
                    onTriggerLoadError = onTriggerLoadError,
                    onTriggerConfirmDialog = onTriggerConfirmDialog
                )
            } else {
                DesignSpecsTab()
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrototypeControlsTab(
    state: QuizArenaUiState,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSwitchToPlayer: () -> Unit,
    onSwitchToAdmin: () -> Unit,
    onJumpToScreen: (AppScreen) -> Unit,
    onTriggerLoginError: () -> Unit,
    onTriggerRegisterSuccess: () -> Unit,
    onTriggerLowTime: () -> Unit,
    onTriggerSaveError: () -> Unit,
    onTriggerEmptyHistory: () -> Unit,
    onTriggerZeroQuestionTopic: () -> Unit,
    onTriggerLoadError: () -> Unit,
    onTriggerConfirmDialog: () -> Unit
) {
    // 1. Light / Dark Mode
    SpecSectionTitle("Giao diện (Light / Dark Mode)")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(
            selected = !state.isDarkTheme,
            onClick = { onToggleDarkTheme(false) },
            modifier = Modifier
                .weight(1f)
                .testTag("studio_light_mode"),
            label = { Text("Light Mode") },
            leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) }
        )
        FilterChip(
            selected = state.isDarkTheme,
            onClick = { onToggleDarkTheme(true) },
            modifier = Modifier
                .weight(1f)
                .testTag("studio_dark_mode"),
            label = { Text("Dark Mode") },
            leadingIcon = { Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) }
        )
    }

    // 2. Role Switch
    SpecSectionTitle("Chuyển nhanh vai trò")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(
            selected = !state.isCurrentUserAdmin && state.currentUser != null,
            onClick = onSwitchToPlayer,
            modifier = Modifier
                .weight(1f)
                .testTag("studio_role_player"),
            label = { Text("Người chơi (MinhAnh)") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(16.dp)) }
        )
        FilterChip(
            selected = state.isCurrentUserAdmin,
            onClick = onSwitchToAdmin,
            modifier = Modifier
                .weight(1f)
                .testTag("studio_role_admin"),
            label = { Text("Admin (Quản trị)") },
            leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp)) }
        )
    }

    // 3. Jump to any of 11 screens
    SpecSectionTitle("Phân hệ Người chơi (7 màn hình)")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppScreen.entries.filter { !it.isAdmin }.forEach { screen ->
            FilterChip(
                selected = state.currentScreen == screen,
                onClick = { onJumpToScreen(screen) },
                modifier = Modifier.testTag("studio_jump_${screen.indexNumber}"),
                label = { Text("${screen.indexNumber}. ${screen.label}") }
            )
        }
    }

    SpecSectionTitle("Phân hệ Quản trị viên — Admin (4 màn hình)")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppScreen.entries.filter { it.isAdmin }.forEach { screen ->
            FilterChip(
                selected = state.currentScreen == screen,
                onClick = { onJumpToScreen(screen) },
                modifier = Modifier.testTag("studio_jump_${screen.indexNumber}"),
                label = { Text("${screen.indexNumber}. ${screen.label}") }
            )
        }
    }

    // 4. Special test states
    SpecSectionTitle("Bật thử trạng thái đặc biệt")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AssistChip(onClick = onTriggerLoginError, label = { Text("Lỗi đăng nhập") })
        AssistChip(onClick = onTriggerRegisterSuccess, label = { Text("Vừa đăng ký xong") })
        AssistChip(onClick = onTriggerLowTime, label = { Text("Sắp hết giờ ≤ 5s") })
        AssistChip(onClick = onTriggerSaveError, label = { Text("Lỗi lưu kết quả") })
        AssistChip(onClick = onTriggerEmptyHistory, label = { Text("Lịch sử rỗng") })
        AssistChip(onClick = onTriggerZeroQuestionTopic, label = { Text("Chủ đề 0 câu hỏi") })
        AssistChip(onClick = onTriggerLoadError, label = { Text("Lỗi tải chủ đề") })
        AssistChip(onClick = onTriggerConfirmDialog, label = { Text("Hộp thoại xác nhận") })
    }
}

private data class ColorTokenSpec(
    val role: String,
    val lightHex: String,
    val lightColor: Color,
    val darkHex: String,
    val darkColor: Color
)

@Composable
private fun DesignSpecsTab() {
    val colorSpecs = remember {
        listOf(
            ColorTokenSpec("Primary", "#4B3FC7", LightPrimary, "#C7BFFF", DarkPrimary),
            ColorTokenSpec("PrimaryContainer", "#E8E4FF", LightPrimaryContainer, "#392E8C", DarkPrimaryContainer),
            ColorTokenSpec("Secondary", "#006B61", LightSecondary, "#6DDAC9", DarkSecondary),
            ColorTokenSpec("SecondaryContainer", "#C5F2EA", LightSecondaryContainer, "#005048", Color(0xFF005048)),
            ColorTokenSpec("Tertiary", "#8A4B00", LightTertiary, "#FFB86B", DarkWarning),
            ColorTokenSpec("Background", "#F6F6FC", LightBackground, "#11101C", DarkBackground),
            ColorTokenSpec("Surface", "#FFFFFF", LightSurface, "#1A1927", DarkSurface),
            ColorTokenSpec("SurfaceVariant", "#ECEBF5", LightSurfaceVariant, "#272638", DarkSurfaceVariant),
            ColorTokenSpec("Error", "#BA1A1A", LightError, "#FFB4AB", DarkError),
            ColorTokenSpec("Success", "#0E6F4E", LightSuccess, "#66DBA9", DarkSuccess),
            ColorTokenSpec("SuccessContainer", "#D2F5E5", LightSuccessContainer, "#0B5339", DarkSuccessContainer),
            ColorTokenSpec("Warning", "#994E00", LightWarning, "#FFB86B", DarkWarning)
        )
    }

    // 1. Color Palette
    SpecSectionTitle("1. Bảng màu Material 3 (Light / Dark Hex)")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            colorSpecs.forEachIndexed { idx, spec ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = spec.role,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1.25f)
                    )
                    SwatchChip(hex = spec.lightHex, color = spec.lightColor, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    SwatchChip(hex = spec.darkHex, color = spec.darkColor, modifier = Modifier.weight(1f))
                }
                if (idx < colorSpecs.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }

    // 2. Typography Scale
    SpecSectionTitle("2. Typography Scale (Be Vietnam Pro & JetBrains Mono)")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TypeSpecRow("displayMedium", "40sp / 46sp • ExtraBold (Điểm %)", MaterialTheme.typography.displayMedium)
            TypeSpecRow("headlineMedium", "24sp / 32sp • Bold (Tiêu đề màn)", MaterialTheme.typography.headlineMedium)
            TypeSpecRow("titleLarge", "18sp / 26sp • Bold (Câu hỏi)", MaterialTheme.typography.titleLarge)
            TypeSpecRow("titleMedium", "16sp / 22sp • SemiBold (Thẻ chủ đề)", MaterialTheme.typography.titleMedium)
            TypeSpecRow("bodyMedium", "14sp / 20sp • Regular (Nội dung)", MaterialTheme.typography.bodyMedium)
            TypeSpecRow("labelSmall", "11sp / 14sp • Bold +0.8sp (Kicker/Badge)", MaterialTheme.typography.labelSmall)
        }
    }

    // 3. Corner Radius
    SpecSectionTitle("3. Bo góc (RoundedCornerShape)")
    val radii = listOf(
        "extraSmall • 8.dp" to 8.dp,
        "small • 12.dp" to 12.dp,
        "medium • 16.dp" to 16.dp,
        "large • 22.dp" to 22.dp,
        "extraLarge • 28.dp" to 28.dp
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            radii.forEach { (label, radius) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 28.dp)
                            .clip(RoundedCornerShape(radius))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(radius))
                    )
                }
            }
        }
    }

    // 4. Spacing Grid
    SpecSectionTitle("4. Hệ thống khoảng cách (8.dp Grid)")
    val spacings: List<Pair<String, Dp>> = listOf(
        "xxs" to 4.dp,
        "xs" to 8.dp,
        "sm" to 12.dp,
        "md" to 16.dp,
        "lg" to 20.dp,
        "xl" to 24.dp,
        "xxl" to 32.dp
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            spacings.forEach { (name, dpVal) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$name (${dpVal.value.toInt()}dp)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(96.dp)
                    )
                    Box(
                        modifier = Modifier
                            .height(10.dp)
                            .width(dpVal * 4)
                            .clip(RoundedCornerShape(999.dp))
                            .background(MaterialTheme.colorScheme.secondary)
                    )
                }
            }
        }
    }

    // 5. Shared Components
    SpecSectionTitle("5. Thành phần Compose dùng chung")
    val components = listOf(
        "QuizArenaLogoMark" to "Huy hiệu logo chữ Q chuyển sắc Indigo → Teal",
        "TopicIconBadge" to "Biểu tượng vector đặc trưng + màu nhấn riêng cho 6 chủ đề",
        "RoleBadge" to "Nhãn vai trò ADMIN (Primary) & NGƯỜI CHƠI (Secondary)",
        "RoundedSearchBar" to "Ô tìm kiếm bo tròn 28.dp kèm icon kính lúp và nút X",
        "StatBadgePill" to "Huy hiệu điểm % / cúp / cảnh báo 0 câu hỏi",
        "ConfirmActionDialog" to "Hộp thoại AlertDialog xác nhận thao tác xóa & thoát an toàn",
        "AdminShellScaffold" to "Khung quản trị gồm TopBar + Badge ADMIN + NavigationBar 4 tab",
        "AdminTopicEditorSheet" to "ModalBottomSheet Thêm/Sửa chủ đề kèm validate trùng tên",
        "AdminQuestionEditorDialog" to "Màn hình soạn câu hỏi 4 đáp án A-D & chọn RadioButton đáp án đúng"
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            components.forEachIndexed { idx, (name, desc) ->
                Column {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (idx < components.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }
}

@Composable
private fun SpecSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SwatchChip(
    hex: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
                .border(0.75.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), CircleShape)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = hex,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun TypeSpecRow(
    name: String,
    meta: String,
    style: androidx.compose.ui.text.TextStyle
) {
    Column {
        Text(
            text = "Quiz Arena • $name",
            style = style.copy(fontSize = style.fontSize.coerceAtMost(24.dp.value.let { androidx.compose.ui.unit.TextUnit(it, androidx.compose.ui.unit.TextUnitType.Sp) })),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Text(
            text = meta,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun androidx.compose.ui.unit.TextUnit.coerceAtMost(max: androidx.compose.ui.unit.TextUnit): androidx.compose.ui.unit.TextUnit {
    return if (this.value > max.value) max else this
}
