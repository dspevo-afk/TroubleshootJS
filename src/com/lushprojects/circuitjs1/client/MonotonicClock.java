package com.lushprojects.circuitjs1.client;

import com.google.gwt.core.client.GWT;

/**
 * Millisecond clock for elapsed-time budgets. It is not a time of day.
 *
 * Browsers periodically re-synchronise Date.now() with the system clock, which
 * can step it backwards by a few milliseconds. The solver and generation budgets
 * reject a clock that moves backwards, so a long preparation failed whenever a
 * step landed inside an operation. performance.now() never moves backwards.
 */
final class MonotonicClock {
    private MonotonicClock() { }
    /** Whole milliseconds, never decreasing within one page. */
    static double millis() {
        return GWT.isScript() ? pageMillis() : (double)System.currentTimeMillis();
    }
    private static native double pageMillis() /*-{
        return Math.floor($wnd.performance.now());
    }-*/;
}
