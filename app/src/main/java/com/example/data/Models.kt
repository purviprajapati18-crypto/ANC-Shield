package com.gp.ancshield.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "anc_proofs",
    foreignKeys = [
        ForeignKey(
            entity = PregnantWomanRecord::class,
            parentColumns = ["id"],
            childColumns = ["ancId"],
            onDelete = ForeignKey.RESTRICT,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["ancId"])]
)
data class AncProofEntity(
    @PrimaryKey val proofId: String,
    val ancId: String,
    val visitTag: String, // e.g., "ANC-1", "ANC-2", "Lab Report", "USG", "Signed Declaration", "Home Visit Photo", "Mamta Card"
    val filePath: String, // Permanent path inside context.filesDir/anc_proofs/{ancId}/
    val caption: String,
    val capturedTimestamp: Long,
    val extractedAiSummary: String = ""
)

data class AiLabUsgExtractionResult(
    val hemoglobinGdl: Double? = null,
    val bloodGroup: String = "",
    val sickleCellStatus: String = "",
    val hivStatus: String = "",
    val hbsagStatus: String = "",
    val vdrlStatus: String = "",
    val usgGestationalWeeks: Int? = null,
    val usgEdd: String = "",
    val placentaPosition: String = "",
    val summaryTextGu: String = "",
    val modelUsed: String = "gemini-4-hydrogen"
)

data class AiVoiceVisitExtractionResult(
    val ancVisitNumber: Int? = null,
    val visitDate: String = "",
    val weightKg: Double? = null,
    val systolicBp: Int? = null,
    val diastolicBp: Int? = null,
    val hemoglobinGdl: Double? = null,
    val td1Given: Boolean? = null,
    val td2Given: Boolean? = null,
    val bloodGroupDone: Boolean? = null,
    val hivDone: Boolean? = null,
    val hbsagDone: Boolean? = null,
    val sickleCellDone: Boolean? = null,
    val clinicalNotesSummary: String = "",
    val spokenTranscript: String = "",
    val modelUsed: String = "gemini-4-hydrogen"
)

enum class HrpRiskSeverity(
    val badgeLabelEn: String,
    val badgeLabelGu: String
) {
    NORMAL("Normal", "સામાન્ય"),
    MODERATE_RISK("Moderate Risk", "મધ્યમ જોખમ"),
    HIGH_RISK("High Risk", "હાઈ રિસ્ક")
}

@Entity(tableName = "pregnant_women")
data class PregnantWomanRecord(
    @PrimaryKey val id: String,
    val name: String,
    val phc: String = "",
    val sc: String = "",
    val lmp: String,
    val edd: String,
    val mobile: String,
    val husbandMobile: String = "-",
    val moderateHb: String = "",
    val severeHb: String = "",
    val td1: String = "Not Given",
    val td2: String = "Not Given",
    val bgRhDone: String = "Yes",
    val rhVe: String = "",
    val hbsAgDone: String = "Yes",
    val hivDone: String = "Yes",
    val sickleDone: String = "Yes",
    val anc1Status: String = "Done",
    val anc2Status: String = "",
    val anc3Status: String = "",
    val anc4Status: String = "",
    val techoDate1: String = "Not Done",
    val techoDate2: String = "Not Done",
    val techoDate3: String = "Not Done",
    val techoDate4: String = "Not Done",
    val window1Start: String = "",
    val window1End: String = "",
    val window2Start: String = "",
    val window2End: String = "",
    val window3Start: String = "",
    val window3End: String = "",
    val window4Start: String = "",
    val window4End: String = "",
    val namoshreeApproved: String = "No",
    val age: Int = 22,
    val notes: String = "",
    val isPendingSync: Boolean = false,
    val localUpdatedAt: Long = 0L,
    val syncSource: String = "synced",
    val hbLevel: Double? = null,
    val systolicBp: Int = 0,
    val diastolicBp: Int = 0,
    val gravida: Int = 1,
    val para: Int = 0,
    val heightCm: Double = 0.0,
    val weightKg: Double = 0.0
)

enum class VisitSlotType {
    DONE,
    MISSED,
    VISIT_TIME,
    UPCOMING_3DAYS,
    FUTURE
}

data class VisitSlotInfo(
    val slot: VisitSlotType,
    val status: String,
    val label: String,
    val daysDiff: Int,
    val windowStart: String,
    val windowEnd: String
)

data class PendingAction(
    val type: String, // "visit_time" | "missed_anc" | "upcoming_3days" | "missing_td" | "missing_lab" | "namoshree_pending" | "severe_anemia_critical" | "hypertension_pih" | "overdue_edd"
    val title: String,
    val details: String,
    val ancNum: Int? = null
)

data class CalculatedWomanData(
    val record: PregnantWomanRecord,
    val gestationalWeeks: Int,
    val gestationalDays: Int,
    val gestationalAgeText: String,
    val trimester: Int, // 1, 2, or 3
    val isHighRisk: Boolean,
    val isCriticalHb: Boolean,
    val highRiskReasons: List<String>,
    val anc1Slot: VisitSlotInfo,
    val anc2Slot: VisitSlotInfo,
    val anc3Slot: VisitSlotInfo,
    val anc4Slot: VisitSlotInfo,
    val hasMissedVisit: Boolean,
    val hasActiveVisitTime: Boolean,
    val hasUpcoming3Days: Boolean,
    val primarySlot: VisitSlotType,
    val pendingActions: List<PendingAction>,
    val riskSeverity: HrpRiskSeverity = when {
        isHighRisk -> HrpRiskSeverity.HIGH_RISK
        else -> HrpRiskSeverity.NORMAL
    },
    val riskBadgeLabel: String = riskSeverity.badgeLabelEn,
    val riskBadgeLabelGu: String = riskSeverity.badgeLabelGu,
    val isOverdueEdd: Boolean = false
) {
    val isModerateRisk: Boolean get() = riskSeverity == HrpRiskSeverity.MODERATE_RISK
    val id: String get() = record.id
    val name: String get() = record.name
    val phc: String get() = record.phc
    val sc: String get() = record.sc
    val lmp: String get() = record.lmp
    val edd: String get() = record.edd
    val mobile: String get() = record.mobile
    val husbandMobile: String get() = record.husbandMobile
    val moderateHb: String get() = record.moderateHb
    val severeHb: String get() = record.severeHb
    val td1: String get() = record.td1
    val td2: String get() = record.td2
    val bgRhDone: String get() = record.bgRhDone
    val rhVe: String get() = record.rhVe
    val hbsAgDone: String get() = record.hbsAgDone
    val hivDone: String get() = record.hivDone
    val sickleDone: String get() = record.sickleDone
    val anc1Status: String get() = record.anc1Status
    val anc2Status: String get() = record.anc2Status
    val anc3Status: String get() = record.anc3Status
    val anc4Status: String get() = record.anc4Status
    val techoDate1: String get() = record.techoDate1
    val techoDate2: String get() = record.techoDate2
    val techoDate3: String get() = record.techoDate3
    val techoDate4: String get() = record.techoDate4
    val window1Start: String get() = record.window1Start
    val window1End: String get() = record.window1End
    val window2Start: String get() = record.window2Start
    val window2End: String get() = record.window2End
    val window3Start: String get() = record.window3Start
    val window3End: String get() = record.window3End
    val window4Start: String get() = record.window4Start
    val window4End: String get() = record.window4End
    val namoshreeApproved: String get() = record.namoshreeApproved
    val age: Int get() = record.age
    val notes: String get() = record.notes
    val isPendingSync: Boolean get() = record.isPendingSync
    val localUpdatedAt: Long get() = record.localUpdatedAt
    val syncSource: String get() = record.syncSource
    val hbLevel: Double? get() = record.hbLevel
    val systolicBp: Int get() = record.systolicBp
    val diastolicBp: Int get() = record.diastolicBp
    val gravida: Int get() = record.gravida
    val para: Int get() = record.para
    val heightCm: Double get() = record.heightCm
    val weightKg: Double get() = record.weightKg
}

data class MHMetrics(
    val totalRegistered: Int = 0,
    val trimester1: Int = 0,
    val trimester2: Int = 0,
    val trimester3: Int = 0,
    val anc1Done: Int = 0,
    val anc2Done: Int = 0,
    val anc3Done: Int = 0,
    val anc4Done: Int = 0,
    val ancVisitTimeNow: Int = 0,
    val ancMissedCount: Int = 0,
    val ancUpcoming3DaysCount: Int = 0,
    val earlyRegistrationRate: Int = 0,
    val highRiskCount: Int = 0,
    val severeAnemiaCount: Int = 0,
    val moderateAnemiaCount: Int = 0,
    val youngMothersCount: Int = 0,
    val advancedAgeCount: Int = 0,
    val td1CoverageRate: Int = 0,
    val td2CoverageRate: Int = 0,
    val bgRhCoverageRate: Int = 0,
    val hivCoverageRate: Int = 0,
    val hbsAgCoverageRate: Int = 0,
    val sickleCoverageRate: Int = 0,
    val namoshreeApprovedCount: Int = 0,
    val namoshreePendingCount: Int = 0
)

enum class VaccineUrgency {
    DUE_5_DAYS,
    OVERDUE,
    UPCOMING,
    DONE,
    PENDING_PRIOR
}

data class DoseScheduleInfo(
    val doseName: String,
    val doseCode: String, // "td1" | "td2"
    val isDone: Boolean,
    val doneDate: String,
    val dueDate: String,
    val daysDiff: Int,
    val urgency: VaccineUrgency,
    val urgencyLabel: String,
    val ancContext: String,
    val clinicalGuideline: String
)

data class WomanVaccineProfile(
    val record: CalculatedWomanData,
    val td1: DoseScheduleInfo,
    val td2: DoseScheduleInfo,
    val isFullyVaccinated: Boolean,
    val hasDueWithin5Days: Boolean,
    val hasOverdue: Boolean,
    val primaryDueDose: DoseScheduleInfo?,
    val overallStatus: String, // "due_5_days" | "overdue" | "upcoming" | "completed"
    val overallStatusLabel: String,
    val recommendation: String,
    val mamtaDiwasDue: Boolean
)

data class VaccineMetricsSummary(
    val total: Int = 0,
    val fullyVaccinated: Int = 0,
    val fullyVaccinatedRate: Int = 0,
    val dueWithin5Days: Int = 0,
    val overdue: Int = 0,
    val upcomingScheduled: Int = 0,
    val td1Pending: Int = 0,
    val td2Pending: Int = 0,
    val td1Completed: Int = 0,
    val td2Completed: Int = 0
)

data class ChatPersona(
    val id: String,
    val title: String,
    val titleGu: String,
    val description: String,
    val defaultModel: String,
    val systemInstruction: String,
    val quickPrompts: List<Pair<String, String>>
)

data class ChatMessage(
    val id: String,
    val role: String, // "user" | "model"
    val content: String,
    val timestamp: String,
    val modelUsed: String = "gemini-3.8-flash",
    val isError: Boolean = false
)

enum class MainNavTab(val key: String, val labelGu: String, val labelEn: String) {
    COMMAND_CENTER("command_center", "કમાન્ડ સેન્ટર", "Command Center"),
    REPORT("report", "નોંધણી પત્રક", "Register (ANC/PNC)"),
    DUE("due", "સારવાર અને બાકી", "Care & Due"),
    MH("mh", "એનાલિટિક્સ", "Analytics (MH/NQAS)"),
    FORMULAS("formulas", "ક્લિનિકલ સ્યુટ", "Clinical Suite"),
    VACCINE("vaccine", "રસીકરણ શેડ્યૂલ", "Vaccines (Td)")
}
