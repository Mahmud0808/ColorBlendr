package com.drdisagree.colorblendr.dev.data.models

import androidx.annotation.ColorInt

data class OverrideDiff(
    val key: String,
    @param:ColorInt val target: Int?,
    @param:ColorInt val candidate: Int?,
    val similarity: Float,
    val deltaE: Float?
)
