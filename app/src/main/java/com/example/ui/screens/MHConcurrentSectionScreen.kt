package com.gp.ancshield.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.R
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.MHMetrics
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
import com.gp.ancshield.ui.theme.Purple600
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose200
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose500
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
import com.gp.ancshield.ui.theme.Violet100
import com.gp.ancshield.ui.theme.Violet50
import com.gp.ancshield.ui.theme.Violet600
import com.gp.ancshield.ui.theme.Violet700
import kotlin.math.roundToInt

@Composable
fun MHConcurrentSectionScreen(
    metrics: MHMetrics,
    records: List<CalculatedWomanData>,
    onFilterClick: (String) -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit,
    onOpenMonthlySummary: () -> Unit,
    onExportCompartmentCsv: (List<CalculatedWomanData>, String) -> Unit,
    onExportCompartmentPdf: (List<CalculatedWomanData>, String) -> Unit
) {
    val total = metrics.totalRegistered.coerceAtLeast(1)
    val hrpPct = ((metrics.highRiskCount.toDouble() / total) * 100.0).roundToInt()
    val anc4Pct = ((metrics.anc4Done.toDouble() / total) * 100.0).roundToInt()

    val severeList = remember(records) { records.filter { it.isCriticalHb } }
    val moderateList = remember(records) {
        records.filter { it.moderateHb.isNotBlank() && it.moderateHb != "-" && !it.isCriticalHb }
    }
    val hbUnder11Count = remember(records, severeList, moderateList) {
        records.count { w ->
            w.isCriticalHb ||
                (w.moderateHb.isNotBlank() && w.moderateHb != "-") ||
                (w.hbLevel != null && w.hbLevel!! in 1.0..10.9)
        }.coerceAtLeast(severeList.size + moderateList.size)
    }

    val deliveredOrTermCount = remember(records) {
        records.count { it.isOverdueEdd || it.gestationalWeeks >= 40 || it.anc4Status.equals("Done", true) }
    }
    val activeOngoingCount = (metrics.totalRegistered - deliveredOrTermCount).coerceAtLeast(0)

    val youngMothers = remember(records) { records.filter { it.age < 19 } }
    val advancedAgeMothers = remember(records) { records.filter { it.age >= 35 } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone50),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Executive Clinical Header + Single Consolidated "Generate Monthly MH Report (PDF)" Action Button
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Teal50)
                                .border(1.5.dp, Teal200, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.anc_shield_app_icon),
                                contentDescription = "ANC Shield Emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Teal50,
                                    modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(99.dp))
                                ) {
                                    Text(
                                        text = com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir"),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        color = Teal800,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "TeCHO+ MH Monitor",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Stone500
                                )
                            }
                            Text(
                                text = "મેટર્નલ હેલ્થ એક્ઝિક્યુટિવ ડેશબોર્ડ",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = Stone900
                            )
                        }
                    }

                    // Single Consolidated Top Report Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                onExportCompartmentPdf(records, "Monthly_MH_Report_${com.gp.ancshield.domain.AamProfileContext.fileSlug()}")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal700,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("generate_monthly_mh_pdf_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Generate Monthly MH Report (PDF)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Teal50,
                            modifier = Modifier
                                .border(1.dp, Teal200, RoundedCornerShape(14.dp))
                                .clickable { onOpenMonthlySummary() }
                                .testTag("open_monthly_summary_review_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = "Monthly Action Plan",
                                    tint = Teal800,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "સમીક્ષા",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = Teal800
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Hero KPI 2x2 Bento Grid (Soft Tinted Surfaces, Bold Typography & Trend Indicators)
        item {
            HeroKpiBentoGrid(
                totalRegistered = metrics.totalRegistered,
                activeOngoingCount = activeOngoingCount,
                deliveredOrTermCount = deliveredOrTermCount,
                highRiskCount = metrics.highRiskCount,
                hrpPct = hrpPct,
                hbUnder11Count = hbUnder11Count,
                severeAnemiaCount = severeList.size,
                anc4Done = metrics.anc4Done,
                anc4Pct = anc4Pct,
                onFilterClick = onFilterClick
            )
        }

        // 3. Interactive Visual Chart 1: Trimester Distribution (Stacked Progress Bar + Interactive Donut Chart + Expandable Mothers List)
        item {
            TrimesterDistributionInteractiveChartCard(
                records = records,
                onFilterClick = onFilterClick,
                onSelectWoman = onSelectWoman
            )
        }

        // 4. Interactive Visual Chart 2: High-Risk Factor Breakdown Bar Chart (Anemia, PIH, Age <19/>35, Previous CS, Short Stature)
        item {
            HighRiskFactorBreakdownChartCard(
                records = records,
                onFilterClick = onFilterClick,
                onSelectWoman = onSelectWoman
            )
        }

        // 5. ANC તપાસ પ્રગતિ (ANC Visit Coverage) Card (Clean without mini PDF buttons)
        item {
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = Teal700, modifier = Modifier.size(20.dp))
                            Text(
                                text = "ANC તપાસ પ્રગતિ (ANC Visit Coverage)",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.5.sp,
                                color = Stone900
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Teal50,
                            modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(99.dp))
                        ) {
                            Text(
                                text = "કુલ ${metrics.totalRegistered} સગર્ભા",
                                fontSize = 11.sp,
                                color = Teal800,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    AncCoverageBarRow(
                        label = "ANC 1 (પ્રથમ તપાસ - 12 અઠવાડિયા અંદર)",
                        done = metrics.anc1Done,
                        total = metrics.totalRegistered,
                        color = Teal600
                    )
                    AncCoverageBarRow(
                        label = "ANC 2 (બીજી તપાસ - 14 થી 26 અઠવાડિયા)",
                        done = metrics.anc2Done,
                        total = metrics.totalRegistered,
                        color = Blue600
                    )
                    AncCoverageBarRow(
                        label = "ANC 3 (ત્રીજી તપાસ - 28 થી 34 અઠવાડિયા)",
                        done = metrics.anc3Done,
                        total = metrics.totalRegistered,
                        color = Violet600
                    )
                    AncCoverageBarRow(
                        label = "ANC 4 (ચોથી તપાસ - 36 અઠવાડિયા થી EDD)",
                        done = metrics.anc4Done,
                        total = metrics.totalRegistered,
                        color = Emerald600
                    )

                    // 3 Colored Status Action Rows below ANC bars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AncStatusCompactChip(
                            modifier = Modifier.weight(1f),
                            titleGu = "ચૂકી ગયેલ",
                            subtitleGu = "તાત્કાલિક વિઝિટ",
                            count = metrics.ancMissedCount,
                            bgColor = Rose50,
                            borderColor = Rose200,
                            accentColor = Rose700,
                            icon = Icons.Default.ErrorOutline,
                            onClick = { onFilterClick("missed") }
                        )
                        AncStatusCompactChip(
                            modifier = Modifier.weight(1f),
                            titleGu = "હાલમાં ચાલુ",
                            subtitleGu = "સક્રિય વિન્ડો",
                            count = metrics.ancVisitTimeNow,
                            bgColor = Amber50,
                            borderColor = Amber100,
                            accentColor = Amber800,
                            icon = Icons.Default.Schedule,
                            onClick = { onFilterClick("due") }
                        )
                        AncStatusCompactChip(
                            modifier = Modifier.weight(1f),
                            titleGu = "આગામી 3 દિ.",
                            subtitleGu = "પૂર્વ તૈયારી",
                            count = metrics.ancUpcoming3DaysCount,
                            bgColor = Blue50,
                            borderColor = Blue100,
                            accentColor = Blue700,
                            icon = Icons.Default.AutoAwesome,
                            onClick = { onFilterClick("upcoming_3days") }
                        )
                    }
                }
            }
        }

        // 6. હાઈ રિસ્ક સગર્ભાવસ્થા & નમોશ્રી યોજના (HRP & Namo Shree Summary Card - Clean without mini PDF buttons)
        item {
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Rose600, modifier = Modifier.size(20.dp))
                            Text(
                                text = "હાઈ રિસ્ક ક્લિનિકલ વર્ગીકરણ & નમોશ્રી યોજના",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Stone900
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Rose50,
                            modifier = Modifier
                                .border(1.dp, Rose200, RoundedCornerShape(99.dp))
                                .clickable { onFilterClick("hrp") }
                        ) {
                            Text(
                                text = "${metrics.highRiskCount} HRP કેસ →",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = Rose800,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HrpMiniGridCard(
                            modifier = Modifier.weight(1f),
                            titleGu = "ગંભીર એનિમિયા (<7 gm%)",
                            count = severeList.size,
                            subtitleGu = "રક્તસ્રાવ જોખમ • તાત્કાલિક રીફર",
                            accentColor = Rose700,
                            badgeBg = Rose50,
                            borderCol = Rose200,
                            onClick = { onFilterClick("critical_hb") }
                        )

                        HrpMiniGridCard(
                            modifier = Modifier.weight(1f),
                            titleGu = "મધ્યમ એનિમિયા (7–9.9 gm%)",
                            count = moderateList.size,
                            subtitleGu = "ડબલ ડોઝ IFA ટેબ્લેટ",
                            accentColor = Amber800,
                            badgeBg = Amber50,
                            borderCol = Amber100,
                            onClick = { onFilterClick("anemia") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val youngNames = youngMothers.joinToString(", ") { "${it.name.substringBefore(" ")} (${it.age})" }
                            .ifEmpty { "કિશોર વય જોખમ" }
                        HrpMiniGridCard(
                            modifier = Modifier.weight(1f),
                            titleGu = "કિશોર સગર્ભા (<19 વર્ષ)",
                            count = youngMothers.size,
                            subtitleGu = youngNames,
                            accentColor = Amber800,
                            badgeBg = Amber50,
                            borderCol = Amber100,
                            onClick = { onFilterClick("age_risk") }
                        )

                        val advNames = advancedAgeMothers.joinToString(", ") { "${it.name.substringBefore(" ")} (${it.age})" }
                            .ifEmpty { "વધુ ઉંમર જોખમ" }
                        HrpMiniGridCard(
                            modifier = Modifier.weight(1f),
                            titleGu = "વધુ ઉંમર (≥35 વર્ષ)",
                            count = advancedAgeMothers.size,
                            subtitleGu = advNames,
                            accentColor = Violet700,
                            badgeBg = Violet50,
                            borderCol = Violet100,
                            onClick = { onFilterClick("age_risk") }
                        )
                    }

                    // Clean Namo Shree Banner
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Violet50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Violet100, RoundedCornerShape(16.dp))
                            .clickable { onFilterClick("namo_pending") }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "નમોશ્રી યોજના: ${metrics.namoshreeApprovedCount} મંજૂર • ${metrics.namoshreePendingCount} ફોર્મ બાકી",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = Purple600
                                )
                                Text(
                                    text = "સગર્ભા સહાય ફોર્મ વહેલી તકે મંજૂર કરાવો",
                                    fontSize = 11.5.sp,
                                    color = Stone600
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier.border(1.dp, Violet100, RoundedCornerShape(10.dp))
                            ) {
                                Text(
                                    text = "બાકી જુઓ →",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.5.sp,
                                    color = Purple600,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Month-over-Month HRP Surveillance Chart
        item {
            HealthTrendsChartSectionCard(
                records = records,
                onFilterClick = onFilterClick,
                onSelectWoman = onSelectWoman
            )
        }

        // 8. Hemoglobin (Hb) Level & Anemia Trend Analysis Section
        item {
            HbAnemiaTrendSectionCard(
                records = records,
                onFilterClick = onFilterClick,
                onSelectWoman = onSelectWoman
            )
        }

        // 9. રસીકરણ & લેબોરેટરી સ્ક્રીનિંગ કવરેજ (100% Target Monitoring) Card
        item {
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            Icon(Icons.Default.Vaccines, contentDescription = null, tint = Teal700, modifier = Modifier.size(18.dp))
                            Text(
                                text = "રસીકરણ & લેબોરેટરી સ્ક્રીનિંગ કવરેજ (100% Target)",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.5.sp,
                                color = Stone900
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald50
                        ) {
                            Text(
                                text = "લક્ષ્યાંક 100%",
                                fontSize = 10.5.sp,
                                color = Emerald700,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabTargetMiniCard(
                            modifier = Modifier.weight(1f),
                            title = "TD-1 રસીકરણ",
                            pct = metrics.td1CoverageRate,
                            barColor = Teal600,
                            showNoPendingBadge = false,
                            onNoPendingClick = {}
                        )
                        LabTargetMiniCard(
                            modifier = Modifier.weight(1f),
                            title = "TD-2 / Booster",
                            pct = metrics.td2CoverageRate,
                            barColor = Teal600,
                            showNoPendingBadge = false,
                            onNoPendingClick = {}
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabTargetMiniCard(
                            modifier = Modifier.weight(1f),
                            title = "BgRh બ્લડ ગ્રુપ",
                            pct = metrics.bgRhCoverageRate,
                            barColor = Rose600,
                            showNoPendingBadge = true,
                            onNoPendingClick = { onFilterClick("lab_no") }
                        )
                        LabTargetMiniCard(
                            modifier = Modifier.weight(1f),
                            title = "HIV સ્ક્રિનિંગ",
                            pct = metrics.hivCoverageRate,
                            barColor = Rose600,
                            showNoPendingBadge = true,
                            onNoPendingClick = { onFilterClick("lab_no") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabTargetMiniCard(
                            modifier = Modifier.weight(1f),
                            title = "HBsAg (કમળો)",
                            pct = metrics.hbsAgCoverageRate,
                            barColor = Rose600,
                            showNoPendingBadge = true,
                            onNoPendingClick = { onFilterClick("lab_no") }
                        )
                        LabTargetMiniCard(
                            modifier = Modifier.weight(1f),
                            title = "સિકલ સેલ ટેસ્ટ",
                            pct = metrics.sickleCoverageRate,
                            barColor = Rose600,
                            showNoPendingBadge = true,
                            onNoPendingClick = { onFilterClick("lab_no") }
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// HERO KPI 2x2 BENTO GRID (SOFT TINTED SURFACES, BOLD TYPOGRAPHY & PULSING HRP ALERT)
// =========================================================================
@Composable
private fun HeroKpiBentoGrid(
    totalRegistered: Int,
    activeOngoingCount: Int,
    deliveredOrTermCount: Int,
    highRiskCount: Int,
    hrpPct: Int,
    hbUnder11Count: Int,
    severeAnemiaCount: Int,
    anc4Done: Int,
    anc4Pct: Int,
    onFilterClick: (String) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hrp_bento_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hrp_pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hrp_pulse_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_kpi_bento_grid"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Total Registered & High-Risk Pregnancies
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bento Card 1: Total Registered (55) with active/delivered breakdown
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Teal50.copy(alpha = 0.7f),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Teal200, RoundedCornerShape(20.dp))
                    .clickable { onFilterClick("all") }
                    .testTag("bento_card_total_registered")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, Teal200, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = Teal700,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Emerald100.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = Emerald700,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "100% Synced",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Emerald700
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "કુલ નોંધાયેલ (Total Registered)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Teal800
                        )
                        Text(
                            text = "$totalRegistered",
                            fontWeight = FontWeight.Black,
                            fontSize = 30.sp,
                            color = Stone900
                        )
                    }

                    // Active vs Delivered / Term Breakdown Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Teal100, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active: $activeOngoingCount",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Teal700
                            )
                            Text(
                                text = "•",
                                fontSize = 10.sp,
                                color = Stone500
                            )
                            Text(
                                text = "Term/ANC4: $deliveredOrTermCount",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Stone600
                            )
                        }
                    }
                }
            }

            // Bento Card 2: High-Risk Pregnancies (19 • 35%) with pulsing alert indicator & 1-tap filter
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Rose50.copy(alpha = 0.78f),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Rose200, RoundedCornerShape(20.dp))
                    .clickable { onFilterClick("hrp") }
                    .testTag("bento_card_high_risk")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, Rose200, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = Rose600,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Pulsing Alert Indicator Badge
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Rose100
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .scale(pulseScale)
                                            .clip(CircleShape)
                                            .background(Rose600.copy(alpha = pulseAlpha))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Rose700)
                                    )
                                }
                                Text(
                                    text = "HRP Alert",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Rose800
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "હાઈ-રિસ્ક (High-Risk HRP)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Rose800
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$highRiskCount",
                                fontWeight = FontWeight.Black,
                                fontSize = 30.sp,
                                color = Rose700
                            )
                            Text(
                                text = "• $hrpPct%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = Rose600,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }

                    // One-Tap Filter Pill to view HRP list
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Rose600,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "1-Tap Filter: HRP યાદી જુઓ →",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Row 2: Anemia Watch & ANC-4 Completion Rate
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bento Card 3: Anemia Watch (Hb < 11 count & Hb < 7 severe count)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Amber50.copy(alpha = 0.78f),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Amber100, RoundedCornerShape(20.dp))
                    .clickable { onFilterClick("anemia") }
                    .testTag("bento_card_anemia_watch")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, Amber100, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = Amber700,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Amber100
                        ) {
                            Text(
                                text = "IFA Watch",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Amber800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "એનિમિયા વોચ (Anemia Watch)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Amber800
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "$hbUnder11Count",
                                fontWeight = FontWeight.Black,
                                fontSize = 30.sp,
                                color = Stone900
                            )
                            Text(
                                text = "Hb < 11",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = Amber800,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                    }

                    // Dual Hb < 11 & Hb < 7 Severe Breakdown Pill
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Amber100, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hb<11: $hbUnder11Count",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber800
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Rose100,
                                modifier = Modifier.clickable { onFilterClick("critical_hb") }
                            ) {
                                Text(
                                    text = "Severe <7: $severeAnemiaCount",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Rose800,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bento Card 4: ANC-4 Completion Rate (% progress bar)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Blue50.copy(alpha = 0.78f),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Blue100, RoundedCornerShape(20.dp))
                    .clickable { onFilterClick("due") }
                    .testTag("bento_card_anc4_rate")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .border(1.dp, Blue100, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = null,
                                tint = Blue700,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Blue100
                        ) {
                            Text(
                                text = "$anc4Done/$totalRegistered Done",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Blue700,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "ANC-4 પૂર્ણતા (Completion)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Blue700
                        )
                        Text(
                            text = "$anc4Pct%",
                            fontWeight = FontWeight.Black,
                            fontSize = 30.sp,
                            color = Stone900
                        )
                    }

                    // Progress bar with target indicator
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color.White)
                                .border(0.5.dp, Blue100, RoundedCornerShape(99.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((anc4Pct / 100f).coerceIn(0.06f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Blue600)
                            )
                        }
                        Text(
                            text = "36–40 અઠવાડિયા સંપૂર્ણ ANC તપાસ",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Stone600,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AncCoverageBarRow(
    label: String,
    done: Int,
    total: Int,
    color: Color
) {
    val pct = if (total > 0) ((done.toDouble() / total) * 100.0).roundToInt() else 0
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Stone800,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$done / $total ($pct%)",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { (pct / 100f).coerceIn(0.02f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = color,
            trackColor = Stone100
        )
    }
}

@Composable
private fun AncStatusCompactChip(
    modifier: Modifier = Modifier,
    titleGu: String,
    subtitleGu: String,
    count: Int,
    bgColor: Color,
    borderColor: Color,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                Text(
                    text = titleGu,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "$count",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = accentColor
            )
            Text(
                text = subtitleGu,
                fontSize = 9.5.sp,
                color = accentColor.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HrpMiniGridCard(
    modifier: Modifier = Modifier,
    titleGu: String,
    count: Int,
    subtitleGu: String,
    accentColor: Color,
    badgeBg: Color,
    borderCol: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = badgeBg.copy(alpha = 0.6f),
        modifier = modifier
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = titleGu,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = Stone800
            )
            Text(
                text = "$count",
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                color = accentColor
            )
            Text(
                text = subtitleGu,
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                color = Stone600,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LabTargetMiniCard(
    modifier: Modifier = Modifier,
    title: String,
    pct: Int,
    barColor: Color,
    showNoPendingBadge: Boolean,
    onNoPendingClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Stone50,
        modifier = modifier.border(1.dp, Stone200, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    color = Stone700,
                    modifier = Modifier.weight(1f)
                )
                if (showNoPendingBadge && pct < 100) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Rose50,
                        modifier = Modifier
                            .border(1.dp, Rose200, RoundedCornerShape(6.dp))
                            .clickable { onNoPendingClick() }
                    ) {
                        Text(
                            text = "બાકી જુઓ",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.5.sp,
                            color = Rose700,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Text(
                text = "$pct%",
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = barColor
            )

            LinearProgressIndicator(
                progress = { (pct / 100f).coerceIn(0.02f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = barColor,
                trackColor = Stone200
            )
        }
    }
}
