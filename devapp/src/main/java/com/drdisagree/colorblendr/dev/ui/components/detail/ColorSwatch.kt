package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.annotation.ColorInt
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme

@Composable
fun ColorSwatch(
    @ColorInt color: Int?,
    size: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    ringWidth: Dp = 1.dp,
    gapColor: Color = Color.Transparent,
    contentDescription: String? = null,
    onClick: (() -> Unit)? = null
) {
    val fill = color?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceContainerHighest
    Box(
        modifier = modifier
            .then(if (onClick != null) Modifier.minimumInteractiveComponentSize() else Modifier)
            .size(size)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                }
            )
            .background(gapColor)
            .border(ringWidth, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(ringWidth + 2.dp)
            .clip(shape)
            .background(fill)
    )
}

@Preview
@Composable
private fun ColorSwatchPreview() {
    DevTheme {
        Row(modifier = Modifier.padding(16.dp)) {
            ColorSwatch(color = 0xFF51BDFF.toInt(), size = 64.dp)
            Spacer(modifier = Modifier.width(12.dp))
            ColorSwatch(color = 0xFF7C4DFF.toInt(), size = 64.dp)
            Spacer(modifier = Modifier.width(12.dp))
            ColorSwatch(color = null, size = 64.dp)
        }
    }
}
