package app.organicmaps.yolo

import android.app.Application
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import org.robolectric.RuntimeEnvironment
import app.organicmaps.R
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PaletteTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    /** The default palette is compiled into resources by tools/yolo/theme.py, the others are computed on the phone. */
    @Test
    fun resourcesMatchTheFirstSeed() {
        for ((id, color) in Palette(Palette.SEEDS[0]).colors(amoled = false)) {
            val expected = ContextCompat.getColor(context, id)
            for (shift in listOf(24, 16, 8, 0))
                assertTrue(
                    "${context.resources.getResourceEntryName(id)}: ${Integer.toHexString(expected)} and ${Integer.toHexString(color)}",
                    abs((expected ushr shift and 0xFF) - (color ushr shift and 0xFF)) <= 1)
        }
    }

    @Test
    fun textIsReadableInEveryPalette() {
        for (seed in Palette.SEEDS)
            for (amoled in listOf(false, true)) {
                val colors = Palette(seed).colors(amoled)
                fun check(text: Int, background: Int) {
                    val contrast = ColorUtils.calculateContrast(colors.getValue(text), colors.getValue(background))
                    assertTrue("${Integer.toHexString(seed)} $contrast", contrast >= 4.5)
                }
                check(R.color.yolo_l_on_surface, R.color.yolo_l_card)
                check(R.color.yolo_d_on_surface, R.color.yolo_d_card)
                check(R.color.yolo_l_on_surface_variant, R.color.yolo_l_card_high)
                check(R.color.yolo_d_on_surface_variant, R.color.yolo_d_card_high)
                check(R.color.yolo_l_on_primary, R.color.yolo_l_primary)
                check(R.color.yolo_d_on_primary, R.color.yolo_d_primary)
                check(R.color.yolo_l_on_primary_container, R.color.yolo_l_primary_container)
                check(R.color.yolo_d_on_primary_container, R.color.yolo_d_primary_container)
                check(R.color.yolo_l_on_surface, R.color.yolo_l_surface)
                check(R.color.yolo_l_on_surface_variant, R.color.yolo_l_surface)
                check(R.color.yolo_l_primary, R.color.yolo_l_surface)
            }
    }

    @Test
    fun materialLookHasEveryColorAndIsReadable() {
        for (seed in Palette.SEEDS) {
            val palette = Palette(seed)
            val colors = CalmPalette.colors(palette, amoled = false)
            assertEquals(palette.colors(amoled = false).keys, colors.keys)
            for ((text, background) in listOf(
                R.color.yolo_l_on_surface to R.color.yolo_l_surface, R.color.yolo_d_on_surface to R.color.yolo_d_surface,
                R.color.yolo_l_on_surface_variant to R.color.yolo_l_card, R.color.yolo_d_on_surface_variant to R.color.yolo_d_card,
                R.color.yolo_l_on_primary to R.color.yolo_l_primary, R.color.yolo_d_on_primary to R.color.yolo_d_primary
            )) {
                val contrast = ColorUtils.calculateContrast(colors.getValue(text), colors.getValue(background))
                assertTrue("${Integer.toHexString(seed)} $contrast", contrast >= 4.5)
            }
            assertEquals(0, colors[R.color.yolo_l_line])
        }
    }

    @Test
    fun amoledBackgroundIsBlack() {
        for (seed in Palette.SEEDS)
            assertEquals(0xFF000000.toInt(), Palette(seed).colors(amoled = true)[R.color.yolo_d_surface])
    }

    @Test
    fun everyPaletteHasAName() =
        assertEquals(Palette.SEEDS.size + 2, context.resources.getStringArray(R.array.yolo_palette_names).size)
}
