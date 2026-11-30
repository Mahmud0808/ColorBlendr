package com.drdisagree.colorblendr.dev.ui.components.comparison

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ComparableTheme
import com.drdisagree.colorblendr.dev.ui.components.detail.ThemeSwatches
import com.drdisagree.colorblendr.dev.ui.components.detail.authorLabel
import com.drdisagree.colorblendr.dev.ui.components.detail.sideShape
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme

@Composable
fun ThemePairHeader(
    target: ComparableTheme,
    candidate: ComparableTheme,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        ThemeTile(
            theme = target,
            overline = stringResource(R.string.this_submission),
            shape = sideShape(leading = true),
            modifier = Modifier.weight(1f)
        )
        ThemeTile(
            theme = candidate,
            overline = null,
            shape = sideShape(leading = false),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ThemeTile(
    theme: ComparableTheme,
    overline: String?,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxHeight()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ThemeSwatches(theme = theme, containerColor = MaterialTheme.colorScheme.surfaceContainer)
            Text(
                text = theme.name,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 12.dp)
            )
            Text(
                text = stringResource(R.string.by_author, authorLabel(theme.author)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(modifier = Modifier.padding(top = 10.dp)) {
                if (overline != null) {
                    Text(
                        text = overline,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = stringResource(
                            if (theme.isPublished) R.string.tag_published else R.string.tag_pending
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ThemePairHeaderPreview() {
    DevTheme {
        ThemePairHeader(
            target = previewComparable("a", "Ocean Breeze", 0xFF51BDFF.toInt(), published = false),
            candidate = previewComparable("b", "Sky Blue", 0xFF4FB5F5.toInt(), published = true),
            modifier = Modifier.padding(16.dp)
        )
    }
}
