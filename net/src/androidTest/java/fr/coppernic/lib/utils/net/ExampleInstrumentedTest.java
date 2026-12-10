package fr.coppernic.lib.utils.net;

import android.content.Context;
import android.content.Intent;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {
    @Test
    public void useAppContext() {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        assertEquals("fr.coppernic.lib.utils.net.test", appContext.getPackageName());

        // Not every terminal has an ethernet settings screen (Access-ER has none)
        Intent intent = new Intent("android.settings.ETHERNET_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (intent.resolveActivity(appContext.getPackageManager()) != null) {
            appContext.startActivity(intent);
        }
    }
}
