package com.example.ui.components.crud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.crud.CrudDeleteRequest
import com.example.ui.components.ConfirmActionDialog

/**
 * Cụm nút thao tác Sửa / Xóa dùng chung cho mọi thẻ danh sách CRUD (Chủ đề, Câu hỏi, Người dùng...).
 */
@Composable
fun CrudItemActionButtons(
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    editContentDescription: String = "Chỉnh sửa",
    deleteContentDescription: String = "Xóa",
    deleteEnabled: Boolean = true,
    disabledDeleteHint: String? = null,
    editTestTag: String? = null,
    deleteTestTag: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onEdit != null) {
            IconButton(
                onClick = onEdit,
                modifier = if (editTestTag != null) Modifier.testTag(editTestTag) else Modifier
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = editContentDescription,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (onDelete != null) {
            if (!deleteEnabled && disabledDeleteHint != null) {
                Text(
                    text = disabledDeleteHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                enabled = deleteEnabled,
                modifier = if (deleteTestTag != null) Modifier.testTag(deleteTestTag) else Modifier
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = if (deleteEnabled) deleteContentDescription else (disabledDeleteHint ?: deleteContentDescription),
                    tint = if (deleteEnabled) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Hộp thoại xác nhận xóa hợp nhất cho mọi loại dữ liệu CRUD.
 */
@Composable
fun CrudDeleteConfirmDialog(
    request: CrudDeleteRequest?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (request == null) return
    ConfirmActionDialog(
        title = request.dialogTitle,
        message = request.dialogMessage,
        confirmText = request.confirmButtonText,
        isDestructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

/**
 * Khung ModalBottomSheet dùng chung cho mọi form Thêm / Sửa (chủ đề, danh mục, người dùng...).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrudEditorSheetScaffold(
    title: String,
    errorMessage: String? = null,
    saveText: String = "Lưu",
    cancelText: String = "Hủy",
    saveTestTag: String = "crud_editor_save_button",
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            CrudValidationBanner(errorMessage = errorMessage)

            content()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(cancelText)
                }
                Button(
                    onClick = onSave,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag(saveTestTag),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(saveText)
                }
            }
        }
    }
}

/**
 * Thẻ thông báo lỗi validate dùng chung trong các form Thêm / Sửa.
 */
@Composable
fun CrudValidationBanner(
    errorMessage: String?,
    testTag: String = "crud_validation_error",
    modifier: Modifier = Modifier
) {
    if (errorMessage == null) return
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Lỗi dữ liệu",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

/**
 * Thẻ trạng thái rỗng dùng chung cho danh sách CRUD.
 */
@Composable
fun CrudEmptyStateCard(
    message: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}
