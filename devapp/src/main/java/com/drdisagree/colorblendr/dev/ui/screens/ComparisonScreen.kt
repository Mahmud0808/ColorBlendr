package com.drdisagree.colorblendr.dev.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ComparableTheme
import com.drdisagree.colorblendr.dev.data.models.PendingSubmission
import com.drdisagree.colorblendr.dev.data.models.SettingKey
import com.drdisagree.colorblendr.dev.data.models.ThemeComparison
import com.drdisagree.colorblendr.dev.ui.components.EmptyState
import com.drdisagree.colorblendr.dev.ui.components.comparison.ColorDiffCard
import com.drdisagree.colorblendr.dev.ui.components.comparison.InsightsCard
import com.drdisagree.colorblendr.dev.ui.components.comparison.OverrideDiffCard
import com.drdisagree.colorblendr.dev.ui.components.comparison.ScoreCard
import com.drdisagree.colorblendr.dev.ui.components.comparison.SettingsDiffCard
import com.drdisagree.colorblendr.dev.ui.components.comparison.ThemePairHeader
import com.drdisagree.colorblendr.dev.ui.components.comparison.TokenDiffCard
import com.drdisagree.colorblendr.dev.ui.components.detail.ColorInspectorSheet
import com.drdisagree.colorblendr.dev.ui.components.detail.ExpandableSection
import com.drdisagree.colorblendr.dev.ui.components.detail.SectionHeader
import com.drdisagree.colorblendr.dev.ui.components.detail.ToolbarAction
import com.drdisagree.colorblendr.dev.ui.components.detail.animatedItem
import com.drdisagree.colorblendr.dev.ui.components.detail.screenContentPadding
import com.drdisagree.colorblendr.dev.ui.theme.DevTheme
import com.drdisagree.colorblendr.dev.utils.ThemeMatcher

@Composable
fun ComparisonScreen(
    target: ComparableTheme?,
    candidate: ComparableTheme?,
    onBack: () -> Unit,
    onPreview: (String) -> Unit,
    onOpenCandidate: (() -> Unit)?
) {
    val comparison = remember(target, candidate) {
        if (target != null && candidate != null) ThemeMatcher.compare(target, candidate) else null
    }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumFlexibleTopAppBar(
                title = { Text(text = stringResource(R.string.comparison_title)) },
                subtitle = comparison?.let {
                    {
                        Text(
                            text = stringResource(
                                R.string.comparison_subtitle,
                                it.target.name,
                                it.candidate.name
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            painter = rememberVectorPainter(Icons.AutoMirrored.Rounded.ArrowBack),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (onOpenCandidate != null) {
                        IconButton(onClick = onOpenCandidate, shapes = IconButtonDefaults.shapes()) {
                            Icon(
                                painter = rememberVectorPainter(Icons.AutoMirrored.Rounded.OpenInNew),
                                contentDescription = stringResource(R.string.open_match)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        if (comparison == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                EmptyState(text = stringResource(R.string.comparison_unavailable), icon = Icons.Rounded.Compare)
            }
            return@Scaffold
        }

        Box(modifier = Modifier.fillMaxSize()) {
            ComparisonContent(
                comparison = comparison,
                contentPadding = screenContentPadding(innerPadding, LocalLayoutDirection.current)
            )
            HorizontalFloatingToolbar(
                expanded = true,
                colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .offset(y = -FloatingToolbarDefaults.ScreenOffset)
            ) {
                ToolbarAction(
                    label = stringResource(R.string.preview),
                    icon = Icons.Rounded.Visibility,
                    onClick = { onPreview(comparison.target.payloadJson) }
                )
                ToolbarAction(
                    label = stringResource(R.string.preview_match),
                    icon = Icons.Rounded.Compare,
                    onClick = { onPreview(comparison.candidate.payloadJson) }
                )
            }
        }
    }
}

private const val MAX_INSIGHTS = 3
private val OVERRIDE_KEYS = setOf(SettingKey.COLOR_OVERRIDES, SettingKey.TOKEN_OVERRIDES)

@Composable
private fun overrideSummary(comparison: ThemeComparison): String = comparison.settings
    .filter { it.key in OVERRIDE_KEYS }
    .map { diff ->
        stringResource(
            R.string.label_value,
            stringResource(
                if (diff.key == SettingKey.COLOR_OVERRIDES) R.string.overrides_shades else R.string.overrides_tokens
            ),
            stringResource(
                R.string.dot_join,
                stringResource(R.string.label_inline, stringResource(R.string.side_this), diff.target),
                stringResource(R.string.label_inline, stringResource(R.string.side_match), diff.candidate)
            )
        )
    }
    .joinToString("\n")

@Composable
private fun ComparisonContent(comparison: ThemeComparison, contentPadding: PaddingValues) {
    var inspectTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var inspectColor by rememberSaveable { mutableStateOf<Int?>(null) }
    val onInspect: (String, Int) -> Unit = { title, color ->
        inspectTitle = title
        inspectColor = color
    }

    val title = inspectTitle
    val color = inspectColor
    if (title != null && color != null) {
        ColorInspectorSheet(
            title = title,
            color = color,
            onDismiss = {
                inspectTitle = null
                inspectColor = null
            }
        )
    }

    LazyColumn(contentPadding = contentPadding, modifier = Modifier.fillMaxSize()) {
        animatedItem(key = "pair") {
            ThemePairHeader(target = comparison.target, candidate = comparison.candidate)
        }
        animatedItem(key = "score") {
            ScoreCard(comparison = comparison, modifier = Modifier.padding(top = 12.dp))
        }
        if (comparison.insights.isNotEmpty()) {
            animatedItem(key = "insights") {
                SectionHeader(title = stringResource(R.string.insights_title))
                InsightsCard(insights = comparison.insights.take(MAX_INSIGHTS))
            }
        }
        if (comparison.colors.isNotEmpty()) {
            animatedItem(key = "colors") {
                SectionHeader(title = stringResource(R.string.colors_title))
                ColorDiffCard(
                    colors = comparison.colors,
                    matchName = comparison.candidate.name,
                    onInspect = onInspect
                )
            }
        }
        animatedItem(key = "settings") {
            SectionHeader(title = stringResource(R.string.settings_title))
            SettingsDiffCard(settings = comparison.settings.filterNot { it.key in OVERRIDE_KEYS })
        }
        if (comparison.colorOverrides.isNotEmpty() || comparison.tokenOverrides.isNotEmpty()) {
            animatedItem(key = "overrides") {
                ExpandableSection(
                    title = stringResource(R.string.section_overrides),
                    summary = overrideSummary(comparison),
                    emphasizedSummary = true,
                    modifier = Modifier.padding(top = 28.dp)
                ) {
                    if (comparison.colorOverrides.isNotEmpty()) {
                        OverrideDiffCard(
                            overrides = comparison.colorOverrides,
                            matchName = comparison.candidate.name,
                            onInspect = onInspect
                        )
                    }
                    if (comparison.tokenOverrides.isNotEmpty()) {
                        TokenDiffCard(
                            tokens = comparison.tokenOverrides,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
        animatedItem(key = "scope") {
            Text(
                text = stringResource(R.string.similar_scope_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 20.dp)
            )
        }
    }
}

@Preview
@Composable
private fun ComparisonScreenPreview() {
    val target = ThemeMatcher.toComparable(
        PendingSubmission(
            id = "a",
            name = "Ocean Breeze",
            author = "DrDisagree",
            device = "a1",
            created = 0L,
            seedColor = 0xFF51BDFF.toInt(),
            secondaryColor = null,
            tertiaryColor = null,
            payloadJson = """{"style":"TONAL_SPOT","accentSaturation":130}"""
        ),
        null
    )
    val candidate = target.copy(id = "b", name = "Sky Blue", seedColor = 0xFF6FA8DC.toInt(), isPublished = true)
    DevTheme {
        ComparisonScreen(
            target = target,
            candidate = candidate,
            onBack = {},
            onPreview = {},
            onOpenCandidate = null
        )
    }
}
