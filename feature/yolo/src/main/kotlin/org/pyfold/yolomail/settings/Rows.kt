package org.pyfold.yolomail.settings

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.k9mail.core.ui.legacy.designsystem.atom.icon.Icons
import kotlin.math.roundToInt
import net.thunderbird.components.ui.bolt.atom.Outline
import org.pyfold.yolomail.core.YoloAccent

@Composable
internal fun Group(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = if (Outline.isVisible) BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface) else null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp), content = content)
    }
}

@Composable
internal fun Note(@StringRes text: Int) {
    Text(
        text = stringResource(text),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
    )
}

@Composable
internal fun LinkRow(@DrawableRes icon: Int, @StringRes title: Int, @StringRes hint: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Labels(stringResource(title), stringResource(hint), Modifier.padding(start = 16.dp))
    }
}

@Composable
internal fun SwitchRow(
    @StringRes title: Int,
    hint: String,
    initial: Boolean,
    canChange: (Boolean) -> Boolean = { true },
    onChange: (Boolean) -> Unit,
) {
    var checked by remember { mutableStateOf(initial) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch) {
                if (canChange(it)) {
                    checked = it
                    onChange(it)
                }
            }
            .padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Labels(stringResource(title), hint, Modifier.weight(1f).padding(end = 12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun Labels(title: String, hint: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Text(text = hint, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun Setting(@StringRes title: Int, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        content()
    }
}

@Composable
internal fun <T> Choice(options: List<Pair<T, String>>, initial: T, onSelect: (T) -> Unit) {
    var selected by remember { mutableStateOf(initial) }
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for ((value, label) in options) {
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(if (isSelected) CircleShape else MaterialTheme.shapes.small)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                    .selectable(selected = isSelected, role = Role.RadioButton) {
                        selected = value
                        onSelect(value)
                    }
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
internal fun SliderRow(
    @StringRes title: Int,
    initial: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit,
) {
    var value by remember { mutableFloatStateOf(initial) }
    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
        Row {
            Text(text = stringResource(title), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(
                text = "${(value * PERCENT).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        val label = stringResource(title)
        Slider(
            value = value,
            onValueChange = { value = it },
            // The whole interface is rebuilt on every change, so wait until the finger is lifted.
            onValueChangeFinished = { onChange((value * PERCENT).roundToInt() / PERCENT) },
            valueRange = range,
            steps = steps,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AccentPicker(accents: List<YoloAccent>, selected: YoloAccent, onSelect: (YoloAccent) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (accent in accents) {
            val name = stringResource(accent.title)
            val isSelected = accent == selected
            val shape = if (isSelected) MaterialTheme.shapes.medium else CircleShape
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(shape)
                    .background(accent.brush())
                    .then(if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, shape) else Modifier)
                    .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(accent) }
                    .semantics { contentDescription = name },
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) Icon(painterResource(Icons.Outlined.Check), contentDescription = null, tint = Color.White)
            }
        }
    }
}

private fun YoloAccent.brush(): Brush = if (this == YoloAccent.System) {
    Brush.sweepGradient(YoloAccent.entries.filter { it != YoloAccent.System }.map { Color(it.seed) })
} else {
    SolidColor(Color(seed))
}

private const val PERCENT = 100f
