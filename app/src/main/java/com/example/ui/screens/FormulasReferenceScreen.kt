package com.gp.ancshield.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.domain.AdvancedObstetricResult
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.TechoFormulas
import com.gp.ancshield.domain.VaccineAndCalculators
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
import com.gp.ancshield.ui.theme.Indigo600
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
import com.gp.ancshield.ui.theme.Teal900
import com.gp.ancshield.ui.theme.Violet100
import com.gp.ancshield.ui.theme.Violet50
import com.gp.ancshield.ui.theme.Violet600
import com.gp.ancshield.ui.theme.Violet700

private data class MchCalculatorGridTile(
    val index: Int,
    val titleEn: String,
    val titleGu: String,
    val icon: ImageVector,
    val accentColor: Color,
    val softBg: Color,
    val borderCol: Color
)

private data class MilestoneTimelineNode(
    val stepTitle: String,
    val subtitleGu: String,
    val dateWindowText: String,
    val badgeText: String,
    val accentColor: Color,
    val softBg: Color,
    val isActiveNow: Boolean,
    val isCompletedOrPast: Boolean,
    val icon: ImageVector
)

@Composable
fun FormulasReferenceScreen(
    onShowToast: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var activeSubTab by rememberSaveable { mutableIntStateOf(0) }
    // 0: Pregnancy & ANC, 1: Ganzoni Iron, 2: Maternal BMI, 3: Child Immunization (NIS), 4: Child Growth (SAM/MAM), 5: Formula Protocol

    // Tab 1 State: Pregnancy & ANC
    var lmpInput by rememberSaveable { mutableStateOf("15/04/2026") }
    var cycleLength by rememberSaveable { mutableIntStateOf(28) }
    var showUsgReverse by rememberSaveable { mutableStateOf(false) }
    var usgDateInput by rememberSaveable { mutableStateOf(TechoFormulas.todayFormattedTecho()) }
    var usgWeeksInput by rememberSaveable { mutableStateOf("16") }
    var usgDaysInput by rememberSaveable { mutableStateOf("3") }

    val obstetricResult = remember(lmpInput, cycleLength) {
        VaccineAndCalculators.calculateAdvancedObstetric(lmpInput, cycleLength)
    }

    // Tab 2 State: Ganzoni Iron
    var ironWeightStr by rememberSaveable { mutableStateOf("48") }
    var ironActualHbStr by rememberSaveable { mutableStateOf("6.8") }
    var ironTargetHbStr by rememberSaveable { mutableStateOf("11.0") }
    val ironCalc = remember(ironWeightStr, ironActualHbStr, ironTargetHbStr) {
        VaccineAndCalculators.calculateGanzoniIronDeficit(
            weightKg = ironWeightStr.toDoubleOrNull() ?: 48.0,
            actualHb = ironActualHbStr.toDoubleOrNull() ?: 6.8,
            targetHb = ironTargetHbStr.toDoubleOrNull() ?: 11.0
        )
    }

    // Tab 3 State: Maternal BMI
    var bmiWeightStr by rememberSaveable { mutableStateOf("46") }
    var bmiHeightStr by rememberSaveable { mutableStateOf("152") }
    var bmiWeeksStr by rememberSaveable { mutableStateOf("22") }
    val bmiCalc = remember(bmiWeightStr, bmiHeightStr, bmiWeeksStr) {
        VaccineAndCalculators.calculateMaternalBmi(
            weightKg = bmiWeightStr.toDoubleOrNull() ?: 46.0,
            heightCm = bmiHeightStr.toDoubleOrNull() ?: 152.0,
            gestationalWeeks = bmiWeeksStr.toIntOrNull() ?: 22
        )
    }

    // Tab 4 State: Child Immunization (NIS)
    var childDobStr by rememberSaveable { mutableStateOf("15/09/2026") }
    val childMilestones = remember(childDobStr) {
        VaccineAndCalculators.calculateChildImmunization(childDobStr)
    }

    // Tab 5 State: Child Growth (SAM/MAM)
    var childAgeMonthsStr by rememberSaveable { mutableStateOf("14") }
    var childGender by rememberSaveable { mutableStateOf("Boy") }
    var childWeightStr by rememberSaveable { mutableStateOf("7.4") }
    var childHeightStr by rememberSaveable { mutableStateOf("72") }
    var childEdema by rememberSaveable { mutableStateOf(false) }
    val childGrowthCalc = remember(childAgeMonthsStr, childGender, childWeightStr, childHeightStr, childEdema) {
        VaccineAndCalculators.calculateChildGrowth(
            ageMonths = childAgeMonthsStr.toIntOrNull() ?: 14,
            gender = childGender,
            weightKg = childWeightStr.toDoubleOrNull() ?: 7.4,
            heightCm = childHeightStr.toDoubleOrNull() ?: 72.0,
            hasBilateralEdema = childEdema
        )
    }

    val calculatorGridTiles = remember {
        listOf(
            MchCalculatorGridTile(
                index = 0,
                titleEn = "ANC & EDD",
                titleGu = "સગર્ભાવસ્થા & ANC",
                icon = Icons.Default.ChildCare,
                accentColor = Teal700,
                softBg = Teal50,
                borderCol = Teal200
            ),
            MchCalculatorGridTile(
                index = 1,
                titleEn = "Ganzoni Iron",
                titleGu = "IV આયર્ન ડોઝ",
                icon = Icons.Default.WaterDrop,
                accentColor = Rose700,
                softBg = Rose50,
                borderCol = Rose200
            ),
            MchCalculatorGridTile(
                index = 2,
                titleEn = "Maternal BMI",
                titleGu = "માતા BMI & વજન",
                icon = Icons.Default.MonitorWeight,
                accentColor = Amber700,
                softBg = Amber50,
                borderCol = Amber100
            ),
            MchCalculatorGridTile(
                index = 3,
                titleEn = "Child NIS",
                titleGu = "બાળ રસીકરણ",
                icon = Icons.Default.Vaccines,
                accentColor = Indigo600,
                softBg = Blue50,
                borderCol = Blue100
            ),
            MchCalculatorGridTile(
                index = 4,
                titleEn = "SAM / MAM",
                titleGu = "બાળ વૃદ્ધિ Z-Score",
                icon = Icons.Default.MonitorHeart,
                accentColor = Purple600,
                softBg = Violet50,
                borderCol = Violet100
            ),
            MchCalculatorGridTile(
                index = 5,
                titleEn = "TeCHO Rules",
                titleGu = "ફોર્મ્યુલા પ્રોટોકોલ",
                icon = Icons.Default.MenuBook,
                accentColor = Stone800,
                softBg = Stone100,
                borderCol = Stone200
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone50),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Compact Header + 2x3 Icon Grid Selector at the top
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(22.dp))
                    .testTag("mch_calculator_2x3_grid_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Interactive MCH Clinical Calculators",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.5.sp,
                                color = Stone900
                            )
                            Text(
                                text = "સગર્ભા માતા અને બાળ આરોગ્ય કેલ્ક્યુલેટર • Select a tool below",
                                fontSize = 11.5.sp,
                                color = Stone500
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Teal700,
                            modifier = Modifier
                                .clickable {
                                    val saved = InbuiltReportGenerator.saveClinicalSuitePdfDirectlyToDevice(
                                        context = context,
                                        lmpDate = lmpInput,
                                        obstetricResult = obstetricResult,
                                        ironCalc = ironCalc,
                                        bmiCalc = bmiCalc,
                                        childDob = childDobStr,
                                        childGrowthCalc = childGrowthCalc
                                    )
                                    onShowToast("કલરફુલ MCH ક્લિનિકલ PDF ડિવાઇસમાં સીધી સેવ થઈ: ${saved.savedLocationDisplay}")
                                    Toast.makeText(
                                        context,
                                        "કલરફુલ PDF સીધી સેવ થઈ: ${saved.savedLocationDisplay}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    InbuiltReportGenerator.openPdfInViewer(context, saved)
                                }
                                .testTag("save_mch_suite_pdf_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Text("PDF સેવ", fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp, color = Color.White)
                            }
                        }
                    }

                    // Clean 2x3 Icon Grid Selector (2 Rows of 3 Icon Tiles)
                    val rowsOf3 = remember(calculatorGridTiles) { calculatorGridTiles.chunked(3) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowsOf3.forEach { rowTiles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowTiles.forEach { tile ->
                                    val isSelected = activeSubTab == tile.index
                                    MchIconGridTileCard(
                                        modifier = Modifier.weight(1f),
                                        tile = tile,
                                        isSelected = isSelected,
                                        onClick = { activeSubTab = tile.index }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Active Calculator Content
        item {
            when (activeSubTab) {
                0 -> PregnancyAncCalculatorSection(
                    lmpInput = lmpInput,
                    onLmpChange = { lmpInput = it },
                    cycleLength = cycleLength,
                    onCycleLengthChange = { cycleLength = it },
                    showUsgReverse = showUsgReverse,
                    onToggleUsgReverse = { showUsgReverse = !showUsgReverse },
                    usgDateInput = usgDateInput,
                    onUsgDateChange = { usgDateInput = it },
                    usgWeeksInput = usgWeeksInput,
                    onUsgWeeksChange = { usgWeeksInput = it },
                    usgDaysInput = usgDaysInput,
                    onUsgDaysChange = { usgDaysInput = it },
                    obstetricResult = obstetricResult
                )

                1 -> GanzoniIronCalculatorSection(
                    weightStr = ironWeightStr,
                    onWeightChange = { ironWeightStr = it },
                    actualHbStr = ironActualHbStr,
                    onActualHbChange = { ironActualHbStr = it },
                    targetHbStr = ironTargetHbStr,
                    onTargetHbChange = { ironTargetHbStr = it },
                    calc = ironCalc
                )

                2 -> MaternalBmiCalculatorSection(
                    weightStr = bmiWeightStr,
                    onWeightChange = { bmiWeightStr = it },
                    heightStr = bmiHeightStr,
                    onHeightChange = { bmiHeightStr = it },
                    weeksStr = bmiWeeksStr,
                    onWeeksChange = { bmiWeeksStr = it },
                    calc = bmiCalc
                )

                3 -> ChildImmunizationNisSection(
                    childDobStr = childDobStr,
                    onDobChange = { childDobStr = it },
                    milestones = childMilestones
                )

                4 -> ChildGrowthSamMamSection(
                    ageMonthsStr = childAgeMonthsStr,
                    onAgeMonthsChange = { childAgeMonthsStr = it },
                    gender = childGender,
                    onGenderChange = { childGender = it },
                    weightStr = childWeightStr,
                    onWeightChange = { childWeightStr = it },
                    heightStr = childHeightStr,
                    onHeightChange = { childHeightStr = it },
                    hasEdema = childEdema,
                    onEdemaChange = { childEdema = it },
                    result = childGrowthCalc
                )

                else -> FormulaProtocolReferenceSection()
            }
        }
    }
}

@Composable
private fun MchIconGridTileCard(
    modifier: Modifier = Modifier,
    tile: MchCalculatorGridTile,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) tile.accentColor else tile.softBg.copy(alpha = 0.65f),
        shadowElevation = if (isSelected) 3.dp else 0.dp,
        modifier = modifier
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) tile.accentColor else tile.borderCol,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("mch_subtab_${tile.index}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = 0.22f) else Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = tile.titleEn,
                    tint = if (isSelected) Color.White else tile.accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = tile.titleEn,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = if (isSelected) Color.White else Stone900,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = tile.titleGu,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isSelected) Color.White.copy(alpha = 0.9f) else Stone600,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PregnancyAncCalculatorSection(
    lmpInput: String,
    onLmpChange: (String) -> Unit,
    cycleLength: Int,
    onCycleLengthChange: (Int) -> Unit,
    showUsgReverse: Boolean,
    onToggleUsgReverse: () -> Unit,
    usgDateInput: String,
    onUsgDateChange: (String) -> Unit,
    usgWeeksInput: String,
    onUsgWeeksChange: (String) -> Unit,
    usgDaysInput: String,
    onUsgDaysChange: (String) -> Unit,
    obstetricResult: AdvancedObstetricResult?
) {
    val context = LocalContext.current

    val formattedMilestoneSummary = remember(obstetricResult) {
        if (obstetricResult == null) ""
        else buildString {
            appendLine("📋 *સગર્ભાવસ્થા માઈલસ્ટોન સમયપત્રક (ANC Shield - ${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM")})*")
            appendLine("• LMP તારીખ: ${obstetricResult.lmp}")
            appendLine("• સંભવિત ડિલિવરી (EDD): ${obstetricResult.edd}")
            appendLine("• હાલની ગર્ભ ઉંમર: ${obstetricResult.gestationalAgeText} (Trimester ${obstetricResult.trimester})")
            appendLine("• રસીકરણ ડ્યુ: Td-1 (${obstetricResult.td1Due}) | Td-2 (${obstetricResult.td2Due})")
            appendLine("— TeCHO+ સત્તાવાર ANC વિન્ડો —")
            obstetricResult.ancRows.forEach { row ->
                appendLine("• ${row.ancLabel}: ${row.start} થી ${row.end} (${row.weeksText}) - [${row.status}]")
            }
        }.trim()
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Title + USG Reverse Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .clip(RoundedCornerShape(11.dp))
                            .background(Teal50)
                            .border(1.dp, Teal200, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChildCare,
                            contentDescription = null,
                            tint = Teal700,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Naegele & TeCHO+ ANC Calculator",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.5.sp,
                            color = Stone900
                        )
                        Text(
                            text = "LMP અથવા સોનોગ્રાફી (USG) પરથી ત્વરિત માઈલસ્ટોન ગણતરી",
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (showUsgReverse) Teal700 else Teal50,
                    modifier = Modifier
                        .border(1.dp, Teal200, RoundedCornerShape(12.dp))
                        .clickable { onToggleUsgReverse() }
                        .testTag("toggle_usg_reverse_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = null,
                            tint = if (showUsgReverse) Color.White else Teal700,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "USG Reverse",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = if (showUsgReverse) Color.White else Teal800
                        )
                    }
                }
            }

            // Expandable USG Reverse Calculator Box
            AnimatedVisibility(visible = showUsgReverse) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Teal50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Teal200, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "સોનોગ્રાફી (USG) રિપોર્ટ પરથી LMP શોધો (Reverse LMP Calculator):",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = Teal900
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = usgDateInput,
                                onValueChange = onUsgDateChange,
                                label = { Text("USG તારીખ") },
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = usgWeeksInput,
                                onValueChange = onUsgWeeksChange,
                                label = { Text("અઠવાડિયા") },
                                singleLine = true,
                                modifier = Modifier.weight(0.8f)
                            )
                            OutlinedTextField(
                                value = usgDaysInput,
                                onValueChange = onUsgDaysChange,
                                label = { Text("દિવસ") },
                                singleLine = true,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                        Button(
                            onClick = {
                                val computedLmp = VaccineAndCalculators.calculateLmpFromUsg(
                                    examDateStr = usgDateInput,
                                    usgWeeks = usgWeeksInput.toIntOrNull() ?: 16,
                                    usgDays = usgDaysInput.toIntOrNull() ?: 0
                                )
                                if (computedLmp != null) {
                                    onLmpChange(computedLmp)
                                    Toast.makeText(context, "USG આધારિત LMP: $computedLmp લાગુ થઈ!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Teal700),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("USG પરથી LMP લાગુ કરો", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Input Box: LMP Date, Cycle Length & Quick Trimester Presets
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "છેલ્લા માસિકની તારીખ (LMP Date - DD/MM/YYYY):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Stone800
                    )
                    OutlinedTextField(
                        value = lmpInput,
                        onValueChange = onLmpChange,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lmp_date_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cycle:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Stone600)
                        listOf(
                            26 to "26d",
                            28 to "28d (Standard)",
                            30 to "30d (+2d)",
                            32 to "32d (+4d)"
                        ).forEach { (days, label) ->
                            val active = cycleLength == days
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (active) Teal700 else Color.White,
                                modifier = Modifier
                                    .border(1.dp, if (active) Teal700 else Stone300, RoundedCornerShape(99.dp))
                                    .clickable { onCycleLengthChange(days) }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else Stone800,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Presets:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Stone600)
                        listOf(
                            8 to "T1 (8w)",
                            20 to "T2 (20w)",
                            34 to "T3 (34w)"
                        ).forEach { (wks, label) ->
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .border(1.dp, Stone300, RoundedCornerShape(99.dp))
                                    .clickable {
                                        onLmpChange(VaccineAndCalculators.presetLmpForWeeksAgo(wks))
                                    }
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Teal800,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (obstetricResult != null) {
                // Gestational Progress Header & Key Summary Strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Teal50.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Teal200, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "સંભવિત ડિલિવરી (EDD): ${obstetricResult.edd}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = Stone900
                                )
                                Text(
                                    text = "ગર્ભ ઉંમર: ${obstetricResult.gestationalAgeText} • Trimester ${obstetricResult.trimester}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Teal800
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Teal700
                            ) {
                                Text(
                                    text = "${obstetricResult.progressPercentage}% Done",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color.White)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((obstetricResult.progressPercentage / 100f).coerceIn(0.05f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Teal600, Blue600, Purple600)
                                        )
                                    )
                            )
                        }
                    }
                }

                // DYNAMIC VISUAL PREGNANCY MILESTONE TIMELINE (ANC-1, Td-1, Td-2, ANC-2, ANC-3, ANC-4, EDD)
                PregnancyMilestoneTimelineCard(
                    obstetricResult = obstetricResult,
                    onCopySummary = {
                        InbuiltReportGenerator.copyToClipboard(context, "Pregnancy Milestone Summary", formattedMilestoneSummary)
                        Toast.makeText(context, "Milestone Summary કૉપિ થયું!", Toast.LENGTH_SHORT).show()
                    },
                    onShareWhatsApp = {
                        InbuiltReportGenerator.openWhatsAppReminder(context, "", formattedMilestoneSummary)
                    }
                )
            }
        }
    }
}

@Composable
private fun PregnancyMilestoneTimelineCard(
    obstetricResult: AdvancedObstetricResult,
    onCopySummary: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    val milestoneNodes = remember(obstetricResult) {
        val anc1 = obstetricResult.ancRows.getOrNull(0)
        val anc2 = obstetricResult.ancRows.getOrNull(1)
        val anc3 = obstetricResult.ancRows.getOrNull(2)
        val anc4 = obstetricResult.ancRows.getOrNull(3)

        listOfNotNull(
            anc1?.let {
                MilestoneTimelineNode(
                    stepTitle = "ANC-1 Visit (પ્રથમ તપાસ)",
                    subtitleGu = "≤ 12 અઠવાડિયા • વહેલી નોંધણી & ફોલિક એસિડ",
                    dateWindowText = "${it.start} – ${it.end}",
                    badgeText = it.status,
                    accentColor = Teal700,
                    softBg = Teal50,
                    isActiveNow = it.isActive,
                    isCompletedOrPast = it.isOverdue,
                    icon = Icons.Default.EventAvailable
                )
            },
            MilestoneTimelineNode(
                stepTitle = "Td-1 Vaccine (ધનુર રસી-૧)",
                subtitleGu = "નોંધણી સમયે તાત્કાલિક પ્રથમ ડોઝ",
                dateWindowText = "Eligible: ${obstetricResult.td1Due}",
                badgeText = "1st Dose",
                accentColor = Indigo600,
                softBg = Blue50,
                isActiveNow = obstetricResult.trimester == 1,
                isCompletedOrPast = obstetricResult.trimester > 1,
                icon = Icons.Default.Vaccines
            ),
            MilestoneTimelineNode(
                stepTitle = "Td-2 / Booster (ધનુર રસી-૨)",
                subtitleGu = "Td-1 ના ૨૮ દિવસ (૪ અઠવાડિયા) બાદ",
                dateWindowText = "Eligible: ${obstetricResult.td2Due}",
                badgeText = "+28d Gap",
                accentColor = Purple600,
                softBg = Violet50,
                isActiveNow = obstetricResult.gestationalWeeks in 12..20,
                isCompletedOrPast = obstetricResult.gestationalWeeks > 20,
                icon = Icons.Default.Vaccines
            ),
            anc2?.let {
                MilestoneTimelineNode(
                    stepTitle = "ANC-2 Visit (બીજી તપાસ)",
                    subtitleGu = "14–26 અઠવાડિયા • IFA & કેલ્શિયમ શરૂઆત",
                    dateWindowText = "${it.start} – ${it.end}",
                    badgeText = it.status,
                    accentColor = Blue700,
                    softBg = Blue50,
                    isActiveNow = it.isActive,
                    isCompletedOrPast = it.isOverdue,
                    icon = Icons.Default.CalendarMonth
                )
            },
            anc3?.let {
                MilestoneTimelineNode(
                    stepTitle = "ANC-3 Visit (ત્રીજી તપાસ)",
                    subtitleGu = "28–34 અઠવાડિયા • Hb & PIH સ્ક્રિનિંગ",
                    dateWindowText = "${it.start} – ${it.end}",
                    badgeText = it.status,
                    accentColor = Amber800,
                    softBg = Amber50,
                    isActiveNow = it.isActive,
                    isCompletedOrPast = it.isOverdue,
                    icon = Icons.Default.Schedule
                )
            },
            anc4?.let {
                MilestoneTimelineNode(
                    stepTitle = "ANC-4 Visit (ચોથી તપાસ)",
                    subtitleGu = "36–40 અઠવાડિયા • પ્રસૂતિ પૂર્વ-આયોજન",
                    dateWindowText = "${it.start} – ${it.end}",
                    badgeText = it.status,
                    accentColor = Emerald700,
                    softBg = Emerald50,
                    isActiveNow = it.isActive,
                    isCompletedOrPast = it.isOverdue,
                    icon = Icons.Default.CheckCircle
                )
            },
            MilestoneTimelineNode(
                stepTitle = "EDD (Expected Delivery Date)",
                subtitleGu = "40 અઠવાડિયા પૂર્ણ • સંસ્થાકીય ડિલિવરી લક્ષ્ય",
                dateWindowText = obstetricResult.edd,
                badgeText = "LMP + 280d",
                accentColor = Rose700,
                softBg = Rose50,
                isActiveNow = obstetricResult.gestationalWeeks >= 38,
                isCompletedOrPast = false,
                icon = Icons.Default.Flag
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Stone50,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(18.dp))
            .testTag("pregnancy_milestone_timeline_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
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
                    Icon(
                        imageVector = Icons.Default.Timeline,
                        contentDescription = null,
                        tint = Teal700,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Pregnancy Milestone Timeline",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Stone900
                        )
                        Text(
                            text = "ANC-1 થી ANC-4, Td-1, Td-2 અને EDD ની સચોટ તારીખો",
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                }
            }

            // One-Tap "Copy Summary" and "Share via WhatsApp" Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCopySummary,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Teal800
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .border(1.dp, Teal200, RoundedCornerShape(12.dp))
                        .testTag("copy_milestone_summary_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = Teal700,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Copy Summary",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onShareWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald600,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("share_milestone_whatsapp_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Share via WhatsApp",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Vertical Milestone Timeline Nodes
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                milestoneNodes.forEachIndexed { index, node ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Left Timeline Rail (Circle Icon + Vertical Connector Line)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(34.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (node.isActiveNow) node.accentColor else node.softBg)
                                    .border(
                                        width = 1.5.dp,
                                        color = node.accentColor,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = node.icon,
                                    contentDescription = null,
                                    tint = if (node.isActiveNow) Color.White else node.accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (index < milestoneNodes.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(34.dp)
                                        .background(
                                            if (node.isCompletedOrPast) Emerald600 else Stone300
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Right Milestone Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (node.isActiveNow) node.softBg else Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 8.dp)
                                .border(
                                    width = if (node.isActiveNow) 1.5.dp else 1.dp,
                                    color = if (node.isActiveNow) node.accentColor else Stone200,
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = node.stepTitle,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp,
                                        color = Stone900
                                    )
                                    Text(
                                        text = node.dateWindowText,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.5.sp,
                                        color = node.accentColor
                                    )
                                    Text(
                                        text = node.subtitleGu,
                                        fontSize = 10.5.sp,
                                        color = Stone600
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = node.softBg
                                ) {
                                    Text(
                                        text = node.badgeText,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        color = node.accentColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GanzoniIronCalculatorSection(
    weightStr: String,
    onWeightChange: (String) -> Unit,
    actualHbStr: String,
    onActualHbChange: (String) -> Unit,
    targetHbStr: String,
    onTargetHbChange: (String) -> Unit,
    calc: com.gp.ancshield.domain.GanzoniIronCalculation
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Ganzoni ફોર્મ્યુલા — IV Iron Sucrose & એનિમિયા ડોઝ કેલ્ક્યુલેટર",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = Rose800
            )
            Text(
                text = "સૂત્ર: Total Iron Deficit (mg) = [Weight (kg) × (Target Hb - Actual Hb) × 2.4] + 500 mg (Depot Iron)",
                fontSize = 11.5.sp,
                color = Stone600,
                fontFamily = JetBrainsMonoFontFamily
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = weightStr,
                    onValueChange = onWeightChange,
                    label = { Text("વજન (kg)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = actualHbStr,
                    onValueChange = onActualHbChange,
                    label = { Text("હાલનું Hb (gm%)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = targetHbStr,
                    onValueChange = onTargetHbChange,
                    label = { Text("લક્ષ્ય Hb (11)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Rose50,
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Rose200, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("કુલ આયર્ન ઘટ (Iron Deficit)", fontSize = 11.sp, color = Rose700, fontWeight = FontWeight.Bold)
                        Text("${calc.totalIronDeficitMg} mg", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Rose800)
                        Text("Depot 500 mg સહિત", fontSize = 10.5.sp, color = Stone600)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Amber50,
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Amber100, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Iron Sucrose એમ્પૂલ (100mg)", fontSize = 11.sp, color = Amber800, fontWeight = FontWeight.Bold)
                        Text("${calc.ampoules100mg} Vials", fontWeight = FontWeight.Black, fontSize = 22.sp, color = Stone900)
                        Text("${calc.infusionSessions200mg} ડ્રિપ સત્રો (200mg/સત્ર)", fontSize = 10.5.sp, color = Amber800)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (calc.isSevereReferral) Rose50 else Emerald50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (calc.isSevereReferral) Rose600 else Teal200, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(calc.anemiaCategoryGu, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = if (calc.isSevereReferral) Rose800 else Teal900)
                    Text(calc.dosageProtocolGu, fontSize = 12.sp, lineHeight = 17.sp, color = Stone800)
                    Text(calc.clinicalGuidanceGu, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold, color = Stone900)
                }
            }
        }
    }
}

@Composable
private fun MaternalBmiCalculatorSection(
    weightStr: String,
    onWeightChange: (String) -> Unit,
    heightStr: String,
    onHeightChange: (String) -> Unit,
    weeksStr: String,
    onWeeksChange: (String) -> Unit,
    calc: com.gp.ancshield.domain.MaternalBmiCalculation
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "સગર્ભા માતા BMI & ગર્ભાવસ્થા વજન વધારો (IOM Guidelines)",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = Stone900
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = weightStr,
                    onValueChange = onWeightChange,
                    label = { Text("વજન (kg)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = heightStr,
                    onValueChange = onHeightChange,
                    label = { Text("ઊંચાઈ (cm)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weeksStr,
                    onValueChange = onWeeksChange,
                    label = { Text("ગર્ભ અઠવાડિયા") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Amber50,
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Amber100, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("BMI સ્કોર (kg/m²)", fontSize = 11.sp, color = Amber800, fontWeight = FontWeight.Bold)
                        Text("${calc.bmi}", fontWeight = FontWeight.Black, fontSize = 24.sp, color = Stone900)
                        Text(calc.categoryGu, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Amber800)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Emerald50,
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, Teal200, RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ભલામણ કરેલ કુલ વજન વધારો", fontSize = 11.sp, color = Teal800, fontWeight = FontWeight.Bold)
                        Text(calc.recommendedTotalGainKg, fontWeight = FontWeight.Black, fontSize = 17.sp, color = Teal900)
                        Text("${calc.gestationalWeeks} અઠ. પર અપેક્ષિત: ${calc.expectedGainAtCurrentWeekKg}", fontSize = 10.5.sp, color = Stone700)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("પોષણ અને જોખમ માર્ગદર્શન:", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = Stone900)
                    Text(calc.nutritionAdviceGu, fontSize = 12.sp, lineHeight = 17.sp, color = Stone700)
                }
            }
        }
    }
}

@Composable
private fun ChildImmunizationNisSection(
    childDobStr: String,
    onDobChange: (String) -> Unit,
    milestones: List<com.gp.ancshield.domain.ChildImmunizationMilestone>
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "રાષ્ટ્રીય બાળ રસીકરણ સમયપત્રક (National Immunization Schedule - NIS)",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = Indigo600
            )
            Text(
                text = "બાળકની જન્મ તારીખ (DOB) દાખલ કરતાં જન્મથી ૧૬ વર્ષ સુધીની તમામ રસીઓની ડ્યુ તારીખ, ડોઝ અને સ્થળ જાણો.",
                fontSize = 12.sp,
                color = Stone600
            )

            OutlinedTextField(
                value = childDobStr,
                onValueChange = onDobChange,
                label = { Text("બાળકની જન્મ તારીખ (Child DOB - DD/MM/YYYY)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            milestones.forEach { m ->
                val badgeBg = when (m.statusType) {
                    "due_now" -> Amber100
                    "completed_window" -> Emerald50
                    else -> Blue50
                }
                val badgeFg = when (m.statusType) {
                    "due_now" -> Amber800
                    "completed_window" -> Emerald700
                    else -> Blue700
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Stone50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Stone200, RoundedCornerShape(16.dp))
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.stageName, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Stone900)
                                Text("${m.stageAgeGujarati} • ડ્યુ તારીખ: ${m.dueDateStr}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Indigo600)
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                                Text(
                                    text = m.statusLabel,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Stone200)

                        m.vaccines.forEach { v ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(v.name, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Stone900)
                                    Text("રક્ષણ: ${v.preventedDisease}", fontSize = 11.sp, color = Stone600)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${v.dose} (${v.route})", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Teal800)
                                    Text(v.site, fontSize = 10.5.sp, color = Stone500)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildGrowthSamMamSection(
    ageMonthsStr: String,
    onAgeMonthsChange: (String) -> Unit,
    gender: String,
    onGenderChange: (String) -> Unit,
    weightStr: String,
    onWeightChange: (String) -> Unit,
    heightStr: String,
    onHeightChange: (String) -> Unit,
    hasEdema: Boolean,
    onEdemaChange: (Boolean) -> Unit,
    result: com.gp.ancshield.domain.ChildGrowthResult
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "બાળ વૃદ્ધિ અને SAM / MAM કુપોષણ સ્ક્રિનિંગ (WHO Z-Score Standards)",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = Purple600
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = ageMonthsStr,
                    onValueChange = onAgeMonthsChange,
                    label = { Text("ઉંમર (માસ 0-60)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weightStr,
                    onValueChange = onWeightChange,
                    label = { Text("વજન (kg)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = heightStr,
                    onValueChange = onHeightChange,
                    label = { Text("ઊંચાઈ (cm)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Boy" to "👦 કુમાર (Boy)", "Girl" to "👧 કન્યા (Girl)").forEach { (code, label) ->
                        val active = gender == code
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Purple600 else Stone100,
                            modifier = Modifier.clickable { onGenderChange(code) }
                        ) {
                            Text(
                                text = label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (active) Color.White else Stone800,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onEdemaChange(!hasEdema) }
                ) {
                    Checkbox(checked = hasEdema, onCheckedChange = onEdemaChange)
                    Text("બંને પગે સોજા (Edema)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Stone800)
                }
            }

            val cardBg = when (result.wazType) {
                "sam" -> Rose50
                "mam" -> Amber50
                else -> Emerald50
            }
            val cardFg = when (result.wazType) {
                "sam" -> Rose800
                "mam" -> Amber800
                else -> Emerald700
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = cardBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, cardFg.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "પોષણ શ્રેણી: ${result.wazStatus} (WAZ: ${result.wazScore} SD)",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = cardFg
                    )
                    Text(
                        text = "ઊંચાઈ સ્થિતિ (Height-for-Age): ${result.stuntingStatus}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = Stone800
                    )
                    Text(
                        text = "રેફરલ કેન્દ્ર: ${result.referralCentre}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = Teal900
                    )
                    Text(
                        text = result.clinicalAction,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Stone800
                    )
                }
            }
        }
    }
}

@Composable
private fun FormulaProtocolReferenceSection() {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "TeCHO+ સત્તાવાર ફોર્મ્યુલા & હાઈ-રિસ્ક રેડ ફ્લેગ માર્ગદર્શિકા",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = Stone900
            )
            ProtocolRefCard(
                title = "૧. Naegele's Rule & TeCHO+ ANC વિન્ડો ગણતરી",
                body = "• EDD = LMP + 280 Days (9 માસ + 7 દિવસ)\n• ANC 1: નોંધણીથી 84 દિવસ (≤12 અઠવાડિયા)\n• ANC 2: LMP + 98 થી 182 દિવસ (14–26 અઠવાડિયા)\n• ANC 3: LMP + 196 થી 244 દિવસ (28–34 અઠવાડિયા)\n• ANC 4: LMP + 245 થી 280 દિવસ (36–40 અઠવાડિયા)"
            )
            ProtocolRefCard(
                title = "૨. હાઈ-રિસ્ક સગર્ભાવસ્થા (HRP) ઓળખ માપદંડ",
                body = "• ગંભીર એનિમિયા: Hb < 7.0 gm% (તાત્કાલિક FRU/CHC રેફરલ)\n• મધ્યમ એનિમિયા: Hb 7.0 થી 9.9 gm% (ડબલ ડોઝ IFA ટેબ્લેટ)\n• કિશોર અથવા વધુ ઉંમર: < 19 વર્ષ અથવા ≥ 35 વર્ષ\n• Rh Negative માતા, હાઈ બ્લડ પ્રેશર (≥140/90 mmHg), ગર્ભાવસ્થા ડાયાબિટીસ (GDM), અગાઉ સિઝેરિયન (LSCS)."
            )
            ProtocolRefCard(
                title = "૩. IFA અને કેલ્શિયમ પૂરકતા પ્રોટોકોલ",
                body = "• પ્રથમ ત્રિમાસિક (0–12 અઠ.): રોજ 1 ગોળી ફોલિક એસિડ (5 mg).\n• બીજા અને ત્રીજા ત્રિમાસિક (14 અઠ. થી પ્રસૂતિ બાદ 6 માસ): રોજ 1 લાલ IFA ગોળી (જો એનિમિયા હોય તો 2 ગોળી) + રોજ 2 કેલ્શિયમ ગોળી (500 mg) ઓછામાં ઓછા 180 દિવસ.\n• આયર્ન અને કેલ્શિયમ ગોળી એકસાથે ન લેવી (2 કલાકનો ગાળો રાખવો)."
            )
        }
    }
}

@Composable
private fun ProtocolRefCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Stone50,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp, color = Teal900)
            Text(body, fontSize = 12.sp, lineHeight = 18.sp, color = Stone700)
        }
    }
}
