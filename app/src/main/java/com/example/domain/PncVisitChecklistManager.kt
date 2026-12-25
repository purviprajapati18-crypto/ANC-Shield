package com.gp.ancshield.domain

import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.PregnantWomanRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class ChecklistCategory {
    MATERNAL,
    NEWBORN,
    INFANT
}

data class PncChecklistItemDef(
    val key: String,
    val labelEn: String,
    val labelGu: String,
    val category: ChecklistCategory
)

data class PncVisitChecklistRecord(
    val visitKey: String,
    val completedAt: String = "",
    val completedBy: String = "",
    val checkedItems: Set<String> = emptySet(),
    val motherBp: String = "",
    val motherTempF: String = "",
    val babyWeightKg: String = "",
    val babyTempF: String = "",
    val dangerSignFlag: Boolean = false,
    val notes: String = ""
)

data class InfantMilestoneDef(
    val groupCode: String,
    val visitKey: String,
    val titleEn: String,
    val titleGu: String,
    val dueOffsetDays: Int
)

data class InfantMilestoneStatus(
    val def: InfantMilestoneDef,
    val scheduledDateStr: String,
    val vaccinesTotal: Int,
    val vaccinesDone: Int,
    val vaccinesDueCount: Int,
    val isChecklistDone: Boolean,
    val proofCount: Int,
    val isDueOrOverdue: Boolean
) {
    val needsPhotoProof: Boolean
        get() = (isChecklistDone || vaccinesDone > 0) && proofCount == 0
}

/**
 * Zero-migration persistence & photo-proof matching helper for comprehensive PNC (D1–D42)
 * and infant follow-up milestone checklists.
 *
 * Encodes each visit's structured checklist cleanly inside [PregnantWomanRecord.notes] using
 * `[PNCV|k=...|at=...|by=...|chk=...|...]` tags so the existing Room schema stays untouched,
 * while visit photo proofs reuse the existing [AncProofEntity] vault and Firestore sync queue
 * tagged by visit key (e.g., `PNC-D1`, `PNC-D7`, `INFANT-6W`).
 */
object PncVisitChecklistManager {

    private val VISIT_TAG_REGEX = Regex("""\[PNCV\|([^\]]*)]""")
    private const val TAG_PREFIX = "[PNCV|"
    private const val DATE_FORMAT_INPUT = "dd/MM/yyyy"
    private const val DATE_FORMAT_DISPLAY = "dd-MMM-yyyy"

    val MATERNAL_CHECKS: List<PncChecklistItemDef> = listOf(
        PncChecklistItemDef("m_bp_pulse", "BP & Pulse Checked", "બીપી અને પલ્સ તપાસ", ChecklistCategory.MATERNAL),
        PncChecklistItemDef("m_bleeding", "Lochia / No Heavy Bleeding", "રક્તસ્રાવ સામાન્ય", ChecklistCategory.MATERNAL),
        PncChecklistItemDef("m_wound", "Perineum / Wound Clean", "ઘા / ટાંકા સ્વચ્છ", ChecklistCategory.MATERNAL),
        PncChecklistItemDef("m_breast", "Breasts Normal (No Engorgement)", "સ્તન તપાસ સામાન્ય", ChecklistCategory.MATERNAL),
        PncChecklistItemDef("m_ifa_ca", "IFA & Calcium Taken", "IFA અને કેલ્શિયમ ગોળી", ChecklistCategory.MATERNAL),
        PncChecklistItemDef("m_counsel", "Danger Signs & FP Counseled", "જોખમી ચિહ્નો / FP સલાહ", ChecklistCategory.MATERNAL)
    )

    val NEWBORN_CHECKS: List<PncChecklistItemDef> = listOf(
        PncChecklistItemDef("n_warmth", "Warmth / KMC Maintained", "ગરમી / KMC સંભાળ", ChecklistCategory.NEWBORN),
        PncChecklistItemDef("n_bf_latch", "Exclusive BF & Good Latch", "સ્તનપાન અને યોગ્ય લેચ", ChecklistCategory.NEWBORN),
        PncChecklistItemDef("n_cord_dry", "Cord Clean & Dry", "નાળ સ્વચ્છ અને સૂકી", ChecklistCategory.NEWBORN),
        PncChecklistItemDef("n_skin_eye", "No Jaundice / Eyes Clean", "કમળો નથી / આંખો સ્વચ્છ", ChecklistCategory.NEWBORN),
        PncChecklistItemDef("n_breathing", "Normal Breathing & Active Cry", "શ્વાસ સામાન્ય / સક્રિય", ChecklistCategory.NEWBORN),
        PncChecklistItemDef("n_danger", "Newborn Danger Signs Counseled", "નવજાત જોખમી ચિહ્નો સલાહ", ChecklistCategory.NEWBORN)
    )

    val INFANT_CHECKS: List<PncChecklistItemDef> = listOf(
        PncChecklistItemDef("i_wt_plot", "Weight Plotted on MCP Card", "મમતા કાર્ડમાં વજન નોંધ", ChecklistCategory.INFANT),
        PncChecklistItemDef("i_feeding", "Age-Appropriate Feeding OK", "ઉંમર મુજબ પોષણ/સ્તનપાન", ChecklistCategory.INFANT),
        PncChecklistItemDef("i_vax_given", "Due Vaccines Given & Logged", "બાકી રસી આપી અને નોંધી", ChecklistCategory.INFANT),
        PncChecklistItemDef("i_dev_check", "Milestones & Health Checked", "વિકાસ અને તબિયત તપાસ", ChecklistCategory.INFANT),
        PncChecklistItemDef("i_vit_counsel", "Vit-A / IFA / ORS Counseled", "વિટામિન-A / IFA / ORS સલાહ", ChecklistCategory.INFANT)
    )

    val INFANT_MILESTONES: List<InfantMilestoneDef> = listOf(
        InfantMilestoneDef("Birth", "INFANT-BIRTH", "Birth Follow-up", "જન્મ સમયે", 0),
        InfantMilestoneDef("6w", "INFANT-6W", "6 Weeks", "6 અઠવાડિયા", 42),
        InfantMilestoneDef("10w", "INFANT-10W", "10 Weeks", "10 અઠવાડિયા", 70),
        InfantMilestoneDef("14w", "INFANT-14W", "14 Weeks", "14 અઠવાડિયા", 98),
        InfantMilestoneDef("9m", "INFANT-9M", "9 Months", "9 મહિના", 270)
    )

    fun visitTagForPncDay(dayNumber: Int): String = "PNC-D$dayNumber"

    fun visitTagForInfantGroup(groupCode: String): String {
        val cleaned = groupCode.trim().uppercase(Locale.US)
        return if (cleaned.startsWith("INFANT-")) cleaned else "INFANT-$cleaned"
    }

    fun isInfantVisitKey(visitKey: String): Boolean {
        return visitKey.trim().uppercase(Locale.US).startsWith("INFANT-")
    }

    fun checklistDefsForVisit(visitKey: String, isStillbirth: Boolean): List<PncChecklistItemDef> {
        return if (isInfantVisitKey(visitKey)) {
            INFANT_CHECKS
        } else if (isStillbirth) {
            MATERNAL_CHECKS
        } else {
            MATERNAL_CHECKS + NEWBORN_CHECKS
        }
    }

    fun displayTitleForVisitKey(visitKey: String): String {
        val upper = visitKey.trim().uppercase(Locale.US)
        return when {
            upper.startsWith("PNC-D") -> {
                val day = upper.removePrefix("PNC-D")
                "PNC Home Visit • Day $day"
            }
            upper == "INFANT-BIRTH" -> "Infant Follow-up • At Birth"
            upper == "INFANT-6W" -> "Infant Follow-up • 6 Weeks"
            upper == "INFANT-10W" -> "Infant Follow-up • 10 Weeks"
            upper == "INFANT-14W" -> "Infant Follow-up • 14 Weeks"
            upper == "INFANT-9M" -> "Infant Follow-up • 9 Months"
            else -> visitKey
        }
    }

    fun parseAllChecklists(notes: String): Map<String, PncVisitChecklistRecord> {
        val map = linkedMapOf<String, PncVisitChecklistRecord>()
        VISIT_TAG_REGEX.findAll(notes).forEach { match ->
            val body = match.groupValues[1]
            val kv = body.split("|")
                .mapNotNull { part ->
                    val idx = part.indexOf('=')
                    if (idx <= 0) null
                    else part.substring(0, idx).trim().lowercase(Locale.US) to part.substring(idx + 1).trim()
                }
                .toMap()
            val key = kv["k"]?.trim()?.uppercase(Locale.US).orEmpty()
            if (key.isBlank()) return@forEach
            val checked = kv["chk"].orEmpty()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toSet()
            map[key] = PncVisitChecklistRecord(
                visitKey = key,
                completedAt = kv["at"].orEmpty(),
                completedBy = kv["by"].orEmpty(),
                checkedItems = checked,
                motherBp = kv["mbp"].orEmpty(),
                motherTempF = kv["mt"].orEmpty(),
                babyWeightKg = kv["bwt"].orEmpty(),
                babyTempF = kv["bt"].orEmpty(),
                dangerSignFlag = kv["ds"] == "1" || kv["ds"].equals("true", ignoreCase = true),
                notes = kv["n"].orEmpty()
            )
        }
        return map
    }

    fun getChecklistForVisit(record: PregnantWomanRecord, visitKey: String): PncVisitChecklistRecord? {
        return parseAllChecklists(record.notes)[visitKey.trim().uppercase(Locale.US)]
    }

    fun upsertChecklistRecord(
        record: PregnantWomanRecord,
        visitRecord: PncVisitChecklistRecord,
        pncDayNumber: Int? = null
    ): PregnantWomanRecord {
        val normalizedKey = visitRecord.visitKey.trim().uppercase(Locale.US)
        val existingMap = parseAllChecklists(record.notes).toMutableMap()
        val safeDate = sanitize(visitRecord.completedAt.ifBlank { PncDeliveryManager.formatTodayDdMmYyyy() })
        existingMap[normalizedKey] = visitRecord.copy(
            visitKey = normalizedKey,
            completedAt = safeDate
        )

        var updated = replaceAllChecklistTags(record, existingMap)

        if (pncDayNumber != null && pncDayNumber in PncDeliveryManager.STANDARD_PNC_DAYS) {
            val details = PncDeliveryManager.extractDeliveryDetails(updated)
            if (details.isDelivered) {
                val updatedDays = details.completedVisitDays + pncDayNumber
                val updatedWeight = if (visitRecord.babyWeightKg.isNotBlank()) {
                    visitRecord.babyWeightKg.trim()
                } else {
                    details.babyWeightKg
                }
                val updatedBf = details.breastfeedingInitiated || ("n_bf_latch" in visitRecord.checkedItems)
                val updatedDs = details.dangerSignsChecked || ("m_counsel" in visitRecord.checkedItems && "n_danger" in visitRecord.checkedItems)
                updated = PncDeliveryManager.applyDeliveryDetails(
                    updated,
                    details.copy(
                        completedVisitDays = updatedDays,
                        babyWeightKg = updatedWeight,
                        breastfeedingInitiated = updatedBf,
                        dangerSignsChecked = updatedDs
                    )
                )
            }
        }
        return updated
    }

    fun removeChecklistRecord(
        record: PregnantWomanRecord,
        visitKey: String,
        pncDayNumber: Int? = null
    ): PregnantWomanRecord {
        val normalizedKey = visitKey.trim().uppercase(Locale.US)
        val existingMap = parseAllChecklists(record.notes).toMutableMap()
        existingMap.remove(normalizedKey)
        var updated = replaceAllChecklistTags(record, existingMap)

        if (pncDayNumber != null && pncDayNumber in PncDeliveryManager.STANDARD_PNC_DAYS) {
            val details = PncDeliveryManager.extractDeliveryDetails(updated)
            if (details.isDelivered && pncDayNumber in details.completedVisitDays) {
                updated = PncDeliveryManager.applyDeliveryDetails(
                    updated,
                    details.copy(completedVisitDays = details.completedVisitDays - pncDayNumber)
                )
            }
        }
        return updated
    }

    private fun replaceAllChecklistTags(
        record: PregnantWomanRecord,
        checklists: Map<String, PncVisitChecklistRecord>
    ): PregnantWomanRecord {
        val baseNotes = VISIT_TAG_REGEX.replace(record.notes, "")
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()

        val encodedTags = checklists.values
            .sortedBy { it.visitKey }
            .map { encodeChecklistTag(it) }

        val combined = buildString {
            if (baseNotes.isNotBlank()) append(baseNotes)
            encodedTags.forEach { tag ->
                if (isNotEmpty()) append('\n')
                append(tag)
            }
        }
        return record.copy(notes = combined)
    }

    private fun encodeChecklistTag(item: PncVisitChecklistRecord): String {
        val key = sanitize(item.visitKey.uppercase(Locale.US))
        val at = sanitize(item.completedAt)
        val by = sanitize(item.completedBy)
        val checked = item.checkedItems
            .map { sanitize(it) }
            .filter { it.isNotBlank() }
            .sorted()
            .joinToString(",")
        val mbp = sanitize(item.motherBp)
        val mt = sanitize(item.motherTempF)
        val bwt = sanitize(item.babyWeightKg)
        val bt = sanitize(item.babyTempF)
        val n = sanitize(item.notes)

        return buildString {
            append(TAG_PREFIX)
            append("k=").append(key)
            if (at.isNotBlank()) append("|at=").append(at)
            if (by.isNotBlank()) append("|by=").append(by)
            if (checked.isNotBlank()) append("|chk=").append(checked)
            if (mbp.isNotBlank()) append("|mbp=").append(mbp)
            if (mt.isNotBlank()) append("|mt=").append(mt)
            if (bwt.isNotBlank()) append("|bwt=").append(bwt)
            if (bt.isNotBlank()) append("|bt=").append(bt)
            if (item.dangerSignFlag) append("|ds=1")
            if (n.isNotBlank()) append("|n=").append(n)
            append("]")
        }
    }

    fun proofsForVisit(
        allProofs: List<AncProofEntity>,
        ancId: String,
        visitTag: String
    ): List<AncProofEntity> {
        val normAncId = ancId.trim()
        val normTag = visitTag.trim().uppercase(Locale.US)
        return allProofs.filter {
            it.ancId.trim() == normAncId && it.visitTag.trim().uppercase(Locale.US) == normTag
        }.sortedByDescending { it.capturedTimestamp }
    }

    fun hasProofForVisit(
        allProofs: List<AncProofEntity>,
        ancId: String,
        visitTag: String
    ): Boolean {
        val normAncId = ancId.trim()
        val normTag = visitTag.trim().uppercase(Locale.US)
        return allProofs.any {
            it.ancId.trim() == normAncId && it.visitTag.trim().uppercase(Locale.US) == normTag
        }
    }

    /**
     * Counts completed PNC visits (D1–D42) and completed infant milestone checklists that still
     * lack an attached photo proof.
     */
    fun countVisitsMissingPhotoProof(
        record: PregnantWomanRecord,
        allProofs: List<AncProofEntity>
    ): Int {
        if (!PncDeliveryManager.isDelivered(record)) return 0
        val details = PncDeliveryManager.extractDeliveryDetails(record)
        val checklists = parseAllChecklists(record.notes)

        var missing = 0
        details.completedVisitDays.forEach { day ->
            if (!hasProofForVisit(allProofs, record.id, visitTagForPncDay(day))) {
                missing++
            }
        }
        checklists.keys
            .filter { isInfantVisitKey(it) }
            .forEach { infantKey ->
                if (!hasProofForVisit(allProofs, record.id, infantKey)) {
                    missing++
                }
            }
        return missing
    }

    fun buildInfantMilestones(
        ancId: String,
        details: DeliveryDetails,
        childVaccines: List<ChildVaccineStatus>,
        checklists: Map<String, PncVisitChecklistRecord>,
        allProofs: List<AncProofEntity>,
        today: Calendar = Calendar.getInstance()
    ): List<InfantMilestoneStatus> {
        val dod = PncDeliveryManager.parseDeliveryDate(details.deliveryDate)
        val todayStart = (today.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val displayFmt = SimpleDateFormat(DATE_FORMAT_DISPLAY, Locale.US)

        return INFANT_MILESTONES.map { def ->
            val scheduledCal = dod?.let {
                (it.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, def.dueOffsetDays) }
            }
            val scheduledStr = scheduledCal?.let { displayFmt.format(it.time) } ?: def.titleEn
            val groupVax = childVaccines.filter { it.spec.group.equals(def.groupCode, ignoreCase = true) }
            val vaxDone = groupVax.count { it.isCompleted }
            val vaxDue = groupVax.count { it.isDueOrOverdue }
            val checklistDone = checklists.containsKey(def.visitKey)
            val proofCount = proofsForVisit(allProofs, ancId, def.visitKey).size
            val diffDays = scheduledCal?.let {
                ((todayStart.timeInMillis - it.timeInMillis) / (1000L * 60L * 60L * 24L)).toInt()
            } ?: -1
            val dueOrOverdue = !checklistDone && (vaxDue > 0 || diffDays >= -3)

            InfantMilestoneStatus(
                def = def,
                scheduledDateStr = scheduledStr,
                vaccinesTotal = groupVax.size,
                vaccinesDone = vaxDone,
                vaccinesDueCount = vaxDue,
                isChecklistDone = checklistDone,
                proofCount = proofCount,
                isDueOrOverdue = dueOrOverdue
            )
        }
    }

    fun formatCurrentDateDdMmYyyy(): String {
        return SimpleDateFormat(DATE_FORMAT_INPUT, Locale.US).format(Calendar.getInstance().time)
    }

    private fun sanitize(raw: String): String {
        return raw.replace("|", " ")
            .replace("[", " ")
            .replace("]", " ")
            .replace("=", " ")
            .replace("\n", " ")
            .replace("\r", " ")
            .trim()
    }
}
