package com.drdisagree.colorblendr.dev.data.models

data class TokenDiff(
    val key: String,
    val target: String?,
    val candidate: String?
) {
    val isSame: Boolean
        get() = target == candidate
}
