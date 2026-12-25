package com.gp.ancshield.domain

import android.content.ClipData
import android.content.ClipboardManager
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
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.gp.ancshield.R
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.MHMetrics
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class MonthlySummaryResponse(
    val report: String,
    val generatedAt: String,
    val month: String,
    val subcenter: String,
    val phc: String,
    val totalRegistered: Int,
    val highRiskCount: Int,
    val severeAnemiaCount: Int,
    val moderateAnemiaCount: Int,
    val missedCount: Int,
    val dueNowCount: Int,
    val anc1Pct: Int,
    val anc4Pct: Int,
    val tdCoveragePct: Int,
    val labPendingCount: Int,
    val namoPendingCount: Int
)

data class PdfCompartmentOption(
    val key: String,
    val titleGu: String,
    val shortTitleGu: String,
    val slug: String,
    val descriptionGu: String,
    val accentHex: Int,
    val badgeBgHex: Int,
    val items: List<CalculatedWomanData>
) {
    val count: Int get() = items.size
}

data class SavedPdfResult(
    val fileName: String,
    val savedLocationDisplay: String,
    val cacheFile: File?,
    val downloadsUri: Uri?,
    val recordCount: Int
)

object InbuiltReportGenerator {

    fun getCompartmentOptions(records: List<CalculatedWomanData>): List<PdfCompartmentOption> {
        return listOf(
            PdfCompartmentOption(
                key = "all",
                titleGu = "તમામ સગર્ભા બહેનો (All Records)",
                shortTitleGu = "તમામ (All)",
                slug = "All_Pregnant_Women",
                descriptionGu = "સબસેન્ટર Morjadi નો સંપૂર્ણ રજીસ્ટર્ડ અહેવાલ",
                accentHex = 0xFF0F766E.toInt(),
                badgeBgHex = 0xFFCCFBF1.toInt(),
                items = records
            ),
            PdfCompartmentOption(
                key = "missed",
                titleGu = "ચૂકી ગયેલ મુલાકાત (Missed Visits)",
                shortTitleGu = "ચૂકી ગયેલ (Missed)",
                slug = "Missed_Visits",
                descriptionGu = "વિઝિટ મુદત વીતી ગઈ - ત્વરિત ગૃહ મુલાકાત અને એન્ટ્રી જરૂરી",
                accentHex = 0xFFBE123C.toInt(),
                badgeBgHex = 0xFFFFE4E6.toInt(),
                items = records.filter { it.hasMissedVisit }
            ),
            PdfCompartmentOption(
                key = "due",
                titleGu = "હાલમાં ચાલુ મુલાકાત (Active Visit Time)",
                shortTitleGu = "હાલમાં ચાલુ (Visit Time)",
                slug = "Active_Visit_Time",
                descriptionGu = "આ બંને તારીખ વચ્ચે TeCHO+ માં એન્ટ્રી કરવી",
                accentHex = 0xFFB45309.toInt(),
                badgeBgHex = 0xFFFEF3C7.toInt(),
                items = records.filter { it.hasActiveVisitTime }
            ),
            PdfCompartmentOption(
                key = "upcoming_3days",
                titleGu = "આગામી ૩ દિવસમાં શરૂ (Upcoming in 3 Days)",
                shortTitleGu = "આગામી ૩ દિવસમાં",
                slug = "Upcoming_3_Days",
                descriptionGu = "૩ દિવસ અગાઉ મુલાકાત પૂર્વ તૈયારી સ્લોટ",
                accentHex = 0xFF1D4ED8.toInt(),
                badgeBgHex = 0xFFDBEAFE.toInt(),
                items = records.filter { it.hasUpcoming3Days }
            ),
            PdfCompartmentOption(
                key = "hrp",
                titleGu = "હાઈ રિસ્ક સગર્ભાવસ્થા (High Risk HRP)",
                shortTitleGu = "High Risk HRP",
                slug = "High_Risk_HRP",
                descriptionGu = "જોખમી સગર્ભા - એનિમિયા, ઉંમર જોખમ, Rh નેગેટિવ વગેરે",
                accentHex = 0xFF9F1239.toInt(),
                badgeBgHex = 0xFFFFE4E6.toInt(),
                items = records.filter { it.isHighRisk }
            ),
            PdfCompartmentOption(
                key = "critical_hb",
                titleGu = "ગંભીર એનિમિયા (Severe Hb < 7 gm%)",
                shortTitleGu = "ગંભીર એનિમિયા (<7)",
                slug = "Severe_Anemia_Critical",
                descriptionGu = "તાત્કાલિક CHC/FRU રેફરલ અને IV Iron / Blood Transfusion",
                accentHex = 0xFF881337.toInt(),
                badgeBgHex = 0xFFFECDD3.toInt(),
                items = records.filter { it.isCriticalHb }
            ),
            PdfCompartmentOption(
                key = "anemia",
                titleGu = "મધ્યમ એનિમિયા (Moderate Hb 7-9.9 gm%)",
                shortTitleGu = "મધ્યમ એનિમિયા (7-9.9)",
                slug = "Moderate_Anemia",
                descriptionGu = "ડબલ ડોઝ IFA ટેબ્લેટ (રોજ 2 ગોળી) અને પોષણ ફોલો-અપ",
                accentHex = 0xFF92400E.toInt(),
                badgeBgHex = 0xFFFEF3C7.toInt(),
                items = records.filter { it.moderateHb.isNotBlank() && it.moderateHb != "-" && !it.isCriticalHb }
            ),
            PdfCompartmentOption(
                key = "t1",
                titleGu = "પ્રથમ ત્રિમાસિક (1st Trimester: 1-12 Weeks)",
                shortTitleGu = "1st Trimester (T1)",
                slug = "1st_Trimester",
                descriptionGu = "વહેલી સગર્ભાવસ્થા નોંધણી અને ફોલિક એસિડ પૂરકતા",
                accentHex = 0xFF0F766E.toInt(),
                badgeBgHex = 0xFFCCFBF1.toInt(),
                items = records.filter { it.trimester == 1 }
            ),
            PdfCompartmentOption(
                key = "t2",
                titleGu = "દ્વિતીય ત્રિમાસિક (2nd Trimester: 13-28 Weeks)",
                shortTitleGu = "2nd Trimester (T2)",
                slug = "2nd_Trimester",
                descriptionGu = "TD રસીકરણ, IFA & કેલ્શિયમ વિતરણ, એનોમલી સ્કેન",
                accentHex = 0xFF0369A1.toInt(),
                badgeBgHex = 0xFFE0F2FE.toInt(),
                items = records.filter { it.trimester == 2 }
            ),
            PdfCompartmentOption(
                key = "t3",
                titleGu = "તૃતીય ત્રિમાસિક (3rd Trimester: 29-40 Weeks)",
                shortTitleGu = "3rd Trimester (T3)",
                slug = "3rd_Trimester",
                descriptionGu = "સંસ્થાકીય પ્રસૂતિ તૈયારી અને 108 એમ્બ્યુલન્સ લિંકેજ",
                accentHex = 0xFF4338CA.toInt(),
                badgeBgHex = 0xFFE0E7FF.toInt(),
                items = records.filter { it.trimester == 3 }
            ),
            PdfCompartmentOption(
                key = "namo_pending",
                titleGu = "નમોશ્રી યોજના ફોર્મ બાકી (Namo Shree Pending)",
                shortTitleGu = "નમોશ્રી બાકી",
                slug = "NamoShree_Pending",
                descriptionGu = "સરકારી સહાય માટે દસ્તાવેજ ચકાસણી અને ઓનલાઇન મંજૂરી બાકી",
                accentHex = 0xFF6B21A8.toInt(),
                badgeBgHex = 0xFFF3E8FF.toInt(),
                items = records.filter { !it.namoshreeApproved.equals("Yes", true) }
            ),
            PdfCompartmentOption(
                key = "age_risk",
                titleGu = "વય જોખમ (<19 અથવા ≥35 વર્ષ)",
                shortTitleGu = "વય જોખમ (<19 / ≥35)",
                slug = "Maternal_Age_Risk",
                descriptionGu = "કિશોર સગર્ભા અથવા વધુ ઉંમરની સગર્ભા બહેનો",
                accentHex = 0xFFBE123C.toInt(),
                badgeBgHex = 0xFFFFE4E6.toInt(),
                items = records.filter { it.age < 19 || it.age >= 35 }
            ),
            PdfCompartmentOption(
                key = "lab_no",
                titleGu = "લેબોરેટરી સ્ક્રિનિંગ બાકી (Lab Pending)",
                shortTitleGu = "લેબ ટેસ્ટ બાકી",
                slug = "Lab_Screening_Pending",
                descriptionGu = "HIV, HBsAg, Sickle Cell અથવા Blood Group ટેસ્ટ બાકી",
                accentHex = 0xFF0F766E.toInt(),
                badgeBgHex = 0xFFCCFBF1.toInt(),
                items = records.filter {
                    !it.bgRhDone.equals("Yes", true) ||
                        !it.hivDone.equals("Yes", true) ||
                        !it.hbsAgDone.equals("Yes", true) ||
                        !it.sickleDone.equals("Yes", true)
                }
            )
        )
    }

    fun generateInbuiltMonthlySummary(
        month: String = "Current Month (ચાલુ માસ)",
        subcenter: String = AamProfileContext.displayShortCentreName("AAM Centre"),
        phc: String = AamProfileContext.displayPhcName(""),
        metrics: MHMetrics,
        records: List<CalculatedWomanData>,
        language: String = "bilingual",
        reportType: String = "comprehensive",
        customNotes: String = ""
    ): MonthlySummaryResponse {
        val total = if (metrics.totalRegistered > 0) metrics.totalRegistered else records.size.coerceAtLeast(1)
        val anc1Pct = ((metrics.anc1Done.toDouble() / total) * 100.0).roundToInt()
        val anc2Pct = ((metrics.anc2Done.toDouble() / total) * 100.0).roundToInt()
        val anc3Pct = ((metrics.anc3Done.toDouble() / total) * 100.0).roundToInt()
        val anc4Pct = ((metrics.anc4Done.toDouble() / total) * 100.0).roundToInt()
        val missedCount = metrics.ancMissedCount
        val dueNowCount = metrics.ancVisitTimeNow

        val severeWomen = records.filter { it.isCriticalHb }
        val moderateWomen = records.filter { it.moderateHb.isNotBlank() && it.moderateHb != "-" && !it.isCriticalHb }
        val ageRiskWomen = records.filter { it.age < 19 || it.age >= 35 }
        val namoPendingWomen = records.filter { !it.namoshreeApproved.equals("Yes", true) }
        val labPendingWomen = records.filter {
            !it.bgRhDone.equals("Yes", true) ||
                !it.hivDone.equals("Yes", true) ||
                !it.hbsAgDone.equals("Yes", true) ||
                !it.sickleDone.equals("Yes", true)
        }

        val todayStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        val reportTypeLabel = when (reportType) {
            "action_plan" -> "Priority Field Action Plan (પ્રાથમિકતા એક્શન પ્લાન)"
            "hrp_focus" -> "High-Risk & Anemia Focus (હાઈ-રિસ્ક અને એનિમિયા વિશેષ)"
            "mamta_day" -> "Mamta Diwas Micro-Plan (મમતા દિવસ આયોજન)"
            else -> "Comprehensive Monthly Review (સંપૂર્ણ માસિક સમીક્ષા)"
        }

        val reportText = if (language == "en") {
            buildString {
                appendLine("📋 SUB-CENTRE MATERNAL HEALTH MONTHLY REVIEW & ACTION PLAN")
                appendLine("Sub-Centre: $subcenter | PHC: $phc | Review Period: $month")
                appendLine("Generated On: $todayStr | Focus: $reportTypeLabel")
                appendLine()
                appendLine("1. 📊 Executive Summary & Key Performance Indicators (KPIs)")
                appendLine("• Total Registered Beneficiaries: **$total** pregnant women")
                appendLine("• Trimester Distribution: 1st Trimester: **${metrics.trimester1}** | 2nd Trimester: **${metrics.trimester2}** | 3rd Trimester: **${metrics.trimester3}**")
                appendLine("• ANC Checkup Coverage: ANC-1: **${metrics.anc1Done}** ($anc1Pct%) | ANC-2: **${metrics.anc2Done}** ($anc2Pct%) | ANC-3: **${metrics.anc3Done}** ($anc3Pct%) | ANC-4: **${metrics.anc4Done}** ($anc4Pct%)")
                appendLine("• Visit Window Status: Active Now: **$dueNowCount** | Missed Visits: **$missedCount** | Upcoming in 3 Days: **${metrics.ancUpcoming3DaysCount}**")
                appendLine("• Immunization Coverage: TD-1: **${metrics.td1CoverageRate}%** | TD-2/Booster: **${metrics.td2CoverageRate}%**")
                appendLine("• Namo Shree Scheme: Approved: **${metrics.namoshreeApprovedCount}** | Pending Verification: **${namoPendingWomen.size}**")
                appendLine()
                appendLine("2. 🚨 High-Risk Pregnancy (HRP) & Critical Anemia Line-List")
                appendLine("• Severe Anemia (Hb < 7 gm%): **${severeWomen.size}** critical cases requiring immediate MO referral")
                severeWomen.forEach { w ->
                    appendLine("  ⚠️ **${w.name}** (${w.id}) | Hb: **${w.severeHb}** | GA: ${w.gestationalAgeText} | EDD: ${w.edd} | Mobile: ${w.mobile}")
                }
                appendLine("• Moderate Anemia (7–9.9 gm%): **${moderateWomen.size}** mothers on therapeutic double-dose IFA (2 tablets daily)")
                moderateWomen.take(8).forEach { w ->
                    appendLine("  • **${w.name}** (${w.id}) | Hb: ${w.moderateHb} | EDD: ${w.edd} | Mobile: ${w.mobile}")
                }
                appendLine("• Maternal Age Risk (<19 or ≥35 yrs): **${ageRiskWomen.size}** mothers")
                appendLine()
                appendLine("3. 🎯 Priority Field Action Plan for CHO & ANM ($subcenter)")
                appendLine("1) Immediate MO Referral & IV Iron Sucrose / Blood Transfusion linkage for **${severeWomen.size}** severe anemia mothers.")
                appendLine("2) Conduct home visits via ASHA for **$missedCount** missed ANC cases and **$dueNowCount** active window mothers before Mamta Diwas.")
                appendLine("3) Complete pending laboratory investigations (HIV, HBsAg, Sickle Cell, Blood Group) for **${labPendingWomen.size}** beneficiaries.")
                appendLine("4) Expedite Namo Shree portal verification for **${namoPendingWomen.size}** pending mothers.")
                if (customNotes.isNotBlank()) {
                    appendLine()
                    appendLine("4. 📝 CHO Special Field Notes")
                    appendLine(customNotes)
                }
                appendLine()
                appendLine("Prepared By: ${AamProfileContext.displaySignature()}")
            }
        } else {
            buildString {
                appendLine("📋 પેટાકેન્દ્ર માતૃત્વ આરોગ્ય માસિક સમીક્ષા અને એક્શન પ્લાન")
                appendLine("પેટાકેન્દ્ર (Sub-Centre): $subcenter | PHC: $phc | માસ: $month")
                appendLine("અહેવાલ તારીખ: $todayStr | સમીક્ષા પ્રકાર: $reportTypeLabel")
                appendLine()
                appendLine("૧. 📊 મુખ્ય આંકડાકીય સારાંશ (Key Performance Indicators)")
                appendLine("• કુલ નોંધાયેલ સગર્ભા બહેનો: **$total**")
                appendLine("• ત્રિમાસિક મુજબ વર્ગીકરણ: પ્રથમ (T1): **${metrics.trimester1}** | બીજું (T2): **${metrics.trimester2}** | ત્રીજું (T3): **${metrics.trimester3}**")
                appendLine("• ANC તપાસ કવરેજ: ANC-1: **${metrics.anc1Done}** ($anc1Pct%) | ANC-2: **${metrics.anc2Done}** ($anc2Pct%) | ANC-3: **${metrics.anc3Done}** ($anc3Pct%) | ANC-4: **${metrics.anc4Done}** ($anc4Pct%)")
                appendLine("• હાલમાં ચાલુ મુલાકાત સમય (Visit Time): **$dueNowCount** બહેનો")
                appendLine("• મુદત વીતી ગયેલ (Missed ANC): **$missedCount** બહેનો")
                appendLine("• આગામી ૩ દિવસમાં શરૂ થતી મુલાકાત: **${metrics.ancUpcoming3DaysCount}** બહેનો")
                appendLine()
                appendLine("૨. 🚨 હાઈ-રિસ્ક સગર્ભા (HRP) અને ગંભીર એનિમિયા યાદી")
                appendLine("• ગંભીર એનિમિયા (Severe Hb < 7 gm%): **${severeWomen.size}** બહેનો (તાત્કાલિક રેફરલ)")
                severeWomen.forEach { w ->
                    appendLine("  ⚠️ **${w.name}** (${w.id}) | Hb: **${w.severeHb}** | ગર્ભ ઉંમર: ${w.gestationalAgeText} | EDD: ${w.edd} | મોબાઈલ: ${w.mobile}")
                }
                appendLine("• મધ્યમ એનિમિયા (7 થી 9.9 gm%): **${moderateWomen.size}** બહેનો (ડબલ ડૉઝ IFA સારવાર)")
                moderateWomen.take(8).forEach { w ->
                    appendLine("  • **${w.name}** (${w.id}) | Hb: ${w.moderateHb} | EDD: ${w.edd} | મોબાઈલ: ${w.mobile}")
                }
                appendLine("• ઉંમર જોખમ (<19 અથવા ≥35 વર્ષ): **${ageRiskWomen.size}** બહેનો")
                appendLine()
                appendLine("૩. 💉 રસીકરણ, લેબ ટેસ્ટ અને નમોશ્રી યોજના પ્રગતિ")
                appendLine("• TD-1 કવરેજ: **${metrics.td1CoverageRate}%** | TD-2/Booster કવરેજ: **${metrics.td2CoverageRate}%**")
                appendLine("• લેબ ટેસ્ટ કવરેજ: BgRh: **${metrics.bgRhCoverageRate}%** | HIV: **${metrics.hivCoverageRate}%** | HBsAg: **${metrics.hbsAgCoverageRate}%** | Sickle: **${metrics.sickleCoverageRate}%**")
                appendLine("• લેબ ટેસ્ટ બાકી બહેનો: **${labPendingWomen.size}**")
                appendLine("• નમોશ્રી યોજના મંજૂર: **${metrics.namoshreeApprovedCount}** | મંજૂરી બાકી: **${namoPendingWomen.size}**")
                appendLine()
                appendLine("૪. 🎯 આગામી મમતા દિવસ માટે પ્રાથમિકતા એક્શન પ્લાન (Action Plan)")
                appendLine("૧) ગંભીર એનિમિયા ધરાવતી **${severeWomen.size}** બહેનોનું PHC/CHC ખાતે મેડિકલ ઓફિસર દ્વારા તપાસ અને IV Iron Sucrose / Blood Transfusion ફોલો-અપ.")
                appendLine("૨) હાલમાં ચાલુ મુદતવાળી **$dueNowCount** બહેનો અને મુદત વીતી ગયેલ **$missedCount** બહેનોનો આશાબેન મારફતે સંપર્ક કરી TeCHO+ માં એન્ટ્રી પૂર્ણ કરવી.")
                appendLine("૩) બાકી રહેલ **${labPendingWomen.size}** બહેનોના HIV, HBsAg, Sickle Cell અને Blood Group ટેસ્ટ પૂર્ણ કરવા.")
                appendLine("૪) નમોશ્રી યોજના હેઠળ બાકી રહેલ **${namoPendingWomen.size}** બહેનોના દસ્તાવેજ ચકાસણી કરી ઓનલાઇન મંજૂરી મેળવવી.")
                if (customNotes.isNotBlank()) {
                    appendLine()
                    appendLine("૫. 📝 CHO નોંધ / વિશેષ સૂચના")
                    appendLine(customNotes)
                }
                appendLine()
                appendLine("તૈયાર કરનાર: ${AamProfileContext.displaySignature()}")
            }
        }

        return MonthlySummaryResponse(
            report = reportText,
            generatedAt = todayStr,
            month = month,
            subcenter = subcenter,
            phc = phc,
            totalRegistered = total,
            highRiskCount = metrics.highRiskCount,
            severeAnemiaCount = severeWomen.size,
            moderateAnemiaCount = moderateWomen.size,
            missedCount = missedCount,
            dueNowCount = dueNowCount,
            anc1Pct = anc1Pct,
            anc4Pct = anc4Pct,
            tdCoveragePct = metrics.td2CoverageRate,
            labPendingCount = labPendingWomen.size,
            namoPendingCount = namoPendingWomen.size
        )
    }

    fun stripMarkdownFormatting(raw: String): String {
        return raw.lines().joinToString("\n") { line ->
            val trimmed = line.trim()
            if (trimmed.matches(Regex("^[-=_*]{3,}$"))) {
                ""
            } else {
                line
                    .replace(Regex("^\\s*#{1,6}\\s*"), "")
                    .replace(Regex("\\*\\*\\*(.+?)\\*\\*\\*"), "$1")
                    .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
                    .replace(Regex("__(.+?)__"), "$1")
                    .replace(Regex("(?<!\\*)\\*([^*\n]+)\\*(?!\\*)"), "$1")
                    .replace(Regex("`([^`\n]+)`"), "$1")
                    .replace("***", "")
                    .replace("**", "")
            }
        }.replace(Regex("\n{3,}"), "\n\n").trim()
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cleanText = stripMarkdownFormatting(text)
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, cleanText))
    }

    fun shareText(context: Context, title: String, text: String) {
        val cleanText = stripMarkdownFormatting(text)
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, cleanText)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            copyToClipboard(context, title, cleanText)
            Toast.makeText(context, "મેસેજ ક્લિપબોર્ડમાં કૉપિ થયો!", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsAppReminder(context: Context, phoneRaw: String, message: String) {
        val digits = phoneRaw.filter { it.isDigit() }
        if (digits.length < 10) {
            shareText(context, "ANC Reminder", message)
            return
        }
        val formattedPhone = if (digits.length == 10) "91$digits" else digits
        try {
            val uri = Uri.parse("https://wa.me/$formattedPhone?text=${Uri.encode(message)}")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            shareText(context, "ANC Reminder", message)
        }
    }

    fun dialPhoneNumber(context: Context, phoneRaw: String) {
        val digits = phoneRaw.filter { it.isDigit() }
        if (digits.isEmpty()) {
            Toast.makeText(context, "મોબાઈલ નંબર ઉપલબ્ધ નથી", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard(context, "Phone", digits)
            Toast.makeText(context, "નંબર કૉપિ થયો: $digits", Toast.LENGTH_SHORT).show()
        }
    }

    // =========================================================================
    // COLOURFUL FULL-INFORMATION VECTOR PDF GENERATOR & DIRECT DEVICE SAVER
    // =========================================================================
    fun buildColorfulPdfDocument(
        context: Context,
        title: String,
        records: List<CalculatedWomanData>,
        subcenter: String = AamProfileContext.displayShortCentreName("AAM Centre"),
        phc: String = AamProfileContext.displayPhcName(""),
        headerConfig: PdfHeaderConfig = PdfHeaderConfigStore.load(context)
    ): PdfDocument {
        val pdf = PdfDocument()
        val pageWidth = 1120 // High-res A4 Landscape width
        val pageHeight = 792 // High-res A4 Landscape height

        val gujaratiTypeface: Typeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_gujarati) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val boldGujaratiTypeface = Typeface.create(gujaratiTypeface, Typeface.BOLD)
        val monoTypeface = try {
            ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
        } catch (_: Exception) {
            Typeface.MONOSPACE
        }

        // Compute KPIs for Page 1 KPI bar
        val totalCount = records.size
        val hrpCount = records.count { it.isHighRisk }
        val severeCount = records.count { it.isCriticalHb }
        val modCount = records.count { it.moderateHb.isNotBlank() && it.moderateHb != "-" && !it.isCriticalHb }
        val activeCount = records.count { it.hasActiveVisitTime }
        val missedCount = records.count { it.hasMissedVisit }
        val t1Count = records.count { it.trimester == 1 }
        val t2Count = records.count { it.trimester == 2 }
        val t3Count = records.count { it.trimester == 3 }
        val namoPending = records.count { !it.namoshreeApproved.equals("Yes", true) }

        val dateStamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())

        // Split rows across pages: Page 1 has 12 rows (to fit header + KPI bar), subsequent pages have 14 rows
        val pageChunks = mutableListOf<List<Pair<Int, CalculatedWomanData>>>()
        val indexedRecords = records.mapIndexed { idx, r -> (idx + 1) to r }
        if (indexedRecords.isEmpty()) {
            pageChunks.add(emptyList())
        } else {
            val firstChunk = indexedRecords.take(12)
            pageChunks.add(firstChunk)
            var remaining = indexedRecords.drop(12)
            while (remaining.isNotEmpty()) {
                pageChunks.add(remaining.take(14))
                remaining = remaining.drop(14)
            }
        }

        val totalPages = pageChunks.size

        // Column definitions (total width = 1084, margins = 18 left + 18 right = 1120)
        data class ColSpec(val title: String, val width: Float)
        val cols = listOf(
            ColSpec("#", 26f),
            ColSpec("TeCHO ID", 82f),
            ColSpec("સગર્ભાનું નામ & ઉંમર", 142f),
            ColSpec("મોબાઈલ", 76f),
            ColSpec("LMP / EDD / ગર્ભ", 96f),
            ColSpec("જોખમ (HRP)", 74f),
            ColSpec("ANC 1 (≤12w)", 88f),
            ColSpec("ANC 2 (14-26w)", 88f),
            ColSpec("ANC 3 (28-34w)", 88f),
            ColSpec("ANC 4 (36-40w)", 88f),
            ColSpec("TD રસીકરણ", 74f),
            ColSpec("Hb & લેબ ટેસ્ટ", 94f),
            ColSpec("નમોશ્રી / બાકી", 68f)
        )

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = gujaratiTypeface
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldGujaratiTypeface
            isFakeBoldText = true
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = monoTypeface
            isFakeBoldText = true
        }

        fun drawPill(
            canvas: Canvas,
            x: Float,
            y: Float,
            w: Float,
            h: Float,
            fillColor: Int,
            borderColor: Int?,
            text: String,
            textColor: Int,
            textSize: Float = 7.5f
        ) {
            val rect = RectF(x, y, x + w, y + h)
            bgPaint.shader = null
            bgPaint.color = fillColor
            canvas.drawRoundRect(rect, 4f, 4f, bgPaint)
            if (borderColor != null) {
                strokePaint.color = borderColor
                strokePaint.strokeWidth = 0.8f
                canvas.drawRoundRect(rect, 4f, 4f, strokePaint)
            }
            boldPaint.color = textColor
            boldPaint.textSize = textSize
            val tw = boldPaint.measureText(text)
            val tx = x + ((w - tw) / 2f).coerceAtLeast(2f)
            val ty = y + (h / 2f) + (textSize * 0.35f)
            canvas.drawText(text, tx, ty, boldPaint)
        }

        pageChunks.forEachIndexed { pageIdx, rowsOnPage ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIdx + 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            // Page White Background
            bgPaint.shader = null
            bgPaint.color = AndroidColor.WHITE
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

            var currentY = 16f
            val marginX = 18f
            val contentWidth = pageWidth - marginX * 2

            if (pageIdx == 0) {
                // 1. Rich Gradient Header Banner on Page 1
                val headerRect = RectF(marginX, currentY, marginX + contentWidth, currentY + 62f)
                bgPaint.shader = LinearGradient(
                    marginX,
                    currentY,
                    marginX + contentWidth,
                    currentY + 62f,
                    intArrayOf(0xFF0F766E.toInt(), 0xFF115E59.toInt(), 0xFF064E3B.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(headerRect, 10f, 10f, bgPaint)
                bgPaint.shader = null

                // White ANC Emblem Box on left
                val logoRect = RectF(marginX + 12f, currentY + 11f, marginX + 52f, currentY + 51f)
                bgPaint.color = AndroidColor.WHITE
                canvas.drawRoundRect(logoRect, 8f, 8f, bgPaint)
                boldPaint.color = 0xFF0F766E.toInt()
                boldPaint.textSize = 11f
                canvas.drawText("ANC", marginX + 20f, currentY + 29f, boldPaint)
                boldPaint.color = 0xFFE11D48.toInt()
                boldPaint.textSize = 8f
                canvas.drawText("TeCHO+", marginX + 16f, currentY + 42f, boldPaint)

                // Gov badge + Title + Subtitle
                val titleX = marginX + 64f
                drawPill(
                    canvas = canvas,
                    x = titleX,
                    y = currentY + 8f,
                    w = 275f,
                    h = 14f,
                    fillColor = 0x33FFFFFF,
                    borderColor = null,
                    text = "ગુજરાત સરકાર • આરોગ્ય અને પરિવાર કલ્યાણ વિભાગ • TeCHO+",
                    textColor = AndroidColor.WHITE,
                    textSize = 7.5f
                )
                boldPaint.color = AndroidColor.WHITE
                boldPaint.textSize = 15f
                canvas.drawText(
                    "સગર્ભા બહેનોનો અહેવાલ & MH Concurrent Section",
                    titleX,
                    currentY + 38f,
                    boldPaint
                )
                textPaint.color = 0xFFCCFBF1.toInt()
                textPaint.textSize = 9f
                val subLine = headerConfig.subtitleLine()
                canvas.drawText(
                    subLine.take(96),
                    titleX,
                    currentY + 53f,
                    textPaint
                )

                // Right side Compartment Yellow Pill (optional) + Month/Date Timestamp
                if (headerConfig.showFilterTag) {
                    val compPillText = "${title.take(36)} ($totalCount)"
                    val compPillW = (boldPaint.measureText(compPillText) * 0.75f).coerceIn(170f, 290f)
                    drawPill(
                        canvas = canvas,
                        x = marginX + contentWidth - compPillW - 12f,
                        y = currentY + 10f,
                        w = compPillW,
                        h = 20f,
                        fillColor = 0xFFFEF08A.toInt(),
                        borderColor = 0xFFFDE047.toInt(),
                        text = compPillText,
                        textColor = 0xFF854D0E.toInt(),
                        textSize = 9f
                    )
                }
                textPaint.color = 0xFFE2E8F0.toInt()
                textPaint.textSize = 8.2f
                val dateRightText = if (headerConfig.showPrintDateAndSignature) {
                    "જનરેટ: $dateStamp • પાનું ${pageIdx + 1}/$totalPages"
                } else {
                    "${headerConfig.safeReportMonthYear} • પાનું ${pageIdx + 1}/$totalPages"
                }
                val dtw = textPaint.measureText(dateRightText)
                canvas.drawText(
                    dateRightText,
                    marginX + contentWidth - dtw - 12f,
                    currentY + 48f,
                    textPaint
                )

                currentY += 70f

                // 2. 7-Card Colourful KPI Summary Bar
                data class KpiBoxSpec(
                    val label: String,
                    val value: String,
                    val bgHex: Int,
                    val borderHex: Int,
                    val valHex: Int
                )
                val kpiBoxes = listOf(
                    KpiBoxSpec("કુલ સગર્ભા (TOTAL)", "$totalCount", 0xFFF0FDFA.toInt(), 0xFF99F6E4.toInt(), 0xFF0F766E.toInt()),
                    KpiBoxSpec("હાઈ રિસ્ક (HRP)", "$hrpCount", 0xFFFEF2F2.toInt(), 0xFFFECACA.toInt(), 0xFFDC2626.toInt()),
                    KpiBoxSpec("એનિમિયા (ગંભીર/મધ્યમ)", "$severeCount / $modCount", 0xFFFFF1F2.toInt(), 0xFFFECDD3.toInt(), 0xFFBE123C.toInt()),
                    KpiBoxSpec("હાલમાં ચાલુ (VISIT)", "$activeCount", 0xFFFFFBEB.toInt(), 0xFFFDE68A.toInt(), 0xFFD97706.toInt()),
                    KpiBoxSpec("ચૂકી ગયેલ (MISSED)", "$missedCount", 0xFFFFE4E6.toInt(), 0xFFFECDD3.toInt(), 0xFF9F1239.toInt()),
                    KpiBoxSpec("ત્રિમાસિક (T1/T2/T3)", "$t1Count / $t2Count / $t3Count", 0xFFF0FDF4.toInt(), 0xFF86EFAC.toInt(), 0xFF059669.toInt()),
                    KpiBoxSpec("નમોશ્રી બાકી", "$namoPending", 0xFFF3E8FF.toInt(), 0xFFE9D5FF.toInt(), 0xFF6B21A8.toInt())
                )
                val kpiGap = 6f
                val kpiW = (contentWidth - kpiGap * (kpiBoxes.size - 1)) / kpiBoxes.size
                val kpiH = 38f

                kpiBoxes.forEachIndexed { idx, box ->
                    val kx = marginX + idx * (kpiW + kpiGap)
                    val kRect = RectF(kx, currentY, kx + kpiW, currentY + kpiH)
                    bgPaint.color = box.bgHex
                    canvas.drawRoundRect(kRect, 6f, 6f, bgPaint)
                    strokePaint.color = box.borderHex
                    strokePaint.strokeWidth = 1f
                    canvas.drawRoundRect(kRect, 6f, 6f, strokePaint)

                    boldPaint.color = 0xFF475569.toInt()
                    boldPaint.textSize = 7.5f
                    val lw = boldPaint.measureText(box.label)
                    canvas.drawText(box.label, kx + ((kpiW - lw) / 2f).coerceAtLeast(3f), currentY + 13f, boldPaint)

                    boldPaint.color = box.valHex
                    boldPaint.textSize = 13f
                    val vw = boldPaint.measureText(box.value)
                    canvas.drawText(box.value, kx + ((kpiW - vw) / 2f).coerceAtLeast(3f), currentY + 31f, boldPaint)
                }

                currentY += kpiH + 8f
            } else {
                // Compact Repeating Header on Page 2+
                val compactRect = RectF(marginX, currentY, marginX + contentWidth, currentY + 34f)
                bgPaint.color = 0xFF0F766E.toInt()
                canvas.drawRoundRect(compactRect, 6f, 6f, bgPaint)
                boldPaint.color = AndroidColor.WHITE
                boldPaint.textSize = 9.5f
                val filterSuffix = if (headerConfig.showFilterTag) " — $title" else ""
                canvas.drawText(
                    "${headerConfig.safeSubCentreName}$filterSuffix",
                    marginX + 12f,
                    currentY + 14f,
                    boldPaint
                )
                textPaint.color = 0xFFCCFBF1.toInt()
                textPaint.textSize = 7.8f
                val repeatSub = buildString {
                    append("CHO: ${headerConfig.safeChoName}")
                    if (headerConfig.showAnmName && headerConfig.anmName.isNotBlank()) {
                        append(" • ANM/FHW: ${headerConfig.anmName.trim()}")
                    }
                    append(" • ${headerConfig.safeReportMonthYear}")
                }
                canvas.drawText(repeatSub.take(100), marginX + 12f, currentY + 26f, textPaint)
                boldPaint.color = AndroidColor.WHITE
                boldPaint.textSize = 9f
                val rightPageStr = "પાનું ${pageIdx + 1} / $totalPages • કુલ: $totalCount"
                val rpw = boldPaint.measureText(rightPageStr)
                canvas.drawText(rightPageStr, marginX + contentWidth - rpw - 12f, currentY + 20f, boldPaint)
                currentY += 40f
            }

            // 3. Table Header Row (#134E4A deep teal)
            val headerRowH = 24f
            val tableHeaderRect = RectF(marginX, currentY, marginX + contentWidth, currentY + headerRowH)
            bgPaint.color = 0xFF134E4A.toInt()
            canvas.drawRoundRect(tableHeaderRect, 5f, 5f, bgPaint)

            var colX = marginX
            cols.forEachIndexed { cIdx, col ->
                if (cIdx == 5) {
                    bgPaint.color = 0xFFBE123C.toInt()
                    canvas.drawRect(colX, currentY, colX + col.width, currentY + headerRowH, bgPaint)
                }
                boldPaint.color = AndroidColor.WHITE
                boldPaint.textSize = 8f
                canvas.drawText(col.title, colX + 4f, currentY + 15f, boldPaint)
                colX += col.width
                strokePaint.color = 0xFF0F766E.toInt()
                strokePaint.strokeWidth = 0.8f
                canvas.drawLine(colX, currentY, colX, currentY + headerRowH, strokePaint)
            }
            currentY += headerRowH

            // 4. Table Body Rows
            val rowH = 46f
            if (rowsOnPage.isEmpty()) {
                val emptyRect = RectF(marginX, currentY, marginX + contentWidth, currentY + 60f)
                bgPaint.color = 0xFFF8FAFC.toInt()
                canvas.drawRect(emptyRect, bgPaint)
                boldPaint.color = 0xFF64748B.toInt()
                boldPaint.textSize = 11f
                canvas.drawText("આ કેટેગરીમાં કોઈ સગર્ભા બહેનનો રેકોર્ડ નથી.", marginX + 380f, currentY + 35f, boldPaint)
                currentY += 60f
            } else {
                rowsOnPage.forEachIndexed { rIdx, (srNo, r) ->
                    val rowTop = currentY
                    val rowBottom = currentY + rowH
                    val rowRect = RectF(marginX, rowTop, marginX + contentWidth, rowBottom)

                    // Row background color
                    bgPaint.color = when {
                        r.isCriticalHb -> 0xFFFFE4E6.toInt()
                        r.isHighRisk -> 0xFFFFF1F2.toInt()
                        rIdx % 2 == 1 -> 0xFFF8FAFC.toInt()
                        else -> AndroidColor.WHITE
                    }
                    canvas.drawRect(rowRect, bgPaint)

                    var cx = marginX

                    // Col 1: #
                    boldPaint.color = 0xFF64748B.toInt()
                    boldPaint.textSize = 8.5f
                    canvas.drawText("$srNo", cx + 6f, rowTop + 25f, boldPaint)
                    cx += cols[0].width

                    // Col 2: TeCHO ID badge
                    drawPill(
                        canvas = canvas,
                        x = cx + 3f,
                        y = rowTop + 12f,
                        w = cols[1].width - 6f,
                        h = 18f,
                        fillColor = if (r.isHighRisk || r.isCriticalHb) 0xFFFFE4E6.toInt() else 0xFFF0FDFA.toInt(),
                        borderColor = if (r.isHighRisk || r.isCriticalHb) 0xFFE11D48.toInt() else 0xFF99F6E4.toInt(),
                        text = r.id.take(12),
                        textColor = if (r.isHighRisk || r.isCriticalHb) 0xFF9F1239.toInt() else 0xFF0F766E.toInt(),
                        textSize = 7.5f
                    )
                    cx += cols[1].width

                    // Col 3: Name & Age & SC/PHC
                    boldPaint.color = if (r.isHighRisk || r.isCriticalHb) 0xFF9F1239.toInt() else 0xFF0F172A.toInt()
                    boldPaint.textSize = 9f
                    canvas.drawText(r.name.take(22), cx + 4f, rowTop + 14f, boldPaint)
                    textPaint.color = if (r.age < 19 || r.age >= 35) 0xFFDC2626.toInt() else 0xFF475569.toInt()
                    textPaint.textSize = 7.8f
                    val ageLabel = "ઉંમર: ${r.age} વર્ષ" + if (r.age < 19 || r.age >= 35) " (!)" else ""
                    canvas.drawText(ageLabel, cx + 4f, rowTop + 27f, textPaint)
                    textPaint.color = 0xFF64748B.toInt()
                    textPaint.textSize = 7f
                    canvas.drawText("SC: ${r.sc} • PHC: ${r.phc}", cx + 4f, rowTop + 39f, textPaint)
                    cx += cols[2].width

                    // Col 4: Mobile
                    monoPaint.color = 0xFF1E293B.toInt()
                    monoPaint.textSize = 8f
                    canvas.drawText(r.mobile.take(12), cx + 4f, rowTop + 18f, monoPaint)
                    textPaint.color = 0xFF64748B.toInt()
                    textPaint.textSize = 7f
                    canvas.drawText("પતિ: ${r.husbandMobile.take(10)}", cx + 4f, rowTop + 32f, textPaint)
                    cx += cols[3].width

                    // Col 5: LMP / EDD / GA + Trimester badge
                    textPaint.color = 0xFF334155.toInt()
                    textPaint.textSize = 7.5f
                    canvas.drawText("LMP: ${r.lmp}", cx + 4f, rowTop + 12f, textPaint)
                    boldPaint.color = 0xFFDC2626.toInt()
                    boldPaint.textSize = 7.5f
                    canvas.drawText("EDD: ${r.edd}", cx + 4f, rowTop + 23f, boldPaint)
                    val (tBg, tFg) = when (r.trimester) {
                        1 -> 0xFFCCFBF1.toInt() to 0xFF0F766E.toInt()
                        2 -> 0xFFE0F2FE.toInt() to 0xFF0369A1.toInt()
                        else -> 0xFFE0E7FF.toInt() to 0xFF4338CA.toInt()
                    }
                    drawPill(
                        canvas = canvas,
                        x = cx + 4f,
                        y = rowTop + 27f,
                        w = cols[4].width - 10f,
                        h = 14f,
                        fillColor = tBg,
                        borderColor = null,
                        text = "${r.gestationalAgeText} (T${r.trimester})",
                        textColor = tFg,
                        textSize = 7f
                    )
                    cx += cols[4].width

                    // Col 6: HRP Risk (Red Highlighted Column)
                    bgPaint.color = when {
                        r.isCriticalHb -> 0xFFFECDD3.toInt()
                        r.isHighRisk -> 0xFFFFE4E6.toInt()
                        else -> 0xFFFFF1F2.toInt()
                    }
                    canvas.drawRect(cx, rowTop, cx + cols[5].width, rowBottom, bgPaint)

                    if (r.isCriticalHb) {
                        drawPill(
                            canvas = canvas,
                            x = cx + 3f,
                            y = rowTop + 8f,
                            w = cols[5].width - 6f,
                            h = 15f,
                            fillColor = 0xFFBE123C.toInt(),
                            borderColor = null,
                            text = "CRITICAL <7",
                            textColor = AndroidColor.WHITE,
                            textSize = 7f
                        )
                        boldPaint.color = 0xFF9F1239.toInt()
                        boldPaint.textSize = 7f
                        canvas.drawText("Hb: ${r.severeHb.take(10)}", cx + 4f, rowTop + 36f, boldPaint)
                    } else if (r.isHighRisk) {
                        drawPill(
                            canvas = canvas,
                            x = cx + 3f,
                            y = rowTop + 8f,
                            w = cols[5].width - 6f,
                            h = 15f,
                            fillColor = 0xFFE11D48.toInt(),
                            borderColor = null,
                            text = "⚠ HIGH RISK",
                            textColor = AndroidColor.WHITE,
                            textSize = 7f
                        )
                        boldPaint.color = 0xFF9F1239.toInt()
                        boldPaint.textSize = 6.8f
                        val reasonShort = r.highRiskReasons.firstOrNull()?.take(13) ?: "HRP"
                        canvas.drawText(reasonShort, cx + 4f, rowTop + 36f, boldPaint)
                    } else {
                        drawPill(
                            canvas = canvas,
                            x = cx + 3f,
                            y = rowTop + 14f,
                            w = cols[5].width - 6f,
                            h = 15f,
                            fillColor = 0xFFF1F5F9.toInt(),
                            borderColor = 0xFFE2E8F0.toInt(),
                            text = "સામાન્ય",
                            textColor = 0xFF334155.toInt(),
                            textSize = 7f
                        )
                    }
                    cx += cols[5].width

                    // Cols 7..10: ANC 1..4
                    fun drawAncPdfCell(slotInfo: VisitSlotInfo, recDate: String, cellW: Float) {
                        val (pBg, pBorder, pFg, pText) = when (slotInfo.slot) {
                            VisitSlotType.DONE -> NTuple4Pdf(0xFFDCFCE7.toInt(), 0xFFBBF7D0.toInt(), 0xFF166534.toInt(), "પૂર્ણ (Done)")
                            VisitSlotType.VISIT_TIME -> NTuple4Pdf(0xFFFEF3C7.toInt(), 0xFFFDE68A.toInt(), 0xFF92400E.toInt(), "ચાલુ (Active)")
                            VisitSlotType.MISSED -> NTuple4Pdf(0xFFFFE4E6.toInt(), 0xFFFECDD3.toInt(), 0xFF9F1239.toInt(), "ચૂકી ગયેલ")
                            VisitSlotType.UPCOMING_3DAYS -> NTuple4Pdf(0xFFDBEAFE.toInt(), 0xFFBFDBFE.toInt(), 0xFF1E40AF.toInt(), "૩ દિવસમાં")
                            VisitSlotType.FUTURE -> NTuple4Pdf(0xFFF1F5F9.toInt(), 0xFFE2E8F0.toInt(), 0xFF475569.toInt(), "ભાવિ મુલાકાત")
                        }
                        drawPill(
                            canvas = canvas,
                            x = cx + 3f,
                            y = rowTop + 6f,
                            w = cellW - 6f,
                            h = 15f,
                            fillColor = pBg,
                            borderColor = pBorder,
                            text = pText,
                            textColor = pFg,
                            textSize = 6.8f
                        )
                        if (slotInfo.slot == VisitSlotType.DONE && recDate.isNotBlank() && recDate != "Not Done") {
                            boldPaint.color = 0xFF059669.toInt()
                            boldPaint.textSize = 7.5f
                            canvas.drawText(recDate, cx + 5f, rowTop + 34f, boldPaint)
                        } else {
                            textPaint.color = 0xFF64748B.toInt()
                            textPaint.textSize = 6.5f
                            canvas.drawText(slotInfo.windowStart.take(11), cx + 4f, rowTop + 31f, textPaint)
                            canvas.drawText("થી ${slotInfo.windowEnd.take(11)}", cx + 4f, rowTop + 41f, textPaint)
                        }
                    }

                    drawAncPdfCell(r.anc1Slot, r.techoDate1, cols[6].width)
                    cx += cols[6].width
                    drawAncPdfCell(r.anc2Slot, r.techoDate2, cols[7].width)
                    cx += cols[7].width
                    drawAncPdfCell(r.anc3Slot, r.techoDate3, cols[8].width)
                    cx += cols[8].width
                    drawAncPdfCell(r.anc4Slot, r.techoDate4, cols[9].width)
                    cx += cols[9].width

                    // Col 11: TD Vaccination
                    textPaint.color = 0xFF1E293B.toInt()
                    textPaint.textSize = 7.2f
                    canvas.drawText("TD1: ${r.td1.take(10)}", cx + 3f, rowTop + 18f, textPaint)
                    canvas.drawText("TD2: ${r.td2.take(10)}", cx + 3f, rowTop + 33f, textPaint)
                    cx += cols[10].width

                    // Col 12: Hb & Lab Tests
                    val (hbBg, hbFg, hbTxt) = when {
                        r.isCriticalHb -> Triple(0xFFFFE4E6.toInt(), 0xFF9F1239.toInt(), "Hb <7 (ગંભીર)")
                        r.moderateHb.isNotBlank() && r.moderateHb != "-" -> Triple(0xFFFEF3C7.toInt(), 0xFF92400E.toInt(), "Hb 7-9.9 (મધ્યમ)")
                        else -> Triple(0xFFDCFCE7.toInt(), 0xFF166534.toInt(), "Hb ≥11 (સામાન્ય)")
                    }
                    drawPill(
                        canvas = canvas,
                        x = cx + 3f,
                        y = rowTop + 5f,
                        w = cols[11].width - 6f,
                        h = 14f,
                        fillColor = hbBg,
                        borderColor = null,
                        text = hbTxt,
                        textColor = hbFg,
                        textSize = 6.5f
                    )
                    textPaint.color = 0xFF475569.toInt()
                    textPaint.textSize = 6.8f
                    canvas.drawText("Bg:${r.bgRhDone} HIV:${r.hivDone}", cx + 3f, rowTop + 30f, textPaint)
                    canvas.drawText("HBs:${r.hbsAgDone} Sic:${r.sickleDone}", cx + 3f, rowTop + 40f, textPaint)
                    cx += cols[11].width

                    // Col 13: Namo Shree & Pending
                    val namoApproved = r.namoshreeApproved.equals("Yes", true)
                    drawPill(
                        canvas = canvas,
                        x = cx + 3f,
                        y = rowTop + 6f,
                        w = cols[12].width - 6f,
                        h = 14f,
                        fillColor = if (namoApproved) 0xFFDCFCE7.toInt() else 0xFFF3E8FF.toInt(),
                        borderColor = null,
                        text = if (namoApproved) "નમોશ્રી મંજૂર" else "ફોર્મ બાકી",
                        textColor = if (namoApproved) 0xFF166534.toInt() else 0xFF6B21A8.toInt(),
                        textSize = 6.5f
                    )
                    textPaint.color = if (r.pendingActions.isEmpty()) 0xFF059669.toInt() else 0xFFBE123C.toInt()
                    textPaint.textSize = 6.8f
                    val pendLabel = if (r.pendingActions.isEmpty()) "✓ તપાસ પૂર્ણ" else "${r.pendingActions.size} બાકી એક્શન"
                    canvas.drawText(pendLabel, cx + 4f, rowTop + 34f, textPaint)

                    // Row cell vertical & bottom borders
                    strokePaint.color = 0xFFE2E8F0.toInt()
                    strokePaint.strokeWidth = 0.7f
                    var bColX = marginX
                    cols.forEach { c ->
                        bColX += c.width
                        canvas.drawLine(bColX, rowTop, bColX, rowBottom, strokePaint)
                    }
                    canvas.drawLine(marginX, rowBottom, marginX + contentWidth, rowBottom, strokePaint)

                    currentY += rowH
                }
            }

            // Outer border around table
            strokePaint.color = 0xFFCBD5E1.toInt()
            strokePaint.strokeWidth = 1f
            canvas.drawRect(marginX, currentY - rowsOnPage.size * rowH - headerRowH, marginX + contentWidth, currentY, strokePaint)

            // 5. Footer Bar at bottom of page (with optional Print Date & Signature Block)
            val footerY = pageHeight - 16f
            strokePaint.color = 0xFFCBD5E1.toInt()
            canvas.drawLine(marginX, footerY - 12f, marginX + contentWidth, footerY - 12f, strokePaint)

            textPaint.color = 0xFF64748B.toInt()
            textPaint.textSize = 7.8f
            val footerLeft = buildString {
                append(headerConfig.safeSubCentreName)
                append(" • ")
                append(headerConfig.safeReportMonthYear)
                if (headerConfig.showPrintDateAndSignature) {
                    append(" • પ્રિન્ટ: $dateStamp")
                }
            }
            canvas.drawText(footerLeft.take(96), marginX, footerY, textPaint)

            boldPaint.color = 0xFF0F766E.toInt()
            boldPaint.textSize = 7.8f
            val footerRight = if (headerConfig.showPrintDateAndSignature) {
                val anmSign = if (headerConfig.showAnmName && headerConfig.anmName.isNotBlank()) {
                    "  |  ANM Sign: ________________"
                } else ""
                "CHO Sign (${headerConfig.safeChoName}): ________________$anmSign  •  Page ${pageIdx + 1}/$totalPages"
            } else {
                "CHO: ${headerConfig.safeChoName}  •  Page ${pageIdx + 1} of $totalPages"
            }
            val crw = boldPaint.measureText(footerRight)
            canvas.drawText(footerRight, marginX + contentWidth - crw, footerY, boldPaint)

            pdf.finishPage(page)
        }

        return pdf
    }

    /**
     * Directly saves the Colourful PDF into the device's public Downloads folder
     * (zero-permission MediaStore.Downloads on Android 10+ and DIRECTORY_DOWNLOADS on Android 7-9),
     * AND writes a cache copy for FileProvider sharing/viewing.
     */
    fun saveColorfulPdfDirectlyToDevice(
        context: Context,
        title: String,
        slug: String = "${AamProfileContext.fileSlug()}_Report",
        records: List<CalculatedWomanData>,
        subcenter: String = AamProfileContext.displayShortCentreName("AAM Centre"),
        phc: String = AamProfileContext.displayPhcName(""),
        headerConfig: PdfHeaderConfig = PdfHeaderConfigStore.load(context)
    ): SavedPdfResult {
        val safeSlug = slug.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "${AamProfileContext.fileSlug()}_Report" }
        val dateTag = SimpleDateFormat("ddMMMyyyy_HHmm", Locale.US).format(Date())
        val fileName = "ANC_${AamProfileContext.fileSlug()}_${safeSlug}_$dateTag.pdf"

        val pdfDoc = buildColorfulPdfDocument(context, title, records, subcenter, phc, headerConfig)

        // 1. Always save a copy in cacheDir for FileProvider share/view
        val cacheFile = try {
            val f = File(context.cacheDir, fileName)
            FileOutputStream(f).use { pdfDoc.writeTo(it) }
            f
        } catch (_: Exception) {
            null
        }

        // 2. Directly save into the user's device Downloads folder
        var downloadsUri: Uri? = null
        var savedLocationDisplay = "Downloads/$fileName"

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outStream ->
                        pdfDoc.writeTo(outStream)
                    }
                    contentValues.clear()
                    contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                    downloadsUri = uri
                }
            } else {
                @Suppress("DEPRECATION")
                val pubDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val targetDir = if (pubDownloads != null && (pubDownloads.exists() || pubDownloads.mkdirs()) && pubDownloads.canWrite()) {
                    pubDownloads
                } else {
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                }
                val outFile = File(targetDir, fileName)
                FileOutputStream(outFile).use { pdfDoc.writeTo(it) }
                savedLocationDisplay = outFile.absolutePath
            }
        } catch (_: Exception) {
            // Fallback to app external files Downloads
            try {
                val fallbackDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                val outFile = File(fallbackDir, fileName)
                FileOutputStream(outFile).use { pdfDoc.writeTo(it) }
                savedLocationDisplay = "Downloads/$fileName"
            } catch (_: Exception) {
            }
        } finally {
            pdfDoc.close()
        }

        return SavedPdfResult(
            fileName = fileName,
            savedLocationDisplay = savedLocationDisplay,
            cacheFile = cacheFile,
            downloadsUri = downloadsUri,
            recordCount = records.size
        )
    }

    /**
     * Writes the Colourful PDF to a user-selected OutputStream (e.g. from ActivityResultContracts.CreateDocument)
     */
    fun writeColorfulPdfToOutputStream(
        context: Context,
        outputStream: OutputStream,
        title: String,
        records: List<CalculatedWomanData>,
        headerConfig: PdfHeaderConfig = PdfHeaderConfigStore.load(context)
    ): Boolean {
        return try {
            val pdfDoc = buildColorfulPdfDocument(context, title, records, headerConfig = headerConfig)
            pdfDoc.writeTo(outputStream)
            pdfDoc.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Directly saves CSV (with UTF-8 BOM for Gujarati Excel support) into the device's Downloads folder.
     */
    fun saveCsvDirectlyToDevice(
        context: Context,
        slug: String,
        csvContent: String
    ): String {
        val safeSlug = slug.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "${AamProfileContext.fileSlug()}_Sheet" }
        val dateTag = SimpleDateFormat("ddMMMyyyy_HHmm", Locale.US).format(Date())
        val fileName = "ANC_${AamProfileContext.fileSlug()}_${safeSlug}_$dateTag.csv"
        val bomBytes = "\uFEFF$csvContent".toByteArray(Charsets.UTF_8)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { it.write(bomBytes) }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                FileOutputStream(File(dir, fileName)).use { it.write(bomBytes) }
            }
        } catch (_: Exception) {
        }
        return fileName
    }

    fun sharePdfFile(context: Context, savedPdf: SavedPdfResult, title: String) {
        val file = savedPdf.cacheFile ?: return
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "${AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} — $title (${savedPdf.recordCount} સગર્ભા બહેનો)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "PDF શેર કરો").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            shareText(context, title, "PDF સેવ થઈ ગઈ છે: ${savedPdf.savedLocationDisplay}")
        }
    }

    fun openPdfInViewer(context: Context, savedPdf: SavedPdfResult) {
        val uri = savedPdf.downloadsUri ?: savedPdf.cacheFile?.let {
            try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it)
            } catch (_: Exception) {
                null
            }
        } ?: return

        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "PDF સીધી સેવ થઈ ગઈ છે: ${savedPdf.savedLocationDisplay}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun printColorfulPdf(
        context: Context,
        title: String,
        records: List<CalculatedWomanData>,
        headerConfig: PdfHeaderConfig = PdfHeaderConfigStore.load(context)
    ) {
        try {
            val webView = WebView(context)
            val html = buildColorfulHtmlForPrint(title, records, headerConfig)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val jobName = "ANC_${AamProfileContext.fileSlug()}_$title"
                    val adapter = webView.createPrintDocumentAdapter(jobName)
                    val attrs = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                        .build()
                    printManager?.print(jobName, adapter, attrs)
                }
            }
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        } catch (_: Exception) {
            val saved = saveColorfulPdfDirectlyToDevice(context, title, title, records, headerConfig = headerConfig)
            Toast.makeText(context, "PDF સેવ થઈ: ${saved.savedLocationDisplay}", Toast.LENGTH_LONG).show()
        }
    }

    internal fun buildColorfulHtmlForPrint(
        title: String,
        records: List<CalculatedWomanData>,
        headerConfig: PdfHeaderConfig
    ): String {
        val printDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        val rowsHtml = records.mapIndexed { idx, r ->
            val rowBg = if (r.isCriticalHb) "#FFE4E6" else if (r.isHighRisk) "#FFF1F2" else if (idx % 2 == 1) "#F8FAFC" else "#FFFFFF"
            val riskBadge = if (r.isCriticalHb) {
                "<span style='background:#BE123C;color:#fff;padding:2px 5px;border-radius:4px;font-weight:bold;'>CRITICAL &lt;7</span>"
            } else if (r.isHighRisk) {
                "<span style='background:#E11D48;color:#fff;padding:2px 5px;border-radius:4px;font-weight:bold;'>HRP</span>"
            } else {
                "<span style='background:#DCFCE7;color:#166534;padding:2px 5px;border-radius:4px;'>સામાન્ય</span>"
            }
            """
            <tr style="background:$rowBg;border-bottom:1px solid #E2E8F0;">
                <td style="padding:4px;text-align:center;font-weight:bold;">${idx + 1}</td>
                <td style="padding:4px;font-family:monospace;color:#0F766E;font-weight:bold;">${r.id}</td>
                <td style="padding:4px;"><b>${r.name}</b><br/><span style="font-size:9px;color:#475569;">ઉંમર: ${r.age} • SC: ${r.sc}</span></td>
                <td style="padding:4px;">${r.mobile}</td>
                <td style="padding:4px;">LMP: ${r.lmp}<br/><b style="color:#DC2626;">EDD: ${r.edd}</b><br/>${r.gestationalAgeText} (T${r.trimester})</td>
                <td style="padding:4px;">$riskBadge</td>
                <td style="padding:4px;">${r.anc1Slot.label}<br/><span style="font-size:9px;">${r.techoDate1}</span></td>
                <td style="padding:4px;">${r.anc2Slot.label}<br/><span style="font-size:9px;">${r.techoDate2}</span></td>
                <td style="padding:4px;">${r.anc3Slot.label}<br/><span style="font-size:9px;">${r.techoDate3}</span></td>
                <td style="padding:4px;">${r.anc4Slot.label}<br/><span style="font-size:9px;">${r.techoDate4}</span></td>
                <td style="padding:4px;">TD1: ${r.td1}<br/>TD2: ${r.td2}</td>
                <td style="padding:4px;">Bg:${r.bgRhDone} HIV:${r.hivDone}<br/>HBs:${r.hbsAgDone} Sic:${r.sickleDone}</td>
                <td style="padding:4px;">${if (r.namoshreeApproved.equals("Yes", true)) "મંજૂર" else "બાકી"}</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        val titleSuffix = if (headerConfig.showFilterTag) " — $title" else ""
        val sigHtml = if (headerConfig.showPrintDateAndSignature) {
            "<p style='margin-top:10px;font-size:9px;color:#475569;'>Print: $printDate &nbsp;|&nbsp; CHO Sign (${headerConfig.safeChoName}): ________________" +
                (if (headerConfig.showAnmName && headerConfig.anmName.isNotBlank()) " &nbsp;|&nbsp; ANM Sign (${headerConfig.anmName.trim()}): ________________" else "") +
                "</p>"
        } else ""

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8"/>
            <style>
                body { font-family: sans-serif; font-size: 10px; color: #0F172A; margin: 12px; }
                .banner { background: linear-gradient(135deg, #0F766E, #115E59); color: #fff; padding: 12px 16px; border-radius: 10px; margin-bottom: 10px; }
                table { width: 100%; border-collapse: collapse; border: 1px solid #CBD5E1; }
                th { background: #134E4A; color: #fff; padding: 6px 4px; text-align: left; font-size: 10px; }
            </style>
        </head>
        <body>
            <div class="banner">
                <h2 style="margin:0;">સગર્ભા બહેનોનો અહેવાલ & MH Concurrent Section$titleSuffix</h2>
                <p style="margin:4px 0 0 0;">${headerConfig.subtitleLine()} | કુલ સગર્ભા બહેનો: ${records.size}</p>
            </div>
            <table>
                <thead>
                    <tr>
                        <th>#</th><th>TeCHO ID</th><th>નામ & ઉંમર</th><th>મોબાઈલ</th><th>LMP / EDD / GA</th>
                        <th>જોખમ</th><th>ANC 1</th><th>ANC 2</th><th>ANC 3</th><th>ANC 4</th><th>TD રસી</th><th>લેબ</th><th>નમોશ્રી</th>
                    </tr>
                </thead>
                <tbody>$rowsHtml</tbody>
            </table>
            $sigHtml
        </body>
        </html>
        """.trimIndent()
    }

    fun generatePdfFile(
        context: Context,
        title: String,
        records: List<CalculatedWomanData>
    ): File? {
        return saveColorfulPdfDirectlyToDevice(
            context = context,
            title = title,
            slug = title,
            records = records
        ).cacheFile
    }

    fun saveClinicalSuitePdfDirectlyToDevice(
        context: Context,
        lmpDate: String,
        obstetricResult: AdvancedObstetricResult?,
        ironCalc: GanzoniIronCalculation,
        bmiCalc: MaternalBmiCalculation,
        childDob: String,
        childGrowthCalc: ChildGrowthResult
    ): SavedPdfResult {
        val dateTag = SimpleDateFormat("ddMMMyyyy_HHmm", Locale.US).format(Date())
        val fileName = "ANC_${AamProfileContext.fileSlug()}_MCH_Clinical_Suite_$dateTag.pdf"

        val pdf = PdfDocument()
        val pageWidth = 842
        val pageHeight = 595
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val gujaratiTypeface: Typeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_gujarati) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val boldTypeface = Typeface.create(gujaratiTypeface, Typeface.BOLD)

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

        // White page background
        bgPaint.color = AndroidColor.WHITE
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

        // Gradient Header Banner
        val marginX = 20f
        val contentW = pageWidth - marginX * 2
        val headerRect = RectF(marginX, 18f, marginX + contentW, 82f)
        bgPaint.shader = LinearGradient(
            marginX, 18f, marginX + contentW, 82f,
            intArrayOf(0xFF0F172A.toInt(), 0xFF134E4A.toInt(), 0xFF0F766E.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(headerRect, 12f, 12f, bgPaint)
        bgPaint.shader = null

        boldPaint.color = 0xFF99F6E4.toInt()
        boldPaint.textSize = 9.5f
        canvas.drawText("એડવાન્સ મેટર્નલ & ચાઈલ્ડ હેલ્થ કેલ્ક્યુલેટર્સ (Advanced MCH Clinical Suite)", marginX + 16f, 36f, boldPaint)

        boldPaint.color = AndroidColor.WHITE
        boldPaint.textSize = 15f
        canvas.drawText("સગર્ભા માતા અને બાળ આરોગ્ય કેલ્ક્યુલેટર & ફોર્મ્યુલેશન અહેવાલ", marginX + 16f, 56f, boldPaint)

        textPaint.color = 0xFFCCFBF1.toInt()
        textPaint.textSize = 9f
        canvas.drawText("${AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} | TeCHO+ Standard Clinical Formulas | Date: $dateTag", marginX + 16f, 72f, textPaint)

        // 4 Colourful Cards Grid (2x2)
        val cardW = (contentW - 14f) / 2f
        val cardH = 215f

        fun drawCardFrame(x: Float, y: Float, bgHex: Int, borderHex: Int, headerHex: Int, title: String) {
            val rect = RectF(x, y, x + cardW, y + cardH)
            bgPaint.color = bgHex
            canvas.drawRoundRect(rect, 10f, 10f, bgPaint)
            strokePaint.color = borderHex
            canvas.drawRoundRect(rect, 10f, 10f, strokePaint)

            val hRect = RectF(x, y, x + cardW, y + 28f)
            bgPaint.color = headerHex
            canvas.drawRoundRect(hRect, 10f, 10f, bgPaint)
            boldPaint.color = AndroidColor.WHITE
            boldPaint.textSize = 10.5f
            canvas.drawText(title, x + 12f, y + 18f, boldPaint)
        }

        // Card 1: Pregnancy & ANC Schedule
        val c1X = marginX
        val c1Y = 96f
        drawCardFrame(c1X, c1Y, 0xFFF0FDFA.toInt(), 0xFF99F6E4.toInt(), 0xFF0F766E.toInt(), "૧. સગર્ભાવસ્થા & ANC સમયપત્રક (Naegele & TeCHO+)")
        boldPaint.color = 0xFF0F172A.toInt()
        boldPaint.textSize = 10f
        canvas.drawText("LMP તારીખ: $lmpDate   |   સંભવિત ડિલિવરી (EDD): ${obstetricResult?.edd ?: "-"}", c1X + 12f, c1Y + 46f, boldPaint)
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 9f
        canvas.drawText("ગર્ભ ઉંમર (GA): ${obstetricResult?.gestationalWeeks ?: 0} અઠવાડિયા ${obstetricResult?.gestationalDays ?: 0} દિવસ (T${obstetricResult?.trimester ?: 1})", c1X + 12f, c1Y + 62f, textPaint)
        canvas.drawText("Td-1 ડ્યુ: ${obstetricResult?.td1Due ?: "-"}   |   Td-2 ડ્યુ (૪ અઠવાડિયા બાદ): ${obstetricResult?.td2Due ?: "-"}", c1X + 12f, c1Y + 78f, textPaint)

        var ancY = c1Y + 98f
        obstetricResult?.ancRows?.forEach { w ->
            boldPaint.color = 0xFF0F766E.toInt()
            boldPaint.textSize = 8.5f
            canvas.drawText("${w.ancLabel}: ${w.start} થી ${w.end} (${w.weeksText}) — [${w.status}]", c1X + 12f, ancY, boldPaint)
            ancY += 24f
        }

        // Card 2: Ganzoni IV Iron Sucrose Calculator
        val c2X = marginX + cardW + 14f
        val c2Y = 96f
        drawCardFrame(c2X, c2Y, 0xFFFFF1F2.toInt(), 0xFFFECDD3.toInt(), 0xFFBE123C.toInt(), "૨. Ganzoni IV આયર્ન સુક્રોઝ ડોઝ & માતા BMI")
        boldPaint.color = 0xFF881337.toInt()
        boldPaint.textSize = 10f
        canvas.drawText("કુલ આયર્ન ઉણપ (Total Iron Deficit): ${ironCalc.totalIronDeficitMg} mg", c2X + 12f, c2Y + 48f, boldPaint)
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 9f
        canvas.drawText("• 100 mg એમ્પ્યુલ્સ (5 ml): ${ironCalc.ampoules100mg} એમ્પ્યુલ્સ (${ironCalc.infusionSessions200mg} સિટિંગ્સ)", c2X + 12f, c2Y + 66f, textPaint)
        canvas.drawText("• ક્લિનિકલ પ્રોટોકોલ: ${ironCalc.clinicalGuidanceGu.take(58)}", c2X + 12f, c2Y + 84f, textPaint)

        boldPaint.color = 0xFF1E40AF.toInt()
        boldPaint.textSize = 10f
        canvas.drawText("૩. માતા BMI: ${bmiCalc.bmi} kg/m² (${bmiCalc.categoryGu})", c2X + 12f, c2Y + 118f, boldPaint)
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 9f
        canvas.drawText("• ભલામણ કરેલ કુલ વજન વધારો: ${bmiCalc.recommendedTotalGainKg}", c2X + 12f, c2Y + 136f, textPaint)
        canvas.drawText("• હાલના અઠવાડિયા મુજબ અપેક્ષિત વધારો: ${bmiCalc.expectedGainAtCurrentWeekKg}", c2X + 12f, c2Y + 154f, textPaint)
        canvas.drawText("• પોષણ સલાહ: ${bmiCalc.nutritionAdviceGu.take(58)}", c2X + 12f, c2Y + 172f, textPaint)

        // Card 3: Child Immunization (NIS) & SAM/MAM Screening
        val c3X = marginX
        val c3Y = 324f
        drawCardFrame(c3X, c3Y, 0xFFEFF6FF.toInt(), 0xFFBFDBFE.toInt(), 0xFF1D4ED8.toInt(), "૪. બાળ રસીકરણ (NIS) & ૫. બાળ વૃદ્ધિ (SAM/MAM)")
        boldPaint.color = 0xFF1E3A8A.toInt()
        boldPaint.textSize = 9.5f
        canvas.drawText("બાળકની જન્મ તારીખ (DOB): $childDob • રાષ્ટ્રીય રસીકરણ સમયપત્રક (NIS)", c3X + 12f, c3Y + 46f, boldPaint)
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 8.5f
        canvas.drawText("• જન્મ સમયે: BCG, OPV-0, Hep-B   |   ૬, ૧૦, ૧૪ અઠવાડિયે: Penta, OPV, Rota, fIPV, PCV", c3X + 12f, c3Y + 64f, textPaint)
        canvas.drawText("• ૯ મહિને: MR-1, Vit-A, PCV-B   |   ૧૬-૨૪ મહિને: DPT-B1, MR-2, OPV-B", c3X + 12f, c3Y + 82f, textPaint)

        boldPaint.color = 0xFF9F1239.toInt()
        boldPaint.textSize = 10f
        canvas.drawText("SAM/MAM કુપોષણ સ્ક્રિનિંગ: ${childGrowthCalc.wazStatus}", c3X + 12f, c3Y + 114f, boldPaint)
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 9f
        canvas.drawText("• WAZ ઝેડ-સ્કોર: ${childGrowthCalc.wazScore} SD | રેફરલ: ${childGrowthCalc.referralCentre}", c3X + 12f, c3Y + 134f, textPaint)
        canvas.drawText("• પગલાં: ${childGrowthCalc.clinicalAction.take(62)}", c3X + 12f, c3Y + 152f, textPaint)

        // Card 4: TeCHO+ Official Formula Protocol
        val c4X = marginX + cardW + 14f
        val c4Y = 324f
        drawCardFrame(c4X, c4Y, 0xFFF5F3FF.toInt(), 0xFFDDD6FE.toInt(), 0xFF4338CA.toInt(), "૬. TeCHO+ સત્તાવાર ફોર્મ્યુલા પ્રોટોકોલ")
        textPaint.color = 0xFF334155.toInt()
        textPaint.textSize = 8.5f
        val rules = listOf(
            "• EDD = LMP + 280 Days (9 Months + 7 Days)",
            "• ANC-1 વિન્ડો: LMP + 30 થી LMP + 84 દિવસ (≤12 અઠવાડિયા)",
            "• ANC-2 વિન્ડો: LMP + 98 થી LMP + 182 દિવસ (14-26 અઠવાડિયા)",
            "• ANC-3 વિન્ડો: LMP + 196 થી LMP + 238 દિવસ (28-34 અઠવાડિયા)",
            "• ANC-4 વિન્ડો: LMP + 252 થી LMP + 280 દિવસ (36-40 અઠવાડિયા)",
            "• હાઈ રિસ્ક (HRP): Severe Hb < 7 gm%, Mod Hb 7-9.9, વય <19 કે ≥35",
            "• 5-Day Early Vaccine Alert: ડ્યુ તારીખના 5 દિવસ અગાઉથી એલર્ટ"
        )
        var ry = c4Y + 46f
        rules.forEach { line ->
            canvas.drawText(line, c4X + 12f, ry, textPaint)
            ry += 22f
        }

        // Footer
        boldPaint.color = 0xFF0F766E.toInt()
        boldPaint.textSize = 8.5f
        canvas.drawText(
            "${AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")} • © 2026 ANC Shield (${AamProfileContext.displaySignature()}) • Colourful Direct Device PDF",
            marginX,
            pageHeight - 16f,
            boldPaint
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

    private data class NTuple4Pdf(val bg: Int, val border: Int, val fg: Int, val text: String)
}
