package app.organicmaps.yolo

import app.organicmaps.R
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin

/** Tonal family of a role: neutral, neutral variant, primary, bright wall, three paints away from the accent, black. */
internal enum class Family { N, V, P, W, A, B, C, K }

/** One color of the interface. Tone is CIE L*, exactly as in Material 3. */
class Role internal constructor(
    val light: Int, val dark: Int,
    private val family: Family, private val lightTone: Int, private val darkTone: Int, private val amoledTone: Int,
    val alpha: Int = 255
) {
    internal fun color(palette: Palette, isDark: Boolean, amoled: Boolean): Int {
        val tone = if (!isDark) lightTone else if (amoled) amoledTone else darkTone
        val grey = palette.isGrey
        val chroma = when (family) {
            Family.N -> if (grey) 0.0 else 4.0
            Family.V -> if (grey) 0.0 else 12.0
            Family.P -> if (grey) 0.0 else max(palette.chroma, 48.0)
            Family.W -> if (grey) 0.0 else if (isDark) 4.0 else 50.0
            Family.K -> 0.0
            else -> 60.0
        }
        val turn = when (family) {
            Family.A -> 180
            Family.B -> 100
            Family.C -> 260
            else -> 0
        }
        return withAlpha(Palette.tone(chroma, palette.hue + Math.toRadians(turn.toDouble()), tone.toDouble()))
    }

    private fun withAlpha(color: Int) = (color and 0xFFFFFF) or (alpha shl 24)
}

/** Bright wall, white cards, black lines and flat paints, all grown from one seed color. Must stay in step with tools/yolo/theme.py. */
class Palette(seed: Int) {
    internal val chroma: Double
    internal val hue: Double
    internal val isGrey get() = chroma < 4

    init {
        val r = linear((seed shr 16 and 0xFF) / 255.0)
        val g = linear((seed shr 8 and 0xFF) / 255.0)
        val b = linear((seed and 0xFF) / 255.0)
        val fx = f((0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / WX)
        val fy = f(0.2126729 * r + 0.7151522 * g + 0.0721750 * b)
        val fz = f((0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / WZ)
        val a = 500 * (fx - fy)
        val bb = 200 * (fy - fz)
        chroma = hypot(a, bb)
        hue = atan2(bb, a)
    }

    /** Color resource id -> value for both the light and the dark theme. */
    fun colors(amoled: Boolean): Map<Int, Int> = buildMap {
        for (role in ROLES) {
            put(role.light, role.color(this@Palette, isDark = false, amoled = false))
            put(role.dark, role.color(this@Palette, isDark = true, amoled = amoled))
        }
    }

    companion object {
        private const val WX = 0.95047
        private const val WZ = 1.08883

        /** Seeds of the built-in palettes, the first one is the default. */
        val SEEDS = intArrayOf(
            0xFF8F5BEA.toInt(), 0xFF2F6FE4.toInt(), 0xFF0091C2.toInt(), 0xFF00897B.toInt(), 0xFF3E8E41.toInt(),
            0xFF7A9A01.toInt(), 0xFFC98A00.toInt(), 0xFFE0651A.toInt(), 0xFFD6403B.toInt(), 0xFFD1478C.toInt(),
            0xFF777777.toInt()
        )

        val ROLES = listOf(
            Role(R.color.yolo_l_surface, R.color.yolo_d_surface, Family.W, 80, 9, 0),
            Role(R.color.yolo_l_card, R.color.yolo_d_card, Family.N, 99, 16, 11),
            Role(R.color.yolo_l_card_high, R.color.yolo_d_card_high, Family.N, 95, 22, 16),
            Role(R.color.yolo_l_card_highest, R.color.yolo_d_card_highest, Family.N, 90, 27, 21),
            Role(R.color.yolo_l_on_surface, R.color.yolo_d_on_surface, Family.N, 7, 96, 96),
            Role(R.color.yolo_l_on_surface_variant, R.color.yolo_d_on_surface_variant, Family.V, 28, 82, 82),
            Role(R.color.yolo_l_hint, R.color.yolo_d_hint, Family.V, 28, 82, 82, 153),
            Role(R.color.yolo_l_disabled, R.color.yolo_d_disabled, Family.V, 28, 82, 82, 46),
            Role(R.color.yolo_l_outline, R.color.yolo_d_outline, Family.V, 40, 64, 64),
            Role(R.color.yolo_l_divider, R.color.yolo_d_divider, Family.V, 70, 34, 30),
            Role(R.color.yolo_l_line, R.color.yolo_d_line, Family.N, 7, 94, 94),
            Role(R.color.yolo_l_primary, R.color.yolo_d_primary, Family.P, 33, 80, 80),
            Role(R.color.yolo_l_primary_pressed, R.color.yolo_d_primary_pressed, Family.P, 25, 70, 70),
            Role(R.color.yolo_l_primary_soft, R.color.yolo_d_primary_soft, Family.P, 33, 80, 80, 36),
            Role(R.color.yolo_l_on_primary, R.color.yolo_d_on_primary, Family.N, 100, 7, 7),
            Role(R.color.yolo_l_primary_container, R.color.yolo_d_primary_container, Family.A, 82, 82, 82),
            Role(R.color.yolo_l_on_primary_container, R.color.yolo_d_on_primary_container, Family.N, 7, 7, 7),
            Role(R.color.yolo_l_second, R.color.yolo_d_second, Family.B, 82, 82, 82),
            Role(R.color.yolo_l_third, R.color.yolo_d_third, Family.C, 82, 82, 82),
            Role(R.color.yolo_l_floating, R.color.yolo_d_floating, Family.N, 99, 16, 11, 242),
            Role(R.color.yolo_l_card_clear, R.color.yolo_d_card_clear, Family.N, 99, 16, 11, 0),
            Role(R.color.yolo_l_dock, R.color.yolo_d_dock, Family.K, 10, 10, 10),
            Role(R.color.yolo_l_on_dock, R.color.yolo_d_on_dock, Family.K, 100, 100, 100)
        )

        private fun linear(c: Double) = if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        private fun gamma(c: Double) = if (c <= 0.0031308) 12.92 * c else 1.055 * c.pow(1 / 2.4) - 0.055
        private fun f(t: Double) = if (t > 216.0 / 24389) cbrt(t) else (24389.0 / 27 * t + 16) / 116
        private fun inverseF(t: Double) =
            if (t * t * t > 216.0 / 24389) t * t * t else (116 * t - 16) * 27 / 24389

        /** Opaque color of the given lightness; chroma is lowered until the color fits sRGB. */
        internal fun tone(chroma: Double, hue: Double, lightness: Double): Int {
            if (lightness <= 0)
                return 0xFF000000.toInt()
            var c = chroma
            while (true) {
                val fy = (lightness + 16) / 116
                val x = WX * inverseF(fy + c * cos(hue) / 500)
                val y = inverseF(fy)
                val z = WZ * inverseF(fy - c * sin(hue) / 200)
                val r = 3.2404542 * x - 1.5371385 * y - 0.4985314 * z
                val g = -0.9692660 * x + 1.8760108 * y + 0.0415560 * z
                val b = 0.0556434 * x - 0.2040259 * y + 1.0572252 * z
                if (c <= 0.5 || (fits(r) && fits(g) && fits(b)))
                    return (0xFF shl 24) or (channel(r) shl 16) or (channel(g) shl 8) or channel(b)
                c -= 0.5
            }
        }

        private fun fits(c: Double) = c in -0.002..1.002
        private fun channel(c: Double) = (255 * gamma(c.coerceIn(0.0, 1.0)) + 0.5).toInt()
    }
}
