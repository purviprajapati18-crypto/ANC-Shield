package com.gp.ancshield.domain

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.gp.ancshield.R
import com.gp.ancshield.data.PregnantWomanRecord
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private const val TAG = "OfflineSyncQueue"

enum class SyncMutationAction(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete");

    companion object {
        fun fromValue(raw: String): SyncMutationAction =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: UPDATE
    }
}

data class PendingSyncMutation(
    val recordId: String,
    val action: SyncMutationAction,
    val payloadJson: String,
    val recordName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = STATUS_PENDING,
    val retryCount: Int = 0,
    val lastError: String? = null,
    val changeSummary: String = ""
) {
    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_SYNCING = "syncing"
        const val STATUS_FAILED = "failed"
    }
}

data class QueueDrainResult(
    val attemptedCount: Int,
    val syncedCount: Int,
    val failedCount: Int,
    val remainingCount: Int,
    val firstErrorMessage: String? = null
)

/**
 * Persistent Offline Pending Sync Queue backed by SharedPreferences (JSON array),
 * paired with a sequential Firestore + optional Google Sheets webhook processor.
 *
 * Parity with `firestore.rules`:
 * - Writes exclusively under `/users/{userId}/ancRecords/{recordId}` where `userId == request.auth.uid`
 * - Uses `FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))`
 * - Writes `FieldValue.serverTimestamp()` for `createdAt` / `updatedAt` and preserves `createdAt` on update
 * - Only writes the exact allowed field keys:
 *   create: userId, recordId, name, payloadJson, clientUpdatedAt, createdAt, updatedAt
 *   update: name, payloadJson, clientUpdatedAt, updatedAt
 */
class OfflineSyncQueueManager(
    context: Context,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val stateLock = Any()
    private val drainMutex = Mutex()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .build()

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance(
                appContext.getString(R.string.firestore_database_id)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unable to initialize Firestore instance: ${e.message}")
            null
        }
    }

    private val _mutations = MutableStateFlow(loadQueueFromDisk())
    val mutations: StateFlow<List<PendingSyncMutation>> = _mutations.asStateFlow()

    private val _pendingRecordIds = MutableStateFlow(extractPendingIds(_mutations.value))
    val pendingRecordIds: StateFlow<Set<String>> = _pendingRecordIds.asStateFlow()

    private val _pendingCount = MutableStateFlow(_mutations.value.size)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    private val _isDraining = MutableStateFlow(false)
    val isDraining: StateFlow<Boolean> = _isDraining.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    @Volatile
    private var sharedCentreId: String? = prefs.getString(KEY_SHARED_CENTRE_ID, null)?.takeIf { it.isNotBlank() }
    @Volatile
    private var sharedUserName: String = prefs.getString(KEY_SHARED_USER_NAME, "Staff").orEmpty().ifBlank { "Staff" }
    @Volatile
    private var sharedUserRole: String = prefs.getString(KEY_SHARED_USER_ROLE, UserRole.ANM.value).orEmpty().ifBlank { UserRole.ANM.value }

    fun setSharedCentreContext(centreId: String, userName: String, role: UserRole) {
        val cleanCentre = centreId.trim().takeIf { it.isNotEmpty() }
        val cleanName = userName.trim().take(120).ifEmpty { role.displayTitle }
        sharedCentreId = cleanCentre
        sharedUserName = cleanName
        sharedUserRole = role.value
        prefs.edit()
            .putString(KEY_SHARED_CENTRE_ID, cleanCentre)
            .putString(KEY_SHARED_USER_NAME, cleanName)
            .putString(KEY_SHARED_USER_ROLE, role.value)
            .apply()
    }

    fun clearSharedCentreContext() {
        sharedCentreId = null
        sharedUserName = "Staff"
        sharedUserRole = UserRole.ANM.value
        prefs.edit()
            .remove(KEY_SHARED_CENTRE_ID)
            .remove(KEY_SHARED_USER_NAME)
            .remove(KEY_SHARED_USER_ROLE)
            .remove(KEY_SERVER_TS_MAP)
            .apply()
    }

    fun getLastAppliedServerTs(recordId: String): Long {
        val raw = prefs.getString(KEY_SERVER_TS_MAP, null) ?: return 0L
        return try {
            JSONObject(raw).optLong(recordId, 0L)
        } catch (_: Exception) {
            0L
        }
    }

    fun recordAppliedServerTimestamps(updates: Map<String, Long>) {
        if (updates.isEmpty()) return
        synchronized(stateLock) {
            val existing = try {
                val raw = prefs.getString(KEY_SERVER_TS_MAP, null)
                if (raw.isNullOrBlank()) JSONObject() else JSONObject(raw)
            } catch (_: Exception) {
                JSONObject()
            }
            for ((id, ts) in updates) {
                if (ts > existing.optLong(id, 0L)) {
                    existing.put(id, ts)
                }
            }
            prefs.edit().putString(KEY_SERVER_TS_MAP, existing.toString()).apply()
        }
    }

    fun removeAppliedServerTimestamp(recordId: String) {
        synchronized(stateLock) {
            val raw = prefs.getString(KEY_SERVER_TS_MAP, null) ?: return
            val obj = try {
                JSONObject(raw)
            } catch (_: Exception) {
                return
            }
            if (obj.has(recordId)) {
                obj.remove(recordId)
                prefs.edit().putString(KEY_SERVER_TS_MAP, obj.toString()).apply()
            }
        }
    }

    fun getWebhookUrl(): String =
        prefs.getString(KEY_SHEETS_WEBHOOK_URL, "").orEmpty().trim()

    fun setWebhookUrl(url: String) {
        prefs.edit().putString(KEY_SHEETS_WEBHOOK_URL, url.trim()).apply()
    }

    /**
     * Enqueues a CREATE, UPDATE, or DELETE mutation locally and persists immediately.
     * Coalesces multiple mutations for the same `recordId` to prevent duplicates or lost edits.
     */
    fun enqueueMutation(
        recordId: String,
        action: SyncMutationAction,
        record: PregnantWomanRecord? = null,
        timestamp: Long = System.currentTimeMillis(),
        changeSummary: String = ""
    ) {
        val cleanId = recordId.trim()
        if (cleanId.isEmpty()) return

        val serialized = if (action == SyncMutationAction.DELETE) {
            "{}"
        } else {
            requireNotNull(record) { "Record payload is required for $action mutation." }
            recordToJson(record).toString()
        }
        val safeName = record?.name?.trim()?.take(200).orEmpty().ifEmpty { cleanId }
        val resolvedSummary = changeSummary.trim().take(280).ifEmpty {
            val rolePrefix = if (sharedUserRole == UserRole.ADMIN.value) "CHO" else "ANM"
            when (action) {
                SyncMutationAction.CREATE -> "$rolePrefix added new mother $safeName"
                SyncMutationAction.UPDATE -> "$rolePrefix updated entry for $safeName"
                SyncMutationAction.DELETE -> "$rolePrefix deleted record $safeName"
            }
        }

        synchronized(stateLock) {
            val current = _mutations.value.toMutableList()
            val existingIndex = current.indexOfFirst { it.recordId == cleanId }

            if (existingIndex >= 0) {
                val existing = current[existingIndex]
                when {
                    // Deleting a record that was only created offline cancels both cleanly
                    existing.action == SyncMutationAction.CREATE && action == SyncMutationAction.DELETE -> {
                        current.removeAt(existingIndex)
                    }
                    // Updating a record that was created offline stays a CREATE with the latest payload
                    existing.action == SyncMutationAction.CREATE && action == SyncMutationAction.UPDATE -> {
                        current[existingIndex] = existing.copy(
                            payloadJson = serialized,
                            recordName = safeName,
                            timestamp = timestamp,
                            status = PendingSyncMutation.STATUS_PENDING,
                            lastError = null,
                            changeSummary = resolvedSummary
                        )
                    }
                    else -> {
                        current[existingIndex] = PendingSyncMutation(
                            recordId = cleanId,
                            action = action,
                            payloadJson = serialized,
                            recordName = safeName,
                            timestamp = timestamp,
                            status = PendingSyncMutation.STATUS_PENDING,
                            retryCount = 0,
                            lastError = null,
                            changeSummary = resolvedSummary
                        )
                    }
                }
            } else {
                current.add(
                    PendingSyncMutation(
                        recordId = cleanId,
                        action = action,
                        payloadJson = serialized,
                        recordName = safeName,
                        timestamp = timestamp,
                        status = PendingSyncMutation.STATUS_PENDING,
                        retryCount = 0,
                        lastError = null,
                        changeSummary = resolvedSummary
                    )
                )
            }

            current.sortBy { it.timestamp }
            persistAndEmit(current)
        }
    }

    /**
     * Seeds queue entries for any Room records marked `isPendingSync = true` that are not yet
     * tracked in the persistent mutation queue (e.g., upgraded from an earlier app version).
     */
    fun reconcileRoomPendingRecords(pendingRecords: List<PregnantWomanRecord>) {
        if (pendingRecords.isEmpty()) return
        synchronized(stateLock) {
            val current = _mutations.value.toMutableList()
            val existingIds = current.map { it.recordId }.toSet()
            var changed = false
            for (rec in pendingRecords) {
                if (rec.id !in existingIds) {
                    current.add(
                        PendingSyncMutation(
                            recordId = rec.id,
                            action = SyncMutationAction.UPDATE,
                            payloadJson = recordToJson(rec).toString(),
                            recordName = rec.name.trim().take(200).ifEmpty { rec.id },
                            timestamp = if (rec.localUpdatedAt > 0L) rec.localUpdatedAt else System.currentTimeMillis(),
                            status = PendingSyncMutation.STATUS_PENDING
                        )
                    )
                    changed = true
                }
            }
            if (changed) {
                current.sortBy { it.timestamp }
                persistAndEmit(current)
            }
        }
    }

    /**
     * Sequentially processes all queued mutations against Firebase Firestore (and optional Google
     * Sheets Apps Script webhook). Safe to call from both `NetworkCallback` and manual button taps.
     */
    suspend fun processQueue(
        isNetworkOnline: () -> Boolean,
        onRecordSynced: suspend (recordId: String, action: SyncMutationAction) -> Unit
    ): QueueDrainResult = drainMutex.withLock {
        val snapshot = synchronized(stateLock) {
            _mutations.value.sortedBy { it.timestamp }
        }
        if (snapshot.isEmpty()) {
            _lastError.value = null
            return@withLock QueueDrainResult(0, 0, 0, 0, null)
        }
        if (!isNetworkOnline()) {
            return@withLock QueueDrainResult(
                attemptedCount = 0,
                syncedCount = 0,
                failedCount = 0,
                remainingCount = snapshot.size,
                firstErrorMessage = "ઇન્ટરનેટ કનેક્શન ઉપલબ્ધ નથી"
            )
        }

        val currentUser = auth.currentUser
        if (currentUser == null) {
            val msg = "Firebase સાઇન ઇન જરૂરી છે"
            _lastError.value = msg
            return@withLock QueueDrainResult(0, 0, 0, snapshot.size, msg)
        }
        val firestore = db
        if (firestore == null) {
            val msg = "Firestore કનેક્શન તૈયાર નથી"
            _lastError.value = msg
            return@withLock QueueDrainResult(0, 0, 0, snapshot.size, msg)
        }

        _isDraining.value = true
        var attempted = 0
        var synced = 0
        var failed = 0
        var firstError: String? = null

        try {
            val webhookUrl = getWebhookUrl()
            for (mutation in snapshot) {
                if (!isNetworkOnline()) {
                    firstError = firstError ?: "નેટવર્ક બંધ થયું — બાકીના ફેરફારો કતારમાં સુરક્ષિત છે."
                    break
                }

                attempted++
                updateMutationStatus(mutation.recordId, PendingSyncMutation.STATUS_SYNCING, error = null)

                var succeeded = false
                var attemptError: String? = null
                val maxAttempts = 2

                for (attempt in 1..maxAttempts) {
                    try {
                        withContext(Dispatchers.IO) {
                            pushMutationToFirestore(
                                firestore = firestore,
                                userId = currentUser.uid,
                                mutation = mutation
                            )
                            if (webhookUrl.isNotBlank()) {
                                pushMutationToWebhook(webhookUrl, mutation)
                            }
                        }
                        succeeded = true
                        break
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        attemptError = e.localizedMessage ?: e.javaClass.simpleName
                        Log.w(
                            TAG,
                            "Sync attempt $attempt failed for ${mutation.recordId} (${mutation.action}): $attemptError"
                        )
                        if (attempt < maxAttempts && isNetworkOnline()) {
                            delay(650L * attempt)
                        }
                    }
                }

                if (succeeded) {
                    removeIfUnchanged(mutation.recordId, mutation.timestamp)
                    onRecordSynced(mutation.recordId, mutation.action)
                    synced++
                } else {
                    failed++
                    if (firstError == null) firstError = attemptError
                    markMutationFailed(mutation.recordId, mutation.timestamp, attemptError)
                    if (!isNetworkOnline()) {
                        break
                    }
                }
            }

            _lastError.value = firstError
            val remaining = synchronized(stateLock) { _mutations.value.size }
            QueueDrainResult(
                attemptedCount = attempted,
                syncedCount = synced,
                failedCount = failed,
                remainingCount = remaining,
                firstErrorMessage = firstError
            )
        } finally {
            _isDraining.value = false
        }
    }

    /**
     * Marks all mutations synced after a successful full manual Room-to-Sheet sync only if the
     * record's timestamp wasn't edited again while syncing.
     */
    fun clearSyncedRecords(syncedIds: Set<String>) {
        if (syncedIds.isEmpty()) return
        synchronized(stateLock) {
            val remaining = _mutations.value.filterNot { it.recordId in syncedIds }
            if (remaining.size != _mutations.value.size) {
                persistAndEmit(remaining)
            }
        }
    }

    private suspend fun pushMutationToFirestore(
        firestore: FirebaseFirestore,
        userId: String,
        mutation: PendingSyncMutation
    ) {
        val docId = sanitizeFirestoreDocId(mutation.recordId)
        var centreId = sharedCentreId

        // Critical safeguard: if cold-started before observeMyProfile emitted, resolve from Firestore
        // instead of silently writing an ANM/CHO edit into the private legacy users/{uid}/ancRecords path!
        if (centreId.isNullOrBlank()) {
            try {
                val userSnap = firestore.collection("users").document(userId).get().await()
                val fetchedCentreId = userSnap.getString("centreId")?.trim().orEmpty()
                val isActive = userSnap.getBoolean("isActive") ?: false
                if (fetchedCentreId.isNotEmpty() && isActive) {
                    val role = UserRole.fromValue(userSnap.getString("role"))
                    val name = userSnap.getString("name").orEmpty().ifBlank { role.displayTitle }
                    setSharedCentreContext(fetchedCentreId, name, role)
                    centreId = fetchedCentreId
                } else if (userSnap.exists() && !isActive) {
                    throw SecurityException("Account is disabled by CHO Admin.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: SecurityException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Unable to resolve shared centreId for $userId: ${e.message}")
            }
        }

        if (!centreId.isNullOrBlank()) {
            pushMutationToSharedCentre(
                firestore = firestore,
                centreId = centreId,
                userId = userId,
                docId = docId,
                mutation = mutation
            )
            return
        }

        val path = "users/$userId/ancRecords/$docId"
        val docRef = firestore.collection("users").document(userId)
            .collection("ancRecords").document(docId)

        when (mutation.action) {
            SyncMutationAction.DELETE -> {
                try {
                    docRef.delete().await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.DELETE, path)
                    throw e
                }
            }

            SyncMutationAction.CREATE, SyncMutationAction.UPDATE -> {
                val safeName = mutation.recordName.trim().take(200).ifEmpty { docId }
                val safePayload = mutation.payloadJson.take(15_900).ifEmpty { "{}" }
                val clientTs = mutation.timestamp.coerceAtLeast(0L)
                var operation = OperationType.WRITE
                try {
                    val existing = docRef.get().await()
                    if (existing.exists()) {
                        operation = OperationType.UPDATE
                        docRef.update(
                            mapOf(
                                "name" to safeName,
                                "payloadJson" to safePayload,
                                "clientUpdatedAt" to clientTs,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        operation = OperationType.CREATE
                        docRef.set(
                            mapOf(
                                "userId" to userId,
                                "recordId" to docId,
                                "name" to safeName,
                                "payloadJson" to safePayload,
                                "clientUpdatedAt" to clientTs,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, operation, path)
                    throw e
                }
            }
        }
    }

    private suspend fun pushMutationToSharedCentre(
        firestore: FirebaseFirestore,
        centreId: String,
        userId: String,
        docId: String,
        mutation: PendingSyncMutation
    ) {
        val path = "centres/$centreId/anc_records/$docId"
        val docRef = firestore.collection("centres").document(centreId)
            .collection("anc_records").document(docId)

        when (mutation.action) {
            SyncMutationAction.DELETE -> {
                if (sharedUserRole != UserRole.ADMIN.value) {
                    throw SecurityException("ANM role cannot delete shared ANC records.")
                }
                try {
                    docRef.delete().await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, OperationType.DELETE, path)
                    throw e
                }
            }

            SyncMutationAction.CREATE, SyncMutationAction.UPDATE -> {
                val safeName = mutation.recordName.trim().take(200).ifEmpty { docId }
                val safePayload = mutation.payloadJson.take(15_900).ifEmpty { "{}" }
                val clientTs = mutation.timestamp.coerceAtLeast(0L)
                val isVerifiedWrite = sharedUserRole == UserRole.ADMIN.value
                var operation = OperationType.WRITE
                try {
                    val existing = docRef.get().await()
                    if (existing.exists()) {
                        operation = OperationType.UPDATE
                        docRef.update(
                            mapOf(
                                "name" to safeName,
                                "payloadJson" to safePayload,
                                "clientUpdatedAt" to clientTs,
                                "updatedByUid" to userId,
                                "updatedByName" to sharedUserName,
                                "updatedByRole" to sharedUserRole,
                                "isVerified" to isVerifiedWrite,
                                "lastUpdatedBy" to sharedUserName,
                                "lastUpdatedByRole" to sharedUserRole,
                                "lastUpdatedAt" to FieldValue.serverTimestamp(),
                                "verifiedByAdmin" to isVerifiedWrite,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        operation = OperationType.CREATE
                        docRef.set(
                            mapOf(
                                "centreId" to centreId,
                                "recordId" to docId,
                                "name" to safeName,
                                "payloadJson" to safePayload,
                                "clientUpdatedAt" to clientTs,
                                "updatedByUid" to userId,
                                "updatedByName" to sharedUserName,
                                "updatedByRole" to sharedUserRole,
                                "isVerified" to isVerifiedWrite,
                                "lastUpdatedBy" to sharedUserName,
                                "lastUpdatedByRole" to sharedUserRole,
                                "lastUpdatedAt" to FieldValue.serverTimestamp(),
                                "verifiedByAdmin" to isVerifiedWrite,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }

                    // Append chronological entry to the Live ANM Activity Feed
                    val logSummary = mutation.changeSummary.trim().take(280).ifEmpty {
                        val actorLabel = if (isVerifiedWrite) "CHO" else "ANM"
                        if (mutation.action == SyncMutationAction.CREATE) {
                            "$actorLabel added new mother $safeName"
                        } else {
                            "$actorLabel updated entry for $safeName"
                        }
                    }
                    try {
                        val logId = "log_${clientTs}_${java.util.UUID.randomUUID().toString().take(6)}"
                        firestore.collection("centres").document(centreId)
                            .collection("activity_logs").document(logId)
                            .set(
                                mapOf(
                                    "centreId" to centreId,
                                    "logId" to logId,
                                    "recordId" to docId,
                                    "motherName" to safeName,
                                    "actionSummary" to logSummary,
                                    "actorUid" to userId,
                                    "actorName" to sharedUserName,
                                    "actorRole" to sharedUserRole,
                                    "clientTimestamp" to clientTs,
                                    "createdAt" to FieldValue.serverTimestamp()
                                )
                            )
                            .await()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w(TAG, "Activity log append skipped for $docId: ${e.message}")
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleFirestoreError(e, operation, path)
                    throw e
                }
            }
        }
    }

    private fun pushMutationToWebhook(webhookUrl: String, mutation: PendingSyncMutation) {
        val bodyJson = JSONObject().apply {
            put("recordId", mutation.recordId)
            put("action", mutation.action.value)
            put("timestamp", mutation.timestamp)
            put(
                "payload",
                try {
                    JSONObject(mutation.payloadJson)
                } catch (_: Exception) {
                    JSONObject()
                }
            )
        }
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val request = Request.Builder()
            .url(webhookUrl)
            .post(bodyJson.toString().toRequestBody(mediaType))
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Sheets webhook HTTP ${response.code}")
            }
        }
    }

    private fun updateMutationStatus(recordId: String, status: String, error: String?) {
        synchronized(stateLock) {
            val updated = _mutations.value.map { item ->
                if (item.recordId == recordId) item.copy(status = status, lastError = error)
                else item
            }
            persistAndEmit(updated)
        }
    }

    private fun markMutationFailed(recordId: String, pushedTimestamp: Long, error: String?) {
        synchronized(stateLock) {
            val updated = _mutations.value.map { item ->
                if (item.recordId == recordId && item.timestamp == pushedTimestamp) {
                    item.copy(
                        status = PendingSyncMutation.STATUS_FAILED,
                        retryCount = item.retryCount + 1,
                        lastError = error
                    )
                } else {
                    item
                }
            }
            persistAndEmit(updated)
        }
    }

    private fun removeIfUnchanged(recordId: String, pushedTimestamp: Long) {
        synchronized(stateLock) {
            val remaining = _mutations.value.filterNot {
                it.recordId == recordId && it.timestamp == pushedTimestamp
            }
            persistAndEmit(remaining)
        }
    }

    private fun persistAndEmit(items: List<PendingSyncMutation>) {
        val array = JSONArray()
        for (item in items) {
            array.put(
                JSONObject().apply {
                    put("recordId", item.recordId)
                    put("action", item.action.value)
                    put("payloadJson", item.payloadJson)
                    put("recordName", item.recordName)
                    put("timestamp", item.timestamp)
                    put("status", item.status)
                    put("retryCount", item.retryCount)
                    if (!item.lastError.isNullOrBlank()) {
                        put("lastError", item.lastError)
                    }
                    if (item.changeSummary.isNotBlank()) {
                        put("changeSummary", item.changeSummary)
                    }
                }
            )
        }
        prefs.edit().putString(KEY_QUEUE_JSON, array.toString()).apply()
        _mutations.value = items
        _pendingRecordIds.value = extractPendingIds(items)
        _pendingCount.value = items.size
    }

    private fun loadQueueFromDisk(): List<PendingSyncMutation> {
        val raw = prefs.getString(KEY_QUEUE_JSON, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val recordId = obj.optString("recordId").trim()
                    if (recordId.isEmpty()) continue
                    val rawStatus = obj.optString("status", PendingSyncMutation.STATUS_PENDING)
                    // Reset any interrupted "syncing" status from a previous killed process back to "pending"
                    val restoredStatus = if (rawStatus == PendingSyncMutation.STATUS_SYNCING) {
                        PendingSyncMutation.STATUS_PENDING
                    } else {
                        rawStatus
                    }
                    add(
                        PendingSyncMutation(
                            recordId = recordId,
                            action = SyncMutationAction.fromValue(obj.optString("action", "update")),
                            payloadJson = obj.optString("payloadJson", "{}"),
                            recordName = obj.optString("recordName", recordId),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                            status = restoredStatus,
                            retryCount = obj.optInt("retryCount", 0),
                            lastError = obj.optString("lastError").takeIf { it.isNotBlank() },
                            changeSummary = obj.optString("changeSummary", "")
                        )
                    )
                }
            }.sortedBy { it.timestamp }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to parse saved offline queue: ${e.message}")
            emptyList()
        }
    }

    private fun extractPendingIds(items: List<PendingSyncMutation>): Set<String> =
        items.mapTo(mutableSetOf()) { it.recordId }

    companion object {
        private const val PREFS_NAME = "anc_shield_offline_sync_queue_v1"
        private const val KEY_QUEUE_JSON = "pending_mutations_json"
        private const val KEY_SHEETS_WEBHOOK_URL = "google_sheets_webhook_url"
        private const val KEY_SHARED_CENTRE_ID = "shared_centre_id"
        private const val KEY_SHARED_USER_NAME = "shared_user_name"
        private const val KEY_SHARED_USER_ROLE = "shared_user_role"
        private const val KEY_SERVER_TS_MAP = "last_applied_server_ts_map"

        /**
         * Authoritative conflict-resolution rule for merging a remote shared Firestore record
         * into local Room DB — immune to phone clock skew between ANM and CHO devices.
         */
        fun shouldApplyRemoteSharedRecord(
            existingLocal: PregnantWomanRecord?,
            remoteClientUpdatedAt: Long,
            remoteServerUpdatedAt: Long,
            lastAppliedServerTs: Long
        ): Boolean {
            if (existingLocal == null) return true
            if (existingLocal.syncSource == "placeholder") return true
            if (remoteServerUpdatedAt > 0L && remoteServerUpdatedAt > lastAppliedServerTs) return true
            if (existingLocal.localUpdatedAt == 0L) return true
            return remoteClientUpdatedAt > existingLocal.localUpdatedAt
        }

        /**
         * Ensures Firestore document IDs always match `^[a-zA-Z0-9_\-]+$` (1..128 chars).
         */
        fun sanitizeFirestoreDocId(rawId: String): String {
            val sanitized = rawId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            return sanitized.take(128).ifEmpty { "anc_record" }
        }

        fun recordToJson(r: PregnantWomanRecord): JSONObject = JSONObject().apply {
            put("id", r.id)
            put("name", r.name)
            put("phc", r.phc)
            put("sc", r.sc)
            put("lmp", r.lmp)
            put("edd", r.edd)
            put("mobile", r.mobile)
            put("husbandMobile", r.husbandMobile)
            put("moderateHb", r.moderateHb)
            put("severeHb", r.severeHb)
            put("td1", r.td1)
            put("td2", r.td2)
            put("bgRhDone", r.bgRhDone)
            put("rhVe", r.rhVe)
            put("hbsAgDone", r.hbsAgDone)
            put("hivDone", r.hivDone)
            put("sickleDone", r.sickleDone)
            put("anc1Status", r.anc1Status)
            put("anc2Status", r.anc2Status)
            put("anc3Status", r.anc3Status)
            put("anc4Status", r.anc4Status)
            put("techoDate1", r.techoDate1)
            put("techoDate2", r.techoDate2)
            put("techoDate3", r.techoDate3)
            put("techoDate4", r.techoDate4)
            put("window1Start", r.window1Start)
            put("window1End", r.window1End)
            put("window2Start", r.window2Start)
            put("window2End", r.window2End)
            put("window3Start", r.window3Start)
            put("window3End", r.window3End)
            put("window4Start", r.window4Start)
            put("window4End", r.window4End)
            put("namoshreeApproved", r.namoshreeApproved)
            put("age", r.age)
            put("notes", r.notes)
            put("localUpdatedAt", r.localUpdatedAt)
            if (r.hbLevel != null) put("hbLevel", r.hbLevel)
            put("systolicBp", r.systolicBp)
            put("diastolicBp", r.diastolicBp)
            put("gravida", r.gravida)
            put("para", r.para)
            put("heightCm", r.heightCm)
            put("weightKg", r.weightKg)
        }

        fun jsonToRecord(jsonString: String): PregnantWomanRecord? = try {
            val obj = JSONObject(jsonString)
            val id = obj.optString("id").trim()
            if (id.isEmpty()) null
            else PregnantWomanRecord(
                id = id,
                name = obj.optString("name"),
                phc = obj.optString("phc", AamProfileContext.displayPhcName("")),
                sc = obj.optString("sc", AamProfileContext.displayShortCentreName("")),
                lmp = obj.optString("lmp"),
                edd = obj.optString("edd"),
                mobile = obj.optString("mobile"),
                husbandMobile = obj.optString("husbandMobile"),
                moderateHb = obj.optString("moderateHb"),
                severeHb = obj.optString("severeHb"),
                td1 = obj.optString("td1", "Not Given"),
                td2 = obj.optString("td2", "Not Given"),
                bgRhDone = obj.optString("bgRhDone", "Yes"),
                rhVe = obj.optString("rhVe"),
                hbsAgDone = obj.optString("hbsAgDone", "Yes"),
                hivDone = obj.optString("hivDone", "Yes"),
                sickleDone = obj.optString("sickleDone", "Yes"),
                anc1Status = obj.optString("anc1Status", "Done"),
                anc2Status = obj.optString("anc2Status"),
                anc3Status = obj.optString("anc3Status"),
                anc4Status = obj.optString("anc4Status"),
                techoDate1 = obj.optString("techoDate1", "Not Done"),
                techoDate2 = obj.optString("techoDate2", "Not Done"),
                techoDate3 = obj.optString("techoDate3", "Not Done"),
                techoDate4 = obj.optString("techoDate4", "Not Done"),
                window1Start = obj.optString("window1Start"),
                window1End = obj.optString("window1End"),
                window2Start = obj.optString("window2Start"),
                window2End = obj.optString("window2End"),
                window3Start = obj.optString("window3Start"),
                window3End = obj.optString("window3End"),
                window4Start = obj.optString("window4Start"),
                window4End = obj.optString("window4End"),
                namoshreeApproved = obj.optString("namoshreeApproved", "No"),
                age = obj.optInt("age", 22),
                notes = obj.optString("notes"),
                isPendingSync = false,
                localUpdatedAt = obj.optLong("localUpdatedAt", 0L),
                syncSource = "shared_firestore",
                hbLevel = if (obj.has("hbLevel") && !obj.isNull("hbLevel")) obj.optDouble("hbLevel") else null,
                systolicBp = obj.optInt("systolicBp", 0),
                diastolicBp = obj.optInt("diastolicBp", 0),
                gravida = obj.optInt("gravida", 1),
                para = obj.optInt("para", 0),
                heightCm = obj.optDouble("heightCm", 0.0),
                weightKg = obj.optDouble("weightKg", 0.0)
            )
        } catch (_: Exception) {
            null
        }
        fun describeMutationChange(
            previous: PregnantWomanRecord?,
            next: PregnantWomanRecord?,
            action: SyncMutationAction,
            actorRole: UserRole
        ): String {
            val actor = if (actorRole == UserRole.ADMIN) "CHO" else "ANM"
            val name = next?.name?.trim()?.takeIf { it.isNotEmpty() }
                ?: previous?.name?.trim()?.takeIf { it.isNotEmpty() }
                ?: next?.id ?: previous?.id ?: "mother"
            if (action == SyncMutationAction.DELETE) return "$actor deleted record for $name"
            if (previous == null || action == SyncMutationAction.CREATE) return "$actor registered $name"
            if (next == null) return "$actor updated $name"

            val changes = mutableListOf<String>()
            if (previous.td1 != next.td1 && next.td1.isNotBlank() && !next.td1.equals("Not Given", true)) {
                changes.add("Td-1")
            }
            if (previous.td2 != next.td2 && next.td2.isNotBlank() && !next.td2.equals("Not Given", true)) {
                changes.add("Td-2")
            }
            if (previous.techoDate1 != next.techoDate1 && next.techoDate1 != "Not Done") changes.add("ANC-1 visit")
            if (previous.techoDate2 != next.techoDate2 && next.techoDate2 != "Not Done") changes.add("ANC-2 visit")
            if (previous.techoDate3 != next.techoDate3 && next.techoDate3 != "Not Done") changes.add("ANC-3 visit")
            if (previous.techoDate4 != next.techoDate4 && next.techoDate4 != "Not Done") changes.add("ANC-4 visit")
            if (previous.hbLevel != next.hbLevel && next.hbLevel != null) changes.add("Hb ${next.hbLevel} g/dL")
            if ((previous.systolicBp != next.systolicBp || previous.diastolicBp != next.diastolicBp) && next.systolicBp > 0) {
                changes.add("BP ${next.systolicBp}/${next.diastolicBp}")
            }
            if (!PncDeliveryManager.isDelivered(previous) && PncDeliveryManager.isDelivered(next)) {
                changes.add("Delivery (PNC)")
            }
            val prevVillage = SubVillageAndPmmvyManager.extractSubVillage(previous)
            val nextVillage = SubVillageAndPmmvyManager.extractSubVillage(next)
            if (prevVillage != nextVillage && nextVillage.isNotBlank()) {
                changes.add("Sub-Village ($nextVillage)")
            }
            val prevPmmvyRecorded = SubVillageAndPmmvyManager.isPmmvyStatusRecorded(previous)
            val nextPmmvyRecorded = SubVillageAndPmmvyManager.isPmmvyStatusRecorded(next)
            val prevPmmvyDone = SubVillageAndPmmvyManager.isPmmvyDone(previous)
            val nextPmmvyDone = SubVillageAndPmmvyManager.isPmmvyDone(next)
            if (nextPmmvyRecorded && (!prevPmmvyRecorded || prevPmmvyDone != nextPmmvyDone)) {
                changes.add(if (nextPmmvyDone) "PMMVY Done" else "PMMVY Not Done")
            }
            if (previous.bgRhDone != next.bgRhDone || previous.hivDone != next.hivDone ||
                previous.hbsAgDone != next.hbsAgDone || previous.sickleDone != next.sickleDone
            ) {
                changes.add("Lab status")
            }

            return if (changes.isNotEmpty()) {
                "$actor added ${changes.take(2).joinToString(" & ")} for $name"
            } else {
                "$actor updated details for $name"
            }
        }
    }
}
