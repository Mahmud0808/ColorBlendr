package com.drdisagree.colorblendr.dev.data.models

sealed class ComparisonInsight {

    val isMatch: Boolean
        get() = when (this) {
            Identical, SameSeedSettingsDiffer, SettingsIdentical -> true
            is OverrideSummary -> different == 0 && onlyTarget == 0 && onlyCandidate == 0
            else -> false
        }

    data object Identical : ComparisonInsight()
    data object SameSeedSettingsDiffer : ComparisonInsight()
    data object SettingsIdentical : ComparisonInsight()
    data class MainColorDifference(val slot: ColorSlot, val deltaE: Float) : ComparisonInsight()
    data class MainSettingDifference(val key: SettingKey) : ComparisonInsight()
    data class Warmth(val warmer: Boolean, val degrees: Int) : ComparisonInsight()
    data class Vividness(val moreVivid: Boolean, val amount: Int) : ComparisonInsight()
    data class Lightness(val lighter: Boolean, val amount: Int) : ComparisonInsight()
    data class NeutralMismatch(val slot: ColorSlot) : ComparisonInsight()
    data class AccentPresence(val slot: ColorSlot, val addedByTarget: Boolean) : ComparisonInsight()
    data class StyleDiffers(val target: String, val candidate: String) : ComparisonInsight()
    data class OverrideSummary(
        val same: Int,
        val different: Int,
        val onlyTarget: Int,
        val onlyCandidate: Int
    ) : ComparisonInsight()
}
