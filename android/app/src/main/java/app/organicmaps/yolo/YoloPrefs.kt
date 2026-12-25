package app.organicmaps.yolo

import android.content.Context
import android.content.SharedPreferences

/** Everything YoloMaps adds to the settings. The keys are also used by res/xml/prefs_yolo_*.xml. */
object YoloPrefs {
    const val FILE = "yolo"

    const val PALETTE = "palette"
    const val CUSTOM_HUE = "custom_hue"
    const val AMOLED = "amoled"
    const val MATERIAL = "material"
    const val CORNERS = "corners"
    const val SCALE = "scale"

    const val BUTTON_SIZE = "button_size"
    const val BUTTON_OPACITY = "button_opacity"
    const val BUTTONS_LEFT = "buttons_left"
    const val SPEED_CHIP = "speed_chip"

    const val OFFLINE = "offline"
    const val PROXY = "proxy"
    const val PROXY_ADDRESS = "proxy_address"
    const val LOCK = "lock"
    const val SECURE_SCREEN = "secure_screen"
    const val CLEAR_ON_EXIT = "clear_on_exit"

    const val PALETTE_WALLPAPER = -1
    const val PALETTE_CUSTOM = -2

    @JvmStatic
    fun of(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
