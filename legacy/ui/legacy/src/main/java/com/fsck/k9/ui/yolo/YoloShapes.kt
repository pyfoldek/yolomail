package com.fsck.k9.ui.yolo

import android.content.res.Resources
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.annotation.ColorInt
import androidx.annotation.DimenRes
import com.google.android.material.color.MaterialColors
import com.google.android.material.imageview.ShapeableImageView
import org.pyfold.yolomail.core.YoloPrefs

/** Rounded shapes that follow the "Corner rounding" and "Rounded square avatars" settings. */
internal object YoloShapes {
    private const val SQUIRCLE = 0.32f
    private const val CIRCLE = 0.5f

    fun radius(resources: Resources, @DimenRes radius: Int): Float = resources.getDimension(radius) * YoloPrefs.cornerScale

    /** The line around cards: ink on light, almost white on dark. */
    fun outline(view: View, shape: GradientDrawable) {
        if (YoloPrefs.material) return
        val width = (2 * view.resources.displayMetrics.density).toInt()
        shape.setStroke(width, MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurface))
    }

    /** Turns [view] into a card that also clips its ripple. Returns the background so its colour can be changed. */
    fun card(view: View, @DimenRes radius: Int): GradientDrawable {
        val background = GradientDrawable().apply { cornerRadius = radius(view.resources, radius) }
        outline(view, background)
        view.background = background
        view.clipToOutline = true
        return background
    }

    fun avatar(view: ShapeableImageView, size: Float) {
        view.shapeAppearanceModel = view.shapeAppearanceModel.toBuilder().setAllCornerSizes(avatarRadius(size)).build()
    }

    fun avatarBackground(size: Float, @ColorInt color: Int) = GradientDrawable().apply {
        cornerRadius = avatarRadius(size)
        setColor(color)
    }

    private fun avatarRadius(size: Float) = size * if (YoloPrefs.squareAvatars) SQUIRCLE else CIRCLE
}
