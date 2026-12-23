package app.organicmaps.yolo

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import app.organicmaps.MwmApplication
import app.organicmaps.R
import app.organicmaps.base.BaseMwmFragmentActivity
import app.organicmaps.sdk.Framework
import app.organicmaps.sdk.Router
import app.organicmaps.sdk.location.LocationListener
import app.organicmaps.sdk.routing.RoutingController
import app.organicmaps.sdk.util.StringUtils
import app.organicmaps.util.Utils

/**
 * Head-up display: the phone lies on the dashboard with its top towards the windshield, the glass turns
 * the picture upside down, so the picture is drawn upside down too. A tap switches the mirroring.
 */
class HudActivity : BaseMwmFragmentActivity(), LocationListener {
    private var mirrored = true

    override fun getContentLayoutResId() = R.layout.yolo_hud

    override fun getStatusBarStyle(): SystemBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)

    override fun onSafeCreate(savedInstanceState: Bundle?) {
        super.onSafeCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.apply { screenBrightness = 1f }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        mirrored = savedInstanceState?.getBoolean(MIRRORED, true) ?: true
        val root = findViewById<View>(R.id.hud)
        root.setOnClickListener {
            mirrored = !mirrored
            applyMirror()
        }
        applyMirror()
    }

    private fun applyMirror() {
        findViewById<View>(R.id.hud_content).scaleY = if (mirrored) -1f else 1f
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(MIRRORED, mirrored)
    }

    override fun onStart() {
        super.onStart()
        if (!isFinishing)
            MwmApplication.from(this).locationHelper.addListener(this)
    }

    override fun onStop() {
        MwmApplication.from(this).locationHelper.removeListener(this)
        super.onStop()
    }

    override fun onLocationUpdated(location: Location) {
        if (!RoutingController.get().isNavigating) {
            finish()
            return
        }
        val speed = findViewById<TextView>(R.id.hud_speed)
        val metersPerSecond = if (location.hasSpeed()) location.speed.toDouble() else 0.0
        val formatted = StringUtils.nativeFormatSpeedAndUnits(metersPerSecond)
        speed.text = formatted.first
        findViewById<TextView>(R.id.hud_units).text = formatted.second

        val info = Framework.nativeGetRouteFollowingInfo() ?: return
        val limit = if (info.speedLimitMps > 0) StringUtils.nativeFormatSpeed(info.speedLimitMps) else 0
        val tooFast = limit > 0 && StringUtils.nativeFormatSpeed(metersPerSecond) > limit
        speed.setTextColor(if (tooFast) OVER_LIMIT else Color.WHITE)
        findViewById<TextView>(R.id.hud_limit).apply {
            text = limit.toString()
            visibility = if (limit > 0) View.VISIBLE else View.INVISIBLE
        }
        findViewById<ImageView>(R.id.hud_turn).apply {
            val pedestrian = Router.getRender() == Router.Pedestrian
            setImageResource(
                if (pedestrian) info.pedestrianDirection.turnRes else info.carDirection.getTurnRes(info.exitNum))
            imageTintList = ColorStateList.valueOf(Color.WHITE)
        }
        findViewById<TextView>(R.id.hud_distance).text = Utils.formatDistance(this, info.distToTurn)
        findViewById<TextView>(R.id.hud_street).text = info.nextStreet
        findViewById<TextView>(R.id.hud_arrival).text =
            "${Utils.formatArrivalTime(this, info.totalTimeInSeconds)}  ·  ${info.distToTarget.toString(this)}"
    }

    companion object {
        private const val MIRRORED = "mirrored"
        private val OVER_LIMIT = Color.rgb(0xFF, 0x52, 0x52)

        @JvmStatic
        fun start(context: Context) = context.startActivity(Intent(context, HudActivity::class.java))
    }
}
