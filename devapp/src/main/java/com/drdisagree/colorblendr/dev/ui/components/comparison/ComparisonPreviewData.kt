package com.drdisagree.colorblendr.dev.ui.components.comparison

import com.drdisagree.colorblendr.dev.data.models.ComparableTheme
import com.drdisagree.colorblendr.dev.data.models.ThemeComparison
import com.drdisagree.colorblendr.dev.utils.ThemeMatcher

internal fun previewComparable(
    id: String,
    name: String,
    seed: Int,
    published: Boolean,
    secondary: Int? = null,
    style: String = "TONAL_SPOT",
    accentSaturation: Int = 100,
    overrides: Map<String, Int> = emptyMap()
) = ComparableTheme(
    id = id,
    name = name,
    author = "DrDisagree",
    description = "",
    seedColor = seed,
    secondaryColor = secondary,
    tertiaryColor = null,
    style = style,
    colorSpecVersion = 2,
    accentSaturation = accentSaturation,
    backgroundSaturation = 100,
    backgroundLightness = 100,
    modeSpecificThemes = false,
    accentSaturationLight = accentSaturation,
    backgroundSaturationLight = 100,
    backgroundLightnessLight = 100,
    accurateShades = true,
    pitchBlack = false,
    tintText = true,
    colorOverrides = overrides,
    payloadJson = "{}",
    isPublished = published
)

internal fun previewComparison(): ThemeComparison = ThemeMatcher.compare(
    previewComparable(
        id = "a",
        name = "Ocean Breeze",
        seed = 0xFF51BDFF.toInt(),
        published = false,
        secondary = 0xFF7C4DFF.toInt(),
        accentSaturation = 130,
        overrides = mapOf("system_accent1_500" to 0xFF3366FF.toInt())
    ),
    previewComparable(
        id = "b",
        name = "Sky Blue",
        seed = 0xFF6FA8DC.toInt(),
        published = true,
        style = "VIBRANT",
        overrides = mapOf("system_accent1_500" to 0xFF3060F0.toInt(), "system_neutral1_900" to 0xFF101010.toInt())
    )
)
