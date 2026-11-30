package com.drdisagree.colorblendr.dev.data.models

data class ThemeComparison(
    val target: ComparableTheme,
    val candidate: ComparableTheme,
    val score: Float,
    val percentage: Int,
    val paletteSimilarity: Float,
    val settingsSimilarity: Float,
    val palettePointsLost: Float,
    val settingsPointsLost: Float,
    val colors: List<ColorSlotDiff>,
    val settings: List<SettingDiff>,
    val colorOverrides: List<OverrideDiff>,
    val tokenOverrides: List<TokenDiff>,
    val insights: List<ComparisonInsight>
) {
    val level: SimilarityLevel
        get() = SimilarityLevel.of(percentage)
}
