package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.annotation.ColorInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ColorSlot
import com.drdisagree.colorblendr.dev.data.models.PendingSubmission
import com.drdisagree.colorblendr.dev.data.models.ThemePayload
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ColorFormat
import com.drdisagree.colorblendr.dev.utils.ThemePayloadDecoder

@Composable
fun PaletteHero(
    item: PendingSubmission,
    payload: ThemePayload?,
    onInspect: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                HeroSwatch(label = slotLabel(ColorSlot.SEED), color = item.seedColor, onInspect = onInspect)
                HeroSwatch(label = slotLabel(ColorSlot.SECONDARY), color = item.secondaryColor, onInspect = onInspect)
                HeroSwatch(label = slotLabel(ColorSlot.TERTIARY), color = item.tertiaryColor, onInspect = onInspect)
            }
        }
    }
}

@Composable
fun schemaLabel(payload: ThemePayload): String = stringResource(
    when {
        payload.schemaVersion >= 2 -> R.string.detail_schema_v2
        payload.engineVersion >= 2 -> R.string.detail_schema_tokens
        else -> R.string.detail_schema_legacy
    }
)

@Composable
private fun HeroSwatch(
    label: String,
    @ColorInt color: Int?,
    onInspect: (String, Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ColorSwatch(
            color = color,
            size = 64.dp,
            contentDescription = label,
            onClick = color?.let { { onInspect(label, it) } }
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = color?.let(ColorFormat::hex) ?: stringResource(R.string.accent_derived),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = if (color != null) FontFamily.Monospace else null,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview
@Composable
private fun PaletteHeroPreview() {
    DevTheme {
        PaletteHero(
            item = PendingSubmission(
                id = "ocean-breeze",
                name = "Ocean Breeze",
                author = "DrDisagree",
                device = "a1b2c3d4e5f6",
                created = 1752800000000L,
                seedColor = 0xFF51BDFF.toInt(),
                secondaryColor = 0xFF7C4DFF.toInt(),
                tertiaryColor = null,
                payloadJson = "{}",
                edited = true
            ),
            payload = ThemePayloadDecoder.decode("""{"style":"TONAL_SPOT","colorSpecVersion":2}"""),
            onInspect = { _, _ -> },
            modifier = Modifier.padding(16.dp)
        )
    }
}
