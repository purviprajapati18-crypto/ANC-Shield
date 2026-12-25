package com.gp.ancshield.ui.modals

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.gp.ancshield.domain.PendingEntriesReminderScheduler
import com.gp.ancshield.domain.ReminderScheduleConfig
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFamily
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal200
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderScheduleSettingsModal(
    initialConfig: ReminderScheduleConfig,
    onDismiss: () -> Unit,
    onSave: (ReminderScheduleConfig) -> Unit,
    onSendTestAlert: () -> Unit
) {
    val context = LocalContext.current
    var draft by remember(initialConfig) { mutableStateOf(initialConfig.normalized()) }
    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val previewSlots = remember(draft) {
        PendingEntriesReminderScheduler.generateDailyTriggerTimes(draft)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = Color.White,
            tabletMaxWidth = 560.dp,
            tabletMaxHeightFraction = 0.90f
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(color = Teal50, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White)
                                    .border(1.dp, Teal200, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (draft.enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                    contentDescription = "Reminders",
                                    tint = if (draft.enabled) Teal700 else Stone500,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Pending Entries Reminders",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = Teal800,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "દર કલાકે બાકી એન્ટ્રી એલર્ટ (9 AM – 5 PM)",
                                    fontSize = 11.sp,
                                    color = Stone700,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("reminder_settings_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Stone700)
                        }
                    }
                }
                HorizontalDivider(color = Stone200, thickness = 1.dp)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Amber50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Amber100, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "નોટિફિકેશન મેળવવા માટે પરમિશન આપો.",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Amber800,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Amber800),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Allow", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Master Enable Toggle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (draft.enabled) Emerald50 else Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (draft.enabled) Emerald100 else Stone200, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (draft.enabled) "Hourly Alerts Active" else "Hourly Alerts Paused",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    color = if (draft.enabled) Emerald700 else Stone700
                                )
                                Text(
                                    text = PendingEntriesReminderScheduler.formatScheduleSummary(draft),
                                    fontSize = 11.sp,
                                    color = Stone700
                                )
                            }
                            Switch(
                                checked = draft.enabled,
                                onCheckedChange = { draft = draft.copy(enabled = it) },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = Emerald600,
                                    checkedThumbColor = Color.White
                                ),
                                modifier = Modifier.testTag("reminder_master_switch")
                            )
                        }
                    }

                    // Start / End Time Pickers
                    Text(
                        text = "સમય મર્યાદા / Active Hours Window",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Stone900
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TimeSlotCard(
                            label = "Start Time",
                            timeText = PendingEntriesReminderScheduler.formatTime12h(draft.startHour, draft.startMinute),
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        draft = draft.copy(startHour = h, startMinute = m).normalized()
                                    },
                                    draft.startHour,
                                    draft.startMinute,
                                    false
                                ).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reminder_start_time_btn")
                        )
                        TimeSlotCard(
                            label = "End Time",
                            timeText = PendingEntriesReminderScheduler.formatTime12h(draft.endHour, draft.endMinute),
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        draft = draft.copy(endHour = h, endMinute = m).normalized()
                                    },
                                    draft.endHour,
                                    draft.endMinute,
                                    false
                                ).show()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reminder_end_time_btn")
                        )
                    }

                    // Interval Selector
                    Text(
                        text = "કેટલા સમયે એલર્ટ / Repeat Interval",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Stone900
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PendingEntriesReminderScheduler.ALLOWED_INTERVALS_MINUTES.forEach { mins ->
                            val selected = draft.intervalMinutes == mins
                            val label = when (mins) {
                                60 -> "1 hr"
                                120 -> "2 hr"
                                180 -> "3 hr"
                                else -> "$mins min"
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Teal700 else Stone50,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(1.dp, if (selected) Teal700 else Stone200, RoundedCornerShape(10.dp))
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { draft = draft.copy(intervalMinutes = mins) }
                                    .testTag("reminder_interval_$mins")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = if (selected) Color.White else Stone700,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    // Live Preview Chips
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "દૈનિક એલર્ટ સમય (${previewSlots.size} alerts/day):",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Stone700
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                previewSlots.take(16).forEach { (h, m) ->
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color.White,
                                        modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(6.dp))
                                    ) {
                                        Text(
                                            text = PendingEntriesReminderScheduler.formatTime12h(h, m),
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Teal800,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (previewSlots.size > 16) {
                                    Text(
                                        text = "+${previewSlots.size - 16} more",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Stone500,
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Categories to include
                    Text(
                        text = "કઈ બાકી એન્ટ્રીઓ જણાવવી / Included Alerts",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Stone900
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                    ) {
                        Column {
                            CategoryToggleRow(
                                title = "PNC Home Visits Due / Overdue",
                                subtitle = "D1, D3, D7, D14, D21, D28, D42",
                                checked = draft.includePncPending,
                                onCheckedChange = { draft = draft.copy(includePncPending = it) }
                            )
                            HorizontalDivider(color = Stone100)
                            CategoryToggleRow(
                                title = "Visits Missing Photo Proof",
                                subtitle = "ફોટો પ્રૂફ વગરની પૂર્ણ વિઝિટ",
                                checked = draft.includeMissingPhotoProof,
                                onCheckedChange = { draft = draft.copy(includeMissingPhotoProof = it) }
                            )
                            HorizontalDivider(color = Stone100)
                            CategoryToggleRow(
                                title = "Infant / Child Vaccines Due",
                                subtitle = "BCG, OPV, Penta, RVV, PCV, MR-1",
                                checked = draft.includeInfantVaccinePending,
                                onCheckedChange = { draft = draft.copy(includeInfantVaccinePending = it) }
                            )
                            HorizontalDivider(color = Stone100)
                            CategoryToggleRow(
                                title = "Pending / Missed ANC Visits",
                                subtitle = "Missed, Active & Upcoming 3-day ANC",
                                checked = draft.includeAncPending,
                                onCheckedChange = { draft = draft.copy(includeAncPending = it) }
                            )
                            HorizontalDivider(color = Stone100)
                            CategoryToggleRow(
                                title = "Overdue Td-1 / Td-2 Vaccines",
                                subtitle = "સગર્ભા માતાની બાકી Td રસી",
                                checked = draft.includeTdOverdue,
                                onCheckedChange = { draft = draft.copy(includeTdOverdue = it) }
                            )
                            HorizontalDivider(color = Stone100)
                            CategoryToggleRow(
                                title = "Notification Sound",
                                subtitle = "Off = silent notification drawer alert",
                                checked = draft.soundEnabled,
                                onCheckedChange = { draft = draft.copy(soundEnabled = it) }
                            )
                        }
                    }

                    // Quick Reset Default button
                    OutlinedButton(
                        onClick = { draft = ReminderScheduleConfig() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reminder_reset_default_btn")
                    ) {
                        Text(
                            text = "Reset Default (9:00 AM – 5:00 PM, Every 1 hr)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Teal800
                        )
                    }
                }

                HorizontalDivider(color = Stone200, thickness = 1.dp)

                // Footer Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onSendTestAlert()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("reminder_test_now_btn")
                    ) {
                        Text("Test Now", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Teal800, maxLines = 1, softWrap = false)
                    }

                    Button(
                        onClick = {
                            val normalized = draft.normalized()
                            if (normalized.enabled && !hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onSave(normalized)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal700, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reminder_save_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Schedule", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeSlotCard(
    label: String,
    timeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Teal50,
        modifier = modifier
            .border(1.dp, Teal200, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.AccessTime, contentDescription = label, tint = Teal700, modifier = Modifier.size(18.dp))
            Column {
                Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = Stone700)
                Text(
                    text = timeText,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Teal800,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun CategoryToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Stone900)
            Text(subtitle, fontSize = 10.5.sp, color = Stone500)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Teal700,
                checkedThumbColor = Color.White
            )
        )
    }
}
