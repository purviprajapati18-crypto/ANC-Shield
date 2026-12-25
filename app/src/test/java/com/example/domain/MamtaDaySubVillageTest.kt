package com.gp.ancshield.domain

import com.gp.ancshield.data.PregnantWomanRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MamtaDaySubVillageTest {

    private fun makeItem(id: String, name: String, subVillage: String, sc: String = "Morjadi"): VhndCampBeneficiaryItem {
        var rec = PregnantWomanRecord(
            id = id,
            name = name,
            lmp = "01-Jun-2026",
            edd = "08-Mar-2027",
            mobile = "9876543210",
            sc = sc,
            hivDone = "No"
        )
        if (subVillage.isNotBlank()) {
            rec = SubVillageAndPmmvyManager.applySubVillage(rec, subVillage)
        }
        val calc = TechoFormulas.calculateRecordDetails(rec)
        return VhndCampBeneficiaryItem(
            woman = calc,
            needsAncCheckup = true,
            ancDueLabel = "ANC-2 તપાસ",
            needsTdVaccine = true,
            tdDueLabel = "Td-1 રસી",
            needsLabTests = true,
            labDueLabel = "HIV લેબ ટેસ્ટ",
            isSevereHrpFollowUp = false,
            severeHrpLabel = null,
            requiredServicesListGu = listOf("ANC-2 તપાસ", "Td-1 રસી", "HIV લેબ ટેસ્ટ")
        )
    }

    @Test
    fun filtersSingleAndMultipleSubVillagesWithoutConfusingMorjadi2() {
        val items = listOf(
            makeItem("A1", "Hansaben Nitesh Vasava", "Morjadi 2"),
            makeItem("A2", "Rekhaben Ramesh Vasava", "Kanda"),
            makeItem("A3", "Meenaben Suresh Vasava", "Khaman"),
            makeItem("A4", "Geetaben Mahesh Vasava", "") // falls back to sc = Morjadi
        )

        // Empty selection returns all
        assertEquals(4, MamtaDiwasCampPlanner.filterBySubVillages(items, emptySet()).size)

        // Single select Morjadi 2 returns ONLY A1
        val onlyMorjadi2 = MamtaDiwasCampPlanner.filterBySubVillages(items, setOf("Morjadi 2"))
        assertEquals(listOf("A1"), onlyMorjadi2.map { it.woman.id })

        // Single select Morjadi returns ONLY A4 (does NOT include Morjadi 2)
        val onlyMorjadi = MamtaDiwasCampPlanner.filterBySubVillages(items, setOf("Morjadi"))
        assertEquals(listOf("A4"), onlyMorjadi.map { it.woman.id })

        // Multi-select Kanda + Khaman
        val kandaKhaman = MamtaDiwasCampPlanner.filterBySubVillages(items, setOf("Kanda", "Khaman"))
        assertEquals(listOf("A2", "A3"), kandaKhaman.map { it.woman.id })

        // Counts map
        val counts = MamtaDiwasCampPlanner.countBySubVillage(items)
        assertEquals(1, counts["morjadi 2"])
        assertEquals(1, counts["kanda"])
        assertEquals(1, counts["khaman"])
        assertEquals(1, counts["morjadi"])
    }

    @Test
    fun formatsGujaratiAshaCallingListWithSelectedSubVillages() {
        val selected = listOf(
            makeItem("A2", "Rekhaben Ramesh Vasava", "Kanda"),
            makeItem("A3", "Meenaben Suresh Vasava", "Khaman")
        )
        val msg = MamtaDiwasCampPlanner.formatAshaCallingListWhatsAppMessage(
            items = selected,
            selectedSubVillages = listOf("Kanda", "Khaman")
        )
        assertTrue(msg.contains("મમતા દિવસ"))
        assertTrue(msg.contains("Kanda, Khaman"))
        assertTrue(msg.contains("Rekhaben Ramesh Vasava"))
        assertTrue(msg.contains("Meenaben Suresh Vasava"))
        assertTrue(msg.contains("ગામ: Kanda"))
        assertTrue(msg.contains("ગામ: Khaman"))
        assertTrue(msg.contains("ANC-2 તપાસ"))
        assertTrue(msg.contains("Td-1 રસી"))
    }

    @Test
    fun pdfFileNameAndPaginationMathAreDeterministic() {
        val singleName = MamtaDayGujaratiPdfGenerator.buildFileName(listOf("Morjadi 2"), "22Dec2026")
        assertEquals("Mamta_Day_Due_Morjadi_2_22Dec2026.pdf", singleName)

        val multiName = MamtaDayGujaratiPdfGenerator.buildFileName(listOf("Kanda", "Khaman"), "22Dec2026")
        assertEquals("Mamta_Day_Due_2_SubVillages_22Dec2026.pdf", multiName)

        assertEquals(1, MamtaDayGujaratiPdfGenerator.calculateTotalPages(0))
        assertEquals(1, MamtaDayGujaratiPdfGenerator.calculateTotalPages(10))
        assertTrue(MamtaDayGujaratiPdfGenerator.calculateTotalPages(30) >= 2)
    }
}
