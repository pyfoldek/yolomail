package com.fsck.k9.ui.yolo

import android.annotation.SuppressLint
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.core.view.children
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroupAdapter
import androidx.recyclerview.widget.RecyclerView
import com.fsck.k9.ui.R
import com.google.android.material.R as MaterialR
import com.google.android.material.color.MaterialColors
import org.pyfold.yolomail.core.YoloPrefs

/** Draws every group of settings on one rounded card. */
fun PreferenceFragmentCompat.showGroupsAsCards() {
    setDivider(null)
    listView.addItemDecoration(PreferenceCards(listView))
}

@SuppressLint("RestrictedApi")
private class PreferenceCards(list: RecyclerView) : RecyclerView.ItemDecoration() {
    private val margin = list.resources.getDimensionPixelSize(R.dimen.yoloCardMargin)
    private val radius = YoloShapes.radius(list.resources, R.dimen.yoloCardRadius)
    private val card = GradientDrawable().apply {
        setColor(MaterialColors.getColor(list, MaterialR.attr.colorSurfaceContainer))
        YoloShapes.outline(list, this)
    }
    private val line = if (YoloPrefs.material) 0 else (2 * list.resources.displayMetrics.density).toInt()

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        outRect.set(margin, 0, margin, 0)
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION) return
        if (position == 0) outRect.top = margin
        if (parent.rowAt(position).isRow() && !parent.rowAt(position + 1).isRow()) outRect.bottom = margin
    }

    override fun onDraw(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        for (view in parent.children) {
            val position = parent.getChildAdapterPosition(view)
            if (position == RecyclerView.NO_POSITION || !parent.rowAt(position).isRow()) continue

            val top = if (parent.rowAt(position - 1).isRow()) 0f else radius
            val bottom = if (parent.rowAt(position + 1).isRow()) 0f else radius
            card.cornerRadii = floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom)
            val offset = view.translationY.toInt()
            // Neighbouring rows share the line between them.
            val joint = if (top == 0f) line else 0
            card.setBounds(view.left, view.top + offset - joint, view.right, view.bottom + offset)
            card.draw(canvas)
        }
    }

    private fun RecyclerView.rowAt(position: Int): Preference? {
        val adapter = adapter as? PreferenceGroupAdapter ?: return null
        return if (position in 0 until adapter.itemCount) adapter.getItem(position) else null
    }

    private fun Preference?.isRow() = this != null && this !is PreferenceCategory
}
