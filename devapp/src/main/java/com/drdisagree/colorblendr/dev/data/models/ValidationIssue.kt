package com.drdisagree.colorblendr.dev.data.models

enum class ValidationIssue(val blocking: Boolean) {
    INVALID_JSON(true),
    UNKNOWN_SCHEMA(true),
    PAYLOAD_TOO_LARGE(true),
    V2_KEYS_IN_V1(true),
    EMPTY_NAME(true),
    EMPTY_DESCRIPTION(true),
    UNKNOWN_STYLE(true),
    INVALID_SEED(true),
    INVALID_ACCENT(true),
    SLIDER_OUT_OF_RANGE(true),
    SPEC_OUT_OF_RANGE(true),
    INVALID_OVERRIDE_KEY(true),
    INVALID_TOKEN_OVERRIDE(true),
    INVALID_ENGINE_VERSION(true),
    INVALID_FLAG(true)
}
