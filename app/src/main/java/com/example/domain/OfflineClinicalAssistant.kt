package com.gp.ancshield.domain

import android.content.Context
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.MHMetrics
import com.gp.ancshield.data.VaccineMetricsSummary
import com.gp.ancshield.data.WomanVaccineProfile
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

data class ClinicalKbEntry(
    val id: String,
    val category: String,
    val titleGu: String,
    val keywords: List<String>,
    val response: String
)

/**
 * 100% Offline Clinical Knowledge Base & Smart Multilingual Matcher for Sub-Centre Morjadi.
 * Loads protocols from bundled `assets/clinical_kb_gu_en.json` and answers queries using
 * Gujarati/English keyword scoring, numeric Hb/BP/Ganzoni detection, and live Room DB stats.
 */
object OfflineClinicalAssistant {

    private const val ASSET_FILE = "clinical_kb_gu_en.json"
    @Volatile
    private var cachedEntries: List<ClinicalKbEntry>? = null

    private val gujaratiDigits = mapOf(
        '૦' to '0', '૧' to '1', '૨' to '2', '૩' to '3', '૪' to '4',
        '૫' to '5', '૬' to '6', '૭' to '7', '૮' to '8', '૯' to '9'
    )

    private fun normalizeDigitsAndCase(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(gujaratiDigits[ch] ?: ch)
        }
        return sb.toString().lowercase(Locale.ROOT).trim()
    }

    private fun loadEntries(context: Context): List<ClinicalKbEntry> {
        cachedEntries?.let { return it }
        return synchronized(this) {
            cachedEntries?.let { return it }
            val loaded = runCatching {
                val jsonText = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
                val root = JSONObject(jsonText)
                val arr = root.getJSONArray("entries")
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val kwArr = obj.getJSONArray("keywords")
                        val kwList = buildList {
                            for (j in 0 until kwArr.length()) {
                                add(kwArr.getString(j).lowercase(Locale.ROOT))
                            }
                        }
                        add(
                            ClinicalKbEntry(
                                id = obj.getString("id"),
                                category = obj.optString("category", "General"),
                                titleGu = obj.optString("titleGu", ""),
                                keywords = kwList,
                                response = obj.getString("response")
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
            cachedEntries = loaded
            loaded
        }
    }

    /**
     * Generates an instant, offline clinical answer combining live register data,
     * numeric clinical parsers (Hb / BP / Ganzoni), and weighted JSON KB matching.
     */
    fun answer(
        context: Context,
        query: String,
        personaId: String,
        records: List<CalculatedWomanData>,
        metrics: MHMetrics,
        vaccineMetrics: VaccineMetricsSummary,
        vaccineProfiles: List<WomanVaccineProfile>
    ): String {
        val entries = loadEntries(context)
        val norm = normalizeDigitsAndCase(query)

        if (norm.isBlank()) {
            return buildQuickDirectory()
        }

        // 1. Live register review intent (e.g., "હાઈ-રિસ્ક સમીક્ષા", "live", "count", "overdue")
        if (isLiveRegisterIntent(norm)) {
            return buildLiveRegisterReport(
                records = records,
                metrics = metrics,
                vaccineMetrics = vaccineMetrics,
                vaccineProfiles = vaccineProfiles,
                includeReferralPlan = norm.contains("રેફરલ") || norm.contains("referral") || norm.contains("વિશ્લેષણ")
            )
        }

        // 2. THO Official Letter draft enriched with live Sub-Centre numbers
        if (norm.contains("tho") || norm.contains("પત્ર") || norm.contains("letter") || norm.contains("ડ્રાફ્ટ")) {
            return buildLiveThoLetter(metrics, records)
        }

        // 3. Specific mother lookup by ANC ID or name (if user asks about a registered beneficiary)
        val matchedWoman = records.firstOrNull { w ->
            val idNorm = w.id.lowercase(Locale.ROOT)
            val nameNorm = w.name.lowercase(Locale.ROOT)
            (idNorm.isNotBlank() && norm.contains(idNorm)) ||
                (nameNorm.length >= 4 && norm.contains(nameNorm))
        }
        if (matchedWoman != null && (norm.contains("ફોલો-અપ") || norm.contains("માર્ગદર્શન") || norm.contains(matchedWoman.id.lowercase(Locale.ROOT)))) {
            val vacProfile = vaccineProfiles.firstOrNull { it.record.id == matchedWoman.id }
            return buildWomanSpecificBriefing(context, matchedWoman, vacProfile)
        }

        // 4. Ganzoni live calculation if both weight (kg) and Hb are present, or Ganzoni requested with numbers
        val weightKg = extractWeightKg(norm)
        val hbValue = extractHbValue(norm)
        if (weightKg != null && hbValue != null && (norm.contains("ganzoni") || norm.contains("kg") || norm.contains("કિલો") || norm.contains("વજન") || norm.contains("ડૉઝ") || norm.contains("dose") || norm.contains("iron"))) {
            return buildGanzoniCalculation(weightKg, hbValue)
        }

        // 5. Blood Pressure (BP) numeric detection (e.g., "140/90", "160/105")
        val bpPair = extractBloodPressure(norm)
        if (bpPair != null) {
            val (sys, dia) = bpPair
            val pihEntry = entries.firstOrNull { it.id == "hrp_pih_warning" }
            val classification = when {
                sys >= 160 || dia >= 110 -> "🚨 **ગંભીર Pre-eclampsia / Severe Hypertension** (`$sys/$dia mmHg`) — તાત્કાલિક 108 દ્વારા FRU/CHC રેફરલ!"
                sys >= 140 || dia >= 90 -> "⚠️ **PIH / High BP Detected** (`$sys/$dia mmHg`) — 15 મિનિટ આરામ પછી ફરી માપો, Urine Protein ચેક કરો અને MO ને રેફર કરો!"
                sys < 90 || dia < 60 -> "⚠️ **Low BP / Hypotension** (`$sys/$dia mmHg`) — ચક્કર, રક્તસ્ત્રાવ કે ડીહાઇડ્રેશન તપાસો અને MO સલાહ લો."
                else -> "✅ **સામાન્ય Blood Pressure** (`$sys/$dia mmHg`) — નિયમિત ANC તપાસ ચાલુ રાખો."
            }
            return buildString {
                appendLine("# 🩺 BP મૂલ્યાંકન: $sys/$dia mmHg")
                appendLine()
                appendLine("૧. 📊 તાત્કાલિક વર્ગીકરણ")
                appendLine("• $classification")
                if (pihEntry != null) {
                    appendLine()
                    appendLine(pihEntry.response)
                }
            }
        }

        // 6. Hemoglobin numeric value auto-triage (e.g., "6.4", "Hb 8.2", "હિમોગ્લોબિન 6.4 gm%")
        if (hbValue != null) {
            return buildHbSpecificGuidance(hbValue, entries)
        }

        // 7. Weighted Keyword Scoring across offline JSON knowledge base
        val scored = entries.map { entry ->
            var score = 0
            for (kw in entry.keywords) {
                val kwNorm = normalizeDigitsAndCase(kw)
                if (norm.contains(kwNorm)) {
                    // Exact multi-word phrases score much higher than short single tokens
                    score += if (kwNorm.contains(" ")) 8 else if (kwNorm.length >= 5) 5 else 3
                }
            }
            // Also check title tokens
            val titleTokens = normalizeDigitsAndCase(entry.titleGu)
                .split(Regex("[\\s/(),•:-]+"))
                .filter { it.length >= 4 }
            for (tok in titleTokens) {
                if (norm.contains(tok)) score += 1
            }
            // Persona tie-breaker boost
            if (personaId == "counselor" && entry.category in listOf("Counseling", "Schemes")) score += 2
            if (personaId == "fast_helper" && entry.category in listOf("Communication", "Admin", "ANC Schedule")) score += 2
            if (personaId == "deep_hrp" && entry.category in listOf("High-Risk", "Calculator", "Anemia")) score += 2

            entry to score
        }.sortedByDescending { it.second }

        val best = scored.firstOrNull()
        return if (best != null && best.second >= 3) {
            best.first.response
        } else {
            buildQuickDirectory()
        }
    }

    /**
     * Generates a complete real-time snapshot from the local Room DB / ViewModel register.
     */
    fun buildLiveRegisterReport(
        records: List<CalculatedWomanData>,
        metrics: MHMetrics,
        vaccineMetrics: VaccineMetricsSummary,
        vaccineProfiles: List<WomanVaccineProfile>,
        includeReferralPlan: Boolean = false
    ): String {
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
        val severeList = records.filter { it.isCriticalHb }
        val hrpList = records.filter { it.isHighRisk }
        val overdueTdProfiles = vaccineProfiles.filter { it.overallStatus == "overdue" }
        val due5DaysTdProfiles = vaccineProfiles.filter { it.overallStatus == "due_5_days" }

        return buildString {
            appendLine("# 📊 લાઈવ રજીસ્ટર સમીક્ષા — ${AamProfileContext.displayShortCentreName("Ayushman Arogya Mandir")}")
            appendLine("• અપડેટ સમય (Local Offline DB): **$nowStr**")
            appendLine()
            appendLine("૧. 📊 મુખ્ય સગર્ભા આંકડા (Live KPI Summary)")
            appendLine("• કુલ નોંધાયેલ સગર્ભા બહેનો: **${metrics.totalRegistered}** (T1: ${metrics.trimester1}, T2: ${metrics.trimester2}, T3: ${metrics.trimester3})")
            appendLine("• **High-Risk Pregnancy (HRP)**: **${metrics.highRiskCount}** બહેનો")
            appendLine("• **ગંભીર એનિમિયા (Hb < 7.0 gm%)**: **${metrics.severeAnemiaCount}** કેસ")
            appendLine("• મધ્યમ એનિમિયા (Hb 7.0–9.9 gm%): **${metrics.moderateAnemiaCount}** કેસ")
            appendLine("• બાકી / ચૂકેલી ANC મુલાકાતો (Missed): **${metrics.ancMissedCount}** | આગામી 3 દિવસમાં ડ્યુ: **${metrics.ancUpcoming3DaysCount}**")
            appendLine("• સક્રિય ANC વિન્ડો (Active Now): **${metrics.ancVisitTimeNow}**")
            appendLine("• નમોશ્રી પેન્ડિંગ (Namo Shree Pending): **${metrics.namoshreePendingCount}**")
            appendLine()
            appendLine("૨. 🚨 ગંભીર એનિમિયા કેસો (Hb < 7.0 gm%)")
            if (severeList.isEmpty()) {
                appendLine("• હાલમાં કોઈ ગંભીર એનિમિયા (`<7 gm%`) કેસ નથી. ✅")
            } else {
                severeList.forEach { w ->
                    appendLine("• **${w.name}** (${w.id}) — Hb: **${w.severeHb.ifBlank { "<7" }} gm%**, ${w.gestationalWeeks}w, EDD: ${w.edd.ifBlank { "-" }} → તાત્કાલિક FRU/CHC રેફરલ!")
                }
            }
            appendLine()
            appendLine("૩. ⚠️ હાઈ-રિસ્ક માતાઓની પ્રાથમિકતા યાદી (HRP: ${hrpList.size})")
            if (hrpList.isEmpty()) {
                appendLine("• હાલમાં કોઈ HRP કેસ નોંધાયેલ નથી.")
            } else {
                hrpList.take(10).forEach { w ->
                    val reasons = w.highRiskReasons.joinToString(", ").ifBlank { "High Risk" }
                    appendLine("• **${w.name}** (${w.id}) — $reasons | EDD: ${w.edd.ifBlank { "-" }}")
                }
                if (hrpList.size > 10) {
                    appendLine("• ...અને વધુ **${hrpList.size - 10}** HRP બહેનો Register ટેબમાં ઉપલબ્ધ છે.")
                }
            }
            appendLine()
            appendLine("૪. 💉 TD રસીકરણ સ્થિતિ (Live Vaccine Status)")
            appendLine("• સંપૂર્ણ રસીકૃત (Td-1 & Td-2/Booster): **${vaccineMetrics.fullyVaccinated}/${vaccineMetrics.total} (${vaccineMetrics.fullyVaccinatedRate}%)**")
            appendLine("• **ઓવરડ્યુ (Overdue Td)**: **${vaccineMetrics.overdue}** બહેનો")
            appendLine("• આગામી 5 દિવસમાં ડ્યુ (Next 5 Days): **${due5DaysTdProfiles.size}** બહેનો")
            if (overdueTdProfiles.isNotEmpty()) {
                overdueTdProfiles.take(6).forEach { p ->
                    val pendingDose = if (!p.td1.isDone) "Td-1 (Due: ${p.td1.dueDate})" else "Td-2 (Due: ${p.td2.dueDate})"
                    appendLine("• **${p.record.name}** (${p.record.id}) — $pendingDose બાકી")
                }
                if (overdueTdProfiles.size > 6) {
                    appendLine("• ...અને વધુ **${overdueTdProfiles.size - 6}** ઓવરડ્યુ Td કેસ Care & Due ટેબમાં છે.")
                }
            }
            if (includeReferralPlan) {
                appendLine()
                appendLine("૫. 🏥 સૂચિત ફોલો-અપ અને રેફરલ પ્લાન")
                appendLine("• **Priority 1 (એ જ દિવસે)**: બધા Hb < 7 gm% કેસોને 108 દ્વારા CHC/FRU ખાતે Blood Transfusion મૂલ્યાંકન માટે મોકલો.")
                appendLine("• **Priority 2 (7 દિવસમાં)**: તમામ HRP બહેનોને PMSMA (9 તારીખ) અથવા PHC MO પાસે બતાવો અને Birth Plan પૂર્ણ કરો.")
                appendLine("• **Priority 3 (આગામી મમતા દિવસ)**: ${overdueTdProfiles.size} ઓવરડ્યુ Td અને ${metrics.ancMissedCount} ચૂકેલી ANC મુલાકાતોને WhatsApp/Call દ્વારા આમંત્રણ આપો.")
            }
        }
    }

    /**
     * Generates an instant offline patient-specific briefing from MotherDetailModal.
     */
    fun buildWomanSpecificBriefing(
        context: Context,
        woman: CalculatedWomanData,
        vaccineProfile: WomanVaccineProfile? = null
    ): String {
        val entries = loadEntries(context)
        val hbNormStr = woman.severeHb.ifBlank { woman.moderateHb }
        val hbVal = extractHbValue(normalizeDigitsAndCase(hbNormStr))

        return buildString {
            appendLine("# 🩺 ક્લિનિકલ ફોલો-અપ માર્ગદર્શન: ${woman.name}")
            appendLine()
            appendLine("૧. 📊 દર્દીની મુખ્ય વિગતો")
            appendLine("• ANC ID: **${woman.id}** | ઉંમર: **${woman.age} વર્ષ** | ગર્ભાવસ્થા: **${woman.gestationalAgeText}** (${woman.gestationalWeeks}w)")
            appendLine("• EDD: **${woman.edd.ifBlank { "-" }}** | LMP: **${woman.lmp.ifBlank { "-" }}**")
            appendLine("• Severe Hb: **${woman.severeHb.ifBlank { "ના" }}** | Moderate Hb: **${woman.moderateHb.ifBlank { "ના" }}**")
            appendLine("• High-Risk Status: **${if (woman.isHighRisk) "YES (HRP) — ${woman.highRiskReasons.joinToString(", ")}" else "Normal (સામાન્ય)"}**")
            if (vaccineProfile != null) {
                val tdStatus = when {
                    vaccineProfile.isFullyVaccinated -> "સંપૂર્ણ રસીકૃત (Td-1 & Td-2/Booster Done)"
                    !vaccineProfile.td1.isDone -> "Td-1 બાકી (Due: ${vaccineProfile.td1.dueDate})"
                    else -> "Td-2 બાકી (Due: ${vaccineProfile.td2.dueDate})"
                }
                appendLine("• TD રસીકરણ: **$tdStatus**")
            }
            appendLine()
            appendLine("૨. 🚨 પ્રાથમિક ક્લિનિકલ પગલાં (Offline Protocol)")
            when {
                woman.isCriticalHb || (hbVal != null && hbVal < 7.0) -> {
                    appendLine("• **તાત્કાલિક ગંભીર એનિમિયા પ્રોટોકોલ**: સબસેન્ટરે BP/Pulse/SpO₂ ચેક કરી **108 દ્વારા CHC/FRU** ખાતે Blood Transfusion મૂલ્યાંકન માટે મોકલો.")
                    appendLine("• સબસેન્ટર પર IV Iron Sucrose સીધું આપશો નહીં; FRU ડિલિવરી પ્લાન ફરજિયાત કરો.")
                }
                hbVal != null && hbVal < 10.0 -> {
                    appendLine("• **મધ્યમ એનિમિયા**: 14–34w હોય તો PHC MO દેખરેખમાં IV Iron Sucrose વિચારો + Oral IFA 2 ગોળી/દિવસ અને દર 2 અઠવાડિયે Hb તપાસ.")
                }
                else -> {
                    appendLine("• નિયમિત **ANC-1 થી ANC-4** મુલાકાત, IFA + Calcium (2 કલાક અલગ) અને સંતુલિત આહાર ચાલુ રાખો.")
                }
            }
            if (woman.highRiskReasons.any { it.contains("sickle", ignoreCase = true) || it.contains("સિકલ") }) {
                appendLine("• **Sickle Cell સાવચેતી**: Folic Acid 5mg/દિવસ, પુષ્કળ પાણી (3–4 લિટર/દિવસ) અને MO/Ferritin વગર IV Iron ટાળો.")
            }
            if (woman.highRiskReasons.any { it.contains("bp", ignoreCase = true) || it.contains("pih", ignoreCase = true) }) {
                appendLine("• **PIH / BP નિરીક્ષણ**: અઠવાડિયે BP + Urine Protein તપાસો; BP ≥160/110 કે માથાનો દુખાવો/સોજા હોય તો તરત FRU.")
            }
            if (woman.gestationalWeeks >= 34) {
                appendLine("• **Birth Preparedness (T3)**: 108 નંબર, મમતા કાર્ડ, બ્લડ ડોનર અને નજીકના CHC/FRU ખાતે ડિલિવરી આયોજન પાકું કરો.")
            }
            val matchedTips = entries.firstOrNull { it.id == "nutrition_ifa_counseling" }
            if (matchedTips != null && (woman.isCriticalHb || hbVal != null && hbVal < 11.0)) {
                appendLine()
                appendLine("૩. 💡 પરામર્શ ટિપ્સ")
                appendLine("• આયર્નની ગોળી રાત્રે જમ્યા પછી લીંબુ પાણી સાથે લો; ચા/દૂધ/કેલ્શિયમથી 2 કલાક અલગ રાખો.")
                appendLine("• ખજૂર, ગોળ, તલ, પાલક, બીટ અને મગ/ચણાનો આહારમાં સમાવેશ કરો.")
            }
        }
    }

    private fun buildHbSpecificGuidance(hb: Double, entries: List<ClinicalKbEntry>): String {
        val (badge, targetEntryId, extraNote) = when {
            hb < 7.0 -> Triple(
                "🚨 **ગંભીર એનિમિયા (Severe Anemia • Hb = ${formatOneDecimal(hb)} gm%)** — તાત્કાલિક FRU/CHC રેફરલ જરૂરી!",
                "severe_anemia",
                "• **સૂચના**: Hb `< 7.0 gm%` હોવાથી સબસેન્ટરમાં IV Iron Sucrose સીધું આપશો નહીં — 108 દ્વારા FRU ખાતે Blood Transfusion મૂલ્યાંકન કરાવો."
            )
            hb < 10.0 -> Triple(
                "⚠️ **મધ્યમ એનિમિયા (Moderate Anemia • Hb = ${formatOneDecimal(hb)} gm%)** — 2x IFA / MO સલાહથી IV Iron Sucrose.",
                "moderate_mild_anemia",
                "• **ટિપ**: Ganzoni ડૉઝ ગણવા માટે વજન સાથે લખો — દા.ત. `45 kg ${formatOneDecimal(hb)}`."
            )
            hb < 11.0 -> Triple(
                "⚠️ **હળવો એનિમિયા (Mild Anemia • Hb = ${formatOneDecimal(hb)} gm%)** — 2x Oral IFA દરરોજ અને 4 અઠવાડિયે ફરી Hb તપાસ.",
                "moderate_mild_anemia",
                "• **ટાર્ગેટ**: ડિલિવરી પહેલા Hb **≥ 11.0 gm%** લાવવું."
            )
            else -> Triple(
                "✅ **સામાન્ય હિમોગ્લોબિન (Normal Hb = ${formatOneDecimal(hb)} gm%)** — 1x પ્રોફિલેક્ટિક IFA દરરોજ ચાલુ રાખો.",
                "moderate_mild_anemia",
                "• **સલાહ**: Calcium ગોળી (2/દિવસ) IFA થી ઓછામાં ઓછા 2 કલાક અલગ લો."
            )
        }
        val entry = entries.firstOrNull { it.id == targetEntryId }
        return buildString {
            appendLine("# 🩺 Hb ત્વરિત મૂલ્યાંકન: ${formatOneDecimal(hb)} gm%")
            appendLine("• $badge")
            appendLine(extraNote)
            if (entry != null) {
                appendLine()
                appendLine(entry.response)
            }
        }
    }

    private fun buildGanzoniCalculation(weightKg: Double, actualHb: Double): String {
        val targetHb = 11.0
        val deficitHb = (targetHb - actualHb).coerceAtLeast(0.0)
        val hbDeficitMg = weightKg * deficitHb * 2.4
        val storeMg = if (weightKg >= 35.0) 500.0 else weightKg * 15.0
        val totalMg = (hbDeficitMg + storeMg).roundToInt()
        val ampoules100mg = ceil(totalMg / 100.0).toInt().coerceAtLeast(0)
        val sessions200mg = ceil(ampoules100mg / 2.0).toInt().coerceAtLeast(0)

        return buildString {
            appendLine("# 📋 Ganzoni ડૉઝ ગણતરી (Offline Calculator)")
            appendLine()
            appendLine("૧. 📊 આપેલ વિગત")
            appendLine("• વજન (Weight): **${formatOneDecimal(weightKg)} kg**")
            appendLine("• હાલનું Hb (Actual Hb): **${formatOneDecimal(actualHb)} gm%** | Target Hb: **11.0 gm%**")
            appendLine()
            appendLine("૨. 💉 ગણતરી (Total Iron Deficit)")
            appendLine("• સૂત્ર: `[${formatOneDecimal(weightKg)} × (11.0 - ${formatOneDecimal(actualHb)}) × 2.4] + ${storeMg.roundToInt()} mg`")
            appendLine("• Hb માટે જરૂરી આયર્ન: **${hbDeficitMg.roundToInt()} mg**")
            appendLine("• Iron Stores: **${storeMg.roundToInt()} mg**")
            appendLine("• **કુલ આયર્ન ખાધ (Total Deficit)**: **$totalMg mg**")
            appendLine("• અંદાજિત **100 mg IV Iron Sucrose Ampoules**: **$ampoules100mg ampoules**")
            appendLine("• સામાન્ય સેશન પ્લાન (200 mg / 100 ml NS): **~$sessions200mg સેશન** (48 કલાકના અંતરે)")
            appendLine()
            if (actualHb < 7.0) {
                appendLine("૩. 🚨 ખાસ ચેતવણી (Hb < 7.0 gm%)")
                appendLine("• Hb **${formatOneDecimal(actualHb)} gm%** ગંભીર એનિમિયા છે! સબસેન્ટરમાં સીધું IV Iron Sucrose ન આપો — પહેલા **CHC/FRU ખાતે Blood Transfusion** મૂલ્યાંકન કરાવો.")
            } else {
                appendLine("૩. ✅ સુરક્ષા નિયમો")
                appendLine("• પ્રથમ ત્રિમાસિક (**<14 અઠવાડિયા**) માં IV Iron Sucrose **આપવું નહીં**.")
                appendLine("• MO ની દેખરેખમાં જ આપો અને Anaphylaxis kit (Adrenaline) તૈયાર રાખો.")
            }
        }
    }

    private fun buildLiveThoLetter(metrics: MHMetrics, records: List<CalculatedWomanData>): String {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
        val severeNames = records.filter { it.isCriticalHb }
            .joinToString(", ") { "${it.name} (Hb: ${it.severeHb})" }
            .ifBlank { "હાલમાં કોઈ નવો કેસ નથી" }

        return buildString {
            appendLine("# 📝 સત્તાવાર પત્ર ડ્રાફ્ટ (THO શ્રી ને રજૂઆત)")
            appendLine("• તારીખ: **$today**")
            appendLine()
            appendLine("૧. 📋 સંબોધન અને વિષય")
            appendLine("• **પ્રતિ**, માનનીય તાલુકા હેલ્થ ઓફિસર (THO) શ્રી,")
            appendLine("• **દ્વારા**: મેડિકલ ઓફિસર શ્રી, ${AamProfileContext.displayPhcName("PHC")}")
            appendLine("• **વિષય**: ${AamProfileContext.displayShortCentreName("પેટાકેન્દ્ર")} ખાતે ગંભીર એનિમિયા (Hb < 7 gm%) અને HRP કેસોના ફોલો-અપ અંગેનો અહેવાલ.")
            appendLine()
            appendLine("૨. 📊 વર્તમાન લાઈવ સ્થિતિ (${AamProfileContext.displayShortCentreName("AAM")})")
            appendLine("• કુલ નોંધાયેલ સગર્ભા બહેનો: **${metrics.totalRegistered}** (T1: ${metrics.trimester1}, T2: ${metrics.trimester2}, T3: ${metrics.trimester3})")
            appendLine("• હાઈ-રિસ્ક ગર્ભાવસ્થા (HRP): **${metrics.highRiskCount}** કેસ")
            appendLine("• ગંભીર એનિમિયા (Hb < 7 gm%): **${metrics.severeAnemiaCount}** કેસ — $severeNames")
            appendLine("• મધ્યમ એનિમિયા: **${metrics.moderateAnemiaCount}** કેસ")
            appendLine()
            appendLine("૩. ✅ કરેલ કાર્યવાહી")
            appendLine("• ઉપરોક્ત ગંભીર એનિમિયા અને HRP માતાઓને 108/CHC/FRU રેફરલ, નિયમિત હોમ વિઝિટ અને પોષણ પરામર્શ આપવામાં આવી રહેલ છે. આપના માર્ગદર્શન બદલ આભાર.")
            appendLine("• **આપનો વિશ્વાસુ**, ${AamProfileContext.displaySignature()}")
        }
    }

    private fun buildQuickDirectory(): String {
        return buildString {
            appendLine("# 📋 TeCHO+ 100% Offline ક્લિનિકલ સહાયક")
            appendLine("હું ઇન્ટરનેટ કે Firebase વગર તરત જ નીચેના વિષયો પર માર્ગદર્શન આપી શકું છું:")
            appendLine()
            appendLine("૧. 🚨 એનિમિયા અને Ganzoni ડૉઝ")
            appendLine("• પૂછો: `ગંભીર એનિમિયા`, `6.4`, `Hb 8.5`, અથવા `45 kg 6.5` (Ganzoni ગણતરી)")
            appendLine()
            appendLine("૨. 💉 TD રસીકરણ નિયમો")
            appendLine("• પૂછો: `TD રસીકરણ નિયમો`, `Td-1`, `Td-2 gap`, `Td-Booster`")
            appendLine()
            appendLine("૩. ⚠️ હાઈ-રિસ્ક (HRP), BP, GDM & સિકલ સેલ")
            appendLine("• પૂછો: `BP 140/90`, `PIH`, `GDM`, `LSCS`, `Twin`, `Sickle cell`")
            appendLine()
            appendLine("૪. 🗓️ ANC શેડ્યૂલ, મમતા દિવસ & આહાર")
            appendLine("• પૂછો: `ANC 1-4`, `PMSMA`, `મમતા દિવસ`, `દેશી આહાર`, `નમોશ્રી`, `WhatsApp`")
            appendLine()
            appendLine("૫. 📊 લાઈવ રજીસ્ટર ડેટા")
            appendLine("• ઉપર **\"લાઈવ રજીસ્ટર\"** બટન દબાવો અથવા લખો `હાઈ-રિસ્ક સમીક્ષા` — હું HRP, Hb <7 અને બાકી Td રસીના સાચા આંકડા બતાવીશ!")
        }
    }

    private fun isLiveRegisterIntent(norm: String): Boolean {
        val phrases = listOf(
            "હાઈ-રિસ્ક સમીક્ષા",
            "જટિલ hrp કેસ વિશ્લેષણ",
            "પ્રાથમિકતા યાદી",
            "લાઈવ રજીસ્ટર",
            "live register",
            "live data",
            "register summary",
            "patient data",
            "તમામ હાઈ-રિસ્ક",
            "કેટલા કેસ",
            "કેટલા hrp",
            "overdue td",
            "બાકી td",
            "બાકી રસી",
            "current status",
            "રજીસ્ટર ડેટા",
            "morjadi સબસેન્ટરના હાલના"
        )
        return phrases.any { norm.contains(it) }
    }

    private fun extractHbValue(norm: String): Double? {
        // Match explicit "hb 6.4" / "hemoglobin 6.4" / "હિમોગ્લોબિન 6.4" / "6.4 gm%"
        val explicitPatterns = listOf(
            Regex("""(?:hb|hgb|hemoglobin|હિમોગ્લોબિન|હિમોગ્લોબીન)\s*[:=-]?\s*(\d{1,2}(?:\.\d{1,2})?)"""),
            Regex("""(\d{1,2}(?:\.\d{1,2})?)\s*(?:gm%|g/dl|gm\s*%|gm)""")
        )
        for (p in explicitPatterns) {
            val v = p.find(norm)?.groupValues?.get(1)?.toDoubleOrNull()
            if (v != null && v in 2.0..18.0) return v
        }
        // Standalone decimal value like "6.4" or "8.5" (excluding BP / kg context)
        if (!norm.contains("/") && !norm.contains("kg") && !norm.contains("કિલો")) {
            val solo = Regex("""\b(\d{1,2}\.\d{1,2})\b""").find(norm)?.groupValues?.get(1)?.toDoubleOrNull()
            if (solo != null && solo in 2.0..18.0) return solo
        }
        return null
    }

    private fun extractWeightKg(norm: String): Double? {
        val m = Regex("""(\d{2,3}(?:\.\d)?)\s*(?:kg|કિલો|kgs|kilo)""").find(norm)
        val v = m?.groupValues?.get(1)?.toDoubleOrNull()
        return if (v != null && v in 25.0..140.0) v else null
    }

    private fun extractBloodPressure(norm: String): Pair<Int, Int>? {
        val m = Regex("""\b(\d{2,3})\s*/\s*(\d{2,3})\b""").find(norm) ?: return null
        val sys = m.groupValues[1].toIntOrNull() ?: return null
        val dia = m.groupValues[2].toIntOrNull() ?: return null
        return if (sys in 60..260 && dia in 30..160 && sys > dia) sys to dia else null
    }

    private fun formatOneDecimal(v: Double): String = String.format(Locale.US, "%.1f", v)
}
