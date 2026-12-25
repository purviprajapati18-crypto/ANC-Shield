package com.gp.ancshield.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.domain.DeliveryDetails
import com.gp.ancshield.domain.PncDeliveryManager
import com.gp.ancshield.ui.components.ResponsiveDenseModalSurface
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFamily
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800

@Composable
fun DeliveryEditorDialog(
    motherName: String,
    ancId: String,
    initialDetails: DeliveryDetails,
    onDismiss: () -> Unit,
    onSaveDelivery: (DeliveryDetails) -> Unit,
    onMoveBackToAnc: (() -> Unit)? = null
) {
    var deliveryDate by remember(initialDetails) {
        mutableStateOf(
            initialDetails.deliveryDate.ifBlank { PncDeliveryManager.formatTodayDdMmYyyy() }
        )
    }
    var deliveryType by remember(initialDetails) {
        mutableStateOf(initialDetails.deliveryType.ifBlank { "Normal" })
    }
    var deliveryPlace by remember(initialDetails) {
        mutableStateOf(initialDetails.deliveryPlace.ifBlank { "PHC" })
    }
    var outcome by remember(initialDetails) {
        mutableStateOf(initialDetails.outcome.ifBlank { "Live Birth" })
    }
    var babyWeightKg by remember(initialDetails) {
        mutableStateOf(initialDetails.babyWeightKg)
    }
    var babySex by remember(initialDetails) {
        mutableStateOf(initialDetails.babySex)
    }
    var breastfeedingInitiated by remember(initialDetails) {
        mutableStateOf(initialDetails.breastfeedingInitiated)
    }
    var dangerSignsChecked by remember(initialDetails) {
        mutableStateOf(initialDetails.dangerSignsChecked)
    }
    var dateError by remember { mutableStateOf<String?>(null) }

    val parsedWeight = babyWeightKg.trim().toDoubleOrNull()
    val isLbwPreview = parsedWeight != null && parsedWeight > 0.0 && parsedWeight < 2.5 && outcome != "Stillbirth"
    val isEditingExistingPnc = initialDetails.isDelivered

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ResponsiveDenseModalSurface(
            color = Color.White,
            tonalElevation = 8.dp,
            tabletMaxWidth = 560.dp,
            fillHeightOnTablet = false
        ) { _ ->
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Teal800, Emerald700)
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChildCare,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEditingExistingPnc) {
                                        "પ્રસૂતિ તારીખ અને PNC સંપાદન"
                                    } else {
                                        "પ્રસૂતિ નોંધણી (Record Delivery → PNC)"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$motherName • $ancId",
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isEditingExistingPnc) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Emerald50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Emerald600.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = "સાચવતાં જ આ સગર્ભા બહેન ANC યાદીમાંથી આપોઆપ દૂર થઈ PNC (પ્રસૂતિ બાદની સંભાળ) વિભાગમાં ઉમેરાઈ જશે.",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Emerald700,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Delivery Date with Today quick button
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "પ્રસૂતિની તારીખ (Date of Delivery)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Stone900
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Teal700.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .border(1.dp, Teal600.copy(alpha = 0.35f), RoundedCornerShape(99.dp))
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable {
                                        deliveryDate = PncDeliveryManager.formatTodayDdMmYyyy()
                                        dateError = null
                                    }
                                    .testTag("delivery_date_today_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Today,
                                        contentDescription = "Today",
                                        tint = Teal800,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "આજની તારીખ",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Teal800,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = deliveryDate,
                            onValueChange = {
                                deliveryDate = it
                                dateError = null
                            },
                            singleLine = true,
                            isError = dateError != null,
                            placeholder = { Text("DD/MM/YYYY", fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = Teal700
                                )
                            },
                            supportingText = {
                                Text(
                                    text = dateError ?: "ફોર્મેટ: DD/MM/YYYY (દા.ત. 20/12/2026)",
                                    color = if (dateError != null) Rose600 else Stone500,
                                    fontSize = 11.sp
                                )
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Stone900
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("delivery_date_input")
                        )
                    }

                    // Delivery Type Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "પ્રસૂતિનો પ્રકાર (Delivery Type)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = Stone900
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PncDeliveryManager.DELIVERY_TYPES.forEach { option ->
                                val selected = deliveryType == option
                                SelectablePncChip(
                                    label = option,
                                    selected = selected,
                                    activeColor = Teal700,
                                    onClick = { deliveryType = option }
                                )
                            }
                        }
                    }

                    // Delivery Place Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = Stone700,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "પ્રસૂતિનું સ્થળ (Delivery Place)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Stone900
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PncDeliveryManager.DELIVERY_PLACES.forEach { option ->
                                val selected = deliveryPlace == option
                                SelectablePncChip(
                                    label = option,
                                    selected = selected,
                                    activeColor = Emerald700,
                                    onClick = { deliveryPlace = option }
                                )
                            }
                        }
                    }

                    // Outcome + Baby Weight Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.2f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "પરિણામ (Outcome)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Stone900
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                PncDeliveryManager.DELIVERY_OUTCOMES.forEach { option ->
                                    val selected = outcome == option
                                    SelectablePncChip(
                                        label = option,
                                        selected = selected,
                                        activeColor = if (option == "Stillbirth") Rose600 else Emerald700,
                                        onClick = { outcome = option }
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(0.8f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "બાળક વજન (kg)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = Stone900,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            OutlinedTextField(
                                value = babyWeightKg,
                                onValueChange = { input ->
                                    babyWeightKg = input.filter { it.isDigit() || it == '.' }.take(5)
                                },
                                singleLine = true,
                                placeholder = { Text("2.8", fontSize = 12.5.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("delivery_baby_weight_input")
                            )
                        }
                    }

                    if (isLbwPreview) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Rose50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Rose600.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "⚠️ Low Birth Weight (LBW < 2.5 kg): ખાસ ગરમી (KMC), વારંવાર સ્તનપાન અને નિયમિત વજન તપાસ જરૂરી છે.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Rose700,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Baby Sex Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "બાળકની વિગત (Baby Sex)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = Stone900
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PncDeliveryManager.BABY_SEX_OPTIONS.forEach { option ->
                                SelectablePncChip(
                                    label = option,
                                    selected = babySex == option,
                                    activeColor = Teal700,
                                    onClick = { babySex = if (babySex == option) "" else option }
                                )
                            }
                        }
                    }

                    // Newborn Immediate Care Checklist
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Breastfeeding within 1 hour",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Stone900
                                    )
                                    Text(
                                        text = "જન્મ પછી ૧ કલાકમાં સ્તનપાન શરૂ",
                                        fontSize = 10.5.sp,
                                        color = Stone500
                                    )
                                }
                                Switch(
                                    checked = breastfeedingInitiated,
                                    onCheckedChange = { breastfeedingInitiated = it },
                                    modifier = Modifier.testTag("delivery_breastfeeding_switch")
                                )
                            }
                            HorizontalDivider(color = Stone200)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Danger Signs Screened",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Stone900
                                    )
                                    Text(
                                        text = "માતા અને નવજાતના જોખમી ચિહ્નો તપાસ્યા",
                                        fontSize = 10.5.sp,
                                        color = Stone500
                                    )
                                }
                                Switch(
                                    checked = dangerSignsChecked,
                                    onCheckedChange = { dangerSignsChecked = it },
                                    modifier = Modifier.testTag("delivery_danger_signs_switch")
                                )
                            }
                        }
                    }

                    if (isEditingExistingPnc && onMoveBackToAnc != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Rose50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Rose600.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onMoveBackToAnc() }
                                .testTag("delivery_move_back_to_anc_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = "Move Back to ANC",
                                    tint = Rose700,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ANC વિભાગમાં પાછા મોકલો (Move Back to ANC)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Rose700,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Stone200)

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone50)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "રદ કરો",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Stone700,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Button(
                        onClick = {
                            if (!PncDeliveryManager.isValidDeliveryDate(deliveryDate)) {
                                dateError = "માન્ય તારીખ દાખલ કરો (DD/MM/YYYY)"
                                return@Button
                            }
                            onSaveDelivery(
                                DeliveryDetails(
                                    isDelivered = true,
                                    deliveryDate = deliveryDate.trim(),
                                    deliveryPlace = deliveryPlace,
                                    deliveryType = deliveryType,
                                    outcome = outcome,
                                    babyWeightKg = babyWeightKg.trim(),
                                    completedVisitDays = initialDetails.completedVisitDays,
                                    babySex = babySex,
                                    breastfeedingInitiated = breastfeedingInitiated,
                                    dangerSignsChecked = dangerSignsChecked,
                                    childVaccinesDone = initialDetails.childVaccinesDone
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal700,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("save_delivery_move_to_pnc_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEditingExistingPnc) "તારીખ સાચવો" else "Save & Move to PNC",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectablePncChip(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (selected) activeColor else Stone100,
        modifier = Modifier
            .border(
                1.dp,
                if (selected) activeColor else Stone200,
                RoundedCornerShape(99.dp)
            )
            .clip(RoundedCornerShape(99.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else Stone700,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
