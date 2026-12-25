package com.gp.ancshield.ui.modals

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.ZoomIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.domain.AncMultimodalAiScanner
import com.gp.ancshield.domain.AncProofStorageManager
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber600
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Blue50
import com.gp.ancshield.ui.theme.Blue600
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.Indigo600
import com.gp.ancshield.ui.theme.JetBrainsMonoFamily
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reusable AI Multimodal Vision Scanner (Lab Slip / USG Report) + "Speak Visit Note" Voice-to-Form
 * Assistant Bar for `AncVisitEntryModal`, `MotherDetailModal`, and `NewMotherModal`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiMultimodalVisitAssistantCard(
    ancId: String,
    motherName: String,
    editedRecord: PregnantWomanRecord,
    onRecordAutofilled: (PregnantWomanRecord, String) -> Unit,
    onSaveProofToVault: (Bitmap, String, String, String) -> Unit,
    onShowToast: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isVisionScanning by remember { mutableStateOf(false) }
    var isVoiceParsing by remember { mutableStateOf(false) }
    var showVoiceDictationSheet by remember { mutableStateOf(false) }
    var showSourcePickerSheet by remember { mutableStateOf(false) }
    var selectedScanTag by remember { mutableStateOf("Lab Report") }
    var aiVerifiedBannerText by remember { mutableStateOf<String?>(null) }
    var aiVerifiedSourceTitle by remember { mutableStateOf("AI Extracted — Verify & Save") }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    fun executeVisionScanOnBitmap(bitmap: Bitmap, tagLabel: String) {
        isVisionScanning = true
        coroutineScope.launch {
            try {
                val extraction = AncMultimodalAiScanner.scanLabOrUsgReportBitmap(bitmap)
                val updatedRec = AncMultimodalAiScanner.applyLabUsgExtractionToRecord(editedRecord, extraction)
                val summaryBanner = AncMultimodalAiScanner.formatLabUsgBannerSummary(extraction)
                aiVerifiedSourceTitle = "AI Extracted (${extraction.modelUsed}) — Verify & Save"
                aiVerifiedBannerText = summaryBanner
                onRecordAutofilled(updatedRec, summaryBanner)
                onSaveProofToVault(
                    bitmap,
                    tagLabel,
                    "$tagLabel • AI Scanned (${SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())})",
                    summaryBanner
                )
                onShowToast("AI સ્કેન પૂર્ણ: વિગતો ઓટો-ફિલ થઈ અને પ્રૂફ વોલ્ટમાં સેવ થઈ!", false)
            } catch (e: Exception) {
                // Still save the captured photo into the permanent Proof Vault even if offline/AI unavailable
                onSaveProofToVault(
                    bitmap,
                    tagLabel,
                    "$tagLabel (${SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())})",
                    ""
                )
                onShowToast("ફોટો પ્રૂફ વોલ્ટમાં સેવ થયો (AI સ્કેન: ${e.localizedMessage ?: "નેટવર્ક ચકાસો"})", true)
            } finally {
                isVisionScanning = false
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    AncProofStorageManager.decodeDownscaledBitmapFromUri(context, uri, 1600)
                }
                if (bmp != null) {
                    executeVisionScanOnBitmap(bmp, selectedScanTag)
                } else {
                    onShowToast("ફોટો વાંચવામાં નિષ્ફળ.", true)
                }
            }
        }
    }

    val fullCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val file = pendingCameraFile
        if (success && file != null && file.exists()) {
            coroutineScope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    AncProofStorageManager.loadBitmapFromVaultPath(file.absolutePath, 1600)
                }
                file.delete()
                if (bmp != null) {
                    executeVisionScanOnBitmap(bmp, selectedScanTag)
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFEEF2FF),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Indigo600.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(Indigo600, Purple600, Teal600))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "AI Vision Scanner & Voice-to-Form Autofill",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = Stone900
                        )
                        Text(
                            text = "લેબ / USG રિપોર્ટ ફોટો સ્કેન કરો અથવા બોલીને વિઝિટ વિગતો ઓટો-ફિલ કરો",
                            fontSize = 11.sp,
                            color = Stone700
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showSourcePickerSheet = true },
                    enabled = !isVisionScanning && !isVoiceParsing,
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_scan_lab_usg_btn")
                ) {
                    if (isVisionScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.DocumentScanner,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isVisionScanning) "AI સ્કેનિંગ..." else "Scan & Autofill with AI",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = { showVoiceDictationSheet = true },
                    enabled = !isVisionScanning && !isVoiceParsing,
                    colors = ButtonDefaults.buttonColors(containerColor = Teal700),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("speak_visit_note_btn")
                ) {
                    if (isVoiceParsing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isVoiceParsing) "પાર્સિંગ..." else "Speak Visit Note",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // "AI Extracted — Verify & Save" Banner
            AnimatedVisibility(visible = !aiVerifiedBannerText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Emerald50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, Emerald600, RoundedCornerShape(12.dp))
                        .testTag("ai_extracted_verify_save_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Emerald700,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "AI Extracted — Verify & Save",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = Emerald700
                                )
                            }
                            Text(
                                text = "✕",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Stone500,
                                modifier = Modifier.clickable { aiVerifiedBannerText = null }
                            )
                        }
                        Text(
                            text = aiVerifiedBannerText.orEmpty(),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Stone800
                        )
                        Text(
                            text = "ફોર્મના સંબંધિત ખાનાઓ ઓટો-ફિલ થયા છે અને સ્કેન કરેલ ફોટો કાયમી પ્રૂફ વોલ્ટમાં સેવ થયો છે.",
                            fontSize = 10.5.sp,
                            color = Emerald700
                        )
                    }
                }
            }
        }
    }

    // Source Picker Dialog for AI Lab Slip & USG Scanner
    if (showSourcePickerSheet) {
        Dialog(onDismissRequest = { showSourcePickerSheet = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI Lab Slip & USG Vision Scanner",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Stone900
                        )
                        IconButton(onClick = { showSourcePickerSheet = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Text(
                        text = "રિપોર્ટનો પ્રકાર પસંદ કરો (સ્કેન કરેલ ફોટો આપોઆપ $motherName ના કાયમી Proof Vault માં પણ સેવ થશે):",
                        fontSize = 12.sp,
                        color = Stone700
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Lab Report", "USG", "Mamta Card", "ANC-1", "ANC-2", "ANC-3", "ANC-4").forEach { tag ->
                            val selected = selectedScanTag == tag
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Indigo600 else Stone100,
                                modifier = Modifier
                                    .clickable { selectedScanTag = tag }
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else Stone800,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                showSourcePickerSheet = false
                                val (file, uri) = AncProofStorageManager.createTempCameraCaptureUri(context)
                                pendingCameraFile = file
                                fullCameraLauncher.launch(uri)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal700,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("કેમેરા (Camera)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Button(
                            onClick = {
                                showSourcePickerSheet = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Indigo600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ગેલેરી (Gallery)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // "Speak Visit Note" Voice Dictation & AI Structured Parser Modal
    if (showVoiceDictationSheet) {
        SpeakVisitNoteAiDialog(
            motherName = motherName,
            isParsing = isVoiceParsing,
            onDismiss = { showVoiceDictationSheet = false },
            onParseSpokenNote = { spokenNote ->
                isVoiceParsing = true
                coroutineScope.launch {
                    try {
                        val extracted = AncMultimodalAiScanner.parseSpokenVisitNote(spokenNote)
                        val updatedRec = AncMultimodalAiScanner.applyVoiceExtractionToRecord(editedRecord, extracted)
                        val summaryBanner = AncMultimodalAiScanner.formatVoiceBannerSummary(extracted)
                        aiVerifiedSourceTitle = "AI Voice Extracted (${extracted.modelUsed}) — Verify & Save"
                        aiVerifiedBannerText = summaryBanner
                        onRecordAutofilled(updatedRec, summaryBanner)
                        showVoiceDictationSheet = false
                        onShowToast("વોઇસ નોંધ પરથી વિઝિટ વિગતો ઓટો-ફિલ થઈ ગઈ!", false)
                    } catch (e: Exception) {
                        onShowToast("વોઇસ પાર્સિંગમાં ક્ષતિ: ${e.localizedMessage ?: "કૃપા કરીને ફરી પ્રયાસ કરો"}", true)
                    } finally {
                        isVoiceParsing = false
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpeakVisitNoteAiDialog(
    motherName: String,
    isParsing: Boolean,
    onDismiss: () -> Unit,
    onParseSpokenNote: (String) -> Unit
) {
    var transcriptText by remember { mutableStateOf("") }
    var speechStatusHint by remember {
        mutableStateOf("માઇક્રોફોન દબાવી ગુજરાતી, હિન્દી અથવા English માં વિઝિટ નોંધ બોલો અથવા નીચે લખો.")
    }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                transcriptText = if (transcriptText.isBlank()) spoken else "$transcriptText, $spoken"
                speechStatusHint = "અવાજ ઓળખાયો — હવે 'AI Autofill' દબાવો."
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Teal700),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Speak Visit Note (AI Autofill)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Stone900
                            )
                            Text(
                                text = "સગર્ભા: $motherName • Gujarati / Hindi / English",
                                fontSize = 11.sp,
                                color = Stone500
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = speechStatusHint,
                    fontSize = 11.5.sp,
                    color = Stone700
                )

                // Microphone Launch Buttons (Gujarati & English)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                    )
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "gu-IN")
                                    putExtra(
                                        RecognizerIntent.EXTRA_PROMPT,
                                        "ગુજરાતી અથવા English માં ANC વિઝિટ નોંધ બોલો..."
                                    )
                                }
                                speechRecognizerLauncher.launch(intent)
                            } catch (_: Exception) {
                                speechStatusHint = "આ ડિવાઇસ/એમ્યુલેટરમાં વોઇસ રેકગ્નાઇઝર ઉપલબ્ધ નથી — નીચેનું ઉદાહરણ પસંદ કરો અથવા ટાઇપ કરો."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ગુજરાતી માઇક (gu-IN)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            try {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                    )
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                                    putExtra(
                                        RecognizerIntent.EXTRA_PROMPT,
                                        "Speak clinical visit update (e.g. ANC-3 done today, weight 54 kg, BP 130/84, Hb 10.2)..."
                                    )
                                }
                                speechRecognizerLauncher.launch(intent)
                            } catch (_: Exception) {
                                speechStatusHint = "આ ડિવાઇસ/એમ્યુલેટરમાં વોઇસ રેકગ્નાઇઝર ઉપલબ્ધ નથી — નીચેનું ઉદાહરણ પસંદ કરો અથવા ટાઇપ કરો."
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = Teal700, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("English / Hindi Mic", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Teal700)
                    }
                }

                OutlinedTextField(
                    value = transcriptText,
                    onValueChange = { transcriptText = it },
                    label = { Text("બોલાયેલ ક્લિનિકલ વાક્ય (Spoken Visit Note Transcript)") },
                    placeholder = {
                        Text("દા.ત. ANC-3 visit done today, weight 54 kg, BP 130/84, Hb 10.2, Td-2 given")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(105.dp)
                        .testTag("voice_note_transcript_input")
                )

                // Quick Clinical Dictation Samples for instant field / emulator testing
                Text(
                    text = "ઝડપી વોઇસ નમૂના (1-Tap Quick Dictation Examples):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Stone700
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val sampleSentences = listOf(
                        "ANC-3 (54kg, BP 130/84, Hb 10.2, Td-2)" to
                            "ANC-3 visit done today, weight 54 kg, BP 130/84, Hb 10.2, Td-2 given, all lab tests done",
                        "ગુજરાતી ANC-2 નોંધ (Hb 9.4, TD-2)" to
                            "આજે બીજી ANC તપાસ કરી, વજન 51 કિલો, BP 118/78, હિમોગ્લોબિન 9.4 gm%, TD-2 રસી આજે આપી",
                        "Severe Anemia HRP (Hb 6.6, BP 144/94)" to
                            "ANC-3 visit done today, weight 46 kg, BP 144/94, Hb 6.6, referred to CHC for Iron Sucrose"
                    )
                    sampleSentences.forEach { (shortChip, fullSentence) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Stone100,
                            modifier = Modifier
                                .border(1.dp, Stone200, RoundedCornerShape(8.dp))
                                .clickable { transcriptText = fullSentence }
                        ) {
                            Text(
                                text = shortChip,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Teal800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("રદ કરો")
                    }
                    Button(
                        onClick = {
                            if (transcriptText.isNotBlank()) {
                                onParseSpokenNote(transcriptText.trim())
                            }
                        },
                        enabled = !isParsing && transcriptText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("confirm_voice_ai_autofill_btn")
                    ) {
                        if (isParsing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isParsing) "AI પાર્સિંગ..." else "AI Autofill Visit Form",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated "પ્રૂફ અને દસ્તાવેજો (Visit Proofs & Declarations)" Vault Gallery Tab inside `MotherDetailModal`.
 * Permanently stores photos under `context.filesDir/anc_proofs/{ancId}/` and links them via `AncProofEntity`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MotherProofsVaultTabContent(
    ancId: String,
    motherName: String,
    proofsForMother: List<AncProofEntity>,
    editedRecord: PregnantWomanRecord,
    onRecordAutofilled: (PregnantWomanRecord, String) -> Unit,
    onAddProofFromUri: (Uri, String, String, String, ((AncProofEntity, Bitmap) -> Unit)?) -> Unit,
    onAddProofFromBitmap: (Bitmap, String, String, String) -> Unit,
    onUpdateProofAiSummary: (AncProofEntity, String, String) -> Unit,
    onDeleteProofConfirmed: (AncProofEntity) -> Unit,
    onShowToast: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var showAddProofDialog by remember { mutableStateOf(false) }
    var activeZoomProof by remember { mutableStateOf<AncProofEntity?>(null) }
    var proofPendingDelete by remember { mutableStateOf<AncProofEntity?>(null) }
    var scanningProofId by remember { mutableStateOf<String?>(null) }
    var aiExtractedBannerText by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "All" to "તમામ (${proofsForMother.size})",
        "Visit Photo" to "Visit Photo (${proofsForMother.count { AncProofStorageManager.getProofCategoryGroup(it.visitTag) == "Visit Photo" }})",
        "Lab / USG Report" to "Lab / USG (${proofsForMother.count { AncProofStorageManager.getProofCategoryGroup(it.visitTag) == "Lab / USG Report" }})",
        "Signed Declaration" to "Signed Declaration (${proofsForMother.count { AncProofStorageManager.getProofCategoryGroup(it.visitTag) == "Signed Declaration" }})",
        "Mamta Card" to "Mamta Card (${proofsForMother.count { AncProofStorageManager.getProofCategoryGroup(it.visitTag) == "Mamta Card" }})"
    )

    val filteredProofs = remember(proofsForMother, selectedCategoryFilter) {
        if (selectedCategoryFilter == "All") {
            proofsForMother
        } else {
            proofsForMother.filter {
                AncProofStorageManager.getProofCategoryGroup(it.visitTag) == selectedCategoryFilter
            }
        }
    }

    // Compact Single-Row Header for Permanent Proof Vault (minimizes vertical scroll)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Emerald50,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Teal600.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Teal700),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FolderSpecial,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "પ્રૂફ વોલ્ટ",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Stone900,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Teal700.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${proofsForMother.size}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Teal800,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "max 1024px • Cloud Sync (ANM↔CHO) • $ancId",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Stone700,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = { showAddProofDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Teal700,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("add_proof_camera_gallery_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "+ Add Proof",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    // AI Extracted — Verify & Save Banner when triggered from Proof Gallery
    AnimatedVisibility(visible = !aiExtractedBannerText.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Emerald50,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Emerald600, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI Extracted — Verify & Save",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Emerald700
                    )
                    Text(
                        text = "✕",
                        fontWeight = FontWeight.Bold,
                        color = Stone500,
                        modifier = Modifier.clickable { aiExtractedBannerText = null }
                    )
                }
                Text(
                    text = aiExtractedBannerText.orEmpty(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Stone800
                )
                Text(
                    text = "નીચે 'ફેરફાર સાચવો (Save Changes)' બટન દબાવી ઓટો-ફિલ થયેલ લેબ/USG વિગતો કન્ફર્મ કરો.",
                    fontSize = 11.sp,
                    color = Emerald700
                )
            }
        }
    }

    // Group Filter Chips
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { (key, label) ->
            val selected = selectedCategoryFilter == key
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (selected) Teal700 else Color.White,
                modifier = Modifier
                    .border(1.dp, if (selected) Teal700 else Stone200, RoundedCornerShape(99.dp))
                    .clickable { selectedCategoryFilter = key }
                    .testTag("proof_category_chip_$key")
            ) {
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) Color.White else Stone700,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }

    if (filteredProofs.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Stone50,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Stone200, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = null,
                    tint = Teal600,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "હજુ કોઈ પ્રૂફ ફોટો કે દસ્તાવેજ નથી",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = Stone800
                )
                Text(
                    text = "ANC મુલાકાત, લેબ/USG રિપોર્ટ, મમતા કાર્ડ અથવા Declaration સાચવવા '+ Add Proof' દબાવો.",
                    fontSize = 11.sp,
                    color = Stone500
                )
                Button(
                    onClick = { showAddProofDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Teal700,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        Icons.Default.AddAPhoto,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "+ પ્રથમ પ્રૂફ ઉમેરો",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            filteredProofs.forEach { proof ->
                ProofVaultItemCard(
                    proof = proof,
                    motherName = motherName,
                    isScanningAi = scanningProofId == proof.proofId,
                    onOpenZoomViewer = { activeZoomProof = proof },
                    onScanAndAutofillAi = { bitmap ->
                        scanningProofId = proof.proofId
                        coroutineScope.launch {
                            try {
                                val res = AncMultimodalAiScanner.scanLabOrUsgReportBitmap(bitmap)
                                val updatedRec = AncMultimodalAiScanner.applyLabUsgExtractionToRecord(editedRecord, res)
                                val summary = AncMultimodalAiScanner.formatLabUsgBannerSummary(res)
                                aiExtractedBannerText = summary
                                onRecordAutofilled(updatedRec, summary)
                                onUpdateProofAiSummary(proof, proof.caption, summary)
                                onShowToast("AI સ્કેન પૂર્ણ: $summary", false)
                            } catch (e: Exception) {
                                onShowToast("AI સ્કેન ક્ષતિ: ${e.localizedMessage ?: "નેટવર્ક ચકાસો"}", true)
                            } finally {
                                scanningProofId = null
                            }
                        }
                    },
                    onShareWhatsApp = {
                        AncProofStorageManager.shareProofImage(context, proof, motherName)
                    },
                    onExportPdf = {
                        coroutineScope.launch {
                            val pdfRes = withContext(Dispatchers.IO) {
                                AncProofStorageManager.exportAndShareSingleProofPdf(context, proof, motherName)
                            }
                            if (pdfRes != null) {
                                InbuiltReportGenerator.openPdfInViewer(context, pdfRes)
                            } else {
                                onShowToast("PDF જનરેટ કરવામાં ક્ષતિ.", true)
                            }
                        }
                    },
                    onRequestDelete = { proofPendingDelete = proof }
                )
            }
        }
    }

    // "+ Add Proof (Camera / Gallery)" Modal Dialog
    if (showAddProofDialog) {
        AddProofCaptureModal(
            ancId = ancId,
            motherName = motherName,
            onDismiss = { showAddProofDialog = false },
            onSaveFromUri = { uri, visitTag, caption, triggerAiScan ->
                showAddProofDialog = false
                onAddProofFromUri(uri, visitTag, caption, "") { savedProof, bmp ->
                    if (triggerAiScan) {
                        scanningProofId = savedProof.proofId
                        coroutineScope.launch {
                            try {
                                val res = AncMultimodalAiScanner.scanLabOrUsgReportBitmap(bmp)
                                val updatedRec = AncMultimodalAiScanner.applyLabUsgExtractionToRecord(editedRecord, res)
                                val summary = AncMultimodalAiScanner.formatLabUsgBannerSummary(res)
                                aiExtractedBannerText = summary
                                onRecordAutofilled(updatedRec, summary)
                                onUpdateProofAiSummary(savedProof, caption, summary)
                                onShowToast("AI સ્કેન પૂર્ણ અને પ્રૂફ સેવ થયો!", false)
                            } catch (e: Exception) {
                                onShowToast("પ્રૂફ સેવ થયો (AI સ્કેન: ${e.localizedMessage})", true)
                            } finally {
                                scanningProofId = null
                            }
                        }
                    }
                }
            },
            onSaveFromBitmap = { bmp, visitTag, caption, triggerAiScan ->
                showAddProofDialog = false
                if (triggerAiScan) {
                    coroutineScope.launch {
                        try {
                            val res = AncMultimodalAiScanner.scanLabOrUsgReportBitmap(bmp)
                            val updatedRec = AncMultimodalAiScanner.applyLabUsgExtractionToRecord(editedRecord, res)
                            val summary = AncMultimodalAiScanner.formatLabUsgBannerSummary(res)
                            aiExtractedBannerText = summary
                            onRecordAutofilled(updatedRec, summary)
                            onAddProofFromBitmap(bmp, visitTag, caption, summary)
                            onShowToast("AI સ્કેન પૂર્ણ અને પ્રૂફ સેવ થયો!", false)
                        } catch (_: Exception) {
                            onAddProofFromBitmap(bmp, visitTag, caption, "")
                        }
                    }
                } else {
                    onAddProofFromBitmap(bmp, visitTag, caption, "")
                }
            }
        )
    }

    // Full-screen zoomable viewer dialog
    activeZoomProof?.let { proof ->
        FullScreenZoomableProofDialog(
            proof = proof,
            motherName = motherName,
            onDismiss = { activeZoomProof = null },
            onShare = { AncProofStorageManager.shareProofImage(context, proof, motherName) },
            onRequestDelete = {
                val target = proof
                activeZoomProof = null
                proofPendingDelete = target
            }
        )
    }

    // Explicit Delete Confirmation Dialog (never deleted unless user confirms here)
    proofPendingDelete?.let { proof ->
        DeleteProofConfirmDialog(
            proof = proof,
            onDismiss = { proofPendingDelete = null },
            onConfirmDelete = {
                val target = proof
                proofPendingDelete = null
                onDeleteProofConfirmed(target)
            }
        )
    }
}

@Composable
internal fun ProofVaultItemCard(
    proof: AncProofEntity,
    motherName: String,
    isScanningAi: Boolean,
    onOpenZoomViewer: () -> Unit,
    onScanAndAutofillAi: (Bitmap) -> Unit,
    onShareWhatsApp: () -> Unit,
    onExportPdf: () -> Unit,
    onRequestDelete: () -> Unit
) {
    var thumbnailBitmap by remember(proof.filePath) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(proof.filePath) {
        thumbnailBitmap = withContext(Dispatchers.IO) {
            AncProofStorageManager.loadBitmapFromVaultPath(proof.filePath, 700)
        }
    }

    val categoryGroup = AncProofStorageManager.getProofCategoryGroup(proof.visitTag)
    val badgeColor = when (categoryGroup) {
        "Lab / USG Report" -> Blue600
        "Signed Declaration" -> Rose600
        "Mamta Card" -> Purple600
        else -> Teal700
    }
    val dateFormatted = remember(proof.capturedTimestamp) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(proof.capturedTimestamp))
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
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Thumbnail with Zoom Overlay
                Box(
                    modifier = Modifier
                        .size(94.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Stone100)
                        .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                        .clickable { onOpenZoomViewer() }
                        .testTag("proof_thumbnail_${proof.proofId}"),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = thumbnailBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = proof.caption,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = RoundedCornerShape(topStart = 8.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier.align(Alignment.BottomEnd)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ZoomIn,
                                    contentDescription = "Zoom",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text("Zoom", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text("ફોટો", fontSize = 11.sp, color = Stone500)
                    }
                }

                // Details Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = badgeColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${proof.visitTag} • $categoryGroup",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = dateFormatted,
                            fontSize = 10.sp,
                            fontFamily = JetBrainsMonoFamily,
                            color = Stone500
                        )
                    }

                    Text(
                        text = proof.caption.ifBlank { "${proof.visitTag} Proof" },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp,
                        color = Stone900
                    )

                    if (proof.extractedAiSummary.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Blue50,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "AI સ્કેન નિષ્કર્ષ: ${proof.extractedAiSummary}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Blue600,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Stone100)

            // Action Buttons Bar: Scan & Autofill with AI, WhatsApp Share, PDF, Delete Proof
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        thumbnailBitmap?.let { onScanAndAutofillAi(it) }
                    },
                    enabled = !isScanningAi && thumbnailBitmap != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Indigo600,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("proof_scan_ai_btn_${proof.proofId}")
                ) {
                    if (isScanningAi) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isScanningAi) "AI સ્કેનિંગ..." else "Scan & Autofill with AI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                OutlinedButton(
                    onClick = onShareWhatsApp,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Emerald600, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Emerald700)
                }

                OutlinedButton(
                    onClick = onExportPdf,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Teal700, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Teal700)
                }

                OutlinedButton(
                    onClick = onRequestDelete,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("delete_proof_btn_${proof.proofId}")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Rose600, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete Proof", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Rose700)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddProofCaptureModal(
    ancId: String,
    motherName: String,
    onDismiss: () -> Unit,
    onSaveFromUri: (Uri, String, String, Boolean) -> Unit,
    onSaveFromBitmap: (Bitmap, String, String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedTag by remember { mutableStateOf("Home Visit Photo") }
    var customCaption by remember { mutableStateOf("ANC-3 Home Visit Proof") }
    var autoRunAiScan by remember { mutableStateOf(false) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val isLabOrUsgTag = selectedTag == "Lab Report" || selectedTag == "USG" || selectedTag == "Mamta Card"

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onSaveFromUri(uri, selectedTag, customCaption.ifBlank { selectedTag }, autoRunAiScan || isLabOrUsgTag)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val file = pendingCameraFile
        if (success && file != null && file.exists()) {
            val bmp = AncProofStorageManager.loadBitmapFromVaultPath(file.absolutePath, 1600)
            file.delete()
            if (bmp != null) {
                onSaveFromBitmap(bmp, selectedTag, customCaption.ifBlank { selectedTag }, autoRunAiScan || isLabOrUsgTag)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "+ Add Proof (Camera / Gallery)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            color = Stone900
                        )
                        Text(
                            text = "સગર્ભા: $motherName ($ancId) • કાયમી પ્રૂફ વોલ્ટ",
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Text(
                    text = "૧. પ્રૂફ ટેગ પસંદ કરો (Visit Tag):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Stone800
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AncProofStorageManager.SUPPORTED_PROOF_TAGS.forEach { tag ->
                        val active = selectedTag == tag
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Teal700 else Stone100,
                            modifier = Modifier
                                .clickable {
                                    selectedTag = tag
                                    customCaption = when (tag) {
                                        "Signed Declaration" -> "HRP Referral Refusal Declaration"
                                        "Home Visit Photo" -> "ANC-3 Home Visit Proof"
                                        "Lab Report" -> "ANC Lab Investigation Slip"
                                        "USG" -> "Obstetric USG Sonography Report"
                                        else -> "$tag Visit Proof"
                                    }
                                    if (tag == "Lab Report" || tag == "USG") {
                                        autoRunAiScan = true
                                    }
                                }
                        ) {
                            Text(
                                text = tag,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else Stone800,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customCaption,
                    onValueChange = { customCaption = it },
                    label = { Text("પ્રૂફ લેબલ / વિગત (e.g. ANC-3 Home Visit Proof)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick label presets
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "ANC-3 Home Visit Proof",
                        "HRP Referral Refusal Declaration",
                        "Severe Anemia Counseling Declaration",
                        "Mamta Card Front & Back"
                    ).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Amber50,
                            modifier = Modifier
                                .border(1.dp, Amber600.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable { customCaption = preset }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Amber800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (autoRunAiScan || isLabOrUsgTag) Blue50 else Stone50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { autoRunAiScan = !autoRunAiScan }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (autoRunAiScan || isLabOrUsgTag) Indigo600 else Stone500,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (autoRunAiScan || isLabOrUsgTag) {
                                "ફોટો લેતા જ AI Vision દ્વારા Hb / Blood Group / USG વિગતો આપોઆપ સ્કેન અને ઓટો-ફિલ થશે"
                            } else {
                                "AI Vision Autofill બંધ (માત્ર પ્રૂફ ફોટો વોલ્ટમાં સેવ થશે — ટેપ કરી ચાલુ કરો)"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (autoRunAiScan || isLabOrUsgTag) Indigo600 else Stone700
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val (file, uri) = AncProofStorageManager.createTempCameraCaptureUri(context)
                            pendingCameraFile = file
                            cameraLauncher.launch(uri)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal700,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("capture_proof_camera_btn")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("કેમેરા (Camera)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    }

                    Button(
                        onClick = {
                            galleryPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Indigo600,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pick_proof_gallery_btn")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ગેલેરી (Gallery)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
internal fun FullScreenZoomableProofDialog(
    proof: AncProofEntity,
    motherName: String,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onRequestDelete: (() -> Unit)? = null
) {
    var fullBitmap by remember(proof.filePath) { mutableStateOf<Bitmap?>(null) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val sizeText = remember(proof.filePath) { AncProofStorageManager.getFormattedFileSize(proof.filePath) }
    val dateText = remember(proof.capturedTimestamp) {
        SimpleDateFormat("dd/MM/yy", Locale.US).format(Date(proof.capturedTimestamp))
    }

    LaunchedEffect(proof.filePath) {
        fullBitmap = withContext(Dispatchers.IO) {
            AncProofStorageManager.loadBitmapFromVaultPath(proof.filePath, 1400)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black.copy(alpha = 0.95f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "${proof.visitTag}${if (proof.caption.isNotBlank() && proof.caption != proof.visitTag) " • ${proof.caption}" else ""}",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append("$motherName • $dateText")
                                if (sizeText.isNotBlank()) append(" • $sizeText")
                            },
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = {
                                scale = if (scale > 1.5f) 1f else 2.2f
                                offset = Offset.Zero
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Toggle Zoom", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        if (onRequestDelete != null) {
                            IconButton(
                                onClick = onRequestDelete,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Rose600.copy(alpha = 0.85f))
                                    .testTag("zoom_proof_delete_btn")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Photo", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .testTag("zoom_proof_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Zoomable Image Canvas
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4.5f)
                                scale = newScale
                                offset = if (newScale > 1f) {
                                    Offset(
                                        x = (offset.x + pan.x).coerceIn(-900f, 900f),
                                        y = (offset.y + pan.y).coerceIn(-900f, 900f)
                                    )
                                } else {
                                    Offset.Zero
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = fullBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = proof.caption,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offset.x,
                                    translationY = offset.y
                                )
                        )
                    } else {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                if (proof.extractedAiSummary.isNotBlank()) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "AI સ્કેન સારાંશ: ${proof.extractedAiSummary}",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DeleteProofConfirmDialog(
    proof: AncProofEntity,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Rose100, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = Rose600,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = "પ્રૂફ દસ્તાવેજ કાયમી દૂર કરો? (Delete Proof?)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Stone900
                    )
                }
                Text(
                    text = "શું આપ ખરેખર '${proof.caption}' (${proof.visitTag}) ફોટો કાયમી પ્રૂફ વોલ્ટમાંથી ડિલીટ કરવા માંગો છો? આ ક્રિયા પૂર્વવત્ થઈ શકશે નહીં.",
                    fontSize = 12.5.sp,
                    color = Stone700
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(10.dp)) {
                        Text("રદ કરો (Keep Proof)")
                    }
                    Button(
                        onClick = onConfirmDelete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Rose600,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("confirm_delete_proof_btn")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("હા, Delete Proof", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
