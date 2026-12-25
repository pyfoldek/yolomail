package com.fsck.k9.ui.yolo

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.TextUtils
import android.util.AttributeSet
import android.view.Gravity
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.R as AppCompatR
import app.k9mail.core.ui.legacy.designsystem.atom.icon.Icons
import com.fsck.k9.ui.R
import com.google.android.material.R as MaterialR
import com.google.android.material.color.MaterialColors
import com.google.android.material.textview.MaterialTextView
import org.pyfold.yolomail.core.R as YoloR
import org.pyfold.yolomail.core.YoloPrefs

/** Floating pill with the four main places of the app. */
class BottomBar(context: Context, attributes: AttributeSet) : LinearLayout(context, attributes) {
    enum class Tab(@param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
        Mail(YoloR.string.yolo_tab_mail, Icons.Outlined.Mail),
        Folders(YoloR.string.yolo_tab_folders, Icons.Outlined.Folder),
        Search(YoloR.string.yolo_tab_search, Icons.Outlined.Search),
        Settings(YoloR.string.yolo_tab_settings, Icons.Outlined.Settings),
    }

    var onTabClick: (Tab) -> Unit = {}

    init {
        orientation = HORIZONTAL
        val inset = dp(6)
        setPadding(inset, inset, inset, inset)
        background = GradientDrawable().apply {
            cornerRadius = dp(100).toFloat()
            if (YoloPrefs.material) {
                setColor(color(MaterialR.attr.colorSurfaceContainerHigh))
            } else {
                setColor(DOCK)
                setStroke(dp(2), if (isDark()) LINE_ON_DARK else INK)
            }
        }
        if (YoloPrefs.material) elevation = dp(6).toFloat()
        // Keep taps next to a tab from reaching the message below.
        isClickable = true
        Tab.entries.forEach { addView(createTab(it), LayoutParams(0, LayoutParams.MATCH_PARENT, 1f)) }
    }

    private fun createTab(tab: Tab) = LinearLayout(context).apply {
        val isCurrent = tab == Tab.Mail
        val foreground = when {
            !YoloPrefs.material -> if (isCurrent) INK else android.graphics.Color.WHITE
            isCurrent -> color(MaterialR.attr.colorOnSecondaryContainer)
            else -> color(MaterialR.attr.colorOnSurfaceVariant)
        }
        orientation = VERTICAL
        gravity = Gravity.CENTER
        background = tabBackground(isCurrent)
        contentDescription = context.getString(tab.title)
        isSelected = isCurrent
        accessibilityDelegate = ButtonRole
        setOnClickListener { onTabClick(tab) }

        addView(
            ImageView(context).apply {
                setImageResource(tab.icon)
                imageTintList = ColorStateList.valueOf(foreground)
            },
            LayoutParams(dp(26), dp(26)),
        )
        addView(
            MaterialTextView(context).apply {
                setTextAppearance(resolveStyle(MaterialR.attr.textAppearanceLabelMedium))
                setText(tab.title)
                setTextColor(foreground)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            } as TextView,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT),
        )
    }

    private fun tabBackground(isCurrent: Boolean): RippleDrawable {
        fun pill(color: Int) = GradientDrawable().apply {
            cornerRadius = dp(100).toFloat()
            setColor(color)
        }
        return RippleDrawable(
            ColorStateList.valueOf(color(AppCompatR.attr.colorControlHighlight)),
            if (isCurrent) pill(currentTabColor()) else null,
            pill(android.graphics.Color.WHITE),
        )
    }

    private fun currentTabColor() =
        if (YoloPrefs.material) color(MaterialR.attr.colorSecondaryContainer) else android.graphics.Color.WHITE

    private fun isDark() = !MaterialColors.isColorLight(color(MaterialR.attr.colorSurfaceContainer))

    private fun color(attribute: Int) = MaterialColors.getColor(this, attribute)

    private fun resolveStyle(attribute: Int): Int =
        android.util.TypedValue().also { context.theme.resolveAttribute(attribute, it, true) }.resourceId

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val DOCK = 0xFF1C1C1C.toInt()
        const val INK = 0xFF141414.toInt()
        const val LINE_ON_DARK = 0xFFEDEDED.toInt()
    }

    private object ButtonRole : AccessibilityDelegate() {
        override fun onInitializeAccessibilityNodeInfo(host: android.view.View, info: AccessibilityNodeInfo) {
            super.onInitializeAccessibilityNodeInfo(host, info)
            info.className = Button::class.java.name
        }
    }
}
