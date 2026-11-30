package com.drdisagree.colorblendr.dev.data.models

enum class SimilarityLevel(val minPercentage: Int) {
    DIFFERENT(0),
    SIMILAR(60),
    DUPLICATE(85),
    IDENTICAL(100);

    companion object {
        fun of(percentage: Int): SimilarityLevel =
            entries.last { percentage >= it.minPercentage }
    }
}
