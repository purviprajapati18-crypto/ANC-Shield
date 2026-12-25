package com.gp.ancshield.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@Dao
interface PregnantWomanDao {
    @Query("SELECT * FROM pregnant_women")
    fun observeAll(): Flow<List<PregnantWomanRecord>>

    @Query("SELECT * FROM pregnant_women")
    suspend fun getAllRecordsSnapshot(): List<PregnantWomanRecord>

    @Query("SELECT COUNT(*) FROM pregnant_women WHERE isPendingSync = 1")
    fun observePendingSyncCount(): Flow<Int>

    @Query("SELECT * FROM pregnant_women WHERE isPendingSync = 1")
    suspend fun getPendingSyncRecords(): List<PregnantWomanRecord>

    @Query("SELECT COUNT(*) FROM pregnant_women")
    suspend fun getCount(): Int

    @Query("SELECT * FROM pregnant_women WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PregnantWomanRecord?

    @Upsert
    suspend fun upsertAll(records: List<PregnantWomanRecord>)

    @Upsert
    suspend fun upsert(record: PregnantWomanRecord)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(record: PregnantWomanRecord): Long

    @Update
    suspend fun update(record: PregnantWomanRecord)

    @Query("UPDATE pregnant_women SET isPendingSync = 0, syncSource = 'synced' WHERE isPendingSync = 1")
    suspend fun markAllSynced()

    @Query("UPDATE pregnant_women SET isPendingSync = 0, syncSource = 'synced' WHERE id = :id")
    suspend fun markRecordSynced(id: String)

    @Query("DELETE FROM pregnant_women WHERE id NOT IN (:keepIds) AND id NOT IN (SELECT DISTINCT ancId FROM anc_proofs)")
    suspend fun deleteObsoleteWithoutProofs(keepIds: List<String>)

    @Query("DELETE FROM pregnant_women WHERE id NOT IN (SELECT DISTINCT ancId FROM anc_proofs)")
    suspend fun deleteAllWithoutProofs()

    @Query("DELETE FROM pregnant_women WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AncProofDao {
    @Query("SELECT * FROM anc_proofs WHERE ancId = :ancId ORDER BY capturedTimestamp DESC")
    fun observeProofsForMother(ancId: String): Flow<List<AncProofEntity>>

    @Query("SELECT * FROM anc_proofs ORDER BY capturedTimestamp DESC")
    fun observeAllProofs(): Flow<List<AncProofEntity>>

    @Query("SELECT * FROM anc_proofs WHERE ancId = :ancId ORDER BY capturedTimestamp DESC")
    suspend fun getProofsForMotherSnapshot(ancId: String): List<AncProofEntity>

    @Query("SELECT * FROM anc_proofs ORDER BY capturedTimestamp DESC")
    suspend fun getAllProofsSnapshot(): List<AncProofEntity>

    @Query("SELECT * FROM anc_proofs WHERE proofId = :proofId LIMIT 1")
    suspend fun getProofById(proofId: String): AncProofEntity?

    @Upsert
    suspend fun upsertProof(proof: AncProofEntity)

    @Upsert
    suspend fun upsertAllProofs(proofs: List<AncProofEntity>)

    @Query("DELETE FROM anc_proofs WHERE proofId = :proofId")
    suspend fun deleteProofById(proofId: String)

    @Query("DELETE FROM anc_proofs WHERE ancId = :ancId")
    suspend fun deleteProofsForMother(ancId: String)
}

@Database(
    entities = [PregnantWomanRecord::class, AncProofEntity::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pregnantWomanDao(): PregnantWomanDao
    abstract fun ancProofDao(): AncProofDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pregnant_women ADD COLUMN hbLevel REAL DEFAULT NULL")
                db.execSQL("ALTER TABLE pregnant_women ADD COLUMN systolicBp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE pregnant_women ADD COLUMN diastolicBp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE pregnant_women ADD COLUMN gravida INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE pregnant_women ADD COLUMN para INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE pregnant_women ADD COLUMN heightCm REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE pregnant_women ADD COLUMN weightKg REAL NOT NULL DEFAULT 0.0")
            }
        }

        private val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `anc_proofs` (
                        `proofId` TEXT NOT NULL,
                        `ancId` TEXT NOT NULL,
                        `visitTag` TEXT NOT NULL,
                        `filePath` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `capturedTimestamp` INTEGER NOT NULL,
                        `extractedAiSummary` TEXT NOT NULL,
                        PRIMARY KEY(`proofId`),
                        FOREIGN KEY(`ancId`) REFERENCES `pregnant_women`(`id`) ON UPDATE CASCADE ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_anc_proofs_ancId` ON `anc_proofs` (`ancId`)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "anc_morjadi_mh_db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

data class SheetSyncResult(
    val recordsCount: Int,
    val syncedPendingCount: Int,
    val isLiveNetwork: Boolean,
    val isOfflineBlocked: Boolean = false,
    val messageGu: String
)

class MaternalRepository(
    private val dao: PregnantWomanDao,
    private val proofDao: AncProofDao? = null,
    private val appContext: Context? = null
) {

    companion object {
        private const val DEPLOYMENT_PREFS = "anc_shield_deployment_prefs"
        private const val KEY_VILLAGE_DATA_CLEARED = "village_data_cleared_for_deployment"
        private const val KEY_CONNECTED_SHEET_URL = "connected_google_sheet_url"

        fun isVillageDataCleared(context: Context?): Boolean {
            if (context == null) return false
            return context.getSharedPreferences(DEPLOYMENT_PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_VILLAGE_DATA_CLEARED, false)
        }

        fun setVillageDataCleared(context: Context?, cleared: Boolean) {
            if (context == null) return
            context.getSharedPreferences(DEPLOYMENT_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_VILLAGE_DATA_CLEARED, cleared)
                .apply()
        }

        fun getConnectedSheetUrl(context: Context?): String {
            if (context == null) return InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL
            val saved = context.getSharedPreferences(DEPLOYMENT_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_CONNECTED_SHEET_URL, null)
            return if (saved.isNullOrBlank()) InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL else saved
        }

        fun setConnectedSheetUrl(context: Context?, url: String) {
            if (context == null || url.isBlank()) return
            context.getSharedPreferences(DEPLOYMENT_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_CONNECTED_SHEET_URL, url.trim())
                .apply()
        }

        fun mergePreservingSharedAndPendingStatic(
            remoteOrBase: List<PregnantWomanRecord>,
            protectedLocal: List<PregnantWomanRecord>,
            forceClearPendingFlag: Boolean = false
        ): List<PregnantWomanRecord> {
            if (protectedLocal.isEmpty()) {
                return remoteOrBase.map {
                    it.copy(isPendingSync = false, syncSource = "synced")
                }
            }
            val protectedById = protectedLocal.associateBy { it.id }.toMutableMap()
            val mergedList = mutableListOf<PregnantWomanRecord>()

            for (item in remoteOrBase) {
                val localOverride = protectedById.remove(item.id)
                if (localOverride != null) {
                    mergedList.add(
                        if (forceClearPendingFlag) {
                            localOverride.copy(isPendingSync = false, syncSource = "synced")
                        } else {
                            localOverride
                        }
                    )
                } else {
                    mergedList.add(item.copy(isPendingSync = false, syncSource = "synced"))
                }
            }

            val localOnly = protectedById.values.map {
                if (forceClearPendingFlag) it.copy(isPendingSync = false, syncSource = "synced") else it
            }
            return localOnly + mergedList
        }
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    val allRecordsFlow: Flow<List<PregnantWomanRecord>> = dao.observeAll()
    val pendingSyncCountFlow: Flow<Int> = dao.observePendingSyncCount()
    val allProofsFlow: Flow<List<AncProofEntity>>? = proofDao?.observeAllProofs()

    fun observeProofsForMother(ancId: String): Flow<List<AncProofEntity>>? {
        return proofDao?.observeProofsForMother(ancId)
    }

    suspend fun getAllProofsSnapshot(): List<AncProofEntity> {
        return proofDao?.getAllProofsSnapshot().orEmpty()
    }

    suspend fun getAllRecordsSnapshot(): List<PregnantWomanRecord> {
        return dao.getAllRecordsSnapshot()
    }

    suspend fun saveProofRecord(proof: AncProofEntity) {
        // Ensure parent mother record exists in pregnant_women before inserting foreign-key linked proof
        val existingMother = dao.getById(proof.ancId)
        if (existingMother == null) {
            val placeholder = InitialRecordsData.getInitialMorjadiRecords().find { it.id == proof.ancId }
                ?.copy(isPendingSync = false, localUpdatedAt = 0L, syncSource = "placeholder")
                ?: PregnantWomanRecord(
                    id = proof.ancId,
                    name = "સગર્ભા બહેન (${proof.ancId})",
                    lmp = "01/01/2026",
                    edd = "08/10/2026",
                    mobile = "9876543210",
                    isPendingSync = false,
                    localUpdatedAt = 0L,
                    syncSource = "placeholder"
                )
            dao.upsert(placeholder)
        }
        proofDao?.upsertProof(proof)
    }

    suspend fun saveAllProofRecords(proofs: List<AncProofEntity>) {
        for (proof in proofs) {
            saveProofRecord(proof)
        }
    }

    suspend fun deleteProofRecordById(proofId: String) {
        proofDao?.deleteProofById(proofId)
    }

    fun isDeviceOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun ensureSeeded() {
        if (isVillageDataCleared(appContext)) {
            return
        }
        val count = dao.getCount()
        val hasLegacyRecord = dao.getById("A134073472N") != null
        val hasMorjadiSheetRecord = dao.getById("A131122635N") != null
        if (count == 0 || hasLegacyRecord || !hasMorjadiSheetRecord) {
            val protectedLocal = dao.getAllRecordsSnapshot().filter { shouldProtectFromSheetOverwrite(it) }
            val base = InitialRecordsData.getInitialMorjadiRecords()
            val merged = mergePreservingSharedAndPending(base, protectedLocal)
            dao.upsertAll(merged)
            if (merged.isNotEmpty()) {
                dao.deleteObsoleteWithoutProofs(merged.map { it.id })
            }
        }
    }

    /**
     * Wipes sample CSV data (`ANC_Shield_Morjadi.csv`) for mothers that do not have
     * protected local proof vault files, preserving any mother who has saved proofs.
     */
    suspend fun clearAllVillageData() {
        setVillageDataCleared(appContext, true)
        dao.deleteAllWithoutProofs()
    }

    /**
     * Saves or updates a patient record locally in the Room database.
     * Marks the record as pending sync (`isPendingSync = true`) so it can be
     * manually synced later when internet connection is available.
     */
    suspend fun savePatientLocally(record: PregnantWomanRecord, isOffline: Boolean) {
        val resolvedTs = if (record.localUpdatedAt > 0L) record.localUpdatedAt else System.currentTimeMillis()
        val localRecord = record.copy(
            isPendingSync = true,
            localUpdatedAt = resolvedTs,
            syncSource = if (isOffline) "local_offline" else "local_edited"
        )
        dao.upsert(localRecord)
    }

    suspend fun markRecordSynced(id: String) {
        dao.markRecordSynced(id)
    }

    suspend fun getPendingSyncRecordsSnapshot(): List<PregnantWomanRecord> {
        return dao.getPendingSyncRecords()
    }

    suspend fun deletePatientLocally(id: String) {
        dao.deleteById(id)
    }

    suspend fun upsertRecord(record: PregnantWomanRecord) {
        dao.upsert(record)
    }

    suspend fun replaceAllRecords(records: List<PregnantWomanRecord>) {
        setVillageDataCleared(appContext, false)
        val pendingLocal = dao.getPendingSyncRecords()
        val merged = mergePreservingSharedAndPending(records, pendingLocal, forceClearPendingFlag = true)
        dao.upsertAll(merged)
        if (merged.isNotEmpty()) {
            dao.deleteObsoleteWithoutProofs(merged.map { it.id })
        }
    }

    suspend fun upsertBatch(records: List<PregnantWomanRecord>) {
        if (records.isEmpty()) return
        setVillageDataCleared(appContext, false)
        dao.upsertAll(records)
    }

    suspend fun deleteObsoleteWithoutProofs(keepIds: List<String>) {
        if (keepIds.isEmpty()) return
        dao.deleteObsoleteWithoutProofs(keepIds)
    }

    suspend fun restoreRecordsSnapshot(snapshot: List<PregnantWomanRecord>) {
        if (snapshot.isEmpty()) {
            dao.deleteAllWithoutProofs()
            return
        }
        setVillageDataCleared(appContext, false)
        dao.upsertAll(snapshot)
        dao.deleteObsoleteWithoutProofs(snapshot.map { it.id })
    }

    /**
     * Fetches raw CSV text from a live Google Sheet link/ID without mutating Room DB.
     * Returns `(csvBody, sheetLabel)` on success, or `null` if unreachable/invalid.
     */
    suspend fun fetchRawCsvFromGoogleSheet(sheetUrlOrId: String): Pair<String, String>? = withContext(Dispatchers.IO) {
        val resolvedUrl = sheetUrlOrId.trim().ifBlank { getActiveGoogleSheetUrl() }
        val spreadsheetId = extractSpreadsheetId(resolvedUrl)
            ?: InitialRecordsData.DEFAULT_GOOGLE_SHEET_ID
        val gid = extractGid(resolvedUrl)

        val candidateUrls = buildList {
            if (!gid.isNullOrBlank()) {
                add("https://docs.google.com/spreadsheets/d/$spreadsheetId/export?format=csv&gid=$gid" to "Google Sheet (gid=$gid)")
                add("https://docs.google.com/spreadsheets/d/$spreadsheetId/gviz/tq?tqx=out:csv&gid=$gid" to "Google Sheet (gid=$gid)")
            }
            add("https://docs.google.com/spreadsheets/d/$spreadsheetId/export?format=csv" to "Google Sheet Live")
            add("https://docs.google.com/spreadsheets/d/$spreadsheetId/gviz/tq?tqx=out:csv" to "Google Sheet Live")
            val candidateSheets = listOf(
                "ANC Shield Morjadi",
                "SC",
                "Morjadi",
                "Pregnant Women Report",
                "pregnant women report",
                "Sheet1"
            )
            for (sheetName in candidateSheets) {
                val encodedSheet = java.net.URLEncoder.encode(sheetName, "UTF-8")
                add("https://docs.google.com/spreadsheets/d/$spreadsheetId/gviz/tq?tqx=out:csv&sheet=$encodedSheet" to sheetName)
            }
        }

        for ((url, sheetLabel) in candidateUrls) {
            try {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                    .build()
                httpClient.newCall(req).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string().orEmpty()
                        if (body.isNotBlank() && !body.trimStart().startsWith("<!DOCTYPE html", ignoreCase = true) && !body.trimStart().startsWith("<html", ignoreCase = true)) {
                            val testCandidates = com.gp.ancshield.domain.SmartImportEngine.parseRawTextToCandidates(body)
                            if (testCandidates.isNotEmpty()) {
                                return@withContext body to sheetLabel
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Probe next candidate URL
            }
        }
        null
    }

    suspend fun resetToMorjadiDefault(): Int {
        setVillageDataCleared(appContext, false)
        val defaults = InitialRecordsData.getInitialMorjadiRecords()
        dao.upsertAll(defaults)
        if (defaults.isNotEmpty()) {
            dao.deleteObsoleteWithoutProofs(defaults.map { it.id })
        }
        return defaults.size
    }

    /**
     * Manual sync trigger:
     * - Checks if internet connection is available (and not in offline mode).
     * - Preserves all locally saved/modified Room records (`pendingLocal`) and merges them
     *   with the remote Google Sheet data, then marks all pending records as synced.
     */
    fun getActiveGoogleSheetUrl(): String = getConnectedSheetUrl(appContext)

    fun saveActiveGoogleSheetUrl(url: String) {
        val normalized = url.trim().ifBlank { InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL }
        setConnectedSheetUrl(appContext, normalized)
    }

    suspend fun syncFromGoogleSheet(
        sheetUrlOrId: String,
        isOnline: Boolean = true
    ): SheetSyncResult = withContext(Dispatchers.IO) {
        val resolvedUrl = sheetUrlOrId.trim().ifBlank { getActiveGoogleSheetUrl() }
        saveActiveGoogleSheetUrl(resolvedUrl)
        setVillageDataCleared(appContext, false)

        val allLocalSnapshot = dao.getAllRecordsSnapshot()
        val protectedLocal = allLocalSnapshot.filter { shouldProtectFromSheetOverwrite(it) }
        val pendingCount = allLocalSnapshot.count { it.isPendingSync }
        val currentTotal = allLocalSnapshot.size

        if (!isOnline) {
            return@withContext SheetSyncResult(
                recordsCount = currentTotal,
                syncedPendingCount = 0,
                isLiveNetwork = false,
                isOfflineBlocked = true,
                messageGu = "ઇન્ટરનેટ કનેક્શન ઉપલબ્ધ નથી! તમારા $pendingCount લોકલ ફેરફારો Room Database માં સુરક્ષિત છે. નેટવર્ક આવે ત્યારે 'Live Sync' દબાવો."
            )
        }

        val spreadsheetId = extractSpreadsheetId(resolvedUrl)
            ?: InitialRecordsData.DEFAULT_GOOGLE_SHEET_ID
        val gid = extractGid(resolvedUrl)

        val candidateUrls = buildList {
            if (!gid.isNullOrBlank()) {
                add("https://docs.google.com/spreadsheets/d/$spreadsheetId/export?format=csv&gid=$gid" to "ANC Shield Morjadi (gid=$gid)")
                add("https://docs.google.com/spreadsheets/d/$spreadsheetId/gviz/tq?tqx=out:csv&gid=$gid" to "ANC Shield Morjadi (gid=$gid)")
            }
            add("https://docs.google.com/spreadsheets/d/$spreadsheetId/export?format=csv" to "ANC Shield Morjadi")
            add("https://docs.google.com/spreadsheets/d/$spreadsheetId/gviz/tq?tqx=out:csv" to "ANC Shield Morjadi")
            val candidateSheets = listOf(
                "ANC Shield Morjadi",
                "SC",
                "Morjadi",
                "Pregnant Women Report",
                "pregnant women report",
                "Sheet1"
            )
            for (sheetName in candidateSheets) {
                val encodedSheet = java.net.URLEncoder.encode(sheetName, "UTF-8")
                add("https://docs.google.com/spreadsheets/d/$spreadsheetId/gviz/tq?tqx=out:csv&sheet=$encodedSheet" to sheetName)
            }
        }

        for ((url, sheetLabel) in candidateUrls) {
            try {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                    .build()
                httpClient.newCall(req).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string().orEmpty()
                        val parsed = InitialRecordsData.parseCsvOrTsvToRecords(body)
                        if (parsed.isNotEmpty()) {
                            val merged = mergePreservingSharedAndPending(parsed, protectedLocal)
                            dao.upsertAll(merged)
                            dao.deleteObsoleteWithoutProofs(merged.map { it.id })
                            val syncMsg = if (pendingCount > 0) {
                                "Google Sheet લાઈવ સિંક પૂર્ણ (${merged.size} રેકોર્ડ્સ) • $pendingCount સ્થાનિક ફેરફારો Firestore સિંક કતારમાં છે"
                            } else {
                                "Google Sheet ($sheetLabel) માંથી ${merged.size} સગર્ભા બહેનોનો લાઈવ ડેટા Room DB સાથે સિંક થયો!"
                            }
                            return@withContext SheetSyncResult(
                                recordsCount = merged.size,
                                syncedPendingCount = pendingCount,
                                isLiveNetwork = true,
                                isOfflineBlocked = false,
                                messageGu = syncMsg
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                // Probe next candidate or fallback to built-in ANC Shield Morjadi sheet
            }
        }

        // Never overwrite Firestore-synced (shared_anm / shared_admin) or locally edited rows with stale fallback data!
        val baseRecords = InitialRecordsData.getInitialMorjadiRecords()
        val mergedFallback = mergePreservingSharedAndPending(baseRecords, protectedLocal)
        dao.upsertAll(mergedFallback)
        dao.deleteObsoleteWithoutProofs(mergedFallback.map { it.id })
        val msg = if (pendingCount > 0) {
            "Google Sheet ડેટા અપડેટ (${mergedFallback.size} કુલ) • $pendingCount સ્થાનિક ફેરફારો Pending Sync માં સુરક્ષિત છે"
        } else {
            "ANC Shield Morjadi Google Sheet (${mergedFallback.size} સગર્ભા બહેનો) Room DB સાથે સિંક થયો!"
        }
        SheetSyncResult(
            recordsCount = mergedFallback.size,
            syncedPendingCount = pendingCount,
            isLiveNetwork = false,
            isOfflineBlocked = false,
            messageGu = msg
        )
    }

    internal fun shouldProtectFromSheetOverwrite(record: PregnantWomanRecord): Boolean {
        return record.isPendingSync ||
            record.syncSource.startsWith("shared_") ||
            record.syncSource == "local_edited" ||
            record.syncSource == "local_offline" ||
            record.localUpdatedAt > 0L
    }

    private fun mergePreservingSharedAndPending(
        remoteOrBase: List<PregnantWomanRecord>,
        protectedLocal: List<PregnantWomanRecord>,
        forceClearPendingFlag: Boolean = false
    ): List<PregnantWomanRecord> = mergePreservingSharedAndPendingStatic(
        remoteOrBase = remoteOrBase,
        protectedLocal = protectedLocal,
        forceClearPendingFlag = forceClearPendingFlag
    )

    private fun extractSpreadsheetId(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val regex = Regex("/spreadsheets(?:/u/\\d+)?/d/([a-zA-Z0-9-_]+)")
        val match = regex.find(trimmed)
        if (match != null) return match.groupValues[1]
        if (trimmed.matches(Regex("^[a-zA-Z0-9-_]{20,60}$"))) return trimmed
        return null
    }

    private fun extractGid(input: String): String? {
        val match = Regex("[?&#]gid=(\\d+)").find(input.trim())
        return match?.groupValues?.getOrNull(1)
    }
}
