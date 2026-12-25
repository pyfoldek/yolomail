package net.thunderbird.android.provider

import net.thunderbird.android.R
import net.thunderbird.core.ui.theme.api.ThemeProvider
import org.pyfold.yolomail.core.YoloPrefs

/** Picks the generated theme that matches the accent colour and the pure black setting. */
internal class TbThemeProvider : ThemeProvider {
    private val themes get() = YoloThemes.of(YoloPrefs.accent, YoloPrefs.material)

    override val appThemeResourceId
        get() = if (YoloPrefs.pureBlack) themes.dayNightBlack else themes.dayNight
    override val appLightThemeResourceId
        get() = themes.light
    override val appDarkThemeResourceId
        get() = if (YoloPrefs.pureBlack) themes.black else themes.dark
    override val dialogThemeResourceId
        get() = appThemeResourceId
    override val translucentDialogThemeResourceId = R.style.Theme_Thunderbird_DayNight_Dialog_Translucent
}
