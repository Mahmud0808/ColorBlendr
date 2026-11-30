package com.drdisagree.colorblendr.dev.ui.components.comparison

import androidx.annotation.ColorInt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.OverrideDiff
import com.drdisagree.colorblendr.dev.data.models.TokenDiff
import com.drdisagree.colorblendr.dev.ui.components.detail.ColorSwatch
import com.drdisagree.colorblendr.dev.ui.components.detail.groupedShape
import com.drdisagree.colorblendr.dev.ui.components.detail.tokenValueLabel
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ColorFormat

@Composable
fun OverrideDiffCard(
    overrides: List<OverrideDiff>,
    matchName: String,
    onInspect: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val thisSide = stringResource(R.string.this_submission)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = modifier.fillMaxWidth()) {
        overrides.forEachIndexed { index, diff ->
            val label = ColorFormat.shortShade(diff.key)
            DiffRow(
                index = index,
                count = overrides.size,
                label = label,
                status = overrideStatus(diff),
                highlighted = diff.target != diff.candidate,
                targetName = stringResource(R.string.side_this),
                candidateName = stringResource(R.string.side_match),
                target = {
                    OverrideSide(
                        color = diff.target,
                        title = stringResource(R.string.dot_join, label, thisSide),
                        onInspect = onInspect
                    )
                },
                candidate = {
                    OverrideSide(
                        color = diff.candidate,
                        title = stringResource(R.string.dot_join, label, matchName),
                        onInspect = onInspect
                    )
                }
            )
        }
    }
}

@Composable
fun TokenDiffCard(tokens: List<TokenDiff>, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = modifier.fillMaxWidth()) {
        tokens.forEachIndexed { index, diff ->
            DiffRow(
                index = index,
                count = tokens.size,
                label = diff.key,
                status = tokenStatus(diff),
                highlighted = !diff.isSame,
                targetName = stringResource(R.string.side_this),
                candidateName = stringResource(R.string.side_match),
                target = { TokenSide(value = diff.target) },
                candidate = { TokenSide(value = diff.candidate) }
            )
        }
    }
}

@Composable
private fun DiffRow(
    index: Int,
    count: Int,
    label: String,
    status: String,
    highlighted: Boolean,
    targetName: String,
    candidateName: String,
    target: @Composable () -> Unit,
    candidate: @Composable () -> Unit
) {
    Surface(
        shape = groupedShape(index, count),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (highlighted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Row(modifier = Modifier.padding(top = 8.dp)) {
                DiffSide(name = targetName, modifier = Modifier.weight(1f), content = target)
                Spacer(modifier = Modifier.width(12.dp))
                DiffSide(name = candidateName, modifier = Modifier.weight(1f), content = candidate)
            }
        }
    }
}

@Composable
private fun DiffSide(name: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun OverrideSide(@ColorInt color: Int?, title: String, onInspect: (String, Int) -> Unit) {
    if (color == null) {
        Text(
            text = stringResource(R.string.not_set),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ColorSwatch(color = color, size = 28.dp, contentDescription = title, onClick = { onInspect(title, color) })
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = ColorFormat.hex(color),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TokenSide(value: String?) {
    Text(
        text = value?.let { tokenValueLabel(it) } ?: stringResource(R.string.not_set),
        style = MaterialTheme.typography.labelMedium,
        fontFamily = FontFamily.Monospace,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun overrideStatus(diff: OverrideDiff): String = when {
    diff.target == null -> stringResource(R.string.only_in_match)
    diff.candidate == null -> stringResource(R.string.only_here)
    diff.target == diff.candidate -> stringResource(R.string.match_identical)
    else -> stringResource(R.string.delta_e, ColorFormat.oneDecimal(diff.deltaE ?: 0f))
}

@Composable
private fun tokenStatus(diff: TokenDiff): String = when {
    diff.target == null -> stringResource(R.string.only_in_match)
    diff.candidate == null -> stringResource(R.string.only_here)
    diff.isSame -> stringResource(R.string.match_identical)
    else -> stringResource(R.string.match_different)
}

@Preview
@Composable
private fun OverrideDiffCardPreview() {
    DevTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            OverrideDiffCard(
                overrides = previewComparison().colorOverrides,
                matchName = "Sky Blue",
                onInspect = { _, _ -> }
            )
            TokenDiffCard(
                tokens = listOf(
                    TokenDiff("dark/primary", "system_accent1_500", "system_accent1_500@80"),
                    TokenDiff("light/surface_container_highest", null, "#FFFFFFFF")
                ),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}
