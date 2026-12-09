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
import androidx.compose.foundation.shape.CornerBasedShape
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.example.core.QuizConstants
import com.example.ui.state.AppScreen
import com.example.ui.state.QuizArenaUiState
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkError
import com.example.ui.theme.DarkPrimary
import com.example.ui.theme.DarkPrimaryContainer
import com.example.ui.theme.DarkSecondary
import com.example.ui.theme.DarkSecondaryContainer
import com.example.ui.theme.DarkSuccess
import com.example.ui.theme.DarkSuccessContainer
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DarkTertiary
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
import com.example.ui.theme.QuizArenaShapes
import com.example.ui.theme.QuizArenaSpacing

@Composable
fun PrototypeStudioContent(
    state: QuizArenaUiState,
    isDarkTheme: Boolean,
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
                .padding(QuizArenaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.md)
        ) {
            if (selectedTab == 0) {
                PrototypeControlsTab(
                    state = state,
                    isDarkTheme = isDarkTheme,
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
            Spacer(Modifier.height(QuizArenaSpacing.md))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PrototypeControlsTab(
    state: QuizArenaUiState,
    isDarkTheme: Boolean,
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
    SpecSectionTitle("Giao diện (Light / Dark Mode)")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(
            selected = !isDarkTheme,
            onClick = { onToggleDarkTheme(false) },
            modifier = Modifier
                .weight(1f)
                .testTag("studio_light_mode"),
            label = { Text("Light Mode") },
            leadingIcon = { Icon(Icons.Rounded.LightMode, contentDescription = null, modifier = Modifier.size(16.dp)) }
        )
        FilterChip(
            selected = isDarkTheme,
            onClick = { onToggleDarkTheme(true) },
            modifier = Modifier
                .weight(1f)
                .testTag("studio_dark_mode"),
            label = { Text("Dark Mode") },
            leadingIcon = { Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) }
        )
    }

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

    SpecSectionTitle("Phân hệ Người chơi (7 màn hình)")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs),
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
        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs),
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

    SpecSectionTitle("Bật thử trạng thái đặc biệt")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AssistChip(onClick = onTriggerLoginError, label = { Text("Lỗi đăng nhập") })
        AssistChip(onClick = onTriggerRegisterSuccess, label = { Text("Vừa đăng ký xong") })
        AssistChip(onClick = onTriggerLowTime, label = { Text("Sắp hết giờ ≤ ${QuizConstants.LOW_TIME_THRESHOLD_SECONDS}s") })
        AssistChip(onClick = onTriggerSaveError, label = { Text("Lỗi lưu kết quả") })
        AssistChip(onClick = onTriggerEmptyHistory, label = { Text("Lịch sử rỗng") })
        AssistChip(onClick = onTriggerZeroQuestionTopic, label = { Text("Chủ đề 0 câu hỏi") })
        AssistChip(onClick = onTriggerLoadError, label = { Text("Lỗi tải chủ đề") })
        AssistChip(onClick = onTriggerConfirmDialog, label = { Text("Hộp thoại xác nhận") })
    }
}

private data class ColorTokenSpec(
    val role: String,
    val lightColor: Color,
    val darkColor: Color
)

@Composable
private fun DesignSpecsTab() {
    val colorSpecs = remember {
        listOf(
            ColorTokenSpec("Primary", LightPrimary, DarkPrimary),
            ColorTokenSpec("PrimaryContainer", LightPrimaryContainer, DarkPrimaryContainer),
            ColorTokenSpec("Secondary", LightSecondary, DarkSecondary),
            ColorTokenSpec("SecondaryContainer", LightSecondaryContainer, DarkSecondaryContainer),
            ColorTokenSpec("Tertiary", LightTertiary, DarkTertiary),
            ColorTokenSpec("Background", LightBackground, DarkBackground),
            ColorTokenSpec("Surface", LightSurface, DarkSurface),
            ColorTokenSpec("SurfaceVariant", LightSurfaceVariant, DarkSurfaceVariant),
            ColorTokenSpec("Error", LightError, DarkError),
            ColorTokenSpec("Success", LightSuccess, DarkSuccess),
            ColorTokenSpec("SuccessContainer", LightSuccessContainer, DarkSuccessContainer),
            ColorTokenSpec("Warning", LightWarning, DarkWarning)
        )
    }

    SpecSectionTitle("1. Bảng màu Material 3 (Light / Dark Hex)")
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(QuizArenaSpacing.sm), verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)) {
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
                    SwatchChip(hex = spec.lightColor.toHexLabel(), color = spec.lightColor, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    SwatchChip(hex = spec.darkColor.toHexLabel(), color = spec.darkColor, modifier = Modifier.weight(1f))
                }
                if (idx < colorSpecs.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }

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

    SpecSectionTitle("3. Bo góc (QuizArenaShapes)")
    val radii = remember {
        listOf(
            "extraSmall" to QuizArenaShapes.extraSmall,
            "small" to QuizArenaShapes.small,
            "medium" to QuizArenaShapes.medium,
            "large" to QuizArenaShapes.large,
            "extraLarge" to QuizArenaShapes.extraLarge
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            radii.forEach { (label, shape) ->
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
                            .clip(shape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
                    )
                }
            }
        }
    }

    SpecSectionTitle("4. Hệ thống khoảng cách (QuizArenaSpacing)")
    val spacings: List<Pair<String, Dp>> = remember {
        listOf(
            "xxs" to QuizArenaSpacing.xxs,
            "xs" to QuizArenaSpacing.xs,
            "sm" to QuizArenaSpacing.sm,
            "md" to QuizArenaSpacing.md,
            "lg" to QuizArenaSpacing.lg,
            "xl" to QuizArenaSpacing.xl,
            "xxl" to QuizArenaSpacing.xxl
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(QuizArenaSpacing.xs)) {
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

    SpecSectionTitle("5. Thành phần Compose dùng chung")
    val components = listOf(
        "QuizArenaLogoMark" to "Huy hiệu logo chữ Q chuyển sắc Indigo → Teal",
        "TopicIconBadge" to "Biểu tượng vector đặc trưng + màu nhấn riêng cho chủ đề",
        "RoleBadge" to "Nhãn vai trò ADMIN (Primary) & NGƯỜI CHƠI (Secondary)",
        "RoundedSearchBar" to "Ô tìm kiếm bo tròn 28.dp kèm icon kính lúp và nút X",
        "StatBadgePill" to "Huy hiệu điểm % / cúp / cảnh báo 0 câu hỏi",
        "ConfirmActionDialog" to "Hộp thoại AlertDialog xác nhận thao tác xóa & thoát an toàn",
        "AdminShellScaffold" to "Khung quản trị gồm TopBar + Badge ADMIN + NavigationBar 5 tab",
        "TopicEditorSheet" to "ModalBottomSheet Thêm/Sửa chủ đề kèm chọn danh mục và validate trùng tên",
        "QuestionComposerDialog" to "Trình soạn câu hỏi di động với tab Soạn thảo/Xem trước, nhập nhanh 5 dòng, xáo trộn đáp án và Lưu & thêm tiếp"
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
            style = style.copy(fontSize = style.fontSize.coerceAtMost(TextUnit(24f, TextUnitType.Sp))),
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

private fun TextUnit.coerceAtMost(max: TextUnit): TextUnit =
    if (this.value > max.value) max else this

private fun Color.toHexLabel(): String = "#%06X".format(0xFFFFFF and this.toArgb())
