package com.gp.ancshield.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LibraryAddCheck
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800

/**
 * Compact toggle pill to enter/exit Multi-Select mode in Register & Due/Missed lists.
 */
@Composable
fun SelectModeTogglePill(
    isSelectMode: Boolean,
    selectedCount: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (isSelectMode) Teal700 else Teal50,
        modifier = modifier
            .border(
                width = 1.dp,
                color = if (isSelectMode) Teal800 else Teal600.copy(alpha = 0.35f),
                shape = RoundedCornerShape(99.dp)
            )
            .clip(RoundedCornerShape(99.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isSelectMode) Icons.Default.Close else Icons.Default.LibraryAddCheck,
                contentDescription = if (isSelectMode) "Exit Select Mode" else "Select Mode",
                tint = if (isSelectMode) Color.White else Teal800,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isSelectMode) {
                    if (selectedCount > 0) "Done ($selectedCount)" else "Cancel"
                } else {
                    "Select Mode"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isSelectMode) Color.White else Teal800,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Sleek sticky bottom bar shown whenever 1 or more mothers are selected in Multi-Select mode.
 * Displays: `X Selected`, `Select All Filtered`, `Clear`, and primary `Export Selected PDF (X)`.
 */
@Composable
fun MultiSelectStickyActionBar(
    visible: Boolean,
    selectedCount: Int,
    filteredTotalCount: Int,
    testTagPrefix: String,
    onSelectAllFiltered: () -> Unit,
    onClear: () -> Unit,
    onExportSelectedPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Stone900,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .border(1.dp, Teal600.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .testTag("${testTagPrefix}_sticky_selection_bar")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            imageVector = Icons.Default.CheckBox,
                            contentDescription = "Selected Count",
                            tint = Color(0xFF5EEAD4),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$selectedCount Selected",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { onSelectAllFiltered() }
                                .testTag("${testTagPrefix}_select_all_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SelectAll,
                                    contentDescription = "Select All Filtered",
                                    tint = Color(0xFF5EEAD4),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Select All ($filteredTotalCount)",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .border(0.75.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(99.dp))
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { onClear() }
                                .testTag("${testTagPrefix}_clear_selection_btn")
                        ) {
                            Text(
                                text = "Clear",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE2E8F0),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = onExportSelectedPdf,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rose700,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${testTagPrefix}_export_selected_pdf_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "Export Selected PDF",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Export Selected PDF ($selectedCount)",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
