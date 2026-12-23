package fr.coppernic.lib.utils.result

import android.os.Parcel
import fr.coppernic.lib.utils.robolectric.RobolectricTest
import org.hamcrest.CoreMatchers
import org.hamcrest.MatcherAssert
import org.junit.Test
import org.robolectric.annotation.Config

class ResultParcelableTest : RobolectricTest() {

    @Test
    fun parcelable() {
        assertRoundTrip(RESULT.ERROR)
    }

    // Android 10 to 12 read the parcel with the deprecated readSerializable()
    @Config(sdk = [29])
    @Test
    fun `should read result back when parcel is read on Android 10`() {
        assertRoundTrip(RESULT.OK)
    }

    @Config(sdk = [33])
    @Test
    fun `should read result back when parcel is read on Android 13`() {
        assertRoundTrip(RESULT.OK)
    }

    // Android 14+ read the parcel with the typed readSerializable()
    @Config(sdk = [34])
    @Test
    fun `should read result back when parcel is read on Android 14`() {
        assertRoundTrip(RESULT.OK)
    }

    private fun assertRoundTrip(resultOut: RESULT) {
        val cpcResultOut = ResultParcelable(resultOut)

        val parcel = Parcel.obtain()
        cpcResultOut.writeToParcel(parcel, 0)

        parcel.setDataPosition(0)

        val cpcResultIn = ResultParcelable.createFromParcel(parcel)
        val resultIn = cpcResultIn.result
        MatcherAssert.assertThat(resultIn, CoreMatchers.`is`(resultOut))
    }

}
