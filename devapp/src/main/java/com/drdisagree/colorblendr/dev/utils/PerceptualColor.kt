package com.drdisagree.colorblendr.dev.utils

import androidx.annotation.ColorInt
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object PerceptualColor {

    private const val WHITE_X = 95.047
    private const val WHITE_Y = 100.0
    private const val WHITE_Z = 108.883
    private const val EPSILON = 216.0 / 24389.0
    private const val KAPPA = 24389.0 / 27.0
    private const val POW_25_7 = 6103515625.0

    fun lab(@ColorInt color: Int): DoubleArray {
        val r = linearize((color shr 16 and 0xFF) / 255.0)
        val g = linearize((color shr 8 and 0xFF) / 255.0)
        val b = linearize((color and 0xFF) / 255.0)

        val x = (0.4124564 * r + 0.3575761 * g + 0.1804375 * b) * 100.0
        val y = (0.2126729 * r + 0.7151522 * g + 0.0721750 * b) * 100.0
        val z = (0.0193339 * r + 0.1191920 * g + 0.9503041 * b) * 100.0

        val fx = pivot(x / WHITE_X)
        val fy = pivot(y / WHITE_Y)
        val fz = pivot(z / WHITE_Z)

        return doubleArrayOf(116.0 * fy - 16.0, 500.0 * (fx - fy), 200.0 * (fy - fz))
    }

    fun lch(@ColorInt color: Int): FloatArray {
        val (lightness, a, bStar) = lab(color)
        val chroma = sqrt(a * a + bStar * bStar)
        return floatArrayOf(lightness.toFloat(), chroma.toFloat(), hueDegrees(bStar, a).toFloat())
    }

    fun hsl(@ColorInt color: Int): FloatArray {
        val r = (color shr 16 and 0xFF) / 255f
        val g = (color shr 8 and 0xFF) / 255f
        val b = (color and 0xFF) / 255f
        val maxChannel = max(r, max(g, b))
        val minChannel = min(r, min(g, b))
        val lightness = (maxChannel + minChannel) / 2f
        val delta = maxChannel - minChannel
        if (delta == 0f) return floatArrayOf(0f, 0f, lightness * 100f)

        val saturation = delta / (1f - abs(2f * lightness - 1f))
        val hue = when (maxChannel) {
            r -> 60f * (((g - b) / delta) % 6f)
            g -> 60f * ((b - r) / delta + 2f)
            else -> 60f * ((r - g) / delta + 4f)
        }.let { if (it < 0f) it + 360f else it }
        return floatArrayOf(hue, saturation * 100f, lightness * 100f)
    }

    fun deltaE2000(@ColorInt first: Int, @ColorInt second: Int): Float {
        if (first == second) return 0f
        val (l1, a1, b1) = lab(first)
        val (l2, a2, b2) = lab(second)

        val chromaBar = (sqrt(a1 * a1 + b1 * b1) + sqrt(a2 * a2 + b2 * b2)) / 2.0
        val g = 0.5 * (1.0 - sqrt(chromaBar.pow(7) / (chromaBar.pow(7) + POW_25_7)))
        val a1Prime = (1.0 + g) * a1
        val a2Prime = (1.0 + g) * a2
        val c1Prime = sqrt(a1Prime * a1Prime + b1 * b1)
        val c2Prime = sqrt(a2Prime * a2Prime + b2 * b2)
        val h1Prime = hueDegrees(b1, a1Prime)
        val h2Prime = hueDegrees(b2, a2Prime)

        val deltaLPrime = l2 - l1
        val deltaCPrime = c2Prime - c1Prime
        val chromaProduct = c1Prime * c2Prime
        val deltaHuePrime = when {
            chromaProduct == 0.0 -> 0.0
            h2Prime - h1Prime > 180.0 -> h2Prime - h1Prime - 360.0
            h2Prime - h1Prime < -180.0 -> h2Prime - h1Prime + 360.0
            else -> h2Prime - h1Prime
        }
        val deltaHPrime = 2.0 * sqrt(chromaProduct) * sin(Math.toRadians(deltaHuePrime / 2.0))

        val lBarPrime = (l1 + l2) / 2.0
        val cBarPrime = (c1Prime + c2Prime) / 2.0
        val hBarPrime = when {
            chromaProduct == 0.0 -> h1Prime + h2Prime
            abs(h1Prime - h2Prime) <= 180.0 -> (h1Prime + h2Prime) / 2.0
            h1Prime + h2Prime < 360.0 -> (h1Prime + h2Prime + 360.0) / 2.0
            else -> (h1Prime + h2Prime - 360.0) / 2.0
        }

        val t = 1.0 -
                0.17 * cos(Math.toRadians(hBarPrime - 30.0)) +
                0.24 * cos(Math.toRadians(2.0 * hBarPrime)) +
                0.32 * cos(Math.toRadians(3.0 * hBarPrime + 6.0)) -
                0.20 * cos(Math.toRadians(4.0 * hBarPrime - 63.0))
        val deltaTheta = 30.0 * exp(-((hBarPrime - 275.0) / 25.0).pow(2))
        val rotationChroma = 2.0 * sqrt(cBarPrime.pow(7) / (cBarPrime.pow(7) + POW_25_7))
        val lOffset = (lBarPrime - 50.0).pow(2)
        val scaleL = 1.0 + 0.015 * lOffset / sqrt(20.0 + lOffset)
        val scaleC = 1.0 + 0.045 * cBarPrime
        val scaleH = 1.0 + 0.015 * cBarPrime * t
        val rotation = -sin(Math.toRadians(2.0 * deltaTheta)) * rotationChroma

        val termL = deltaLPrime / scaleL
        val termC = deltaCPrime / scaleC
        val termH = deltaHPrime / scaleH
        return sqrt(termL * termL + termC * termC + termH * termH + rotation * termC * termH).toFloat()
    }

    private fun hueDegrees(b: Double, a: Double): Double {
        if (a == 0.0 && b == 0.0) return 0.0
        val hue = Math.toDegrees(atan2(b, a))
        return if (hue < 0.0) hue + 360.0 else hue
    }

    private fun linearize(channel: Double): Double =
        if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)

    private fun pivot(value: Double): Double =
        if (value > EPSILON) cbrt(value) else (KAPPA * value + 16.0) / 116.0
}
