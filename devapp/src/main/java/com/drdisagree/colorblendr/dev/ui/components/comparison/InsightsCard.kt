package com.drdisagree.colorblendr.dev.ui.components.comparison

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChangeCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.data.models.ComparisonInsight
import com.drdisagree.colorblendr.dev.ui.components.detail.CardShape
import com.drdisagree.colorblendr.dev.ui.components.detail.insightText
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme

@Composable
fun InsightsCard(insights: List<ComparisonInsight>, modifier: Modifier = Modifier) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(20.dp)
        ) {
            insights.sortedBy { !it.isMatch }.forEach { insight ->
                val accent = if (insight.isMatch) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.tertiary
                }
                Row {
                    Icon(
                        painter = rememberVectorPainter(
                            if (insight.isMatch) Icons.Rounded.CheckCircle else Icons.Rounded.ChangeCircle
                        ),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = highlighted(insightText(insight), accent),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

private const val HIGHLIGHT_MARK = '*'

private fun highlighted(text: String, color: Color): AnnotatedString = buildAnnotatedString {
    text.split(HIGHLIGHT_MARK).forEachIndexed { index, part ->
        if (index % 2 == 1) {
            withStyle(SpanStyle(color = color, fontWeight = FontWeight.SemiBold)) { append(part) }
        } else {
            append(part)
        }
    }
}

@Preview
@Composable
private fun InsightsCardPreview() {
    DevTheme {
        InsightsCard(insights = previewComparison().insights, modifier = Modifier.padding(16.dp))
    }
}
