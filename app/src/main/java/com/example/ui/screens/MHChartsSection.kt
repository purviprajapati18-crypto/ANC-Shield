package com.gp.ancshield.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.domain.MonthlyHbAggregate
import com.gp.ancshield.domain.MonthlyHrpTrendItem
import com.gp.ancshield.domain.VaccineAndCalculators
import com.gp.ancshield.domain.WomanHbProfile
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber500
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
import com.gp.ancshield.ui.theme.Purple600
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose200
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose500
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Rose800
import com.gp.ancshield.ui.theme.Rose900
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
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

// =========================================================================
// 1. INTERACTIVE TRIMESTER DISTRIBUTION (STACKED BAR + DONUT CHART + EXPANDABLE LIST)
// =========================================================================
@Composable
fun TrimesterDistributionInteractiveChartCard(
    records: List<CalculatedWomanData>,
    onFilterClick: (String) -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit
) {
    val t1Women = remember(records) { records.filter { it.trimester == 1 } }
    val t2Women = remember(records) { records.filter { it.trimester == 2 } }
    val t3Women = remember(records) { records.filter { it.trimester == 3 } }
    val total = records.size.coerceAtLeast(1)

    val t1Pct = ((t1Women.size.toDouble() / total) * 100.0).roundToInt()
    val t2Pct = ((t2Women.size.toDouble() / total) * 100.0).roundToInt()
    val t3Pct = ((t3Women.size.toDouble() / total) * 100.0).roundToInt()

    // null = collapsed, 1 = 1st Trimester, 2 = 2nd Trimester, 3 = 3rd Trimester
    var selectedTrimester by rememberSaveable { mutableStateOf<Int?>(null) }

    val activeWomenList = remember(selectedTrimester, t1Women, t2Women, t3Women) {
        when (selectedTrimester) {
            1 -> t1Women
            2 -> t2Women
            3 -> t3Women
            else -> emptyList()
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
            .testTag("trimester_interactive_chart_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Header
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
                            imageVector = Icons.Default.DonutLarge,
                            contentDescription = null,
                            tint = Teal700,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "ત્રિમાસિક સગર્ભા વિતરણ (Trimester Distribution)",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.5.sp,
                            color = Stone900
                        )
                        Text(
                            text = "કોઈપણ ત્રિમાસિક સેગમેન્ટ પર ટેપ કરતા નીચે બહેનોની યાદી ખુલશે",
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Stone100,
                    modifier = Modifier.border(1.dp, Stone200, RoundedCornerShape(99.dp))
                ) {
                    Text(
                        text = "કુલ ${records.size}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Stone800,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 1. Clean Horizontal Stacked Progress Bar (Tappable segments)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "T1: ${t1Women.size} ($t1Pct%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Teal700
                    )
                    Text(
                        text = "T2: ${t2Women.size} ($t2Pct%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Blue700
                    )
                    Text(
                        text = "T3: ${t3Women.size} ($t3Pct%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Violet700
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Stone100)
                        .border(1.dp, Stone200, RoundedCornerShape(99.dp)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val w1 = t1Women.size.coerceAtLeast(1).toFloat()
                    val w2 = t2Women.size.coerceAtLeast(1).toFloat()
                    val w3 = t3Women.size.coerceAtLeast(1).toFloat()

                    Box(
                        modifier = Modifier
                            .weight(w1)
                            .fillMaxHeight()
                            .background(if (selectedTrimester == null || selectedTrimester == 1) Teal600 else Teal600.copy(alpha = 0.35f))
                            .clickable {
                                selectedTrimester = if (selectedTrimester == 1) null else 1
                            }
                            .testTag("stacked_bar_t1")
                    )
                    Box(
                        modifier = Modifier
                            .weight(w2)
                            .fillMaxHeight()
                            .background(if (selectedTrimester == null || selectedTrimester == 2) Blue600 else Blue600.copy(alpha = 0.35f))
                            .clickable {
                                selectedTrimester = if (selectedTrimester == 2) null else 2
                            }
                            .testTag("stacked_bar_t2")
                    )
                    Box(
                        modifier = Modifier
                            .weight(w3)
                            .fillMaxHeight()
                            .background(if (selectedTrimester == null || selectedTrimester == 3) Purple600 else Purple600.copy(alpha = 0.35f))
                            .clickable {
                                selectedTrimester = if (selectedTrimester == 3) null else 3
                            }
                            .testTag("stacked_bar_t3")
                    )
                }
            }

            // 2. Interactive Donut Chart + 3 Interactive Trimester Segment Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Interactive Donut Chart with tap angle hit detection
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .testTag("trimester_donut_canvas"),
                    contentAlignment = Alignment.Center
                ) {
                    val c1 = t1Women.size.toFloat()
                    val c2 = t2Women.size.toFloat()
                    val c3 = t3Women.size.toFloat()
                    val sum = (c1 + c2 + c3).coerceAtLeast(1f)
                    val sweep1 = (c1 / sum) * 360f
                    val sweep2 = (c2 / sum) * 360f
                    val sweep3 = (c3 / sum) * 360f

                    Canvas(
                        modifier = Modifier
                            .size(136.dp)
                            .pointerInput(c1, c2, c3, selectedTrimester) {
                                detectTapGestures { offset ->
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = offset.x - cx
                                    val dy = offset.y - cy
                                    val dist = hypot(dx, dy)
                                    val radius = minOf(size.width, size.height) / 2f
                                    if (dist >= radius * 0.42f && dist <= radius * 1.1f) {
                                        // Angle in degrees starting from -90 deg (12 o'clock) clockwise
                                        var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                                        if (deg < 0f) deg += 360f
                                        val tappedTrim = when {
                                            deg <= sweep1 -> 1
                                            deg <= sweep1 + sweep2 -> 2
                                            else -> 3
                                        }
                                        selectedTrimester = if (selectedTrimester == tappedTrim) null else tappedTrim
                                    } else {
                                        selectedTrimester = null
                                    }
                                }
                            }
                    ) {
                        val baseStroke = 22.dp.toPx()
                        val activeStroke = 27.dp.toPx()
                        val gapDeg = if (c1 > 0 && c2 > 0 && c3 > 0) 4f else 0f

                        var startAngle = -90f

                        // Segment 1: 1st Trimester
                        if (sweep1 > 0f) {
                            val isSel = selectedTrimester == 1
                            drawArc(
                                color = if (selectedTrimester == null || isSel) Teal600 else Teal600.copy(alpha = 0.3f),
                                startAngle = startAngle + gapDeg / 2f,
                                sweepAngle = (sweep1 - gapDeg).coerceAtLeast(3f),
                                useCenter = false,
                                style = Stroke(width = if (isSel) activeStroke else baseStroke, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep1
                        }

                        // Segment 2: 2nd Trimester
                        if (sweep2 > 0f) {
                            val isSel = selectedTrimester == 2
                            drawArc(
                                color = if (selectedTrimester == null || isSel) Blue600 else Blue600.copy(alpha = 0.3f),
                                startAngle = startAngle + gapDeg / 2f,
                                sweepAngle = (sweep2 - gapDeg).coerceAtLeast(3f),
                                useCenter = false,
                                style = Stroke(width = if (isSel) activeStroke else baseStroke, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep2
                        }

                        // Segment 3: 3rd Trimester
                        if (sweep3 > 0f) {
                            val isSel = selectedTrimester == 3
                            drawArc(
                                color = if (selectedTrimester == null || isSel) Purple600 else Purple600.copy(alpha = 0.3f),
                                startAngle = startAngle + gapDeg / 2f,
                                sweepAngle = (sweep3 - gapDeg).coerceAtLeast(3f),
                                useCenter = false,
                                style = Stroke(width = if (isSel) activeStroke else baseStroke, cap = StrokeCap.Butt)
                            )
                        }
                    }

                    // Center label inside Donut
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        when (selectedTrimester) {
                            1 -> {
                                Text("1st Trim", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Teal700)
                                Text("${t1Women.size}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Teal800)
                                Text("$t1Pct%", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Stone500)
                            }
                            2 -> {
                                Text("2nd Trim", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Blue700)
                                Text("${t2Women.size}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Blue700)
                                Text("$t2Pct%", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Stone500)
                            }
                            3 -> {
                                Text("3rd Trim", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Violet700)
                                Text("${t3Women.size}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Violet700)
                                Text("$t3Pct%", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Stone500)
                            }
                            else -> {
                                Text("કુલ સગર્ભા", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Stone500)
                                Text("${records.size}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Stone900)
                                Text("Tap Segment", fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = Teal700)
                            }
                        }
                    }
                }

                // Right Column: 3 Interactive Segment Selector Rows
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrimesterSegmentSelectRow(
                        trimesterNum = 1,
                        title = "1st Trimester",
                        weeksSub = "1–12 અઠવાડિયા",
                        count = t1Women.size,
                        pct = t1Pct,
                        accentColor = Teal700,
                        softBg = Teal50,
                        borderCol = Teal200,
                        isSelected = selectedTrimester == 1,
                        onClick = { selectedTrimester = if (selectedTrimester == 1) null else 1 }
                    )
                    TrimesterSegmentSelectRow(
                        trimesterNum = 2,
                        title = "2nd Trimester",
                        weeksSub = "13–28 અઠવાડિયા",
                        count = t2Women.size,
                        pct = t2Pct,
                        accentColor = Blue700,
                        softBg = Blue50,
                        borderCol = Blue100,
                        isSelected = selectedTrimester == 2,
                        onClick = { selectedTrimester = if (selectedTrimester == 2) null else 2 }
                    )
                    TrimesterSegmentSelectRow(
                        trimesterNum = 3,
                        title = "3rd Trimester",
                        weeksSub = "29–40 અઠવાડિયા",
                        count = t3Women.size,
                        pct = t3Pct,
                        accentColor = Violet700,
                        softBg = Violet50,
                        borderCol = Violet100,
                        isSelected = selectedTrimester == 3,
                        onClick = { selectedTrimester = if (selectedTrimester == 3) null else 3 }
                    )
                }
            }

            // 3. Smoothly Expanding Matching Mothers List when a Trimester Segment is tapped
            AnimatedVisibility(
                visible = selectedTrimester != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val trimNum = selectedTrimester ?: 1
                val (trimTitleGu, trimAccent, trimSoftBg) = when (trimNum) {
                    1 -> Triple("પ્રથમ ત્રિમાસિક (1st Trimester: 1–12 Weeks)", Teal700, Teal50)
                    2 -> Triple("દ્વિતીય ત્રિમાસિક (2nd Trimester: 13–28 Weeks)", Blue700, Blue50)
                    else -> Triple("તૃતીય ત્રિમાસિક (3rd Trimester: 29+ Weeks)", Violet700, Violet50)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Stone50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Stone200, RoundedCornerShape(16.dp))
                        .testTag("trimester_expanded_mothers_list")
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
                                Text(
                                    text = "$trimTitleGu • ${activeWomenList.size} બહેનો",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = trimAccent
                                )
                                Text(
                                    text = "વ્યક્તિગત વિગત જોવા માટે બહેનના નામ પર ટેપ કરો",
                                    fontSize = 10.5.sp,
                                    color = Stone500
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = trimSoftBg,
                                    modifier = Modifier
                                        .clickable { onFilterClick("t$trimNum") }
                                        .testTag("trimester_open_in_register_btn")
                                ) {
                                    Text(
                                        text = "રજીસ્ટરમાં જુઓ →",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.5.sp,
                                        color = trimAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = Stone200,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable { selectedTrimester = null }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close",
                                            tint = Stone700,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = Stone200)

                        if (activeWomenList.isEmpty()) {
                            Text(
                                text = "આ ત્રિમાસિકમાં કોઈ સગર્ભા નોંધાયેલ નથી.",
                                fontSize = 12.sp,
                                color = Stone500,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        } else {
                            activeWomenList.forEach { w ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                                        .clickable { onSelectWoman(w) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = trimSoftBg
                                            ) {
                                                Text(
                                                    text = "${w.gestationalWeeks}w",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 11.sp,
                                                    color = trimAccent,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = w.name,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp,
                                                    color = Stone900,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${w.id} • EDD: ${w.edd.ifBlank { "-" }}",
                                                    fontSize = 10.5.sp,
                                                    color = Stone500,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        if (w.isHighRisk) {
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = Rose100
                                            ) {
                                                Text(
                                                    text = "HRP",
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 10.sp,
                                                    color = Rose800,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = Emerald50
                                            ) {
                                                Text(
                                                    text = "Normal",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    color = Emerald700,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
        }
    }
}

@Composable
private fun TrimesterSegmentSelectRow(
    trimesterNum: Int,
    title: String,
    weeksSub: String,
    count: Int,
    pct: Int,
    accentColor: Color,
    softBg: Color,
    borderCol: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) softBg else Stone50,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) accentColor else borderCol,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .testTag("trimester_segment_card_$trimesterNum")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Column {
                    Text(
                        text = title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = Stone900
                    )
                    Text(
                        text = weeksSub,
                        fontSize = 10.sp,
                        color = Stone500
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$count",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = accentColor
                )
                Text(
                    text = "($pct%)",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Stone500
                )
                Icon(
                    imageVector = if (isSelected) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// =========================================================================
// 2. HIGH-RISK FACTOR BREAKDOWN BAR CHART (VILLAGE MORBIDITY TRENDS AT A GLANCE)
// =========================================================================
private data class HrpMorbidityFactorBar(
    val key: String,
    val titleEn: String,
    val titleGu: String,
    val clinicalNoteGu: String,
    val barColor: Color,
    val softBg: Color,
    val borderCol: Color,
    val mothers: List<CalculatedWomanData>
)

@Composable
fun HighRiskFactorBreakdownChartCard(
    records: List<CalculatedWomanData>,
    onFilterClick: (String) -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit
) {
    val factorBars = remember(records) {
        val anemiaMothers = records.filter { w ->
            w.isCriticalHb ||
                (w.moderateHb.isNotBlank() && w.moderateHb != "-") ||
                (w.hbLevel != null && w.hbLevel!! in 1.0..10.9)
        }

        val pihMothers = records.filter { w ->
            w.systolicBp >= 140 ||
                w.diastolicBp >= 90 ||
                w.highRiskReasons.any {
                    it.contains("PIH", true) ||
                        it.contains("BP", true) ||
                        it.contains("Hypertension", true) ||
                        it.contains("બ્લડ પ્રેશર", true)
                } ||
                w.notes.contains("PIH", true) ||
                w.notes.contains("BP", true)
        }

        val ageRiskMothers = records.filter { w ->
            w.age < 19 || w.age >= 35
        }

        val prevCsOrMultiparaMothers = records.filter { w ->
            w.gravida >= 4 ||
                (w.rhVe.isNotBlank() && w.rhVe != "-" && !w.rhVe.equals("No", true)) ||
                w.highRiskReasons.any {
                    it.contains("CS", true) ||
                        it.contains("Cesarean", true) ||
                        it.contains("Multipara", true) ||
                        it.contains("Rh", true) ||
                        it.contains("સિઝેરિયન", true)
                } ||
                w.notes.contains("CS", true) ||
                w.notes.contains("Cesarean", true)
        }

        val shortStatureOrLowWeightMothers = records.filter { w ->
            (w.heightCm in 1.0..144.9) ||
                (w.weightKg in 1.0..44.9) ||
                w.highRiskReasons.any {
                    it.contains("Stature", true) ||
                        it.contains("Height", true) ||
                        it.contains("Weight", true) ||
                        it.contains("ઊંચાઈ", true) ||
                        it.contains("વજન", true)
                }
        }

        listOf(
            HrpMorbidityFactorBar(
                key = "anemia",
                titleEn = "Anemia (Hb < 11 g/dL)",
                titleGu = "એનિમિયા (ગંભીર <7 & મધ્યમ 7–9.9)",
                clinicalNoteGu = "ડબલ ડોઝ IFA / IV Iron Sucrose / હોસ્પિટલ રેફરલ",
                barColor = Rose600,
                softBg = Rose50,
                borderCol = Rose200,
                mothers = anemiaMothers
            ),
            HrpMorbidityFactorBar(
                key = "pih",
                titleEn = "Hypertension / PIH (≥140/90)",
                titleGu = "હાઈ બ્લડ પ્રેશર / PIH (BP ≥140/90)",
                clinicalNoteGu = "પ્રી-એક્લેમ્પસિયા જોખમ • નિયમિત BP અને યુરિન આલ્બ્યુમિન તપાસ",
                barColor = Amber600,
                softBg = Amber50,
                borderCol = Amber100,
                mothers = pihMothers
            ),
            HrpMorbidityFactorBar(
                key = "age_risk",
                titleEn = "Age <19 or ≥35 yrs",
                titleGu = "ઉંમર જોખમ (<19 કિશોર / ≥35 વધુ વય)",
                clinicalNoteGu = "પ્રથમ કે વધુ વયની સગર્ભાવસ્થા • તજજ્ઞ ગાયનેક તપાસ",
                barColor = Violet600,
                softBg = Violet50,
                borderCol = Violet100,
                mothers = ageRiskMothers
            ),
            HrpMorbidityFactorBar(
                key = "prev_cs",
                titleEn = "Previous CS / Multipara / Rh-ve",
                titleGu = "અગાઉ સિઝેરિયન (CS) / ≥4 પ્રસૂતિ / Rh-ve",
                clinicalNoteGu = "FRU/CHC ખાતે સંસ્થાકીય પ્રસૂતિ પૂર્વ-આયોજન",
                barColor = Blue600,
                softBg = Blue50,
                borderCol = Blue100,
                mothers = prevCsOrMultiparaMothers
            ),
            HrpMorbidityFactorBar(
                key = "stature_weight",
                titleEn = "Short Stature (<145cm) / Low Wt (<45kg)",
                titleGu = "ઓછી ઊંચાઈ (<145 સેમી) / ઓછું વજન (<45 કિગ્રા)",
                clinicalNoteGu = "CPD / IUGR જોખમ • પોષણ સહાય અને સંસ્થાકીય ડિલિવરી",
                barColor = Teal600,
                softBg = Teal50,
                borderCol = Teal200,
                mothers = shortStatureOrLowWeightMothers
            )
        )
    }

    val maxFactorCount = remember(factorBars) {
        factorBars.maxOfOrNull { it.mothers.size }?.coerceAtLeast(1) ?: 1
    }

    var selectedFactorKey by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedFactor = remember(factorBars, selectedFactorKey) {
        factorBars.find { it.key == selectedFactorKey }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(22.dp))
            .testTag("hrp_factor_breakdown_chart_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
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
                            .background(Rose50)
                            .border(1.dp, Rose200, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = Rose600,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "હાઈ-રિસ્ક કારણોનું વિશ્લેષણ (HRP Factor Breakdown)",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.5.sp,
                            color = Stone900
                        )
                        Text(
                            text = "ગામના મુખ્ય જોખમી પરિબળો • બાર પર ટેપ કરી બહેનોની યાદી જુઓ",
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                }
            }

            // Horizontal Morbidity Breakdown Bars
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                factorBars.forEach { factor ->
                    val count = factor.mothers.size
                    val sharePct = ((count.toDouble() / records.size.coerceAtLeast(1)) * 100.0).roundToInt()
                    val barRatio = (count.toFloat() / maxFactorCount.toFloat()).coerceIn(0.04f, 1f)
                    val isSelected = selectedFactorKey == factor.key

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) factor.softBg else Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) factor.barColor else Stone200,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                selectedFactorKey = if (isSelected) null else factor.key
                            }
                            .testTag("hrp_factor_bar_${factor.key}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = factor.titleEn,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp,
                                        color = Stone900
                                    )
                                    Text(
                                        text = factor.titleGu,
                                        fontSize = 11.sp,
                                        color = Stone600
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = factor.softBg,
                                        modifier = Modifier.border(1.dp, factor.borderCol, RoundedCornerShape(8.dp))
                                    ) {
                                        Text(
                                            text = "$count કેસ ($sharePct%)",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.5.sp,
                                            color = factor.barColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = factor.barColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Proportional Horizontal Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Stone200)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(barRatio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(factor.barColor)
                                )
                            }
                        }
                    }
                }
            }

            // Expandable Drill-down List for Selected Morbidity Factor
            AnimatedVisibility(
                visible = selectedFactor != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                selectedFactor?.let { factor ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = factor.softBg.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, factor.borderCol, RoundedCornerShape(16.dp))
                            .testTag("hrp_factor_expanded_list")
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
                                    Text(
                                        text = "${factor.titleEn} • ${factor.mothers.size} બહેનો",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.5.sp,
                                        color = factor.barColor
                                    )
                                    Text(
                                        text = factor.clinicalNoteGu,
                                        fontSize = 10.5.sp,
                                        color = Stone600
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable { selectedFactorKey = null }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close",
                                            tint = Stone700,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = factor.borderCol)

                            if (factor.mothers.isEmpty()) {
                                Text(
                                    text = "આ જોખમી શ્રેણીમાં હાલ કોઈ સગર્ભા નોંધાયેલ નથી.",
                                    fontSize = 12.sp,
                                    color = Stone600,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            } else {
                                factor.mothers.forEach { w ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                                            .clickable { onSelectWoman(w) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${w.name} (${w.id})",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.5.sp,
                                                    color = Stone900
                                                )
                                                Text(
                                                    text = "ઉંમર: ${w.age} • ${w.gestationalWeeks}w • EDD: ${w.edd.ifBlank { "-" }}",
                                                    fontSize = 10.5.sp,
                                                    color = Stone500
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = factor.softBg
                                            ) {
                                                val detailTag = when (factor.key) {
                                                    "anemia" -> when {
                                                        w.severeHb.isNotBlank() && w.severeHb != "-" -> "Hb ${w.severeHb}"
                                                        w.moderateHb.isNotBlank() && w.moderateHb != "-" -> "Hb ${w.moderateHb}"
                                                        w.hbLevel != null -> "Hb ${w.hbLevel}"
                                                        else -> "Anemia"
                                                    }
                                                    "pih" -> if (w.systolicBp > 0) "BP ${w.systolicBp}/${w.diastolicBp}" else "PIH"
                                                    "age_risk" -> "${w.age} yrs"
                                                    "prev_cs" -> if (w.rhVe.isNotBlank() && w.rhVe != "-") "Rh -ve" else "G${w.gravida} / CS"
                                                    else -> if (w.heightCm > 0) "${w.heightCm.roundToInt()}cm" else "Low Wt/Ht"
                                                }
                                                Text(
                                                    text = detailTag,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 10.5.sp,
                                                    color = factor.barColor,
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
        }
    }
}

// =========================================================================
// 3. MONTH-OVER-MONTH HRP SURVEILLANCE CHART SECTION
// =========================================================================
@Composable
fun HealthTrendsChartSectionCard(
    records: List<CalculatedWomanData>,
    onFilterClick: (String) -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit
) {
    val monthlyTrends = remember(records) { VaccineAndCalculators.computeMonthlyHrpTrends(records) }
    var isStacked by remember { mutableStateOf(true) }
    var timeFilter by remember { mutableStateOf("all") } // "all" | "last6"
    var selectedMonthKey by remember { mutableStateOf<String?>(null) }
    var drilldownSeverity by remember { mutableStateOf("all") } // "all" | "severe" | "moderate"

    val displayData = remember(monthlyTrends, timeFilter) {
        if (timeFilter == "last6") monthlyTrends.takeLast(6) else monthlyTrends
    }

    val totalSevere = remember(monthlyTrends) { monthlyTrends.sumOf { it.severeCount } }
    val totalModerate = remember(monthlyTrends) { monthlyTrends.sumOf { it.moderateCount } }
    val totalHrp = remember(monthlyTrends) { monthlyTrends.sumOf { it.totalHighRisk } }
    val peakMonth = remember(monthlyTrends) {
        monthlyTrends.maxByOrNull { it.totalHighRisk }
    }

    val selectedMonthItem: MonthlyHrpTrendItem? = remember(monthlyTrends, displayData, selectedMonthKey) {
        if (selectedMonthKey != null) {
            monthlyTrends.find { it.monthKey == selectedMonthKey }
        } else {
            displayData.lastOrNull { it.totalHighRisk > 0 } ?: displayData.lastOrNull()
        }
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Rose50)
                        .border(1.dp, Rose200, RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MonitorHeart, contentDescription = null, tint = Rose600, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(
                        text = "માસિક હાઈ-રિસ્ક & એનિમિયા ટ્રેન્ડ (Monthly Surveillance)",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.5.sp,
                        color = Stone900
                    )
                    Text(
                        text = "Month-over-month high-risk pregnancies categorized by anemia severity",
                        fontSize = 11.sp,
                        color = Stone500
                    )
                }
            }

            // Toggle Buttons: [સ્ટેક્ડ (Stacked) | ગ્રુપ્ડ (Side-by-Side)] and [તમામ માસ ▾]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Stone100,
                    modifier = Modifier.border(1.dp, Stone200, RoundedCornerShape(10.dp))
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isStacked) Color.White else Color.Transparent,
                            shadowElevation = if (isStacked) 1.dp else 0.dp,
                            modifier = Modifier.clickable { isStacked = true }
                        ) {
                            Text(
                                text = "સ્ટેક્ડ (Stacked)",
                                fontSize = 11.5.sp,
                                fontWeight = if (isStacked) FontWeight.ExtraBold else FontWeight.Medium,
                                color = Stone800,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (!isStacked) Color.White else Color.Transparent,
                            shadowElevation = if (!isStacked) 1.dp else 0.dp,
                            modifier = Modifier.clickable { isStacked = false }
                        ) {
                            Text(
                                text = "ગ્રુપ્ડ (Side-by-Side)",
                                fontSize = 11.5.sp,
                                fontWeight = if (!isStacked) FontWeight.ExtraBold else FontWeight.Medium,
                                color = Stone800,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Stone50,
                    modifier = Modifier
                        .border(1.dp, Stone200, RoundedCornerShape(10.dp))
                        .clickable {
                            timeFilter = if (timeFilter == "all") "last6" else "all"
                        }
                ) {
                    Text(
                        text = if (timeFilter == "all") "તમામ માસ (${monthlyTrends.size} માસ) ▾" else "છેલ્લા 6 માસ ▾",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Stone800,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            // Month-over-Month Interactive Bar Chart Box
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(18.dp))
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChartLegendDot(Rose600, "ગંભીર (<7)")
                            ChartLegendDot(Amber500, "મધ્યમ (7-9.9)")
                            ChartLegendDot(Blue600, "અન્ય HRP")
                        }
                        Text(
                            text = "પીક: ${peakMonth?.monthLabelGu ?: "-"} (${peakMonth?.totalHighRisk ?: 0})",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Teal700
                        )
                    }

                    val maxBarVal = remember(displayData) {
                        max(4, displayData.maxOfOrNull { it.totalHighRisk } ?: 4)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        displayData.forEach { m ->
                            val isSelectedMonth = selectedMonthItem?.monthKey == m.monthKey
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelectedMonth) Amber100.copy(alpha = 0.45f) else Color.Transparent)
                                    .clickable { selectedMonthKey = m.monthKey }
                                    .padding(horizontal = 2.dp, vertical = 4.dp)
                            ) {
                                if (m.totalHighRisk > 0) {
                                    Text(
                                        text = "${m.totalHighRisk}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Stone800
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(20.dp)
                                        .height(120.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    val totalH = ((m.totalHighRisk.toFloat() / maxBarVal) * 120f).dp
                                    if (m.totalHighRisk == 0) {
                                        Box(
                                            modifier = Modifier
                                                .width(16.dp)
                                                .height(3.dp)
                                                .background(Stone300)
                                        )
                                    } else if (isStacked) {
                                        Column(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .height(totalH)
                                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        ) {
                                            if (m.otherHrpCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .weight(m.otherHrpCount.toFloat())
                                                        .background(Blue600)
                                                )
                                            }
                                            if (m.moderateCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .weight(m.moderateCount.toFloat())
                                                        .background(Amber500)
                                                )
                                            }
                                            if (m.severeCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .weight(m.severeCount.toFloat())
                                                        .background(Rose600)
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            if (m.severeCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(6.dp)
                                                        .height(((m.severeCount.toFloat() / maxBarVal) * 120f).dp)
                                                        .background(Rose600)
                                                )
                                            }
                                            if (m.moderateCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(6.dp)
                                                        .height(((m.moderateCount.toFloat() / maxBarVal) * 120f).dp)
                                                        .background(Amber500)
                                                )
                                            }
                                            if (m.otherHrpCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(6.dp)
                                                        .height(((m.otherHrpCount.toFloat() / maxBarVal) * 120f).dp)
                                                        .background(Blue600)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = m.monthLabelGu.replace(" ", "\n"),
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = if (isSelectedMonth) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSelectedMonth) Stone900 else Stone600,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            // Selected Month Drill-Down Table
            selectedMonthItem?.let { mItem ->
                val drillWomen = remember(mItem, drilldownSeverity) {
                    when (drilldownSeverity) {
                        "severe" -> mItem.severeWomen
                        "moderate" -> mItem.moderateWomen
                        else -> mItem.severeWomen + mItem.moderateWomen + mItem.otherHrpWomen
                    }
                }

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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Teal700, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "પસંદ કરેલ મહિનો: ${mItem.monthLabelGu} (${mItem.monthLabel})",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp,
                                    color = Stone900
                                )
                            }
                            Surface(shape = RoundedCornerShape(99.dp), color = Rose100) {
                                Text(
                                    text = "${mItem.totalHighRisk} હાઈ રિસ્ક કેસ",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.5.sp,
                                    color = Rose800,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("ફિલ્ટર:", fontSize = 11.5.sp, color = Stone600)
                            listOf(
                                Triple("all", "તમામ (${mItem.totalHighRisk})", Stone900),
                                Triple("severe", "ગંભીર (${mItem.severeCount})", Rose700),
                                Triple("moderate", "મધ્યમ (${mItem.moderateCount})", Amber700)
                            ).forEach { (key, label, col) ->
                                val active = drilldownSeverity == key
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) col else Stone100,
                                    modifier = Modifier.clickable { drilldownSeverity = key }
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (active) Color.White else col,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Stone200)

                        if (drillWomen.isEmpty()) {
                            Text(
                                text = "આ મહિનામાં પસંદ કરેલ શ્રેણીમાં કોઈ હાઈ રિસ્ક કેસ નથી.",
                                fontSize = 12.sp,
                                color = Stone500,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        } else {
                            drillWomen.forEach { w ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectWoman(w) }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = w.id,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = Teal800,
                                        modifier = Modifier.weight(0.95f)
                                    )
                                    Column(modifier = Modifier.weight(1.3f)) {
                                        Text(w.name, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = Stone900)
                                        Text("SC: ${w.sc} • PHC: ${w.phc}", fontSize = 10.sp, color = Stone500)
                                    }
                                    Column(modifier = Modifier.weight(0.95f), horizontalAlignment = Alignment.End) {
                                        Text("${w.gestationalWeeks} અઠવાડિયા", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Stone800)
                                        Text("EDD: ${w.edd}", fontSize = 10.sp, color = Stone500)
                                    }
                                }
                                HorizontalDivider(color = Stone100)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Stone700,
            maxLines = 1,
            softWrap = false
        )
    }
}

// =========================================================================
// 4. HEMOGLOBIN (HB) & ANEMIA TREND ANALYSIS SECTION
// =========================================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HbAnemiaTrendSectionCard(
    records: List<CalculatedWomanData>,
    onFilterClick: (String) -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit
) {
    val hbProfiles = remember(records) { VaccineAndCalculators.extractHbProfiles(records) }
    val monthlyAggregates = remember(hbProfiles) { VaccineAndCalculators.computeMonthlyHbAggregates(hbProfiles) }

    var activeViewTab by remember { mutableIntStateOf(0) }
    var severityFilter by remember { mutableStateOf("all") }
    var selectedMotherId by remember(hbProfiles) { mutableStateOf(hbProfiles.firstOrNull()?.record?.id ?: "") }

    val filteredProfiles = remember(hbProfiles, severityFilter) {
        when (severityFilter) {
            "severe" -> hbProfiles.filter { it.category == "severe" }
            "moderate" -> hbProfiles.filter { it.category == "moderate" }
            "normal" -> hbProfiles.filter { it.category == "normal" }
            else -> hbProfiles
        }
    }

    val meanHb = remember(hbProfiles) {
        if (hbProfiles.isEmpty()) 11.3
        else ((hbProfiles.sumOf { it.hb } / hbProfiles.size) * 10.0).roundToInt() / 10.0
    }
    val severeCount = remember(hbProfiles) { hbProfiles.count { it.category == "severe" } }
    val moderateCount = remember(hbProfiles) { hbProfiles.count { it.category == "moderate" } }
    val normalCount = remember(hbProfiles) { hbProfiles.count { it.category == "normal" || it.category == "mild" } }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with uniform 16.dp vector icon badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Rose50)
                        .border(1.dp, Rose200, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = "Hemoglobin Trend",
                        tint = Rose600,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "હિમોગ્લોબિન (Hb) સ્તર & એનિમિયા ટ્રેન્ડ",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.5.sp,
                        color = Stone900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("Ayushman Arogya Mandir")} • WHO લક્ષ્યાંક ≥ 11.0 gm%",
                        fontSize = 11.sp,
                        color = Stone500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 4-Card KPI Summary Grid (2x2 on mobile, 4-column on wide screens)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 520.dp
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HbKpiSummaryTile(
                            label = "સરેરાશ Hb",
                            subLabel = "Average",
                            value = "$meanHb gm%",
                            icon = Icons.Default.MonitorHeart,
                            bgColor = Teal50,
                            borderColor = Teal200,
                            accentColor = Teal700,
                            modifier = Modifier.weight(1f)
                        )
                        HbKpiSummaryTile(
                            label = "ગંભીર (<7)",
                            subLabel = "Severe",
                            value = "$severeCount",
                            icon = Icons.Default.WarningAmber,
                            bgColor = Rose50,
                            borderColor = Rose200,
                            accentColor = Rose700,
                            modifier = Modifier.weight(1f)
                        )
                        HbKpiSummaryTile(
                            label = "મધ્યમ (7–9.9)",
                            subLabel = "Moderate",
                            value = "$moderateCount",
                            icon = Icons.Default.WaterDrop,
                            bgColor = Amber50,
                            borderColor = Amber100,
                            accentColor = Amber800,
                            modifier = Modifier.weight(1f)
                        )
                        HbKpiSummaryTile(
                            label = "સામાન્ય (≥11)",
                            subLabel = "Normal",
                            value = "$normalCount",
                            icon = Icons.Default.CheckCircle,
                            bgColor = Emerald50,
                            borderColor = Emerald100,
                            accentColor = Emerald700,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HbKpiSummaryTile(
                                label = "સરેરાશ Hb",
                                subLabel = "Average",
                                value = "$meanHb gm%",
                                icon = Icons.Default.MonitorHeart,
                                bgColor = Teal50,
                                borderColor = Teal200,
                                accentColor = Teal700,
                                modifier = Modifier.weight(1f)
                            )
                            HbKpiSummaryTile(
                                label = "ગંભીર (<7)",
                                subLabel = "Severe",
                                value = "$severeCount",
                                icon = Icons.Default.WarningAmber,
                                bgColor = Rose50,
                                borderColor = Rose200,
                                accentColor = Rose700,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HbKpiSummaryTile(
                                label = "મધ્યમ (7–9.9)",
                                subLabel = "Moderate",
                                value = "$moderateCount",
                                icon = Icons.Default.WaterDrop,
                                bgColor = Amber50,
                                borderColor = Amber100,
                                accentColor = Amber800,
                                modifier = Modifier.weight(1f)
                            )
                            HbKpiSummaryTile(
                                label = "સામાન્ય (≥11)",
                                subLabel = "Normal",
                                value = "$normalCount",
                                icon = Icons.Default.CheckCircle,
                                bgColor = Emerald50,
                                borderColor = Emerald100,
                                accentColor = Emerald700,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Smoothly Scrollable View Mode Tab Pills (16.dp uniform icons, non-wrapping)
            val tabsRow = listOf(
                Triple(0, "માસિક ટ્રેન્ડ", Icons.Default.ShowChart),
                Triple(1, "ત્રિમાસિક Hb", Icons.Default.BarChart),
                Triple(2, "Mother Tracker", Icons.Default.FavoriteBorder),
                Triple(3, "યાદી (${filteredProfiles.size})", Icons.Default.Groups)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabsRow.forEach { (idx, title, icon) ->
                    val selected = activeViewTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) Rose700 else Stone100,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeViewTab = idx }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = if (selected) Color.White else Stone700,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (selected) Color.White else Stone800,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Smoothly Scrollable Filter Chips (non-wrapping)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    "all" to "બધા Hb સ્તર",
                    "severe" to "ગંભીર (<7 gm%)",
                    "moderate" to "મધ્યમ (7–9.9 gm%)",
                    "normal" to "સામાન્ય (≥11 gm%)"
                ).forEach { (key, label) ->
                    val active = severityFilter == key
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (active) Rose100 else Stone50,
                        modifier = Modifier
                            .border(1.dp, if (active) Rose500 else Stone200, RoundedCornerShape(99.dp))
                            .clip(RoundedCornerShape(99.dp))
                            .clickable { severityFilter = key }
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Rose800 else Stone700,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            when (activeViewTab) {
                0 -> MonthlyHbComboChartAndGrid(monthlyAggregates)
                1 -> GestationalHbScatterView(filteredProfiles, onSelectWoman)
                2 -> IndividualMotherHbTrackerView(
                    profiles = hbProfiles,
                    selectedId = selectedMotherId,
                    onSelectId = { selectedMotherId = it }
                )
                else -> HbCaseMonitorListView(filteredProfiles, onSelectWoman)
            }
        }
    }
}

@Composable
private fun HbKpiSummaryTile(
    label: String,
    subLabel: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    borderColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = subLabel,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = accentColor,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Stone700,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun formatShortMonthLabel(raw: String): String {
    val clean = raw.trim()
    val spaceParts = clean.split(Regex("\\s+"))
    if (spaceParts.size >= 2) {
        val m = spaceParts[0].take(3)
        val yr = spaceParts[1].takeLast(2)
        if (yr.all { it.isDigit() }) {
            return "$m '$yr"
        }
    }
    return clean.take(8)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthlyHbComboChartAndGrid(
    monthlyAggregates: List<MonthlyHbAggregate>
) {
    val displayMonths = remember(monthlyAggregates) { monthlyAggregates.takeLast(10) }
    var selectedIdx by remember(displayMonths) {
        mutableIntStateOf((displayMonths.size - 1).coerceAtLeast(0))
    }

    val yMin = 6.0f
    val yMax = 14.0f
    val yTicks = remember { listOf(14, 12, 11, 10, 8, 6) }
    val chartPlotHeight = 168.dp
    val colSlotWidth = 58.dp
    val horizontalScrollState = rememberScrollState()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Clean Wrapping Legend Row
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChartLegendDot(Rose600, "સરેરાશ Hb (gm%)")
            ChartLegendDot(Emerald600, "WHO લક્ષ્યાંક (11 gm%)")
            ChartLegendDot(Amber500, "એનિમિયા કેસ")
        }

        // Interactive Tooltip Banner for Tapped Month
        val activeMonth = displayMonths.getOrNull(selectedIdx)
        if (activeMonth != null) {
            val activeAnemia = activeMonth.severeCount + activeMonth.moderateCount
            val formattedMean = String.format(java.util.Locale.US, "%.1f", activeMonth.meanHb)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Teal50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Teal200, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${formatShortMonthLabel(activeMonth.monthLabel)} • ${activeMonth.count} સગર્ભા",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp,
                            color = Teal900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ગંભીર: ${activeMonth.severeCount} • મધ્યમ: ${activeMonth.moderateCount} • સામાન્ય: ${activeMonth.normalCount + activeMonth.mildCount}",
                            fontSize = 10.5.sp,
                            color = Stone700,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (activeMonth.meanHb >= 11.0) Emerald50 else Rose50,
                        modifier = Modifier.border(
                            1.dp,
                            if (activeMonth.meanHb >= 11.0) Emerald100 else Rose200,
                            RoundedCornerShape(8.dp)
                        )
                    ) {
                        Text(
                            text = "$formattedMean gm%",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp,
                            color = if (activeMonth.meanHb >= 11.0) Emerald700 else Rose700,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Chart Surface: Fixed Y-Axis (6–14 gm%) + Horizontally Scrollable Non-Overlapping Plot
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Stone50,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Stone200, RoundedCornerShape(14.dp))
        ) {
            if (displayMonths.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "માસિક Hb ટ્રેન્ડ માટે પૂરતો ડેટા ઉપલબ્ધ નથી.",
                        fontSize = 12.sp,
                        color = Stone500
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Fixed Y-Axis Column (14, 12, 11, 10, 8, 6 gm%)
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(chartPlotHeight)
                    ) {
                        yTicks.forEach { tick ->
                            val frac = 1f - ((tick - yMin) / (yMax - yMin))
                            val yOffsetDp = (chartPlotHeight * frac) - 6.dp
                            Text(
                                text = "$tick",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (tick == 11) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 9.5.sp,
                                color = if (tick == 11) Emerald700 else Stone500,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = 4.dp)
                                    .offset(y = yOffsetDp.coerceAtLeast(0.dp))
                            )
                        }
                    }

                    // Scrollable Chart Plot + Aligned X-Axis Month Labels & Counts
                    val totalPlotWidth = colSlotWidth * displayMonths.size.coerceAtLeast(1)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(horizontalScrollState)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(totalPlotWidth)
                                .height(chartPlotHeight)
                        ) {
                            val maxAnemiaBar = remember(displayMonths) {
                                displayMonths.maxOfOrNull { it.severeCount + it.moderateCount }?.coerceAtLeast(4) ?: 4
                            }

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val dashGrid = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                                val dashTarget = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)

                                // Subtle dashed horizontal gridlines at 6, 8, 10, 12, 14
                                listOf(6f, 8f, 10f, 12f, 14f).forEach { tick ->
                                    val y = h * (1f - ((tick - yMin) / (yMax - yMin)))
                                    drawLine(
                                        color = Color(0xFFCBD5E1),
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = 1f,
                                        pathEffect = dashGrid
                                    )
                                }

                                // Highlight vertical column band for selected month
                                val stepX = w / displayMonths.size.coerceAtLeast(1)
                                if (selectedIdx in displayMonths.indices) {
                                    drawRect(
                                        color = Color(0xFF0F766E).copy(alpha = 0.08f),
                                        topLeft = Offset(stepX * selectedIdx, 0f),
                                        size = Size(stepX, h)
                                    )
                                }

                                // WHO 11 gm% dashed target line
                                val targetY = h * (1f - ((11f - yMin) / (yMax - yMin)))
                                drawLine(
                                    color = Color(0xFF15803D),
                                    start = Offset(0f, targetY),
                                    end = Offset(w, targetY),
                                    strokeWidth = 2.5f,
                                    pathEffect = dashTarget
                                )

                                // Anemia case bars + Hb trend line
                                val linePath = Path()
                                displayMonths.forEachIndexed { idx, m ->
                                    val cx = stepX * idx + stepX / 2f
                                    val anemiaCases = m.severeCount + m.moderateCount
                                    if (anemiaCases > 0) {
                                        val barW = (stepX * 0.36f).coerceIn(14f, 34f)
                                        val barH = (anemiaCases.toFloat() / maxAnemiaBar.toFloat()) * (h * 0.48f)
                                        drawRoundRect(
                                            color = if (idx == selectedIdx) Color(0xFFD97706) else Color(0xFFF59E0B).copy(alpha = 0.72f),
                                            topLeft = Offset(cx - barW / 2f, h - barH),
                                            size = Size(barW, barH),
                                            cornerRadius = CornerRadius(6f, 6f)
                                        )
                                    }

                                    val hbClamped = m.meanHb.toFloat().coerceIn(yMin, yMax)
                                    val py = h * (1f - ((hbClamped - yMin) / (yMax - yMin)))
                                    if (idx == 0) linePath.moveTo(cx, py) else linePath.lineTo(cx, py)
                                }

                                drawPath(
                                    path = linePath,
                                    color = Color(0xFFE11D48),
                                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                                )

                                // Data point circles with active selection halo
                                displayMonths.forEachIndexed { idx, m ->
                                    val cx = stepX * idx + stepX / 2f
                                    val hbClamped = m.meanHb.toFloat().coerceIn(yMin, yMax)
                                    val py = h * (1f - ((hbClamped - yMin) / (yMax - yMin)))
                                    if (idx == selectedIdx) {
                                        drawCircle(
                                            color = Color(0xFFE11D48).copy(alpha = 0.2f),
                                            radius = 15f,
                                            center = Offset(cx, py)
                                        )
                                    }
                                    drawCircle(
                                        color = Color.White,
                                        radius = if (idx == selectedIdx) 9f else 7f,
                                        center = Offset(cx, py)
                                    )
                                    drawCircle(
                                        color = Color(0xFFE11D48),
                                        radius = if (idx == selectedIdx) 6f else 4.5f,
                                        center = Offset(cx, py)
                                    )
                                }
                            }

                            // Invisible tap targets aligned over each month column
                            Row(modifier = Modifier.fillMaxSize()) {
                                displayMonths.forEachIndexed { idx, _ ->
                                    Box(
                                        modifier = Modifier
                                            .width(colSlotWidth)
                                            .fillMaxHeight()
                                            .clickable { selectedIdx = idx }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Structured X-Axis Month Labels ("May '26") + Case Count ("(2)") right underneath
                        Row(modifier = Modifier.width(totalPlotWidth)) {
                            displayMonths.forEachIndexed { idx, m ->
                                val isSelected = idx == selectedIdx
                                Column(
                                    modifier = Modifier
                                        .width(colSlotWidth)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) Rose50 else Color.Transparent)
                                        .clickable { selectedIdx = idx }
                                        .padding(vertical = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = formatShortMonthLabel(m.monthLabel),
                                        fontSize = 9.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                        color = if (isSelected) Rose800 else Stone700,
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "(${m.count})",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 8.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Rose700 else Stone500,
                                        maxLines = 1,
                                        softWrap = false,
                                        textAlign = TextAlign.Center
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
private fun GestationalHbScatterView(
    profiles: List<WomanHbProfile>,
    onSelectWoman: (CalculatedWomanData) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(1, 2, 3).forEach { trim ->
            val items = profiles.filter { it.record.trimester == trim }
            val avg = if (items.isNotEmpty()) ((items.sumOf { it.hb } / items.size) * 10.0).roundToInt() / 10.0 else 11.2
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Trimester $trim (${items.size} સગર્ભા બહેનો)", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Stone900)
                        Text(
                            "ગંભીર: ${items.count { it.category == "severe" }} • મધ્યમ: ${items.count { it.category == "moderate" }}",
                            fontSize = 11.5.sp,
                            color = Stone600
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = Rose50) {
                        Text(
                            text = "સરેરાશ $avg gm%",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.5.sp,
                            color = Rose800,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IndividualMotherHbTrackerView(
    profiles: List<WomanHbProfile>,
    selectedId: String,
    onSelectId: (String) -> Unit
) {
    val activeProfile = profiles.find { it.record.id == selectedId } ?: profiles.firstOrNull()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            profiles.take(15).forEach { p ->
                val active = p.record.id == activeProfile?.record?.id
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) Rose700 else Stone100,
                    modifier = Modifier.clickable { onSelectId(p.record.id) }
                ) {
                    Text(
                        text = "${p.record.name} (${p.hb} gm%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else Stone800,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        activeProfile?.let { prof ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${prof.record.name} (${prof.record.id})", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Stone900)
                    Text(prof.categoryLabelGu, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Rose700)
                    prof.visits.forEach { v ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${v.label} (${v.dateStr})", fontSize = 12.sp, color = Stone700)
                            Text("${v.hb} gm%", fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, color = Teal800)
                        }
                    }
                    HorizontalDivider(color = Stone200)
                    Text("IFA ભલામણ: ${prof.ifaRecommendationGu}", fontSize = 11.5.sp, color = Stone700)
                }
            }
        }
    }
}

@Composable
private fun HbCaseMonitorListView(
    profiles: List<WomanHbProfile>,
    onSelectWoman: (CalculatedWomanData) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        profiles.take(15).forEach { p ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Stone50,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                    .clickable { onSelectWoman(p.record) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${p.record.name} (${p.record.id})", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Stone900)
                        Text(p.clinicalActionGu, fontSize = 11.sp, color = Stone600)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when (p.category) {
                            "severe" -> Rose100
                            "moderate" -> Amber100
                            else -> Emerald50
                        }
                    ) {
                        Text(
                            text = "${p.hb} gm%",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = when (p.category) {
                                "severe" -> Rose800
                                "moderate" -> Amber800
                                else -> Emerald700
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
