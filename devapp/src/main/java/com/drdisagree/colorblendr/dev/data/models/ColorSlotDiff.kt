package com.drdisagree.colorblendr.dev.data.models

import androidx.annotation.ColorInt

data class ColorSlotDiff(
    val slot: ColorSlot,
    @param:ColorInt val target: Int?,
    @param:ColorInt val candidate: Int?,
    val weight: Float,
    val similarity: Float,
    val deltaE: Float?,
    val hueShift: Float?,
    val chromaShift: Float?,
    val lightnessShift: Float?,
    val match: ColorMatch,
    val pointsLost: Float
)
