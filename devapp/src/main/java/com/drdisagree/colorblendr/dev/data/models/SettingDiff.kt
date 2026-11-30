package com.drdisagree.colorblendr.dev.data.models

data class SettingDiff(
    val key: SettingKey,
    val target: String,
    val candidate: String,
    val weight: Float,
    val similarity: Float,
    val pointsLost: Float
) {
    val isSame: Boolean
        get() = similarity >= 1f
}
