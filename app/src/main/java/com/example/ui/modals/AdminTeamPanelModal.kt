package com.gp.ancshield.ui.modals

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.config.AppConfig
import com.gp.ancshield.domain.AamCentre
import com.gp.ancshield.domain.ActivityLogEntry
import com.gp.ancshield.domain.AppUpdateConfig
import com.gp.ancshield.domain.AppUpdateHelper
import com.gp.ancshield.domain.UserProfile
import com.gp.ancshield.domain.UserRole
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminTeamPanelModal(
    currentUser: UserProfile,
    centre: AamCentre?,
    members: List<UserProfile>,
    activityLogs: List<ActivityLogEntry> = emptyList(),
    needsReviewRecordIds: Set<String> = emptySet(),
    onOpenMotherRecord: (recordId: String) -> Unit = {},
    onToggleMemberActive: (targetUid: String, active: Boolean) -> Unit,
    onUpdateCentreProfile: (
        centreName: String,
        phcName: String,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit = { _, _, _ -> },
    latestBroadcastUpdate: AppUpdateConfig? = null,
    isBroadcastingUpdate: Boolean = false,
    onBroadcastUpdate: (
        versionName: String,
        versionCode: Int,
        apkUrl: String,
        releaseNotes: String,
        isMandatory: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit = { _, _, _, _, _, _ -> },
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copiedCode by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: Team & Join Code, 1: Live Activity Feed, 2: APK Update Broadcast
    var editCentreName by remember(centre?.centreName) { mutableStateOf(centre?.centreName.orEmpty()) }
    var editPhcName by remember(centre?.phcName) { mutableStateOf(centre?.phcName.orEmpty()) }
    var isSavingProfile by remember { mutableStateOf(false) }
    var profileSavedMsg by remember { mutableStateOf<String?>(null) }
    val joinCodeDisplay = centre?.formattedJoinCode.orEmpty().ifBlank { currentUser.joinCode }
    val timeFormatter = remember { SimpleDateFormat("dd MMM • hh:mm a", Locale.US) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            tabletMaxWidth = 580.dp,
            tabletMaxHeightFraction = 0.88f,
            fillHeightOnTablet = true
        ) { _ ->
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Teal800)
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin & Team Panel",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Admin & Team Panel",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${centre?.displayLocation ?: "Ayushman Arogya Mandir"} • ${needsReviewRecordIds.size} pending review",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("team_panel_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                // 3-Tab Switcher: Team & Join Code | Live Activity Feed | APK Update
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AdminPanelTabPill(
                        selected = activeTab == 0,
                        icon = Icons.Default.Group,
                        label = "Team (${members.size})",
                        badgeCount = 0,
                        onClick = { activeTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_tab_team")
                    )
                    AdminPanelTabPill(
                        selected = activeTab == 1,
                        icon = Icons.Default.History,
                        label = "Activity",
                        badgeCount = needsReviewRecordIds.size,
                        onClick = { activeTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_tab_activity_feed")
                    )
                    AdminPanelTabPill(
                        selected = activeTab == 2,
                        icon = Icons.Default.SystemUpdate,
                        label = "APK Update",
                        badgeCount = 0,
                        onClick = { activeTab = 2 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_tab_apk_update")
                    )
                }

                // Body
                if (activeTab == 0) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Join Code Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Teal50,
                                border = BorderStroke(1.dp, Teal600.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Centre Join Code (ANM Invite)",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Teal900
                                            )
                                            Text(
                                                text = "ANM એપમાં આ કોડ નાખીને લાઈવ રજિસ્ટર સાથે જોડાઈ શકશે.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Teal800
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color.White,
                                            border = BorderStroke(1.dp, Teal700.copy(alpha = 0.4f))
                                        ) {
                                            Text(
                                                text = joinCodeDisplay.ifBlank { "------" },
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Teal900,
                                                letterSpacing = 2.sp,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText("Join Code", joinCodeDisplay))
                                                copiedCode = true
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Teal700,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("team_panel_copy_code_btn")
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                if (copiedCode) "Copied!" else "Copy Code",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val shareText = "ANC Shield • ${centre?.displayLocation ?: "Ayushman Arogya Mandir"}\nANM Join Code: $joinCodeDisplay\nLogin પછી 'Join Existing AAM (ANM Staff)' પસંદ કરીને આ કોડ દાખલ કરો."
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Share ANM Join Code"))
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("team_panel_share_code_btn")
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Share", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }

                        // Editable AAM Profile Card
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "AAM Profile (Center Name & PHC)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Teal900
                                    )
                                    OutlinedTextField(
                                        value = editCentreName,
                                        onValueChange = {
                                            editCentreName = it
                                            profileSavedMsg = null
                                        },
                                        label = { Text("AAM / Sub-Centre Name *") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("team_panel_aam_name_input")
                                    )
                                    OutlinedTextField(
                                        value = editPhcName,
                                        onValueChange = {
                                            editPhcName = it
                                            profileSavedMsg = null
                                        },
                                        label = { Text("PHC / CHC Name (Optional)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("team_panel_phc_name_input")
                                    )
                                    if (!profileSavedMsg.isNullOrBlank()) {
                                        Text(
                                            text = profileSavedMsg.orEmpty(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Emerald700,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            isSavingProfile = true
                                            profileSavedMsg = null
                                            onUpdateCentreProfile(editCentreName.trim(), editPhcName.trim()) { res ->
                                                isSavingProfile = false
                                                res.onSuccess {
                                                    profileSavedMsg = "✓ AAM પ્રોફાઈલ સાચવાઈ ગઈ!"
                                                }
                                            }
                                        },
                                        enabled = !isSavingProfile && editCentreName.trim().length >= 2 &&
                                            (editCentreName.trim() != centre?.centreName.orEmpty() ||
                                                editPhcName.trim() != centre?.phcName.orEmpty()),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Teal700,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("team_panel_save_aam_profile_btn")
                                    ) {
                                        if (isSavingProfile) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = Color.White
                                            )
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        Text(
                                            "Save AAM Profile",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // Members Section
                        item {
                            Text(
                                text = "Linked Team Members (${members.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (members.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "હજુ સુધી કોઈ ANM જોડાઈ નથી. ઉપરનો Join Code શેર કરીને ટીમને ઉમેરો.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(members, key = { it.uid }) { member ->
                                val isSelf = member.uid == currentUser.uid
                                val isAdminMember = member.role == UserRole.ADMIN
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (member.isActive) MaterialTheme.colorScheme.outlineVariant
                                        else Rose500.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isAdminMember) Teal700.copy(alpha = 0.14f)
                                                    else Indigo600.copy(alpha = 0.14f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isAdminMember) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                                                contentDescription = member.role.badgeLabel,
                                                tint = if (isAdminMember) Teal700 else Indigo600,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = member.name.ifBlank { member.email.substringBefore("@") } + if (isSelf) " (You)" else "",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = member.email,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (isAdminMember) Teal50 else StatusAiBg
                                                ) {
                                                    Text(
                                                        text = member.role.badgeLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isAdminMember) Teal800 else Indigo600,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (member.isActive) Emerald50 else Rose50
                                                ) {
                                                    Text(
                                                        text = if (member.isActive) "Active" else "Disabled",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (member.isActive) Emerald700 else Rose700,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        if (!isSelf) {
                                            Switch(
                                                checked = member.isActive,
                                                onCheckedChange = { checked ->
                                                    onToggleMemberActive(member.uid, checked)
                                                },
                                                modifier = Modifier.testTag("team_member_toggle_${member.uid}")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (activeTab == 1) {
                    // Tab 1: Live ANM Activity Feed
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Emerald50,
                                border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Emerald600)
                                    )
                                    Text(
                                        text = "Real-time sync active • કોઈ પણ એન્ટ્રી પર ટેપ કરી માતાનું કાર્ડ ખોલો",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Emerald700,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (activityLogs.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text(
                                            text = "હજુ સુધી કોઈ લાઈવ પ્રવૃત્તિ નથી",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "ANM અથવા CHO કોઈ પણ નવી ANC મુલાકાત, Td રસી કે Hb/BP ઉમેરશે ત્યારે અહીં તરત દેખાશે.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(activityLogs, key = { it.logId }) { log ->
                                val isAnm = log.actorRole == UserRole.ANM
                                val isPendingReview = log.recordId in needsReviewRecordIds
                                val formattedTime = remember(log.timestampMillis) {
                                    if (log.timestampMillis > 0L) timeFormatter.format(Date(log.timestampMillis))
                                    else "Just now"
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isPendingReview && isAnm) Amber50 else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isPendingReview && isAnm) Amber600.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onDismiss()
                                            onOpenMotherRecord(log.recordId)
                                        }
                                        .testTag("activity_log_item_${log.logId}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isAnm) Amber100 else Teal50
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isAnm) Icons.Default.Person else Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = if (isAnm) Amber800 else Teal700,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = log.actionSummary,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Stone900,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "${log.actorName} • $formattedTime",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Stone700,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isPendingReview && isAnm) {
                                                    Surface(
                                                        shape = RoundedCornerShape(99.dp),
                                                        color = Amber100
                                                    ) {
                                                        Text(
                                                            text = "Pending Review",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Amber800,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open Mother Card",
                                            tint = Teal700,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Tab 2: CHO/Admin-Only "Push APK Update to All Users" Broadcast Card
                    AdminApkUpdateBroadcastTab(
                        latestBroadcastUpdate = latestBroadcastUpdate,
                        isBroadcasting = isBroadcastingUpdate,
                        timeFormatter = timeFormatter,
                        onBroadcastUpdate = onBroadcastUpdate,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminApkUpdateBroadcastTab(
    latestBroadcastUpdate: AppUpdateConfig?,
    isBroadcasting: Boolean,
    timeFormatter: SimpleDateFormat,
    onBroadcastUpdate: (
        versionName: String,
        versionCode: Int,
        apkUrl: String,
        releaseNotes: String,
        isMandatory: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var versionName by remember { mutableStateOf("") }
    var versionCodeInput by remember { mutableStateOf("") }
    var apkUrl by remember { mutableStateOf("") }
    var releaseNotes by remember { mutableStateOf("") }
    var isMandatory by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var successText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Current Installed & Broadcast Status Banner
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Teal50,
                border = BorderStroke(1.dp, Teal600.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Push APK Update to All Users",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Teal900
                        )
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Teal700.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "Installed ${AppConfig.DISPLAY_VERSION}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Teal800,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = if (latestBroadcastUpdate != null && latestBroadcastUpdate.versionName.isNotBlank()) {
                            val whenText = latestBroadcastUpdate.publishedAt?.toDate()?.let { timeFormatter.format(it) } ?: "recently"
                            "Live broadcast: v${latestBroadcastUpdate.versionName} (code ${latestBroadcastUpdate.versionCode}) • $whenText"
                        } else {
                            "No remote update broadcast yet. Publish a new APK version link below."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Teal800
                    )
                }
            }
        }

        // Form Fields
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = versionName,
                            onValueChange = {
                                versionName = it
                                errorText = null
                                successText = null
                            },
                            label = { Text("New Version Name") },
                            placeholder = { Text("2.1.0") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("broadcast_version_name_input")
                        )
                        OutlinedTextField(
                            value = versionCodeInput,
                            onValueChange = { input ->
                                versionCodeInput = input.filter { it.isDigit() }
                                errorText = null
                                successText = null
                            },
                            label = { Text("Version Code") },
                            placeholder = { Text("210") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("broadcast_version_code_input")
                        )
                    }

                    OutlinedTextField(
                        value = apkUrl,
                        onValueChange = {
                            apkUrl = it
                            errorText = null
                            successText = null
                        },
                        label = { Text("Direct APK Download URL") },
                        placeholder = { Text("https://github.com/.../app-release.apk") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("broadcast_apk_url_input")
                    )

                    OutlinedTextField(
                        value = releaseNotes,
                        onValueChange = {
                            releaseNotes = it
                            errorText = null
                            successText = null
                        },
                        label = { Text("What's New / Release Notes") },
                        placeholder = { Text("• Mamta Day Gujarati PDF export\n• Faster ANM live sync") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("broadcast_release_notes_input")
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isMandatory) Rose50 else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (isMandatory) Rose500.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Mandatory Update",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMandatory) Rose700 else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isMandatory) "Hides the Later button on user phones" else "Users can tap Later and update anytime",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMandatory) Rose700.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isMandatory,
                                onCheckedChange = {
                                    isMandatory = it
                                    successText = null
                                },
                                modifier = Modifier.testTag("broadcast_mandatory_switch")
                            )
                        }
                    }

                    if (!errorText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Rose50,
                            border = BorderStroke(1.dp, Rose500.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorText.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Rose700,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    if (!successText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Emerald50,
                            border = BorderStroke(1.dp, Emerald600.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Emerald700,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = successText.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald700
                                )
                            }
                        }
                    }

                    Button(
                        enabled = !isBroadcasting,
                        onClick = {
                            val validationError = AppUpdateHelper.validateBroadcastDraft(
                                versionName = versionName,
                                versionCodeInput = versionCodeInput,
                                apkUrl = apkUrl,
                                releaseNotes = releaseNotes
                            )
                            if (validationError != null) {
                                errorText = validationError
                                successText = null
                                return@Button
                            }
                            val parsedCode = versionCodeInput.trim().toInt()
                            errorText = null
                            successText = null
                            onBroadcastUpdate(
                                versionName.trim(),
                                parsedCode,
                                apkUrl.trim(),
                                releaseNotes.trim(),
                                isMandatory
                            ) { result ->
                                result.onSuccess {
                                    successText = "Update notification sent to all ANC Shield users!"
                                }.onFailure { err ->
                                    errorText = err.localizedMessage ?: "Failed to broadcast update."
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal700,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("broadcast_update_now_btn")
                    ) {
                        if (isBroadcasting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Broadcasting...",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Broadcast Update Now",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Text(
                        text = "Tip: Saved ANC records, PINs, and proof photos remain safe during APK updates.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminPanelTabPill(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Teal700 else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) Teal700 else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.heightIn(min = 44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = if (selected) Amber100 else Amber600
                ) {
                    Text(
                        text = badgeCount.toString(),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected) Amber800 else Color.White,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}
