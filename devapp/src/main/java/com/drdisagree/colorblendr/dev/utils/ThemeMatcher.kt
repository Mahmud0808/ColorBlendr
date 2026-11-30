package com.drdisagree.colorblendr.dev.utils

import androidx.annotation.ColorInt
import com.drdisagree.colorblendr.dev.data.models.ColorMatch
import com.drdisagree.colorblendr.dev.data.models.ColorSlot
import com.drdisagree.colorblendr.dev.data.models.ColorSlotDiff
import com.drdisagree.colorblendr.dev.data.models.ComparableTheme
import com.drdisagree.colorblendr.dev.data.models.MatchResult
import com.drdisagree.colorblendr.dev.data.models.OverrideDiff
import com.drdisagree.colorblendr.dev.data.models.PendingSubmission
import com.drdisagree.colorblendr.dev.data.models.SettingDiff
import com.drdisagree.colorblendr.dev.data.models.SettingKey
import com.drdisagree.colorblendr.dev.data.models.ThemeComparison
import com.drdisagree.colorblendr.dev.data.models.ThemePayload
import com.drdisagree.colorblendr.dev.data.models.TokenDiff
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min

object ThemeMatcher {

    const val MATCH_THRESHOLD = 0.85f
    const val SIMILAR_LIMIT = 3

    private const val SETTINGS_FLOOR = 0.55f
    private const val SETTINGS_SHARE = 1f - SETTINGS_FLOOR

    private const val SEED_WEIGHT = 0.7f
    private const val ACCENT_WEIGHT = 0.15f

    private const val HUE_WEIGHT = 0.6f
    private const val CHROMA_WEIGHT = 0.3f
    private const val LIGHTNESS_WEIGHT = 0.1f

    private const val NEUTRAL_CHROMA = 12f
    private const val HUE_TOLERANCE = 45f
    private const val CHROMA_TOLERANCE = 40f
    private const val LIGHTNESS_TOLERANCE = 50f
    private const val SLIDER_TOLERANCE = 50f

    private const val STYLE_WEIGHT = 3f
    private const val SLIDER_WEIGHT = 2f
    private const val PITCH_BLACK_WEIGHT = 2f
    private const val OVERRIDE_WEIGHT = 3f
    private const val MINOR_WEIGHT = 1f

    private const val IMPERCEPTIBLE_DELTA_E = 1f
    private const val NEAR_DELTA_E = 3f
    private const val SIMILAR_DELTA_E = 8f

    private class Slot(val slot: ColorSlot, val a: Int?, val b: Int?, val weight: Float) {
        val present: Boolean = a != null || b != null

        val similarity: Float by lazy { if (a == null || b == null) 0f else colorSimilarity(a, b) }
    }

    private class Field(
        val key: SettingKey,
        val a: String,
        val b: String,
        val similarity: Float,
        val weight: Float
    )

    fun toComparable(
        item: PendingSubmission,
        payload: ThemePayload?
    ): ComparableTheme {
        val p = payload ?: ThemePayloadDecoder.decode(item.payloadJson)
        return ComparableTheme(
            id = item.id,
            name = item.name,
            author = item.author,
            description = p?.description.orEmpty(),
            seedColor = item.seedColor,
            secondaryColor = item.secondaryColor,
            tertiaryColor = item.tertiaryColor,
            style = p?.style.orEmpty(),
            colorSpecVersion = p?.colorSpecVersion ?: 0,
            accentSaturation = p?.accentSaturation ?: 100,
            backgroundSaturation = p?.backgroundSaturation ?: 100,
            backgroundLightness = p?.backgroundLightness ?: 100,
            modeSpecificThemes = p?.modeSpecificThemes ?: false,
            accentSaturationLight = p?.accentSaturationLight ?: (p?.accentSaturation ?: 100),
            backgroundSaturationLight = p?.backgroundSaturationLight ?: (p?.backgroundSaturation ?: 100),
            backgroundLightnessLight = p?.backgroundLightnessLight ?: (p?.backgroundLightness ?: 100),
            accurateShades = p?.accurateShades ?: true,
            pitchBlack = p?.pitchBlack ?: false,
            tintText = p?.tintText ?: true,
            colorOverrides = p?.colorOverrides ?: emptyMap(),
            tokenOverrides = p?.tokenOverrides ?: emptyMap(),
            pitchBlackContainers = p?.pitchBlackContainers ?: false,
            payloadJson = item.payloadJson,
            isPublished = false
        )
    }

    fun findBestMatch(
        target: PendingSubmission,
        candidates: List<ComparableTheme>,
        threshold: Float = MATCH_THRESHOLD
    ): MatchResult? = findMatches(toComparable(target, null), candidates, limit = 1)
        .firstOrNull()
        ?.takeIf { it.score >= threshold }

    fun findMatches(
        target: ComparableTheme,
        candidates: List<ComparableTheme>,
        limit: Int = SIMILAR_LIMIT
    ): List<MatchResult> = candidates
        .asSequence()
        .filter { it.id != target.id }
        .map { candidate ->
            val score = calculateSimilarity(target, candidate)
            MatchResult(candidate, score, percentage(score))
        }
        .filter { it.score > 0f }
        .sortedByDescending { it.score }
        .take(limit)
        .toList()

    fun calculateSimilarity(t1: ComparableTheme, t2: ComparableTheme): Float {
        val paletteSimilarity = paletteSimilarity(slots(t1, t2))
        if (paletteSimilarity <= 0f) return 0f
        return score(paletteSimilarity, settingsSimilarity(fields(t1, t2)))
    }

    fun compare(target: ComparableTheme, candidate: ComparableTheme): ThemeComparison {
        val slots = slots(target, candidate)
        val fields = fields(target, candidate)
        val palette = paletteSimilarity(slots)
        val settings = settingsSimilarity(fields)
        val score = if (palette <= 0f) 0f else score(palette, settings)

        val slotWeight = slots.filter { it.present }.sumOf { it.weight.toDouble() }.toFloat()
        val fieldWeight = fields.sumOf { it.weight.toDouble() }.toFloat()

        val colors = slots.filter { it.present }.map { slot ->
            val lost = if (slotWeight == 0f) 0f else slot.weight * (1f - slot.similarity) / slotWeight
            colorDiff(slot, slot.weight / slotWeight, lost * 100f)
        }
        val settingDiffs = fields.map { field ->
            val lost = if (fieldWeight == 0f) {
                0f
            } else {
                SETTINGS_SHARE * palette * field.weight * (1f - field.similarity) / fieldWeight
            }
            SettingDiff(
                key = field.key,
                target = field.a,
                candidate = field.b,
                weight = field.weight,
                similarity = field.similarity,
                pointsLost = lost * 100f
            )
        }

        val comparison = ThemeComparison(
            target = target,
            candidate = candidate,
            score = score,
            percentage = percentage(score),
            paletteSimilarity = palette,
            settingsSimilarity = settings,
            palettePointsLost = (1f - palette) * 100f,
            settingsPointsLost = SETTINGS_SHARE * palette * (1f - settings) * 100f,
            colors = colors,
            settings = settingDiffs,
            colorOverrides = overrideDiffs(target.colorOverrides, candidate.colorOverrides),
            tokenOverrides = tokenDiffs(target.tokenOverrides, candidate.tokenOverrides),
            insights = emptyList()
        )
        return comparison.copy(insights = ComparisonInsights.of(comparison))
    }

    fun percentage(score: Float): Int =
        if (score >= 1f) 100 else floor(score * 100f).toInt().coerceIn(0, 99)

    private fun score(palette: Float, settings: Float): Float =
        (palette * (SETTINGS_FLOOR + SETTINGS_SHARE * settings)).coerceIn(0f, 1f)

    private fun slots(t1: ComparableTheme, t2: ComparableTheme): List<Slot> = listOf(
        Slot(ColorSlot.SEED, t1.seedColor, t2.seedColor, SEED_WEIGHT),
        Slot(ColorSlot.SECONDARY, t1.secondaryColor, t2.secondaryColor, ACCENT_WEIGHT),
        Slot(ColorSlot.TERTIARY, t1.tertiaryColor, t2.tertiaryColor, ACCENT_WEIGHT)
    )

    private fun paletteSimilarity(slots: List<Slot>): Float {
        var weighted = 0f
        var totalWeight = 0f
        for (slot in slots) {
            if (!slot.present) continue
            totalWeight += slot.weight
            weighted += slot.weight * slot.similarity
        }
        if (totalWeight == 0f) return 1f
        return weighted / totalWeight
    }

    private fun fields(t1: ComparableTheme, t2: ComparableTheme): List<Field> = buildList {
        fun flag(key: SettingKey, a: Boolean, b: Boolean, weight: Float) =
            add(Field(key, a.toString(), b.toString(), if (a == b) 1f else 0f, weight))

        fun slider(key: SettingKey, a: Int, b: Int) =
            add(Field(key, a.toString(), b.toString(), sliderSimilarity(a, b), SLIDER_WEIGHT))

        add(
            Field(
                SettingKey.STYLE,
                t1.style,
                t2.style,
                if (t1.style.equals(t2.style, ignoreCase = true)) 1f else 0f,
                STYLE_WEIGHT
            )
        )
        add(
            Field(
                SettingKey.COLOR_SPEC,
                t1.colorSpecVersion.toString(),
                t2.colorSpecVersion.toString(),
                if (t1.colorSpecVersion == t2.colorSpecVersion) 1f else 0f,
                MINOR_WEIGHT
            )
        )
        slider(SettingKey.ACCENT_SATURATION, t1.accentSaturation, t2.accentSaturation)
        slider(SettingKey.BACKGROUND_SATURATION, t1.backgroundSaturation, t2.backgroundSaturation)
        slider(SettingKey.BACKGROUND_LIGHTNESS, t1.backgroundLightness, t2.backgroundLightness)
        flag(SettingKey.MODE_SPECIFIC, t1.modeSpecificThemes, t2.modeSpecificThemes, MINOR_WEIGHT)

        if (t1.modeSpecificThemes || t2.modeSpecificThemes) {
            slider(SettingKey.ACCENT_SATURATION_LIGHT, t1.accentSaturationLight, t2.accentSaturationLight)
            slider(
                SettingKey.BACKGROUND_SATURATION_LIGHT,
                t1.backgroundSaturationLight,
                t2.backgroundSaturationLight
            )
            slider(
                SettingKey.BACKGROUND_LIGHTNESS_LIGHT,
                t1.backgroundLightnessLight,
                t2.backgroundLightnessLight
            )
        }

        flag(SettingKey.ACCURATE_SHADES, t1.accurateShades, t2.accurateShades, MINOR_WEIGHT)
        flag(SettingKey.PITCH_BLACK, t1.pitchBlack, t2.pitchBlack, PITCH_BLACK_WEIGHT)
        flag(
            SettingKey.PITCH_BLACK_CONTAINERS,
            t1.pitchBlackContainers,
            t2.pitchBlackContainers,
            MINOR_WEIGHT
        )
        flag(SettingKey.TINT_TEXT, t1.tintText, t2.tintText, MINOR_WEIGHT)

        val overrideKeys = t1.colorOverrides.keys + t2.colorOverrides.keys
        if (overrideKeys.isNotEmpty()) {
            var overrideScore = 0f
            for (key in overrideKeys) {
                val o1 = t1.colorOverrides[key]
                val o2 = t2.colorOverrides[key]
                overrideScore += if (o1 == null || o2 == null) 0f else colorSimilarity(o1, o2)
            }
            add(
                Field(
                    SettingKey.COLOR_OVERRIDES,
                    t1.colorOverrides.size.toString(),
                    t2.colorOverrides.size.toString(),
                    overrideScore / overrideKeys.size,
                    OVERRIDE_WEIGHT
                )
            )
        }

        val tokenKeys = t1.tokenOverrides.keys + t2.tokenOverrides.keys
        if (tokenKeys.isNotEmpty()) {
            val matching = tokenKeys.count { t1.tokenOverrides[it] == t2.tokenOverrides[it] }
            add(
                Field(
                    SettingKey.TOKEN_OVERRIDES,
                    t1.tokenOverrides.size.toString(),
                    t2.tokenOverrides.size.toString(),
                    matching.toFloat() / tokenKeys.size,
                    OVERRIDE_WEIGHT
                )
            )
        }
    }

    private fun settingsSimilarity(fields: List<Field>): Float {
        var weighted = 0f
        var totalWeight = 0f
        for (field in fields) {
            totalWeight += field.weight
            weighted += field.weight * field.similarity
        }
        if (totalWeight == 0f) return 1f
        return weighted / totalWeight
    }

    private fun colorDiff(slot: Slot, weight: Float, pointsLost: Float): ColorSlotDiff {
        val a = slot.a
        val b = slot.b
        if (a == null || b == null) {
            return ColorSlotDiff(
                slot = slot.slot,
                target = a,
                candidate = b,
                weight = weight,
                similarity = 0f,
                deltaE = null,
                hueShift = null,
                chromaShift = null,
                lightnessShift = null,
                match = ColorMatch.MISSING,
                pointsLost = pointsLost
            )
        }

        val lchA = PerceptualColor.lch(a)
        val lchB = PerceptualColor.lch(b)
        val deltaE = PerceptualColor.deltaE2000(a, b)
        val bothChromatic = lchA[1] >= NEUTRAL_CHROMA && lchB[1] >= NEUTRAL_CHROMA
        return ColorSlotDiff(
            slot = slot.slot,
            target = a,
            candidate = b,
            weight = weight,
            similarity = slot.similarity,
            deltaE = deltaE,
            hueShift = if (bothChromatic) signedHueDelta(lchB[2], lchA[2]) else null,
            chromaShift = lchA[1] - lchB[1],
            lightnessShift = lchA[0] - lchB[0],
            match = colorMatch(a, b, deltaE, lchA[1], lchB[1]),
            pointsLost = pointsLost
        )
    }

    private fun colorMatch(a: Int, b: Int, deltaE: Float, chromaA: Float, chromaB: Float): ColorMatch =
        when {
            a == b -> ColorMatch.IDENTICAL
            (chromaA < NEUTRAL_CHROMA) != (chromaB < NEUTRAL_CHROMA) -> ColorMatch.NEUTRAL_MISMATCH
            deltaE < IMPERCEPTIBLE_DELTA_E -> ColorMatch.IMPERCEPTIBLE
            deltaE < NEAR_DELTA_E -> ColorMatch.NEAR
            deltaE < SIMILAR_DELTA_E -> ColorMatch.SIMILAR
            else -> ColorMatch.DIFFERENT
        }

    private fun overrideDiffs(a: Map<String, Int>, b: Map<String, Int>): List<OverrideDiff> =
        (a.keys + b.keys).sortedWith(ColorFormat.shadeOrder).map { key ->
            val first = a[key]
            val second = b[key]
            OverrideDiff(
                key = key,
                target = first,
                candidate = second,
                similarity = if (first == null || second == null) 0f else colorSimilarity(first, second),
                deltaE = if (first == null || second == null) null else PerceptualColor.deltaE2000(first, second)
            )
        }

    private fun tokenDiffs(a: Map<String, String>, b: Map<String, String>): List<TokenDiff> =
        (a.keys + b.keys).sorted().map { key -> TokenDiff(key, a[key], b[key]) }

    private fun signedHueDelta(from: Float, to: Float): Float {
        val delta = (to - from) % 360f
        return when {
            delta > 180f -> delta - 360f
            delta < -180f -> delta + 360f
            else -> delta
        }
    }

    private fun colorSimilarity(@ColorInt c1: Int, @ColorInt c2: Int): Float {
        if (c1 == c2) return 1f

        val lch1 = PerceptualColor.lch(c1)
        val lch2 = PerceptualColor.lch(c2)
        val neutral1 = lch1[1] < NEUTRAL_CHROMA
        val neutral2 = lch2[1] < NEUTRAL_CHROMA

        val hueSimilarity = when {
            neutral1 && neutral2 -> 1f
            neutral1 != neutral2 -> 0f
            else -> {
                val distance = abs(lch1[2] - lch2[2])
                ratio(min(distance, 360f - distance), HUE_TOLERANCE)
            }
        }
        val chromaSimilarity = ratio(abs(lch1[1] - lch2[1]), CHROMA_TOLERANCE)
        val lightnessSimilarity = ratio(abs(lch1[0] - lch2[0]), LIGHTNESS_TOLERANCE)

        return HUE_WEIGHT * hueSimilarity +
                CHROMA_WEIGHT * chromaSimilarity +
                LIGHTNESS_WEIGHT * lightnessSimilarity
    }

    private fun sliderSimilarity(v1: Int, v2: Int): Float =
        ratio(abs(v1 - v2).toFloat(), SLIDER_TOLERANCE)

    private fun ratio(distance: Float, tolerance: Float): Float =
        (1f - (distance / tolerance)).coerceIn(0f, 1f)
}
