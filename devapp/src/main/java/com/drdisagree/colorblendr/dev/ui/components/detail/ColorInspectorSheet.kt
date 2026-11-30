package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.annotation.ColorInt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ColorFormat
import com.drdisagree.colorblendr.dev.utils.PerceptualColor

@Composable
fun ColorInspectorSheet(
    title: String,
    @ColorInt color: Int,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        ),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        ColorInspectorContent(title = title, color = color)
    }
}

@Composable
private fun ColorInspectorContent(title: String, @ColorInt color: Int) {
    val copy = rememberCopyAction()
    val rgb = ColorFormat.channels(color)
    val hsl = ColorFormat.rounded(PerceptualColor.hsl(color))
    val lch = ColorFormat.rounded(PerceptualColor.lch(color))
    val rows = listOf(
        stringResource(R.string.color_hex) to ColorFormat.hex(color),
        stringResource(R.string.color_rgb) to stringResource(R.string.rgb_value, rgb[0], rgb[1], rgb[2]),
        stringResource(R.string.color_hsl) to stringResource(R.string.hsl_value, hsl[0], hsl[1], hsl[2]),
        stringResource(R.string.color_lch) to stringResource(R.string.lch_value, lch[0], lch[1], lch[2])
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .background(Color(color), MaterialTheme.shapes.extraLarge)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            rows.forEachIndexed { index, (label, value) ->
                Surface(
                    onClick = { copy(value) },
                    shape = groupedShape(index, rows.size),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.3f)
                        )
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(0.7f)
                        )
                        Icon(
                            painter = rememberVectorPainter(Icons.Rounded.ContentCopy),
                            contentDescription = stringResource(R.string.copy),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.color_lch_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, start = 4.dp, end = 4.dp)
        )
    }
}

@Preview
@Composable
private fun ColorInspectorContentPreview() {
    DevTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
            ColorInspectorContent(title = "Seed", color = 0xFF51BDFF.toInt())
        }
    }
}
