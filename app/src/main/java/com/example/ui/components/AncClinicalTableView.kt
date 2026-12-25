package com.gp.ancshield.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.RecordAuditInfo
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
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone300
import com.gp.ancshield.ui.theme.Stone400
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

/**
 * Shared fixed column widths so the Clinical Table header and every row stay 100% locked
 * and aligned while scrolling horizontally.
 */
private object ClinicalTableCols {
    val Index = 36.dp
    val Mother = 176.dp
    val GaEdd = 104.dp
    val RiskHb = 106.dp
    val AncVisits = 98.dp
    val TdLab = 106.dp
    val ActionsBase = 152.dp
    val VerifyExtra = 48.dp
}

/**
 * Sleek segmented control bar letting CHO/ANM switch instantaneously between:
 * - Smart Cards (rich uniform card layout)
 * - Clinical Table (dense spreadsheet-like medical register)
 */
@Composable
fun AncViewModeToggleBar(
    recordCount: Int,
    isTableView: Boolean,
    onToggleViewMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalAmoledDarkMode.current
    val trackBg = if (isDark) Color(0xFF111827) else Stone100
    val trackBorder = if (isDark) Color(0xFF1E293B) else Stone200
    val countTextColor = if (isDark) Color(0xFFCBD5E1) else Stone700

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Result Count + subtle mode indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = if (isDark) Color(0xFF0F3D3D) else Teal50,
                modifier = Modifier.border(
                    width = 0.75.dp,
                    color = if (isDark) Teal700 else Teal200,
                    shape = RoundedCornerShape(99.dp)
                )
            ) {
                Text(
                    text = "$recordCount ANC",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color(0xFF5EEAD4) else Teal800,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            if (isTableView) {
                Icon(
                    imageVector = Icons.Default.Swipe,
                    contentDescription = null,
                    tint = countTextColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Swipe ↔",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = countTextColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = "Tap card for full file",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = countTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Segmented Toggle: [Smart Cards | Clinical Table]
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = trackBg,
            modifier = Modifier
                .border(1.dp, trackBorder, RoundedCornerShape(12.dp))
                .padding(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ViewModeSegmentButton(
                    label = "Smart Cards",
                    icon = Icons.Default.GridView,
                    selected = !isTableView,
                    isDark = isDark,
                    testTag = "view_mode_smart_cards_btn",
                    onClick = { onToggleViewMode(false) }
                )
                ViewModeSegmentButton(
                    label = "Clinical Table",
                    icon = Icons.Default.TableRows,
                    selected = isTableView,
                    isDark = isDark,
                    testTag = "view_mode_clinical_table_btn",
                    onClick = { onToggleViewMode(true) }
                )
            }
        }
    }
}

@Composable
private fun ViewModeSegmentButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = when {
            selected && isDark -> Teal700
            selected -> Teal800
            else -> Color.Transparent
        },
        animationSpec = tween(180),
        label = "viewModeBg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected -> Color.White
            isDark -> Color(0xFF94A3B8)
            else -> Stone600
        },
        animationSpec = tween(180),
        label = "viewModeFg"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = fg,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Crisp medical-teal header row for Clinical Table mode.
 * Shares [horizontalScrollState] with every [AncClinicalTableRow].
 */
@Composable
fun AncClinicalTableHeader(
    horizontalScrollState: ScrollState,
    isAdminRole: Boolean,
    modifier: Modifier = Modifier
) {
    val actionsWidth = if (isAdminRole) {
        ClinicalTableCols.ActionsBase + ClinicalTableCols.VerifyExtra
    } else {
        ClinicalTableCols.ActionsBase
    }

    Surface(
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
        color = Teal900,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("clinical_table_header")
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(horizontalScrollState)
                .height(38.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TableHeaderCell("#", ClinicalTableCols.Index, TextAlign.Center)
            TableHeaderDivider()
            TableHeaderCell("MOTHER • ANC ID • VILLAGE", ClinicalTableCols.Mother, TextAlign.Start)
            TableHeaderDivider()
            TableHeaderCell("GA / EDD", ClinicalTableCols.GaEdd, TextAlign.Start)
            TableHeaderDivider()
            TableHeaderCell("RISK • Hb", ClinicalTableCols.RiskHb, TextAlign.Center)
            TableHeaderDivider()
            TableHeaderCell("ANC 1–4", ClinicalTableCols.AncVisits, TextAlign.Center)
            TableHeaderDivider()
            TableHeaderCell("Td • LAB", ClinicalTableCols.TdLab, TextAlign.Center)
            TableHeaderDivider()
            TableHeaderCell(
                if (isAdminRole) "ACTIONS • VERIFY" else "ACTIONS",
                actionsWidth,
                TextAlign.Center
            )
        }
    }
}

@Composable
private fun TableHeaderCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    textAlign: TextAlign
) {
    Text(
        text = text,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.4.sp,
        color = Color.White.copy(alpha = 0.94f),
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp)
    )
}

@Composable
private fun TableHeaderDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(18.dp)
            .background(Color.White.copy(alpha = 0.16f))
    )
}

/**
 * Single uniform, scannable row in Clinical Table view mode.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AncClinicalTableRow(
    index: Int,
    isLastRow: Boolean,
    woman: CalculatedWomanData,
    horizontalScrollState: ScrollState,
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
    onQuickRecordAncDate: (String, Int) -> Unit,
    formatShortRiskReason: (CalculatedWomanData) -> String
) {
    val context = LocalContext.current
    val isDark = LocalAmoledDarkMode.current
    val isHighRisk = woman.isHighRisk || woman.isCriticalHb
    val shortRisk = remember(woman) { formatShortRiskReason(woman) }

    val rowBg = when {
        needsAdminReview -> if (isDark) Color(0xFF2D2209) else Amber50.copy(alpha = 0.85f)
        isHighRisk -> if (isDark) Color(0xFF2B1115) else Rose50.copy(alpha = 0.55f)
        index % 2 == 1 -> if (isDark) Color(0xFF0F172A) else Stone50
        else -> if (isDark) Color(0xFF0B111E) else Color.White
    }
    val primaryText = if (isDark) Color(0xFFF1F5F9) else Stone900
    val secondaryText = if (isDark) Color(0xFF94A3B8) else Stone600
    val borderColor = if (isDark) Color(0xFF1E293B) else Stone200

    val stripeColor = when {
        isHighRisk -> Rose600
        needsAdminReview -> Amber600
        woman.isModerateRisk -> Amber600
        else -> Emerald600
    }

    val ringColor = when {
        woman.isOverdueEdd || woman.gestationalWeeks > 40 -> Rose600
        woman.trimester == 1 -> Teal700
        woman.trimester == 2 -> Blue700
        else -> Emerald700
    }

    val tdDoneCount = remember(woman.td1, woman.td2) {
        var c = 0
        if (woman.td1.isNotBlank() && !woman.td1.equals("Not Given", true)) c++
        if (woman.td2.isNotBlank() && !woman.td2.equals("Not Given", true)) c++
        c
    }
    val labDoneCount = remember(woman.bgRhDone, woman.hivDone, woman.hbsAgDone, woman.sickleDone) {
        var c = 0
        if (woman.bgRhDone.equals("Yes", true)) c++
        if (woman.hivDone.equals("Yes", true)) c++
        if (woman.hbsAgDone.equals("Yes", true)) c++
        if (woman.sickleDone.equals("Yes", true)) c++
        c
    }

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

    val rowShape = if (isLastRow) {
        RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
    } else {
        RoundedCornerShape(0.dp)
    }

    val actionsWidth = if (isAdminRole) {
        ClinicalTableCols.ActionsBase + ClinicalTableCols.VerifyExtra
    } else {
        ClinicalTableCols.ActionsBase
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(rowShape)
            .background(rowBg)
            .border(
                width = if (isLastRow) 1.dp else 0.dp,
                color = if (isLastRow) borderColor else Color.Transparent,
                shape = rowShape
            )
            .combinedClickable(
                onClick = {
                    if (isSelectMode) onToggleSelect() else onSelectWoman()
                },
                onLongClick = { onLongPressSelect() }
            )
            .testTag("table_row_${woman.id}")
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(horizontalScrollState)
                .height(60.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Serial # (or Checkbox in Select Mode) + subtle risk indicator bar
            Row(
                modifier = Modifier
                    .width(ClinicalTableCols.Index)
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (isSelected) Teal700 else stripeColor)
                )
                if (isSelectMode) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onToggleSelect() }
                            .testTag("table_checkbox_${woman.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = if (isSelected) "Selected" else "Select Mother",
                            tint = if (isSelected) Teal700 else secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else {
                    Text(
                        text = "${index + 1}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = secondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            TableCellDivider(borderColor)

            // 2. Mother Name, ANC ID, Village (+ subtle ANM Review / Pending Sync badge)
            Column(
                modifier = Modifier
                    .width(ClinicalTableCols.Mother)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = woman.name,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (needsAdminReview) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Amber600)
                        )
                    }
                    if (isPendingSync) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Blue600)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = woman.id,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF5EEAD4) else Teal800,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "• ${woman.sc.ifBlank { "-" }}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            TableCellDivider(borderColor)

            // 3. Gestational Age + Full EDD Date
            Column(
                modifier = Modifier
                    .width(ClinicalTableCols.GaEdd)
                    .padding(horizontal = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ringColor.copy(alpha = if (isDark) 0.25f else 0.12f)
                ) {
                    Text(
                        text = "${woman.gestationalWeeks}w • T${woman.trimester}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color.White else ringColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = woman.edd.ifBlank { "-" },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = secondaryText,
                    maxLines = 1,
                    softWrap = false
                )
            }

            TableCellDivider(borderColor)

            // 4. Risk Status Pill + Hb value
            Column(
                modifier = Modifier
                    .width(ClinicalTableCols.RiskHb)
                    .padding(horizontal = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                when {
                    isHighRisk -> {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Rose50,
                            modifier = Modifier.border(0.75.dp, Rose200, RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "HRP • $shortRisk",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Rose700,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    }
                    woman.isModerateRisk -> {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Amber100
                        ) {
                            Text(
                                text = "Mod • $shortRisk",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Amber800,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    }
                    else -> {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald50,
                            modifier = Modifier.border(0.75.dp, Emerald100, RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "✓ Normal",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Emerald700,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "Hb: ${woman.hbLevel?.let { "%.1f".format(it) } ?: "-"}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = secondaryText,
                    maxLines = 1,
                    softWrap = false
                )
            }

            TableCellDivider(borderColor)

            // 5. ANC 1–4 Mini Status Dots
            Box(
                modifier = Modifier.width(ClinicalTableCols.AncVisits),
                contentAlignment = Alignment.Center
            ) {
                AncVisitMiniDotsRow(woman = woman, compact = true)
            }

            TableCellDivider(borderColor)

            // 6. Td & Lab Completion Summary Pills
            Column(
                modifier = Modifier
                    .width(ClinicalTableCols.TdLab)
                    .padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = if (tdDoneCount == 2) Emerald50 else Amber50,
                    modifier = Modifier.border(
                        0.75.dp,
                        if (tdDoneCount == 2) Emerald100 else Amber100,
                        RoundedCornerShape(5.dp)
                    )
                ) {
                    Text(
                        text = if (tdDoneCount == 2) "Td: 2/2 ✓" else "Td: $tdDoneCount/2",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (tdDoneCount == 2) Emerald700 else Amber800,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = if (labDoneCount == 4) Emerald50 else Blue50,
                    modifier = Modifier.border(
                        0.75.dp,
                        if (labDoneCount == 4) Emerald100 else Blue100,
                        RoundedCornerShape(5.dp)
                    )
                ) {
                    Text(
                        text = if (labDoneCount == 4) "Lab: 4/4 ✓" else "Lab: $labDoneCount/4",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (labDoneCount == 4) Emerald700 else Blue700,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            TableCellDivider(borderColor)

            // 7. Quick Actions (48.dp accessible targets with sleek circular inner visuals)
            Row(
                modifier = Modifier
                    .width(actionsWidth)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { InbuiltReportGenerator.dialPhoneNumber(context, woman.mobile) },
                    modifier = Modifier.testTag("table_call_btn_${woman.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Teal50)
                            .border(1.dp, Teal200, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call Mother",
                            tint = Teal700,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        val reminderMsg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("સબસેન્ટર")} ખાતે આપની ANC તપાસ/રસીકરણ માટે સમયસર હાજર રહેવા વિનંતી. (ANC ID: ${woman.id}, EDD: ${woman.edd.ifBlank { "-" }})"
                        InbuiltReportGenerator.openWhatsAppReminder(context, woman.mobile, reminderMsg)
                    },
                    modifier = Modifier.testTag("table_whatsapp_btn_${woman.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Emerald50)
                            .border(1.dp, Emerald100, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "WhatsApp Reminder",
                            tint = Emerald700,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        if (nextActionableAncNum != null) {
                            onQuickRecordAncDate(woman.id, nextActionableAncNum)
                        } else {
                            onSelectWoman()
                        }
                    },
                    modifier = Modifier.testTag("table_visit_btn_${woman.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (nextActionableAncNum != null) Teal700 else Stone100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditCalendar,
                            contentDescription = "Log ANC Visit",
                            tint = if (nextActionableAncNum != null) Color.White else Stone600,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (isAdminRole) {
                    if (needsAdminReview) {
                        IconButton(
                            onClick = onMarkVerified,
                            modifier = Modifier.testTag("table_verify_btn_${woman.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Emerald700),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Mark Verified",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.width(ClinicalTableCols.VerifyExtra),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = Emerald600.copy(alpha = 0.65f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!isLastRow) {
            HorizontalDivider(color = borderColor, thickness = 0.75.dp)
        }
    }
}

@Composable
private fun TableCellDivider(color: Color) {
    Box(
        modifier = Modifier
            .width(0.75.dp)
            .height(34.dp)
            .background(color.copy(alpha = 0.7f))
    )
}

/**
 * Shared compact ANC 1–4 progress pill strip used in both Smart Cards and Clinical Table rows.
 */
@Composable
fun AncVisitMiniDotsRow(
    woman: CalculatedWomanData,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val slots = remember(woman.anc1Slot, woman.anc2Slot, woman.anc3Slot, woman.anc4Slot) {
        listOf(
            1 to woman.anc1Slot.slot,
            2 to woman.anc2Slot.slot,
            3 to woman.anc3Slot.slot,
            4 to woman.anc4Slot.slot
        )
    }
    val doneCount = slots.count { it.second == VisitSlotType.DONE }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp)
    ) {
        slots.forEach { (num, status) ->
            val bg = when (status) {
                VisitSlotType.DONE -> Emerald600
                VisitSlotType.MISSED -> Rose600
                VisitSlotType.VISIT_TIME, VisitSlotType.UPCOMING_3DAYS -> Amber600
                else -> Stone200
            }
            val fg = when (status) {
                VisitSlotType.DONE, VisitSlotType.MISSED, VisitSlotType.VISIT_TIME, VisitSlotType.UPCOMING_3DAYS -> Color.White
                else -> Stone600
            }
            Box(
                modifier = Modifier
                    .size(if (compact) 18.dp else 20.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$num",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = if (compact) 9.sp else 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = fg,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        if (!compact) {
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "$doneCount/4",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Stone600,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
