package fr.coppernic.lib.utils.os

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import fr.coppernic.lib.utils.log.LogDefines
import org.amshove.kluent.shouldBeTrue
import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.MatcherAssert.assertThat
import org.junit.AfterClass
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import timber.log.Timber

class AccessProtectionHelperAndroidTest {

    private lateinit var accessProtectionHelper: AccessProtectionHelper
    private lateinit var context: Context

    companion object {
        @BeforeClass
        @JvmStatic
        fun beforeClass() {
            Timber.plant(Timber.DebugTree())
        }

        @AfterClass
        @JvmStatic
        fun afterClass() {
            Timber.uprootAll()
        }
    }

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        LogDefines.setVerbose(true)
    }

    @Test
    fun notAllowed() {
        accessProtectionHelper = AccessProtectionHelper(context, mapOf(
                "c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8" to setOf("NOPE".toRegex())
        ))
        assertThat(accessProtectionHelper.arePackagesAllowed(setOf(context.packageName)), equalTo(false))
        assertThat(accessProtectionHelper.arePackagesAllowed(setOf("com.android.camera")), equalTo(false))
    }

    // Signature of this test APK: the test no longer depends on the debug key of the machine that built it
    private val ownSignature: String
        get() = AppHelper.getAppSignaturesSHA256(context).lowercase()

    @Test
    fun allowed() {
        accessProtectionHelper = AccessProtectionHelper(context,
                mapOf(ownSignature to setOf("fr.coppernic.lib.utils.test".toRegex()))
        )

        accessProtectionHelper.arePackagesAllowed(setOf(context.packageName)).shouldBeTrue()
    }

    @Test
    fun allowedSeveral() {
        accessProtectionHelper = AccessProtectionHelper(context,
                mapOf(
                        ownSignature
                                to setOf(
                                "or.example.com".toRegex(),
                                "prout.com".toRegex(),
                                "fr.coppernic.lib.utils.test".toRegex()),
                        "748d82e5c019b361c7ad2c6f6ab8587602062ef4f5d444e3a2e44f2d8dcbfac5"
                                to setOf("fr.coppernic.lib.utils.test".toRegex())
                )
        )
        accessProtectionHelper.arePackagesAllowed(setOf(context.packageName)).shouldBeTrue()
    }
}
