package com.gp.ancshield.domain

import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.PregnantWomanRecord

/**
 * Structured, zero-migration persistence helper for AAM Morjadi Sub-Village assignment
 * and PMMVY (Pradhan Mantri Matru Vandana Yojana) form completion status.
 *
 * Stores metadata inside [PregnantWomanRecord.notes] using clean normalized tags so
 * Room, OfflineSyncQueue, Firestore live sync, SmartImportEngine merges, and CSV/ZIP
 * backups preserve both values automatically with zero database schema migration.
 *
 * - Sub-Village uses `Village: <SubVillage>` so [com.gp.ancshield.ui.components.VillageAshaFilterHelper]
 *   automatically extracts and filters records across Register, Due & Missed, Analytics, and exports.
 * - PMMVY uses `[PMMVY|status=Done]` or `[PMMVY|status=Pending]`.
 */
object SubVillageAndPmmvyManager {

    val AAM_MORJADI_SUB_VILLAGES = listOf(
        "Morjadi 2",
        "Mathamogar",
        "Kanda",
        "Khaman",
        "Dandavadi",
        "Shishkhuta",
        "Ghanpipar",
        "Samarghat",
        "Sukval"
    )

    private val VILLAGE_TAG_REGEX = Regex(
        """(?:faliya|fadiya|village|ગામ|ફળિયું|ફળીયા)\s*[:\-]\s*([^,;\n|\]]+)""",
        RegexOption.IGNORE_CASE
    )
    private val PMMVY_TAG_REGEX = Regex(
        """\[PMMVY\|status=([^\]]*)]""",
        RegexOption.IGNORE_CASE
    )

    // Matches standalone tag lines like "Village: Morjadi 2" or inline separated by | / , / ;
    private val VILLAGE_REMOVE_REGEX = Regex(
        """(?:^|[\n|;,])\s*(?:faliya|fadiya|village|ગામ|ફળિયું|ફળીયા)\s*[:\-]\s*[^,;\n|\]]+""",
        RegexOption.IGNORE_CASE
    )

    /**
     * Extracts the assigned Sub-Village name for a mother, prioritizing explicit `Village:` / `Faliya:`
     * tags in `notes`, then matching known AAM Morjadi sub-villages in `notes` or `sc`.
     * Returns `""` if none is explicitly assigned yet.
     */
    fun extractSubVillage(record: PregnantWomanRecord): String {
        val notes = record.notes.trim()
        if (notes.isNotEmpty()) {
            val tagMatch = VILLAGE_TAG_REGEX.find(notes)
            if (tagMatch != null) {
                val parsed = tagMatch.groupValues[1].trim()
                if (parsed.isNotEmpty()) {
                    return canonicalizeKnownSubVillage(parsed) ?: parsed
                }
            }
            val matchedInNotes = AAM_MORJADI_SUB_VILLAGES.firstOrNull { subVillage ->
                notes.contains(subVillage, ignoreCase = true)
            }
            if (matchedInNotes != null) return matchedInNotes
        }
        val scMatch = canonicalizeKnownSubVillage(record.sc.trim())
        return scMatch ?: ""
    }

    fun extractSubVillage(woman: CalculatedWomanData): String {
        return extractSubVillage(woman.record)
    }

    fun canonicalizeKnownSubVillage(raw: String): String? {
        if (raw.isBlank()) return null
        return AAM_MORJADI_SUB_VILLAGES.firstOrNull { it.equals(raw.trim(), ignoreCase = true) }
    }

    fun stripVillageTag(notes: String): String {
        if (notes.isBlank()) return ""
        return VILLAGE_REMOVE_REGEX.replace(notes, "")
            .replace(Regex("""^\s*[|;,]\s*"""), "")
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }

    fun applySubVillage(
        record: PregnantWomanRecord,
        subVillage: String
    ): PregnantWomanRecord {
        val cleanSubVillage = subVillage.trim()
            .replace(Regex("""[,;\n|\]]+"""), " ")
            .trim()
        val baseNotes = stripVillageTag(record.notes)
        val combinedNotes = when {
            cleanSubVillage.isBlank() -> baseNotes
            baseNotes.isBlank() -> "Village: $cleanSubVillage"
            else -> "$baseNotes\nVillage: $cleanSubVillage"
        }
        return record.copy(notes = combinedNotes)
    }

    fun isPmmvyDone(record: PregnantWomanRecord): Boolean {
        val match = PMMVY_TAG_REGEX.find(record.notes) ?: return false
        return match.groupValues[1].trim().equals("done", ignoreCase = true)
    }

    fun isPmmvyDone(woman: CalculatedWomanData): Boolean {
        return isPmmvyDone(woman.record)
    }

    fun isPmmvyStatusRecorded(record: PregnantWomanRecord): Boolean {
        return PMMVY_TAG_REGEX.containsMatchIn(record.notes)
    }

    fun stripPmmvyTag(notes: String): String {
        if (notes.isBlank()) return ""
        return PMMVY_TAG_REGEX.replace(notes, "")
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }

    fun applyPmmvyStatus(
        record: PregnantWomanRecord,
        isDone: Boolean
    ): PregnantWomanRecord {
        val cleanNotes = stripPmmvyTag(record.notes)
        val tag = if (isDone) "[PMMVY|status=Done]" else "[PMMVY|status=Pending]"
        val combinedNotes = if (cleanNotes.isBlank()) tag else "$cleanNotes\n$tag"
        return record.copy(notes = combinedNotes)
    }

    /**
     * Strips all structured metadata tags (`[PNC_DELIVERY|...]`, `[PMMVY|...]`, `Village: ...`)
     * so free-text clinical notes editors display clean human notes without losing metadata.
     */
    fun stripStructuredTagsForEditor(notes: String): String {
        return stripVillageTag(
            stripPmmvyTag(
                PncDeliveryManager.stripDeliveryTag(notes)
            )
        )
    }

    /**
     * Re-attaches any previously stored structured metadata (Delivery/PNC, Sub-Village, PMMVY)
     * onto updated free-text notes from an editor field.
     */
    fun mergeEditorNotesPreservingMetadata(
        originalRecord: PregnantWomanRecord,
        newFreeTextNotes: String
    ): PregnantWomanRecord {
        val existingDelivery = PncDeliveryManager.extractDeliveryDetails(originalRecord)
        val existingSubVillage = extractSubVillage(originalRecord)
        val hasExistingVillageTag = VILLAGE_TAG_REGEX.containsMatchIn(originalRecord.notes)
        val hasExistingPmmvy = isPmmvyStatusRecorded(originalRecord)
        val existingPmmvyDone = isPmmvyDone(originalRecord)

        var updated = originalRecord.copy(notes = newFreeTextNotes.trim())
        if (hasExistingVillageTag && existingSubVillage.isNotBlank()) {
            updated = applySubVillage(updated, existingSubVillage)
        }
        if (hasExistingPmmvy) {
            updated = applyPmmvyStatus(updated, existingPmmvyDone)
        }
        if (existingDelivery.isDelivered) {
            updated = PncDeliveryManager.applyDeliveryDetails(updated, existingDelivery)
        }
        return updated
    }
}
