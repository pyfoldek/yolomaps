package app.organicmaps.yolo

import androidx.core.content.ContextCompat
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.children
import androidx.lifecycle.LifecycleOwner
import app.organicmaps.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlin.math.roundToInt

/** Applies the user's size, opacity and side to the buttons over the map. */
object YoloMapButtons {
    @JvmStatic
    fun setUp(frame: View, owner: LifecycleOwner) {
        applyLook(frame)
        val top = frame.findViewById<ViewGroup>(R.id.map_buttons_top)
        if (top is ConstraintLayout && YoloPrefs.of(frame.context).getBoolean(YoloPrefs.SPEED_CHIP, true))
            owner.lifecycle.addObserver(SpeedChip(addChip(top)))
    }

    internal fun applyLook(frame: View) {
        val prefs = YoloPrefs.of(frame.context)
        val size = when (prefs.getString(YoloPrefs.BUTTON_SIZE, "normal")) {
            "small" -> 48
            "large" -> 68
            else -> 56
        }
        val opacity = (prefs.getString(YoloPrefs.BUTTON_OPACITY, null)?.toIntOrNull() ?: 100) / 100f
        val density = frame.resources.displayMetrics.density
        val bar = frame.findViewById<View>(R.id.yolo_bar)
        for (button in buttons(frame, bar)) {
            if (size != 56)
                button.customSize = (size * density).roundToInt()
            button.alpha = opacity
            button.foreground = if (YoloLook.isMaterial(frame.context)) null else GradientDrawable().apply {
                cornerRadius = CardRows.dimension(frame.context, R.attr.yoloRadiusMedium)
                setStroke((2 * density).roundToInt(), ContextCompat.getColor(frame.context, R.color.yolo_line))
            }
        }
        bar?.let {
            it.alpha = opacity
            for ((label, button) in LABELS)
                it.findViewById<View>(label)?.setOnClickListener { _ ->
                    frame.findViewById<View>(button).performClick()
                }
        }
        if (prefs.getBoolean(YoloPrefs.BUTTONS_LEFT, false))
            moveToStart(frame.findViewById(R.id.map_buttons_inner_right))
    }

    private val LABELS = listOf(
        R.id.yolo_bar_search to R.id.btn_search, R.id.yolo_bar_bookmarks to R.id.btn_bookmarks,
        R.id.yolo_bar_parking to R.id.btn_parking, R.id.yolo_bar_menu to R.id.menu_button
    )

    private fun buttons(view: View, except: View?): Sequence<FloatingActionButton> = when {
        view === except -> emptySequence()
        view is FloatingActionButton -> sequenceOf(view)
        view is ViewGroup -> view.children.flatMap { buttons(it, except) }
        else -> emptySequence()
    }

    private fun moveToStart(column: View?) {
        val params = column?.layoutParams as? RelativeLayout.LayoutParams ?: return
        params.removeRule(RelativeLayout.ALIGN_PARENT_END)
        params.addRule(RelativeLayout.ALIGN_PARENT_START)
        column.layoutParams = params
    }

    private fun addChip(top: ConstraintLayout): TextView {
        val chip = LayoutInflater.from(top.context).inflate(R.layout.yolo_speed_chip, top, false) as TextView
        val params = chip.layoutParams as ConstraintLayout.LayoutParams
        params.startToEnd = R.id.layers_button
        params.topToTop = R.id.layers_button
        params.bottomToBottom = R.id.layers_button
        top.addView(chip, params)
        return chip
    }
}
