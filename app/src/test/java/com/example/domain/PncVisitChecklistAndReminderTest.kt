package com.gp.ancshield.domain

import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.PregnantWomanRecord
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class PncVisitChecklistAndReminderTest {

    @After
    fun tearDown() {
        AamProfileContext.clear()
    }

    private fun baseDeliveredRecord(): PregnantWomanRecord {
        val base = PregnantWomanRecord(
            id = "ANC-PNC-101",
            name = "Meera Ben Patel",
            mobile = "9876543210",
            lmp = "15/03/2026",
            edd = "20/12/2026",
            notes = "Sub-Village: Kanda\n[PMMVY|status=done]\nRoutine follow-up note"
        )
        return PncDeliveryManager.applyDeliveryDetails(
            base,
            DeliveryDetails(
                isDelivered = true,
                deliveryDate = "20/12/2026",
                deliveryPlace = "PHC",
                deliveryType = "Normal",
                outcome = "Live Birth",
                babyWeightKg = "2.9",
                babySex = "Girl"
            )
        )
    }

    @Test
    fun checklistRoundTripPreservesDeliveryPmmvyAndOtherNotes() {
        var rec = baseDeliveredRecord()
        val d1 = PncVisitChecklistRecord(
            visitKey = PncVisitChecklistManager.visitTagForPncDay(1),
            completedAt = "20/12/2026",
            completedBy = "ANM Priya",
            checkedItems = setOf("m_bp_pulse", "m_bleeding", "n_warmth", "n_bf_latch", "n_cord_dry"),
            motherBp = "118/76",
            motherTempF = "98.4",
            babyWeightKg = "2.95",
            babyTempF = "98.6",
            dangerSignFlag = false,
            notes = "Mother stable | latch good"
        )
        rec = PncVisitChecklistManager.upsertChecklistRecord(rec, d1, pncDayNumber = 1)

        val d3 = PncVisitChecklistRecord(
            visitKey = PncVisitChecklistManager.visitTagForPncDay(3),
            completedAt = "22/12/2026",
            completedBy = "CHO",
            checkedItems = setOf("m_bp_pulse", "m_counsel", "n_danger"),
            motherBp = "146/94",
            dangerSignFlag = true,
            notes = "BP elevated referred to PHC"
        )
        rec = PncVisitChecklistManager.upsertChecklistRecord(rec, d3, pncDayNumber = 3)

        val parsed = PncVisitChecklistManager.parseAllChecklists(rec.notes)
        assertEquals(2, parsed.size)
        val parsedD1 = parsed["PNC-D1"]
        val parsedD3 = parsed["PNC-D3"]
        assertNotNull(parsedD1)
        assertNotNull(parsedD3)
        assertEquals("118/76", parsedD1!!.motherBp)
        assertEquals("ANM Priya", parsedD1.completedBy)
        assertTrue(parsedD1.checkedItems.contains("n_bf_latch"))
        assertFalse(parsedD1.notes.contains("|"))
        assertTrue(parsedD3!!.dangerSignFlag)
        assertEquals("146/94", parsedD3.motherBp)

        // Delivery details auto-updated from checklists
        val del = PncDeliveryManager.extractDeliveryDetails(rec)
        assertTrue(del.isDelivered)
        assertTrue(1 in del.completedVisitDays)
        assertTrue(3 in del.completedVisitDays)
        assertEquals("2.95", del.babyWeightKg)
        assertTrue(del.breastfeedingInitiated)
        assertTrue(del.dangerSignsChecked)

        // Original free text & PMMVY preserved
        assertTrue(rec.notes.contains("Sub-Village: Kanda"))
        assertTrue(rec.notes.contains("PMMVY"))
        assertTrue(rec.notes.contains("Routine follow-up note"))

        // Removing D3 clears checklist AND removes day 3 from completedVisitDays while keeping D1
        rec = PncVisitChecklistManager.removeChecklistRecord(rec, "PNC-D3", pncDayNumber = 3)
        assertNull(PncVisitChecklistManager.getChecklistForVisit(rec, "PNC-D3"))
        assertNotNull(PncVisitChecklistManager.getChecklistForVisit(rec, "PNC-D1"))
        val delAfter = PncDeliveryManager.extractDeliveryDetails(rec)
        assertTrue(1 in delAfter.completedVisitDays)
        assertFalse(3 in delAfter.completedVisitDays)
    }

    @Test
    fun proofMatchingAndMissingPhotoCountTracksPncAndInfantVisits() {
        var rec = baseDeliveredRecord()
        rec = PncVisitChecklistManager.upsertChecklistRecord(
            rec,
            PncVisitChecklistRecord(visitKey = "PNC-D1", completedAt = "20/12/2026"),
            pncDayNumber = 1
        )
        rec = PncVisitChecklistManager.upsertChecklistRecord(
            rec,
            PncVisitChecklistRecord(visitKey = "PNC-D3", completedAt = "22/12/2026"),
            pncDayNumber = 3
        )
        rec = PncVisitChecklistManager.upsertChecklistRecord(
            rec,
            PncVisitChecklistRecord(visitKey = "INFANT-6W", completedAt = "31/01/2027"),
            pncDayNumber = null
        )

        val proofs = listOf(
            AncProofEntity("p1", "ANC-PNC-101", "PNC-D1", "/tmp/d1.jpg", "D1 proof", 1000L),
            AncProofEntity("p2", "ANC-PNC-101", "pnc-d1", "/tmp/d1b.jpg", "D1 extra", 2000L),
            AncProofEntity("p3", "ANC-PNC-999", "PNC-D3", "/tmp/other.jpg", "Other mother", 3000L)
        )

        assertEquals(2, PncVisitChecklistManager.proofsForVisit(proofs, "ANC-PNC-101", "PNC-D1").size)
        assertEquals(0, PncVisitChecklistManager.proofsForVisit(proofs, "ANC-PNC-101", "PNC-D3").size)
        assertEquals(0, PncVisitChecklistManager.proofsForVisit(proofs, "ANC-PNC-101", "INFANT-6W").size)

        // Missing photo proof for PNC-D3 and INFANT-6W = 2
        assertEquals(2, PncVisitChecklistManager.countVisitsMissingPhotoProof(rec, proofs))

        // Add proof for D3 and INFANT-6W -> 0 missing
        val fullProofs = proofs + listOf(
            AncProofEntity("p4", "ANC-PNC-101", "PNC-D3", "/tmp/d3.jpg", "D3 proof", 4000L),
            AncProofEntity("p5", "ANC-PNC-101", "INFANT-6W", "/tmp/6w.jpg", "6w proof", 5000L)
        )
        assertEquals(0, PncVisitChecklistManager.countVisitsMissingPhotoProof(rec, fullProofs))
    }

    @Test
    fun defaultReminderScheduleGenerates9AmTo5PmHourlySlots() {
        val defaultCfg = ReminderScheduleConfig()
        assertTrue(defaultCfg.enabled)
        assertEquals(9, defaultCfg.startHour)
        assertEquals(17, defaultCfg.endHour)
        assertEquals(60, defaultCfg.intervalMinutes)

        val slots = PendingEntriesReminderScheduler.generateDailyTriggerTimes(defaultCfg)
        assertEquals(9, slots.size)
        assertEquals(9 to 0, slots.first())
        assertEquals(17 to 0, slots.last())
        assertTrue((12 to 0) in slots)
        assertEquals("9:00 AM–5:00 PM • 1h", PendingEntriesReminderScheduler.formatScheduleBadge(defaultCfg))
    }

    @Test
    fun nextTriggerMathHandlesBeforeInsideAndAfterWindowCorrectly() {
        val cfg = ReminderScheduleConfig(startHour = 9, startMinute = 0, endHour = 17, endMinute = 0, intervalMinutes = 60)

        // 1. Before 9:00 AM (07:30) -> 09:00 AM same day
        val calBefore = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 7, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextBefore = Calendar.getInstance().apply {
            timeInMillis = PendingEntriesReminderScheduler.calculateNextTriggerTimeMillis(cfg, calBefore.timeInMillis)
        }
        assertEquals(25, nextBefore.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, nextBefore.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, nextBefore.get(Calendar.MINUTE))

        // 2. Inside window (09:15) -> 10:00 AM same day
        val calInside = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 9, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextInside = Calendar.getInstance().apply {
            timeInMillis = PendingEntriesReminderScheduler.calculateNextTriggerTimeMillis(cfg, calInside.timeInMillis)
        }
        assertEquals(25, nextInside.get(Calendar.DAY_OF_MONTH))
        assertEquals(10, nextInside.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, nextInside.get(Calendar.MINUTE))
        assertTrue(PendingEntriesReminderScheduler.isWithinActiveWindow(cfg, calInside.timeInMillis))

        // 3. Past 5:00 PM (17:05) -> 9:00 AM next day
        val calAfter = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 17, 5, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextAfter = Calendar.getInstance().apply {
            timeInMillis = PendingEntriesReminderScheduler.calculateNextTriggerTimeMillis(cfg, calAfter.timeInMillis)
        }
        assertEquals(26, nextAfter.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, nextAfter.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, nextAfter.get(Calendar.MINUTE))

        // 4. Custom modified window (10:00 AM to 4:00 PM, every 2 hr) -> 10, 12, 14, 16 (4 alerts/day)
        val customCfg = ReminderScheduleConfig(startHour = 10, startMinute = 0, endHour = 16, endMinute = 0, intervalMinutes = 120)
        val customSlots = PendingEntriesReminderScheduler.generateDailyTriggerTimes(customCfg)
        assertEquals(listOf(10 to 0, 12 to 0, 14 to 0, 16 to 0), customSlots)
    }

    @Test
    fun pendingSummaryIncludesAllCategoriesAndUsesAamProfileContext() {
        AamProfileContext.update(centreName = "AAM Navagam", phcName = "PHC Bharuch", choName = "CHO Ravi")

        var pncRec = baseDeliveredRecord()
        pncRec = PncVisitChecklistManager.upsertChecklistRecord(
            pncRec,
            PncVisitChecklistRecord(visitKey = "PNC-D1", completedAt = "20/12/2026"),
            pncDayNumber = 1
        )
        val pncCalc = TechoFormulas.calculateRecordDetails(pncRec)

        val today = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 25, 11, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val summary = PendingEntriesReminderScheduler.computePendingEntriesSummary(
            activeAncRecords = emptyList(),
            pncRecords = listOf(pncCalc),
            vaccineProfiles = emptyList(),
            allProofs = emptyList(),
            config = ReminderScheduleConfig(),
            today = today
        )

        assertTrue(summary.titleGu.contains("AAM Navagam"))
        assertFalse(summary.titleGu.contains("Morjadi"))
        assertEquals(1, summary.pncMissingPhotoCount)
        assertTrue(summary.pncPendingVisitCount >= 1)
        assertEquals("PNC", summary.recommendedOpenTab)
        assertTrue(summary.totalPendingItems >= 2)
    }
}
