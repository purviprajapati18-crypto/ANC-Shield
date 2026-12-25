package com.gp.ancshield.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.VaccineMetricsSummary
import com.gp.ancshield.data.WomanVaccineProfile
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.ui.components.PendingSyncBadge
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
import com.gp.ancshield.ui.theme.Purple600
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
import com.gp.ancshield.ui.theme.Violet100
import com.gp.ancshield.ui.theme.Violet50
import com.gp.ancshield.ui.theme.Violet700

private data class VaccineFilterPillItem(
    val key: String,
    val label: String,
    val count: Int,
    val activeBg: Color,
    val softBg: Color,
    val borderCol: Color,
    val fgCol: Color
)

@Composable
fun VaccinationScheduleScreen(
    profiles: List<WomanVaccineProfile>,
    metrics: VaccineMetricsSummary,
    pendingRecordIds: Set<String> = emptySet(),
    onSelectWoman: (CalculatedWomanData) -> Unit,
    onQuickRecordVaccineDate: (String, String) -> Unit,
    onExportCsv: (List<CalculatedWomanData>, String) -> Unit = { _, _ -> },
    onExportPdf: (List<CalculatedWomanData>, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var searchTerm by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf("overdue") }

    // Default to overdue if overdue cases exist, or due_5_days if due within 5 days exist
    LaunchedEffect(metrics.overdue, metrics.dueWithin5Days) {
        if (activeFilter == "overdue" && metrics.overdue == 0 && metrics.dueWithin5Days > 0) {
            activeFilter = "due_5_days"
        } else if (activeFilter == "overdue" && metrics.overdue == 0 && metrics.dueWithin5Days == 0) {
            activeFilter = "all"
        }
    }

    val filteredProfiles = remember(profiles, searchTerm, activeFilter) {
        profiles.filter { p ->
            val q = searchTerm.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                p.record.name.lowercase().contains(q) ||
                p.record.id.lowercase().contains(q) ||
                p.record.mobile.contains(q)
            if (!matchesSearch) return@filter false

            when (activeFilter) {
                "overdue" -> p.overallStatus == "overdue"
                "due_5_days" -> p.overallStatus == "due_5_days"
                "upcoming" -> p.overallStatus == "upcoming"
                "completed" -> p.isFullyVaccinated
                "all" -> true
                else -> true
            }
        }
    }

    val filterPills = remember(metrics) {
        listOf(
            VaccineFilterPillItem(
                key = "overdue",
                label = "Overdue",
                count = metrics.overdue,
                activeBg = Rose600,
                softBg = Rose50,
                borderCol = Rose200,
                fgCol = Rose800
            ),
            VaccineFilterPillItem(
                key = "due_5_days",
                label = "Next 5 Days",
                count = metrics.dueWithin5Days,
                activeBg = Amber600,
                softBg = Amber50,
                borderCol = Amber100,
                fgCol = Amber800
            ),
            VaccineFilterPillItem(
                key = "upcoming",
                label = "Upcoming",
                count = metrics.upcomingScheduled,
                activeBg = Blue600,
                softBg = Blue50,
                borderCol = Blue100,
                fgCol = Blue700
            ),
            VaccineFilterPillItem(
                key = "completed",
                label = "Completed",
                count = metrics.fullyVaccinated,
                activeBg = Emerald600,
                softBg = Emerald50,
                borderCol = Emerald100,
                fgCol = Emerald700
            ),
            VaccineFilterPillItem(
                key = "all",
                label = "All",
                count = metrics.total,
                activeBg = Teal700,
                softBg = Stone100,
                borderCol = Stone200,
                fgCol = Stone800
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone50)
    ) {
        // 1. Sleek Linear Progress Header + Filter Pills + Search Bar
        Surface(
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vaccine_linear_progress_header")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Row: Icon + Title + X/Y Badge + Compact PDF + 32.dp Download Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Teal50)
                                .border(1.dp, Teal200, RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vaccines,
                                contentDescription = "Immunization",
                                tint = Teal700,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = "${metrics.fullyVaccinatedRate}% Fully Immunized",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Stone900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald50,
                            modifier = Modifier.border(1.dp, Emerald100, RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "${metrics.fullyVaccinated}/${metrics.total}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                color = Emerald700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Teal700,
                            modifier = Modifier
                                .clickable {
                                    onExportPdf(
                                        filteredProfiles.map { it.record },
                                        "TD_Vaccination_${activeFilter}"
                                    )
                                }
                                .testTag("vaccine_export_pdf_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "Export PDF",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "PDF",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Stone100,
                            modifier = Modifier
                                .size(32.dp)
                                .border(1.dp, Stone200, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onExportCsv(
                                        filteredProfiles.map { it.record },
                                        "TD_Vaccination_${activeFilter}"
                                    )
                                }
                                .testTag("vaccine_export_csv_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Export CSV",
                                    tint = Stone700,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Compact Breakdown Subtitle
                Text(
                    text = "Td-1: ${metrics.td1Completed}/${metrics.total} • Td-2/Booster: ${metrics.td2Completed}/${metrics.total}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Stone600,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Sleek Linear Progress Bar for Overall Immunization Coverage
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Stone100)
                            .border(0.5.dp, Stone200, RoundedCornerShape(99.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((metrics.fullyVaccinatedRate / 100f).coerceIn(0.04f, 1f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Teal600, Emerald600)
                                    )
                                )
                        )
                    }
                }

                // Filter Pills Row: Overdue 18 | Next 5 Days 0 | Upcoming | Completed 37 | All
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    filterPills.forEach { pill ->
                        val isSelected = activeFilter == pill.key
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = if (isSelected) pill.activeBg else pill.softBg,
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) pill.activeBg else pill.borderCol,
                                    shape = RoundedCornerShape(99.dp)
                                )
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { activeFilter = pill.key }
                                .testTag("vaccine_filter_pill_${pill.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = pill.label,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = if (isSelected) Color.White else pill.fgCol,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isSelected) Color.White.copy(alpha = 0.22f) else Color.White
                                ) {
                                    Text(
                                        text = "${pill.count}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color.White else pill.fgCol,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact Search Input Bar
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
                            contentDescription = "Search Mothers",
                            tint = Stone500,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchTerm.isEmpty()) {
                                Text(
                                    text = "Search Mother Name, ANC ID, or Phone...",
                                    fontSize = 12.sp,
                                    color = Stone500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchTerm,
                                onValueChange = { searchTerm = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = Stone900,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                cursorBrush = SolidColor(Teal700),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vaccine_search_input")
                            )
                        }
                        if (searchTerm.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Stone600,
                                modifier = Modifier
                                    .size(17.dp)
                                    .clickable { searchTerm = "" }
                            )
                        }
                    }
                }
            }
        }

        // 2. Scrollable Mother Cards with 3-Step Visual Timeline (Td-1 ✓ -> Td-2 ⏳ -> Td-Booster)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredProfiles.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Emerald600,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "આ ફિલ્ટરમાં કોઈ સગર્ભા બહેન નથી",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Stone900
                            )
                            Text(
                                text = "અન્ય રસીકરણ ફિલ્ટર પસંદ કરો અથવા સર્ચ સાફ કરો.",
                                fontSize = 12.sp,
                                color = Stone500
                            )
                        }
                    }
                }
            } else {
                items(filteredProfiles, key = { it.record.id }) { profile ->
                    VaccineTimelineMotherCard(
                        profile = profile,
                        isPendingSync = profile.record.isPendingSync || profile.record.id in pendingRecordIds,
                        onSelectWoman = { onSelectWoman(profile.record) },
                        onMarkGiven = { doseCode ->
                            onQuickRecordVaccineDate(profile.record.id, doseCode)
                        },
                        onSendWhatsApp = {
                            val w = profile.record
                            val nextDoseLabel = if (!profile.td1.isDone) "Td-1" else "Td-2 / Booster"
                            val dueStr = if (!profile.td1.isDone) profile.td1.dueDate else profile.td2.dueDate
                            val msg = "નમસ્તે ${w.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપની સગર્ભાવસ્થાની ધનુર રસી ($nextDoseLabel) ડ્યુ તારીખ $dueStr છે. મમતા દિવસે સમયસર રસી મૂકાવી લેવા વિનંતી."
                            InbuiltReportGenerator.openWhatsAppReminder(context, w.mobile, msg)
                        },
                        onDialCall = {
                            InbuiltReportGenerator.dialPhoneNumber(context, profile.record.mobile)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VaccineTimelineMotherCard(
    profile: WomanVaccineProfile,
    isPendingSync: Boolean = profile.record.isPendingSync,
    onSelectWoman: () -> Unit,
    onMarkGiven: (String) -> Unit,
    onSendWhatsApp: () -> Unit,
    onDialCall: () -> Unit
) {
    val w = profile.record

    val (statusText, statusBg, statusBorder, statusFg) = when (profile.overallStatus) {
        "overdue" -> Quadruple("Overdue", Rose100, Rose200, Rose800)
        "due_5_days" -> Quadruple("Due 5d", Amber100, Amber600.copy(alpha = 0.4f), Amber800)
        "completed" -> Quadruple("Immunized", Emerald50, Emerald100, Emerald700)
        else -> Quadruple("Upcoming", Blue50, Blue100, Blue700)
    }

    // Determine whether Td-Booster was used or standard Td-1 -> Td-2
    val isBoosterRecorded = w.td2.contains("Booster", ignoreCase = true) || w.gravida > 1
    val nextActionDoseCode: String? = when {
        !profile.td1.isDone -> "td1"
        !profile.td2.isDone -> "td2"
        else -> null
    }
    val nextActionDoseLabel = when (nextActionDoseCode) {
        "td1" -> "Mark Td-1 Given"
        "td2" -> if (isBoosterRecorded) "Mark Td-2 / Booster Given" else "Mark Td-2 Given"
        else -> null
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (profile.overallStatus == "overdue") Rose200 else Stone200,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSelectWoman() }
            .testTag("vaccine_mother_card_${w.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Mother Name, HRP badge, Status Pill, and single-line metadata chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = w.name,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp,
                            color = Stone900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (w.isHighRisk) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Rose100
                            ) {
                                Text(
                                    text = "HRP",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.5.sp,
                                    color = Rose800,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isPendingSync) {
                            PendingSyncBadge()
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Stone100
                        ) {
                            Text(
                                text = w.id,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Stone700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Stone50,
                            modifier = Modifier.border(0.5.dp, Stone200, RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = "${w.gestationalWeeks}w",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Stone700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Teal50,
                            modifier = Modifier.border(0.5.dp, Teal200, RoundedCornerShape(6.dp))
                        ) {
                            Text(
                                text = "EDD: ${w.edd.ifBlank { "-" }}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Teal800,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = statusBg,
                    modifier = Modifier.border(1.dp, statusBorder, RoundedCornerShape(99.dp))
                ) {
                    Text(
                        text = statusText,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = statusFg,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // 3-Step Visual Timeline: [Td-1 ✓] -> [Td-2 ⏳] -> [Td-Booster]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(14.dp))
                    .testTag("vaccine_3step_timeline_${w.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Step 1: Td-1
                    TimelineDoseStepNode(
                        modifier = Modifier.weight(1f),
                        stepTitle = if (profile.td1.isDone) "Td-1 ✓" else "Td-1 Due",
                        dateLabel = if (profile.td1.isDone) {
                            profile.td1.doneDate.ifBlank { "Done" }
                        } else {
                            profile.td1.dueDate.ifBlank { "-" }
                        },
                        subNote = "ANC નોંધણી",
                        isCompleted = profile.td1.isDone,
                        isActivePending = !profile.td1.isDone,
                        isOverdue = !profile.td1.isDone && profile.overallStatus == "overdue"
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (profile.td1.isDone) Emerald600 else Stone300,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(12.dp)
                    )

                    // Step 2: Td-2 (28-day minimum gap after Td-1)
                    TimelineDoseStepNode(
                        modifier = Modifier.weight(1f),
                        stepTitle = when {
                            profile.td2.isDone -> "Td-2 ✓"
                            profile.td1.isDone -> "Td-2 Due"
                            else -> "Td-2"
                        },
                        dateLabel = if (profile.td2.isDone) {
                            profile.td2.doneDate.ifBlank { "Done" }
                        } else {
                            profile.td2.dueDate.ifBlank { "-" }
                        },
                        subNote = "+28 દિવસ",
                        isCompleted = profile.td2.isDone,
                        isActivePending = profile.td1.isDone && !profile.td2.isDone,
                        isOverdue = profile.td1.isDone && !profile.td2.isDone && profile.overallStatus == "overdue"
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (profile.td2.isDone) Emerald600 else Stone300,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(12.dp)
                    )

                    // Step 3: Td-Booster (If multi-gravida / <3 yrs since last full immunization)
                    val boosterDone = profile.isFullyVaccinated
                    TimelineDoseStepNode(
                        modifier = Modifier.weight(1f),
                        stepTitle = "Booster",
                        dateLabel = if (boosterDone) {
                            "Protected"
                        } else {
                            profile.td2.dueDate.ifBlank { "-" }
                        },
                        subNote = "<3 વર્ષે પુનઃ",
                        isCompleted = boosterDone,
                        isActivePending = false,
                        isOverdue = false
                    )
                }
            }

            // Bottom Action Bar: One-Tap "Mark Given" Button + Quick WhatsApp & Call Icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (nextActionDoseCode != null && nextActionDoseLabel != null) {
                    Button(
                        onClick = { onMarkGiven(nextActionDoseCode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal700,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 36.dp)
                            .testTag("mark_vaccine_given_btn_${w.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Vaccines,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$nextActionDoseLabel (આજે નોંધો)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Emerald50,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 36.dp)
                            .border(1.dp, Emerald100, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Emerald700,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "સંપૂર્ણ રસીકૃત (Done)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = Emerald700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Quick WhatsApp Reminder Icon Button
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Emerald50,
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Emerald100, RoundedCornerShape(9.dp))
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onSendWhatsApp() }
                        .testTag("vaccine_whatsapp_btn_${w.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "WhatsApp Reminder",
                            tint = Emerald700,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Quick Call Icon Button
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = Teal50,
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Teal200, RoundedCornerShape(9.dp))
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onDialCall() }
                        .testTag("vaccine_call_btn_${w.id}")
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
        }
    }
}

@Composable
private fun TimelineDoseStepNode(
    modifier: Modifier = Modifier,
    stepTitle: String,
    dateLabel: String,
    subNote: String,
    isCompleted: Boolean,
    isActivePending: Boolean,
    isOverdue: Boolean
) {
    val bgCol = when {
        isCompleted -> Emerald50
        isOverdue -> Rose50
        isActivePending -> Amber50
        else -> Color.White
    }
    val borderCol = when {
        isCompleted -> Emerald600.copy(alpha = 0.5f)
        isOverdue -> Rose600
        isActivePending -> Amber600
        else -> Stone200
    }
    val titleCol = when {
        isCompleted -> Emerald700
        isOverdue -> Rose700
        isActivePending -> Amber800
        else -> Stone600
    }

    Surface(
        shape = RoundedCornerShape(11.dp),
        color = bgCol,
        modifier = modifier.border(
            width = if (isActivePending || isOverdue) 1.5.dp else 1.dp,
            color = borderCol,
            shape = RoundedCornerShape(11.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stepTitle,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 10.5.sp,
                color = titleCol,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = dateLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = Stone800,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subNote,
                fontSize = 8.5.sp,
                color = Stone500,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
