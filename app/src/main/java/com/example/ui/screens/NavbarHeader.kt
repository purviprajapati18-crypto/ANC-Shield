package com.gp.ancshield.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.gp.ancshield.config.AppConfig
import com.gp.ancshield.data.MainNavTab
import com.gp.ancshield.ui.components.BilingualTitleSubtitle
import com.gp.ancshield.ui.components.ClinicalCard
import com.gp.ancshield.ui.components.ClinicalIconBadge
import com.gp.ancshield.ui.components.ClinicalShieldEmblem
import com.gp.ancshield.ui.theme.AmoledDarkBorder
import com.gp.ancshield.ui.theme.AmoledDarkCardSurface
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
import com.gp.ancshield.ui.theme.StatusCriticalText
import com.gp.ancshield.ui.theme.StatusSafeBg
import com.gp.ancshield.ui.theme.StatusSafeText
import com.gp.ancshield.ui.theme.StatusWarningBg
import com.gp.ancshield.ui.theme.StatusWarningBorder
import com.gp.ancshield.ui.theme.StatusWarningText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavbarHeader(
    activeTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    totalCount: Int,
    dueCount: Int,
    highRiskCount: Int,
    vaccineDue5DaysCount: Int,
    isSyncing: Boolean,
    lastSyncTime: String,
    onAutoSync: () -> Unit,
    onOpenNewMother: () -> Unit,
    onOpenImportModal: () -> Unit,
    onOpenMonthlySummary: () -> Unit,
    onOpenGeminiChat: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenChangePin: () -> Unit = {},
    onLockApp: () -> Unit = {},
    onRequestClearVillageData: () -> Unit = {},
    pendingSyncCount: Int = 0,
    isQueueDraining: Boolean = false,
    lastQueueSyncError: String? = null,
    isNetworkAvailable: Boolean = true,
    onToggleOfflineMode: () -> Unit = {},
    onSyncQueueNow: () -> Unit = onAutoSync,
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    currentUserEmail: String? = null,
    onSignOut: (() -> Unit)? = null,
    roleBadgeLabel: String = "",
    isAdminRole: Boolean = true,
    onOpenTeamPanel: (() -> Unit)? = null,
    onCheckForUpdates: () -> Unit = {},
    isCheckingForUpdate: Boolean = false,
    availableUpdateVersion: String? = null,
    reminderSummaryLabel: String = "",
    onOpenReminderSettings: (() -> Unit)? = null
) {
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAboutAppDialog by remember { mutableStateOf(false) }
    val isDark = LocalAmoledDarkMode.current

    Surface(
        color = if (isDark) AmoledDarkCardSurface else ClinicalCardSurface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            // Subtle 2.dp Deep Medical Teal top hairline bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MedicalTealPrimary)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ClinicalShieldEmblem(size = 32.dp, cornerRadius = 9.dp)

                    Column(
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "ANC Shield • ${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM")}",
                                style = TextStyle(
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    lineHeight = 17.sp,
                                    color = if (isDark) Color.White else ClinicalPrimaryText,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (roleBadgeLabel.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isAdminRole) SoftMintContainer else StatusAiBg,
                                    modifier = Modifier
                                        .border(
                                            0.8.dp,
                                            if (isAdminRole) SoftMintBorder else StatusAiText.copy(alpha = 0.28f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable(enabled = isAdminRole && onOpenTeamPanel != null) {
                                            onOpenTeamPanel?.invoke()
                                        }
                                        .testTag("header_role_badge")
                                ) {
                                    Text(
                                        text = roleBadgeLabel,
                                        style = TextStyle(
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 8.5.sp,
                                            lineHeight = 11.sp,
                                            color = if (isAdminRole) MedicalTealPrimary else StatusAiText
                                        ),
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onToggleOfflineMode() }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isNetworkAvailable) StatusSafeText else StatusWarningText)
                            )
                            Text(
                                text = when {
                                    isSyncing -> "Syncing..."
                                    !isNetworkAvailable -> "Offline • $pendingSyncCount pending"
                                    pendingSyncCount > 0 -> "$pendingSyncCount pending sync"
                                    else -> "Synced • $lastSyncTime"
                                },
                                style = TextStyle(
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp,
                                    lineHeight = 13.sp,
                                    color = if (!isNetworkAvailable) StatusWarningText else ClinicalSecondaryText,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Right Action Controls: [Sync], [AI Assistant], [New Registration], [Settings/Export Sheet]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // 1. Sync Button (34.dp rounded badge, 18.dp icon)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (pendingSyncCount > 0) StatusWarningBg else SoftMintContainer,
                        modifier = Modifier
                            .size(width = if (pendingSyncCount > 0) 48.dp else 34.dp, height = 34.dp)
                            .border(
                                1.dp,
                                if (pendingSyncCount > 0) StatusWarningBorder else SoftMintBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onAutoSync() }
                            .testTag("nav_manual_sync_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = if (pendingSyncCount > 0) 6.dp else 0.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = "Manual Sync",
                                tint = if (pendingSyncCount > 0) StatusWarningText else MedicalTealPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            if (pendingSyncCount > 0) {
                                Text(
                                    text = if (isSyncing) "…" else "$pendingSyncCount",
                                    style = TextStyle(
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = StatusWarningText,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // 2. AI Assistant Pill (34.dp circle, 18.dp icon)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(StatusAiBg)
                            .clickable { onOpenGeminiChat() }
                            .testTag("nav_gemini_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "TeCHO+ AI Assistant",
                            tint = StatusAiText,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // 3. Quick New Mother Registration (34.dp circle, 18.dp icon)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MedicalTealPrimary)
                            .clickable { onOpenNewMother() }
                            .testTag("nav_new_mother_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New Mother Registration",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // 4. Settings / Export Sheet Trigger Button (34.dp circle, 18.dp icon)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ClinicalSubtleSurface)
                            .border(1.dp, ClinicalHairlineBorder, CircleShape)
                            .clickable { showSettingsSheet = true }
                            .testTag("nav_more_menu_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Settings & Export Sheet",
                            tint = ClinicalPrimaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                color = if (isDark) AmoledDarkBorder else ClinicalHairlineBorder,
                thickness = 1.dp
            )

            // Global Offline / Pending Sync Queue Status Bar
            val showQueueBar = !isNetworkAvailable || pendingSyncCount > 0 || isQueueDraining
            AnimatedVisibility(
                visible = showQueueBar,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val barBg = when {
                    isQueueDraining -> SoftMintContainer
                    !isNetworkAvailable || pendingSyncCount > 0 -> StatusWarningBg
                    else -> SoftMintContainer
                }
                val barFg = when {
                    isQueueDraining -> MedicalTealPrimary
                    else -> StatusWarningText
                }
                val barBorder = when {
                    isQueueDraining -> SoftMintBorder
                    else -> StatusWarningBorder
                }
                val statusLabel = when {
                    isQueueDraining -> "Syncing $pendingSyncCount pending changes…"
                    !isNetworkAvailable && pendingSyncCount > 0 -> "Offline • $pendingSyncCount Pending Sync"
                    !isNetworkAvailable -> "Offline • Changes saved locally"
                    !lastQueueSyncError.isNullOrBlank() -> "$pendingSyncCount Pending Sync • Retry"
                    else -> "$pendingSyncCount Pending Sync"
                }

                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(barBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("global_sync_status_bar"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (isQueueDraining) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(13.dp),
                                    strokeWidth = 1.8.dp,
                                    color = barFg
                                )
                            } else {
                                Icon(
                                    imageVector = if (!isNetworkAvailable) Icons.Default.CloudOff else Icons.Default.WarningAmber,
                                    contentDescription = statusLabel,
                                    tint = barFg,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = statusLabel,
                                style = TextStyle(
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    color = barFg,
                                    fontFeatureSettings = "tnum"
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isNetworkAvailable && pendingSyncCount > 0 && !isQueueDraining) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MedicalTealPrimary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onSyncQueueNow() }
                                    .testTag("global_sync_now_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Sync Now",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Sync Now",
                                        style = TextStyle(
                                            fontFamily = PlusJakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            color = Color.White
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = barBorder, thickness = 1.dp)
                }
            }
        }
    }

    // Settings & Export Sheet
    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (isDark) AmoledDarkCardSurface else ClinicalCardSurface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClinicalIconBadge(
                            icon = Icons.Default.Settings,
                            tint = MedicalTealPrimary,
                            containerColor = SoftMintContainer,
                            badgeSize = 36.dp,
                            iconSize = 20.dp
                        )
                        BilingualTitleSubtitle(
                            gujaratiTitle = "સેટિંગ્સ અને ડેટા નિકાસ",
                            englishSubtitle = "Clinical Suite Settings, Exports & Security"
                        )
                    }
                    IconButton(
                        onClick = { showSettingsSheet = false },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = ClinicalSecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = ClinicalHairlineBorder, thickness = 1.dp)

                // Item 1: Export & Reports
                ClinicalCard {
                    BilingualTitleSubtitle(
                        gujaratiTitle = "૧. રિપોર્ટ અને ડેટા નિકાસ / આયાત",
                        englishSubtitle = "Reports, PDF Export, Excel CSV & Sheet Sync"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.PictureAsPdf,
                            label = "PDF રિપોર્ટ",
                            tint = StatusCriticalText,
                            bg = StatusCriticalBg,
                            onClick = {
                                showSettingsSheet = false
                                onExportPdf()
                            }
                        )
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Download,
                            label = "Excel (.csv)",
                            tint = StatusSafeText,
                            bg = StatusSafeBg,
                            onClick = {
                                showSettingsSheet = false
                                onExportCsv()
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Description,
                            label = "માસિક સમીક્ષા",
                            tint = MedicalTealPrimary,
                            bg = SoftMintContainer,
                            onClick = {
                                showSettingsSheet = false
                                onOpenMonthlySummary()
                            }
                        )
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.UploadFile,
                            label = "Sheet / ZIP બેકઅપ",
                            tint = StatusAiText,
                            bg = StatusAiBg,
                            onClick = {
                                showSettingsSheet = false
                                onOpenImportModal()
                            }
                        )
                    }
                }

                // Item 2: Display Theme (Daylight / AMOLED Dark Mode) & Security PIN
                ClinicalCard {
                    BilingualTitleSubtitle(
                        gujaratiTitle = "૨. ડિસ્પ્લે થીમ અને એપ સુરક્ષા",
                        englishSubtitle = "Clinical Daylight / AMOLED Dark Mode & PIN Lock"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            label = if (isDarkMode) "Daylight Mode" else "AMOLED Dark",
                            tint = StatusAiText,
                            bg = StatusAiBg,
                            onClick = {
                                onToggleDarkMode()
                            }
                        )
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Key,
                            label = "PIN બદલો",
                            tint = MedicalTealPrimary,
                            bg = SoftMintContainer,
                            onClick = {
                                showSettingsSheet = false
                                onOpenChangePin()
                            }
                        )
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Lock,
                            label = "એપ લોક કરો",
                            tint = StatusCriticalText,
                            bg = StatusCriticalBg,
                            onClick = {
                                showSettingsSheet = false
                                onLockApp()
                            }
                        )
                    }
                    if (onSignOut != null) {
                        HorizontalDivider(color = ClinicalHairlineBorder, thickness = 1.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Firebase Google Account",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = ClinicalSecondaryText
                                )
                                Text(
                                    text = currentUserEmail ?: "Signed In",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isDark) Color.White else ClinicalPrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SettingsActionChip(
                                icon = Icons.AutoMirrored.Filled.Logout,
                                label = "સાઇન આઉટ",
                                tint = StatusCriticalText,
                                bg = StatusCriticalBg,
                                onClick = {
                                    showSettingsSheet = false
                                    onSignOut()
                                },
                                modifier = Modifier.testTag("settings_sign_out_btn")
                            )
                        }
                    }
                }

                // Admin & Team Management Panel (CHO Admin Only)
                if (isAdminRole && onOpenTeamPanel != null) {
                    ClinicalCard(
                        onClick = {
                            showSettingsSheet = false
                            onOpenTeamPanel()
                        },
                        containerColor = SoftMintContainer,
                        borderColor = SoftMintBorder,
                        modifier = Modifier.testTag("menu_admin_team_panel_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClinicalIconBadge(
                                icon = Icons.Default.AdminPanelSettings,
                                tint = MedicalTealPrimary,
                                containerColor = Color.White
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Admin & Team Panel (ANM ટીમ)",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MedicalTealPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Centre Join Code, ANM list & Enable/Disable access",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 11.sp,
                                    color = ClinicalSecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Hourly Pending-Entries Reminder Settings Entry
                if (onOpenReminderSettings != null) {
                    ClinicalCard(
                        onClick = {
                            showSettingsSheet = false
                            onOpenReminderSettings()
                        },
                        containerColor = SoftMintContainer,
                        borderColor = SoftMintBorder,
                        modifier = Modifier.testTag("menu_reminder_settings_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ClinicalIconBadge(
                                icon = Icons.Default.CalendarMonth,
                                tint = MedicalTealPrimary,
                                containerColor = Color.White
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pending Alerts (દર કલાકે રિમાઇન્ડર)",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MedicalTealPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = reminderSummaryLabel.ifBlank { "9:00 AM – 5:00 PM • Every 1 hr" },
                                    fontFamily = PlusJakartaFontFamily,
                                    fontSize = 11.sp,
                                    color = ClinicalSecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Item 3: Village Data & Offline Room DB Reset
                ClinicalCard {
                    BilingualTitleSubtitle(
                        gujaratiTitle = if (isAdminRole) "૩. Room DB મોડ અને ગામનો ડેટા રીસેટ" else "૩. Room DB ઓફલાઇન મોડ",
                        englishSubtitle = if (isAdminRole) "Offline Database Mode & Village Data Reset" else "Offline Database Mode (ANM Field)"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsActionChip(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.CloudSync,
                            label = if (isNetworkAvailable) "ઓફલાઇન મોડ" else "ઓનલાઇન મોડ",
                            tint = if (isNetworkAvailable) StatusWarningText else StatusSafeText,
                            bg = if (isNetworkAvailable) StatusWarningBg else StatusSafeBg,
                            onClick = {
                                showSettingsSheet = false
                                onToggleOfflineMode()
                            }
                        )
                        if (isAdminRole) {
                            SettingsActionChip(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_clear_village_data_btn"),
                                icon = Icons.Default.DeleteForever,
                                label = "ગામનો ડેટા સાફ કરો",
                                tint = StatusCriticalText,
                                bg = StatusCriticalBg,
                                onClick = {
                                    showSettingsSheet = false
                                    onRequestClearVillageData()
                                }
                            )
                        }
                    }
                }

                // Item 4: App Version, Check for Updates & About App Dialog Trigger
                ClinicalCard(
                    containerColor = SoftMintContainer,
                    borderColor = SoftMintBorder,
                    modifier = Modifier.testTag("menu_about_app_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                showSettingsSheet = false
                                showAboutAppDialog = true
                            }
                            .testTag("menu_about_app_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ClinicalIconBadge(
                                icon = Icons.Default.Info,
                                tint = MedicalTealPrimary,
                                containerColor = Color.White,
                                badgeSize = 36.dp,
                                iconSize = 20.dp
                            )
                            BilingualTitleSubtitle(
                                gujaratiTitle = "૪. એપ વિશે અને અપડેટ (${AppConfig.DISPLAY_VERSION})",
                                englishSubtitle = "${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • TeCHO+ Protocol",
                                gujaratiColor = ClinicalPrimaryText,
                                englishColor = ClinicalSecondaryText
                            )
                        }
                        if (!availableUpdateVersion.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = StatusWarningBg,
                                modifier = Modifier.border(1.dp, StatusWarningBorder, RoundedCornerShape(99.dp))
                            ) {
                                Text(
                                    text = "v$availableUpdateVersion",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = StatusWarningText,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Text(
                                text = AppConfig.DISPLAY_VERSION,
                                style = TextStyle(
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MedicalTealPrimary
                                )
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsActionChip(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_check_updates_btn"),
                            icon = Icons.Default.SystemUpdate,
                            label = if (isCheckingForUpdate) "Checking..." else "Check for Updates",
                            tint = MedicalTealPrimary,
                            bg = Color.White,
                            onClick = { onCheckForUpdates() }
                        )
                        SettingsActionChip(
                            modifier = Modifier.testTag("settings_about_us_btn"),
                            icon = Icons.Default.Info,
                            label = "About Us",
                            tint = ClinicalPrimaryText,
                            bg = Color.White,
                            onClick = {
                                showSettingsSheet = false
                                showAboutAppDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAboutAppDialog) {
        AboutAppDialog(
            isCheckingForUpdate = isCheckingForUpdate,
            availableUpdateVersion = availableUpdateVersion,
            onCheckForUpdates = onCheckForUpdates,
            onDismiss = { showAboutAppDialog = false }
        )
    }
}

@Composable
private fun SettingsActionChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = modifier
            .border(1.dp, tint.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = NotoGujaratiFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = tint,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AboutAppDialog(
    isCheckingForUpdate: Boolean = false,
    availableUpdateVersion: String? = null,
    onCheckForUpdates: () -> Unit = {},
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ClinicalCardSurface,
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .border(1.dp, ClinicalHairlineBorder, RoundedCornerShape(16.dp))
                .testTag("about_app_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClinicalShieldEmblem(size = 56.dp, cornerRadius = 16.dp)

                Text(
                    text = "સગર્ભા બહેનોનો અહેવાલ & MH Concurrent Section",
                    style = TextStyle(
                        fontFamily = NotoGujaratiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = ClinicalPrimaryText
                    ),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (!availableUpdateVersion.isNullOrBlank()) StatusWarningBg else SoftMintContainer,
                    modifier = Modifier.border(
                        1.dp,
                        if (!availableUpdateVersion.isNullOrBlank()) StatusWarningBorder else SoftMintBorder,
                        RoundedCornerShape(99.dp)
                    )
                ) {
                    Text(
                        text = if (!availableUpdateVersion.isNullOrBlank()) {
                            "Installed ${AppConfig.DISPLAY_VERSION} • Update v$availableUpdateVersion available"
                        } else {
                            "ANC Shield ${AppConfig.DISPLAY_VERSION}"
                        },
                        style = TextStyle(
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (!availableUpdateVersion.isNullOrBlank()) StatusWarningText else MedicalTealPrimary,
                            fontFeatureSettings = "tnum"
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("about_app_version_badge")
                    )
                }

                Text(
                    text = "${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • Healthy Mother, Brighter Tomorrow",
                    style = TextStyle(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = ClinicalSecondaryText
                    ),
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SoftMintContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SoftMintBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MedicalTealPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "© 2026 ANC Shield • ${com.gp.ancshield.domain.AamProfileContext.displaySignature()}",
                            style = TextStyle(
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MedicalTealPrimary,
                                fontFeatureSettings = "tnum"
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onCheckForUpdates() },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SoftMintBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("about_check_updates_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = null,
                        tint = MedicalTealPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCheckingForUpdate) "Checking for updates..." else "Check for Updates",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MedicalTealPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalTealPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "બંધ કરો (Close)",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * 5-Module Executive Bottom Navigation Bar:
 * 1. Command Center (Home)
 * 2. Register (ANC/PNC)
 * 3. Care & Due (Triage/Vaccines)
 * 4. Analytics (MH/NQAS)
 * 5. Clinical Suite (Calculators/Exports/Settings)
 */
@Composable
fun AncBottomNavigationBar(
    activeTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    dueCount: Int,
    vaccineDue5DaysCount: Int
) {
    val isDark = LocalAmoledDarkMode.current
    val totalCareDueBadge = dueCount + vaccineDue5DaysCount

    Surface(
        shadowElevation = 2.dp,
        color = if (isDark) AmoledDarkCardSurface else ClinicalCardSurface
    ) {
        Column {
            HorizontalDivider(
                color = if (isDark) AmoledDarkBorder else ClinicalHairlineBorder,
                thickness = 1.dp
            )
            NavigationBar(
                containerColor = if (isDark) AmoledDarkCardSurface else ClinicalCardSurface,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                // 1. Command Center (Home)
                val isHomeSelected = activeTab == MainNavTab.COMMAND_CENTER
                NavigationBarItem(
                    selected = isHomeSelected,
                    onClick = { onSelectTab(MainNavTab.COMMAND_CENTER) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Dashboard,
                            contentDescription = "Command Center (Home)",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Home",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 10.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isHomeSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MedicalTealPrimary,
                        selectedTextColor = MedicalTealPrimary,
                        indicatorColor = SoftMintContainer,
                        unselectedIconColor = ClinicalSecondaryText,
                        unselectedTextColor = ClinicalSecondaryText
                    ),
                    modifier = Modifier.testTag("tab_command_center")
                )

                // 2. Register (ANC/PNC)
                val isRegisterSelected = activeTab == MainNavTab.REPORT
                NavigationBarItem(
                    selected = isRegisterSelected,
                    onClick = { onSelectTab(MainNavTab.REPORT) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Register (ANC/PNC)",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Register",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 10.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isRegisterSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MedicalTealPrimary,
                        selectedTextColor = MedicalTealPrimary,
                        indicatorColor = SoftMintContainer,
                        unselectedIconColor = ClinicalSecondaryText,
                        unselectedTextColor = ClinicalSecondaryText
                    ),
                    modifier = Modifier.testTag("tab_report")
                )

                // 3. Care & Due (Triage/Vaccines)
                val isCareDueSelected = activeTab == MainNavTab.DUE || activeTab == MainNavTab.VACCINE
                NavigationBarItem(
                    selected = isCareDueSelected,
                    onClick = { onSelectTab(MainNavTab.DUE) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (totalCareDueBadge > 0) {
                                    Badge(
                                        containerColor = StatusCriticalText,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = "$totalCareDueBadge",
                                            style = TextStyle(
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.FactCheck,
                                contentDescription = "Care & Due (Triage/Vaccines)",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = "Care & Due",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isCareDueSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MedicalTealPrimary,
                        selectedTextColor = MedicalTealPrimary,
                        indicatorColor = SoftMintContainer,
                        unselectedIconColor = ClinicalSecondaryText,
                        unselectedTextColor = ClinicalSecondaryText
                    ),
                    modifier = Modifier.testTag("tab_due")
                )

                // 4. Analytics (MH/NQAS)
                val isAnalyticsSelected = activeTab == MainNavTab.MH
                NavigationBarItem(
                    selected = isAnalyticsSelected,
                    onClick = { onSelectTab(MainNavTab.MH) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.MonitorHeart,
                            contentDescription = "Analytics (MH/NQAS)",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Analytics",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 10.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isAnalyticsSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MedicalTealPrimary,
                        selectedTextColor = MedicalTealPrimary,
                        indicatorColor = SoftMintContainer,
                        unselectedIconColor = ClinicalSecondaryText,
                        unselectedTextColor = ClinicalSecondaryText
                    ),
                    modifier = Modifier.testTag("tab_mh")
                )

                // 5. Clinical Suite (Calculators/Exports/Settings)
                val isSuiteSelected = activeTab == MainNavTab.FORMULAS
                NavigationBarItem(
                    selected = isSuiteSelected,
                    onClick = { onSelectTab(MainNavTab.FORMULAS) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Clinical Suite",
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Suite",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 10.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isSuiteSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MedicalTealPrimary,
                        selectedTextColor = MedicalTealPrimary,
                        indicatorColor = SoftMintContainer,
                        unselectedIconColor = ClinicalSecondaryText,
                        unselectedTextColor = ClinicalSecondaryText
                    ),
                    modifier = Modifier.testTag("tab_formulas")
                )
            }
        }
    }
}
