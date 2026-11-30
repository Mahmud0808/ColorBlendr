package com.drdisagree.colorblendr.dev.utils

import com.drdisagree.colorblendr.dev.data.models.ColorMatch
import com.drdisagree.colorblendr.dev.data.models.ColorSlot
import com.drdisagree.colorblendr.dev.data.models.ComparisonInsight
import com.drdisagree.colorblendr.dev.data.models.SettingKey
import com.drdisagree.colorblendr.dev.data.models.ThemeComparison
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

object ComparisonInsights {

    private const val WARM_HUE = 50f
    private const val HUE_SHIFT_THRESHOLD = 15f
    private const val CHROMA_SHIFT_THRESHOLD = 10f
    private const val LIGHTNESS_SHIFT_THRESHOLD = 15f
    private const val MAIN_DIFFERENCE_SHARE = 0.4f
    private const val MIN_POINTS = 1f
    private const val WARMTH_MARGIN = 5f

    private val SAME_COLOR = setOf(ColorMatch.IDENTICAL, ColorMatch.IMPERCEPTIBLE)

    fun of(comparison: ThemeComparison): List<ComparisonInsight> = buildList {
        val settingsSame = comparison.settings.all { it.isSame }
        val colorsSame = comparison.colors.all { it.match == ColorMatch.IDENTICAL }
        if (settingsSame && colorsSame) {
            add(ComparisonInsight.Identical)
            return@buildList
        }

        val seed = comparison.colors.find { it.slot == ColorSlot.SEED }
        if (settingsSame) {
            add(ComparisonInsight.SettingsIdentical)
        } else if (seed != null && seed.match in SAME_COLOR &&
            comparison.settingsPointsLost > comparison.palettePointsLost
        ) {
            add(ComparisonInsight.SameSeedSettingsDiffer)
        }

        mainDifference(comparison)?.let(::add)

        comparison.settings
            .find { it.key == SettingKey.STYLE && !it.isSame }
            ?.let { add(ComparisonInsight.StyleDiffers(it.target, it.candidate)) }

        if (seed?.target != null && seed.candidate != null && seed.match !in SAME_COLOR) {
            seed.hueShift?.takeIf { abs(it) >= HUE_SHIFT_THRESHOLD }?.let {
                val targetWarmth = distanceToWarm(PerceptualColor.lch(seed.target)[2])
                val candidateWarmth = distanceToWarm(PerceptualColor.lch(seed.candidate)[2])
                if (abs(targetWarmth - candidateWarmth) >= WARMTH_MARGIN) {
                    add(
                        ComparisonInsight.Warmth(
                            warmer = targetWarmth < candidateWarmth,
                            degrees = abs(it).roundToInt()
                        )
                    )
                }
            }
            seed.chromaShift?.takeIf { abs(it) >= CHROMA_SHIFT_THRESHOLD }?.let {
                add(ComparisonInsight.Vividness(moreVivid = it > 0f, amount = abs(it).roundToInt()))
            }
            seed.lightnessShift?.takeIf { abs(it) >= LIGHTNESS_SHIFT_THRESHOLD }?.let {
                add(ComparisonInsight.Lightness(lighter = it > 0f, amount = abs(it).roundToInt()))
            }
        }

        comparison.colors
            .filter { it.match == ColorMatch.NEUTRAL_MISMATCH }
            .forEach { add(ComparisonInsight.NeutralMismatch(it.slot)) }

        comparison.colors
            .filter { it.match == ColorMatch.MISSING && it.slot != ColorSlot.SEED }
            .forEach { add(ComparisonInsight.AccentPresence(it.slot, addedByTarget = it.target != null)) }

        val overrides = comparison.colorOverrides
        if (overrides.isNotEmpty()) {
            add(
                ComparisonInsight.OverrideSummary(
                    same = overrides.count { it.target != null && it.target == it.candidate },
                    different = overrides.count {
                        it.target != null && it.candidate != null && it.target != it.candidate
                    },
                    onlyTarget = overrides.count { it.candidate == null },
                    onlyCandidate = overrides.count { it.target == null }
                )
            )
        }
    }

    private fun mainDifference(comparison: ThemeComparison): ComparisonInsight? {
        val totalLost = 100f - comparison.score * 100f
        if (totalLost < MIN_POINTS) return null

        val worstColor = comparison.colors
            .filter { it.match != ColorMatch.MISSING }
            .maxByOrNull { it.pointsLost }
        val worstSetting = comparison.settings.maxByOrNull { it.pointsLost }
        val colorPoints = worstColor?.pointsLost ?: 0f
        val settingPoints = worstSetting?.pointsLost ?: 0f
        val points = maxOf(colorPoints, settingPoints)
        if (points < MIN_POINTS || points < totalLost * MAIN_DIFFERENCE_SHARE) return null

        return if (worstColor != null && colorPoints >= settingPoints) {
            ComparisonInsight.MainColorDifference(worstColor.slot, worstColor.deltaE ?: 0f)
        } else {
            worstSetting?.let { ComparisonInsight.MainSettingDifference(it.key) }
        }
    }

    private fun distanceToWarm(hue: Float): Float {
        val distance = abs(hue - WARM_HUE)
        return min(distance, 360f - distance)
    }
}
