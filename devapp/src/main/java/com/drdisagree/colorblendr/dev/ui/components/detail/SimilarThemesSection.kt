package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ComparableTheme
import com.drdisagree.colorblendr.dev.data.models.MatchResult
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme

@Composable
fun SimilarThemesSection(
    matches: List<MatchResult>?,
    publishedAvailable: Boolean,
    onCompare: (MatchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>())
    ) {
        when {
            matches == null -> MessageCard(text = stringResource(R.string.similar_loading), loading = true)
            matches.isEmpty() -> MessageCard(text = stringResource(R.string.similar_none))
            else -> matches.forEachIndexed { index, match ->
                SimilarRow(
                    match = match,
                    index = index,
                    count = matches.size,
                    onClick = { onCompare(match) }
                )
            }
        }
        if (!publishedAvailable) {
            Text(
                text = stringResource(R.string.similar_unavailable),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(start = 4.dp, top = 10.dp)
            )
        }
    }
}

@Composable
private fun SimilarRow(match: MatchResult, index: Int, count: Int, onClick: () -> Unit) {
    val highlighted = index == 0 && match.isDuplicate
    val containerColor = if (highlighted) levelContainerColor(match.level) else MaterialTheme.colorScheme.surfaceContainer
    Surface(
        onClick = onClick,
        shape = groupedShape(index, count),
        color = containerColor,
        contentColor = if (highlighted) levelContentColor(match.level) else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            ThemeSwatches(theme = match.matchedTheme, containerColor = containerColor)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = match.matchedTheme.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.dot_join,
                        levelLabel(match.level),
                        stringResource(if (match.matchedTheme.isPublished) R.string.tag_published else R.string.tag_pending)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = stringResource(R.string.percent_value, match.percentage),
                style = MaterialTheme.typography.titleLarge
            )
            Icon(
                painter = rememberVectorPainter(Icons.AutoMirrored.Rounded.KeyboardArrowRight),
                contentDescription = null,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun ThemeSwatches(theme: ComparableTheme, containerColor: Color, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy((-6).dp), modifier = modifier) {
        listOfNotNull(theme.seedColor, theme.secondaryColor, theme.tertiaryColor).forEach { color ->
            ColorSwatch(color = color, size = 22.dp, gapColor = containerColor)
        }
    }
}

@Composable
private fun MessageCard(text: String, loading: Boolean = false) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(20.dp)) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun SimilarThemesSectionPreview() {
    DevTheme {
        SimilarThemesSection(
            matches = listOf(
                MatchResult(previewTheme("b", "Sky Blue", 0xFF4FB5F5.toInt(), published = true), 0.91f, 91),
                MatchResult(previewTheme("c", "Lagoon", 0xFF26A69A.toInt(), published = false), 0.62f, 62)
            ),
            publishedAvailable = false,
            onCompare = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

private fun previewTheme(id: String, name: String, seed: Int, published: Boolean) = ComparableTheme(
    id = id,
    name = name,
    author = "DrDisagree",
    description = "",
    seedColor = seed,
    secondaryColor = null,
    tertiaryColor = null,
    style = "TONAL_SPOT",
    colorSpecVersion = 2,
    accentSaturation = 100,
    backgroundSaturation = 100,
    backgroundLightness = 100,
    modeSpecificThemes = false,
    accentSaturationLight = 100,
    backgroundSaturationLight = 100,
    backgroundLightnessLight = 100,
    accurateShades = true,
    pitchBlack = false,
    tintText = true,
    payloadJson = "{}",
    isPublished = published
)
