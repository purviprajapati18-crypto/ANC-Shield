package com.gp.ancshield.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.config.AppConfig
import com.gp.ancshield.domain.AppUpdateConfig
import com.gp.ancshield.domain.AppUpdateHelper
import com.gp.ancshield.ui.theme.AmoledDarkBorder
import com.gp.ancshield.ui.theme.AmoledDarkCardSurface
import com.gp.ancshield.ui.theme.ClinicalCardSurface
import com.gp.ancshield.ui.theme.ClinicalHairlineBorder
import com.gp.ancshield.ui.theme.ClinicalPrimaryText
import com.gp.ancshield.ui.theme.ClinicalSecondaryText
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.LocalAmoledDarkMode
import com.gp.ancshield.ui.theme.MedicalTealPrimary
import com.gp.ancshield.ui.theme.NotoGujaratiFontFamily
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.SoftMintBorder
import com.gp.ancshield.ui.theme.SoftMintContainer
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800
import com.gp.ancshield.ui.theme.Teal900
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Clean, mobile-friendly modal displayed whenever a newer ANC Shield APK version
 * is broadcast via Firestore (`app_config/anc_shield_latest`).
 */
@Composable
fun AppUpdateModal(
    update: AppUpdateConfig,
    onDownloadAndInstall: () -> Unit,
    onLater: () -> Unit
) {
    val isDark = LocalAmoledDarkMode.current
    val surfaceBg = if (isDark) AmoledDarkCardSurface else ClinicalCardSurface
    val borderColor = if (isDark) AmoledDarkBorder else ClinicalHairlineBorder
    val primaryText = if (isDark) Color.White else ClinicalPrimaryText
    val secondaryText = if (isDark) Color(0xFFCBD5E1) else ClinicalSecondaryText
    val bullets = remember(update.releaseNotes) {
        val parsed = AppUpdateHelper.parseReleaseNotesBullets(update.releaseNotes)
        if (parsed.isNotEmpty()) parsed
        else listOf("Bug fixes, clinical sync improvements, and performance enhancements.")
    }
    val publishedDateLabel = remember(update.publishedAt) {
        val date = update.publishedAt?.toDate() ?: return@remember null
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(date)
    }

    Dialog(
        onDismissRequest = {
            if (!update.isMandatory) onLater()
        },
        properties = DialogProperties(
            dismissOnBackPress = !update.isMandatory,
            dismissOnClickOutside = !update.isMandatory,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = surfaceBg,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 440.dp)
                .testTag("app_update_modal")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (update.isMandatory) Rose700 else Teal800)
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (update.isMandatory) Icons.Default.NewReleases else Icons.Default.SystemUpdate,
                                contentDescription = "Update Available",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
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
                                Text(
                                    text = "Update Available • v${update.versionName}",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = AppConfig.DISPLAY_VERSION,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "v${update.versionName}",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = if (update.isMandatory) "Mandatory" else "Optional",
                                        fontFamily = PlusJakartaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (update.isMandatory) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDark) Rose700.copy(alpha = 0.2f) else Rose50,
                            border = BorderStroke(1.dp, Rose600.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "This is a required update. Please install v${update.versionName} to keep syncing accurately with ${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("your AAM centre")}.",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = if (isDark) Color(0xFFFDA4AF) else Rose700,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }

                    // Release Notes
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "What's New (નવા ફેરફારો)",
                                fontFamily = NotoGujaratiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = primaryText
                            )
                            if (!publishedDateLabel.isNullOrBlank()) {
                                Text(
                                    text = publishedDateLabel,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp,
                                    color = secondaryText
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp)
                                .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                bullets.forEach { bullet ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 6.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(MedicalTealPrimary)
                                        )
                                        Text(
                                            text = bullet,
                                            fontFamily = NotoGujaratiFontFamily,
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.sp,
                                            color = primaryText,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Safety Reassurance Note
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Emerald700.copy(alpha = 0.16f) else SoftMintContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isDark) Emerald600.copy(alpha = 0.4f) else SoftMintBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF6EE7B7) else Teal700,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Your saved ANC records, PIN & proof photos will remain completely safe.",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = if (isDark) Color(0xFFA7F3D0) else Teal900,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Actions
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onDownloadAndInstall,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (update.isMandatory) Rose700 else MedicalTealPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("update_modal_download_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Download & Install APK",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        if (!update.isMandatory) {
                            OutlinedButton(
                                onClick = onLater,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("update_modal_later_btn")
                            ) {
                                Text(
                                    text = "Later",
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = secondaryText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (update.publishedBy.isNotBlank()) {
                        Text(
                            text = "Published by ${update.publishedBy} • Build ${update.versionCode}",
                            fontFamily = PlusJakartaFontFamily,
                            fontSize = 10.sp,
                            color = secondaryText,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}
