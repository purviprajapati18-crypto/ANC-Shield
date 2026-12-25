package com.gp.ancshield.ui.modals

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import android.net.Uri
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.domain.TechoFormulas
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber600
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Blue50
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
import android.graphics.Bitmap
import com.gp.ancshield.ui.theme.Teal700
import java.util.Locale

@Composable
internal fun MotherAncWindowsTabContent(
    woman: CalculatedWomanData,
    editedRecord: PregnantWomanRecord,
    proofsForMother: List<AncProofEntity> = emptyList(),
    onRecordChange: (PregnantWomanRecord) -> Unit,
    onQuickRecordAnc: (Int) -> Unit,
    onOpenTdTab: () -> Unit = {},
    onOpenLabTab: () -> Unit = {},
    onSaveProofToVault: (Bitmap, String, String, String) -> Unit = { _, _, _, _ -> },
    onAddProofFromUri: (Uri, String, String, String) -> Unit = { _, _, _, _ -> },
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    var attachTargetTag by remember { mutableStateOf<String?>(null) }
    // AI Vision Scanner ("Scan & Autofill with AI") + "Speak Visit Note" Voice-to-Form Assistant
    AiMultimodalVisitAssistantCard(
        ancId = woman.id,
        motherName = woman.name,
        editedRecord = editedRecord,
        onRecordAutofilled = { updated, _ -> onRecordChange(updated) },
        onSaveProofToVault = onSaveProofToVault,
        onShowToast = onShowToast
    )

    // Quick Vitals Entry Card (Weight kg, Blood Pressure mmHg, Hemoglobin g/dL) — auto-populated by "Speak Visit Note" & AI Lab Scanner
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Teal700.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "ANC વાઇટલ્સ નોંધણી (Weight, BP & Hb — Voice / AI Autofill Ready)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = Stone900
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = if (editedRecord.weightKg > 0.0) String.format(Locale.US, "%.1f", editedRecord.weightKg) else "",
                    onValueChange = { str ->
                        onRecordChange(editedRecord.copy(weightKg = str.toDoubleOrNull() ?: 0.0))
                    },
                    label = { Text("વજન (Weight kg)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("visit_weight_kg_input")
                )
                OutlinedTextField(
                    value = if (editedRecord.systolicBp > 0) editedRecord.systolicBp.toString() else "",
                    onValueChange = { str ->
                        onRecordChange(editedRecord.copy(systolicBp = str.toIntOrNull() ?: 0))
                    },
                    label = { Text("Systolic BP") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("visit_sys_bp_input")
                )
                OutlinedTextField(
                    value = if (editedRecord.diastolicBp > 0) editedRecord.diastolicBp.toString() else "",
                    onValueChange = { str ->
                        onRecordChange(editedRecord.copy(diastolicBp = str.toIntOrNull() ?: 0))
                    },
                    label = { Text("Diastolic BP") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("visit_dia_bp_input")
                )
            }
        }
    }

    val slots = listOf(
        Triple(1, "1st ANC (પ્રથમ તપાસ ≤12 અઠવાડિયા)", woman.anc1Slot),
        Triple(2, "2nd ANC (બીજી તપાસ 14–26 અઠવાડિયા / 98–182d)", woman.anc2Slot),
        Triple(3, "3rd ANC (ત્રીજી તપાસ 28–34 અઠવાડિયા / 196–244d)", woman.anc3Slot),
        Triple(4, "4th ANC (ચોથી તપાસ 36–40 અઠવાડિયા / 245–280d)", woman.anc4Slot)
    )

    slots.forEach { (num, title, slotInfo) ->
        val currentDateVal = when (num) {
            1 -> editedRecord.techoDate1
            2 -> editedRecord.techoDate2
            3 -> editedRecord.techoDate3
            else -> editedRecord.techoDate4
        }
        val visitTag = "ANC-$num"
        val visitProofCount = proofsForMother.count {
            it.visitTag.equals(visitTag, ignoreCase = true) ||
                it.caption.contains(visitTag, ignoreCase = true)
        }
        AncSlotCard(
            ancNum = num,
            title = title,
            slotInfo = slotInfo,
            techoDateValue = currentDateVal,
            editedRecord = editedRecord,
            attachedProofCount = visitProofCount,
            onAttachProofClick = { attachTargetTag = visitTag },
            onOpenTdTab = onOpenTdTab,
            onOpenLabTab = onOpenLabTab,
            onDateChange = { newDate ->
                val next = when (num) {
                    1 -> editedRecord.copy(techoDate1 = newDate, anc1Status = if (newDate.isNotBlank() && newDate != "Not Done") "Done" else "")
                    2 -> editedRecord.copy(techoDate2 = newDate, anc2Status = if (newDate.isNotBlank() && newDate != "Not Done") "Done" else "")
                    3 -> editedRecord.copy(techoDate3 = newDate, anc3Status = if (newDate.isNotBlank() && newDate != "Not Done") "Done" else "")
                    else -> editedRecord.copy(techoDate4 = newDate, anc4Status = if (newDate.isNotBlank() && newDate != "Not Done") "Done" else "")
                }
                onRecordChange(next)
            },
            onMarkToday = {
                val today = TechoFormulas.todayFormattedTecho()
                val next = when (num) {
                    1 -> editedRecord.copy(techoDate1 = today, anc1Status = "Done")
                    2 -> editedRecord.copy(techoDate2 = today, anc2Status = "Done")
                    3 -> editedRecord.copy(techoDate3 = today, anc3Status = "Done")
                    else -> editedRecord.copy(techoDate4 = today, anc4Status = "Done")
                }
                onRecordChange(next)
                onQuickRecordAnc(num)
            }
        )
    }

    attachTargetTag?.let { targetTag ->
        QuickAttachProofDialog(
            motherName = woman.name,
            initialTag = targetTag,
            onDismiss = { attachTargetTag = null },
            onPhotoCaptured = { uri, tag, label ->
                attachTargetTag = null
                onAddProofFromUri(uri, tag, label, "")
            },
            onShowToast = onShowToast
        )
    }
}

internal data class AncTestCheckItem(
    val label: String,
    val isPending: Boolean,
    val isTdVaccine: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AncSlotCard(
    ancNum: Int,
    title: String,
    slotInfo: VisitSlotInfo,
    techoDateValue: String,
    editedRecord: PregnantWomanRecord,
    attachedProofCount: Int = 0,
    onAttachProofClick: () -> Unit = {},
    onOpenTdTab: () -> Unit,
    onOpenLabTab: () -> Unit,
    onDateChange: (String) -> Unit,
    onMarkToday: () -> Unit
) {
    val accentColor = when (slotInfo.slot) {
        VisitSlotType.DONE -> Emerald600
        VisitSlotType.MISSED -> Rose600
        VisitSlotType.VISIT_TIME -> Amber600
        VisitSlotType.UPCOMING_3DAYS -> Blue600
        VisitSlotType.FUTURE -> Teal700
    }
    val badgeBg = when (slotInfo.slot) {
        VisitSlotType.DONE -> Emerald50
        VisitSlotType.MISSED -> Rose50
        VisitSlotType.VISIT_TIME -> Amber50
        VisitSlotType.UPCOMING_3DAYS -> Blue50
        VisitSlotType.FUTURE -> Stone100
    }
    val badgeFg = when (slotInfo.slot) {
        VisitSlotType.DONE -> Emerald700
        VisitSlotType.MISSED -> Rose700
        VisitSlotType.VISIT_TIME -> Amber800
        VisitSlotType.UPCOMING_3DAYS -> Blue600
        VisitSlotType.FUTURE -> Stone700
    }

    val td1Missing = editedRecord.td1.isBlank() ||
        editedRecord.td1.equals("Not Given", true) ||
        editedRecord.td1.equals("No", true) ||
        editedRecord.td1 == "-"
    val td2Missing = editedRecord.td2.isBlank() ||
        editedRecord.td2.equals("Not Given", true) ||
        editedRecord.td2.equals("No", true) ||
        editedRecord.td2 == "-"
    val bgRhMissing = !editedRecord.bgRhDone.equals("Yes", true)
    val hivMissing = !editedRecord.hivDone.equals("Yes", true)
    val hbsAgMissing = !editedRecord.hbsAgDone.equals("Yes", true)
    val sickleMissing = !editedRecord.sickleDone.equals("Yes", true)

    // Specific tests mapped to this specific ANC visit (plus any overdue baseline tests)
    val ancSpecificTests = remember(ancNum, editedRecord) {
        when (ancNum) {
            1 -> listOf(
                AncTestCheckItem("TD-1", td1Missing, isTdVaccine = true),
                AncTestCheckItem("Blood Group/Rh", bgRhMissing, isTdVaccine = false),
                AncTestCheckItem("HIV", hivMissing, isTdVaccine = false),
                AncTestCheckItem("HBsAg", hbsAgMissing, isTdVaccine = false),
                AncTestCheckItem("Sickle Cell", sickleMissing, isTdVaccine = false)
            )
            2 -> buildList {
                add(AncTestCheckItem("TD-2 / Booster", td2Missing, isTdVaccine = true))
                if (td1Missing) add(AncTestCheckItem("TD-1", true, isTdVaccine = true))
                if (bgRhMissing) add(AncTestCheckItem("Blood Group/Rh", true, isTdVaccine = false))
                if (hivMissing) add(AncTestCheckItem("HIV", true, isTdVaccine = false))
                if (hbsAgMissing) add(AncTestCheckItem("HBsAg", true, isTdVaccine = false))
                if (sickleMissing) add(AncTestCheckItem("Sickle Cell", true, isTdVaccine = false))
            }
            else -> buildList {
                if (td1Missing) add(AncTestCheckItem("TD-1", true, isTdVaccine = true))
                if (td2Missing) add(AncTestCheckItem("TD-2 / Booster", true, isTdVaccine = true))
                if (bgRhMissing) add(AncTestCheckItem("Blood Group/Rh", true, isTdVaccine = false))
                if (hivMissing) add(AncTestCheckItem("HIV", true, isTdVaccine = false))
                if (hbsAgMissing) add(AncTestCheckItem("HBsAg", true, isTdVaccine = false))
                if (sickleMissing) add(AncTestCheckItem("Sickle Cell", true, isTdVaccine = false))
            }
        }
    }

    val pendingForThisAnc = ancSpecificTests.filter { it.isPending }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Dynamic Top Accent Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.45f))
                        )
                    )
            )
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$ancNum",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                        Text(
                            text = title,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = Stone900
                        )
                    }
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = slotInfo.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Stone50,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "TeCHO+ સત્તાવાર વિન્ડો: ${slotInfo.windowStart.ifEmpty { "-" }} થી ${slotInfo.windowEnd.ifEmpty { "-" }}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Stone700,
                        fontFamily = JetBrainsMonoFamily,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // Specific Pending Tests Indicator Strip for this specific ANC Visit
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (pendingForThisAnc.isNotEmpty()) Rose50.copy(alpha = 0.7f) else Emerald50.copy(alpha = 0.6f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (pendingForThisAnc.isNotEmpty()) Rose600.copy(alpha = 0.35f) else Emerald600.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(10.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (pendingForThisAnc.isNotEmpty()) {
                                    "ANC-$ancNum માટે બાકી ટેસ્ટ / રસી (${pendingForThisAnc.size} બાકી):"
                                } else {
                                    "ANC-$ancNum સંલગ્ન તમામ ટેસ્ટ અને રસી પૂર્ણ:"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (pendingForThisAnc.isNotEmpty()) Rose700 else Emerald700
                            )
                            if (pendingForThisAnc.isNotEmpty()) {
                                Text(
                                    text = "ટેપ કરી એન્ટ્રી કરો",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Stone700
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (ancSpecificTests.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Emerald50
                                ) {
                                    Text(
                                        text = "તમામ લેબ & TD પૂર્ણ",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Emerald700,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            } else {
                                ancSpecificTests.forEach { item ->
                                    val chipBg = when {
                                        item.isPending && item.isTdVaccine -> Color(0xFFF3E8FF)
                                        item.isPending -> Rose50
                                        else -> Emerald50
                                    }
                                    val chipBorder = when {
                                        item.isPending && item.isTdVaccine -> Purple600
                                        item.isPending -> Rose600
                                        else -> Emerald600.copy(alpha = 0.4f)
                                    }
                                    val chipFg = when {
                                        item.isPending && item.isTdVaccine -> Purple600
                                        item.isPending -> Rose700
                                        else -> Emerald700
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = chipBg,
                                        modifier = Modifier
                                            .border(1.dp, chipBorder, RoundedCornerShape(6.dp))
                                            .clickable {
                                                if (item.isTdVaccine) onOpenTdTab() else onOpenLabTab()
                                            }
                                    ) {
                                        Text(
                                            text = if (item.isPending) "${item.label} બાકી" else "${item.label} પૂર્ણ",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = chipFg,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = techoDateValue,
                        onValueChange = onDateChange,
                        label = { Text("TeCHO ANC-$ancNum Date (DD/MM/YYYY)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onMarkToday,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("આજની તારીખ", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                // Per-visit Attach Proof / Lab Report action bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (attachedProofCount > 0) {
                            "જોડેલ પ્રૂફ / રિપોર્ટ: $attachedProofCount"
                        } else {
                            "કોઈ ANC-$ancNum પ્રૂફ ફોટો જોડેલ નથી"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (attachedProofCount > 0) Emerald700 else Stone500
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Stone50,
                        modifier = Modifier
                            .border(1.dp, Teal700.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAttachProofClick() }
                            .testTag("anc_slot_attach_proof_$ancNum")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddAPhoto,
                                contentDescription = "Attach Proof Photo",
                                tint = Teal700,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "+ Attach Proof",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Teal700,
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

@Composable
internal fun MotherTdVaccinationEntryTabContent(
    editedRecord: PregnantWomanRecord,
    onRecordChange: (PregnantWomanRecord) -> Unit
) {
    val today = remember { TechoFormulas.todayFormattedTecho() }
    val td1Done = editedRecord.td1.isNotBlank() &&
        !editedRecord.td1.equals("Not Given", true) &&
        !editedRecord.td1.equals("No", true) &&
        editedRecord.td1 != "-"
    val td2Done = editedRecord.td2.isNotBlank() &&
        !editedRecord.td2.equals("Not Given", true) &&
        !editedRecord.td2.equals("No", true) &&
        editedRecord.td2 != "-"

    // Top Summary Header Banner for TD Vaccination Section
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF3E8FF),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, Purple600.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                        .background(Purple600),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Vaccines,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "TD રસીકરણ એન્ટ્રી (TD Vaccination Section)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Stone900
                    )
                    Text(
                        text = "ધનુર અને ડિપ્થેરિયા રસી (TD-1 અને TD-2 / Booster) ની સ્વતંત્ર એન્ટ્રી",
                        fontSize = 11.5.sp,
                        color = Stone700
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (td1Done && td2Done) Emerald600 else Amber600
            ) {
                Text(
                    text = if (td1Done && td2Done) "બંને ડોઝ પૂર્ણ" else "ડોઝ બાકી",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }

    // Card 1: TD-1 Dose Entry Card
    TdDoseEntryCard(
        doseBadge = "TD-1",
        doseTitle = "TD-1 પ્રથમ ડોઝ (1st Dose — નોંધણી સમયે)",
        doseSubtitle = "સગર્ભાવસ્થાની નોંધણી થતાં જ પ્રથમ ડોઝ આપવો ફરજિયાત છે.",
        currentValue = editedRecord.td1,
        isDone = td1Done,
        onValueChange = { onRecordChange(editedRecord.copy(td1 = it)) },
        onMarkToday = { onRecordChange(editedRecord.copy(td1 = today)) },
        onMarkNotGiven = { onRecordChange(editedRecord.copy(td1 = "Not Given")) },
        testTagPrefix = "td1_entry"
    )

    // Card 2: TD-2 / Booster Dose Entry Card
    TdDoseEntryCard(
        doseBadge = "TD-2",
        doseTitle = "TD-2 / TD-Booster ડોઝ (TD-1 પછી ૨૮ દિવસે)",
        doseSubtitle = "TD-1 આપ્યાના ૪ અઠવાડિયા (૨૮ દિવસ) બાદ બીજો ડોઝ અથવા બુસ્ટર ડોઝ.",
        currentValue = editedRecord.td2,
        isDone = td2Done,
        onValueChange = { onRecordChange(editedRecord.copy(td2 = it)) },
        onMarkToday = { onRecordChange(editedRecord.copy(td2 = today)) },
        onMarkNotGiven = { onRecordChange(editedRecord.copy(td2 = "Not Given")) },
        testTagPrefix = "td2_entry"
    )
}

@Composable
internal fun TdDoseEntryCard(
    doseBadge: String,
    doseTitle: String,
    doseSubtitle: String,
    currentValue: String,
    isDone: Boolean,
    onValueChange: (String) -> Unit,
    onMarkToday: () -> Unit,
    onMarkNotGiven: () -> Unit,
    testTagPrefix: String
) {
    val accent = if (isDone) Emerald600 else Purple600
    val statusBg = if (isDone) Emerald50 else Amber50
    val statusFg = if (isDone) Emerald700 else Amber800

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent
                    ) {
                        Text(
                            text = doseBadge,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = doseTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = Stone900
                        )
                        Text(
                            text = doseSubtitle,
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusBg,
                    modifier = Modifier.border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = if (isDone) "આપેલ ($currentValue)" else "બાકી (Pending)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = currentValue,
                    onValueChange = onValueChange,
                    label = { Text("$doseBadge તારીખ (DD/MM/YYYY અથવા Not Given)") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${testTagPrefix}_input")
                )
                Button(
                    onClick = onMarkToday,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("${testTagPrefix}_today_btn")
                ) {
                    Text("આજે આપેલ", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                OutlinedButton(
                    onClick = onMarkNotGiven,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("${testTagPrefix}_pending_btn")
                ) {
                    Text("બાકી", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Rose700)
                }
            }
        }
    }
}

@Composable
internal fun MotherLabTestEntryTabContent(
    ancId: String = "",
    motherName: String = "",
    editedRecord: PregnantWomanRecord,
    onRecordChange: (PregnantWomanRecord) -> Unit,
    onSaveProofToVault: (Bitmap, String, String, String) -> Unit = { _, _, _, _ -> },
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    // AI Lab Slip & USG Report Vision Scanner + Voice Note Autofill
    AiMultimodalVisitAssistantCard(
        ancId = ancId.ifBlank { editedRecord.id },
        motherName = motherName.ifBlank { editedRecord.name },
        editedRecord = editedRecord,
        onRecordAutofilled = { updated, _ -> onRecordChange(updated) },
        onSaveProofToVault = onSaveProofToVault,
        onShowToast = onShowToast
    )
    val completedLabCount = listOf(
        editedRecord.bgRhDone,
        editedRecord.hivDone,
        editedRecord.hbsAgDone,
        editedRecord.sickleDone
    ).count { it.equals("Yes", true) }

    val hasSevereAnemia = editedRecord.severeHb.isNotBlank() &&
        !editedRecord.severeHb.equals("No", true) &&
        editedRecord.severeHb != "-"
    val hasModAnemia = editedRecord.moderateHb.isNotBlank() &&
        !editedRecord.moderateHb.equals("No", true) &&
        editedRecord.moderateHb != "-"

    // Top Summary Header Banner for Lab Test & Hb Section
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Blue50,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.2.dp, Blue600.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                        .background(Blue600),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "લેબોરેટરી ટેસ્ટ અને Hb એન્ટ્રી (Lab Test Section)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Stone900
                    )
                    Text(
                        text = "હિમોગ્લોબિન (Hb), બ્લડ ગ્રુપ, HIV, HBsAg અને સિકલ સેલ તપાસની સ્વતંત્ર એન્ટ્રી",
                        fontSize = 11.5.sp,
                        color = Stone700
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (completedLabCount == 4) Emerald600 else Amber600
            ) {
                Text(
                    text = "લેબ: $completedLabCount/4 પૂર્ણ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }

    // Sub-Card 1: Hemoglobin (Hb) & Anemia Detection Card
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (hasSevereAnemia) Rose50 else Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (hasSevereAnemia || hasModAnemia) Rose600.copy(alpha = 0.45f) else Stone200,
                shape = RoundedCornerShape(16.dp)
            )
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
                Text(
                    text = "૧. હિમોગ્લોબિન અને એનિમિયા તપાસ (Hb Level Entry)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = if (hasSevereAnemia) Rose700 else Stone900
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        hasSevereAnemia -> Rose600
                        hasModAnemia -> Amber50
                        else -> Emerald50
                    }
                ) {
                    Text(
                        text = when {
                            hasSevereAnemia -> "ગંભીર એનિમિયા (<7 gm%)"
                            hasModAnemia -> "મધ્યમ એનિમિયા (7-9.9)"
                            else -> "સામાન્ય Hb (≥11 gm%)"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            hasSevereAnemia -> Color.White
                            hasModAnemia -> Amber800
                            else -> Emerald700
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = editedRecord.moderateHb,
                    onValueChange = { onRecordChange(editedRecord.copy(moderateHb = it)) },
                    label = { Text("Moderate Hb (7-9.9 gm%)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = editedRecord.severeHb,
                    onValueChange = { onRecordChange(editedRecord.copy(severeHb = it)) },
                    label = { Text("Severe Hb (<7 gm% - HRP)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick 1-Tap Hb Presets
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ઝડપી એન્ટ્રી:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Stone700)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Emerald50,
                    modifier = Modifier
                        .border(1.dp, Emerald600.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .clickable { onRecordChange(editedRecord.copy(moderateHb = "", severeHb = "")) }
                ) {
                    Text(
                        text = "Normal (≥11 gm%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Emerald700,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Amber50,
                    modifier = Modifier
                        .border(1.dp, Amber600.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .clickable { onRecordChange(editedRecord.copy(moderateHb = "8.5 gm%", severeHb = "")) }
                ) {
                    Text(
                        text = "Moderate (8.5 gm%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Amber800,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Rose50,
                    modifier = Modifier
                        .border(1.dp, Rose600.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .clickable { onRecordChange(editedRecord.copy(moderateHb = "", severeHb = "6.5 gm%")) }
                ) {
                    Text(
                        text = "Severe (6.5 gm%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Rose700,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }

    // Sub-Card 2: 4 Core Maternal Lab Screening Tests with 1-Tap Yes/No Detection Pills
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Blue600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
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
                Text(
                    text = "૨. ફરજિયાત ANC લેબ સ્ક્રીનિંગ ટેસ્ટ (4 Mandatory Lab Tests)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = Stone900
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Blue50,
                    modifier = Modifier.clickable {
                        onRecordChange(
                            editedRecord.copy(
                                bgRhDone = "Yes",
                                hivDone = "Yes",
                                hbsAgDone = "Yes",
                                sickleDone = "Yes"
                            )
                        )
                    }
                ) {
                    Text(
                        text = "તમામ 4 ટેસ્ટ Yes કરો",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Blue600,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            LabTestSingleRowCard(
                testTitle = "Blood Group & Rh Typing (બ્લડ ગ્રુપ અને Rh તપાસ)",
                currentValue = editedRecord.bgRhDone,
                onValueChange = { onRecordChange(editedRecord.copy(bgRhDone = it)) },
                testTagPrefix = "lab_bgrh"
            )
            LabTestSingleRowCard(
                testTitle = "HIV Screening Test (HIV તપાસ)",
                currentValue = editedRecord.hivDone,
                onValueChange = { onRecordChange(editedRecord.copy(hivDone = it)) },
                testTagPrefix = "lab_hiv"
            )
            LabTestSingleRowCard(
                testTitle = "HBsAg Screening (હિપેટાઇટિસ-B તપાસ)",
                currentValue = editedRecord.hbsAgDone,
                onValueChange = { onRecordChange(editedRecord.copy(hbsAgDone = it)) },
                testTagPrefix = "lab_hbsag"
            )
            LabTestSingleRowCard(
                testTitle = "Sickle Cell Test (સિકલ સેલ એનિમિયા તપાસ)",
                currentValue = editedRecord.sickleDone,
                onValueChange = { onRecordChange(editedRecord.copy(sickleDone = it)) },
                testTagPrefix = "lab_sickle"
            )
        }
    }

    // Sub-Card 3: Namo Shree Scheme Approval Status
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "૩. નમોશ્રી યોજના ચકાસણી (Namo Shree Scheme Approval)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = Stone900
            )
            LabTestSingleRowCard(
                testTitle = "નમોશ્રી યોજના મંજૂર (Namo Shree Approved)",
                currentValue = editedRecord.namoshreeApproved,
                onValueChange = { onRecordChange(editedRecord.copy(namoshreeApproved = it)) },
                testTagPrefix = "namo_shree"
            )
        }
    }
}

@Composable
internal fun LabTestSingleRowCard(
    testTitle: String,
    currentValue: String,
    onValueChange: (String) -> Unit,
    testTagPrefix: String
) {
    val isYes = currentValue.equals("Yes", true)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isYes) Emerald50.copy(alpha = 0.55f) else Amber50.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isYes) Emerald600.copy(alpha = 0.3f) else Amber600.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = testTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = Stone900
                )
                Text(
                    text = if (isYes) "સ્થિતિ: તપાસ પૂર્ણ (Yes)" else "સ્થિતિ: તપાસ બાકી (${currentValue.ifBlank { "No" }})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isYes) Emerald700 else Amber800
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isYes) Emerald600 else Color.White,
                    modifier = Modifier
                        .border(1.dp, Emerald600, RoundedCornerShape(8.dp))
                        .clickable { onValueChange("Yes") }
                        .testTag("${testTagPrefix}_yes_btn")
                ) {
                    Text(
                        text = "Yes (થયેલ)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isYes) Color.White else Emerald700,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (!isYes) Rose600 else Color.White,
                    modifier = Modifier
                        .border(1.dp, Rose600, RoundedCornerShape(8.dp))
                        .clickable { onValueChange("No") }
                        .testTag("${testTagPrefix}_no_btn")
                ) {
                    Text(
                        text = "✕ No (બાકી)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (!isYes) Color.White else Rose700,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
