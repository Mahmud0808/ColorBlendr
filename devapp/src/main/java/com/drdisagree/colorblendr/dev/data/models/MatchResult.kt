package com.drdisagree.colorblendr.dev.data.models

data class MatchResult(
    val matchedTheme: ComparableTheme,
    val score: Float,
    val percentage: Int
) {
    val isDuplicate: Boolean
        get() = level >= SimilarityLevel.DUPLICATE

    val level: SimilarityLevel
        get() = SimilarityLevel.of(percentage)
}
