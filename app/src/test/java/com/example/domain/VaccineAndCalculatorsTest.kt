package com.gp.ancshield.domain

import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.data.VaccineUrgency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VaccineAndCalculatorsTest {

    private fun buildCalculatedWoman(
        lmp: String = "01-Jan-2026",
        td1: String = "Not Given",
        td2: String = "Not Given",
        refDateStr: String = "15-Feb-2026"
    ) = TechoFormulas.calculateRecordDetails(
        record = PregnantWomanRecord(
            id = "VAC-001",
            name = "Vaccine Test Mother",
            lmp = lmp,
            edd = TechoFormulas.calculateEDD(lmp),
            mobile = "9876543210",
            td1 = td1,
            td2 = td2
        ),
        refDate = TechoFormulas.parseDate(refDateStr)!!
    )

    @Test
    fun td2EarliestDueDate_and_minimum28DayGap_followIndianUipRules() {
        // Td1 on 10-Jan-2026 -> Earliest Td2 is 28 days later on 7-Feb-2026
        assertEquals("7-Feb-2026", VaccineAndCalculators.calculateTd2EarliestDueDate("10-Jan-2026"))

        // Leap year 2024: Td1 on 15-Feb-2024 + 28 days = 14-Mar-2024 (29 days in Feb 2024)
        assertEquals("14-Mar-2024", VaccineAndCalculators.calculateTd2EarliestDueDate("15-Feb-2024"))

        // Non-leap year 2025: Td1 on 15-Feb-2025 + 28 days = 15-Mar-2025 (28 days in Feb 2025)
        assertEquals("15-Mar-2025", VaccineAndCalculators.calculateTd2EarliestDueDate("15-Feb-2025"))

        // Null / malformed Td1 returns empty string
        assertEquals("", VaccineAndCalculators.calculateTd2EarliestDueDate(null))
        assertEquals("", VaccineAndCalculators.calculateTd2EarliestDueDate("Not Given"))

        // Gap validation: < 28 days is invalid, >= 28 days is valid
        assertFalse(VaccineAndCalculators.isValidTd1ToTd2Gap("10-Jan-2026", "6-Feb-2026")) // 27 days
        assertTrue(VaccineAndCalculators.isValidTd1ToTd2Gap("10-Jan-2026", "7-Feb-2026"))  // 28 days
        assertTrue(VaccineAndCalculators.isValidTd1ToTd2Gap("10-Jan-2026", "20-Feb-2026")) // 41 days
        assertFalse(VaccineAndCalculators.isValidTd1ToTd2Gap("10-Jan-2026", "Not Given"))
    }

    @Test
    fun tdBoosterEligibility_matchesIndianUniversalImmunizationSchedule() {
        // 2 Td doses in previous pregnancy within last 3 years -> Td-Booster applicable
        assertTrue(VaccineAndCalculators.isTdBoosterApplicable(previousPregnancyTdDoses = 2, yearsSinceLastPregnancy = 2.0))
        assertTrue(VaccineAndCalculators.isTdBoosterApplicable(previousPregnancyTdDoses = 2, yearsSinceLastPregnancy = 3.0))

        // > 3 years since last pregnancy -> requires full Td-1 + Td-2 schedule
        assertFalse(VaccineAndCalculators.isTdBoosterApplicable(previousPregnancyTdDoses = 2, yearsSinceLastPregnancy = 3.5))

        // Only 1 prior dose -> requires Td-1 + Td-2
        assertFalse(VaccineAndCalculators.isTdBoosterApplicable(previousPregnancyTdDoses = 1, yearsSinceLastPregnancy = 1.5))
    }

    @Test
    fun calculateWomanVaccineSchedule_enforces28DayMinimumGapEvenDuringActiveAncWindow() {
        // Mother has LMP 01-Jan-2026 (ANC-1 window: 2-Feb-2026 to 26-Mar-2026).
        // She receives Td-1 on 5-Feb-2026. Reference date is 15-Feb-2026 (only 10 days after Td-1).
        // Td-2 is due on 5-Mar-2026 (18 days remaining). It MUST remain UPCOMING (not DUE_5_DAYS).
        val refDate = TechoFormulas.parseDate("15-Feb-2026")!!
        val woman = buildCalculatedWoman(
            lmp = "01-Jan-2026",
            td1 = "5-Feb-2026",
            td2 = "Not Given",
            refDateStr = "15-Feb-2026"
        )
        val profile = VaccineAndCalculators.calculateWomanVaccineSchedule(woman, refDate)

        assertTrue(profile.td1.isDone)
        assertEquals(VaccineUrgency.DONE, profile.td1.urgency)

        assertFalse(profile.td2.isDone)
        assertEquals("5-Mar-2026", profile.td2.dueDate)
        assertEquals(18, profile.td2.daysDiff)
        assertEquals(VaccineUrgency.UPCOMING, profile.td2.urgency)
        assertEquals("upcoming", profile.overallStatus)
    }

    @Test
    fun calculateWomanVaccineSchedule_flagsTd2DueWithin5DaysAndOverdueCorrectly() {
        // Td-1 given on 5-Feb-2026 -> Td-2 due on 5-Mar-2026.
        // At 2-Mar-2026 (3 days before Td-2 due date) -> DUE_5_DAYS
        val dueSoonRef = TechoFormulas.parseDate("2-Mar-2026")!!
        val womanDueSoon = buildCalculatedWoman(
            lmp = "01-Jan-2026",
            td1 = "5-Feb-2026",
            td2 = "Not Given",
            refDateStr = "2-Mar-2026"
        )
        val dueSoonProfile = VaccineAndCalculators.calculateWomanVaccineSchedule(womanDueSoon, dueSoonRef)
        assertEquals(3, dueSoonProfile.td2.daysDiff)
        assertEquals(VaccineUrgency.DUE_5_DAYS, dueSoonProfile.td2.urgency)
        assertTrue(dueSoonProfile.hasDueWithin5Days)
        assertEquals("due_5_days", dueSoonProfile.overallStatus)

        // At 12-Mar-2026 (7 days past Td-2 due date) -> OVERDUE
        val overdueRef = TechoFormulas.parseDate("12-Mar-2026")!!
        val womanOverdue = buildCalculatedWoman(
            lmp = "01-Jan-2026",
            td1 = "5-Feb-2026",
            td2 = "Not Given",
            refDateStr = "12-Mar-2026"
        )
        val overdueProfile = VaccineAndCalculators.calculateWomanVaccineSchedule(womanOverdue, overdueRef)
        assertEquals(-7, overdueProfile.td2.daysDiff)
        assertEquals(VaccineUrgency.OVERDUE, overdueProfile.td2.urgency)
        assertTrue(overdueProfile.hasOverdue)
        assertEquals("overdue", overdueProfile.overallStatus)
    }

    @Test
    fun calculateWomanVaccineSchedule_recognizesTdBoosterAsFullyImmunized() {
        val refDate = TechoFormulas.parseDate("15-Feb-2026")!!

        // Case 1: TD2/B column recorded while TD1 is "Not Given" (TeCHO+ Booster representation)
        val womanBoosterCol = buildCalculatedWoman(
            lmp = "01-Jan-2026",
            td1 = "Not Given",
            td2 = "10-Feb-2026",
            refDateStr = "15-Feb-2026"
        )
        val boosterProfile = VaccineAndCalculators.calculateWomanVaccineSchedule(womanBoosterCol, refDate)
        assertTrue(boosterProfile.isFullyVaccinated)
        assertTrue(boosterProfile.td1.isDone)
        assertTrue(boosterProfile.td2.isDone)
        assertEquals("completed", boosterProfile.overallStatus)
        assertNull(boosterProfile.primaryDueDose)

        // Case 2: Both Td-1 and Td-2 given with >= 28-day gap
        val womanBothDoses = buildCalculatedWoman(
            lmp = "01-Jan-2026",
            td1 = "5-Feb-2026",
            td2 = "6-Mar-2026",
            refDateStr = "10-Mar-2026"
        )
        val bothProfile = VaccineAndCalculators.calculateWomanVaccineSchedule(
            womanBothDoses,
            TechoFormulas.parseDate("10-Mar-2026")!!
        )
        assertTrue(bothProfile.isFullyVaccinated)
        assertEquals("completed", bothProfile.overallStatus)
        assertNotNull(bothProfile.td1)
        assertNotNull(bothProfile.td2)
    }
}
