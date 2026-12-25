package com.gp.ancshield.domain

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.ui.components.VillageAshaFilterHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

enum class CaseSheetExportMode {
    COMBINED_SINGLE_PDF,
    SEPARATE_PER_MOTHER
}

data class CaseSheetGenerationProgress(
    val currentMotherIndex: Int,
    val totalMothers: Int,
    val currentMotherName: String,
    val statusText: String
) {
    val progressFraction: Float
        get() = if (totalMothers <= 0) 0f else (currentMotherIndex.toFloat() / totalMothers.toFloat()).coerceIn(0f, 1f)
}

data class GeneratedCaseSheetFile(
    val fileName: String,
    val savedLocationDisplay: String,
    val cacheFile: File?,
    val downloadsUri: Uri?,
    val motherName: String,
    val ancId: String,
    val pageCount: Int,
    val photoCount: Int
)

data class CaseSheetGenerationResult(
    val mode: CaseSheetExportMode,
    val files: List<GeneratedCaseSheetFile>,
    val totalMothers: Int,
    val totalPhotosEmbedded: Int,
    val totalPages: Int
)

data class FloatRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

data class ExtractedExtraClinicalFields(
    val husbandName: String,
    val village: String,
    val ashaWorker: String,
    val pmmvyStatus: String,
    val urineAlbumin: String,
    val urineSugar: String,
    val vdrlStatus: String,
    val gdmOgttStatus: String,
    val tdBooster: String,
    val cleanNotes: String,
    val registrationDate: String
)

/**
 * Generates clean, NQAS-ready A4 ANC Case-Sheet PDF dossiers (single mother or multi-select batch)
 * containing Profile, Risk Summary, Clinical & Lab Profile, TD & ANC Visits Table, and a 2-column
 * aspect-ratio-preserving Proof & Lab Photo grid that never stretches or splits across pages.
 */
object AncCaseSheetPdfGenerator {

    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 28f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)
    private const val FOOTER_HEIGHT = 44f
    private const val CONTENT_BOTTOM = PAGE_HEIGHT - FOOTER_HEIGHT - 8f

    // Photo grid geometry (fixed balanced cards — guaranteed never to split across pages)
    const val PHOTOS_PER_ROW = 2
    const val PHOTO_GAP = 10f
    const val PHOTO_CARD_HEIGHT = 212f
    const val PHOTOS_PER_CONTINUATION_PAGE = 6 // 3 rows × 2 cols

    private val TEAL_DARK = 0xFF0F766E.toInt()
    private val TEAL_MID = 0xFF0D9488.toInt()
    private val TEAL_SOFT = 0xFFE6F4F1.toInt()
    private val TEAL_BORDER = 0xFF99F6E4.toInt()
    private val ROSE_DARK = 0xFFBE123C.toInt()
    private val ROSE_SOFT = 0xFFFFF1F2.toInt()
    private val ROSE_BORDER = 0xFFFECDD3.toInt()
    private val AMBER_DARK = 0xFFB45309.toInt()
    private val AMBER_SOFT = 0xFFFFFBEB.toInt()
    private val AMBER_BORDER = 0xFFFDE68A.toInt()
    private val EMERALD_DARK = 0xFF15803D.toInt()
    private val EMERALD_SOFT = 0xFFECFDF5.toInt()
    private val EMERALD_BORDER = 0xFFA7F3D0.toInt()
    private val SLATE_900 = 0xFF0F172A.toInt()
    private val SLATE_700 = 0xFF334155.toInt()
    private val SLATE_500 = 0xFF64748B.toInt()
    private val SLATE_200 = 0xFFE2E8F0.toInt()
    private val SLATE_100 = 0xFFF1F5F9.toInt()
    private val SLATE_50 = 0xFFF8FAFC.toInt()

    private val URINE_ALB_REGEX = Regex("""(?:urine\s*alb(?:umin)?|albumin)\s*[:=\-]\s*([^,;\n|\]]+)""", RegexOption.IGNORE_CASE)
    private val URINE_SUG_REGEX = Regex("""(?:urine\s*sug(?:ar)?|sugar)\s*[:=\-]\s*([^,;\n|\]]+)""", RegexOption.IGNORE_CASE)
    private val VDRL_REGEX = Regex("""(?:vdrl|syphilis|rpr)\s*[:=\-]\s*([^,;\n|\]]+)""", RegexOption.IGNORE_CASE)
    private val GDM_REGEX = Regex("""(?:gdm|ogtt|dip)\s*[:=\-]\s*([^,;\n|\]]+)""", RegexOption.IGNORE_CASE)
    private val TD_BOOSTER_REGEX = Regex("""(?:td[\s\-]*booster|booster)\s*[:=\-]\s*([^,;\n|\]]+)""", RegexOption.IGNORE_CASE)
    private val REG_DATE_REGEX = Regex("""(?:reg(?:istration)?\s*date|registered)\s*[:=\-]\s*([^,;\n|\]]+)""", RegexOption.IGNORE_CASE)

    /**
     * Produces a safe, deterministic filename such as `ANC_Hansaben_Vasava_A144085013N.pdf`.
     */
    fun buildIndividualFileName(name: String, ancId: String): String {
        val safeName = name.trim()
            .replace(Regex("""[\\/:*?"<>|\r\n\t]+"""), "")
            .replace(Regex("""\s+"""), "_")
            .take(40)
            .ifBlank { "Mother" }
        val safeId = ancId.trim()
            .replace(Regex("""[^a-zA-Z0-9_-]"""), "_")
            .take(24)
            .ifBlank { "ID" }
        return "ANC_${safeName}_${safeId}.pdf"
    }

    fun buildCombinedFileName(count: Int, dateLabel: String = fileDateStamp()): String {
        return "ANC_CaseSheets_${count}_Mothers_${dateLabel}.pdf"
    }

    private fun fileDateStamp(): String {
        return SimpleDateFormat("ddMMMyyyy", Locale.US).format(Date())
    }

    /**
     * Computes an aspect-ratio-preserving destination rectangle (`object-contain`) centered inside
     * [bounds] so proof photos never stretch, crop, or overlap labels.
     */
    fun computeContainRect(
        srcWidth: Int,
        srcHeight: Int,
        bounds: FloatRect
    ): FloatRect {
        if (srcWidth <= 0 || srcHeight <= 0 || bounds.width <= 0f || bounds.height <= 0f) {
            return bounds
        }
        val scale = min(bounds.width / srcWidth.toFloat(), bounds.height / srcHeight.toFloat())
        val drawW = srcWidth * scale
        val drawH = srcHeight * scale
        val left = bounds.left + (bounds.width - drawW) / 2f
        val top = bounds.top + (bounds.height - drawH) / 2f
        return FloatRect(left, top, left + drawW, top + drawH)
    }

    /**
     * Classifies Hemoglobin level per MoHFW / NHM guidelines.
     */
    fun classifyAnemia(woman: CalculatedWomanData): String {
        val hb = woman.hbLevel
        return when {
            woman.severeHb.isNotBlank() && woman.severeHb != "-" -> "Severe Anemia (<7 g/dL)"
            hb != null && hb < 7.0 -> "Severe Anemia (<7 g/dL)"
            hb != null && hb < 10.0 -> "Moderate Anemia (7–9.9)"
            hb != null && hb < 11.0 -> "Mild Anemia (10–10.9)"
            hb != null && hb >= 11.0 -> "Normal (≥11 g/dL)"
            woman.moderateHb.isNotBlank() && woman.moderateHb != "-" -> "Moderate Anemia"
            else -> "Not Recorded"
        }
    }

    /**
     * Deterministic page-count calculation for a single mother dossier so `Page X of Y` footers
     * are strictly accurate without needing a second overlay pass.
     *
     * Page 1 holds Sections 1–4. Section 5 (Proof Photos) starts cleanly on Page 2 when 1+ photos exist,
     * so no photo card ever overlaps clinical tables or splits across page breaks.
     */
    fun calculateMotherPageCount(photoCount: Int): Int {
        if (photoCount <= 0) return 1
        val photoPages = ceil(photoCount.toDouble() / PHOTOS_PER_CONTINUATION_PAGE.toDouble()).toInt()
        return 1 + max(1, photoPages)
    }

    fun calculateTotalPages(photoCountsPerMother: List<Int>): Int {
        return photoCountsPerMother.sumOf { calculateMotherPageCount(it) }
    }

    fun extractExtraClinicalFields(woman: CalculatedWomanData): ExtractedExtraClinicalFields {
        val notes = woman.notes
        val nameParts = woman.name.trim().split(Regex("""\s+"""))
        val husbandName = when {
            nameParts.size >= 3 -> nameParts[1]
            nameParts.size == 2 -> nameParts[1]
            else -> "—"
        }
        val subVillage = SubVillageAndPmmvyManager.extractSubVillage(woman.record)
            .ifBlank { VillageAshaFilterHelper.extractVillage(woman) }
            .ifBlank { woman.sc.ifBlank { AamProfileContext.displayShortCentreName("AAM") } }
        val asha = VillageAshaFilterHelper.extractAshaName(woman) ?: "—"
        val pmmvy = when {
            !SubVillageAndPmmvyManager.isPmmvyStatusRecorded(woman.record) -> "Not Recorded"
            SubVillageAndPmmvyManager.isPmmvyDone(woman.record) -> "Done (પૂર્ણ)"
            else -> "Not Done (બાકી)"
        }
        val regDate = REG_DATE_REGEX.find(notes)?.groupValues?.get(1)?.trim()
            ?: if (woman.localUpdatedAt > 0L) {
                SimpleDateFormat("dd-MMM-yyyy", Locale.US).format(Date(woman.localUpdatedAt))
            } else {
                "—"
            }

        return ExtractedExtraClinicalFields(
            husbandName = husbandName,
            village = subVillage,
            ashaWorker = asha,
            pmmvyStatus = pmmvy,
            urineAlbumin = URINE_ALB_REGEX.find(notes)?.groupValues?.get(1)?.trim() ?: "—",
            urineSugar = URINE_SUG_REGEX.find(notes)?.groupValues?.get(1)?.trim() ?: "—",
            vdrlStatus = VDRL_REGEX.find(notes)?.groupValues?.get(1)?.trim() ?: "Pending / As per MCP",
            gdmOgttStatus = GDM_REGEX.find(notes)?.groupValues?.get(1)?.trim() ?: "Pending / As per MCP",
            tdBooster = TD_BOOSTER_REGEX.find(notes)?.groupValues?.get(1)?.trim() ?: "N/A / Not Given",
            cleanNotes = SubVillageAndPmmvyManager.stripStructuredTagsForEditor(notes).trim(),
            registrationDate = regDate
        )
    }

    /**
     * Generates either a single combined multi-page PDF or separate per-mother PDFs on [Dispatchers.IO],
     * reporting smooth live progress after each mother so the mobile UI never appears frozen.
     */
    suspend fun generateCaseSheetPdfs(
        context: Context,
        mothers: List<CalculatedWomanData>,
        proofsByAncId: Map<String, List<AncProofEntity>>,
        mode: CaseSheetExportMode,
        headerConfig: PdfHeaderConfig = PdfHeaderConfigStore.load(context),
        onProgress: (CaseSheetGenerationProgress) -> Unit = {}
    ): CaseSheetGenerationResult = withContext(Dispatchers.IO) {
        val printDateStr = SimpleDateFormat("dd-MMM-yyyy • hh:mm a", Locale.US).format(Date())
        val effectiveMode = if (mothers.size <= 1) CaseSheetExportMode.COMBINED_SINGLE_PDF else mode

        val photoCountsPerMother = mothers.map { m -> (proofsByAncId[m.id] ?: emptyList()).size }
        val totalCombinedPages = calculateTotalPages(photoCountsPerMother)
        var totalPhotosEmbedded = 0

        if (effectiveMode == CaseSheetExportMode.COMBINED_SINGLE_PDF) {
            val doc = PdfDocument()
            var globalPageNumber = 0
            try {
                mothers.forEachIndexed { idx, woman ->
                    onProgress(
                        CaseSheetGenerationProgress(
                            currentMotherIndex = idx,
                            totalMothers = mothers.size,
                            currentMotherName = woman.name,
                            statusText = "Generating PDF for ${idx + 1} / ${mothers.size}..."
                        )
                    )
                    val proofs = (proofsByAncId[woman.id] ?: emptyList())
                        .sortedBy { it.capturedTimestamp }
                    val drawnResult = drawMotherDossierPages(
                        doc = doc,
                        woman = woman,
                        proofs = proofs,
                        headerConfig = headerConfig,
                        printDateStr = printDateStr,
                        startingPageNumber = globalPageNumber + 1,
                        totalPages = totalCombinedPages
                    )
                    globalPageNumber += drawnResult.pagesDrawn
                    totalPhotosEmbedded += drawnResult.photosEmbedded
                }

                val fileName = if (mothers.size == 1) {
                    buildIndividualFileName(mothers.first().name, mothers.first().id)
                } else {
                    buildCombinedFileName(mothers.size)
                }
                val saved = persistPdfDocument(context, doc, fileName)
                onProgress(
                    CaseSheetGenerationProgress(
                        currentMotherIndex = mothers.size,
                        totalMothers = mothers.size,
                        currentMotherName = "",
                        statusText = "Finalizing PDF dossier..."
                    )
                )
                return@withContext CaseSheetGenerationResult(
                    mode = effectiveMode,
                    files = listOf(
                        GeneratedCaseSheetFile(
                            fileName = saved.fileName,
                            savedLocationDisplay = saved.savedLocationDisplay,
                            cacheFile = saved.cacheFile,
                            downloadsUri = saved.downloadsUri,
                            motherName = if (mothers.size == 1) mothers.first().name else "${mothers.size} Mothers Combined",
                            ancId = if (mothers.size == 1) mothers.first().id else "BATCH_${mothers.size}",
                            pageCount = globalPageNumber,
                            photoCount = totalPhotosEmbedded
                        )
                    ),
                    totalMothers = mothers.size,
                    totalPhotosEmbedded = totalPhotosEmbedded,
                    totalPages = globalPageNumber
                )
            } finally {
                doc.close()
            }
        } else {
            val generatedFiles = mutableListOf<GeneratedCaseSheetFile>()
            var totalPagesSum = 0
            mothers.forEachIndexed { idx, woman ->
                onProgress(
                    CaseSheetGenerationProgress(
                        currentMotherIndex = idx,
                        totalMothers = mothers.size,
                        currentMotherName = woman.name,
                        statusText = "Generating PDF for ${idx + 1} / ${mothers.size}..."
                    )
                )
                val proofs = (proofsByAncId[woman.id] ?: emptyList())
                    .sortedBy { it.capturedTimestamp }
                val motherTotalPages = calculateMotherPageCount(proofs.size)
                val doc = PdfDocument()
                try {
                    val drawn = drawMotherDossierPages(
                        doc = doc,
                        woman = woman,
                        proofs = proofs,
                        headerConfig = headerConfig,
                        printDateStr = printDateStr,
                        startingPageNumber = 1,
                        totalPages = motherTotalPages
                    )
                    val fileName = buildIndividualFileName(woman.name, woman.id)
                    val saved = persistPdfDocument(context, doc, fileName)
                    totalPagesSum += drawn.pagesDrawn
                    totalPhotosEmbedded += drawn.photosEmbedded
                    generatedFiles.add(
                        GeneratedCaseSheetFile(
                            fileName = saved.fileName,
                            savedLocationDisplay = saved.savedLocationDisplay,
                            cacheFile = saved.cacheFile,
                            downloadsUri = saved.downloadsUri,
                            motherName = woman.name,
                            ancId = woman.id,
                            pageCount = drawn.pagesDrawn,
                            photoCount = drawn.photosEmbedded
                        )
                    )
                } finally {
                    doc.close()
                }
            }
            onProgress(
                CaseSheetGenerationProgress(
                    currentMotherIndex = mothers.size,
                    totalMothers = mothers.size,
                    currentMotherName = "",
                    statusText = "All ${mothers.size} PDFs saved!"
                )
            )
            return@withContext CaseSheetGenerationResult(
                mode = effectiveMode,
                files = generatedFiles,
                totalMothers = mothers.size,
                totalPhotosEmbedded = totalPhotosEmbedded,
                totalPages = totalPagesSum
            )
        }
    }

    private data class MotherDrawResult(val pagesDrawn: Int, val photosEmbedded: Int)

    private fun drawMotherDossierPages(
        doc: PdfDocument,
        woman: CalculatedWomanData,
        proofs: List<AncProofEntity>,
        headerConfig: PdfHeaderConfig,
        printDateStr: String,
        startingPageNumber: Int,
        totalPages: Int
    ): MotherDrawResult {
        val extra = extractExtraClinicalFields(woman)
        val delivery = PncDeliveryManager.extractDeliveryDetails(woman.record)
        var currentPageNum = startingPageNumber
        var pagesDrawn = 0
        var photosEmbedded = 0

        // -------- PAGE 1: Complete Clinical Dossier (Sections 1–4) --------
        val pageInfo1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNum).create()
        val page1 = doc.startPage(pageInfo1)
        val c = page1.canvas
        c.drawColor(AndroidColor.WHITE)

        var y = drawDossierHeaderBanner(c, woman, headerConfig)
        y += 8f

        // Section 1 — Mother Profile
        y = drawSectionHeader(c, y, "SECTION 1", "Mother Profile (માતાની ઓળખ અને વિગતો)", TEAL_DARK)
        y = drawMotherProfileCard(c, y, woman, extra)
        y += 8f

        // Section 2 — Pregnancy & Risk Summary
        val riskAccent = when {
            woman.isCriticalHb || woman.isHighRisk -> ROSE_DARK
            woman.isModerateRisk -> AMBER_DARK
            else -> EMERALD_DARK
        }
        y = drawSectionHeader(c, y, "SECTION 2", "Pregnancy & Risk Summary (ગર્ભાવસ્થા અને જોખમ સ્થિતિ)", riskAccent)
        y = drawRiskSummaryCard(c, y, woman, delivery)
        y += 8f

        // Section 3 — Clinical & Lab Profile
        y = drawSectionHeader(c, y, "SECTION 3", "Clinical & Lab Profile (ક્લિનિકલ અને લેબ રિપોર્ટ)", TEAL_DARK)
        y = drawClinicalLabCard(c, y, woman, extra)
        y += 8f

        // Section 4 — TD Immunization & ANC Visits Table
        y = drawSectionHeader(c, y, "SECTION 4", "TD Immunization & ANC Visits (રસીકરણ અને મુલાકાતો)", TEAL_DARK)
        y = drawTdAndAncVisitsTable(c, y, woman, extra)
        y += 8f

        // Compact notes / proof summary strip on Page 1
        drawNotesAndPhotoStatusFooterStrip(c, y, extra.cleanNotes, proofs.size)

        drawDossierFooter(c, headerConfig, printDateStr, currentPageNum, totalPages)
        doc.finishPage(page1)
        pagesDrawn++
        currentPageNum++

        // -------- PAGE 2+: Section 5 — Uploaded Visit Proof & Lab Photos (2-col grid) --------
        if (proofs.isNotEmpty()) {
            val dateFmt = SimpleDateFormat("dd-MMM-yyyy", Locale.US)
            val chunks = proofs.chunked(PHOTOS_PER_CONTINUATION_PAGE)
            chunks.forEachIndexed { chunkIdx, pageProofs ->
                val photoPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPageNum).create()
                val photoPage = doc.startPage(photoPageInfo)
                val pc = photoPage.canvas
                pc.drawColor(AndroidColor.WHITE)

                var py = drawContinuationHeaderBanner(
                    pc,
                    woman = woman,
                    headerConfig = headerConfig,
                    photoRangeLabel = "Photos ${chunkIdx * PHOTOS_PER_CONTINUATION_PAGE + 1}–${chunkIdx * PHOTOS_PER_CONTINUATION_PAGE + pageProofs.size} of ${proofs.size}"
                )
                py += 10f
                py = drawSectionHeader(
                    pc,
                    py,
                    "SECTION 5",
                    "Uploaded Visit Proof & Lab Photos (પ્રૂફ અને લેબ ફોટા)",
                    TEAL_DARK
                )
                py += 4f

                val cardWidth = (CONTENT_WIDTH - PHOTO_GAP) / 2f
                val rows = pageProofs.chunked(PHOTOS_PER_ROW)
                rows.forEach { rowProofs ->
                    rowProofs.forEachIndexed { colIdx, proof ->
                        val cardLeft = MARGIN_X + colIdx * (cardWidth + PHOTO_GAP)
                        val cardRect = RectF(cardLeft, py, cardLeft + cardWidth, py + PHOTO_CARD_HEIGHT)
                        val embedded = drawProofPhotoCard(pc, cardRect, proof, dateFmt)
                        if (embedded) photosEmbedded++
                    }
                    py += PHOTO_CARD_HEIGHT + 10f
                }

                drawDossierFooter(pc, headerConfig, printDateStr, currentPageNum, totalPages)
                doc.finishPage(photoPage)
                pagesDrawn++
                currentPageNum++
            }
        }

        return MotherDrawResult(pagesDrawn = pagesDrawn, photosEmbedded = photosEmbedded)
    }

    private fun drawDossierHeaderBanner(
        c: Canvas,
        woman: CalculatedWomanData,
        headerConfig: PdfHeaderConfig
    ): Float {
        val bannerHeight = 76f
        val rect = RectF(0f, 0f, PAGE_WIDTH.toFloat(), bannerHeight)
        val c1 = if (woman.isCriticalHb) ROSE_DARK else TEAL_DARK
        val c2 = if (woman.isCriticalHb) 0xFFDC2626.toInt() else TEAL_MID
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, PAGE_WIDTH.toFloat(), bannerHeight, c1, c2, Shader.TileMode.CLAMP)
        }
        c.drawRect(rect, bgPaint)

        // Accent badge pill top-right
        val badgeText = if (woman.isCriticalHb) "CRITICAL Hb CASE SHEET" else "NQAS ANC CASE SHEET"
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            alpha = 48
        }
        val badgeW = 132f
        val badgeRect = RectF(PAGE_WIDTH - MARGIN_X - badgeW, 14f, PAGE_WIDTH - MARGIN_X, 32f)
        c.drawRoundRect(badgeRect, 9f, 9f, badgePaint)
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 8.2f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(badgeText, badgeRect.centerX(), badgeRect.centerY() + 3f, badgeTextPaint)

        // Sub-centre title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(truncateText(headerConfig.safeSubCentreName, titlePaint, CONTENT_WIDTH - badgeW - 12f), MARGIN_X, 28f, titlePaint)

        // Mother headline
        val motherPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 16.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(truncateText(woman.name, motherPaint, CONTENT_WIDTH - 10f), MARGIN_X, 50f, motherPaint)

        // Subtitle metadata line
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE2E8F0.toInt()
            textSize = 8.6f
        }
        val subInfo = buildString {
            append("ANC ID: ${woman.id}  •  CHO: ${headerConfig.safeChoName}")
            if (headerConfig.showAnmName && headerConfig.anmName.isNotBlank()) {
                append("  •  ANM: ${headerConfig.anmName.trim()}")
            }
            append("  •  ${headerConfig.safeReportMonthYear}")
        }
        c.drawText(truncateText(subInfo, subPaint, CONTENT_WIDTH), MARGIN_X, 66f, subPaint)

        return bannerHeight
    }

    private fun drawContinuationHeaderBanner(
        c: Canvas,
        woman: CalculatedWomanData,
        headerConfig: PdfHeaderConfig,
        photoRangeLabel: String
    ): Float {
        val h = 48f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEAL_DARK
        }
        c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), h, bgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(
            truncateText("${woman.name}  •  ID: ${woman.id}", titlePaint, CONTENT_WIDTH - 135f),
            MARGIN_X,
            21f,
            titlePaint
        )

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFCCFBF1.toInt()
            textSize = 8.5f
        }
        c.drawText(
            truncateText("${headerConfig.safeSubCentreName}  •  ${headerConfig.safeReportMonthYear}", subPaint, CONTENT_WIDTH - 135f),
            MARGIN_X,
            36f,
            subPaint
        )

        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 8.8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        c.drawText(photoRangeLabel, PAGE_WIDTH - MARGIN_X, 29f, rightPaint)
        return h
    }

    private fun drawSectionHeader(
        c: Canvas,
        y: Float,
        badge: String,
        title: String,
        accentColor: Int
    ): Float {
        val badgeW = 54f
        val badgeRect = RectF(MARGIN_X, y, MARGIN_X + badgeW, y + 15f)
        c.drawRoundRect(
            badgeRect,
            4f,
            4f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        )
        c.drawText(
            badge,
            badgeRect.centerX(),
            badgeRect.centerY() + 2.8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 7.4f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
        )
        c.drawText(
            title,
            MARGIN_X + badgeW + 7f,
            y + 11f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_900
                textSize = 10.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )
        c.drawLine(
            MARGIN_X,
            y + 18f,
            PAGE_WIDTH - MARGIN_X,
            y + 18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                strokeWidth = 1.1f
            }
        )
        return y + 23f
    }

    private fun drawMotherProfileCard(
        c: Canvas,
        startY: Float,
        woman: CalculatedWomanData,
        extra: ExtractedExtraClinicalFields
    ): Float {
        val cardH = 88f
        val cardRect = RectF(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + cardH)
        drawRoundedCardBox(c, cardRect, SLATE_50, SLATE_200)

        val rows = listOf(
            listOf(
                "Full Name" to woman.name,
                "Husband Name" to extra.husbandName,
                "ANC ID" to woman.id
            ),
            listOf(
                "Sub-Village / Faliya" to extra.village,
                "Phone Number" to woman.mobile.ifBlank { "—" } +
                    (if (woman.husbandMobile.isNotBlank() && woman.husbandMobile != "-") " / ${woman.husbandMobile}" else ""),
                "Age / G-P" to "${woman.age} yrs  •  G${woman.gravida}P${woman.para}"
            ),
            listOf(
                "ASHA Worker" to extra.ashaWorker,
                "PMMVY Form" to extra.pmmvyStatus,
                "Reg / Updated Date" to extra.registrationDate
            )
        )

        val colW = (CONTENT_WIDTH - 20f) / 3f
        var ry = startY + 8f
        rows.forEachIndexed { rIdx, cols ->
            cols.forEachIndexed { cIdx, (label, value) ->
                val lx = MARGIN_X + 10f + cIdx * colW
                drawKeyValueCell(c, lx, ry, colW - 8f, label, value, boldValue = (rIdx == 0 && cIdx != 1))
            }
            ry += 26f
            if (rIdx < rows.lastIndex) {
                c.drawLine(
                    MARGIN_X + 8f,
                    ry - 4f,
                    PAGE_WIDTH - MARGIN_X - 8f,
                    ry - 4f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = SLATE_200
                        strokeWidth = 0.6f
                    }
                )
            }
        }
        return startY + cardH
    }

    private fun drawRiskSummaryCard(
        c: Canvas,
        startY: Float,
        woman: CalculatedWomanData,
        delivery: DeliveryDetails
    ): Float {
        val isHigh = woman.isHighRisk || woman.isCriticalHb
        val isMod = woman.isModerateRisk && !isHigh
        val bg = when {
            isHigh -> ROSE_SOFT
            isMod -> AMBER_SOFT
            else -> EMERALD_SOFT
        }
        val border = when {
            isHigh -> ROSE_BORDER
            isMod -> AMBER_BORDER
            else -> EMERALD_BORDER
        }
        val badgeBg = when {
            isHigh -> ROSE_DARK
            isMod -> AMBER_DARK
            else -> EMERALD_DARK
        }
        val badgeLabel = when {
            woman.isCriticalHb -> "CRITICAL HRP • Hb < 7"
            woman.isHighRisk -> "HIGH RISK (HRP)"
            isMod -> "MODERATE RISK"
            else -> "NORMAL / LOW RISK"
        }

        val reasonsText = if (woman.highRiskReasons.isNotEmpty()) {
            woman.highRiskReasons.joinToString("  •  ")
        } else {
            "No major high-risk factors recorded."
        }
        val referralStatus = when {
            delivery.isDelivered -> "Delivered (PNC) on ${delivery.deliveryDate} • ${delivery.deliveryPlace} (${delivery.deliveryType})"
            woman.isCriticalHb -> "URGENT FRU / CHC Referral Recommended (Severe Anemia)"
            woman.isHighRisk -> "Monitor Closely • PHC / MO Referral Evaluation"
            woman.isOverdueEdd -> "Overdue EDD (>40 weeks) • Immediate MO Assessment"
            else -> "Routine Sub-Centre ANC Follow-Up"
        }

        val cardH = 82f
        val cardRect = RectF(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + cardH)
        drawRoundedCardBox(c, cardRect, bg, border)

        // Top 4 key values + Risk pill
        val colW = (CONTENT_WIDTH - 134f) / 3f
        drawKeyValueCell(c, MARGIN_X + 10f, startY + 8f, colW - 6f, "LMP Date", woman.lmp.ifBlank { "—" }, true)
        drawKeyValueCell(c, MARGIN_X + 10f + colW, startY + 8f, colW - 6f, "EDD (Expected Delivery)", woman.edd.ifBlank { "—" }, true)
        drawKeyValueCell(c, MARGIN_X + 10f + colW * 2, startY + 8f, colW - 6f, "Gestational Age", "${woman.gestationalAgeText} (T${woman.trimester})", true)

        val pillRect = RectF(PAGE_WIDTH - MARGIN_X - 118f, startY + 10f, PAGE_WIDTH - MARGIN_X - 10f, startY + 30f)
        c.drawRoundRect(pillRect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeBg })
        c.drawText(
            truncateText(badgeLabel, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }, pillRect.width() - 8f),
            pillRect.centerX(),
            pillRect.centerY() + 2.8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
        )

        c.drawLine(
            MARGIN_X + 8f,
            startY + 38f,
            PAGE_WIDTH - MARGIN_X - 8f,
            startY + 38f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = border
                strokeWidth = 0.7f
            }
        )

        drawKeyValueCell(c, MARGIN_X + 10f, startY + 43f, CONTENT_WIDTH - 20f, "Risk Factors", reasonsText, isHigh)
        drawKeyValueCell(c, MARGIN_X + 10f, startY + 62f, CONTENT_WIDTH - 20f, "Referral / Delivery Status", referralStatus, true)

        return startY + cardH
    }

    private fun drawClinicalLabCard(
        c: Canvas,
        startY: Float,
        woman: CalculatedWomanData,
        extra: ExtractedExtraClinicalFields
    ): Float {
        val cardH = 110f
        val cardRect = RectF(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + cardH)
        drawRoundedCardBox(c, cardRect, AndroidColor.WHITE, SLATE_200)

        val hbValue = when {
            woman.hbLevel != null -> "${woman.hbLevel} g/dL"
            woman.severeHb.isNotBlank() && woman.severeHb != "-" -> "${woman.severeHb} g/dL"
            woman.moderateHb.isNotBlank() && woman.moderateHb != "-" -> "${woman.moderateHb} g/dL"
            else -> "Not Recorded"
        }
        val bpValue = if (woman.systolicBp > 0 && woman.diastolicBp > 0) {
            "${woman.systolicBp}/${woman.diastolicBp} mmHg" +
                (if (woman.systolicBp >= 140 || woman.diastolicBp >= 90) " (PIH!)" else "")
        } else {
            "Not Recorded"
        }
        val wtHtValue = buildString {
            append(if (woman.weightKg > 0.0) "${woman.weightKg} kg" else "— kg")
            append("  /  ")
            append(if (woman.heightCm > 0.0) "${woman.heightCm.toInt()} cm" else "— cm")
        }
        val bloodGroupVal = buildString {
            append(if (woman.bgRhDone.equals("Yes", true)) "Done" else "Pending")
            if (woman.rhVe.isNotBlank() && woman.rhVe != "-") append(" (${woman.rhVe})")
        }

        val gridRows = listOf(
            listOf(
                "Hemoglobin (Hb)" to hbValue,
                "Anemia Classification" to classifyAnemia(woman),
                "Blood Group / Rh" to bloodGroupVal
            ),
            listOf(
                "Blood Pressure (BP)" to bpValue,
                "Weight / Height" to wtHtValue,
                "Urine Albumin / Sugar" to "${extra.urineAlbumin}  /  ${extra.urineSugar}"
            ),
            listOf(
                "HIV Screening" to statusBadgeText(woman.hivDone),
                "HBsAg Screening" to statusBadgeText(woman.hbsAgDone),
                "Sickle Cell Test" to statusBadgeText(woman.sickleDone)
            ),
            listOf(
                "Syphilis / VDRL" to extra.vdrlStatus,
                "GDM / OGTT" to extra.gdmOgttStatus,
                "Namo Shree Yojana" to if (woman.namoshreeApproved.equals("Yes", true)) "Approved" else "Pending"
            )
        )

        val colW = (CONTENT_WIDTH - 20f) / 3f
        var ry = startY + 7f
        gridRows.forEachIndexed { rIdx, cols ->
            cols.forEachIndexed { cIdx, (label, value) ->
                val lx = MARGIN_X + 10f + cIdx * colW
                val highlight = (rIdx == 0 && cIdx == 0 && woman.isCriticalHb) ||
                    (rIdx == 1 && cIdx == 0 && (woman.systolicBp >= 140 || woman.diastolicBp >= 90))
                drawKeyValueCell(
                    c,
                    lx,
                    ry,
                    colW - 8f,
                    label,
                    value,
                    boldValue = highlight || rIdx == 0,
                    valueColor = if (highlight) ROSE_DARK else SLATE_900
                )
            }
            ry += 25f
            if (rIdx < gridRows.lastIndex) {
                c.drawLine(
                    MARGIN_X + 8f,
                    ry - 3.5f,
                    PAGE_WIDTH - MARGIN_X - 8f,
                    ry - 3.5f,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = SLATE_100
                        strokeWidth = 0.8f
                    }
                )
            }
        }
        return startY + cardH
    }

    private fun statusBadgeText(raw: String): String {
        return when {
            raw.equals("Yes", true) || raw.equals("Done", true) -> "Done (Yes)"
            raw.equals("No", true) || raw.isBlank() -> "Pending (No)"
            else -> raw
        }
    }

    private fun drawTdAndAncVisitsTable(
        c: Canvas,
        startY: Float,
        woman: CalculatedWomanData,
        extra: ExtractedExtraClinicalFields
    ): Float {
        var y = startY

        // Compact 3-column TD Immunization row
        val tdCardH = 38f
        val tdRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + tdCardH)
        drawRoundedCardBox(c, tdRect, TEAL_SOFT, TEAL_BORDER)
        val tdColW = (CONTENT_WIDTH - 20f) / 3f
        val td1Text = woman.td1.ifBlank { "Not Given" }
        val td2Text = woman.td2.ifBlank { "Not Given" }
        drawKeyValueCell(c, MARGIN_X + 10f, y + 7f, tdColW - 8f, "Td-1 Dose Date / Status", td1Text, true, TEAL_DARK)
        drawKeyValueCell(c, MARGIN_X + 10f + tdColW, y + 7f, tdColW - 8f, "Td-2 Dose Date / Status", td2Text, true, TEAL_DARK)
        drawKeyValueCell(c, MARGIN_X + 10f + tdColW * 2, y + 7f, tdColW - 8f, "Td-Booster", extra.tdBooster, true, SLATE_700)
        y += tdCardH + 8f

        // ANC Visits Table (ANC-1 .. ANC-4)
        val headerH = 22f
        val rowH = 28f
        val tableH = headerH + rowH * 4
        val tableRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + tableH)
        drawRoundedCardBox(c, tableRect, AndroidColor.WHITE, SLATE_200)

        // Header fill
        c.drawRoundRect(
            RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + headerH),
            6f,
            6f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE_900 }
        )
        // Square off bottom corners of header
        c.drawRect(
            MARGIN_X,
            y + headerH - 6f,
            PAGE_WIDTH - MARGIN_X,
            y + headerH,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE_900 }
        )

        val colWidths = floatArrayOf(68f, 126f, 108f, 92f, CONTENT_WIDTH - 394f)
        val headers = listOf("Visit", "Scheduled Window", "Recorded Date", "Status", "Vitals / IFA Note")
        val hdrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        var hx = MARGIN_X + 8f
        headers.forEachIndexed { i, h ->
            c.drawText(h, hx, y + 14f, hdrPaint)
            hx += colWidths[i]
        }

        val visits = listOf(
            Triple("ANC-1", woman.techoDate1, woman.anc1Slot),
            Triple("ANC-2", woman.techoDate2, woman.anc2Slot),
            Triple("ANC-3", woman.techoDate3, woman.anc3Slot),
            Triple("ANC-4", woman.techoDate4, woman.anc4Slot)
        )

        var ry = y + headerH
        visits.forEachIndexed { idx, (label, recordedDate, slotInfo) ->
            if (idx % 2 == 1) {
                c.drawRect(
                    MARGIN_X + 1f,
                    ry,
                    PAGE_WIDTH - MARGIN_X - 1f,
                    ry + rowH,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE_50 }
                )
            }
            val (statusBg, statusFg, statusText) = resolveSlotBadgeColors(slotInfo)
            val windowText = if (slotInfo.windowStart.isNotBlank() && slotInfo.windowEnd.isNotBlank()) {
                "${slotInfo.windowStart} – ${slotInfo.windowEnd}"
            } else {
                "—"
            }
            val vitalsBrief = buildString {
                if (idx == 0 && woman.weightKg > 0.0) append("Wt ${woman.weightKg}kg ")
                if (woman.hbLevel != null) append("Hb ${woman.hbLevel} ")
                if (woman.systolicBp > 0) append("BP ${woman.systolicBp}/${woman.diastolicBp}")
                if (isEmpty()) append(if (slotInfo.slot == VisitSlotType.DONE) "IFA/Ca Given" else "—")
            }.trim()

            var cx = MARGIN_X + 8f
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_900
                textSize = 8.4f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            c.drawText(label, cx, ry + 17f, bodyPaint)
            cx += colWidths[0]

            val normalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_700
                textSize = 7.9f
            }
            c.drawText(truncateText(windowText, normalPaint, colWidths[1] - 8f), cx, ry + 17f, normalPaint)
            cx += colWidths[1]

            c.drawText(
                truncateText(recordedDate.ifBlank { "Not Done" }, bodyPaint, colWidths[2] - 8f),
                cx,
                ry + 17f,
                bodyPaint
            )
            cx += colWidths[2]

            // Status pill
            val pRect = RectF(cx, ry + 6.5f, cx + 76f, ry + 21.5f)
            c.drawRoundRect(pRect, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = statusBg })
            c.drawText(
                statusText,
                pRect.centerX(),
                pRect.centerY() + 2.7f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = statusFg
                    textSize = 7.3f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
            )
            cx += colWidths[3]

            c.drawText(truncateText(vitalsBrief, normalPaint, colWidths[4] - 12f), cx, ry + 17f, normalPaint)

            if (idx < visits.lastIndex) {
                c.drawLine(
                    MARGIN_X + 1f,
                    ry + rowH,
                    PAGE_WIDTH - MARGIN_X - 1f,
                    ry + rowH,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = SLATE_200
                        strokeWidth = 0.6f
                    }
                )
            }
            ry += rowH
        }

        return y + tableH
    }

    private fun drawNotesAndPhotoStatusFooterStrip(
        c: Canvas,
        startY: Float,
        cleanNotes: String,
        photoCount: Int
    ) {
        val availableH = (CONTENT_BOTTOM - startY).coerceIn(50f, 155f)
        val notesBoxH = (availableH - 36f).coerceIn(42f, 92f)
        val notesRect = RectF(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + notesBoxH)
        drawRoundedCardBox(c, notesRect, SLATE_50, SLATE_200)

        c.drawText(
            "CLINICAL NOTES / REMARKS",
            MARGIN_X + 10f,
            startY + 13f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_500
                textSize = 7.1f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        )
        val displayNote = cleanNotes.ifBlank { "No additional clinical notes recorded." }
        drawWrappedText(
            canvas = c,
            text = displayNote,
            x = MARGIN_X + 10f,
            y = startY + 18f,
            maxWidth = (CONTENT_WIDTH - 20f).toInt(),
            maxHeight = (notesBoxH - 22f).toInt(),
            textSize = 8.4f,
            color = if (cleanNotes.isNotBlank()) SLATE_900 else SLATE_500
        )

        val stripY = startY + notesBoxH + 8f
        if (stripY + 26f <= CONTENT_BOTTOM) {
            val stripRect = RectF(MARGIN_X, stripY, PAGE_WIDTH - MARGIN_X, stripY + 26f)
            val bg = if (photoCount > 0) TEAL_SOFT else SLATE_50
            val border = if (photoCount > 0) TEAL_BORDER else SLATE_200
            drawRoundedCardBox(c, stripRect, bg, border)
            val msg = if (photoCount > 0) {
                "Section 5 • $photoCount uploaded Visit Proof / Lab photo(s) attached on the following page(s)."
            } else {
                "Section 5 • No visit proof or lab photos attached for ANC ID yet."
            }
            c.drawText(
                msg,
                MARGIN_X + 10f,
                stripY + 16.5f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = if (photoCount > 0) TEAL_DARK else SLATE_500
                    textSize = 8.4f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
            )
        }
    }

    private fun drawProofPhotoCard(
        c: Canvas,
        cardRect: RectF,
        proof: AncProofEntity,
        dateFmt: SimpleDateFormat
    ): Boolean {
        drawRoundedCardBox(c, cardRect, AndroidColor.WHITE, SLATE_200)

        // Header bar inside photo card
        val hdrH = 26f
        c.drawRoundRect(
            RectF(cardRect.left, cardRect.top, cardRect.right, cardRect.top + hdrH),
            8f,
            8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEAL_SOFT }
        )
        c.drawRect(
            cardRect.left,
            cardRect.top + hdrH - 8f,
            cardRect.right,
            cardRect.top + hdrH,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEAL_SOFT }
        )

        val dateText = dateFmt.format(Date(proof.capturedTimestamp))
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = TEAL_DARK
            textSize = 8.4f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SLATE_700
            textSize = 7.4f
            textAlign = Paint.Align.RIGHT
        }
        c.drawText(
            truncateText(proof.visitTag.ifBlank { "Visit Proof" }, tagPaint, cardRect.width() - 80f),
            cardRect.left + 8f,
            cardRect.top + 16.5f,
            tagPaint
        )
        c.drawText(dateText, cardRect.right - 8f, cardRect.top + 16.5f, datePaint)

        // Image area (object-contain, never stretches or overlaps caption)
        val captionAreaH = 28f
        val imgBounds = FloatRect(
            left = cardRect.left + 8f,
            top = cardRect.top + hdrH + 6f,
            right = cardRect.right - 8f,
            bottom = cardRect.bottom - captionAreaH - 4f
        )
        c.drawRoundRect(
            RectF(imgBounds.left, imgBounds.top, imgBounds.right, imgBounds.bottom),
            5f,
            5f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE_50 }
        )

        var embedded = false
        val bitmap: Bitmap? = AncProofStorageManager.loadBitmapFromVaultPath(proof.filePath, maxDimensionPx = 1000)
        if (bitmap != null) {
            try {
                val drawBounds = computeContainRect(bitmap.width, bitmap.height, imgBounds)
                c.drawBitmap(
                    bitmap,
                    null,
                    RectF(drawBounds.left, drawBounds.top, drawBounds.right, drawBounds.bottom),
                    Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
                )
                embedded = true
            } finally {
                bitmap.recycle()
            }
        } else {
            val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_200
                style = Paint.Style.STROKE
                strokeWidth = 1f
                pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
            }
            c.drawRoundRect(
                RectF(imgBounds.left, imgBounds.top, imgBounds.right, imgBounds.bottom),
                5f,
                5f,
                dashPaint
            )
            c.drawText(
                "Photo unavailable locally (sync cloud vault)",
                (imgBounds.left + imgBounds.right) / 2f,
                (imgBounds.top + imgBounds.bottom) / 2f + 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = SLATE_500
                    textSize = 7.4f
                    textAlign = Paint.Align.CENTER
                }
            )
        }

        // Caption strip at bottom of card
        val captionLine = proof.caption.trim()
            .ifBlank { proof.extractedAiSummary.trim().take(72) }
            .ifBlank { "Verified documentation attached for ${proof.ancId}" }
        drawWrappedText(
            canvas = c,
            text = captionLine,
            x = cardRect.left + 8f,
            y = cardRect.bottom - captionAreaH + 2f,
            maxWidth = (cardRect.width() - 16f).toInt(),
            maxHeight = (captionAreaH - 4f).toInt(),
            textSize = 7.3f,
            color = SLATE_700
        )

        return embedded
    }

    private fun drawDossierFooter(
        c: Canvas,
        headerConfig: PdfHeaderConfig,
        printDateStr: String,
        pageNumber: Int,
        totalPages: Int
    ) {
        val topY = PAGE_HEIGHT - FOOTER_HEIGHT
        c.drawLine(
            MARGIN_X,
            topY,
            PAGE_WIDTH - MARGIN_X,
            topY,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_200
                strokeWidth = 0.8f
            }
        )

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SLATE_500
            textSize = 7.4f
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SLATE_700
            textSize = 7.6f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        c.drawText("Printed: $printDateStr  •  ${headerConfig.safeSubCentreName}", MARGIN_X, topY + 13f, metaPaint)
        c.drawText("Page $pageNumber of $totalPages", PAGE_WIDTH - MARGIN_X, topY + 13f, rightPaint)

        if (headerConfig.showPrintDateAndSignature) {
            val sigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_700
                textSize = 7.6f
            }
            c.drawText(
                "CHO Signature (${headerConfig.safeChoName}): ________________________",
                MARGIN_X,
                topY + 31f,
                sigPaint
            )
            val anmLabel = if (headerConfig.showAnmName && headerConfig.anmName.isNotBlank()) {
                headerConfig.anmName.trim()
            } else {
                "ANM / FHW"
            }
            c.drawText(
                "ANM Signature ($anmLabel): ________________________",
                PAGE_WIDTH - MARGIN_X,
                topY + 31f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = SLATE_700
                    textSize = 7.6f
                    textAlign = Paint.Align.RIGHT
                }
            )
        }
    }

    private fun drawRoundedCardBox(c: Canvas, rect: RectF, fill: Int, border: Int) {
        c.drawRoundRect(rect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fill })
        c.drawRoundRect(
            rect,
            8f,
            8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = border
                style = Paint.Style.STROKE
                strokeWidth = 0.9f
            }
        )
    }

    private fun drawKeyValueCell(
        c: Canvas,
        x: Float,
        y: Float,
        maxWidth: Float,
        label: String,
        value: String,
        boldValue: Boolean = false,
        valueColor: Int = SLATE_900
    ) {
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SLATE_500
            textSize = 6.9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = valueColor
            textSize = 8.4f
            typeface = Typeface.create(Typeface.DEFAULT, if (boldValue) Typeface.BOLD else Typeface.NORMAL)
        }
        c.drawText(truncateText(label.uppercase(Locale.US), labelPaint, maxWidth), x, y + 7f, labelPaint)
        c.drawText(truncateText(value.ifBlank { "—" }, valuePaint, maxWidth), x, y + 18f, valuePaint)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Int,
        maxHeight: Int,
        textSize: Float,
        color: Int
    ) {
        if (maxWidth <= 0 || maxHeight <= 0) return
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = textSize
            this.color = color
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, maxWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        canvas.clipRect(0, 0, maxWidth, maxHeight)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun resolveSlotBadgeColors(slot: VisitSlotInfo): Triple<Int, Int, String> {
        return when (slot.slot) {
            VisitSlotType.DONE -> Triple(EMERALD_SOFT, EMERALD_DARK, "DONE")
            VisitSlotType.MISSED -> Triple(ROSE_SOFT, ROSE_DARK, "MISSED")
            VisitSlotType.VISIT_TIME -> Triple(AMBER_SOFT, AMBER_DARK, "DUE NOW")
            VisitSlotType.UPCOMING_3DAYS -> Triple(0xFFEFF6FF.toInt(), 0xFF1D4ED8.toInt(), "NEXT 3D")
            VisitSlotType.FUTURE -> Triple(SLATE_100, SLATE_500, "UPCOMING")
        }
    }

    private fun truncateText(text: String, paint: Paint, maxWidth: Float): String {
        if (maxWidth <= 0f) return ""
        if (paint.measureText(text) <= maxWidth) return text
        var trimmed = text
        while (trimmed.isNotEmpty() && paint.measureText("$trimmed…") > maxWidth) {
            trimmed = trimmed.dropLast(1)
        }
        return if (trimmed.isEmpty()) "" else "$trimmed…"
    }

    private fun persistPdfDocument(
        context: Context,
        pdf: PdfDocument,
        fileName: String
    ): SavedPdfResult {
        val dir = File(context.cacheDir, "case_sheets").apply { mkdirs() }
        val cacheFile = try {
            val f = File(dir, fileName)
            FileOutputStream(f).use { pdf.writeTo(it) }
            f
        } catch (_: Exception) {
            null
        }

        var downloadsUri: Uri? = null
        val savedDisplay = "Downloads/$fileName"
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { out ->
                        if (cacheFile != null && cacheFile.exists()) {
                            cacheFile.inputStream().use { it.copyTo(out) }
                        } else {
                            pdf.writeTo(out)
                        }
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    downloadsUri = uri
                }
            } else {
                val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                val dest = File(extDir, fileName)
                if (cacheFile != null && cacheFile.exists()) {
                    cacheFile.copyTo(dest, overwrite = true)
                } else {
                    FileOutputStream(dest).use { pdf.writeTo(it) }
                }
            }
        } catch (_: Exception) {
        }

        return SavedPdfResult(
            fileName = fileName,
            savedLocationDisplay = savedDisplay,
            cacheFile = cacheFile,
            downloadsUri = downloadsUri,
            recordCount = 1
        )
    }

    /**
     * Shares one or more generated case-sheet PDFs via WhatsApp (if requested and installed)
     * or the standard Android system share sheet (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`).
     */
    fun shareGeneratedPdfs(
        context: Context,
        files: List<GeneratedCaseSheetFile>,
        preferWhatsApp: Boolean = false
    ) {
        val uris = ArrayList<Uri>()
        files.forEach { file ->
            val f = file.cacheFile ?: return@forEach
            if (!f.exists()) return@forEach
            try {
                uris.add(
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
                )
            } catch (_: Exception) {
            }
        }
        if (uris.isEmpty()) return

        val sendIntent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uris.first())
                putExtra(Intent.EXTRA_SUBJECT, files.first().fileName.removeSuffix(".pdf"))
                putExtra(Intent.EXTRA_TEXT, "ANC Case-Sheet Dossier: ${files.first().motherName} (${files.first().ancId})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "application/pdf"
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                putExtra(Intent.EXTRA_SUBJECT, "ANC Case-Sheet PDFs (${uris.size} Mothers)")
                putExtra(Intent.EXTRA_TEXT, "ANC Case-Sheet Dossiers for ${uris.size} selected mothers — ${AamProfileContext.displayShortCentreName("ANC Shield")}.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        if (preferWhatsApp) {
            val waIntent = Intent(sendIntent).apply { `package` = "com.whatsapp" }
            if (waIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            }
        }

        val chooser = Intent.createChooser(sendIntent, "Share ANC Case-Sheet PDF")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /**
     * Copies a generated PDF into a user-selected `Save As` document Uri (SAF `CreateDocument`).
     */
    suspend fun copyPdfToUri(
        context: Context,
        sourceFile: File?,
        destinationUri: Uri
    ): Boolean = withContext(Dispatchers.IO) {
        if (sourceFile == null || !sourceFile.exists()) return@withContext false
        try {
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                sourceFile.inputStream().use { input -> input.copyTo(out) }
            }
            true
        } catch (_: Exception) {
            false
        }
    }
}
