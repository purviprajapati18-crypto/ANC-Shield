package com.gp.ancshield.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.ui.theme.MedicalTealPrimary
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.SoftMintBorder
import com.gp.ancshield.ui.theme.SoftMintContainer
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone600
import com.gp.ancshield.ui.theme.Stone800
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800

data class VillageFilterOption(
    val key: String,
    val label: String,
    val count: Int
)

data class AshaFilterOption(
    val name: String,
    val count: Int
)

object VillageAshaFilterHelper {
    const val ALL_VILLAGES = "all"
    const val ALL_ASHA = "all"

    val BUILT_IN_FALIYAS = listOf(
        "Morjadi 2",
        "Mathamogar",
        "Kanda",
        "Khaman",
        "Dandavadi",
        "Shishkhuta",
        "Ghanpipar",
        "Samarghat",
        "Sukval",
        "Morjadi",
        "Vad Fadiya",
        "Amba Fadiya"
    )

    private val faliyaTagRegex = Regex(
        "(?:faliya|fadiya|village|ગામ|ફળિયું|ફળીયા)\\s*[:\\-]\\s*([^,;\\n|]+)",
        RegexOption.IGNORE_CASE
    )
    private val ashaTagRegex = Regex(
        "(?:asha|આશા)\\s*[:\\-]\\s*([^,;\\n|]+)",
        RegexOption.IGNORE_CASE
    )

    /**
     * Resolves a mother's village/faliya from explicit `notes` tags, matched built-in faliya names
     * in `notes`, or the record's `sc` field.
     */
    fun extractVillage(woman: CalculatedWomanData): String {
        val notes = woman.notes.trim()
        if (notes.isNotEmpty()) {
            val tagMatch = faliyaTagRegex.find(notes)
            if (tagMatch != null) {
                val parsed = tagMatch.groupValues[1].trim()
                if (parsed.isNotEmpty()) return parsed
            }
            val matchedBuiltIn = BUILT_IN_FALIYAS.firstOrNull { faliya ->
                notes.contains(faliya, ignoreCase = true)
            }
            if (matchedBuiltIn != null) return matchedBuiltIn
        }
        return woman.sc.trim().ifEmpty { com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("AAM Centre") }
    }

    /**
     * Extracts assigned ASHA worker name only when explicitly recorded in `notes` (e.g., `ASHA: Name`).
     */
    fun extractAshaName(woman: CalculatedWomanData): String? {
        val notes = woman.notes.trim()
        if (notes.isEmpty()) return null
        val match = ashaTagRegex.find(notes) ?: return null
        return match.groupValues[1].trim().takeIf { it.isNotEmpty() }
    }

    fun buildVillageOptions(records: List<CalculatedWomanData>): List<VillageFilterOption> {
        val countsByNormalized = linkedMapOf<String, Pair<String, Int>>()

        // Seed built-in quick options in exact order
        for (faliya in BUILT_IN_FALIYAS) {
            countsByNormalized[faliya.lowercase()] = faliya to 0
        }

        // Accumulate live counts and dynamically append any additional villages/faliyas in the register
        for (record in records) {
            val rawVillage = extractVillage(record)
            val norm = rawVillage.lowercase()
            val existing = countsByNormalized[norm]
            if (existing != null) {
                countsByNormalized[norm] = existing.first to (existing.second + 1)
            } else {
                countsByNormalized[norm] = rawVillage to 1
            }
        }

        return buildList {
            add(VillageFilterOption(ALL_VILLAGES, "All Villages", records.size))
            for ((normKey, pair) in countsByNormalized) {
                add(VillageFilterOption(normKey, pair.first, pair.second))
            }
        }
    }

    fun buildAshaOptions(records: List<CalculatedWomanData>): List<AshaFilterOption> {
        val counts = linkedMapOf<String, Pair<String, Int>>()
        for (record in records) {
            val name = extractAshaName(record) ?: continue
            val norm = name.lowercase()
            val existing = counts[norm]
            if (existing != null) {
                counts[norm] = existing.first to (existing.second + 1)
            } else {
                counts[norm] = name to 1
            }
        }
        return counts.values
            .sortedBy { it.first.lowercase() }
            .map { AshaFilterOption(it.first, it.second) }
    }

    fun matchesFilters(
        woman: CalculatedWomanData,
        selectedVillage: String,
        selectedAsha: String
    ): Boolean {
        val villageOk = selectedVillage == ALL_VILLAGES ||
            extractVillage(woman).equals(selectedVillage, ignoreCase = true) ||
            woman.sc.equals(selectedVillage, ignoreCase = true)
        if (!villageOk) return false

        val ashaOk = selectedAsha == ALL_ASHA ||
            extractAshaName(woman)?.equals(selectedAsha, ignoreCase = true) == true
        return ashaOk
    }

    fun displayVillageName(selectedVillage: String, options: List<VillageFilterOption>): String? {
        if (selectedVillage == ALL_VILLAGES) return null
        return options.firstOrNull { it.key == selectedVillage }?.label ?: selectedVillage
    }

    fun formatExportLabel(
        baseTitle: String,
        selectedVillage: String,
        selectedAsha: String,
        villageOptions: List<VillageFilterOption>
    ): String {
        val parts = mutableListOf<String>()
        val villageLabel = displayVillageName(selectedVillage, villageOptions)
        if (!villageLabel.isNullOrBlank()) {
            parts.add(villageLabel)
        }
        if (selectedAsha != ALL_ASHA && selectedAsha.isNotBlank()) {
            parts.add("ASHA $selectedAsha")
        }
        return if (parts.isEmpty()) baseTitle else "$baseTitle — ${parts.joinToString(" • ")}"
    }
}

/**
 * Horizontally scrollable Village / Faliya quick-filter pills with live counts and an optional
 * compact ASHA worker dropdown pill (shown whenever ASHA names are present in the register).
 */
@Composable
fun VillageAshaFilterBar(
    recordsForCounts: List<CalculatedWomanData>,
    selectedVillage: String,
    onSelectVillage: (String) -> Unit,
    selectedAsha: String,
    onSelectAsha: (String) -> Unit,
    modifier: Modifier = Modifier,
    allRecordsForAsha: List<CalculatedWomanData> = recordsForCounts,
    testTagPrefix: String = "village"
) {
    val villageOptions = remember(recordsForCounts) {
        VillageAshaFilterHelper.buildVillageOptions(recordsForCounts)
    }
    val ashaOptions = remember(allRecordsForAsha) {
        VillageAshaFilterHelper.buildAshaOptions(allRecordsForAsha)
    }
    var showAshaMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Optional compact ASHA worker filter dropdown (only when ASHA names exist in data)
        if (ashaOptions.isNotEmpty()) {
            val isAshaFiltered = selectedAsha != VillageAshaFilterHelper.ALL_ASHA
            Box {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = if (isAshaFiltered) Teal700 else SoftMintContainer,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = if (isAshaFiltered) Teal700 else SoftMintBorder,
                            shape = RoundedCornerShape(99.dp)
                        )
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { showAshaMenu = true }
                        .testTag("${testTagPrefix}_asha_dropdown_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = "Filter by ASHA Worker",
                            tint = if (isAshaFiltered) Color.White else Teal800,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isAshaFiltered) selectedAsha else "ASHA",
                            fontFamily = PlusJakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isAshaFiltered) Color.White else Teal800,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = if (isAshaFiltered) Color.White else Teal800,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = showAshaMenu,
                    onDismissRequest = { showAshaMenu = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "All ASHAs (${allRecordsForAsha.size})",
                                fontWeight = if (!isAshaFiltered) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp
                            )
                        },
                        trailingIcon = if (!isAshaFiltered) {
                            { Icon(Icons.Default.Check, contentDescription = null, tint = Teal700, modifier = Modifier.size(16.dp)) }
                        } else null,
                        onClick = {
                            onSelectAsha(VillageAshaFilterHelper.ALL_ASHA)
                            showAshaMenu = false
                        }
                    )
                    ashaOptions.forEach { opt ->
                        val picked = selectedAsha.equals(opt.name, ignoreCase = true)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${opt.name} (${opt.count})",
                                    fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.5.sp
                                )
                            },
                            trailingIcon = if (picked) {
                                { Icon(Icons.Default.Check, contentDescription = null, tint = Teal700, modifier = Modifier.size(16.dp)) }
                            } else null,
                            onClick = {
                                onSelectAsha(opt.name)
                                showAshaMenu = false
                            }
                        )
                    }
                }
            }
        }

        // Village / Faliya pills with live counts
        villageOptions.forEach { option ->
            val selected = selectedVillage == option.key
            val bg by animateColorAsState(
                targetValue = if (selected) MedicalTealPrimary else Color.White,
                animationSpec = tween(180),
                label = "villagePillBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) Color.White else if (option.count == 0) Stone600 else Stone800,
                animationSpec = tween(180),
                label = "villagePillFg"
            )
            val borderCol = when {
                selected -> MedicalTealPrimary
                option.count == 0 -> Stone200.copy(alpha = 0.7f)
                else -> Stone200
            }

            Surface(
                shape = RoundedCornerShape(99.dp),
                color = bg,
                modifier = Modifier
                    .border(1.dp, borderCol, RoundedCornerShape(99.dp))
                    .clip(RoundedCornerShape(99.dp))
                    .clickable { onSelectVillage(option.key) }
                    .testTag("${testTagPrefix}_pill_${option.key.replace(" ", "_")}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (selected && option.key != VillageAshaFilterHelper.ALL_VILLAGES) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    } else if (!selected && option.key == VillageAshaFilterHelper.ALL_VILLAGES) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Stone100)
                                .border(1.dp, Teal700, RoundedCornerShape(99.dp))
                        )
                    }
                    Text(
                        text = "${option.label} (${option.count})",
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = fg,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
