package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ThemePayload
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ColorFormat
import com.drdisagree.colorblendr.dev.utils.ThemePayloadDecoder

private const val ALPHA_SEPARATOR = '@'
private const val CUSTOM_PREFIX = "#"

@Composable
fun OverridesSection(
    payload: ThemePayload,
    onInspect: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lightCount = ThemePayloadDecoder.tokenOverrideCount(payload.tokenOverrides, ThemePayloadDecoder.LIGHT)
    val darkCount = ThemePayloadDecoder.tokenOverrideCount(payload.tokenOverrides, ThemePayloadDecoder.DARK)
    val shades = remember(payload.colorOverrides) {
        payload.colorOverrides.toSortedMap(ColorFormat.shadeOrder).toList()
    }
    val summary = buildList {
        if (payload.colorOverrides.isNotEmpty()) {
            add(
                stringResource(
                    R.string.label_value,
                    stringResource(R.string.overrides_shades),
                    payload.colorOverrides.size.toString()
                )
            )
        }
        if (payload.tokenOverrides.isNotEmpty()) {
            add(
                stringResource(
                    R.string.label_value,
                    stringResource(R.string.overrides_tokens),
                    stringResource(R.string.detail_token_overrides_value, lightCount, darkCount)
                )
            )
        }
    }.joinToString(stringResource(R.string.list_separator))

    ExpandableSection(
        title = stringResource(R.string.section_overrides),
        summary = summary,
        modifier = modifier
    ) {
        if (shades.isNotEmpty()) {
            Text(
                text = stringResource(R.string.overrides_shades),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 10.dp, bottom = 16.dp)
            ) {
                shades.forEach { (shade, color) ->
                    val label = ColorFormat.shortShade(shade)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(76.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(onClickLabel = label) { onInspect(label, color) }
                            .padding(vertical = 6.dp)
                    ) {
                        ColorSwatch(color = color, size = 44.dp, shape = MaterialTheme.shapes.medium)
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        Text(
                            text = ColorFormat.hex(color),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (payload.tokenOverrides.isNotEmpty()) {
            TokenOverrides(payload = payload, onInspect = onInspect)
        }
    }
}

@Composable
private fun TokenOverrides(payload: ThemePayload, onInspect: (String, Int) -> Unit) {
    var mode by rememberSaveable { mutableStateOf(ThemePayloadDecoder.DARK) }
    val modes = listOf(ThemePayloadDecoder.LIGHT to R.string.mode_light, ThemePayloadDecoder.DARK to R.string.mode_dark)
    val tokens = remember(payload.tokenOverrides, mode) {
        payload.tokenOverrides
            .filterKeys { it.startsWith("$mode/") }
            .mapKeys { it.key.removePrefix("$mode/") }
            .toSortedMap()
            .toList()
    }

    Text(
        text = stringResource(R.string.overrides_tokens),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
    ) {
        modes.forEachIndexed { index, (key, label) ->
            ToggleButton(
                checked = mode == key,
                onCheckedChange = { mode = key },
                shapes = if (index == 0) {
                    ButtonGroupDefaults.connectedLeadingButtonShapes()
                } else {
                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(label))
            }
        }
    }
    Column(modifier = Modifier.padding(top = 8.dp)) {
        if (tokens.isEmpty()) {
            Text(
                text = stringResource(R.string.value_missing),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
        tokens.forEach { (token, value) ->
            val color = tokenColor(value, payload)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .then(
                        if (color != null) {
                            Modifier.clickable(onClickLabel = token) { onInspect(token, color) }
                        } else {
                            Modifier
                        }
                    )
            ) {
                Text(
                    text = token,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = tokenValueLabel(value),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (color != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    ColorSwatch(color = color, size = 24.dp)
                }
            }
        }
    }
}

private fun tokenColor(value: String, payload: ThemePayload): Int? = when {
    value.startsWith(CUSTOM_PREFIX) -> value.removePrefix(CUSTOM_PREFIX).toLongOrNull(16)?.toInt()
    else -> payload.colorOverrides[value.substringBefore(ALPHA_SEPARATOR)]
}

@Preview
@Composable
private fun OverridesSectionPreview() {
    DevTheme {
        OverridesSection(
            payload = ThemePayloadDecoder.decode(
                """{"colorOverrides":{"system_accent1_500":"#3366FF","system_neutral1_900":"#101010"},
                "tokenOverrides":{"light":{"primary":"system_accent1_600"},
                "dark":{"surface":"#FF000000","primary":"system_accent1_500@80"}}}"""
            )!!,
            onInspect = { _, _ -> },
            modifier = Modifier.padding(16.dp)
        )
    }
}
