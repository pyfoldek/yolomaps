package app.organicmaps.yolo

import android.location.Location
import android.view.View
import android.widget.TextView
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import app.organicmaps.MwmApplication
import app.organicmaps.sdk.Framework
import app.organicmaps.sdk.location.LocationListener
import app.organicmaps.sdk.util.StringUtils

/** Speed and altitude over the map, visible while there is something to show. */
class SpeedChip(private val view: TextView) : DefaultLifecycleObserver, LocationListener {
    private val locationHelper = MwmApplication.from(view.context).locationHelper

    override fun onStart(owner: LifecycleOwner) = locationHelper.addListener(this)

    override fun onStop(owner: LifecycleOwner) = locationHelper.removeListener(this)

    override fun onLocationUpdated(location: Location) {
        val speed = if (location.hasSpeed() && location.speed >= MIN_SPEED)
            StringUtils.nativeFormatSpeedAndUnits(location.speed.toDouble()).let { "${it.first} ${it.second}" } else null
        val altitude = if (location.hasAltitude()) "▲ " + Framework.nativeFormatAltitude(location.altitude) else null
        val text = listOfNotNull(speed, altitude).joinToString("  ·  ")
        view.text = text
        view.visibility = if (text.isEmpty()) View.GONE else View.VISIBLE
    }

    private companion object {
        /** GPS noise of a standing phone, m/s. */
        const val MIN_SPEED = 0.6f
    }
}
