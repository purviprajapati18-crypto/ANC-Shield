package com.gp.ancshield.domain

import com.gp.ancshield.data.HrpRiskSeverity
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.data.VisitSlotType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TechoFormulasTest {

    private fun baseNormalRecord(
        id: String = "TEST-001",
        lmp: String = "01-Jan-2026",
        edd: String = "",
        age: Int = 24,
        hbLevel: Double? = 11.8,
        severeHb: String = "",
        moderateHb: String = "",
        systolicBp: Int = 118,
        diastolicBp: Int = 76,
        gravida: Int = 2,
        para: Int = 1,
        heightCm: Double = 156.0,
        weightKg: Double = 54.0,
        rhVe: String = "No",
        anc1Status: String = "Done",
        techoDate1: String = "10-Feb-2026",
        anc2Status: String = "",
        techoDate2: String = "Not Done",
        anc3Status: String = "",
        techoDate3: String = "Not Done",
        anc4Status: String = "",
        techoDate4: String = "Not Done",
        notes: String = ""
    ): PregnantWomanRecord {
        return PregnantWomanRecord(
            id = id,
            name = "Test Mother",
            lmp = lmp,
            edd = edd,
            mobile = "9876543210",
            age = age,
            hbLevel = hbLevel,
            severeHb = severeHb,
            moderateHb = moderateHb,
            systolicBp = systolicBp,
            diastolicBp = diastolicBp,
            gravida = gravida,
            para = para,
            heightCm = heightCm,
            weightKg = weightKg,
            rhVe = rhVe,
            anc1Status = anc1Status,
            techoDate1 = techoDate1,
            anc2Status = anc2Status,
            techoDate2 = techoDate2,
            anc3Status = anc3Status,
            techoDate3 = techoDate3,
            anc4Status = anc4Status,
            techoDate4 = techoDate4,
            notes = notes
        )
    }

    @Test
    fun parseDate_handlesLeapYearsAndRejectsInvalidDates() {
        // Valid leap year Feb 29 (2024 and 2028)
        assertNotNull(TechoFormulas.parseDate("29-Feb-2024"))
        assertNotNull(TechoFormulas.parseDate("2024-02-29"))
        assertNotNull(TechoFormulas.parseDate("29/02/2028"))

        // Invalid Feb 29 on non-leap years (2025, 2026)
        assertNull(TechoFormulas.parseDate("29-Feb-2025"))
        assertNull(TechoFormulas.parseDate("2025-02-29"))
        assertNull(TechoFormulas.parseDate("29/02/2026"))

        // Out-of-range calendar days
        assertNull(TechoFormulas.parseDate("30-Feb-2024"))
        assertNull(TechoFormulas.parseDate("31-Apr-2026"))
        assertNull(TechoFormulas.parseDate("31-Jun-2026"))
        assertNull(TechoFormulas.parseDate("32-Jan-2026"))
        assertNull(TechoFormulas.parseDate("00-Jan-2026"))
        assertNull(TechoFormulas.parseDate("2026-13-10"))

        // Null, blank, and sentinel strings
        assertNull(TechoFormulas.parseDate(null))
        assertNull(TechoFormulas.parseDate(""))
        assertNull(TechoFormulas.parseDate("   "))
        assertNull(TechoFormulas.parseDate("-"))
        assertNull(TechoFormulas.parseDate("Not Given"))
        assertNull(TechoFormulas.parseDate("Not Done"))
        assertNull(TechoFormulas.parseDate("N/A"))
        assertNull(TechoFormulas.parseDate("Pending"))
        assertNull(TechoFormulas.parseDate("invalid-date-text"))
    }

    @Test
    fun calculateEDD_adds280DaysAcrossStandardAndLeapYears() {
        // Non-leap year 2025: 1-Jan-2025 + 280 days = 8-Oct-2025
        assertEquals("8-Oct-2025", TechoFormulas.calculateEDD("1-Jan-2025"))

        // Leap year 2024 (includes 29-Feb-2024): 1-Jan-2024 + 280 days = 7-Oct-2024
        assertEquals("7-Oct-2024", TechoFormulas.calculateEDD("1-Jan-2024"))

        // Leap day LMP: 29-Feb-2024 + 280 days = 5-Dec-2024
        assertEquals("5-Dec-2024", TechoFormulas.calculateEDD("29-Feb-2024"))

        // Malformed / null inputs return empty string safely
        assertEquals("", TechoFormulas.calculateEDD(null))
        assertEquals("", TechoFormulas.calculateEDD(""))
        assertEquals("", TechoFormulas.calculateEDD("29-Feb-2025"))
        assertEquals("", TechoFormulas.calculateEDD("Not Done"))
    }

    @Test
    fun calculateGestationalAge_computesWeeksAndDaysSafely() {
        val refDate = TechoFormulas.parseDate("28-Jan-2026")!!
        // 1-Jan-2026 to 28-Jan-2026 = 27 days = 3w 6d
        val (w1, d1, text1) = TechoFormulas.calculateGestationalAge("1-Jan-2026", refDate)
        assertEquals(3, w1)
        assertEquals(6, d1)
        assertEquals("3w 6d", text1)

        // Leap year Feb crossing: 15-Feb-2024 to 14-Mar-2024 = 28 days (4w 0d)
        val refLeap = TechoFormulas.parseDate("14-Mar-2024")!!
        val (wLeap, dLeap, textLeap) = TechoFormulas.calculateGestationalAge("15-Feb-2024", refLeap)
        assertEquals(4, wLeap)
        assertEquals(0, dLeap)
        assertEquals("4w 0d", textLeap)

        // Non-leap year Feb crossing: 15-Feb-2025 to 14-Mar-2025 = 27 days (3w 6d)
        val refNonLeap = TechoFormulas.parseDate("14-Mar-2025")!!
        val (wNonLeap, dNonLeap, _) = TechoFormulas.calculateGestationalAge("15-Feb-2025", refNonLeap)
        assertEquals(3, wNonLeap)
        assertEquals(6, dNonLeap)

        // Future LMP date clamps to 0w 0d instead of negative numbers
        val (wFuture, dFuture, textFuture) = TechoFormulas.calculateGestationalAge("15-Feb-2026", refDate)
        assertEquals(0, wFuture)
        assertEquals(0, dFuture)
        assertEquals("0w 0d", textFuture)

        // Null or malformed LMP returns (0, 0, "N/A")
        assertEquals(Triple(0, 0, "N/A"), TechoFormulas.calculateGestationalAge(null, refDate))
        assertEquals(Triple(0, 0, "N/A"), TechoFormulas.calculateGestationalAge("invalid", refDate))
    }

    @Test
    fun calculateTrimester_classifiesTrimesterBoundariesCorrectly() {
        assertEquals(1, TechoFormulas.calculateTrimester(0))
        assertEquals(1, TechoFormulas.calculateTrimester(8))
        assertEquals(1, TechoFormulas.calculateTrimester(12))
        assertEquals(2, TechoFormulas.calculateTrimester(13))
        assertEquals(2, TechoFormulas.calculateTrimester(20))
        assertEquals(2, TechoFormulas.calculateTrimester(28))
        assertEquals(3, TechoFormulas.calculateTrimester(29))
        assertEquals(3, TechoFormulas.calculateTrimester(40))
    }

    @Test
    fun calculateANCWindows_and_evaluateVisitSlot_handleAllStatesAndEdgeCases() {
        val windows = TechoFormulas.calculateANCWindows("1-Jan-2025")
        assertEquals("8-Oct-2025", windows.edd)
        assertEquals("2-Feb-2025", windows.w1Start) // +32 days
        assertEquals("26-Mar-2025", windows.w1End)  // +84 days
        assertEquals("27-Mar-2025", windows.w2Start) // +85 days
        assertEquals("22-Jun-2025", windows.w2End)   // +172 days
        assertEquals("3-Jul-2025", windows.w3Start)  // +183 days
        assertEquals("27-Aug-2025", windows.w3End)   // +238 days
        assertEquals("29-Aug-2025", windows.w4Start) // +240 days
        assertEquals("8-Oct-2025", windows.w4End)    // +280 days

        // Invalid LMP produces empty strings without crashing
        val emptyWin = TechoFormulas.calculateANCWindows("bad-date")
        assertEquals("", emptyWin.edd)
        assertEquals("", emptyWin.w1Start)

        // Slot states relative to w1 (2-Feb-2025 .. 26-Mar-2025)
        val upcoming2DaysRef = TechoFormulas.parseDate("31-Jan-2025")!!
        val upcomingSlot = TechoFormulas.evaluateVisitSlot("Not Done", windows.w1Start, windows.w1End, "", upcoming2DaysRef)
        assertEquals(VisitSlotType.UPCOMING_3DAYS, upcomingSlot.slot)
        assertEquals(2, upcomingSlot.daysDiff)

        val activeVisitRef = TechoFormulas.parseDate("10-Feb-2025")!!
        val activeSlot = TechoFormulas.evaluateVisitSlot("Not Done", windows.w1Start, windows.w1End, "", activeVisitRef)
        assertEquals(VisitSlotType.VISIT_TIME, activeSlot.slot)

        val missedRef = TechoFormulas.parseDate("30-Mar-2025")!!
        val missedSlot = TechoFormulas.evaluateVisitSlot("Not Done", windows.w1Start, windows.w1End, "", missedRef)
        assertEquals(VisitSlotType.MISSED, missedSlot.slot)
        assertEquals(4, missedSlot.daysDiff)

        val doneSlot = TechoFormulas.evaluateVisitSlot("12-Feb-2025", windows.w1Start, windows.w1End, "Done", missedRef)
        assertEquals(VisitSlotType.DONE, doneSlot.slot)
    }

    @Test
    fun hrpClassification_assignsNormalModerateAndHighRiskBadgesCorrectly() {
        // Reference date: 15-Feb-2026 (45 days after LMP 01-Jan-2026 = 6w 3d, ANC1 Done, no missed visits)
        val refDate = TechoFormulas.parseDate("15-Feb-2026")!!

        // 1. Normal Mother -> NORMAL badge
        val normalCalc = TechoFormulas.calculateRecordDetails(baseNormalRecord(), refDate)
        assertEquals(HrpRiskSeverity.NORMAL, normalCalc.riskSeverity)
        assertEquals("Normal", normalCalc.riskBadgeLabel)
        assertFalse(normalCalc.isHighRisk)
        assertFalse(normalCalc.isModerateRisk)
        assertFalse(normalCalc.isCriticalHb)
        assertTrue(normalCalc.highRiskReasons.isEmpty())

        // 2. Moderate Anemia (Hb 7.0 - 9.9 g/dL) -> MODERATE_RISK badge
        val modAnemiaCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(hbLevel = 8.4),
            refDate
        )
        assertEquals(HrpRiskSeverity.MODERATE_RISK, modAnemiaCalc.riskSeverity)
        assertEquals("Moderate Risk", modAnemiaCalc.riskBadgeLabel)
        assertTrue(modAnemiaCalc.isHighRisk)
        assertTrue(modAnemiaCalc.isModerateRisk)
        assertFalse(modAnemiaCalc.isCriticalHb)

        // 3. Severe Anemia (Hb < 7.0 g/dL) -> HIGH_RISK badge + Critical Hb
        val sevAnemiaCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(hbLevel = 6.4),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, sevAnemiaCalc.riskSeverity)
        assertEquals("High Risk", sevAnemiaCalc.riskBadgeLabel)
        assertTrue(sevAnemiaCalc.isHighRisk)
        assertTrue(sevAnemiaCalc.isCriticalHb)

        // 4. Hypertension / PIH (Systolic >= 140 or Diastolic >= 90 mmHg) -> HIGH_RISK badge
        val pihSystolicCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(systolicBp = 142, diastolicBp = 84),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, pihSystolicCalc.riskSeverity)
        assertEquals("High Risk", pihSystolicCalc.riskBadgeLabel)
        assertTrue(pihSystolicCalc.highRiskReasons.any { it.contains("PIH") })

        val pihDiastolicCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(systolicBp = 132, diastolicBp = 92),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, pihDiastolicCalc.riskSeverity)

        // 5. Teenage (< 19 yrs) & Elderly Primigravida (>= 35 yrs) -> HIGH_RISK badge
        val teenageCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(age = 18),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, teenageCalc.riskSeverity)
        assertTrue(teenageCalc.highRiskReasons.any { it.contains("Teenage") })

        val elderlyPrimiCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(age = 35, gravida = 1),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, elderlyPrimiCalc.riskSeverity)
        assertTrue(elderlyPrimiCalc.highRiskReasons.any { it.contains("Elderly Primigravida") })

        // 6. Grand Multipara (gravida >= 4), Short Stature (< 145 cm), Low Weight (< 45 kg) -> HIGH_RISK badge
        val grandMultiparaCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(gravida = 4, para = 3),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, grandMultiparaCalc.riskSeverity)
        assertTrue(grandMultiparaCalc.highRiskReasons.any { it.contains("Grand Multipara") })

        val shortStatureCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(heightCm = 142.5),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, shortStatureCalc.riskSeverity)
        assertTrue(shortStatureCalc.highRiskReasons.any { it.contains("Short Stature") })

        val lowWeightCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(weightKg = 42.0),
            refDate
        )
        assertEquals(HrpRiskSeverity.HIGH_RISK, lowWeightCalc.riskSeverity)
        assertTrue(lowWeightCalc.highRiskReasons.any { it.contains("Low Weight") })

        // 7. Overdue EDD (> 40 weeks) -> HIGH_RISK badge + isOverdueEdd
        val overdueRefDate = TechoFormulas.parseDate("20-Oct-2026")!! // 292 days after 01-Jan-2026 = 41w 5d
        val overdueCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(
                anc1Status = "Done", techoDate1 = "10-Feb-2026",
                anc2Status = "Done", techoDate2 = "10-May-2026",
                anc3Status = "Done", techoDate3 = "10-Aug-2026",
                anc4Status = "Done", techoDate4 = "15-Sep-2026"
            ),
            overdueRefDate
        )
        assertTrue(overdueCalc.isOverdueEdd)
        assertEquals(HrpRiskSeverity.HIGH_RISK, overdueCalc.riskSeverity)
        assertTrue(overdueCalc.highRiskReasons.any { it.contains("Overdue EDD") })

        // 8. Missed ANC Checkup Window -> Flagged in highRiskReasons & at least MODERATE_RISK
        val missedAncRefDate = TechoFormulas.parseDate("10-Apr-2026")!! // Past ANC 1 end (26-Mar-2026)
        val missedAncCalc = TechoFormulas.calculateRecordDetails(
            baseNormalRecord(anc1Status = "", techoDate1 = "Not Done"),
            missedAncRefDate
        )
        assertTrue(missedAncCalc.hasMissedVisit)
        assertTrue(missedAncCalc.isHighRisk)
        assertEquals(HrpRiskSeverity.MODERATE_RISK, missedAncCalc.riskSeverity)
        assertEquals("Moderate Risk", missedAncCalc.riskBadgeLabel)
        assertTrue(missedAncCalc.highRiskReasons.any { it.contains("Missed ANC") })
    }
}
