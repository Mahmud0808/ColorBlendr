package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val SCREEN_MARGIN = 16.dp
private val TOOLBAR_SPACE = 120.dp

fun LazyListScope.animatedItem(key: String, content: @Composable () -> Unit) {
    item(key = key) {
        Column(modifier = Modifier.animateItem()) {
            content()
        }
    }
}

fun screenContentPadding(
    innerPadding: PaddingValues,
    layoutDirection: LayoutDirection,
    top: Dp = 8.dp
): PaddingValues = PaddingValues(
    start = innerPadding.calculateStartPadding(layoutDirection) + SCREEN_MARGIN,
    end = innerPadding.calculateEndPadding(layoutDirection) + SCREEN_MARGIN,
    top = innerPadding.calculateTopPadding() + top,
    bottom = innerPadding.calculateBottomPadding() + TOOLBAR_SPACE
)
