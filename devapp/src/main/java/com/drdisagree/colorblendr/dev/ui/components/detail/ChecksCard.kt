package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ValidationIssue
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme

@Composable
fun ChecksCard(issues: List<ValidationIssue>, modifier: Modifier = Modifier) {
    val blocking = issues.any { it.blocking }
    val containerColor = when {
        issues.isEmpty() -> MaterialTheme.colorScheme.surfaceContainer
        blocking -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = when {
        issues.isEmpty() -> MaterialTheme.colorScheme.onSurface
        blocking -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }
    val icon = when {
        issues.isEmpty() -> Icons.Rounded.CheckCircle
        blocking -> Icons.Rounded.ErrorOutline
        else -> Icons.Rounded.WarningAmber
    }
    val title = stringResource(
        when {
            issues.isEmpty() -> R.string.checks_passed
            blocking -> R.string.checks_blocking
            else -> R.string.checks_warnings
        }
    )

    Surface(
        shape = CardShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = rememberVectorPainter(icon),
                    contentDescription = null,
                    tint = if (issues.isEmpty()) MaterialTheme.colorScheme.primary else contentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = title, style = MaterialTheme.typography.titleSmallEmphasized)
            }
            issues.sortedByDescending { it.blocking }.forEach { issue ->
                Text(
                    text = "•  ${issueText(issue)}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 34.dp, top = 6.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun ChecksCardPreview() {
    DevTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ChecksCard(issues = emptyList())
            Spacer(modifier = Modifier.size(12.dp))
            ChecksCard(issues = listOf(ValidationIssue.EMPTY_DESCRIPTION, ValidationIssue.INVALID_SEED))
            Spacer(modifier = Modifier.size(12.dp))
            ChecksCard(issues = listOf(ValidationIssue.UNKNOWN_STYLE))
        }
    }
}
