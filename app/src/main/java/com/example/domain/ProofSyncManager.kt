package com.gp.ancshield.domain

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.gp.ancshield.R
import com.gp.ancshield.data.AncProofEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

private const val PROOF_SYNC_TAG = "ProofSyncManager"

enum class ProofSyncAction(val value: String) {
    UPLOAD("upload"),
    UPDATE_META("update_meta"),
    DELETE("delete");

    companion object {
        fun fromValue(raw: String): ProofSyncAction =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: UPLOAD
    }
}

data class PendingProofMutation(
    val proofId: String,
    val ancId: String,
    val action: ProofSyncAction,
    val visitTag: String = "",
    val filePath: String = "",
    val caption: String = "",
    val capturedTimestamp: Long = 0L,
    val extractedAiSummary: String = "",
    val motherName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class RemoteSharedProofDoc(
    val proofId: String,
    val centreId: String,
    val ancId: String,
    val visitTag: String,
    val caption: String,
    val extractedAiSummary: String,
    val capturedTimestamp: Long,
    val imageBase64: String,
    val uploadedByUid: String,
    val uploadedByName: String,
    val uploadedByRole: UserRole,
    val updatedAtMillis: Long
)

data class ProofSyncBatchEvent(
    val upserted: List<RemoteSharedProofDoc> = emptyList(),
    val removedIds: List<String> = emptyList(),
    val isFullSnapshot: Boolean = false
)

data class ProofQueueDrainResult(
    val syncedCount: Int,
    val failedCount: Int,
    val remainingCount: Int,
    val firstError: String? = null
)

/**
 * Bidirectional offline-first Proof Photo sync engine backed by Firestore
 * (`centres/{centreId}/anc_proofs/{proofId}`), storing compressed JPEG Base64 (<= 650 KB)
 * so every proof captured by ANM appears automatically on the CHO Admin device and vice versa.
 */
class ProofSyncManager(
    context: Context,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val stateLock = Any()
    private val drainMutex = Mutex()

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        } catch (e: Exception) {
            Log.e(PROOF_SYNC_TAG, "Unable to init Firestore: ${e.message}")
            null
        }
    }

    private val _mutations = MutableStateFlow(loadQueueFromDisk())
    private val _pendingProofIds = MutableStateFlow(extractIds(_mutations.value))
    val pendingProofIds: StateFlow<Set<String>> = _pendingProofIds.asStateFlow()

    private val _isDraining = MutableStateFlow(false)
    val isDraining: StateFlow<Boolean> = _isDraining.asStateFlow()

    @Volatile
    private var sharedCentreId: String? = prefs.getString(KEY_CENTRE_ID, null)?.takeIf { it.isNotBlank() }
    @Volatile
    private var sharedUserName: String = prefs.getString(KEY_USER_NAME, "Staff").orEmpty().ifBlank { "Staff" }
    @Volatile
    private var sharedUserRole: String = prefs.getString(KEY_USER_ROLE, UserRole.ANM.value).orEmpty().ifBlank { UserRole.ANM.value }

    fun setSharedCentreContext(centreId: String, userName: String, role: UserRole) {
        val cleanCentre = centreId.trim().takeIf { it.isNotEmpty() }
        val cleanName = userName.trim().take(120).ifEmpty { role.displayTitle }
        sharedCentreId = cleanCentre
        sharedUserName = cleanName
        sharedUserRole = role.value
        prefs.edit()
            .putString(KEY_CENTRE_ID, cleanCentre)
            .putString(KEY_USER_NAME, cleanName)
            .putString(KEY_USER_ROLE, role.value)
            .apply()
    }

    fun clearSharedCentreContext() {
        sharedCentreId = null
        sharedUserName = "Staff"
        sharedUserRole = UserRole.ANM.value
        prefs.edit()
            .remove(KEY_CENTRE_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_ROLE)
            .apply()
    }

    fun enqueueUpload(proof: AncProofEntity, motherName: String = "") {
        enqueue(
            PendingProofMutation(
                proofId = proof.proofId,
                ancId = proof.ancId,
                action = ProofSyncAction.UPLOAD,
                visitTag = proof.visitTag,
                filePath = proof.filePath,
                caption = proof.caption,
                capturedTimestamp = proof.capturedTimestamp,
                extractedAiSummary = proof.extractedAiSummary,
                motherName = motherName.ifBlank { proof.ancId },
                timestamp = System.currentTimeMillis()
            )
        )
    }

    fun enqueueMetaUpdate(proof: AncProofEntity) {
        enqueue(
            PendingProofMutation(
                proofId = proof.proofId,
                ancId = proof.ancId,
                action = ProofSyncAction.UPDATE_META,
                visitTag = proof.visitTag,
                filePath = proof.filePath,
                caption = proof.caption,
                capturedTimestamp = proof.capturedTimestamp,
                extractedAiSummary = proof.extractedAiSummary,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    fun enqueueDelete(proof: AncProofEntity) {
        enqueue(
            PendingProofMutation(
                proofId = proof.proofId,
                ancId = proof.ancId,
                action = ProofSyncAction.DELETE,
                visitTag = proof.visitTag,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    private fun enqueue(mutation: PendingProofMutation) {
        val cleanId = mutation.proofId.trim()
        if (cleanId.isEmpty()) return
        synchronized(stateLock) {
            val current = _mutations.value.toMutableList()
            val idx = current.indexOfFirst { it.proofId == cleanId }
            if (idx >= 0) {
                val existing = current[idx]
                when {
                    existing.action == ProofSyncAction.UPLOAD && mutation.action == ProofSyncAction.DELETE -> {
                        current.removeAt(idx)
                    }
                    existing.action == ProofSyncAction.UPLOAD && mutation.action == ProofSyncAction.UPDATE_META -> {
                        current[idx] = existing.copy(
                            visitTag = mutation.visitTag.ifBlank { existing.visitTag },
                            caption = mutation.caption,
                            extractedAiSummary = mutation.extractedAiSummary,
                            timestamp = mutation.timestamp
                        )
                    }
                    else -> current[idx] = mutation
                }
            } else {
                current.add(mutation)
            }
            persistAndEmit(current)
        }
    }

    fun reconcileUnsyncedLocalProofs(localProofs: List<AncProofEntity>, syncedProofIds: Set<String>) {
        if (localProofs.isEmpty()) return
        synchronized(stateLock) {
            val current = _mutations.value.toMutableList()
            val queuedIds = current.map { it.proofId }.toSet()
            var changed = false
            for (proof in localProofs) {
                if (proof.proofId in syncedProofIds || proof.proofId in queuedIds) continue
                val file = File(proof.filePath)
                if (!file.exists() || !file.isFile) continue
                // Skip files already downloaded from Firestore (cloud_*) unless edited locally
                if (file.name.startsWith("cloud_")) continue
                current.add(
                    PendingProofMutation(
                        proofId = proof.proofId,
                        ancId = proof.ancId,
                        action = ProofSyncAction.UPLOAD,
                        visitTag = proof.visitTag,
                        filePath = proof.filePath,
                        caption = proof.caption,
                        capturedTimestamp = proof.capturedTimestamp,
                        extractedAiSummary = proof.extractedAiSummary,
                        motherName = proof.ancId,
                        timestamp = proof.capturedTimestamp
                    )
                )
                changed = true
            }
            if (changed) persistAndEmit(current)
        }
    }

    suspend fun processQueue(isNetworkOnline: () -> Boolean): ProofQueueDrainResult = drainMutex.withLock {
        val snapshot = synchronized(stateLock) { _mutations.value.sortedBy { it.timestamp } }
        if (snapshot.isEmpty()) return@withLock ProofQueueDrainResult(0, 0, 0, null)
        if (!isNetworkOnline()) return@withLock ProofQueueDrainResult(0, 0, snapshot.size, "ઓફલાઇન")

        val user = auth.currentUser ?: return@withLock ProofQueueDrainResult(0, 0, snapshot.size, "Sign-in required")
        val firestore = db ?: return@withLock ProofQueueDrainResult(0, 0, snapshot.size, "Firestore unavailable")

        val resolvedCentre = resolveCentreContext(firestore, user.uid)
            ?: return@withLock ProofQueueDrainResult(0, 0, snapshot.size, "Centre profile loading")

        _isDraining.value = true
        var synced = 0
        var failed = 0
        var firstErr: String? = null
        try {
            for (item in snapshot) {
                if (!isNetworkOnline()) break
                var ok = false
                var lastErr: String? = null
                for (attempt in 1..2) {
                    try {
                        withContext(Dispatchers.IO) {
                            pushProofMutation(firestore, resolvedCentre, user.uid, item)
                        }
                        ok = true
                        break
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        lastErr = e.localizedMessage ?: e.javaClass.simpleName
                        Log.w(PROOF_SYNC_TAG, "Proof sync attempt $attempt failed for ${item.proofId}: $lastErr")
                        if (attempt == 1 && isNetworkOnline()) delay(600L)
                    }
                }
                if (ok) {
                    removeIfUnchanged(item.proofId, item.timestamp)
                    synced++
                } else {
                    failed++
                    if (firstErr == null) firstErr = lastErr
                }
            }
            val remaining = synchronized(stateLock) { _mutations.value.size }
            ProofQueueDrainResult(synced, failed, remaining, firstErr)
        } finally {
            _isDraining.value = false
        }
    }

    private suspend fun resolveCentreContext(firestore: FirebaseFirestore, uid: String): String? {
        val current = sharedCentreId
        if (!current.isNullOrBlank()) return current
        return try {
            val snap = firestore.collection("users").document(uid).get().await()
            val cId = snap.getString("centreId")?.trim().orEmpty()
            val active = snap.getBoolean("isActive") ?: false
            if (cId.isNotEmpty() && active) {
                val role = UserRole.fromValue(snap.getString("role"))
                val name = snap.getString("name").orEmpty().ifBlank { role.displayTitle }
                setSharedCentreContext(cId, name, role)
                cId
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(PROOF_SYNC_TAG, "Failed resolving centre context for proof sync: ${e.message}")
            null
        }
    }

    private suspend fun pushProofMutation(
        firestore: FirebaseFirestore,
        centreId: String,
        uid: String,
        item: PendingProofMutation
    ) {
        val safeProofId = OfflineSyncQueueManager.sanitizeFirestoreDocId(item.proofId)
        val safeAncId = OfflineSyncQueueManager.sanitizeFirestoreDocId(item.ancId)
        val docRef = firestore.collection("centres").document(centreId)
            .collection("anc_proofs").document(safeProofId)

        when (item.action) {
            ProofSyncAction.DELETE -> {
                try {
                    docRef.delete().await()
                } catch (e: FirebaseFirestoreException) {
                    // If already deleted remotely, treat as done
                    if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) throw e
                }
            }

            ProofSyncAction.UPDATE_META -> {
                val snap = docRef.get().await()
                if (!snap.exists()) {
                    // Fallback: upload full photo if document isn't in cloud yet
                    if (item.filePath.isNotBlank() && File(item.filePath).exists()) {
                        uploadNewProofDoc(firestore, centreId, uid, safeProofId, safeAncId, item)
                    }
                    return
                }
                docRef.update(
                    mapOf(
                        "visitTag" to item.visitTag.trim().take(80).ifEmpty { "ANC Visit Proof" },
                        "caption" to item.caption.trim().take(240),
                        "extractedAiSummary" to item.extractedAiSummary.trim().take(4000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            ProofSyncAction.UPLOAD -> {
                uploadNewProofDoc(firestore, centreId, uid, safeProofId, safeAncId, item)
            }
        }
    }

    private suspend fun uploadNewProofDoc(
        firestore: FirebaseFirestore,
        centreId: String,
        uid: String,
        safeProofId: String,
        safeAncId: String,
        item: PendingProofMutation
    ) {
        val base64 = AncProofStorageManager.encodeFileToSafeBase64(item.filePath)
            ?: throw IllegalStateException("Proof image missing or too large to compress for cloud sync.")
        if (base64.length > 700_000) {
            throw IllegalStateException("Proof image exceeds Firestore 700 KB limit.")
        }
        val safeTag = item.visitTag.trim().take(80).ifEmpty { "ANC Visit Proof" }
        val safeCaption = item.caption.trim().take(240)
        val safeSummary = item.extractedAiSummary.trim().take(4000)
        val docRef = firestore.collection("centres").document(centreId)
            .collection("anc_proofs").document(safeProofId)

        val existing = docRef.get().await()
        if (existing.exists()) {
            docRef.update(
                mapOf(
                    "visitTag" to safeTag,
                    "caption" to safeCaption,
                    "extractedAiSummary" to safeSummary,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "centreId" to centreId,
                    "proofId" to safeProofId,
                    "ancId" to safeAncId,
                    "visitTag" to safeTag,
                    "caption" to safeCaption,
                    "extractedAiSummary" to safeSummary,
                    "capturedTimestamp" to item.capturedTimestamp.coerceAtLeast(0L),
                    "imageBase64" to base64,
                    "mimeType" to "image/jpeg",
                    "uploadedByUid" to uid,
                    "uploadedByName" to sharedUserName.take(120),
                    "uploadedByRole" to sharedUserRole,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }

        // Best-effort log entry in the Live ANM Activity Feed so Admin notices proof uploads instantly
        try {
            val now = System.currentTimeMillis()
            val logId = "prflog_${now}_${UUID.randomUUID().toString().take(6)}"
            val actorLabel = if (sharedUserRole == UserRole.ADMIN.value) "CHO" else "ANM"
            val motherLabel = item.motherName.trim().ifBlank { safeAncId }.take(200)
            firestore.collection("centres").document(centreId)
                .collection("activity_logs").document(logId)
                .set(
                    mapOf(
                        "centreId" to centreId,
                        "logId" to logId,
                        "recordId" to safeAncId,
                        "motherName" to motherLabel,
                        "actionSummary" to "$actorLabel uploaded $safeTag proof for $motherLabel".take(280),
                        "actorUid" to uid,
                        "actorName" to sharedUserName.take(120),
                        "actorRole" to sharedUserRole,
                        "clientTimestamp" to now,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(PROOF_SYNC_TAG, "Proof activity log skipped: ${e.message}")
        }
    }

    /**
     * Real-time Firestore `onSnapshot` listener for shared proof photos.
     * Uses documentChanges so only newly added/modified/removed proofs are processed (zero lag).
     */
    fun observeSharedProofs(centreId: String): Flow<ProofSyncBatchEvent> = flow {
        val firestore = db ?: throw IllegalStateException("Firestore unavailable")
        var firstSnapshot = true
        emitAll(
            firestore.collection("centres")
                .document(centreId)
                .collection("anc_proofs")
                .snapshots()
                .map { query ->
                    if (firstSnapshot) {
                        firstSnapshot = false
                        ProofSyncBatchEvent(
                            upserted = query.documents.mapNotNull { it.toRemoteProofDoc(centreId) },
                            removedIds = emptyList(),
                            isFullSnapshot = true
                        )
                    } else {
                        val addedOrModified = mutableListOf<RemoteSharedProofDoc>()
                        val removed = mutableListOf<String>()
                        for (change in query.documentChanges) {
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> {
                                    change.document.toRemoteProofDoc(centreId)?.let { addedOrModified.add(it) }
                                }
                                DocumentChange.Type.REMOVED -> {
                                    removed.add(change.document.getString("proofId") ?: change.document.id)
                                }
                            }
                        }
                        ProofSyncBatchEvent(
                            upserted = addedOrModified,
                            removedIds = removed,
                            isFullSnapshot = false
                        )
                    }
                }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    Log.w(PROOF_SYNC_TAG, "observeSharedProofs error: ${error.message}")
                    throw error
                }
        )
    }

    suspend fun fetchSharedProofsOnce(centreId: String): List<RemoteSharedProofDoc> {
        val firestore = db ?: return emptyList()
        val snap = firestore.collection("centres")
            .document(centreId)
            .collection("anc_proofs")
            .get()
            .await()
        return snap.documents.mapNotNull { it.toRemoteProofDoc(centreId) }
    }

    /**
     * Converts a remote Firestore proof document into a local Room `AncProofEntity` and writes
     * the JPEG bytes deterministically into `filesDir/anc_proofs/{ancId}/cloud_{proofId}.jpg`
     * only if the local file doesn't already exist.
     */
    fun materializeRemoteProofLocally(
        doc: RemoteSharedProofDoc,
        existingLocalProof: AncProofEntity?
    ): AncProofEntity? {
        val existingFile = existingLocalProof?.filePath?.let { File(it) }
        val resolvedPath = if (existingFile != null && existingFile.exists() && existingFile.length() > 0L) {
            existingFile.absolutePath
        } else {
            val detFile = AncProofStorageManager.getDeterministicCloudProofFile(appContext, doc.ancId, doc.proofId)
            if (detFile.exists() && detFile.length() > 0L) {
                detFile.absolutePath
            } else {
                AncProofStorageManager.saveBase64ProofToVault(
                    context = appContext,
                    ancId = doc.ancId,
                    proofId = doc.proofId,
                    base64Data = doc.imageBase64
                )?.absolutePath ?: return null
            }
        }
        return AncProofEntity(
            proofId = doc.proofId,
            ancId = doc.ancId,
            visitTag = doc.visitTag.ifBlank { "ANC Visit Proof" },
            filePath = resolvedPath,
            caption = doc.caption,
            capturedTimestamp = if (doc.capturedTimestamp > 0L) doc.capturedTimestamp else doc.updatedAtMillis,
            extractedAiSummary = doc.extractedAiSummary
        )
    }

    private fun DocumentSnapshot.toRemoteProofDoc(defaultCentreId: String): RemoteSharedProofDoc? {
        val proofId = getString("proofId") ?: id
        val ancId = getString("ancId") ?: return null
        val imageBase64 = getString("imageBase64") ?: return null
        if (imageBase64.isBlank()) return null
        val updatedAtMs = getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate()?.time
            ?: getLong("capturedTimestamp")
            ?: 0L
        return RemoteSharedProofDoc(
            proofId = proofId,
            centreId = getString("centreId") ?: defaultCentreId,
            ancId = ancId,
            visitTag = getString("visitTag").orEmpty().ifBlank { "ANC Visit Proof" },
            caption = getString("caption").orEmpty(),
            extractedAiSummary = getString("extractedAiSummary").orEmpty(),
            capturedTimestamp = getLong("capturedTimestamp") ?: updatedAtMs,
            imageBase64 = imageBase64,
            uploadedByUid = getString("uploadedByUid").orEmpty(),
            uploadedByName = getString("uploadedByName").orEmpty(),
            uploadedByRole = UserRole.fromValue(getString("uploadedByRole")),
            updatedAtMillis = updatedAtMs
        )
    }

    private fun removeIfUnchanged(proofId: String, pushedTimestamp: Long) {
        synchronized(stateLock) {
            val remaining = _mutations.value.filterNot {
                it.proofId == proofId && it.timestamp == pushedTimestamp
            }
            persistAndEmit(remaining)
        }
    }

    private fun persistAndEmit(items: List<PendingProofMutation>) {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("proofId", item.proofId)
                    put("ancId", item.ancId)
                    put("action", item.action.value)
                    put("visitTag", item.visitTag)
                    put("filePath", item.filePath)
                    put("caption", item.caption)
                    put("capturedTimestamp", item.capturedTimestamp)
                    put("extractedAiSummary", item.extractedAiSummary)
                    put("motherName", item.motherName)
                    put("timestamp", item.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_QUEUE_JSON, arr.toString()).apply()
        _mutations.value = items
        _pendingProofIds.value = extractIds(items)
    }

    private fun loadQueueFromDisk(): List<PendingProofMutation> {
        val raw = prefs.getString(KEY_QUEUE_JSON, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val proofId = obj.optString("proofId").trim()
                    val ancId = obj.optString("ancId").trim()
                    if (proofId.isEmpty() || ancId.isEmpty()) continue
                    add(
                        PendingProofMutation(
                            proofId = proofId,
                            ancId = ancId,
                            action = ProofSyncAction.fromValue(obj.optString("action", "upload")),
                            visitTag = obj.optString("visitTag", ""),
                            filePath = obj.optString("filePath", ""),
                            caption = obj.optString("caption", ""),
                            capturedTimestamp = obj.optLong("capturedTimestamp", 0L),
                            extractedAiSummary = obj.optString("extractedAiSummary", ""),
                            motherName = obj.optString("motherName", ancId),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(PROOF_SYNC_TAG, "Failed parsing proof queue: ${e.message}")
            emptyList()
        }
    }

    private fun extractIds(items: List<PendingProofMutation>): Set<String> =
        items.mapTo(mutableSetOf()) { it.proofId }

    companion object {
        private const val PREFS_NAME = "anc_shield_proof_sync_queue_v1"
        private const val KEY_QUEUE_JSON = "pending_proof_mutations_json"
        private const val KEY_CENTRE_ID = "proof_shared_centre_id"
        private const val KEY_USER_NAME = "proof_shared_user_name"
        private const val KEY_USER_ROLE = "proof_shared_user_role"
    }
}
