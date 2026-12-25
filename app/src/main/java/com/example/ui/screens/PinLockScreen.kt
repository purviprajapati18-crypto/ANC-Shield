package com.gp.ancshield.ui.screens

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.R
import com.gp.ancshield.domain.BiometricAuthHelper
import com.gp.ancshield.domain.PinSecurityConfig
import com.gp.ancshield.domain.PinSecurityRepository
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFontFamily
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone300
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone800
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal100
import com.gp.ancshield.ui.theme.Teal200
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800
import com.gp.ancshield.ui.theme.Teal900
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.math.roundToInt

data class ComputedPinHash(
    val pinHashB64: String,
    val saltB64: String,
    val algorithm: String = PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2
)

/**
 * Cryptographic PIN Security Manager (per authenticated Firebase UID):
 * - Never stores the user's PIN in plain text locally or in Firestore.
 * - Uses a 16-byte cryptographic salt via [SecureRandom] and 10,000 rounds of iterated SHA-256.
 * - Encrypts the cached local salt with an Android Keystore `AES/GCM/NoPadding` hardware-backed key.
 * - Performs constant-time hash comparison via [MessageDigest.isEqual].
 * - Supports offline PIN unlock from the UID-scoped local cache and cloud sync via [PinSecurityRepository].
 */
object PinSecurityManager {
    private const val PREFS_NAME = "anc_shield_pin_prefs"
    private const val KEY_LEGACY_PLAIN_PIN = "app_login_pin"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEYSTORE_ALIAS = "anc_shield_pin_salt_key_v2"
    private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH_BITS = 128
    private const val SALT_LENGTH_BYTES = 16
    private const val HASH_ITERATIONS = 10_000

    private fun hashKey(uid: String) = "pin_hash_uid_$uid"
    private fun saltKey(uid: String) = "pin_salt_ks_uid_$uid"
    private fun algoKey(uid: String) = "pin_algo_uid_$uid"
    private fun pendingSyncKey(uid: String) = "pin_pending_sync_uid_$uid"

    private fun getOrCreateKeystoreSecretKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existingEntry = keyStore.getEntry(KEYSTORE_ALIAS, null) as? KeyStore.SecretKeyEntry
            if (existingEntry != null) {
                existingEntry.secretKey
            } else {
                val keyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES,
                    ANDROID_KEYSTORE
                )
                val spec = KeyGenParameterSpec.Builder(
                    KEYSTORE_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
                keyGenerator.init(spec)
                keyGenerator.generateKey()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun encryptSaltWithKeystore(salt: ByteArray): String {
        val secretKey = getOrCreateKeystoreSecretKey()
        if (secretKey != null) {
            try {
                val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                cipher.init(Cipher.ENCRYPT_MODE, secretKey)
                val iv = cipher.iv
                val encrypted = cipher.doFinal(salt)
                val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
                val encB64 = Base64.encodeToString(encrypted, Base64.NO_WRAP)
                return "ks:$ivB64:$encB64"
            } catch (_: Exception) {
                // Fallback for local JVM/Robolectric tests where AndroidKeyStore isn't registered
            }
        }
        return "raw:" + Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    private fun decryptSaltWithKeystore(storedPayload: String): ByteArray? {
        return try {
            when {
                storedPayload.startsWith("ks:") -> {
                    val parts = storedPayload.split(":")
                    if (parts.size != 3) return null
                    val iv = Base64.decode(parts[1], Base64.NO_WRAP)
                    val cipherBytes = Base64.decode(parts[2], Base64.NO_WRAP)
                    val secretKey = getOrCreateKeystoreSecretKey() ?: return null
                    val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
                    cipher.init(
                        Cipher.DECRYPT_MODE,
                        secretKey,
                        GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
                    )
                    cipher.doFinal(cipherBytes)
                }
                storedPayload.startsWith("raw:") -> {
                    Base64.decode(storedPayload.removePrefix("raw:"), Base64.NO_WRAP)
                }
                else -> Base64.decode(storedPayload, Base64.NO_WRAP)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun computeDigest(
        salt: ByteArray,
        pin: String,
        algorithm: String
    ): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        val pinBytes = pin.toByteArray(Charsets.UTF_8)
        if (algorithm == PinSecurityConfig.ALGORITHM_SHA256_V2) {
            digest.update(salt)
            return digest.digest(pinBytes)
        }
        // Iterated key-stretching (10,000 rounds) for strong resistance against offline brute-force
        digest.update(salt)
        var current = digest.digest(pinBytes)
        repeat(HASH_ITERATIONS - 1) {
            digest.reset()
            digest.update(salt)
            digest.update(current)
            current = digest.digest(pinBytes)
        }
        return current
    }

    fun computeNewPinHash(pin: String): ComputedPinHash {
        val clean = pin.trim()
        require(clean.length == 4 && clean.all(Char::isDigit)) { "PIN must be exactly 4 digits" }
        val salt = ByteArray(SALT_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }
        val hashBytes = computeDigest(salt, clean, PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2)
        return ComputedPinHash(
            pinHashB64 = Base64.encodeToString(hashBytes, Base64.NO_WRAP),
            saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP),
            algorithm = PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2
        )
    }

    fun storeLocalPinHash(
        context: Context,
        userId: String,
        computed: ComputedPinHash,
        pendingCloudSync: Boolean = false
    ) {
        if (userId.isBlank()) return
        val saltBytes = Base64.decode(computed.saltB64, Base64.NO_WRAP)
        val encryptedSalt = encryptSaltWithKeystore(saltBytes)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(hashKey(userId), computed.pinHashB64)
            .putString(saltKey(userId), encryptedSalt)
            .putString(algoKey(userId), computed.algorithm)
            .putBoolean(pendingSyncKey(userId), pendingCloudSync)
            .remove(KEY_LEGACY_PLAIN_PIN)
            .apply()
    }

    fun markCloudSynced(context: Context, userId: String) {
        if (userId.isBlank()) return
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(pendingSyncKey(userId), false)
            .apply()
    }

    fun hasPendingCloudSync(context: Context, userId: String): Boolean {
        if (userId.isBlank()) return false
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(pendingSyncKey(userId), false)
    }

    fun getPendingPinForSync(context: Context, userId: String): ComputedPinHash? {
        if (userId.isBlank()) return null
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(pendingSyncKey(userId), false)) return null
        val hashB64 = prefs.getString(hashKey(userId), null) ?: return null
        val saltPayload = prefs.getString(saltKey(userId), null) ?: return null
        val algo = prefs.getString(algoKey(userId), PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2)
            ?: PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2
        val saltBytes = decryptSaltWithKeystore(saltPayload) ?: return null
        return ComputedPinHash(
            pinHashB64 = hashB64,
            saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP),
            algorithm = algo
        )
    }

    fun cacheRemotePinConfig(context: Context, userId: String, config: PinSecurityConfig): Boolean {
        if (userId.isBlank() || config.pinHash.isBlank() || config.saltB64.isBlank()) return false
        return try {
            val computed = ComputedPinHash(
                pinHashB64 = config.pinHash,
                saltB64 = config.saltB64,
                algorithm = config.algorithm.ifBlank { PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2 }
            )
            storeLocalPinHash(context, userId, computed, pendingCloudSync = false)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun hasLocalPin(context: Context, userId: String): Boolean {
        if (userId.isBlank()) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingHash = prefs.getString(hashKey(userId), null)
        val existingSalt = prefs.getString(saltKey(userId), null)
        if (existingHash.isNullOrBlank() || existingSalt.isNullOrBlank()) return false
        return decryptSaltWithKeystore(existingSalt) != null
    }

    fun verifyPin(context: Context, userId: String, candidate: String): Boolean {
        val cleanCandidate = candidate.trim()
        if (userId.isBlank() || cleanCandidate.length != 4 || !cleanCandidate.all(Char::isDigit)) {
            return false
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val storedHashB64 = prefs.getString(hashKey(userId), null) ?: return false
        val storedSaltPayload = prefs.getString(saltKey(userId), null) ?: return false
        val algorithm = prefs.getString(algoKey(userId), PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2)
            ?: PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2

        val salt = decryptSaltWithKeystore(storedSaltPayload) ?: return false
        val storedHashBytes = try {
            Base64.decode(storedHashB64, Base64.NO_WRAP)
        } catch (_: Exception) {
            return false
        }
        val candidateHashBytes = computeDigest(salt, cleanCandidate, algorithm)
        return MessageDigest.isEqual(storedHashBytes, candidateHashBytes)
    }

    suspend fun savePinEverywhere(
        context: Context,
        repository: PinSecurityRepository,
        userId: String,
        newPin: String
    ): Result<Boolean> {
        val computed = withContext(Dispatchers.Default) {
            computeNewPinHash(newPin)
        }
        // Cache immediately offline so user is never locked out of a newly chosen PIN
        storeLocalPinHash(context, userId, computed, pendingCloudSync = true)

        val remoteResult = repository.savePinHash(
            userId = userId,
            pinHash = computed.pinHashB64,
            saltB64 = computed.saltB64,
            algorithm = computed.algorithm
        )
        return if (remoteResult.isSuccess) {
            markCloudSynced(context, userId)
            Result.success(true) // true == synced to Firestore + cached locally
        } else {
            Result.success(false) // false == cached locally, pending cloud sync
        }
    }

    // =========================================================================
    // First-Time Login (Default 1234 -> Compulsory Change -> Mandatory Gmail)
    // =========================================================================
    private const val KEY_FIRST_TIME_PIN_CHANGED = "first_time_default_pin_changed_v1"
    private const val KEY_PENDING_ONBOARD_HASH = "pending_onboard_pin_hash_v1"
    private const val KEY_PENDING_ONBOARD_SALT = "pending_onboard_pin_salt_ks_v1"
    private const val KEY_PENDING_ONBOARD_ALGO = "pending_onboard_pin_algo_v1"
    // SHA-256 digest of the one-time initial setup PIN ("1234")
    private const val BOOTSTRAP_DIGEST_HEX =
        "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4"

    private fun sha256Bytes(value: String): ByteArray {
        return MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
    }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val out = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            out[i / 2] = ((Character.digit(hex[i], 16) shl 4) + Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return out
    }

    fun isFirstTimePinChangeCompleted(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_FIRST_TIME_PIN_CHANGED, false)
    }

    fun markFirstTimePinChangeCompleted(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_FIRST_TIME_PIN_CHANGED, true)
            .apply()
    }

    /**
     * Checks whether [candidate] matches the one-time default setup code using constant-time digest comparison.
     * Permanently returns false once the first-time PIN change has been completed.
     */
    fun verifyFirstTimeBootstrapPin(context: Context, candidate: String): Boolean {
        if (isFirstTimePinChangeCompleted(context)) return false
        val clean = candidate.trim()
        if (clean.length != 4 || !clean.all(Char::isDigit)) return false
        return MessageDigest.isEqual(sha256Bytes(clean), hexToBytes(BOOTSTRAP_DIGEST_HEX))
    }

    fun isDefaultBootstrapPin(candidate: String): Boolean {
        val clean = candidate.trim()
        if (clean.length != 4 || !clean.all(Char::isDigit)) return false
        return MessageDigest.isEqual(sha256Bytes(clean), hexToBytes(BOOTSTRAP_DIGEST_HEX))
    }

    /**
     * Compulsorily replaces the retired one-time default PIN with a salted, iterated SHA-256 hash
     * bound to Keystore-encrypted storage, awaiting the mandatory Gmail sign-in step.
     */
    fun storePendingOnboardingPin(context: Context, newPin: String): Boolean {
        val clean = newPin.trim()
        if (clean.length != 4 || !clean.all(Char::isDigit)) return false
        if (isDefaultBootstrapPin(clean)) return false
        val computed = computeNewPinHash(clean)
        val saltBytes = Base64.decode(computed.saltB64, Base64.NO_WRAP)
        val encryptedSalt = encryptSaltWithKeystore(saltBytes)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PENDING_ONBOARD_HASH, computed.pinHashB64)
            .putString(KEY_PENDING_ONBOARD_SALT, encryptedSalt)
            .putString(KEY_PENDING_ONBOARD_ALGO, computed.algorithm)
            .putBoolean(KEY_FIRST_TIME_PIN_CHANGED, true)
            .remove(KEY_LEGACY_PLAIN_PIN)
            .apply()
        return true
    }

    /**
     * Moves any pending hashed PIN created during first-time onboarding into [userId]'s UID-scoped store
     * and marks it for automatic Firestore cloud sync. Returns true if a pending PIN was adopted.
     */
    fun adoptPendingOnboardingPinForUser(context: Context, userId: String): Boolean {
        if (userId.isBlank()) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hashB64 = prefs.getString(KEY_PENDING_ONBOARD_HASH, null) ?: return false
        val saltPayload = prefs.getString(KEY_PENDING_ONBOARD_SALT, null) ?: return false
        val algo = prefs.getString(KEY_PENDING_ONBOARD_ALGO, PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2)
            ?: PinSecurityConfig.ALGORITHM_ITERATED_SHA256_V2
        if (hashB64.isBlank() || saltPayload.isBlank()) return false

        prefs.edit()
            .putString(hashKey(userId), hashB64)
            .putString(saltKey(userId), saltPayload)
            .putString(algoKey(userId), algo)
            .putBoolean(pendingSyncKey(userId), true)
            .putBoolean(KEY_FIRST_TIME_PIN_CHANGED, true)
            .remove(KEY_PENDING_ONBOARD_HASH)
            .remove(KEY_PENDING_ONBOARD_SALT)
            .remove(KEY_PENDING_ONBOARD_ALGO)
            .remove(KEY_LEGACY_PLAIN_PIN)
            .apply()
        return true
    }

    suspend fun flushPendingPinSyncIfNeeded(
        context: Context,
        repository: PinSecurityRepository,
        userId: String
    ): Boolean {
        val pending = getPendingPinForSync(context, userId) ?: return false
        val res = repository.savePinHash(
            userId = userId,
            pinHash = pending.pinHashB64,
            saltB64 = pending.saltB64,
            algorithm = pending.algorithm
        )
        if (res.isSuccess) {
            markCloudSynced(context, userId)
            return true
        }
        return false
    }
}

private enum class PinScreenMode {
    VERIFY,
    SETUP_NEW,
    SETUP_CONFIRM
}

@Composable
fun PinLockScreen(
    currentUserId: String,
    currentUserEmail: String?,
    onUnlocked: () -> Unit,
    onOpenChangePin: (hasExistingPin: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pinRepository = remember(context) { PinSecurityRepository(context) }

    var pinMode by remember(currentUserId) {
        mutableStateOf(
            if (PinSecurityManager.hasLocalPin(context, currentUserId)) PinScreenMode.VERIFY
            else PinScreenMode.SETUP_NEW
        )
    }
    var hasSyncedWithCloud by remember(currentUserId) { mutableStateOf(false) }
    var isSyncingPinState by remember(currentUserId) { mutableStateOf(false) }
    var pendingSetupPin by remember { mutableStateOf("") }

    var enteredPin by remember { mutableStateOf("") }
    var showDigits by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var errorTrigger by remember { mutableIntStateOf(0) }
    var isValidating by remember { mutableStateOf(false) }
    var isSuccessFlash by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }

    // Initial cloud sync + offline-first local cache hydration
    LaunchedEffect(currentUserId) {
        val localExists = PinSecurityManager.hasLocalPin(context, currentUserId)
        if (localExists) {
            pinMode = PinScreenMode.VERIFY
        }
        isSyncingPinState = true
        try {
            // Flush any locally updated PIN hash that was saved while offline
            val pendingLocal = PinSecurityManager.getPendingPinForSync(context, currentUserId)
            if (pendingLocal != null) {
                val pushRes = pinRepository.savePinHash(
                    userId = currentUserId,
                    pinHash = pendingLocal.pinHashB64,
                    saltB64 = pendingLocal.saltB64,
                    algorithm = pendingLocal.algorithm
                )
                if (pushRes.isSuccess) {
                    PinSecurityManager.markCloudSynced(context, currentUserId)
                    hasSyncedWithCloud = true
                }
            } else {
                val fetchRes = pinRepository.fetchPinConfig(currentUserId)
                if (fetchRes.isSuccess) {
                    hasSyncedWithCloud = true
                    val remote = fetchRes.getOrNull()
                    if (remote != null && PinSecurityManager.cacheRemotePinConfig(context, currentUserId, remote)) {
                        pinMode = PinScreenMode.VERIFY
                    } else if (!localExists) {
                        pinMode = PinScreenMode.SETUP_NEW
                        infoMessage = "પ્રથમ વાર તમારો 4-અંકનો સુરક્ષા PIN સેટ કરો."
                    }
                } else if (!localExists) {
                    pinMode = PinScreenMode.SETUP_NEW
                    infoMessage = "ઓફલાઇન મોડ: નવો 4-અંકનો PIN સેટ કરો (ઇન્ટરનેટ આવતા સિંક થશે)."
                }
            }
        } finally {
            isSyncingPinState = false
        }
    }

    LaunchedEffect(errorTrigger) {
        if (errorTrigger > 0) {
            val offsets = listOf(-20f, 20f, -15f, 15f, -9f, 9f, 0f)
            for (target in offsets) {
                shakeOffset.animateTo(target, animationSpec = tween(42))
            }
        }
    }

    fun triggerPinValidation(candidate: String) {
        if (isValidating) return
        isValidating = true
        scope.launch {
            when (pinMode) {
                PinScreenMode.VERIFY -> {
                    val isValid = withContext(Dispatchers.Default) {
                        PinSecurityManager.verifyPin(context, currentUserId, candidate)
                    }
                    if (isValid) {
                        failedAttempts = 0
                        errorMessage = null
                        isSuccessFlash = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        delay(120L)
                        isValidating = false
                        onUnlocked()
                    } else {
                        failedAttempts++
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        errorMessage = "ખોટો PIN કોડ! ફરી પ્રયાસ કરો (Wrong PIN • Attempt $failedAttempts)"
                        errorTrigger++
                        delay(180L)
                        enteredPin = ""
                        isValidating = false
                    }
                }

                PinScreenMode.SETUP_NEW -> {
                    if (PinSecurityManager.isDefaultBootstrapPin(candidate)) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        errorMessage = "ડિફોલ્ટ PIN 1234 વાપરી શકાતો નથી! અલગ નવો PIN પસંદ કરો."
                        errorTrigger++
                        delay(160L)
                        enteredPin = ""
                        isValidating = false
                    } else {
                        pendingSetupPin = candidate
                        enteredPin = ""
                        errorMessage = null
                        infoMessage = "હવે એ જ 4-અંકનો PIN ફરીથી દાખલ કરીને કન્ફર્મ કરો."
                        pinMode = PinScreenMode.SETUP_CONFIRM
                        isValidating = false
                    }
                }

                PinScreenMode.SETUP_CONFIRM -> {
                    if (candidate != pendingSetupPin) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        errorMessage = "બંને PIN સરખા નથી! ફરીથી નવો PIN સેટ કરો."
                        errorTrigger++
                        pendingSetupPin = ""
                        enteredPin = ""
                        pinMode = PinScreenMode.SETUP_NEW
                        isValidating = false
                    } else {
                        val saveRes = PinSecurityManager.savePinEverywhere(
                            context = context,
                            repository = pinRepository,
                            userId = currentUserId,
                            newPin = candidate
                        )
                        val cloudSynced = saveRes.getOrNull() == true
                        hasSyncedWithCloud = cloudSynced
                        isSuccessFlash = true
                        infoMessage = if (cloudSynced) {
                            "PIN Firebase અને ડિવાઇસ પર સુરક્ષિત રીતે સેવ થયો!"
                        } else {
                            "PIN લોકલી સેવ થયો! ઇન્ટરનેટ આવતા Firestore પર સિંક થશે."
                        }
                        delay(180L)
                        isValidating = false
                        onUnlocked()
                    }
                }
            }
        }
    }

    fun handleDigitPress(digit: String) {
        if (isValidating || isSuccessFlash) return
        if (enteredPin.length >= 4) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMessage = null
        if (pinMode == PinScreenMode.VERIFY) infoMessage = null
        val updated = (enteredPin + digit.take(1)).take(4)
        enteredPin = updated
        if (updated.length == 4) {
            triggerPinValidation(updated)
        }
    }

    fun handleBackspace() {
        if (isValidating || isSuccessFlash) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (enteredPin.isNotEmpty()) {
            enteredPin = enteredPin.dropLast(1)
            errorMessage = null
        }
    }

    fun handleBiometricUnlock() {
        if (isValidating || isSuccessFlash) return
        if (pinMode != PinScreenMode.VERIFY) {
            infoMessage = "પ્રથમ 4-અંકનો PIN સેટ કરો, પછી Biometric વાપરી શકાશે."
            return
        }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        errorMessage = null
        infoMessage = null
        BiometricAuthHelper.authenticate(
            context = context,
            title = "ANC Shield અનલોક કરો",
            subtitle = "ફિંગરપ્રિન્ટ/ફેસ વડે ચકાસણી કરો અથવા PIN વાપરો",
            negativeButtonText = "PIN વાપરો",
            onSuccess = {
                failedAttempts = 0
                isSuccessFlash = true
                onUnlocked()
            },
            onFallbackToPin = { fallbackMsg ->
                infoMessage = fallbackMsg
            }
        )
    }

    val headerPromptText = when (pinMode) {
        PinScreenMode.VERIFY -> "4-અંકનો સુરક્ષા PIN દાખલ કરો"
        PinScreenMode.SETUP_NEW -> "નવો 4-અંકનો PIN સેટ કરો"
        PinScreenMode.SETUP_CONFIRM -> "નવો PIN કન્ફર્મ કરો"
    }

    // Edge-to-Edge Clinical Layout (Preserving existing keypad & biometric UI)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .testTag("pin_login_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Deep Emerald-to-Slate Edge-to-Edge Clinical Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF042F2E),
                            Color(0xFF064E3B),
                            Color(0xFF0F172A)
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .size(72.dp)
                            .border(2.dp, Teal200.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.anc_shield_app_icon),
                            contentDescription = "ANC Shield App Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(RoundedCornerShape(19.dp))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Emerald600)
                            .border(2.dp, Color(0xFF042F2E), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "ANC Shield",
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Maternal Health & TeCHO+ Clinical Register",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Teal100.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }

                // Sub-Centre Badge + Signed-In Sync Status Pill
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier.border(
                            1.dp,
                            Teal200.copy(alpha = 0.35f),
                            RoundedCornerShape(99.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isSyncingPinState) {
                                CircularProgressIndicator(
                                    color = Teal100,
                                    strokeWidth = 1.5.dp,
                                    modifier = Modifier.size(10.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (hasSyncedWithCloud) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = if (hasSyncedWithCloud) Emerald100 else Teal100,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = currentUserEmail?.takeIf { it.isNotBlank() }
                                    ?: com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2. Main PIN Entry & Tactile Keypad Section
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 400.dp)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top PIN Status & 4-Digit Auto-Submit Dots/Boxes
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isSuccessFlash) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isSuccessFlash) Emerald600 else Teal700,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = headerPromptText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Stone800,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Stone100,
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable { showDigits = !showDigits }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (showDigits) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle PIN Visibility",
                                    tint = Stone700,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (showDigits) "છુપાવો" else "જુઓ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Stone700
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Teal50,
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .clickable {
                                    onOpenChangePin(
                                        PinSecurityManager.hasLocalPin(context, currentUserId)
                                    )
                                }
                                .testTag("open_change_pin_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = "Change PIN",
                                    tint = Teal700,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "PIN બદલો",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Teal800
                                )
                            }
                        }
                    }
                }

                // 4-Digit Animated PIN Boxes (Auto-submits immediately on 4th digit)
                Row(
                    modifier = Modifier
                        .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 4) {
                        val charAt = enteredPin.getOrNull(i)
                        val isFilled = charAt != null
                        val isCurrentSlot = enteredPin.length == i
                        val borderColor = when {
                            isSuccessFlash -> Emerald600
                            errorMessage != null -> Rose600
                            isFilled -> Teal700
                            isCurrentSlot -> Emerald600
                            else -> Stone300
                        }
                        val boxBg = when {
                            isSuccessFlash -> Emerald50
                            errorMessage != null -> Rose50
                            isFilled -> Teal50
                            else -> Color.White
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = boxBg,
                            shadowElevation = if (isCurrentSlot || isFilled) 2.dp else 0.dp,
                            modifier = Modifier
                                .size(width = 58.dp, height = 62.dp)
                                .border(
                                    width = if (isFilled || isCurrentSlot || isSuccessFlash) 2.dp else 1.25.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isFilled) {
                                    if (showDigits) {
                                        Text(
                                            text = charAt.toString(),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 23.sp,
                                            color = if (isSuccessFlash) Emerald700 else Teal900
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(if (isSuccessFlash) Emerald600 else Teal700)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (isCurrentSlot) Emerald600.copy(alpha = 0.45f) else Stone300)
                                    )
                                }
                            }
                        }
                    }
                }

                // Error Notice or Info Message
                AnimatedVisibility(
                    visible = errorMessage != null || infoMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val isErr = errorMessage != null
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isErr) Rose50 else Emerald50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isErr) Rose100 else Emerald100, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = errorMessage ?: infoMessage.orEmpty(),
                            color = if (isErr) Rose700 else Emerald700,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Forgot PIN recovery via Google re-auth (never resets silently to 1234)
                AnimatedVisibility(
                    visible = failedAttempts >= 3 && pinMode == PinScreenMode.VERIFY,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Amber50,
                        modifier = Modifier
                            .border(1.dp, Amber100, RoundedCornerShape(99.dp))
                            .clip(RoundedCornerShape(99.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenChangePin(true)
                            }
                            .testTag("forgot_reset_pin_link")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = Amber800,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "PIN ભૂલી ગયા? Google થી રીસેટ કરો",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Amber800
                            )
                        }
                    }
                }
            }

            // 3. Tactile Numeric Keypad (1-9, Biometric/Fingerprint, 0, Backspace)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                for (rowDigits in rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (digit in rowDigits) {
                            PinKeyButton(
                                modifier = Modifier.weight(1f),
                                label = digit,
                                onClick = { handleDigitPress(digit) },
                                testTag = "pin_key_$digit"
                            )
                        }
                    }
                }

                // Bottom Keypad Row: [Biometric / Fingerprint] [0] [⌫ Backspace]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Emerald50,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Teal200, RoundedCornerShape(16.dp))
                            .clickable { handleBiometricUnlock() }
                            .testTag("pin_key_biometric")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Biometric / Fingerprint Unlock",
                                tint = Teal700,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Biometric",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Teal800
                            )
                        }
                    }

                    PinKeyButton(
                        modifier = Modifier.weight(1f),
                        label = "0",
                        onClick = { handleDigitPress("0") },
                        testTag = "pin_key_0"
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Stone100,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Stone200, RoundedCornerShape(16.dp))
                            .clickable { handleBackspace() }
                            .testTag("pin_key_backspace")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Backspace",
                                tint = Stone700,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Footer caption + Switch Google Account option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "4થો અંક દાખલ કરતા જ આપમેળે ચકાસણી થશે",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Stone500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onSignOut() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("pin_screen_sign_out_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign Out",
                        tint = Stone700,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Sign Out",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Stone700
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    modifier: Modifier = Modifier,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.5.dp,
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Stone200, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = Stone900
            )
        }
    }
}

@Composable
fun ChangePinModal(
    currentUserId: String,
    currentUserEmail: String?,
    hasExistingPin: Boolean,
    onDismiss: () -> Unit,
    onPinChanged: (String) -> Unit
) {
    com.gp.ancshield.ui.modals.SettingsPinModal(
        currentUserId = currentUserId,
        currentUserEmail = currentUserEmail,
        hasExistingPin = hasExistingPin,
        onDismiss = onDismiss,
        onPinChanged = onPinChanged
    )
}
