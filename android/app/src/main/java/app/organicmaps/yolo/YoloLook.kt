package app.organicmaps.yolo

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.content.res.loader.ResourcesLoader
import android.graphics.Color
import android.os.Build
import androidx.annotation.RequiresApi
import app.organicmaps.R
import com.google.android.material.color.YoloPaletteLoader
import kotlin.math.roundToInt

/**
 * Applies the look chosen by the user: palette, rounding and interface scale.
 *
 * Every color of the app is a reference to one of the palette roles (values/yolo_roles.xml), so replacing
 * the roles with a [ResourcesLoader] repaints all screens at once. With the default look nothing is loaded.
 */
object YoloLook {
    const val DEFAULT_SCALE = 100
    private const val DEFAULT_HUE = 260

    /** Palettes are replaced at runtime, which needs resource loaders of Android 11. */
    @JvmStatic
    val canChangePalette get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
    val hasWallpaperPalette get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** The look before the outlines; it needs another palette, so older phones only have the new one. */
    @JvmStatic
    fun isMaterial(context: Context) = canChangePalette && YoloPrefs.of(context).getBoolean(YoloPrefs.MATERIAL, false)

    private var loaderKey: String? = null
    private var loader: ResourcesLoader? = null
    private var appLoader: ResourcesLoader? = null

    /** Changes with every setting an open screen has to be recreated for. */
    @JvmStatic
    fun signature(context: Context): String {
        val prefs = YoloPrefs.of(context)
        return listOf(
            paletteKey(prefs), prefs.getString(YoloPrefs.CORNERS, ""), scale(prefs),
            prefs.getString(YoloPrefs.BUTTON_SIZE, ""), prefs.getString(YoloPrefs.BUTTON_OPACITY, ""),
            prefs.getBoolean(YoloPrefs.BUTTONS_LEFT, false), prefs.getBoolean(YoloPrefs.SPEED_CHIP, true)
        ).joinToString("|")
    }

    /** Must be called before the activity inflates anything. */
    @JvmStatic
    fun applyTo(activity: Activity) {
        when (YoloPrefs.of(activity).getString(YoloPrefs.CORNERS, null)) {
            "soft" -> activity.theme.applyStyle(R.style.ThemeOverlay_Yolo_Corners_Soft, true)
            "round" -> activity.theme.applyStyle(R.style.ThemeOverlay_Yolo_Corners_Round, true)
        }
        if (isMaterial(activity))
            activity.theme.applyStyle(R.style.ThemeOverlay_Yolo_Material, true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
            loader(activity.applicationContext)?.let { activity.resources.addLoaders(it) }
    }

    /** Colors of notifications and of everything else created outside of activities. */
    @JvmStatic
    fun applyToApplication(app: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R)
            return
        val new = loader(app)
        if (new === appLoader)
            return
        appLoader?.let { app.resources.removeLoaders(it) }
        new?.let { app.resources.addLoaders(it) }
        appLoader = new
    }

    private fun scale(prefs: SharedPreferences) =
        prefs.getString(YoloPrefs.SCALE, null)?.toIntOrNull()?.coerceIn(80, 130) ?: DEFAULT_SCALE

    @JvmStatic
    fun wrap(base: Context): Context {
        val scale = scale(YoloPrefs.of(base))
        if (scale == DEFAULT_SCALE)
            return base
        val old = base.resources.configuration
        val config = Configuration()
        config.densityDpi = (old.densityDpi * scale / 100f).roundToInt()
        // The screen size is not overridden: the map survives rotation and would keep the old one.
        return base.createConfigurationContext(config)
    }

    private fun paletteKey(prefs: SharedPreferences): String {
        val palette = prefs.getInt(YoloPrefs.PALETTE, 0)
        val seed = if (palette == YoloPrefs.PALETTE_CUSTOM) prefs.getInt(YoloPrefs.CUSTOM_HUE, 0) else 0
        return "$palette:$seed:${prefs.getBoolean(YoloPrefs.AMOLED, false)}:${prefs.getBoolean(YoloPrefs.MATERIAL, false)}"
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun loader(app: Context): ResourcesLoader? {
        val key = paletteKey(YoloPrefs.of(app)) + systemKey(app)
        if (key != loaderKey) {
            loader = colors(app)?.let { YoloPaletteLoader.create(app, it) }
            loaderKey = key
        }
        return loader
    }

    /** The wallpaper may change while the app is running. */
    private fun systemKey(app: Context): String {
        if (!hasWallpaperPalette || YoloPrefs.of(app).getInt(YoloPrefs.PALETTE, 0) != YoloPrefs.PALETTE_WALLPAPER)
            return ""
        return ":" + app.getColor(android.R.color.system_accent1_600) + app.getColor(android.R.color.system_neutral1_900)
    }

    /** Colors to replace, or null for the default look. */
    internal fun colors(app: Context): Map<Int, Int>? {
        val prefs = YoloPrefs.of(app)
        val amoled = prefs.getBoolean(YoloPrefs.AMOLED, false)
        val id = prefs.getInt(YoloPrefs.PALETTE, 0)
        if (id == YoloPrefs.PALETTE_WALLPAPER && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            return wallpaperColors(app, amoled)
        val material = isMaterial(app)
        if (id == 0 && !amoled && !material)
            return null
        val palette = Palette(seed(prefs, id))
        return if (material) CalmPalette.colors(palette, amoled) else palette.colors(amoled)
    }

    fun seed(prefs: SharedPreferences, id: Int): Int =
        if (id == YoloPrefs.PALETTE_CUSTOM) Color.HSVToColor(floatArrayOf(prefs.getInt(YoloPrefs.CUSTOM_HUE, DEFAULT_HUE).toFloat(), 0.7f, 0.85f))
        else Palette.SEEDS.getOrElse(id) { Palette.SEEDS[0] }

    /** Colors of a built-in palette in the chosen look, for its swatch. */
    fun preview(context: Context, id: Int): Map<Int, Int> {
        val palette = Palette(seed(YoloPrefs.of(context), id))
        return if (isMaterial(context)) CalmPalette.colors(palette, amoled = false) else palette.colors(amoled = false)
    }

    /** Colors of the wallpaper palette for its own swatch. */
    @RequiresApi(Build.VERSION_CODES.S)
    fun wallpaperPreview(context: Context) = wallpaperColors(context.applicationContext, amoled = false)

    @RequiresApi(Build.VERSION_CODES.S)
    private fun wallpaperColors(app: Context, amoled: Boolean) =
        if (isMaterial(app)) CalmPalette.wallpaper(app, amoled)
        else Palette(app.getColor(android.R.color.system_accent1_500)).colors(amoled)
}
