package com.gp.ancshield.domain

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Lightweight runtime holder for the active user-created AAM profile so PDF generators,
 * WhatsApp reminders, AI prompts, and UI headers always display the centre name entered
 * by the user after login — with zero hardcoded sub-centre branding.
 */
object AamProfileContext {
    @Volatile var centreName: String = ""
    @Volatile var phcName: String = ""
    @Volatile var choName: String = ""

    fun update(centreName: String, phcName: String = this.phcName, choName: String = this.choName) {
        this.centreName = centreName.trim()
        this.phcName = phcName.trim()
        this.choName = choName.trim()
    }

    fun clear() {
        centreName = ""
        phcName = ""
        choName = ""
    }

    fun displayCentreName(fallback: String = "Ayushman Arogya Mandir"): String =
        centreName.trim().ifBlank { fallback }

    fun displayShortCentreName(fallback: String = "AAM Centre"): String =
        centreName.trim().ifBlank { fallback }

    fun displayPhcName(fallback: String = ""): String =
        phcName.trim().ifBlank { fallback }

    fun displayChoName(fallback: String = "CHO"): String =
        choName.trim().ifBlank { fallback }

    fun displayLocationLine(fallback: String = "Ayushman Arogya Mandir • TeCHO+"): String = when {
        centreName.isNotBlank() && phcName.isNotBlank() -> "$centreName • $phcName"
        centreName.isNotBlank() -> centreName
        phcName.isNotBlank() -> phcName
        else -> fallback
    }

    fun displaySignature(): String = when {
        choName.isNotBlank() && centreName.isNotBlank() -> "$choName (CHO, $centreName)"
        choName.isNotBlank() -> "$choName (CHO)"
        centreName.isNotBlank() -> "CHO, $centreName"
        else -> "CHO"
    }

    fun fileSlug(): String {
        val raw = centreName.trim().ifBlank { "AAM" }
        return raw.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "AAM" }
    }
}

data class PdfHeaderConfig(
    val subCentreName: String = DEFAULT_SUB_CENTRE_NAME,
    val choName: String = DEFAULT_CHO_NAME,
    val anmName: String = "",
    val reportMonthYear: String = currentMonthYear(),
    val showAnmName: Boolean = true,
    val showFilterTag: Boolean = true,
    val showPrintDateAndSignature: Boolean = true
) {
    val safeSubCentreName: String
        get() = subCentreName.trim().ifBlank { AamProfileContext.displayLocationLine(DEFAULT_SUB_CENTRE_NAME) }

    val safeChoName: String
        get() = choName.trim().ifBlank { AamProfileContext.displayChoName(DEFAULT_CHO_NAME) }

    val safeReportMonthYear: String
        get() = reportMonthYear.trim().ifBlank { currentMonthYear() }

    fun subtitleLine(): String = buildString {
        append(safeSubCentreName)
        if (safeChoName.isNotBlank()) {
            append(" • CHO: ")
            append(safeChoName)
        }
        if (showAnmName && anmName.isNotBlank()) {
            append(" • ANM/FHW: ")
            append(anmName.trim())
        }
        append(" • ")
        append(safeReportMonthYear)
    }

    companion object {
        const val DEFAULT_SUB_CENTRE_NAME = "Ayushman Arogya Mandir"
        const val DEFAULT_CHO_NAME = "CHO"

        fun currentMonthYear(): String {
            return SimpleDateFormat("MMMM yyyy", Locale.US).format(Date())
        }

        fun shiftMonthYear(current: String, deltaMonths: Int): String {
            val fmt = SimpleDateFormat("MMMM yyyy", Locale.US)
            val cal = Calendar.getInstance()
            try {
                val parsed = fmt.parse(current)
                if (parsed != null) {
                    cal.time = parsed
                }
            } catch (_: Exception) {
                cal.time = Date()
            }
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, deltaMonths)
            return fmt.format(cal.time)
        }
    }
}

object PdfHeaderConfigStore {
    private const val PREFS_NAME = "anc_shield_pdf_header_prefs_v1"
    private const val KEY_SUB_CENTRE = "sub_centre_name"
    private const val KEY_PHC_NAME = "phc_name"
    private const val KEY_CHO_NAME = "cho_name"
    private const val KEY_ANM_NAME = "anm_name"
    private const val KEY_SHOW_ANM = "show_anm_name"
    private const val KEY_SHOW_FILTER = "show_filter_tag"
    private const val KEY_SHOW_SIGN = "show_print_date_and_signature"

    fun load(context: Context): PdfHeaderConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawSub = prefs.getString(KEY_SUB_CENTRE, "").orEmpty()
        val rawPhc = prefs.getString(KEY_PHC_NAME, "").orEmpty()
        val rawCho = prefs.getString(KEY_CHO_NAME, "").orEmpty()

        val cleanedSub = sanitizeLegacyDefault(rawSub, "morjadi")
        val cleanedCho = sanitizeLegacyDefault(rawCho, "gaurang prajapati")

        val resolvedSub = cleanedSub.ifBlank {
            AamProfileContext.displayLocationLine(PdfHeaderConfig.DEFAULT_SUB_CENTRE_NAME)
        }
        val resolvedCho = cleanedCho.ifBlank {
            AamProfileContext.displayChoName(PdfHeaderConfig.DEFAULT_CHO_NAME)
        }

        return PdfHeaderConfig(
            subCentreName = resolvedSub,
            choName = resolvedCho,
            anmName = prefs.getString(KEY_ANM_NAME, "") ?: "",
            reportMonthYear = PdfHeaderConfig.currentMonthYear(),
            showAnmName = prefs.getBoolean(KEY_SHOW_ANM, true),
            showFilterTag = prefs.getBoolean(KEY_SHOW_FILTER, true),
            showPrintDateAndSignature = prefs.getBoolean(KEY_SHOW_SIGN, true)
        ).also {
            if (AamProfileContext.centreName.isBlank() && cleanedSub.isNotBlank()) {
                AamProfileContext.update(
                    centreName = cleanedSub.substringBefore("•").trim(),
                    phcName = rawPhc,
                    choName = cleanedCho
                )
            }
        }
    }

    fun save(context: Context, config: PdfHeaderConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SUB_CENTRE, config.subCentreName.trim())
            .putString(KEY_CHO_NAME, config.choName.trim())
            .putString(KEY_ANM_NAME, config.anmName.trim())
            .putBoolean(KEY_SHOW_ANM, config.showAnmName)
            .putBoolean(KEY_SHOW_FILTER, config.showFilterTag)
            .putBoolean(KEY_SHOW_SIGN, config.showPrintDateAndSignature)
            .apply()
    }

    fun syncFromCentre(context: Context, centreName: String, phcName: String, choName: String = "") {
        val cleanCentre = centreName.trim()
        val cleanPhc = phcName.trim()
        val cleanCho = choName.trim()
        val locationLabel = when {
            cleanCentre.isNotBlank() && cleanPhc.isNotBlank() -> "$cleanCentre • $cleanPhc"
            cleanCentre.isNotBlank() -> cleanCentre
            else -> ""
        }
        AamProfileContext.update(
            centreName = cleanCentre,
            phcName = cleanPhc,
            choName = cleanCho.ifBlank { AamProfileContext.choName }
        )
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        if (locationLabel.isNotBlank()) {
            editor.putString(KEY_SUB_CENTRE, locationLabel)
        }
        editor.putString(KEY_PHC_NAME, cleanPhc)
        if (cleanCho.isNotBlank()) {
            editor.putString(KEY_CHO_NAME, cleanCho)
        }
        editor.apply()
    }

    private fun sanitizeLegacyDefault(value: String, legacyToken: String): String {
        val trimmed = value.trim()
        return if (trimmed.contains(legacyToken, ignoreCase = true)) "" else trimmed
    }
}
