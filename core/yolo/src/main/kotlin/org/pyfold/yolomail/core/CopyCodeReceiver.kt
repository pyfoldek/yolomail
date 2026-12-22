package org.pyfold.yolomail.core

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.PersistableBundle
import android.widget.Toast
import androidx.core.content.getSystemService
import androidx.core.net.toUri

/** Copies a one-time code when the user taps the action in a new mail notification. */
class CopyCodeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        copy(context, intent.getStringExtra(EXTRA_CODE) ?: return)
    }

    companion object {
        private const val EXTRA_CODE = "code"

        fun pendingIntent(context: Context, code: String): PendingIntent {
            val intent = Intent(context, CopyCodeReceiver::class.java)
                // Makes the intent unique, extras alone don't.
                .setData("yolomail:code/$code".toUri())
                .putExtra(EXTRA_CODE, code)
            return PendingIntent.getBroadcast(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        fun copy(context: Context, code: String) {
            val clip = ClipData.newPlainText(context.getString(R.string.yolo_code_label), code)
            // Keeps the code out of the clipboard preview and of keyboards that respect the flag.
            clip.description.extras = PersistableBundle().apply { putBoolean(SENSITIVE, true) }
            context.getSystemService<ClipboardManager>()?.setPrimaryClip(clip)
            Toast.makeText(context, R.string.yolo_code_copied, Toast.LENGTH_SHORT).show()
        }

        // ClipDescription.EXTRA_IS_SENSITIVE needs API 33, older versions understand the plain key.
        private const val SENSITIVE = "android.content.extra.IS_SENSITIVE"
    }
}
