package app.organicmaps.yolo

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroupAdapter
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import app.organicmaps.R
import app.organicmaps.util.bottomsheet.MenuAdapter
import app.organicmaps.util.bottomsheet.MenuBottomSheetItem
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/** Inflates the screens and draws them to build/previews, so that they can be looked at without a phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class, qualifiers = "ru-w411dp-h891dp-xhdpi")
class PreviewTest {
    class Host : AppCompatActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            setTheme(R.style.MwmTheme)
            YoloLook.applyTo(this)
            super.onCreate(savedInstanceState)
            setContentView(FrameLayout(this).apply { id = android.R.id.custom })
        }
    }

    class MainPrefs : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) =
            setPreferencesFromResource(R.xml.prefs_main, rootKey)

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            setDivider(null)
            view.setBackgroundColor(requireContext().getColor(R.color.bg_window))
            listView.addItemDecoration(CardRows(requireContext()) {
                (listView.adapter as PreferenceGroupAdapter).getItem(it) !is PreferenceCategory
            })
        }
    }

    private fun inBothThemes(name: String, fill: (Host, ViewGroup) -> Unit) {
        for (theme in listOf("night", "notnight")) {
            RuntimeEnvironment.setQualifiers("+$theme")
            val controller = Robolectric.buildActivity(Host::class.java).setup()
            val root = controller.get().findViewById<ViewGroup>(android.R.id.custom)
            fill(controller.get(), root)
            ShadowLooper.idleMainLooper()
            val metrics = controller.get().resources.displayMetrics
            root.measure(View.MeasureSpec.makeMeasureSpec(metrics.widthPixels, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(metrics.heightPixels, View.MeasureSpec.EXACTLY))
            root.layout(0, 0, root.measuredWidth, root.measuredHeight)
            val bitmap = Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
            root.draw(Canvas(bitmap))
            val file = File("build/previews/$name-$theme.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            controller.pause().stop().destroy()
        }
    }

    /** The theme is switched while the app is running, colors of the previous one must not stick. */
    @Test
    fun iconsFollowTheTheme() {
        for (night in listOf(true, false, true)) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(if (night) 2 else 1)
            val controller = Robolectric.buildActivity(Host::class.java).setup()
            val activity = controller.get()
            val button = activity.layoutInflater.inflate(R.layout.map_buttons_layers, FrameLayout(activity), true)
                .findViewById<android.widget.ImageView>(R.id.layers_button)
            val expected = activity.getColor(if (night) R.color.yolo_d_primary else R.color.yolo_l_primary)
            org.junit.Assert.assertEquals("night = $night", Integer.toHexString(expected),
                Integer.toHexString(button.imageTintList!!.defaultColor))
            controller.pause().stop().destroy()
        }
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(-1)
    }

    private fun layout(name: String, @LayoutRes id: Int, background: Int = 0, prepare: (View) -> Unit = {}) =
        inBothThemes(name) { activity, root ->
            root.setBackgroundColor(if (background == 0) activity.getColor(R.color.bg_window) else background)
            prepare(activity.layoutInflater.inflate(id, root, true))
        }

    private fun fragment(name: String, create: () -> Fragment) = inBothThemes(name) { activity, _ ->
        activity.supportFragmentManager.beginTransaction().replace(android.R.id.custom, create()).commitNow()
    }

    @Test
    fun mapButtons() = inBothThemes("map") { activity, root ->
        root.setBackgroundColor(MAP)
        val view = activity.layoutInflater.inflate(R.layout.map_buttons_layout_regular, root, true)
        YoloMapButtons.applyLook(view)
    }

    @Test
    fun menu() = inBothThemes("menu") { activity, root ->
        root.setBackgroundColor(MAP)
        val view = activity.layoutInflater.inflate(R.layout.bottom_sheet, root, false)
        root.addView(view, FrameLayout.LayoutParams(-1, -2, android.view.Gravity.BOTTOM))
        view.setBackgroundColor(activity.getColor(R.color.bg_panel))
        val items = arrayListOf(
            MenuBottomSheetItem(R.string.placepage_add_place_button, R.drawable.ic_plus) {},
            MenuBottomSheetItem(R.string.download_maps, R.drawable.ic_download, 3) {},
            MenuBottomSheetItem(R.string.start_track_recording, R.drawable.ic_distance_travelled) {},
            MenuBottomSheetItem(R.string.settings, R.drawable.ic_settings) {},
            MenuBottomSheetItem(R.string.share_my_location, R.drawable.ic_share) {},
            MenuBottomSheetItem(R.string.yolo_look, R.drawable.ic_palette) {},
            MenuBottomSheetItem(R.string.privacy, R.drawable.ic_yolo_shield) {},
            MenuBottomSheetItem(R.string.about_menu_title, R.drawable.ic_question_mark) {})
        view.findViewById<RecyclerView>(R.id.bottomSheetMenuContainer).apply {
            adapter = MenuAdapter(items, R.layout.yolo_menu_tile) {}
            layoutManager = GridLayoutManager(activity, 3)
        }
        view.findViewById<View>(R.id.yolo_credit).visibility = View.VISIBLE
    }

    @Test
    fun settings() = fragment("settings") { MainPrefs() }

    @Test
    fun look() = fragment("settings-look") { YoloLookFragment() }

    @Test
    fun privacy() = fragment("settings-privacy") { YoloPrivacyFragment() }

    private class Rows(private val layouts: List<Int>, private val texts: List<String>) :
        RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        override fun getItemCount() = layouts.size
        override fun getItemViewType(position: Int) = layouts[position]
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
            object : RecyclerView.ViewHolder(
                android.view.LayoutInflater.from(parent.context).inflate(viewType, parent, false)) {}

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val ids = listOf(R.id.title, R.id.name, R.id.description, R.id.region, R.id.size, R.id.distance)
            val views = ids.mapNotNull { holder.itemView.findViewById<TextView>(it) }
                .ifEmpty { listOfNotNull(holder.itemView as? TextView) }
            views.forEachIndexed { i, view -> view.text = texts[(position + i) % texts.size] }
        }
    }

    private fun rows(name: String, layouts: List<Int>, texts: List<String>) = inBothThemes(name) { activity, root ->
        root.setBackgroundColor(activity.getColor(R.color.bg_window))
        root.addView(RecyclerView(activity).apply {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(activity)
            adapter = Rows(layouts, texts)
            addItemDecoration(CardRows(activity) { layouts[it] != R.layout.downloader_item_header })
        })
    }

    @Test
    fun searchResults() = rows("search", List(6) { R.layout.item_search_result }, listOf("Кофейня", "Аптека", "Парк"))

    @Test
    fun searchHistory() = rows("search-history", List(5) { R.layout.item_search_recent }, listOf("кофе", "аптека"))

    @Test
    fun downloader() = rows("downloader", listOf(R.layout.downloader_item_header) +
        List(3) { R.layout.downloader_item } + R.layout.downloader_item_header + List(5) { R.layout.downloader_item },
        listOf("Россия", "Армения", "Грузия"))

    @Test
    fun bookmarks() = rows("bookmarks", List(4) { R.layout.item_bookmark_category }, listOf("Мои метки", "Поездка"))

    @Test
    fun lock() = layout("lock", R.layout.yolo_lock)

    @Test
    fun splash() = layout("splash", R.layout.activity_splash)

    @Test
    fun about() = layout("about", R.layout.about)

    @Test
    fun hud() = layout("hud", R.layout.yolo_hud) {
        it.findViewById<TextView>(R.id.hud_speed).text = "87"
        it.findViewById<TextView>(R.id.hud_units).text = "км/ч"
        it.findViewById<TextView>(R.id.hud_distance).text = "350 м"
        it.findViewById<TextView>(R.id.hud_street).text = "Ленинградский проспект"
        it.findViewById<TextView>(R.id.hud_arrival).text = "18:42  ·  12 км"
        it.findViewById<TextView>(R.id.hud_limit).apply {
            text = "80"
            visibility = View.VISIBLE
        }
    }

    @Test
    fun navigationTop() = layout("navigation-top", R.layout.layout_nav_top, MAP)

    @Test
    fun navigationBottom() = layout("navigation-bottom", R.layout.layout_nav_bottom, MAP)

    @Test
    @Config(qualifiers = "ru-w891dp-h411dp-land-xhdpi")
    fun mapButtonsLandscape() = inBothThemes("map-land") { activity, root ->
        root.setBackgroundColor(MAP)
        YoloMapButtons.applyLook(activity.layoutInflater.inflate(R.layout.map_buttons_layout_regular, root, true))
    }

    private companion object {
        const val MAP = 0xFF8FA98A.toInt()
    }
}
