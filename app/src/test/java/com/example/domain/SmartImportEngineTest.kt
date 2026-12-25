package com.gp.ancshield.domain

import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.PregnantWomanRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartImportEngineTest {

    @Test
    fun `parses official Morjadi CSV cleanly without skipping valid rows`() {
        val candidates = SmartImportEngine.parseRawTextToCandidates(InitialRecordsData.RAW_ANC_SHIELD_MORJADI_CSV)
        val invalid = candidates.filter { it.invalidReason != null }
        assertTrue("Expected at least 50 mothers, got ${candidates.size}", candidates.size >= 50)
        assertEquals("Expected zero invalid rows in official Morjadi CSV, got $invalid", 0, invalid.size)
    }

    @Test
    fun `flags missing name missing id and duplicate anc id rows as skipped`() {
        val csv = """
            ANC ID,Name,Village,LMP,EDD,Mobile,Hb,TD1,TD2
            A101,Meena Ramesh Vasava,Morjadi,01-Jun-2026,08-Mar-2027,9876543210,10.5,12-Aug-2026,Not Given
            A102,,Morjadi,02-Jun-2026,09-Mar-2027,9876543211,9.8,Not Given,Not Given
            ,Rekha Mahesh Vasava,Morjadi,03-Jun-2026,10-Mar-2027,123,11.0,Not Given,Not Given
            A101,Duplicate Row,Morjadi,01-Jun-2026,08-Mar-2027,9876543210,10.5,Not Given,Not Given
        """.trimIndent()

        val candidates = SmartImportEngine.parseRawTextToCandidates(csv)
        val plan = SmartImportEngine.buildPreviewPlan(
            candidates = candidates,
            existingRecords = emptyList(),
            mode = ImportMode.MERGE,
            sourceLabel = "test.csv",
            sourceType = ImportSourceType.CSV_FILE
        )

        assertEquals(4, plan.totalRowsDetected)
        assertEquals(1, plan.newCount)
        assertEquals(0, plan.updateCount)
        assertEquals(3, plan.skippedCount)
    }

    @Test
    fun `merge mode matches by ANC ID and Name+Phone fallback and preserves local clinical data`() {
        val existing = listOf(
            PregnantWomanRecord(
                id = "A144085013N",
                name = "હંસાબેન નિતેશ વસાવા",
                sc = "Morjadi",
                lmp = "21-Oct-2026",
                edd = "29-Jul-2027",
                mobile = "9000011111",
                hivDone = "Yes",
                hbsAgDone = "Yes",
                sickleDone = "Yes",
                td1 = "15-Nov-2026",
                anc1Status = "Done",
                techoDate1 = "15-Nov-2026",
                hbLevel = 11.4,
                systolicBp = 118,
                diastolicBp = 76,
                notes = "PNC|2027-07-25|Normal|Live|Boy|3.1|PHC Sagai"
            ),
            PregnantWomanRecord(
                id = "A200",
                name = "Kiran Suresh Vasava",
                sc = "Ghanpipar",
                lmp = "10-May-2026",
                edd = "14-Feb-2027",
                mobile = "9876501234",
                notes = "Follow up home visit done"
            )
        )

        val csv = """
            ID,Name,SC,LMP,EDD,Mobile,Hb,TD1,TD2,HIV Test Done,HbsAg Test Done,Sickle Test Done,ANC 1,Notes
            a144085013n,હંસાબેન નિતેશ વસાવા,Morjadi,21-Oct-2026,29-Jul-2027,9000011111,9.5,Not Given,15-Dec-2026,No,No,No,,Sheet reminder
            ,Kiran Suresh Vasava,Ghanpipar,10-May-2026,14-Feb-2027,9876501234,10.2,10-Jul-2026,Not Given,Yes,No,No,Done,
            A999,New Mother Test,Morjadi,01-Nov-2026,08-Aug-2027,9998887776,12.0,Not Given,Not Given,No,No,No,,
        """.trimIndent()

        val candidates = SmartImportEngine.parseRawTextToCandidates(csv)
        val plan = SmartImportEngine.buildPreviewPlan(
            candidates = candidates,
            existingRecords = existing,
            mode = ImportMode.MERGE,
            sourceLabel = "update.csv",
            sourceType = ImportSourceType.CSV_FILE
        )

        assertEquals(3, plan.totalRowsDetected)
        assertEquals(1, plan.newCount)
        assertEquals(2, plan.updateCount)
        assertEquals(0, plan.skippedCount)

        val mergedHansa = plan.actionableRows.first { it.matchedExistingId == "A144085013N" }.finalRecord!!
        assertEquals("Yes", mergedHansa.hivDone)
        assertEquals("Yes", mergedHansa.hbsAgDone)
        assertEquals("Yes", mergedHansa.sickleDone)
        assertEquals("15-Nov-2026", mergedHansa.td1)
        assertEquals("15-Dec-2026", mergedHansa.td2) // filled new blank Td2!
        assertEquals("Done", mergedHansa.anc1Status)
        assertEquals(11.4, mergedHansa.hbLevel!!, 0.01) // preserved existing Hb
        assertEquals(118, mergedHansa.systolicBp)
        assertTrue(mergedHansa.notes.contains("PNC|2027-07-25"))
        assertTrue(mergedHansa.notes.contains("Sheet reminder"))

        val mergedKiran = plan.actionableRows.first { it.matchedExistingId == "A200" }.finalRecord!!
        assertEquals("A200", mergedKiran.id) // kept original ID even when incoming had blank ID
        assertEquals("10-Jul-2026", mergedKiran.td1)
        assertEquals("Done", mergedKiran.anc1Status)
        assertTrue(mergedKiran.notes.contains("Follow up home visit done"))
    }
}
