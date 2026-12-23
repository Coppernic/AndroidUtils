package fr.coppernic.lib.utils.debug;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.After;
import org.junit.Ignore;
import org.junit.Test;

import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import timber.log.Timber;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

public class LTest {

    @After
    public void tearDown() {
        Timber.uprootAll();
    }

    @Ignore("Fail in some obscure cases")
    @Test
    public void testM() {
        Timber.plant(new TestTree("test", "testM"));
        L.sDepth = 2;
        L.m("test");
    }

    @Test
    public void should_forward_slf4j_logs_to_timber_when_slf4j_timber_is_bound() {
        // slf4j-timber is built against Timber 4: check it still works with Timber 5
        final List<String> messages = new ArrayList<>();
        Timber.plant(new Timber.Tree() {
            @Override
            protected void log(int priority, @Nullable String tag, @NotNull String message, @Nullable Throwable t) {
                messages.add(message);
            }
        });

        LoggerFactory.getLogger("test").error("hello");

        assertThat(messages.contains("hello"), is(true));
    }

    private static class TestTree extends Timber.Tree {

        final String tag;
        final String message;

        private TestTree(String tag, String message) {
            this.tag = tag;
            this.message = message;
        }

        @Override
        protected void log(int priority, @Nullable String tag, @NotNull String message, @Nullable Throwable t) {
            assertThat(tag, is(this.tag));
            assertThat(message, is(this.message));
        }
    }
}
