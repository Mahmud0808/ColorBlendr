package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.SettingKey
import com.drdisagree.colorblendr.dev.data.models.ThemePayload
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ThemePayloadDecoder

@Composable
fun GenerationSection(payload: ThemePayload, modifier: Modifier = Modifier) {
    val sliders = listOf(
        Triple(SettingKey.ACCENT_SATURATION, payload.accentSaturation, payload.accentSaturationLight),
        Triple(SettingKey.BACKGROUND_SATURATION, payload.backgroundSaturation, payload.backgroundSaturationLight),
        Triple(SettingKey.BACKGROUND_LIGHTNESS, payload.backgroundLightness, payload.backgroundLightnessLight)
    )
    val flags = buildList {
        add(SettingKey.PITCH_BLACK to payload.pitchBlack)
        if (payload.pitchBlack) add(SettingKey.PITCH_BLACK_CONTAINERS to payload.pitchBlackContainers)
        add(SettingKey.TINT_TEXT to payload.tintText)
        add(SettingKey.ACCURATE_SHADES to payload.accurateShades)
    }

    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            if (payload.style.isNotEmpty()) {
                SettingRow(label = settingLabel(SettingKey.STYLE), value = prettyStyle(payload.style))
            }
            SettingRow(label = settingLabel(SettingKey.COLOR_SPEC), value = specLabel(payload.colorSpecVersion))
            sliders.forEach { (key, dark, light) ->
                val value = if (payload.modeSpecificThemes) {
                    stringResource(
                        R.string.dot_join,
                        stringResource(R.string.label_inline, stringResource(R.string.mode_dark), dark.toString()),
                        stringResource(R.string.label_inline, stringResource(R.string.mode_light), light.toString())
                    )
                } else {
                    dark.toString()
                }
                SettingRow(label = settingLabel(key), value = value)
            }
            flags.forEach { (key, enabled) ->
                SettingRow(
                    label = settingLabel(key),
                    value = stringResource(if (enabled) R.string.value_on else R.string.value_off),
                    enabled = enabled
                )
            }
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String, enabled: Boolean? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        if (enabled != null) {
            Icon(
                painter = rememberVectorPainter(if (enabled) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel),
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .padding(start = 16.dp, end = 6.dp)
                    .size(18.dp)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            color = if (enabled == false) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = if (enabled == null) 16.dp else 0.dp)
        )
    }
}

@Preview
@Composable
private fun GenerationSectionPreview() {
    DevTheme {
        GenerationSection(
            payload = ThemePayloadDecoder.decode(
                """{"style":"TONAL_SPOT","colorSpecVersion":2,"accentSaturation":140,
                "backgroundSaturation":80,"backgroundLightness":100,"modeSpecificThemes":true,
                "accentSaturationLight":110,"pitchBlack":true}"""
            )!!,
            modifier = Modifier.padding(16.dp)
        )
    }
}
