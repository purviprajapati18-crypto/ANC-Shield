package com.gp.ancshield.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.domain.DeliveryDetails
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.PncDeliveryManager
import com.gp.ancshield.ui.modals.DeliveryEditorDialog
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
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800

import android.net.Uri
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.WarningAmber
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.domain.PendingEntriesReminderScheduler
import com.gp.ancshield.domain.PncVisitChecklistManager
import com.gp.ancshield.domain.PncVisitChecklistRecord
import com.gp.ancshield.domain.ReminderScheduleConfig
import com.gp.ancshield.ui.modals.PncVisitChecklistModal

private data class ActiveVisitChecklistTarget(
    val woman: CalculatedWomanData,
    val visitKey: String,
    val pncDayNumber: Int?,
    val scheduledDateStr: String,
    val isCurrentlyCompleted: Boolean
)

@Composable
fun PncSectionScreen(
    pncRecords: List<CalculatedWomanData>,
    allProofs: List<AncProofEntity> = emptyList(),
    pendingRecordIds: Set<String> = emptySet(),
    currentStaffName: String = "",
    reminderConfig: ReminderScheduleConfig = ReminderScheduleConfig(),
    onSelectWoman: (CalculatedWomanData) -> Unit,
    onUpdateDelivery: (String, DeliveryDetails) -> Unit,
    onTogglePncVisitDay: (String, Int) -> Unit,
    onToggleChildVaccine: (String, String) -> Unit = { _, _ -> },
    onMoveBackToAnc: (String) -> Unit,
    onSavePncVisitChecklist: (String, PncVisitChecklistRecord, Int?) -> Unit = { _, _, _ -> },
    onClearPncVisitChecklist: (String, String, Int?) -> Unit = { _, _, _ -> },
    onAddProofFromUri: (String, Uri, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteProofConfirmed: (AncProofEntity) -> Unit = {},
    onOpenReminderSettings: () -> Unit = {},
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf("all") }
    var editingWoman by remember { mutableStateOf<CalculatedWomanData?>(null) }
    var activeChecklistTarget by remember { mutableStateOf<ActiveVisitChecklistTarget?>(null) }

    val dueTodayOrOverdueCount = remember(pncRecords) {
        pncRecords.count { PncDeliveryManager.hasDueOrOverdueVisit(it.record) }
    }
    val lbwCount = remember(pncRecords) {
        pncRecords.count {
            PncDeliveryManager.isLowBirthWeight(PncDeliveryManager.extractDeliveryDetails(it.record))
        }
    }
    val childVaccineDueCount = remember(pncRecords) {
        pncRecords.count { PncDeliveryManager.hasPendingChildVaccineDue(it.record) }
    }
    val completed42dCount = remember(pncRecords) {
        pncRecords.count {
            val d = PncDeliveryManager.extractDeliveryDetails(it.record)
            42 in d.completedVisitDays || PncDeliveryManager.daysSinceDelivery(d.deliveryDate) >= 42
        }
    }
    val missingPhotoMotherCount = remember(pncRecords, allProofs) {
        pncRecords.count { PncVisitChecklistManager.countVisitsMissingPhotoProof(it.record, allProofs) > 0 }
    }
    val missingPhotoVisitsTotal = remember(pncRecords, allProofs) {
        pncRecords.sumOf { PncVisitChecklistManager.countVisitsMissingPhotoProof(it.record, allProofs) }
    }

    val filteredRecords = remember(pncRecords, allProofs, searchQuery, activeFilter) {
        val q = searchQuery.trim().lowercase()
        pncRecords.filter { w ->
            val matchesSearch = q.isEmpty() ||
                w.name.lowercase().contains(q) ||
                w.id.lowercase().contains(q) ||
                w.mobile.contains(q) ||
                w.sc.lowercase().contains(q)
            if (!matchesSearch) return@filter false
            val details = PncDeliveryManager.extractDeliveryDetails(w.record)
            when (activeFilter) {
                "pnc_due" -> PncDeliveryManager.hasDueOrOverdueVisit(w.record)
                "no_photo" -> PncVisitChecklistManager.countVisitsMissingPhotoProof(w.record, allProofs) > 0
                "lbw" -> PncDeliveryManager.isLowBirthWeight(details)
                "child_vax" -> PncDeliveryManager.hasPendingChildVaccineDue(w.record)
                "done_42d" -> 42 in details.completedVisitDays || PncDeliveryManager.daysSinceDelivery(details.deliveryDate) >= 42
                else -> true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone50)
            .testTag("pnc_section_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "pnc_header") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Emerald50)
                                    .border(1.dp, Emerald100, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChildCare,
                                    contentDescription = "PNC Section",
                                    tint = Emerald700,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PNC — પ્રસૂતિ બાદની સંભાળ",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.5.sp,
                                    color = Stone900,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Delivered Mothers • Home Visits D1–D42",
                                    fontSize = 11.sp,
                                    color = Stone500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (reminderConfig.enabled) Teal50 else Stone100,
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (reminderConfig.enabled) Teal200 else Stone200,
                                        RoundedCornerShape(99.dp)
                                    )
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { onOpenReminderSettings() }
                                    .testTag("pnc_reminder_settings_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (reminderConfig.enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                        contentDescription = "Reminder settings",
                                        tint = if (reminderConfig.enabled) Teal700 else Stone500,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = PendingEntriesReminderScheduler.formatScheduleBadge(reminderConfig),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (reminderConfig.enabled) Teal800 else Stone600,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        // Compact Summary KPIs (4-up: Total, PNC Due, LBW, Child Vaccine Due)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PncMiniStatPill(
                                label = "કુલ PNC",
                                value = "${pncRecords.size}",
                                bg = Teal50,
                                fg = Teal800,
                                borderCol = Teal200,
                                modifier = Modifier.weight(1f)
                            )
                            PncMiniStatPill(
                                label = "PNC બાકી",
                                value = "$dueTodayOrOverdueCount",
                                bg = Amber50,
                                fg = Amber800,
                                borderCol = Amber100,
                                modifier = Modifier.weight(1f)
                            )
                            PncMiniStatPill(
                                label = "ફોટો બાકી",
                                value = "$missingPhotoVisitsTotal",
                                bg = if (missingPhotoVisitsTotal > 0) Rose50 else Emerald50,
                                fg = if (missingPhotoVisitsTotal > 0) Rose700 else Emerald700,
                                borderCol = if (missingPhotoVisitsTotal > 0) Rose100 else Emerald100,
                                modifier = Modifier.weight(1f)
                            )
                            PncMiniStatPill(
                                label = "LBW <2.5",
                                value = "$lbwCount",
                                bg = Rose50,
                                fg = Rose700,
                                borderCol = Rose100,
                                modifier = Modifier.weight(1f)
                            )
                            PncMiniStatPill(
                                label = "બાળ રસી",
                                value = "$childVaccineDueCount",
                                bg = Emerald50,
                                fg = Emerald700,
                                borderCol = Emerald100,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Quick Filter Pills
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple("all", "All (${pncRecords.size})", Stone900),
                                Triple("pnc_due", "PNC Due ($dueTodayOrOverdueCount)", Amber700),
                                Triple("no_photo", "No Photo ($missingPhotoMotherCount)", Rose700),
                                Triple("lbw", "LBW <2.5kg ($lbwCount)", Rose700),
                                Triple("child_vax", "Child Vax Due ($childVaccineDueCount)", Teal700),
                                Triple("done_42d", "42d Done ($completed42dCount)", Emerald700)
                            ).forEach { (key, label, activeColor) ->
                                val selected = activeFilter == key
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (selected) activeColor else Stone100,
                                    modifier = Modifier
                                        .border(
                                            1.dp,
                                            if (selected) activeColor else Stone200,
                                            RoundedCornerShape(99.dp)
                                        )
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { activeFilter = key }
                                        .testTag("pnc_filter_$key")
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else Stone700,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }

                        // Search Pill
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Stone50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .border(1.dp, Stone200, RoundedCornerShape(99.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search PNC",
                                    tint = Stone500,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search PNC by Name, ID, or Phone...",
                                            fontSize = 12.sp,
                                            color = Stone500,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = Stone900,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        cursorBrush = SolidColor(Teal700),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("pnc_search_input")
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = Stone600,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { searchQuery = "" }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filteredRecords.isEmpty()) {
                item(key = "pnc_empty_state") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Emerald50),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChildCare,
                                    contentDescription = null,
                                    tint = Emerald700,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "હજુ કોઈ PNC કેસ નોંધાયેલ નથી",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = Stone900
                            )
                            Text(
                                text = "કોઈપણ ANC માતાની વિગત ખોલી 'Delivery → PNC' પર ટેપ કરીને પ્રસૂતિ તારીખ નોંધો. તે આપોઆપ ANC માંથી અહીં આવી જશે.",
                                fontSize = 12.sp,
                                color = Stone500
                            )
                        }
                    }
                }
            } else {
                items(filteredRecords, key = { "pnc_${it.id}" }) { woman ->
                    PncMotherCard(
                        woman = woman,
                        allProofs = allProofs,
                        isPendingSync = woman.isPendingSync || woman.id in pendingRecordIds,
                        onOpenDetails = { onSelectWoman(woman) },
                        onEditDeliveryDate = { editingWoman = woman },
                        onOpenVisitChecklist = { visitKey, dayNum, schedStr, done ->
                            activeChecklistTarget = ActiveVisitChecklistTarget(
                                woman = woman,
                                visitKey = visitKey,
                                pncDayNumber = dayNum,
                                scheduledDateStr = schedStr,
                                isCurrentlyCompleted = done
                            )
                        },
                        onToggleChildVaccine = { code -> onToggleChildVaccine(woman.id, code) },
                        onMoveBackToAnc = { onMoveBackToAnc(woman.id) },
                        onCall = { InbuiltReportGenerator.dialPhoneNumber(context, woman.mobile) },
                        onWhatsApp = {
                            val d = PncDeliveryManager.extractDeliveryDetails(woman.record)
                            val cps = PncDeliveryManager.calculatePncCheckpoints(d)
                            val vax = PncDeliveryManager.calculateChildVaccines(d)
                            val msg = PncDeliveryManager.formatPncChildWhatsAppMessage(woman, d, cps, vax)
                            InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, msg)
                        }
                    )
                }
            }
        }
    }

    editingWoman?.let { woman ->
        DeliveryEditorDialog(
            motherName = woman.name,
            ancId = woman.id,
            initialDetails = PncDeliveryManager.extractDeliveryDetails(woman.record),
            onDismiss = { editingWoman = null },
            onSaveDelivery = { updated ->
                onUpdateDelivery(woman.id, updated)
                editingWoman = null
            },
            onMoveBackToAnc = {
                onMoveBackToAnc(woman.id)
                editingWoman = null
            }
        )
    }

    activeChecklistTarget?.let { target ->
        val latestWoman = pncRecords.find { it.id == target.woman.id } ?: target.woman
        val details = PncDeliveryManager.extractDeliveryDetails(latestWoman.record)
        val existingChecklist = PncVisitChecklistManager.getChecklistForVisit(latestWoman.record, target.visitKey)
        val visitProofs = PncVisitChecklistManager.proofsForVisit(allProofs, latestWoman.id, target.visitKey)
        val isDone = if (target.pncDayNumber != null) {
            target.pncDayNumber in details.completedVisitDays
        } else {
            existingChecklist != null
        }
        PncVisitChecklistModal(
            motherName = latestWoman.name,
            ancId = latestWoman.id,
            visitKey = target.visitKey,
            pncDayNumber = target.pncDayNumber,
            scheduledDateStr = target.scheduledDateStr,
            isStillbirth = details.outcome.equals("Stillbirth", ignoreCase = true),
            isCurrentlyCompleted = isDone,
            initialChecklist = existingChecklist,
            visitProofs = visitProofs,
            currentStaffName = currentStaffName,
            defaultBabyWeight = details.babyWeightKg,
            onDismiss = { activeChecklistTarget = null },
            onSaveChecklist = { rec ->
                onSavePncVisitChecklist(latestWoman.id, rec, target.pncDayNumber)
                activeChecklistTarget = null
            },
            onClearVisit = {
                onClearPncVisitChecklist(latestWoman.id, target.visitKey, target.pncDayNumber)
                activeChecklistTarget = null
            },
            onAddProofFromUri = { uri, tag, caption ->
                onAddProofFromUri(latestWoman.id, uri, tag, caption)
            },
            onDeleteProofConfirmed = onDeleteProofConfirmed,
            onShowToast = onShowToast
        )
    }
}

@Composable
private fun PncMiniStatPill(
    label: String,
    value: String,
    bg: Color,
    fg: Color,
    borderCol: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = modifier.border(1.dp, borderCol, RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = fg,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = fg.copy(alpha = 0.85f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PncMotherCard(
    woman: CalculatedWomanData,
    allProofs: List<AncProofEntity>,
    isPendingSync: Boolean,
    onOpenDetails: () -> Unit,
    onEditDeliveryDate: () -> Unit,
    onOpenVisitChecklist: (visitKey: String, pncDayNumber: Int?, scheduledDateStr: String, isCompleted: Boolean) -> Unit,
    onToggleChildVaccine: (String) -> Unit,
    onMoveBackToAnc: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val details = remember(woman.record.notes) {
        PncDeliveryManager.extractDeliveryDetails(woman.record)
    }
    val checklists = remember(woman.record.notes) {
        PncVisitChecklistManager.parseAllChecklists(woman.record.notes)
    }
    val daysPostPartum = remember(details.deliveryDate) {
        PncDeliveryManager.daysSinceDelivery(details.deliveryDate)
    }
    val checkpoints = remember(details) {
        PncDeliveryManager.calculatePncCheckpoints(details)
    }
    val childVaccines = remember(details) {
        PncDeliveryManager.calculateChildVaccines(details)
    }
    val infantMilestones = remember(woman.id, details, childVaccines, checklists, allProofs) {
        PncVisitChecklistManager.buildInfantMilestones(
            ancId = woman.id,
            details = details,
            childVaccines = childVaccines,
            checklists = checklists,
            allProofs = allProofs
        )
    }
    val missingProofCount = remember(woman.record, allProofs) {
        PncVisitChecklistManager.countVisitsMissingPhotoProof(woman.record, allProofs)
    }
    val isLbw = remember(details) {
        PncDeliveryManager.isLowBirthWeight(details)
    }
    val isStillbirth = details.outcome.equals("Stillbirth", ignoreCase = true)
    var showAllChildVaccines by remember(woman.id) { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(16.dp))
            .clickable { onOpenDetails() }
            .testTag("pnc_mother_card_${woman.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Header Row: Name + Day X badge + Call icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = woman.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Stone900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Stone100) {
                            Text(
                                text = woman.id,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Stone700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = woman.sc,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Stone500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isPendingSync) {
                            Surface(shape = RoundedCornerShape(99.dp), color = Amber50) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudOff,
                                        contentDescription = "Pending Sync",
                                        tint = Amber700,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Sync",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Amber800,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Emerald50,
                    modifier = Modifier.border(1.dp, Emerald100, RoundedCornerShape(99.dp))
                ) {
                    Text(
                        text = "Day $daysPostPartum",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Emerald700,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            // Delivery Date & Edit Row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Teal50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Teal200, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onEditDeliveryDate() }
                    .testTag("pnc_edit_dod_btn_${woman.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Delivery Date",
                            tint = Teal800,
                            modifier = Modifier.size(15.dp)
                        )
                        Column {
                            Text(
                                text = "Delivery: ${details.deliveryDate}",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Teal800,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = buildString {
                                    append(details.deliveryType)
                                    append(" • ")
                                    append(details.deliveryPlace)
                                    append(" • ")
                                    append(details.outcome)
                                    if (details.babyWeightKg.isNotBlank()) {
                                        append(" • ")
                                        append(details.babyWeightKg)
                                        append(" kg")
                                    }
                                },
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Stone700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Delivery Date",
                            tint = Teal800,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Edit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Teal800,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // 7 PNC Home Visit Checkpoint Pills (Day 1, 3, 7, 14, 21, 28, 42) — tap opens Checklist + Photo Proof Modal
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PNC હોમ વિઝિટ (ટેપ કરો: ચેકલિસ્ટ + ફોટો પ્રૂફ):",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Stone600,
                        modifier = Modifier.weight(1f)
                    )
                    if (missingProofCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Rose50,
                            modifier = Modifier.border(1.dp, Rose100, RoundedCornerShape(99.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Rose700, modifier = Modifier.size(10.dp))
                                Text(
                                    text = "$missingProofCount No Photo",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Rose700,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    checkpoints.forEach { cp ->
                        val visitKey = PncVisitChecklistManager.visitTagForPncDay(cp.dayNumber)
                        val proofCount = PncVisitChecklistManager.proofsForVisit(allProofs, woman.id, visitKey).size
                        val checklistRec = checklists[visitKey]
                        val missingProof = cp.isCompleted && proofCount == 0
                        val bg = when {
                            cp.isCompleted && missingProof -> Amber50
                            cp.isCompleted -> Emerald600
                            cp.isOverdue -> Rose50
                            cp.isDueToday -> Amber50
                            else -> Stone100
                        }
                        val fg = when {
                            cp.isCompleted && missingProof -> Amber800
                            cp.isCompleted -> Color.White
                            cp.isOverdue -> Rose700
                            cp.isDueToday -> Amber800
                            else -> Stone700
                        }
                        val borderCol = when {
                            cp.isCompleted && missingProof -> Amber700.copy(alpha = 0.7f)
                            cp.isCompleted -> Emerald600
                            cp.isOverdue -> Rose600.copy(alpha = 0.5f)
                            cp.isDueToday -> Amber700.copy(alpha = 0.5f)
                            else -> Stone200
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = bg,
                            modifier = Modifier
                                .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onOpenVisitChecklist(visitKey, cp.dayNumber, cp.scheduledDateStr, cp.isCompleted)
                                }
                                .testTag("pnc_visit_day_${woman.id}_${cp.dayNumber}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (cp.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Done",
                                            tint = fg,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                    Text(
                                        text = cp.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = fg,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    if (proofCount > 0) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "$proofCount photo proof",
                                            tint = fg,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    } else if (missingProof) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = "Missing photo proof",
                                            tint = Rose700,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = when {
                                        checklistRec?.dangerSignFlag == true -> "ALERT!"
                                        cp.isCompleted && proofCount > 0 -> "${proofCount}📷"
                                        cp.isCompleted -> "No Pic"
                                        else -> cp.scheduledDateStr.take(6)
                                    },
                                    fontSize = 8.5.sp,
                                    fontWeight = if (missingProof || checklistRec?.dangerSignFlag == true) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (checklistRec?.dangerSignFlag == true) Rose700 else fg.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Newborn Care Status Badges (Baby Sex, LBW, Breastfeeding, Danger Signs)
            if (isLbw || details.babySex.isNotBlank() || details.breastfeedingInitiated || details.dangerSignsChecked) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isLbw) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Rose50,
                            modifier = Modifier.border(1.dp, Rose600.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "LBW ${details.babyWeightKg}kg",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Rose700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (details.babySex.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Teal50,
                            modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "Baby: ${details.babySex}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Teal800,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (details.breastfeedingInitiated) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald50,
                            modifier = Modifier.border(1.dp, Emerald100, RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "BF <1h ✓",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Emerald700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (details.dangerSignsChecked) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald50,
                            modifier = Modifier.border(1.dp, Emerald100, RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "Danger Signs ✓",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Emerald700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Infant Follow-up Milestone Checklists + Proof Photo (Birth, 6w, 10w, 14w, 9m)
            if (!isStillbirth) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "બાળ ફોલો-અપ વિઝિટ (ચેકલિસ્ટ + ફોટો પ્રૂફ):",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Teal800
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        infantMilestones.forEach { ms ->
                            val bg = when {
                                ms.isChecklistDone && ms.proofCount > 0 -> Teal700
                                ms.isChecklistDone -> Amber50
                                ms.isDueOrOverdue -> Rose50
                                else -> Stone100
                            }
                            val fg = when {
                                ms.isChecklistDone && ms.proofCount > 0 -> Color.White
                                ms.isChecklistDone -> Amber800
                                ms.isDueOrOverdue -> Rose700
                                else -> Stone700
                            }
                            val borderCol = when {
                                ms.isChecklistDone && ms.proofCount > 0 -> Teal700
                                ms.isChecklistDone -> Amber700.copy(alpha = 0.6f)
                                ms.isDueOrOverdue -> Rose600.copy(alpha = 0.45f)
                                else -> Stone200
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = bg,
                                modifier = Modifier
                                    .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onOpenVisitChecklist(
                                            ms.def.visitKey,
                                            null,
                                            ms.scheduledDateStr,
                                            ms.isChecklistDone
                                        )
                                    }
                                    .testTag("infant_milestone_${woman.id}_${ms.def.groupCode}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (ms.isChecklistDone) "✓ ${ms.def.groupCode}" else ms.def.groupCode,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = fg,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        if (ms.proofCount > 0) {
                                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = fg, modifier = Modifier.size(9.5.dp))
                                        }
                                    }
                                    Text(
                                        text = "${ms.vaccinesDone}/${ms.vaccinesTotal} vax",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = fg.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                val doneCount = childVaccines.count { it.isCompleted }
                val dueCount = childVaccines.count { it.isDueOrOverdue }
                val visibleVaccines = if (showAllChildVaccines) childVaccines else childVaccines.take(8)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "બાળ રસીકરણ ($doneCount/${childVaccines.size} પૂર્ણ${if (dueCount > 0) " • $dueCount બાકી" else ""})",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dueCount > 0) Amber800 else Stone600,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (showAllChildVaccines) "Less" else "All 17",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Teal700,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showAllChildVaccines = !showAllChildVaccines }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                .testTag("pnc_toggle_all_vaccines_${woman.id}")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        visibleVaccines.forEach { vax ->
                            val bg = when {
                                vax.isCompleted -> Teal700
                                vax.isOverdue -> Rose50
                                vax.isDueOrOverdue -> Amber50
                                else -> Stone100
                            }
                            val fg = when {
                                vax.isCompleted -> Color.White
                                vax.isOverdue -> Rose700
                                vax.isDueOrOverdue -> Amber800
                                else -> Stone700
                            }
                            val borderCol = when {
                                vax.isCompleted -> Teal700
                                vax.isOverdue -> Rose600.copy(alpha = 0.45f)
                                vax.isDueOrOverdue -> Amber700.copy(alpha = 0.45f)
                                else -> Stone200
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = bg,
                                modifier = Modifier
                                    .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleChildVaccine(vax.spec.code) }
                                    .testTag("pnc_child_vax_${woman.id}_${vax.spec.code}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (vax.isCompleted) "✓ ${vax.spec.label}" else vax.spec.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = fg,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = vax.spec.group,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = fg.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Compact Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Stone100,
                    modifier = Modifier
                        .border(1.dp, Stone200, RoundedCornerShape(9.dp))
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onCall() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = Teal700, modifier = Modifier.size(13.dp))
                        Text("Call", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Stone700, maxLines = 1, softWrap = false)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Emerald50,
                    modifier = Modifier
                        .border(1.dp, Emerald100, RoundedCornerShape(9.dp))
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onWhatsApp() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "WhatsApp", tint = Emerald700, modifier = Modifier.size(13.dp))
                        Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Emerald700, maxLines = 1, softWrap = false)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Rose50,
                    modifier = Modifier
                        .border(1.dp, Rose100, RoundedCornerShape(9.dp))
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onMoveBackToAnc() }
                        .testTag("pnc_move_to_anc_btn_${woman.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Move to ANC", tint = Rose700, modifier = Modifier.size(13.dp))
                        Text("→ ANC", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Rose700, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
