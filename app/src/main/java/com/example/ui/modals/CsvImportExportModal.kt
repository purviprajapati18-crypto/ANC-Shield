package com.gp.ancshield.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.CalculatedWomanData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.MHMetrics
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.Indigo600
import com.gp.ancshield.ui.theme.NotoGujaratiFontFamily
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.Purple600
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone800
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800

@Composable
fun MonthlySummaryModal(
    metrics: MHMetrics,
    records: List<CalculatedWomanData>,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedMonth by remember { mutableStateOf("Current Month (ચાલુ માસ)") }
    var selectedLanguage by remember { mutableStateOf("bilingual") } // bilingual | gu | en
    var selectedReportType by remember { mutableStateOf("comprehensive") } // comprehensive | action_plan | hrp_focus | mamta_day
    var customNotes by remember { mutableStateOf("") }

    val summaryResponse = remember(selectedMonth, selectedLanguage, selectedReportType, customNotes, metrics, records) {
        InbuiltReportGenerator.generateInbuiltMonthlySummary(
            month = selectedMonth,
            subcenter = com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM"),
            phc = com.gp.ancshield.domain.AamProfileContext.displayPhcName(""),
            metrics = metrics,
            records = records,
            language = selectedLanguage,
            reportType = selectedReportType,
            customNotes = customNotes
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 18.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Teal800, Emerald600)))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                            Column {
                                Text(
                                    "માસિક સમીક્ષા અને ક્લિનિકલ અહેવાલ (Monthly Summary)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    "Inbuilt Instant Clinical Engine • ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")}",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                // Selectors bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone50)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Language & Report Type Pills
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val langs = listOf(
                            "bilingual" to "ગુજરાતી + English",
                            "gu" to "સંપૂર્ણ ગુજરાતી",
                            "en" to "English Official"
                        )
                        langs.forEach { (code, label) ->
                            val active = selectedLanguage == code
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) Teal600 else Color.White,
                                modifier = Modifier
                                    .border(1.dp, if (active) Teal600 else Stone200, RoundedCornerShape(8.dp))
                                    .clickable { selectedLanguage = code }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else Stone700,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        val types = listOf(
                            "comprehensive" to "સંપૂર્ણ સમીક્ષા",
                            "action_plan" to "એક્શન પ્લાન",
                            "hrp_focus" to "HRP & એનિમિયા",
                            "mamta_day" to "મમતા દિવસ"
                        )
                        types.forEach { (code, label) ->
                            val active = selectedReportType == code
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) Indigo600 else Color.White,
                                modifier = Modifier
                                    .border(1.dp, if (active) Indigo600 else Stone200, RoundedCornerShape(8.dp))
                                    .clickable { selectedReportType = code }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else Stone700,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customNotes,
                        onValueChange = { customNotes = it },
                        label = { Text("CHO વિશેષ નોંધ ઉમેરો (Optional Custom Notes)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Generated Report Preview
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Clinical KPI Summary Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MonthlyStatBadge(
                            label = "કુલ સગર્ભા (Total)",
                            value = "${metrics.totalRegistered}",
                            accent = Teal700,
                            bg = Emerald50
                        )
                        MonthlyStatBadge(
                            label = "High-Risk (HRP)",
                            value = "${metrics.highRiskCount}",
                            accent = Rose700,
                            bg = Rose50
                        )
                        MonthlyStatBadge(
                            label = "ગંભીર એનિમિયા (Hb<7)",
                            value = "${metrics.severeAnemiaCount}",
                            accent = Rose600,
                            bg = Rose50
                        )
                        MonthlyStatBadge(
                            label = "ચાલુ વિન્ડો (Active)",
                            value = "${metrics.ancVisitTimeNow}",
                            accent = Amber800,
                            bg = Amber50
                        )
                        MonthlyStatBadge(
                            label = "ચૂકી ગયેલ (Missed)",
                            value = "${metrics.ancMissedCount}",
                            accent = Purple600,
                            bg = Stone100
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProfessionalFormattedContent(
                                rawText = summaryResponse.report,
                                isUserBubble = false,
                                isErrorBubble = false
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            InbuiltReportGenerator.copyToClipboard(context, "Monthly Summary", summaryResponse.report)
                            onShowToast("માસિક અહેવાલ ક્લિપબોર્ડમાં કૉપિ થયો!")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            InbuiltReportGenerator.shareText(
                                context,
                                "${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("Ayushman Arogya Mandir")} Monthly Report",
                                summaryResponse.report
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp / Share", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val saved = withContext(Dispatchers.IO) {
                                    InbuiltReportGenerator.saveColorfulPdfDirectlyToDevice(
                                        context = context,
                                        title = "Monthly Maternal Health Summary (${summaryResponse.month})",
                                        slug = "Monthly_Summary",
                                        records = records
                                    )
                                }
                                onShowToast("કલરફુલ PDF ડિવાઇસમાં સીધી સેવ થઈ: ${saved.savedLocationDisplay}")
                                InbuiltReportGenerator.openPdfInViewer(context, saved)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF સેવ (Downloads)", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ImportSheetModal(
    isSyncing: Boolean,
    totalProofsCount: Int = 0,
    initialSheetUrl: String = InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL,
    onDismiss: () -> Unit,
    onSyncGoogleSheet: (String) -> Unit,
    onImportRawCsv: (String) -> Unit,
    onImportRawCsvWithLabel: ((String, String) -> Unit)? = null,
    onExportFullBackupZip: () -> Unit = {},
    onImportFullBackupZip: (android.net.Uri) -> Unit = {},
    onResetDefault: () -> Unit,
    onClearAllVillageData: () -> Unit = {},
    isAdminRole: Boolean = true
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var sheetUrl by remember(initialSheetUrl) { mutableStateOf(initialSheetUrl) }
    var rawCsvText by remember { mutableStateOf("") }

    val csvFileLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val (fileName, text) = withContext(Dispatchers.IO) {
                    val resolvedName = try {
                        context.contentResolver.query(
                            uri,
                            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                            null,
                            null,
                            null
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                                if (idx >= 0) cursor.getString(idx) else null
                            } else null
                        }
                    } catch (_: Exception) {
                        null
                    } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Uploaded CSV"

                    val content = try {
                        context.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                            .orEmpty()
                    } catch (_: Exception) {
                        ""
                    }
                    resolvedName to content
                }
                if (text.isNotBlank()) {
                    if (onImportRawCsvWithLabel != null) {
                        onImportRawCsvWithLabel(text, fileName)
                    } else {
                        onImportRawCsv(text)
                    }
                }
            }
        }
    }

    val zipRestoreLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onImportFullBackupZip(uri)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = Teal600)
                        Column {
                            Text("Google Sheet સિંક, CSV & પ્રૂફ વોલ્ટ ZIP બેકઅપ", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp, color = Stone900)
                            Text("ANC Shield • ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • Permanent Proof Vault ($totalProofsCount ફોટા)", fontSize = 11.sp, color = Stone500)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(color = Stone200)

                // Section 0: Full Backup & Restore ZIP Archive (including anc_proofs/ permanent images)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF5F3FF),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, Indigo600.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "📦 ૦. સંપૂર્ણ પ્રૂફ વોલ્ટ + ડેટાબેઝ ZIP બેકઅપ (Full Backup/Restore ZIP with anc_proofs/)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Indigo600
                        )
                        Text(
                            text = "સગર્ભા બહેનોના રેકોર્ડ્સ + તમામ કાયમી પ્રૂફ ફોટા (`anc_proofs/{ancId}/`, હાલ કુલ $totalProofsCount ફોટા) ને એક ZIP ફાઈલમાં બેકઅપ અથવા નવા ફોનમાં રિસ્ટોર કરો.",
                            fontSize = 11.sp,
                            color = Stone700
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onExportFullBackupZip,
                                colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_full_vault_zip_btn")
                            ) {
                                Text("⬇️ Export Full ZIP Backup", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                            }
                            OutlinedButton(
                                onClick = { zipRestoreLauncher.launch("application/zip") },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("restore_full_vault_zip_btn")
                            ) {
                                Text("⬆️ Restore ZIP Backup", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Indigo600)
                            }
                        }
                    }
                }

                // Section 1: Live Google Sheet Sync
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Emerald50,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("૧. Google Sheet Live Sync (શીટ જોડાણ)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Emerald700)
                        Text(
                            text = "Connected Link: ${InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL}",
                            fontSize = 11.sp,
                            color = Stone700
                        )
                        OutlinedTextField(
                            value = sheetUrl,
                            onValueChange = { sheetUrl = it },
                            label = { Text("Google Sheet URL અથવા Sheet ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    sheetUrl = InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL
                                    onSyncGoogleSheet(InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL)
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("ડિફોલ્ટ Sheet લિંક સેટ કરો", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Teal700)
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val target = sheetUrl.trim().ifBlank { InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL }
                                        context.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(target)
                                            )
                                        )
                                    } catch (_: Exception) {
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Google Sheet ખોલો", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Emerald700)
                            }
                        }
                        Button(
                            onClick = { onSyncGoogleSheet(sheetUrl) },
                            enabled = !isSyncing,
                            colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_sheet_sync_btn")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSyncing) "સિંક થઈ રહ્યું છે..." else "Google Sheet માંથી લાઈવ ડેટા સિંક કરો", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Section 2: Import CSV File from Device OR Paste Raw CSV/TSV
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Stone50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Stone200, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("૨. ડિવાઇસમાંથી Google Sheet (.csv) ફાઈલ પસંદ કરો અથવા પેસ્ટ કરો", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Stone800)
                        OutlinedButton(
                            onClick = { csvFileLauncher.launch("*/*") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pick_csv_file_btn")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, tint = Indigo600, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ડિવાઇસમાંથી ANC (.csv) ફાઈલ પસંદ કરો", color = Indigo600, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedTextField(
                            value = rawCsvText,
                            onValueChange = { rawCsvText = it },
                            label = { Text("અથવા અહીં Excel / Google Sheet ની હરોળો પેસ્ટ કરો...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        )
                        Button(
                            onClick = { onImportRawCsv(rawCsvText) },
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CSV/TSV ડેટા ઈમ્પોર્ટ કરો", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Section 3: Field Deployment Data Management (Clear Sample Data OR Restore Morjadi 55 Records)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Rose50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Rose100, RoundedCornerShape(14.dp))
                ) {
                    if (isAdminRole) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "૩. ફિલ્ડ ડિપ્લોયમેન્ટ સેટિંગ્સ (Reset / Clear All Village Data)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Rose700
                            )
                            Text(
                                text = "નવા પેટાકેન્દ્ર/ગામમાં ફિલ્ડ ઉપયોગ શરૂ કરતા પહેલાં બિલ્ટ-ઇન સેમ્પલ CSV ડેટા સંપૂર્ણપણે સાફ કરવા માટે નીચેનું બટન વાપરો.",
                                fontSize = 11.sp,
                                color = Stone700
                            )
                            Button(
                                onClick = onClearAllVillageData,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Rose600,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clear_all_village_data_btn")
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ગામનો તમામ ડેટા સાફ કરો (Reset / Clear All Village Data)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onResetDefault,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("reset_morjadi_default_btn")
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, tint = Teal700, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("સેમ્પલ શીટ (55 રેકોર્ડ્સ) લોડ કરો", color = Teal800, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(10.dp)) {
                        Text("બંધ કરો")
                    }
                }
            }
        }
    }
}

@Composable
internal fun MonthlyStatBadge(
    label: String,
    value: String,
    accent: Color,
    bg: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = Modifier.border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = accent
            )
            Text(
                text = label,
                fontFamily = NotoGujaratiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp,
                color = Stone700
            )
        }
    }
}
