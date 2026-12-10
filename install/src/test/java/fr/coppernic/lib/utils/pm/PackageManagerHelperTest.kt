package fr.coppernic.lib.utils.pm

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

// Same SDK as the Access-ER terminals running Android 14
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PackageManagerHelperTest {

    private lateinit var context: Context
    private lateinit var helper: PackageManagerHelper
    private val deleted = mutableListOf<Pair<String, Int>>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        helper = PackageManagerHelper(context)
        helper.packageObserver = object : PackageObserver {
            override fun onPackageDeleted(packageName: String, returnCode: Int) {
                deleted.add(packageName to returnCode)
            }

            override fun onPackageInstalled(packageName: String, returnCode: Int) {
            }
        }
    }

    @After
    fun tearDown() {
        helper.dispose()
    }

    @Test
    fun `should create a mutable explicit broadcast when creating status pending intent`() {
        val pendingIntent = createStatusPendingIntent(context, BROADCAST_ACTION_INSTALL, 42)

        val shadow = shadowOf(pendingIntent)
        assertTrue(shadow.isBroadcast)
        assertTrue(shadow.flags and PendingIntent.FLAG_MUTABLE != 0)
        assertEquals(context.packageName, shadow.savedIntent.`package`)
        assertEquals(BROADCAST_ACTION_INSTALL, shadow.savedIntent.action)
        assertEquals(42, shadow.requestCode)
    }

    @Test
    fun `should report success when uninstalling a package that is not installed`() {
        helper.uninstallPackage("not.installed")

        assertEquals(listOf("not.installed" to DELETE_SUCCEEDED), deleted)
    }

    @Test
    fun `should forward uninstall status to observer when status broadcast is received`() {
        shadowOf(context.packageManager).installPackage(PackageInfo().apply { packageName = "to.remove" })

        helper.uninstallPackage("to.remove")
        context.sendBroadcast(
            Intent(BROADCAST_ACTION_UNINSTALL)
                .setPackage(context.packageName)
                .putExtra("android.content.pm.extra.PACKAGE_NAME", "to.remove")
                .putExtra(EXTRA_LEGACY_STATUS, DELETE_SUCCEEDED)
        )
        shadowOf(android.os.Looper.getMainLooper()).idle()

        assertEquals(listOf("to.remove" to DELETE_SUCCEEDED), deleted)
    }
}
