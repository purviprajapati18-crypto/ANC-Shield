package com.gp.ancshield.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.ui.theme.AmoledDarkBorder
import com.gp.ancshield.ui.theme.AmoledDarkCardSurface
import com.gp.ancshield.ui.theme.AmoledDarkPrimaryText
import com.gp.ancshield.ui.theme.AmoledDarkSecondaryText
import com.gp.ancshield.ui.theme.ClinicalCardSurface
import com.gp.ancshield.ui.theme.ClinicalHairlineBorder
import com.gp.ancshield.ui.theme.ClinicalPrimaryText
import com.gp.ancshield.ui.theme.ClinicalSecondaryText
import com.gp.ancshield.ui.theme.ClinicalWarmGold
import com.gp.ancshield.ui.theme.LocalAmoledDarkMode
import com.gp.ancshield.ui.theme.MedicalTealPrimary
import com.gp.ancshield.ui.theme.NotoGujaratiFontFamily
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.SoftMintContainer
import com.gp.ancshield.ui.theme.StatusAiBg
import com.gp.ancshield.ui.theme.StatusAiBorder
import com.gp.ancshield.ui.theme.StatusAiText
import com.gp.ancshield.ui.theme.StatusCriticalBg
import com.gp.ancshield.ui.theme.StatusCriticalBorder
import com.gp.ancshield.ui.theme.StatusCriticalText
import com.gp.ancshield.ui.theme.StatusSafeBg
import com.gp.ancshield.ui.theme.StatusSafeBorder
import com.gp.ancshield.ui.theme.StatusSafeText
import com.gp.ancshield.ui.theme.StatusWarningBg
import com.gp.ancshield.ui.theme.StatusWarningBorder
import com.gp.ancshield.ui.theme.StatusWarningText

enum class ClinicalStatusKind {
    SAFE_NORMAL,
    WARNING_DUE,
    HIGH_RISK_CRITICAL,
    AI_ACCENT,
    PRIMARY_TEAL
}

/**
 * Standardized Medical-Grade Card:
 * - Surface: #FFFFFF (or #0B111E in AMOLED Dark Mode)
 * - Corner Radius: 16.dp
 * - Padding: 16.dp
 * - Border: 1.dp #E2E8F0 hairline border
 * - Elevation: 1.dp
 */
@Composable
fun ClinicalCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    verticalSpacing: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalAmoledDarkMode.current
    val resolvedBg = containerColor ?: if (isDark) AmoledDarkCardSurface else ClinicalCardSurface
    val resolvedBorder = borderColor ?: if (isDark) AmoledDarkBorder else ClinicalHairlineBorder
    val shape = RoundedCornerShape(16.dp)

    Surface(
        shape = shape,
        color = resolvedBg,
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, resolvedBorder, shape)
            .let { mod ->
                if (onClick != null) {
                    mod.clip(shape).clickable { onClick() }
                } else {
                    mod
                }
            }
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            content = content
        )
    }
}

/**
 * Unified Material Symbols Vector Icon inside a soft-tinted 36.dp circular badge.
 */
@Composable
fun ClinicalIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MedicalTealPrimary,
    containerColor: Color = SoftMintContainer,
    badgeSize: Dp = 36.dp,
    iconSize: Dp = 20.dp,
    contentDescription: String? = null
) {
    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Standardized Bilingual Label:
 * - Gujarati primary title: 15.sp SemiBold, #0F172A
 * - English secondary subtitle directly beneath: 11.sp Medium, #64748B
 */
@Composable
fun BilingualTitleSubtitle(
    gujaratiTitle: String,
    englishSubtitle: String,
    modifier: Modifier = Modifier,
    gujaratiColor: Color? = null,
    englishColor: Color? = null,
    maxLines: Int = 2
) {
    val isDark = LocalAmoledDarkMode.current
    val primaryCol = gujaratiColor ?: if (isDark) AmoledDarkPrimaryText else ClinicalPrimaryText
    val secondaryCol = englishColor ?: if (isDark) AmoledDarkSecondaryText else ClinicalSecondaryText

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = gujaratiTitle,
            style = TextStyle(
                fontFamily = NotoGujaratiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = primaryCol,
                fontFeatureSettings = "tnum"
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (englishSubtitle.isNotBlank()) {
            Text(
                text = englishSubtitle,
                style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = secondaryCol,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Standardized Section Header with a 36.dp Circular Badge Icon + Bilingual Title/Subtitle + Optional Trailing Action.
 */
@Composable
fun ClinicalSectionHeader(
    icon: ImageVector,
    gujaratiTitle: String,
    englishSubtitle: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MedicalTealPrimary,
    iconBg: Color = SoftMintContainer,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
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
        if (trailingContent != null) {
            trailingContent()
        }
    }
}

/**
 * Semantic Status Pill:
 * - Safe/Normal: #15803D on #DCFCE7
 * - Warning/Due: #B45309 on #FEF3C7
 * - High-Risk/Critical: #B91C1C on #FEE2E2
 * - AI Accent: #4338CA on #EEF2FF
 */
@Composable
fun ClinicalStatusPill(
    label: String,
    kind: ClinicalStatusKind,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    val (fg, bg, borderCol) = when (kind) {
        ClinicalStatusKind.SAFE_NORMAL -> Triple(StatusSafeText, StatusSafeBg, StatusSafeBorder)
        ClinicalStatusKind.WARNING_DUE -> Triple(StatusWarningText, StatusWarningBg, StatusWarningBorder)
        ClinicalStatusKind.HIGH_RISK_CRITICAL -> Triple(StatusCriticalText, StatusCriticalBg, StatusCriticalBorder)
        ClinicalStatusKind.AI_ACCENT -> Triple(StatusAiText, StatusAiBg, StatusAiBorder)
        ClinicalStatusKind.PRIMARY_TEAL -> Triple(MedicalTealPrimary, SoftMintContainer, SoftMintContainer)
    }

    val shape = RoundedCornerShape(999.dp)
    Surface(
        shape = shape,
        color = bg,
        modifier = modifier
            .border(1.dp, borderCol, shape)
            .let { mod ->
                if (onClick != null) mod.clip(shape).clickable { onClick() } else mod
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    color = fg,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Bespoke Vector Emblem: Bold minimalist Medical Shield enclosing a stylized Mother & Heart silhouette
 * in crisp white (#FFFFFF) and warm gold (#F59E0B) on a #0F6E6E Deep Medical Teal background.
 */
@Composable
fun ClinicalShieldEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    cornerRadius: Dp = 12.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(MedicalTealPrimary),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            val w = this.size.width
            val h = this.size.height

            // 1. Outer Medical Shield Contour in Crisp White
            val shieldPath = Path().apply {
                moveTo(w * 0.50f, h * 0.06f)
                lineTo(w * 0.88f, h * 0.20f)
                lineTo(w * 0.88f, h * 0.52f)
                cubicTo(
                    w * 0.88f, h * 0.74f,
                    w * 0.70f, h * 0.88f,
                    w * 0.50f, h * 0.95f
                )
                cubicTo(
                    w * 0.30f, h * 0.88f,
                    w * 0.12f, h * 0.74f,
                    w * 0.12f, h * 0.52f
                )
                lineTo(w * 0.12f, h * 0.20f)
                close()
            }

            drawPath(
                path = shieldPath,
                color = Color.White.copy(alpha = 0.14f)
            )
            drawPath(
                path = shieldPath,
                color = Color.White,
                style = Stroke(
                    width = (w * 0.065f).coerceAtLeast(2f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // 2. Stylized Mother Head & Embracing Silhouette in Crisp White
            drawCircle(
                color = Color.White,
                radius = w * 0.105f,
                center = Offset(w * 0.44f, h * 0.33f)
            )

            val motherEmbracePath = Path().apply {
                moveTo(w * 0.27f, h * 0.62f)
                cubicTo(
                    w * 0.26f, h * 0.46f,
                    w * 0.38f, h * 0.44f,
                    w * 0.46f, h * 0.46f
                )
                cubicTo(
                    w * 0.56f, h * 0.48f,
                    w * 0.66f, h * 0.56f,
                    w * 0.63f, h * 0.70f
                )
                cubicTo(
                    w * 0.58f, h * 0.80f,
                    w * 0.36f, h * 0.78f,
                    w * 0.27f, h * 0.62f
                )
                close()
            }
            drawPath(
                path = motherEmbracePath,
                color = Color.White
            )

            // 3. Warm Gold Heart Silhouette Nestled in the Mother's Embrace (#F59E0B)
            val heartPath = Path().apply {
                val cx = w * 0.56f
                val cy = h * 0.56f
                val hr = w * 0.13f
                moveTo(cx, cy + hr * 0.95f)
                cubicTo(
                    cx - hr * 1.15f, cy + hr * 0.25f,
                    cx - hr * 1.05f, cy - hr * 0.65f,
                    cx - hr * 0.45f, cy - hr * 0.65f
                )
                cubicTo(
                    cx - hr * 0.15f, cy - hr * 0.65f,
                    cx, cy - hr * 0.35f,
                    cx, cy - hr * 0.20f
                )
                cubicTo(
                    cx, cy - hr * 0.35f,
                    cx + hr * 0.15f, cy - hr * 0.65f,
                    cx + hr * 0.45f, cy - hr * 0.65f
                )
                cubicTo(
                    cx + hr * 1.05f, cy - hr * 0.65f,
                    cx + hr * 1.15f, cy + hr * 0.25f,
                    cx, cy + hr * 0.95f
                )
                close()
            }
            drawPath(
                path = heartPath,
                color = ClinicalWarmGold
            )
        }
    }
}

/**
 * Compact non-wrapping amber badge shown on mother cards that have unsynced local changes.
 * Automatically removed once the record finishes syncing to Firestore.
 */
@Composable
fun PendingSyncBadge(
    modifier: Modifier = Modifier,
    label: String = "Pending Sync"
) {
    val pillShape = RoundedCornerShape(999.dp)
    Surface(
        shape = pillShape,
        color = StatusWarningBg,
        modifier = modifier.border(1.dp, StatusWarningBorder, pillShape)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = label,
                tint = StatusWarningText,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    color = StatusWarningText,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

