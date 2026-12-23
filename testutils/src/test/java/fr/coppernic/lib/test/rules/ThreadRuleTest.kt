package fr.coppernic.lib.test.rules

import org.junit.*
import timber.log.Timber

class ThreadRuleTest {

    companion object {
        @BeforeClass
        @JvmStatic
        fun beforeClass() {
            Timber.plant(object : Timber.Tree() {
                override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
                    println(message)
                }
            })
        }

        @AfterClass
        @JvmStatic
        fun afterClass() {
            Timber.uprootAll()
        }
    }

    @Rule
    @JvmField
    val threadRule = ThreadRule()

    @Before
    fun setUp() {
        Timber.d("setUp: I am on thread ${Thread.currentThread()}")
    }

    @Test
    fun thread() {
        Timber.d("thread: I am on thread ${Thread.currentThread()}")
    }
}
