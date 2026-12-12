package com.example.recyclerviewk25

import android.graphics.Color
import kotlin.random.Random

/**
 * Generates harmonious color palettes in HSV space from a base color or resource palette.
 */
object PaletteGenerator {

    fun generateHarmoniousPalette(
        count: Int,
        baseColor: Int? = null,
        random: Random = Random.Default
    ): List<Int> {
        if (count <= 0) return emptyList()

        val hsv = FloatArray(3)
        if (baseColor != null) {
            Color.colorToHSV(baseColor, hsv)
        } else {
            hsv[0] = random.nextFloat() * 360f
            hsv[1] = 0.55f + random.nextFloat() * 0.30f
            hsv[2] = 0.70f + random.nextFloat() * 0.25f
        }

        val baseHue = hsv[0]
        return List(count) { index ->
            val hueOffset = (index * (180f / count.coerceAtLeast(1))) % 360f
            val hue = (baseHue + hueOffset) % 360f
            val saturation = (0.45f + (index % 3) * 0.18f).coerceIn(0.35f, 0.92f)
            val value = (0.92f - (index % 4) * 0.11f).coerceIn(0.45f, 0.96f)
            Color.HSVToColor(floatArrayOf(hue, saturation, value))
        }
    }

    fun generateSingleColor(
        basePalette: List<Int>,
        random: Random = Random.Default
    ): Int {
        val anchor = if (basePalette.isNotEmpty()) {
            basePalette[random.nextInt(basePalette.size)]
        } else {
            Color.HSVToColor(floatArrayOf(random.nextFloat() * 360f, 0.7f, 0.85f))
        }

        val hsv = FloatArray(3)
        Color.colorToHSV(anchor, hsv)
        hsv[0] = (hsv[0] + random.nextFloat() * 36f - 18f + 360f) % 360f
        hsv[1] = (hsv[1] + random.nextFloat() * 0.2f - 0.1f).coerceIn(0.35f, 0.95f)
        hsv[2] = (hsv[2] + random.nextFloat() * 0.2f - 0.1f).coerceIn(0.45f, 0.95f)
        return Color.HSVToColor(hsv)
    }
}
