package com.gp.ancshield.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.HrpRiskSeverity
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber600
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Blue50
import com.gp.ancshield.ui.theme.Blue600
import com.gp.ancshield.ui.theme.Blue700
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFontFamily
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
import kotlin.math.abs

data class FilterChipOption(
    val key: String,
    val labelGu: String,
    val fullTitleGu: String,
    val count: Int,
    val dotColor: Color
)

@Composable
fun HrpSeverityBadge(
    severity: HrpRiskSeverity
) {
    val (label, bg, fg) = when (severity) {
        HrpRiskSeverity.HIGH_RISK -> Triple("🚨 High Risk (હાઈ રિસ્ક)", Rose600, Color.White)
        HrpRiskSeverity.MODERATE_RISK -> Triple("⚠ Moderate Risk (મધ્યમ જોખમ)", Amber100, Amber800)
        HrpRiskSeverity.NORMAL -> Triple("✔ Normal (સામાન્ય)", Emerald50, Emerald700)
    }
    StatusBadgePill(label, bg, fg)
}

@Composable
fun StatusBadgePill(
    text: String,
    bgColor: Color,
    textColor: Color
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun TableHeaderCell(text: String, width: Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 10.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = Stone800
        )
    }
}

@Composable
fun HighRiskTableHeaderCell(text: String, width: Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Rose600)
            .border(1.dp, Rose800, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Black,
            fontSize = 11.5.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PatientRegisterInlineSearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    searchScope: String,
    onSearchScopeChange: (String) -> Unit,
    matchedCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    text = when (searchScope) {
                        "name" -> "પેશન્ટ રજીસ્ટરમાં નામ વડે શોધો (Filter by Patient Name)..."
                        "id" -> "પેશન્ટ રજીસ્ટરમાં ANC ID વડે શોધો (e.g. A131122635N)..."
                        else -> "પેશન્ટ રજીસ્ટરમાં નામ અથવા ANC ID વડે શોધો (Search Name or ANC ID)..."
                    },
                    color = Stone500,
                    fontSize = 12.5.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Patient Register",
                    tint = Teal700
                )
            },
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    if (searchQuery.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Teal50,
                            modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = "$matchedCount મેચ",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Teal800,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("patient_register_search_clear_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear Search",
                                tint = Rose600,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Teal50.copy(alpha = 0.25f),
                unfocusedContainerColor = Stone50,
                focusedBorderColor = Teal600,
                unfocusedBorderColor = Teal200
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("patient_register_search_bar")
        )

        // Quick Filter Scope & Active Search Status Strip inside Register Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ફિલ્ટર:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Stone600
                )
                listOf(
                    "all" to "બધા (Name + ID)",
                    "name" to "નામ (Name)",
                    "id" to "ANC ID"
                ).forEach { (key, title) ->
                    val active = searchScope == key
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) Teal700 else Stone100,
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (active) Teal700 else Stone300,
                                RoundedCornerShape(8.dp)
                            )
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSearchScopeChange(key) }
                    ) {
                        Text(
                            text = title,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else Stone700,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (searchQuery.isNotBlank()) {
                Text(
                    text = "સર્ચ રીસેટ ✕",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Rose600,
                    modifier = Modifier
                        .clickable {
                            onSearchChange("")
                            onSearchScopeChange("all")
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun DueRegisterSearchBarCard(
    dueSearchQuery: String,
    onSearchChange: (String) -> Unit,
    dueSearchScope: String,
    onSearchScopeChange: (String) -> Unit,
    currentCount: Int,
    totalCount: Int
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Teal100, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Teal700,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "ડ્યુ રજીસ્ટરમાં નામ અથવા ANC ID શોધો:",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = Stone800
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Teal50,
                    modifier = Modifier.border(1.dp, Teal100, RoundedCornerShape(99.dp))
                ) {
                    Text(
                        text = "$currentCount / $totalCount",
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = Teal800,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            OutlinedTextField(
                value = dueSearchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = "સગર્ભાનું નામ અથવા ANC ID લખો (દા.ત. મીનાબેન, A1311...)",
                        color = Stone500,
                        fontSize = 12.5.sp
                    )
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Teal700)
                },
                trailingIcon = {
                    if (dueSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("due_register_search_clear_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Rose600)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Teal50.copy(alpha = 0.25f),
                    unfocusedContainerColor = Stone50,
                    focusedBorderColor = Teal600,
                    unfocusedBorderColor = Stone200
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("due_register_search_input")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    "all" to "બધા (Name + ANC ID)",
                    "name" to "નામ (Name)",
                    "id" to "ANC ID"
                ).forEach { (key, label) ->
                    val isSel = dueSearchScope == key
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSel) Teal700 else Stone100,
                        modifier = Modifier
                            .border(1.dp, if (isSel) Teal700 else Stone300, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSearchScopeChange(key) }
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) Color.White else Stone700,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PregnantWomanTableRow(
    index: Int,
    woman: CalculatedWomanData,
    isCompact: Boolean,
    scrollState: ScrollState,
    onSelectWoman: () -> Unit,
    onQuickRecordAncDate: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val rowBg = when {
        woman.isCriticalHb -> Color(0xFFFFE4E6)
        woman.isHighRisk -> Rose50.copy(alpha = 0.85f)
        woman.hasMissedVisit -> Rose50.copy(alpha = 0.40f)
        woman.hasActiveVisitTime -> Amber50.copy(alpha = 0.45f)
        index % 2 == 0 -> Stone50.copy(alpha = 0.5f)
        else -> Color.White
    }

    Surface(
        color = rowBg,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (woman.isHighRisk || woman.isCriticalHb) 1.dp else 0.5.dp,
                color = if (woman.isHighRisk || woman.isCriticalHb) Rose200 else Stone200
            )
            .clickable { onSelectWoman() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. ID / ઓળખ (with red indicator badge when High-Risk)
            Box(
                modifier = Modifier
                    .width(115.dp)
                    .padding(horizontal = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (woman.isHighRisk || woman.isCriticalHb) Rose100 else Color.Transparent,
                    modifier = if (woman.isHighRisk || woman.isCriticalHb) {
                        Modifier.border(1.dp, Rose600, RoundedCornerShape(6.dp))
                    } else {
                        Modifier
                    }
                ) {
                    Text(
                        text = woman.id,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = if (woman.isHighRisk || woman.isCriticalHb) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (woman.isHighRisk || woman.isCriticalHb) Rose800 else Stone800,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            // 2. નામ (Name) + SC/PHC + HRP badge
            Column(
                modifier = Modifier
                    .width(190.dp)
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = woman.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = if (woman.isHighRisk || woman.isCriticalHb) Rose800 else Stone900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "SC: ${woman.sc} • PHC: ${woman.phc}",
                    fontSize = 10.5.sp,
                    color = Stone500
                )
                if (woman.isCriticalHb) {
                    StatusBadgePill("🚨 ગંભીર Hb (${woman.severeHb})", Rose600, Color.White)
                } else if (woman.isHighRisk) {
                    StatusBadgePill("⚠ હાઈ રિસ્ક ANC", Rose600, Color.White)
                }
                if (woman.isPendingSync) {
                    PendingSyncBadge()
                }
            }

            // 3. ઉંમર
            Box(
                modifier = Modifier
                    .width(55.dp)
                    .padding(horizontal = 10.dp)
            ) {
                Text(
                    text = "${woman.age}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = if (woman.age < 19 || woman.age >= 35) Rose700 else Stone800
                )
            }

            // 4. LMP / EDD
            Column(
                modifier = Modifier
                    .width(118.dp)
                    .padding(horizontal = 10.dp)
            ) {
                Text("LMP: ${woman.lmp}", fontSize = 11.sp, color = Stone700, maxLines = 1, softWrap = false)
                Text("EDD: ${woman.edd}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Teal700, maxLines = 1, softWrap = false)
            }

            // 5. ગર્ભ ઉંમર
            Column(
                modifier = Modifier
                    .width(96.dp)
                    .padding(horizontal = 10.dp)
            ) {
                Text(woman.gestationalAgeText, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Stone900)
                Text("T${woman.trimester} ત્રિમાસિક", fontSize = 10.5.sp, color = Teal700)
            }

            // 6. HIGH-RISK ANC COLUMN (Standardized Severity Badges: High Risk, Moderate Risk, Normal)
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            woman.isCriticalHb -> Color(0xFFFECDD3)
                            woman.riskSeverity == HrpRiskSeverity.HIGH_RISK -> Color(0xFFFFE4E6)
                            woman.riskSeverity == HrpRiskSeverity.MODERATE_RISK -> Amber50
                            else -> Color(0xFFFFF1F2).copy(alpha = 0.55f)
                        }
                    )
                    .border(
                        width = if (woman.isHighRisk || woman.isCriticalHb) 1.5.dp else 1.dp,
                        color = when {
                            woman.isCriticalHb || woman.riskSeverity == HrpRiskSeverity.HIGH_RISK -> Rose600
                            woman.riskSeverity == HrpRiskSeverity.MODERATE_RISK -> Amber600
                            else -> Rose200
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    when {
                        woman.isCriticalHb -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Rose700
                            ) {
                                Text(
                                    text = "🚨 HIGH RISK (CRITICAL)",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = woman.highRiskReasons.joinToString(", ").ifBlank { "Severe Hb < 7 (${woman.severeHb})" },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Rose800,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        woman.riskSeverity == HrpRiskSeverity.HIGH_RISK -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Rose600
                            ) {
                                Text(
                                    text = "⚠ HIGH RISK ANC",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = woman.highRiskReasons.joinToString(", ").ifBlank { "હાઈ-રિસ્ક સગર્ભા" },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Rose800,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        woman.riskSeverity == HrpRiskSeverity.MODERATE_RISK -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Amber600
                            ) {
                                Text(
                                    text = "⚠ MODERATE RISK",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = woman.highRiskReasons.joinToString(", ").ifBlank { "મધ્યમ જોખમ" },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber800,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Emerald50,
                                modifier = Modifier.border(0.8.dp, Emerald100, RoundedCornerShape(6.dp))
                            ) {
                                Text(
                                    text = "✔ સામાન્ય (Normal)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.5.sp,
                                    color = Emerald700,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 7..10. ANC 1..4 Slots
            AncSlotTableCell(1, woman.anc1Slot, woman.techoDate1) { onQuickRecordAncDate(woman.id, 1) }
            AncSlotTableCell(2, woman.anc2Slot, woman.techoDate2) { onQuickRecordAncDate(woman.id, 2) }
            AncSlotTableCell(3, woman.anc3Slot, woman.techoDate3) { onQuickRecordAncDate(woman.id, 3) }
            AncSlotTableCell(4, woman.anc4Slot, woman.techoDate4) { onQuickRecordAncDate(woman.id, 4) }

            if (!isCompact) {
                // 11. Td-1 / Td-2 with Specific Pending Dose Indicators
                val td1Pending = woman.td1.isBlank() ||
                    woman.td1.equals("Not Given", true) ||
                    woman.td1.equals("No", true) ||
                    woman.td1 == "-"
                val td2Pending = woman.td2.isBlank() ||
                    woman.td2.equals("Not Given", true) ||
                    woman.td2.equals("No", true) ||
                    woman.td2 == "-"

                Column(
                    modifier = Modifier
                        .width(120.dp)
                        .padding(horizontal = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (td1Pending) {
                        StatusBadgePill("⚠ TD-1 બાકી", Amber100, Amber800)
                    } else {
                        StatusBadgePill("✓ TD1: ${woman.td1}", Emerald50, Emerald700)
                    }
                    if (td2Pending) {
                        StatusBadgePill("⚠ TD-2 બાકી", Amber100, Amber800)
                    } else {
                        StatusBadgePill("✓ TD2: ${woman.td2}", Emerald50, Emerald700)
                    }
                }

                // 12. Hb / એનિમિયા (Red-highlighted for High-Risk Anemia)
                Column(
                    modifier = Modifier
                        .width(125.dp)
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (woman.isCriticalHb || (woman.moderateHb.isNotBlank() && woman.moderateHb != "-"))
                                Color(0xFFFFE4E6)
                            else
                                Color.Transparent
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    when {
                        woman.isCriticalHb -> StatusBadgePill("🚨 Severe: ${woman.severeHb}", Rose600, Color.White)
                        woman.moderateHb.isNotBlank() && woman.moderateHb != "-" ->
                            StatusBadgePill("⚠ Mod: ${woman.moderateHb}", Rose100, Rose800)
                        else -> StatusBadgePill("Normal ≥11", Emerald50, Emerald700)
                    }
                }

                // 13. લેબ ટેસ્ટ with Specific Pending Lab Test Indicators
                val pendingLabNames = buildList {
                    if (!woman.bgRhDone.equals("Yes", true)) add("BG/Rh")
                    if (!woman.hivDone.equals("Yes", true)) add("HIV")
                    if (!woman.hbsAgDone.equals("Yes", true)) add("HBsAg")
                    if (!woman.sickleDone.equals("Yes", true)) add("Sickle")
                }

                Column(
                    modifier = Modifier
                        .width(125.dp)
                        .padding(horizontal = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (pendingLabNames.isEmpty()) {
                        StatusBadgePill("✓ 4/4 લેબ પૂર્ણ", Emerald50, Emerald700)
                        Text(
                            text = "✓BG ✓HIV ✓HBs ✓Sic",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Emerald700
                        )
                    } else {
                        pendingLabNames.forEach { labName ->
                            StatusBadgePill("⚠ $labName બાકી", Rose100, Rose800)
                        }
                    }
                }

                // 13. નમોશ્રી
                Box(
                    modifier = Modifier
                        .width(85.dp)
                        .padding(horizontal = 10.dp)
                ) {
                    if (woman.namoshreeApproved.equals("Yes", true)) {
                        StatusBadgePill("મંજૂર", Emerald50, Emerald700)
                    } else {
                        StatusBadgePill("બાકી", Amber50, Amber800)
                    }
                }
            }

            // 14. Action
            Row(
                modifier = Modifier
                    .width(145.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Emerald600,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable {
                            val msg = "નમસ્તે ${woman.name} બહેન (ID: ${woman.id}), ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("પેટાકેન્દ્ર")} ખાતે આપની ANC તપાસ અને આયર્ન/કેલ્શિયમ ગોળીઓ માટે પધારશો."
                            InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, msg)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "WhatsApp",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Teal50,
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Teal200, RoundedCornerShape(8.dp))
                        .clickable { InbuiltReportGenerator.dialPhoneNumber(context, woman.mobile) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Call,
                            contentDescription = "Call",
                            tint = Teal700,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Stone100,
                    modifier = Modifier
                        .border(1.dp, Stone300, RoundedCornerShape(8.dp))
                        .clickable { onSelectWoman() }
                ) {
                    Text(
                        text = "વિગત",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Stone800,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AncSlotTableCell(
    ancNum: Int,
    slotInfo: VisitSlotInfo,
    recordedDate: String,
    onQuickMark: () -> Unit
) {
    val (bg, fg) = when (slotInfo.slot) {
        VisitSlotType.DONE -> Emerald50 to Emerald700
        VisitSlotType.MISSED -> Rose50 to Rose700
        VisitSlotType.VISIT_TIME -> Amber50 to Amber800
        VisitSlotType.UPCOMING_3DAYS -> Blue50 to Blue700
        VisitSlotType.FUTURE -> Stone100 to Stone600
    }

    Column(
        modifier = Modifier
            .width(125.dp)
            .padding(horizontal = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Surface(shape = RoundedCornerShape(6.dp), color = bg) {
            Text(
                text = slotInfo.label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
        if (slotInfo.slot == VisitSlotType.DONE) {
            Text(recordedDate, fontSize = 10.sp, color = Stone600, fontFamily = JetBrainsMonoFontFamily)
        } else if (slotInfo.slot == VisitSlotType.MISSED || slotInfo.slot == VisitSlotType.VISIT_TIME) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (slotInfo.slot == VisitSlotType.MISSED) Rose600 else Teal600,
                modifier = Modifier.clickable { onQuickMark() }
            ) {
                Text(
                    text = "તારીખ નોંધો",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        } else {
            Text(
                text = "${slotInfo.windowStart}..${slotInfo.windowEnd}",
                fontSize = 9.5.sp,
                color = Stone500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PregnantWomanCardItem(
    index: Int,
    woman: CalculatedWomanData,
    onSelectWoman: () -> Unit,
    onQuickRecordAncDate: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val accentColor = when {
        woman.isCriticalHb -> Rose600
        woman.hasMissedVisit -> Rose600
        woman.hasActiveVisitTime -> Amber600
        woman.isHighRisk -> Rose600
        else -> Teal600
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.2.dp,
                color = if (woman.isCriticalHb) Rose600 else if (woman.isHighRisk) Rose200 else Stone200,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onSelectWoman() }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Dynamic Top Accent Gradient Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accentColor, accentColor.copy(alpha = 0.4f))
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Rose50,
                            modifier = Modifier.border(1.dp, Rose200, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = woman.id,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = Rose800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = woman.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            color = Stone900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Teal50,
                        modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "${woman.gestationalAgeText} (T${woman.trimester})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = Teal800,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "LMP: ${woman.lmp} • EDD: ${woman.edd} • ઉંમર: ${woman.age} • મોબાઈલ: ${woman.mobile}",
                    fontSize = 12.sp,
                    color = Stone600,
                    fontWeight = FontWeight.Medium
                )

                // Compact Dynamic Gestational Progress & 4-ANC Status Strip
                CompactGestationalProgressStrip(
                    woman = woman,
                    onClickVigat = onSelectWoman
                )

                // Specific Pending Tests & TD Vaccination Indicators for this specific ANC mother
                val pendingTdList = buildList {
                    if (woman.td1.isBlank() || woman.td1.equals("Not Given", true) || woman.td1.equals("No", true) || woman.td1 == "-") {
                        add("TD-1")
                    }
                    if (woman.td2.isBlank() || woman.td2.equals("Not Given", true) || woman.td2.equals("No", true) || woman.td2 == "-") {
                        add("TD-2")
                    }
                }
                val pendingLabList = buildList {
                    if (!woman.bgRhDone.equals("Yes", true)) add("Blood Group/Rh")
                    if (!woman.hivDone.equals("Yes", true)) add("HIV")
                    if (!woman.hbsAgDone.equals("Yes", true)) add("HBsAg")
                    if (!woman.sickleDone.equals("Yes", true)) add("Sickle Cell")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pendingTdList.isEmpty() && pendingLabList.isEmpty()) {
                        StatusBadgePill("✓ તમામ લેબ ટેસ્ટ અને TD રસી પૂર્ણ", Emerald50, Emerald700)
                    } else {
                        pendingTdList.forEach { tdName ->
                            StatusBadgePill("💉 $tdName બાકી", Amber100, Amber800)
                        }
                        pendingLabList.forEach { labName ->
                            StatusBadgePill("🧪 $labName બાકી", Rose100, Rose800)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (woman.isCriticalHb) {
                            StatusBadgePill("🚨 ગંભીર Hb: ${woman.severeHb.ifEmpty { "<7.0" }}", Rose100, Rose800)
                        } else {
                            HrpSeverityBadge(woman.riskSeverity)
                        }
                        if (woman.isPendingSync) {
                            PendingSyncBadge()
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = Emerald600,
                            modifier = Modifier.clickable {
                                val msg = "નમસ્તે ${woman.name} બહેન, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("પેટાકેન્દ્ર")} ખાતે આપની ANC તપાસ માટે પધારશો."
                                InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, msg)
                            }
                        ) {
                            Text(
                                text = "WhatsApp",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = Teal50,
                            modifier = Modifier
                                .border(1.dp, Teal200, RoundedCornerShape(9.dp))
                                .clickable { onSelectWoman() }
                        ) {
                            Text(
                                text = "વિગત",
                                color = Teal800,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DueSummaryGridCard(
    modifier: Modifier = Modifier,
    titleGu: String,
    count: Int,
    subtitleGu: String,
    selected: Boolean,
    accentColor: Color,
    badgeBg: Color,
    badgeFg: Color,
    borderColor: Color,
    icon: ImageVector,
    onSelect: () -> Unit,
    onPdf: () -> Unit,
    onCsv: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) badgeBg.copy(alpha = 0.28f) else Color.White,
        shadowElevation = if (selected) 2.dp else 0.5.dp,
        modifier = modifier
            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable { onSelect() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = titleGu,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        color = Stone900
                    )
                }

                Text(
                    text = "$count",
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg,
                        modifier = Modifier.clickable { onPdf() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = badgeFg, modifier = Modifier.size(11.dp))
                            Text("PDF", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = badgeFg)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBg.copy(alpha = 0.7f),
                        modifier = Modifier.clickable { onCsv() }
                    ) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = "CSV",
                            tint = badgeFg,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = subtitleGu,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = accentColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DueBeneficiaryCard(
    woman: CalculatedWomanData,
    selectedCategory: String,
    onSelectWoman: () -> Unit,
    onQuickUpdateTechoDate: (String, Int) -> Unit
) {
    val context = LocalContext.current

    val allAncSlots = listOf(
        1 to woman.anc1Slot,
        2 to woman.anc2Slot,
        3 to woman.anc3Slot,
        4 to woman.anc4Slot
    )

    val relevantSlots = remember(woman, selectedCategory) {
        when (selectedCategory) {
            "missed" -> allAncSlots.filter { it.second.slot == VisitSlotType.MISSED }
            "visit_time" -> allAncSlots.filter { it.second.slot == VisitSlotType.VISIT_TIME }
            "upcoming_3days" -> allAncSlots.filter { it.second.slot == VisitSlotType.UPCOMING_3DAYS }
            else -> allAncSlots.filter {
                it.second.slot == VisitSlotType.MISSED ||
                    it.second.slot == VisitSlotType.VISIT_TIME ||
                    it.second.slot == VisitSlotType.UPCOMING_3DAYS
            }
        }
    }

    val cardAccentColor = when {
        woman.isCriticalHb || selectedCategory == "missed" -> Rose600
        selectedCategory == "visit_time" -> Amber600
        selectedCategory == "upcoming_3days" -> Blue600
        else -> Teal600
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.2.dp,
                color = when (selectedCategory) {
                    "missed" -> Rose200
                    "visit_time" -> Amber100
                    else -> Stone200
                },
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Dynamic Top Accent Gradient Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(cardAccentColor, cardAccentColor.copy(alpha = 0.4f))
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
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Rose50,
                            modifier = Modifier.border(1.dp, Rose200, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = woman.id,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Rose800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = woman.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp,
                            color = Stone900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Teal50,
                        modifier = Modifier.border(1.dp, Teal100, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "${woman.gestationalAgeText} (T${woman.trimester})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = Teal800,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = "LMP: ${woman.lmp} • EDD: ${woman.edd} • ઉંમર: ${woman.age}",
                    fontSize = 12.sp,
                    color = Stone600,
                    fontWeight = FontWeight.Medium
                )

                // Compact Dynamic Gestational Progress & 4-ANC Status Strip
                CompactGestationalProgressStrip(
                    woman = woman,
                    onClickVigat = onSelectWoman
                )

                if (relevantSlots.isNotEmpty()) {
                    relevantSlots.forEach { (ancNum, slotInfo) ->
                        val isMissed = slotInfo.slot == VisitSlotType.MISSED
                        val subBoxBg = if (isMissed) Rose50.copy(alpha = 0.65f) else Amber50.copy(alpha = 0.72f)
                        val subBoxBorder = if (isMissed) Rose200 else Amber100
                        val btnColor = if (isMissed) Rose600 else Teal700

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = subBoxBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, subBoxBorder, RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (isMissed) {
                                                "ANC $ancNum મુદત વીતી ગઈ\n(Missed)"
                                            } else {
                                                "ANC $ancNum ${slotInfo.status}"
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            lineHeight = 16.sp,
                                            color = Stone900,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isMissed) Rose100 else Amber100
                                        ) {
                                            Text(
                                                text = if (isMissed) {
                                                    "${abs(slotInfo.daysDiff)} દિવસ વિતી\nગયા"
                                                } else {
                                                    slotInfo.label
                                                },
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.5.sp,
                                                lineHeight = 13.sp,
                                                color = if (isMissed) Rose800 else Amber800,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (isMissed) {
                                            "વિન્ડો અંતિમ તારીખ: ${slotInfo.windowEnd} હતી"
                                        } else {
                                            "TeCHO વિન્ડો: ${slotInfo.windowStart} થી ${slotInfo.windowEnd}"
                                        },
                                        fontSize = 11.5.sp,
                                        color = if (isMissed) Rose800 else Amber800,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = btnColor,
                                    modifier = Modifier
                                        .clickable { onQuickUpdateTechoDate(woman.id, ancNum) }
                                        .testTag("record_anc_btn_${woman.id}_$ancNum")
                                ) {
                                    Text(
                                        text = "તારીખ\nનોંધો",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp,
                                        lineHeight = 14.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Specific Pending Test & TD Vaccination Indicator Box for this specific ANC mother
                val specificPendingTd = buildList {
                    if (woman.td1.isBlank() || woman.td1.equals("Not Given", true) || woman.td1.equals("No", true) || woman.td1 == "-") {
                        add("TD-1")
                    }
                    if (woman.td2.isBlank() || woman.td2.equals("Not Given", true) || woman.td2.equals("No", true) || woman.td2 == "-") {
                        add("TD-2 / Booster")
                    }
                }
                val specificPendingLabs = buildList {
                    if (!woman.bgRhDone.equals("Yes", true)) add("Blood Group & Rh")
                    if (!woman.hivDone.equals("Yes", true)) add("HIV")
                    if (!woman.hbsAgDone.equals("Yes", true)) add("HBsAg")
                    if (!woman.sickleDone.equals("Yes", true)) add("Sickle Cell")
                }
                val namoPending = !woman.namoshreeApproved.equals("Yes", true)

                if (specificPendingTd.isNotEmpty() || specificPendingLabs.isNotEmpty() || namoPending) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                            .clickable { onSelectWoman() }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "⚠ આ સગર્ભા બહેનના બાકી ટેસ્ટ / રસીકરણ (Pending Tests for ${woman.id}):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Stone800
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                specificPendingTd.forEach { tdName ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFF3E8FF),
                                        modifier = Modifier.border(1.dp, Purple600.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    ) {
                                        Text(
                                            text = "💉 $tdName બાકી",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Purple600,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                specificPendingLabs.forEach { labName ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Rose50,
                                        modifier = Modifier.border(1.dp, Rose600.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    ) {
                                        Text(
                                            text = "🧪 $labName બાકી",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Rose700,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (namoPending) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Amber50,
                                        modifier = Modifier.border(1.dp, Amber600.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                    ) {
                                        Text(
                                            text = "📋 નમોશ્રી બાકી",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Amber800,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Stone100)

                // Bottom Action Bar: 📞 9978638740   [💬 WhatsApp યાદી]   [વિગત]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.clickable {
                            InbuiltReportGenerator.dialPhoneNumber(context, woman.mobile)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call",
                            tint = Stone700,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = woman.mobile,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Stone800
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Emerald600,
                            modifier = Modifier.clickable {
                                val msg = "નમસ્તે ${woman.name} બહેન (ID: ${woman.id}), આપની સગર્ભાવસ્થા ${woman.gestationalAgeText} (EDD: ${woman.edd}) છે. ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("પેટાકેન્દ્ર")} ખાતે આપની બાકી ANC તપાસ અને આયર્ન/કેલ્શિયમ ગોળીઓ માટે તુરંત સંપર્ક કરશો. - ${com.gp.ancshield.domain.AamProfileContext.displaySignature()}"
                                InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, msg)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "WhatsApp યાદી",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Teal50,
                            modifier = Modifier
                                .border(1.dp, Teal100, RoundedCornerShape(10.dp))
                                .clickable { onSelectWoman() }
                        ) {
                            Text(
                                text = "વિગત",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Teal800,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
