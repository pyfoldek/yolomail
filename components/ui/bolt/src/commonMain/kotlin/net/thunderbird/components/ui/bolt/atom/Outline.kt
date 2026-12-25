package net.thunderbird.components.ui.bolt.atom

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import net.thunderbird.components.ui.bolt.theme.BoltTheme

/** The line around cards and buttons. The Material look has none. */
object Outline {
    var isVisible by mutableStateOf(true)

    @Composable
    fun stroke(): BorderStroke? = if (isVisible) BorderStroke(2.dp, BoltTheme.colors.onSurface) else null
}
