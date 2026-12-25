package com.gp.ancshield.domain

import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.ui.components.VillageAshaFilterHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubVillageAndPmmvyManagerTest {

    private fun baseRecord(notes: String = "", sc: String = "Morjadi"): PregnantWomanRecord {
        return PregnantWomanRecord(
            id = "A1001",
            name = "Test Mother",
            mobile = "9876543210",
            age = 24,
            lmp = "01-Jan-2026",
            edd = "08-Oct-2026",
            sc = sc,
            phc = "Sagai",
            notes = notes
        )
    }

    @Test
    fun allNineSubVillagesArePresentInExactOrder() {
        val expected = listOf(
            "Morjadi 2",
            "Mathamogar",
            "Kanda",
            "Khaman",
            "Dandavadi",
            "Shishkhuta",
            "Ghanpipar",
            "Samarghat",
            "Sukval"
        )
        assertEquals(expected, SubVillageAndPmmvyManager.AAM_MORJADI_SUB_VILLAGES)
        expected.forEach { village ->
            assertTrue(
                "VillageAshaFilterHelper.BUILT_IN_FALIYAS must include $village",
                VillageAshaFilterHelper.BUILT_IN_FALIYAS.contains(village)
            )
        }
    }

    @Test
    fun applyAndReplaceSubVillagePreservesOtherNotesAndTags() {
        val delivery = DeliveryDetails(
            isDelivered = true,
            deliveryDate = "10/10/2026",
            deliveryPlace = "PHC",
            deliveryType = "Normal"
        )
        var rec = baseRecord(notes = "High priority follow-up\nASHA: Meenaben")
        rec = PncDeliveryManager.applyDeliveryDetails(rec, delivery)
        rec = SubVillageAndPmmvyManager.applyPmmvyStatus(rec, true)
        rec = SubVillageAndPmmvyManager.applySubVillage(rec, "Shishkhuta")

        assertEquals("Shishkhuta", SubVillageAndPmmvyManager.extractSubVillage(rec))
        assertTrue(SubVillageAndPmmvyManager.isPmmvyDone(rec))
        assertTrue(PncDeliveryManager.isDelivered(rec))
        assertTrue(rec.notes.contains("High priority follow-up"))
        assertTrue(rec.notes.contains("ASHA: Meenaben"))

        // Replace sub-village cleanly without duplicating Village tag
        val replaced = SubVillageAndPmmvyManager.applySubVillage(rec, "Khaman")
        assertEquals("Khaman", SubVillageAndPmmvyManager.extractSubVillage(replaced))
        assertFalse(replaced.notes.contains("Shishkhuta"))
        assertTrue(SubVillageAndPmmvyManager.isPmmvyDone(replaced))
        assertTrue(PncDeliveryManager.isDelivered(replaced))
    }

    @Test
    fun distinguishesMorjadi2FromMorjadiInFilterAndExtractor() {
        val recMorjadi2 = SubVillageAndPmmvyManager.applySubVillage(baseRecord(sc = "Morjadi"), "Morjadi 2")
        val recMorjadi = SubVillageAndPmmvyManager.applySubVillage(baseRecord(sc = "Morjadi"), "Morjadi")

        val calcMorjadi2 = TechoFormulas.calculateRecordDetails(recMorjadi2)
        val calcMorjadi = TechoFormulas.calculateRecordDetails(recMorjadi)

        assertEquals("Morjadi 2", VillageAshaFilterHelper.extractVillage(calcMorjadi2))
        assertEquals("Morjadi", VillageAshaFilterHelper.extractVillage(calcMorjadi))

        // Filter for "Morjadi 2" matches only Morjadi 2
        assertTrue(VillageAshaFilterHelper.matchesFilters(calcMorjadi2, "morjadi 2", VillageAshaFilterHelper.ALL_ASHA))
        assertFalse(VillageAshaFilterHelper.matchesFilters(calcMorjadi, "morjadi 2", VillageAshaFilterHelper.ALL_ASHA))

        // Substring fallback check when no "Village:" prefix is present
        val rawMorjadi2Note = baseRecord(notes = "Lives in Morjadi 2 area", sc = "Morjadi")
        assertEquals("Morjadi 2", SubVillageAndPmmvyManager.extractSubVillage(rawMorjadi2Note))
    }

    @Test
    fun pmmvyDoneAndNotDoneRoundTripPreservesSubVillageAndDelivery() {
        var rec = baseRecord(notes = "Regular ANC checkup")
        assertFalse(SubVillageAndPmmvyManager.isPmmvyStatusRecorded(rec))
        assertFalse(SubVillageAndPmmvyManager.isPmmvyDone(rec))

        rec = SubVillageAndPmmvyManager.applySubVillage(rec, "Dandavadi")
        rec = SubVillageAndPmmvyManager.applyPmmvyStatus(rec, true)
        assertTrue(SubVillageAndPmmvyManager.isPmmvyStatusRecorded(rec))
        assertTrue(SubVillageAndPmmvyManager.isPmmvyDone(rec))
        assertEquals("Dandavadi", SubVillageAndPmmvyManager.extractSubVillage(rec))

        // Toggle to Not Done
        val notDone = SubVillageAndPmmvyManager.applyPmmvyStatus(rec, false)
        assertTrue(SubVillageAndPmmvyManager.isPmmvyStatusRecorded(notDone))
        assertFalse(SubVillageAndPmmvyManager.isPmmvyDone(notDone))
        assertEquals("Dandavadi", SubVillageAndPmmvyManager.extractSubVillage(notDone))
        assertTrue(notDone.notes.contains("Regular ANC checkup"))

        // Notes editor strip & merge preserves all structured metadata
        val cleanEditorText = SubVillageAndPmmvyManager.stripStructuredTagsForEditor(notDone.notes)
        assertEquals("Regular ANC checkup", cleanEditorText)
        val merged = SubVillageAndPmmvyManager.mergeEditorNotesPreservingMetadata(notDone, "Updated clinical note")
        assertEquals("Dandavadi", SubVillageAndPmmvyManager.extractSubVillage(merged))
        assertTrue(SubVillageAndPmmvyManager.isPmmvyStatusRecorded(merged))
        assertFalse(SubVillageAndPmmvyManager.isPmmvyDone(merged))
        assertTrue(merged.notes.contains("Updated clinical note"))
    }
}
