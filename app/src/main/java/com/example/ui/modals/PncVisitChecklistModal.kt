package com.gp.ancshield.ui.modals

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.domain.AncProofStorageManager
import com.gp.ancshield.domain.ChecklistCategory
import com.gp.ancshield.domain.PncChecklistItemDef
import com.gp.ancshield.domain.PncVisitChecklistManager
import com.gp.ancshield.domain.PncVisitChecklistRecord
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber700
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFamily
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone600
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal200
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PncVisitChecklistModal(
    motherName: String,
    ancId: String,
    visitKey: String,
    pncDayNumber: Int?,
    scheduledDateStr: String,
    isStillbirth: Boolean,
    isCurrentlyCompleted: Boolean,
    initialChecklist: PncVisitChecklistRecord?,
    visitProofs: List<AncProofEntity>,
    currentStaffName: String,
    defaultBabyWeight: String,
    onDismiss: () -> Unit,
    onSaveChecklist: (PncVisitChecklistRecord) -> Unit,
    onClearVisit: () -> Unit,
    onAddProofFromUri: (Uri, String, String) -> Unit,
    onDeleteProofConfirmed: (AncProofEntity) -> Unit,
    onShowToast: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val isInfant = remember(visitKey) { PncVisitChecklistManager.isInfantVisitKey(visitKey) }
    val checklistDefs = remember(visitKey, isStillbirth) {
        PncVisitChecklistManager.checklistDefsForVisit(visitKey, isStillbirth)
    }
    val maternalDefs = remember(checklistDefs) {
        checklistDefs.filter { it.category == ChecklistCategory.MATERNAL }
    }
    val newbornDefs = remember(checklistDefs) {
        checklistDefs.filter { it.category == ChecklistCategory.NEWBORN }
    }
    val infantDefs = remember(checklistDefs) {
        checklistDefs.filter { it.category == ChecklistCategory.INFANT }
    }

    var checkedItems by remember(visitKey, initialChecklist) {
        mutableStateOf(initialChecklist?.checkedItems ?: emptySet())
    }
    var motherBp by remember(visitKey, initialChecklist) {
        mutableStateOf(initialChecklist?.motherBp.orEmpty())
    }
    var motherTempF by remember(visitKey, initialChecklist) {
        mutableStateOf(initialChecklist?.motherTempF.orEmpty())
    }
    var babyWeightKg by remember(visitKey, initialChecklist, defaultBabyWeight) {
        mutableStateOf(initialChecklist?.babyWeightKg.orEmpty().ifBlank { defaultBabyWeight })
    }
    var babyTempF by remember(visitKey, initialChecklist) {
        mutableStateOf(initialChecklist?.babyTempF.orEmpty())
    }
    var dangerSignFlag by remember(visitKey, initialChecklist) {
        mutableStateOf(initialChecklist?.dangerSignFlag ?: false)
    }
    var visitNotes by remember(visitKey, initialChecklist) {
        mutableStateOf(initialChecklist?.notes.orEmpty())
    }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var activeZoomProof by remember { mutableStateOf<AncProofEntity?>(null) }
    var proofPendingDelete by remember { mutableStateOf<AncProofEntity?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onAddProofFromUri(uri, visitKey, "${PncVisitChecklistManager.displayTitleForVisitKey(visitKey)} Proof")
        } else {
            pendingCameraFile?.delete()
            if (!success) {
                onShowToast("કેમેરા કેપ્ચર રદ થયું.", true)
            }
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddProofFromUri(uri, visitKey, "${PncVisitChecklistManager.displayTitleForVisitKey(visitKey)} Proof")
        }
    }

    val hasProof = visitProofs.isNotEmpty()
    val checkedCount = checklistDefs.count { it.key in checkedItems }
    val titleText = remember(visitKey) { PncVisitChecklistManager.displayTitleForVisitKey(visitKey) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = Color.White,
            tabletMaxWidth = 600.dp,
            tabletMaxHeightFraction = 0.92f
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = if (isInfant) Teal50 else Emerald50,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = titleText,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.5.sp,
                                color = if (isInfant) Teal800 else Emerald700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$motherName • $ancId • Due: $scheduledDateStr",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Stone700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("pnc_checklist_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close checklist",
                                tint = Stone700
                            )
                        }
                    }
                }
                HorizontalDivider(color = Stone200, thickness = 1.dp)

                // Scrollable body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Completion Meta Badge
                    if (isCurrentlyCompleted && initialChecklist != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Emerald50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Emerald100, RoundedCornerShape(10.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = Emerald600,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = buildString {
                                        append("પૂર્ણ થયેલ")
                                        if (initialChecklist.completedAt.isNotBlank()) append(" • ${initialChecklist.completedAt}")
                                        if (initialChecklist.completedBy.isNotBlank()) append(" • by ${initialChecklist.completedBy}")
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald700
                                )
                            }
                        }
                    }

                    // 1. VISIT PHOTO PROOF SECTION (Prominent)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (hasProof) Emerald50.copy(alpha = 0.55f) else Amber50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.2.dp,
                                if (hasProof) Emerald600.copy(alpha = 0.45f) else Amber700.copy(alpha = 0.5f),
                                RoundedCornerShape(14.dp)
                            )
                            .testTag("pnc_visit_proof_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (hasProof) Icons.Default.VerifiedUser else Icons.Default.WarningAmber,
                                        contentDescription = "Photo Proof Status",
                                        tint = if (hasProof) Emerald700 else Amber800,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (hasProof) "Visit Photo Proof Attached (${visitProofs.size})" else "Visit Photo Proof Pending",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = if (hasProof) Emerald700 else Amber800
                                        )
                                        Text(
                                            text = "Tag: $visitKey • ફોટો પ્રૂફ જોડો (NQAS રેકોર્ડ)",
                                            fontSize = 10.5.sp,
                                            color = Stone600
                                        )
                                    }
                                }
                            }

                            if (visitProofs.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    visitProofs.forEach { proof ->
                                        ChecklistProofThumb(
                                            proof = proof,
                                            onClick = { activeZoomProof = proof },
                                            onDelete = { proofPendingDelete = proof }
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        try {
                                            val (file, uri) = AncProofStorageManager.createTempCameraCaptureUri(context)
                                            pendingCameraFile = file
                                            pendingCameraUri = uri
                                            takePictureLauncher.launch(uri)
                                        } catch (_: Exception) {
                                            onShowToast("કેમેરા ખોલી શકાયો નહીં.", true)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Teal700,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("pnc_visit_camera_btn")
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Take Photo", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                }
                                OutlinedButton(
                                    onClick = {
                                        pickPhotoLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("pnc_visit_gallery_btn")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Teal800, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gallery", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Teal800, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }

                    // 2. VITALS INPUTS
                    Text(
                        text = "ક્લિનિકલ માપ / Vitals",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Stone900
                    )
                    if (!isInfant) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = motherBp,
                                onValueChange = { motherBp = it },
                                label = { Text("Mother BP (e.g. 120/80)", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pnc_visit_mother_bp")
                            )
                            OutlinedTextField(
                                value = motherTempF,
                                onValueChange = { motherTempF = it },
                                label = { Text("Mother Temp (°F)", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pnc_visit_mother_temp")
                            )
                        }
                    }
                    if (!isStillbirth) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = babyWeightKg,
                                onValueChange = { babyWeightKg = it },
                                label = { Text("Baby Weight (kg)", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pnc_visit_baby_wt")
                            )
                            OutlinedTextField(
                                value = babyTempF,
                                onValueChange = { babyTempF = it },
                                label = { Text("Baby Temp (°F)", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pnc_visit_baby_temp")
                            )
                        }
                    }

                    // 3. CHECKLIST SECTIONS
                    if (maternalDefs.isNotEmpty()) {
                        ChecklistGroupCard(
                            title = "માતાની તપાસ / Maternal Checklist",
                            accentColor = Emerald700,
                            bgColor = Emerald50,
                            items = maternalDefs,
                            checkedItems = checkedItems,
                            onToggle = { key ->
                                checkedItems = if (key in checkedItems) checkedItems - key else checkedItems + key
                            }
                        )
                    }

                    if (newbornDefs.isNotEmpty()) {
                        ChecklistGroupCard(
                            title = "નવજાત શિશુની તપાસ / Newborn Checklist",
                            accentColor = Teal800,
                            bgColor = Teal50,
                            items = newbornDefs,
                            checkedItems = checkedItems,
                            onToggle = { key ->
                                checkedItems = if (key in checkedItems) checkedItems - key else checkedItems + key
                            }
                        )
                    }

                    if (infantDefs.isNotEmpty()) {
                        ChecklistGroupCard(
                            title = "બાળ ફોલો-અપ ચેકલિસ્ટ / Infant Milestone Checklist",
                            accentColor = Teal800,
                            bgColor = Teal50,
                            items = infantDefs,
                            checkedItems = checkedItems,
                            onToggle = { key ->
                                checkedItems = if (key in checkedItems) checkedItems - key else checkedItems + key
                            }
                        )
                    }

                    // Danger Sign Escalation Switch
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (dangerSignFlag) Rose50 else Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (dangerSignFlag) Rose600.copy(alpha = 0.6f) else Stone200,
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "જોખમી ચિહ્ન મળ્યું? (Danger Sign Alert)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = if (dangerSignFlag) Rose700 else Stone900
                                )
                                Text(
                                    text = "તાત્કાલિક PHC/CHC/SNCU રિફરલ માટે ફ્લેગ કરો",
                                    fontSize = 10.5.sp,
                                    color = if (dangerSignFlag) Rose700 else Stone500
                                )
                            }
                            Switch(
                                checked = dangerSignFlag,
                                onCheckedChange = { dangerSignFlag = it },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = Rose600,
                                    checkedThumbColor = Color.White
                                ),
                                modifier = Modifier.testTag("pnc_visit_danger_switch")
                            )
                        }
                    }

                    // Visit Notes
                    OutlinedTextField(
                        value = visitNotes,
                        onValueChange = { visitNotes = it },
                        label = { Text("વિઝિટ નોંધ / Clinical Notes", fontSize = 12.sp) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pnc_visit_notes_input")
                    )

                    if (!hasProof) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Amber50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Amber100, RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "નોંધ: ફોટો પ્રૂફ હજુ જોડ્યો નથી. તમે અત્યારે સેવ કરી શકો છો, પણ આ વિઝિટ 'No Photo' તરીકે પેન્ડિંગ રિમાઇન્ડરમાં દેખાશે.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Amber800,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = Stone200, thickness = 1.dp)

                // Sticky Bottom Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isCurrentlyCompleted || initialChecklist != null) {
                        OutlinedButton(
                            onClick = onClearVisit,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pnc_visit_clear_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Mark Pending",
                                tint = Rose700,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pending", color = Rose700, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        }
                    }

                    Button(
                        onClick = {
                            val record = PncVisitChecklistRecord(
                                visitKey = visitKey,
                                completedAt = initialChecklist?.completedAt?.ifBlank { PncVisitChecklistManager.formatCurrentDateDdMmYyyy() }
                                    ?: PncVisitChecklistManager.formatCurrentDateDdMmYyyy(),
                                completedBy = currentStaffName.ifBlank { initialChecklist?.completedBy.orEmpty() },
                                checkedItems = checkedItems,
                                motherBp = motherBp.trim(),
                                motherTempF = motherTempF.trim(),
                                babyWeightKg = babyWeightKg.trim(),
                                babyTempF = babyTempF.trim(),
                                dangerSignFlag = dangerSignFlag,
                                notes = visitNotes.trim()
                            )
                            onSaveChecklist(record)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isInfant) Teal700 else Emerald600,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pnc_visit_save_btn")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Save Visit ($checkedCount/${checklistDefs.size})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }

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
private fun ChecklistGroupCard(
    title: String,
    accentColor: Color,
    bgColor: Color,
    items: List<PncChecklistItemDef>,
    checkedItems: Set<String>,
    onToggle: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bgColor)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${items.count { it.key in checkedItems }}/${items.size}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = accentColor
                )
            }
            items.forEachIndexed { idx, def ->
                val checked = def.key in checkedItems
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggle(def.key) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("pnc_check_item_${def.key}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggle(def.key) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = accentColor,
                            uncheckedColor = Stone500
                        )
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = def.labelEn,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone900
                        )
                        Text(
                            text = def.labelGu,
                            fontSize = 10.5.sp,
                            color = Stone500
                        )
                    }
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(color = Stone100, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun ChecklistProofThumb(
    proof: AncProofEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var bmp by remember(proof.filePath) { mutableStateOf<Bitmap?>(null) }
    val dateLabel = remember(proof.capturedTimestamp) {
        SimpleDateFormat("dd/MM", Locale.US).format(Date(proof.capturedTimestamp))
    }
    LaunchedEffect(proof.filePath) {
        bmp = withContext(Dispatchers.IO) {
            AncProofStorageManager.loadBitmapFromVaultPath(proof.filePath, 220)
        }
    }
    Box(
        modifier = Modifier
            .size(84.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Stone100)
            .border(1.dp, Teal200, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("pnc_visit_proof_thumb_${proof.proofId}")
    ) {
        val loaded = bmp
        if (loaded != null) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = proof.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Teal600)
            }
        }
        Surface(
            color = Color.Black.copy(alpha = 0.58f),
            shape = RoundedCornerShape(topStart = 6.dp),
            modifier = Modifier.align(Alignment.BottomEnd)
        ) {
            Text(
                text = dateLabel,
                fontSize = 9.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Rose600.copy(alpha = 0.9f))
                .clickable { onDelete() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Delete proof photo",
                tint = Color.White,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}
