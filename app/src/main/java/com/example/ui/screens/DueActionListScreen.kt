package com.gp.ancshield.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.domain.DailyMorningWorkScheduler
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.MamtaDayGujaratiPdfGenerator
import com.gp.ancshield.domain.MamtaDiwasCampPlanner
import com.gp.ancshield.domain.SavedPdfResult
import com.gp.ancshield.domain.SubVillageAndPmmvyManager
import com.gp.ancshield.domain.VhndCampBeneficiaryItem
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
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose200
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Rose800
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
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
import kotlin.math.abs

private data class SegmentedDueTab(
    val key: String,
    val titleEn: String,
    val titleGu: String,
    val count: Int,
    val activeBg: Color,
    val softBg: Color,
    val borderCol: Color,
    val icon: ImageVector
)

private data class ActionUrgencyInfo(
    val badgeText: String,
    val badgeBg: Color,
    val badgeBorder: Color,
    val badgeFg: Color,
    val pendingItemTitle: String,
    val pendingItemWindowOrDetail: String,
    val targetAncNum: Int?,
    val whatsAppGujaratiMessage: String
)

@Composable
fun DueActionListScreen(
    records: List<CalculatedWomanData>,
    pendingRecordIds: Set<String> = emptySet(),
    onSelectWoman: (CalculatedWomanData) -> Unit,
    onQuickUpdateTechoDate: (String, Int) -> Unit,
    onExportCsv: (List<CalculatedWomanData>, String) -> Unit,
    onExportPdf: (List<CalculatedWomanData>, String) -> Unit,
    onExportCaseSheetPdf: (List<CalculatedWomanData>) -> Unit = {},
    onHeaderCollapsedChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var selectedCategory by rememberSaveable { mutableStateOf("missed") }
    var dueSearchQuery by rememberSaveable { mutableStateOf("") }
    var selectedVillage by rememberSaveable { mutableStateOf(VillageAshaFilterHelper.ALL_VILLAGES) }
    var selectedAsha by rememberSaveable { mutableStateOf(VillageAshaFilterHelper.ALL_ASHA) }
    var showVhndCampSheet by rememberSaveable { mutableStateOf(false) }
    var isHeaderForcedCollapsed by rememberSaveable { mutableStateOf(false) }
    var isSelectMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val isScrolledPastHeader by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 180
        }
    }
    val showCompactIndicator = isHeaderForcedCollapsed || isScrolledPastHeader

    LaunchedEffect(showCompactIndicator) {
        onHeaderCollapsedChange(showCompactIndicator)
    }

    val vhndCampItems = remember(records) {
        MamtaDiwasCampPlanner.buildVhndCampDueList(records)
    }

    val missedList = remember(records) { records.filter { it.hasMissedVisit } }
    val visitTimeList = remember(records) { records.filter { it.hasActiveVisitTime } }
    val upcoming3DaysList = remember(records) { records.filter { it.hasUpcoming3Days } }
    val labPendingList = remember(records) {
        records.filter {
            !it.bgRhDone.equals("Yes", true) ||
                !it.hivDone.equals("Yes", true) ||
                !it.hbsAgDone.equals("Yes", true) ||
                !it.sickleDone.equals("Yes", true)
        }
    }

    // If missedList is empty on initial open, default to visit_time so the CHO sees active items immediately
    LaunchedEffect(missedList.size, visitTimeList.size) {
        if (selectedCategory == "missed" && missedList.isEmpty() && visitTimeList.isNotEmpty()) {
            selectedCategory = "visit_time"
        }
    }

    val segmentedTabs = remember(missedList.size, visitTimeList.size, upcoming3DaysList.size, labPendingList.size) {
        listOf(
            SegmentedDueTab(
                key = "missed",
                titleEn = "Missed",
                titleGu = "ચૂકી ગયેલ",
                count = missedList.size,
                activeBg = Rose600,
                softBg = Rose50,
                borderCol = Rose200,
                icon = Icons.Default.WarningAmber
            ),
            SegmentedDueTab(
                key = "visit_time",
                titleEn = "Due Today/Active",
                titleGu = "હાલમાં ચાલુ",
                count = visitTimeList.size,
                activeBg = Amber600,
                softBg = Amber50,
                borderCol = Amber100,
                icon = Icons.Default.Schedule
            ),
            SegmentedDueTab(
                key = "upcoming_3days",
                titleEn = "Next 3 Days",
                titleGu = "આગામી 3 દિવસ",
                count = upcoming3DaysList.size,
                activeBg = Blue600,
                softBg = Blue50,
                borderCol = Blue100,
                icon = Icons.Default.EventAvailable
            ),
            SegmentedDueTab(
                key = "lab_pending",
                titleEn = "Lab Pending",
                titleGu = "લેબ ટેસ્ટ બાકી",
                count = labPendingList.size,
                activeBg = Teal700,
                softBg = Teal50,
                borderCol = Teal200,
                icon = Icons.Default.Science
            )
        )
    }

    val categoryBaseList = when (selectedCategory) {
        "missed" -> missedList
        "visit_time" -> visitTimeList
        "upcoming_3days" -> upcoming3DaysList
        "lab_pending" -> labPendingList
        else -> visitTimeList
    }

    val villageOptions = remember(categoryBaseList) {
        VillageAshaFilterHelper.buildVillageOptions(categoryBaseList)
    }

    val currentList = remember(categoryBaseList, dueSearchQuery, selectedVillage, selectedAsha) {
        val q = dueSearchQuery.trim().lowercase()
        categoryBaseList.filter { w ->
            if (!VillageAshaFilterHelper.matchesFilters(w, selectedVillage, selectedAsha)) return@filter false
            if (q.isEmpty()) true
            else {
                w.name.lowercase().contains(q) ||
                    w.id.lowercase().contains(q) ||
                    w.mobile.contains(q) ||
                    w.sc.lowercase().contains(q) ||
                    w.notes.lowercase().contains(q)
            }
        }
    }

    val activeTabObj = segmentedTabs.find { it.key == selectedCategory } ?: segmentedTabs[0]
    val activeVillageLabel = VillageAshaFilterHelper.displayVillageName(selectedVillage, villageOptions)
    val exportTitle = remember(activeTabObj, selectedVillage, selectedAsha, villageOptions) {
        VillageAshaFilterHelper.formatExportLabel(
            baseTitle = "Due_Action_${activeTabObj.titleEn}",
            selectedVillage = selectedVillage,
            selectedAsha = selectedAsha,
            villageOptions = villageOptions
        )
    }
    val subtitleLocation = if (!activeVillageLabel.isNullOrBlank()) activeVillageLabel else com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone50)
    ) {
        // Scrollable list where the entire header scrolls smoothly up for full-screen ANC viewing
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 0.dp,
                end = 0.dp,
                top = if (isHeaderForcedCollapsed) 48.dp else 0.dp,
                bottom = if (selectedIds.isNotEmpty()) 158.dp else 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isHeaderForcedCollapsed) {
                item(key = "due_header_panel") {
                    Surface(
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                // Title + Export Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Due & Missed Action Center",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Stone900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$subtitleLocation • ${activeTabObj.titleGu} (${currentList.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Stone500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        com.gp.ancshield.ui.components.SelectModeTogglePill(
                            isSelectMode = isSelectMode,
                            selectedCount = selectedIds.size,
                            testTag = "due_select_mode_btn",
                            onClick = {
                                if (isSelectMode) {
                                    isSelectMode = false
                                    selectedIds = emptySet()
                                } else {
                                    isSelectMode = true
                                }
                            }
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = activeTabObj.activeBg,
                            modifier = Modifier
                                .clickable {
                                    onExportPdf(currentList, exportTitle)
                                }
                                .testTag("due_export_pdf_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "Export PDF",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "PDF (${currentList.size})",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Stone100,
                            modifier = Modifier
                                .border(1.dp, Stone200, RoundedCornerShape(10.dp))
                                .clickable {
                                    onExportCsv(currentList, exportTitle)
                                }
                                .testTag("due_export_csv_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Export CSV",
                                    tint = Stone700,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "CSV",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = Stone700,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Compact collapse-header toggle with accessible 48dp touch target
                        IconButton(
                            onClick = {
                                isHeaderForcedCollapsed = true
                                coroutineScope.launch { listState.scrollToItem(0) }
                            },
                            modifier = Modifier.testTag("due_collapse_header_btn")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Stone100)
                                    .border(1.dp, Stone200, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Full Screen ANC List",
                                    tint = Stone700,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Mamta Diwas / VHND Camp Planner Action Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Emerald50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Emerald600.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable { showVhndCampSheet = true }
                        .testTag("open_vhnd_camp_planner_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Emerald600),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Campaign,
                                    contentDescription = "Mamta Diwas VHND Planner",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Mamta Diwas / VHND Camp Planner",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.5.sp,
                                    color = Emerald700
                                )
                                Text(
                                    text = "ANC • Td રસી • લેબ બાકી (${vhndCampItems.size} સગર્ભા) • ASHA WhatsApp યાદી",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Emerald700,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald600
                        ) {
                            Text(
                                text = "Open (${vhndCampItems.size})",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Clean Horizontal Segmented Control: Missed | Due Today/Active | Next 3 Days | Lab Pending
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Stone100,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Stone200, RoundedCornerShape(14.dp))
                        .testTag("due_segmented_control_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        segmentedTabs.forEach { tab ->
                            val isSelected = selectedCategory == tab.key
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = if (isSelected) tab.activeBg else Color.White,
                                shadowElevation = if (isSelected) 2.dp else 0.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(11.dp))
                                    .clickable { selectedCategory = tab.key }
                                    .testTag("due_segment_${tab.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else tab.activeBg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${tab.titleEn} (${tab.count})",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color.White else Stone800,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                // Village / Faliya & optional ASHA Worker Quick Filter Pills
                VillageAshaFilterBar(
                    recordsForCounts = categoryBaseList,
                    selectedVillage = selectedVillage,
                    onSelectVillage = { selectedVillage = it },
                    selectedAsha = selectedAsha,
                    onSelectAsha = { selectedAsha = it },
                    allRecordsForAsha = records,
                    testTagPrefix = "due_village"
                )

                // Compact Search Pill inside Sticky Header
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Stone50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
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
                            contentDescription = "Search Due Mothers",
                            tint = Stone500,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (dueSearchQuery.isEmpty()) {
                                Text(
                                    text = "Filter ${activeTabObj.titleEn} by Name, ANC ID, or Phone...",
                                    fontSize = 12.sp,
                                    color = Stone500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = dueSearchQuery,
                                onValueChange = { dueSearchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Stone900,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                cursorBrush = SolidColor(Teal700),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("due_action_search_input")
                            )
                        }
                        if (dueSearchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Search",
                                tint = Stone600,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { dueSearchQuery = "" }
                            )
                        }
                    }
                    }
                }
            }
            }
            }

            if (currentList.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .border(1.dp, Stone200, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Emerald50),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Emerald600,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "કોઈ પેન્ડિંગ કેસ નથી (All Clear!)",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Stone900
                            )
                            Text(
                                text = "${activeTabObj.titleEn} વિભાગમાં હાલ કોઈ સગર્ભા બહેનની તપાસ બાકી નથી.",
                                fontSize = 12.sp,
                                color = Stone500
                            )
                        }
                    }
                }
            } else {
                items(currentList, key = { it.id }) { woman ->
                    val isChecked = woman.id in selectedIds
                    Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                        DueActionMotherCard(
                            woman = woman,
                            isPendingSync = woman.isPendingSync || woman.id in pendingRecordIds,
                            selectedCategory = selectedCategory,
                            isSelectMode = isSelectMode,
                            isSelected = isChecked,
                            onToggleSelect = {
                                selectedIds = if (isChecked) selectedIds - woman.id else selectedIds + woman.id
                            },
                            onLongPressSelect = {
                                isSelectMode = true
                                selectedIds = selectedIds + woman.id
                            },
                            onSelectWoman = { onSelectWoman(woman) },
                            onQuickUpdateTechoDate = onQuickUpdateTechoDate,
                            onSendWhatsApp = { msg ->
                                InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, msg)
                            },
                            onDialCall = {
                                InbuiltReportGenerator.dialPhoneNumber(context, woman.mobile)
                            }
                        )
                    }
                }
            }
        }

        // Small compact sticky indicator bar shown ONLY when header is scrolled out of view or collapsed
        AnimatedVisibility(
            visible = showCompactIndicator,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        isHeaderForcedCollapsed = false
                        coroutineScope.launch { listState.animateScrollToItem(0) }
                    }
                    .testTag("due_compact_top_indicator")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 7.dp),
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
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(activeTabObj.activeBg)
                        )
                        Text(
                            text = "${activeTabObj.titleEn} (${currentList.size})",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = Stone900,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!activeVillageLabel.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Teal50,
                                modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(99.dp))
                            ) {
                                Text(
                                    text = activeVillageLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Teal800,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = activeTabObj.softBg,
                            modifier = Modifier
                                .border(1.dp, activeTabObj.borderCol, RoundedCornerShape(99.dp))
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { onExportPdf(currentList, exportTitle) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "Export PDF",
                                    tint = activeTabObj.activeBg,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "PDF",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = activeTabObj.activeBg,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Stone100,
                            modifier = Modifier
                                .border(1.dp, Stone200, RoundedCornerShape(99.dp))
                                .clip(RoundedCornerShape(99.dp))
                                .clickable {
                                    isHeaderForcedCollapsed = false
                                    coroutineScope.launch { listState.animateScrollToItem(0) }
                                }
                                .testTag("due_expand_filters_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Show Filters",
                                    tint = Stone800,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Filters",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Stone800,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Multi-Select Action Bar for batch ANC Case-Sheet PDF export
        com.gp.ancshield.ui.components.MultiSelectStickyActionBar(
            visible = selectedIds.isNotEmpty(),
            selectedCount = selectedIds.size,
            filteredTotalCount = currentList.size,
            testTagPrefix = "due",
            onSelectAllFiltered = {
                selectedIds = currentList.map { it.id }.toSet()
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

    if (showVhndCampSheet) {
        MamtaDiwasVhndPlannerSheet(
            vhndItems = vhndCampItems,
            onDismiss = { showVhndCampSheet = false },
            onSelectWoman = { woman ->
                showVhndCampSheet = false
                onSelectWoman(woman)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun DueActionMotherCard(
    woman: CalculatedWomanData,
    isPendingSync: Boolean = woman.isPendingSync,
    selectedCategory: String,
    isSelectMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onLongPressSelect: () -> Unit = {},
    onSelectWoman: () -> Unit,
    onQuickUpdateTechoDate: (String, Int) -> Unit,
    onSendWhatsApp: (String) -> Unit,
    onDialCall: () -> Unit
) {
    val urgencyInfo = remember(woman, selectedCategory) {
        resolveActionUrgencyInfo(woman, selectedCategory)
    }

    val leftBorderAccent = urgencyInfo.badgeFg

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) Teal50.copy(alpha = 0.55f) else Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> Teal700
                    selectedCategory == "missed" -> Rose200
                    else -> Stone200
                },
                shape = RoundedCornerShape(18.dp)
            )
            .combinedClickable(
                onClick = {
                    if (isSelectMode) onToggleSelect() else onSelectWoman()
                },
                onLongClick = { onLongPressSelect() }
            )
            .testTag("due_action_card_${woman.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Optional Checkbox | Full Mother Name | 32.dp Call Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectMode) {
                    Icon(
                        imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                        contentDescription = if (isSelected) "Selected" else "Select Mother",
                        tint = if (isSelected) Teal700 else Stone500,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(24.dp)
                            .clickable { onToggleSelect() }
                            .testTag("due_checkbox_${woman.id}")
                    )
                }
                Text(
                    text = woman.name,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.5.sp,
                    color = Stone900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                Surface(
                    shape = CircleShape,
                    color = Stone100,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable { onDialCall() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call Mother",
                            tint = Teal700,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Status & Metadata Row: Urgency Pill + Inline HRP Badge + ANC ID / GA / EDD (all non-wrapping)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = urgencyInfo.badgeBg,
                    modifier = Modifier.border(1.dp, urgencyInfo.badgeBorder, RoundedCornerShape(99.dp))
                ) {
                    Text(
                        text = urgencyInfo.badgeText,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = urgencyInfo.badgeFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (isPendingSync) {
                    PendingSyncBadge()
                }

                if (woman.isHighRisk) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Rose100,
                        modifier = Modifier.border(1.dp, Rose200, RoundedCornerShape(99.dp))
                    ) {
                        Text(
                            text = "HRP",
                            fontWeight = FontWeight.Black,
                            fontSize = 9.5.sp,
                            color = Rose800,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Stone100
                ) {
                    Text(
                        text = woman.id,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = Stone700,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "${woman.gestationalWeeks}w (T${woman.trimester})",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Stone600,
                    maxLines = 1,
                    softWrap = false
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Teal50
                ) {
                    Text(
                        text = "EDD: ${woman.edd.ifBlank { "-" }}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Teal800,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Middle Clinical Box: Exact Pending Item (e.g., "ANC-3 Visit" or "Sickle Cell / HBsAg Lab")
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = urgencyInfo.badgeBg.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, urgencyInfo.badgeBorder, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "બાકી કાર્યવાહી: ${urgencyInfo.pendingItemTitle}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = leftBorderAccent
                        )
                        Text(
                            text = urgencyInfo.pendingItemWindowOrDetail,
                            fontSize = 11.5.sp,
                            color = Stone700,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Bottom Row: Equal-width WhatsApp & Log Visit Now Buttons with 16.dp icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onSendWhatsApp(urgencyInfo.whatsAppGujaratiMessage) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald50,
                        contentColor = Emerald700
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .border(1.dp, Emerald100, RoundedCornerShape(10.dp))
                        .testTag("whatsapp_reminder_btn_${woman.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "WhatsApp",
                        tint = Emerald700,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WhatsApp",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        if (selectedCategory != "lab_pending" && urgencyInfo.targetAncNum != null) {
                            onQuickUpdateTechoDate(woman.id, urgencyInfo.targetAncNum)
                        } else {
                            onSelectWoman()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Teal700,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .testTag("log_visit_now_btn_${woman.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.EditCalendar,
                        contentDescription = "Log Visit",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedCategory == "lab_pending") "Log Lab / Visit" else "Log Visit Now",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private fun resolveActionUrgencyInfo(
    woman: CalculatedWomanData,
    selectedCategory: String
): ActionUrgencyInfo {
    val slots = listOf(
        1 to woman.anc1Slot,
        2 to woman.anc2Slot,
        3 to woman.anc3Slot,
        4 to woman.anc4Slot
    )

    if (selectedCategory == "lab_pending") {
        val missingLabs = buildList {
            if (!woman.bgRhDone.equals("Yes", true)) add("Blood Group & Rh")
            if (!woman.hivDone.equals("Yes", true)) add("HIV")
            if (!woman.hbsAgDone.equals("Yes", true)) add("HBsAg")
            if (!woman.sickleDone.equals("Yes", true)) add("Sickle Cell")
        }
        val labTitle = if (missingLabs.isEmpty()) "All Basic Labs" else missingLabs.joinToString(" / ") + " Lab"
        val msg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપના સગર્ભાવસ્થાના જરૂરી લેબ ટેસ્ટ ($labTitle) બાકી છે. કૃપા કરીને આગામી મમતા દિવસે અથવા સબસેન્ટર પર આવી તપાસ કરાવી લેશો. (ANC ID: ${woman.id})"
        return ActionUrgencyInfo(
            badgeText = "${missingLabs.size.coerceAtLeast(1)} Lab Pending",
            badgeBg = Teal50,
            badgeBorder = Teal200,
            badgeFg = Teal800,
            pendingItemTitle = labTitle,
            pendingItemWindowOrDetail = "પાયાના ANC લેબોરેટરી સ્ક્રીનિંગ ટેસ્ટ ત્વરિત પૂર્ણ કરવા",
            targetAncNum = null,
            whatsAppGujaratiMessage = msg
        )
    }

    // Match the slot corresponding to the active tab first, or fallback to the most urgent slot
    val matchedPair: Pair<Int, VisitSlotInfo> = when (selectedCategory) {
        "missed" -> slots.firstOrNull { it.second.slot == VisitSlotType.MISSED }
        "visit_time" -> slots.firstOrNull { it.second.slot == VisitSlotType.VISIT_TIME }
        "upcoming_3days" -> slots.firstOrNull { it.second.slot == VisitSlotType.UPCOMING_3DAYS }
        else -> null
    } ?: slots.firstOrNull { it.second.slot == VisitSlotType.MISSED }
        ?: slots.firstOrNull { it.second.slot == VisitSlotType.VISIT_TIME }
        ?: slots.firstOrNull { it.second.slot == VisitSlotType.UPCOMING_3DAYS }
        ?: (4 to woman.anc4Slot)

    val ancNum = matchedPair.first
    val slotInfo = matchedPair.second
    val daysAbs = abs(slotInfo.daysDiff).coerceAtLeast(1)

    return when (slotInfo.slot) {
        VisitSlotType.MISSED -> {
            val badge = "Overdue by $daysAbs day${if (daysAbs > 1) "s" else ""}"
            val msg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપની ANC-$ancNum સગર્ભાવસ્થા તપાસની મુદત (${slotInfo.windowEnd}) વીતી ગઈ છે ($daysAbs દિવસ ઓવરડ્યુ). કૃપા કરીને તાત્કાલિક સબસેન્ટર સંપર્ક કરી તપાસ કરાવી લેશો."
            ActionUrgencyInfo(
                badgeText = badge,
                badgeBg = Rose100,
                badgeBorder = Rose200,
                badgeFg = Rose800,
                pendingItemTitle = "ANC-$ancNum Visit (ચૂકી ગયેલ તપાસ)",
                pendingItemWindowOrDetail = "TeCHO વિન્ડો: ${slotInfo.windowStart} થી ${slotInfo.windowEnd}",
                targetAncNum = ancNum,
                whatsAppGujaratiMessage = msg
            )
        }

        VisitSlotType.VISIT_TIME -> {
            val badge = if (slotInfo.daysDiff == 0) "Due Today" else "Active • ${daysAbs}d left"
            val msg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપની ANC-$ancNum તપાસનો સમય ચાલુ છે (${slotInfo.windowStart} થી ${slotInfo.windowEnd}). સમયસર તપાસ અને રસીકરણ માટે પધારવા વિનંતી."
            ActionUrgencyInfo(
                badgeText = badge,
                badgeBg = Amber100,
                badgeBorder = Amber600.copy(alpha = 0.4f),
                badgeFg = Amber800,
                pendingItemTitle = "ANC-$ancNum Visit (હાલમાં ચાલુ વિન્ડો)",
                pendingItemWindowOrDetail = "TeCHO વિન્ડો: ${slotInfo.windowStart} થી ${slotInfo.windowEnd}",
                targetAncNum = ancNum,
                whatsAppGujaratiMessage = msg
            )
        }

        VisitSlotType.UPCOMING_3DAYS -> {
            val badge = "Due in $daysAbs day${if (daysAbs > 1) "s" else ""}"
            val msg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપની ANC-$ancNum તપાસ આગામી $daysAbs દિવસમાં (${slotInfo.windowStart} થી) શરૂ થાય છે. મમતા કાર્ડ સાથે હાજર રહેવા વિનંતી."
            ActionUrgencyInfo(
                badgeText = badge,
                badgeBg = Blue100,
                badgeBorder = Blue600.copy(alpha = 0.35f),
                badgeFg = Blue700,
                pendingItemTitle = "ANC-$ancNum Visit (આગામી $daysAbs દિવસમાં શરૂ)",
                pendingItemWindowOrDetail = "TeCHO વિન્ડો: ${slotInfo.windowStart} થી ${slotInfo.windowEnd}",
                targetAncNum = ancNum,
                whatsAppGujaratiMessage = msg
            )
        }

        else -> {
            val msg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપની ANC-$ancNum તપાસ માટે સમયસર સંપર્ક કરવા વિનંતી."
            ActionUrgencyInfo(
                badgeText = "Scheduled",
                badgeBg = Emerald50,
                badgeBorder = Emerald100,
                badgeFg = Emerald700,
                pendingItemTitle = "ANC-$ancNum Visit",
                pendingItemWindowOrDetail = "TeCHO વિન્ડો: ${slotInfo.windowStart} થી ${slotInfo.windowEnd}",
                targetAncNum = ancNum,
                whatsAppGujaratiMessage = msg
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MamtaDiwasVhndPlannerSheet(
    vhndItems: List<VhndCampBeneficiaryItem>,
    onDismiss: () -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var serviceFilter by rememberSaveable { mutableStateOf("all") }
    var selectedSubVillages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var generatedPdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }

    val villageCounts = remember(vhndItems) {
        MamtaDiwasCampPlanner.countBySubVillage(vhndItems)
    }

    // All 9 sub-villages of AAM Morjadi in requested order (plus any extra villages present in register)
    val subVillageOptions = remember(villageCounts) {
        val base = SubVillageAndPmmvyManager.AAM_MORJADI_SUB_VILLAGES
        val extras = villageCounts.keys
            .filter { k -> base.none { it.equals(k, ignoreCase = true) } }
            .map { key -> key.replaceFirstChar { it.uppercase() } }
            .sorted()
        base + extras
    }

    val villageFilteredItems = remember(vhndItems, selectedSubVillages) {
        MamtaDiwasCampPlanner.filterBySubVillages(vhndItems, selectedSubVillages)
    }

    val ancCount = remember(villageFilteredItems) { villageFilteredItems.count { it.needsAncCheckup } }
    val tdCount = remember(villageFilteredItems) { villageFilteredItems.count { it.needsTdVaccine } }
    val labCount = remember(villageFilteredItems) { villageFilteredItems.count { it.needsLabTests } }
    val hrpCount = remember(villageFilteredItems) { villageFilteredItems.count { it.isSevereHrpFollowUp } }

    val filteredVhndItems = remember(villageFilteredItems, serviceFilter) {
        when (serviceFilter) {
            "anc" -> villageFilteredItems.filter { it.needsAncCheckup }
            "td" -> villageFilteredItems.filter { it.needsTdVaccine }
            "lab" -> villageFilteredItems.filter { it.needsLabTests }
            "hrp" -> villageFilteredItems.filter { it.isSevereHrpFollowUp }
            else -> villageFilteredItems
        }
    }

    val selectedSubVillagesList = remember(selectedSubVillages, subVillageOptions) {
        subVillageOptions.filter { it in selectedSubVillages }
    }

    val activeVillageLabelGu = remember(selectedSubVillagesList) {
        MamtaDayGujaratiPdfGenerator.formatSelectedSubVillageLabelGu(selectedSubVillagesList)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Stone50,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 14.dp)
                .testTag("mamta_diwas_vhnd_planner_sheet"),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Header Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Emerald700, Teal800)
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "મમતા દિવસ (VHND) કેમ્પ પ્લાનર",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.5.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM")} • $activeVillageLabelGu • ${filteredVhndItems.size} ડ્યુ",
                                fontSize = 10.8.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Emerald100,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .clickable {
                                    DailyMorningWorkScheduler.triggerImmediateMorningBriefingNow(context)
                                    Toast.makeText(
                                        context,
                                        "8:30 AM Morning Briefing Notification Triggered!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .testTag("test_830am_notification_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Test 8:30 AM Notification",
                                    tint = Amber100,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "8:30 AM",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // 4-Metric Mini Summary Row (live counts for selected sub-villages!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VhndSummaryPill(
                            label = "ANC તપાસ",
                            count = ancCount,
                            modifier = Modifier.weight(1f)
                        )
                        VhndSummaryPill(
                            label = "Td રસીકરણ",
                            count = tdCount,
                            modifier = Modifier.weight(1f)
                        )
                        VhndSummaryPill(
                            label = "લેબ ટેસ્ટ",
                            count = labCount,
                            modifier = Modifier.weight(1f)
                        )
                        VhndSummaryPill(
                            label = "ગંભીર HRP",
                            count = hrpCount,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Manual Sub-Village Multi-Select Bar (All 9 sub-villages of AAM Morjadi)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Teal200, RoundedCornerShape(14.dp))
                    .testTag("vhnd_sub_village_selector_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Select Sub-Village",
                                tint = Teal700,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "પેટાગામ પસંદ કરો (${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM")} — Multi-Select)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Stone900,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selectedSubVillages.isNotEmpty()) {
                            Text(
                                text = "Clear (${selectedSubVillages.size})",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Rose700,
                                modifier = Modifier
                                    .clickable { selectedSubVillages = emptySet() }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("vhnd_clear_sub_villages_btn")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val allSelected = selectedSubVillages.isEmpty()
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (allSelected) Teal700 else Stone50,
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (allSelected) Teal800 else Stone200,
                                    shape = RoundedCornerShape(99.dp)
                                )
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { selectedSubVillages = emptySet() }
                                .testTag("vhnd_sub_village_chip_all")
                        ) {
                            Text(
                                text = "તમામ (${vhndItems.size})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (allSelected) Color.White else Stone800,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        subVillageOptions.forEach { village ->
                            val isSelected = village in selectedSubVillages
                            val count = villageCounts[village.lowercase()] ?: 0
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (isSelected) Emerald700 else if (count > 0) Teal50 else Stone50,
                                modifier = Modifier
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Emerald700 else if (count > 0) Teal200 else Stone200,
                                        shape = RoundedCornerShape(99.dp)
                                    )
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable {
                                        selectedSubVillages = if (isSelected) {
                                            selectedSubVillages - village
                                        } else {
                                            selectedSubVillages + village
                                        }
                                    }
                                    .testTag("vhnd_sub_village_chip_${village.lowercase().replace(" ", "_")}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Text(
                                        text = "$village ($count)",
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected || count > 0) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = when {
                                            isSelected -> Color.White
                                            count > 0 -> Teal800
                                            else -> Stone500
                                        },
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Primary Action Row: WhatsApp (ગુજરાતી) | Gujarati PDF | Copy | Share Other
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    enabled = filteredVhndItems.isNotEmpty(),
                    onClick = {
                        val msg = MamtaDiwasCampPlanner.formatAshaCallingListWhatsAppMessage(
                            items = filteredVhndItems,
                            selectedSubVillages = selectedSubVillagesList
                        )
                        shareAshaCallingListViaWhatsApp(context, msg)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald600,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("share_asha_calling_list_whatsapp_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Share Gujarati list via WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "WhatsApp",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Button(
                    enabled = filteredVhndItems.isNotEmpty() && !isGeneratingPdf,
                    onClick = {
                        isGeneratingPdf = true
                        scope.launch {
                            try {
                                val saved = MamtaDayGujaratiPdfGenerator.generateGujaratiDueListPdf(
                                    context = context,
                                    items = filteredVhndItems,
                                    selectedSubVillages = selectedSubVillagesList
                                )
                                generatedPdfResult = saved
                                Toast.makeText(
                                    context,
                                    "✓ ગુજરાતી PDF સેવ થયું: ${saved.savedLocationDisplay}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "PDF બનાવવામાં ભૂલ: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isGeneratingPdf = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rose700,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .heightIn(min = 48.dp)
                        .testTag("export_mamta_day_gujarati_pdf_btn")
                ) {
                    if (isGeneratingPdf) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = "Export Gujarati Mamta Day PDF",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isGeneratingPdf) "PDF..." else "PDF",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    modifier = Modifier
                        .height(48.dp)
                        .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = filteredVhndItems.isNotEmpty()) {
                            val msg = MamtaDiwasCampPlanner.formatAshaCallingListWhatsAppMessage(
                                items = filteredVhndItems,
                                selectedSubVillages = selectedSubVillagesList
                            )
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("ASHA VHND Calling List", msg))
                            Toast.makeText(
                                context,
                                "ગુજરાતી ડ્યુ યાદી કોપી થઈ ગઈ (${filteredVhndItems.size} બહેનો)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .testTag("copy_asha_calling_list_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Gujarati List",
                            tint = Stone700,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Copy",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = Stone800,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Teal50,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, Teal200, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = filteredVhndItems.isNotEmpty()) {
                            val msg = MamtaDiwasCampPlanner.formatAshaCallingListWhatsAppMessage(
                                items = filteredVhndItems,
                                selectedSubVillages = selectedSubVillagesList
                            )
                            MamtaDayGujaratiPdfGenerator.shareGujaratiTextViaSystem(context, msg)
                        }
                        .testTag("share_asha_other_apps_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share via Other Apps",
                            tint = Teal800,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Service Filter Pills Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filterChips = listOf(
                    Triple("all", "All Due (${villageFilteredItems.size})", Emerald700),
                    Triple("anc", "ANC ($ancCount)", Blue600),
                    Triple("td", "Td ($tdCount)", Amber700),
                    Triple("lab", "Lab ($labCount)", Teal700),
                    Triple("hrp", "HRP ($hrpCount)", Rose600)
                )
                filterChips.forEach { (key, label, activeCol) ->
                    val isSelected = serviceFilter == key
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (isSelected) activeCol else Color.White,
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = if (isSelected) activeCol else Stone200,
                                shape = RoundedCornerShape(99.dp)
                            )
                            .clip(RoundedCornerShape(99.dp))
                            .clickable { serviceFilter = key }
                            .testTag("vhnd_filter_chip_$key")
                    ) {
                        Text(
                            text = label,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White else Stone700,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Scrollable List of Auto-Filtered VHND Beneficiaries
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredVhndItems.isEmpty()) {
                    item {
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
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Emerald600,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "પસંદ કરેલ ગામમાં કોઈ ડ્યુ લાભાર્થી નથી",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = Stone900
                                )
                                Text(
                                    text = "$activeVillageLabelGu માટે હાલ કોઈ મમતા દિવસ તપાસ/રસી/લેબ બાકી નથી.",
                                    fontSize = 11.5.sp,
                                    color = Stone500
                                )
                                if (selectedSubVillages.isNotEmpty() || serviceFilter != "all") {
                                    TextButton(
                                        onClick = {
                                            selectedSubVillages = emptySet()
                                            serviceFilter = "all"
                                        }
                                    ) {
                                        Text(
                                            text = "તમામ ગામ જુઓ (Show All)",
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Teal700
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredVhndItems, key = { it.woman.id }) { item ->
                        VhndBeneficiaryCard(
                            item = item,
                            onSelectWoman = { onSelectWoman(item.woman) },
                            onCallMother = {
                                val phone = item.woman.mobile.ifBlank { item.woman.husbandMobile }
                                InbuiltReportGenerator.dialPhoneNumber(context, phone)
                            },
                            onWhatsAppMother = {
                                val phone = item.woman.mobile.ifBlank { item.woman.husbandMobile }
                                val subVillage = MamtaDiwasCampPlanner.resolveItemSubVillage(item)
                                val servicesStr = item.requiredServicesListGu.joinToString(", ")
                                val msg = "નમસ્તે ${item.woman.name} (ગામ: $subVillage), ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("AAM સબસેન્ટર")} ખાતે આગામી મમતા દિવસ (VHND) કેમ્પમાં આપની જરૂરી સેવા ($servicesStr) માટે મમતા કાર્ડ સાથે સમયસર હાજર રહેવા વિનંતી."
                                InbuiltReportGenerator.openWhatsAppReminder(context, phone, msg)
                            }
                        )
                    }
                }
            }
        }
    }

    val pdfReady = generatedPdfResult
    if (pdfReady != null) {
        AlertDialog(
            onDismissRequest = { generatedPdfResult = null },
            containerColor = Color.White,
            title = {
                Text(
                    text = "ગુજરાતી PDF તૈયાર છે!",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = Stone900
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "પેટાગામ: $activeVillageLabelGu\nકુલ સગર્ભા બહેનો: ${pdfReady.recordCount}\nસેવ સ્થળ: ${pdfReady.savedLocationDisplay}",
                        fontSize = 12.5.sp,
                        color = Stone700
                    )
                    Button(
                        onClick = {
                            MamtaDayGujaratiPdfGenerator.sharePdf(
                                context = context,
                                savedPdf = pdfReady,
                                selectedSubVillages = selectedSubVillagesList,
                                preferWhatsApp = true
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald600,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mamta_pdf_share_whatsapp_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp પર PDF મોકલો", fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        onClick = {
                            MamtaDayGujaratiPdfGenerator.sharePdf(
                                context = context,
                                savedPdf = pdfReady,
                                selectedSubVillages = selectedSubVillagesList,
                                preferWhatsApp = false
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal700,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mamta_pdf_share_other_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("અન્ય એપ / પ્રિન્ટ શેર કરો", fontWeight = FontWeight.ExtraBold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { generatedPdfResult = null }) {
                    Text("બંધ કરો", fontWeight = FontWeight.Bold, color = Stone700)
                }
            }
        )
    }
}

@Composable
private fun VhndSummaryPill(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = Color.White
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Emerald100,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VhndBeneficiaryCard(
    item: VhndCampBeneficiaryItem,
    onSelectWoman: () -> Unit,
    onCallMother: () -> Unit,
    onWhatsAppMother: () -> Unit
) {
    val woman = item.woman
    val nameTokens = remember(woman.name) {
        woman.name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val husbandNameDisplay = remember(nameTokens) {
        if (nameTokens.size >= 2) nameTokens[1] else "—"
    }
    val phoneDisplay = remember(woman.mobile, woman.husbandMobile) {
        when {
            woman.mobile.isNotBlank() && woman.husbandMobile.isNotBlank() && woman.mobile != woman.husbandMobile ->
                "${woman.mobile} / પતિ: ${woman.husbandMobile}"
            woman.mobile.isNotBlank() -> woman.mobile
            woman.husbandMobile.isNotBlank() -> "પતિ: ${woman.husbandMobile}"
            else -> "નંબર ઉપલબ્ધ નથી"
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (item.isSevereHrpFollowUp) Rose200 else Stone200,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSelectWoman() }
            .testTag("vhnd_beneficiary_card_${woman.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val subVillage = remember(woman.notes, woman.sc) {
                        MamtaDiwasCampPlanner.resolveItemSubVillage(item)
                    }
                    Text(
                        text = woman.name,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = Stone900
                    )
                    Text(
                        text = "ગામ: $subVillage • પતિ: $husbandNameDisplay • ફોન: $phoneDisplay",
                        fontSize = 11.2.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Stone600
                    )
                    Text(
                        text = "ANC ID: ${woman.id} • ${woman.gestationalWeeks}w • EDD: ${woman.edd.ifBlank { "-" }}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Stone500,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Emerald50,
                        modifier = Modifier
                            .size(32.dp)
                            .border(1.dp, Emerald100, CircleShape)
                            .clip(CircleShape)
                            .clickable { onCallMother() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call Beneficiary",
                                tint = Emerald700,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Teal50,
                        modifier = Modifier
                            .size(32.dp)
                            .border(1.dp, Teal200, CircleShape)
                            .clip(CircleShape)
                            .clickable { onWhatsAppMother() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "WhatsApp Beneficiary",
                                tint = Teal700,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Required VHND Services Badges
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item.requiredServicesListGu.forEach { serviceText ->
                    val isSevereBadge = serviceText.contains("HRP") || serviceText.contains("ગંભીર")
                    val isVaccineBadge = serviceText.contains("Td-")
                    val isLabBadge = serviceText.contains("લેબ ટેસ્ટ")
                    val badgeBg = when {
                        isSevereBadge -> Rose50
                        isVaccineBadge -> Amber50
                        isLabBadge -> Teal50
                        else -> Blue50
                    }
                    val badgeBorder = when {
                        isSevereBadge -> Rose200
                        isVaccineBadge -> Amber600.copy(alpha = 0.35f)
                        isLabBadge -> Teal200
                        else -> Blue100
                    }
                    val badgeFg = when {
                        isSevereBadge -> Rose700
                        isVaccineBadge -> Amber800
                        isLabBadge -> Teal800
                        else -> Blue700
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg,
                        modifier = Modifier.border(1.dp, badgeBorder, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "• $serviceText",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun shareAshaCallingListViaWhatsApp(
    context: Context,
    formattedListText: String
) {
    try {
        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, formattedListText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(whatsappIntent)
    } catch (_: Exception) {
        try {
            val fallbackChooser = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, formattedListText)
                },
                "Share ASHA Calling List (WhatsApp)"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackChooser)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "WhatsApp અથવા શેરિંગ એપ ઉપલબ્ધ નથી.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

