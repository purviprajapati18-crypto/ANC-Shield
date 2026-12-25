package com.gp.ancshield.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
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
import com.gp.ancshield.ui.theme.Violet50
import com.gp.ancshield.ui.theme.Violet700
import kotlin.math.abs
import kotlin.math.roundToInt

data class FetalWeekStage(
    val week: Int,
    val titleGu: String,
    val sizeComparisonGu: String,
    val lengthCm: String,
    val weightGrams: Int,
    val weightDisplay: String,
    val fetalMilestoneGu: String,
    val maternalCareGu: String,
    val ancTag: String? = null
)

object GestationalStageCatalog {
    val milestones = listOf(
        FetalWeekStage(
            week = 6,
            titleGu = "૬ અઠવાડિયા (પ્રારંભિક ગર્ભ)",
            sizeComparisonGu = "વટાણાના દાણા જેટલું (Sweet Pea)",
            lengthCm = "0.6 cm",
            weightGrams = 1,
            weightDisplay = "~1 g",
            fetalMilestoneGu = "ગર્ભના હૃદયના ધબકારા (Fetal Heartbeat ~110 bpm) અને ન્યુરલ ટ્યુબનો વિકાસ શરૂ થાય છે.",
            maternalCareGu = "રોજ 1 ફોલિક એસિડ (5 mg / 400 mcg) ગોળી અને વહેલી TeCHO+ નોંધણી.",
            ancTag = "ANC-1 Start"
        ),
        FetalWeekStage(
            week = 10,
            titleGu = "૧૦ અઠવાડિયા (પ્રથમ ત્રિમાસિક)",
            sizeComparisonGu = "સ્ટ્રોબેરી જેટલું (Strawberry)",
            lengthCm = "3.1 cm",
            weightGrams = 4,
            weightDisplay = "4 g",
            fetalMilestoneGu = "હાથ-પગની આંગળીઓ, કાન અને મુખ્ય અંગોનું પ્રાથમિક બંધારણ પૂર્ણ થાય છે.",
            maternalCareGu = "ANC-1 તપાસ, વજન, BP, Hb, HIV, HBsAg, Sickle Cell અને Blood Group ટેસ્ટ.",
            ancTag = "ANC-1 Window"
        ),
        FetalWeekStage(
            week = 12,
            titleGu = "૧૨ અઠવાડિયા (T1 પૂર્ણ)",
            sizeComparisonGu = "લીંબુ જેટલું (Lime)",
            lengthCm = "5.4 cm",
            weightGrams = 14,
            weightDisplay = "14 g",
            fetalMilestoneGu = "કિડની કાર્યરત થાય છે, શિશુના પ્રતિબિંબ (Reflexes) અને હાડકાં મજબૂત બને છે.",
            maternalCareGu = "પ્રથમ ત્રિમાસિક પૂર્ણ • Td-1 રસી અને NT સ્કેન ચકાસણી.",
            ancTag = "ANC-1 End"
        ),
        FetalWeekStage(
            week = 16,
            titleGu = "૧૬ અઠવાડિયા (દ્વિતીય ત્રિમાસિક)",
            sizeComparisonGu = "એવોકાડો / સફરજન જેટલું (Avocado)",
            lengthCm = "11.6 cm",
            weightGrams = 100,
            weightDisplay = "100 g",
            fetalMilestoneGu = "સ્નાયુઓ અને હાડકાંનો ઝડપી વિકાસ, ચહેરાના હાવભાવ અને FHS સ્પષ્ટ સંભળાય છે.",
            maternalCareGu = "IFA (આયર્ન) + કેલ્શિયમ ગોળીઓ નિયમિત શરૂ કરવી અને Albendazole (400mg) ડોઝ.",
            ancTag = "ANC-2 Start"
        ),
        FetalWeekStage(
            week = 20,
            titleGu = "૨૦ અઠવાડિયા (મધ્ય સગર્ભાવસ્થા)",
            sizeComparisonGu = "કેળા જેટલું (Banana)",
            lengthCm = "25.0 cm",
            weightGrams = 300,
            weightDisplay = "300 g",
            fetalMilestoneGu = "માતાને શિશુનું પ્રથમ હલનચલન (Quickening) અનુભવાય છે • શ્રવણ શક્તિ વિકસે છે.",
            maternalCareGu = "ANC-2 તપાસ અને સોનોગ્રાફી એનોમલી સ્કેન (TIFFA Scan) ફરજિયાત.",
            ancTag = "ANC-2 Peak"
        ),
        FetalWeekStage(
            week = 24,
            titleGu = "૨૪ અઠવાડિયા (ઝડપી વૃદ્ધિ)",
            sizeComparisonGu = "મકાઈના ડોડા જેટલું (Ear of Corn)",
            lengthCm = "30.0 cm",
            weightGrams = 600,
            weightDisplay = "600 g",
            fetalMilestoneGu = "ફેફસાંમાં સર્ફેક્ટન્ટ બનવાની શરૂઆત, ઊંઘ અને જાગવાનું ચક્ર નિયમિત બને છે.",
            maternalCareGu = "GDM (ડાયાબિટીસ) સ્ક્રિનિંગ અને Hb પુનઃતપાસ (એનિમિયા હોય તો ડબલ IFA).",
            ancTag = "ANC-2 Window"
        ),
        FetalWeekStage(
            week = 28,
            titleGu = "૨૮ અઠવાડિયા (તૃતીય ત્રિમાસિક શરૂ)",
            sizeComparisonGu = "રીંગણ જેટલું (Eggplant)",
            lengthCm = "37.6 cm",
            weightGrams = 1000,
            weightDisplay = "1.0 kg",
            fetalMilestoneGu = "શિશુ આંખો ખોલી-બંધ કરી શકે છે, મગજનો ઝડપી વિકાસ અને વજન ૧ કિલો થાય છે.",
            maternalCareGu = "ANC-3 વિન્ડો શરૂ • પ્રી-એક્લેમ્પસિયા માટે BP અને પેશાબમાં આલ્બ્યુમિન તપાસ.",
            ancTag = "ANC-3 Start"
        ),
        FetalWeekStage(
            week = 32,
            titleGu = "૩૨ અઠવાડિયા (ANC-3 તપાસ)",
            sizeComparisonGu = "નાળિયેર જેટલું (Coconut)",
            lengthCm = "42.4 cm",
            weightGrams = 1700,
            weightDisplay = "1.7 kg",
            fetalMilestoneGu = "ત્વચા નીચે ચરબીનું સ્તર જામે છે, ફેફસાં સિવાયના તમામ અંગો પરિપક્વ બને છે.",
            maternalCareGu = "ANC-3 પૂર્ણ કરવી, ગર્ભની સ્થિતિ (Cephalic/Breech) અને ગંભીર એનિમિયા ફોલો-અપ.",
            ancTag = "ANC-3 Peak"
        ),
        FetalWeekStage(
            week = 36,
            titleGu = "૩૬ અઠવાડિયા (ANC-4 તપાસ)",
            sizeComparisonGu = "પપૈયા જેટલું (Papaya)",
            lengthCm = "47.4 cm",
            weightGrams = 2600,
            weightDisplay = "2.6 kg",
            fetalMilestoneGu = "શિશુ પ્રસૂતિ માટે પેલ્વિસ તરફ નીચે ઉતરે છે (Lightening / Engagement).",
            maternalCareGu = "ANC-4 તપાસ • સંસ્થાકીય પ્રસૂતિ સ્થળ (PHC/CHC), 108 અને નમોશ્રી યોજના તૈયારી.",
            ancTag = "ANC-4 Start"
        ),
        FetalWeekStage(
            week = 40,
            titleGu = "૪૦ અઠવાડિયા (સંપૂર્ણ સમય - EDD)",
            sizeComparisonGu = "તરબૂચ જેટલું (Full Term Baby)",
            lengthCm = "51.2 cm",
            weightGrams = 3400,
            weightDisplay = "3.4 kg",
            fetalMilestoneGu = "સંપૂર્ણ પરિપક્વ શિશુ (Full Term) — જન્મ સમયે રડવા અને સ્તનપાન માટે તૈયાર!",
            maternalCareGu = "સુરક્ષિત સંસ્થાકીય પ્રસૂતિ, જન્મ સમયે BCG/OPV-0/Hep-B રસી અને કાંગારૂ મધર કેર.",
            ancTag = "EDD (40w)"
        )
    )

    fun stageForWeek(week: Int): FetalWeekStage {
        val clamped = week.coerceIn(4, 40)
        return milestones.minByOrNull { abs(it.week - clamped) } ?: milestones.first()
    }

    fun interpolateWeightGrams(week: Int, day: Int = 0): Int {
        val exactW = (week + day / 7.0).coerceIn(4.0, 40.0)
        return when {
            exactW <= 8 -> (exactW * 0.5).roundToInt().coerceAtLeast(1)
            exactW <= 12 -> (2 + (exactW - 8) * 3.5).roundToInt()
            exactW <= 16 -> (16 + (exactW - 12) * 21.0).roundToInt()
            exactW <= 20 -> (100 + (exactW - 16) * 50.0).roundToInt()
            exactW <= 24 -> (300 + (exactW - 20) * 75.0).roundToInt()
            exactW <= 28 -> (600 + (exactW - 24) * 100.0).roundToInt()
            exactW <= 32 -> (1000 + (exactW - 28) * 175.0).roundToInt()
            exactW <= 36 -> (1700 + (exactW - 32) * 225.0).roundToInt()
            else -> (2600 + (exactW - 36) * 200.0).roundToInt()
        }
    }

    fun interpolateLengthCm(week: Int, day: Int = 0): String {
        val exactW = (week + day / 7.0).coerceIn(4.0, 40.0)
        val cm = when {
            exactW <= 12 -> 0.4 + (exactW - 4) * 0.65
            exactW <= 20 -> 5.6 + (exactW - 12) * 2.4
            exactW <= 30 -> 24.8 + (exactW - 20) * 1.5
            else -> 39.8 + (exactW - 30) * 1.14
        }
        return String.format("%.1f cm", cm)
    }
}

/**
 * Full Interactive Dynamic Graphical Gestational Growth Timeline
 * displayed inside the Vigat (વિગત) modal for each pregnant woman.
 */
@Composable
fun DynamicGestationalGrowthTimeline(
    woman: CalculatedWomanData,
    onQuickRecordAnc: (Int) -> Unit,
    onOpenReferralSlip: (() -> Unit)? = null
) {
    val currentWeek = woman.gestationalWeeks.coerceIn(1, 40)
    val currentDays = woman.gestationalDays.coerceIn(0, 6)
    val totalDaysPassed = (currentWeek * 7 + currentDays).coerceIn(1, 280)
    val daysRemaining = (280 - totalDaysPassed).coerceAtLeast(0)
    val progressPct = ((totalDaysPassed / 280f) * 100f).roundToInt().coerceIn(1, 100)

    var selectedMilestoneWeek by remember(woman.id) {
        mutableIntStateOf(GestationalStageCatalog.stageForWeek(currentWeek).week)
    }
    val activeStage = remember(selectedMilestoneWeek) {
        GestationalStageCatalog.stageForWeek(selectedMilestoneWeek)
    }
    val isViewingCurrentWeek = activeStage.week == GestationalStageCatalog.stageForWeek(currentWeek).week

    val liveWeightGrams = remember(currentWeek, currentDays) {
        GestationalStageCatalog.interpolateWeightGrams(currentWeek, currentDays)
    }
    val liveLengthCm = remember(currentWeek, currentDays) {
        GestationalStageCatalog.interpolateLengthCm(currentWeek, currentDays)
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (totalDaysPassed / 280f).coerceIn(0.03f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "gestProgress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "timelinePulse")
    val pulseRadius by pulseTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseRadius"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Dynamic Hero Gestational Growth & Fetal Bio-Metrics Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = if (woman.isCriticalHb) {
                                listOf(Color(0xFF881337), Rose700, Color(0xFF9F1239))
                            } else {
                                listOf(Teal900, Teal800, Color(0xFF047857))
                            }
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Header row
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
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoGraph,
                                    contentDescription = null,
                                    tint = Color(0xFFFEF08A),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "ડાયનેમિક ગર્ભ વૃદ્ધિ અને ANC ટાઈમલાઈન",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Live Gestational Growth Curve & Fetal Biometrics",
                                    fontSize = 10.5.sp,
                                    color = Teal100
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0xFFFEF08A)
                        ) {
                            Text(
                                text = "$progressPct% પૂર્ણ",
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = Color(0xFF854D0E),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 4 Live Bio-Metric Mini Cards (GA, Fetal Weight, Fetal Length, Remaining Days)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BioMetricGlassBox(
                            modifier = Modifier.weight(1f),
                            label = "ગર્ભ ઉંમર (GA)",
                            value = "${currentWeek}w ${currentDays}d",
                            sub = "ત્રિમાસિક T${woman.trimester}",
                            accent = Color(0xFF5EEAD4)
                        )
                        BioMetricGlassBox(
                            modifier = Modifier.weight(1f),
                            label = "અંદાજિત વજન",
                            value = if (liveWeightGrams >= 1000) String.format("%.2f kg", liveWeightGrams / 1000f) else "$liveWeightGrams g",
                            sub = "Fetal EFW",
                            accent = Color(0xFFFDE047)
                        )
                        BioMetricGlassBox(
                            modifier = Modifier.weight(1f),
                            label = "શિશુ લંબાઈ",
                            value = liveLengthCm,
                            sub = "Crown-Heel",
                            accent = Color(0xFF93C5FD)
                        )
                        BioMetricGlassBox(
                            modifier = Modifier.weight(1f),
                            label = "બાકી દિવસો",
                            value = "$daysRemaining દિ.",
                            sub = "EDD: ${woman.edd.take(6)}",
                            accent = Color(0xFFFDA4AF)
                        )
                    }

                    //Segmented 3-Trimester Multi-Color Progress Bar
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "LMP: ${woman.lmp} (Day $totalDaysPassed / 280)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Teal100
                            )
                            Text(
                                text = "EDD: ${woman.edd}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFEF08A)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color.White.copy(alpha = 0.18f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedProgress)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF2DD4BF),
                                                Color(0xFF38BDF8),
                                                Color(0xFFFACC15),
                                                Color(0xFFFB7185)
                                            )
                                        )
                                    )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0w (LMP)", fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.8f))
                            Text("12w (T1 પૂર્ણ)", fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.8f))
                            Text("28w (T2 પૂર્ણ)", fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.8f))
                            Text("40w (પ્રસૂતિ)", fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }

        // 2. Interactive Graphical Fetal Growth Curve & ANC Window Canvas Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Teal200, RoundedCornerShape(20.dp))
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
                            text = "ગ્રાફિકલ ગર્ભ વૃદ્ધિ વક્ર અને 4-ANC વિન્ડો ચાર્ટ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Stone900
                        )
                        Text(
                            text = "0 થી 40 અઠવાડિયાનો S-Curve વૃદ્ધિ ગ્રાફ • ANC તપાસ બિંદુઓ સાથે",
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                    if (!isViewingCurrentWeek) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Teal50,
                            modifier = Modifier
                                .border(1.dp, Teal200, RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedMilestoneWeek = GestationalStageCatalog.stageForWeek(currentWeek).week
                                }
                        ) {
                            Text(
                                text = "હાલનું ${currentWeek}w જુઓ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = Teal800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Legend Row for ANC Nodes on Graph
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GraphLegendDot(color = Emerald600, label = "ANC પૂર્ણ (Done)")
                    GraphLegendDot(color = Amber500, label = "હાલમાં ચાલુ (Active)")
                    GraphLegendDot(color = Rose600, label = "ચૂકી ગયેલ (Missed)")
                    GraphLegendDot(color = Blue600, label = "ભાવિ / આગામી")
                    GraphLegendDot(color = Indigo600, label = "હાલની ગર્ભ ઉંમર (${currentWeek}w)")
                }

                // Graphical Canvas S-Curve + Trimester Bands + 4 ANC Nodes + Current Week Marker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Stone200, RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    val ancSlots = listOf(
                        Triple(8f, "ANC 1", woman.anc1Slot),
                        Triple(20f, "ANC 2", woman.anc2Slot),
                        Triple(31f, "ANC 3", woman.anc3Slot),
                        Triple(38f, "ANC 4", woman.anc4Slot)
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val leftPad = 14f
                        val rightPad = 14f
                        val topPad = 18f
                        val bottomPad = 24f
                        val chartW = (w - leftPad - rightPad).coerceAtLeast(1f)
                        val chartH = (h - topPad - bottomPad).coerceAtLeast(1f)

                        fun weekToX(wk: Float): Float =
                            leftPad + (wk.coerceIn(0f, 40f) / 40f) * chartW

                        // Normalized S-curve height for fetal growth (0..1)
                        fun weekToGrowthFraction(wk: Float): Float {
                            val t = (wk.coerceIn(0f, 40f) / 40f)
                            // Smooth logistic / polynomial S-curve
                            return (t * t * (3f - 2f * t)).coerceIn(0.02f, 0.98f)
                        }

                        fun weekToY(wk: Float): Float =
                            topPad + chartH * (1f - weekToGrowthFraction(wk))

                        // 1. Trimester Background Zones (T1: 0-12w, T2: 12-28w, T3: 28-40w)
                        val x0 = weekToX(0f)
                        val x12 = weekToX(12f)
                        val x28 = weekToX(28f)
                        val x40 = weekToX(40f)

                        drawRoundRect(
                            color = Color(0x2214B8A6),
                            topLeft = Offset(x0, topPad),
                            size = Size(x12 - x0, chartH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRoundRect(
                            color = Color(0x220EA5E9),
                            topLeft = Offset(x12, topPad),
                            size = Size(x28 - x12, chartH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        drawRoundRect(
                            color = Color(0x226366F1),
                            topLeft = Offset(x28, topPad),
                            size = Size(x40 - x28, chartH),
                            cornerRadius = CornerRadius(6f, 6f)
                        )

                        // Horizontal grid lines
                        listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                            val gy = topPad + chartH * frac
                            drawLine(
                                color = Color(0xFFE2E8F0),
                                start = Offset(leftPad, gy),
                                end = Offset(leftPad + chartW, gy),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )
                        }

                        // 2. Full 40-Week Expected Growth Curve (Dashed Guide Line)
                        val fullCurvePath = Path()
                        val fullAreaPath = Path()
                        for (i in 0..40) {
                            val wf = i.toFloat()
                            val px = weekToX(wf)
                            val py = weekToY(wf)
                            if (i == 0) {
                                fullCurvePath.moveTo(px, py)
                                fullAreaPath.moveTo(px, topPad + chartH)
                                fullAreaPath.lineTo(px, py)
                            } else {
                                fullCurvePath.lineTo(px, py)
                                fullAreaPath.lineTo(px, py)
                            }
                        }
                        fullAreaPath.lineTo(weekToX(40f), topPad + chartH)
                        fullAreaPath.close()

                        drawPath(
                            path = fullAreaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x280D9488), Color(0x050D9488)),
                                startY = topPad,
                                endY = topPad + chartH
                            )
                        )
                        drawPath(
                            path = fullCurvePath,
                            color = Color(0xFF94A3B8),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        )

                        // 3. Active Completed Growth Curve up to Mother's Current Week
                        val currentWkFloat = (currentWeek + currentDays / 7f).coerceIn(1f, 40f)
                        val activePath = Path()
                        val activeFillPath = Path()
                        val steps = 32
                        for (s in 0..steps) {
                            val wf = (currentWkFloat * s) / steps
                            val px = weekToX(wf)
                            val py = weekToY(wf)
                            if (s == 0) {
                                activePath.moveTo(px, py)
                                activeFillPath.moveTo(px, topPad + chartH)
                                activeFillPath.lineTo(px, py)
                            } else {
                                activePath.lineTo(px, py)
                                activeFillPath.lineTo(px, py)
                            }
                        }
                        activeFillPath.lineTo(weekToX(currentWkFloat), topPad + chartH)
                        activeFillPath.close()

                        drawPath(
                            path = activeFillPath,
                            brush = Brush.verticalGradient(
                                colors = if (woman.isCriticalHb) {
                                    listOf(Color(0x55E11D48), Color(0x08E11D48))
                                } else {
                                    listOf(Color(0x550D9488), Color(0x0810B981))
                                },
                                startY = topPad,
                                endY = topPad + chartH
                            )
                        )
                        drawPath(
                            path = activePath,
                            brush = Brush.horizontalGradient(
                                colors = if (woman.isCriticalHb) {
                                    listOf(Teal600, Rose600)
                                } else {
                                    listOf(Teal600, Emerald600, Indigo600)
                                }
                            ),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // 4. Plot 4 ANC Milestone Nodes on the Growth Curve
                        ancSlots.forEach { (ancWk, _, slotInfo) ->
                            val ax = weekToX(ancWk)
                            val ay = weekToY(ancWk)
                            val nodeColor = when (slotInfo.slot) {
                                VisitSlotType.DONE -> Color(0xFF10B981)
                                VisitSlotType.VISIT_TIME -> Color(0xFFF59E0B)
                                VisitSlotType.MISSED -> Color(0xFFE11D48)
                                VisitSlotType.UPCOMING_3DAYS -> Color(0xFF2563EB)
                                VisitSlotType.FUTURE -> Color(0xFF64748B)
                            }
                            // Vertical stem
                            drawLine(
                                color = nodeColor.copy(alpha = 0.45f),
                                start = Offset(ax, ay),
                                end = Offset(ax, topPad + chartH),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 7.dp.toPx(),
                                center = Offset(ax, ay)
                            )
                            drawCircle(
                                color = nodeColor,
                                radius = 5.dp.toPx(),
                                center = Offset(ax, ay)
                            )
                        }

                        // 5. Selected Milestone Indicator Ring
                        val selX = weekToX(activeStage.week.toFloat())
                        val selY = weekToY(activeStage.week.toFloat())
                        drawCircle(
                            color = Purple600.copy(alpha = 0.25f),
                            radius = 11.dp.toPx(),
                            center = Offset(selX, selY)
                        )

                        // 6. Mother's Current Week Pulsing Beacon
                        val curX = weekToX(currentWkFloat)
                        val curY = weekToY(currentWkFloat)
                        drawLine(
                            color = Indigo600.copy(alpha = 0.7f),
                            start = Offset(curX, topPad),
                            end = Offset(curX, topPad + chartH),
                            strokeWidth = 1.8.dp.toPx()
                        )
                        drawCircle(
                            color = (if (woman.isCriticalHb) Rose600 else Indigo600).copy(alpha = 0.28f),
                            radius = (11.dp.toPx() * pulseRadius),
                            center = Offset(curX, curY)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 7.5.dp.toPx(),
                            center = Offset(curX, curY)
                        )
                        drawCircle(
                            color = if (woman.isCriticalHb) Rose600 else Indigo600,
                            radius = 5.5.dp.toPx(),
                            center = Offset(curX, curY)
                        )
                    }

                    // Overlay Trimester Labels at Top of Graph
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("T1 (1-12w)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Teal800)
                        Text("T2 (13-28w) • ANC-2", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Blue700)
                        Text("T3 (29-40w) • ANC-3/4", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Indigo600)
                    }

                    // Overlay X-Axis Week Labels at Bottom of Graph
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0w", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Stone600)
                        Text("ANC-1 (8w)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Teal700)
                        Text("ANC-2 (20w)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Blue700)
                        Text("ANC-3 (31w)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Amber800)
                        Text("ANC-4 (38w)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Indigo600)
                    }
                }

                // Interactive Week Milestone Selector Pills
                Text(
                    text = "અઠવાડિયા મુજબ ગર્ભ વિકાસ જોવા અહીં ક્લિક કરો (Interactive Week Explorer):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Stone600
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GestationalStageCatalog.milestones.forEach { stage ->
                        val isSelected = stage.week == activeStage.week
                        val isCurrentMotherStage = stage.week == GestationalStageCatalog.stageForWeek(currentWeek).week
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isSelected -> Teal700
                                isCurrentMotherStage -> Indigo600.copy(alpha = 0.12f)
                                else -> Stone100
                            },
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        isSelected -> Teal700
                                        isCurrentMotherStage -> Indigo600
                                        else -> Stone200
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedMilestoneWeek = stage.week }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${stage.week}w" + (if (isCurrentMotherStage) " ★" else ""),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else if (isCurrentMotherStage) Indigo600 else Stone800
                                )
                                Text(
                                    text = stage.weightDisplay,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Teal100 else Stone500
                                )
                            }
                        }
                    }
                }

                // Selected Stage Fetal & Maternal Clinical Insight Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Teal50.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Teal200, RoundedCornerShape(16.dp))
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Teal700),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChildCare,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = activeStage.titleGu,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        color = Teal900
                                    )
                                    Text(
                                        text = "કદ: ${activeStage.sizeComparisonGu} • લંબાઈ: ${activeStage.lengthCm} • વજન: ${activeStage.weightDisplay}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Teal700
                                    )
                                }
                            }

                            activeStage.ancTag?.let { tag ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Amber100
                                ) {
                                    Text(
                                        text = tag,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        color = Amber800,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "👶 શિશુનો વિકાસ: ${activeStage.fetalMilestoneGu}",
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = Stone800,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "🩺 માતાની કાળજી & TeCHO+ તપાસ: ${activeStage.maternalCareGu}",
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = Teal800,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Connected 4-ANC Clinical Journey Stepper Cards
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Stone200, RoundedCornerShape(20.dp))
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = null,
                            tint = Teal700,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "4-ANC સત્તાવાર વિઝિટ ટાઈમલાઈન (TeCHO+ Journey)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Stone900
                        )
                    }
                }

                val journeySteps = listOf(
                    AncJourneyStepSpec(
                        ancNum = 1,
                        titleGu = "ANC 1 (પ્રથમ તપાસ • ≤12 અઠવાડિયા)",
                        clinicalChecklistGu = "વહેલી નોંધણી, ફોલિક એસિડ, વજન, BP, Hb, HIV, HBsAg, Sickle Cell, BgRh",
                        slotInfo = woman.anc1Slot,
                        recordedDate = woman.techoDate1
                    ),
                    AncJourneyStepSpec(
                        ancNum = 2,
                        titleGu = "ANC 2 (બીજી તપાસ • 14–26 અઠવાડિયા)",
                        clinicalChecklistGu = "USG એનોમલી સ્કેન, Td-1 / Td-2 રસી, IFA + કેલ્શિયમ ગોળીઓ, ગર્ભ હલનચલન",
                        slotInfo = woman.anc2Slot,
                        recordedDate = woman.techoDate2
                    ),
                    AncJourneyStepSpec(
                        ancNum = 3,
                        titleGu = "ANC 3 (ત્રીજી તપાસ • 28–34 અઠવાડિયા)",
                        clinicalChecklistGu = "એનિમિયા પુનઃતપાસ (Hb), BP/Albumin પ્રી-એક્લેમ્પસિયા સ્ક્રિનિંગ, ગર્ભ વૃદ્ધિ",
                        slotInfo = woman.anc3Slot,
                        recordedDate = woman.techoDate3
                    ),
                    AncJourneyStepSpec(
                        ancNum = 4,
                        titleGu = "ANC 4 (ચોથી તપાસ • 36–40 અઠવાડિયા)",
                        clinicalChecklistGu = "પ્રસૂતિ સ્થળ પ્લાનિંગ (PHC/CHC), 108 એમ્બ્યુલન્સ, નમોશ્રી યોજના, ખતરાના ચિહ્નો",
                        slotInfo = woman.anc4Slot,
                        recordedDate = woman.techoDate4
                    )
                )

                journeySteps.forEachIndexed { idx, step ->
                    ConnectedAncStepCard(
                        step = step,
                        isLast = idx == journeySteps.lastIndex,
                        onQuickRecord = { onQuickRecordAnc(step.ancNum) }
                    )
                }
            }
        }

        // 4. Visual Digital Mamta Card (Registration, ANC 1-4, Td-1/2, Anomaly Scan, IFA/Ca, EDD)
        DigitalMamtaCardTimelineSection(
            woman = woman,
            onQuickRecordAnc = onQuickRecordAnc,
            onOpenReferralSlip = onOpenReferralSlip
        )

        // 5. Mini Trend Chart of Hemoglobin (Hb), Weight, and Blood Pressure across visits
        MaternalVitalsMiniTrendChartCard(
            woman = woman
        )
    }
}

private data class AncJourneyStepSpec(
    val ancNum: Int,
    val titleGu: String,
    val clinicalChecklistGu: String,
    val slotInfo: VisitSlotInfo,
    val recordedDate: String
)

@Composable
private fun ConnectedAncStepCard(
    step: AncJourneyStepSpec,
    isLast: Boolean,
    onQuickRecord: () -> Unit
) {
    val slot = step.slotInfo.slot
    val (accentColor, cardBg, borderColor, statusText) = when (slot) {
        VisitSlotType.DONE -> NTuple4Color(Emerald600, Emerald50.copy(alpha = 0.55f), Emerald100, "✓ પૂર્ણ (${step.recordedDate})")
        VisitSlotType.VISIT_TIME -> NTuple4Color(Amber600, Amber50.copy(alpha = 0.7f), Amber100, "● હાલમાં ચાલુ (${step.slotInfo.label})")
        VisitSlotType.MISSED -> NTuple4Color(Rose600, Rose50.copy(alpha = 0.65f), Rose200, "⚠ ચૂકી ગયેલ (${abs(step.slotInfo.daysDiff)} દિ. વિત્યા)")
        VisitSlotType.UPCOMING_3DAYS -> NTuple4Color(Blue600, Blue50.copy(alpha = 0.65f), Blue100, "⏳ ૩ દિવસમાં શરૂ")
        VisitSlotType.FUTURE -> NTuple4Color(Stone500, Stone50, Stone200, "ભાવિ મુલાકાત")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Left timeline node + connector line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${step.ancNum}",
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height(78.dp)
                        .background(accentColor.copy(alpha = 0.35f))
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Right step card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = cardBg,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 8.dp)
                .border(1.dp, borderColor, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = step.titleGu,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp,
                        color = Stone900,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = statusText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = "TeCHO+ વિન્ડો: ${step.slotInfo.windowStart} થી ${step.slotInfo.windowEnd}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Stone700
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = step.clinicalChecklistGu,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        color = Stone600,
                        modifier = Modifier.weight(1f)
                    )

                    if (slot != VisitSlotType.DONE) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (slot == VisitSlotType.MISSED) Rose600 else Teal700,
                            modifier = Modifier.clickable { onQuickRecord() }
                        ) {
                            Text(
                                text = "તારીખ નોંધો",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact Dynamic Gestational Progress & 4-ANC Status Strip
 * embedded directly inside ANC cards for an attractive, professional, dynamic look.
 */
@Composable
fun CompactGestationalProgressStrip(
    woman: CalculatedWomanData,
    onClickVigat: (() -> Unit)? = null
) {
    val totalDaysPassed = (woman.gestationalWeeks * 7 + woman.gestationalDays).coerceIn(1, 280)
    val daysLeft = (280 - totalDaysPassed).coerceAtLeast(0)
    val pct = ((totalDaysPassed / 280f) * 100f).roundToInt().coerceIn(1, 100)
    val estWeightGrams = GestationalStageCatalog.interpolateWeightGrams(woman.gestationalWeeks, woman.gestationalDays)
    val weightStr = if (estWeightGrams >= 1000) String.format("%.2f kg", estWeightGrams / 1000f) else "${estWeightGrams}g"

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Stone50,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(14.dp))
            .let { mod -> if (onClickVigat != null) mod.clickable { onClickVigat() } else mod }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        imageVector = Icons.Default.AutoGraph,
                        contentDescription = null,
                        tint = Teal700,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "ગર્ભ પ્રગતિ: $pct% પૂર્ણ • અંદાજિત વજન: ~$weightStr",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = Stone800
                    )
                }
                Text(
                    text = "બાકી $daysLeft દિવસ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = Teal700
                )
            }

            // Multi-stop dynamic progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Stone200)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((pct / 100f).coerceIn(0.04f, 1f))
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = if (woman.isCriticalHb) {
                                    listOf(Amber500, Rose600)
                                } else {
                                    listOf(Teal600, Emerald600, Indigo600)
                                }
                            )
                        )
                )
            }

            // 4 Mini ANC Status Pills Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniAncStepPill(modifier = Modifier.weight(1f), label = "ANC-1", slotInfo = woman.anc1Slot)
                MiniAncStepPill(modifier = Modifier.weight(1f), label = "ANC-2", slotInfo = woman.anc2Slot)
                MiniAncStepPill(modifier = Modifier.weight(1f), label = "ANC-3", slotInfo = woman.anc3Slot)
                MiniAncStepPill(modifier = Modifier.weight(1f), label = "ANC-4", slotInfo = woman.anc4Slot)
            }
        }
    }
}

@Composable
private fun MiniAncStepPill(
    modifier: Modifier = Modifier,
    label: String,
    slotInfo: VisitSlotInfo
) {
    val (bg, fg, border, symbol) = when (slotInfo.slot) {
        VisitSlotType.DONE -> NTuple4Color(Emerald50, Emerald700, Emerald100, "✓")
        VisitSlotType.VISIT_TIME -> NTuple4Color(Amber50, Amber800, Amber100, "●")
        VisitSlotType.MISSED -> NTuple4Color(Rose50, Rose700, Rose200, "!")
        VisitSlotType.UPCOMING_3DAYS -> NTuple4Color(Blue50, Blue700, Blue100, "⏳")
        VisitSlotType.FUTURE -> NTuple4Color(Color.White, Stone500, Stone200, "○")
    }
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = bg,
        modifier = modifier.border(1.dp, border, RoundedCornerShape(7.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label $symbol",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 9.5.sp,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun BioMetricGlassBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sub: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.13f),
        modifier = modifier.border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = accent,
                maxLines = 1
            )
            Text(
                text = sub,
                fontSize = 8.5.sp,
                color = Color.White.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GraphLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Stone600
        )
    }
}

private data class NTuple4Color(
    val c1: Color,
    val c2: Color,
    val c3: Color,
    val text: String
)
