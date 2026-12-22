package com.fsck.k9.ui.messagelist.item

import android.content.res.Resources.Theme
import androidx.annotation.ColorInt
import com.fsck.k9.ui.resolveColorAttribute
import com.google.android.material.R as MaterialR

data class MessageViewHolderColors(
    @get:ColorInt
    val active: Int,
    @get:ColorInt
    val activeBackground: Int,
    @get:ColorInt
    val selected: Int,
    @get:ColorInt
    val selectedBackground: Int,
    @get:ColorInt
    val regular: Int,
    @get:ColorInt
    val regularBackground: Int,
    @get:ColorInt
    val read: Int,
    @get:ColorInt
    val readBackground: Int,
    @get:ColorInt
    val unread: Int,
    @get:ColorInt
    val unreadBackground: Int,
    @get:ColorInt
    val previewText: Int,
    @get:ColorInt
    val previewActiveText: Int,
    @get:ColorInt
    val previewSelectedText: Int,
    @get:ColorInt
    val unreadAccent: Int,
) {
    companion object Companion {
        fun resolveColors(theme: Theme): MessageViewHolderColors {
            return MessageViewHolderColors(
                active = theme.resolveColorAttribute(MaterialR.attr.colorOnPrimaryContainer),
                activeBackground = theme.resolveColorAttribute(MaterialR.attr.colorPrimaryContainer),
                selected = theme.resolveColorAttribute(MaterialR.attr.colorOnSecondaryContainer),
                selectedBackground = theme.resolveColorAttribute(MaterialR.attr.colorSecondaryContainer),
                regular = theme.resolveColorAttribute(MaterialR.attr.colorOnSurface),
                regularBackground = theme.resolveColorAttribute(MaterialR.attr.colorSurfaceContainer),
                read = theme.resolveColorAttribute(MaterialR.attr.colorOnSurface),
                readBackground = theme.resolveColorAttribute(MaterialR.attr.colorSurfaceContainerLow),
                unread = theme.resolveColorAttribute(MaterialR.attr.colorOnSurface),
                unreadBackground = theme.resolveColorAttribute(MaterialR.attr.colorSurfaceContainerHigh),
                previewText = theme.resolveColorAttribute(MaterialR.attr.colorOnSurfaceVariant),
                previewActiveText = theme.resolveColorAttribute(MaterialR.attr.colorOnPrimaryContainer),
                previewSelectedText = theme.resolveColorAttribute(MaterialR.attr.colorOnSecondaryContainer),
                unreadAccent = theme.resolveColorAttribute(androidx.appcompat.R.attr.colorPrimary),
            )
        }
    }
}
