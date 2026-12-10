package fr.coppernic.lib.utils.debug;

/**
 * Information about the calling code, for debug logs.
 */
public final class DebugInfo {

    /**
     * Depth of the caller of {@link #getMethodName()} in the stack trace built by {@link #getStackTraceElement(int)}:
     * 0 is getStackTraceElement, 1 is getMethodName(int), 2 is getMethodName(), 3 is its caller.
     */
    private static final int CALLER_DEPTH = 3;

    private DebugInfo() {
    }

    /**
     * @return Name of the method calling this one, or an empty string if unknown
     */
    public static String getMethodName() {
        return getMethodName(CALLER_DEPTH);
    }

    /**
     * @param depth Depth in the stack trace: 0 is {@link #getStackTraceElement(int)}, 1 is this method, 2 is its caller
     * @return Name of the method at the given depth, or an empty string if the stack is not that deep
     */
    public static String getMethodName(int depth) {
        StackTraceElement element = getStackTraceElement(depth);
        return element == null ? "" : element.getMethodName();
    }

    /**
     * @param depth Depth in the stack trace: 0 is this method, 1 is its caller
     * @return Stack trace element at the given depth, or null if the stack is not that deep
     */
    public static StackTraceElement getStackTraceElement(int depth) {
        StackTraceElement[] stack = new Throwable().getStackTrace();
        return depth >= 0 && depth < stack.length ? stack[depth] : null;
    }

    /**
     * @return Current thread description and id
     */
    public static String getThreadInfoString() {
        Thread thread = Thread.currentThread();
        return thread + ", id : " + thread.getId();
    }
}
