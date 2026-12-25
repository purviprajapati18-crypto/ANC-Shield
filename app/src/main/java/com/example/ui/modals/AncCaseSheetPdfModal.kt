package com.gp.ancshield.ui.modals

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.domain.AncCaseSheetPdfGenerator
import com.gp.ancshield.domain.CaseSheetExportMode
import com.gp.ancshield.domain.CaseSheetGenerationProgress
import com.gp.ancshield.domain.CaseSheetGenerationResult
import com.gp.ancshield.domain.PdfHeaderConfig
import com.gp.ancshield.domain.PdfHeaderConfigStore
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800
import kotlinx.coroutines.launch

@Composable
fun AncCaseSheetPdfModal(
    selectedMothers: List<CalculatedWomanData>,
    allProofs: List<AncProofEntity>,
    onDismiss: () -> Unit,
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var headerConfig by remember { mutableStateOf(PdfHeaderConfigStore.load(context)) }
    var showHeaderEditor by remember { mutableStateOf(false) }
    var exportMode by remember { mutableStateOf(CaseSheetExportMode.COMBINED_SINGLE_PDF) }
    var isGenerating by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<CaseSheetGenerationProgress?>(null) }
    var result by remember { mutableStateOf<CaseSheetGenerationResult?>(null) }

    val proofsByAncId = remember(allProofs, selectedMothers) {
        val ids = selectedMothers.map { it.id }.toSet()
        allProofs.filter { it.ancId in ids }.groupBy { it.ancId }
    }
    val totalProofPhotos = remember(proofsByAncId) {
        proofsByAncId.values.sumOf { it.size }
    }

    val saveAsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        val fileToCopy = result?.files?.firstOrNull()?.cacheFile
        if (destUri != null && fileToCopy != null) {
            scope.launch {
                val ok = AncCaseSheetPdfGenerator.copyPdfToUri(context, fileToCopy, destUri)
                if (ok) {
                    onShowToast("✓ PDF saved to chosen location!", false)
                } else {
                    onShowToast("Could not save PDF to selected folder.", true)
                }
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isGenerating) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = Color.White,
            tonalElevation = 8.dp,
            tabletMaxWidth = 600.dp,
            fillHeightOnTablet = false
        ) { _ ->
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Teal800, Teal600))
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "ANC Case Sheet PDF",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (selectedMothers.size == 1) {
                                        "ANC Full Case-Sheet PDF"
                                    } else {
                                        "Export Case-Sheet PDF (${selectedMothers.size})"
                                    },
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (selectedMothers.size == 1) {
                                        "${selectedMothers.first().name} • ${selectedMothers.first().id}"
                                    } else {
                                        "${selectedMothers.size} Mothers • $totalProofPhotos Proof Photos • NQAS Ready"
                                    },
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!isGenerating) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .testTag("close_case_sheet_pdf_modal")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Summary Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CaseSheetStatChip(
                            icon = Icons.Default.Description,
                            label = "${selectedMothers.size} Mother${if (selectedMothers.size == 1) "" else "s"}",
                            bg = Teal50,
                            fg = Teal800,
                            modifier = Modifier.weight(1f)
                        )
                        CaseSheetStatChip(
                            icon = Icons.Default.PhotoLibrary,
                            label = "$totalProofPhotos Proof Photo${if (totalProofPhotos == 1) "" else "s"}",
                            bg = if (totalProofPhotos > 0) Emerald50 else Stone100,
                            fg = if (totalProofPhotos > 0) Emerald700 else Stone700,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Editable PDF Header Preview Card
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PDF Header (NQAS / Reporting)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Teal800
                                    )
                                    Text(
                                        text = headerConfig.subtitleLine(),
                                        fontSize = 10.5.sp,
                                        color = Stone700,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(
                                    onClick = { showHeaderEditor = !showHeaderEditor },
                                    modifier = Modifier.testTag("toggle_case_sheet_header_editor")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit PDF Header",
                                        tint = Teal700,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (showHeaderEditor) "Done" else "Edit",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Teal700
                                    )
                                }
                            }

                            AnimatedVisibility(visible = showHeaderEditor) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = headerConfig.subCentreName,
                                        onValueChange = {
                                            headerConfig = headerConfig.copy(subCentreName = it)
                                            PdfHeaderConfigStore.save(context, headerConfig)
                                        },
                                        label = { Text("Sub-Centre / PHC", fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = headerConfig.choName,
                                            onValueChange = {
                                                headerConfig = headerConfig.copy(choName = it)
                                                PdfHeaderConfigStore.save(context, headerConfig)
                                            },
                                            label = { Text("CHO Name", fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = headerConfig.anmName,
                                            onValueChange = {
                                                headerConfig = headerConfig.copy(anmName = it)
                                                PdfHeaderConfigStore.save(context, headerConfig)
                                            },
                                            label = { Text("ANM Name", fontSize = 11.sp) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = headerConfig.reportMonthYear,
                                        onValueChange = { headerConfig = headerConfig.copy(reportMonthYear = it) },
                                        label = { Text("Report Month / Year", fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            headerConfig = headerConfig.copy(
                                                showPrintDateAndSignature = !headerConfig.showPrintDateAndSignature
                                            )
                                            PdfHeaderConfigStore.save(context, headerConfig)
                                        }
                                    ) {
                                        Checkbox(
                                            checked = headerConfig.showPrintDateAndSignature,
                                            onCheckedChange = {
                                                headerConfig = headerConfig.copy(showPrintDateAndSignature = it)
                                                PdfHeaderConfigStore.save(context, headerConfig)
                                            }
                                        )
                                        Text(
                                            text = "Include Print Date & CHO/ANM Signature lines",
                                            fontSize = 11.5.sp,
                                            color = Stone700
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Mode Toggle when multiple mothers are selected
                    if (selectedMothers.size > 1 && result == null && !isGenerating) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(
                                text = "PDF Export Format",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Stone900
                            )
                            ExportModeRadioCard(
                                selected = exportMode == CaseSheetExportMode.COMBINED_SINGLE_PDF,
                                title = "Single Combined PDF",
                                subtitle = "All ${selectedMothers.size} mothers in 1 PDF • Each mother starts on a new page",
                                icon = Icons.Default.LibraryBooks,
                                testTag = "case_sheet_mode_combined",
                                onClick = { exportMode = CaseSheetExportMode.COMBINED_SINGLE_PDF }
                            )
                            ExportModeRadioCard(
                                selected = exportMode == CaseSheetExportMode.SEPARATE_PER_MOTHER,
                                title = "Individual PDF per Mother",
                                subtitle = "Separate named files: ANC_<Name>_<ANC_ID>.pdf",
                                icon = Icons.Default.PictureAsPdf,
                                testTag = "case_sheet_mode_separate",
                                onClick = { exportMode = CaseSheetExportMode.SEPARATE_PER_MOTHER }
                            )
                        }
                    }

                    // Live Progress Indicator
                    if (isGenerating) {
                        val p = progress
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Teal50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Teal600.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                .testTag("case_sheet_progress_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = p?.statusText ?: "Preparing PDF dossier...",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Teal800
                                    )
                                    Text(
                                        text = "${((p?.progressFraction ?: 0f) * 100).toInt()}%",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Teal700
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { p?.progressFraction ?: 0.08f },
                                    color = Teal700,
                                    trackColor = Color.White,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                )
                                if (!p?.currentMotherName.isNullOrBlank()) {
                                    Text(
                                        text = "Embedding profile & proof photos for: ${p?.currentMotherName}",
                                        fontSize = 11.sp,
                                        color = Stone700,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Generated Result & Share / Save As Actions
                    val res = result
                    if (res != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Emerald50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Emerald600.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .testTag("case_sheet_success_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = Emerald700,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (res.files.size == 1) {
                                                "Case-Sheet PDF Ready!"
                                            } else {
                                                "${res.files.size} Individual PDFs Ready!"
                                            },
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Emerald700
                                        )
                                        Text(
                                            text = "${res.totalMothers} Mother(s) • ${res.totalPages} Pages • ${res.totalPhotosEmbedded} Proof Photos",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Stone700
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FolderOpen,
                                            contentDescription = null,
                                            tint = Teal700,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (res.files.size == 1) {
                                                "Saved: ${res.files.first().savedLocationDisplay}"
                                            } else {
                                                "Saved ${res.files.size} files in Downloads/ (ANC_<Name>_<ID>.pdf)"
                                            },
                                            fontSize = 10.5.sp,
                                            color = Stone700,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Share via WhatsApp & System Share
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            AncCaseSheetPdfGenerator.shareGeneratedPdfs(
                                                context = context,
                                                files = res.files,
                                                preferWhatsApp = true
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF16A34A),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("case_sheet_share_whatsapp_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "WhatsApp",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            AncCaseSheetPdfGenerator.shareGeneratedPdfs(
                                                context = context,
                                                files = res.files,
                                                preferWhatsApp = false
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Teal700,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("case_sheet_share_system_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Share / Print",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }

                                // Save As button for single / combined PDF
                                if (res.files.size == 1) {
                                    OutlinedButton(
                                        onClick = {
                                            saveAsLauncher.launch(res.files.first().fileName)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("case_sheet_save_as_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SaveAs,
                                            contentDescription = "Save As",
                                            tint = Teal700,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Save As... (Choose Folder)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Teal800
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Included Sections Info
                    if (result == null && !isGenerating) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Rose50.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Rose600.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "Includes: 1) Mother Profile  •  2) Pregnancy & HRP Summary  •  3) Clinical & Lab Profile  •  4) TD & ANC Visits Table  •  5) 2-Column Proof & Lab Photos Grid",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Rose700,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = Stone200)

                // Footer Actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone50)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        enabled = !isGenerating,
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (result != null) "Done" else "Cancel",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone700
                        )
                    }

                    if (result == null) {
                        Button(
                            enabled = !isGenerating && selectedMothers.isNotEmpty(),
                            onClick = {
                                PdfHeaderConfigStore.save(context, headerConfig)
                                isGenerating = true
                                progress = CaseSheetGenerationProgress(
                                    currentMotherIndex = 0,
                                    totalMothers = selectedMothers.size,
                                    currentMotherName = selectedMothers.firstOrNull()?.name.orEmpty(),
                                    statusText = "Starting PDF export..."
                                )
                                scope.launch {
                                    try {
                                        val generated = AncCaseSheetPdfGenerator.generateCaseSheetPdfs(
                                            context = context,
                                            mothers = selectedMothers,
                                            proofsByAncId = proofsByAncId,
                                            mode = exportMode,
                                            headerConfig = headerConfig,
                                            onProgress = { p -> progress = p }
                                        )
                                        result = generated
                                        onShowToast(
                                            "✓ ${generated.files.size} PDF(s) saved to Downloads/",
                                            false
                                        )
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            context,
                                            "PDF export failed: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        onShowToast("PDF export failed: ${e.message}", true)
                                    } finally {
                                        isGenerating = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Rose700,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("case_sheet_generate_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedMothers.size == 1) {
                                    "Generate Full PDF"
                                } else {
                                    "Generate PDF (${selectedMothers.size})"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    } else {
                        Button(
                            onClick = { result = null },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal700,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("case_sheet_regenerate_btn")
                        ) {
                            Text(
                                text = "Change Format",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CaseSheetStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = fg,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExportModeRadioCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Teal50 else Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Teal700 else Stone200,
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = Teal700)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Teal700 else Stone500,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) Teal800 else Stone900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = Stone500,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
