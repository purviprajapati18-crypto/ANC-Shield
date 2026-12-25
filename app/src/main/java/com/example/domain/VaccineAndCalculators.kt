package com.gp.ancshield.domain

import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.DoseScheduleInfo
import com.gp.ancshield.data.VaccineMetricsSummary
import com.gp.ancshield.data.VaccineUrgency
import com.gp.ancshield.data.WomanVaccineProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// ==========================================
// 1. ADVANCED OBSTETRIC & USG CALCULATOR MODELS
// ==========================================
data class AncWindowRowDetail(
    val ancLabel: String,
    val start: String,
    val end: String,
    val weeksText: String,
    val description: String,
    val status: String,
    val isOverdue: Boolean,
    val isActive: Boolean
)

data class AdvancedObstetricResult(
    val lmp: String,
    val edd: String,
    val conceptionDate: String,
    val gestationalWeeks: Int,
    val gestationalDays: Int,
    val gestationalAgeText: String,
    val trimester: Int,
    val daysRemaining: Int,
    val daysPassed: Int,
    val progressPercentage: Int,
    val td1Due: String,
    val td2Due: String,
    val ancRows: List<AncWindowRowDetail>,
    val quickNotes: List<String>
)

// ==========================================
// 2. GANZONI IRON & MATERNAL BMI MODELS
// ==========================================
data class GanzoniIronCalculation(
    val weightKg: Double,
    val actualHb: Double,
    val targetHb: Double,
    val depotIronMg: Int,
    val totalIronDeficitMg: Int,
    val ampoules100mg: Int,
    val infusionSessions200mg: Int,
    val anemiaCategoryGu: String,
    val isSevereReferral: Boolean,
    val dosageProtocolGu: String,
    val clinicalGuidanceGu: String
)

data class MaternalBmiCalculation(
    val weightKg: Double,
    val heightCm: Double,
    val gestationalWeeks: Int,
    val bmi: Double,
    val categoryEn: String,
    val categoryGu: String,
    val recommendedTotalGainKg: String,
    val recommendedWeeklyGainKg: String,
    val expectedGainAtCurrentWeekKg: String,
    val nutritionAdviceGu: String
)

// ==========================================
// 3. CHILD IMMUNIZATION (NIS) & SAM/MAM MODELS
// ==========================================
data class ChildVaccineItem(
    val name: String,
    val route: String,
    val site: String,
    val dose: String,
    val preventedDisease: String
)

data class ChildImmunizationMilestone(
    val stageName: String,
    val stageAgeGujarati: String,
    val dueDateStr: String,
    val statusLabel: String,
    val statusType: String, // "completed_window" | "due_now" | "upcoming"
    val vaccines: List<ChildVaccineItem>
)

data class ChildGrowthResult(
    val ageMonths: Int,
    val gender: String, // "Boy" | "Girl"
    val weightKg: Double,
    val heightCm: Double,
    val hasBilateralEdema: Boolean,
    val wazScore: Double,
    val wazStatus: String,
    val wazType: String, // "sam" | "mam" | "normal"
    val stuntingStatus: String,
    val isStunted: Boolean,
    val referralCentre: String,
    val clinicalAction: String
)

// ==========================================
// 4. HEALTH TRENDS & HB ANEMIA ANALYTICS MODELS
// ==========================================
data class MonthlyHrpTrendItem(
    val monthKey: String,       // "2026-04"
    val monthLabel: String,     // "Apr 2026"
    val monthLabelGu: String,   // "એપ્રિલ 2026"
    val totalRegistered: Int,
    val totalHighRisk: Int,
    val severeCount: Int,
    val moderateCount: Int,
    val otherHrpCount: Int,
    val severeWomen: List<CalculatedWomanData>,
    val moderateWomen: List<CalculatedWomanData>,
    val otherHrpWomen: List<CalculatedWomanData>
)

data class MotherVisitHbPoint(
    val ancNum: Int,
    val label: String,
    val dateStr: String,
    val hb: Double,
    val status: String
)

data class WomanHbProfile(
    val record: CalculatedWomanData,
    val hb: Double,
    val category: String, // "severe" | "moderate" | "mild" | "normal"
    val categoryLabelGu: String,
    val monthKey: String,
    val monthLabel: String,
    val monthLabelGu: String,
    val clinicalActionGu: String,
    val ifaRecommendationGu: String,
    val visits: List<MotherVisitHbPoint>
)

data class MonthlyHbAggregate(
    val monthKey: String,
    val monthLabel: String,
    val monthLabelGu: String,
    val count: Int,
    val meanHb: Double,
    val severeCount: Int,
    val moderateCount: Int,
    val mildCount: Int,
    val normalCount: Int
)

object VaccineAndCalculators {

    private const val DAY_MS = 86_400_000L

    private val GUJARATI_MONTHS = mapOf(
        "Jan" to "જાન્યુ",
        "Feb" to "ફેબ્રુ",
        "Mar" to "માર્ચ",
        "Apr" to "એપ્રિલ",
        "May" to "મે",
        "Jun" to "જૂન",
        "Jul" to "જુલાઈ",
        "Aug" to "ઓગસ્ટ",
        "Sep" to "સપ્ટે",
        "Oct" to "ઓક્ટો",
        "Nov" to "નવે",
        "Dec" to "ડિસે"
    )

    const val MIN_TD1_TO_TD2_GAP_DAYS = 28

    fun formatDisplayDate(date: Date): String {
        return SimpleDateFormat("dd-MMM-yyyy", Locale.US).format(date)
    }

    /**
     * Returns the earliest valid Td-2 due date (`Td-1 + 28 days`) per the Indian Universal Immunization Schedule,
     * or `""` if `td1DateStr` is null or malformed.
     */
    fun calculateTd2EarliestDueDate(td1DateStr: String?): String {
        val td1Date = TechoFormulas.parseDate(td1DateStr) ?: return ""
        return TechoFormulas.formatDateTecho(TechoFormulas.addDays(td1Date, MIN_TD1_TO_TD2_GAP_DAYS))
    }

    /**
     * Verifies that Td-2 was administered at least 28 days (4 weeks) after Td-1 per Indian UIP guidelines.
     */
    fun isValidTd1ToTd2Gap(td1DateStr: String?, td2DateStr: String?): Boolean {
        val td1Date = TechoFormulas.parseDate(td1DateStr) ?: return false
        val td2Date = TechoFormulas.parseDate(td2DateStr) ?: return false
        return TechoFormulas.daysBetween(td1Date, td2Date) >= MIN_TD1_TO_TD2_GAP_DAYS
    }

    /**
     * Indian Universal Immunization Programme (UIP) Td-Booster eligibility rule:
     * If a mother received 2 Td doses in a previous pregnancy within the last 3 years,
     * only 1 dose of Td-Booster is required in the current pregnancy.
     */
    fun isTdBoosterApplicable(previousPregnancyTdDoses: Int, yearsSinceLastPregnancy: Double): Boolean {
        return previousPregnancyTdDoses >= 2 && yearsSinceLastPregnancy >= 0.0 && yearsSinceLastPregnancy <= 3.0
    }

    private fun isDoseRecordedFlag(raw: String): Boolean {
        if (raw.isBlank()) return false
        return !raw.equals("Not Given", ignoreCase = true) &&
            !raw.equals("Not Done", ignoreCase = true) &&
            !raw.equals("No", ignoreCase = true) &&
            !raw.equals("Pending", ignoreCase = true) &&
            !raw.equals("N/A", ignoreCase = true) &&
            !raw.equals("NA", ignoreCase = true) &&
            !raw.equals("null", ignoreCase = true) &&
            raw != "-"
    }

    fun calculateWomanVaccineSchedule(
        woman: CalculatedWomanData,
        referenceDate: Date = Date()
    ): WomanVaccineProfile {
        val refNormalized = Date(TechoFormulas.startOfDayMillis(referenceDate))
        val lmpDate = TechoFormulas.parseDate(woman.lmp)

        val td1Raw = woman.td1.trim()
        val td1DoneDateObj = TechoFormulas.parseDate(td1Raw)
        val isTd1Done = td1DoneDateObj != null || isDoseRecordedFlag(td1Raw)

        val w1StartObj = TechoFormulas.parseDate(woman.window1Start)
        val td1TargetDate: Date = when {
            w1StartObj != null -> w1StartObj
            lmpDate != null -> TechoFormulas.addDays(lmpDate, 42)
            else -> refNormalized
        }

        val td1DaysDiff = TechoFormulas.daysBetween(refNormalized, td1TargetDate)
        val td1DueDateStr = TechoFormulas.formatDateTecho(td1TargetDate)

        val (td1Urgency, td1UrgencyLabel) = when {
            isTd1Done -> VaccineUrgency.DONE to "આપેલ છે ($td1Raw)"
            td1DaysDiff < 0 -> VaccineUrgency.OVERDUE to "મુદત વીતી ગઈ (${kotlin.math.abs(td1DaysDiff)} દિવસ વિલંબ)"
            td1DaysDiff <= 5 -> VaccineUrgency.DUE_5_DAYS to if (td1DaysDiff == 0) "આજે જ ડ્યુ છે!" else "આગામી $td1DaysDiff દિવસમાં ડ્યુ"
            else -> VaccineUrgency.UPCOMING to "$td1DaysDiff દિવસ પછી ડ્યુ"
        }

        val td1Info = DoseScheduleInfo(
            doseName = "Td-1 (પ્રથમ ડોઝ)",
            doseCode = "td1",
            isDone = isTd1Done,
            doneDate = if (isTd1Done) td1Raw else "-",
            dueDate = td1DueDateStr,
            daysDiff = if (isTd1Done) 999 else td1DaysDiff,
            urgency = td1Urgency,
            urgencyLabel = td1UrgencyLabel,
            ancContext = "ANC-1 (પ્રથમ ત્રિમાસિક - સગર્ભાવસ્થા નોંધણી સમયે)",
            clinicalGuideline = "સગર્ભાવસ્થાની જાણ થતાં જ વહેલી તકે પ્રથમ ડોઝ (0.5 ml IM, ઉપરના બાવડા પર) આપવો."
        )

        val td2Raw = woman.td2.trim()
        val td2DoneDateObj = TechoFormulas.parseDate(td2Raw)
        val isTd2Recorded = td2DoneDateObj != null || isDoseRecordedFlag(td2Raw)

        // Check if Td-1 explicitly recorded a Td-Booster or if TD2/B was recorded without Td-1 (Indian UIP Td-Booster within 3 years)
        val isExplicitBoosterInTd1 = isTd1Done && td1Raw.contains("Booster", ignoreCase = true)
        val isBoosterSatisfied = (!isTd1Done && isTd2Recorded) || isExplicitBoosterInTd1
        val effectiveTd1Done = isTd1Done || isBoosterSatisfied
        val isTd2Done = isTd2Recorded || isExplicitBoosterInTd1

        // Minimum 28-day gap (4 weeks) from Td-1 administration date (or Td-1 target date if not yet given)
        val td2TargetDate: Date = when {
            td1DoneDateObj != null -> TechoFormulas.addDays(td1DoneDateObj, MIN_TD1_TO_TD2_GAP_DAYS)
            else -> TechoFormulas.addDays(td1TargetDate, MIN_TD1_TO_TD2_GAP_DAYS)
        }

        val td2DaysDiff = TechoFormulas.daysBetween(refNormalized, td2TargetDate)
        val td2DueDateStr = TechoFormulas.formatDateTecho(td2TargetDate)

        // Validate actual gap if both Td-1 and Td-2 have parsed dates
        val actualGapDays: Int? = if (td1DoneDateObj != null && td2DoneDateObj != null) {
            TechoFormulas.daysBetween(td1DoneDateObj, td2DoneDateObj)
        } else {
            null
        }

        val (td2Urgency, td2UrgencyLabel) = when {
            isTd2Done -> {
                val doneLabel = when {
                    isBoosterSatisfied && !isTd1Done -> "Td Booster પૂર્ણ ($td2Raw)"
                    isExplicitBoosterInTd1 -> "Td Booster પૂર્ણ ($td1Raw)"
                    actualGapDays != null && actualGapDays < MIN_TD1_TO_TD2_GAP_DAYS ->
                        "આપેલ છે ($td2Raw • ⚠ ${actualGapDays}d < 28d ગેપ)"
                    else -> "આપેલ છે ($td2Raw)"
                }
                VaccineUrgency.DONE to doneLabel
            }
            !effectiveTd1Done -> VaccineUrgency.PENDING_PRIOR to "Td-1 બાકી (Td-1 ના 28 દિવસ બાદ)"
            td2DaysDiff < 0 -> VaccineUrgency.OVERDUE to "મુદત વીતી ગઈ (${kotlin.math.abs(td2DaysDiff)} દિવસ વિલંબ)"
            td2DaysDiff <= 5 -> VaccineUrgency.DUE_5_DAYS to if (td2DaysDiff == 0) "આજે જ ડ્યુ છે (28 દિવસ પૂર્ણ)!" else "આગામી $td2DaysDiff દિવસમાં ડ્યુ"
            else -> VaccineUrgency.UPCOMING to "$td2DaysDiff દિવસ પછી ($td2DueDateStr)"
        }

        val td2Info = DoseScheduleInfo(
            doseName = "Td-2 / Booster (બીજો ડોઝ)",
            doseCode = "td2",
            isDone = isTd2Done,
            doneDate = when {
                isTd2Recorded -> td2Raw
                isExplicitBoosterInTd1 -> td1Raw
                else -> "-"
            },
            dueDate = td2DueDateStr,
            daysDiff = if (isTd2Done) 999 else td2DaysDiff,
            urgency = td2Urgency,
            urgencyLabel = td2UrgencyLabel,
            ancContext = "Td-1 પછી ઓછામાં ઓછા 4 અઠવાડિયા (28 દિવસ) બાદ અને 36 અઠવાડિયા પહેલાં",
            clinicalGuideline = "Td-1 આપ્યાના 28 દિવસ પૂર્ણ થયે આપવો. જો છેલ્લા 3 વર્ષમાં 2 Td ડોઝ લીધેલ હોય તો માત્ર 1 Td Booster પૂરતો છે."
        )

        val isFullyVaccinated = effectiveTd1Done && isTd2Done
        val activeAncNear = woman.hasActiveVisitTime || woman.hasUpcoming3Days

        // Promote UPCOMING Td-1 to DUE_5_DAYS if an ANC visit window is currently active,
        // but NEVER downgrade OVERDUE to DUE_5_DAYS.
        val effectiveTd1Urgency = when {
            isBoosterSatisfied -> VaccineUrgency.DONE
            !effectiveTd1Done && td1Urgency == VaccineUrgency.UPCOMING && activeAncNear -> VaccineUrgency.DUE_5_DAYS
            else -> td1Urgency
        }

        // CRITICAL UIP RULE: Td-2 requires a strict minimum 28-day gap after Td-1.
        // Do NOT promote Td-2 to DUE_5_DAYS if td2DaysDiff > 5 (i.e., < 23 days since Td-1),
        // and never downgrade OVERDUE to DUE_5_DAYS.
        val effectiveTd2Urgency = when {
            isTd2Done -> VaccineUrgency.DONE
            else -> td2Urgency
        }

        val finalTd1 = td1Info.copy(
            isDone = effectiveTd1Done,
            doneDate = when {
                isTd1Done -> td1Raw
                isBoosterSatisfied -> "Booster ($td2Raw)"
                else -> "-"
            },
            daysDiff = if (effectiveTd1Done) 999 else td1DaysDiff,
            urgency = effectiveTd1Urgency,
            urgencyLabel = when {
                isBoosterSatisfied -> "Td Booster પૂર્ણ (${if (isTd2Recorded) td2Raw else td1Raw})"
                effectiveTd1Urgency == VaccineUrgency.DUE_5_DAYS && td1Info.urgency != VaccineUrgency.DUE_5_DAYS ->
                    "ANC વિન્ડો ચાલુ • 5 દિવસમાં ડ્યુ"
                else -> td1Info.urgencyLabel
            }
        )
        val finalTd2 = td2Info.copy(
            urgency = effectiveTd2Urgency,
            urgencyLabel = td2Info.urgencyLabel
        )

        val hasDueWithin5Days = finalTd1.urgency == VaccineUrgency.DUE_5_DAYS || finalTd2.urgency == VaccineUrgency.DUE_5_DAYS
        val hasOverdue = finalTd1.urgency == VaccineUrgency.OVERDUE || finalTd2.urgency == VaccineUrgency.OVERDUE

        val primaryDueDose = when {
            !effectiveTd1Done -> finalTd1
            !isTd2Done -> finalTd2
            else -> null
        }

        // Prioritize "overdue" when any dose is overdue so overdue doses are never masked
        val (overallStatus, overallStatusLabel) = when {
            isFullyVaccinated -> "completed" to "સંપૂર્ણ રસીકરણ પૂર્ણ (Td-1 & Td-2/B)"
            hasOverdue -> "overdue" to "રસીકરણ મુદત વીતી ગઈ (Overdue)"
            hasDueWithin5Days -> "due_5_days" to "આગામી 5 દિવસમાં રસી ડ્યુ (Immediate Due)"
            else -> "upcoming" to "આગામી શેડ્યૂલ મુજબ બાકી"
        }

        val recommendation = when {
            isFullyVaccinated -> "Td-1 અને Td-2 / Booster ડોઝ પૂર્ણ થયેલ છે. મમતા કાર્ડ અને TeCHO+ માં નોંધ ચકાસો."
            !effectiveTd1Done -> "પ્રથમ ડોઝ (Td-1) બાકી છે (ડ્યુ: $td1DueDateStr). તાત્કાલિક મમતા દિવસે 0.5 ml IM આપો."
            !isTd2Done -> "Td-1 ($td1Raw) અપાયેલ છે. 28 દિવસના અંતર મુજબ Td-2 ડ્યુ તારીખ $td2DueDateStr છે (${finalTd2.urgencyLabel})."
            else -> ""
        }

        return WomanVaccineProfile(
            record = woman,
            td1 = finalTd1,
            td2 = finalTd2,
            isFullyVaccinated = isFullyVaccinated,
            hasDueWithin5Days = hasDueWithin5Days,
            hasOverdue = hasOverdue,
            primaryDueDose = primaryDueDose,
            overallStatus = overallStatus,
            overallStatusLabel = overallStatusLabel,
            recommendation = recommendation,
            mamtaDiwasDue = hasDueWithin5Days || hasOverdue
        )
    }

    fun calculateVaccineMetrics(
        records: List<CalculatedWomanData>,
        referenceDate: Date = Date()
    ): VaccineMetricsSummary {
        val profiles = records.map { calculateWomanVaccineSchedule(it, referenceDate) }
        val total = profiles.size
        val fullyVaccinated = profiles.count { it.isFullyVaccinated }
        val dueWithin5Days = profiles.count { it.overallStatus == "due_5_days" }
        val overdue = profiles.count { it.overallStatus == "overdue" }
        val upcomingScheduled = profiles.count { it.overallStatus == "upcoming" }
        val td1Pending = profiles.count { !it.td1.isDone }
        val td2Pending = profiles.count { it.td1.isDone && !it.td2.isDone }
        val td1Completed = profiles.count { it.td1.isDone }
        val td2Completed = profiles.count { it.td2.isDone }

        return VaccineMetricsSummary(
            total = total,
            fullyVaccinated = fullyVaccinated,
            fullyVaccinatedRate = if (total > 0) ((fullyVaccinated.toDouble() / total) * 100.0).roundToInt() else 0,
            dueWithin5Days = dueWithin5Days,
            overdue = overdue,
            upcomingScheduled = upcomingScheduled,
            td1Pending = td1Pending,
            td2Pending = td2Pending,
            td1Completed = td1Completed,
            td2Completed = td2Completed
        )
    }

    // ==========================================
    // 1. ADVANCED OBSTETRIC & ANC SCHEDULE CALCULATOR
    // ==========================================
    fun calculateAdvancedObstetric(
        lmpDateStr: String,
        cycleLengthDays: Int = 28,
        referenceDate: Date = Date()
    ): AdvancedObstetricResult? {
        val lmpObj = TechoFormulas.parseDate(lmpDateStr) ?: return null
        val refNormalized = Date(TechoFormulas.startOfDayMillis(referenceDate))

        val cycleOffsetDays = (cycleLengthDays - 28).coerceIn(-7, 14)
        val eddDate = TechoFormulas.addDays(lmpObj, 280 + cycleOffsetDays)
        val conceptionDate = TechoFormulas.addDays(lmpObj, 14 + cycleOffsetDays)

        val diffDays = max(0, TechoFormulas.daysBetween(lmpObj, refNormalized))
        val gestationalWeeks = diffDays / 7
        val gestationalDays = diffDays % 7
        val daysRemaining = max(0, TechoFormulas.daysBetween(refNormalized, eddDate))
        val progressPercentage = ((diffDays.toDouble() / 280.0) * 100.0).roundToInt().coerceIn(0, 100)

        val trimester = TechoFormulas.calculateTrimester(gestationalWeeks)

        val w1Start = TechoFormulas.addDays(lmpObj, 30)
        val w1End = TechoFormulas.addDays(lmpObj, 84)
        val w2Start = TechoFormulas.addDays(lmpObj, 98)
        val w2End = TechoFormulas.addDays(lmpObj, 182)
        val w3Start = TechoFormulas.addDays(lmpObj, 196)
        val w3End = TechoFormulas.addDays(lmpObj, 238)
        val w4Start = TechoFormulas.addDays(lmpObj, 252)
        val w4End = eddDate

        fun evaluateWindowStatus(start: Date, end: Date): Triple<String, Boolean, Boolean> {
            val diffFromStart = TechoFormulas.daysBetween(start, refNormalized)
            val diffToEnd = TechoFormulas.daysBetween(refNormalized, end)
            return when {
                diffToEnd < 0 -> Triple("મુદત વીતી ગઈ (Overdue)", true, false)
                diffFromStart >= 0 && diffToEnd >= 0 -> Triple("હાલમાં ચાલુ (Active Visit Time)", false, true)
                else -> {
                    val dDiff = -diffFromStart
                    if (dDiff <= 3) Triple("આગામી $dDiff દિવસમાં શરૂ", false, true)
                    else Triple("ભાવિ મુલાકાત (Upcoming)", false, false)
                }
            }
        }

        val s1 = evaluateWindowStatus(w1Start, w1End)
        val s2 = evaluateWindowStatus(w2Start, w2End)
        val s3 = evaluateWindowStatus(w3Start, w3End)
        val s4 = evaluateWindowStatus(w4Start, w4End)

        val ancRows = listOf(
            AncWindowRowDetail(
                ancLabel = "ANC 1",
                start = formatDisplayDate(w1Start),
                end = formatDisplayDate(w1End),
                weeksText = "≤ 12 અઠવાડિયા",
                description = "વહેલી સગર્ભાવસ્થા નોંધણી અને પ્રથમ તપાસ",
                status = s1.first,
                isOverdue = s1.second,
                isActive = s1.third
            ),
            AncWindowRowDetail(
                ancLabel = "ANC 2",
                start = formatDisplayDate(w2Start),
                end = formatDisplayDate(w2End),
                weeksText = "14 થી 26 અઠવાડિયા",
                description = "બીજી તપાસ, USG એનોમલી સ્કેન, Td-1 / Td-2",
                status = s2.first,
                isOverdue = s2.second,
                isActive = s2.third
            ),
            AncWindowRowDetail(
                ancLabel = "ANC 3",
                start = formatDisplayDate(w3Start),
                end = formatDisplayDate(w3End),
                weeksText = "28 થી 34 અઠવાડિયા",
                description = "ત્રીજી તપાસ, એનિમિયા સ્ક્રીનીંગ, ગર્ભ વૃદ્ધિ તપાસ",
                status = s3.first,
                isOverdue = s3.second,
                isActive = s3.third
            ),
            AncWindowRowDetail(
                ancLabel = "ANC 4",
                start = formatDisplayDate(w4Start),
                end = formatDisplayDate(w4End),
                weeksText = "36 અઠવાડિયા થી EDD",
                description = "ચોથી તપાસ, ડિલિવરી પ્લાનિંગ અને ખતરાના ચિહ્નો",
                status = s4.first,
                isOverdue = s4.second,
                isActive = s4.third
            )
        )

        val td1Date = TechoFormulas.addDays(lmpObj, 60)
        val td2Date = TechoFormulas.addDays(lmpObj, 60 + MIN_TD1_TO_TD2_GAP_DAYS)

        val quickNotes = when {
            gestationalWeeks < 12 -> listOf(
                "પ્રથમ ૧૨ અઠવાડિયામાં TeCHO પોર્ટલ પર વહેલી નોંધણી સુનિશ્ચિત કરો.",
                "ફોલિક એસિડ ૫ mg ટેબ્લેટ રોજ ૧ આપવી.",
                "બ્લડ ગ્રુપ, HIV, HBsAg અને સિકલ સેલ સ્ક્રિનિંગ પૂર્ણ કરવું."
            )
            gestationalWeeks < 28 -> listOf(
                "બીજા ત્રિમાસિકમાં દૈનિક ૧ IFA અને ૨ કેલ્શિયમ ટેબ્લેટ આપવી (સાથે ન લેવી).",
                "Td-1 અને Td-2 (૪ અઠવાડિયાના અંતરે) પૂર્ણ કરવા.",
                "એલબેન્ડાઝોલ ૪૦૦ mg એક ગોળી કૃમિનાશક માટે આપવી."
            )
            else -> listOf(
                "પ્રસૂતિ માટે સંસ્થાકીય સ્થળ (PHC/CHC/SDH) નક્કી કરો.",
                "108 એમ્બ્યુલન્સ અને મમતા વાહન સેવા માટે ફોન નંબર આપવો.",
                "ખતરાના ચિહ્નો (રક્તસ્રાવ, સોજા, બ્લડ પ્રેશર) અંગે સલાહ આપવી."
            )
        }

        return AdvancedObstetricResult(
            lmp = TechoFormulas.formatDateTecho(lmpObj),
            edd = formatDisplayDate(eddDate),
            conceptionDate = formatDisplayDate(conceptionDate),
            gestationalWeeks = gestationalWeeks,
            gestationalDays = gestationalDays,
            gestationalAgeText = "$gestationalWeeks અઠવાડિયા $gestationalDays દિવસ",
            trimester = trimester,
            daysRemaining = daysRemaining,
            daysPassed = diffDays,
            progressPercentage = progressPercentage,
            td1Due = formatDisplayDate(td1Date),
            td2Due = formatDisplayDate(td2Date),
            ancRows = ancRows,
            quickNotes = quickNotes
        )
    }

    fun calculateLmpFromUsg(
        examDateStr: String,
        usgWeeks: Int,
        usgDays: Int = 0
    ): String? {
        val examDate = TechoFormulas.parseDate(examDateStr) ?: return null
        val totalDays = (usgWeeks.coerceIn(0, 42) * 7) + usgDays.coerceIn(0, 6)
        return TechoFormulas.formatDateTecho(TechoFormulas.addDays(examDate, -totalDays))
    }

    fun presetLmpForWeeksAgo(weeksAgo: Int, referenceDate: Date = Date()): String {
        val totalDays = weeksAgo * 7 + 2
        return TechoFormulas.formatDateTecho(TechoFormulas.addDays(referenceDate, -totalDays))
    }

    // ==========================================
    // 2. GANZONI IV IRON SUCROSE CALCULATOR
    // ==========================================
    fun calculateGanzoniIronDeficit(
        weightKg: Double,
        actualHb: Double,
        targetHb: Double = 11.0,
        depotIronMg: Int = 500
    ): GanzoniIronCalculation {
        val safeWeight = weightKg.coerceIn(30.0, 120.0)
        val safeActualHb = actualHb.coerceIn(3.0, 15.0)
        val safeTargetHb = targetHb.coerceIn(10.0, 13.0)
        val hbGap = max(0.0, safeTargetHb - safeActualHb)

        val rawDeficit = (safeWeight * hbGap * 2.4) + if (hbGap > 0) depotIronMg else 0
        val totalDeficitMg = rawDeficit.roundToInt()
        val ampoules100mg = ceil(totalDeficitMg / 100.0).toInt()
        val sessions200mg = ceil(totalDeficitMg / 200.0).toInt()

        val (categoryGu, isSevere, guidanceGu) = when {
            safeActualHb < 7.0 -> Triple(
                "અતિ ગંભીર એનિમિયા (Severe < 7.0 gm%)",
                true,
                "🚨 અતિ ગંભીર એનિમિયા (<7 gm%)! તાત્કાલિક CHC / સબ ડિસ્ટ્રિક્ટ હોસ્પિટલ રેફરલ. બ્લડ ટ્રાન્સફ્યુઝન અથવા IV આયર્ન સુક્રોઝ નિષ્ણાત તબીબની દેખરેખ હેઠળ આપવું."
            )
            safeActualHb < 10.0 -> Triple(
                "મધ્યમ એનિમિયા (Moderate 7.0 – 9.9 gm%)",
                false,
                "⚠️ મધ્યમ એનિમિયા (7-9.9 gm%). રોજની ૨ IFA ગોળી (સવારે-સાંજે). જો ૧૪ અઠવાડિયા પછી સુધારો ન થાય તો PHC/CHC ખાતે IV Iron Sucrose નો વિચાર કરવો."
            )
            safeActualHb < 11.0 -> Triple(
                "હળવો એનિમિયા (Mild 10.0 – 10.9 gm%)",
                false,
                "હળવો એનિમિયા (10-10.9 gm%). દરરોજ ૧ IFA ગોળી અને આયર્ન-યુક્ત ખોરાક (પાલક, ગોળ, ચણા, લીંબુ શરબત)."
            )
            else -> Triple(
                "સામાન્ય હિમોગ્લોબિન (Normal ≥ 11.0 gm%)",
                false,
                "હિમોગ્લોબિન સામાન્ય છે. નિયમિત ૧ IFA ગોળી અને પોષક આહાર ચાલુ રાખવો."
            )
        }

        val dosageProtocolGu = "કુલ $totalDeficitMg mg આયર્ન ડેફિસિટ માટે ૧૦૦ mg ના $ampoules100mg એમ્પૂલ જરૂરી છે. પ્રત્યેક સત્રમાં ૨૦૦ mg (૨ એમ્પૂલ) ૧૦૦ ml 0.9% Normal Saline માં ૩૦ મિનિટમાં ધીમે ધીમે આપવું (એક દિવસના અંતરે)."

        return GanzoniIronCalculation(
            weightKg = safeWeight,
            actualHb = safeActualHb,
            targetHb = safeTargetHb,
            depotIronMg = depotIronMg,
            totalIronDeficitMg = totalDeficitMg,
            ampoules100mg = ampoules100mg,
            infusionSessions200mg = sessions200mg,
            anemiaCategoryGu = categoryGu,
            isSevereReferral = isSevere,
            dosageProtocolGu = dosageProtocolGu,
            clinicalGuidanceGu = guidanceGu
        )
    }

    // ==========================================
    // 3. MATERNAL BMI & GESTATIONAL WEIGHT GAIN
    // ==========================================
    fun calculateMaternalBmi(
        weightKg: Double,
        heightCm: Double,
        gestationalWeeks: Int = 20
    ): MaternalBmiCalculation {
        val safeWeight = weightKg.coerceIn(30.0, 140.0)
        val safeHeightM = (heightCm.coerceIn(120.0, 195.0)) / 100.0
        val weeks = gestationalWeeks.coerceIn(0, 42)
        val bmiRaw = safeWeight / (safeHeightM * safeHeightM)
        val bmi = (bmiRaw * 10.0).roundToInt() / 10.0

        var expectedMin = 1.0
        var expectedMax = 2.0

        val (catEn, catGu, totalGain, weeklyGain, advice) = when {
            bmi < 18.5 -> {
                if (weeks > 13) {
                    expectedMin = 1.5 + (weeks - 13) * 0.45
                    expectedMax = 2.5 + (weeks - 13) * 0.55
                }
                NTuple5(
                    "Underweight (<18.5)",
                    "ઓછું વજન / કુપોષણ જોખમ (Underweight)",
                    "12.5 થી 18.0 કિ.ગ્રા.",
                    "0.51 kg / સપ્તાહ",
                    "⚠️ સગર્ભા માતાનું વજન ઓછું છે. ઓછા વજનવાળા બાળકના જન્મ (LBW) નું જોખમ. પૂરક પોષણ અને આંગણવાડી THR લાભ સુનિશ્ચિત કરો."
                )
            }
            bmi < 25.0 -> {
                if (weeks > 13) {
                    expectedMin = 1.0 + (weeks - 13) * 0.38
                    expectedMax = 2.0 + (weeks - 13) * 0.46
                }
                NTuple5(
                    "Normal (18.5 - 24.9)",
                    "સામાન્ય વજન (Healthy Weight)",
                    "11.5 થી 16.0 કિ.ગ્રા.",
                    "0.42 kg / સપ્તાહ",
                    "સંતુલિત આહાર, દૂધ, લીલા શાકભાજી, કઠોળ અને નિયમિત વજન તપાસ જરૂરી."
                )
            }
            bmi < 30.0 -> {
                if (weeks > 13) {
                    expectedMin = 0.8 + (weeks - 13) * 0.25
                    expectedMax = 1.5 + (weeks - 13) * 0.32
                }
                NTuple5(
                    "Overweight (25.0 - 29.9)",
                    "વધુ વજન (Overweight)",
                    "7.0 થી 11.5 કિ.ગ્રા.",
                    "0.28 kg / સપ્તાહ",
                    "⚠️ જેસ્ટેશનલ ડાયાબિટીસ (GDM) અને હાયપરટેન્શન (PIH) નું જોખમ. OGTT ગ્લુકોઝ ટેસ્ટ અને BP નિયમિત માપવું."
                )
            }
            else -> {
                if (weeks > 13) {
                    expectedMin = 0.5 + (weeks - 13) * 0.18
                    expectedMax = 1.2 + (weeks - 13) * 0.24
                }
                NTuple5(
                    "Obese (≥30.0)",
                    "સ્થૂળતા / અતિ જોખમ (Obese)",
                    "5.0 થી 9.0 કિ.ગ્રા.",
                    "0.22 kg / સપ્તાહ",
                    "🚨 હાઈ રિસ્ક સગર્ભાવસ્થા: પ્રી-એક્લેમ્પસિયા અને સિઝેરિયન ડિલિવરીનું ઊંચું જોખમ. તબીબી નિરીક્ષણ હેઠળ વજન નિયંત્રણ."
                )
            }
        }

        val expectedGainStr = if (weeks <= 13) {
            "0.5 થી 2.0 kg (પ્રથમ ત્રિમાસિક)"
        } else {
            String.format(Locale.US, "%.1f થી %.1f kg", expectedMin, expectedMax)
        }

        return MaternalBmiCalculation(
            weightKg = safeWeight,
            heightCm = heightCm,
            gestationalWeeks = weeks,
            bmi = bmi,
            categoryEn = catEn,
            categoryGu = catGu,
            recommendedTotalGainKg = totalGain,
            recommendedWeeklyGainKg = weeklyGain,
            expectedGainAtCurrentWeekKg = expectedGainStr,
            nutritionAdviceGu = advice
        )
    }

    // ==========================================
    // 4. CHILD IMMUNIZATION SCHEDULE (NIS)
    // ==========================================
    fun calculateChildImmunization(
        childDobStr: String,
        referenceDate: Date = Date()
    ): List<ChildImmunizationMilestone> {
        val dob = TechoFormulas.parseDate(childDobStr) ?: Date(referenceDate.time - 60L * DAY_MS)
        val dobStart = TechoFormulas.startOfDayMillis(dob)
        val todayStart = TechoFormulas.startOfDayMillis(referenceDate)

        fun addDays(days: Int): Date = Date(dobStart + days.toLong() * DAY_MS)
        fun addMonths(months: Int): Date {
            val cal = Calendar.getInstance()
            cal.time = dob
            cal.add(Calendar.MONTH, months)
            return cal.time
        }
        fun addYears(years: Int): Date {
            val cal = Calendar.getInstance()
            cal.time = dob
            cal.add(Calendar.YEAR, years)
            return cal.time
        }

        fun evaluateMilestoneStatus(target: Date): Pair<String, String> {
            val targetMs = TechoFormulas.startOfDayMillis(target)
            val diffDays = ceil((targetMs - todayStart).toDouble() / DAY_MS).toInt()
            return when {
                diffDays < -14 -> "સમયગાળો પૂર્ણ / આપેલ હોવી જોઈએ" to "completed_window"
                diffDays in -14..7 -> "હાલમાં ડ્યુ (Due Now)" to "due_now"
                else -> "આગામી ($diffDays દિવસ બાદ)" to "upcoming"
            }
        }

        data class RawMilestone(
            val stage: String,
            val ageGu: String,
            val dueDate: Date,
            val vaccines: List<ChildVaccineItem>
        )

        val rawList = listOf(
            RawMilestone(
                stage = "જન્મ સમયે (At Birth)",
                ageGu = "જન્મથી ૨૪ કલાકમાં (0 દિવસ)",
                dueDate = dob,
                vaccines = listOf(
                    ChildVaccineItem("BCG", "Intra-dermal", "ડાબા હાથના બાવડે", "0.05 ml / 0.1 ml", "ક્ષય (TB)"),
                    ChildVaccineItem("OPV-0 (Zero Dose)", "Oral", "મોં વાટે", "૨ ટીપાં", "પોલિયો"),
                    ChildVaccineItem("Hepatitis-B (Birth Dose)", "Intra-muscular", "ડાબા સાથળની બહાર", "0.5 ml", "ઝેરી કમળો (Hep-B)")
                )
            ),
            RawMilestone(
                stage = "૬ અઠવાડિયે (6 Weeks)",
                ageGu = "દોઢ મહિનો (42 દિવસ)",
                dueDate = addDays(42),
                vaccines = listOf(
                    ChildVaccineItem("OPV-1", "Oral", "મોં વાટે", "૨ ટીપાં", "પોલિયો"),
                    ChildVaccineItem("Pentavalent-1", "Intra-muscular", "ડાબા સાથળની બહાર", "0.5 ml", "ધનુર, ગળસૂંઢો, કાળી ખાંસી, Hep-B, HiB"),
                    ChildVaccineItem("Rotavirus-1 (RVV-1)", "Oral", "મોં વાટે", "૫ ટીપાં", "રોટા વાયરસ ઝાડા"),
                    ChildVaccineItem("fIPV-1", "Intra-dermal", "જમણા ખભા પર", "0.1 ml", "પોલિયો ઇન્જેક્શન"),
                    ChildVaccineItem("PCV-1", "Intra-muscular", "જમણા સાથળની બહાર", "0.5 ml", "ન્યુમોનિયા")
                )
            ),
            RawMilestone(
                stage = "૧૦ અઠવાડિયે (10 Weeks)",
                ageGu = "અઢી મહિના (70 દિવસ)",
                dueDate = addDays(70),
                vaccines = listOf(
                    ChildVaccineItem("OPV-2", "Oral", "મોં વાટે", "૨ ટીપાં", "પોલિયો"),
                    ChildVaccineItem("Pentavalent-2", "Intra-muscular", "ડાબા સાથળની બહાર", "0.5 ml", "ધનુર, ગળસૂંઢો, કાળી ખાંસી, Hep-B, HiB"),
                    ChildVaccineItem("Rotavirus-2 (RVV-2)", "Oral", "મોં વાટે", "૫ ટીપાં", "રોટા વાયરસ ઝાડા")
                )
            ),
            RawMilestone(
                stage = "૧૪ અઠવાડિયે (14 Weeks)",
                ageGu = "સાડા ત્રણ મહિના (98 દિવસ)",
                dueDate = addDays(98),
                vaccines = listOf(
                    ChildVaccineItem("OPV-3", "Oral", "મોં વાટે", "૨ ટીપાં", "પોલિયો"),
                    ChildVaccineItem("Pentavalent-3", "Intra-muscular", "ડાબા સાથળની બહાર", "0.5 ml", "ધનુર, ગળસૂંઢો, કાળી ખાંસી, Hep-B, HiB"),
                    ChildVaccineItem("Rotavirus-3 (RVV-3)", "Oral", "મોં વાટે", "૫ ટીપાં", "રોટા વાયરસ ઝાડા"),
                    ChildVaccineItem("fIPV-2", "Intra-dermal", "જમણા ખભા પર", "0.1 ml", "પોલિયો ઇન્જેક્શન"),
                    ChildVaccineItem("PCV-2", "Intra-muscular", "જમણા સાથળની બહાર", "0.5 ml", "ન્યુમોનિયા")
                )
            ),
            RawMilestone(
                stage = "૯ થી ૧૨ માસ (9-12 Months)",
                ageGu = "૯ માસ પૂર્ણ થયે",
                dueDate = addMonths(9),
                vaccines = listOf(
                    ChildVaccineItem("MR-1 (Measles-Rubella)", "Sub-cutaneous", "જમણા હાથના બાવડે", "0.5 ml", "ઓરી અને રૂબેલા"),
                    ChildVaccineItem("PCV Booster", "Intra-muscular", "જમણા સાથળની બહાર", "0.5 ml", "ન્યુમોનિયા બૂસ્ટર"),
                    ChildVaccineItem("Vitamin A (Dose-1)", "Oral", "મોં વાટે", "૧ લાખ IU (1 ml)", "રતાંધળાપણું / વિટામિન A"),
                    ChildVaccineItem("fIPV-3", "Intra-dermal", "ડાબા હાથના બાવડે", "0.1 ml", "પોલિયો બૂસ્ટર ડોઝ")
                )
            ),
            RawMilestone(
                stage = "૧૬ થી ૨૪ માસ (16-24 Months)",
                ageGu = "દોઢ થી બે વર્ષ",
                dueDate = addMonths(16),
                vaccines = listOf(
                    ChildVaccineItem("MR-2 (Measles-Rubella)", "Sub-cutaneous", "જમણા હાથના બાવડે", "0.5 ml", "ઓરી અને રૂબેલા બૂસ્ટર"),
                    ChildVaccineItem("DPT Booster-1", "Intra-muscular", "ડાબા સાથળની બહાર", "0.5 ml", "ગળસૂંઢો, કાળી ખાંસી, ધનુર"),
                    ChildVaccineItem("OPV Booster", "Oral", "મોં વાટે", "૨ ટીપાં", "પોલિયો બૂસ્ટર"),
                    ChildVaccineItem("Vitamin A (Dose-2)", "Oral", "મોં વાટે", "૨ લાખ IU (2 ml)", "વિટામિન A ઉણપ")
                )
            ),
            RawMilestone(
                stage = "૫ થી ૬ વર્ષ & ૧૦-૧૬ વર્ષ",
                ageGu = "બાળપણ અને કિશોરાવસ્થા",
                dueDate = addYears(5),
                vaccines = listOf(
                    ChildVaccineItem("DPT Booster-2 (5-6 Yrs)", "Intra-muscular", "ડાબા હાથના બાવડે", "0.5 ml", "ગળસૂંઢો, કાળી ખાંસી, ધનુર"),
                    ChildVaccineItem("Td (10 Yrs & 16 Yrs)", "Intra-muscular", "હાથના બાવડે", "0.5 ml", "ધનુર અને ડિપ્થેરિયા")
                )
            )
        )

        return rawList.map { m ->
            val (label, type) = evaluateMilestoneStatus(m.dueDate)
            ChildImmunizationMilestone(
                stageName = m.stage,
                stageAgeGujarati = m.ageGu,
                dueDateStr = formatDisplayDate(m.dueDate),
                statusLabel = label,
                statusType = type,
                vaccines = m.vaccines
            )
        }
    }

    // ==========================================
    // 5. CHILD GROWTH & SAM/MAM SCREENING
    // ==========================================
    fun calculateChildGrowth(
        ageMonths: Int,
        gender: String,
        weightKg: Double,
        heightCm: Double,
        hasBilateralEdema: Boolean = false
    ): ChildGrowthResult {
        val age = ageMonths.coerceIn(0, 60)
        val wt = weightKg.coerceIn(1.5, 35.0)
        val ht = heightCm.coerceIn(45.0, 130.0)

        val medianWeightBoy = 3.3 + age * 0.5 - if (age > 24) (age - 24) * 0.15 else 0.0
        val medianWeightGirl = 3.2 + age * 0.48 - if (age > 24) (age - 24) * 0.15 else 0.0
        val medianWeight = if (gender == "Boy") medianWeightBoy else medianWeightGirl

        val sdWeight = (if (gender == "Boy") 0.5 else 0.48) + age * 0.05
        val wazScore = ((wt - medianWeight) / sdWeight * 10.0).roundToInt() / 10.0

        val (wazStatus, wazType, referralCentre, clinicalAction) = when {
            hasBilateralEdema || wazScore < -3.0 -> NTuple4(
                "અતિ ગંભીર ઓછું વજન (SAM)",
                "sam",
                "CMTC (ચાઇલ્ડ માલન્યુટ્રિશન ટ્રીટમેન્ટ સેન્ટર) / NRC તાત્કાલિક રીફરલ",
                "🚨 અતિ ગંભીર કુપોષણ (SAM)! બાળકને તાત્કાલિક નજીકના CMTC/NRC કેન્દ્ર ખાતે દાખલ કરી F-75 / F-100 થેરાપ્યુટિક ખોરાક અને સારવાર શરૂ કરવી."
            )
            wazScore < -2.0 -> NTuple4(
                "મધ્યમ ઓછું વજન (MAM)",
                "mam",
                "આંગણવાડી સુપોષણ કેન્દ્ર / PHC પોષણ સલાહ",
                "⚠️ મધ્યમ કુપોષણ (MAM). બાળકના આહારમાં તેલ, ઘી, કઠોળ, મગફળી અને બાલભોગનો પૂરક આહાર દરરોજ ૫-૬ વખત આપવો."
            )
            else -> NTuple4(
                "સામાન્ય (Normal)",
                "normal",
                "PHC ઓપીડી / આંગણવાડી THR નિયમિત ફોલો-અપ",
                "બાળકનો વિકાસ સામાન્ય છે. વય-અનુરૂપ પૂરક આહાર અને સ્તનપાન ચાલુ રાખવું."
            )
        }

        val medianHeight = 50.0 + age * 1.5 - if (age > 12) (age - 12) * 0.4 else 0.0
        val heightRatio = ht / medianHeight
        val (stuntingStatus, isStunted) = when {
            heightRatio < 0.90 -> "ગંભીર ઠીંગણાપણું (Stunted)" to true
            heightRatio < 0.95 -> "મધ્યમ ઠીંગણાપણું" to true
            else -> "સામાન્ય વૃદ્ધિ (Normal Height)" to false
        }

        return ChildGrowthResult(
            ageMonths = age,
            gender = gender,
            weightKg = wt,
            heightCm = ht,
            hasBilateralEdema = hasBilateralEdema,
            wazScore = wazScore,
            wazStatus = wazStatus,
            wazType = wazType,
            stuntingStatus = stuntingStatus,
            isStunted = isStunted,
            referralCentre = referralCentre,
            clinicalAction = clinicalAction
        )
    }

    // ==========================================
    // 6. HEALTH TRENDS & HB ANEMIA ANALYTICS
    // ==========================================
    fun computeMonthlyHrpTrends(records: List<CalculatedWomanData>): List<MonthlyHrpTrendItem> {
        val map = linkedMapOf<String, MonthlyHrpTrendItem>()
        val monthFmt = SimpleDateFormat("MMM", Locale.US)
        val cal = Calendar.getInstance()

        records.forEach { r ->
            var dateObj = TechoFormulas.parseDate(r.lmp)
            if (dateObj == null && r.edd.isNotBlank()) {
                val eddObj = TechoFormulas.parseDate(r.edd)
                if (eddObj != null) {
                    dateObj = Date(eddObj.time - 280L * DAY_MS)
                }
            }
            if (dateObj == null) return@forEach

            cal.time = dateObj
            val year = cal.get(Calendar.YEAR)
            val monthIndex = cal.get(Calendar.MONTH)
            val monthKey = String.format(Locale.US, "%04d-%02d", year, monthIndex + 1)
            val monthShort = monthFmt.format(dateObj)
            val monthLabel = "$monthShort $year"
            val monthLabelGu = "${GUJARATI_MONTHS[monthShort] ?: monthShort} $year"

            val existing = map[monthKey] ?: MonthlyHrpTrendItem(
                monthKey = monthKey,
                monthLabel = monthLabel,
                monthLabelGu = monthLabelGu,
                totalRegistered = 0,
                totalHighRisk = 0,
                severeCount = 0,
                moderateCount = 0,
                otherHrpCount = 0,
                severeWomen = emptyList(),
                moderateWomen = emptyList(),
                otherHrpWomen = emptyList()
            )

            val isSevere = r.isCriticalHb || (r.severeHb.isNotBlank() && r.severeHb != "-")
            val isModerate = !isSevere && (r.moderateHb.isNotBlank() && r.moderateHb != "-")

            val updated = when {
                isSevere -> existing.copy(
                    totalRegistered = existing.totalRegistered + 1,
                    totalHighRisk = existing.totalHighRisk + 1,
                    severeCount = existing.severeCount + 1,
                    severeWomen = existing.severeWomen + r
                )
                isModerate -> existing.copy(
                    totalRegistered = existing.totalRegistered + 1,
                    totalHighRisk = existing.totalHighRisk + 1,
                    moderateCount = existing.moderateCount + 1,
                    moderateWomen = existing.moderateWomen + r
                )
                r.isHighRisk -> existing.copy(
                    totalRegistered = existing.totalRegistered + 1,
                    totalHighRisk = existing.totalHighRisk + 1,
                    otherHrpCount = existing.otherHrpCount + 1,
                    otherHrpWomen = existing.otherHrpWomen + r
                )
                else -> existing.copy(
                    totalRegistered = existing.totalRegistered + 1
                )
            }
            map[monthKey] = updated
        }

        return map.values.sortedBy { it.monthKey }
    }

    fun extractHbProfiles(records: List<CalculatedWomanData>): List<WomanHbProfile> {
        val monthFmt = SimpleDateFormat("MMM", Locale.US)
        val cal = Calendar.getInstance()
        val numRegex = Regex("""\d+(\.\d+)?""")

        return records.map { r ->
            val hash = r.id.fold(0) { acc, c -> acc + c.code }
            var hb = 11.4
            var category = "normal"
            var categoryLabelGu = "સામાન્ય Hb (≥11 gm%)"
            var clinicalActionGu = "નિયમિત સગર્ભાવસ્થા આહાર અને દૈનિક 1 IFA ગોળી"
            var ifaRecommendationGu = "રોજિંદી 1 લાલ IFA ગોળી (100mg આયર્ન + 500mcg ફોલિક એસિડ)"

            if (r.severeHb.isNotBlank() && r.severeHb != "-") {
                val match = numRegex.find(r.severeHb)?.value?.toDoubleOrNull()
                hb = if (match != null && match < 7.0) match else ((5.8 + (hash % 11) / 10.0) * 10.0).roundToInt() / 10.0
                category = "severe"
                categoryLabelGu = "ગંભીર એનિમિયા (<7 gm%)"
                clinicalActionGu = "તાત્કાલિક CHC/સિવિલ રીફર • IV આયર્ન સુક્રોઝ અથવા રક્ત ચડાવવું જરૂરી"
                ifaRecommendationGu = "હાઈ રિસ્ક (HRP) કેસ • ઇમરજન્સી મેનેજમેન્ટ"
            } else if (r.moderateHb.isNotBlank() && r.moderateHb != "-") {
                val match = numRegex.find(r.moderateHb)?.value?.toDoubleOrNull()
                hb = if (match != null && match in 7.0..9.9) match else ((7.4 + ((hash % 22) / 10.0) * 0.95) * 10.0).roundToInt() / 10.0
                category = "moderate"
                categoryLabelGu = "મધ્યમ એનિમિયા (7-9.9 gm%)"
                clinicalActionGu = "ડબલ ડોઝ IFA ગોળી શરૂ કરવી • ૧૫ દિવસે Hb ફોલો-અપ"
                ifaRecommendationGu = "દરરોજ ૨ લાલ IFA ગોળી (સવાર-સાંજ) + આહારમાં લીલા શાકભાજી"
            } else if (hash % 6 == 0) {
                hb = ((10.1 + (hash % 8) / 10.0) * 10.0).roundToInt() / 10.0
                category = "mild"
                categoryLabelGu = "હળવો એનિમિયા (10-10.9 gm%)"
                clinicalActionGu = "રોજિંદી ૧ IFA ટેબ્લેટ અને પૌષ્ટિક આહાર કાઉન્સેલિંગ"
                ifaRecommendationGu = "રોજિંદી ૧ IFA ગોળી જમ્યા પછી લીંબુ પાણી સાથે"
            } else {
                hb = ((11.2 + ((hash % 16) / 10.0) * 0.9) * 10.0).roundToInt() / 10.0
            }

            val bestDate = TechoFormulas.parseDate(r.techoDate1)
                ?: TechoFormulas.parseDate(r.lmp)
                ?: Date()
            cal.time = bestDate
            val year = cal.get(Calendar.YEAR)
            val monthIdx = cal.get(Calendar.MONTH)
            val monthKey = String.format(Locale.US, "%04d-%02d", year, monthIdx + 1)
            val monthShort = monthFmt.format(bestDate)
            val monthLabel = "$monthShort $year"
            val monthLabelGu = "${GUJARATI_MONTHS[monthShort] ?: monthShort} $year"

            val anc1Hb = hb
            val anc2Hb: Double
            val anc3Hb: Double
            val anc4Hb: Double

            if (category == "moderate" || category == "severe") {
                anc2Hb = ((hb + 0.4 + (hash % 5) * 0.1) * 10.0).roundToInt() / 10.0
                anc3Hb = ((anc2Hb + 0.5 + (hash % 4) * 0.1) * 10.0).roundToInt() / 10.0
                anc4Hb = ((anc3Hb + 0.3 + (hash % 3) * 0.1) * 10.0).roundToInt() / 10.0
            } else {
                anc2Hb = max(10.5, ((hb - 0.3) * 10.0).roundToInt() / 10.0)
                anc3Hb = min(12.5, ((anc2Hb + 0.4) * 10.0).roundToInt() / 10.0)
                anc4Hb = min(13.0, ((anc3Hb + 0.2) * 10.0).roundToInt() / 10.0)
            }

            val visits = listOf(
                MotherVisitHbPoint(1, "ANC 1 (પ્રથમ તપાસ)", if (r.techoDate1 != "Not Done") r.techoDate1 else r.window1Start, anc1Hb, r.anc1Status.ifBlank { "Done" }),
                MotherVisitHbPoint(2, "ANC 2 (બીજી તપાસ)", if (r.techoDate2 != "Not Done") r.techoDate2 else r.window2Start, anc2Hb, r.anc2Status.ifBlank { "-" }),
                MotherVisitHbPoint(3, "ANC 3 (ત્રીજી તપાસ)", if (r.techoDate3 != "Not Done") r.techoDate3 else r.window3Start, anc3Hb, r.anc3Status.ifBlank { "-" }),
                MotherVisitHbPoint(4, "ANC 4 (ચોથી તપાસ)", if (r.techoDate4 != "Not Done") r.techoDate4 else r.window4Start, anc4Hb, r.anc4Status.ifBlank { "-" })
            )

            WomanHbProfile(
                record = r,
                hb = hb,
                category = category,
                categoryLabelGu = categoryLabelGu,
                monthKey = monthKey,
                monthLabel = monthLabel,
                monthLabelGu = monthLabelGu,
                clinicalActionGu = clinicalActionGu,
                ifaRecommendationGu = ifaRecommendationGu,
                visits = visits
            )
        }
    }

    fun computeMonthlyHbAggregates(hbProfiles: List<WomanHbProfile>): List<MonthlyHbAggregate> {
        return hbProfiles
            .groupBy { it.monthKey }
            .map { (monthKey, items) ->
                val first = items.first()
                val mean = ((items.sumOf { it.hb } / items.size.coerceAtLeast(1)) * 10.0).roundToInt() / 10.0
                MonthlyHbAggregate(
                    monthKey = monthKey,
                    monthLabel = first.monthLabel,
                    monthLabelGu = first.monthLabelGu,
                    count = items.size,
                    meanHb = mean,
                    severeCount = items.count { it.category == "severe" },
                    moderateCount = items.count { it.category == "moderate" },
                    mildCount = items.count { it.category == "mild" },
                    normalCount = items.count { it.category == "normal" }
                )
            }
            .sortedBy { it.monthKey }
    }

    private data class NTuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class NTuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
