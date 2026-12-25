package com.gp.ancshield.domain

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.gp.ancshield.MainActivity
import com.gp.ancshield.R
import com.gp.ancshield.data.AppDatabase
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.MaternalRepository
import com.gp.ancshield.data.WomanVaccineProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class MorningBriefingSummary(
    val ancDueNext3DaysOrActive: List<CalculatedWomanData>,
    val ancDueNext3DaysOnly: List<CalculatedWomanData>,
    val overdueTdProfiles: List<WomanVaccineProfile>,
    val severeHighRiskCases: List<CalculatedWomanData>,
    val titleGu: String,
    val shortBodyGu: String,
    val expandedBigTextGu: String
)

class DailyMorningAncCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val dao = AppDatabase.getInstance(applicationContext).pregnantWomanDao()
            var rawRecords = dao.getAllRecordsSnapshot()
            if (rawRecords.isEmpty() && !MaternalRepository.isVillageDataCleared(applicationContext)) {
                rawRecords = InitialRecordsData.getInitialMorjadiRecords()
            }

            if (rawRecords.isEmpty()) {
                return@withContext Result.success()
            }

            val calculatedRecords = PncDeliveryManager.filterActiveAnc(
                rawRecords.map { TechoFormulas.calculateRecordDetails(it) }
            )
            if (calculatedRecords.isEmpty()) {
                return@withContext Result.success()
            }
            val vaccineProfiles = calculatedRecords.map {
                VaccineAndCalculators.calculateWomanVaccineSchedule(it)
            }

            val briefing = DailyMorningWorkScheduler.computeMorningBriefingSummary(
                calculatedRecords = calculatedRecords,
                vaccineProfiles = vaccineProfiles
            )

            DailyMorningWorkScheduler.postMorningSystemNotification(
                context = applicationContext,
                briefing = briefing
            )

            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

object DailyMorningWorkScheduler {

    const val WORK_NAME_DAILY_830AM = "anc_shield_daily_830am_check"
    private const val WORK_NAME_IMMEDIATE_BRIEFING = "anc_shield_immediate_morning_briefing"
    const val CHANNEL_ID = "anc_shield_daily_morning_channel"
    private const val NOTIFICATION_ID = 8301

    /**
     * Schedules a daily offline WorkManager check at 8:30 AM local time (no internet required).
     */
    fun scheduleDaily830AmCheck(context: Context) {
        val initialDelayMs = calculateDelayUntilNext830AmMillis()

        val offlineConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<DailyMorningAncCheckWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .setConstraints(offlineConstraints)
            .addTag(WORK_NAME_DAILY_830AM)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            WORK_NAME_DAILY_830AM,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )
    }

    /**
     * Triggers an immediate offline check & posts the morning clinical notification now.
     */
    fun triggerImmediateMorningBriefingNow(context: Context) {
        val offlineConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val oneTimeRequest = OneTimeWorkRequestBuilder<DailyMorningAncCheckWorker>()
            .setConstraints(offlineConstraints)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            WORK_NAME_IMMEDIATE_BRIEFING,
            ExistingWorkPolicy.REPLACE,
            oneTimeRequest
        )
    }

    /**
     * Calculates milliseconds from current time until next 8:30 AM.
     */
    fun calculateDelayUntilNext830AmMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val nowCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
        }
        val targetCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (targetCal.timeInMillis <= nowCal.timeInMillis) {
            targetCal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return (targetCal.timeInMillis - nowCal.timeInMillis).coerceAtLeast(60_000L)
    }

    fun computeMorningBriefingSummary(
        calculatedRecords: List<CalculatedWomanData>,
        vaccineProfiles: List<WomanVaccineProfile>
    ): MorningBriefingSummary {
        // 1. Mothers with ANC visits due within the next 3 days (or active today)
        val ancDueNext3DaysOnly = calculatedRecords.filter { it.hasUpcoming3Days }
        val ancDueNext3DaysOrActive = calculatedRecords.filter {
            it.hasUpcoming3Days || it.hasActiveVisitTime || it.hasMissedVisit
        }

        // 2. Overdue Td-1 / Td-2 vaccinations
        val overdueTdProfiles = vaccineProfiles.filter {
            it.hasOverdue || it.overallStatus == "overdue"
        }

        // 3. Active Severe High-Risk cases (Hb < 7.0 or BP >= 140/90) needing follow-up
        val severeHighRiskCases = calculatedRecords.filter { w ->
            w.isCriticalHb ||
                w.systolicBp >= 140 ||
                w.diastolicBp >= 90 ||
                (w.hbLevel != null && w.hbLevel!! in 1.0..6.99) ||
                w.highRiskReasons.any {
                    it.contains("PIH", ignoreCase = true) ||
                        it.contains("BP", ignoreCase = true) ||
                        it.contains("Hypertension", ignoreCase = true) ||
                        it.contains("Severe Anemia", ignoreCase = true) ||
                        it.contains("ગંભીર એનિમિયા", ignoreCase = true)
                }
        }

        val ancPreviewNames = (ancDueNext3DaysOnly.ifEmpty { ancDueNext3DaysOrActive })
            .take(3)
            .joinToString(", ") { it.name.substringBefore(" ") }
            .ifEmpty { "કોઈ નહીં" }

        val tdPreviewNames = overdueTdProfiles
            .take(3)
            .joinToString(", ") { it.record.name.substringBefore(" ") }
            .ifEmpty { "કોઈ નહીં" }

        val severePreviewNames = severeHighRiskCases
            .take(3)
            .joinToString(", ") { it.name.substringBefore(" ") }
            .ifEmpty { "કોઈ નહીં" }

        val titleGu = "ANC Shield • 8:30 AM દૈનિક ફિલ્ડ એલર્ટ (${AamProfileContext.displayShortCentreName("AAM")})"
        val shortBodyGu = "ANC 3-દિવસ ડ્યુ: ${ancDueNext3DaysOnly.size} (સક્રિય: ${ancDueNext3DaysOrActive.size}) • ઓવરડ્યુ Td રસી: ${overdueTdProfiles.size} • ગંભીર HRP (Hb<7/PIH): ${severeHighRiskCases.size}"

        val expandedBigTextGu = buildString {
            appendLine("📅 આજની સવારની ક્લિનિકલ પ્રાથમિકતા યાદી:")
            appendLine("1️⃣ આગામી 3 દિવસમાં ANC ડ્યુ: ${ancDueNext3DaysOnly.size} બહેનો (કુલ સક્રિય/ડ્યુ: ${ancDueNext3DaysOrActive.size}) — [$ancPreviewNames]")
            appendLine("2️⃣ ઓવરડ્યુ Td-1 / Td-2 રસીકરણ: ${overdueTdProfiles.size} બહેનો — [$tdPreviewNames]")
            appendLine("3️⃣ ગંભીર હાઈ-રિસ્ક (Hb < 7.0 અથવા BP ≥ 140/90): ${severeHighRiskCases.size} બહેનો — [$severePreviewNames]")
            append("મમતા દિવસ (VHND) પ્લાનર અને ASHA કોલિંગ લિસ્ટ ખોલવા ટેપ કરો.")
        }

        return MorningBriefingSummary(
            ancDueNext3DaysOrActive = ancDueNext3DaysOrActive,
            ancDueNext3DaysOnly = ancDueNext3DaysOnly,
            overdueTdProfiles = overdueTdProfiles,
            severeHighRiskCases = severeHighRiskCases,
            titleGu = titleGu,
            shortBodyGu = shortBodyGu,
            expandedBigTextGu = expandedBigTextGu
        )
    }

    fun postMorningSystemNotification(
        context: Context,
        briefing: MorningBriefingSummary
    ) {
        ensureNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "DUE_LIST")
        }

        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            launchIntent,
            pendingIntentFlags
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(briefing.titleGu)
            .setContentText(briefing.shortBodyGu)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(briefing.titleGu)
                    .bigText(briefing.expandedBigTextGu)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }

    private fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "ANC Shield 8:30 AM Daily Clinical Briefing",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily 8:30 AM offline notification summarizing ANC visits due in 3 days, overdue Td vaccines, and severe High-Risk cases."
            }
            manager.createNotificationChannel(channel)
        }
    }
}

// =========================================================================
// MAMTA DIWAS / VHND CAMP PLANNER — AUTO-FILTER & ASHA CALLING LIST BUILDER
// =========================================================================
data class VhndCampBeneficiaryItem(
    val woman: CalculatedWomanData,
    val needsAncCheckup: Boolean,
    val ancDueLabel: String?,
    val needsTdVaccine: Boolean,
    val tdDueLabel: String?,
    val needsLabTests: Boolean,
    val labDueLabel: String?,
    val isSevereHrpFollowUp: Boolean,
    val severeHrpLabel: String?,
    val requiredServicesListGu: List<String>
)

object MamtaDiwasCampPlanner {

    fun buildVhndCampDueList(
        records: List<CalculatedWomanData>
    ): List<VhndCampBeneficiaryItem> {
        return records.mapNotNull { w ->
            val vProfile = VaccineAndCalculators.calculateWomanVaccineSchedule(w)

            // 1. ANC Checkup due (Missed, Active Window, or Upcoming in 3 Days)
            val needsAnc = w.hasMissedVisit || w.hasActiveVisitTime || w.hasUpcoming3Days
            val ancLabel = when {
                w.anc1Slot.slot != com.gp.ancshield.data.VisitSlotType.DONE &&
                    w.anc1Slot.slot != com.gp.ancshield.data.VisitSlotType.FUTURE -> "ANC-1 તપાસ"
                w.anc2Slot.slot != com.gp.ancshield.data.VisitSlotType.DONE &&
                    w.anc2Slot.slot != com.gp.ancshield.data.VisitSlotType.FUTURE -> "ANC-2 તપાસ"
                w.anc3Slot.slot != com.gp.ancshield.data.VisitSlotType.DONE &&
                    w.anc3Slot.slot != com.gp.ancshield.data.VisitSlotType.FUTURE -> "ANC-3 તપાસ"
                w.anc4Slot.slot != com.gp.ancshield.data.VisitSlotType.DONE &&
                    w.anc4Slot.slot != com.gp.ancshield.data.VisitSlotType.FUTURE -> "ANC-4 તપાસ"
                needsAnc -> "ANC તપાસ"
                else -> null
            }

            // 2. Td-1 / Td-2 Vaccination due or overdue
            val needsTd = !vProfile.isFullyVaccinated &&
                (vProfile.hasOverdue || vProfile.hasDueWithin5Days || !vProfile.td1.isDone || !vProfile.td2.isDone)
            val tdLabel = when {
                !vProfile.td1.isDone -> "Td-1 રસી"
                !vProfile.td2.isDone -> "Td-2 / Booster રસી"
                else -> null
            }

            // 3. Basic ANC Lab Tests pending
            val missingLabs = buildList {
                if (!w.bgRhDone.equals("Yes", true)) add("BgRh")
                if (!w.hivDone.equals("Yes", true)) add("HIV")
                if (!w.hbsAgDone.equals("Yes", true)) add("HBsAg")
                if (!w.sickleDone.equals("Yes", true)) add("Sickle Cell")
            }
            val needsLab = missingLabs.isNotEmpty()
            val labLabel = if (needsLab) "${missingLabs.joinToString("/")} લેબ ટેસ્ટ" else null

            // 4. Severe High-Risk (Hb < 7.0 or BP >= 140/90)
            val isSevereHrp = w.isCriticalHb ||
                w.systolicBp >= 140 ||
                w.diastolicBp >= 90 ||
                (w.hbLevel != null && w.hbLevel!! in 1.0..6.99)
            val severeLabel = when {
                w.isCriticalHb && (w.systolicBp >= 140 || w.diastolicBp >= 90) -> "ગંભીર એનિમિયા (Hb ${w.severeHb}) + PIH"
                w.isCriticalHb -> "ગંભીર એનિમિયા (Hb ${w.severeHb.ifBlank { "<7" }})"
                w.systolicBp >= 140 || w.diastolicBp >= 90 -> "PIH (BP ${w.systolicBp}/${w.diastolicBp})"
                else -> null
            }

            if (!needsAnc && !needsTd && !needsLab && !isSevereHrp) {
                return@mapNotNull null
            }

            val requiredServices = buildList {
                if (needsAnc && ancLabel != null) add(ancLabel)
                if (needsTd && tdLabel != null) add(tdLabel)
                if (needsLab && labLabel != null) add(labLabel)
                if (isSevereHrp && severeLabel != null) add("HRP ફોલો-અપ ($severeLabel)")
            }

            VhndCampBeneficiaryItem(
                woman = w,
                needsAncCheckup = needsAnc,
                ancDueLabel = ancLabel,
                needsTdVaccine = needsTd,
                tdDueLabel = tdLabel,
                needsLabTests = needsLab,
                labDueLabel = labLabel,
                isSevereHrpFollowUp = isSevereHrp,
                severeHrpLabel = severeLabel,
                requiredServicesListGu = requiredServices
            )
        }.sortedWith(
            compareByDescending<VhndCampBeneficiaryItem> { it.isSevereHrpFollowUp }
                .thenByDescending { it.woman.hasMissedVisit }
                .thenByDescending { it.needsAncCheckup }
                .thenByDescending { it.needsTdVaccine }
        )
    }

    /**
     * Resolves a beneficiary's sub-village prioritizing explicit AAM Morjadi assignment in `notes`.
     */
    fun resolveItemSubVillage(item: VhndCampBeneficiaryItem): String {
        val explicit = SubVillageAndPmmvyManager.extractSubVillage(item.woman.record)
        if (explicit.isNotBlank()) return explicit
        return item.woman.sc.trim().ifBlank { AamProfileContext.displayShortCentreName("AAM") }
    }

    /**
     * Counts due beneficiaries per sub-village key (lowercase trimmed).
     */
    fun countBySubVillage(
        items: List<VhndCampBeneficiaryItem>
    ): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        items.forEach { item ->
            val key = resolveItemSubVillage(item).lowercase(Locale.US)
            counts[key] = (counts[key] ?: 0) + 1
        }
        return counts
    }

    /**
     * Filters Mamta Day due items to one or more manually selected sub-villages.
     * Uses exact case-insensitive matching so "Morjadi 2" never collides with "Morjadi".
     * An empty [selectedSubVillages] set returns all items.
     */
    fun filterBySubVillages(
        items: List<VhndCampBeneficiaryItem>,
        selectedSubVillages: Set<String>
    ): List<VhndCampBeneficiaryItem> {
        if (selectedSubVillages.isEmpty()) return items
        val normalizedSet = selectedSubVillages.map { it.trim().lowercase(Locale.US) }.toSet()
        return items.filter { item ->
            resolveItemSubVillage(item).trim().lowercase(Locale.US) in normalizedSet
        }
    }

    /**
     * Formats a neat Gujarati bulleted calling list for ASHA / FHW / MPHW field coordination.
     */
    fun formatAshaCallingListWhatsAppMessage(
        items: List<VhndCampBeneficiaryItem>,
        subcenter: String = AamProfileContext.displayShortCentreName("AAM Centre"),
        phc: String = AamProfileContext.displayPhcName(""),
        selectedSubVillages: List<String> = emptyList()
    ): String {
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
        val ancCount = items.count { it.needsAncCheckup }
        val tdCount = items.count { it.needsTdVaccine }
        val labCount = items.count { it.needsLabTests }
        val hrpCount = items.count { it.isSevereHrpFollowUp || it.woman.isHighRisk }
        val villageHeader = when {
            selectedSubVillages.isEmpty() -> "તમામ પેટાગામ (All Sub-Villages)"
            selectedSubVillages.size == 1 -> selectedSubVillages.first()
            else -> "${selectedSubVillages.joinToString(", ")} (${selectedSubVillages.size} ગામ)"
        }

        return buildString {
            appendLine("🏥 *મમતા દિવસ (VHND) ડ્યુ યાદી — ASHA કોલિંગ લિસ્ટ*")
            appendLine("📍 AAM સબસેન્ટર: *$subcenter* (PHC: $phc) | તારીખ: $todayStr")
            appendLine("🏡 *પસંદ કરેલ પેટાગામ / ફળિયું: $villageHeader*")
            appendLine("📊 *કુલ બોલાવવાની સગર્ભા બહેનો: ${items.size}*")
            appendLine("   • ANC તપાસ ડ્યુ: $ancCount | Td રસી બાકી: $tdCount | લેબ ટેસ્ટ બાકી: $labCount | હાઈ-રિસ્ક (HRP): $hrpCount")
            appendLine("━━━━━━━━━━━━━━━━━━━━")

            items.forEachIndexed { index, item ->
                val w = item.woman
                val subVillage = resolveItemSubVillage(item)
                val nameParts = w.name.trim().split(Regex("\\s+"))
                val husbandExtracted = if (nameParts.size >= 2) nameParts[1] else "—"
                val phoneDisplay = w.mobile.ifBlank { "-" }
                val husbandPhonePart = if (w.husbandMobile.isNotBlank() && w.husbandMobile != "-" && w.husbandMobile != w.mobile) {
                    " / પતિ મો.: ${w.husbandMobile}"
                } else {
                    ""
                }
                val hrpTag = if (item.isSevereHrpFollowUp || w.isHighRisk) " 🚨 *[HRP]*" else ""
                val servicesStr = item.requiredServicesListGu.joinToString(", ")

                appendLine("${index + 1}. *${w.name}*$hrpTag")
                appendLine("   • ગામ: $subVillage | પતિ: $husbandExtracted")
                appendLine("   • 📞 મોબાઈલ: $phoneDisplay$husbandPhonePart")
                appendLine("   • ANC ID: ${w.id} | ગર્ભ: ${w.gestationalWeeks}w (EDD: ${w.edd.ifBlank { "-" }})")
                appendLine("   • જરૂરી સેવા: *$servicesStr*")
            }

            appendLine("━━━━━━━━━━━━━━━━━━━━")
            append("🙏 *આશા બહેન / FHW / MPHW નોંધ:* ઉપરોક્ત તમામ સગર્ભા બહેનોને મમતા કાર્ડ સાથે સમયસર મમતા દિવસ સેશન પર હાજર રાખવા વિનંતી. — *CHO $subcenter*")
        }
    }
}
