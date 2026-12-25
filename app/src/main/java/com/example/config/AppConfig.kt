package com.gp.ancshield.config

/**
 * Single source of truth for the installed ANC Shield Android app version.
 *
 * Whenever releasing a new APK build, bump both constants here (and match
 * `defaultConfig.versionName` / `defaultConfig.versionCode` in `app/build.gradle.kts`).
 */
object AppConfig {
    const val CURRENT_VERSION_NAME: String = "2.0.0"
    const val CURRENT_VERSION_CODE: Int = 200
    const val DISPLAY_VERSION: String = "v$CURRENT_VERSION_NAME"

    const val FIRESTORE_UPDATE_COLLECTION: String = "app_config"
    const val FIRESTORE_UPDATE_DOCUMENT: String = "anc_shield_latest"
    const val FIRESTORE_UPDATE_PATH: String = "$FIRESTORE_UPDATE_COLLECTION/$FIRESTORE_UPDATE_DOCUMENT"
}
