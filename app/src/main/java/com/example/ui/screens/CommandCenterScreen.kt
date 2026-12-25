package com.gp.ancshield.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.MHMetrics
import com.gp.ancshield.data.MainNavTab
import com.gp.ancshield.data.VaccineMetricsSummary
import com.gp.ancshield.data.WomanVaccineProfile
import com.gp.ancshield.ui.components.BilingualTitleSubtitle
import com.gp.ancshield.ui.components.ClinicalCard
import com.gp.ancshield.ui.components.ClinicalIconBadge
import com.gp.ancshield.ui.components.ClinicalSectionHeader
import com.gp.ancshield.ui.components.ClinicalShieldEmblem
import com.gp.ancshield.ui.components.ClinicalStatusKind
import com.gp.ancshield.ui.components.ClinicalStatusPill
import com.gp.ancshield.ui.theme.AmoledDarkBorder
import com.gp.ancshield.ui.theme.AmoledDarkCardSurface
import com.gp.ancshield.ui.theme.AmoledDarkPrimaryText
import com.gp.ancshield.ui.theme.AmoledDarkSecondaryText
import com.gp.ancshield.ui.theme.ClinicalCardSurface
import com.gp.ancshield.ui.theme.ClinicalHairlineBorder
import com.gp.ancshield.ui.theme.ClinicalPrimaryText
import com.gp.ancshield.ui.theme.ClinicalSecondaryText
import com.gp.ancshield.ui.theme.ClinicalSubtleSurface
import com.gp.ancshield.ui.theme.LocalAmoledDarkMode
import com.gp.ancshield.ui.theme.MedicalTealPrimary
import com.gp.ancshield.ui.theme.NotoGujaratiFontFamily
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.SoftMintBorder
import com.gp.ancshield.ui.theme.SoftMintContainer
import com.gp.ancshield.ui.theme.StatusAiBg
import com.gp.ancshield.ui.theme.StatusAiText
import com.gp.ancshield.ui.theme.StatusCriticalBg
import com.gp.ancshield.ui.theme.StatusCriticalBorder
import com.gp.ancshield.ui.theme.StatusCriticalText
import com.gp.ancshield.ui.theme.StatusSafeBg
import com.gp.ancshield.ui.theme.StatusSafeText
import com.gp.ancshield.ui.theme.StatusWarningBg
import com.gp.ancshield.ui.theme.StatusWarningText
import com.gp.ancshield.domain.SubVillageAndPmmvyManager
import kotlin.math.roundToInt

/**
 * Module 1: Command Center (Home)
 * Executive medical-grade dashboard featuring:
 * - Automatic 30s High-Risk ANC Top Red Card Alert on Login
 * - 2x2 Clinical KPI Bento Grid with tabular figures (tnum) and 36.dp circular icon badges
 * - Quick Field Action Launchers (New ANC, AI Specialist, Monthly PDF Report, Clinical Calculators)
 * - Priority High-Risk & Due Triage Queue
 */
@Composable
fun CommandCenterScreen(
    records: List<CalculatedWomanData>,
    mhMetrics: MHMetrics,
    vaccineMetrics: VaccineMetricsSummary,
    criticalSecondsLeft: Int,
    isAlertPinned: Boolean,
    isCriticalAlertDismissed: Boolean,
    onToggleAlertPin: () -> Unit,
    onDismissCriticalAlert: () -> Unit,
    onExpandCriticalAlert: () -> Unit,
    onNavigateToTab: (MainNavTab) -> Unit,
    onNavigateToRegisterFilter: (String) -> Unit,
    onNavigateToCareSubModule: (String) -> Unit,
    onSelectWoman: (CalculatedWomanData) -> Unit,
    onOpenNewMother: () -> Unit,
    onOpenGeminiChat: () -> Unit,
    onOpenMonthlySummary: () -> Unit,
    onExportAllPdf: () -> Unit,
    connectedSheetUrl: String = com.gp.ancshield.data.InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL,
    isSyncing: Boolean = false,
    lastSyncTime: String = "Google Sheet Live",
    onSyncGoogleSheet: () -> Unit = {},
    onOpenSheetSettings: () -> Unit = {}
) {
    val context = LocalContext.current
    val isDark = LocalAmoledDarkMode.current
    val primaryTextCol = if (isDark) AmoledDarkPrimaryText else ClinicalPrimaryText
    val secondaryTextCol = if (isDark) AmoledDarkSecondaryText else ClinicalSecondaryText
    val dividerCol = if (isDark) AmoledDarkBorder else ClinicalHairlineBorder
    val total = mhMetrics.totalRegistered.coerceAtLeast(1)
    val hrpPct = ((mhMetrics.highRiskCount.toDouble() / total) * 100.0).roundToInt()

    val highRiskRecords = remember(records) {
        records.filter { it.isHighRisk || it.isCriticalHb }
            .sortedWith(
                compareByDescending<CalculatedWomanData> { it.isCriticalHb }
                    .thenByDescending { it.gestationalWeeks }
            )
    }
    val criticalHbCount = remember(records) { records.count { it.isCriticalHb } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("command_center_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Automatic 30-Second High-Risk ANC Red Card Pop-Up at Top on App Login
        if (highRiskRecords.isNotEmpty()) {
            item {
                if (!isCriticalAlertDismissed) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StatusCriticalText,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF991B1B), RoundedCornerShape(16.dp))
                            .testTag("high_risk_anc_login_popup")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = "High-Risk Alert",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "હાઈ-રિસ્ક ANC તાત્કાલિક એલર્ટ (${highRiskRecords.size} કેસ)",
                                        style = TextStyle(
                                            fontFamily = NotoGujaratiFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = Color.White,
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                    Text(
                                        text = "High-Risk Triage • $criticalHbCount Severe Anemia (Hb < 7.0 g/dL)",
                                        style = TextStyle(
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.White.copy(alpha = 0.18f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { onToggleAlertPin() }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PushPin,
                                                contentDescription = "Pin Alert",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = if (isAlertPinned) "Pinned" else "${criticalSecondsLeft}s",
                                                style = TextStyle(
                                                    fontFamily = PlusJakartaFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = Color.White,
                                                    fontFeatureSettings = "tnum"
                                                )
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.18f))
                                            .clickable { onDismissCriticalAlert() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss Alert",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            // Full-width visible list of High-Risk Mother full names inside the top alert
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                highRiskRecords.take(4).forEach { hrpMother ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectWoman(hrpMother) },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "• ${hrpMother.name}",
                                            style = TextStyle(
                                                fontFamily = NotoGujaratiFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = Color.White,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color.White.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = shortCommandHrpTag(hrpMother),
                                                style = TextStyle(
                                                    fontFamily = PlusJakartaFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.5.sp,
                                                    color = Color.White,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "કુલ ${highRiskRecords.size} હાઈ-રિસ્ક સગર્ભા બહેનોની સંપૂર્ણ યાદી નીચે દર્શાવેલ છે",
                                    style = TextStyle(
                                        fontFamily = NotoGujaratiFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        color = Color.White.copy(alpha = 0.92f),
                                        fontFeatureSettings = "tnum"
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { onNavigateToRegisterFilter("hrp") }
                                ) {
                                    Text(
                                        text = "View HRP List (${highRiskRecords.size})",
                                        style = TextStyle(
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = StatusCriticalText,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    ClinicalCard(
                        onClick = { onExpandCriticalAlert() },
                        containerColor = StatusCriticalBg,
                        borderColor = StatusCriticalBorder,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                ClinicalIconBadge(
                                    icon = Icons.Default.WarningAmber,
                                    tint = StatusCriticalText,
                                    containerColor = Color.White,
                                    badgeSize = 36.dp,
                                    iconSize = 20.dp
                                )
                                BilingualTitleSubtitle(
                                    gujaratiTitle = "હાઈ-રિસ્ક ANC: ${highRiskRecords.size} સગર્ભા બહેનો",
                                    englishSubtitle = "High-Risk Watch • $criticalHbCount Severe Hb (<7 g/dL)",
                                    gujaratiColor = StatusCriticalText,
                                    englishColor = ClinicalSecondaryText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ClinicalStatusPill(
                                label = "30s એલર્ટ ખોલો",
                                kind = ClinicalStatusKind.HIGH_RISK_CRITICAL
                            )
                        }
                    }
                }
            }
        }

        // 2. Sub-Centre Executive Command Header Card
        item {
            ClinicalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ClinicalShieldEmblem(size = 42.dp, cornerRadius = 12.dp)
                        BilingualTitleSubtitle(
                            gujaratiTitle = "${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("આયુષ્માન આરોગ્ય મંદિર")} • ક્લિનિકલ કમાન્ડ સેન્ટર",
                            englishSubtitle = "${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • TeCHO+ Executive Hub",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ClinicalStatusPill(
                        label = "${mhMetrics.totalRegistered} ANC",
                        kind = ClinicalStatusKind.PRIMARY_TEAL
                    )
                }
            }
        }

        // 3. 2x2 Executive KPI Bento Grid (16.dp radius, 16.dp padding, 12.dp spacing, tnum figures)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // KPI 1: Total Registered
                    CommandBentoKpiCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Groups,
                        iconTint = MedicalTealPrimary,
                        iconBg = SoftMintContainer,
                        gujaratiTitle = "કુલ નોંધાયેલ સગર્ભા",
                        englishSubtitle = "Total Registered Mothers",
                        kpiNumber = "${mhMetrics.totalRegistered}",
                        pillLabel = "1st Trim: ${mhMetrics.trimester1} • 3rd: ${mhMetrics.trimester3}",
                        pillKind = ClinicalStatusKind.PRIMARY_TEAL,
                        onClick = { onNavigateToRegisterFilter("all") }
                    )

                    // KPI 2: High-Risk Pregnancies
                    CommandBentoKpiCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.WarningAmber,
                        iconTint = StatusCriticalText,
                        iconBg = StatusCriticalBg,
                        gujaratiTitle = "હાઈ-રિસ્ક સગર્ભા",
                        englishSubtitle = "High-Risk Pregnancies",
                        kpiNumber = "${mhMetrics.highRiskCount}",
                        pillLabel = "$hrpPct% HRP • $criticalHbCount Hb<7",
                        pillKind = ClinicalStatusKind.HIGH_RISK_CRITICAL,
                        onClick = { onNavigateToRegisterFilter("hrp") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // KPI 3: Care & Due Alerts
                    val activeDueTotal = mhMetrics.ancVisitTimeNow + mhMetrics.ancMissedCount
                    CommandBentoKpiCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.AutoMirrored.Filled.FactCheck,
                        iconTint = StatusWarningText,
                        iconBg = StatusWarningBg,
                        gujaratiTitle = "સારવાર અને બાકી તપાસ",
                        englishSubtitle = "Active & Overdue Triage",
                        kpiNumber = "$activeDueTotal",
                        pillLabel = "${mhMetrics.ancVisitTimeNow} Due • ${mhMetrics.ancMissedCount} Missed",
                        pillKind = ClinicalStatusKind.WARNING_DUE,
                        onClick = { onNavigateToCareSubModule("triage") }
                    )

                    // KPI 4: Td Immunization Coverage
                    CommandBentoKpiCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Vaccines,
                        iconTint = StatusSafeText,
                        iconBg = StatusSafeBg,
                        gujaratiTitle = "Td રસીકરણ સુરક્ષા",
                        englishSubtitle = "Td Immunization Coverage",
                        kpiNumber = "${vaccineMetrics.fullyVaccinatedRate}%",
                        pillLabel = "${vaccineMetrics.fullyVaccinated}/${vaccineMetrics.total} Protected",
                        pillKind = ClinicalStatusKind.SAFE_NORMAL,
                        onClick = { onNavigateToCareSubModule("vaccines") }
                    )
                }

                // KPI 5: PMMVY Form Status Summary Card (Full-width compact summary)
                val pmmvyDoneCount = remember(records) {
                    records.count { SubVillageAndPmmvyManager.isPmmvyDone(it) }
                }
                val pmmvyPendingCount = (records.size - pmmvyDoneCount).coerceAtLeast(0)
                val pmmvyPct = if (records.isNotEmpty()) {
                    ((pmmvyDoneCount.toFloat() / records.size.toFloat()) * 100f).roundToInt()
                } else 0

                CommandBentoKpiCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_pmmvy_kpi_card"),
                    icon = Icons.Default.Description,
                    iconTint = if (pmmvyPendingCount > 0) StatusWarningText else StatusSafeText,
                    iconBg = if (pmmvyPendingCount > 0) StatusWarningBg else StatusSafeBg,
                    gujaratiTitle = "PMMVY ફોર્મ સ્થિતિ",
                    englishSubtitle = "PMMVY Registration Tracker",
                    kpiNumber = "$pmmvyDoneCount/${records.size} ($pmmvyPct%)",
                    pillLabel = if (pmmvyPendingCount > 0) "$pmmvyPendingCount Pending • Tap to view" else "All Forms Done",
                    pillKind = if (pmmvyPendingCount > 0) ClinicalStatusKind.WARNING_DUE else ClinicalStatusKind.SAFE_NORMAL,
                    onClick = { onNavigateToRegisterFilter("pmmvy_pending") }
                )
            }
        }

        // 4. Quick Clinical Suite & Field Action Launchers
        item {
            ClinicalCard {
                ClinicalSectionHeader(
                    icon = Icons.Default.MonitorHeart,
                    gujaratiTitle = "ઝડપી ક્લિનિકલ કામગીરી",
                    englishSubtitle = "Rapid Clinical Actions & Field Workflows"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickClinicalActionTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Add,
                        iconTint = MedicalTealPrimary,
                        iconBg = SoftMintContainer,
                        gujaratiTitle = "નવી નોંધણી",
                        englishSubtitle = "New ANC Entry",
                        onClick = onOpenNewMother
                    )
                    QuickClinicalActionTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.AutoAwesome,
                        iconTint = StatusAiText,
                        iconBg = StatusAiBg,
                        gujaratiTitle = "AI ક્લિનિકલ ગાઈડ",
                        englishSubtitle = "TeCHO+ AI Specialist",
                        onClick = onOpenGeminiChat
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickClinicalActionTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.PictureAsPdf,
                        iconTint = StatusCriticalText,
                        iconBg = StatusCriticalBg,
                        gujaratiTitle = "માસિક PDF અહેવાલ",
                        englishSubtitle = "Monthly MH Report",
                        onClick = onExportAllPdf
                    )
                    QuickClinicalActionTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Calculate,
                        iconTint = StatusAiText,
                        iconBg = StatusAiBg,
                        gujaratiTitle = "ક્લિનિકલ સ્યુટ",
                        englishSubtitle = "MCH Calculators",
                        onClick = { onNavigateToTab(MainNavTab.FORMULAS) }
                    )
                }
            }
        }

        // 4B. Live Google Sheet Sync Connection Card (ANC Shield Morjadi Google Sheet)
        item {
            ClinicalCard {
                ClinicalSectionHeader(
                    icon = Icons.Default.CloudSync,
                    gujaratiTitle = "Google Sheet લાઈવ સિંક જોડાણ",
                    englishSubtitle = "Connected Sheet • $lastSyncTime",
                    iconTint = StatusSafeText,
                    iconBg = StatusSafeBg,
                    trailingContent = {
                        ClinicalStatusPill(
                            label = if (isSyncing) "Syncing..." else "Live Sync",
                            kind = ClinicalStatusKind.SAFE_NORMAL,
                            onClick = { onSyncGoogleSheet() }
                        )
                    }
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) AmoledDarkCardSurface else ClinicalSubtleSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, dividerCol, RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = connectedSheetUrl,
                        style = TextStyle(
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = secondaryTextCol,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MedicalTealPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isSyncing) { onSyncGoogleSheet() }
                            .testTag("home_live_sheet_sync_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Live Sync Google Sheet",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSyncing) "સિંક થઈ રહ્યું છે..." else "લાઈવ સિંક કરો",
                                style = TextStyle(
                                    fontFamily = NotoGujaratiFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusSafeBg,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, StatusSafeText.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(connectedSheetUrl))
                                    )
                                } catch (_: Exception) {
                                }
                            }
                            .testTag("home_open_google_sheet_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = "Open Google Sheet",
                                tint = StatusSafeText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Google Sheet ખોલો",
                                style = TextStyle(
                                    fontFamily = NotoGujaratiFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = StatusSafeText
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SoftMintContainer,
                        modifier = Modifier
                            .border(1.dp, SoftMintBorder, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenSheetSettings() }
                            .testTag("home_sheet_settings_btn")
                    ) {
                        Text(
                            text = "URL / CSV",
                            style = TextStyle(
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = MedicalTealPrimary
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // 5. Priority High-Risk Triage Queue Header
        item {
            ClinicalCard(
                contentPadding = PaddingValues(16.dp)
            ) {
                ClinicalSectionHeader(
                    icon = Icons.Default.NotificationsActive,
                    gujaratiTitle = "તાત્કાલિક હાઈ-રિસ્ક ANC યાદી (${highRiskRecords.size})",
                    englishSubtitle = "High-Risk ANC List • Full Patient Names & Risk Factors",
                    iconTint = StatusCriticalText,
                    iconBg = StatusCriticalBg,
                    trailingContent = {
                        ClinicalStatusPill(
                            label = "રજીસ્ટર (${highRiskRecords.size})",
                            kind = ClinicalStatusKind.HIGH_RISK_CRITICAL,
                            onClick = { onNavigateToRegisterFilter("hrp") }
                        )
                    }
                )
            }
        }

        // 6. Complete High-Risk ANC Mother Cards with Unclipped Full Names & Dedicated Risk Reason Strip
        items(highRiskRecords, key = { "cmd_hrp_${it.id}" }) { woman ->
            ClinicalCard(
                onClick = { onSelectWoman(woman) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (woman.isCriticalHb) StatusCriticalBg else SoftMintContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${woman.gestationalWeeks}w",
                            style = TextStyle(
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = if (woman.isCriticalHb) StatusCriticalText else MedicalTealPrimary,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = woman.name,
                            style = TextStyle(
                                fontFamily = NotoGujaratiFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp,
                                lineHeight = 21.sp,
                                color = primaryTextCol,
                                fontFeatureSettings = "tnum"
                            )
                        )
                        Text(
                            text = "ID: ${woman.id} • EDD: ${woman.edd} • ઉંમર: ${woman.age} વર્ષ • ${woman.sc}",
                            style = TextStyle(
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = secondaryTextCol,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }

                    ClinicalStatusPill(
                        label = shortCommandHrpTag(woman),
                        kind = ClinicalStatusKind.HIGH_RISK_CRITICAL
                    )
                }

                // Full High-Risk Reason(s) displayed cleanly across full width so neither Name nor Reason is cut off
                if (woman.highRiskReasons.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusCriticalBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, StatusCriticalBorder, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = "જોખમ કારણ: ${woman.highRiskReasons.joinToString(" • ")}",
                            style = TextStyle(
                                fontFamily = NotoGujaratiFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = StatusCriticalText,
                                fontFeatureSettings = "tnum"
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(color = dividerCol, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (woman.severeHb.isNotBlank() && woman.severeHb != "-") {
                            "Severe Hb: ${woman.severeHb} g/dL • Trimester ${woman.trimester}"
                        } else if (woman.moderateHb.isNotBlank() && woman.moderateHb != "-") {
                            "Moderate Hb: ${woman.moderateHb} g/dL • Trimester ${woman.trimester}"
                        } else {
                            "Trimester ${woman.trimester} (${woman.gestationalAgeText}) • Mobile: ${woman.mobile}"
                        },
                        style = TextStyle(
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = secondaryTextCol,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SoftMintContainer)
                                .clickable {
                                    val dialPhone = woman.mobile.filter { it.isDigit() }
                                    if (dialPhone.isNotEmpty()) {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$dialPhone"))
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call Mother",
                                tint = MedicalTealPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(StatusSafeBg)
                                .clickable {
                                    val msg = "નમસ્તે ${woman.name}, ${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("સબ-સેન્ટર")} ખાતે આપની ANC હાઈ-રિસ્ક ફોલો-અપ તપાસ માટે સંપર્ક કરવા વિનંતી."
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, msg)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "WhatsApp"))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "WhatsApp Reminder",
                                tint = StatusSafeText,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(StatusAiBg)
                                .clickable { onSelectWoman(woman) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Profile",
                                tint = StatusAiText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Concise clinical badge label for the top-right status pill so the pill never crowds out the mother's full Gujarati name.
 */
private fun shortCommandHrpTag(w: CalculatedWomanData): String {
    val hbVal = w.hbLevel ?: w.severeHb.toDoubleOrNull() ?: w.moderateHb.toDoubleOrNull()
    if (w.isCriticalHb) {
        val hbDisplay = hbVal?.let { "Hb $it" } ?: if (w.severeHb.isNotBlank() && w.severeHb != "-") "Hb ${w.severeHb}" else "Hb <7"
        return "HRP • $hbDisplay"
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
    if (w.moderateHb.isNotBlank() && w.moderateHb != "-") return "Hb ${w.moderateHb}"
    if (hbVal != null && hbVal < 10.0) return "Hb $hbVal"
    return "HRP"
}

@Composable
private fun CommandBentoKpiCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    gujaratiTitle: String,
    englishSubtitle: String,
    kpiNumber: String,
    pillLabel: String,
    pillKind: ClinicalStatusKind,
    onClick: () -> Unit
) {
    val isDark = LocalAmoledDarkMode.current
    ClinicalCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClinicalIconBadge(
                icon = icon,
                tint = iconTint,
                containerColor = iconBg,
                badgeSize = 36.dp,
                iconSize = 20.dp
            )
            Text(
                text = kpiNumber,
                style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    color = if (isDark) AmoledDarkPrimaryText else ClinicalPrimaryText,
                    fontFeatureSettings = "tnum"
                )
            )
        }

        BilingualTitleSubtitle(
            gujaratiTitle = gujaratiTitle,
            englishSubtitle = englishSubtitle
        )

        ClinicalStatusPill(
            label = pillLabel,
            kind = pillKind
        )
    }
}

@Composable
private fun QuickClinicalActionTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    gujaratiTitle: String,
    englishSubtitle: String,
    onClick: () -> Unit
) {
    val isDark = LocalAmoledDarkMode.current
    val shape = RoundedCornerShape(16.dp)
    Surface(
        shape = shape,
        color = if (isDark) AmoledDarkCardSurface else ClinicalSubtleSurface,
        modifier = modifier
            .border(
                1.dp,
                if (isDark) AmoledDarkBorder else ClinicalHairlineBorder,
                shape
            )
            .clip(shape)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClinicalIconBadge(
                icon = icon,
                tint = iconTint,
                containerColor = iconBg,
                badgeSize = 36.dp,
                iconSize = 20.dp
            )
            BilingualTitleSubtitle(
                gujaratiTitle = gujaratiTitle,
                englishSubtitle = englishSubtitle,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Module 3: Unified Care & Due (Triage / Vaccines)
 * Combines Due & Missed ANC Triage + VHND Camp Planner and Td Immunization Schedule
 * under a clean clinical segmented switcher.
 */
@Composable
fun CareAndDueUnifiedScreen(
    activeSubModule: String, // "triage", "pnc", or "vaccines"
    onSelectSubModule: (String) -> Unit,
    records: List<CalculatedWomanData>,
    pncRecords: List<CalculatedWomanData> = emptyList(),
    vaccineProfiles: List<WomanVaccineProfile>,
    vaccineMetrics: VaccineMetricsSummary,
    dueCount: Int,
    vaccineDueCount: Int,
    onSelectWoman: (CalculatedWomanData) -> Unit,
    onQuickUpdateTechoDate: (String, Int) -> Unit,
    onQuickRecordVaccineDate: (String, String) -> Unit,
    onUpdateDelivery: (String, com.gp.ancshield.domain.DeliveryDetails) -> Unit = { _, _ -> },
    onTogglePncVisitDay: (String, Int) -> Unit = { _, _ -> },
    onToggleChildVaccine: (String, String) -> Unit = { _, _ -> },
    onMoveBackToAnc: (String) -> Unit = {},
    onExportCsv: (List<CalculatedWomanData>, String) -> Unit,
    onExportPdf: (List<CalculatedWomanData>, String) -> Unit,
    onExportCaseSheetPdf: (List<CalculatedWomanData>) -> Unit = {},
    pendingRecordIds: Set<String> = emptySet(),
    allProofs: List<com.gp.ancshield.data.AncProofEntity> = emptyList(),
    currentStaffName: String = "",
    reminderConfig: com.gp.ancshield.domain.ReminderScheduleConfig = com.gp.ancshield.domain.ReminderScheduleConfig(),
    onSavePncVisitChecklist: (String, com.gp.ancshield.domain.PncVisitChecklistRecord, Int?) -> Unit = { _, _, _ -> },
    onClearPncVisitChecklist: (String, String, Int?) -> Unit = { _, _, _ -> },
    onAddProofFromUri: (String, android.net.Uri, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteProofConfirmed: (com.gp.ancshield.data.AncProofEntity) -> Unit = {},
    onOpenReminderSettings: () -> Unit = {},
    onShowToast: (String, Boolean) -> Unit = { _, _ -> }
) {
    val isDark = LocalAmoledDarkMode.current
    var isDueHeaderCollapsed by remember { mutableStateOf(false) }

    LaunchedEffect(activeSubModule) {
        isDueHeaderCollapsed = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Segmented Module Switcher auto-hides smoothly when ANC cards are viewed full-screen
        AnimatedVisibility(
            visible = !(activeSubModule == "triage" && isDueHeaderCollapsed),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                color = if (isDark) AmoledDarkCardSurface else ClinicalCardSurface,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isTriage = activeSubModule != "vaccines" && activeSubModule != "pnc"
                        val isPnc = activeSubModule == "pnc"
                        val isVaccines = activeSubModule == "vaccines"
                        val unselectedBg = if (isDark) AmoledDarkCardSurface else ClinicalSubtleSurface
                        val unselectedBorder = if (isDark) AmoledDarkBorder else ClinicalHairlineBorder
                        val unselectedPrimaryText = if (isDark) AmoledDarkPrimaryText else ClinicalPrimaryText
                        val unselectedSecondaryText = if (isDark) AmoledDarkSecondaryText else ClinicalSecondaryText

                        CareSubTabPill(
                            title = "ANC બાકી",
                            subtitle = "Triage ($dueCount)",
                            icon = Icons.AutoMirrored.Filled.FactCheck,
                            selected = isTriage,
                            accentColor = MedicalTealPrimary,
                            unselectedBg = unselectedBg,
                            unselectedBorder = unselectedBorder,
                            unselectedPrimaryText = unselectedPrimaryText,
                            unselectedSecondaryText = unselectedSecondaryText,
                            testTag = "care_subtab_triage",
                            onClick = { onSelectSubModule("triage") },
                            modifier = Modifier.weight(1.1f)
                        )

                        CareSubTabPill(
                            title = "PNC",
                            subtitle = "Delivered (${pncRecords.size})",
                            icon = Icons.Default.ChildCare,
                            selected = isPnc,
                            accentColor = StatusSafeText,
                            unselectedBg = unselectedBg,
                            unselectedBorder = unselectedBorder,
                            unselectedPrimaryText = unselectedPrimaryText,
                            unselectedSecondaryText = unselectedSecondaryText,
                            testTag = "care_subtab_pnc",
                            onClick = { onSelectSubModule("pnc") },
                            modifier = Modifier.weight(0.95f)
                        )

                        CareSubTabPill(
                            title = "Td રસી",
                            subtitle = "${vaccineMetrics.fullyVaccinatedRate}% Done",
                            icon = Icons.Default.Vaccines,
                            selected = isVaccines,
                            accentColor = MedicalTealPrimary,
                            unselectedBg = unselectedBg,
                            unselectedBorder = unselectedBorder,
                            unselectedPrimaryText = unselectedPrimaryText,
                            unselectedSecondaryText = unselectedSecondaryText,
                            testTag = "care_subtab_vaccines",
                            onClick = { onSelectSubModule("vaccines") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(
                        color = if (isDark) AmoledDarkBorder else ClinicalHairlineBorder,
                        thickness = 1.dp
                    )
                }
            }
        }

        // Active Sub-Module Content
        Box(modifier = Modifier.weight(1f)) {
            when (activeSubModule) {
                "vaccines" -> {
                    VaccinationScheduleScreen(
                        profiles = vaccineProfiles,
                        metrics = vaccineMetrics,
                        pendingRecordIds = pendingRecordIds,
                        onSelectWoman = onSelectWoman,
                        onQuickRecordVaccineDate = onQuickRecordVaccineDate,
                        onExportCsv = onExportCsv,
                        onExportPdf = onExportPdf
                    )
                }
                "pnc" -> {
                    PncSectionScreen(
                        pncRecords = pncRecords,
                        allProofs = allProofs,
                        pendingRecordIds = pendingRecordIds,
                        currentStaffName = currentStaffName,
                        reminderConfig = reminderConfig,
                        onSelectWoman = onSelectWoman,
                        onUpdateDelivery = onUpdateDelivery,
                        onTogglePncVisitDay = onTogglePncVisitDay,
                        onToggleChildVaccine = onToggleChildVaccine,
                        onMoveBackToAnc = onMoveBackToAnc,
                        onSavePncVisitChecklist = onSavePncVisitChecklist,
                        onClearPncVisitChecklist = onClearPncVisitChecklist,
                        onAddProofFromUri = onAddProofFromUri,
                        onDeleteProofConfirmed = onDeleteProofConfirmed,
                        onOpenReminderSettings = onOpenReminderSettings,
                        onShowToast = onShowToast
                    )
                }
                else -> {
                    DueActionListScreen(
                        records = records,
                        pendingRecordIds = pendingRecordIds,
                        onSelectWoman = onSelectWoman,
                        onQuickUpdateTechoDate = onQuickUpdateTechoDate,
                        onExportCsv = onExportCsv,
                        onExportPdf = onExportPdf,
                        onExportCaseSheetPdf = onExportCaseSheetPdf,
                        onHeaderCollapsedChange = { isDueHeaderCollapsed = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun CareSubTabPill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    unselectedBg: Color,
    unselectedBorder: Color,
    unselectedPrimaryText: Color,
    unselectedSecondaryText: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(11.dp)
    Surface(
        shape = shape,
        color = if (selected) SoftMintContainer else unselectedBg,
        modifier = modifier
            .border(
                1.dp,
                if (selected) SoftMintBorder else unselectedBorder,
                shape
            )
            .clip(shape)
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ClinicalIconBadge(
                icon = icon,
                tint = if (selected) accentColor else unselectedSecondaryText,
                containerColor = if (selected) Color.White else SoftMintContainer,
                badgeSize = 26.dp,
                iconSize = 15.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = NotoGujaratiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = if (selected) accentColor else unselectedPrimaryText,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.5.sp,
                        color = if (selected) ClinicalSecondaryText else unselectedSecondaryText,
                        fontFeatureSettings = "tnum"
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
