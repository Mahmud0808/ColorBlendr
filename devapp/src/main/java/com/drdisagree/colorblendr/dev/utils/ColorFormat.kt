package com.drdisagree.colorblendr.dev.utils

import androidx.annotation.ColorInt
import java.util.Locale
import kotlin.math.roundToInt

object ColorFormat {

    private const val SHADE_PREFIX = "system_"
    private val ROLE_ORDER = listOf("accent1", "accent2", "accent3", "neutral1", "neutral2", "error")

    val shadeOrder: Comparator<String> = compareBy<String>(
        { ROLE_ORDER.indexOf(it.removePrefix(SHADE_PREFIX).substringBefore('_')).let { index ->
            if (index < 0) Int.MAX_VALUE else index
        } },
        { it.substringAfterLast('_').toIntOrNull() ?: Int.MAX_VALUE }
    ).thenBy { it }

    fun hex(@ColorInt color: Int): String = "#%06X".format(0xFFFFFF and color)

    fun channels(@ColorInt color: Int): IntArray =
        intArrayOf(color shr 16 and 0xFF, color shr 8 and 0xFF, color and 0xFF)

    fun rounded(values: FloatArray): IntArray = IntArray(values.size) { values[it].roundToInt() }

    fun oneDecimal(value: Float): String = String.format(Locale.getDefault(), "%.1f", value)

    fun signed(value: Float): String {
        val rounded = value.roundToInt()
        return if (rounded > 0) "+$rounded" else rounded.toString()
    }

    fun shortShade(name: String): String = name.removePrefix(SHADE_PREFIX).replace('_', ' ')
}
