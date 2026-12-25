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
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.gp.ancshield.MainActivity
import com.gp.ancshield.R
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.AppDatabase
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.MaternalRepository
import com.gp.ancshield.data.WomanVaccineProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ReminderScheduleConfig(
    val enabled: Boolean = true,
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val endHour: Int = 17,
    val endMinute: Int = 0,
    val intervalMinutes: Int = 60,
    val includeAncPending: Boolean = true,
    val includeTdOverdue: Boolean = true,
    val includePncPending: Boolean = true,
    val includeInfantVaccinePending: Boolean = true,
    val includeMissingPhotoProof: Boolean = true,
    val soundEnabled: Boolean = true
) {
    fun normalized(): ReminderScheduleConfig {
        val safeStartH = startHour.coerceIn(0, 23)
        val safeStartM = startMinute.coerceIn(0, 59)
        val safeEndH = endHour.coerceIn(0, 23)
        val safeEndM = endMinute.coerceIn(0, 59)
        val startTotal = safeStartH * 60 + safeStartM
        val endTotal = safeEndH * 60 + safeEndM
        val finalEndH = if (endTotal < startTotal) safeStartH else safeEndH
        val finalEndM = if (endTotal < startTotal) safeStartM else safeEndM
        val safeInterval = intervalMinutes.coerceIn(15, 360)
        return copy(
            startHour = safeStartH,
            startMinute = safeStartM,
            endHour = finalEndH,
            endMinute = finalEndM,
            intervalMinutes = safeInterval
        )
    }
}

data class PendingEntriesSummary(
    val ancPendingCount: Int,
    val tdOverdueCount: Int,
    val pncPendingVisitCount: Int,
    val pncMissingPhotoCount: Int,
    val infantVaccineDueCount: Int,
    val totalPendingItems: Int,
    val recommendedOpenTab: String,
    val titleGu: String,
    val shortBodyGu: String,
    val expandedBigTextGu: String
)

class HourlyPendingEntriesWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val isManualTest = inputData.getBoolean(PendingEntriesReminderScheduler.KEY_IS_MANUAL_TEST, false)
        val config = PendingEntriesReminderScheduler.loadConfig(applicationContext)

        try {
            if (!isManualTest) {
                if (!config.enabled) {
                    return@withContext Result.success()
                }
                // Always chain the next exact slot right away so the schedule never drifts or dies.
                PendingEntriesReminderScheduler.scheduleNextTick(applicationContext, config)

                val nowMillis = System.currentTimeMillis()
                if (!PendingEntriesReminderScheduler.isWithinActiveWindow(config, nowMillis)) {
                    return@withContext Result.success()
                }
            }

            val db = AppDatabase.getInstance(applicationContext)
            var rawRecords = db.pregnantWomanDao().getAllRecordsSnapshot()
            if (rawRecords.isEmpty() && !MaternalRepository.isVillageDataCleared(applicationContext)) {
                rawRecords = InitialRecordsData.getInitialMorjadiRecords()
            }
            val allProofs = db.ancProofDao().getAllProofsSnapshot()

            val allCalculated = rawRecords.map { TechoFormulas.calculateRecordDetails(it) }
            val activeAnc = PncDeliveryManager.filterActiveAnc(allCalculated)
            val pncRecords = PncDeliveryManager.filterDeliveredPnc(allCalculated)
            val vaccineProfiles = activeAnc.map { VaccineAndCalculators.calculateWomanVaccineSchedule(it) }

            val summary = PendingEntriesReminderScheduler.computePendingEntriesSummary(
                activeAncRecords = activeAnc,
                pncRecords = pncRecords,
                vaccineProfiles = vaccineProfiles,
                allProofs = allProofs,
                config = config
            )

            if (summary.totalPendingItems > 0 || isManualTest) {
                PendingEntriesReminderScheduler.postNotification(
                    context = applicationContext,
                    summary = summary,
                    soundEnabled = config.soundEnabled,
                    isTest = isManualTest
                )
            }

            Result.success()
        } catch (_: Exception) {
            if (!isManualTest && config.enabled) {
                PendingEntriesReminderScheduler.scheduleNextTick(applicationContext, config)
            }
            Result.success()
        }
    }
}

object PendingEntriesReminderScheduler {

    private const val PREFS_NAME = "anc_shield_pending_reminder_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_START_HOUR = "start_hour"
    private const val KEY_START_MINUTE = "start_minute"
    private const val KEY_END_HOUR = "end_hour"
    private const val KEY_END_MINUTE = "end_minute"
    private const val KEY_INTERVAL_MIN = "interval_minutes"
    private const val KEY_INC_ANC = "include_anc"
    private const val KEY_INC_TD = "include_td"
    private const val KEY_INC_PNC = "include_pnc"
    private const val KEY_INC_INFANT_VAX = "include_infant_vax"
    private const val KEY_INC_NO_PHOTO = "include_missing_photo"
    private const val KEY_SOUND = "sound_enabled"

    const val KEY_IS_MANUAL_TEST = "is_manual_test"
    const val WORK_NAME_NEXT_TICK = "anc_shield_hourly_pending_next_tick"
    private const val WORK_NAME_TEST_NOW = "anc_shield_hourly_pending_test_now"
    const val CHANNEL_ID_SOUND = "anc_shield_hourly_pending_channel_v1"
    const val CHANNEL_ID_SILENT = "anc_shield_hourly_pending_silent_v1"
    private const val NOTIFICATION_ID = 8401

    val ALLOWED_INTERVALS_MINUTES = listOf(30, 60, 120, 180)

    fun loadConfig(context: Context): ReminderScheduleConfig {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ReminderScheduleConfig(
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            startHour = prefs.getInt(KEY_START_HOUR, 9),
            startMinute = prefs.getInt(KEY_START_MINUTE, 0),
            endHour = prefs.getInt(KEY_END_HOUR, 17),
            endMinute = prefs.getInt(KEY_END_MINUTE, 0),
            intervalMinutes = prefs.getInt(KEY_INTERVAL_MIN, 60),
            includeAncPending = prefs.getBoolean(KEY_INC_ANC, true),
            includeTdOverdue = prefs.getBoolean(KEY_INC_TD, true),
            includePncPending = prefs.getBoolean(KEY_INC_PNC, true),
            includeInfantVaccinePending = prefs.getBoolean(KEY_INC_INFANT_VAX, true),
            includeMissingPhotoProof = prefs.getBoolean(KEY_INC_NO_PHOTO, true),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true)
        ).normalized()
    }

    fun saveConfig(context: Context, config: ReminderScheduleConfig): ReminderScheduleConfig {
        val normalized = config.normalized()
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, normalized.enabled)
            .putInt(KEY_START_HOUR, normalized.startHour)
            .putInt(KEY_START_MINUTE, normalized.startMinute)
            .putInt(KEY_END_HOUR, normalized.endHour)
            .putInt(KEY_END_MINUTE, normalized.endMinute)
            .putInt(KEY_INTERVAL_MIN, normalized.intervalMinutes)
            .putBoolean(KEY_INC_ANC, normalized.includeAncPending)
            .putBoolean(KEY_INC_TD, normalized.includeTdOverdue)
            .putBoolean(KEY_INC_PNC, normalized.includePncPending)
            .putBoolean(KEY_INC_INFANT_VAX, normalized.includeInfantVaccinePending)
            .putBoolean(KEY_INC_NO_PHOTO, normalized.includeMissingPhotoProof)
            .putBoolean(KEY_SOUND, normalized.soundEnabled)
            .apply()

        if (normalized.enabled) {
            scheduleNextTick(context, normalized)
        } else {
            cancelScheduled(context)
        }
        return normalized
    }

    fun cancelScheduled(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME_NEXT_TICK)
    }

    fun scheduleNextTick(
        context: Context,
        configOverride: ReminderScheduleConfig? = null
    ) {
        val config = (configOverride ?: loadConfig(context)).normalized()
        val wm = WorkManager.getInstance(context.applicationContext)
        if (!config.enabled) {
            wm.cancelUniqueWork(WORK_NAME_NEXT_TICK)
            return
        }

        val now = System.currentTimeMillis()
        val nextTriggerAt = calculateNextTriggerTimeMillis(config, now)
        val delayMs = (nextTriggerAt - now).coerceAtLeast(60_000L)

        val offlineConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val request = OneTimeWorkRequestBuilder<HourlyPendingEntriesWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setConstraints(offlineConstraints)
            .addTag(WORK_NAME_NEXT_TICK)
            .build()

        wm.enqueueUniqueWork(
            WORK_NAME_NEXT_TICK,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun triggerTestNotificationNow(context: Context) {
        val offlineConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val input = Data.Builder()
            .putBoolean(KEY_IS_MANUAL_TEST, true)
            .build()

        val request = OneTimeWorkRequestBuilder<HourlyPendingEntriesWorker>()
            .setConstraints(offlineConstraints)
            .setInputData(input)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            WORK_NAME_TEST_NOW,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    /**
     * Generates all daily trigger slots `(hour, minute)` within `[start, end]` inclusive
     * spaced by [ReminderScheduleConfig.intervalMinutes].
     * Default (09:00–17:00, every 60m) yields 9 slots: 9:00 AM, 10:00 AM, ..., 5:00 PM.
     */
    fun generateDailyTriggerTimes(config: ReminderScheduleConfig): List<Pair<Int, Int>> {
        val c = config.normalized()
        val startTotal = c.startHour * 60 + c.startMinute
        val endTotal = c.endHour * 60 + c.endMinute
        val slots = mutableListOf<Pair<Int, Int>>()
        var cur = startTotal
        while (cur <= endTotal && slots.size < 48) {
            slots += (cur / 60) to (cur % 60)
            cur += c.intervalMinutes
        }
        return slots
    }

    fun isWithinActiveWindow(config: ReminderScheduleConfig, nowMillis: Long): Boolean {
        val c = config.normalized()
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowTotal = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val startTotal = c.startHour * 60 + c.startMinute
        val endTotal = c.endHour * 60 + c.endMinute
        // Allow a 10-minute grace window after end time in case WorkManager defers slightly.
        return nowTotal in startTotal..(endTotal + 10)
    }

    /**
     * Calculates the exact next trigger timestamp strictly after [nowMillis].
     */
    fun calculateNextTriggerTimeMillis(
        config: ReminderScheduleConfig,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val c = config.normalized()
        val slots = generateDailyTriggerTimes(c)
        val base = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        for ((h, m) in slots) {
            val candidate = (base.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
            }
            if (candidate.timeInMillis > nowMillis + 5_000L) {
                return candidate.timeInMillis
            }
        }

        // All slots for today have passed -> schedule first slot tomorrow.
        val (firstH, firstM) = slots.first()
        val tomorrow = (base.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, firstH)
            set(Calendar.MINUTE, firstM)
        }
        return tomorrow.timeInMillis
    }

    fun formatTime12h(hour: Int, minute: Int): String {
        val safeH = hour.coerceIn(0, 23)
        val safeM = minute.coerceIn(0, 59)
        val amPm = if (safeH < 12) "AM" else "PM"
        val displayH = when {
            safeH == 0 -> 12
            safeH > 12 -> safeH - 12
            else -> safeH
        }
        return if (safeM == 0) {
            "$displayH:00 $amPm"
        } else {
            String.format(Locale.US, "%d:%02d %s", displayH, safeM, amPm)
        }
    }

    fun formatIntervalShort(intervalMinutes: Int): String {
        return when {
            intervalMinutes < 60 -> "${intervalMinutes}m"
            intervalMinutes % 60 == 0 -> "${intervalMinutes / 60}h"
            else -> "${intervalMinutes}m"
        }
    }

    fun formatScheduleBadge(config: ReminderScheduleConfig): String {
        val c = config.normalized()
        if (!c.enabled) return "Alerts Off"
        return "${formatTime12h(c.startHour, c.startMinute)}–${formatTime12h(c.endHour, c.endMinute)} • ${formatIntervalShort(c.intervalMinutes)}"
    }

    fun formatScheduleSummary(config: ReminderScheduleConfig): String {
        val c = config.normalized()
        if (!c.enabled) return "Paused • Turn on to receive pending entry alerts"
        val slots = generateDailyTriggerTimes(c)
        val intervalLabel = when (c.intervalMinutes) {
            60 -> "Every 1 hr"
            120 -> "Every 2 hr"
            180 -> "Every 3 hr"
            else -> "Every ${c.intervalMinutes} min"
        }
        return "${formatTime12h(c.startHour, c.startMinute)} – ${formatTime12h(c.endHour, c.endMinute)} • $intervalLabel (${slots.size} alerts/day)"
    }

    fun computePendingEntriesSummary(
        activeAncRecords: List<CalculatedWomanData>,
        pncRecords: List<CalculatedWomanData>,
        vaccineProfiles: List<WomanVaccineProfile>,
        allProofs: List<AncProofEntity>,
        config: ReminderScheduleConfig,
        today: Calendar = Calendar.getInstance()
    ): PendingEntriesSummary {
        val ancPending = if (config.includeAncPending) {
            activeAncRecords.count { it.hasMissedVisit || it.hasActiveVisitTime || it.hasUpcoming3Days }
        } else 0

        val tdOverdue = if (config.includeTdOverdue) {
            vaccineProfiles.count { it.hasOverdue || it.overallStatus == "overdue" }
        } else 0

        val pncPendingVisits = if (config.includePncPending) {
            pncRecords.sumOf { w ->
                val details = PncDeliveryManager.extractDeliveryDetails(w.record)
                PncDeliveryManager.calculatePncCheckpoints(details, today).count { it.isDueToday || it.isOverdue }
            }
        } else 0

        val pncMissingPhotos = if (config.includeMissingPhotoProof) {
            pncRecords.sumOf { w ->
                PncVisitChecklistManager.countVisitsMissingPhotoProof(w.record, allProofs)
            }
        } else 0

        val infantVaxDue = if (config.includeInfantVaccinePending) {
            pncRecords.count { PncDeliveryManager.hasPendingChildVaccineDue(it.record, today) }
        } else 0

        val total = ancPending + tdOverdue + pncPendingVisits + pncMissingPhotos + infantVaxDue
        val pncTotal = pncPendingVisits + pncMissingPhotos + infantVaxDue
        val openTab = if (pncTotal > 0 && pncTotal >= ancPending + tdOverdue) "PNC" else "DUE_LIST"

        val centre = AamProfileContext.displayShortCentreName("AAM")
        val titleGu = if (total > 0) {
            "$centre • $total બાકી એન્ટ્રી એલર્ટ"
        } else {
            "$centre • બધી એન્ટ્રી અપડેટ છે ✓"
        }

        val parts = buildList {
            if (config.includePncPending && pncPendingVisits > 0) add("PNC બાકી: $pncPendingVisits")
            if (config.includeMissingPhotoProof && pncMissingPhotos > 0) add("ફોટો પ્રૂફ બાકી: $pncMissingPhotos")
            if (config.includeInfantVaccinePending && infantVaxDue > 0) add("બાળ રસી: $infantVaxDue")
            if (config.includeAncPending && ancPending > 0) add("ANC બાકી: $ancPending")
            if (config.includeTdOverdue && tdOverdue > 0) add("Td ઓવરડ્યુ: $tdOverdue")
        }
        val shortBody = if (parts.isEmpty()) {
            "હાલ કોઈ બાકી ANC/PNC/રસી એન્ટ્રી નથી."
        } else {
            parts.joinToString(" • ")
        }

        val bigText = buildString {
            appendLine("⏰ ${formatScheduleSummary(config)}")
            if (config.includePncPending) appendLine("• PNC હોમ વિઝિટ બાકી/ઓવરડ્યુ: $pncPendingVisits")
            if (config.includeMissingPhotoProof) appendLine("• ફોટો પ્રૂફ વગરની પૂર્ણ વિઝિટ: $pncMissingPhotos")
            if (config.includeInfantVaccinePending) appendLine("• બાળ રસીકરણ બાકી (માતાઓ): $infantVaxDue")
            if (config.includeAncPending) appendLine("• ANC તપાસ બાકી/ડ્યુ (3 દિવસ): $ancPending")
            if (config.includeTdOverdue) appendLine("• ઓવરડ્યુ Td-1 / Td-2 રસી: $tdOverdue")
            append("બાકી એન્ટ્રી પૂર્ણ કરવા અને ફોટો પ્રૂફ ઉમેરવા ટેપ કરો.")
        }

        return PendingEntriesSummary(
            ancPendingCount = ancPending,
            tdOverdueCount = tdOverdue,
            pncPendingVisitCount = pncPendingVisits,
            pncMissingPhotoCount = pncMissingPhotos,
            infantVaccineDueCount = infantVaxDue,
            totalPendingItems = total,
            recommendedOpenTab = openTab,
            titleGu = titleGu,
            shortBodyGu = shortBody,
            expandedBigTextGu = bigText
        )
    }

    fun postNotification(
        context: Context,
        summary: PendingEntriesSummary,
        soundEnabled: Boolean,
        isTest: Boolean = false
    ) {
        val channelId = if (soundEnabled) CHANNEL_ID_SOUND else CHANNEL_ID_SILENT
        ensureChannels(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", summary.recommendedOpenTab)
        }
        val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pendingIntent = PendingIntent.getActivity(context, NOTIFICATION_ID, launchIntent, piFlags)

        val finalTitle = if (isTest) "[Test] ${summary.titleGu}" else summary.titleGu

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(finalTitle)
            .setContentText(summary.shortBodyGu)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(finalTitle)
                    .bigText(summary.expandedBigTextGu)
            )
            .setPriority(if (soundEnabled) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setSilent(!soundEnabled)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }

    private fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val soundChannel = NotificationChannel(
                CHANNEL_ID_SOUND,
                "Hourly Pending Entries Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Configurable alerts (default 9:00 AM–5:00 PM hourly) for pending ANC, PNC, infant vaccines, and missing visit photos."
            }
            val silentChannel = NotificationChannel(
                CHANNEL_ID_SILENT,
                "Hourly Pending Entries (Silent)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Silent hourly alerts for pending ANC, PNC, infant vaccines, and missing visit photos."
                setSound(null, null)
                enableVibration(false)
            }
            manager.createNotificationChannel(soundChannel)
            manager.createNotificationChannel(silentChannel)
        }
    }
}
