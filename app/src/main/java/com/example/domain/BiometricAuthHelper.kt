package com.gp.ancshield.domain

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat

sealed class BiometricAvailability {
    data object Available : BiometricAvailability()
    data class NotEnrolled(val message: String) : BiometricAvailability()
    data class Unavailable(val message: String) : BiometricAvailability()
}

object BiometricAuthHelper {

    fun checkAvailability(context: Context): BiometricAvailability {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                val manager = context.getSystemService(BiometricManager::class.java)
                    ?: return BiometricAvailability.Unavailable(
                        "આ ઉપકરણ પર Biometric સેવા ઉપલબ્ધ નથી. કૃપા કરીને 4-અંકનો PIN વાપરો."
                    )
                val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
                when (manager.canAuthenticate(authenticators)) {
                    BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
                    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled(
                        "ફિંગરપ્રિન્ટ/ફેસ અનલોક સેટ નથી. Settings માં ઉમેરો અથવા PIN વાપરો."
                    )
                    BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.Unavailable(
                        "આ ડિવાઇસમાં Biometric હાર્ડવેર ઉપલબ્ધ નથી. કૃપા કરીને PIN વાપરો."
                    )
                    BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricAvailability.Unavailable(
                        "Biometric સેન્સર હાલમાં વ્યસ્ત છે. કૃપા કરીને PIN વાપરો."
                    )
                    else -> BiometricAvailability.Unavailable(
                        "Biometric અનલોક ઉપલબ્ધ નથી. કૃપા કરીને 4-અંકનો PIN વાપરો."
                    )
                }
            }

            Build.VERSION.SDK_INT == Build.VERSION_CODES.Q -> {
                val manager = context.getSystemService(BiometricManager::class.java)
                    ?: return BiometricAvailability.Unavailable(
                        "આ ઉપકરણ પર Biometric સેવા ઉપલબ્ધ નથી. કૃપા કરીને PIN વાપરો."
                    )
                @Suppress("DEPRECATION")
                when (manager.canAuthenticate()) {
                    BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
                    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled(
                        "ફિંગરપ્રિન્ટ/ફેસ અનલોક સેટ નથી. Settings માં ઉમેરો અથવા PIN વાપરો."
                    )
                    else -> BiometricAvailability.Unavailable(
                        "Biometric અનલોક ઉપલબ્ધ નથી. કૃપા કરીને 4-અંકનો PIN વાપરો."
                    )
                }
            }

            Build.VERSION.SDK_INT == Build.VERSION_CODES.P -> {
                val hasFp = context.packageManager.hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
                if (hasFp) {
                    BiometricAvailability.Available
                } else {
                    BiometricAvailability.Unavailable(
                        "આ ડિવાઇસમાં ફિંગરપ્રિન્ટ સેન્સર નથી. કૃપા કરીને PIN વાપરો."
                    )
                }
            }

            else -> BiometricAvailability.Unavailable(
                "Biometric અનલોક માટે Android 9+ જરૂરી છે. કૃપા કરીને 4-અંકનો PIN વાપરો."
            )
        }
    }

    /**
     * Launches the native OS BiometricPrompt when available. Never bypasses authentication;
     * falls back cleanly to PIN with a user-facing message on unavailability, cancellation, or error.
     */
    fun authenticate(
        context: Context,
        title: String = "ANC Shield અનલોક કરો",
        subtitle: String = "Biometric દ્વારા ચકાસણી કરો અથવા PIN વાપરો",
        negativeButtonText: String = "PIN વાપરો",
        onSuccess: () -> Unit,
        onFallbackToPin: (String) -> Unit
    ) {
        when (val status = checkAvailability(context)) {
            is BiometricAvailability.NotEnrolled -> {
                onFallbackToPin(status.message)
                return
            }
            is BiometricAvailability.Unavailable -> {
                onFallbackToPin(status.message)
                return
            }
            BiometricAvailability.Available -> Unit
        }

        val activity = context.findActivity() ?: run {
            onFallbackToPin("Biometric શરૂ થઈ શક્યું નહીં. કૃપા કરીને 4-અંકનો PIN વાપરો.")
            return
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            onFallbackToPin("Biometric અનલોક માટે Android 9+ જરૂરી છે. કૃપા કરીને PIN વાપરો.")
            return
        }

        try {
            val executor = ContextCompat.getMainExecutor(activity)
            val cancellationSignal = CancellationSignal()
            val prompt = BiometricPrompt.Builder(activity)
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButton(negativeButtonText, executor) { _, _ ->
                    onFallbackToPin("Biometric રદ થયું. કૃપા કરીને 4-અંકનો PIN દાખલ કરો.")
                }
                .build()

            prompt.authenticate(
                cancellationSignal,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                        val msg = when (errorCode) {
                            BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED,
                            BiometricPrompt.BIOMETRIC_ERROR_CANCELED ->
                                "Biometric રદ થયું. કૃપા કરીને 4-અંકનો PIN દાખલ કરો."
                            BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS ->
                                "ફિંગરપ્રિન્ટ/ફેસ સેટ નથી. કૃપા કરીને 4-અંકનો PIN દાખલ કરો."
                            BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT,
                            BiometricPrompt.BIOMETRIC_ERROR_LOCKOUT_PERMANENT ->
                                "વધુ પ્રયાસોથી Biometric લોક થયું છે. કૃપા કરીને 4-અંકનો PIN વાપરો."
                            else ->
                                errString?.toString()?.takeIf { it.isNotBlank() }
                                    ?.let { "$it • કૃપા કરીને PIN વાપરો." }
                                    ?: "Biometric ઉપલબ્ધ નથી. કૃપા કરીને 4-અંકનો PIN વાપરો."
                        }
                        onFallbackToPin(msg)
                    }

                    override fun onAuthenticationFailed() {
                        // System prompt keeps listening and shows mismatch feedback automatically.
                    }
                }
            )
        } catch (_: Exception) {
            onFallbackToPin("આ ડિવાઇસ પર Biometric ઉપલબ્ધ નથી. કૃપા કરીને 4-અંકનો PIN વાપરો.")
        }
    }
}
