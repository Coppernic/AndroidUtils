package fr.coppernic.lib.utils.net

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import fr.coppernic.lib.utils.robolectric.RobolectricTest
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Test
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities

@Config(sdk = [34])
class NetHelperTest : RobolectricTest() {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private fun setDefaultNetworkCapabilities(vararg capabilities: Int) {
        val caps = ShadowNetworkCapabilities.newInstance()
        capabilities.forEach { shadowOf(caps).addCapability(it) }
        shadowOf(cm).setNetworkCapabilities(cm.activeNetwork, caps)
    }

    @Test
    fun `should be connected when the default network is not suspended`() {
        setDefaultNetworkCapabilities(NetworkCapabilities.NET_CAPABILITY_NOT_SUSPENDED)
        assertThat(NetHelper.isConnected(context), `is`(true))
    }

    @Test
    fun `should not be connected when the default network is suspended`() {
        setDefaultNetworkCapabilities()
        assertThat(NetHelper.isConnected(context), `is`(false))
    }

    @Test
    fun `should not be connected when there is no default network`() {
        shadowOf(cm).setDefaultNetworkActive(false)
        shadowOf(cm).setActiveNetworkInfo(null)
        assertThat(NetHelper.isConnected(context), `is`(false))
    }
}
