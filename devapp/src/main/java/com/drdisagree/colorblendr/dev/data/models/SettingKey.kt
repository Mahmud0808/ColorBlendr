package com.drdisagree.colorblendr.dev.data.models

enum class SettingKey(val isSlider: Boolean = false, val isFlag: Boolean = false) {
    STYLE,
    COLOR_SPEC,
    ACCENT_SATURATION(isSlider = true),
    BACKGROUND_SATURATION(isSlider = true),
    BACKGROUND_LIGHTNESS(isSlider = true),
    MODE_SPECIFIC(isFlag = true),
    ACCENT_SATURATION_LIGHT(isSlider = true),
    BACKGROUND_SATURATION_LIGHT(isSlider = true),
    BACKGROUND_LIGHTNESS_LIGHT(isSlider = true),
    ACCURATE_SHADES(isFlag = true),
    PITCH_BLACK(isFlag = true),
    PITCH_BLACK_CONTAINERS(isFlag = true),
    TINT_TEXT(isFlag = true),
    COLOR_OVERRIDES,
    TOKEN_OVERRIDES
}
