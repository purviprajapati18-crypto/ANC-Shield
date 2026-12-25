package com.gp.ancshield.domain

import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.HrpRiskSeverity
import com.gp.ancshield.data.MHMetrics
import com.gp.ancshield.data.PendingAction
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

data class ANCWindowsResult(
    val edd: String,
    val w1Start: String,
    val w1End: String,
    val w2Start: String,
    val w2End: String,
    val w3Start: String,
    val w3End: String,
    val w4Start: String,
    val w4End: String
)

data class HrpAssessmentResult(
    val severity: HrpRiskSeverity,
    val badgeLabelEn: String,
    val badgeLabelGu: String,
    val isHighRisk: Boolean,
    val isModerateRisk: Boolean,
    val isCriticalHb: Boolean,
    val isOverdueEdd: Boolean,
    val effectiveHb: Double?,
    val reasons: List<String>
)

object TechoFormulas {

    private val MONTH_MAP = mapOf(
        "jan" to 0, "january" to 0,
        "feb" to 1, "february" to 1,
        "mar" to 2, "march" to 2,
        "apr" to 3, "april" to 3,
        "may" to 4,
        "jun" to 5, "june" to 5,
        "jul" to 6, "july" to 6,
        "aug" to 7, "august" to 7,
        "sep" to 8, "sept" to 8, "september" to 8,
        "oct" to 9, "october" to 9,
        "nov" to 10, "november" to 10,
        "dec" to 11, "december" to 11
    )

    private val MONTH_NAMES = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private const val DAY_MS = 86_400_000L

    /**
     * Safely parses TeCHO+ and standard date strings (`D-Mon-YYYY`, `YYYY-MM-DD`, `DD/MM/YYYY`, `DD-MM-YYYY`).
     * Uses strict non-lenient Gregorian calendar validation so invalid leap-year dates (e.g., `29-Feb-2025`)
     * or out-of-range calendar dates (e.g., `31-Apr-2026`, `32-Jan-2026`, `00-Jan-2026`) return `null`
     * safely without rolling over or crashing.
     */
    fun parseDate(dateStr: String?): Date? {
        if (dateStr.isNullOrBlank()) return null
        val clean = dateStr.trim()
        if (clean == "-" ||
            clean.equals("Not Given", ignoreCase = true) ||
            clean.equals("Not Done", ignoreCase = true) ||
            clean.equals("N/A", ignoreCase = true) ||
            clean.equals("NA", ignoreCase = true) ||
            clean.equals("null", ignoreCase = true) ||
            clean.equals("Pending", ignoreCase = true) ||
            clean.equals("None", ignoreCase = true)
        ) {
            return null
        }

        // 1. Try "D-Mon-YYYY" or "D Mon YYYY" or "D-Month-YYYY" (e.g., 31-Jul-2025, 29-Feb-2024, 8-May-2026)
        val dmyAlphaRegex = Regex("^(\\d{1,2})[-/\\s]([A-Za-z]{3,9})[-/\\s](\\d{4})$")
        dmyAlphaRegex.matchEntire(clean)?.let { m ->
            val day = m.groupValues[1].toIntOrNull() ?: return null
            val monKey = m.groupValues[2].lowercase(Locale.US)
            val year = m.groupValues[3].toIntOrNull() ?: return null
            val monthIdx = MONTH_MAP[monKey] ?: return null
            return createNormalizedDate(year, monthIdx, day)
        }

        // 2. Try standard ISO "YYYY-MM-DD" or "YYYY/MM/DD"
        val isoRegex = Regex("^(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})$")
        isoRegex.matchEntire(clean)?.let { m ->
            val year = m.groupValues[1].toIntOrNull() ?: return null
            val monthIdx = (m.groupValues[2].toIntOrNull() ?: return null) - 1
            val day = m.groupValues[3].toIntOrNull() ?: return null
            return createNormalizedDate(year, monthIdx, day)
        }

        // 3. Try numeric "DD/MM/YYYY" or "DD-MM-YYYY"
        val numericRegex = Regex("^(\\d{1,2})[-/](\\d{1,2})[-/](\\d{4})$")
        numericRegex.matchEntire(clean)?.let { m ->
            val day = m.groupValues[1].toIntOrNull() ?: return null
            val monthIdx = (m.groupValues[2].toIntOrNull() ?: return null) - 1
            val year = m.groupValues[3].toIntOrNull() ?: return null
            return createNormalizedDate(year, monthIdx, day)
        }

        return null
    }

    private fun createNormalizedDate(year: Int, monthZeroBased: Int, day: Int): Date? {
        if (year !in 1900..2100 || monthZeroBased !in 0..11 || day !in 1..31) {
            return null
        }
        return try {
            val cal = Calendar.getInstance()
            cal.isLenient = false
            cal.clear()
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, monthZeroBased)
            cal.set(Calendar.DAY_OF_MONTH, day)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.time // Triggers non-lenient validation (e.g., rejects Feb 29 on non-leap years)
        } catch (_: Exception) {
            null
        }
    }

    fun normalizeStartOfDay(date: Date = Date()): Long {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /**
     * Computes exact calendar day difference (`endDate - startDate`) normalized to start-of-day,
     * immune to Daylight Saving Time (23h/25h) transitions and leap-year boundaries.
     */
    fun daysBetween(startDate: Date, endDate: Date): Int {
        val startMs = normalizeStartOfDay(startDate)
        val endMs = normalizeStartOfDay(endDate)
        return ((endMs - startMs).toDouble() / DAY_MS).roundToInt()
    }

    fun formatDate(date: Date?): String {
        if (date == null) return ""
        val cal = Calendar.getInstance()
        cal.time = date
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = MONTH_NAMES[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        return "$day-$month-$year"
    }

    fun startOfDayMillis(date: Date = Date()): Long = normalizeStartOfDay(date)

    fun formatDateTecho(date: Date?): String = formatDate(date)

    fun todayFormattedTecho(): String = formatDate(Date())

    fun addDays(date: Date, days: Int): Date {
        val cal = Calendar.getInstance()
        cal.time = date
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_MONTH, days)
        return cal.time
    }

    /**
     * Naegele's Rule / TeCHO+ standard EDD = LMP + 280 days.
     * Accurately accounts for 29-Feb in leap years via GregorianCalendar arithmetic.
     */
    fun calculateEDD(lmpStr: String?): String {
        val lmpDate = parseDate(lmpStr) ?: return ""
        return formatDate(addDays(lmpDate, 280))
    }

    /**
     * Classifies gestational weeks into Trimester 1 (0–12 weeks), Trimester 2 (13–28 weeks), or Trimester 3 (29+ weeks).
     */
    fun calculateTrimester(weeks: Int): Int {
        if (weeks <= 12) return 1
        if (weeks <= 28) return 2
        return 3
    }

    /**
     * Computes gestational age `(weeks, days, "${weeks}w ${days}d")` from LMP to `refDate`.
     * Returns `Triple(0, 0, "N/A")` for null/malformed LMP, and clamps future LMP dates (`days < 0`) to `0w 0d`.
     */
    fun calculateGestationalAge(lmpStr: String?, refDate: Date = Date()): Triple<Int, Int, String> {
        val lmpDate = parseDate(lmpStr) ?: return Triple(0, 0, "N/A")
        val totalDays = max(0, daysBetween(lmpDate, refDate))
        val weeks = totalDays / 7
        val days = totalDays % 7
        return Triple(weeks, days, "${weeks}w ${days}d")
    }

    /**
     * Exact TeCHO+ Gujarat Health Dept ANC schedule windows:
     * - EDD: LMP + 280 days
     * - ANC 1: LMP + 32 to LMP + 84 days
     * - ANC 2: LMP + 85 to LMP + 172 days
     * - ANC 3: LMP + 183 to LMP + 238 days
     * - ANC 4: LMP + 240 to LMP + 280 days
     */
    fun calculateANCWindows(lmpStr: String?): ANCWindowsResult {
        val lmpDate = parseDate(lmpStr)
            ?: return ANCWindowsResult("", "", "", "", "", "", "", "", "")
        return ANCWindowsResult(
            edd = formatDate(addDays(lmpDate, 280)),
            w1Start = formatDate(addDays(lmpDate, 32)),
            w1End = formatDate(addDays(lmpDate, 84)),
            w2Start = formatDate(addDays(lmpDate, 85)),
            w2End = formatDate(addDays(lmpDate, 172)),
            w3Start = formatDate(addDays(lmpDate, 183)),
            w3End = formatDate(addDays(lmpDate, 238)),
            w4Start = formatDate(addDays(lmpDate, 240)),
            w4End = formatDate(addDays(lmpDate, 280))
        )
    }

    fun evaluateVisitSlot(
        techoDate: String?,
        windowStart: String?,
        windowEnd: String?,
        statusGiven: String?,
        refDate: Date = Date()
    ): VisitSlotInfo {
        val cleanTecho = techoDate?.trim().orEmpty()
        val cleanStatus = statusGiven?.trim().orEmpty()
        val safeStartStr = windowStart?.trim().orEmpty()
        val safeEndStr = windowEnd?.trim().orEmpty()

        val isDone = cleanStatus.equals("done", ignoreCase = true) ||
            (cleanTecho.isNotBlank() &&
                !cleanTecho.equals("Not Done", ignoreCase = true) &&
                !cleanTecho.equals("Not Given", ignoreCase = true) &&
                !cleanTecho.equals("Pending", ignoreCase = true) &&
                cleanTecho != "-")

        if (isDone) {
            return VisitSlotInfo(
                slot = VisitSlotType.DONE,
                status = "Done",
                label = "Done (પૂર્ણ)",
                daysDiff = 0,
                windowStart = safeStartStr,
                windowEnd = safeEndStr
            )
        }

        val parsedStart = parseDate(safeStartStr)
        val parsedEnd = parseDate(safeEndStr)
        if (parsedStart != null && parsedEnd != null) {
            // Guard against inverted window dates
            val (start, end) = if (normalizeStartOfDay(parsedStart) <= normalizeStartOfDay(parsedEnd)) {
                parsedStart to parsedEnd
            } else {
                parsedEnd to parsedStart
            }

            val diffFromStart = daysBetween(start, refDate) // >= 0 if refDate is on or after start
            val diffToEnd = daysBetween(refDate, end)       // >= 0 if refDate is on or before end

            if (diffToEnd < 0) {
                val daysPast = max(1, -diffToEnd)
                return VisitSlotInfo(
                    slot = VisitSlotType.MISSED,
                    status = "Missed",
                    label = "Missed (મુદત વીતી ગઈ - $daysPast દિવસ થયા)",
                    daysDiff = daysPast,
                    windowStart = safeStartStr,
                    windowEnd = safeEndStr
                )
            }

            if (diffFromStart >= 0 && diffToEnd >= 0) {
                val daysLeft = max(0, diffToEnd)
                return VisitSlotInfo(
                    slot = VisitSlotType.VISIT_TIME,
                    status = "Visit Time",
                    label = "Visit Time (આ બંને તારીખ વચ્ચે - $daysLeft દિવસ બાકી)",
                    daysDiff = daysLeft,
                    windowStart = safeStartStr,
                    windowEnd = safeEndStr
                )
            }

            if (diffFromStart < 0) {
                val daysUntilStart = -diffFromStart
                if (daysUntilStart <= 3) {
                    val countText = if (daysUntilStart == 1) {
                        "આવતીકાલે શરૂ (૧ દિવસ બાકી)"
                    } else {
                        "$daysUntilStart દિવસમાં શરૂ"
                    }
                    return VisitSlotInfo(
                        slot = VisitSlotType.UPCOMING_3DAYS,
                        status = "Upcoming 3 Days",
                        label = "Upcoming ($countText)",
                        daysDiff = daysUntilStart,
                        windowStart = safeStartStr,
                        windowEnd = safeEndStr
                    )
                }
                return VisitSlotInfo(
                    slot = VisitSlotType.FUTURE,
                    status = "Future",
                    label = "બાકી ($daysUntilStart દિવસ પછી શરૂ)",
                    daysDiff = daysUntilStart,
                    windowStart = safeStartStr,
                    windowEnd = safeEndStr
                )
            }
        }

        if (cleanStatus.equals("Visit Time", ignoreCase = true)) {
            return VisitSlotInfo(
                slot = VisitSlotType.VISIT_TIME,
                status = "Visit Time",
                label = "Visit Time (આ બંને તારીખ વચ્ચે)",
                daysDiff = 0,
                windowStart = safeStartStr,
                windowEnd = safeEndStr
            )
        }

        return VisitSlotInfo(
            slot = VisitSlotType.FUTURE,
            status = "Future",
            label = "Future Window",
            daysDiff = 0,
            windowStart = safeStartStr,
            windowEnd = safeEndStr
        )
    }

    /**
     * Extracts numeric hemoglobin (g/dL) from explicit `hbLevel`, `severeHb`, `moderateHb`, or `notes`.
     */
    fun extractEffectiveHb(record: PregnantWomanRecord): Double? {
        record.hbLevel?.let { if (it > 0.0) return it }

        val numRegex = Regex("(\\d+\\.\\d+|\\d+)")
        val s = record.severeHb.trim()
        if (s.isNotEmpty() && s != "-" && !s.equals("No", ignoreCase = true)) {
            val parsed = numRegex.find(s)?.value?.toDoubleOrNull()
            if (parsed != null && parsed > 0.0) return parsed
            return 6.5 // Non-numeric positive flag in severeHb column
        }

        val m = record.moderateHb.trim()
        if (m.isNotEmpty() && m != "-" && !m.equals("No", ignoreCase = true)) {
            val parsed = numRegex.find(m)?.value?.toDoubleOrNull()
            if (parsed != null && parsed > 0.0) return parsed
            return 8.5 // Non-numeric positive flag in moderateHb column
        }

        // Check notes for "Hb: X.X" or "Hb X.X"
        if (record.notes.isNotBlank()) {
            val hbNotesMatch = Regex("(?i)\\bhb\\s*[:=]?\\s*(\\d+\\.\\d+|\\d+)").find(record.notes)
            val parsed = hbNotesMatch?.groupValues?.getOrNull(1)?.toDoubleOrNull()
            if (parsed != null && parsed in 2.0..18.0) return parsed
        }

        return null
    }

    fun isCriticalHbRecord(record: PregnantWomanRecord): Boolean {
        val hb = extractEffectiveHb(record)
        if (hb != null) {
            return hb < 7.0
        }
        val s = record.severeHb.trim()
        return s.isNotEmpty() && s != "-" && !s.equals("No", ignoreCase = true)
    }

    private fun extractEffectiveBp(record: PregnantWomanRecord): Pair<Int, Int> {
        if (record.systolicBp > 0 || record.diastolicBp > 0) {
            return record.systolicBp to record.diastolicBp
        }
        if (record.notes.isNotBlank()) {
            val bpMatch = Regex("(?i)(?:bp\\s*[:=]?\\s*)?(\\d{2,3})\\s*/\\s*(\\d{2,3})\\s*(?:mmhg)?").find(record.notes)
            if (bpMatch != null) {
                val sys = bpMatch.groupValues[1].toIntOrNull() ?: 0
                val dia = bpMatch.groupValues[2].toIntOrNull() ?: 0
                if (sys in 70..260 && dia in 40..180) {
                    return sys to dia
                }
            }
        }
        return 0 to 0
    }

    /**
     * Standardized High-Risk Pregnancy (HRP) classification with clear severity badges:
     * - `HrpRiskSeverity.NORMAL` ("Normal")
     * - `HrpRiskSeverity.MODERATE_RISK` ("Moderate Risk")
     * - `HrpRiskSeverity.HIGH_RISK` ("High Risk")
     *
     * Rules evaluated:
     * 1. Severe/Moderate Anemia: Hb < 7.0 g/dL = High Risk; Hb 7.0–9.9 g/dL = Moderate Risk
     * 2. Hypertension / PIH: Systolic >= 140 or Diastolic >= 90 mmHg = High Risk
     * 3. Teenage (< 19 yrs) or Elderly Primigravida / Age (>= 35 yrs), Grand Multipara (>= 4),
     *    short stature (< 145 cm), or low weight (< 45 kg) = High Risk
     * 4. Overdue EDD (> 40 weeks / > 280 days from LMP or past EDD) = High Risk;
     *    Missed ANC checkup window = flagged (at least Moderate Risk, or High Risk when combined with high-risk factors)
     */
    fun evaluateHrpRisk(
        record: PregnantWomanRecord,
        gestationalWeeks: Int,
        gestationalDays: Int,
        hasMissedVisit: Boolean,
        refDate: Date = Date()
    ): HrpAssessmentResult {
        val highRiskTriggers = mutableListOf<String>()
        val moderateRiskTriggers = mutableListOf<String>()

        // 1. Anemia classification (Hb < 7.0 g/dL = High Risk; 7.0–9.9 g/dL = Moderate Risk)
        val effectiveHb = extractEffectiveHb(record)
        val isCriticalHb = (effectiveHb != null && effectiveHb < 7.0) ||
            (effectiveHb == null && isCriticalHbRecord(record))

        if (isCriticalHb) {
            val hbDisplay = effectiveHb?.let { String.format(Locale.US, "%.1f", it) }
                ?: record.severeHb.ifBlank { "<7.0" }
            highRiskTriggers.add("ગંભીર એનિમિયા (Severe Hb $hbDisplay < 7 gm%)")
        } else if (
            (effectiveHb != null && effectiveHb in 7.0..9.9) ||
            (effectiveHb == null && record.moderateHb.isNotBlank() && record.moderateHb != "-" && !record.moderateHb.equals("No", true))
        ) {
            val hbDisplay = effectiveHb?.let { String.format(Locale.US, "%.1f", it) }
                ?: record.moderateHb.ifBlank { "7.0-9.9" }
            moderateRiskTriggers.add("મધ્યમ એનિમિયા (Moderate Hb $hbDisplay 7-9.9 gm%)")
        }

        // 2. Hypertension / PIH (Systolic >= 140 or Diastolic >= 90 mmHg)
        val (sysBp, diaBp) = extractEffectiveBp(record)
        if (sysBp >= 140 || diaBp >= 90) {
            highRiskTriggers.add("હાઈ બ્લડ પ્રેશર / PIH (BP $sysBp/$diaBp mmHg ≥ 140/90)")
        }

        // 3. Maternal Age, Gravida/Parity, Short Stature, Low Weight, Rh-Negative
        if (record.age in 1..18) {
            highRiskTriggers.add("નાની ઉંમરે સગર્ભાવસ્થા (Teenage Age ${record.age} < 19)")
        } else if (record.age >= 35) {
            val ageLabel = if (record.gravida <= 1) {
                "વધુ ઉંમરે પ્રથમ સગર્ભાવસ્થા (Elderly Primigravida Age ${record.age} >= 35)"
            } else {
                "વધુ ઉંમરે સગર્ભાવસ્થા (Elderly Age ${record.age} >= 35)"
            }
            highRiskTriggers.add(ageLabel)
        }

        if (record.gravida >= 4 || record.para >= 4) {
            highRiskTriggers.add("વારંવાર સગર્ભાવસ્થા (Grand Multipara G${record.gravida}P${record.para} >= 4)")
        }

        if (record.heightCm > 0.0 && record.heightCm < 145.0) {
            highRiskTriggers.add("ઓછી ઊંચાઈ (Short Stature ${record.heightCm} cm < 145 cm)")
        }

        if (record.weightKg > 0.0 && record.weightKg < 45.0) {
            highRiskTriggers.add("ઓછું વજન (Low Weight ${record.weightKg} kg < 45 kg)")
        }

        if (record.rhVe.equals("Yes", ignoreCase = true) || record.rhVe.contains("-ve", ignoreCase = true)) {
            highRiskTriggers.add("Rh નેગેટિવ (Rh -ve Mother)")
        }

        // 4. Overdue EDD (> 40 weeks) or Missed ANC checkup window
        val lmpDate = parseDate(record.lmp)
        val eddDate = parseDate(record.edd) ?: lmpDate?.let { addDays(it, 280) }
        val totalGaDays = gestationalWeeks * 7 + gestationalDays
        val isOverdueEdd = totalGaDays > 280 ||
            gestationalWeeks > 40 ||
            (eddDate != null && daysBetween(eddDate, refDate) > 0)

        if (isOverdueEdd) {
            highRiskTriggers.add("સંભવિત ડિલિવરી તારીખ વીતી ગઈ (Overdue EDD > 40 Weeks)")
        }

        if (hasMissedVisit) {
            moderateRiskTriggers.add("ANC તપાસ મુલાકાત ચૂકી ગયા (Missed ANC Checkup Window)")
        }

        val allReasons = highRiskTriggers + moderateRiskTriggers
        val severity = when {
            highRiskTriggers.isNotEmpty() -> HrpRiskSeverity.HIGH_RISK
            moderateRiskTriggers.isNotEmpty() -> HrpRiskSeverity.MODERATE_RISK
            else -> HrpRiskSeverity.NORMAL
        }

        return HrpAssessmentResult(
            severity = severity,
            badgeLabelEn = severity.badgeLabelEn,
            badgeLabelGu = severity.badgeLabelGu,
            isHighRisk = severity != HrpRiskSeverity.NORMAL,
            isModerateRisk = severity == HrpRiskSeverity.MODERATE_RISK,
            isCriticalHb = isCriticalHb,
            isOverdueEdd = isOverdueEdd,
            effectiveHb = effectiveHb,
            reasons = allReasons
        )
    }

    fun calculateRecordDetails(
        record: PregnantWomanRecord,
        refDate: Date = Date()
    ): CalculatedWomanData {
        val (weeks, days, gaText) = calculateGestationalAge(record.lmp, refDate)
        val trimester = calculateTrimester(weeks)
        val derivedWindows = calculateANCWindows(record.lmp)

        val effectiveEdd = record.edd.ifBlank { derivedWindows.edd }
        val w1Start = record.window1Start.ifBlank { derivedWindows.w1Start }
        val w1End = record.window1End.ifBlank { derivedWindows.w1End }
        val w2Start = record.window2Start.ifBlank { derivedWindows.w2Start }
        val w2End = record.window2End.ifBlank { derivedWindows.w2End }
        val w3Start = record.window3Start.ifBlank { derivedWindows.w3Start }
        val w3End = record.window3End.ifBlank { derivedWindows.w3End }
        val w4Start = record.window4Start.ifBlank { derivedWindows.w4Start }
        val w4End = record.window4End.ifBlank { derivedWindows.w4End }

        val normalizedRecord = if (
            record.edd != effectiveEdd ||
            record.window1Start != w1Start ||
            record.window1End != w1End ||
            record.window2Start != w2Start ||
            record.window2End != w2End ||
            record.window3Start != w3Start ||
            record.window3End != w3End ||
            record.window4Start != w4Start ||
            record.window4End != w4End
        ) {
            record.copy(
                edd = effectiveEdd,
                window1Start = w1Start,
                window1End = w1End,
                window2Start = w2Start,
                window2End = w2End,
                window3Start = w3Start,
                window3End = w3End,
                window4Start = w4Start,
                window4End = w4End
            )
        } else {
            record
        }

        // Evaluate all 4 ANC slots first so missed visits are known for HRP assessment
        val anc1Slot = evaluateVisitSlot(normalizedRecord.techoDate1, w1Start, w1End, normalizedRecord.anc1Status, refDate)
        val anc2Slot = evaluateVisitSlot(normalizedRecord.techoDate2, w2Start, w2End, normalizedRecord.anc2Status, refDate)
        val anc3Slot = evaluateVisitSlot(normalizedRecord.techoDate3, w3Start, w3End, normalizedRecord.anc3Status, refDate)
        val anc4Slot = evaluateVisitSlot(normalizedRecord.techoDate4, w4Start, w4End, normalizedRecord.anc4Status, refDate)

        var hasMissedVisit = false
        var hasActiveVisitTime = false
        var hasUpcoming3Days = false

        val slots = listOf(
            1 to anc1Slot,
            2 to anc2Slot,
            3 to anc3Slot,
            4 to anc4Slot
        )

        for ((_, slotInfo) in slots) {
            when (slotInfo.slot) {
                VisitSlotType.MISSED -> hasMissedVisit = true
                VisitSlotType.VISIT_TIME -> hasActiveVisitTime = true
                VisitSlotType.UPCOMING_3DAYS -> hasUpcoming3Days = true
                else -> {}
            }
        }

        val hrpAssessment = evaluateHrpRisk(
            record = normalizedRecord,
            gestationalWeeks = weeks,
            gestationalDays = days,
            hasMissedVisit = hasMissedVisit,
            refDate = refDate
        )

        val pendingActions = mutableListOf<PendingAction>()

        if (hrpAssessment.isCriticalHb) {
            pendingActions.add(
                PendingAction(
                    type = "severe_anemia_critical",
                    title = "🚨 તાત્કાલિક હાઈ-રિસ્ક રેફરલ: ગંભીર એનિમિયા (<7 gm%)",
                    details = "Hb અત્યંત ઓછું (${normalizedRecord.severeHb.ifEmpty { hrpAssessment.effectiveHb?.toString() ?: "<7 gm%" }}) - તાત્કાલિક આયર્ન સુક્રોઝ / બ્લડ ટ્રાન્સફ્યુઝન અને PHC/CHC મેડિકલ ઓફિસર રેફરલ જરૂરી"
                )
            )
        }

        val (sysBp, diaBp) = extractEffectiveBp(normalizedRecord)
        if (sysBp >= 140 || diaBp >= 90) {
            pendingActions.add(
                PendingAction(
                    type = "hypertension_pih",
                    title = "🚨 હાઈ બ્લડ પ્રેશર / PIH ($sysBp/$diaBp mmHg)",
                    details = "બ્લડ પ્રેશર ≥ 140/90 mmHg - પ્રી-એક્લેમ્પસિયા જોખમ તપાસ અને PHC/CHC મેડિકલ ઓફિસર રેફરલ જરૂરી"
                )
            )
        }

        if (hrpAssessment.isOverdueEdd) {
            pendingActions.add(
                PendingAction(
                    type = "overdue_edd",
                    title = "🚨 સંભવિત ડિલિવરી તારીખ વીતી ગઈ (Overdue EDD > 40 Weeks)",
                    details = "ગર્ભાવસ્થા 40 અઠવાડિયા કરતાં વધુ ($gaText) - તાત્કાલિક સંસ્થાકીય પ્રસૂતિ માટે હોસ્પિટલ રેફરલ"
                )
            )
        }

        // Missing Lab Tests
        val missingLabs = mutableListOf<String>()
        if (!normalizedRecord.bgRhDone.equals("Yes", true)) missingLabs.add("Blood Group/Rh")
        if (!normalizedRecord.hbsAgDone.equals("Yes", true)) missingLabs.add("HBsAg")
        if (!normalizedRecord.hivDone.equals("Yes", true)) missingLabs.add("HIV")
        if (!normalizedRecord.sickleDone.equals("Yes", true)) missingLabs.add("Sickle Cell")
        if (missingLabs.isNotEmpty()) {
            pendingActions.add(
                PendingAction(
                    type = "missing_lab",
                    title = "લેબોરેટરી તપાસ બાકી (${missingLabs.joinToString(", ")})",
                    details = "સબ-સેન્ટર / PHC ખાતે બાકી લોહીની તપાસ પૂર્ણ કરાવવી"
                )
            )
        }

        // Missing TD Vaccination
        val td1Missing = normalizedRecord.td1.isBlank() || normalizedRecord.td1.equals("Not Given", true) || normalizedRecord.td1 == "-"
        val td2Missing = normalizedRecord.td2.isBlank() || normalizedRecord.td2.equals("Not Given", true) || normalizedRecord.td2 == "-"
        if (td1Missing || td2Missing) {
            val missingTdLabel = when {
                td1Missing && td2Missing -> "TD-1 અને TD-2 બંને રસીકરણ બાકી"
                td2Missing -> "TD-2 / Booster રસીકરણ બાકી"
                else -> "TD-1 રસીકરણ નોંધ બાકી"
            }
            pendingActions.add(
                PendingAction(
                    type = "missing_td",
                    title = missingTdLabel,
                    details = "મમતા દિવસે ધનુરની રસી (TD Dose) આપવી અને TeCHO+ માં એન્ટ્રી કરવી"
                )
            )
        }

        for ((num, slotInfo) in slots) {
            when (slotInfo.slot) {
                VisitSlotType.MISSED -> {
                    pendingActions.add(
                        PendingAction(
                            type = "missed_anc",
                            title = "ANC $num મુલાકાત ચૂકી ગયા (Missed Visit)",
                            details = "તારીખ ${slotInfo.windowStart} થી ${slotInfo.windowEnd} વચ્ચે એન્ટ્રી કરવાની હતી (${slotInfo.daysDiff} દિવસ વીતી ગયા)",
                            ancNum = num
                        )
                    )
                }
                VisitSlotType.VISIT_TIME -> {
                    pendingActions.add(
                        PendingAction(
                            type = "visit_time",
                            title = "ANC $num મુલાકાતનો સમય ચાલુ છે (Visit Time)",
                            details = "આ બંને તારીખ વચ્ચે એન્ટ્રી કરવી: ${slotInfo.windowStart} થી ${slotInfo.windowEnd} (${slotInfo.daysDiff} દિવસ બાકી)",
                            ancNum = num
                        )
                    )
                }
                VisitSlotType.UPCOMING_3DAYS -> {
                    pendingActions.add(
                        PendingAction(
                            type = "upcoming_3days",
                            title = "ANC $num આગામી ૩ દિવસમાં શરૂ (Upcoming Visit)",
                            details = "તારીખ ${slotInfo.windowStart} થી મુલાકાત શરૂ થશે (${slotInfo.daysDiff} દિવસ અગાઉ નોટિસ)",
                            ancNum = num
                        )
                    )
                }
                else -> {}
            }
        }

        val primarySlot = when {
            hasMissedVisit -> VisitSlotType.MISSED
            hasActiveVisitTime -> VisitSlotType.VISIT_TIME
            hasUpcoming3Days -> VisitSlotType.UPCOMING_3DAYS
            anc1Slot.slot == VisitSlotType.DONE &&
                anc2Slot.slot == VisitSlotType.DONE &&
                anc3Slot.slot == VisitSlotType.DONE &&
                anc4Slot.slot == VisitSlotType.DONE -> VisitSlotType.DONE
            else -> VisitSlotType.FUTURE
        }

        if (!normalizedRecord.namoshreeApproved.equals("Yes", ignoreCase = true)) {
            pendingActions.add(
                PendingAction(
                    type = "namoshree_pending",
                    title = "નમોશ્રી યોજના ફોર્મ મંજૂરી બાકી",
                    details = "Namo Shree Scheme Form not yet approved in TeCHO+ portal"
                )
            )
        }

        return CalculatedWomanData(
            record = normalizedRecord,
            gestationalWeeks = weeks,
            gestationalDays = days,
            gestationalAgeText = gaText,
            trimester = trimester,
            isHighRisk = hrpAssessment.isHighRisk,
            isCriticalHb = hrpAssessment.isCriticalHb,
            highRiskReasons = hrpAssessment.reasons,
            anc1Slot = anc1Slot,
            anc2Slot = anc2Slot,
            anc3Slot = anc3Slot,
            anc4Slot = anc4Slot,
            hasMissedVisit = hasMissedVisit,
            hasActiveVisitTime = hasActiveVisitTime,
            hasUpcoming3Days = hasUpcoming3Days,
            primarySlot = primarySlot,
            pendingActions = pendingActions,
            riskSeverity = hrpAssessment.severity,
            riskBadgeLabel = hrpAssessment.badgeLabelEn,
            riskBadgeLabelGu = hrpAssessment.badgeLabelGu,
            isOverdueEdd = hrpAssessment.isOverdueEdd
        )
    }

    fun calculateMHMetrics(records: List<CalculatedWomanData>): MHMetrics {
        val total = records.size
        if (total == 0) return MHMetrics()

        var t1 = 0
        var t2 = 0
        var t3 = 0
        var a1Done = 0
        var a2Done = 0
        var a3Done = 0
        var a4Done = 0
        var visitTimeNow = 0
        var missedCount = 0
        var upcoming3DaysCount = 0
        var earlyReg = 0
        var highRisk = 0
        var severeAnemia = 0
        var moderateAnemia = 0
        var young = 0
        var advanced = 0
        var td1Count = 0
        var td2Count = 0
        var bgRhCount = 0
        var hivCount = 0
        var hbsAgCount = 0
        var sickleCount = 0
        var namoApproved = 0

        for (r in records) {
            when (r.trimester) {
                1 -> t1++
                2 -> t2++
                else -> t3++
            }
            if (r.anc1Slot.slot == VisitSlotType.DONE) {
                a1Done++
                earlyReg++
            }
            if (r.anc2Slot.slot == VisitSlotType.DONE) a2Done++
            if (r.anc3Slot.slot == VisitSlotType.DONE) a3Done++
            if (r.anc4Slot.slot == VisitSlotType.DONE) a4Done++

            if (r.hasActiveVisitTime) visitTimeNow++
            if (r.hasMissedVisit) missedCount++
            if (r.hasUpcoming3Days) upcoming3DaysCount++

            if (r.isHighRisk) highRisk++
            val hb = r.hbLevel
            if (r.isCriticalHb || (r.severeHb.isNotBlank() && r.severeHb != "-")) severeAnemia++
            if ((r.moderateHb.isNotBlank() && r.moderateHb != "-") || (hb != null && hb in 7.0..9.9)) moderateAnemia++
            if (r.age in 1..18) young++
            if (r.age >= 35) advanced++

            if (r.td1.isNotBlank() && !r.td1.equals("Not Given", true) && r.td1 != "-") td1Count++
            if (r.td2.isNotBlank() && !r.td2.equals("Not Given", true) && r.td2 != "-") td2Count++

            if (r.bgRhDone.equals("Yes", true)) bgRhCount++
            if (r.hivDone.equals("Yes", true)) hivCount++
            if (r.hbsAgDone.equals("Yes", true)) hbsAgCount++
            if (r.sickleDone.equals("Yes", true)) sickleCount++
            if (r.namoshreeApproved.equals("Yes", true)) namoApproved++
        }

        fun pct(count: Int): Int = ((count.toDouble() / total) * 100.0).roundToInt()

        return MHMetrics(
            totalRegistered = total,
            trimester1 = t1,
            trimester2 = t2,
            trimester3 = t3,
            anc1Done = a1Done,
            anc2Done = a2Done,
            anc3Done = a3Done,
            anc4Done = a4Done,
            ancVisitTimeNow = visitTimeNow,
            ancMissedCount = missedCount,
            ancUpcoming3DaysCount = upcoming3DaysCount,
            earlyRegistrationRate = pct(earlyReg),
            highRiskCount = highRisk,
            severeAnemiaCount = severeAnemia,
            moderateAnemiaCount = moderateAnemia,
            youngMothersCount = young,
            advancedAgeCount = advanced,
            td1CoverageRate = pct(td1Count),
            td2CoverageRate = pct(td2Count),
            bgRhCoverageRate = pct(bgRhCount),
            hivCoverageRate = pct(hivCount),
            hbsAgCoverageRate = pct(hbsAgCount),
            sickleCoverageRate = pct(sickleCount),
            namoshreeApprovedCount = namoApproved,
            namoshreePendingCount = total - namoApproved
        )
    }

    fun generateGujaratiReminderMessage(record: CalculatedWomanData): String {
        val missedVisits = record.pendingActions.filter { it.type == "missed_anc" }
        val activeVisits = record.pendingActions.filter { it.type == "visit_time" }
        val upcomingVisits = record.pendingActions.filter { it.type == "upcoming_3days" }

        var alertHeading = "નિયમિત સગર્ભાવસ્થા તપાસ (ANC)"
        var urgencyNote = ""

        when {
            missedVisits.isNotEmpty() -> {
                alertHeading = missedVisits.joinToString(", ") { it.title }
                urgencyNote = "⚠️ ખાસ નોંધ: આ મુલાકાતનો સમય વીતી ગયેલ છે. કૃપા કરીને વહેલી તકે આરોગ્ય કેન્દ્ર પર તપાસ કરાવી લેશો."
            }
            activeVisits.isNotEmpty() -> {
                alertHeading = activeVisits.joinToString(", ") { it.title }
                urgencyNote = "🔔 હાલમાં આપની તપાસની મુદત ચાલુ છે. મમતા દિવસે અથવા આરોગ્ય કેન્દ્ર ખાતે તપાસ પૂર્ણ કરાવો."
            }
            upcomingVisits.isNotEmpty() -> {
                alertHeading = upcomingVisits.joinToString(", ") { it.title }
                urgencyNote = "📅 આગામી ૩ દિવસમાં આપની મુલાકાતનો સમય શરૂ થઈ રહ્યો છે. આપના આશાબેન સાથે સંપર્કમાં રહો."
            }
        }

        return buildString {
            appendLine("નમસ્તે ${record.name}બેન,")
            appendLine()
            appendLine("આરોગ્ય પેટાકેન્દ્ર ${record.sc} (PHC ${record.phc}) તરફથી સ્નેહપૂર્વક યાદ અપાવવામાં આવે છે કે આપની $alertHeading બાબતે:")
            appendLine()
            appendLine("• અંદાજિત ડિલિવરી તારીખ (EDD): ${record.edd}")
            appendLine("• ગર્ભાવસ્થા અઠવાડિયા: ${record.gestationalAgeText}")
            if (urgencyNote.isNotEmpty()) {
                appendLine()
                appendLine(urgencyNote)
            }
            appendLine()
            appendLine("કૃપા કરીને આપના નજીકના આરોગ્ય કેન્દ્ર / પેટાકેન્દ્ર અથવા આશાબેનનો સંપર્ક કરી સમયસર તપાસ અને જરૂરી દવાઓ (આયર્ન-કેલ્શિયમ) મેળવી લેશો.")
            appendLine()
            appendLine("આપનું અને આપના બાળકના સ્વાસ્થ્યની કાળજી માટે,")
            append("આરોગ્ય વિભાગ, ગુજરાત સરકાર (CHO Morjadi)")
        }
    }
}
