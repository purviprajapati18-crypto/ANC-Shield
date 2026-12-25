package com.gp.ancshield.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.domain.TechoFormulas
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.Blue50
import com.gp.ancshield.ui.theme.Blue600
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.Purple600
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone800
import com.gp.ancshield.ui.theme.Stone900
import android.graphics.Bitmap
import com.gp.ancshield.ui.theme.Teal600

@Composable
internal fun MotherFullEditTabContent(
    editedRecord: PregnantWomanRecord,
    onRecordChange: (PregnantWomanRecord) -> Unit,
    onSaveProofToVault: (Bitmap, String, String, String) -> Unit = { _, _, _, _ -> },
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    AiMultimodalVisitAssistantCard(
        ancId = editedRecord.id,
        motherName = editedRecord.name,
        editedRecord = editedRecord,
        onRecordAutofilled = { updated, _ -> onRecordChange(updated) },
        onSaveProofToVault = onSaveProofToVault,
        onShowToast = onShowToast
    )
    Text("મૂળભૂત માહિતી સંપાદન (Edit Full Profile)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Stone900)
    OutlinedTextField(
        value = editedRecord.name,
        onValueChange = { onRecordChange(editedRecord.copy(name = it)) },
        label = { Text("સગર્ભા બહેનનું પૂરું નામ (Name)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = editedRecord.lmp,
            onValueChange = { newLmp ->
                val win = TechoFormulas.calculateANCWindows(newLmp)
                onRecordChange(
                    editedRecord.copy(
                        lmp = newLmp,
                        edd = win.edd.ifBlank { editedRecord.edd },
                        window1Start = win.w1Start,
                        window1End = win.w1End,
                        window2Start = win.w2Start,
                        window2End = win.w2End,
                        window3Start = win.w3Start,
                        window3End = win.w3End,
                        window4Start = win.w4Start,
                        window4End = win.w4End
                    )
                )
            },
            label = { Text("LMP તારીખ (DD/MM/YYYY)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = editedRecord.edd,
            onValueChange = { onRecordChange(editedRecord.copy(edd = it)) },
            label = { Text("EDD તારીખ (DD/MM/YYYY)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = editedRecord.mobile,
            onValueChange = { onRecordChange(editedRecord.copy(mobile = it)) },
            label = { Text("મોબાઈલ નંબર") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = editedRecord.age.toString(),
            onValueChange = { onRecordChange(editedRecord.copy(age = it.toIntOrNull() ?: editedRecord.age)) },
            label = { Text("ઉંમર (વર્ષ)") },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
    val displayNotes = com.gp.ancshield.domain.SubVillageAndPmmvyManager.stripStructuredTagsForEditor(editedRecord.notes)
    OutlinedTextField(
        value = displayNotes,
        onValueChange = { updatedText ->
            val safeRecord = com.gp.ancshield.domain.SubVillageAndPmmvyManager.mergeEditorNotesPreservingMetadata(
                originalRecord = editedRecord,
                newFreeTextNotes = updatedText
            )
            onRecordChange(safeRecord)
        },
        label = { Text("ક્લિનિકલ નોંધ / રીમાર્કસ (Notes)") },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun NewMotherModal(
    existingCount: Int,
    onDismiss: () -> Unit,
    onAddMother: (PregnantWomanRecord) -> Unit,
    onSaveProofToVault: (String, Bitmap, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    val defaultId = remember(existingCount) { "A14660${4400 + existingCount + 1}N" }
    var techoId by remember { mutableStateOf(defaultId) }
    var name by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("23") }
    var mobile by remember { mutableStateOf("") }
    var lmp by remember { mutableStateOf(TechoFormulas.todayFormattedTecho()) }
    val autoWindows = remember(lmp) { TechoFormulas.calculateANCWindows(lmp) }
    var td1Date by remember { mutableStateOf(TechoFormulas.todayFormattedTecho()) }
    var td2Date by remember { mutableStateOf("Not Given") }
    var moderateHb by remember { mutableStateOf("") }
    var severeHb by remember { mutableStateOf("") }
    var bgRhDone by remember { mutableStateOf("Yes") }
    var hivDone by remember { mutableStateOf("Yes") }
    var hbsAgDone by remember { mutableStateOf("Yes") }
    var sickleDone by remember { mutableStateOf("Yes") }
    var namoshree by remember { mutableStateOf("No") }
    var notes by remember { mutableStateOf("") }
    var weightKg by remember { mutableStateOf(0.0) }
    var systolicBp by remember { mutableStateOf(0) }
    var diastolicBp by remember { mutableStateOf(0) }
    var hbLevel by remember { mutableStateOf<Double?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = Color.White,
            tonalElevation = 8.dp,
            tabletMaxWidth = 560.dp,
            fillHeightOnTablet = false
        ) { _ ->
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Teal600)
                        Column {
                            Text("નવી સગર્ભા બહેનની નોંધણી (New Registration)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Stone900)
                            Text("${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • Auto ANC Windows", fontSize = 11.sp, color = Stone500)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(color = Stone200)

                val draftRecord = PregnantWomanRecord(
                    id = techoId.ifBlank { defaultId },
                    name = name.ifBlank { "નવી સગર્ભા" },
                    lmp = lmp,
                    edd = autoWindows.edd.ifBlank { lmp },
                    mobile = mobile,
                    moderateHb = moderateHb,
                    severeHb = severeHb,
                    td1 = td1Date,
                    td2 = td2Date,
                    bgRhDone = bgRhDone,
                    hivDone = hivDone,
                    hbsAgDone = hbsAgDone,
                    sickleDone = sickleDone,
                    notes = notes,
                    weightKg = weightKg,
                    systolicBp = systolicBp,
                    diastolicBp = diastolicBp,
                    hbLevel = hbLevel
                )

                AiMultimodalVisitAssistantCard(
                    ancId = techoId.ifBlank { defaultId },
                    motherName = name.ifBlank { "નવી સગર્ભા" },
                    editedRecord = draftRecord,
                    onRecordAutofilled = { autofilled, _ ->
                        moderateHb = autofilled.moderateHb
                        severeHb = autofilled.severeHb
                        td1Date = autofilled.td1
                        td2Date = autofilled.td2
                        bgRhDone = autofilled.bgRhDone
                        hivDone = autofilled.hivDone
                        hbsAgDone = autofilled.hbsAgDone
                        sickleDone = autofilled.sickleDone
                        notes = autofilled.notes
                        weightKg = autofilled.weightKg
                        systolicBp = autofilled.systolicBp
                        diastolicBp = autofilled.diastolicBp
                        hbLevel = autofilled.hbLevel
                    },
                    onSaveProofToVault = { bmp, tag, cap, summary ->
                        onSaveProofToVault(techoId.ifBlank { defaultId }, bmp, tag, cap, summary)
                    },
                    onShowToast = onShowToast
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = techoId,
                        onValueChange = { techoId = it },
                        label = { Text("TeCHO+ ID") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ageStr,
                        onValueChange = { ageStr = it },
                        label = { Text("ઉંમર (Age)") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("સગર્ભા બહેનનું પૂરું નામ (ગુજરાતી / English) *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_mother_name_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = lmp,
                        onValueChange = { lmp = it },
                        label = { Text("LMP (DD/MM/YYYY) *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it },
                        label = { Text("મોબાઈલ નંબર") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Auto calculated EDD & Windows preview box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Emerald50,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "ઓટો-જનરેટેડ EDD અને TeCHO+ ANC વિન્ડો (LMP + 280 Days):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Emerald700
                        )
                        Text("• અંદાજિત પ્રસૂતિ તારીખ (EDD): ${autoWindows.edd.ifEmpty { "માન્ય LMP દાખલ કરો" }}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Stone800)
                        Text("• 1st ANC (≤84d): ${autoWindows.w1Start} થી ${autoWindows.w1End}", fontSize = 11.sp, color = Stone700)
                        Text("• 2nd ANC (98–182d): ${autoWindows.w2Start} થી ${autoWindows.w2End}", fontSize = 11.sp, color = Stone700)
                        Text("• 3rd ANC (196–244d): ${autoWindows.w3Start} થી ${autoWindows.w3End}", fontSize = 11.sp, color = Stone700)
                        Text("• 4th ANC (245–280d): ${autoWindows.w4Start} થી ${autoWindows.w4End}", fontSize = 11.sp, color = Stone700)
                    }
                }

                // =========================================================================
                // SEPARATE SECTION 1: TD VACCINATION ENTRY CARD (TD-1 & TD-2 / Booster)
                // =========================================================================
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF3E8FF).copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, Purple600.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Purple600),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Vaccines,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "૧. TD રસીકરણ એન્ટ્રી (TD Vaccination Entry)",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = Stone900
                                    )
                                    Text(
                                        text = "લેબ ટેસ્ટથી અલગ • TD-1 અને TD-2 / Booster તારીખ નોંધો",
                                        fontSize = 10.5.sp,
                                        color = Stone700
                                    )
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedTextField(
                                    value = td1Date,
                                    onValueChange = { td1Date = it },
                                    label = { Text("TD-1 તારીખ") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Emerald50,
                                        modifier = Modifier
                                            .border(1.dp, Emerald600.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                            .clickable { td1Date = TechoFormulas.todayFormattedTecho() }
                                    ) {
                                        Text(
                                            text = "આજે",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Emerald700,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Rose50,
                                        modifier = Modifier
                                            .border(1.dp, Rose600.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                            .clickable { td1Date = "Not Given" }
                                    ) {
                                        Text(
                                            text = "બાકી (Not Given)",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Rose700,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedTextField(
                                    value = td2Date,
                                    onValueChange = { td2Date = it },
                                    label = { Text("TD-2 / Booster તારીખ") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Emerald50,
                                        modifier = Modifier
                                            .border(1.dp, Emerald600.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                            .clickable { td2Date = TechoFormulas.todayFormattedTecho() }
                                    ) {
                                        Text(
                                            text = "આજે",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Emerald700,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Rose50,
                                        modifier = Modifier
                                            .border(1.dp, Rose600.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                            .clickable { td2Date = "Not Given" }
                                    ) {
                                        Text(
                                            text = "બાકી (Not Given)",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Rose700,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // =========================================================================
                // SEPARATE SECTION 2: LAB TEST & HEMOGLOBIN (Hb) ENTRY CARD
                // =========================================================================
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Blue50.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, Blue600.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Blue600),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "૨. લેબ ટેસ્ટ અને હિમોગ્લોબિન એન્ટ્રી (Lab Test & Hb Entry)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Stone900
                                )
                                Text(
                                    text = "TD રસીકરણથી અલગ • Hb, Blood Group, HIV, HBsAg અને Sickle Cell એન્ટ્રી",
                                    fontSize = 10.5.sp,
                                    color = Stone700
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = moderateHb,
                                onValueChange = { moderateHb = it },
                                label = { Text("Moderate Hb (7-9.9 gm%)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = severeHb,
                                onValueChange = { severeHb = it },
                                label = { Text("Severe Hb (<7 gm%)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        LabTestSingleRowCard(
                            testTitle = "Blood Group & Rh (બ્લડ ગ્રુપ તપાસ)",
                            currentValue = bgRhDone,
                            onValueChange = { bgRhDone = it },
                            testTagPrefix = "new_mother_bgrh"
                        )
                        LabTestSingleRowCard(
                            testTitle = "HIV Screening (HIV તપાસ)",
                            currentValue = hivDone,
                            onValueChange = { hivDone = it },
                            testTagPrefix = "new_mother_hiv"
                        )
                        LabTestSingleRowCard(
                            testTitle = "HBsAg Test (હિપેટાઇટિસ-B તપાસ)",
                            currentValue = hbsAgDone,
                            onValueChange = { hbsAgDone = it },
                            testTagPrefix = "new_mother_hbsag"
                        )
                        LabTestSingleRowCard(
                            testTitle = "Sickle Cell Test (સિકલ સેલ તપાસ)",
                            currentValue = sickleDone,
                            onValueChange = { sickleDone = it },
                            testTagPrefix = "new_mother_sickle"
                        )
                        LabTestSingleRowCard(
                            testTitle = "નમોશ્રી યોજના મંજૂર (Namo Shree Approved)",
                            currentValue = namoshree,
                            onValueChange = { namoshree = it },
                            testTagPrefix = "new_mother_namo"
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ક્લિનિકલ નોંધ (Notes)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                        Text("રદ કરો")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) return@Button
                            val rec = PregnantWomanRecord(
                                id = techoId.ifBlank { defaultId },
                                name = name.trim(),
                                phc = com.gp.ancshield.domain.AamProfileContext.displayPhcName(""),
                                sc = com.gp.ancshield.domain.AamProfileContext.displayShortCentreName(""),
                                lmp = lmp.trim(),
                                edd = autoWindows.edd.ifBlank { lmp.trim() },
                                mobile = mobile.ifBlank { "9876543210" },
                                moderateHb = moderateHb.trim(),
                                severeHb = severeHb.trim(),
                                td1 = td1Date.trim().ifBlank { "Not Given" },
                                td2 = td2Date.trim().ifBlank { "Not Given" },
                                bgRhDone = bgRhDone,
                                hivDone = hivDone,
                                hbsAgDone = hbsAgDone,
                                sickleDone = sickleDone,
                                anc1Status = "Done",
                                techoDate1 = TechoFormulas.todayFormattedTecho(),
                                window1Start = autoWindows.w1Start,
                                window1End = autoWindows.w1End,
                                window2Start = autoWindows.w2Start,
                                window2End = autoWindows.w2End,
                                window3Start = autoWindows.w3Start,
                                window3End = autoWindows.w3End,
                                window4Start = autoWindows.w4Start,
                                window4End = autoWindows.w4End,
                                namoshreeApproved = namoshree,
                                age = ageStr.toIntOrNull() ?: 23,
                                notes = notes.trim(),
                                weightKg = weightKg,
                                systolicBp = systolicBp,
                                diastolicBp = diastolicBp,
                                hbLevel = hbLevel
                            )
                            onAddMother(rec)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal600,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("submit_new_mother_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("સગર્ભા બહેન ઉમેરો", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
