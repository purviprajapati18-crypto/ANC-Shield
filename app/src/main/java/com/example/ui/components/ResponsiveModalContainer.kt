package com.gp.ancshield.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared responsive container for dense clinical modals:
 * - On compact phones (`maxWidth < 600.dp`): fills the entire screen cleanly with zero wasted margin.
 * - On medium/expanded tablets & foldables (`>= 600.dp`): renders as a centered rounded modal card.
 */
@Composable
fun ResponsiveDenseModalSurface(
    color: Color = Color.White,
    tonalElevation: Dp = 8.dp,
    tabletMaxWidth: Dp = 600.dp,
    tabletMaxHeightFraction: Float = 0.90f,
    fillHeightOnTablet: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable (isCompactPhone: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        val isCompactPhone = maxWidth < 600.dp
        val shape = if (isCompactPhone) RoundedCornerShape(0.dp) else RoundedCornerShape(24.dp)
        val sizeModifier = if (isCompactPhone) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = tabletMaxWidth)
                .then(
                    if (fillHeightOnTablet) Modifier.fillMaxHeight(tabletMaxHeightFraction)
                    else Modifier.padding(vertical = 24.dp)
                )
        }
        Surface(
            modifier = sizeModifier.then(modifier),
            shape = shape,
            color = color,
            tonalElevation = tonalElevation
        ) {
            content(isCompactPhone)
        }
    }
}
