package app.organicmaps.yolo

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import org.robolectric.RuntimeEnvironment
import app.organicmaps.sdk.util.NetworkGuard
import java.net.InetSocketAddress
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class PrivacyTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @After
    fun reset() {
        NetworkGuard.setOffline(false)
        NetworkGuard.setProxy(null)
    }

    private fun apply(vararg values: Pair<String, Any>) {
        YoloPrefs.of(context).edit {
            clear()
            for ((key, value) in values)
                if (value is Boolean) putBoolean(key, value) else putString(key, value as String)
        }
        YoloPrivacy.applyNetwork(context)
    }

    @Test
    fun theDefaultConnectionIsDirect() {
        apply()
        assertTrue(NetworkGuard.isDirect())
    }

    @Test
    fun offlineModeBlocksTheNetwork() {
        apply(YoloPrefs.OFFLINE to true)
        assertTrue(NetworkGuard.isOffline())
    }

    @Test
    fun torGoesThroughOrbot() {
        apply(YoloPrefs.PROXY to "tor")
        val address = NetworkGuard.getProxy()!!.address() as InetSocketAddress
        assertEquals("127.0.0.1", address.hostString)
        assertEquals(9050, address.port)
        assertFalse(NetworkGuard.isOffline())
        assertFalse(NetworkGuard.isDirect())
    }

    @Test
    fun aProxyWithoutAnAddressDoesNotFallBackToADirectConnection() {
        apply(YoloPrefs.PROXY to "custom")
        assertTrue(NetworkGuard.isOffline())
        apply(YoloPrefs.PROXY to "custom", YoloPrefs.PROXY_ADDRESS to "nonsense")
        assertTrue(NetworkGuard.isOffline())
    }

    @Test
    fun proxyAddressIsChecked() {
        for (wrong in listOf("", "host", ":80", "host:", "host:0", "host:70000", "host:x"))
            assertNull(wrong, NetworkGuard.parseSocks(wrong))
        assertNotNull(NetworkGuard.parseSocks(" proxy.example:1080 "))
    }

    @Test
    fun parkingSurvivesStorage() {
        assertNull(Parking.get(context))
        Parking.save(context, 55.751244, -37.618423, 1234)
        assertEquals(Parking.Spot(55.751244, -37.618423, 1234), Parking.get(context))
        Parking.forget(context)
        assertNull(Parking.get(context))
        assertNull(Parking.parse("1;2"))
        assertNull(Parking.parse("a;2;3"))
    }
}
