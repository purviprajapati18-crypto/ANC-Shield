package com.gp.ancshield.ui.modals

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.R
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.material.icons.filled.FolderSpecial
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.domain.DeliveryDetails
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.PncDeliveryManager
import com.gp.ancshield.domain.SubVillageAndPmmvyManager
import com.gp.ancshield.ui.components.DynamicGestationalGrowthTimeline
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber600
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Blue600
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFamily
import com.gp.ancshield.ui.theme.Purple600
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MotherDetailModal(
    woman: CalculatedWomanData,
    proofsForMother: List<AncProofEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (PregnantWomanRecord) -> Unit,
    onSaveInline: (PregnantWomanRecord, String) -> Unit = { rec, _ -> onSave(rec) },
    onShareFullPdf: (CalculatedWomanData) -> Unit = {},
    onQuickRecordAnc: (Int) -> Unit,
    onAskGemini: (CalculatedWomanData) -> Unit,
    onAddProofFromUri: (Uri, String, String, String, ((AncProofEntity, Bitmap) -> Unit)?) -> Unit = { _, _, _, _, _ -> },
    onAddProofFromBitmap: (Bitmap, String, String, String) -> Unit = { _, _, _, _ -> },
    onUpdateProofAiSummary: (AncProofEntity, String, String) -> Unit = { _, _, _ -> },
    onDeleteProofConfirmed: (AncProofEntity) -> Unit = {},
    onRecordDelivery: (DeliveryDetails, PregnantWomanRecord) -> Unit = { details, rec ->
        onSave(PncDeliveryManager.applyDeliveryDetails(rec, details))
    },
    onMoveBackToAnc: () -> Unit = {},
    onShowToast: (String, Boolean) -> Unit = { _, _ -> },
    isAdminRole: Boolean = true,
    isVerified: Boolean = false,
    needsAdminReview: Boolean = false,
    onToggleVerify: (() -> Unit)? = null,
    onDeleteRecord: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0: Timeline, 1: ANC Dates & Voice/Vision, 2: TD Vaccine, 3: Lab Tests & AI Vision, 4: Proofs Vault, 5: Edit Full
    var editedRecord by remember(woman.id, woman.record) { mutableStateOf(woman.record) }
    var showReferralMamtaSlipModal by remember { mutableStateOf(false) }
    var showDeliveryEditorDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val currentDeliveryDetails = remember(editedRecord.notes) {
        PncDeliveryManager.extractDeliveryDetails(editedRecord)
    }
    val currentSubVillage = remember(editedRecord.notes, editedRecord.sc) {
        SubVillageAndPmmvyManager.extractSubVillage(editedRecord)
    }
    val currentPmmvyRecorded = remember(editedRecord.notes) {
        SubVillageAndPmmvyManager.isPmmvyStatusRecorded(editedRecord)
    }
    val currentPmmvyDone = remember(editedRecord.notes) {
        SubVillageAndPmmvyManager.isPmmvyDone(editedRecord)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = Color.White,
            tonalElevation = 8.dp,
            tabletMaxWidth = 680.dp,
            tabletMaxHeightFraction = 0.92f,
            fillHeightOnTablet = true
        ) { _ ->
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (woman.isCriticalHb) {
                                    listOf(Rose700, Rose600)
                                } else {
                                    listOf(Teal800, Teal600)
                                }
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(1.5.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.anc_shield_app_icon),
                                        contentDescription = "ANC Shield",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = woman.id,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Surface(
                                            color = Color.White.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "SC: ${woman.sc} | PHC: ${woman.phc}",
                                                fontSize = 11.sp,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = woman.name,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 19.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "ઉંમર: ${woman.age} વર્ષ • ગર્ભાવસ્થા: ${woman.gestationalAgeText} (T${woman.trimester}) • LMP: ${woman.lmp} • EDD: ${woman.edd}",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (isAdminRole && onDeleteRecord != null) {
                                    IconButton(
                                        onClick = { showDeleteConfirmDialog = true },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .testTag("modal_delete_mother_btn")
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete Record",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .testTag("close_mother_detail_modal")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(7.dp))

                        // Quick Action Pills inside Header
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Delivery -> PNC quick pill
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFD1FAE5),
                                modifier = Modifier
                                    .clickable { showDeliveryEditorDialog = true }
                                    .testTag("modal_record_delivery_pnc_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChildCare,
                                        contentDescription = "Delivery to PNC",
                                        tint = Emerald700,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (currentDeliveryDetails.isDelivered) {
                                            "PNC • ${currentDeliveryDetails.deliveryDate}"
                                        } else {
                                            "Delivery → PNC"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Emerald700,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // Verify pill (Admin toggleable; read-only badge for ANM when verified or pending CHO review)
                            if (isAdminRole || isVerified || needsAdminReview) {
                                val pillBg = when {
                                    isVerified -> Color(0xFFD1FAE5)
                                    needsAdminReview -> Color(0xFFFEF3C7)
                                    else -> Color.White.copy(alpha = 0.22f)
                                }
                                val pillFg = when {
                                    isVerified -> Emerald700
                                    needsAdminReview -> Amber800
                                    else -> Color.White
                                }
                                val pillLabel = when {
                                    isVerified -> "CHO Verified"
                                    needsAdminReview && isAdminRole -> "Pending Review • Mark Verified ✓"
                                    needsAdminReview -> "Pending CHO Review"
                                    else -> "Verify"
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = pillBg,
                                    modifier = Modifier
                                        .clickable(enabled = isAdminRole && onToggleVerify != null) {
                                            onToggleVerify?.invoke()
                                        }
                                        .testTag("modal_verify_entry_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (needsAdminReview && !isVerified) Icons.Default.Warning else Icons.Default.Verified,
                                            contentDescription = "CHO Verification",
                                            tint = pillFg,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = pillLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = pillFg,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFEF08A),
                                modifier = Modifier
                                    .clickable { showReferralMamtaSlipModal = true }
                                    .testTag("generate_referral_mamta_slip_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalHospital,
                                        contentDescription = null,
                                        tint = Color(0xFF854D0E),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Referral Slip",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF854D0E),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // 1-Tap Complete ANC Case-Sheet PDF Button
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFFE4E6),
                                modifier = Modifier
                                    .clickable { onShareFullPdf(woman) }
                                    .testTag("modal_share_full_pdf_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = "Share Full PDF",
                                        tint = Rose700,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Share Full PDF",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Rose700,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .clickable { activeSubTab = 4 }
                                    .testTag("header_open_proof_vault_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = Teal600, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "પ્રૂફ અને દસ્તાવેજો (${proofsForMother.size})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Teal800
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .clickable {
                                        val msg = "નમસ્તે ${woman.name} બહેન (ID: ${woman.id}), આપની સગર્ભાવસ્થા ${woman.gestationalAgeText} છે (EDD: ${woman.edd}). ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("પેટાકેન્દ્ર")} ખાતે ANC તપાસ અને આયર્ન/કેલ્શિયમ ગોળીઓ માટે સમયસર પધારશો. - ${com.gp.ancshield.domain.AamProfileContext.displaySignature()}"
                                        InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, msg)
                                    }
                                    .testTag("modal_whatsapp_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null, tint = Emerald600, modifier = Modifier.size(14.dp))
                                    Text("WhatsApp રીમાઇન્ડર", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Emerald700)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .clickable { InbuiltReportGenerator.dialPhoneNumber(context, woman.mobile) }
                                    .testTag("modal_call_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("કૉલ: ${woman.mobile}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .clickable { onAskGemini(woman) }
                                    .testTag("modal_ask_ai_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("AI ક્લિનિકલ સલાહ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Compute exact pending TD vaccines & Lab tests for this specific ANC record
                val td1Pending = editedRecord.td1.isBlank() ||
                    editedRecord.td1.equals("Not Given", true) ||
                    editedRecord.td1.equals("No", true) ||
                    editedRecord.td1 == "-"
                val td2Pending = editedRecord.td2.isBlank() ||
                    editedRecord.td2.equals("Not Given", true) ||
                    editedRecord.td2.equals("No", true) ||
                    editedRecord.td2 == "-"

                val specificPendingTdList = buildList {
                    if (td1Pending) add("TD-1")
                    if (td2Pending) add("TD-2")
                }

                val specificPendingLabList = buildList {
                    if (!editedRecord.bgRhDone.equals("Yes", true)) add("Blood Group/Rh")
                    if (!editedRecord.hivDone.equals("Yes", true)) add("HIV")
                    if (!editedRecord.hbsAgDone.equals("Yes", true)) add("HBsAg")
                    if (!editedRecord.sickleDone.equals("Yes", true)) add("Sickle Cell")
                }

                val isTdPending = specificPendingTdList.isNotEmpty()
                val isLabPending = specificPendingLabList.isNotEmpty()

                // Specific Pending Test & TD Indicator Strip for this ANC beneficiary
                if (isTdPending || isLabPending) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Amber50)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "બાકી ટેસ્ટ / રસી:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Amber800
                        )
                        specificPendingTdList.forEach { tdName ->
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color(0xFFF3E8FF),
                                modifier = Modifier
                                    .border(1.dp, Purple600.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                                    .clickable { activeSubTab = 2 }
                            ) {
                                Text(
                                    text = "$tdName બાકી",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Purple600,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        specificPendingLabList.forEach { labName ->
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Rose50,
                                modifier = Modifier
                                    .border(1.dp, Rose600.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                                    .clickable { activeSubTab = 3 }
                            ) {
                                Text(
                                    text = "$labName બાકી",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Rose700,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                val tdTabBadgeText = if (isTdPending) {
                    "બાકી: ${specificPendingTdList.joinToString(",")}"
                } else {
                    "પૂર્ણ"
                }
                val labTabBadgeText = if (isLabPending) {
                    "બાકી: ${specificPendingLabList.joinToString(",")}"
                } else {
                    "4/4 પૂર્ણ"
                }
                val proofTabBadgeText = "${proofsForMother.size} પ્રૂફ"

                val subTabs = listOf(
                    Triple("Timeline & પ્રગતિ", Icons.Default.Timeline, ""),
                    Triple("ANC મુલાકાત & તારીખો", Icons.Default.CalendarMonth, ""),
                    Triple("TD રસીકરણ એન્ટ્રી", Icons.Default.Vaccines, tdTabBadgeText),
                    Triple("લેબ ટેસ્ટ & Hb એન્ટ્રી", Icons.Default.Science, labTabBadgeText),
                    Triple("પ્રૂફ અને દસ્તાવેજો (Vault)", Icons.Default.FolderSpecial, proofTabBadgeText),
                    Triple("સંપૂર્ણ વિગત સંપાદન", Icons.Default.Edit, "")
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone100)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subTabs.forEachIndexed { idx, (label, icon, badgeLabel) ->
                        val selected = activeSubTab == idx
                        val hasPendingAlert = (idx == 2 && isTdPending) || (idx == 3 && isLabPending)
                        val selectedColor = when (idx) {
                            2 -> Purple600
                            3 -> Blue600
                            4 -> Teal800
                            else -> Teal600
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) selectedColor else Color.White,
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        selected -> selectedColor
                                        hasPendingAlert -> Rose600.copy(alpha = 0.55f)
                                        else -> Stone200
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { activeSubTab = idx }
                                .testTag("mother_detail_subtab_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else Stone700,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else Stone700
                                )
                                if (badgeLabel.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = when {
                                            selected -> Color.White.copy(alpha = 0.24f)
                                            hasPendingAlert -> Rose50
                                            else -> Emerald50
                                        }
                                    ) {
                                        Text(
                                            text = badgeLabel,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                selected -> Color.White
                                                hasPendingAlert -> Rose700
                                                else -> Emerald700
                                            },
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (activeSubTab) {
                        0 -> MotherTimelineTabContent(
                            woman = woman,
                            deliveryDetails = currentDeliveryDetails,
                            subVillage = currentSubVillage,
                            isPmmvyRecorded = currentPmmvyRecorded,
                            isPmmvyDone = currentPmmvyDone,
                            proofsForMother = proofsForMother,
                            onSelectSubVillage = { selectedVillage ->
                                val updated = SubVillageAndPmmvyManager.applySubVillage(editedRecord, selectedVillage)
                                editedRecord = updated
                                onSaveInline(updated, "Sub-Village: $selectedVillage સેવ થયું")
                            },
                            onSetPmmvyDone = { done ->
                                val updated = SubVillageAndPmmvyManager.applyPmmvyStatus(editedRecord, done)
                                editedRecord = updated
                                val label = if (done) "Done (પૂર્ણ)" else "Not Done (બાકી)"
                                onSaveInline(updated, "PMMVY Form: $label સેવ થયું")
                            },
                            onQuickRecordAnc = onQuickRecordAnc,
                            onOpenReferralSlip = { showReferralMamtaSlipModal = true },
                            onOpenDeliveryEditor = { showDeliveryEditorDialog = true },
                            onOpenProofsTab = { activeSubTab = 4 },
                            onAddProofFromUri = { uri, tag, label, summary ->
                                onAddProofFromUri(uri, tag, label, summary, null)
                            },
                            onDeleteProofConfirmed = onDeleteProofConfirmed,
                            onShowToast = onShowToast
                        )
                        1 -> MotherAncWindowsTabContent(
                            woman = woman,
                            editedRecord = editedRecord,
                            proofsForMother = proofsForMother,
                            onRecordChange = { editedRecord = it },
                            onQuickRecordAnc = onQuickRecordAnc,
                            onOpenTdTab = { activeSubTab = 2 },
                            onOpenLabTab = { activeSubTab = 3 },
                            onSaveProofToVault = onAddProofFromBitmap,
                            onAddProofFromUri = { uri, tag, label, summary ->
                                onAddProofFromUri(uri, tag, label, summary, null)
                            },
                            onShowToast = onShowToast
                        )
                        2 -> MotherTdVaccinationEntryTabContent(
                            editedRecord = editedRecord,
                            onRecordChange = { editedRecord = it }
                        )
                        3 -> MotherLabTestEntryTabContent(
                            ancId = woman.id,
                            motherName = woman.name,
                            editedRecord = editedRecord,
                            onRecordChange = { editedRecord = it },
                            onSaveProofToVault = onAddProofFromBitmap,
                            onShowToast = onShowToast
                        )
                        4 -> MotherProofsVaultTabContent(
                            ancId = woman.id,
                            motherName = woman.name,
                            proofsForMother = proofsForMother,
                            editedRecord = editedRecord,
                            onRecordAutofilled = { updated, _ -> editedRecord = updated },
                            onAddProofFromUri = onAddProofFromUri,
                            onAddProofFromBitmap = onAddProofFromBitmap,
                            onUpdateProofAiSummary = onUpdateProofAiSummary,
                            onDeleteProofConfirmed = onDeleteProofConfirmed,
                            onShowToast = onShowToast
                        )
                        5 -> MotherFullEditTabContent(
                            editedRecord = editedRecord,
                            onRecordChange = { editedRecord = it },
                            onSaveProofToVault = onAddProofFromBitmap,
                            onShowToast = onShowToast
                        )
                    }
                }

                HorizontalDivider(color = Stone200)

                // Footer Save / Cancel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone50)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "બંધ કરો",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone700,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Button(
                        onClick = { onSave(editedRecord) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal600,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("save_mother_changes_btn")
                    ) {
                        Icon(
                            Icons.Default.Save,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ફેરફાર સાચવો (Save)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }

    if (showReferralMamtaSlipModal) {
        ReferralMamtaSlipModal(
            woman = woman,
            onDismiss = { showReferralMamtaSlipModal = false }
        )
    }

    if (showDeliveryEditorDialog) {
        DeliveryEditorDialog(
            motherName = woman.name,
            ancId = woman.id,
            initialDetails = currentDeliveryDetails,
            onDismiss = { showDeliveryEditorDialog = false },
            onSaveDelivery = { details ->
                showDeliveryEditorDialog = false
                onRecordDelivery(details, editedRecord)
            },
            onMoveBackToAnc = if (currentDeliveryDetails.isDelivered) {
                {
                    showDeliveryEditorDialog = false
                    onMoveBackToAnc()
                }
            } else null
        )
    }

    if (showDeleteConfirmDialog && isAdminRole && onDeleteRecord != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("રેકોર્ડ ડિલીટ કરવો છે?", fontWeight = FontWeight.Bold) },
            text = {
                Text("'${woman.name}' (${woman.id}) નો ANC રેકોર્ડ કાયમી રીતે દૂર કરવામાં આવશે. આ માત્ર CHO (Admin) કરી શકે છે.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteRecord()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rose700,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_delete_mother_btn")
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("રદ કરો")
                }
            }
        )
    }
}

@Composable
internal fun MotherTimelineTabContent(
    woman: CalculatedWomanData,
    deliveryDetails: DeliveryDetails = DeliveryDetails(),
    subVillage: String = "",
    isPmmvyRecorded: Boolean = false,
    isPmmvyDone: Boolean = false,
    proofsForMother: List<AncProofEntity> = emptyList(),
    onSelectSubVillage: (String) -> Unit = {},
    onSetPmmvyDone: (Boolean) -> Unit = {},
    onQuickRecordAnc: (Int) -> Unit,
    onOpenReferralSlip: () -> Unit = {},
    onOpenDeliveryEditor: () -> Unit = {},
    onOpenProofsTab: () -> Unit = {},
    onAddProofFromUri: (Uri, String, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteProofConfirmed: (AncProofEntity) -> Unit = {},
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    // Delivery / PNC Action Card right inside ANC card
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Emerald50,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Emerald600.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable { onOpenDeliveryEditor() }
            .testTag("timeline_delivery_pnc_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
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
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Emerald700),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChildCare,
                        contentDescription = "Delivery",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (deliveryDetails.isDelivered) {
                            "PNC • પ્રસૂતિ તારીખ: ${deliveryDetails.deliveryDate}"
                        } else {
                            "પ્રસૂતિ થઈ ગઈ છે? (Record Delivery)"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Stone900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (deliveryDetails.isDelivered) {
                            "${deliveryDetails.deliveryType} • ${deliveryDetails.deliveryPlace} • તારીખ બદલવા ટેપ કરો"
                        } else {
                            "તારીખ નોંધતાં ANC માંથી PNC માં આપોઆપ ઉમેરાશે"
                        },
                        fontSize = 10.5.sp,
                        color = Emerald700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Emerald700
            ) {
                Text(
                    text = if (deliveryDetails.isDelivered) "Edit" else "+ PNC",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
    }

    // AAM Morjadi Sub-Village Dropdown & PMMVY Form Status Card
    SubVillageAndPmmvyTimelineCard(
        subVillage = subVillage,
        isPmmvyRecorded = isPmmvyRecorded,
        isPmmvyDone = isPmmvyDone,
        onSelectSubVillage = onSelectSubVillage,
        onSetPmmvyDone = onSetPmmvyDone
    )

    // Interactive Dynamic Graphical Gestational Growth Timeline, Digital Mamta Card & Vitals Trend Chart
    DynamicGestationalGrowthTimeline(
        woman = woman,
        onQuickRecordAnc = onQuickRecordAnc,
        onOpenReferralSlip = onOpenReferralSlip
    )

    // Compact Visit Proof / Lab Reports Attachment Section (with thumbnails & quick camera/gallery attach)
    VisitProofCompactSection(
        ancId = woman.id,
        motherName = woman.name,
        proofs = proofsForMother,
        onAddProofFromUri = { uri, tag, label -> onAddProofFromUri(uri, tag, label, "") },
        onDeleteProofConfirmed = onDeleteProofConfirmed,
        onOpenFullVault = onOpenProofsTab,
        onShowToast = onShowToast
    )

    // High-Risk Alert Box if applicable
    if (woman.isHighRisk || woman.isCriticalHb) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Rose50,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Rose600.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Rose600, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (woman.isCriticalHb) "ગંભીર એનિમિયા (Hb < 7 gm%) — તાત્કાલિક રેફરલ જરૂરી!" else "હાઈ-રિસ્ક સગર્ભા (High Risk Pregnancy)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Rose700
                    )
                }
                woman.highRiskReasons.forEach { reason ->
                    Text("• $reason", fontSize = 12.sp, color = Rose700, fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = onOpenReferralSlip,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rose600,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hrp_box_referral_slip_btn")
                ) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("FRU/CHC રેફરલ સ્લિપ જનરેટ કરો", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
            }
        }
    }

    // Pending Actions List
    Text(
        "બાકી કાર્યવાહી અને ANC વિન્ડો સ્થિતિ (Pending Actions & Slots)",
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = Stone900
    )

    if (woman.pendingActions.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Emerald50,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald600)
                Text(
                    "હાલમાં કોઈ તાત્કાલિક બાકી કાર્યવાહી નથી. તમામ સમયસર તપાસ પૂર્ણ છે!",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Emerald700
                )
            }
        }
    } else {
        woman.pendingActions.forEach { action ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Amber50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Amber600.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(action.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Amber800)
                        Text(action.details, fontSize = 11.sp, color = Stone700)
                    }
                    if (action.ancNum != null) {
                        Button(
                            onClick = { onQuickRecordAnc(action.ancNum) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("ANC-${action.ancNum} આજે નોંધો", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubVillageAndPmmvyTimelineCard(
    subVillage: String,
    isPmmvyRecorded: Boolean,
    isPmmvyDone: Boolean,
    onSelectSubVillage: (String) -> Unit,
    onSetPmmvyDone: (Boolean) -> Unit
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Teal600.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .testTag("timeline_sub_village_pmmvy_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Sub-Village Dropdown Menu (AAM Morjadi)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Sub-Village",
                        tint = Teal700,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sub-Village / Faliya",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Stone900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (subVillage.isNotBlank()) Teal50 else Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (subVillage.isNotBlank()) Teal600.copy(alpha = 0.45f) else Stone200,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { dropdownExpanded = true }
                            .testTag("timeline_sub_village_dropdown")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = subVillage.ifBlank { "Select Sub-Village (ગામ/ફળિયું પસંદ કરો)" },
                                fontSize = 13.sp,
                                fontWeight = if (subVillage.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                                color = if (subVillage.isNotBlank()) Teal800 else Stone500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Open Sub-Village list",
                                tint = if (subVillage.isNotBlank()) Teal700 else Stone500,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.testTag("timeline_sub_village_menu")
                    ) {
                        SubVillageAndPmmvyManager.AAM_MORJADI_SUB_VILLAGES.forEach { option ->
                            val isSelected = subVillage.equals(option, ignoreCase = true)
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (isSelected) Teal800 else Stone900
                                    )
                                },
                                leadingIcon = {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = Teal700,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Stone500.copy(alpha = 0.65f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    dropdownExpanded = false
                                    onSelectSubVillage(option)
                                },
                                modifier = Modifier.testTag(
                                    "sub_village_option_${option.lowercase().replace(" ", "_")}"
                                )
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Stone200)

            // 2. PMMVY Form Status (Done / Not Done)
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
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isPmmvyRecorded && isPmmvyDone -> Emerald50
                                    isPmmvyRecorded && !isPmmvyDone -> Amber50
                                    else -> Stone100
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AssignmentTurnedIn,
                            contentDescription = "PMMVY Form",
                            tint = when {
                                isPmmvyRecorded && isPmmvyDone -> Emerald700
                                isPmmvyRecorded && !isPmmvyDone -> Amber800
                                else -> Stone500
                            },
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PMMVY Form",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Stone900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                isPmmvyRecorded && isPmmvyDone -> "Done (પૂર્ણ)"
                                isPmmvyRecorded && !isPmmvyDone -> "Not Done (બાકી)"
                                else -> "Tap to update status"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = when {
                                isPmmvyRecorded && isPmmvyDone -> Emerald700
                                isPmmvyRecorded && !isPmmvyDone -> Amber800
                                else -> Stone500
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val doneSelected = isPmmvyRecorded && isPmmvyDone
                    val notDoneSelected = isPmmvyRecorded && !isPmmvyDone

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (doneSelected) Emerald600 else Emerald50,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = if (doneSelected) Emerald700 else Emerald600.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetPmmvyDone(true) }
                            .testTag("timeline_pmmvy_done_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (doneSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "PMMVY Done",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "Done",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (doneSelected) Color.White else Emerald700,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (notDoneSelected) Amber600 else Stone50,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = if (notDoneSelected) Amber800 else Stone200,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSetPmmvyDone(false) }
                            .testTag("timeline_pmmvy_pending_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Not Done",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (notDoneSelected) Color.White else Stone700,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

