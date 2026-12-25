package com.gp.ancshield.domain

import com.gp.ancshield.config.AppConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateHelperTest {

    @Test
    fun `app config defines expected current version`() {
        assertEquals("2.0.0", AppConfig.CURRENT_VERSION_NAME)
        assertEquals(200, AppConfig.CURRENT_VERSION_CODE)
        assertEquals("v2.0.0", AppConfig.DISPLAY_VERSION)
    }

    @Test
    fun `isNewerVersionAvailable enforces version code and https url`() {
        val validUrl = "https://github.com/example/anc-shield/releases/download/v2.1.0/app.apk"
        assertFalse(AppUpdateHelper.isNewerVersionAvailable(null))
        assertFalse(
            AppUpdateHelper.isNewerVersionAvailable(
                AppUpdateConfig(versionName = "2.0.0", versionCode = 200, apkUrl = validUrl)
            )
        )
        assertFalse(
            AppUpdateHelper.isNewerVersionAvailable(
                AppUpdateConfig(versionName = "1.9.0", versionCode = 190, apkUrl = validUrl)
            )
        )
        assertFalse(
            AppUpdateHelper.isNewerVersionAvailable(
                AppUpdateConfig(versionName = "2.1.0", versionCode = 210, apkUrl = "http://insecure.example.com/app.apk")
            )
        )
        assertFalse(
            AppUpdateHelper.isNewerVersionAvailable(
                AppUpdateConfig(versionName = "2.1.0", versionCode = 210, apkUrl = "javascript:alert(1)")
            )
        )
        assertTrue(
            AppUpdateHelper.isNewerVersionAvailable(
                AppUpdateConfig(versionName = "2.1.0", versionCode = 210, apkUrl = validUrl)
            )
        )
    }

    @Test
    fun `validateBroadcastDraft catches invalid inputs`() {
        val validUrl = "https://firebasestorage.googleapis.com/v0/b/demo/o/anc.apk?alt=media"
        assertNull(
            AppUpdateHelper.validateBroadcastDraft(
                versionName = "2.1.0",
                versionCodeInput = "210",
                apkUrl = validUrl,
                releaseNotes = "• Faster live sync"
            )
        )
        assertNotNull(
            AppUpdateHelper.validateBroadcastDraft(
                versionName = "invalid version!",
                versionCodeInput = "210",
                apkUrl = validUrl,
                releaseNotes = ""
            )
        )
        assertNotNull(
            AppUpdateHelper.validateBroadcastDraft(
                versionName = "2.0.0",
                versionCodeInput = "200",
                apkUrl = validUrl,
                releaseNotes = ""
            )
        )
        assertNotNull(
            AppUpdateHelper.validateBroadcastDraft(
                versionName = "2.1.0",
                versionCodeInput = "210",
                apkUrl = "http://example.com/app.apk",
                releaseNotes = ""
            )
        )
    }

    @Test
    fun `parseReleaseNotesBullets strips leading markers and blank lines`() {
        val bullets = AppUpdateHelper.parseReleaseNotesBullets(
            """
            • Mamta Day Gujarati PDF
            - Faster sync

            * Bug fixes
            """.trimIndent()
        )
        assertEquals(
            listOf("Mamta Day Gujarati PDF", "Faster sync", "Bug fixes"),
            bullets
        )
    }
}
