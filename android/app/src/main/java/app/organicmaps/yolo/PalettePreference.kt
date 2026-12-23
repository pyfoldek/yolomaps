package app.organicmaps.yolo

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import app.organicmaps.R
import app.organicmaps.util.ThemeUtils

@SuppressLint("NewApi") // The wallpaper palette is offered only where it exists.
/** A row of color circles. Stores the palette id, see [YoloPrefs.PALETTE]. */
class PalettePreference(context: Context, attrs: AttributeSet?) : Preference(context, attrs) {
    init {
        layoutResource = R.layout.yolo_preference_palette
        isSelectable = false
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        val row = holder.findViewById(R.id.palettes) as LinearLayout
        row.removeAllViews()
        val ids = buildList {
            if (YoloLook.hasWallpaperPalette) add(YoloPrefs.PALETTE_WALLPAPER)
            addAll(Palette.SEEDS.indices)
            add(YoloPrefs.PALETTE_CUSTOM)
        }
        val current = getPersistedInt(0)
        ids.forEach { row.addView(circle(it, it == current)) }
    }

    private fun circle(id: Int, selected: Boolean): View {
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val dark = ThemeUtils.isDarkTheme(context)
        val colors = when (id) {
            YoloPrefs.PALETTE_WALLPAPER -> YoloLook.wallpaperPreview(context)
            else -> Palette(YoloLook.seed(YoloPrefs.of(context), id)).colors(false)
        }
        val fill = colors.getValue(if (dark) R.color.yolo_d_primary else R.color.yolo_l_primary)
        val view = ImageView(context)
        view.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(fill)
            if (selected)
                setStroke(dp(3), ContextCompat.getColor(context, R.color.yolo_on_surface))
        }
        view.scaleType = ImageView.ScaleType.CENTER
        val icon = when {
            selected -> R.drawable.ic_check
            id == YoloPrefs.PALETTE_WALLPAPER -> R.drawable.ic_phone_android
            id == YoloPrefs.PALETTE_CUSTOM -> R.drawable.ic_palette
            else -> 0
        }
        if (icon != 0) {
            view.setImageResource(icon)
            view.setColorFilter(if (ColorUtils.calculateLuminance(fill) > 0.4) 0xFF1C1B1F.toInt() else -1)
        }
        view.contentDescription = context.resources.getStringArray(R.array.yolo_palette_names)[id + 2]
        view.isSelected = selected
        view.setOnClickListener {
            if (id != getPersistedInt(0) && callChangeListener(id)) {
                persistInt(id)
                notifyChanged()
            }
        }
        view.layoutParams = LinearLayout.LayoutParams(dp(52), dp(52)).apply { marginEnd = dp(10) }
        return view
    }
}
