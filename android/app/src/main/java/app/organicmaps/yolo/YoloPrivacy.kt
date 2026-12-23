package app.organicmaps.yolo

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.view.View
import android.view.WindowManager
import app.organicmaps.MwmApplication
import app.organicmaps.SplashActivity
import app.organicmaps.sdk.Framework
import app.organicmaps.sdk.routing.RoutingController
import app.organicmaps.sdk.search.SearchRecents
import app.organicmaps.sdk.util.NetworkGuard

/** Offline mode, proxy, app lock, hidden screen and removal of traces. */
object YoloPrivacy {
    private const val TOR = "127.0.0.1:9050"

    private var locked = false

    @JvmStatic
    fun init(app: Context) {
        applyNetwork(app)
        locked = isLockEnabled(app)
    }

    /** A proxy with a broken address blocks the network: falling back to a direct connection would expose the user. */
    fun applyNetwork(context: Context) {
        val prefs = YoloPrefs.of(context)
        val address = when (prefs.getString(YoloPrefs.PROXY, "off")) {
            "tor" -> TOR
            "custom" -> prefs.getString(YoloPrefs.PROXY_ADDRESS, "").orEmpty()
            else -> null
        }
        val proxy = address?.let(NetworkGuard::parseSocks)
        NetworkGuard.setProxy(proxy)
        NetworkGuard.setOffline(prefs.getBoolean(YoloPrefs.OFFLINE, false) || (address != null && proxy == null))
    }

    fun canLock(context: Context): Boolean =
        (context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isKeyguardSecure

    private fun isLockEnabled(context: Context) =
        YoloPrefs.of(context).getBoolean(YoloPrefs.LOCK, false) && canLock(context)

    @JvmStatic
    fun onActivityCreated(activity: Activity) = applySecureFlag(activity)

    fun applySecureFlag(activity: Activity) {
        val prefs = YoloPrefs.of(activity)
        if (prefs.getBoolean(YoloPrefs.SECURE_SCREEN, false))
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    @JvmStatic
    fun onActivityStarted(activity: Activity) {
        // The splash screen shows nothing and is replaced by the map at once.
        if (activity is LockActivity || activity is SplashActivity)
            return
        val hide = locked && isLockEnabled(activity)
        activity.window.decorView.visibility = if (hide) View.INVISIBLE else View.VISIBLE
        if (hide)
            activity.startActivity(Intent(activity, LockActivity::class.java))
    }

    /** The lock may be opened so fast that the screen under it is not even stopped, and so not started again. */
    @JvmStatic
    fun onActivityResumed(activity: Activity) {
        if (!locked)
            activity.window.decorView.visibility = View.VISIBLE
    }

    val isLocked get() = locked

    fun unlock() {
        locked = false
    }

    /** The whole app went to the background. The driver must not have to unlock the phone during a trip. */
    @JvmStatic
    fun onBackground(app: MwmApplication) {
        if (RoutingController.get().isNavigating)
            return
        locked = isLockEnabled(app)
        if (YoloPrefs.of(app).getBoolean(YoloPrefs.CLEAR_ON_EXIT, false) && app.mapsReadiness.isReady)
            SearchRecents.clear()
    }

    /** Search history, unfinished route, parking spot and cached files. Bookmarks, tracks and maps stay. */
    fun wipe(context: Context) {
        SearchRecents.clear()
        if (!RoutingController.get().isNavigating)
            Framework.nativeDeleteSavedRoutePoints()
        Parking.forget(context)
        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        context.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
    }
}
