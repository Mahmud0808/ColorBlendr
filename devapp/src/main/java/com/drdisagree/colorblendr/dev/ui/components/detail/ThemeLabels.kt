package com.drdisagree.colorblendr.dev.ui.components.detail

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.drdisagree.colorblendr.dev.R
import com.drdisagree.colorblendr.dev.data.models.ColorMatch
import com.drdisagree.colorblendr.dev.data.models.ColorSlot
import com.drdisagree.colorblendr.dev.data.models.ComparisonInsight
import com.drdisagree.colorblendr.dev.data.models.SettingKey
import com.drdisagree.colorblendr.dev.data.models.SimilarityLevel
import com.drdisagree.colorblendr.dev.data.models.ValidationIssue
import com.drdisagree.colorblendr.dev.utils.ColorFormat

fun prettyStyle(style: String): String =
    style.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }

@Composable
fun specLabel(version: Int): String = when (version) {
    0 -> stringResource(R.string.detail_spec_2021)
    1 -> stringResource(R.string.detail_spec_2025)
    2 -> stringResource(R.string.detail_spec_2026)
    else -> stringResource(R.string.detail_spec_generic, version)
}

@Composable
fun tokenValueLabel(value: String): String {
    if (value.startsWith("#")) return value.uppercase()
    val shade = ColorFormat.shortShade(value.substringBefore('@'))
    val alpha = value.substringAfter('@', "").toIntOrNull(16) ?: return shade
    return stringResource(R.string.token_link_alpha, shade, alpha * 100 / 255)
}

@Composable
fun authorLabel(author: String): String = author.ifEmpty { stringResource(R.string.anonymous) }

@Composable
fun settingLabel(key: SettingKey): String = stringResource(
    when (key) {
        SettingKey.STYLE -> R.string.detail_style
        SettingKey.COLOR_SPEC -> R.string.detail_spec
        SettingKey.ACCENT_SATURATION -> R.string.detail_accent_sat
        SettingKey.BACKGROUND_SATURATION -> R.string.detail_bg_sat
        SettingKey.BACKGROUND_LIGHTNESS -> R.string.detail_bg_light
        SettingKey.MODE_SPECIFIC -> R.string.detail_mode_specific
        SettingKey.ACCENT_SATURATION_LIGHT -> R.string.detail_accent_sat_light
        SettingKey.BACKGROUND_SATURATION_LIGHT -> R.string.detail_bg_sat_light
        SettingKey.BACKGROUND_LIGHTNESS_LIGHT -> R.string.detail_bg_light_light
        SettingKey.ACCURATE_SHADES -> R.string.detail_accurate_shades
        SettingKey.PITCH_BLACK -> R.string.detail_pitch_black
        SettingKey.PITCH_BLACK_CONTAINERS -> R.string.detail_pitch_black_containers
        SettingKey.TINT_TEXT -> R.string.detail_tint_text
        SettingKey.COLOR_OVERRIDES -> R.string.detail_overrides
        SettingKey.TOKEN_OVERRIDES -> R.string.detail_token_overrides
    }
)

@Composable
fun settingValue(key: SettingKey, raw: String): String = when {
    key == SettingKey.STYLE -> raw.takeIf { it.isNotEmpty() }?.let(::prettyStyle)
        ?: stringResource(R.string.value_missing)

    key == SettingKey.COLOR_SPEC -> specLabel(raw.toIntOrNull() ?: 0)
    key.isFlag -> stringResource(if (raw.toBoolean()) R.string.value_on else R.string.value_off)
    else -> raw
}

@Composable
fun slotLabel(slot: ColorSlot): String = stringResource(
    when (slot) {
        ColorSlot.SEED -> R.string.detail_primary
        ColorSlot.SECONDARY -> R.string.detail_secondary
        ColorSlot.TERTIARY -> R.string.detail_tertiary
    }
)

@Composable
private fun slotNoun(slot: ColorSlot): String = stringResource(
    when (slot) {
        ColorSlot.SEED -> R.string.color_slot_seed
        ColorSlot.SECONDARY -> R.string.color_slot_secondary
        ColorSlot.TERTIARY -> R.string.color_slot_tertiary
    }
)

@Composable
fun matchLabel(match: ColorMatch): String = stringResource(
    when (match) {
        ColorMatch.IDENTICAL -> R.string.match_identical
        ColorMatch.IMPERCEPTIBLE -> R.string.match_imperceptible
        ColorMatch.NEAR -> R.string.match_near
        ColorMatch.SIMILAR -> R.string.match_similar
        ColorMatch.DIFFERENT -> R.string.match_different
        ColorMatch.NEUTRAL_MISMATCH -> R.string.match_neutral
        ColorMatch.MISSING -> R.string.match_missing
    }
)

@Composable
fun levelLabel(level: SimilarityLevel): String = stringResource(
    when (level) {
        SimilarityLevel.IDENTICAL -> R.string.level_identical
        SimilarityLevel.DUPLICATE -> R.string.level_duplicate
        SimilarityLevel.SIMILAR -> R.string.level_similar
        SimilarityLevel.DIFFERENT -> R.string.level_different
    }
)

@Composable
fun levelContainerColor(level: SimilarityLevel): Color = when (level) {
    SimilarityLevel.IDENTICAL -> MaterialTheme.colorScheme.errorContainer
    SimilarityLevel.DUPLICATE -> MaterialTheme.colorScheme.tertiaryContainer
    SimilarityLevel.SIMILAR -> MaterialTheme.colorScheme.secondaryContainer
    SimilarityLevel.DIFFERENT -> MaterialTheme.colorScheme.surfaceContainerHigh
}

@Composable
fun levelContentColor(level: SimilarityLevel): Color = when (level) {
    SimilarityLevel.IDENTICAL -> MaterialTheme.colorScheme.onErrorContainer
    SimilarityLevel.DUPLICATE -> MaterialTheme.colorScheme.onTertiaryContainer
    SimilarityLevel.SIMILAR -> MaterialTheme.colorScheme.onSecondaryContainer
    SimilarityLevel.DIFFERENT -> MaterialTheme.colorScheme.onSurface
}

@Composable
fun issueText(issue: ValidationIssue): String = stringResource(
    when (issue) {
        ValidationIssue.INVALID_JSON -> R.string.issue_invalid_json
        ValidationIssue.UNKNOWN_SCHEMA -> R.string.issue_unknown_schema
        ValidationIssue.PAYLOAD_TOO_LARGE -> R.string.issue_too_large
        ValidationIssue.V2_KEYS_IN_V1 -> R.string.issue_v2_keys
        ValidationIssue.EMPTY_NAME -> R.string.issue_empty_name
        ValidationIssue.EMPTY_DESCRIPTION -> R.string.issue_empty_description
        ValidationIssue.UNKNOWN_STYLE -> R.string.issue_unknown_style
        ValidationIssue.INVALID_SEED -> R.string.issue_invalid_seed
        ValidationIssue.INVALID_ACCENT -> R.string.issue_invalid_accent
        ValidationIssue.SLIDER_OUT_OF_RANGE -> R.string.issue_slider_range
        ValidationIssue.SPEC_OUT_OF_RANGE -> R.string.issue_spec_range
        ValidationIssue.INVALID_OVERRIDE_KEY -> R.string.issue_override_key
        ValidationIssue.INVALID_TOKEN_OVERRIDE -> R.string.issue_token_override
        ValidationIssue.INVALID_ENGINE_VERSION -> R.string.issue_engine
        ValidationIssue.INVALID_FLAG -> R.string.issue_invalid_flag
    }
)

@Composable
fun insightText(insight: ComparisonInsight): String = when (insight) {
    ComparisonInsight.Identical -> stringResource(R.string.insight_identical)
    ComparisonInsight.SameSeedSettingsDiffer -> stringResource(R.string.insight_same_seed)
    ComparisonInsight.SettingsIdentical -> stringResource(R.string.insight_settings_identical)
    is ComparisonInsight.MainColorDifference -> stringResource(
        R.string.insight_main_color,
        slotNoun(insight.slot),
        ColorFormat.oneDecimal(insight.deltaE)
    )

    is ComparisonInsight.MainSettingDifference -> stringResource(
        R.string.insight_main_setting,
        settingLabel(insight.key)
    )

    is ComparisonInsight.Warmth -> stringResource(
        if (insight.warmer) R.string.insight_warmer else R.string.insight_cooler,
        insight.degrees
    )

    is ComparisonInsight.Vividness -> stringResource(
        if (insight.moreVivid) R.string.insight_more_vivid else R.string.insight_more_muted,
        insight.amount
    )

    is ComparisonInsight.Lightness -> stringResource(
        if (insight.lighter) R.string.insight_lighter else R.string.insight_darker,
        insight.amount
    )

    is ComparisonInsight.NeutralMismatch -> stringResource(R.string.insight_neutral, slotNoun(insight.slot))
    is ComparisonInsight.AccentPresence -> stringResource(
        if (insight.addedByTarget) R.string.insight_accent_added else R.string.insight_accent_missing,
        slotNoun(insight.slot)
    )

    is ComparisonInsight.StyleDiffers -> stringResource(
        R.string.insight_style,
        prettyStyle(insight.target),
        prettyStyle(insight.candidate)
    )

    is ComparisonInsight.OverrideSummary -> stringResource(
        R.string.insight_overrides,
        insight.same,
        insight.different,
        insight.onlyTarget,
        insight.onlyCandidate
    )
}
