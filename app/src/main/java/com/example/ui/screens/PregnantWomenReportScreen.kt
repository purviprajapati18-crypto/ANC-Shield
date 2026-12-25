package com.gp.ancshield.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.RecordAuditInfo
import com.gp.ancshield.domain.SubVillageAndPmmvyManager
import com.gp.ancshield.ui.components.AncClinicalTableHeader
import com.gp.ancshield.ui.components.AncClinicalTableRow
import com.gp.ancshield.ui.components.AncViewModeToggleBar
import com.gp.ancshield.ui.components.AncVisitMiniDotsRow
import com.gp.ancshield.ui.components.FilterChipOption
import com.gp.ancshield.ui.components.PendingSyncBadge
import com.gp.ancshield.ui.components.VillageAshaFilterBar
import com.gp.ancshield.ui.components.VillageAshaFilterHelper
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber600
import com.gp.ancshield.ui.theme.Amber700
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Blue100
import com.gp.ancshield.ui.theme.Blue50
import com.gp.ancshield.ui.theme.Blue600
import com.gp.ancshield.ui.theme.Blue700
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
import com.gp.ancshield.ui.theme.Stone300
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

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PregnantWomenReportScreen(
    records: List<CalculatedWomanData>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    activeFilter: String,
    onFilterChange: (String) -> Unit,
    isTableView: Boolean,
    onToggleViewMode: (Boolean) -> Unit,
    criticalSecondsLeft: Int,
    isAlertPinned: Boolean,
    isCriticalAlertDismissed: Boolean,
    onToggleAlertPin: () -> Unit,
    onDismissCriticalAlert: () -> Unit,
    onExpandCriticalAlert: () -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit,
    onQuickRecordAncDate: (String, Int) -> Unit,
    onOpenMonthlySummary: () -> Unit,
    onOpenImportModal: () -> Unit = {},
    onExportFilteredCsv: (List<CalculatedWomanData>) -> Unit,
    onExportFilteredCsvWithLabel: ((List<CalculatedWomanData>, String) -> Unit)? = null,
    onExportFilteredPdf: (List<CalculatedWomanData>, String) -> Unit,
    onExportCaseSheetPdf: (List<CalculatedWomanData>) -> Unit = {},
    pendingSyncCount: Int = 0,
    pendingRecordIds: Set<String> = emptySet(),
    isNetworkAvailable: Boolean = true,
    isSyncing: Boolean = false,
    lastSyncTime: String = "Room DB તૈયાર",
    onManualSync: () -> Unit = {},
    onToggleOfflineMode: () -> Unit = {},
    pncCount: Int = 0,
    onOpenPncSection: () -> Unit = {},
    isAdminRole: Boolean = true,
    auditByRecordId: Map<String, RecordAuditInfo> = emptyMap(),
    needsReviewRecordIds: Set<String> = emptySet(),
    onMarkVerified: (String) -> Unit = {},
    onVerifyAllFiltered: (List<String>) -> Unit = {},
    isVerifyingBatch: Boolean = false
) {
    var searchByIdOnly by remember { mutableStateOf(false) }
    var showExportBottomSheet by remember { mutableStateOf(false) }
    var selectedVillage by rememberSaveable { mutableStateOf(VillageAshaFilterHelper.ALL_VILLAGES) }
    var selectedAsha by rememberSaveable { mutableStateOf(VillageAshaFilterHelper.ALL_ASHA) }
    var isSelectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    val tableHorizontalScroll = rememberScrollState()
    val isDark = LocalAmoledDarkMode.current

    val criticalHbRecords = remember(records) { records.filter { it.isCriticalHb } }
    val highRiskRecords = remember(records) {
        records.filter { it.isHighRisk || it.isCriticalHb }
            .sortedWith(
                compareByDescending<CalculatedWomanData> { it.isCriticalHb }
                    .thenByDescending { it.gestationalWeeks }
            )
    }

    // Primary Smart Filter Chips: All, Needs Review (CHO), High-Risk, 1st Trim, 2nd Trim, 3rd Trim, Pending Sync
    val needsReviewCount = remember(records, needsReviewRecordIds) {
        records.count { it.id in needsReviewRecordIds }
    }
    val primaryFilterChips = remember(records, highRiskRecords, isAdminRole, needsReviewCount, pendingRecordIds) {
        buildList {
            add(FilterChipOption("all", "All", "તમામ સગર્ભા બહેનો (All Records)", records.size, Stone900))
            if (isAdminRole) {
                add(FilterChipOption("needs_review", "Needs Review", "ચકાસણી બાકી (ANM Updates)", needsReviewCount, Amber700))
            }
            add(FilterChipOption("hrp", "High-Risk", "હાઈ-રિસ્ક સગર્ભા બહેનો (HRP)", highRiskRecords.size, Rose700))
            add(FilterChipOption("t1", "1st Trim", "પ્રથમ ત્રિમાસિક (1st Trimester)", records.count { it.trimester == 1 }, Teal700))
            add(FilterChipOption("t2", "2nd Trim", "દ્વિતીય ત્રિમાસિક (2nd Trimester)", records.count { it.trimester == 2 }, Blue600))
            add(FilterChipOption("t3", "3rd Trim", "તૃતીય ત્રિમાસિક (3rd Trimester)", records.count { it.trimester == 3 }, Emerald700))
            add(FilterChipOption("pmmvy_pending", "PMMVY Pending", "PMMVY ફોર્મ બાકી (Pending)", records.count { !SubVillageAndPmmvyManager.isPmmvyDone(it) }, Amber700))
            add(FilterChipOption("pmmvy_done", "PMMVY Done", "PMMVY ફોર્મ પૂર્ણ (Done)", records.count { SubVillageAndPmmvyManager.isPmmvyDone(it) }, Emerald700))
            add(FilterChipOption("pending_sync", "Pending Sync", "Room DB લોકલ સેવ (Pending Sync)", records.count { it.isPendingSync || it.id in pendingRecordIds }, Amber700))
        }
    }

    val villageOptions = remember(records) {
        VillageAshaFilterHelper.buildVillageOptions(records)
    }

    val filteredRecords = remember(records, searchQuery, searchByIdOnly, activeFilter, selectedVillage, selectedAsha, needsReviewRecordIds, pendingRecordIds) {
        records.filter { w ->
            val q = searchQuery.trim().lowercase()
            val matchesSearch = if (q.isEmpty()) {
                true
            } else if (searchByIdOnly) {
                w.id.lowercase().contains(q)
            } else {
                w.name.lowercase().contains(q) ||
                    w.id.lowercase().contains(q) ||
                    w.sc.lowercase().contains(q) ||
                    w.phc.lowercase().contains(q) ||
                    w.mobile.contains(q) ||
                    w.notes.lowercase().contains(q)
            }
            if (!matchesSearch) return@filter false
            if (!VillageAshaFilterHelper.matchesFilters(w, selectedVillage, selectedAsha)) return@filter false

            when (activeFilter) {
                "all" -> true
                "needs_review" -> w.id in needsReviewRecordIds
                "hrp" -> w.isHighRisk || w.isCriticalHb
                "t1" -> w.trimester == 1
                "t2" -> w.trimester == 2
                "t3" -> w.trimester == 3
                "pmmvy_pending" -> !SubVillageAndPmmvyManager.isPmmvyDone(w)
                "pmmvy_done" -> SubVillageAndPmmvyManager.isPmmvyDone(w)
                "pending_sync" -> w.isPendingSync || w.id in pendingRecordIds
                "due" -> w.hasActiveVisitTime
                "missed" -> w.hasMissedVisit
                "upcoming_3days" -> w.hasUpcoming3Days
                "critical_hb" -> w.isCriticalHb
                "anemia" -> w.moderateHb.isNotBlank() && w.moderateHb != "-"
                "namo_pending" -> !w.namoshreeApproved.equals("Yes", true)
                "age_risk" -> w.age < 19 || w.age >= 35
                "lab_no" -> !w.bgRhDone.equals("Yes", true) ||
                    !w.hivDone.equals("Yes", true) ||
                    !w.hbsAgDone.equals("Yes", true) ||
                    !w.sickleDone.equals("Yes", true)
                else -> true
            }
        }
    }

    val pendingReviewIdsInView = remember(filteredRecords, needsReviewRecordIds) {
        filteredRecords.mapNotNull { w -> if (w.id in needsReviewRecordIds) w.id else null }
    }

    val activeFilterBaseTitle = remember(activeFilter, primaryFilterChips) {
        primaryFilterChips.find { it.key == activeFilter }?.fullTitleGu ?: when (activeFilter) {
            "critical_hb" -> "ગંભીર એનિમિયા (Hb < 7 gm%)"
            "anemia" -> "મધ્યમ એનિમિયા (Hb 7–9.9 gm%)"
            "missed" -> "ચૂકી ગયેલ મુલાકાતો (Missed Visits)"
            "due" -> "હાલમાં ચાલુ મુલાકાત (Active Visit)"
            "upcoming_3days" -> "આગામી ૩ દિવસમાં મુલાકાત"
            "namo_pending" -> "નમોશ્રી યોજના બાકી"
            "pmmvy_pending" -> "PMMVY ફોર્મ બાકી (Pending)"
            "pmmvy_done" -> "PMMVY ફોર્મ પૂર્ણ (Done)"
            "age_risk" -> "ઉંમર જોખમ (<19 / ≥35 વર્ષ)"
            "needs_review" -> "ચકાસણી બાકી (ANM Updates)"
            "lab_no" -> "લેબ ટેસ્ટ બાકી"
            else -> "તમામ સગર્ભા બહેનો (All Records)"
        }
    }

    val activeFilterTitle = remember(activeFilterBaseTitle, selectedVillage, selectedAsha, villageOptions) {
        VillageAshaFilterHelper.formatExportLabel(activeFilterBaseTitle, selectedVillage, selectedAsha, villageOptions)
    }

    val activeCsvExportLabel = remember(activeFilter, selectedVillage, selectedAsha, villageOptions) {
        val villageSlug = VillageAshaFilterHelper.displayVillageName(selectedVillage, villageOptions)
            ?.replace(Regex("[^a-zA-Z0-9]+"), "_")
            ?.trim('_')
        val ashaSlug = if (selectedAsha != VillageAshaFilterHelper.ALL_ASHA) {
            selectedAsha.replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_')
        } else null
        buildList {
            add("ANC_Register")
            if (!villageSlug.isNullOrBlank()) add(villageSlug)
            if (!ashaSlug.isNullOrBlank()) add("ASHA_$ashaSlug")
            if (activeFilter != "all") add(activeFilter)
        }.joinToString("_")
    }

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = if (selectedIds.isNotEmpty()) 158.dp else 88.dp),
        verticalArrangement = Arrangement.spacedBy(if (isTableView) 0.dp else 10.dp)
    ) {
        // 1. Automatic High-Risk ANC 30-Second Red Card Pop-Up on App Login
        if (highRiskRecords.isNotEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    if (!isCriticalAlertDismissed) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Rose700,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.5.dp, Rose800, RoundedCornerShape(16.dp))
                                .testTag("high_risk_anc_login_popup")
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Rose700, Rose600, Rose800)
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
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
                                                .clip(CircleShape)
                                                .background(Color.White),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = Rose700,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "હાઈ-રિસ્ક ANC તાત્કાલિક એલર્ટ (High-Risk): ${highRiskRecords.size} કેસ",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.5.sp,
                                                lineHeight = 14.5.sp,
                                                color = Color.White
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(99.dp),
                                                    color = Color.White.copy(alpha = 0.22f)
                                                ) {
                                                    Text(
                                                        text = if (isAlertPinned) "પીન કરેલ છે (Pinned)" else "${criticalSecondsLeft}s ઓટો પોપ-અપ",
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                    )
                                                }
                                                if (criticalHbRecords.isNotEmpty()) {
                                                    Text(
                                                        text = "• ${criticalHbRecords.size} ગંભીર Hb (<7)",
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Rose100
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        IconButton(onClick = onToggleAlertPin, modifier = Modifier.size(26.dp)) {
                                            Icon(
                                                Icons.Default.PushPin,
                                                contentDescription = "Pin",
                                                tint = if (isAlertPinned) Color.White else Rose200,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        IconButton(onClick = onDismissCriticalAlert, modifier = Modifier.size(26.dp)) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Close",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                highRiskRecords.take(5).forEach { w ->
                                    val riskTag = formatShortRiskReason(w)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White.copy(alpha = 0.96f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectWoman(w) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${w.name} (${w.id})",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.5.sp,
                                                    color = Stone900,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "$riskTag • ${w.gestationalAgeText} • EDD: ${w.edd}",
                                                    fontSize = 10.sp,
                                                    color = Rose800,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Rose700
                                            ) {
                                                Text(
                                                    text = "વિગત →",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (highRiskRecords.size > 5) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White.copy(alpha = 0.18f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onFilterChange("hrp")
                                                onDismissCriticalAlert()
                                            }
                                    ) {
                                        Text(
                                            text = "તમામ ${highRiskRecords.size} હાઈ-રિસ્ક (HRP) કેસ જુઓ →",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            modifier = Modifier.padding(vertical = 5.dp, horizontal = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Rose600,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Rose800, RoundedCornerShape(10.dp))
                                .clickable { onExpandCriticalAlert() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "હાઈ-રિસ્ક ANC: ${highRiskRecords.size} સગર્ભા બહેનો (${criticalHbRecords.size} ગંભીર Hb <7)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "પોપ-અપ જુઓ (30s)",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Single Unified Sticky Search & Smart Filter Bar + View Mode Toggle (Smart Cards / Clinical Table)
        stickyHeader {
            Surface(
                color = if (isDark) Color(0xFF0B111E).copy(alpha = 0.97f) else Color(0xFFF8FAFC).copy(alpha = 0.97f),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Row 1: Pill-Shaped Search Bar + Consolidated Top-Right "Export" Icon Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Pill-Shaped Search Input
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White,
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .border(1.25.dp, Teal200, RoundedCornerShape(99.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Teal700,
                                    modifier = Modifier.size(18.dp)
                                )

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = if (searchByIdOnly) {
                                                "Search ANC ID (e.g. A131122635N)..."
                                            } else {
                                                "Search Name, ANC ID, or Village..."
                                            },
                                            fontSize = 12.5.sp,
                                            color = Stone500,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchChange,
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Stone900
                                        ),
                                        cursorBrush = SolidColor(Teal700),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("report_search_input")
                                    )
                                }

                                // Clear (X) Button when query is non-empty
                                if (searchQuery.isNotEmpty()) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Stone100,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .clickable { onSearchChange("") }
                                            .testTag("clear_top_search_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear Search",
                                                tint = Stone700,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }

                                // Voice / ID Scope Toggle Pill inside the Search Bar
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (searchByIdOnly) Teal700 else Teal50,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { searchByIdOnly = !searchByIdOnly }
                                        .testTag("search_scope_toggle_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (searchByIdOnly) Icons.Default.Badge else Icons.Default.Mic,
                                            contentDescription = "Toggle Voice or ID Search",
                                            tint = if (searchByIdOnly) Color.White else Teal800,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (searchByIdOnly) "ID" else "All",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (searchByIdOnly) Color.White else Teal800
                                        )
                                    }
                                }
                            }
                        }

                        // Consolidated Top-Right "Export" Icon Button
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Teal800,
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { showExportBottomSheet = true }
                                .testTag("open_export_sheet_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.IosShare,
                                    contentDescription = "Export Reports",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Export",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Row 2: Single Horizontal Row of Smart Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        com.gp.ancshield.ui.components.SelectModeTogglePill(
                            isSelectMode = isSelectMode,
                            selectedCount = selectedIds.size,
                            testTag = "register_select_mode_btn",
                            onClick = {
                                if (isSelectMode) {
                                    isSelectMode = false
                                    selectedIds = emptySet()
                                } else {
                                    isSelectMode = true
                                }
                            }
                        )
                        primaryFilterChips.forEach { chip ->
                            val selected = activeFilter == chip.key
                            val bg by animateColorAsState(
                                targetValue = if (selected) chip.dotColor else Color.White,
                                animationSpec = tween(200),
                                label = "chipBg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (selected) Color.White else Stone800,
                                animationSpec = tween(200),
                                label = "chipFg"
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = bg,
                                modifier = Modifier
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) chip.dotColor else Stone200,
                                        shape = RoundedCornerShape(99.dp)
                                    )
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { onFilterChange(chip.key) }
                                    .testTag("filter_chip_${chip.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (!selected && chip.key != "all") {
                                        Box(
                                            modifier = Modifier
                                                .size(6.5.dp)
                                                .clip(CircleShape)
                                                .background(chip.dotColor)
                                        )
                                    }
                                    Text(
                                        text = "${chip.labelGu} (${chip.count})",
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        color = fg
                                    )
                                }
                            }
                        }

                        // Dedicated PNC section quick-access pill
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald50,
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = Emerald600.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(99.dp)
                                )
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { onOpenPncSection() }
                                .testTag("register_open_pnc_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChildCare,
                                    contentDescription = "Open PNC Section",
                                    tint = Emerald700,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "PNC ($pncCount)",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    color = Emerald700,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // If a specialized filter from MH Monitor is active, show a dismissible active chip
                        if (primaryFilterChips.none { it.key == activeFilter }) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Teal700,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { onFilterChange("all") }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "$activeFilterTitle (${filteredRecords.size})",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear Filter",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Row 3: Village / Faliya & optional ASHA Worker Quick Filter Pills
                    VillageAshaFilterBar(
                        recordsForCounts = records,
                        selectedVillage = selectedVillage,
                        onSelectVillage = { selectedVillage = it },
                        selectedAsha = selectedAsha,
                        onSelectAsha = { selectedAsha = it },
                        allRecordsForAsha = records,
                        testTagPrefix = "register_village"
                    )

                    // Row 4: Result Count + Segmented View Switcher (Smart Cards | Clinical Table)
                    AncViewModeToggleBar(
                        recordCount = filteredRecords.size,
                        isTableView = isTableView,
                        onToggleViewMode = onToggleViewMode
                    )

                    // Row 5 (CHO Admin Only): One-Tap Batch Verify All Filtered Entries Banner
                    if (isAdminRole && pendingReviewIdsInView.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Amber50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Amber600.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .testTag("batch_verify_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${pendingReviewIdsInView.size} ANM entries pending CHO review",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber800,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isVerifyingBatch) Amber600 else Emerald700,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable(enabled = !isVerifyingBatch) {
                                            onVerifyAllFiltered(pendingReviewIdsInView)
                                        }
                                        .testTag("verify_all_filtered_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Verify All",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isVerifyingBatch) "Verifying..." else "Verify All (${pendingReviewIdsInView.size})",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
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
        }

        // 3. Smart Patient Cards List (or Empty State)
        if (filteredRecords.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .border(1.dp, Stone200, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Teal700,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "\"$searchQuery\" સાથે મેળ ખાતો કોઈ સગર્ભા રેકોર્ડ મળ્યો નથી"
                            } else {
                                "આ ફિલ્ટરમાં કોઈ સગર્ભા બહેનનો રેકોર્ડ નથી"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Stone800
                        )
                        if (searchQuery.isNotBlank() || activeFilter != "all" || selectedVillage != VillageAshaFilterHelper.ALL_VILLAGES || selectedAsha != VillageAshaFilterHelper.ALL_ASHA) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Teal700,
                                modifier = Modifier
                                    .clickable {
                                        onSearchChange("")
                                        searchByIdOnly = false
                                        onFilterChange("all")
                                        selectedVillage = VillageAshaFilterHelper.ALL_VILLAGES
                                        selectedAsha = VillageAshaFilterHelper.ALL_ASHA
                                    }
                                    .testTag("reset_empty_register_search_btn")
                            ) {
                                Text(
                                    text = "Show All (${records.size})",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else if (isTableView) {
            item(key = "clinical_table_header") {
                Box(modifier = Modifier.padding(top = 8.dp)) {
                    AncClinicalTableHeader(
                        horizontalScrollState = tableHorizontalScroll,
                        isAdminRole = isAdminRole
                    )
                }
            }
            itemsIndexed(filteredRecords, key = { _, item -> "tbl_${item.id}" }) { index, woman ->
                val isChecked = woman.id in selectedIds
                AncClinicalTableRow(
                    index = index,
                    isLastRow = index == filteredRecords.lastIndex,
                    woman = woman,
                    horizontalScrollState = tableHorizontalScroll,
                    isPendingSync = woman.isPendingSync || woman.id in pendingRecordIds,
                    auditInfo = auditByRecordId[woman.id],
                    isAdminRole = isAdminRole,
                    needsAdminReview = woman.id in needsReviewRecordIds,
                    isSelectMode = isSelectMode,
                    isSelected = isChecked,
                    onToggleSelect = {
                        selectedIds = if (isChecked) selectedIds - woman.id else selectedIds + woman.id
                    },
                    onLongPressSelect = {
                        isSelectMode = true
                        selectedIds = selectedIds + woman.id
                    },
                    onMarkVerified = { onMarkVerified(woman.id) },
                    onSelectWoman = { onSelectWoman(woman) },
                    onQuickRecordAncDate = onQuickRecordAncDate,
                    formatShortRiskReason = ::formatShortRiskReason
                )
            }
        } else {
            item(key = "smart_cards_top_spacer") {
                Spacer(modifier = Modifier.height(2.dp))
            }
            itemsIndexed(filteredRecords, key = { _, item -> item.id }) { _, woman ->
                val isChecked = woman.id in selectedIds
                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                    SmartPatientCard(
                        woman = woman,
                        isPendingSync = woman.isPendingSync || woman.id in pendingRecordIds,
                        auditInfo = auditByRecordId[woman.id],
                        isAdminRole = isAdminRole,
                        needsAdminReview = woman.id in needsReviewRecordIds,
                        isSelectMode = isSelectMode,
                        isSelected = isChecked,
                        onToggleSelect = {
                            selectedIds = if (isChecked) selectedIds - woman.id else selectedIds + woman.id
                        },
                        onLongPressSelect = {
                            isSelectMode = true
                            selectedIds = selectedIds + woman.id
                        },
                        onMarkVerified = { onMarkVerified(woman.id) },
                        onSelectWoman = { onSelectWoman(woman) },
                        onQuickRecordAncDate = onQuickRecordAncDate
                    )
                }
            }
        }
    }

        // Sticky Multi-Select Action Bar for batch ANC Case-Sheet PDF export
        com.gp.ancshield.ui.components.MultiSelectStickyActionBar(
            visible = selectedIds.isNotEmpty(),
            selectedCount = selectedIds.size,
            filteredTotalCount = filteredRecords.size,
            testTagPrefix = "register",
            onSelectAllFiltered = {
                selectedIds = filteredRecords.map { it.id }.toSet()
            },
            onClear = {
                selectedIds = emptySet()
            },
            onExportSelectedPdf = {
                val chosen = records.filter { it.id in selectedIds }
                if (chosen.isNotEmpty()) {
                    onExportCaseSheetPdf(chosen)
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Consolidated Export Bottom Sheet (Full PDF, Filtered PDF, Excel CSV)
    if (showExportBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showExportBottomSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Export & Reports (રિપોર્ટ નિકાસ)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Stone900
                        )
                        Text(
                            text = com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir"),
                            fontSize = 11.5.sp,
                            color = Stone500
                        )
                    }
                    IconButton(onClick = { showExportBottomSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Stone600)
                    }
                }

                HorizontalDivider(color = Stone100)

                // Option 1: Full PDF Report
                ExportSheetOptionRow(
                    icon = Icons.Default.PictureAsPdf,
                    title = "Full PDF Report (તમામ સગર્ભા રજીસ્ટર PDF)",
                    subtitle = "તમામ ${records.size} સગર્ભા બહેનોનો સંપૂર્ણ રંગીન PDF અહેવાલ",
                    badgeText = "${records.size} Records",
                    accentColor = Rose700,
                    bgColor = Rose50,
                    testTag = "export_full_pdf_btn",
                    onClick = {
                        showExportBottomSheet = false
                        onExportFilteredPdf(records, "તમામ સગર્ભા બહેનો (All Records)")
                    }
                )

                // Option 2: Filtered PDF Report
                ExportSheetOptionRow(
                    icon = Icons.Default.PictureAsPdf,
                    title = "Filtered PDF ($activeFilterTitle)",
                    subtitle = "હાલના ફિલ્ટર મુજબ ${filteredRecords.size} સગર્ભા બહેનોનો PDF રિપોર્ટ",
                    badgeText = "${filteredRecords.size} Filtered",
                    accentColor = Teal700,
                    bgColor = Teal50,
                    testTag = "export_filtered_pdf_btn",
                    onClick = {
                        showExportBottomSheet = false
                        onExportFilteredPdf(filteredRecords, activeFilterTitle)
                    }
                )

                // Option 3: Excel CSV
                ExportSheetOptionRow(
                    icon = Icons.Default.Download,
                    title = "Excel CSV Sheet ($activeFilterTitle)",
                    subtitle = "Google Sheet / Excel માટે ${filteredRecords.size} રેકોર્ડ્સની CSV ફાઇલ",
                    badgeText = "CSV",
                    accentColor = Emerald700,
                    bgColor = Emerald50,
                    testTag = "export_excel_csv_btn",
                    onClick = {
                        showExportBottomSheet = false
                        if (onExportFilteredCsvWithLabel != null) {
                            onExportFilteredCsvWithLabel(filteredRecords, activeCsvExportLabel)
                        } else {
                            onExportFilteredCsv(filteredRecords)
                        }
                    }
                )

                // Quick Secondary Row: Monthly Summary & Google Sheet Import
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Stone50,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showExportBottomSheet = false
                                onOpenMonthlySummary()
                            }
                            .testTag("open_monthly_summary_card_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, tint = Teal700, modifier = Modifier.size(16.dp))
                            Text("માસિક સમીક્ષા", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Stone800)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Stone50,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showExportBottomSheet = false
                                onOpenImportModal()
                            }
                            .testTag("open_sheet_import_card_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, tint = Emerald700, modifier = Modifier.size(16.dp))
                            Text("Sheet આયાત", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Stone800)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportSheetOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String,
    accentColor: Color,
    bgColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(19.dp))
                }
                Column {
                    Text(
                        text = title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Stone900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = Stone600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = accentColor
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/**
 * Uniform, Dynamic, Clinical-Grade Smart Patient Card:
 * - Left Risk Accent Stripe for instant visual triage (Crimson HRP, Amber Mod/Review, Teal/Emerald Normal).
 * - Row 1 (Spacious Header): Circular gestational progress ring + Full Gujarati Name / Husband / Village + single-line Risk Pill.
 * - Row 2 (Uniform Data Strip): Crisp metadata bar with full ANC ID, full EDD date (never clipped!), and key Hb/Age stat.
 * - Row 3 (Clean FlowRow Badges): Pending Sync, Lab, and Td badges with strict single-line clamping (fixes vertical wrapping).
 * - Row 4 (Balanced Footer): ANC 1–4 progress mini-dots on the left + 3 accessible 48.dp quick-action buttons on the right.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun SmartPatientCard(
    woman: CalculatedWomanData,
    isPendingSync: Boolean = woman.isPendingSync,
    auditInfo: RecordAuditInfo? = null,
    isAdminRole: Boolean = true,
    needsAdminReview: Boolean = auditInfo?.needsAdminReview == true,
    isSelectMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onLongPressSelect: () -> Unit = {},
    onMarkVerified: () -> Unit = {},
    onSelectWoman: () -> Unit,
    onQuickRecordAncDate: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val isDark = LocalAmoledDarkMode.current
    val isHighRisk = woman.isHighRisk || woman.isCriticalHb
    val husbandName = remember(woman.name) { extractHusbandNameFromFullName(woman.name) }
    val shortRiskReason = remember(woman) { formatShortRiskReason(woman) }

    val cardBg = if (isDark) Color(0xFF0B111E) else Color.White
    val stripBg = if (isDark) Color(0xFF111827) else Stone50
    val dividerColor = if (isDark) Color(0xFF1E293B) else Stone200
    val primaryText = if (isDark) Color(0xFFF1F5F9) else Stone900
    val secondaryText = if (isDark) Color(0xFF94A3B8) else Stone600

    val accentStripeColor = when {
        isHighRisk -> Rose600
        needsAdminReview -> Amber600
        woman.isModerateRisk -> Amber600
        else -> Teal600
    }

    // Trimester color for Circular Gestational Progress Ring
    val ringColor = when {
        woman.isOverdueEdd || woman.gestationalWeeks > 40 -> Rose600
        woman.trimester == 1 -> Teal600
        woman.trimester == 2 -> Blue600
        else -> Emerald600
    }
    val progressFraction = (woman.gestationalWeeks.coerceIn(0, 40) / 40f)

    // Determine next actionable ANC visit (1..4) for quick "Record Visit" button
    val nextActionableAncNum = remember(woman) {
        val slots = listOf(
            1 to woman.anc1Slot,
            2 to woman.anc2Slot,
            3 to woman.anc3Slot,
            4 to woman.anc4Slot
        )
        slots.firstOrNull { (_, s) ->
            s.slot == VisitSlotType.VISIT_TIME || s.slot == VisitSlotType.MISSED || s.slot == VisitSlotType.UPCOMING_3DAYS
        }?.first ?: slots.firstOrNull { (_, s) -> s.slot != VisitSlotType.DONE }?.first
    }

    // Specific pending Lab Tests & Td Vaccination badges
    val pendingLabTests = remember(woman.bgRhDone, woman.hivDone, woman.hbsAgDone, woman.sickleDone) {
        buildList {
            if (!woman.bgRhDone.equals("Yes", true)) add("BG/Rh")
            if (!woman.hivDone.equals("Yes", true)) add("HIV")
            if (!woman.hbsAgDone.equals("Yes", true)) add("HBsAg")
            if (!woman.sickleDone.equals("Yes", true)) add("Sickle")
        }
    }
    val pendingTdDoses = remember(woman.td1, woman.td2) {
        buildList {
            if (woman.td1.isBlank() || woman.td1.equals("Not Given", true)) add("Td-1")
            if (woman.td2.isBlank() || woman.td2.equals("Not Given", true)) add("Td-2")
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                if (isDark) Color(0xFF0F2F2F) else Teal50.copy(alpha = 0.55f)
            } else {
                cardBg
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> Teal700
                    needsAdminReview -> Amber600.copy(alpha = 0.65f)
                    isHighRisk -> Rose200
                    else -> dividerColor
                },
                shape = RoundedCornerShape(16.dp)
            )
            .combinedClickable(
                onClick = {
                    if (isSelectMode) onToggleSelect() else onSelectWoman()
                },
                onLongClick = { onLongPressSelect() }
            )
            .testTag("patient_card_${woman.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // ROW 1: Optional Checkbox + Gestational Progress Ring + Full Name/Husband/Village + Risk Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isSelectMode) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = if (isSelected) "Selected" else "Select Mother",
                            tint = if (isSelected) Teal700 else secondaryText,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { onToggleSelect() }
                                .testTag("register_checkbox_${woman.id}")
                        )
                    }
                    // Subtle Vertical Risk Accent Pill next to ring
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (isSelected) Teal700 else accentStripeColor)
                    )

                    // Circular Gestational Progress Ring
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(46.dp)) {
                            val strokeWidth = 4.2.dp.toPx()
                            drawArc(
                                color = ringColor.copy(alpha = if (isDark) 0.25f else 0.16f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth)
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * progressFraction,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${woman.gestationalWeeks}w",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp,
                                lineHeight = 12.5.sp,
                                color = if (isDark) Color.White else ringColor,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "T${woman.trimester}",
                                fontSize = 8.5.sp,
                                lineHeight = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = secondaryText,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Full Mother Name & Husband / Village (plenty of horizontal breathing room!)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = woman.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            lineHeight = 18.sp,
                            color = primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "પતિ: $husbandName • ${woman.sc.ifBlank { com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM") }}",
                            fontSize = 11.5.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Risk Status Pill (compact, single-line, bounded width)
                    when {
                        isHighRisk -> {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Rose50,
                                modifier = Modifier
                                    .widthIn(max = 118.dp)
                                    .border(1.dp, Rose200, RoundedCornerShape(99.dp))
                            ) {
                                Text(
                                    text = "HRP • $shortRiskReason",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Rose700,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                )
                            }
                        }
                        woman.isModerateRisk -> {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Amber100,
                                modifier = Modifier.widthIn(max = 118.dp)
                            ) {
                                Text(
                                    text = "Mod • $shortRiskReason",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Amber800,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp)
                                )
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Emerald50,
                                modifier = Modifier.border(0.75.dp, Emerald100, RoundedCornerShape(99.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Emerald600,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Normal",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Emerald700,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // ROW 2: Uniform Clinical Data Strip (ANC ID | Full EDD Date | Hb or Age)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = stripBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.75.dp, dividerColor, RoundedCornerShape(10.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // ANC ID
                        Text(
                            text = woman.id,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = primaryText,
                            maxLines = 1,
                            softWrap = false
                        )

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(13.dp)
                                .background(dividerColor)
                        )

                        // Full EDD Date (always fully readable!)
                        Text(
                            text = "EDD: ${woman.edd.ifBlank { "-" }}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            color = if (isDark) Color(0xFF5EEAD4) else Teal800,
                            maxLines = 1,
                            softWrap = false
                        )

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(13.dp)
                                .background(dividerColor)
                        )

                        // Key Vital: Hb if recorded, else Age
                        val hbVal = woman.hbLevel
                        val vitalLabel = if (hbVal != null) {
                            "Hb: ${"%.1f".format(hbVal)}"
                        } else {
                            "Age: ${woman.age}y"
                        }
                        val vitalColor = when {
                            woman.isCriticalHb -> Rose700
                            hbVal != null && hbVal < 10.0 -> Amber800
                            else -> secondaryText
                        }
                        Text(
                            text = vitalLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.5.sp,
                            color = vitalColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // ROW 3: Pending Care Status Chips (FlowRow guarantees ZERO vertical letter wrapping!)
                if (isPendingSync || pendingLabTests.isNotEmpty() || pendingTdDoses.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (isPendingSync) {
                            PendingSyncBadge()
                        }
                        if (pendingLabTests.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = Blue50,
                                modifier = Modifier.border(0.75.dp, Blue100, RoundedCornerShape(7.dp))
                            ) {
                                Text(
                                    text = "Lab બાકી: ${pendingLabTests.joinToString(", ")}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Blue700,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                            }
                        }
                        if (pendingTdDoses.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = Amber50,
                                modifier = Modifier.border(0.75.dp, Amber100, RoundedCornerShape(7.dp))
                            ) {
                                Text(
                                    text = "Td બાકી: ${pendingTdDoses.joinToString(" / ")}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber800,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                            }
                        }
                    }
                }

                // Hairline Footer Divider
                HorizontalDivider(color = dividerColor.copy(alpha = 0.7f), thickness = 0.75.dp)

                // ROW 4: ANC 1–4 Mini Progress Dots + 3 Accessible 48.dp Quick-Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "ANC VISITS",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            color = secondaryText,
                            maxLines = 1,
                            softWrap = false
                        )
                        AncVisitMiniDotsRow(woman = woman, compact = false)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Call Action (48.dp touch target)
                        IconButton(
                            onClick = { InbuiltReportGenerator.dialPhoneNumber(context, woman.mobile) },
                            modifier = Modifier.testTag("call_btn_${woman.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Teal50)
                                    .border(1.dp, Teal200, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Call Mother",
                                    tint = Teal700,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // 2. WhatsApp Action (48.dp touch target)
                        IconButton(
                            onClick = {
                                val reminderMsg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપની ANC તપાસ/રસીકરણ માટે સમયસર હાજર રહેવા વિનંતી. (ANC ID: ${woman.id}, EDD: ${woman.edd.ifBlank { "-" }})"
                                InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, reminderMsg)
                            },
                            modifier = Modifier.testTag("whatsapp_btn_${woman.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Emerald50)
                                    .border(1.dp, Emerald100, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send WhatsApp Reminder",
                                    tint = Emerald700,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // 3. Log ANC Visit Action (48.dp touch target)
                        IconButton(
                            onClick = {
                                if (nextActionableAncNum != null) {
                                    onQuickRecordAncDate(woman.id, nextActionableAncNum)
                                } else {
                                    onSelectWoman()
                                }
                            },
                            modifier = Modifier.testTag("record_visit_btn_${woman.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (nextActionableAncNum != null) Teal700 else Stone100),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditCalendar,
                                    contentDescription = "Record ANC Visit",
                                    tint = if (nextActionableAncNum != null) Color.White else Stone600,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Optional Admin Review Strip (for CHO verification of ANM updates)
            if (needsAdminReview) {
                HorizontalDivider(color = Amber100, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Amber50)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Amber100,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Amber700)
                            )
                            Text(
                                text = "Updated by ANM • Pending Review",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Amber800,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (isAdminRole) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald700,
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { onMarkVerified() }
                                .testTag("mark_verified_btn_${woman.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Mark Verified",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Mark Verified ✓",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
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
}

private fun extractHusbandNameFromFullName(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+"))
    return when {
        parts.size >= 3 -> parts[1]
        parts.size == 2 -> parts[1]
        else -> "નોંધાયેલ"
    }
}

private fun formatShortRiskReason(w: CalculatedWomanData): String {
    val hbVal = w.hbLevel
    if (w.severeHb.isNotBlank() && w.severeHb != "-") {
        return "Hb ${w.severeHb}"
    }
    if (hbVal != null && hbVal < 7.0) {
        return "Hb $hbVal"
    }
    if (w.systolicBp >= 140 || w.diastolicBp >= 90) {
        return "PIH ${w.systolicBp}/${w.diastolicBp}"
    }
    if (w.age < 19) return "Age ${w.age}y"
    if (w.age >= 35) return "Age ${w.age}y"
    if (w.gravida >= 4) return "G${w.gravida}"
    if (w.heightCm in 1.0..144.9) return "Ht ${w.heightCm.toInt()}cm"
    if (w.weightKg in 1.0..44.9) return "Wt ${w.weightKg.toInt()}kg"
    if (w.isOverdueEdd) return "Overdue >40w"
    if (w.moderateHb.isNotBlank() && w.moderateHb != "-") {
        return "Hb ${w.moderateHb}"
    }
    if (hbVal != null && hbVal < 10.0) {
        return "Hb $hbVal"
    }
    if (w.rhVe.isNotBlank() && w.rhVe != "-") return "Rh -ve"
    val firstReason = w.highRiskReasons.firstOrNull() ?: return "HRP"
    return firstReason.take(12)
}
