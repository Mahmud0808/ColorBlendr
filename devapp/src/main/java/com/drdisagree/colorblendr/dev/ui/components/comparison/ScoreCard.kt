package com.drdisagree.colorblendr.dev.ui.components.comparison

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ThemeComparison
import com.drdisagree.colorblendr.dev.ui.components.detail.CardShape
import com.drdisagree.colorblendr.dev.ui.components.detail.levelContainerColor
import com.drdisagree.colorblendr.dev.ui.components.detail.levelContentColor
import com.drdisagree.colorblendr.dev.ui.components.detail.levelLabel
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ThemeMatcher

@Composable
fun ScoreCard(comparison: ThemeComparison, modifier: Modifier = Modifier) {
    Surface(
        shape = CardShape,
        color = levelContainerColor(comparison.level),
        contentColor = levelContentColor(comparison.level),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(20.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.percent_value, comparison.percentage),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(text = levelLabel(comparison.level), style = MaterialTheme.typography.titleMedium)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.End) {
                PartValue(
                    label = stringResource(R.string.similarity_colors),
                    value = comparison.paletteSimilarity
                )
                PartValue(
                    label = stringResource(R.string.similarity_settings),
                    value = comparison.settingsSimilarity
                )
            }
        }
    }
}

@Composable
private fun PartValue(label: String, value: Float) {
    Text(
        text = stringResource(
            R.string.label_value,
            label,
            stringResource(R.string.percent_value, ThemeMatcher.percentage(value))
        ),
        style = MaterialTheme.typography.bodyMedium
    )
}

@Preview
@Composable
private fun ScoreCardPreview() {
    DevTheme {
        ScoreCard(comparison = previewComparison(), modifier = Modifier.padding(16.dp))
    }
}
