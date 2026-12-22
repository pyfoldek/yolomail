package com.fsck.k9.ui.yolo

import android.content.Context
import android.net.Uri
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.pyfold.yolomail.core.LinkShield
import org.pyfold.yolomail.core.R
import org.pyfold.yolomail.core.TrackerShield
import org.pyfold.yolomail.core.YoloPrefs

/** Every link in a message goes through here before it leaves the app. */
object LinkOpener {
    fun clean(uri: Uri): Uri = if (YoloPrefs.cleanLinks) LinkShield.clean(uri) else uri

    fun open(context: Context, original: Uri, copy: (Uri) -> Unit, open: (Uri) -> Unit) {
        val uri = clean(original)
        val checked = LinkShield.check(uri, shownHost = TrackerShield.claimedHost(original.toString()))
        val isWeb = checked.host != null
        if (checked.danger == null && !(YoloPrefs.alwaysConfirmLinks && isWeb)) {
            open(uri)
            return
        }

        val isDangerous = checked.danger != null
        val warning = describe(context, checked)
        MaterialAlertDialogBuilder(context)
            .setTitle(if (isDangerous) R.string.yolo_link_danger_title else R.string.yolo_link_title)
            .setMessage(listOfNotNull(warning, uri.toString().shorten()).joinToString("\n\n"))
            .setPositiveButton(if (isDangerous) R.string.yolo_link_open_anyway else R.string.yolo_link_open) { _, _ ->
                open(uri)
            }
            .setNegativeButton(R.string.yolo_link_cancel, null)
            .setNeutralButton(R.string.yolo_link_copy) { _, _ -> copy(uri) }
            .show()
    }

    private fun describe(context: Context, checked: LinkShield.Checked): String? = when (checked.danger) {
        LinkShield.Danger.OTHER_SITE ->
            context.getString(R.string.yolo_link_other_site, checked.shownHost, checked.host)
        LinkShield.Danger.LOOKALIKE -> context.getString(R.string.yolo_link_lookalike, checked.host)
        LinkShield.Danger.HIDDEN_LOGIN -> context.getString(R.string.yolo_link_hidden_login, checked.host)
        LinkShield.Danger.NUMERIC_ADDRESS -> context.getString(R.string.yolo_link_numeric, checked.host)
        null -> null
    }

    private fun String.shorten() = if (length > MAX_LENGTH) take(MAX_LENGTH) + "…" else this

    private const val MAX_LENGTH = 300
}
