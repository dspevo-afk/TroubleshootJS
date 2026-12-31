package com.lushprojects.circuitjs1.client;

/**
 * X08: what a capacitance test found. The samples are the solved voltage across the probes
 * while the meter's test source charges them. Over any stretch of samples the charge the
 * meter pushed in is {@code C * (change in volts) + G * (volts * time)}; fitting several
 * stretches gives the capacitance and any resistive path beside it. No part value is read.
 */
final class CapacitanceReading {
    enum Status { VALUE, UNDER_RANGE, OVER_RANGE, PATH, SHORT, UNSTABLE }

    static final double MINIMUM_FARADS = 1e-9, MAXIMUM_FARADS = 10e-3;
    /** A path below 1 Mohm makes the number untrustworthy; lifting a lead removes it. */
    static final double PATH_SIEMENS = 1e-6;
    static final double SHORT_SIEMENS = .1;
    private static final int STRETCHES = 4;
    /** Below this the voltage did not move, so there is nothing charging. */
    private static final double STILL_VOLTS = 1e-9;
    private static final double MAXIMUM_MISFIT = 1e-4;

    final Status status;
    /** Farads for {@link Status#VALUE}, otherwise NaN. */
    final double farads;

    private CapacitanceReading(Status status, double farads) {
        this.status = status;
        this.farads = farads;
    }

    /**
     * Fit samples of volts across the probes against solver time. {@code testVolts} and
     * {@code ohms} are the meter's own source, so the current follows from each voltage.
     */
    static CapacitanceReading fit(double[] time, double[] volts, double testVolts, double ohms) {
        if (time == null || volts == null || time.length != volts.length ||
                time.length <= STRETCHES * 2 || !(ohms > 0))
            throw new IllegalArgumentException("Capacitance fit needs a sampled charge");
        int intervals = time.length - 1;
        double[] charge = new double[STRETCHES], change = new double[STRETCHES],
            area = new double[STRETCHES];
        for (int stretch = 0; stretch < STRETCHES; stretch++) {
            int from = intervals * stretch / STRETCHES, to = intervals * (stretch + 1) / STRETCHES;
            for (int k = from + 1; k <= to; k++) {
                double dt = time[k] - time[k - 1];
                if (!(dt > 0)) return new CapacitanceReading(Status.UNSTABLE, Double.NaN);
                double mean = (volts[k] + volts[k - 1]) / 2;
                charge[stretch] += (testVolts - mean) / ohms * dt;
                area[stretch] += mean * dt;
            }
            change[stretch] = volts[to] - volts[from];
        }
        double cc = 0, ca = 0, aa = 0, cq = 0, aq = 0, qq = 0;
        for (int s = 0; s < STRETCHES; s++) {
            cc += change[s] * change[s];
            ca += change[s] * area[s];
            aa += area[s] * area[s];
            cq += change[s] * charge[s];
            aq += area[s] * charge[s];
            qq += charge[s] * charge[s];
        }
        double determinant = cc * aa - ca * ca;
        double farads, siemens;
        if (cc <= STILL_VOLTS * STILL_VOLTS || !(determinant > 1e-12 * cc * aa)) {
            farads = 0;
            siemens = aa > 0 ? aq / aa : 0;
        } else {
            farads = (cq * aa - aq * ca) / determinant;
            siemens = (aq * cc - cq * ca) / determinant;
        }
        if (Double.isNaN(farads) || Double.isNaN(siemens))
            return new CapacitanceReading(Status.UNSTABLE, Double.NaN);
        if (siemens > SHORT_SIEMENS) return new CapacitanceReading(Status.SHORT, Double.NaN);
        if (siemens > PATH_SIEMENS) return new CapacitanceReading(Status.PATH, Double.NaN);
        double misfit = 0;
        for (int s = 0; s < STRETCHES; s++) {
            double error = charge[s] - farads * change[s] - siemens * area[s];
            misfit += error * error;
        }
        // An open circuit pushes almost no charge, so its misfit means nothing.
        if (farads >= MINIMUM_FARADS && misfit > MAXIMUM_MISFIT * qq)
            return new CapacitanceReading(Status.UNSTABLE, Double.NaN);
        if (farads < MINIMUM_FARADS) return new CapacitanceReading(Status.UNDER_RANGE, Double.NaN);
        if (farads > MAXIMUM_FARADS) return new CapacitanceReading(Status.OVER_RANGE, Double.NaN);
        return new CapacitanceReading(Status.VALUE, farads);
    }

    /** Rebuild a reading from the meter's stored state. */
    static CapacitanceReading of(double statusOrdinal, double farads) {
        return new CapacitanceReading(Status.values()[(int) statusOrdinal], farads);
    }

    String display() {
        switch (status) {
        case VALUE: return CircuitElm.getUnitText(farads, "F");
        case UNDER_RANGE: return "< 1 nF";
        case OVER_RANGE: return "> 10 mF";
        case PATH: return "PATH";
        case SHORT: return "SHORT";
        default: return "UNSTABLE";
        }
    }

    /** What the player can do about a reading that is not a number. */
    String advice() {
        return status == Status.PATH || status == Status.SHORT || status == Status.UNSTABLE ?
            "Other path; lift a lead" : "";
    }
}
