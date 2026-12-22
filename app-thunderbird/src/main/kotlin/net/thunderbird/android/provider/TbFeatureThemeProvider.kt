package net.thunderbird.android.provider

import android.content.Context
import androidx.annotation.AttrRes
import androidx.appcompat.view.ContextThemeWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.color.MaterialColors
import net.thunderbird.components.ui.bolt.theme.ThemeColorScheme
import net.thunderbird.components.ui.bolt.theme.ThemeConfig
import net.thunderbird.components.ui.bolt.theme.ThemeShapes
import net.thunderbird.components.ui.bolt.theme.ThemeTypography
import net.thunderbird.components.ui.bolt.theme.thunderbird.ThunderbirdBoltTheme
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider
import net.thunderbird.core.ui.theme.api.ThemeProvider
import org.pyfold.yolomail.core.YoloPrefs
import com.google.android.material.R as MaterialR

/** Feeds the colours of the generated view themes into Compose, so both toolkits always look the same. */
internal class TbFeatureThemeProvider(private val themeProvider: ThemeProvider) : FeatureThemeProvider {
    @Composable
    override fun WithTheme(content: @Composable () -> Unit) {
        WithTheme(darkTheme = isSystemInDarkTheme(), content = content)
    }

    @Composable
    override fun WithTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
        val context = LocalContext.current.applicationContext
        val themeId = if (darkTheme) themeProvider.appDarkThemeResourceId else themeProvider.appLightThemeResourceId
        val corner = YoloPrefs.cornerScale
        val palette = remember(themeId, LocalConfiguration.current) { Palette(context, themeId) }
        val shapes = remember(corner) { roundShapes(corner) }

        ThunderbirdBoltTheme(
            darkTheme = darkTheme,
            customize = { config -> config.with(palette, shapes, darkTheme) },
            content = content,
        )
    }
}

private fun ThemeConfig.with(palette: Palette, shapes: ThemeShapes, dark: Boolean) = copy(
    colors = if (dark) {
        colors.copy(dark = palette.applyTo(colors.dark))
    } else {
        colors.copy(light = palette.applyTo(colors.light))
    },
    shapes = shapes,
    typography = typography.enlarged(),
)

@Suppress("MagicNumber")
private fun roundShapes(scale: Float) = ThemeShapes(
    extraSmall = RoundedCornerShape((10 * scale).dp),
    small = RoundedCornerShape((14 * scale).dp),
    medium = RoundedCornerShape((20 * scale).dp),
    large = RoundedCornerShape((26 * scale).dp),
    extraLarge = RoundedCornerShape((34 * scale).dp),
)

@Suppress("MagicNumber")
private fun ThemeTypography.enlarged() = copy(
    titleLarge = titleLarge.copy(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Medium),
    titleMedium = titleMedium.copy(fontSize = 17.sp),
    titleSmall = titleSmall.copy(fontSize = 15.sp),
    bodyLarge = bodyLarge.copy(fontSize = 17.sp, letterSpacing = 0.1.sp),
    bodyMedium = bodyMedium.copy(fontSize = 15.sp, letterSpacing = 0.1.sp),
    bodySmall = bodySmall.copy(fontSize = 13.sp, letterSpacing = 0.1.sp),
    labelLarge = labelLarge.copy(fontSize = 15.sp),
)

private class Palette(context: Context, themeId: Int) {
    private val context = ContextThemeWrapper(context, themeId)

    private fun color(@AttrRes attribute: Int) =
        Color(MaterialColors.getColor(context, attribute, "Missing colour in YoloMail theme"))

    fun applyTo(base: ThemeColorScheme) = base.copy(
        primary = color(androidx.appcompat.R.attr.colorPrimary),
        onPrimary = color(MaterialR.attr.colorOnPrimary),
        primaryContainer = color(MaterialR.attr.colorPrimaryContainer),
        onPrimaryContainer = color(MaterialR.attr.colorOnPrimaryContainer),
        secondary = color(MaterialR.attr.colorSecondary),
        onSecondary = color(MaterialR.attr.colorOnSecondary),
        secondaryContainer = color(MaterialR.attr.colorSecondaryContainer),
        onSecondaryContainer = color(MaterialR.attr.colorOnSecondaryContainer),
        tertiary = color(MaterialR.attr.colorTertiary),
        onTertiary = color(MaterialR.attr.colorOnTertiary),
        tertiaryContainer = color(MaterialR.attr.colorTertiaryContainer),
        onTertiaryContainer = color(MaterialR.attr.colorOnTertiaryContainer),
        error = color(androidx.appcompat.R.attr.colorError),
        onError = color(MaterialR.attr.colorOnError),
        errorContainer = color(MaterialR.attr.colorErrorContainer),
        onErrorContainer = color(MaterialR.attr.colorOnErrorContainer),
        surfaceDim = color(MaterialR.attr.colorSurfaceDim),
        surface = color(MaterialR.attr.colorSurface),
        surfaceBright = color(MaterialR.attr.colorSurfaceBright),
        onSurface = color(MaterialR.attr.colorOnSurface),
        onSurfaceVariant = color(MaterialR.attr.colorOnSurfaceVariant),
        surfaceContainerLowest = color(MaterialR.attr.colorSurfaceContainerLowest),
        surfaceContainerLow = color(MaterialR.attr.colorSurfaceContainerLow),
        surfaceContainer = color(MaterialR.attr.colorSurfaceContainer),
        surfaceContainerHigh = color(MaterialR.attr.colorSurfaceContainerHigh),
        surfaceContainerHighest = color(MaterialR.attr.colorSurfaceContainerHighest),
        inverseSurface = color(MaterialR.attr.colorSurfaceInverse),
        inverseOnSurface = color(MaterialR.attr.colorOnSurfaceInverse),
        inversePrimary = color(MaterialR.attr.colorPrimaryInverse),
        outline = color(MaterialR.attr.colorOutline),
        outlineVariant = color(MaterialR.attr.colorOutlineVariant),
    )
}
