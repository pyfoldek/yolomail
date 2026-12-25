package org.pyfold.yolomail.core

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Everything YoloMail adds on top of the regular settings.
 *
 * Before [init] runs (e.g. in unit tests of other modules) every property returns its default value.
 */
object YoloPrefs {
    private var prefs: SharedPreferences? = null

    @JvmStatic
    fun init(context: Context) {
        prefs = context.getSharedPreferences("yolo", Context.MODE_PRIVATE)
    }

    // Appearance
    /** The Material look from before the outlines. */
    var material: Boolean by flag("material", false)
    var accent: YoloAccent
        get() = YoloAccent.entries.firstOrNull { it.name == string("accent") } ?: YoloAccent.Violet
        set(value) = put("accent", value.name)
    var pureBlack: Boolean by flag("pure_black", false)
    var squareAvatars: Boolean by flag("square_avatars", false)
    var showBottomBar: Boolean by flag("bottom_bar", true)
    var showFilters: Boolean by flag("filters", true)

    /** Multiplies every corner radius of the interface. */
    var cornerScale: Float
        get() = (prefs?.getFloat("corner", 1f) ?: 1f).coerceIn(0.3f, 1.5f)
        set(value) = edit { putFloat("corner", value) }

    /** Multiplies the system font size inside the app. */
    var textScale: Float
        get() = (prefs?.getFloat("text", 1f) ?: 1f).coerceIn(0.85f, 1.3f)
        set(value) = edit { putFloat("text", value) }

    // Privacy
    var blockTrackers: Boolean by flag("block_trackers", true)
    var cleanLinks: Boolean by flag("clean_links", true)
    var alwaysConfirmLinks: Boolean by flag("confirm_links", false)
    var hideScreen: Boolean by flag("hide_screen", false)
    var hideNotificationText: Boolean by flag("hide_notification_text", false)
    var appLock: Boolean by flag("app_lock", false)

    /** Seconds in the background after which the app locks again. */
    var lockDelay: Int
        get() = prefs?.getInt("lock_delay", DEFAULT_LOCK_DELAY) ?: DEFAULT_LOCK_DELAY
        set(value) = edit { putInt("lock_delay", value) }

    // Mail
    var findCodes: Boolean by flag("find_codes", true)

    /** Seconds a sent message waits in the outbox so it can be taken back. 0 turns this off. */
    @JvmStatic
    var undoSeconds: Int
        get() = prefs?.getInt("undo_seconds", DEFAULT_UNDO_SECONDS) ?: 0
        set(value) = edit { putInt("undo_seconds", value) }

    // Statistics, kept on the device only
    val trackersBlocked: Int
        get() = prefs?.getInt("trackers_blocked", 0) ?: 0

    fun addBlockedTrackers(count: Int) {
        if (count > 0) edit { putInt("trackers_blocked", trackersBlocked + count) }
    }

    /** Changes whenever a visible activity has to be rebuilt to show the current appearance. */
    val look: String
        get() = "$material|$accent|$pureBlack|$squareAvatars|$showBottomBar|$showFilters|$cornerScale|$textScale|$hideScreen|$appLock"

    private fun string(key: String) = prefs?.getString(key, null)
    private fun put(key: String, value: String) = edit { putString(key, value) }
    private fun edit(block: SharedPreferences.Editor.() -> Unit) {
        prefs?.edit(action = block)
    }

    private fun flag(key: String, default: Boolean) = Flag(key, default)

    private class Flag(private val key: String, private val default: Boolean) {
        operator fun getValue(owner: YoloPrefs, property: kotlin.reflect.KProperty<*>): Boolean =
            owner.prefs?.getBoolean(key, default) ?: default

        operator fun setValue(owner: YoloPrefs, property: kotlin.reflect.KProperty<*>, value: Boolean) {
            owner.edit { putBoolean(key, value) }
        }
    }

    private const val DEFAULT_UNDO_SECONDS = 7

    // Long enough to pick an attachment in another app without having to unlock again.
    private const val DEFAULT_LOCK_DELAY = 30
}
