package fr.coppernic.lib.utils.debug

import org.hamcrest.MatcherAssert.assertThat
import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.containsString
import org.junit.Test

class DebugInfoTest {

    @Test
    fun `should return caller method name when called without depth`() {
        assertThat(callerName(), `is`("callerName"))
    }

    @Test
    fun `should return caller of caller when depth is 3`() {
        assertThat(nameAtDepth3(), `is`("should return caller of caller when depth is 3"))
    }

    @Test
    fun `should return empty string when depth is out of stack`() {
        assertThat(DebugInfo.getMethodName(Int.MAX_VALUE), `is`(""))
        assertThat(DebugInfo.getMethodName(-1), `is`(""))
    }

    @Test
    fun `should describe current thread when getting thread info`() {
        val thread = Thread.currentThread()
        assertThat(DebugInfo.getThreadInfoString(), containsString(thread.name))
        assertThat(DebugInfo.getThreadInfoString(), containsString("id : ${thread.id}"))
    }

    private fun callerName(): String = DebugInfo.getMethodName()

    // Same depth as L.sDepth: 0 getStackTraceElement, 1 getMethodName(int), 2 this method, 3 its caller
    private fun nameAtDepth3(): String = DebugInfo.getMethodName(3)
}
