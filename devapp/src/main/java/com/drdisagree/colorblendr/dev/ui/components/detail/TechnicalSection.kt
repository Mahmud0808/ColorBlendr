package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.PendingSubmission
import com.drdisagree.colorblendr.dev.data.models.ThemePayload
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ThemePayloadDecoder

@Composable
fun TechnicalSection(
    item: PendingSubmission,
    payload: ThemePayload?,
    onViewPayload: () -> Unit,
    modifier: Modifier = Modifier
) {
    val copy = rememberCopyAction()
    val size = remember(item.payloadJson) { item.payloadJson.toByteArray().size }

    ExpandableSection(
        title = stringResource(R.string.section_technical),
        summary = payload?.let { schemaLabel(it) },
        modifier = modifier
    ) {
        TechnicalRow(
            label = stringResource(R.string.device),
            value = item.device,
            monospace = true,
            onCopy = { copy(item.device) }
        )
        TechnicalRow(
            label = stringResource(R.string.detail_id),
            value = item.id,
            monospace = true,
            onCopy = { copy(item.id) }
        )
        if (payload != null) {
            TechnicalRow(
                label = stringResource(R.string.detail_schema),
                value = schemaLabel(payload)
            )
            TechnicalRow(
                label = stringResource(R.string.detail_engine),
                value = stringResource(R.string.version_value, payload.engineVersion)
            )
            TechnicalRow(label = stringResource(R.string.detail_spec), value = specLabel(payload.colorSpecVersion))
        }
        TechnicalRow(
            label = stringResource(R.string.detail_payload_size),
            value = stringResource(R.string.bytes_value, size)
        )
        FilledTonalButton(
            onClick = onViewPayload,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Icon(
                painter = rememberVectorPainter(Icons.Rounded.Code),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.view_payload))
        }
    }
}

@Composable
private fun TechnicalRow(
    label: String,
    value: String,
    monospace: Boolean = false,
    onCopy: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .then(if (onCopy != null) Modifier.clickable(onClick = onCopy) else Modifier)
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = if (monospace) FontFamily.Monospace else null,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
        if (onCopy != null) {
            Icon(
                painter = rememberVectorPainter(Icons.Rounded.ContentCopy),
                contentDescription = stringResource(R.string.copy_id),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(18.dp)
            )
        }
    }
}

@Preview
@Composable
private fun TechnicalSectionPreview() {
    val json = """{"schemaVersion":2,"engineVersion":2,"colorSpecVersion":2}"""
    DevTheme {
        TechnicalSection(
            item = PendingSubmission(
                id = "ocean-breeze-abc123",
                name = "Ocean Breeze",
                author = "",
                device = "a1b2c3",
                created = 0L,
                seedColor = null,
                secondaryColor = null,
                tertiaryColor = null,
                payloadJson = json
            ),
            payload = ThemePayloadDecoder.decode(json),
            onViewPayload = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
