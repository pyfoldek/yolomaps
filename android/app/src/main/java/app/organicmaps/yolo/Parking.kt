package app.organicmaps.yolo

import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.text.format.DateUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import app.organicmaps.MwmApplication
import app.organicmaps.R
import app.organicmaps.SplashActivity
import app.organicmaps.sdk.Router
import app.organicmaps.sdk.bookmarks.data.MapObject
import app.organicmaps.sdk.routing.RoutingController
import app.organicmaps.sdk.util.StringUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

/** Remembers in one tap where the car was left and leads back to it. Never leaves the phone. */
object Parking {
    private const val KEY = "parking"

    data class Spot(val lat: Double, val lon: Double, val time: Long)

    fun get(context: Context): Spot? = parse(YoloPrefs.of(context).getString(KEY, null))

    internal fun parse(value: String?): Spot? {
        val parts = value?.split(';') ?: return null
        if (parts.size != 3)
            return null
        return Spot(parts[0].toDoubleOrNull() ?: return null, parts[1].toDoubleOrNull() ?: return null,
            parts[2].toLongOrNull() ?: return null)
    }

    fun save(context: Context, lat: Double, lon: Double, time: Long = System.currentTimeMillis()) =
        YoloPrefs.of(context).edit { putString(KEY, "$lat;$lon;$time") }

    fun forget(context: Context) = YoloPrefs.of(context).edit { remove(KEY) }

    @JvmStatic
    fun onClick(activity: AppCompatActivity) {
        val here = MwmApplication.from(activity).locationHelper.savedLocation
        val spot = get(activity)
        if (spot != null)
            showSpot(activity, spot, here)
        else if (here == null)
            Toast.makeText(activity, R.string.yolo_parking_no_location, Toast.LENGTH_LONG).show()
        else {
            save(activity, here.latitude, here.longitude)
            Toast.makeText(activity, R.string.yolo_parking_saved, Toast.LENGTH_LONG).show()
        }
    }

    private fun showSpot(activity: AppCompatActivity, spot: Spot, here: Location?) {
        val ago = DateUtils.getRelativeTimeSpanString(spot.time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS)
        val distance = here?.let {
            val result = FloatArray(1)
            Location.distanceBetween(it.latitude, it.longitude, spot.lat, spot.lon, result)
            StringUtils.nativeFormatDistance(result[0].toDouble()).toString(activity)
        }
        MaterialAlertDialogBuilder(activity, R.style.MwmTheme_AlertDialog)
            .setTitle(R.string.yolo_parking_title)
            .setMessage(listOfNotNull(distance, ago).joinToString(" · "))
            .setPositiveButton(R.string.yolo_parking_route) { _, _ -> route(activity, spot) }
            .setNegativeButton(R.string.yolo_parking_show) { _, _ -> show(activity, spot) }
            .setNeutralButton(R.string.delete) { _, _ -> forget(activity) }
            .show()
    }

    private fun route(activity: AppCompatActivity, spot: Spot) {
        val car = MapObject.createMapObject(MapObject.POI, activity.getString(R.string.yolo_parking_title), "", spot.lat,
            spot.lon)
        RoutingController.get().prepare(MwmApplication.from(activity).locationHelper.myPosition, car, Router.Pedestrian)
    }

    /** The same way as a geo link from another app: with a mark and a place page. */
    private fun show(activity: AppCompatActivity, spot: Spot) {
        val point = String.format(Locale.US, "%.6f,%.6f", spot.lat, spot.lon)
        val label = Uri.encode(activity.getString(R.string.yolo_parking_title))
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$point?q=$point($label)"))
            .setClass(activity, SplashActivity::class.java))
    }
}
