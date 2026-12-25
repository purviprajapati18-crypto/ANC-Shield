package com.gp.ancshield.domain

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AamProfileContextTest {

    @After
    fun tearDown() {
        AamProfileContext.clear()
    }

    @Test
    fun defaultsHaveNoInbuiltMorjadiOrSagaiBranding() {
        assertEquals("", DEFAULT_CENTRE_NAME)
        assertEquals("aam_centre", DEFAULT_CENTRE_ID)
        assertFalse(AamProfileContext.displayLocationLine().contains("Morjadi", ignoreCase = true))
        assertFalse(AamProfileContext.displayLocationLine().contains("Sagai", ignoreCase = true))
        assertEquals("AAM", AamProfileContext.fileSlug())
    }

    @Test
    fun updatesReflectUserEnteredAamCentreAndPhc() {
        AamProfileContext.update(
            centreName = "AAM Rampur",
            phcName = "PHC Netrang",
            choName = "Priya Patel"
        )
        assertEquals("AAM Rampur", AamProfileContext.displayShortCentreName())
        assertEquals("PHC Netrang", AamProfileContext.displayPhcName())
        assertEquals("AAM Rampur • PHC Netrang", AamProfileContext.displayLocationLine())
        assertEquals("Priya Patel (CHO, AAM Rampur)", AamProfileContext.displaySignature())
        assertEquals("AAM_Rampur", AamProfileContext.fileSlug())
    }

    @Test
    fun joinCodeAndCentreIdDeriveDynamicallyFromUserCentreName() {
        assertEquals("aam_rampur", JoinCodeUtils.sanitizeCentreId("AAM Rampur"))
        assertEquals("aam_sub_centre_xyz", JoinCodeUtils.sanitizeCentreId("Sub Centre XYZ"))
        assertEquals("aam_morjadi", JoinCodeUtils.sanitizeCentreId("AAM Morjadi"))
        assertTrue(JoinCodeUtils.generateJoinCode().startsWith("AAM-"))
        assertEquals("AAM-482", JoinCodeUtils.formatForDisplay("aam482"))
    }
}
