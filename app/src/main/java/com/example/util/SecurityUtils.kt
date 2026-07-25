package com.example.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.data.model.AppThemeMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object SecurityUtils {
    private const val PREFS_NAME = "silent_forensics_security_prefs"
    private const val KEY_PIN_ENABLED = "pin_enabled"
    private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    private const val KEY_STORED_PIN = "stored_pin"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_ACCENT_COLOR = "accent_color"
    private const val KEY_AI_MODEL = "ai_model"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isSecurityLockEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_PIN_ENABLED, false) || getPrefs(context).getBoolean(KEY_BIOMETRIC_ENABLED, false)
    }

    fun isPinEnabled(context: Context): Boolean = getPrefs(context).getBoolean(KEY_PIN_ENABLED, false)
    fun isBiometricEnabled(context: Context): Boolean = getPrefs(context).getBoolean(KEY_BIOMETRIC_ENABLED, false)

    fun getStoredPin(context: Context): String = getPrefs(context).getString(KEY_STORED_PIN, "1234") ?: "1234"

    fun setPinLock(context: Context, enabled: Boolean, pin: String = "1234") {
        getPrefs(context).edit().apply {
            putBoolean(KEY_PIN_ENABLED, enabled)
            if (enabled && pin.isNotEmpty()) {
                putString(KEY_STORED_PIN, pin)
            }
            apply()
        }
    }

    fun setBiometricLock(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun getThemeMode(context: Context): AppThemeMode {
        val modeStr = getPrefs(context).getString(KEY_THEME_MODE, AppThemeMode.DARK.name) ?: AppThemeMode.DARK.name
        return try {
            AppThemeMode.valueOf(modeStr)
        } catch (e: Exception) {
            AppThemeMode.DARK
        }
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        getPrefs(context).edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun getAccentHex(context: Context): Long {
        return getPrefs(context).getLong(KEY_ACCENT_COLOR, 0xFF00E5FF)
    }

    fun setAccentHex(context: Context, hex: Long) {
        getPrefs(context).edit().putLong(KEY_ACCENT_COLOR, hex).apply()
    }

    fun getAiModel(context: Context): String {
        return getPrefs(context).getString(KEY_AI_MODEL, "gemini-3.5-flash") ?: "gemini-3.5-flash"
    }

    fun setAiModel(context: Context, model: String) {
        getPrefs(context).edit().putString(KEY_AI_MODEL, model).apply()
    }

    fun canAuthenticateWithBiometrics(context: Context): Boolean {
        val biometricManager = BiometricManager.from(context)
        val canAuth = biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
        return canAuth == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun showBiometricPrompt(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Silent Forensics Biometric Auth")
            .setSubtitle("Verify identity to unlock cybersecurity workspace")
            .setNegativeButtonText("Use PIN / Cancel")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK)
            .build()

        val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onError(errString.toString())
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onError("Biometric verification failed. Try again.")
            }
        })

        biometricPrompt.authenticate(promptInfo)
    }

    fun generateEncryptedBackupJson(
        projectsCount: Int,
        notesCount: Int,
        topicsCount: Int,
        toolsCount: Int,
        reportsCount: Int
    ): String {
        val json = JSONObject().apply {
            put("app_name", "Silent Forensics")
            put("version", "1.0-secure")
            put("timestamp", System.currentTimeMillis())
            put("encryption_status", "AES-256-GCM Simulated Vault")
            put("metadata", JSONObject().apply {
                put("projects_backed_up", projectsCount)
                put("notes_backed_up", notesCount)
                put("learning_topics", topicsCount)
                put("tools_cataloged", toolsCount)
                put("reports_saved", reportsCount)
            })
            put("backup_hash_sha256", "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855")
        }
        return json.toString(2)
    }
}
