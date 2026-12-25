package com.gp.ancshield.domain

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.gp.ancshield.data.AiLabUsgExtractionResult
import com.gp.ancshield.data.AiVoiceVisitExtractionResult
import com.gp.ancshield.data.PregnantWomanRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

object AncMultimodalAiScanner {

    private const val TAG = "AncMultimodalAiScanner"
    private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

    // Strict JSON Schema for AI Lab Slip & USG Report Vision Scanner
    private val labAndUsgResponseSchema = Schema.obj(
        mapOf(
            "hemoglobin_g_dl" to Schema.double(
                description = "Extracted Hemoglobin value in g/dL or gm% (e.g., 8.4 or 10.2), or null if not found",
                nullable = true
            ),
            "blood_group" to Schema.string(
                description = "Extracted maternal ABO/Rh blood group (e.g., 'B Positive', 'O Negative', 'A+'), or empty string"
            ),
            "sickle_cell_status" to Schema.string(
                description = "Sickle cell test status ('Negative', 'Positive', 'Trait', 'Done'), or empty string"
            ),
            "hiv_status" to Schema.string(
                description = "HIV screening status ('Non-Reactive', 'Negative', 'Reactive', 'Done'), or empty string"
            ),
            "hbsag_status" to Schema.string(
                description = "HBsAg Hepatitis-B status ('Non-Reactive', 'Negative', 'Reactive', 'Done'), or empty string"
            ),
            "vdrl_status" to Schema.string(
                description = "VDRL/Syphilis status ('Non-Reactive', 'Negative', 'Reactive', 'Done'), or empty string"
            ),
            "usg_gestational_weeks" to Schema.integer(
                description = "Ultrasound (USG) gestational age in weeks (e.g., 20, 28), or null if not an ultrasound slip",
                nullable = true
            ),
            "usg_edd" to Schema.string(
                description = "Ultrasound Expected Date of Delivery formatted as DD/MM/YYYY if present, or empty string"
            ),
            "placenta_position" to Schema.string(
                description = "Placenta position from USG (e.g., 'Anterior', 'Posterior', 'Fundal', 'Low Lying / Previa'), or empty string"
            ),
            "summary_gu" to Schema.string(
                description = "Concise 1-line clinical summary in Gujarati & English of extracted lab/USG findings"
            )
        )
    )

    // Strict JSON Schema for "Speak Visit Note" Voice-to-Form AI Autofill
    private val voiceVisitResponseSchema = Schema.obj(
        mapOf(
            "anc_visit_number" to Schema.integer(
                description = "ANC visit number (1, 2, 3, or 4) mentioned in the spoken clinical note, or null",
                nullable = true
            ),
            "visit_date" to Schema.string(
                description = "Visit date in DD/MM/YYYY format if mentioned (use 'TODAY' if 'today'/'આજે'/'आज' is said), or empty string"
            ),
            "weight_kg" to Schema.double(
                description = "Maternal weight in kg (e.g., 54.0), or null if not mentioned",
                nullable = true
            ),
            "systolic_bp" to Schema.integer(
                description = "Systolic blood pressure in mmHg (e.g., 130 from '130/84'), or null",
                nullable = true
            ),
            "diastolic_bp" to Schema.integer(
                description = "Diastolic blood pressure in mmHg (e.g., 84 from '130/84'), or null",
                nullable = true
            ),
            "hemoglobin_g_dl" to Schema.double(
                description = "Hemoglobin level in g/dL or gm% (e.g., 10.2), or null",
                nullable = true
            ),
            "td1_given" to Schema.boolean(
                description = "True if TD-1 / TT-1 vaccine was given, false if explicitly pending, null if not mentioned",
                nullable = true
            ),
            "td2_given" to Schema.boolean(
                description = "True if TD-2 / TD-Booster vaccine was given, false if explicitly pending, null if not mentioned",
                nullable = true
            ),
            "blood_group_done" to Schema.boolean(
                description = "True if Blood Group/Rh test was completed, null if not mentioned",
                nullable = true
            ),
            "hiv_done" to Schema.boolean(
                description = "True if HIV test was completed/negative, null if not mentioned",
                nullable = true
            ),
            "hbsag_done" to Schema.boolean(
                description = "True if HBsAg test was completed/negative, null if not mentioned",
                nullable = true
            ),
            "sickle_cell_done" to Schema.boolean(
                description = "True if Sickle Cell test was completed, null if not mentioned",
                nullable = true
            ),
            "clinical_notes_summary" to Schema.string(
                description = "Clean clinical summary note in Gujarati + English of the spoken update"
            )
        )
    )

    private val primaryVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = labAndUsgResponseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackVisionModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = labAndUsgResponseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val primaryVoiceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = voiceVisitResponseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackVoiceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = voiceVisitResponseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    /**
     * Multimodal Vision Scanner for Lab Slips, Mamta Cards, and Obstetric USG Reports.
     */
    suspend fun scanLabOrUsgReportBitmap(bitmap: Bitmap): AiLabUsgExtractionResult = withContext(Dispatchers.IO) {
        val promptText = """
            You are an expert Maternal Health Clinical AI Scanner for the Gujarat TeCHO+ program (${AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")}).
            Carefully examine this clinical image (Lab Investigation Slip, Hemoglobin Card, Mamta Card, or Obstetric USG / Sonography Report).
            Extract all visible maternal health values into the required JSON schema:
            - hemoglobin_g_dl: numeric Hb in g/dL (e.g. 9.6)
            - blood_group: maternal blood group & Rh (e.g. 'B Positive', 'O Negative')
            - sickle_cell_status: 'Negative', 'Positive', 'Trait', or ''
            - hiv_status: 'Non-Reactive', 'Reactive', or ''
            - hbsag_status: 'Non-Reactive', 'Reactive', or ''
            - vdrl_status: 'Non-Reactive', 'Reactive', or ''
            - usg_gestational_weeks: integer weeks if USG report shows gestational age
            - usg_edd: DD/MM/YYYY formatted USG EDD if shown
            - placenta_position: placenta location if USG report (e.g. 'Anterior', 'Posterior', 'Fundal', 'Low Lying')
            - summary_gu: short clinical summary in Gujarati and English of what was detected in the image.
        """.trimIndent()

        val multimodalInput = content {
            image(bitmap)
            text(promptText)
        }

        val (rawJson, modelNameUsed) = try {
            val response = withTimeout(25_000L) {
                primaryVisionModel.generateContent(multimodalInput)
            }
            val text = response.text?.trim().orEmpty()
            if (text.isBlank()) throw IllegalStateException("Empty JSON from $PRIMARY_MODEL_NAME")
            text to PRIMARY_MODEL_NAME
        } catch (firstErr: Exception) {
            if (firstErr is CancellationException && firstErr !is TimeoutCancellationException) {
                throw firstErr
            }
            Log.w(TAG, "Primary vision model ($PRIMARY_MODEL_NAME) failed (${firstErr.message}); failing over to $FALLBACK_MODEL_NAME")
            val fallbackResp = withTimeout(35_000L) {
                fallbackVisionModel.generateContent(multimodalInput)
            }
            fallbackResp.text?.trim().orEmpty() to FALLBACK_MODEL_NAME
        }

        parseLabUsgJson(rawJson, modelNameUsed)
    }

    private fun parseLabUsgJson(rawJson: String, modelUsed: String): AiLabUsgExtractionResult {
        val cleaned = rawJson
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val obj = JSONObject(cleaned)
        val hb = if (obj.has("hemoglobin_g_dl") && !obj.isNull("hemoglobin_g_dl")) {
            obj.optDouble("hemoglobin_g_dl").takeIf { !it.isNaN() && it > 1.0 && it < 22.0 }
        } else {
            null
        }
        val usgWeeks = if (obj.has("usg_gestational_weeks") && !obj.isNull("usg_gestational_weeks")) {
            obj.optInt("usg_gestational_weeks").takeIf { it in 4..43 }
        } else {
            null
        }
        return AiLabUsgExtractionResult(
            hemoglobinGdl = hb,
            bloodGroup = obj.optString("blood_group", "").trim(),
            sickleCellStatus = obj.optString("sickle_cell_status", "").trim(),
            hivStatus = obj.optString("hiv_status", "").trim(),
            hbsagStatus = obj.optString("hbsag_status", "").trim(),
            vdrlStatus = obj.optString("vdrl_status", "").trim(),
            usgGestationalWeeks = usgWeeks,
            usgEdd = obj.optString("usg_edd", "").trim(),
            placentaPosition = obj.optString("placenta_position", "").trim(),
            summaryTextGu = obj.optString("summary_gu", "").trim(),
            modelUsed = modelUsed
        )
    }

    /**
     * Parses a spoken clinical update (in Gujarati, Hindi, or English) into structured JSON fields.
     */
    suspend fun parseSpokenVisitNote(spokenText: String): AiVoiceVisitExtractionResult = withContext(Dispatchers.IO) {
        val todayStr = TechoFormulas.todayFormattedTecho()
        val prompt = """
            You are a clinical voice-to-form parser for Gujarat TeCHO+ ANC Shield.
            Today's date is $todayStr.
            Parse the following spoken clinical update (which may be in Gujarati, Hindi, or English, e.g.,
            "ANC-3 visit done today, weight 54 kg, BP 130/84, Hb 10.2, Td-2 given") into the exact JSON schema.
            If the speaker says "today", "આજે", or "आज", set visit_date to "$todayStr".
            Spoken Note: "$spokenText"
        """.trimIndent()

        val (rawJson, modelNameUsed) = try {
            val response = withTimeout(25_000L) {
                primaryVoiceModel.generateContent(prompt)
            }
            val text = response.text?.trim().orEmpty()
            if (text.isBlank()) throw IllegalStateException("Empty JSON from $PRIMARY_MODEL_NAME")
            text to PRIMARY_MODEL_NAME
        } catch (firstErr: Exception) {
            if (firstErr is CancellationException && firstErr !is TimeoutCancellationException) {
                throw firstErr
            }
            Log.w(TAG, "Primary voice parser ($PRIMARY_MODEL_NAME) failed (${firstErr.message}); failing over to $FALLBACK_MODEL_NAME")
            val fallbackResp = withTimeout(35_000L) {
                fallbackVoiceModel.generateContent(prompt)
            }
            fallbackResp.text?.trim().orEmpty() to FALLBACK_MODEL_NAME
        }

        parseVoiceVisitJson(rawJson, spokenText, modelNameUsed, todayStr)
    }

    private fun parseVoiceVisitJson(
        rawJson: String,
        spokenText: String,
        modelUsed: String,
        todayStr: String
    ): AiVoiceVisitExtractionResult {
        val cleaned = rawJson
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val obj = JSONObject(cleaned)

        val ancNum = if (obj.has("anc_visit_number") && !obj.isNull("anc_visit_number")) {
            obj.optInt("anc_visit_number").takeIf { it in 1..4 }
        } else null

        val rawVisitDate = obj.optString("visit_date", "").trim()
        val visitDate = if (rawVisitDate.equals("TODAY", ignoreCase = true)) todayStr else rawVisitDate

        val weight = if (obj.has("weight_kg") && !obj.isNull("weight_kg")) {
            obj.optDouble("weight_kg").takeIf { !it.isNaN() && it in 25.0..160.0 }
        } else null

        val sysBp = if (obj.has("systolic_bp") && !obj.isNull("systolic_bp")) {
            obj.optInt("systolic_bp").takeIf { it in 60..250 }
        } else null

        val diaBp = if (obj.has("diastolic_bp") && !obj.isNull("diastolic_bp")) {
            obj.optInt("diastolic_bp").takeIf { it in 35..160 }
        } else null

        val hb = if (obj.has("hemoglobin_g_dl") && !obj.isNull("hemoglobin_g_dl")) {
            obj.optDouble("hemoglobin_g_dl").takeIf { !it.isNaN() && it in 2.0..20.0 }
        } else null

        val td1 = if (obj.has("td1_given") && !obj.isNull("td1_given")) obj.optBoolean("td1_given") else null
        val td2 = if (obj.has("td2_given") && !obj.isNull("td2_given")) obj.optBoolean("td2_given") else null
        val bgDone = if (obj.has("blood_group_done") && !obj.isNull("blood_group_done")) obj.optBoolean("blood_group_done") else null
        val hivDone = if (obj.has("hiv_done") && !obj.isNull("hiv_done")) obj.optBoolean("hiv_done") else null
        val hbsagDone = if (obj.has("hbsag_done") && !obj.isNull("hbsag_done")) obj.optBoolean("hbsag_done") else null
        val sickleDone = if (obj.has("sickle_cell_done") && !obj.isNull("sickle_cell_done")) obj.optBoolean("sickle_cell_done") else null

        return AiVoiceVisitExtractionResult(
            ancVisitNumber = ancNum,
            visitDate = visitDate,
            weightKg = weight,
            systolicBp = sysBp,
            diastolicBp = diaBp,
            hemoglobinGdl = hb,
            td1Given = td1,
            td2Given = td2,
            bloodGroupDone = bgDone,
            hivDone = hivDone,
            hbsagDone = hbsagDone,
            sickleCellDone = sickleDone,
            clinicalNotesSummary = obj.optString("clinical_notes_summary", "").trim(),
            spokenTranscript = spokenText,
            modelUsed = modelUsed
        )
    }

    /**
     * Applies extracted AI Vision Lab/USG fields to a mother's record.
     */
    fun applyLabUsgExtractionToRecord(
        current: PregnantWomanRecord,
        extracted: AiLabUsgExtractionResult
    ): PregnantWomanRecord {
        var next = current

        extracted.hemoglobinGdl?.let { hbVal ->
            val formattedHb = String.format(Locale.US, "%.1f gm%%", hbVal)
            next = when {
                hbVal < 7.0 -> next.copy(
                    hbLevel = hbVal,
                    severeHb = formattedHb,
                    moderateHb = ""
                )
                hbVal < 11.0 -> next.copy(
                    hbLevel = hbVal,
                    moderateHb = formattedHb,
                    severeHb = ""
                )
                else -> next.copy(
                    hbLevel = hbVal,
                    moderateHb = "",
                    severeHb = ""
                )
            }
        }

        if (extracted.bloodGroup.isNotBlank()) {
            val isRhNegative = extracted.bloodGroup.contains("-") ||
                extracted.bloodGroup.lowercase(Locale.US).contains("neg")
            next = next.copy(
                bgRhDone = "Yes",
                rhVe = if (isRhNegative) "Yes (${extracted.bloodGroup})" else next.rhVe
            )
        }

        if (extracted.hivStatus.isNotBlank()) {
            next = next.copy(hivDone = "Yes")
        }
        if (extracted.hbsagStatus.isNotBlank()) {
            next = next.copy(hbsAgDone = "Yes")
        }
        if (extracted.sickleCellStatus.isNotBlank()) {
            next = next.copy(sickleDone = "Yes")
        }
        if (extracted.usgEdd.isNotBlank() && TechoFormulas.parseDate(extracted.usgEdd) != null) {
            next = next.copy(edd = extracted.usgEdd)
        }

        val detailParts = buildList {
            extracted.hemoglobinGdl?.let { add("Hb: ${String.format(Locale.US, "%.1f", it)} g/dL") }
            if (extracted.bloodGroup.isNotBlank()) add("BG: ${extracted.bloodGroup}")
            if (extracted.sickleCellStatus.isNotBlank()) add("Sickle: ${extracted.sickleCellStatus}")
            if (extracted.hivStatus.isNotBlank()) add("HIV: ${extracted.hivStatus}")
            if (extracted.hbsagStatus.isNotBlank()) add("HBsAg: ${extracted.hbsagStatus}")
            if (extracted.vdrlStatus.isNotBlank()) add("VDRL: ${extracted.vdrlStatus}")
            extracted.usgGestationalWeeks?.let { add("USG: ${it}w") }
            if (extracted.usgEdd.isNotBlank()) add("USG EDD: ${extracted.usgEdd}")
            if (extracted.placentaPosition.isNotBlank()) add("Placenta: ${extracted.placentaPosition}")
        }

        if (detailParts.isNotEmpty()) {
            val tagNote = "[AI Lab/USG Scan: ${detailParts.joinToString(", ")}]"
            val updatedNotes = if (next.notes.isBlank()) tagNote else "${next.notes} | $tagNote"
            next = next.copy(notes = updatedNotes)
        }

        return next
    }

    /**
     * Applies extracted Voice-to-Form fields to a mother's record.
     */
    fun applyVoiceExtractionToRecord(
        current: PregnantWomanRecord,
        extracted: AiVoiceVisitExtractionResult
    ): PregnantWomanRecord {
        var next = current
        val effectiveDate = extracted.visitDate.ifBlank { TechoFormulas.todayFormattedTecho() }

        when (extracted.ancVisitNumber) {
            1 -> next = next.copy(techoDate1 = effectiveDate, anc1Status = "Done")
            2 -> next = next.copy(techoDate2 = effectiveDate, anc2Status = "Done")
            3 -> next = next.copy(techoDate3 = effectiveDate, anc3Status = "Done")
            4 -> next = next.copy(techoDate4 = effectiveDate, anc4Status = "Done")
        }

        extracted.weightKg?.let { w ->
            next = next.copy(weightKg = w)
        }
        extracted.systolicBp?.let { sys ->
            next = next.copy(systolicBp = sys)
        }
        extracted.diastolicBp?.let { dia ->
            next = next.copy(diastolicBp = dia)
        }
        extracted.hemoglobinGdl?.let { hbVal ->
            val formattedHb = String.format(Locale.US, "%.1f gm%%", hbVal)
            next = when {
                hbVal < 7.0 -> next.copy(hbLevel = hbVal, severeHb = formattedHb, moderateHb = "")
                hbVal < 11.0 -> next.copy(hbLevel = hbVal, moderateHb = formattedHb, severeHb = "")
                else -> next.copy(hbLevel = hbVal, moderateHb = "", severeHb = "")
            }
        }

        if (extracted.td1Given == true) {
            next = next.copy(td1 = effectiveDate)
        }
        if (extracted.td2Given == true) {
            next = next.copy(td2 = effectiveDate)
        }
        if (extracted.bloodGroupDone == true) {
            next = next.copy(bgRhDone = "Yes")
        }
        if (extracted.hivDone == true) {
            next = next.copy(hivDone = "Yes")
        }
        if (extracted.hbsagDone == true) {
            next = next.copy(hbsAgDone = "Yes")
        }
        if (extracted.sickleCellDone == true) {
            next = next.copy(sickleDone = "Yes")
        }

        val summaryPart = extracted.clinicalNotesSummary.ifBlank { extracted.spokenTranscript }
        if (summaryPart.isNotBlank()) {
            val voiceNote = "[Voice Note ($effectiveDate): $summaryPart]"
            next = next.copy(
                notes = if (next.notes.isBlank()) voiceNote else "${next.notes} | $voiceNote"
            )
        }

        return next
    }

    fun formatLabUsgBannerSummary(res: AiLabUsgExtractionResult): String {
        val items = buildList {
            res.hemoglobinGdl?.let { add("Hb: ${String.format(Locale.US, "%.1f", it)} g/dL") }
            if (res.bloodGroup.isNotBlank()) add("Blood Group: ${res.bloodGroup}")
            if (res.sickleCellStatus.isNotBlank()) add("Sickle Cell: ${res.sickleCellStatus}")
            if (res.hivStatus.isNotBlank()) add("HIV: ${res.hivStatus}")
            if (res.hbsagStatus.isNotBlank()) add("HBsAg: ${res.hbsagStatus}")
            if (res.vdrlStatus.isNotBlank()) add("VDRL: ${res.vdrlStatus}")
            res.usgGestationalWeeks?.let { add("USG GA: ${it} અઠવાડિયા") }
            if (res.usgEdd.isNotBlank()) add("USG EDD: ${res.usgEdd}")
            if (res.placentaPosition.isNotBlank()) add("Placenta: ${res.placentaPosition}")
        }
        return if (items.isNotEmpty()) {
            items.joinToString(" • ")
        } else {
            res.summaryTextGu.ifBlank { "રિપોર્ટ સ્કેન પૂર્ણ — વિગતો ચકાસો" }
        }
    }

    fun formatVoiceBannerSummary(res: AiVoiceVisitExtractionResult): String {
        val items = buildList {
            res.ancVisitNumber?.let { add("ANC-$it (${res.visitDate.ifBlank { "Today" }})") }
            res.weightKg?.let { add("વજન: ${String.format(Locale.US, "%.1f", it)} kg") }
            if (res.systolicBp != null && res.diastolicBp != null) {
                add("BP: ${res.systolicBp}/${res.diastolicBp} mmHg")
            }
            res.hemoglobinGdl?.let { add("Hb: ${String.format(Locale.US, "%.1f", it)} g/dL") }
            if (res.td1Given == true) add("TD-1: આપેલ")
            if (res.td2Given == true) add("TD-2: આપેલ")
        }
        return if (items.isNotEmpty()) {
            items.joinToString(" • ")
        } else {
            res.clinicalNotesSummary.ifBlank { res.spokenTranscript }
        }
    }
}
