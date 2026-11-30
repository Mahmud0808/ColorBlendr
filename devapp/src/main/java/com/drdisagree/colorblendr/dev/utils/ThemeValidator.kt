package com.drdisagree.colorblendr.dev.utils

import com.drdisagree.colorblendr.dev.data.models.PendingSubmission
import com.drdisagree.colorblendr.dev.data.models.ValidationIssue
import org.json.JSONObject

object ThemeValidator {

    val STYLES = listOf(
        "SPRITZ",
        "MONOCHROMATIC",
        "TONAL_SPOT",
        "VIBRANT",
        "RAINBOW",
        "EXPRESSIVE",
        "FIDELITY",
        "CONTENT",
        "FRUIT_SALAD",
        "CMF"
    )

    private const val SCHEMA_V1 = 1
    private const val SCHEMA_V2 = 2
    private const val MAX_BYTES_V1 = 8 * 1024
    private const val MAX_BYTES_V2 = 16 * 1024
    private const val SLIDER_MIN = 0
    private const val SLIDER_MAX = 200
    private const val INDEX_FIELDS_MARGIN = 128

    private val V2_KEYS = listOf("tokenOverrides", "pitchBlackContainers")
    private val SLIDERS = listOf("accentSaturation", "backgroundSaturation", "backgroundLightness")
    private val LIGHT_SLIDERS = listOf(
        "accentSaturationLight",
        "backgroundSaturationLight",
        "backgroundLightnessLight"
    )
    private val CONTROL_CHARS = Regex("\\p{Cntrl}")
    private val HEX_COLOR = Regex("^#[0-9a-fA-F]{6}$")
    private val CUSTOM_TOKEN = Regex("^#[0-9a-fA-F]{8}$")
    private val SHADE_LINK =
        Regex("^system_(accent1|accent2|accent3|neutral1|neutral2|error)_(0|10|50|[1-9]00|1000)(@[0-9a-fA-F]{2})?$")
    private val SHADE_NAME =
        Regex("^system_(accent1|accent2|accent3|neutral1|neutral2|error)_(0|10|50|[1-9]00|1000)$")

    fun validate(item: PendingSubmission): List<ValidationIssue> {
        val json = runCatching { JSONObject(item.payloadJson) }.getOrNull()
            ?: return listOf(ValidationIssue.INVALID_JSON)

        return buildList {
            val schema = json.optInt("schemaVersion", -1)
            if (schema != SCHEMA_V1 && schema != SCHEMA_V2) add(ValidationIssue.UNKNOWN_SCHEMA)
            val maxBytes = if (schema == SCHEMA_V2) MAX_BYTES_V2 else MAX_BYTES_V1
            if (item.payloadJson.toByteArray().size + INDEX_FIELDS_MARGIN > maxBytes) {
                add(ValidationIssue.PAYLOAD_TOO_LARGE)
            }
            if (schema == SCHEMA_V1 && V2_KEYS.any(json::has)) add(ValidationIssue.V2_KEYS_IN_V1)

            if (isBlank(json.optString("name", item.name))) add(ValidationIssue.EMPTY_NAME)
            if (isBlank(json.optString("description"))) add(ValidationIssue.EMPTY_DESCRIPTION)
            if (json.optString("style") !in STYLES) add(ValidationIssue.UNKNOWN_STYLE)
            if (!HEX_COLOR.matches(json.optString("seedColor"))) add(ValidationIssue.INVALID_SEED)
            if (listOf("secondaryColor", "tertiaryColor").any { key ->
                    json.has(key) && !json.isNull(key) && !HEX_COLOR.matches(json.optString(key))
                }
            ) {
                add(ValidationIssue.INVALID_ACCENT)
            }

            val sliderValues = (SLIDERS + LIGHT_SLIDERS)
                .filter(json::has)
                .map { json.optInt(it, Int.MIN_VALUE) }
            if (sliderValues.any { it !in SLIDER_MIN..SLIDER_MAX }) add(ValidationIssue.SLIDER_OUT_OF_RANGE)

            if (json.optInt("colorSpecVersion", 0) !in 0..2) add(ValidationIssue.SPEC_OUT_OF_RANGE)

            json.optJSONObject("colorOverrides")?.let { overrides ->
                val invalid = overrides.keys().asSequence().any { key ->
                    !SHADE_NAME.matches(key) || !HEX_COLOR.matches(overrides.optString(key))
                }
                if (invalid) add(ValidationIssue.INVALID_OVERRIDE_KEY)
            }

            if (json.has("tokenOverrides") && !validTokens(json.optJSONObject("tokenOverrides"))) {
                add(ValidationIssue.INVALID_TOKEN_OVERRIDE)
            }

            if (json.has("engineVersion") && json.optInt("engineVersion", -1) !in 1..2) {
                add(ValidationIssue.INVALID_ENGINE_VERSION)
            }

            val containers = json.opt("pitchBlackContainers")
            if (containers != null && containers !is Boolean) add(ValidationIssue.INVALID_FLAG)
        }
    }

    private fun isBlank(value: String): Boolean = value.replace(CONTROL_CHARS, "").isBlank()

    private fun validTokens(json: JSONObject?): Boolean {
        if (json == null) return false
        if (json.keys().asSequence().any { it != ThemePayloadDecoder.LIGHT && it != ThemePayloadDecoder.DARK }) {
            return false
        }
        return listOf(ThemePayloadDecoder.LIGHT, ThemePayloadDecoder.DARK).all { mode ->
            if (!json.has(mode)) return@all true
            val tokens = json.optJSONObject(mode) ?: return@all false
            tokens.keys().asSequence().all { token ->
                val value = tokens.opt(token) as? String ?: return@all false
                CUSTOM_TOKEN.matches(value) || SHADE_LINK.matches(value)
            }
        }
    }
}
