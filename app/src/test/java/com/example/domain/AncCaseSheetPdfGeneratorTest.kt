package com.gp.ancshield.domain

import com.gp.ancshield.data.PregnantWomanRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AncCaseSheetPdfGeneratorTest {

    @Test
    fun buildIndividualFileNameSanitizesSpecialCharactersAndPreservesId() {
        val name = AncCaseSheetPdfGenerator.buildIndividualFileName("Hansaben: Nitesh/Vasava*", "A144085013N")
        assertEquals("ANC_Hansaben_NiteshVasava_A144085013N.pdf", name)

        val unicodeName = AncCaseSheetPdfGenerator.buildIndividualFileName("હંસાબેન નિતેશ વસાવા", "A144085013N")
        assertTrue(unicodeName.startsWith("ANC_"))
        assertTrue(unicodeName.endsWith("_A144085013N.pdf"))
        assertFalse(unicodeName.contains(" "))
    }

    @Test
    fun computeContainRectPreservesAspectRatioWithoutStretchingOrOverflow() {
        val bounds = FloatRect(left = 10f, top = 20f, right = 210f, bottom = 170f) // 200 x 150

        // Wide landscape photo (1000 x 500 -> 2:1) should fit width=200, height=100, centered vertically
        val wide = AncCaseSheetPdfGenerator.computeContainRect(1000, 500, bounds)
        assertEquals(200f, wide.width, 0.01f)
        assertEquals(100f, wide.height, 0.01f)
        assertEquals(10f, wide.left, 0.01f)
        assertEquals(45f, wide.top, 0.01f)

        // Tall portrait photo (600 x 1200 -> 1:2) should fit height=150, width=75, centered horizontally
        val tall = AncCaseSheetPdfGenerator.computeContainRect(600, 1200, bounds)
        assertEquals(75f, tall.width, 0.01f)
        assertEquals(150f, tall.height, 0.01f)
        assertEquals(72.5f, tall.left, 0.01f)
        assertEquals(20f, tall.top, 0.01f)

        // Zero-dimension safety guard returns bounds unchanged
        val safe = AncCaseSheetPdfGenerator.computeContainRect(0, 0, bounds)
        assertEquals(bounds, safe)
    }

    @Test
    fun deterministicPageCountMathMatchesPhotoGridCapacity() {
        assertEquals(1, AncCaseSheetPdfGenerator.calculateMotherPageCount(0))
        assertEquals(2, AncCaseSheetPdfGenerator.calculateMotherPageCount(1))
        assertEquals(2, AncCaseSheetPdfGenerator.calculateMotherPageCount(6))
        assertEquals(3, AncCaseSheetPdfGenerator.calculateMotherPageCount(7))
        assertEquals(3, AncCaseSheetPdfGenerator.calculateMotherPageCount(12))
        assertEquals(4, AncCaseSheetPdfGenerator.calculateMotherPageCount(13))

        // Combined total across 3 mothers with 0, 2, and 8 photos = 1 + 2 + 3 = 6 pages
        assertEquals(6, AncCaseSheetPdfGenerator.calculateTotalPages(listOf(0, 2, 8)))
    }

    @Test
    fun anemiaClassificationCoversAllClinicalThresholds() {
        fun calcWithHb(hb: Double?, severe: String = "", moderate: String = "") =
            TechoFormulas.calculateRecordDetails(
                PregnantWomanRecord(
                    id = "T1",
                    name = "Test",
                    lmp = "01-Jun-2026",
                    edd = "08-Mar-2027",
                    mobile = "9999999999",
                    hbLevel = hb,
                    severeHb = severe,
                    moderateHb = moderate
                )
            )

        assertTrue(AncCaseSheetPdfGenerator.classifyAnemia(calcWithHb(6.4)).contains("Severe"))
        assertTrue(AncCaseSheetPdfGenerator.classifyAnemia(calcWithHb(8.5)).contains("Moderate"))
        assertTrue(AncCaseSheetPdfGenerator.classifyAnemia(calcWithHb(10.5)).contains("Mild"))
        assertTrue(AncCaseSheetPdfGenerator.classifyAnemia(calcWithHb(11.8)).contains("Normal"))
        assertEquals("Not Recorded", AncCaseSheetPdfGenerator.classifyAnemia(calcWithHb(null)))
    }

    @Test
    fun extractsExtraClinicalFieldsAndPreservesCleanNotes() {
        var rec = PregnantWomanRecord(
            id = "A999",
            name = "Meena Ramesh Vasava",
            lmp = "01-Jun-2026",
            edd = "08-Mar-2027",
            mobile = "9876543210",
            notes = "ASHA: Savitaben\nUrine Albumin: Negative\nUrine Sugar: Nil\nVDRL: Non-Reactive\nGDM: Negative\nTd-Booster: 12-Aug-2026\nPatient counseled for IFA"
        )
        rec = SubVillageAndPmmvyManager.applySubVillage(rec, "Shishkhuta")
        rec = SubVillageAndPmmvyManager.applyPmmvyStatus(rec, true)

        val extra = AncCaseSheetPdfGenerator.extractExtraClinicalFields(TechoFormulas.calculateRecordDetails(rec))
        assertEquals("Ramesh", extra.husbandName)
        assertEquals("Shishkhuta", extra.village)
        assertEquals("Savitaben", extra.ashaWorker)
        assertTrue(extra.pmmvyStatus.contains("Done"))
        assertEquals("Negative", extra.urineAlbumin)
        assertEquals("Nil", extra.urineSugar)
        assertEquals("Non-Reactive", extra.vdrlStatus)
        assertEquals("Negative", extra.gdmOgttStatus)
        assertEquals("12-Aug-2026", extra.tdBooster)
        assertTrue(extra.cleanNotes.contains("Patient counseled for IFA"))
        assertFalse(extra.cleanNotes.contains("[PMMVY|"))
        assertFalse(extra.cleanNotes.contains("Village:"))
    }
}
