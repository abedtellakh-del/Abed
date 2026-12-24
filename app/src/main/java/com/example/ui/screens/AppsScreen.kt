package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SupportedAppEntity
import com.example.data.model.FilterConfig
import com.example.domain.OrderParser
import com.example.ui.components.BrandDot
import com.example.ui.components.StatusBadgePill
import java.util.UUID

@Composable
fun AppsScreen(
    apps: List<SupportedAppEntity>,
    config: FilterConfig,
    isServiceReady: Boolean,
    onToggleApp: (String, Boolean) -> Unit,
    onSaveApp: (SupportedAppEntity) -> Unit,
    onDeleteCustomApp: (String) -> Unit,
    onOpenDisclosure: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingApp by remember { mutableStateOf<SupportedAppEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.apps_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.apps_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("add_custom_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إضافة")
                    }
                }
            }

            // Accessibility Service Connection Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = if (isServiceReady) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = if (isServiceReady) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            modifier = Modifier.size(28.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StatusBadgePill(
                                text = if (isServiceReady) "الخدمة مفعلة وجاهزة" else "إذن إمكانية الوصول غير مفعل",
                                isActive = isServiceReady
                            )
                            Text(
                                text = "يدعم جيني وبترا رايد الأردني وأي تطبيق توصيل تضيفه بالاسم البرمجي (Package Name).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!isServiceReady) {
                            OutlinedButton(onClick = onOpenDisclosure) {
                                Text("تفعيل")
                            }
                        }
                    }
                }
            }

            items(apps, key = { it.id }) { app ->
                AppManagementCard(
                    app = app,
                    globalConfig = config,
                    onToggle = { enabled -> onToggleApp(app.id, enabled) },
                    onEdit = { editingApp = app },
                    onDelete = if (!app.isBuiltIn) {
                        { onDeleteCustomApp(app.id) }
                    } else null
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    editingApp?.let { target ->
        AppEditorDialog(
            initial = target,
            isNew = false,
            onDismiss = { editingApp = null },
            onSave = { updated ->
                onSaveApp(updated)
                editingApp = null
            }
        )
    }

    if (showAddDialog) {
        AppEditorDialog(
            initial = SupportedAppEntity(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                displayName = "",
                packageName = "",
                brandColorHex = 0xFF0EA5E9,
                isEnabled = true,
                isBuiltIn = false
            ),
            isNew = true,
            onDismiss = { showAddDialog = false },
            onSave = { created ->
                onSaveApp(created)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AppManagementCard(
    app: SupportedAppEntity,
    globalConfig: FilterConfig,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val hasCustom = app.customMinPriceJod != null || app.customMaxMinutes != null
    val effectivePrice = app.customMinPriceJod ?: globalConfig.minPriceJod
    val effectiveEta = app.customMaxMinutes ?: globalConfig.maxPickupMinutes

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (app.isEnabled) Color(app.brandColorHex).copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(app.brandColorHex).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    BrandDot(colorHex = app.brandColorHex, sizeDp = 16)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = app.isEnabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("apps_toggle_${app.id}")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (hasCustom) {
                            stringResource(R.string.apps_using_custom)
                        } else {
                            stringResource(R.string.apps_using_global)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasCustom) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "≥ ${OrderParser.formatJod(effectivePrice)} د.أ • ≤ $effectiveEta د",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_app_${app.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.apps_edit),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_app_${app.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.apps_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppEditorDialog(
    initial: SupportedAppEntity,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (SupportedAppEntity) -> Unit
) {
    var displayName by remember { mutableStateOf(initial.displayName) }
    var packageName by remember { mutableStateOf(initial.packageName) }
    var customPriceText by remember { mutableStateOf(initial.customMinPriceJod?.toString() ?: "") }
    var customEtaText by remember { mutableStateOf(initial.customMaxMinutes?.toString() ?: "") }
    var acceptKeywords by remember { mutableStateOf(initial.acceptKeywords) }
    var declineKeywords by remember { mutableStateOf(initial.declineKeywords) }

    val canSave = displayName.isNotBlank() && packageName.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) stringResource(R.string.apps_add_custom) else "تعديل ${initial.displayName}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("اسم التطبيق (مثلاً: كريم كابتن)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it.trim() },
                    label = { Text("معرف الحزمة (Package Name)") },
                    placeholder = { Text("com.example.driver") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customPriceText,
                        onValueChange = { customPriceText = it },
                        label = { Text("سعر خاص (اختياري)") },
                        placeholder = { Text("عام") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customEtaText,
                        onValueChange = { customEtaText = it },
                        label = { Text("مدة خاصة (د)") },
                        placeholder = { Text("عام") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = acceptKeywords,
                    onValueChange = { acceptKeywords = it },
                    label = { Text("كلمات زر القبول (مفصولة بفاصلة)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = declineKeywords,
                    onValueChange = { declineKeywords = it },
                    label = { Text("كلمات زر الرفض (مفصولة بفاصلة)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        initial.copy(
                            displayName = displayName.trim(),
                            packageName = packageName.trim(),
                            customMinPriceJod = customPriceText.trim().replace(',', '.').toDoubleOrNull(),
                            customMaxMinutes = customEtaText.trim().toIntOrNull(),
                            acceptKeywords = acceptKeywords.trim(),
                            declineKeywords = declineKeywords.trim()
                        )
                    )
                }
            ) {
                Text(stringResource(R.string.apps_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.apps_cancel))
            }
        }
    )
}
