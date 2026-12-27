package com.lushprojects.circuitjs1.client;

/** One immutable picture of the oscilloscope display; holds no solver ownership. */
final class ScopeScreen {
    static final class Trace {
        /** Bottom status line for this trace, or null for a trace described by the header. */
        final String caption;
        final String color;
        final double voltsPerDivision;
        /** Subtracted from every sample before drawing (AC coupling). */
        final double offset;
        final SolverTimeSample[] samples;
        final boolean drawable;

        Trace(String caption, String color, double voltsPerDivision, double offset,
                SolverTimeSample[] samples, boolean drawable) {
            this.caption = caption;
            this.color = color;
            this.voltsPerDivision = voltsPerDivision;
            this.offset = offset;
            this.samples = samples;
            this.drawable = drawable;
        }
    }

    final String header;
    final double viewStart;
    final double captureSeconds;
    final double maximumGap;
    final Trace[] traces;

    ScopeScreen(String header, double viewStart, double captureSeconds, double maximumGap,
            Trace[] traces) {
        this.header = header;
        this.viewStart = viewStart;
        this.captureSeconds = captureSeconds;
        this.maximumGap = maximumGap;
        this.traces = traces;
    }

    String description() {
        StringBuilder text = new StringBuilder(header);
        for (int i = 0; i < traces.length; i++)
            if (traces[i].caption != null)
                text.append(". ").append(traces[i].caption);
        return text.toString();
    }
}
