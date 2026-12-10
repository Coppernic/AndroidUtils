package fr.coppernic.lib.utils.os

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * AccessProtectionHelper whitelists are built from these signatures: they must not change with the API used to read them.
 */
@RunWith(AndroidJUnit4::class)
class AppHelperAndroidTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun should_return_same_signatures_as_deprecated_api_when_reading_signatures() {
        for (packageName in listOf(context.packageName, "android")) {
            @Suppress("DEPRECATION")
            val expected = context.packageManager
                .getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures?.toList().orEmpty()

            val actual = AppHelper.getAppSignatures(context, packageName)

            assertTrue("No signature for $packageName", actual.isNotEmpty())
            assertEquals(packageName, expected, actual)
        }
    }

    @Test
    fun should_return_same_version_code_as_deprecated_field_when_reading_version_code() {
        @Suppress("DEPRECATION")
        val expected = context.packageManager.getPackageInfo("android", 0).versionCode

        assertEquals(expected, AppHelper.getAppVersionCode(context, "android"))
    }
}
