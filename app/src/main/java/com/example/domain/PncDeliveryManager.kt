package com.gp.ancshield.domain

import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.PregnantWomanRecord
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DeliveryDetails(
    val isDelivered: Boolean = false,
    val deliveryDate: String = "",
    val deliveryPlace: String = "PHC",
    val deliveryType: String = "Normal",
    val outcome: String = "Live Birth",
    val babyWeightKg: String = "",
    val completedVisitDays: Set<Int> = emptySet(),
    val babySex: String = "",
    val breastfeedingInitiated: Boolean = false,
    val dangerSignsChecked: Boolean = false,
    val childVaccinesDone: Set<String> = emptySet()
)

data class PncVisitCheckpoint(
    val dayNumber: Int,
    val label: String,
    val scheduledDateStr: String,
    val isCompleted: Boolean,
    val isDueToday: Boolean,
    val isOverdue: Boolean
)

data class ChildVaccineSpec(
    val code: String,
    val label: String,
    val group: String,
    val dueOffsetDays: Int
)

data class ChildVaccineStatus(
    val spec: ChildVaccineSpec,
    val scheduledDateStr: String,
    val isCompleted: Boolean,
    val isDueOrOverdue: Boolean,
    val isOverdue: Boolean
)

/**
 * Structured, zero-migration delivery, PNC & child follow-up persistence helper.
 *
 * Encodes delivery and newborn follow-up metadata cleanly inside [PregnantWomanRecord.notes]
 * using a single normalized tag so Room, OfflineSyncQueue, Firestore, CSV exports, and
 * ZIP backups preserve all state automatically with zero database schema migration.
 */
object PncDeliveryManager {

    private const val TAG_PREFIX = "[PNC_DELIVERY|"
    private val TAG_REGEX = Regex("""\[PNC_DELIVERY\|([^\]]*)]""")
    private const val DATE_FORMAT_INPUT = "dd/MM/yyyy"
    private const val DATE_FORMAT_DISPLAY = "dd-MMM-yyyy"

    val STANDARD_PNC_DAYS = listOf(1, 3, 7, 14, 21, 28, 42)
    val DELIVERY_TYPES = listOf("Normal", "LSCS", "Home", "Assisted")
    val DELIVERY_PLACES = listOf("Sub-Centre", "PHC", "CHC/FRU", "Private", "Home")
    val DELIVERY_OUTCOMES = listOf("Live Birth", "Stillbirth")
    val BABY_SEX_OPTIONS = listOf("Boy", "Girl", "Twin")

    val STANDARD_CHILD_VACCINES: List<ChildVaccineSpec> = listOf(
        // At Birth
        ChildVaccineSpec("BCG", "BCG", "Birth", 0),
        ChildVaccineSpec("OPV0", "OPV-0", "Birth", 0),
        ChildVaccineSpec("HEPB0", "Hep-B 0", "Birth", 0),
        // 6 Weeks (42 days)
        ChildVaccineSpec("PENTA1", "Penta-1", "6w", 42),
        ChildVaccineSpec("OPV1", "OPV-1", "6w", 42),
        ChildVaccineSpec("RVV1", "RVV-1", "6w", 42),
        ChildVaccineSpec("FIPV1", "fIPV-1", "6w", 42),
        ChildVaccineSpec("PCV1", "PCV-1", "6w", 42),
        // 10 Weeks (70 days)
        ChildVaccineSpec("PENTA2", "Penta-2", "10w", 70),
        ChildVaccineSpec("OPV2", "OPV-2", "10w", 70),
        ChildVaccineSpec("RVV2", "RVV-2", "10w", 70),
        // 14 Weeks (98 days)
        ChildVaccineSpec("PENTA3", "Penta-3", "14w", 98),
        ChildVaccineSpec("OPV3", "OPV-3", "14w", 98),
        ChildVaccineSpec("RVV3", "RVV-3", "14w", 98),
        ChildVaccineSpec("FIPV2", "fIPV-2", "14w", 98),
        ChildVaccineSpec("PCV2", "PCV-2", "14w", 98),
        // 9 Months (270 days)
        ChildVaccineSpec("MR1", "MR-1", "9m", 270)
    )

    private val VALID_CHILD_VACCINE_CODES: Set<String> = STANDARD_CHILD_VACCINES.map { it.code }.toSet()

    fun isDelivered(record: PregnantWomanRecord): Boolean {
        return TAG_REGEX.containsMatchIn(record.notes)
    }

    fun isDelivered(woman: CalculatedWomanData): Boolean {
        return isDelivered(woman.record)
    }

    fun isLowBirthWeight(details: DeliveryDetails): Boolean {
        if (!details.isDelivered || details.outcome.equals("Stillbirth", ignoreCase = true)) return false
        val wt = details.babyWeightKg.trim().toDoubleOrNull() ?: return false
        return wt > 0.0 && wt < 2.5
    }

    fun extractDeliveryDetails(record: PregnantWomanRecord): DeliveryDetails {
        val match = TAG_REGEX.find(record.notes) ?: return DeliveryDetails(isDelivered = false)
        val rawBody = match.groupValues[1]
        val kv = rawBody.split("|")
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) null
                else part.substring(0, idx).trim().lowercase(Locale.US) to part.substring(idx + 1).trim()
            }
            .toMap()

        val completedDays = kv["visits"]
            .orEmpty()
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in STANDARD_PNC_DAYS }
            .toSet()

        val vaccinesDone = kv["cv"]
            .orEmpty()
            .split(",")
            .map { it.trim().uppercase(Locale.US) }
            .filter { it in VALID_CHILD_VACCINE_CODES }
            .toSet()

        return DeliveryDetails(
            isDelivered = true,
            deliveryDate = kv["date"].orEmpty(),
            deliveryPlace = kv["place"].orEmpty().ifBlank { "PHC" },
            deliveryType = kv["type"].orEmpty().ifBlank { "Normal" },
            outcome = kv["outcome"].orEmpty().ifBlank { "Live Birth" },
            babyWeightKg = kv["wt"].orEmpty(),
            completedVisitDays = completedDays,
            babySex = kv["sex"].orEmpty(),
            breastfeedingInitiated = kv["bf"] == "1" || kv["bf"].equals("true", ignoreCase = true),
            dangerSignsChecked = kv["ds"] == "1" || kv["ds"].equals("true", ignoreCase = true),
            childVaccinesDone = vaccinesDone
        )
    }

    fun stripDeliveryTag(notes: String): String {
        return TAG_REGEX.replace(notes, "")
            .replace(Regex("""\n{3,}"""), "\n\n")
            .trim()
    }

    fun applyDeliveryDetails(
        record: PregnantWomanRecord,
        details: DeliveryDetails
    ): PregnantWomanRecord {
        val cleanNotes = stripDeliveryTag(record.notes)
        val safeDate = sanitizeValue(details.deliveryDate.ifBlank { formatTodayDdMmYyyy() })
        val safePlace = sanitizeValue(details.deliveryPlace.ifBlank { "PHC" })
        val safeType = sanitizeValue(details.deliveryType.ifBlank { "Normal" })
        val safeOutcome = sanitizeValue(details.outcome.ifBlank { "Live Birth" })
        val safeWeight = sanitizeValue(details.babyWeightKg)
        val safeSex = sanitizeValue(details.babySex)
        val sortedVisits = details.completedVisitDays
            .filter { it in STANDARD_PNC_DAYS }
            .sorted()
            .joinToString(",")
        val sortedVaccines = details.childVaccinesDone
            .map { it.trim().uppercase(Locale.US) }
            .filter { it in VALID_CHILD_VACCINE_CODES }
            .sorted()
            .joinToString(",")

        val encodedTag = buildString {
            append(TAG_PREFIX)
            append("date=").append(safeDate)
            append("|place=").append(safePlace)
            append("|type=").append(safeType)
            append("|outcome=").append(safeOutcome)
            if (safeWeight.isNotBlank()) {
                append("|wt=").append(safeWeight)
            }
            if (safeSex.isNotBlank()) {
                append("|sex=").append(safeSex)
            }
            if (details.breastfeedingInitiated) {
                append("|bf=1")
            }
            if (details.dangerSignsChecked) {
                append("|ds=1")
            }
            if (sortedVisits.isNotBlank()) {
                append("|visits=").append(sortedVisits)
            }
            if (sortedVaccines.isNotBlank()) {
                append("|cv=").append(sortedVaccines)
            }
            append("]")
        }

        val combinedNotes = if (cleanNotes.isBlank()) encodedTag else "$cleanNotes\n$encodedTag"
        return record.copy(notes = combinedNotes)
    }

    fun clearDeliveryDetails(record: PregnantWomanRecord): PregnantWomanRecord {
        return record.copy(notes = stripDeliveryTag(record.notes))
    }

    fun togglePncVisitCompleted(record: PregnantWomanRecord, dayNumber: Int): PregnantWomanRecord {
        if (!isDelivered(record)) return record
        val current = extractDeliveryDetails(record)
        val updatedDays = if (dayNumber in current.completedVisitDays) {
            current.completedVisitDays - dayNumber
        } else {
            current.completedVisitDays + dayNumber
        }
        return applyDeliveryDetails(record, current.copy(completedVisitDays = updatedDays))
    }

    fun toggleChildVaccine(record: PregnantWomanRecord, vaccineCode: String): PregnantWomanRecord {
        if (!isDelivered(record)) return record
        val normalized = vaccineCode.trim().uppercase(Locale.US)
        if (normalized !in VALID_CHILD_VACCINE_CODES) return record
        val current = extractDeliveryDetails(record)
        val updatedVaccines = if (normalized in current.childVaccinesDone) {
            current.childVaccinesDone - normalized
        } else {
            current.childVaccinesDone + normalized
        }
        return applyDeliveryDetails(record, current.copy(childVaccinesDone = updatedVaccines))
    }

    fun formatTodayDdMmYyyy(calendar: Calendar = Calendar.getInstance()): String {
        val sdf = SimpleDateFormat(DATE_FORMAT_INPUT, Locale.US)
        return sdf.format(calendar.time)
    }

    fun parseDeliveryDate(dateStr: String): Calendar? {
        val trimmed = dateStr.trim()
        if (trimmed.isBlank()) return null
        val formats = listOf("dd/MM/yyyy", "dd-MM-yyyy", "dd-MMM-yyyy", "yyyy-MM-dd")
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }
                val parsed = sdf.parse(trimmed) ?: continue
                return Calendar.getInstance().apply {
                    time = parsed
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return null
    }

    fun isValidDeliveryDate(dateStr: String): Boolean {
        return parseDeliveryDate(dateStr) != null
    }

    fun daysSinceDelivery(
        deliveryDateStr: String,
        today: Calendar = Calendar.getInstance()
    ): Int {
        val dod = parseDeliveryDate(deliveryDateStr) ?: return 0
        val todayStart = (today.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = todayStart.timeInMillis - dod.timeInMillis
        return (diffMillis / (1000L * 60L * 60L * 24L)).toInt().coerceAtLeast(0)
    }

    fun calculatePncCheckpoints(
        details: DeliveryDetails,
        today: Calendar = Calendar.getInstance()
    ): List<PncVisitCheckpoint> {
        val dod = parseDeliveryDate(details.deliveryDate)
        val todayStart = (today.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val displayFmt = SimpleDateFormat(DATE_FORMAT_DISPLAY, Locale.US)

        return STANDARD_PNC_DAYS.map { day ->
            val offsetDays = (day - 1).coerceAtLeast(0)
            val scheduledCal = dod?.let {
                (it.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offsetDays) }
            }
            val scheduledStr = scheduledCal?.let { displayFmt.format(it.time) } ?: "Day $day"
            val isCompleted = day in details.completedVisitDays
            val diffFromToday = scheduledCal?.let {
                ((todayStart.timeInMillis - it.timeInMillis) / (1000L * 60L * 60L * 24L)).toInt()
            } ?: -1

            PncVisitCheckpoint(
                dayNumber = day,
                label = "D$day",
                scheduledDateStr = scheduledStr,
                isCompleted = isCompleted,
                isDueToday = !isCompleted && diffFromToday == 0,
                isOverdue = !isCompleted && diffFromToday > 0
            )
        }
    }

    fun calculateChildVaccines(
        details: DeliveryDetails,
        today: Calendar = Calendar.getInstance()
    ): List<ChildVaccineStatus> {
        val dod = parseDeliveryDate(details.deliveryDate)
        val todayStart = (today.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val displayFmt = SimpleDateFormat(DATE_FORMAT_DISPLAY, Locale.US)

        return STANDARD_CHILD_VACCINES.map { spec ->
            val scheduledCal = dod?.let {
                (it.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, spec.dueOffsetDays) }
            }
            val scheduledStr = scheduledCal?.let { displayFmt.format(it.time) } ?: spec.group
            val isCompleted = spec.code in details.childVaccinesDone
            val diffFromToday = scheduledCal?.let {
                ((todayStart.timeInMillis - it.timeInMillis) / (1000L * 60L * 60L * 24L)).toInt()
            } ?: -1
            ChildVaccineStatus(
                spec = spec,
                scheduledDateStr = scheduledStr,
                isCompleted = isCompleted,
                isDueOrOverdue = !isCompleted && diffFromToday >= -3,
                isOverdue = !isCompleted && diffFromToday > 7
            )
        }
    }

    fun hasDueOrOverdueVisit(
        record: PregnantWomanRecord,
        today: Calendar = Calendar.getInstance()
    ): Boolean {
        if (!isDelivered(record)) return false
        val details = extractDeliveryDetails(record)
        return calculatePncCheckpoints(details, today).any { it.isDueToday || it.isOverdue }
    }

    fun hasPendingChildVaccineDue(
        record: PregnantWomanRecord,
        today: Calendar = Calendar.getInstance()
    ): Boolean {
        if (!isDelivered(record)) return false
        val details = extractDeliveryDetails(record)
        if (details.outcome.equals("Stillbirth", ignoreCase = true)) return false
        return calculateChildVaccines(details, today).any { it.isDueOrOverdue }
    }

    fun formatPncChildWhatsAppMessage(
        woman: CalculatedWomanData,
        details: DeliveryDetails,
        checkpoints: List<PncVisitCheckpoint>,
        childVaccines: List<ChildVaccineStatus>
    ): String {
        val pendingPnc = checkpoints.filter { it.isDueToday || it.isOverdue }.map { it.label }
        val pendingVaccines = childVaccines.filter { it.isDueOrOverdue }.take(6).map { it.spec.label }
        val lbwNotice = if (isLowBirthWeight(details)) {
            "\n⚠️ ખાસ ધ્યાન: બાળકનું વજન ${details.babyWeightKg} kg (ઓછું વજન - LBW) છે. ગરમી અને નિયમિત સ્તનપાનનું ધ્યાન રાખશો."
        } else ""

        return buildString {
            append("નમસ્તે ${woman.name} બહેન (ANC ID: ${woman.id}),\n")
            append("પ્રસૂતિ તારીખ: ${details.deliveryDate}")
            if (details.babyWeightKg.isNotBlank()) append(" • બાળક વજન: ${details.babyWeightKg} kg")
            if (pendingPnc.isNotEmpty()) {
                append("\n• બાકી PNC મુલાકાત: ${pendingPnc.joinToString(", ")}")
            }
            if (pendingVaccines.isNotEmpty()) {
                append("\n• બાળકની બાકી રસી: ${pendingVaccines.joinToString(", ")}")
            }
            append(lbwNotice)
            append("\nકૃપા કરીને આરોગ્ય તપાસ અને રસીકરણ માટે ${AamProfileContext.displayShortCentreName("આયુષ્માન આરોગ્ય મંદિર")} ખાતે સંપર્ક કરશો. — ${AamProfileContext.displaySignature()}")
        }
    }

    fun filterActiveAnc(records: List<CalculatedWomanData>): List<CalculatedWomanData> {
        return records.filter { !isDelivered(it.record) }
    }

    fun filterDeliveredPnc(records: List<CalculatedWomanData>): List<CalculatedWomanData> {
        return records.filter { isDelivered(it.record) }
            .sortedBy {
                daysSinceDelivery(extractDeliveryDetails(it.record).deliveryDate)
            }
    }

    private fun sanitizeValue(value: String): String {
        return value.replace("|", " ")
            .replace("]", " ")
            .replace("[", " ")
            .replace("=", " ")
            .trim()
    }
}
