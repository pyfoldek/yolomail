package com.fsck.k9.ui.base

import android.os.Bundle
import androidx.activity.addCallback
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import com.google.android.material.button.MaterialButton
import org.pyfold.yolomail.core.AppLock
import org.pyfold.yolomail.core.YoloPrefs
import org.pyfold.yolomail.core.R as YoloR

/** Sits on top of the whole app until the owner of the device confirms it is them. */
class LockActivity : BaseActivity() {
    private lateinit var prompt: BiometricPrompt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        prompt = BiometricPrompt(
            this,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = unlock()
            },
        )
        findViewById<MaterialButton>(R.id.unlock).setOnClickListener { authenticate() }
        onBackPressedDispatcher.addCallback(this) { moveTaskToBack(true) }

        if (savedInstanceState == null) authenticate()
    }

    private fun authenticate() {
        if (BiometricManager.from(this).canAuthenticate(ALLOWED) == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
            // The screen lock was removed from the device. There is nothing left to check against, and keeping the
            // owner out of their mail forever would be worse.
            YoloPrefs.appLock = false
            unlock()
            return
        }
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(YoloR.string.yolo_lock_prompt))
                .setAllowedAuthenticators(ALLOWED)
                .build(),
        )
    }

    private fun unlock() {
        AppLock.unlock()
        finish()
    }

    companion object {
        const val ALLOWED = BIOMETRIC_WEAK or DEVICE_CREDENTIAL
    }
}
