package com.gp.ancshield.domain

import com.gp.ancshield.data.PregnantWomanRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PncChildFollowUpTest {

    private fun baseRecord(notes: String = ""): PregnantWomanRecord {
        return PregnantWomanRecord(
            id = "A2001",
            name = "Kavita Patel",
            mobile = "9876500001",
            age = 25,
            lmp = "01-Jan-2026",
            edd = "08-Oct-2026",
            sc = "Morjadi",
            phc = "Sagai",
            notes = notes
        )
    }

    private fun calOf(year: Int, monthOneBased: Int, day: Int): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, monthOneBased - 1, day, 0, 0, 0)
        }
    }

    @Test
    fun deliveryTagRoundTripPreservesNewbornFieldsAndExistingNotes() {
        var rec = baseRecord(notes = "Village: Kanda\nFollow-up note")
        rec = SubVillageAndPmmvyManager.applyPmmvyStatus(rec, true)

        val details = DeliveryDetails(
            isDelivered = true,
            deliveryDate = "10/10/2026",
            deliveryPlace = "CHC/FRU",
            deliveryType = "LSCS",
            outcome = "Live Birth",
            babyWeightKg = "2.35",
            completedVisitDays = setOf(1, 3, 7),
            babySex = "Girl",
            breastfeedingInitiated = true,
            dangerSignsChecked = true,
            childVaccinesDone = setOf("BCG", "OPV0", "HEPB0")
        )

        val saved = PncDeliveryManager.applyDeliveryDetails(rec, details)
        val extracted = PncDeliveryManager.extractDeliveryDetails(saved)

        assertTrue(extracted.isDelivered)
        assertEquals("10/10/2026", extracted.deliveryDate)
        assertEquals("CHC/FRU", extracted.deliveryPlace)
        assertEquals("LSCS", extracted.deliveryType)
        assertEquals("Live Birth", extracted.outcome)
        assertEquals("2.35", extracted.babyWeightKg)
        assertEquals("Girl", extracted.babySex)
        assertTrue(extracted.breastfeedingInitiated)
        assertTrue(extracted.dangerSignsChecked)
        assertEquals(setOf(1, 3, 7), extracted.completedVisitDays)
        assertEquals(setOf("BCG", "OPV0", "HEPB0"), extracted.childVaccinesDone)
        assertTrue(saved.notes.contains("Follow-up note"))
        assertEquals("Kanda", SubVillageAndPmmvyManager.extractSubVillage(saved))
        assertTrue(SubVillageAndPmmvyManager.isPmmvyDone(saved))
    }

    @Test
    fun isLowBirthWeightChecksStrictThresholdAndOutcome() {
        val lbw = DeliveryDetails(isDelivered = true, outcome = "Live Birth", babyWeightKg = "2.49")
        val normal = DeliveryDetails(isDelivered = true, outcome = "Live Birth", babyWeightKg = "2.5")
        val heavy = DeliveryDetails(isDelivered = true, outcome = "Live Birth", babyWeightKg = "3.2")
        val zero = DeliveryDetails(isDelivered = true, outcome = "Live Birth", babyWeightKg = "0")
        val blank = DeliveryDetails(isDelivered = true, outcome = "Live Birth", babyWeightKg = "")
        val stillbirth = DeliveryDetails(isDelivered = true, outcome = "Stillbirth", babyWeightKg = "1.8")
        val notDelivered = DeliveryDetails(isDelivered = false, outcome = "Live Birth", babyWeightKg = "2.0")

        assertTrue(PncDeliveryManager.isLowBirthWeight(lbw))
        assertFalse(PncDeliveryManager.isLowBirthWeight(normal))
        assertFalse(PncDeliveryManager.isLowBirthWeight(heavy))
        assertFalse(PncDeliveryManager.isLowBirthWeight(zero))
        assertFalse(PncDeliveryManager.isLowBirthWeight(blank))
        assertFalse(PncDeliveryManager.isLowBirthWeight(stillbirth))
        assertFalse(PncDeliveryManager.isLowBirthWeight(notDelivered))
    }

    @Test
    fun toggleChildVaccineAddsRemovesAndIgnoresInvalidOrUndelivered() {
        val undelivered = baseRecord()
        assertEquals(undelivered, PncDeliveryManager.toggleChildVaccine(undelivered, "BCG"))

        val delivered = PncDeliveryManager.applyDeliveryDetails(
            undelivered,
            DeliveryDetails(isDelivered = true, deliveryDate = "10/10/2026")
        )

        val afterAdd = PncDeliveryManager.toggleChildVaccine(delivered, "bcg")
        assertEquals(setOf("BCG"), PncDeliveryManager.extractDeliveryDetails(afterAdd).childVaccinesDone)

        val afterSecond = PncDeliveryManager.toggleChildVaccine(afterAdd, "PENTA1")
        assertEquals(setOf("BCG", "PENTA1"), PncDeliveryManager.extractDeliveryDetails(afterSecond).childVaccinesDone)

        val afterInvalid = PncDeliveryManager.toggleChildVaccine(afterSecond, "UNKNOWN_VAX")
        assertEquals(setOf("BCG", "PENTA1"), PncDeliveryManager.extractDeliveryDetails(afterInvalid).childVaccinesDone)

        val afterRemove = PncDeliveryManager.toggleChildVaccine(afterInvalid, "BCG")
        assertEquals(setOf("PENTA1"), PncDeliveryManager.extractDeliveryDetails(afterRemove).childVaccinesDone)
    }

    @Test
    fun calculateChildVaccinesMarksDueAndOverdueCorrectly() {
        val details = DeliveryDetails(
            isDelivered = true,
            deliveryDate = "01/10/2026",
            childVaccinesDone = setOf("BCG")
        )
        // Day 45 after delivery: Birth vaccines overdue (>7 days), 6w (42d) due, 10w (70d) & 9m (270d) not yet due
        val today = calOf(2026, 11, 15)
        val statuses = PncDeliveryManager.calculateChildVaccines(details, today).associateBy { it.spec.code }

        assertEquals(17, statuses.size)
        assertTrue(statuses.getValue("BCG").isCompleted)
        assertFalse(statuses.getValue("BCG").isDueOrOverdue)

        assertTrue(statuses.getValue("OPV0").isDueOrOverdue)
        assertTrue(statuses.getValue("OPV0").isOverdue)

        assertTrue(statuses.getValue("PENTA1").isDueOrOverdue)
        assertFalse(statuses.getValue("PENTA1").isOverdue)

        assertFalse(statuses.getValue("PENTA2").isDueOrOverdue)
        assertFalse(statuses.getValue("MR1").isDueOrOverdue)
    }

    @Test
    fun hasPendingChildVaccineDueReturnsFalseForStillbirthAndUndelivered() {
        val today = calOf(2026, 10, 20)
        val undelivered = baseRecord()
        assertFalse(PncDeliveryManager.hasPendingChildVaccineDue(undelivered, today))

        val stillbirth = PncDeliveryManager.applyDeliveryDetails(
            baseRecord(),
            DeliveryDetails(isDelivered = true, deliveryDate = "10/10/2026", outcome = "Stillbirth")
        )
        assertFalse(PncDeliveryManager.hasPendingChildVaccineDue(stillbirth, today))

        val liveBirth = PncDeliveryManager.applyDeliveryDetails(
            baseRecord(),
            DeliveryDetails(isDelivered = true, deliveryDate = "10/10/2026", outcome = "Live Birth")
        )
        assertTrue(PncDeliveryManager.hasPendingChildVaccineDue(liveBirth, today))
    }

    @Test
    fun formatPncChildWhatsAppMessageIncludesLbwAndPendingDetails() {
        val details = DeliveryDetails(
            isDelivered = true,
            deliveryDate = "01/10/2026",
            outcome = "Live Birth",
            babyWeightKg = "2.1",
            completedVisitDays = setOf(1),
            childVaccinesDone = setOf("BCG")
        )
        val rec = PncDeliveryManager.applyDeliveryDetails(baseRecord(), details)
        val woman = TechoFormulas.calculateRecordDetails(rec)
        val today = calOf(2026, 10, 10)
        val checkpoints = PncDeliveryManager.calculatePncCheckpoints(details, today)
        val vaccines = PncDeliveryManager.calculateChildVaccines(details, today)

        val message = PncDeliveryManager.formatPncChildWhatsAppMessage(woman, details, checkpoints, vaccines)

        assertTrue(message.contains("Kavita Patel"))
        assertTrue(message.contains("A2001"))
        assertTrue(message.contains("2.1 kg"))
        assertTrue(message.contains("LBW"))
        assertTrue(message.contains("D3"))
        assertTrue(message.contains("OPV-0"))
    }
}
