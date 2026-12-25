package com.gp.ancshield

import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.domain.TechoFormulas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleRobolectricTest {

  @Test
  fun `verify initial Morjadi dataset and MH metrics calculation`() {
    val records = InitialRecordsData.getInitialMorjadiRecords()
    assertEquals(55, records.size)
    val calculated = records.map { TechoFormulas.calculateRecordDetails(it) }
    val metrics = TechoFormulas.calculateMHMetrics(calculated)
    assertEquals(55, metrics.totalRegistered)
    assertTrue(metrics.highRiskCount > 0)
  }
}
