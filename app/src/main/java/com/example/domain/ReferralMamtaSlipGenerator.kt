package com.gp.ancshield.domain

import android.content.ContentValues
import android.content.Context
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
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import com.gp.ancshield.R
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.ui.components.DigitalMamtaTimelineBuilder
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReferralMamtaSlipGenerator {

    fun extractHusbandName(fullName: String): String {
        val tokens = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return if (tokens.size >= 2) tokens[1] else "—"
    }

    fun resolveRecommendedActionGuEn(woman: CalculatedWomanData): Pair<String, String> {
        val currentHb = DigitalMamtaTimelineBuilder.resolveCurrentHbFloat(woman)
        val hasPih = woman.systolicBp >= 140 || woman.diastolicBp >= 90
        return when {
            woman.isCriticalHb || currentHb < 7.0f -> Pair(
                "તાત્કાલિક FRU / CHC ગાયનેકોલોજિસ્ટ રેફરલ • IV Iron Sucrose (Ganzoni પ્રોટોકોલ) અથવા Blood Transfusion અને નિષ્ણાત દેખરેખ હેઠળ સંસ્થાકીય પ્રસૂતિ.",
                "Urgent FRU/CHC Obstetric Referral for Parenteral IV Iron Sucrose / Blood Transfusion & Specialist Delivery Planning."
            )
            hasPih -> Pair(
                "પ્રી-એક્લેમ્પસિયા / PIH મેનેજમેન્ટ • એન્ટિ-હાઈપરટેન્સિવ સારવાર (Labetalol/Nifedipine), યુરિન આલ્બ્યુમિન તપાસ અને FRU/CHC રેફરલ.",
                "PIH / Pre-eclampsia Protocol: Antihypertensive Evaluation, Urine Protein Monitoring & FRU/CHC Specialist Follow-up."
            )
            woman.isHighRisk -> Pair(
                "હાઈ-રિસ્ક સગર્ભા (HRP) પ્રોટોકોલ • PHC/CHC મેડિકલ ઓફિસર/ગાયનેકોલોજિસ્ટ દ્વારા વિશેષ તપાસ, ડબલ ડોઝ IFA (જો Hb < 11) અને સંસ્થાકીય પ્રસૂતિ પ્લાનિંગ.",
                "High-Risk Pregnancy (HRP) Protocol: MO/Obstetrician Specialist Review, Therapeutic IFA/Calcium & Institutional Delivery at FRU/CHC."
            )
            else -> Pair(
                "નિયમિત મમતા દિવસ (VHND) ANC ફોલો-અપ • રોજ ૧ IFA + ૨ કેલ્શિયમ ગોળી, પૌષ્ટિક આહાર અને સુરક્ષિત સંસ્થાકીય પ્રસૂતિ.",
                "Standard ANC Follow-up: Continue Daily IFA (100mg) + Calcium (500mg BD), Nutrition Counseling & Planned Institutional Delivery."
            )
        }
    }

    /**
     * Generates a bilingual (Gujarati + English) structured clinical summary text
     * ready to share via WhatsApp with FRU/CHC doctors, ASHA/FHW, or family.
     */
    fun formatBilingualReferralWhatsAppText(
        woman: CalculatedWomanData,
        referredToFacility: String = "FRU / CHC Obstetric Unit"
    ): String {
        val dateStamp = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US).format(Date())
        val husbandName = extractHusbandName(woman.name)
        val vitalsSnapshots = DigitalMamtaTimelineBuilder.buildVisitVitalsTrend(woman)
        val latestVital = vitalsSnapshots.lastOrNull { it.isRecorded } ?: vitalsSnapshots.first()
        val heightDisplay = if (woman.heightCm > 50.0) String.format(Locale.US, "%.0f cm", woman.heightCm) else "152 cm"
        val (actionGu, actionEn) = resolveRecommendedActionGuEn(woman)

        val riskBanner = when {
            woman.isCriticalHb -> "🚨 CRITICAL HIGH-RISK REFERRAL (ગંભીર એનિમિયા / તાત્કાલિક રેફરલ)"
            woman.isHighRisk -> "⚠️ HIGH-RISK PREGNANCY REFERRAL (હાઈ-રિસ્ક સગર્ભા રેફરલ સ્લિપ)"
            else -> "✅ DIGITAL MAMTA CLINICAL SUMMARY (ડિજિટલ મમતા કાર્ડ સારાંશ સ્લિપ)"
        }

        val reasonsText = if (woman.highRiskReasons.isNotEmpty()) {
            woman.highRiskReasons.joinToString("\n   • ", prefix = "   • ")
        } else {
            "   • No High-Risk Flag (સામાન્ય સગર્ભાવસ્થા - Normal ANC)"
        }

        val vitalsTrendLine = vitalsSnapshots.mapIndexed { idx, s ->
            "ANC-${idx + 1}: Hb ${String.format(Locale.US, "%.1f", s.hbGdl)} | Wt ${String.format(Locale.US, "%.1f", s.weightKg)}kg | BP ${s.systolicBp}/${s.diastolicBp}"
        }.joinToString("\n   • ", prefix = "   • ")

        return buildString {
            appendLine("🏥 *ANC SHIELD — OBSTETRIC REFERRAL & MAMTA SUMMARY SLIP*")
            appendLine("*$riskBanner*")
            appendLine("📍 *From:* Sub-Centre ${woman.sc} (PHC ${woman.phc})")
            appendLine("🚑 *Referred To:* $referredToFacility")
            appendLine("🕒 *Date:* $dateStamp")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("👤 *1. PATIENT DEMOGRAPHICS (દર્દીની વિગત)*")
            appendLine("   • *Name (નામ):* ${woman.name}")
            appendLine("   • *Husband (પતિનું નામ):* $husbandName")
            appendLine("   • *TeCHO / ANC ID:* ${woman.id} | *Age (ઉંમર):* ${woman.age} yrs")
            appendLine("   • *Phone (મોબાઈલ):* ${woman.mobile.ifBlank { "-" }} (Husband: ${woman.husbandMobile.ifBlank { "-" }})")
            appendLine()
            appendLine("🤰 *2. OBSTETRIC PROFILE (પ્રસૂતિ અને ગર્ભ વિગત)*")
            appendLine("   • *Gravida / Para:* G${woman.gravida} P${woman.para}")
            appendLine("   • *LMP:* ${woman.lmp}  |  *EDD:* ${woman.edd}")
            appendLine("   • *Gestational Age (ગર્ભ ઉંમર):* ${woman.gestationalWeeks}w ${woman.gestationalDays}d (Trimester T${woman.trimester})")
            appendLine()
            appendLine("🩺 *3. VITALS & VISIT TREND (વાઈટલ્સ ટ્રેન્ડ)*")
            appendLine("   • *Latest Hb:* ${String.format(Locale.US, "%.1f g/dL", latestVital.hbGdl)} | *BP:* ${latestVital.systolicBp}/${latestVital.diastolicBp} mmHg")
            appendLine("   • *Weight:* ${String.format(Locale.US, "%.1f kg", latestVital.weightKg)} | *Height:* $heightDisplay")
            appendLine(vitalsTrendLine)
            appendLine()
            appendLine("🧪 *4. LAB RESULTS & VACCINATION (લેબ ટેસ્ટ અને રસીકરણ)*")
            appendLine("   • *Blood Group/Rh:* ${woman.bgRhDone}${if (woman.rhVe.isNotBlank()) " (${woman.rhVe})" else ""} | *HIV:* ${woman.hivDone}")
            appendLine("   • *HBsAg:* ${woman.hbsAgDone} | *Sickle Cell:* ${woman.sickleDone}")
            appendLine("   • *Td-1:* ${woman.td1} | *Td-2/Booster:* ${woman.td2}")
            appendLine("   • *ANC Visits:* ANC1(${woman.techoDate1}), ANC2(${woman.techoDate2}), ANC3(${woman.techoDate3}), ANC4(${woman.techoDate4})")
            appendLine()
            appendLine("🚨 *5. HIGH-RISK REASON & REFERRAL NOTE (હાઈ-રિસ્ક કારણ અને ભલામણ)*")
            appendLine(reasonsText)
            appendLine("   • *ગુજરાતી નોંધ:* $actionGu")
            appendLine("   • *Clinical Plan:* $actionEn")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            append("👨‍⚕️ *Referred By:* ${AamProfileContext.displaySignature()}")
        }
    }

    /**
     * Generates a clean, single-page A4 Portrait Gujarati + English clinical summary card PDF
     * and saves it directly to Downloads + cacheDir for immediate sharing or printing.
     */
    fun saveSinglePageReferralSlipPdf(
        context: Context,
        woman: CalculatedWomanData,
        referredToFacility: String = "FRU / CHC Obstetric Unit"
    ): SavedPdfResult {
        val dateTag = SimpleDateFormat("ddMMMyyyy_HHmm", Locale.US).format(Date())
        val displayDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        val safeId = woman.id.replace(Regex("[^A-Za-z0-9_\\-]"), "_")
        val fileName = "ANC_${AamProfileContext.fileSlug()}_Referral_Mamta_Slip_${safeId}_$dateTag.pdf"

        val pdf = PdfDocument()
        val pageWidth = 595  // Standard A4 Portrait Width (pt)
        val pageHeight = 842 // Standard A4 Portrait Height (pt)
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val gujaratiTypeface: Typeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_gujarati) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val boldTypeface = Typeface.create(gujaratiTypeface, Typeface.BOLD)
        val monoTypeface: Typeface = try {
            ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
        } catch (_: Exception) {
            Typeface.MONOSPACE
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = gujaratiTypeface
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            isFakeBoldText = true
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoTypeface
            isFakeBoldText = true
        }

        // Page Background
        bgPaint.color = AndroidColor.WHITE
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

        val marginX = 20f
        val contentW = pageWidth - marginX * 2
        var curY = 18f

        val isHrp = woman.isHighRisk || woman.isCriticalHb

        // 1. Top Clinical Header Banner
        val headerRect = RectF(marginX, curY, marginX + contentW, curY + 74f)
        bgPaint.shader = LinearGradient(
            marginX, curY, marginX + contentW, curY + 74f,
            if (isHrp) {
                intArrayOf(0xFF881337.toInt(), 0xFFBE123C.toInt(), 0xFF9F1239.toInt())
            } else {
                intArrayOf(0xFF0F172A.toInt(), 0xFF134E4A.toInt(), 0xFF0F766E.toInt())
            },
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(headerRect, 12f, 12f, bgPaint)
        bgPaint.shader = null

        boldPaint.color = 0xFFFEF08A.toInt()
        boldPaint.textSize = 8.5f
        canvas.drawText(
            "GOVERNMENT OF GUJARAT • DEPARTMENT OF HEALTH & FAMILY WELFARE • TeCHO+ ANC SHIELD",
            marginX + 14f,
            curY + 18f,
            boldPaint
        )

        boldPaint.color = AndroidColor.WHITE
        boldPaint.textSize = 14.5f
        canvas.drawText(
            if (isHrp) {
                "HIGH-RISK OBSTETRIC REFERRAL & DIGITAL MAMTA SLIP"
            } else {
                "DIGITAL MAMTA CARD & MATERNAL CLINICAL SUMMARY SLIP"
            },
            marginX + 14f,
            curY + 38f,
            boldPaint
        )

        boldPaint.color = 0xFFCCFBF1.toInt()
        boldPaint.textSize = 10f
        canvas.drawText(
            "સગર્ભા માતાનું ડિજિટલ મમતા કાર્ડ અને FRU / CHC ઓબ્સ્ટેટ્રિક રેફરલ સમરી સ્લિપ",
            marginX + 14f,
            curY + 54f,
            boldPaint
        )

        textPaint.color = AndroidColor.WHITE
        textPaint.textSize = 8.5f
        canvas.drawText(
            "From: Sub-Centre ${woman.sc} (PHC ${woman.phc})   ➔   Referred To: $referredToFacility   |   Generated: $displayDate",
            marginX + 14f,
            curY + 67f,
            textPaint
        )

        curY += 82f

        // 2. High-Risk Status Alert Strip
        val stripRect = RectF(marginX, curY, marginX + contentW, curY + 30f)
        bgPaint.color = if (isHrp) 0xFFFFE4E6.toInt() else 0xFFECFDF5.toInt()
        canvas.drawRoundRect(stripRect, 8f, 8f, bgPaint)
        strokePaint.color = if (isHrp) 0xFFF43F5E.toInt() else 0xFF10B981.toInt()
        canvas.drawRoundRect(stripRect, 8f, 8f, strokePaint)

        boldPaint.color = if (isHrp) 0xFF9F1239.toInt() else 0xFF065F46.toInt()
        boldPaint.textSize = 10f
        val statusBannerText = if (woman.isCriticalHb) {
            "🚨 CLINICAL STATUS: SEVERE HIGH-RISK (ગંભીર એનિમિયા Hb < 7.0 g/dL) — URGENT FRU/CHC REFERRAL"
        } else if (woman.isHighRisk) {
            "⚠️ CLINICAL STATUS: HIGH-RISK PREGNANCY (હાઈ-રિસ્ક સગર્ભા - HRP) — SPECIALIST OBSTETRIC REVIEW"
        } else {
            "✓ CLINICAL STATUS: NORMAL ANC PROGRESSION (સામાન્ય સગર્ભાવસ્થા — નિયમિત મમતા ફોલો-અપ)"
        }
        canvas.drawText(statusBannerText, marginX + 12f, curY + 19f, boldPaint)
        curY += 38f

        fun drawSectionFrame(
            x: Float,
            y: Float,
            w: Float,
            h: Float,
            headerBgHex: Int,
            cardBgHex: Int,
            borderHex: Int,
            titleEnGu: String
        ) {
            val rect = RectF(x, y, x + w, y + h)
            bgPaint.color = cardBgHex
            canvas.drawRoundRect(rect, 10f, 10f, bgPaint)
            strokePaint.color = borderHex
            canvas.drawRoundRect(rect, 10f, 10f, strokePaint)

            val hRect = RectF(x, y, x + w, y + 24f)
            bgPaint.color = headerBgHex
            canvas.drawRoundRect(hRect, 10f, 10f, bgPaint)
            boldPaint.color = AndroidColor.WHITE
            boldPaint.textSize = 9.5f
            canvas.drawText(titleEnGu, x + 10f, y + 16f, boldPaint)
        }

        // 3. Row of 2 Side-by-Side Cards: Patient Demographics (Left) & Obstetric Profile (Right)
        val halfW = (contentW - 10f) / 2f
        val box1H = 128f
        val husbandName = extractHusbandName(woman.name)

        // Left: Patient Demographics
        drawSectionFrame(
            x = marginX,
            y = curY,
            w = halfW,
            h = box1H,
            headerBgHex = 0xFF0F766E.toInt(),
            cardBgHex = 0xFFF8FAFC.toInt(),
            borderHex = 0xFFCBD5E1.toInt(),
            titleEnGu = "1. PATIENT DEMOGRAPHICS (દર્દીની વિગત)"
        )
        var py = curY + 40f
        boldPaint.color = 0xFF0F172A.toInt()
        boldPaint.textSize = 10.5f
        canvas.drawText("Name (નામ): ${woman.name}", marginX + 10f, py, boldPaint)
        py += 17f
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 9f
        canvas.drawText("Husband (પતિનું નામ): $husbandName   |   Age (ઉંમર): ${woman.age} Years", marginX + 10f, py, textPaint)
        py += 16f
        monoPaint.color = 0xFF0F766E.toInt()
        monoPaint.textSize = 9f
        canvas.drawText("TeCHO / ANC ID: ${woman.id}", marginX + 10f, py, monoPaint)
        py += 16f
        canvas.drawText("Mobile (મોબાઈલ): ${woman.mobile.ifBlank { "-" }}  |  Husband: ${woman.husbandMobile.ifBlank { "-" }}", marginX + 10f, py, textPaint)
        py += 16f
        canvas.drawText("Facility: Sub-Centre ${woman.sc}, PHC ${woman.phc}  |  NamoShree: ${woman.namoshreeApproved}", marginX + 10f, py, textPaint)

        // Right: Obstetric Profile
        val rightX = marginX + halfW + 10f
        drawSectionFrame(
            x = rightX,
            y = curY,
            w = halfW,
            h = box1H,
            headerBgHex = 0xFF1D4ED8.toInt(),
            cardBgHex = 0xFFEFF6FF.toInt(),
            borderHex = 0xFFBFDBFE.toInt(),
            titleEnGu = "2. OBSTETRIC PROFILE (પ્રસૂતિ પ્રોફાઇલ)"
        )
        var oy = curY + 40f
        boldPaint.color = 0xFF1E3A8A.toInt()
        boldPaint.textSize = 10.5f
        canvas.drawText("Gravida / Para: G${woman.gravida} P${woman.para}   |   Trimester: T${woman.trimester}", rightX + 10f, oy, boldPaint)
        oy += 18f
        boldPaint.color = 0xFF0F172A.toInt()
        boldPaint.textSize = 9.5f
        canvas.drawText("LMP Date (છેલ્લું માસિક): ${woman.lmp}", rightX + 10f, oy, boldPaint)
        oy += 17f
        boldPaint.color = 0xFFBE123C.toInt()
        canvas.drawText("EDD Date (સંભવિત પ્રસૂતિ): ${woman.edd}", rightX + 10f, oy, boldPaint)
        oy += 17f
        textPaint.color = 0xFF1E293B.toInt()
        textPaint.textSize = 9f
        canvas.drawText("Gestational Age (ગર્ભ ઉંમર): ${woman.gestationalWeeks} Weeks ${woman.gestationalDays} Days", rightX + 10f, oy, textPaint)
        oy += 16f
        val estFetalWt = com.gp.ancshield.ui.components.GestationalStageCatalog.interpolateWeightGrams(
            woman.gestationalWeeks,
            woman.gestationalDays
        )
        canvas.drawText("Est. Fetal Weight (અંદાજિત શિશુ વજન): ~${estFetalWt} g", rightX + 10f, oy, textPaint)

        curY += box1H + 10f

        // 4. Section 3: Maternal Vitals Trend Across Visits (Hb, Weight, BP)
        val vitalsSnapshots = DigitalMamtaTimelineBuilder.buildVisitVitalsTrend(woman)
        val latestVital = vitalsSnapshots.lastOrNull { it.isRecorded } ?: vitalsSnapshots.first()
        val heightStr = if (woman.heightCm > 50.0) String.format(Locale.US, "%.0f cm", woman.heightCm) else "152 cm"
        val vitalsBoxH = 136f

        drawSectionFrame(
            x = marginX,
            y = curY,
            w = contentW,
            h = vitalsBoxH,
            headerBgHex = 0xFF0F172A.toInt(),
            cardBgHex = 0xFFFFFFFF.toInt(),
            borderHex = 0xFFCBD5E1.toInt(),
            titleEnGu = "3. MATERNAL VITALS TREND ACROSS VISITS (વાઈટલ્સ ટ્રેન્ડ — Hb • Weight • Blood Pressure)"
        )

        boldPaint.color = 0xFF0F172A.toInt()
        boldPaint.textSize = 9.5f
        canvas.drawText(
            "Latest Vitals (તાજેતરના વાઈટલ્સ):   Hemoglobin (Hb): ${String.format(Locale.US, "%.1f g/dL", latestVital.hbGdl)}   |   BP: ${latestVital.systolicBp}/${latestVital.diastolicBp} mmHg   |   Weight: ${String.format(Locale.US, "%.1f kg", latestVital.weightKg)}   |   Height: $heightStr",
            marginX + 12f,
            curY + 41f,
            boldPaint
        )

        // Draw 4 Visit Vitals Columns (ANC-1, ANC-2, ANC-3, ANC-4)
        val vColGap = 8f
        val vColW = (contentW - 24f - vColGap * 3) / 4f
        val vColY = curY + 50f
        val vColH = 76f

        vitalsSnapshots.forEachIndexed { idx, snap ->
            val vx = marginX + 12f + idx * (vColW + vColGap)
            val vRect = RectF(vx, vColY, vx + vColW, vColY + vColH)
            bgPaint.color = if (snap.isRecorded) 0xFFF0FDFA.toInt() else 0xFFF8FAFC.toInt()
            canvas.drawRoundRect(vRect, 7f, 7f, bgPaint)
            strokePaint.color = if (snap.isRecorded) 0xFF5EEAD4.toInt() else 0xFFE2E8F0.toInt()
            canvas.drawRoundRect(vRect, 7f, 7f, strokePaint)

            boldPaint.color = if (snap.isRecorded) 0xFF0F766E.toInt() else 0xFF64748B.toInt()
            boldPaint.textSize = 9f
            canvas.drawText(
                "${snap.visitLabel}${if (snap.isRecorded) " ✓" else " (Est.)"}",
                vx + 8f,
                vColY + 16f,
                boldPaint
            )

            boldPaint.color = if (snap.hbGdl < 7.0f) 0xFFBE123C.toInt() else if (snap.hbGdl < 11.0f) 0xFFB45309.toInt() else 0xFF047857.toInt()
            boldPaint.textSize = 9f
            canvas.drawText("Hb: ${String.format(Locale.US, "%.1f g/dL", snap.hbGdl)}", vx + 8f, vColY + 34f, boldPaint)

            textPaint.color = 0xFF1E293B.toInt()
            textPaint.textSize = 8.5f
            canvas.drawText("Weight (વજન): ${String.format(Locale.US, "%.1f kg", snap.weightKg)}", vx + 8f, vColY + 50f, textPaint)

            val bpBad = snap.systolicBp >= 140 || snap.diastolicBp >= 90
            boldPaint.color = if (bpBad) 0xFFBE123C.toInt() else 0xFF1D4ED8.toInt()
            boldPaint.textSize = 8.5f
            canvas.drawText("BP: ${snap.systolicBp}/${snap.diastolicBp} mmHg", vx + 8f, vColY + 66f, boldPaint)
        }

        curY += vitalsBoxH + 10f

        // 5. Section 4: Laboratory Results, Immunization & ANC Milestones
        val labBoxH = 148f
        drawSectionFrame(
            x = marginX,
            y = curY,
            w = contentW,
            h = labBoxH,
            headerBgHex = 0xFF4338CA.toInt(),
            cardBgHex = 0xFFF8FAFC.toInt(),
            borderHex = 0xFFCBD5E1.toInt(),
            titleEnGu = "4. LABORATORY RESULTS & DIGITAL MAMTA MILESTONES (લેબ ટેસ્ટ • રસીકરણ • ANC 1–4)"
        )

        var ly = curY + 40f
        boldPaint.color = 0xFF1E1B4B.toInt()
        boldPaint.textSize = 9.2f
        val bgRhText = "${woman.bgRhDone}${if (woman.rhVe.isNotBlank()) " (${woman.rhVe})" else ""}"
        canvas.drawText(
            "Lab Screening (લેબ ટેસ્ટ):   Blood Group/Rh: $bgRhText   |   HIV: ${woman.hivDone}   |   HBsAg: ${woman.hbsAgDone}   |   Sickle Cell: ${woman.sickleDone}",
            marginX + 12f,
            ly,
            boldPaint
        )
        ly += 18f
        boldPaint.color = 0xFF0F766E.toInt()
        canvas.drawText(
            "Immunization & Supplements (રસીકરણ):   Td-1: ${woman.td1}   |   Td-2 / Booster: ${woman.td2}   |   IFA (180) + Calcium (360): Active",
            marginX + 12f,
            ly,
            boldPaint
        )
        ly += 14f

        // 4 ANC Milestone Boxes inside Section 4
        val ancList = listOf(
            Triple("ANC-1 (≤12w)", woman.anc1Slot, woman.techoDate1),
            Triple("ANC-2 (14-26w)", woman.anc2Slot, woman.techoDate2),
            Triple("ANC-3 (28-34w)", woman.anc3Slot, woman.techoDate3),
            Triple("ANC-4 (36-40w)", woman.anc4Slot, woman.techoDate4)
        )
        ancList.forEachIndexed { idx, (label, slotInfo, recDate) ->
            val ax = marginX + 12f + idx * (vColW + vColGap)
            val aRect = RectF(ax, ly, ax + vColW, ly + 64f)
            val isDone = slotInfo.slot == com.gp.ancshield.data.VisitSlotType.DONE
            val isMissed = slotInfo.slot == com.gp.ancshield.data.VisitSlotType.MISSED
            bgPaint.color = when {
                isDone -> 0xFFECFDF5.toInt()
                isMissed -> 0xFFFFF1F2.toInt()
                else -> 0xFFFFFFFF.toInt()
            }
            canvas.drawRoundRect(aRect, 6f, 6f, bgPaint)
            strokePaint.color = when {
                isDone -> 0xFF6EE7B7.toInt()
                isMissed -> 0xFFFDA4AF.toInt()
                else -> 0xFFCBD5E1.toInt()
            }
            canvas.drawRoundRect(aRect, 6f, 6f, strokePaint)

            boldPaint.color = 0xFF0F172A.toInt()
            boldPaint.textSize = 8.8f
            canvas.drawText(label, ax + 7f, ly + 15f, boldPaint)

            boldPaint.color = when {
                isDone -> 0xFF047857.toInt()
                isMissed -> 0xFFBE123C.toInt()
                else -> 0xFFB45309.toInt()
            }
            boldPaint.textSize = 8.2f
            val stText = if (isDone) "✓ Done: $recDate" else slotInfo.label
            canvas.drawText(stText.take(22), ax + 7f, ly + 33f, boldPaint)

            textPaint.color = 0xFF475569.toInt()
            textPaint.textSize = 7.5f
            canvas.drawText("${slotInfo.windowStart}-${slotInfo.windowEnd}", ax + 7f, ly + 50f, textPaint)
        }

        curY += labBoxH + 10f

        // 6. Section 5: High-Risk Pregnancy (HRP) Reasons & FRU/CHC Referral Clinical Notes
        val hrpBoxH = 190f
        drawSectionFrame(
            x = marginX,
            y = curY,
            w = contentW,
            h = hrpBoxH,
            headerBgHex = if (isHrp) 0xFFBE123C.toInt() else 0xFF0F766E.toInt(),
            cardBgHex = if (isHrp) 0xFFFFF1F2.toInt() else 0xFFF0FDFA.toInt(),
            borderHex = if (isHrp) 0xFFFDA4AF.toInt() else 0xFF99F6E4.toInt(),
            titleEnGu = "5. HIGH-RISK REASONS & FRU / CHC OBSTETRIC REFERRAL PLAN (હાઈ-રિસ્ક કારણો અને રેફરલ ભલામણ)"
        )

        var ry = curY + 40f
        boldPaint.color = if (isHrp) 0xFF881337.toInt() else 0xFF065F46.toInt()
        boldPaint.textSize = 9.5f
        canvas.drawText("Identified Risk Factors (નોંધાયેલ જોખમી પરિબળો):", marginX + 12f, ry, boldPaint)
        ry += 16f

        val reasonsToDraw = if (woman.highRiskReasons.isNotEmpty()) {
            woman.highRiskReasons.take(4)
        } else {
            listOf("કોઈ હાઈ-રિસ્ક પરિબળ નથી — સામાન્ય સગર્ભાવસ્થા (Normal Low-Risk Pregnancy)")
        }
        textPaint.color = 0xFF1E293B.toInt()
        textPaint.textSize = 9f
        reasonsToDraw.forEach { reason ->
            canvas.drawText("• $reason", marginX + 16f, ry, textPaint)
            ry += 15f
        }

        ry += 4f
        val (actionGu, actionEn) = resolveRecommendedActionGuEn(woman)
        boldPaint.color = 0xFF0F172A.toInt()
        boldPaint.textSize = 9f
        canvas.drawText("Recommended Action (ગુજરાતી ક્લિનિકલ ભલામણ):", marginX + 12f, ry, boldPaint)
        ry += 14f
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 8.5f
        canvas.drawText(actionGu.take(105), marginX + 16f, ry, textPaint)
        ry += 15f
        boldPaint.color = 0xFF1E3A8A.toInt()
        boldPaint.textSize = 8.5f
        canvas.drawText("FRU/CHC Obstetric Plan: ${actionEn.take(98)}", marginX + 12f, ry, boldPaint)

        // Signature Row inside Section 5 bottom
        val sigY = curY + hrpBoxH - 12f
        boldPaint.color = 0xFF475569.toInt()
        boldPaint.textSize = 8.5f
        canvas.drawText("Referring Officer: ${AamProfileContext.displaySignature()}", marginX + 12f, sigY, boldPaint)
        val recvText = "Receiving MO / Gynecologist Signature (FRU/CHC): ______________________"
        val rtw = boldPaint.measureText(recvText)
        canvas.drawText(recvText, marginX + contentW - rtw - 12f, sigY, boldPaint)

        // Footer Watermark
        val footerY = pageHeight - 14f
        textPaint.color = 0xFF64748B.toInt()
        textPaint.textSize = 8f
        canvas.drawText(
            "ANC Shield Digital Mamta & Referral System • ${AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • Single-Page Clinical Summary",
            marginX,
            footerY,
            textPaint
        )

        pdf.finishPage(page)

        val cacheFile = try {
            val f = File(context.cacheDir, fileName)
            FileOutputStream(f).use { pdf.writeTo(it) }
            f
        } catch (_: Exception) {
            null
        }

        var downloadsUri: Uri? = null
        val savedLocationDisplay = "Downloads/$fileName"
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
                    resolver.openOutputStream(uri)?.use { pdf.writeTo(it) }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    downloadsUri = uri
                }
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                FileOutputStream(File(dir, fileName)).use { pdf.writeTo(it) }
            }
        } catch (_: Exception) {
        } finally {
            pdf.close()
        }

        return SavedPdfResult(
            fileName = fileName,
            savedLocationDisplay = savedLocationDisplay,
            cacheFile = cacheFile,
            downloadsUri = downloadsUri,
            recordCount = 1
        )
    }

    fun printSinglePageReferralSlip(
        context: Context,
        woman: CalculatedWomanData,
        referredToFacility: String = "FRU / CHC Obstetric Unit"
    ) {
        try {
            val webView = WebView(context)
            val html = buildSinglePageReferralHtml(woman, referredToFacility)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val jobName = "ANC_Referral_Slip_${woman.id}"
                    val adapter = webView.createPrintDocumentAdapter(jobName)
                    val attrs = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                        .build()
                    printManager?.print(jobName, adapter, attrs)
                }
            }
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        } catch (_: Exception) {
            val saved = saveSinglePageReferralSlipPdf(context, woman, referredToFacility)
            Toast.makeText(context, "PDF સેવ થઈ: ${saved.savedLocationDisplay}", Toast.LENGTH_LONG).show()
        }
    }

    private fun buildSinglePageReferralHtml(
        woman: CalculatedWomanData,
        referredToFacility: String
    ): String {
        val husbandName = extractHusbandName(woman.name)
        val vitals = DigitalMamtaTimelineBuilder.buildVisitVitalsTrend(woman)
        val latest = vitals.lastOrNull { it.isRecorded } ?: vitals.first()
        val (actionGu, actionEn) = resolveRecommendedActionGuEn(woman)
        val isHrp = woman.isHighRisk || woman.isCriticalHb
        val headerBg = if (isHrp) "#9F1239" else "#0F766E"
        val reasonsHtml = if (woman.highRiskReasons.isNotEmpty()) {
            woman.highRiskReasons.joinToString("") { "<li><b>$it</b></li>" }
        } else {
            "<li>Normal ANC Progression (સામાન્ય સગર્ભાવસ્થા)</li>"
        }
        val vitalsRows = vitals.joinToString("") { s ->
            "<td><b>${s.visitLabel}</b><br/>Hb: ${String.format(Locale.US, "%.1f", s.hbGdl)} g/dL<br/>Wt: ${String.format(Locale.US, "%.1f", s.weightKg)} kg<br/>BP: ${s.systolicBp}/${s.diastolicBp}</td>"
        }

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8"/>
            <style>
                body { font-family: sans-serif; font-size: 11px; color: #0F172A; margin: 16px; }
                .header { background: $headerBg; color: #fff; padding: 14px; border-radius: 10px; margin-bottom: 10px; }
                .grid2 { display: flex; gap: 10px; margin-bottom: 10px; }
                .card { flex: 1; border: 1px solid #CBD5E1; border-radius: 8px; padding: 10px; background: #F8FAFC; }
                .sec-title { font-weight: bold; color: $headerBg; margin-bottom: 6px; font-size: 12px; border-bottom: 1px solid #E2E8F0; padding-bottom: 4px; }
                table { width: 100%; border-collapse: collapse; margin-top: 6px; }
                td, th { border: 1px solid #CBD5E1; padding: 6px; text-align: left; }
            </style>
        </head>
        <body>
            <div class="header">
                <div style="font-size:10px;color:#FEF08A;font-weight:bold;">GOVERNMENT OF GUJARAT • TeCHO+ ANC SHIELD</div>
                <h2 style="margin:4px 0;">OBSTETRIC REFERRAL & DIGITAL MAMTA SUMMARY SLIP</h2>
                <div>From: Sub-Centre ${woman.sc} (PHC ${woman.phc}) ➔ Referred To: <b>$referredToFacility</b></div>
            </div>
            <div class="grid2">
                <div class="card">
                    <div class="sec-title">1. Patient Demographics (દર્દીની વિગત)</div>
                    <div><b>Name:</b> ${woman.name}</div>
                    <div><b>Husband Name:</b> $husbandName | <b>Age:</b> ${woman.age} yrs</div>
                    <div><b>TeCHO / ANC ID:</b> ${woman.id}</div>
                    <div><b>Mobile:</b> ${woman.mobile} | <b>Husband:</b> ${woman.husbandMobile}</div>
                </div>
                <div class="card">
                    <div class="sec-title">2. Obstetric Profile (પ્રસૂતિ પ્રોફાઇલ)</div>
                    <div><b>Gravida / Para:</b> G${woman.gravida} P${woman.para}</div>
                    <div><b>LMP:</b> ${woman.lmp} | <b>EDD:</b> <b style="color:#BE123C;">${woman.edd}</b></div>
                    <div><b>Gestational Age:</b> ${woman.gestationalWeeks}w ${woman.gestationalDays}d (Trimester T${woman.trimester})</div>
                    <div><b>Latest Vitals:</b> Hb ${String.format(Locale.US, "%.1f", latest.hbGdl)} g/dL | BP ${latest.systolicBp}/${latest.diastolicBp} | Wt ${String.format(Locale.US, "%.1f", latest.weightKg)} kg</div>
                </div>
            </div>
            <div class="card" style="margin-bottom:10px;">
                <div class="sec-title">3. Vitals Trend Across Visits (Hb • Weight • BP)</div>
                <table><tr>$vitalsRows</tr></table>
            </div>
            <div class="card" style="margin-bottom:10px;">
                <div class="sec-title">4. Lab Results & Immunization (લેબ ટેસ્ટ અને રસીકરણ)</div>
                <div><b>Blood Group/Rh:</b> ${woman.bgRhDone} ${woman.rhVe} | <b>HIV:</b> ${woman.hivDone} | <b>HBsAg:</b> ${woman.hbsAgDone} | <b>Sickle Cell:</b> ${woman.sickleDone}</div>
                <div style="margin-top:4px;"><b>Td-1:</b> ${woman.td1} | <b>Td-2:</b> ${woman.td2} | <b>ANC 1-4:</b> ${woman.techoDate1} / ${woman.techoDate2} / ${woman.techoDate3} / ${woman.techoDate4}</div>
            </div>
            <div class="card">
                <div class="sec-title">5. High-Risk Reason & FRU/CHC Referral Plan (હાઈ-રિસ્ક કારણ અને ભલામણ)</div>
                <ul>$reasonsHtml</ul>
                <div><b>ગુજરાતી ભલામણ:</b> $actionGu</div>
                <div style="margin-top:4px;"><b>Clinical Plan:</b> $actionEn</div>
                <div style="margin-top:16px;display:flex;justify-content:space-between;">
                    <span><b>Referred By:</b> ${AamProfileContext.displaySignature()}</span>
                    <span><b>Receiving MO / Gynecologist (FRU/CHC):</b> ____________________</span>
                </div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }
}
