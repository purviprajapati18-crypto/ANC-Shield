package com.gp.ancshield.ui.modals

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.domain.ImportMode
import com.gp.ancshield.domain.ImportPreviewPlan
import com.gp.ancshield.domain.ImportPreviewRow
import com.gp.ancshield.domain.ImportProgressState
import com.gp.ancshield.domain.ImportSourceType
import com.gp.ancshield.domain.ImportSummaryResult
import com.gp.ancshield.domain.ImportWizardStep
import com.gp.ancshield.domain.PreviewRowStatus
import com.gp.ancshield.domain.SmartImportUiState
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber600
import com.gp.ancshield.ui.theme.Amber700
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFontFamily
import com.gp.ancshield.ui.theme.LocalAmoledDarkMode
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose200
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Rose800
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone600
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone800
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal100
import com.gp.ancshield.ui.theme.Teal200
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800
import com.gp.ancshield.ui.theme.Teal900

@Composable
fun SmartImportWizardModal(
    state: SmartImportUiState,
    existingRecordCount: Int,
    isAdminRole: Boolean,
    onSelectMode: (ImportMode) -> Unit,
    onToggleReplaceConfirm: (Boolean) -> Unit,
    onDownloadBackupCsv: () -> Unit,
    onProceedToPreview: () -> Unit,
    onBackToMode: () -> Unit,
    onConfirmImport: () -> Unit,
    onUndoLastImport: () -> Unit,
    onDismiss: () -> Unit
) {
    if (state.step == ImportWizardStep.HIDDEN) return

    val isDark = LocalAmoledDarkMode.current
    val surfaceBg = if (isDark) Color(0xFF0B111E) else Color.White
    val isCancelable = state.step != ImportWizardStep.PROGRESS && !state.isUndoing

    Dialog(
        onDismissRequest = { if (isCancelable) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = isCancelable,
            dismissOnClickOutside = isCancelable
        )
    ) {
        ResponsiveDenseModalSurface(
            color = surfaceBg,
            tonalElevation = 8.dp,
            tabletMaxWidth = 640.dp,
            fillHeightOnTablet = false
        ) { _ ->
            when (state.step) {
                ImportWizardStep.MODE_SELECT -> ModeSelectStepContent(
                    state = state,
                    existingRecordCount = existingRecordCount,
                    isAdminRole = isAdminRole,
                    isDark = isDark,
                    onSelectMode = onSelectMode,
                    onToggleReplaceConfirm = onToggleReplaceConfirm,
                    onDownloadBackupCsv = onDownloadBackupCsv,
                    onProceedToPreview = onProceedToPreview,
                    onDismiss = onDismiss
                )
                ImportWizardStep.FETCHING_PREVIEW -> FetchingPreviewStepContent(
                    message = state.fetchingMessage,
                    sourceLabel = state.sourceLabel,
                    isDark = isDark
                )
                ImportWizardStep.PREVIEW -> {
                    val plan = state.previewPlan
                    if (plan != null) {
                        PreviewStepContent(
                            plan = plan,
                            isDark = isDark,
                            onBack = onBackToMode,
                            onCancel = onDismiss,
                            onConfirm = onConfirmImport
                        )
                    }
                }
                ImportWizardStep.PROGRESS -> ProgressStepContent(
                    progress = state.progress,
                    sourceLabel = state.sourceLabel,
                    isDark = isDark
                )
                ImportWizardStep.SUMMARY -> {
                    val summary = state.summary
                    if (summary != null) {
                        SummaryStepContent(
                            summary = summary,
                            isUndoing = state.isUndoing,
                            isDark = isDark,
                            onUndo = onUndoLastImport,
                            onDone = onDismiss
                        )
                    }
                }
                ImportWizardStep.ERROR -> ErrorStepContent(
                    message = state.errorMessage ?: "An unexpected error occurred.",
                    isDark = isDark,
                    onBack = onBackToMode,
                    onClose = onDismiss
                )
                ImportWizardStep.HIDDEN -> Unit
            }
        }
    }
}

@Composable
private fun WizardHeaderBanner(
    stepBadge: String,
    title: String,
    subtitle: String,
    accentColors: List<Color>,
    showClose: Boolean,
    onClose: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(accentColors))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = stepBadge,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showClose) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("import_wizard_close_btn")) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// STEP 1: IMPORT MODE SELECTION DIALOG
// ---------------------------------------------------------------------------
@Composable
private fun ModeSelectStepContent(
    state: SmartImportUiState,
    existingRecordCount: Int,
    isAdminRole: Boolean,
    isDark: Boolean,
    onSelectMode: (ImportMode) -> Unit,
    onToggleReplaceConfirm: (Boolean) -> Unit,
    onDownloadBackupCsv: () -> Unit,
    onProceedToPreview: () -> Unit,
    onDismiss: () -> Unit
) {
    val primaryText = if (isDark) Color(0xFFF1F5F9) else Stone900
    val secondaryText = if (isDark) Color(0xFF94A3B8) else Stone600
    val borderColor = if (isDark) Color(0xFF1E293B) else Stone200

    val canProceed = state.selectedMode == ImportMode.MERGE ||
        (isAdminRole && state.replaceConfirmed)

    Column(modifier = Modifier.fillMaxWidth()) {
        WizardHeaderBanner(
            stepBadge = "STEP 1 OF 3 • IMPORT OPTIONS",
            title = "How should we import this data?",
            subtitle = "${state.sourceType.label}: ${state.sourceLabel}",
            accentColors = listOf(Teal900, Teal700),
            showClose = true,
            onClose = onDismiss
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Current register pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) Color(0xFF111827) else Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.75.dp, borderColor, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (state.sourceType == ImportSourceType.GOOGLE_SHEET) Icons.Default.CloudSync else Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = Teal600,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Current register holds $existingRecordCount mothers. Choose an import mode before previewing.",
                        fontSize = 11.5.sp,
                        color = secondaryText,
                        lineHeight = 15.sp
                    )
                }
            }

            // Radio Card 1: Add New & Keep Old Data (Merge / Smart Update)
            val mergeSelected = state.selectedMode == ImportMode.MERGE
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (mergeSelected) {
                    if (isDark) Color(0xFF062C28) else Emerald50
                } else {
                    if (isDark) Color(0xFF111827) else Color.White
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (mergeSelected) 2.dp else 1.dp,
                        color = if (mergeSelected) Emerald600 else borderColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectMode(ImportMode.MERGE) }
                    .testTag("import_mode_merge_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (mergeSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (mergeSelected) Emerald600 else secondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.MergeType, contentDescription = null, tint = Emerald700, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Add New & Keep Old Data",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = primaryText
                                )
                            }
                            Text(
                                text = "Merge / Smart Update • Recommended",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Emerald700
                            )
                        }
                    }
                    Text(
                        text = "• Matches existing records by ANC ID (or Name + Phone/Husband).\n• Keeps all existing records intact and adds only new mothers.\n• Safely preserves local notes, visit logs, PNC records, and proof photos.",
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = secondaryText,
                        modifier = Modifier.padding(start = 32.dp)
                    )
                }
            }

            // Radio Card 2: Replace All Old Data (Fresh Import)
            val replaceSelected = state.selectedMode == ImportMode.REPLACE
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (replaceSelected) {
                    if (isDark) Color(0xFF2B1115) else Rose50
                } else {
                    if (isDark) Color(0xFF111827) else Color.White
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (replaceSelected) 2.dp else 1.dp,
                        color = if (replaceSelected) Rose600 else borderColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = isAdminRole) { onSelectMode(ImportMode.REPLACE) }
                    .testTag("import_mode_replace_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                !isAdminRole -> Icons.Default.Lock
                                replaceSelected -> Icons.Default.RadioButtonChecked
                                else -> Icons.Default.RadioButtonUnchecked
                            },
                            contentDescription = null,
                            tint = when {
                                !isAdminRole -> Stone500
                                replaceSelected -> Rose600
                                else -> secondaryText
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = if (isAdminRole) Rose700 else Stone500, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Replace All Old Data",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = if (isAdminRole) primaryText else secondaryText
                                )
                            }
                            Text(
                                text = if (isAdminRole) "Fresh Import • Overwrites register" else "Admin Only (CHO Permission Required)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAdminRole) Rose700 else Stone500
                            )
                        }
                    }

                    if (isAdminRole && replaceSelected) {
                        // Amber/Red warning notice + 1-click Backup CSV + required checkbox
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Amber50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Amber600.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Amber700, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Warning: Existing register entries not in this file will be removed/overwritten (mothers with Proof Vault photos remain protected). Download a backup first!",
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Amber800
                                )
                            }
                        }

                        // 1-Click Download Backup CSV First button
                        OutlinedButton(
                            onClick = onDownloadBackupCsv,
                            enabled = !state.isBackingUpCsv,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("download_backup_csv_first_btn")
                        ) {
                            if (state.isBackingUpCsv) {
                                CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = Teal700)
                            } else if (state.backupCsvSavedLocation != null) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald700, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.Download, contentDescription = null, tint = Teal700, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = state.backupCsvSavedLocation?.let { "Backup Saved ($it)" }
                                    ?: "Download Backup CSV First",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (state.backupCsvSavedLocation != null) Emerald700 else Teal800,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Required Confirmation Checkbox
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onToggleReplaceConfirm(!state.replaceConfirmed) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = state.replaceConfirmed,
                                onCheckedChange = onToggleReplaceConfirm,
                                colors = CheckboxDefaults.colors(checkedColor = Rose700),
                                modifier = Modifier.testTag("replace_confirm_checkbox")
                            )
                            Text(
                                text = "I understand old data will be replaced",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Rose800
                            )
                        }
                    } else if (isAdminRole) {
                        Text(
                            text = "Overwrites existing register rows with the incoming file. Requires confirmation & offers 1-click backup CSV.",
                            fontSize = 11.sp,
                            color = secondaryText,
                            modifier = Modifier.padding(start = 32.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = borderColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("import_mode_cancel_btn")
            ) {
                Text("Cancel", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onProceedToPreview,
                enabled = canProceed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.selectedMode == ImportMode.REPLACE) Rose700 else Teal700
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.6f)
                    .height(48.dp)
                    .testTag("import_mode_next_preview_btn")
            ) {
                Icon(Icons.Default.Preview, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preview Data", fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// STEP 1.5: FETCHING & PARSING LOADER
// ---------------------------------------------------------------------------
@Composable
private fun FetchingPreviewStepContent(
    message: String,
    sourceLabel: String,
    isDark: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CircularProgressIndicator(
            color = Teal700,
            trackColor = Teal100,
            strokeWidth = 4.dp,
            modifier = Modifier.size(46.dp)
        )
        Text(
            text = message,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = if (isDark) Color(0xFFF1F5F9) else Stone900,
            textAlign = TextAlign.Center
        )
        Text(
            text = sourceLabel,
            fontSize = 11.5.sp,
            color = if (isDark) Color(0xFF94A3B8) else Stone600,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Nothing has been saved to your database yet.",
            fontSize = 11.sp,
            color = Emerald700,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ---------------------------------------------------------------------------
// STEP 2: PRE-IMPORT PREVIEW SCREEN
// ---------------------------------------------------------------------------
@Composable
private fun PreviewStepContent(
    plan: ImportPreviewPlan,
    isDark: Boolean,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    val primaryText = if (isDark) Color(0xFFF1F5F9) else Stone900
    val secondaryText = if (isDark) Color(0xFF94A3B8) else Stone600
    val borderColor = if (isDark) Color(0xFF1E293B) else Stone200
    val headerColors = if (plan.mode == ImportMode.REPLACE) {
        listOf(Rose800, Rose600)
    } else {
        listOf(Teal900, Emerald700)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        WizardHeaderBanner(
            stepBadge = "STEP 2 OF 3 • PRE-IMPORT PREVIEW",
            title = if (plan.mode == ImportMode.MERGE) "Review Merge Preview" else "Review Replace Preview",
            subtitle = "${plan.sourceLabel} • Verify columns before saving",
            accentColors = headerColors,
            showClose = true,
            onClose = onCancel
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 4-Tile Categorized Count Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PreviewKpiTile(
                    label = "Total",
                    count = plan.totalRowsDetected,
                    accent = if (isDark) Color(0xFFE2E8F0) else Stone800,
                    bg = if (isDark) Color(0xFF1E293B) else Stone100,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "New",
                    count = plan.newCount,
                    accent = Emerald700,
                    bg = Emerald50,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "Updated",
                    count = plan.updateCount,
                    accent = Amber800,
                    bg = Amber50,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "Skipped",
                    count = plan.skippedCount,
                    accent = Rose700,
                    bg = Rose50,
                    modifier = Modifier.weight(1f)
                )
            }

            // Mode Safety Notice
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (plan.mode == ImportMode.REPLACE) Rose50 else Teal50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (plan.mode == ImportMode.REPLACE) Rose200 else Teal200,
                        RoundedCornerShape(10.dp)
                    )
            ) {
                Text(
                    text = if (plan.mode == ImportMode.MERGE) {
                        "Smart Merge: All ${plan.existingCountBefore} existing mothers stay intact. Local notes, visit logs, PNC status & proof photos are never overwritten."
                    } else {
                        "Fresh Replace: ${plan.existingCountBefore} old records will be replaced by ${plan.actionableRows.size} valid rows from this source."
                    },
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (plan.mode == ImportMode.REPLACE) Rose800 else Teal800,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            // Horizontally Scrollable Preview Table (first 10 rows)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Column Alignment Preview (First ${plan.previewRows.size} of ${plan.totalRowsDetected} rows)",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = primaryText
                )
                Text(
                    text = "Swipe ↔",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = secondaryText
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF111827) else Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            ) {
                val hScroll = rememberScrollState()
                Column(modifier = Modifier.horizontalScroll(hScroll)) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .background(Teal900)
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PreviewHeaderCell("STATUS", 64.dp)
                        PreviewHeaderCell("NAME", 148.dp)
                        PreviewHeaderCell("ANC ID", 104.dp)
                        PreviewHeaderCell("VILLAGE", 84.dp)
                        PreviewHeaderCell("LMP / EDD", 136.dp)
                        PreviewHeaderCell("Hb", 58.dp)
                        PreviewHeaderCell("Td STATUS", 96.dp)
                    }

                    plan.previewRows.forEachIndexed { idx, row ->
                        PreviewDataRow(
                            row = row,
                            isEven = idx % 2 == 1,
                            isDark = isDark
                        )
                        if (idx != plan.previewRows.lastIndex) {
                            HorizontalDivider(color = borderColor, thickness = 0.75.dp)
                        }
                    }
                }
            }

            // Skipped / Invalid Reasons Summary (if any)
            if (plan.skippedRows.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Rose50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Rose200, RoundedCornerShape(10.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Skipped / Invalid Rows (${plan.skippedRows.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Rose800
                        )
                        plan.skippedRows.take(5).forEach { sk ->
                            Text(
                                text = "• Row ${sk.rowNumber}: ${sk.reason} (${sk.displayName})",
                                fontSize = 10.5.sp,
                                color = Rose700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (plan.skippedRows.size > 5) {
                            Text(
                                text = "+ ${plan.skippedRows.size - 5} more skipped rows",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Rose700
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = borderColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("import_preview_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Back", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(0.9f)
                    .height(48.dp)
                    .testTag("import_preview_cancel_btn")
            ) {
                Text("Cancel", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onConfirm,
                enabled = plan.actionableRows.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (plan.mode == ImportMode.REPLACE) Rose700 else Emerald700
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .height(48.dp)
                    .testTag("import_preview_confirm_btn")
            ) {
                Text(
                    text = "Confirm & Import",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun PreviewKpiTile(
    label: String,
    count: Int,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = accent
            )
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent.copy(alpha = 0.85f),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun PreviewHeaderCell(text: String, width: Dp) {
    Text(
        text = text,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.3.sp,
        color = Color.White,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp)
    )
}

@Composable
private fun PreviewDataRow(
    row: ImportPreviewRow,
    isEven: Boolean,
    isDark: Boolean
) {
    val bg = when (row.status) {
        PreviewRowStatus.SKIPPED -> if (isDark) Color(0xFF2B1115) else Rose50.copy(alpha = 0.65f)
        PreviewRowStatus.UPDATE -> if (isDark) Color(0xFF261D09) else Amber50.copy(alpha = 0.65f)
        PreviewRowStatus.NEW -> if (isEven) (if (isDark) Color(0xFF0F172A) else Stone50) else (if (isDark) Color(0xFF0B111E) else Color.White)
    }
    val textMain = if (isDark) Color(0xFFF1F5F9) else Stone900
    val textSub = if (isDark) Color(0xFF94A3B8) else Stone600

    val (badgeLabel, badgeBg, badgeFg) = when (row.status) {
        PreviewRowStatus.NEW -> Triple("NEW", Emerald100, Emerald700)
        PreviewRowStatus.UPDATE -> Triple("UPDATE", Amber100, Amber800)
        PreviewRowStatus.SKIPPED -> Triple("SKIP", Rose100, Rose700)
    }

    Row(
        modifier = Modifier
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(64.dp).padding(horizontal = 4.dp)) {
            Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                Text(
                    text = badgeLabel,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = badgeFg,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
        Text(
            text = row.displayName,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textMain,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(148.dp).padding(horizontal = 6.dp)
        )
        Text(
            text = row.displayAncId,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = textSub,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(104.dp).padding(horizontal = 6.dp)
        )
        Text(
            text = row.displayVillage,
            fontSize = 10.5.sp,
            color = textSub,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(84.dp).padding(horizontal = 6.dp)
        )
        Text(
            text = row.displayLmpEdd,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            color = textSub,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(136.dp).padding(horizontal = 6.dp)
        )
        Text(
            text = row.displayHb,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textMain,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.width(58.dp).padding(horizontal = 6.dp)
        )
        Text(
            text = row.displayTdStatus,
            fontSize = 10.sp,
            color = textSub,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(96.dp).padding(horizontal = 6.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// STEP 3: LIVE UPDATE PROGRESS INDICATOR
// ---------------------------------------------------------------------------
@Composable
private fun ProgressStepContent(
    progress: ImportProgressState,
    sourceLabel: String,
    isDark: Boolean
) {
    val animatedPercent by animateFloatAsState(
        targetValue = progress.percent.coerceIn(0f, 1f),
        animationSpec = tween(260),
        label = "importProgressAnim"
    )
    val pctInt = (animatedPercent * 100).toInt()
    val primaryText = if (isDark) Color(0xFFF1F5F9) else Stone900
    val secondaryText = if (isDark) Color(0xFF94A3B8) else Stone600
    val steps = listOf(
        "Parsing file...",
        "Matching existing ANC IDs...",
        "Saving to local database...",
        "Syncing to Firebase..."
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        WizardHeaderBanner(
            stepBadge = "STEP 3 OF 3 • IMPORTING LIVE",
            title = "Updating ANC Register...",
            subtitle = sourceLabel,
            accentColors = listOf(Teal900, Teal600),
            showClose = false
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = progress.stepText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$pctInt%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Teal700
                )
            }

            LinearProgressIndicator(
                progress = { animatedPercent },
                color = Teal600,
                trackColor = if (isDark) Color(0xFF1E293B) else Teal100,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .testTag("import_progress_bar")
            )

            // Live Counters Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PreviewKpiTile(
                    label = "Processed",
                    count = progress.processed,
                    accent = Teal800,
                    bg = Teal50,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "Added",
                    count = progress.added,
                    accent = Emerald700,
                    bg = Emerald50,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "Updated",
                    count = progress.updated,
                    accent = Amber800,
                    bg = Amber50,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "Errors",
                    count = progress.errors,
                    accent = Rose700,
                    bg = Rose50,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "Processed: ${progress.processed} / ${progress.total}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = secondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // 4-Step Live Status Checklist
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) Color(0xFF111827) else Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.75.dp, if (isDark) Color(0xFF1E293B) else Stone200, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    steps.forEachIndexed { idx, label ->
                        val isDone = idx < progress.stepIndex || progress.percent >= 1f
                        val isActive = idx == progress.stepIndex && progress.percent < 1f
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when {
                                isDone -> Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Emerald600,
                                    modifier = Modifier.size(16.dp)
                                )
                                isActive -> CircularProgressIndicator(
                                    color = Teal600,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(15.dp)
                                )
                                else -> Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(if (isDark) Color(0xFF334155) else Stone200)
                                )
                            }
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isActive || isDone) FontWeight.Bold else FontWeight.Medium,
                                color = if (isActive) Teal700 else if (isDone) primaryText else secondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// STEP 4: FINAL SUMMARY & 1-CLICK UNDO SAFETY
// ---------------------------------------------------------------------------
@Composable
private fun SummaryStepContent(
    summary: ImportSummaryResult,
    isUndoing: Boolean,
    isDark: Boolean,
    onUndo: () -> Unit,
    onDone: () -> Unit
) {
    val primaryText = if (isDark) Color(0xFFF1F5F9) else Stone900
    val secondaryText = if (isDark) Color(0xFF94A3B8) else Stone600
    val borderColor = if (isDark) Color(0xFF1E293B) else Stone200

    Column(modifier = Modifier.fillMaxWidth()) {
        WizardHeaderBanner(
            stepBadge = "IMPORT COMPLETE",
            title = "Register Updated Successfully!",
            subtitle = if (summary.mode == ImportMode.MERGE) "Smart Merge • ${summary.sourceLabel}" else "Fresh Replace • ${summary.sourceLabel}",
            accentColors = listOf(Emerald700, Teal700),
            showClose = false
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Emerald50)
                    .border(2.dp, Emerald600, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = Emerald600,
                    modifier = Modifier.size(32.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreviewKpiTile(
                    label = "Added",
                    count = summary.added,
                    accent = Emerald700,
                    bg = Emerald50,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "Updated",
                    count = summary.updated,
                    accent = Amber800,
                    bg = Amber50,
                    modifier = Modifier.weight(1f)
                )
                PreviewKpiTile(
                    label = "Total in Register",
                    count = summary.totalInRegister,
                    accent = Teal800,
                    bg = Teal50,
                    modifier = Modifier.weight(1.25f)
                )
            }

            if (summary.skipped > 0 || summary.errors > 0) {
                Text(
                    text = "Skipped: ${summary.skipped} • Errors: ${summary.errors}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Rose700
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isDark) Color(0xFF111827) else Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.75.dp, borderColor, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.CloudDone, contentDescription = null, tint = Teal600, modifier = Modifier.size(18.dp))
                    Text(
                        text = summary.cloudSyncStatusText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryText
                    )
                }
            }

            Text(
                text = "Tap Done to view the refreshed Register, Analytics, and Due & Missed lists.",
                fontSize = 11.sp,
                color = secondaryText,
                textAlign = TextAlign.Center
            )
        }

        HorizontalDivider(color = borderColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (summary.canUndo) {
                OutlinedButton(
                    onClick = onUndo,
                    enabled = !isUndoing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("import_summary_undo_btn")
                ) {
                    if (isUndoing) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo Import", tint = Rose700, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Undo", fontWeight = FontWeight.Bold, color = Rose700)
                }
            }
            Button(
                onClick = onDone,
                enabled = !isUndoing,
                colors = ButtonDefaults.buttonColors(containerColor = Teal700),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
                    .testTag("import_summary_done_btn")
            ) {
                Text("Done", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// ERROR STATE
// ---------------------------------------------------------------------------
@Composable
private fun ErrorStepContent(
    message: String,
    isDark: Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        WizardHeaderBanner(
            stepBadge = "IMPORT NOTICE",
            title = "Could Not Prepare Preview",
            subtitle = "No changes were made to your database",
            accentColors = listOf(Rose800, Rose600),
            showClose = true,
            onClose = onClose
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Rose600, modifier = Modifier.size(44.dp))
            Text(
                text = message,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = if (isDark) Color(0xFFF1F5F9) else Stone800,
                textAlign = TextAlign.Center
            )
        }
        HorizontalDivider(color = if (isDark) Color(0xFF1E293B) else Stone200)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onClose,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = Teal700),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1.2f).height(48.dp)
            ) {
                Text("Try Again", fontWeight = FontWeight.Bold)
            }
        }
    }
}
