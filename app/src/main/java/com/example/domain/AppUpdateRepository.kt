package com.gp.ancshield.domain

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import com.gp.ancshield.R
import com.gp.ancshield.config.AppConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.net.URI

private const val UPDATE_TAG = "AppUpdateRepository"

/**
 * Firestore document schema stored at `app_config/anc_shield_latest`.
 */
@Keep
@IgnoreExtraProperties
data class AppUpdateConfig(
    val versionName: String = "",
    val versionCode: Int = 0,
    val apkUrl: String = "",
    val releaseNotes: String = "",
    @get:PropertyName("isMandatory")
    @PropertyName("isMandatory")
    val isMandatory: Boolean = false,
    @ServerTimestamp
    val publishedAt: Timestamp? = null,
    val publishedBy: String = ""
)

object AppUpdateHelper {
    private val VERSION_NAME_REGEX = Regex("^[0-9]+(\\.[0-9]+){0,3}(-[a-zA-Z0-9._-]+)?$")

    fun isNewerVersionAvailable(
        remote: AppUpdateConfig?,
        currentVersionCode: Int = AppConfig.CURRENT_VERSION_CODE
    ): Boolean {
        if (remote == null) return false
        return remote.versionCode > currentVersionCode &&
            remote.versionName.isNotBlank() &&
            isValidApkUrl(remote.apkUrl)
    }

    /**
     * Validates that an APK download link is a safe, well-formed HTTPS URL
     * before persisting to Firestore or launching an external browser Intent.
     */
    fun isValidApkUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.length < 10 || trimmed.length > 1000) return false
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        return try {
            val uri = URI(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun isValidVersionName(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.isNotEmpty() && trimmed.length <= 32 && VERSION_NAME_REGEX.matches(trimmed)
    }

    fun validateBroadcastDraft(
        versionName: String,
        versionCodeInput: String,
        apkUrl: String,
        releaseNotes: String,
        currentVersionCode: Int = AppConfig.CURRENT_VERSION_CODE
    ): String? {
        val cleanName = versionName.trim()
        if (!isValidVersionName(cleanName)) {
            return "Enter a valid version name (e.g., 2.1.0)."
        }
        val parsedCode = versionCodeInput.trim().toIntOrNull()
            ?: return "Version code must be a whole number (e.g., 210)."
        if (parsedCode <= currentVersionCode) {
            return "Version code must be greater than current ($currentVersionCode)."
        }
        if (parsedCode > 999999) {
            return "Version code must be less than 1,000,000."
        }
        if (!isValidApkUrl(apkUrl)) {
            return "Enter a direct HTTPS APK download link (https://...)."
        }
        if (releaseNotes.trim().length > 2000) {
            return "Release notes must be 2,000 characters or fewer."
        }
        return null
    }

    fun parseReleaseNotesBullets(raw: String): List<String> {
        return raw.lines()
            .map { it.trim().removePrefix("•").removePrefix("-").removePrefix("*").trim() }
            .filter { it.isNotEmpty() }
    }

    /**
     * Opens the APK download URL in the system browser / downloader so Android
     * performs a clean in-place upgrade without clearing app data, PINs, or proof photos.
     */
    fun openApkDownloadUrl(context: Context, rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!isValidApkUrl(trimmed)) return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addCategory(Intent.CATEGORY_BROWSABLE)
            }
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            Log.w(UPDATE_TAG, "No browser/downloader available for APK URL: ${e.message}")
            false
        } catch (e: Exception) {
            Log.w(UPDATE_TAG, "Failed to open APK download URL: ${e.message}")
            false
        }
    }

    fun fromDocumentSnapshot(snapshot: DocumentSnapshot): AppUpdateConfig? {
        if (!snapshot.exists()) return null
        val versionName = snapshot.getString("versionName")?.trim().orEmpty()
        val versionCode = (snapshot.get("versionCode") as? Number)?.toInt() ?: 0
        val apkUrl = snapshot.getString("apkUrl")?.trim().orEmpty()
        val releaseNotes = snapshot.getString("releaseNotes")?.trim().orEmpty()
        val isMandatory = snapshot.getBoolean("isMandatory") == true
        val publishedAt = snapshot.getTimestamp(
            "publishedAt",
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        )
        val publishedBy = snapshot.getString("publishedBy")?.trim().orEmpty()
        return AppUpdateConfig(
            versionName = versionName,
            versionCode = versionCode,
            apkUrl = apkUrl,
            releaseNotes = releaseNotes,
            isMandatory = isMandatory,
            publishedAt = publishedAt,
            publishedBy = publishedBy
        )
    }
}

/**
 * Firestore repository managing real-time APK update discovery and CHO/Admin broadcasts
 * on `app_config/anc_shield_latest`.
 */
class AppUpdateRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun updateDocRef() =
        db.collection(AppConfig.FIRESTORE_UPDATE_COLLECTION)
            .document(AppConfig.FIRESTORE_UPDATE_DOCUMENT)

    /**
     * Subscribes to `app_config/anc_shield_latest` in real time.
     * Silently suppresses offline/transient network errors so users never see error popups.
     */
    fun observeLatestUpdate(): Flow<AppUpdateConfig?> =
        updateDocRef()
            .snapshots()
            .map { snapshot -> AppUpdateHelper.fromDocumentSnapshot(snapshot) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(UPDATE_TAG, "Silent update listener failure (offline or unavailable): ${error.message}")
            }

    /**
     * Fetches `app_config/anc_shield_latest` on demand for the manual "Check for Updates" button.
     */
    suspend fun fetchLatestUpdate(): Result<AppUpdateConfig?> {
        return try {
            val snapshot = updateDocRef().get().await()
            Result.success(AppUpdateHelper.fromDocumentSnapshot(snapshot))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, AppConfig.FIRESTORE_UPDATE_PATH)
            Result.failure(e)
        }
    }

    /**
     * Broadcasts a new APK release to all installed ANC Shield clients.
     * Restricted by Firestore security rules to active CHO/Admin accounts only.
     */
    suspend fun broadcastUpdate(
        versionName: String,
        versionCode: Int,
        apkUrl: String,
        releaseNotes: String,
        isMandatory: Boolean,
        publishedBy: String
    ): Result<Unit> {
        val currentUid = auth.currentUser?.uid
        if (currentUid.isNullOrBlank()) {
            return Result.failure(IllegalStateException("Please sign in as CHO Admin before broadcasting an update."))
        }
        val cleanName = versionName.trim()
        val cleanUrl = apkUrl.trim()
        val cleanNotes = releaseNotes.trim().ifBlank { "Bug fixes, stability and performance improvements." }
        val cleanPublisher = publishedBy.trim().ifBlank { "CHO Admin" }.take(120)

        if (!AppUpdateHelper.isValidVersionName(cleanName)) {
            return Result.failure(IllegalArgumentException("Invalid version name. Example: 2.1.0"))
        }
        if (versionCode < 1 || versionCode > 999999) {
            return Result.failure(IllegalArgumentException("Version code must be between 1 and 999999."))
        }
        if (!AppUpdateHelper.isValidApkUrl(cleanUrl)) {
            return Result.failure(IllegalArgumentException("Direct APK URL must be a valid https:// link."))
        }
        if (cleanNotes.length > 2000) {
            return Result.failure(IllegalArgumentException("Release notes must be 2000 characters or fewer."))
        }

        val payload = hashMapOf<String, Any>(
            "versionName" to cleanName,
            "versionCode" to versionCode,
            "apkUrl" to cleanUrl,
            "releaseNotes" to cleanNotes,
            "isMandatory" to isMandatory,
            "publishedAt" to FieldValue.serverTimestamp(),
            "publishedBy" to cleanPublisher
        )

        return try {
            updateDocRef().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, AppConfig.FIRESTORE_UPDATE_PATH)
            Result.failure(e)
        }
    }
}
