package app.organicmaps.yolo

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import app.organicmaps.R
import kotlin.math.max

/** Tonal family of a role: neutral, neutral variant, primary, container. */
private enum class CalmFamily { N, V, P, C }

/** One color of the Material look. [system] are the wallpaper colors of Android 12+, light and dark. */
private class CalmRole(
    val light: Int, val dark: Int,
    private val family: CalmFamily, private val lightTone: Int, private val darkTone: Int, private val amoledTone: Int,
    private val alpha: Int, val system: Pair<Int, Int>
) {
    fun color(palette: Palette, isDark: Boolean, amoled: Boolean): Int {
        val tone = if (!isDark) lightTone else if (amoled) amoledTone else darkTone
        val chroma = if (palette.isGrey) 0.0 else when (family) {
            CalmFamily.N -> 6.0
            CalmFamily.V -> 10.0
            CalmFamily.P -> max(palette.chroma, 48.0)
            CalmFamily.C -> if (isDark) 42.0 else 30.0
        }
        return withAlpha(Palette.tone(chroma, palette.hue, tone.toDouble()))
    }

    fun withAlpha(color: Int) = (color and 0xFFFFFF) or (alpha shl 24)
}

/** The Material look the app had before the outlines: soft tones, no lines, one color for all icons. */
internal object CalmPalette {
    private val N1_10 = android.R.color.system_neutral1_10
    private val N1_100 = android.R.color.system_neutral1_100
    private val N1_800 = android.R.color.system_neutral1_800
    private val N1_900 = android.R.color.system_neutral1_900
    private val N2_100 = android.R.color.system_neutral2_100
    private val N2_200 = android.R.color.system_neutral2_200
    private val N2_600 = android.R.color.system_neutral2_600
    private val N2_700 = android.R.color.system_neutral2_700
    private val VARIANT = N2_700 to N2_200

    private val ROLES = listOf(
        CalmRole(R.color.yolo_l_surface, R.color.yolo_d_surface, CalmFamily.N, 95, 7, 0, 255,
            android.R.color.system_neutral1_50 to N1_900),
        CalmRole(R.color.yolo_l_card, R.color.yolo_d_card, CalmFamily.N, 99, 13, 8, 255, N1_10 to N1_800),
        CalmRole(R.color.yolo_l_card_high, R.color.yolo_d_card_high, CalmFamily.N, 91, 18, 13, 255, N2_100 to N2_700),
        CalmRole(R.color.yolo_l_card_highest, R.color.yolo_d_card_highest, CalmFamily.N, 87, 23, 18, 255,
            N2_200 to N2_600),
        CalmRole(R.color.yolo_l_on_surface, R.color.yolo_d_on_surface, CalmFamily.N, 10, 91, 91, 255, N1_900 to N1_100),
        CalmRole(R.color.yolo_l_on_surface_variant, R.color.yolo_d_on_surface_variant, CalmFamily.V, 34, 78, 78, 255,
            VARIANT),
        CalmRole(R.color.yolo_l_hint, R.color.yolo_d_hint, CalmFamily.V, 34, 78, 78, 153, VARIANT),
        CalmRole(R.color.yolo_l_disabled, R.color.yolo_d_disabled, CalmFamily.V, 34, 78, 78, 46, VARIANT),
        CalmRole(R.color.yolo_l_outline, R.color.yolo_d_outline, CalmFamily.V, 52, 58, 58, 255,
            android.R.color.system_neutral2_500 to android.R.color.system_neutral2_400),
        CalmRole(R.color.yolo_l_divider, R.color.yolo_d_divider, CalmFamily.V, 85, 24, 20, 255, N2_200 to N2_700),
        CalmRole(R.color.yolo_l_primary, R.color.yolo_d_primary, CalmFamily.P, 42, 80, 80, 255,
            android.R.color.system_accent1_600 to android.R.color.system_accent1_200),
        CalmRole(R.color.yolo_l_primary_pressed, R.color.yolo_d_primary_pressed, CalmFamily.P, 34, 70, 70, 255,
            android.R.color.system_accent1_700 to android.R.color.system_accent1_300),
        CalmRole(R.color.yolo_l_primary_soft, R.color.yolo_d_primary_soft, CalmFamily.P, 42, 80, 80, 36,
            android.R.color.system_accent1_600 to android.R.color.system_accent1_200),
        CalmRole(R.color.yolo_l_on_primary, R.color.yolo_d_on_primary, CalmFamily.C, 100, 20, 20, 255,
            android.R.color.system_accent1_0 to android.R.color.system_accent1_800),
        CalmRole(R.color.yolo_l_primary_container, R.color.yolo_d_primary_container, CalmFamily.C, 88, 31, 31, 255,
            android.R.color.system_accent1_100 to android.R.color.system_accent1_700),
        CalmRole(R.color.yolo_l_on_primary_container, R.color.yolo_d_on_primary_container, CalmFamily.C, 14, 92, 92, 255,
            android.R.color.system_accent1_900 to android.R.color.system_accent1_100),
        CalmRole(R.color.yolo_l_floating, R.color.yolo_d_floating, CalmFamily.N, 99, 13, 8, 242, N1_10 to N1_800),
        CalmRole(R.color.yolo_l_card_clear, R.color.yolo_d_card_clear, CalmFamily.N, 99, 13, 8, 0, N1_10 to N1_800)
    )

    /** What only the new look has: lines disappear, paints and the bottom bar take the soft colors. */
    private fun MutableMap<Int, Int>.addMissing() {
        put(R.color.yolo_l_line, 0)
        put(R.color.yolo_d_line, 0)
        put(R.color.yolo_l_second, getValue(R.color.yolo_l_primary_container))
        put(R.color.yolo_d_second, getValue(R.color.yolo_d_primary_container))
        put(R.color.yolo_l_third, getValue(R.color.yolo_l_primary_container))
        put(R.color.yolo_d_third, getValue(R.color.yolo_d_primary_container))
        put(R.color.yolo_l_dock, getValue(R.color.yolo_l_floating))
        put(R.color.yolo_d_dock, getValue(R.color.yolo_d_floating))
        put(R.color.yolo_l_on_dock, getValue(R.color.yolo_l_on_surface_variant))
        put(R.color.yolo_d_on_dock, getValue(R.color.yolo_d_on_surface_variant))
    }

    fun colors(palette: Palette, amoled: Boolean): Map<Int, Int> = buildMap {
        for (role in ROLES) {
            put(role.light, role.color(palette, isDark = false, amoled = false))
            put(role.dark, role.color(palette, isDark = true, amoled = amoled))
        }
        addMissing()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun wallpaper(app: Context, amoled: Boolean): Map<Int, Int> = buildMap {
        for (role in ROLES) {
            put(role.light, role.withAlpha(app.getColor(role.system.first)))
            put(role.dark, role.withAlpha(app.getColor(role.system.second)))
        }
        if (amoled) {
            val black = colors(Palette(app.getColor(android.R.color.system_accent1_500)), amoled = true)
            for (id in BACKGROUNDS)
                put(id, black.getValue(id))
        }
        addMissing()
    }

    private val BACKGROUNDS = listOf(
        R.color.yolo_d_surface, R.color.yolo_d_card, R.color.yolo_d_card_high, R.color.yolo_d_card_highest,
        R.color.yolo_d_floating, R.color.yolo_d_card_clear, R.color.yolo_d_divider
    )
}
