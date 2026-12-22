package com.fsck.k9.ui.yolo

import android.os.SystemClock
import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import app.k9mail.legacy.message.controller.MessageReference
import com.fsck.k9.controller.MessagingController
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import net.thunderbird.feature.account.AccountIdFactory
import org.pyfold.yolomail.core.R
import org.pyfold.yolomail.core.UndoSend

/** Offers to take back a message that was just sent. */
class UndoSendBar(
    private val root: View,
    private val anchor: () -> View?,
    private val messagingController: MessagingController,
) {
    private var snackbar: Snackbar? = null

    fun observe(owner: LifecycleOwner) {
        owner.lifecycleScope.launch {
            owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                UndoSend.latest.collect { held -> update(held) }
            }
        }
    }

    private fun update(held: UndoSend.Held?) {
        snackbar?.dismiss()
        snackbar = null
        val timeLeft = (held ?: return).until - SystemClock.elapsedRealtime()
        if (timeLeft <= 0) return

        snackbar = Snackbar.make(root, R.string.yolo_undo_message, timeLeft.toInt())
            .setAnchorView(anchor())
            .setAction(R.string.yolo_undo_action) { takeBack(held) }
            .also { it.show() }
    }

    private fun takeBack(held: UndoSend.Held) {
        val isTakenBack = UndoSend.takeBack(held)
        if (isTakenBack) {
            val accountId = AccountIdFactory.of(held.accountId)
            messagingController.moveToDraftsFolder(
                accountId,
                held.folderId,
                listOf(MessageReference(accountId, held.folderId, held.uid)),
            )
        }
        val result = if (isTakenBack) R.string.yolo_undo_done else R.string.yolo_undo_late
        Snackbar.make(root, result, Snackbar.LENGTH_LONG).setAnchorView(anchor()).show()
    }
}
