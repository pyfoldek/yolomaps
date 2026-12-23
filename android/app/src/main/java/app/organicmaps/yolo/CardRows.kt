package app.organicmaps.yolo

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.View
import androidx.annotation.AttrRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import app.organicmaps.R

/**
 * Turns runs of neighbouring list rows into rounded cards: large outer corners, small inner ones, a thin gap between
 * rows. [isRow] tells rows from headers and other items standing on their own.
 */
class CardRows(context: Context, private val isRow: (position: Int) -> Boolean) : RecyclerView.ItemDecoration() {
    private val density = context.resources.displayMetrics.density
    private val side = context.resources.getDimensionPixelSize(R.dimen.yolo_card_margin)
    private val gap = (2 * density).toInt()
    private val inner = 6 * density
    private val outer = dimension(context, R.attr.yoloRadiusLarge)
    private val color = ContextCompat.getColor(context, R.color.yolo_card)
    private val ripple = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.yolo_primary_soft))

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        val position = parent.getChildAdapterPosition(view)
        if (position == RecyclerView.NO_POSITION || !isRow(position))
            return
        val first = position == 0 || !isRow(position - 1)
        val last = position == state.itemCount - 1 || !isRow(position + 1)
        outRect.set(side, if (first) 4 * gap else gap, side, if (last) 4 * gap else 0)
        val shape = (if (first) FIRST else 0) or (if (last) LAST else 0)
        // Adapters may replace the background when they bind a row.
        if (view.getTag(R.id.yolo_card_shape) == shape && view.background === view.getTag(R.id.yolo_card_background))
            return
        val background = background(if (first) outer else inner, if (last) outer else inner)
        val padding = Rect(view.paddingLeft, view.paddingTop, view.paddingRight, view.paddingBottom)
        view.background = background
        view.setTag(R.id.yolo_card_shape, shape)
        view.setTag(R.id.yolo_card_background, background)
        view.setPadding(padding.left, padding.top, padding.right, padding.bottom)
    }

    private fun background(top: Float, bottom: Float): RippleDrawable {
        fun shape(fill: Int) = GradientDrawable().apply {
            setColor(fill)
            cornerRadii = floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom)
        }
        return RippleDrawable(ripple, shape(color), shape(Color.WHITE))
    }

    companion object {
        private const val FIRST = 1
        private const val LAST = 2

        /** For lists where every item is a row. */
        @JvmStatic
        fun all(context: Context) = CardRows(context) { true }

        @JvmStatic
        fun dimension(context: Context, @AttrRes attr: Int): Float {
            val value = TypedValue()
            context.theme.resolveAttribute(attr, value, true)
            return value.getDimension(context.resources.displayMetrics)
        }
    }
}
