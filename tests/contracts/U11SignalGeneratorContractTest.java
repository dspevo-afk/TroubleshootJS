package com.lushprojects.circuitjs1.client;

import static com.lushprojects.circuitjs1.client.U11PreampContractTest.*;

import java.util.Vector;

/** U11 bench signal generator in the real solver, clipped to the preamp board. */
public final class U11SignalGeneratorContractTest {
    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            injection();
            meterReadsEveryPoint();
            signalTrace();
            supplyConflict();
            mainsProtection();
            readiness();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: U11 signal generator contracts assertions=" + assertions);
    }

    /** The generator is a real 600 ohm source: it loads and is loaded, and off means absent. */
    private static void injection() {
        Fixture f = install(3L, null);
        try {
            int before = f.sim.elmList.size();
            BenchGenerator generator = f.sim.benchGenerator;
            check("CLIPS".equals(generator.blockedReason()), "no output without both clips");
            generator.setOutput(true);
            check(!generator.isOn() && f.sim.elmList.size() == before, "nothing is added unclipped");
            generator.clip(true, probe(f, "J2.1"));
            generator.clip(false, probe(f, "J2.2"));
            check(f.sim.elmList.size() == before, "clipping on with the output off changes nothing");
            generator.setOutput(true);
            check(generator.isDriving() && f.sim.elmList.size() == before + 1, "output joins the circuit");
            run(f, .15);
            double input = rms(f, "J2.1");
            double open = .1 / Math.sqrt(2);
            check(input > .85 * open && input < .97 * open,
                "the input loads the 600 ohm source: " + input + " of " + open);
            generator.nextAmplitude();
            run(f, .1);
            check(rms(f, "J2.1") > 4.5 * input, "a higher level raises the signal at once");
            generator.toggleShape();
            run(f, .1);
            check(rms(f, "J2.1") > 6 * input, "a square wave carries more RMS than a sine");
            generator.nextOffset();
            run(f, .15);
            check(Math.abs(mean(f, "J2.1") - 1) < .1, "the offset shows as DC: " + mean(f, "J2.1"));
            generator.setOutput(false);
            check(!generator.isDriving() && f.sim.elmList.size() == before, "output off leaves no source");
            generator.setOutput(true);
            generator.reset();
            check(!generator.isOn() && generator.getRed() == null && generator.getBlack() == null &&
                f.sim.elmList.size() == before, "reset removes source and clips");
        } finally { f.sim.benchGenerator.reset(); detach(f); }
    }

    /** With the generator standing in for the sensor, the AC range answers at every traced point. */
    private static void meterReadsEveryPoint() {
        for (long seed = 3; seed <= 3; seed++) {
            Vector<String> keys = hypotheses(seed);
            keys.add(null);
            for (String key : keys) {
                Fixture f = install(seed, key);
                try {
                    String id = "healthy";
                    if (key != null) {
                        f.owner.getFaultBinding().setApplied(true);
                        id = f.owner.getFaultBinding().getFault().getId();
                    }
                    run(f, .3);
                    f.sim.benchGenerator.clip(true, probe(f, "J2.1"));
                    f.sim.benchGenerator.clip(false, probe(f, "J2.2"));
                    f.sim.benchGenerator.setOutput(true);
                    run(f, .1);
                    for (String pad : new String[] { "Q1.B", "Q1.C", "J3.1" }) {
                        f.sim.generatedBoardVerificationPending = false;
                        f.sim.analyzeFlag = false;
                        VoltageMeasurementResult reading =
                            f.sim.measureAcVoltage(endpoint(f, pad), endpoint(f, "J1.2"));
                        check(reading.isNumeric() ||
                                reading.getStatus() == VoltageMeasurementResult.Status.NO_SIGNAL,
                            id + " " + pad + " reads " + reading.getStatus());
                    }
                } finally { f.sim.benchGenerator.reset(); detach(f); }
            }
        }
    }

    /** Where the signal stops is what tells an open C1 from an open C2. */
    private static void signalTrace() {
        for (String capacitor : new String[] { "C1", "C2" }) {
            Fixture f = install(3L, hypothesis(3L, "SIGNAL_AMP_" + capacitor + "_OPEN"));
            try {
                f.owner.getFaultBinding().setApplied(true);
                run(f, .35);
                double collectorDc = volts(f, "Q1.C"), baseDc = volts(f, "Q1.B");
                f.sim.benchGenerator.clip(true, probe(f, "J2.1"));
                f.sim.benchGenerator.clip(false, probe(f, "J2.2"));
                f.sim.benchGenerator.setOutput(true);
                run(f, .15);
                double base = rms(f, "Q1.B"), collector = rms(f, "Q1.C"), out = rms(f, "J3.1");
                if ("C1".equals(capacitor))
                    check(base < .002 && collector < .01 && out < .01,
                        "open C1 stops the signal before the base: " + base + " " + collector);
                else
                    check(base > .05 && collector > .15 && out < .001,
                        "open C2 stops it after the collector: " + base + " " + collector + " " + out);
                f.sim.benchGenerator.reset();
                run(f, .35);
                check(Math.abs(volts(f, "Q1.C") - collectorDc) < .1 && Math.abs(volts(f, "Q1.B") - baseDc) < .1,
                    "an open " + capacitor + " moves no DC voltage");
            } finally { f.sim.benchGenerator.reset(); detach(f); }
        }
    }

    /** Clipped onto the supply rail the source is simply swamped, through its own 600 ohms. */
    private static void supplyConflict() {
        Fixture f = install(3L, null);
        try {
            run(f, .1);
            double rail = volts(f, "J1.1");
            f.sim.benchGenerator.clip(true, probe(f, "J1.1"));
            f.sim.benchGenerator.clip(false, probe(f, "J1.2"));
            f.sim.benchGenerator.setOutput(true);
            run(f, .02);
            check(Math.abs(volts(f, "J1.1") - rail) < .1, "the rail holds: " + volts(f, "J1.1"));
            check(f.sim.stopMessage == null, "the solver carries on");
            for (CircuitElm element : f.sim.elmList)
                if (element instanceof BenchGenerator.Source)
                    check(Math.abs(element.getCurrent()) < .025, "current stays under 25 mA");
        } finally { f.sim.benchGenerator.reset(); detach(f); }
    }

    /** Across more than its rating the output cuts out; across a low rail it stays on. */
    private static void mainsProtection() {
        Fixture f = install(3L, null);
        try {
            BenchGenerator generator = f.sim.benchGenerator;
            generator.clip(true, probe(f, "J1.1"));
            generator.clip(false, probe(f, "J1.2"));
            generator.setOutput(true);
            run(f, .01);
            check(!generator.checkProtection() && generator.isOn(), "a 12 V rail does not trip it");
            BenchGenerator.Source source = null;
            for (CircuitElm element : f.sim.elmList)
                if (element instanceof BenchGenerator.Source) source = (BenchGenerator.Source) element;
            source.volts[0] = 170;
            source.volts[1] = 0;
            source.stepFinished();
            check(generator.checkProtection() && !generator.isOn() && generator.isTripped() &&
                !generator.isDriving(), "170 V across the clips cuts the output");
            generator.setOutput(true);
            check(generator.isOn() && !generator.isTripped(), "the player can switch it on again");
        } finally { f.sim.benchGenerator.reset(); detach(f); }
    }

    /** A running generator blocks every energy-injecting meter. */
    private static void readiness() {
        Fixture f = install(3L, null);
        try {
            setPower(f, BoardPowerState.UNPOWERED);
            run(f, .3);
            CircuitPostMeasurementEndpoint red = endpoint(f, "R3.1"), black = endpoint(f, "R3.2");
            f.sim.generatedBoardVerificationPending = false;
            f.sim.analyzeFlag = false;
            ActiveMeasurementReadiness quiet = f.sim.getActiveMeasurementReadiness(red, black);
            check(quiet != ActiveMeasurementReadiness.SOURCE_ON, "no source, no block: " + quiet);
            f.sim.benchGenerator.clip(true, probe(f, "J2.1"));
            f.sim.benchGenerator.clip(false, probe(f, "J2.2"));
            f.sim.benchGenerator.setOutput(true);
            f.sim.analyzeFlag = false;
            check(f.sim.getActiveMeasurementReadiness(red, black) == ActiveMeasurementReadiness.SOURCE_ON,
                "ohms and diode test are refused while the generator runs");
        } finally { f.sim.benchGenerator.reset(); detach(f); }
    }

    /** Mean and RMS-about-the-mean over the next cycle of 100 Hz. */
    private static double[] window(Fixture f, String padId) {
        double start = f.sim.t, previous = f.sim.t, sum = 0, squares = 0;
        while (f.sim.t - start < .01) {
            f.sim.solverExecutor.advanceSteps(1);
            double volts = volts(f, padId);
            sum += volts * (f.sim.t - previous);
            squares += volts * volts * (f.sim.t - previous);
            previous = f.sim.t;
        }
        double mean = sum / (previous - start);
        return new double[] { mean, Math.sqrt(Math.max(0, squares / (previous - start) - mean * mean)) };
    }

    private static double mean(Fixture f, String padId) { return window(f, padId)[0]; }
    private static double rms(Fixture f, String padId) { return window(f, padId)[1]; }
}
