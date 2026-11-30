package com.drdisagree.colorblendr.dev.ui.components.comparison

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ColorMatch
import com.drdisagree.colorblendr.dev.data.models.ColorSlotDiff
import com.drdisagree.colorblendr.dev.ui.components.detail.ColorSwatch
import com.drdisagree.colorblendr.dev.ui.components.detail.groupedShape
import com.drdisagree.colorblendr.dev.ui.components.detail.matchLabel
import com.drdisagree.colorblendr.dev.ui.components.detail.slotLabel
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ColorFormat

@Composable
fun ColorDiffCard(
    colors: List<ColorSlotDiff>,
    matchName: String,
    onInspect: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = modifier.fillMaxWidth()) {
        colors.forEachIndexed { index, diff ->
            Surface(
                shape = groupedShape(index, colors.size),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                ColorDiffRow(diff = diff, matchName = matchName, onInspect = onInspect)
            }
        }
    }
}

@Composable
private fun ColorDiffRow(diff: ColorSlotDiff, matchName: String, onInspect: (String, Int) -> Unit) {
    val label = slotLabel(diff.slot)
    val color = matchColor(diff.match)

    Column(modifier = Modifier.padding(20.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
        ) {
            SideColor(
                color = diff.target,
                title = stringResource(R.string.dot_join, label, stringResource(R.string.this_submission)),
                onInspect = onInspect,
                modifier = Modifier.weight(1f)
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1.2f)
            ) {
                Text(
                    text = matchLabel(diff.match),
                    style = MaterialTheme.typography.labelLarge,
                    color = color
                )
            }
            SideColor(
                color = diff.candidate,
                title = stringResource(R.string.dot_join, label, matchName),
                onInspect = onInspect,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SideColor(
    @ColorInt color: Int?,
    title: String,
    onInspect: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        ColorSwatch(
            color = color,
            size = 48.dp,
            contentDescription = title,
            onClick = color?.let { { onInspect(title, it) } }
        )
        Text(
            text = color?.let(ColorFormat::hex) ?: stringResource(R.string.not_set),
            style = MaterialTheme.typography.labelMedium,
            fontFamily = if (color != null) FontFamily.Monospace else null,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun matchColor(match: ColorMatch): Color = when (match) {
    ColorMatch.IDENTICAL, ColorMatch.IMPERCEPTIBLE, ColorMatch.NEAR -> MaterialTheme.colorScheme.primary
    ColorMatch.SIMILAR -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

@Preview
@Composable
private fun ColorDiffCardPreview() {
    DevTheme {
        ColorDiffCard(
            colors = previewComparison().colors,
            matchName = "Sky Blue",
            onInspect = { _, _ -> },
            modifier = Modifier.padding(16.dp)
        )
    }
}
