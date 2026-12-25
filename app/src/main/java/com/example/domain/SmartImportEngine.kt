package com.gp.ancshield.domain

import com.gp.ancshield.data.PregnantWomanRecord
import java.util.Locale

enum class ImportMode {
    MERGE,
    REPLACE
}

enum class ImportWizardStep {
    HIDDEN,
    MODE_SELECT,
    FETCHING_PREVIEW,
    PREVIEW,
    PROGRESS,
    SUMMARY,
    ERROR
}

enum class ImportSourceType(val label: String) {
    CSV_FILE("CSV File"),
    RAW_CSV_TEXT("Pasted CSV / TSV"),
    GOOGLE_SHEET("Google Sheet Link")
}

enum class PreviewRowStatus {
    NEW,
    UPDATE,
    SKIPPED
}

data class ParsedImportCandidate(
    val rowNumber: Int,
    val record: PregnantWomanRecord? = null,
    val rawName: String = "",
    val rawAncId: String = "",
    val rawVillage: String = "",
    val rawLmpEdd: String = "",
    val rawHb: String = "",
    val rawTdStatus: String = "",
    val invalidReason: String? = null
)

data class ImportPreviewRow(
    val rowNumber: Int,
    val status: PreviewRowStatus,
    val reason: String = "",
    val incomingRecord: PregnantWomanRecord? = null,
    val finalRecord: PregnantWomanRecord? = null,
    val matchedExistingId: String? = null,
    val displayName: String,
    val displayAncId: String,
    val displayVillage: String,
    val displayLmpEdd: String,
    val displayHb: String,
    val displayTdStatus: String
)

data class ImportPreviewPlan(
    val sourceLabel: String,
    val sourceType: ImportSourceType,
    val mode: ImportMode,
    val totalRowsDetected: Int,
    val newCount: Int,
    val updateCount: Int,
    val skippedCount: Int,
    val existingCountBefore: Int,
    val willOverwriteCount: Int,
    val previewRows: List<ImportPreviewRow>,
    val actionableRows: List<ImportPreviewRow>,
    val skippedRows: List<ImportPreviewRow>,
    val isLiveNetworkFetch: Boolean = true
)

data class ImportProgressState(
    val stepIndex: Int = 0, // 0=Parsing, 1=Matching, 2=Saving local DB, 3=Syncing Firebase
    val stepText: String = "Parsing file...",
    val percent: Float = 0f,
    val processed: Int = 0,
    val total: Int = 0,
    val added: Int = 0,
    val updated: Int = 0,
    val errors: Int = 0
)

data class ImportSummaryResult(
    val mode: ImportMode,
    val sourceLabel: String,
    val added: Int,
    val updated: Int,
    val skipped: Int,
    val errors: Int,
    val totalInRegister: Int,
    val cloudSyncStatusText: String,
    val canUndo: Boolean
)

data class SmartImportUiState(
    val step: ImportWizardStep = ImportWizardStep.HIDDEN,
    val sourceType: ImportSourceType = ImportSourceType.CSV_FILE,
    val sourceLabel: String = "",
    val pendingRawText: String = "",
    val pendingSheetUrl: String = "",
    val selectedMode: ImportMode = ImportMode.MERGE,
    val replaceConfirmed: Boolean = false,
    val backupCsvSavedLocation: String? = null,
    val isBackingUpCsv: Boolean = false,
    val fetchingMessage: String = "Parsing file...",
    val previewPlan: ImportPreviewPlan? = null,
    val progress: ImportProgressState = ImportProgressState(),
    val summary: ImportSummaryResult? = null,
    val errorMessage: String? = null,
    val isUndoing: Boolean = false
)

/**
 * Pure, testable import parsing, smart ID/name+phone matching, and non-destructive merge engine
 * for both CSV/TSV uploads and live Google Sheet syncs.
 */
object SmartImportEngine {

    private data class ColumnMap(
        val id: Int = -1,
        val name: Int = -1,
        val phc: Int = -1,
        val sc: Int = -1,
        val lmp: Int = -1,
        val edd: Int = -1,
        val mobile: Int = -1,
        val husbandMobile: Int = -1,
        val moderateHb: Int = -1,
        val severeHb: Int = -1,
        val hbLevel: Int = -1,
        val td1: Int = -1,
        val td2: Int = -1,
        val bgRh: Int = -1,
        val rhVe: Int = -1,
        val hbsAg: Int = -1,
        val hiv: Int = -1,
        val sickle: Int = -1,
        val anc1Status: Int = -1,
        val anc2Status: Int = -1,
        val anc3Status: Int = -1,
        val anc4Status: Int = -1,
        val techo1: Int = -1,
        val techo2: Int = -1,
        val techo3: Int = -1,
        val techo4: Int = -1,
        val w1Start: Int = -1,
        val w1End: Int = -1,
        val w2Start: Int = -1,
        val w2End: Int = -1,
        val w3Start: Int = -1,
        val w3End: Int = -1,
        val w4Start: Int = -1,
        val w4End: Int = -1,
        val namoshree: Int = -1,
        val age: Int = -1,
        val notes: Int = -1
    )

    private fun detectDelimiter(lines: List<String>): Char {
        val sample = lines.take(5)
        var tabs = 0
        var pipes = 0
        var commas = 0
        for (line in sample) {
            tabs += line.count { it == '\t' }
            pipes += line.count { it == '|' }
            commas += line.count { it == ',' }
        }
        return when {
            tabs >= commas && tabs >= pipes && tabs > 0 -> '\t'
            pipes > commas && pipes > tabs -> '|'
            else -> ','
        }
    }

    fun parseDelimitedRow(line: String, delimiter: Char): List<String> {
        val tokens = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    tokens.add(sb.toString())
                    sb.clear()
                }
                else -> sb.append(ch)
            }
            i++
        }
        tokens.add(sb.toString())
        return tokens
    }

    /**
     * Parses CSV/TSV text (both the official 35-col ANC Shield/TeCHO format and custom header CSVs)
     * into candidate rows, explicitly flagging invalid/missing rows as skipped instead of silently dropping them.
     */
    fun parseRawTextToCandidates(rawText: String): List<ParsedImportCandidate> {
        val cleanedText = rawText.removePrefix("\uFEFF")
        val rawLines = cleanedText.lines()
            .mapIndexed { idx, line -> idx + 1 to line.trim() }
            .filter { (_, line) -> line.isNotEmpty() }
        if (rawLines.isEmpty()) return emptyList()

        val delimiter = detectDelimiter(rawLines.map { it.second })

        // Locate header row (handles TeCHO row 1 hint line + row 2 actual header)
        var headerIndexInList = -1
        for (i in 0 until minOf(rawLines.size, 5)) {
            val cols = parseDelimitedRow(rawLines[i].second, delimiter).map { it.trim().lowercase(Locale.ROOT) }
            val hasIdHeader = cols.any { it == "id" || it == "anc id" || it == "anc_id" || it == "mother id" || it == "beneficiary id" }
            val hasNameHeader = cols.any { it.contains("name") || it == "mother" || it == "beneficiary" }
            if (hasIdHeader && hasNameHeader) {
                headerIndexInList = i
                break
            }
        }

        val colMap: ColumnMap
        val dataStartIdx: Int
        if (headerIndexInList >= 0) {
            val headers = parseDelimitedRow(rawLines[headerIndexInList].second, delimiter)
            colMap = buildColumnMapFromHeaders(headers)
            dataStartIdx = headerIndexInList + 1
        } else {
            // Default positional mapping matching ANC Shield Morjadi CSV
            colMap = ColumnMap(
                id = 0, name = 1, phc = 2, sc = 3, lmp = 4, edd = 5,
                mobile = 6, husbandMobile = 7, moderateHb = 8, severeHb = 9,
                td1 = 10, td2 = 11, bgRh = 12, rhVe = 13, hbsAg = 14,
                hiv = 15, sickle = 16, anc1Status = 17, anc2Status = 18,
                anc3Status = 19, anc4Status = 20, techo1 = 21, techo2 = 22,
                techo3 = 23, techo4 = 24, w1Start = 25, w1End = 26,
                w2Start = 27, w2End = 28, w3Start = 29, w3End = 30,
                w4Start = 31, w4End = 32, namoshree = 33, age = 34
            )
            dataStartIdx = 0
        }

        val candidates = mutableListOf<ParsedImportCandidate>()
        for (i in dataStartIdx until rawLines.size) {
            val (lineNum, line) = rawLines[i]
            val cols = parseDelimitedRow(line, delimiter).map { it.trim() }

            // Skip purely empty comma-only lines or TeCHO hint banner lines
            if (cols.all { it.isBlank() }) continue
            val firstCol = cols.getOrNull(0).orEmpty()
            if (headerIndexInList < 0 && (
                    firstCol.equals("ID", ignoreCase = true) ||
                        firstCol.startsWith("Visit Time", ignoreCase = true) ||
                        line.contains("આ તારીખ તમે ટેકો")
                    )
            ) {
                continue
            }

            if (cols.size < 2) {
                candidates.add(
                    ParsedImportCandidate(
                        rowNumber = lineNum,
                        rawAncId = firstCol,
                        invalidReason = "Too few columns (${cols.size})"
                    )
                )
                continue
            }

            val idVal = getCol(cols, colMap.id).replace("\"", "").trim()
            val nameVal = getCol(cols, colMap.name).trim()
            val phcVal = getCol(cols, colMap.phc).ifBlank { AamProfileContext.displayPhcName("") }
            val scVal = getCol(cols, colMap.sc).ifBlank { AamProfileContext.displayShortCentreName("") }
            val lmpVal = getCol(cols, colMap.lmp).trim()
            val rawEddVal = getCol(cols, colMap.edd).trim()
            val mobileVal = getCol(cols, colMap.mobile).trim()
            val husbandMobileVal = getCol(cols, colMap.husbandMobile).ifBlank { "-" }
            val modHbVal = getCol(cols, colMap.moderateHb).trim()
            val sevHbVal = getCol(cols, colMap.severeHb).trim()
            val hbLevelParsed = getCol(cols, colMap.hbLevel).toDoubleOrNull()
                ?: extractNumericHb(sevHbVal)
                ?: extractNumericHb(modHbVal)
            val td1Val = getCol(cols, colMap.td1).ifBlank { "Not Given" }
            val td2Val = getCol(cols, colMap.td2).ifBlank { "Not Given" }
            val bgRhVal = getCol(cols, colMap.bgRh).ifBlank { "No" }
            val rhVeVal = getCol(cols, colMap.rhVe).trim()
            val hbsAgVal = getCol(cols, colMap.hbsAg).ifBlank { "No" }
            val hivVal = getCol(cols, colMap.hiv).ifBlank { "No" }
            val sickleVal = getCol(cols, colMap.sickle).ifBlank { "No" }
            val ageVal = getCol(cols, colMap.age).toIntOrNull() ?: 22
            val notesVal = getCol(cols, colMap.notes).trim()

            val displayLmpEdd = buildString {
                append(lmpVal.ifBlank { "-" })
                append(" / ")
                val windows = if (lmpVal.isNotBlank()) TechoFormulas.calculateANCWindows(lmpVal) else null
                append(rawEddVal.ifBlank { windows?.edd.orEmpty().ifBlank { "-" } })
            }
            val displayHb = when {
                hbLevelParsed != null -> "%.1f".format(Locale.US, hbLevelParsed)
                sevHbVal.isNotBlank() && sevHbVal != "-" -> "<7 ($sevHbVal)"
                modHbVal.isNotBlank() && modHbVal != "-" -> "Mod ($modHbVal)"
                else -> "-"
            }
            val displayTd = formatTdSummary(td1Val, td2Val)

            // Validation checks for Skipped / Invalid rows
            if (nameVal.isBlank()) {
                candidates.add(
                    ParsedImportCandidate(
                        rowNumber = lineNum,
                        rawName = "(Missing Name)",
                        rawAncId = idVal.ifBlank { "-" },
                        rawVillage = scVal,
                        rawLmpEdd = displayLmpEdd,
                        rawHb = displayHb,
                        rawTdStatus = displayTd,
                        invalidReason = "Missing mother name"
                    )
                )
                continue
            }

            if (idVal.isBlank() && normalizePhone(mobileVal).length < 10) {
                candidates.add(
                    ParsedImportCandidate(
                        rowNumber = lineNum,
                        rawName = nameVal,
                        rawAncId = "(Missing ID)",
                        rawVillage = scVal,
                        rawLmpEdd = displayLmpEdd,
                        rawHb = displayHb,
                        rawTdStatus = displayTd,
                        invalidReason = "Missing ANC ID & valid phone"
                    )
                )
                continue
            }

            if (idVal.isNotBlank() && !idVal.first().isLetterOrDigit()) {
                candidates.add(
                    ParsedImportCandidate(
                        rowNumber = lineNum,
                        rawName = nameVal,
                        rawAncId = idVal,
                        rawVillage = scVal,
                        rawLmpEdd = displayLmpEdd,
                        rawHb = displayHb,
                        rawTdStatus = displayTd,
                        invalidReason = "Invalid ANC ID format"
                    )
                )
                continue
            }

            val windows = if (lmpVal.isNotBlank()) TechoFormulas.calculateANCWindows(lmpVal) else null
            val resolvedEdd = rawEddVal.ifBlank { windows?.edd.orEmpty() }
            val resolvedId = idVal.ifBlank { generateFallbackAncId(nameVal, mobileVal, lineNum) }

            val record = PregnantWomanRecord(
                id = resolvedId,
                name = nameVal,
                phc = phcVal,
                sc = scVal,
                lmp = lmpVal,
                edd = resolvedEdd,
                mobile = mobileVal,
                husbandMobile = husbandMobileVal,
                moderateHb = modHbVal,
                severeHb = sevHbVal,
                td1 = td1Val,
                td2 = td2Val,
                bgRhDone = bgRhVal,
                rhVe = rhVeVal,
                hbsAgDone = hbsAgVal,
                hivDone = hivVal,
                sickleDone = sickleVal,
                anc1Status = getCol(cols, colMap.anc1Status),
                anc2Status = getCol(cols, colMap.anc2Status),
                anc3Status = getCol(cols, colMap.anc3Status),
                anc4Status = getCol(cols, colMap.anc4Status),
                techoDate1 = getCol(cols, colMap.techo1).ifBlank { "Not Done" },
                techoDate2 = getCol(cols, colMap.techo2).ifBlank { "Not Done" },
                techoDate3 = getCol(cols, colMap.techo3).ifBlank { "Not Done" },
                techoDate4 = getCol(cols, colMap.techo4).ifBlank { "Not Done" },
                window1Start = getCol(cols, colMap.w1Start).ifBlank { windows?.w1Start.orEmpty() },
                window1End = getCol(cols, colMap.w1End).ifBlank { windows?.w1End.orEmpty() },
                window2Start = getCol(cols, colMap.w2Start).ifBlank { windows?.w2Start.orEmpty() },
                window2End = getCol(cols, colMap.w2End).ifBlank { windows?.w2End.orEmpty() },
                window3Start = getCol(cols, colMap.w3Start).ifBlank { windows?.w3Start.orEmpty() },
                window3End = getCol(cols, colMap.w3End).ifBlank { windows?.w3End.orEmpty() },
                window4Start = getCol(cols, colMap.w4Start).ifBlank { windows?.w4Start.orEmpty() },
                window4End = getCol(cols, colMap.w4End).ifBlank { windows?.w4End.orEmpty() },
                namoshreeApproved = getCol(cols, colMap.namoshree).ifBlank { "No" },
                age = ageVal.coerceIn(10, 65),
                notes = notesVal,
                hbLevel = hbLevelParsed
            )

            candidates.add(
                ParsedImportCandidate(
                    rowNumber = lineNum,
                    record = record,
                    rawName = record.name,
                    rawAncId = if (idVal.isBlank()) "Auto: ${record.id}" else record.id,
                    rawVillage = record.sc,
                    rawLmpEdd = displayLmpEdd,
                    rawHb = displayHb,
                    rawTdStatus = displayTd,
                    invalidReason = null
                )
            )
        }
        return candidates
    }

    /**
     * Classifies every parsed row against existing register records into NEW, UPDATE, or SKIPPED,
     * producing a complete [ImportPreviewPlan] before anything is written to the database.
     */
    fun buildPreviewPlan(
        candidates: List<ParsedImportCandidate>,
        existingRecords: List<PregnantWomanRecord>,
        mode: ImportMode,
        sourceLabel: String,
        sourceType: ImportSourceType,
        isLiveNetworkFetch: Boolean = true
    ): ImportPreviewPlan {
        val byNormalizedId = existingRecords.associateBy { normalizeId(it.id) }
        val byNamePhone = existingRecords
            .mapNotNull { rec ->
                val key = buildNamePhoneKey(rec.name, rec.mobile)
                if (key != null) key to rec else null
            }
            .toMap()
        val byFullName = existingRecords
            .mapNotNull { rec ->
                val key = normalizeName(rec.name)
                if (key.split(" ").size >= 2) key to rec else null
            }
            .toMap()

        val seenIncomingIds = mutableSetOf<String>()
        val allPreviewRows = mutableListOf<ImportPreviewRow>()
        val actionableRows = mutableListOf<ImportPreviewRow>()
        val skippedRows = mutableListOf<ImportPreviewRow>()
        var newCount = 0
        var updateCount = 0

        for (candidate in candidates) {
            val rec = candidate.record
            if (rec == null || candidate.invalidReason != null) {
                val skippedRow = ImportPreviewRow(
                    rowNumber = candidate.rowNumber,
                    status = PreviewRowStatus.SKIPPED,
                    reason = candidate.invalidReason ?: "Invalid row",
                    displayName = candidate.rawName.ifBlank { "(Missing Name)" },
                    displayAncId = candidate.rawAncId.ifBlank { "-" },
                    displayVillage = candidate.rawVillage.ifBlank { "-" },
                    displayLmpEdd = candidate.rawLmpEdd.ifBlank { "- / -" },
                    displayHb = candidate.rawHb.ifBlank { "-" },
                    displayTdStatus = candidate.rawTdStatus.ifBlank { "-" }
                )
                allPreviewRows.add(skippedRow)
                skippedRows.add(skippedRow)
                continue
            }

            // Deduplicate identical ANC IDs inside the same incoming CSV/Sheet
            val incomingIdKey = normalizeId(rec.id)
            if (incomingIdKey.isNotEmpty() && !seenIncomingIds.add(incomingIdKey)) {
                val dupRow = ImportPreviewRow(
                    rowNumber = candidate.rowNumber,
                    status = PreviewRowStatus.SKIPPED,
                    reason = "Duplicate ANC ID in file",
                    displayName = rec.name,
                    displayAncId = rec.id,
                    displayVillage = rec.sc,
                    displayLmpEdd = candidate.rawLmpEdd,
                    displayHb = candidate.rawHb,
                    displayTdStatus = candidate.rawTdStatus
                )
                allPreviewRows.add(dupRow)
                skippedRows.add(dupRow)
                continue
            }

            val matchedExisting = findMatchingExistingRecord(rec, byNormalizedId, byNamePhone, byFullName)

            val row = when (mode) {
                ImportMode.MERGE -> {
                    if (matchedExisting != null) {
                        val merged = smartMergeRecord(existing = matchedExisting, incoming = rec)
                        updateCount++
                        ImportPreviewRow(
                            rowNumber = candidate.rowNumber,
                            status = PreviewRowStatus.UPDATE,
                            reason = "Matched ${matchedExisting.id} (keeps local notes/visits/photos)",
                            incomingRecord = rec,
                            finalRecord = merged,
                            matchedExistingId = matchedExisting.id,
                            displayName = merged.name,
                            displayAncId = merged.id,
                            displayVillage = merged.sc,
                            displayLmpEdd = "${merged.lmp.ifBlank { "-" }} / ${merged.edd.ifBlank { "-" }}",
                            displayHb = merged.hbLevel?.let { "%.1f".format(Locale.US, it) } ?: candidate.rawHb,
                            displayTdStatus = formatTdSummary(merged.td1, merged.td2)
                        )
                    } else {
                        newCount++
                        ImportPreviewRow(
                            rowNumber = candidate.rowNumber,
                            status = PreviewRowStatus.NEW,
                            reason = "New mother record",
                            incomingRecord = rec,
                            finalRecord = rec,
                            matchedExistingId = null,
                            displayName = rec.name,
                            displayAncId = candidate.rawAncId,
                            displayVillage = rec.sc,
                            displayLmpEdd = candidate.rawLmpEdd,
                            displayHb = candidate.rawHb,
                            displayTdStatus = candidate.rawTdStatus
                        )
                    }
                }
                ImportMode.REPLACE -> {
                    val isMatching = matchedExisting != null
                    if (isMatching) updateCount++ else newCount++
                    ImportPreviewRow(
                        rowNumber = candidate.rowNumber,
                        status = if (isMatching) PreviewRowStatus.UPDATE else PreviewRowStatus.NEW,
                        reason = if (isMatching) "Overwrites existing record" else "New record in fresh register",
                        incomingRecord = rec,
                        finalRecord = rec,
                        matchedExistingId = matchedExisting?.id,
                        displayName = rec.name,
                        displayAncId = candidate.rawAncId,
                        displayVillage = rec.sc,
                        displayLmpEdd = candidate.rawLmpEdd,
                        displayHb = candidate.rawHb,
                        displayTdStatus = candidate.rawTdStatus
                    )
                }
            }
            allPreviewRows.add(row)
            actionableRows.add(row)
        }

        val incomingIdsSet = actionableRows.mapNotNull { it.finalRecord?.id }.map { normalizeId(it) }.toSet()
        val willOverwriteCount = if (mode == ImportMode.REPLACE) {
            existingRecords.count { normalizeId(it.id) !in incomingIdsSet || normalizeId(it.id) in incomingIdsSet }
        } else {
            0
        }

        return ImportPreviewPlan(
            sourceLabel = sourceLabel,
            sourceType = sourceType,
            mode = mode,
            totalRowsDetected = candidates.size,
            newCount = newCount,
            updateCount = updateCount,
            skippedCount = skippedRows.size,
            existingCountBefore = existingRecords.size,
            willOverwriteCount = willOverwriteCount,
            previewRows = allPreviewRows.take(10),
            actionableRows = actionableRows,
            skippedRows = skippedRows,
            isLiveNetworkFetch = isLiveNetworkFetch
        )
    }

    /**
     * Non-destructive smart merge:
     * Keeps existing `id`, preserves local `notes` (including PNC delivery tags!),
     * preserves completed ANC visits/dates, `"Yes"` lab screenings, given Td doses,
     * and recorded clinical vitals (`hbLevel`, BP, height, weight, gravida, para).
     */
    fun smartMergeRecord(
        existing: PregnantWomanRecord,
        incoming: PregnantWomanRecord
    ): PregnantWomanRecord {
        fun keepDoneOrIncoming(oldVal: String, newVal: String): String =
            if (oldVal.equals("Done", ignoreCase = true)) oldVal
            else newVal.ifBlank { oldVal }

        fun keepRecordedDate(oldVal: String, newVal: String): String {
            val oldValid = oldVal.isNotBlank() && !oldVal.equals("Not Done", ignoreCase = true) && oldVal != "-"
            val newValid = newVal.isNotBlank() && !newVal.equals("Not Done", ignoreCase = true) && newVal != "-"
            return when {
                oldValid -> oldVal
                newValid -> newVal
                else -> oldVal.ifBlank { "Not Done" }
            }
        }

        fun keepGivenTd(oldVal: String, newVal: String): String {
            val oldGiven = oldVal.isNotBlank() && !oldVal.equals("Not Given", ignoreCase = true) && oldVal != "-"
            val newGiven = newVal.isNotBlank() && !newVal.equals("Not Given", ignoreCase = true) && newVal != "-"
            return when {
                oldGiven -> oldVal
                newGiven -> newVal
                else -> oldVal.ifBlank { "Not Given" }
            }
        }

        fun keepYesOrIncoming(oldVal: String, newVal: String): String =
            if (oldVal.equals("Yes", ignoreCase = true)) "Yes"
            else newVal.ifBlank { oldVal }

        return existing.copy(
            name = incoming.name.ifBlank { existing.name },
            phc = incoming.phc.ifBlank { existing.phc },
            sc = incoming.sc.ifBlank { existing.sc },
            lmp = incoming.lmp.ifBlank { existing.lmp },
            edd = incoming.edd.ifBlank { existing.edd },
            mobile = incoming.mobile.ifBlank { existing.mobile },
            husbandMobile = if (incoming.husbandMobile.isNotBlank() && incoming.husbandMobile != "-") incoming.husbandMobile else existing.husbandMobile,
            moderateHb = existing.moderateHb.ifBlank { incoming.moderateHb },
            severeHb = existing.severeHb.ifBlank { incoming.severeHb },
            td1 = keepGivenTd(existing.td1, incoming.td1),
            td2 = keepGivenTd(existing.td2, incoming.td2),
            bgRhDone = keepYesOrIncoming(existing.bgRhDone, incoming.bgRhDone),
            rhVe = existing.rhVe.ifBlank { incoming.rhVe },
            hbsAgDone = keepYesOrIncoming(existing.hbsAgDone, incoming.hbsAgDone),
            hivDone = keepYesOrIncoming(existing.hivDone, incoming.hivDone),
            sickleDone = keepYesOrIncoming(existing.sickleDone, incoming.sickleDone),
            anc1Status = keepDoneOrIncoming(existing.anc1Status, incoming.anc1Status),
            anc2Status = keepDoneOrIncoming(existing.anc2Status, incoming.anc2Status),
            anc3Status = keepDoneOrIncoming(existing.anc3Status, incoming.anc3Status),
            anc4Status = keepDoneOrIncoming(existing.anc4Status, incoming.anc4Status),
            techoDate1 = keepRecordedDate(existing.techoDate1, incoming.techoDate1),
            techoDate2 = keepRecordedDate(existing.techoDate2, incoming.techoDate2),
            techoDate3 = keepRecordedDate(existing.techoDate3, incoming.techoDate3),
            techoDate4 = keepRecordedDate(existing.techoDate4, incoming.techoDate4),
            window1Start = incoming.window1Start.ifBlank { existing.window1Start },
            window1End = incoming.window1End.ifBlank { existing.window1End },
            window2Start = incoming.window2Start.ifBlank { existing.window2Start },
            window2End = incoming.window2End.ifBlank { existing.window2End },
            window3Start = incoming.window3Start.ifBlank { existing.window3Start },
            window3End = incoming.window3End.ifBlank { existing.window3End },
            window4Start = incoming.window4Start.ifBlank { existing.window4Start },
            window4End = incoming.window4End.ifBlank { existing.window4End },
            namoshreeApproved = keepYesOrIncoming(existing.namoshreeApproved, incoming.namoshreeApproved),
            age = if (incoming.age in 12..60 && existing.age <= 0) incoming.age else existing.age.takeIf { it > 0 } ?: incoming.age,
            // ALWAYS preserve existing local notes (including PNC delivery records & follow-up notes!)
            notes = when {
                existing.notes.isNotBlank() && incoming.notes.isNotBlank() && !existing.notes.contains(incoming.notes) ->
                    "${existing.notes.trim()} | ${incoming.notes.trim()}"
                existing.notes.isNotBlank() -> existing.notes
                else -> incoming.notes
            },
            hbLevel = existing.hbLevel ?: incoming.hbLevel,
            systolicBp = if (existing.systolicBp > 0) existing.systolicBp else incoming.systolicBp,
            diastolicBp = if (existing.diastolicBp > 0) existing.diastolicBp else incoming.diastolicBp,
            gravida = if (existing.gravida > 1) existing.gravida else maxOf(existing.gravida, incoming.gravida),
            para = if (existing.para > 0) existing.para else incoming.para,
            heightCm = if (existing.heightCm > 0.0) existing.heightCm else incoming.heightCm,
            weightKg = if (existing.weightKg > 0.0) existing.weightKg else incoming.weightKg
        )
    }

    private fun findMatchingExistingRecord(
        incoming: PregnantWomanRecord,
        byNormalizedId: Map<String, PregnantWomanRecord>,
        byNamePhone: Map<String, PregnantWomanRecord>,
        byFullName: Map<String, PregnantWomanRecord>
    ): PregnantWomanRecord? {
        val normId = normalizeId(incoming.id)
        if (normId.isNotEmpty() && !normId.startsWith("IMP_")) {
            byNormalizedId[normId]?.let { return it }
        }
        val npKey = buildNamePhoneKey(incoming.name, incoming.mobile)
        if (npKey != null) {
            byNamePhone[npKey]?.let { return it }
        }
        val fullNameKey = normalizeName(incoming.name)
        if (fullNameKey.split(" ").size >= 2) {
            byFullName[fullNameKey]?.let { return it }
        }
        return null
    }

    private fun buildColumnMapFromHeaders(rawHeaders: List<String>): ColumnMap {
        val headers = rawHeaders.map { it.trim().lowercase(Locale.ROOT) }
        fun findFirst(vararg matchers: (String) -> Boolean): Int {
            for (matcher in matchers) {
                val idx = headers.indexOfFirst(matcher)
                if (idx >= 0) return idx
            }
            return -1
        }
        fun findAll(matcher: (String) -> Boolean): List<Int> =
            headers.mapIndexedNotNull { idx, h -> if (matcher(h)) idx else null }

        val ancCols = findAll { it == "anc 1" || it == "anc1" }
        val anc2Cols = findAll { it == "anc 2" || it == "anc2" }
        val anc3Cols = findAll { it == "anc 3" || it == "anc3" }
        val anc4Cols = findAll { it == "anc 4" || it == "anc4" }

        return ColumnMap(
            id = findFirst({ it == "id" || it == "anc id" || it == "anc_id" || it == "beneficiary id" || it == "mother id" }),
            name = findFirst({ it == "name" || it == "mother name" || it == "beneficiary name" }, { it.contains("name") && !it.contains("husband") && !it.contains("village") && !it.contains("asha") }),
            phc = findFirst({ it == "phc" || it.contains("phc") }),
            sc = findFirst({ it == "sc" || it == "village" || it == "faliya" || it.contains("village") || it.contains("faliya") || it.contains("sub-centre") || it.contains("subcentre") }),
            lmp = findFirst({ it == "lmp" || it.startsWith("lmp") }),
            edd = findFirst({ it == "edd" || it.startsWith("edd") }),
            mobile = findFirst({ it == "mobile" || it == "phone" || it == "contact" }, { (it.contains("mobile") || it.contains("phone")) && !it.contains("husband") }),
            husbandMobile = findFirst({ it.contains("husband") && (it.contains("mobile") || it.contains("phone")) }),
            moderateHb = findFirst({ it.contains("moderate hb") || it.contains("7 to 9.9") }),
            severeHb = findFirst({ it.contains("severe hb") || it.contains("<7") }),
            hbLevel = findFirst({ it == "hb" || it == "hb level" || it == "hemoglobin" || it == "haemoglobin" }),
            td1 = findFirst({ it == "td1" || it == "td-1" || it == "td 1" || it == "tt1" }),
            td2 = findFirst({ it == "td2/b" || it == "td2" || it == "td-2" || it == "td 2" || it == "tt2" || it.contains("td2") }),
            bgRh = findFirst({ it.contains("bgrh") || it.contains("blood group") }),
            rhVe = findFirst({ it == "rh-ve" || it == "rh -ve" || it.contains("rh negative") }),
            hbsAg = findFirst({ it.contains("hbsag") }),
            hiv = findFirst({ it.contains("hiv") }),
            sickle = findFirst({ it.contains("sickle") }),
            anc1Status = ancCols.getOrNull(0) ?: -1,
            anc2Status = anc2Cols.getOrNull(0) ?: -1,
            anc3Status = anc3Cols.getOrNull(0) ?: -1,
            anc4Status = anc4Cols.getOrNull(0) ?: -1,
            techo1 = ancCols.getOrNull(1) ?: -1,
            techo2 = anc2Cols.getOrNull(1) ?: -1,
            techo3 = anc3Cols.getOrNull(1) ?: -1,
            techo4 = anc4Cols.getOrNull(1) ?: -1,
            w1Start = ancCols.getOrNull(2) ?: -1,
            w1End = ancCols.getOrNull(3) ?: -1,
            w2Start = anc2Cols.getOrNull(2) ?: -1,
            w2End = anc2Cols.getOrNull(3) ?: -1,
            w3Start = anc3Cols.getOrNull(2) ?: -1,
            w3End = anc3Cols.getOrNull(3) ?: -1,
            w4Start = anc4Cols.getOrNull(2) ?: -1,
            w4End = anc4Cols.getOrNull(3) ?: -1,
            namoshree = findFirst({ it.contains("namoshree") }),
            age = findFirst({ it == "age" || it.contains("age") }),
            notes = findFirst({ it == "notes" || it == "remarks" || it == "note" })
        )
    }

    private fun getCol(cols: List<String>, index: Int): String =
        if (index in cols.indices) cols[index].trim() else ""

    internal fun normalizeId(id: String): String =
        id.trim().uppercase(Locale.ROOT).replace(Regex("\\s+"), "")

    internal fun normalizeName(name: String): String =
        name.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

    internal fun normalizePhone(phone: String): String =
        phone.filter { it.isDigit() }.takeLast(10)

    private fun buildNamePhoneKey(name: String, phone: String): String? {
        val n = normalizeName(name)
        val p = normalizePhone(phone)
        return if (n.isNotEmpty() && p.length >= 10) "$n|$p" else null
    }

    private fun generateFallbackAncId(name: String, phone: String, rowNumber: Int): String {
        val phoneTail = normalizePhone(phone).takeLast(6)
        val hash = (normalizeName(name).hashCode() and 0xFFFF).toString(36).uppercase(Locale.ROOT)
        return if (phoneTail.isNotEmpty()) "IMP_${phoneTail}_$hash" else "IMP_R${rowNumber}_$hash"
    }

    private fun extractNumericHb(raw: String): Double? {
        if (raw.isBlank() || raw.equals("Yes", true) || raw.equals("No", true) || raw == "-") return null
        val match = Regex("\\d+(\\.\\d+)?").find(raw)
        val v = match?.value?.toDoubleOrNull() ?: return null
        return if (v in 2.0..18.0) v else null
    }

    private fun formatTdSummary(td1: String, td2: String): String {
        val t1Done = td1.isNotBlank() && !td1.equals("Not Given", true) && td1 != "-"
        val t2Done = td2.isNotBlank() && !td2.equals("Not Given", true) && td2 != "-"
        return when {
            t1Done && t2Done -> "TD1 ✓, TD2 ✓"
            t1Done -> "TD1 ✓, TD2 •"
            t2Done -> "TD2/B ✓"
            else -> "Pending"
        }
    }
}
