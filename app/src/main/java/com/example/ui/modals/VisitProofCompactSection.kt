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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.domain.AncProofStorageManager
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone300
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone900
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
internal fun VisitProofCompactSection(
    ancId: String,
    motherName: String,
    proofs: List<AncProofEntity>,
    onAddProofFromUri: (Uri, String, String) -> Unit,
    onDeleteProofConfirmed: (AncProofEntity) -> Unit,
    onOpenFullVault: () -> Unit,
    onShowToast: (String, Boolean) -> Unit,
    defaultTag: String = "ANC Visit Proof",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAttachDialog by remember { mutableStateOf(false) }
    var activeZoomProof by remember { mutableStateOf<AncProofEntity?>(null) }
    var proofPendingDelete by remember { mutableStateOf<AncProofEntity?>(null) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Teal600.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .testTag("visit_proof_lab_reports_section")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row: Title + Count + compact + Attach Photo button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .clickable { onOpenFullVault() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Teal50),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Visit Proof / Lab Reports",
                            tint = Teal700,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Visit Proof / Lab Reports",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Stone900,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Emerald50
                            ) {
                                Text(
                                    text = "${proofs.size}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Emerald700,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = "NQAS રેકોર્ડ • max 1024px • ~80–150 KB",
                            fontSize = 10.sp,
                            color = Stone500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Teal600,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { showAttachDialog = true }
                        .testTag("compact_attach_photo_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Attach Photo",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "+ Attach Photo",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            if (proofs.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Stone50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Stone200, RoundedCornerShape(10.dp))
                        .clickable { showAttachDialog = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Teal600,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Hb Lab Report, USG, BP અથવા ANC Visit Proof ફોટો જોડો.",
                            fontSize = 11.sp,
                            color = Stone700,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    proofs.forEach { proof ->
                        CompactProofThumbnailItem(
                            proof = proof,
                            onClick = { activeZoomProof = proof }
                        )
                    }
                }
            }
        }
    }

    if (showAttachDialog) {
        QuickAttachProofDialog(
            motherName = motherName,
            initialTag = defaultTag,
            onDismiss = { showAttachDialog = false },
            onPhotoCaptured = { uri, tag, label ->
                showAttachDialog = false
                onAddProofFromUri(uri, tag, label)
            },
            onShowToast = onShowToast
        )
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
private fun CompactProofThumbnailItem(
    proof: AncProofEntity,
    onClick: () -> Unit
) {
    var thumbBitmap by remember(proof.filePath) { mutableStateOf<Bitmap?>(null) }
    val dateShort = remember(proof.capturedTimestamp) {
        SimpleDateFormat("dd/MM/yy", Locale.US).format(Date(proof.capturedTimestamp))
    }
    val displayLabel = remember(proof.caption, proof.visitTag) {
        proof.caption.trim().ifBlank { proof.visitTag }
    }

    LaunchedEffect(proof.filePath) {
        thumbBitmap = withContext(Dispatchers.IO) {
            AncProofStorageManager.loadBitmapFromVaultPath(proof.filePath, 240)
        }
    }

    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("compact_proof_thumb_${proof.proofId}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Stone100)
                .border(1.dp, Stone200, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = thumbBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = displayLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Teal600
                )
            }
        }
        Text(
            text = displayLabel,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Stone900,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = dateShort,
            fontSize = 9.sp,
            color = Stone500,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuickAttachProofDialog(
    motherName: String,
    initialTag: String = "ANC Visit Proof",
    onDismiss: () -> Unit,
    onPhotoCaptured: (Uri, String, String) -> Unit,
    onShowToast: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedTag by remember(initialTag) { mutableStateOf(initialTag) }
    var customLabel by remember { mutableStateOf("") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    val tagOptions = remember {
        listOf(
            "Hb Lab Report",
            "USG Report",
            "BP Reading",
            "ANC Visit Proof",
            "MCP Card",
            "ANC-1",
            "ANC-2",
            "ANC-3",
            "ANC-4"
        )
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            val finalLabel = customLabel.trim().ifBlank { selectedTag }
            onPhotoCaptured(uri, selectedTag, finalLabel)
        } else {
            pendingCameraFile?.delete()
            if (!success) {
                onShowToast("કેમેરા કેપ્ચર રદ થયું.", true)
            }
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val finalLabel = customLabel.trim().ifBlank { selectedTag }
            onPhotoCaptured(uri, selectedTag, finalLabel)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Stone200, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Attach Proof / Lab Report",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Stone900
                        )
                        Text(
                            text = motherName,
                            fontSize = 11.5.sp,
                            color = Stone500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Stone100)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Stone700,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "રિપોર્ટ / ફોટો પ્રકાર (Tag):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Stone700
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tagOptions.forEach { tag ->
                        val active = tag == selectedTag
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) Teal700 else Stone50,
                            modifier = Modifier
                                .border(1.dp, if (active) Teal700 else Stone300, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedTag = tag }
                        ) {
                            Text(
                                text = tag,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else Stone700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customLabel,
                    onValueChange = { customLabel = it },
                    label = { Text("વૈકલ્પિક નોંધ / લેબલ (Optional label)", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_attach_label_input")
                )

                Text(
                    text = "ઓટો-કમ્પ્રેશન: max 1024px • JPEG 65% (~80–150 KB). ડીલીટ કરતા પહેલા હંમેશા પુષ્ટિ પૂછાશે.",
                    fontSize = 10.5.sp,
                    color = Stone500,
                    lineHeight = 14.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            try {
                                val (tempFile, uri) = AncProofStorageManager.createTempCameraCaptureUri(context)
                                pendingCameraFile = tempFile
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
                            .testTag("quick_attach_camera_btn")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color.White, maxLines = 1, softWrap = false)
                    }

                    OutlinedButton(
                        onClick = {
                            galleryPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("quick_attach_gallery_btn")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Teal800, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Teal800, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
