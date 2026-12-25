package com.gp.ancshield.domain

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.gp.ancshield.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

private const val RBAC_TAG = "RbacRepository"
const val DEFAULT_CENTRE_ID = "aam_centre"
const val DEFAULT_CENTRE_NAME = ""

enum class UserRole(val value: String, val badgeLabel: String, val displayTitle: String) {
    ADMIN("admin", "CHO • Admin", "CHO (Admin)"),
    ANM("anm", "ANM • Field", "ANM (Field Staff)");

    companion object {
        fun fromValue(raw: String?): UserRole =
            if (raw.equals("admin", ignoreCase = true)) ADMIN else ANM
    }
}

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: UserRole = UserRole.ANM,
    val centreId: String = DEFAULT_CENTRE_ID,
    val isActive: Boolean = true,
    val joinCode: String = "",
    val createdAtMillis: Long = 0L
) {
    val permissions: RbacPermissions
        get() = RbacPermissions.forProfile(this)
}

data class AamCentre(
    val centreId: String = DEFAULT_CENTRE_ID,
    val centreName: String = DEFAULT_CENTRE_NAME,
    val phcName: String = "",
    val joinCode: String = "",
    val adminUid: String = "",
    val isActive: Boolean = true,
    val createdAtMillis: Long = 0L
) {
    val formattedJoinCode: String
        get() = JoinCodeUtils.formatForDisplay(joinCode)

    val displayLocation: String
        get() = when {
            centreName.isNotBlank() && phcName.isNotBlank() -> "$centreName • $phcName"
            centreName.isNotBlank() -> centreName
            phcName.isNotBlank() -> phcName
            else -> "Ayushman Arogya Mandir"
        }
}

data class RecordAuditInfo(
    val recordId: String,
    val lastUpdatedBy: String = "",
    val lastUpdatedByRole: UserRole = UserRole.ADMIN,
    val lastUpdatedAtMillis: Long = 0L,
    val verifiedByAdmin: Boolean = true
) {
    val needsAdminReview: Boolean
        get() = !verifiedByAdmin && lastUpdatedByRole == UserRole.ANM
}

data class ActivityLogEntry(
    val logId: String,
    val centreId: String,
    val recordId: String,
    val motherName: String,
    val actionSummary: String,
    val actorUid: String,
    val actorName: String,
    val actorRole: UserRole,
    val timestampMillis: Long
)

data class SharedAncSnapshotDoc(
    val recordId: String,
    val centreId: String,
    val name: String,
    val payloadJson: String,
    val clientUpdatedAt: Long,
    val updatedByUid: String,
    val updatedByName: String,
    val updatedByRole: UserRole,
    val isVerified: Boolean,
    val lastUpdatedBy: String = updatedByName,
    val lastUpdatedByRole: UserRole = updatedByRole,
    val lastUpdatedAtMillis: Long = clientUpdatedAt,
    val verifiedByAdmin: Boolean = isVerified
) {
    fun toAuditInfo(): RecordAuditInfo = RecordAuditInfo(
        recordId = recordId,
        lastUpdatedBy = lastUpdatedBy.ifBlank { updatedByName },
        lastUpdatedByRole = lastUpdatedByRole,
        lastUpdatedAtMillis = if (lastUpdatedAtMillis > 0L) lastUpdatedAtMillis else clientUpdatedAt,
        verifiedByAdmin = verifiedByAdmin
    )
}

data class RbacPermissions(
    val isAdmin: Boolean,
    val isActive: Boolean,
    val canAddOrEditAnc: Boolean,
    val canLogVisitsAndProofs: Boolean,
    val canDeleteRecords: Boolean,
    val canClearAllData: Boolean,
    val canVerifyEntries: Boolean,
    val canManageTeam: Boolean,
    val canExportFullReports: Boolean,
    val roleBadgeLabel: String
) {
    companion object {
        fun forProfile(profile: UserProfile?): RbacPermissions {
            if (profile == null || !profile.isActive) {
                return RbacPermissions(
                    isAdmin = false,
                    isActive = false,
                    canAddOrEditAnc = false,
                    canLogVisitsAndProofs = false,
                    canDeleteRecords = false,
                    canClearAllData = false,
                    canVerifyEntries = false,
                    canManageTeam = false,
                    canExportFullReports = false,
                    roleBadgeLabel = if (profile == null) "Setup" else "Disabled"
                )
            }
            val admin = profile.role == UserRole.ADMIN
            return RbacPermissions(
                isAdmin = admin,
                isActive = true,
                canAddOrEditAnc = true,
                canLogVisitsAndProofs = true,
                canDeleteRecords = admin,
                canClearAllData = admin,
                canVerifyEntries = admin,
                canManageTeam = admin,
                canExportFullReports = admin,
                roleBadgeLabel = profile.role.badgeLabel
            )
        }
    }
}

object JoinCodeUtils {
    private val secureRandom = SecureRandom()
    private const val DIGITS = "0123456789"
    private const val ALPHA_NUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    /**
     * Generates a 6-character Centre Join Code displayed as `XXX-XXX` (default prefix `AAM`, e.g., `AAM-482`).
     */
    fun generateJoinCode(prefix: String = "AAM"): String {
        val cleanPrefix = prefix.uppercase().replace(Regex("[^A-Z0-9]"), "")
            .take(3)
            .padEnd(3, 'A')
        val suffix = buildString {
            repeat(3) {
                append(DIGITS[secureRandom.nextInt(DIGITS.length)])
            }
        }
        return "$cleanPrefix-$suffix"
    }

    /**
     * Generates a fallback alphanumeric join code if a numeric suffix collides.
     */
    fun generateFallbackJoinCode(prefix: String = "AAM"): String {
        val cleanPrefix = prefix.uppercase().replace(Regex("[^A-Z0-9]"), "")
            .take(3)
            .padEnd(3, 'A')
        val suffix = buildString {
            repeat(3) {
                append(ALPHA_NUM[secureRandom.nextInt(ALPHA_NUM.length)])
            }
        }
        return "$cleanPrefix-$suffix"
    }

    /**
     * Normalizes user-entered Join Codes for Firestore document lookup (`aam-482` -> `AAM482`).
     */
    fun normalize(raw: String): String =
        raw.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")

    /**
     * Formats a normalized 6-character join code for display (`AAM482` -> `AAM-482`).
     */
    fun formatForDisplay(raw: String): String {
        val norm = normalize(raw)
        return if (norm.length == 6) "${norm.substring(0, 3)}-${norm.substring(3, 6)}" else norm
    }

    fun isValidNormalized(code: String): Boolean =
        code.length in 6..12 && code.matches(Regex("^[A-Z0-9]+$"))

    /**
     * Derives a Firestore-safe `centreId` from a user-provided AAM name.
     */
    fun sanitizeCentreId(rawName: String, suffix: String = ""): String {
        val cleaned = rawName.trim().lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
        val base = when {
            cleaned.isEmpty() -> DEFAULT_CENTRE_ID
            cleaned.startsWith("aam_") -> cleaned
            else -> "aam_$cleaned"
        }.take(64)
        return if (suffix.isBlank()) base else "${base}_${suffix.lowercase().take(6)}"
    }
}

sealed interface RbacProfileState {
    data object Loading : RbacProfileState
    data object NeedsOnboarding : RbacProfileState
    data class Ready(val profile: UserProfile) : RbacProfileState
    data class Disabled(val profile: UserProfile) : RbacProfileState
    data class Error(val message: String) : RbacProfileState
}

/**
 * Firestore repository for AAM RBAC user profiles, centres, join codes, team management,
 * and shared live ANC records under `centres/{centreId}/anc_records/{recordId}`.
 */
class RbacRepository(
    context: Context,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val db: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance(
                appContext.getString(R.string.firestore_database_id)
            )
        } catch (e: Exception) {
            Log.e(RBAC_TAG, "Failed to initialize Firestore for RBAC: ${e.message}")
            null
        }
    }

    fun getCachedProfile(uid: String): UserProfile? {
        val cachedUid = prefs.getString(KEY_UID, null) ?: return null
        if (cachedUid != uid) return null
        val roleRaw = prefs.getString(KEY_ROLE, null) ?: return null
        val centreId = prefs.getString(KEY_CENTRE_ID, null) ?: return null
        return UserProfile(
            uid = cachedUid,
            name = prefs.getString(KEY_NAME, "").orEmpty(),
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            role = UserRole.fromValue(roleRaw),
            centreId = centreId,
            isActive = prefs.getBoolean(KEY_IS_ACTIVE, true),
            joinCode = prefs.getString(KEY_JOIN_CODE, "").orEmpty()
        )
    }

    fun cacheProfile(profile: UserProfile) {
        prefs.edit()
            .putString(KEY_UID, profile.uid)
            .putString(KEY_NAME, profile.name)
            .putString(KEY_EMAIL, profile.email)
            .putString(KEY_ROLE, profile.role.value)
            .putString(KEY_CENTRE_ID, profile.centreId)
            .putBoolean(KEY_IS_ACTIVE, profile.isActive)
            .putString(KEY_JOIN_CODE, profile.joinCode)
            .apply()
    }

    fun clearCachedProfile() {
        prefs.edit().clear().apply()
    }

    private fun requireFirestore(): FirebaseFirestore =
        db ?: throw IllegalStateException("Firestore instance unavailable")

    private fun requireCurrentUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In is required before accessing team data.")

    fun observeMyProfile(uid: String): Flow<UserProfile?> = flow {
        val firestore = requireFirestore()
        val path = "users/$uid"
        emitAll(
            firestore.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toUserProfile()?.also { cacheProfile(it) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCentre(centreId: String): Flow<AamCentre?> = flow {
        val firestore = requireFirestore()
        val path = "centres/$centreId"
        emitAll(
            firestore.collection("centres").document(centreId)
                .snapshots()
                .map { snapshot -> if (!snapshot.exists()) null else snapshot.toAamCentre() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null) {
                        handleFirestoreError(firestoreError, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Strictly scoped list query matching the RBAC list rule (`whereEqualTo("centreId", centreId)`).
     */
    fun observeCentreMembers(centreId: String): Flow<List<UserProfile>> = flow {
        val firestore = requireFirestore()
        val path = "users?centreId=$centreId"
        emitAll(
            firestore.collection("users")
                .whereEqualTo("centreId", centreId)
                .snapshots()
                .map { query ->
                    query.documents
                        .mapNotNull { it.toUserProfile() }
                        .sortedWith(
                            compareByDescending<UserProfile> { it.role == UserRole.ADMIN }
                                .thenByDescending { it.isActive }
                                .thenBy { it.name.lowercase() }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null) {
                        handleFirestoreError(firestoreError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSharedAncRecords(centreId: String): Flow<List<SharedAncSnapshotDoc>> = flow {
        val firestore = requireFirestore()
        val path = "centres/$centreId/anc_records"
        emitAll(
            firestore.collection("centres")
                .document(centreId)
                .collection("anc_records")
                .snapshots()
                .map { query ->
                    query.documents.mapNotNull { doc ->
                        val recordId = doc.getString("recordId") ?: doc.id
                        val payloadJson = doc.getString("payloadJson") ?: return@mapNotNull null
                        val updatedByName = doc.getString("updatedByName").orEmpty()
                        val updatedByRole = UserRole.fromValue(doc.getString("updatedByRole"))
                        val isVerified = doc.getBoolean("isVerified") ?: false
                        val lastUpdatedBy = doc.getString("lastUpdatedBy").orEmpty().ifBlank { updatedByName }
                        val lastUpdatedByRole = doc.getString("lastUpdatedByRole")?.let { UserRole.fromValue(it) } ?: updatedByRole
                        val verifiedByAdmin = doc.getBoolean("verifiedByAdmin") ?: isVerified
                        val lastUpdatedAtMillis = doc.getTimestamp(
                            "lastUpdatedAt",
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.toDate()?.time
                            ?: doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?.toDate()?.time
                            ?: doc.getLong("clientUpdatedAt")
                            ?: 0L
                        SharedAncSnapshotDoc(
                            recordId = recordId,
                            centreId = doc.getString("centreId") ?: centreId,
                            name = doc.getString("name").orEmpty(),
                            payloadJson = payloadJson,
                            clientUpdatedAt = doc.getLong("clientUpdatedAt") ?: 0L,
                            updatedByUid = doc.getString("updatedByUid").orEmpty(),
                            updatedByName = updatedByName,
                            updatedByRole = updatedByRole,
                            isVerified = isVerified,
                            lastUpdatedBy = lastUpdatedBy,
                            lastUpdatedByRole = lastUpdatedByRole,
                            lastUpdatedAtMillis = lastUpdatedAtMillis,
                            verifiedByAdmin = verifiedByAdmin
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null) {
                        handleFirestoreError(firestoreError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * One-shot fetch of all shared ANC records in the centre (used by manual Sync to guarantee
     * fresh pull even if a long-lived listener was temporarily reconnecting).
     */
    suspend fun fetchSharedAncRecordsOnce(centreId: String): List<SharedAncSnapshotDoc> {
        val firestore = requireFirestore()
        val snap = firestore.collection("centres")
            .document(centreId)
            .collection("anc_records")
            .get()
            .await()
        return snap.documents.mapNotNull { doc ->
            val recordId = doc.getString("recordId") ?: doc.id
            val payloadJson = doc.getString("payloadJson") ?: return@mapNotNull null
            val updatedByName = doc.getString("updatedByName").orEmpty()
            val updatedByRole = UserRole.fromValue(doc.getString("updatedByRole"))
            val isVerified = doc.getBoolean("isVerified") ?: false
            val lastUpdatedBy = doc.getString("lastUpdatedBy").orEmpty().ifBlank { updatedByName }
            val lastUpdatedByRole = doc.getString("lastUpdatedByRole")?.let { UserRole.fromValue(it) } ?: updatedByRole
            val verifiedByAdmin = doc.getBoolean("verifiedByAdmin") ?: isVerified
            val lastUpdatedAtMillis = doc.getTimestamp(
                "lastUpdatedAt",
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.toDate()?.time
                ?: doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toDate()?.time
                ?: doc.getLong("clientUpdatedAt")
                ?: 0L
            SharedAncSnapshotDoc(
                recordId = recordId,
                centreId = doc.getString("centreId") ?: centreId,
                name = doc.getString("name").orEmpty(),
                payloadJson = payloadJson,
                clientUpdatedAt = doc.getLong("clientUpdatedAt") ?: 0L,
                updatedByUid = doc.getString("updatedByUid").orEmpty(),
                updatedByName = updatedByName,
                updatedByRole = updatedByRole,
                isVerified = isVerified,
                lastUpdatedBy = lastUpdatedBy,
                lastUpdatedByRole = lastUpdatedByRole,
                lastUpdatedAtMillis = lastUpdatedAtMillis,
                verifiedByAdmin = verifiedByAdmin
            )
        }
    }

    /**
     * Real-time Firestore `onSnapshot` listener for the chronological Live ANM Activity Feed.
     */
    fun observeActivityLogs(centreId: String, limit: Long = 100L): Flow<List<ActivityLogEntry>> = flow {
        val firestore = requireFirestore()
        val path = "centres/$centreId/activity_logs"
        emitAll(
            firestore.collection("centres")
                .document(centreId)
                .collection("activity_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit)
                .snapshots()
                .map { query ->
                    query.documents.mapNotNull { doc ->
                        val recordId = doc.getString("recordId") ?: return@mapNotNull null
                        val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.toDate()?.time
                            ?: doc.getLong("clientTimestamp")
                            ?: 0L
                        ActivityLogEntry(
                            logId = doc.getString("logId") ?: doc.id,
                            centreId = doc.getString("centreId") ?: centreId,
                            recordId = recordId,
                            motherName = doc.getString("motherName").orEmpty(),
                            actionSummary = doc.getString("actionSummary").orEmpty(),
                            actorUid = doc.getString("actorUid").orEmpty(),
                            actorName = doc.getString("actorName").orEmpty(),
                            actorRole = UserRole.fromValue(doc.getString("actorRole")),
                            timestampMillis = ts
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null) {
                        handleFirestoreError(firestoreError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Atomically creates `/centres/{centreId}`, `/join_codes/{normalizedCode}`, and `/users/{uid}`
     * with `role: "admin"` in a single Firestore WriteBatch.
     */
    suspend fun createCentreAsAdmin(
        displayName: String,
        email: String,
        centreName: String,
        phcName: String = "",
        requestedCentreId: String? = null
    ): Result<Pair<UserProfile, AamCentre>> {
        val safeCentreName = centreName.trim().take(120)
        if (safeCentreName.length < 2) {
            return Result.failure(IllegalArgumentException("કૃપા કરીને તમારા Ayushman Arogya Mandir (AAM) નું નામ દાખલ કરો."))
        }
        val safePhcName = phcName.trim().take(120)
        return try {
            val firestore = requireFirestore()
            val uid = requireCurrentUid()
            val safeName = displayName.trim().ifEmpty { email.substringBefore("@").ifEmpty { "CHO Admin" } }.take(120)
            val safeEmail = email.trim().ifEmpty { "cho@example.com" }.take(200)
            val baseCentreIdSource = requestedCentreId?.takeIf { it.isNotBlank() } ?: safeCentreName
            val prefix = safeCentreName
                .replace("AAM", "", ignoreCase = true)
                .replace("SC", "", ignoreCase = true)
                .replace(Regex("[^A-Za-z]"), "")
                .uppercase()
                .take(3)
                .ifEmpty { "AAM" }

            var lastError: Exception? = null
            for (attempt in 0..2) {
                val joinCodeRaw = if (attempt == 0) {
                    JoinCodeUtils.generateJoinCode(prefix)
                } else {
                    JoinCodeUtils.generateFallbackJoinCode(prefix)
                }
                val normCode = JoinCodeUtils.normalize(joinCodeRaw)
                val centreId = if (attempt == 0) {
                    JoinCodeUtils.sanitizeCentreId(baseCentreIdSource)
                } else {
                    JoinCodeUtils.sanitizeCentreId(baseCentreIdSource, normCode.takeLast(4))
                }

                try {
                    val batch = firestore.batch()
                    val centreRef = firestore.collection("centres").document(centreId)
                    val codeRef = firestore.collection("join_codes").document(normCode)
                    val userRef = firestore.collection("users").document(uid)

                    val centrePayload = mutableMapOf<String, Any>(
                        "centreId" to centreId,
                        "centreName" to safeCentreName,
                        "joinCode" to normCode,
                        "adminUid" to uid,
                        "isActive" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    if (safePhcName.isNotEmpty()) {
                        centrePayload["phcName"] = safePhcName
                    }

                    batch.set(centreRef, centrePayload)
                    batch.set(
                        codeRef,
                        mapOf(
                            "code" to normCode,
                            "centreId" to centreId,
                            "centreName" to safeCentreName,
                            "adminUid" to uid,
                            "isActive" to true,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.set(
                        userRef,
                        mapOf(
                            "name" to safeName,
                            "email" to safeEmail,
                            "role" to UserRole.ADMIN.value,
                            "centreId" to centreId,
                            "isActive" to true,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                    batch.commit().await()

                    val profile = UserProfile(
                        uid = uid,
                        name = safeName,
                        email = safeEmail,
                        role = UserRole.ADMIN,
                        centreId = centreId,
                        isActive = true,
                        joinCode = normCode,
                        createdAtMillis = System.currentTimeMillis()
                    )
                    val centre = AamCentre(
                        centreId = centreId,
                        centreName = safeCentreName,
                        phcName = safePhcName,
                        joinCode = normCode,
                        adminUid = uid,
                        isActive = true,
                        createdAtMillis = System.currentTimeMillis()
                    )
                    cacheProfile(profile)
                    return Result.success(profile to centre)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    handleFirestoreError(e, OperationType.CREATE, "centres/$centreId")
                }
            }
            Result.failure(lastError ?: IllegalStateException("Could not create AAM centre."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Allows the active CHO (Admin) to edit their AAM centre name and PHC name after setup.
     */
    suspend fun updateCentreProfile(
        centreId: String,
        joinCode: String,
        centreName: String,
        phcName: String
    ): Result<Unit> {
        val safeCentreName = centreName.trim().take(120)
        if (safeCentreName.length < 2) {
            return Result.failure(IllegalArgumentException("AAM નું નામ ઓછામાં ઓછા 2 અક્ષરનું હોવું જોઈએ."))
        }
        val safePhcName = phcName.trim().take(120)
        val normCode = JoinCodeUtils.normalize(joinCode)
        return try {
            val firestore = requireFirestore()
            val batch = firestore.batch()
            val centreRef = firestore.collection("centres").document(centreId)
            val updates = mapOf<String, Any>(
                "centreName" to safeCentreName,
                "phcName" to safePhcName
            )
            batch.update(centreRef, updates)
            if (JoinCodeUtils.isValidNormalized(normCode)) {
                val codeRef = firestore.collection("join_codes").document(normCode)
                batch.update(codeRef, mapOf("centreName" to safeCentreName))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "centres/$centreId")
            Result.failure(e)
        }
    }

    /**
     * Validates a 6-character Centre Join Code via exact lookup (`/join_codes/{code}`) and
     * creates the caller's `/users/{uid}` profile with `role: "anm"`.
     */
    suspend fun joinCentreAsAnm(
        displayName: String,
        email: String,
        rawJoinCode: String
    ): Result<UserProfile> {
        val normCode = JoinCodeUtils.normalize(rawJoinCode)
        if (!JoinCodeUtils.isValidNormalized(normCode)) {
            return Result.failure(IllegalArgumentException("કૃપા કરીને માન્ય 6-અક્ષરનો Join Code દાખલ કરો (દા.ત. AAM-482)."))
        }
        return try {
            val firestore = requireFirestore()
            val uid = requireCurrentUid()
            val codeSnap = firestore.collection("join_codes").document(normCode).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("આ Join Code ($normCode) મળ્યો નથી. CHO પાસેથી સાચો કોડ લો."))
            }
            val isActiveCode = codeSnap.getBoolean("isActive") ?: false
            if (!isActiveCode) {
                return Result.failure(IllegalStateException("આ Join Code હાલ નિષ્ક્રિય (disabled) છે. CHO નો સંપર્ક કરો."))
            }
            val centreId = codeSnap.getString("centreId").orEmpty().trim()
            if (centreId.isEmpty()) {
                return Result.failure(IllegalStateException("Join Code સાથે કોઈ Centre જોડાયેલ નથી."))
            }

            val safeName = displayName.trim().ifEmpty { email.substringBefore("@").ifEmpty { "ANM Staff" } }.take(120)
            val safeEmail = email.trim().ifEmpty { "anm@example.com" }.take(200)

            firestore.collection("users").document(uid).set(
                mapOf(
                    "name" to safeName,
                    "email" to safeEmail,
                    "role" to UserRole.ANM.value,
                    "centreId" to centreId,
                    "isActive" to true,
                    "joinCode" to normCode,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val profile = UserProfile(
                uid = uid,
                name = safeName,
                email = safeEmail,
                role = UserRole.ANM,
                centreId = centreId,
                isActive = true,
                joinCode = normCode,
                createdAtMillis = System.currentTimeMillis()
            )
            cacheProfile(profile)
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    /**
     * Admin-only toggle to enable or disable an ANM account inside the same centre.
     */
    suspend fun setMemberActiveStatus(targetUid: String, active: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            val firestore = requireFirestore()
            val myUid = requireCurrentUid()
            if (targetUid == myUid) {
                return Result.failure(IllegalArgumentException("તમે તમારું પોતાનું Admin એકાઉન્ટ બંધ કરી શકતા નથી."))
            }
            firestore.collection("users").document(targetUid)
                .update(mapOf("isActive" to active))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Admin-only toggle to mark an ANC record as verified or unverified, writing all audit
     * metadata fields and appending an entry to the live activity feed.
     */
    suspend fun setRecordVerified(
        centreId: String,
        recordId: String,
        motherName: String,
        verified: Boolean,
        adminName: String
    ): Result<Unit> {
        val docId = OfflineSyncQueueManager.sanitizeFirestoreDocId(recordId)
        val path = "centres/$centreId/anc_records/$docId"
        return try {
            val firestore = requireFirestore()
            val uid = requireCurrentUid()
            val safeAdmin = adminName.trim().ifEmpty { "CHO Admin" }.take(120)
            firestore.collection("centres")
                .document(centreId)
                .collection("anc_records")
                .document(docId)
                .update(
                    mapOf(
                        "isVerified" to verified,
                        "verifiedByAdmin" to verified,
                        "updatedByUid" to uid,
                        "updatedByName" to safeAdmin,
                        "updatedByRole" to UserRole.ADMIN.value,
                        "lastUpdatedBy" to safeAdmin,
                        "lastUpdatedByRole" to UserRole.ADMIN.value,
                        "lastUpdatedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            val safeMother = motherName.trim().ifEmpty { docId }.take(200)
            val summary = if (verified) {
                "CHO verified entry for $safeMother"
            } else {
                "CHO marked entry pending review for $safeMother"
            }
            appendActivityLogBestEffort(
                firestore = firestore,
                centreId = centreId,
                recordId = docId,
                motherName = safeMother,
                actionSummary = summary,
                actorUid = uid,
                actorName = safeAdmin,
                actorRole = UserRole.ADMIN
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun appendActivityLogBestEffort(
        firestore: FirebaseFirestore,
        centreId: String,
        recordId: String,
        motherName: String,
        actionSummary: String,
        actorUid: String,
        actorName: String,
        actorRole: UserRole
    ) {
        try {
            val now = System.currentTimeMillis()
            val logId = "log_${now}_${java.util.UUID.randomUUID().toString().take(6)}"
            firestore.collection("centres")
                .document(centreId)
                .collection("activity_logs")
                .document(logId)
                .set(
                    mapOf(
                        "centreId" to centreId,
                        "logId" to logId,
                        "recordId" to recordId,
                        "motherName" to motherName.take(200),
                        "actionSummary" to actionSummary.take(280),
                        "actorUid" to actorUid,
                        "actorName" to actorName.take(120),
                        "actorRole" to actorRole.value,
                        "clientTimestamp" to now,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(RBAC_TAG, "Activity log append skipped: ${e.message}")
        }
    }

    private fun DocumentSnapshot.toUserProfile(): UserProfile? {
        val roleRaw = getString("role") ?: return null
        val centreId = getString("centreId") ?: return null
        return UserProfile(
            uid = id,
            name = getString("name").orEmpty(),
            email = getString("email").orEmpty(),
            role = UserRole.fromValue(roleRaw),
            centreId = centreId,
            isActive = getBoolean("isActive") ?: true,
            joinCode = getString("joinCode").orEmpty(),
            createdAtMillis = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L
        )
    }

    private fun DocumentSnapshot.toAamCentre(): AamCentre? {
        val centreId = getString("centreId") ?: id
        val centreName = getString("centreName") ?: return null
        return AamCentre(
            centreId = centreId,
            centreName = centreName,
            phcName = getString("phcName").orEmpty(),
            joinCode = getString("joinCode").orEmpty(),
            adminUid = getString("adminUid").orEmpty(),
            isActive = getBoolean("isActive") ?: true,
            createdAtMillis = getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L
        )
    }

    companion object {
        private const val PREFS_NAME = "anc_shield_rbac_cache_v1"
        private const val KEY_UID = "uid"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_CENTRE_ID = "centre_id"
        private const val KEY_IS_ACTIVE = "is_active"
        private const val KEY_JOIN_CODE = "join_code"
    }
}
