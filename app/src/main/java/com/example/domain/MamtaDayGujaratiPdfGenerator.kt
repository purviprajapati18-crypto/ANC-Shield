package com.gp.ancshield.domain

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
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
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.gp.ancshield.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

/**
 * Generates a print-ready Gujarati A4 PDF of the Mamta Day (VHND) Due List filtered by
 * one or more manually selected sub-villages of AAM Morjadi for ASHA/FHW coordination.
 *
 * Uses bundled `R.font.noto_sans_gujarati` so Gujarati script renders crisply on all devices.
 */
object MamtaDayGujaratiPdfGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 24f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)
    private const val HEADER_FIRST_PAGE_H = 114f
    private const val HEADER_CONT_PAGE_H = 48f
    private const val TABLE_HEADER_H = 26f
    private const val ROW_HEIGHT = 48f
    private const val FOOTER_HEIGHT = 44f
    private const val CONTENT_BOTTOM = PAGE_HEIGHT - FOOTER_HEIGHT - 10f

    private val EMERALD_DARK = 0xFF047857.toInt()
    private val TEAL_DARK = 0xFF0F766E.toInt()
    private val TEAL_SOFT = 0xFFE6F4F1.toInt()
    private val ROSE_DARK = 0xFFBE123C.toInt()
    private val ROSE_SOFT = 0xFFFFF1F2.toInt()
    private val ROSE_BORDER = 0xFFFECDD3.toInt()
    private val SLATE_900 = 0xFF0F172A.toInt()
    private val SLATE_700 = 0xFF334155.toInt()
    private val SLATE_500 = 0xFF64748B.toInt()
    private val SLATE_200 = 0xFFE2E8F0.toInt()
    private val SLATE_50 = 0xFFF8FAFC.toInt()

    // Column widths sum to CONTENT_WIDTH (547f)
    private val COL_SR = 28f
    private val COL_NAME = 152f
    private val COL_PHONE = 88f
    private val COL_ID_GA = 92f
    private val COL_SERVICES = CONTENT_WIDTH - (COL_SR + COL_NAME + COL_PHONE + COL_ID_GA)

    fun buildFileName(
        selectedSubVillages: List<String>,
        dateStamp: String = SimpleDateFormat("ddMMMyyyy", Locale.US).format(Date())
    ): String {
        val villageSlug = when {
            selectedSubVillages.isEmpty() -> "All_SubVillages"
            selectedSubVillages.size == 1 -> selectedSubVillages.first()
                .trim()
                .replace(Regex("""[^a-zA-Z0-9]+"""), "_")
                .trim('_')
                .ifBlank { "SubVillage" }
            else -> "${selectedSubVillages.size}_SubVillages"
        }
        return "Mamta_Day_Due_${villageSlug}_${dateStamp}.pdf"
    }

    fun formatSelectedSubVillageLabelGu(selectedSubVillages: List<String>): String {
        return when {
            selectedSubVillages.isEmpty() -> "તમામ પેટાગામ (All Sub-Villages)"
            selectedSubVillages.size == 1 -> selectedSubVillages.first()
            else -> selectedSubVillages.joinToString(", ")
        }
    }

    /**
     * Deterministic pagination so `પાનું X / Y` footers are strictly accurate.
     */
    fun calculateTotalPages(itemCount: Int): Int {
        if (itemCount <= 0) return 1
        val firstPageRows = ((CONTENT_BOTTOM - (HEADER_FIRST_PAGE_H + 10f + TABLE_HEADER_H)) / ROW_HEIGHT).toInt().coerceAtLeast(1)
        if (itemCount <= firstPageRows) return 1
        val remaining = itemCount - firstPageRows
        val contPageRows = ((CONTENT_BOTTOM - (HEADER_CONT_PAGE_H + 10f + TABLE_HEADER_H)) / ROW_HEIGHT).toInt().coerceAtLeast(1)
        val extraPages = ceil(remaining.toDouble() / contPageRows.toDouble()).toInt()
        return 1 + max(1, extraPages)
    }

    suspend fun generateGujaratiDueListPdf(
        context: Context,
        items: List<VhndCampBeneficiaryItem>,
        selectedSubVillages: List<String>,
        headerConfig: PdfHeaderConfig = PdfHeaderConfigStore.load(context)
    ): SavedPdfResult = withContext(Dispatchers.IO) {
        val gujaratiTypeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_gujarati) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val gujaratiBold = Typeface.create(gujaratiTypeface, Typeface.BOLD)
        val printDateStr = SimpleDateFormat("dd/MM/yyyy • hh:mm a", Locale.US).format(Date())
        val todayShort = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
        val villageLabelGu = formatSelectedSubVillageLabelGu(selectedSubVillages)

        val firstPageCapacity = ((CONTENT_BOTTOM - (HEADER_FIRST_PAGE_H + 10f + TABLE_HEADER_H)) / ROW_HEIGHT).toInt().coerceAtLeast(1)
        val contPageCapacity = ((CONTENT_BOTTOM - (HEADER_CONT_PAGE_H + 10f + TABLE_HEADER_H)) / ROW_HEIGHT).toInt().coerceAtLeast(1)
        val totalPages = calculateTotalPages(items.size)

        val doc = PdfDocument()
        try {
            var itemCursor = 0
            for (pageNum in 1..totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                val page = doc.startPage(pageInfo)
                val c = page.canvas
                c.drawColor(AndroidColor.WHITE)

                val yAfterHeader = if (pageNum == 1) {
                    drawFirstPageHeader(
                        c = c,
                        items = items,
                        villageLabelGu = villageLabelGu,
                        headerConfig = headerConfig,
                        todayShort = todayShort,
                        tfRegular = gujaratiTypeface,
                        tfBold = gujaratiBold
                    )
                } else {
                    drawContinuationHeader(
                        c = c,
                        villageLabelGu = villageLabelGu,
                        headerConfig = headerConfig,
                        pageNum = pageNum,
                        totalPages = totalPages,
                        tfRegular = gujaratiTypeface,
                        tfBold = gujaratiBold
                    )
                }

                var y = yAfterHeader + 10f
                y = drawTableHeader(c, y, gujaratiBold)

                val pageCap = if (pageNum == 1) firstPageCapacity else contPageCapacity
                val endIndex = (itemCursor + pageCap).coerceAtMost(items.size)

                if (items.isEmpty() && pageNum == 1) {
                    val emptyRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 60f)
                    c.drawRoundRect(emptyRect, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE_50 })
                    c.drawText(
                        "પસંદ કરેલ ગામમાં હાલમાં કોઈ મમતા દિવસ ડ્યુ લાભાર્થી નથી.",
                        emptyRect.centerX(),
                        emptyRect.centerY() + 4f,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = SLATE_500
                            textSize = 10.5f
                            typeface = gujaratiBold
                            textAlign = Paint.Align.CENTER
                        }
                    )
                } else {
                    for (idx in itemCursor until endIndex) {
                        val item = items[idx]
                        drawBeneficiaryRow(
                            c = c,
                            rowIndex = idx,
                            item = item,
                            topY = y,
                            tfRegular = gujaratiTypeface,
                            tfBold = gujaratiBold
                        )
                        y += ROW_HEIGHT
                    }
                    itemCursor = endIndex
                }

                // ASHA note strip after the final row on the last page if room permits
                if (pageNum == totalPages && y + 32f <= CONTENT_BOTTOM) {
                    val noteY = y + 8f
                    val noteRect = RectF(MARGIN_X, noteY, PAGE_WIDTH - MARGIN_X, noteY + 26f)
                    c.drawRoundRect(noteRect, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = TEAL_SOFT })
                    c.drawText(
                        "નોંધ: ઉપરોક્ત તમામ સગર્ભા બહેનોને મમતા કાર્ડ સાથે સમયસર મમતા દિવસ (VHND) સેશન પર હાજર રાખવા ASHA બહેનને વિનંતી.",
                        MARGIN_X + 8f,
                        noteY + 16.5f,
                        Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = TEAL_DARK
                            textSize = 8.2f
                            typeface = gujaratiBold
                        }
                    )
                }

                drawFooter(
                    c = c,
                    headerConfig = headerConfig,
                    printDateStr = printDateStr,
                    pageNum = pageNum,
                    totalPages = totalPages,
                    tfRegular = gujaratiTypeface,
                    tfBold = gujaratiBold
                )
                doc.finishPage(page)
            }

            val fileName = buildFileName(selectedSubVillages)
            return@withContext persistPdfToDownloads(context, doc, fileName, items.size)
        } finally {
            doc.close()
        }
    }

    private fun drawFirstPageHeader(
        c: Canvas,
        items: List<VhndCampBeneficiaryItem>,
        villageLabelGu: String,
        headerConfig: PdfHeaderConfig,
        todayShort: String,
        tfRegular: Typeface,
        tfBold: Typeface
    ): Float {
        val rect = RectF(0f, 0f, PAGE_WIDTH.toFloat(), HEADER_FIRST_PAGE_H)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, PAGE_WIDTH.toFloat(), HEADER_FIRST_PAGE_H, EMERALD_DARK, TEAL_DARK, Shader.TileMode.CLAMP)
        }
        c.drawRect(rect, bgPaint)

        c.drawText(
            "મમતા દિવસ (VHND) ડ્યુ યાદી — ASHA કોલિંગ લિસ્ટ",
            MARGIN_X,
            24f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 14.5f
                typeface = tfBold
            }
        )

        val dateBadge = RectF(PAGE_WIDTH - MARGIN_X - 96f, 10f, PAGE_WIDTH - MARGIN_X, 28f)
        c.drawRoundRect(
            dateBadge,
            8f,
            8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                alpha = 46
            }
        )
        c.drawText(
            "તારીખ: $todayShort",
            dateBadge.centerX(),
            dateBadge.centerY() + 3f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 8.2f
                typeface = tfBold
                textAlign = Paint.Align.CENTER
            }
        )

        c.drawText(
            truncateText(
                "${headerConfig.safeSubCentreName}  •  CHO: ${headerConfig.safeChoName}" +
                    if (headerConfig.showAnmName && headerConfig.anmName.isNotBlank()) "  •  ANM: ${headerConfig.anmName.trim()}" else "",
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 8.7f
                    typeface = tfRegular
                },
                CONTENT_WIDTH
            ),
            MARGIN_X,
            40f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFD1FAE5.toInt()
                textSize = 8.7f
                typeface = tfRegular
            }
        )

        c.drawText(
            truncateText(
                "પસંદ કરેલ પેટાગામ / ફળિયું: $villageLabelGu   |   કુલ ડ્યુ બહેનો: ${items.size}",
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 10.2f
                    typeface = tfBold
                },
                CONTENT_WIDTH
            ),
            MARGIN_X,
            58f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFEF08A.toInt()
                textSize = 10.2f
                typeface = tfBold
            }
        )

        // 4 KPI Summary Pills
        val ancCount = items.count { it.needsAncCheckup }
        val tdCount = items.count { it.needsTdVaccine }
        val labCount = items.count { it.needsLabTests }
        val hrpCount = items.count { it.isSevereHrpFollowUp || it.woman.isHighRisk }
        val pills = listOf(
            "ANC તપાસ ડ્યુ" to ancCount,
            "Td રસી બાકી" to tdCount,
            "લેબ ટેસ્ટ બાકી" to labCount,
            "હાઈ-રિસ્ક (HRP)" to hrpCount
        )
        val gap = 8f
        val pillW = (CONTENT_WIDTH - gap * 3f) / 4f
        pills.forEachIndexed { i, (label, count) ->
            val left = MARGIN_X + i * (pillW + gap)
            val pRect = RectF(left, 68f, left + pillW, 104f)
            c.drawRoundRect(
                pRect,
                8f,
                8f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.WHITE
                    alpha = 38
                }
            )
            c.drawText(
                count.toString(),
                pRect.centerX(),
                86f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = AndroidColor.WHITE
                    textSize = 14f
                    typeface = tfBold
                    textAlign = Paint.Align.CENTER
                }
            )
            c.drawText(
                label,
                pRect.centerX(),
                98.5f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xFFD1FAE5.toInt()
                    textSize = 8f
                    typeface = tfBold
                    textAlign = Paint.Align.CENTER
                }
            )
        }

        return HEADER_FIRST_PAGE_H
    }

    private fun drawContinuationHeader(
        c: Canvas,
        villageLabelGu: String,
        headerConfig: PdfHeaderConfig,
        pageNum: Int,
        totalPages: Int,
        tfRegular: Typeface,
        tfBold: Typeface
    ): Float {
        c.drawRect(
            0f,
            0f,
            PAGE_WIDTH.toFloat(),
            HEADER_CONT_PAGE_H,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = EMERALD_DARK }
        )
        c.drawText(
            truncateText(
                "મમતા દિવસ ડ્યુ યાદી — $villageLabelGu",
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 11.5f
                    typeface = tfBold
                },
                CONTENT_WIDTH - 100f
            ),
            MARGIN_X,
            21f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 11.5f
                typeface = tfBold
            }
        )
        c.drawText(
            headerConfig.safeSubCentreName,
            MARGIN_X,
            36f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFD1FAE5.toInt()
                textSize = 8.2f
                typeface = tfRegular
            }
        )
        c.drawText(
            "પાનું $pageNum / $totalPages",
            PAGE_WIDTH - MARGIN_X,
            29f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.WHITE
                textSize = 9f
                typeface = tfBold
                textAlign = Paint.Align.RIGHT
            }
        )
        return HEADER_CONT_PAGE_H
    }

    private fun drawTableHeader(c: Canvas, y: Float, tfBold: Typeface): Float {
        c.drawRoundRect(
            RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + TABLE_HEADER_H),
            6f,
            6f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE_900 }
        )
        c.drawRect(
            MARGIN_X,
            y + TABLE_HEADER_H - 6f,
            PAGE_WIDTH - MARGIN_X,
            y + TABLE_HEADER_H,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = SLATE_900 }
        )
        val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE
            textSize = 8.4f
            typeface = tfBold
        }
        var x = MARGIN_X + 6f
        c.drawText("ક્રમ", x, y + 16.5f, hp)
        x += COL_SR
        c.drawText("સગર્ભા બહેન / પતિ / ગામ", x, y + 16.5f, hp)
        x += COL_NAME
        c.drawText("મોબાઈલ નંબર", x, y + 16.5f, hp)
        x += COL_PHONE
        c.drawText("ANC ID / ગર્ભ", x, y + 16.5f, hp)
        x += COL_ID_GA
        c.drawText("મમતા દિવસે જરૂરી સેવા", x, y + 16.5f, hp)
        return y + TABLE_HEADER_H
    }

    private fun drawBeneficiaryRow(
        c: Canvas,
        rowIndex: Int,
        item: VhndCampBeneficiaryItem,
        topY: Float,
        tfRegular: Typeface,
        tfBold: Typeface
    ) {
        val w = item.woman
        val isHrp = item.isSevereHrpFollowUp || w.isHighRisk
        val bgColor = when {
            isHrp -> ROSE_SOFT
            rowIndex % 2 == 1 -> SLATE_50
            else -> AndroidColor.WHITE
        }
        val rowRect = RectF(MARGIN_X, topY, PAGE_WIDTH - MARGIN_X, topY + ROW_HEIGHT)
        c.drawRect(rowRect, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor })
        c.drawLine(
            MARGIN_X,
            topY + ROW_HEIGHT,
            PAGE_WIDTH - MARGIN_X,
            topY + ROW_HEIGHT,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isHrp) ROSE_BORDER else SLATE_200
                strokeWidth = 0.7f
            }
        )
        c.drawLine(
            MARGIN_X,
            topY,
            MARGIN_X,
            topY + ROW_HEIGHT,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isHrp) ROSE_DARK else SLATE_200
                strokeWidth = if (isHrp) 2.5f else 0.7f
            }
        )
        c.drawLine(
            PAGE_WIDTH - MARGIN_X,
            topY,
            PAGE_WIDTH - MARGIN_X,
            topY + ROW_HEIGHT,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_200
                strokeWidth = 0.7f
            }
        )

        val nameParts = w.name.trim().split(Regex("\\s+"))
        val husbandName = if (nameParts.size >= 2) nameParts[1] else "—"
        val subVillage = MamtaDiwasCampPlanner.resolveItemSubVillage(item)
        val phoneText = w.mobile.ifBlank { "-" }
        val husbandPhone = if (w.husbandMobile.isNotBlank() && w.husbandMobile != "-" && w.husbandMobile != w.mobile) {
            "પતિ: ${w.husbandMobile}"
        } else {
            ""
        }
        val servicesStr = item.requiredServicesListGu.joinToString(", ")

        var x = MARGIN_X + 6f
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SLATE_900
            textSize = 8.4f
            typeface = tfBold
        }
        val regPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SLATE_700
            textSize = 7.6f
            typeface = tfRegular
        }

        // 1. Sr #
        c.drawText("${rowIndex + 1}", x + 4f, topY + 26f, boldPaint)
        x += COL_SR

        // 2. Mother name + HRP + Husband + Sub-Village
        val nameLabel = if (isHrp) "${w.name} [HRP]" else w.name
        c.drawText(
            truncateText(nameLabel, boldPaint, COL_NAME - 8f),
            x,
            topY + 18f,
            if (isHrp) Paint(boldPaint).apply { color = ROSE_DARK } else boldPaint
        )
        c.drawText(
            truncateText("પતિ: $husbandName • ગામ: $subVillage", regPaint, COL_NAME - 8f),
            x,
            topY + 34f,
            regPaint
        )
        x += COL_NAME

        // 3. Phone
        c.drawText(truncateText(phoneText, boldPaint, COL_PHONE - 8f), x, topY + 18f, boldPaint)
        if (husbandPhone.isNotBlank()) {
            c.drawText(truncateText(husbandPhone, regPaint, COL_PHONE - 8f), x, topY + 34f, regPaint)
        }
        x += COL_PHONE

        // 4. ANC ID / GA / EDD
        c.drawText(truncateText(w.id, boldPaint, COL_ID_GA - 8f), x, topY + 18f, boldPaint)
        c.drawText(
            truncateText("${w.gestationalWeeks}w • EDD ${w.edd.ifBlank { "-" }}", regPaint, COL_ID_GA - 8f),
            x,
            topY + 34f,
            regPaint
        )
        x += COL_ID_GA

        // 5. Required Services (wrapped cleanly in Gujarati)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 7.8f
            color = if (isHrp) ROSE_DARK else TEAL_DARK
            typeface = tfBold
        }
        val wrapWidth = (COL_SERVICES - 12f).toInt().coerceAtLeast(40)
        val layout = StaticLayout.Builder.obtain(servicesStr, 0, servicesStr.length, tp, wrapWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()
        c.save()
        c.translate(x, topY + 9f)
        c.clipRect(0, 0, wrapWidth, (ROW_HEIGHT - 14f).toInt())
        layout.draw(c)
        c.restore()
    }

    private fun drawFooter(
        c: Canvas,
        headerConfig: PdfHeaderConfig,
        printDateStr: String,
        pageNum: Int,
        totalPages: Int,
        tfRegular: Typeface,
        tfBold: Typeface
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
        c.drawText(
            "પ્રિન્ટ તારીખ: $printDateStr  •  ${headerConfig.safeSubCentreName}",
            MARGIN_X,
            topY + 13f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_500
                textSize = 7.5f
                typeface = tfRegular
            }
        )
        c.drawText(
            "પાનું $pageNum / $totalPages",
            PAGE_WIDTH - MARGIN_X,
            topY + 13f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_700
                textSize = 7.8f
                typeface = tfBold
                textAlign = Paint.Align.RIGHT
            }
        )
        if (headerConfig.showPrintDateAndSignature) {
            c.drawText(
                "CHO સહી (${headerConfig.safeChoName}): ______________________",
                MARGIN_X,
                topY + 30f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = SLATE_700
                    textSize = 7.6f
                    typeface = tfRegular
                }
            )
            val anmLabel = if (headerConfig.showAnmName && headerConfig.anmName.isNotBlank()) {
                headerConfig.anmName.trim()
            } else {
                "ASHA / ANM"
            }
            c.drawText(
                "સહી ($anmLabel): ______________________",
                PAGE_WIDTH - MARGIN_X,
                topY + 30f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = SLATE_700
                    textSize = 7.6f
                    typeface = tfRegular
                    textAlign = Paint.Align.RIGHT
                }
            )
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

    private fun persistPdfToDownloads(
        context: Context,
        pdf: PdfDocument,
        fileName: String,
        recordCount: Int
    ): SavedPdfResult {
        val dir = File(context.cacheDir, "mamta_day").apply { mkdirs() }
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
            recordCount = recordCount
        )
    }

    fun sharePdf(
        context: Context,
        savedPdf: SavedPdfResult,
        selectedSubVillages: List<String>,
        preferWhatsApp: Boolean = false
    ) {
        val file = savedPdf.cacheFile ?: return
        if (!file.exists()) return
        val uri = try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (_: Exception) {
            return
        }
        val villageLabel = formatSelectedSubVillageLabelGu(selectedSubVillages)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "મમતા દિવસ ડ્યુ યાદી — $villageLabel")
            putExtra(
                Intent.EXTRA_TEXT,
                "મમતા દિવસ (VHND) ડ્યુ યાદી ($villageLabel) — કુલ ${savedPdf.recordCount} સગર્ભા બહેનો (${AamProfileContext.displayShortCentreName("AAM Centre")})"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (preferWhatsApp) {
            val waIntent = Intent(sendIntent).apply { `package` = "com.whatsapp" }
            if (waIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(waIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            }
        }

        try {
            val chooser = Intent.createChooser(sendIntent, "મમતા દિવસ PDF શેર કરો")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "PDF શેર કરવા માટે એપ ઉપલબ્ધ નથી.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareGujaratiTextViaSystem(
        context: Context,
        text: String
    ) {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "મમતા દિવસ ડ્યુ યાદી — ASHA")
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, "ગુજરાતી ડ્યુ યાદી શેર કરો")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "શેરિંગ એપ ઉપલબ્ધ નથી.", Toast.LENGTH_SHORT).show()
        }
    }
}
