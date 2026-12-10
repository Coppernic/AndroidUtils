package fr.coppernic.lib.utils.os

import android.content.pm.Signature
import fr.coppernic.lib.utils.robolectric.RobolectricTest
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.MatcherAssert.assertThat
import org.junit.Test

class AppHelperSignaturesTest : RobolectricTest() {

    private val original = Signature("0a01")
    private val rotated = Signature("0b02")
    private val other = Signature("0c03")

    @Test
    fun `should return the original certificate when the key was rotated`() {
        val signatures = legacySignatures(false, arrayOf(rotated), arrayOf(original, rotated))
        assertThat(signatures, `is`(listOf(original)))
    }

    @Test
    fun `should return the current certificate when the key was never rotated`() {
        val signatures = legacySignatures(false, arrayOf(original), arrayOf(original))
        assertThat(signatures, `is`(listOf(original)))
    }

    @Test
    fun `should return every signer when the apk has multiple signers`() {
        val signatures = legacySignatures(true, arrayOf(original, other), null)
        assertThat(signatures, `is`(listOf(original, other)))
    }

    @Test
    fun `should return no signature when the history is missing`() {
        assertThat(legacySignatures(false, null, null), `is`(emptyList()))
    }
}
