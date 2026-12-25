package com.gp.ancshield.ui.modals

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.ReferralMamtaSlipGenerator
import com.gp.ancshield.domain.SavedPdfResult
import com.gp.ancshield.ui.components.DigitalMamtaTimelineBuilder
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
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
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReferralMamtaSlipModal(
    woman: CalculatedWomanData,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activePhcLabel = com.gp.ancshield.domain.AamProfileContext.displayPhcName("PHC").ifBlank { "PHC" }
    val referralCenters = remember(activePhcLabel) {
        listOf(
            "FRU / CHC Obstetric Unit",
            "$activePhcLabel Medical Officer",
            "District Civil Hospital (Obstetrics & Gynae)"
        )
    }
    var selectedFacility by remember { mutableStateOf(referralCenters[0]) }
    var lastSavedPdf by remember { mutableStateOf<SavedPdfResult?>(null) }

    val husbandName = remember(woman.name) {
        ReferralMamtaSlipGenerator.extractHusbandName(woman.name)
    }
    val vitalsSnapshots = remember(woman) {
        DigitalMamtaTimelineBuilder.buildVisitVitalsTrend(woman)
    }
    val latestVital = vitalsSnapshots.lastOrNull { it.isRecorded } ?: vitalsSnapshots.first()
    val (actionGu, actionEn) = remember(woman) {
        ReferralMamtaSlipGenerator.resolveRecommendedActionGuEn(woman)
    }
    val isHrp = woman.isHighRisk || woman.isCriticalHb

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = Stone50,
            tonalElevation = 8.dp,
            tabletMaxWidth = 680.dp,
            tabletMaxHeightFraction = 0.92f,
            fillHeightOnTablet = true,
            modifier = Modifier.testTag("referral_mamta_slip_dialog")
        ) { _ ->
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Top Clinical Slip Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isHrp) {
                                    listOf(Color(0xFF881337), Rose700, Rose600)
                                } else {
                                    listOf(Teal800, Teal700, Emerald600)
                                }
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalHospital,
                                    contentDescription = "Referral & Mamta Slip",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isHrp) {
                                        "FRU/CHC હાઈ-રિસ્ક રેફરલ & મમતા સારાંશ સ્લિપ"
                                    } else {
                                        "ડિજિટલ મમતા કાર્ડ & ક્લિનિકલ સારાંશ સ્લિપ"
                                    },
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.5.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Single-Page Gujarati + English Clinical Summary Card • SC ${woman.sc} (PHC ${woman.phc})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .testTag("close_referral_slip_modal")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Slip",
                                tint = Color.White
                            )
                        }
                    }
                }

                // 2. Scrollable Single-Page Clinical Summary Preview Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Target Referral Facility Selector Row
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "રેફરલ સંસ્થા પસંદ કરો (Target Referral Facility):",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Stone700
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            referralCenters.forEach { center ->
                                val isSel = selectedFacility == center
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isSel) Teal700 else Color.White,
                                    modifier = Modifier
                                        .border(
                                            width = 1.dp,
                                            color = if (isSel) Teal700 else Stone200,
                                            shape = RoundedCornerShape(99.dp)
                                        )
                                        .clickable { selectedFacility = center }
                                ) {
                                    Text(
                                        text = center,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = if (isSel) Color.White else Stone700,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Saved PDF confirmation banner if user clicked Save PDF
                    lastSavedPdf?.let { saved ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Emerald50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Emerald600.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "સિંગલ-પેજ PDF સેવ થઈ ગઈ!",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = Emerald700
                                    )
                                    Text(
                                        text = saved.savedLocationDisplay,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = Stone700
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Emerald600,
                                    modifier = Modifier.clickable {
                                        InbuiltReportGenerator.sharePdfFile(
                                            context = context,
                                            savedPdf = saved,
                                            title = "ANC_Referral_Slip_${woman.id}"
                                        )
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share Saved PDF",
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Share PDF",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // THE SINGLE-PAGE BILINGUAL CLINICAL SUMMARY CARD
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (isHrp) Rose200 else Teal200,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("single_page_clinical_summary_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Card Title & Severity Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "OBSTETRIC REFERRAL & MAMTA SUMMARY",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.5.sp,
                                        color = Stone900
                                    )
                                    Text(
                                        text = "From: SC ${woman.sc} (PHC ${woman.phc}) • To: $selectedFacility",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Teal700
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (isHrp) Rose100 else Emerald100,
                                    modifier = Modifier.border(
                                        1.dp,
                                        if (isHrp) Rose600 else Emerald600,
                                        RoundedCornerShape(99.dp)
                                    )
                                ) {
                                    Text(
                                        text = if (woman.isCriticalHb) {
                                            "SEVERE HRP"
                                        } else if (woman.isHighRisk) {
                                            "HIGH RISK (HRP)"
                                        } else {
                                            "NORMAL ANC"
                                        },
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.5.sp,
                                        color = if (isHrp) Rose800 else Emerald700,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = Stone200)

                            // Section 1: Patient Demographics & Section 2: Obstetric Profile (Gravida/Para, LMP/EDD, GA)
                            SummarySectionHeader(
                                number = "1",
                                titleEn = "Patient Demographics & Obstetric Profile",
                                titleGu = "દર્દીની વિગત, Gravida/Para, LMP/EDD અને ગર્ભ ઉંમર"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryKeyValueBox(
                                    modifier = Modifier.weight(1f),
                                    label = "Mother Name (નામ)",
                                    value = woman.name,
                                    sub = "Husband (પતિ): $husbandName"
                                )
                                SummaryKeyValueBox(
                                    modifier = Modifier.weight(1f),
                                    label = "ANC ID & Age (ઉંમર)",
                                    value = "${woman.id} • ${woman.age} yrs",
                                    sub = "Phone: ${woman.mobile.ifBlank { "-" }}"
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SummaryKeyValueBox(
                                    modifier = Modifier.weight(1f),
                                    label = "Gravida / Para",
                                    value = "G${woman.gravida} P${woman.para}",
                                    sub = "Trimester: T${woman.trimester}",
                                    accentColor = Indigo600
                                )
                                SummaryKeyValueBox(
                                    modifier = Modifier.weight(1f),
                                    label = "LMP & EDD Dates",
                                    value = "EDD: ${woman.edd}",
                                    sub = "LMP: ${woman.lmp}",
                                    accentColor = Rose700
                                )
                                SummaryKeyValueBox(
                                    modifier = Modifier.weight(1f),
                                    label = "Gestational Age (GA)",
                                    value = "${woman.gestationalWeeks}w ${woman.gestationalDays}d",
                                    sub = "SC ${woman.sc}",
                                    accentColor = Teal700
                                )
                            }

                            HorizontalDivider(color = Stone200)

                            // Section 2: Vitals Trend Across Visits (Hb, Weight, BP)
                            SummarySectionHeader(
                                number = "2",
                                titleEn = "Vitals Trend Across Visits (Hb • Weight • BP)",
                                titleGu = "ANC મુલાકાત મુજબ વાઈટલ્સ ટ્રેન્ડ (હિમોગ્લોબિન, વજન, બ્લડ પ્રેશર)"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                vitalsSnapshots.forEachIndexed { idx, snap ->
                                    val hbBad = snap.hbGdl < 7.0f
                                    val bpBad = snap.systolicBp >= 140 || snap.diastolicBp >= 90
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (snap.isRecorded) Stone50 else Color.White,
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(
                                                1.dp,
                                                if (hbBad || bpBad) Rose200 else Stone200,
                                                RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(7.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "ANC-${idx + 1}",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 10.5.sp,
                                                color = Teal800
                                            )
                                            Text(
                                                text = "Hb: ${String.format(Locale.US, "%.1f", snap.hbGdl)}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp,
                                                color = if (hbBad) Rose700 else Emerald700
                                            )
                                            Text(
                                                text = "Wt: ${String.format(Locale.US, "%.1f", snap.weightKg)}kg",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 9.5.sp,
                                                color = Stone700
                                            )
                                            Text(
                                                text = "BP: ${snap.systolicBp}/${snap.diastolicBp}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.5.sp,
                                                color = if (bpBad) Rose700 else Blue700
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = Stone200)

                            // Section 3: Lab Results & Immunization
                            SummarySectionHeader(
                                number = "3",
                                titleEn = "Lab Results & Immunization Status",
                                titleGu = "લેબોરેટરી ટેસ્ટ પરિણામો અને ધનુર રસીકરણ (Td-1 / Td-2)"
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LabStatusChip(
                                    label = "Blood Group/Rh",
                                    value = "${woman.bgRhDone}${if (woman.rhVe.isNotBlank()) " (${woman.rhVe})" else ""}",
                                    isDone = woman.bgRhDone.equals("Yes", true)
                                )
                                LabStatusChip(
                                    label = "HIV Screening",
                                    value = woman.hivDone,
                                    isDone = woman.hivDone.equals("Yes", true)
                                )
                                LabStatusChip(
                                    label = "HBsAg",
                                    value = woman.hbsAgDone,
                                    isDone = woman.hbsAgDone.equals("Yes", true)
                                )
                                LabStatusChip(
                                    label = "Sickle Cell",
                                    value = woman.sickleDone,
                                    isDone = woman.sickleDone.equals("Yes", true)
                                )
                                LabStatusChip(
                                    label = "Td-1 Dose",
                                    value = woman.td1,
                                    isDone = !woman.td1.equals("Not Given", true) && !woman.td1.equals("No", true) && woman.td1 != "-"
                                )
                                LabStatusChip(
                                    label = "Td-2 / Booster",
                                    value = woman.td2,
                                    isDone = !woman.td2.equals("Not Given", true) && !woman.td2.equals("No", true) && woman.td2 != "-"
                                )
                            }

                            HorizontalDivider(color = Stone200)

                            // Section 4: High-Risk Reason & Obstetric Referral Plan
                            SummarySectionHeader(
                                number = "4",
                                titleEn = "High-Risk Reason & FRU/CHC Obstetric Referral Plan",
                                titleGu = "હાઈ-રિસ્ક (HRP) કારણો અને રેફરલ ક્લિનિકલ ભલામણ"
                            )

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isHrp) Rose50 else Emerald50,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (isHrp) Rose200 else Emerald100,
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (woman.highRiskReasons.isNotEmpty()) {
                                        woman.highRiskReasons.forEach { reason ->
                                            Text(
                                                text = "• $reason",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.sp,
                                                color = Rose800
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "• No High-Risk Factors Flagged (સામાન્ય સગર્ભાવસ્થા — Normal ANC)",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Emerald700
                                        )
                                    }

                                    Text(
                                        text = "ગુજરાતી નોંધ: $actionGu",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Stone800
                                    )
                                    Text(
                                        text = "Clinical Plan: $actionEn",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Stone700
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Stone200)

                // 3. Sticky Bottom Action Bar: Share via WhatsApp | Save PDF | Print Slip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Primary WhatsApp Share Button
                        Button(
                            onClick = {
                                val textMsg = ReferralMamtaSlipGenerator.formatBilingualReferralWhatsAppText(
                                    woman = woman,
                                    referredToFacility = selectedFacility
                                )
                                shareBilingualReferralViaWhatsApp(context, textMsg)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Emerald600,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .heightIn(min = 48.dp)
                                .testTag("referral_slip_whatsapp_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Share via WhatsApp",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Save Single-Page PDF Button
                        Button(
                            onClick = {
                                val saved = ReferralMamtaSlipGenerator.saveSinglePageReferralSlipPdf(
                                    context = context,
                                    woman = woman,
                                    referredToFacility = selectedFacility
                                )
                                lastSavedPdf = saved
                                Toast.makeText(
                                    context,
                                    "સિંગલ-પેજ રેફરલ / મમતા સ્લિપ PDF સેવ થઈ: ${saved.savedLocationDisplay}",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isHrp) Rose600 else Teal700,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("referral_slip_save_pdf_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Save PDF",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp,
                                maxLines = 1
                            )
                        }

                        // Print A4 Single-Page Button
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Stone100,
                            modifier = Modifier
                                .height(48.dp)
                                .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                                .clickable {
                                    ReferralMamtaSlipGenerator.printSinglePageReferralSlip(
                                        context = context,
                                        woman = woman,
                                        referredToFacility = selectedFacility
                                    )
                                }
                                .testTag("referral_slip_print_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Print,
                                    contentDescription = "Print Referral Slip",
                                    tint = Stone800,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Print",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = Stone800
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummarySectionHeader(
    number: String,
    titleEn: String,
    titleGu: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Teal700),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                color = Color.White
            )
        }
        Column {
            Text(
                text = titleEn,
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = Stone900
            )
            Text(
                text = titleGu,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Stone500
            )
        }
    }
}

@Composable
private fun SummaryKeyValueBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sub: String,
    accentColor: Color = Stone900
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Stone50,
        modifier = modifier.border(1.dp, Stone200, RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = Stone500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Stone600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LabStatusChip(
    label: String,
    value: String,
    isDone: Boolean
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isDone) Emerald50 else Amber50,
        modifier = Modifier.border(
            1.dp,
            if (isDone) Emerald100 else Amber600.copy(alpha = 0.4f),
            RoundedCornerShape(8.dp)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "$label:",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Stone700
            )
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.5.sp,
                color = if (isDone) Emerald700 else Amber800
            )
        }
    }
}

private fun shareBilingualReferralViaWhatsApp(
    context: android.content.Context,
    message: String
) {
    try {
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage("com.whatsapp")
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(waIntent)
    } catch (_: Exception) {
        InbuiltReportGenerator.shareText(
            context = context,
            title = "Obstetric Referral & Mamta Summary Slip",
            text = message
        )
    }
}
