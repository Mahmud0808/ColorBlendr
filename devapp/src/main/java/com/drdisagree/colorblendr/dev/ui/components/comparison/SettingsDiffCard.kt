package com.drdisagree.colorblendr.dev.ui.components.comparison

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.SettingDiff
import com.drdisagree.colorblendr.dev.ui.components.detail.ExpandableSection
import com.drdisagree.colorblendr.dev.ui.components.detail.groupedShape
import com.drdisagree.colorblendr.dev.ui.components.detail.settingLabel
import com.drdisagree.colorblendr.dev.ui.components.detail.settingValue
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme

@Composable
fun SettingsDiffCard(
    settings: List<SettingDiff>,
    modifier: Modifier = Modifier
) {
    val different = settings.filterNot { it.isSame }.sortedByDescending { it.pointsLost }
    val same = settings.filter { it.isSame }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = modifier.fillMaxWidth()) {
        if (different.isNotEmpty()) {
            Row(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 6.dp)) {
                Spacer(modifier = Modifier.weight(1f))
                ColumnLabel(text = stringResource(R.string.side_this), modifier = Modifier.weight(0.8f))
                ColumnLabel(text = stringResource(R.string.side_match), modifier = Modifier.weight(0.8f))
            }
        }
        different.forEachIndexed { index, diff ->
            Surface(
                shape = groupedShape(index, different.size),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = settingLabel(diff.key),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        ValueText(text = settingValue(diff.key, diff.target), modifier = Modifier.weight(0.8f))
                        ValueText(text = settingValue(diff.key, diff.candidate), modifier = Modifier.weight(0.8f))
                    }
                }
            }
        }
        if (same.isNotEmpty()) {
            ExpandableSection(
                title = pluralStringResource(R.plurals.settings_identical_count, same.size, same.size),
                modifier = Modifier.padding(top = if (different.isEmpty()) 0.dp else 10.dp)
            ) {
                same.forEach { diff ->
                    Row(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(
                            text = settingLabel(diff.key),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = settingValue(diff.key, diff.target),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun ValueText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        modifier = modifier
    )
}

@Preview
@Composable
private fun SettingsDiffCardPreview() {
    DevTheme {
        SettingsDiffCard(
            settings = previewComparison().settings,
            modifier = Modifier.padding(16.dp)
        )
    }
}
