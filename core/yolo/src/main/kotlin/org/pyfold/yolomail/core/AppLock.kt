package org.pyfold.yolomail.core

import android.os.SystemClock

/** Decides when the app has to ask for a fingerprint, face or screen lock. All calls come from the main thread. */
object AppLock {
    private var unlocked = false
    private var visibleActivities = 0
    private var hiddenSince = 0L

    val isLocked: Boolean
        get() = YoloPrefs.appLock && !unlocked

    fun onActivityStarted() {
        if (visibleActivities++ == 0 && SystemClock.elapsedRealtime() - hiddenSince >= YoloPrefs.lockDelay * MILLIS) {
            unlocked = false
        }
    }

    fun onActivityStopped(isChangingConfigurations: Boolean) {
        visibleActivities = (visibleActivities - 1).coerceAtLeast(0)
        // While an activity is being recreated the app never really leaves the screen.
        hiddenSince = if (isChangingConfigurations) Long.MAX_VALUE else SystemClock.elapsedRealtime()
    }

    fun unlock() {
        unlocked = true
    }

    private const val MILLIS = 1000L
}
