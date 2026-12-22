package org.pyfold.yolomail.core

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Keeps freshly sent messages in the outbox for a few seconds.
 *
 * The state lives in memory on purpose: if the process dies the message is simply sent with the next sync.
 */
object UndoSend {
    data class Held(val accountId: String, val folderId: Long, val messageId: Long, val uid: String, val until: Long)

    private val held = mutableMapOf<Pair<String, Long>, Held>()
    private val takenBack = mutableSetOf<Pair<String, Long>>()
    private val mutableLatest = MutableStateFlow<Held?>(null)

    /** The most recently sent message that can still be taken back. */
    val latest: StateFlow<Held?> = mutableLatest

    @JvmStatic
    @Synchronized
    fun hold(accountId: String, folderId: Long, messageId: Long, uid: String, seconds: Int) {
        val item = Held(accountId, folderId, messageId, uid, SystemClock.elapsedRealtime() + seconds * MILLIS)
        held[accountId to messageId] = item
        mutableLatest.value = item
    }

    /** Database IDs can be reused, so an old decision must not apply to a new message. */
    @JvmStatic
    @Synchronized
    fun forget(accountId: String, messageId: Long) {
        held.remove(accountId to messageId)
        takenBack.remove(accountId to messageId)
    }

    /** Called right before a message is sent. Once this returns `true` the message can't be taken back any more. */
    @JvmStatic
    @Synchronized
    fun maySend(accountId: String, messageId: Long): Boolean {
        val key = accountId to messageId
        if (key in takenBack) return false
        val item = held[key] ?: return true
        if (SystemClock.elapsedRealtime() < item.until) return false
        held.remove(key)
        if (mutableLatest.value == item) mutableLatest.value = null
        return true
    }

    /** Returns `false` if it is too late. */
    @Synchronized
    fun takeBack(item: Held): Boolean {
        val key = item.accountId to item.messageId
        if (held.remove(key) == null) return false
        takenBack += key
        if (mutableLatest.value == item) mutableLatest.value = null
        return true
    }

    private const val MILLIS = 1000L
}
