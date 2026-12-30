package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * Checks a declared design in a CircuitJS simulator of its own, so the board being played is
 * never touched: the drawn circuit has to do what its author says, and only a part whose
 * failure changes an output can be the fault.
 */
final class ImportedAnalysis {
    static final double LED_ON_AMPS = .001, LED_OFF_AMPS = .0001, LED_MAX_AMPS = .03;
    /** A load is powered above half the supply and off below a twentieth of it. */
    static final double LOAD_ON = .5, LOAD_OFF = .05;
    /** How far an output that is on may move and still be what the customer had. */
    static final double LEVEL_TOLERANCE = .25;
    private static final double MAX_RESISTOR_WATTS = .2, MAX_TRANSISTOR_WATTS = .3,
        MAX_SUPPLY_AMPS = .2;
    /** How much longer a timed circuit is watched to see that it has stopped changing. */
    private static final double STILL_SECONDS = .2;

    /**
     * What is wrong with one output in one switch position. The last three are about when it
     * switches, which only a circuit with a capacitor has.
     */
    enum Wrong { DARK, LIT, LEVEL, EARLY, SLOW, STAYS }

    static final class Complaint {
        final int output, state;
        final Wrong wrong;
        Complaint(int output, int state, Wrong wrong) {
            this.output = output; this.state = state; this.wrong = wrong;
        }
    }

    /** One part failed one way. */
    static final class Failure {
        final String componentId;
        final boolean shorted;
        Failure(String componentId, boolean shorted) {
            this.componentId = componentId; this.shorted = shorted;
        }
    }

    final ImportedDesign design;
    /** Current through each LED or volts across each load: switch position, early or late, output. */
    final double[][][] healthy;
    /** Failures that change what the customer sees. */
    final Vector<Failure> faults = new Vector<Failure>();
    /** Failures that would change nothing, or that could not be worked on safely. */
    final Vector<Failure> harmless = new Vector<Failure>();
    final Vector<Complaint> complaints = new Vector<Complaint>();

    private ImportedAnalysis(ImportedDesign design) {
        this.design = design;
        healthy = new double[design.stateCount()][][];
    }

    private boolean isOn(int output, double value) {
        return value >= (output < design.leds.size() ? LED_ON_AMPS : LOAD_ON * design.volts);
    }

    private boolean isOff(int output, double value) {
        return value <= (output < design.leds.size() ? LED_OFF_AMPS : LOAD_OFF * design.volts);
    }

    private boolean atUsualLevel(int state, int output, double late) {
        double usual = healthy[state][1][output];
        return isOn(output, late) && Math.abs(late - usual) <= LEVEL_TOLERANCE * usual;
    }

    boolean matches(int state, int output, double early, double late) {
        switch (design.expected(state, output)) {
        case OFF: return isOff(output, early) && isOff(output, late);
        case ON: return isOn(output, early) && atUsualLevel(state, output, late);
        case DELAYED: return !isOn(output, early) && atUsualLevel(state, output, late);
        default: return isOn(output, early) && isOff(output, late);
        }
    }

    /** Only meaningful for values that do not match. */
    Wrong wrong(int state, int output, double early, double late) {
        ImportedDesign.Expect expected = design.expected(state, output);
        if (expected == ImportedDesign.Expect.OFF) return Wrong.LIT;
        if (expected == ImportedDesign.Expect.BRIEF) return isOn(output, early) ? Wrong.STAYS : Wrong.DARK;
        if (isOff(output, late)) return Wrong.DARK;
        if (!atUsualLevel(state, output, late)) return Wrong.LEVEL;
        return expected == ImportedDesign.Expect.ON ? Wrong.SLOW : Wrong.EARLY;
    }

    private String behavior(int output, double early, double late) {
        if (isOff(output, early) && isOff(output, late)) return "off";
        if (isOn(output, early) && isOn(output, late)) return "on";
        if (isOff(output, early) && isOn(output, late)) return "on after a moment";
        if (isOn(output, early) && isOff(output, late)) return "on for a moment, then off";
        return "only partly on";
    }

    static ImportedAnalysis run(ImportedDesign design) {
        CirSim priorSim = CircuitElm.sim;
        CirSim priorSingleton = CirSim.theSim;
        String priorDiodeModel = DiodeElm.lastModelName;
        String priorTransistorModel = TransistorElm.lastModelName;
        PrivateSim sim = new PrivateSim();
        ImportedBench bench = null;
        CircuitElm.sim = sim;
        CirSim.theSim = sim;
        try {
            bench = new ImportedBench(design, ImportedBench.specifications(design));
            sim.elmList = new Vector<CircuitElm>(bench.kit.elements);
            if (design.timed()) ImportedBench.useFineSteps(sim);
            return analyze(sim, bench);
        } finally {
            if (bench != null) for (CircuitElm element : bench.kit.elements) element.delete();
            DiodeElm.lastModelName = priorDiodeModel;
            TransistorElm.lastModelName = priorTransistorModel;
            CircuitElm.sim = priorSim;
            CirSim.theSim = priorSingleton;
        }
    }

    private static ImportedAnalysis analyze(PrivateSim sim, ImportedBench bench) {
        ImportedDesign design = bench.design;
        Vector<ImportedCircuit.Element> outputs = design.outputs();
        ImportedAnalysis result = new ImportedAnalysis(design);
        for (int state = 0; state < design.stateCount(); state++) {
            String when = design.switches.isEmpty() ? "" : "With " + design.stateLabel(state) + ", ";
            result.healthy[state] = solve(sim, bench, state);
            checkRatings(bench, when);
            if (design.timed()) {
                sim.solverExecutor.advanceFor(STILL_SECONDS);
                double[] later = read(bench);
                for (int output = 0; output < later.length; output++) {
                    double late = result.healthy[state][1][output];
                    double slack = Math.max(.05 * late, output < design.leds.size() ? .00005 : .05);
                    if (Math.abs(later[output] - late) > slack)
                        throw new IllegalArgumentException(when + design.outputName(outputs.get(output)) +
                            " is still changing after half a second; use a smaller capacitor or resistor");
                }
                String charged = charged(sim, bench, null);
                if (charged != null)
                    throw new IllegalArgumentException(when + charged + " would keep its charge after " +
                        "the power is off; add a resistor that drains it");
            }
        }
        for (int state = 0; state < design.stateCount(); state++)
            for (int output = 0; output < outputs.size(); output++) {
                double early = result.healthy[state][0][output], late = result.healthy[state][1][output];
                String when = design.switches.isEmpty() ? "" : "With " + design.stateLabel(state) + ", ";
                String name = design.outputName(outputs.get(output));
                if (output < design.leds.size() && Math.max(early, late) > LED_MAX_AMPS)
                    throw new IllegalArgumentException(when + name + " would get too much current");
                ImportedDesign.Expect expected = design.expected(state, output);
                if (!result.matches(state, output, early, late) ||
                        expected == ImportedDesign.Expect.DELAYED && !result.isOff(output, early))
                    throw new IllegalArgumentException(when + "you said " + name + " should be " +
                        expected.words + ", but in this circuit it is " +
                        result.behavior(output, early, late));
            }
        for (ImportedCircuit.Element part : design.resistors)
            result.tryFault(sim, bench, part.id, false,
                new SwitchOpenFaultEffect(bench.resistors.get(part.id).openSwitch));
        for (ImportedCircuit.Element part : design.leds)
            result.tryFault(sim, bench, part.id, false,
                new LedOpenFaultEffect(bench.lamps.get(part.id).isolation));
        for (ImportedCircuit.Element part : design.diodes) {
            result.tryFault(sim, bench, part.id, false,
                new SwitchOpenFaultEffect(bench.diodes.get(part.id).openSwitch));
            result.tryFault(sim, bench, part.id, true,
                new ResistiveShortFaultEffect(bench.bridges.get(part.id)));
        }
        for (ImportedCircuit.Element part : design.transistors)
            result.tryFault(sim, bench, part.id, false, new TransistorCollectorOpenFaultEffect(
                bench.transistors.get(part.id).collectorSwitch));
        for (ImportedCircuit.Element part : design.capacitors) {
            result.tryFault(sim, bench, part.id, false, new CapacitorPositiveLeadOpenFaultEffect(
                bench.capacitors.get(part.id).openSwitch));
            result.tryFault(sim, bench, part.id, true,
                new ResistiveShortFaultEffect(bench.bridges.get(part.id)));
        }
        if (result.faults.isEmpty())
            throw new IllegalArgumentException("No single failed part would change what this circuit does");
        return result;
    }

    private static void checkRatings(ImportedBench bench, String when) {
        ImportedDesign design = bench.design;
        for (ImportedCircuit.Element part : design.resistors) {
            ResistorElm element = bench.resistors.get(part.id).element;
            double volts = element.volts[0] - element.volts[1];
            if (volts * volts / part.value > MAX_RESISTOR_WATTS)
                throw new IllegalArgumentException(when + part.id + " would run too hot");
        }
        for (ImportedCircuit.Element part : design.transistors)
            if (Math.abs(bench.transistors.get(part.id).element.getPower()) > MAX_TRANSISTOR_WATTS)
                throw new IllegalArgumentException(when + part.id + " would run too hot");
        for (ImportedCircuit.Element part : design.capacitors) {
            double volts = bench.capacitors.get(part.id).element.getVoltageDiff();
            if (part.polarized && volts < -.5)
                throw new IllegalArgumentException(when + part.id + " is connected backwards");
            if (Math.abs(volts) > (part.polarized ? 16 : 25))
                throw new IllegalArgumentException(when + part.id + " would see more than its rating");
        }
        if (Math.abs(bench.kit.supply.getCurrent()) > MAX_SUPPLY_AMPS)
            throw new IllegalArgumentException(when + "the circuit draws too much from its supply");
    }

    /** The first capacitor still charged once the power has been off, or null. */
    private static String charged(PrivateSim sim, ImportedBench bench, String leftOut) {
        ImportedBench.discharge(sim, bench.kit.powerSwitch, bench.kit.elements);
        String result = null;
        for (ImportedCircuit.Element part : bench.design.capacitors)
            if (result == null && !part.id.equals(leftOut) &&
                    Math.abs(bench.capacitors.get(part.id).element.getVoltageDiff()) >
                        ActiveMeasurementReadiness.RESIDUAL_VOLTAGE_THRESHOLD_VOLTS * .8)
                result = part.id;
        bench.kit.powerSwitch.position = 0;
        return result;
    }

    private void tryFault(PrivateSim sim, ImportedBench bench, String id, boolean shorted,
            GeneratedFaultEffect effect) {
        effect.setApplied(true);
        Vector<Complaint> seen = new Vector<Complaint>();
        boolean workable = true;
        try {
            for (int state = 0; state < design.stateCount() && workable; state++) {
                double[][] values = solve(sim, bench, state);
                for (int output = 0; output < values[0].length; output++)
                    if (!matches(state, output, values[0][output], values[1][output]))
                        seen.add(new Complaint(output, state,
                            wrong(state, output, values[0][output], values[1][output])));
                // A broken-off capacitor holds nothing the meter can reach.
                if (design.timed()) workable = charged(sim, bench, shorted ? null : id) == null;
            }
        } catch (IllegalArgumentException unsolvable) {
            workable = false;
        } finally {
            effect.setApplied(false);
        }
        if (workable && !seen.isEmpty()) {
            faults.add(new Failure(id, shorted));
            for (Complaint complaint : seen) remember(complaint);
        } else harmless.add(new Failure(id, shorted));
    }

    private void remember(Complaint next) {
        for (Complaint known : complaints)
            if (known.output == next.output && known.state == next.state && known.wrong == next.wrong) return;
        complaints.add(next);
    }

    private static double[] read(ImportedBench bench) {
        ImportedDesign design = bench.design;
        double[] result = new double[design.leds.size() + design.loads.size()];
        for (int i = 0; i < design.leds.size(); i++)
            result[i] = Math.max(0, bench.lamps.get(design.leds.get(i).id).led.getCurrent());
        for (int i = 0; i < design.loads.size(); i++)
            result[design.leds.size() + i] = bench.loadVolts(i);
        return result;
    }

    private static double[][] solve(PrivateSim sim, final ImportedBench bench, int state) {
        bench.setState(state);
        sim.stopMessage = null;
        double[][] result;
        try {
            result = ImportedBench.observe(sim, bench.design.timed(), bench.kit.powerSwitch,
                bench.kit.elements, new ImportedBench.Reading() {
                    public double[] outputs() { return read(bench); }
                });
        } catch (RuntimeException failure) {
            throw new IllegalArgumentException("The simulator cannot solve this circuit");
        }
        if (sim.stopMessage != null)
            throw new IllegalArgumentException("The simulator cannot solve this circuit");
        return result;
    }

    /** A simulator with no window: it solves the bench and nothing else. */
    private static final class PrivateSim extends CirSim {
        PrivateSim() {
            gridSize = 16;
            gridMask = ~15;
            gridRound = 7;
            elmList = new Vector<CircuitElm>();
            adjustables = new Vector<Adjustable>();
            undoStack = new Vector<String>();
            redoStack = new Vector<String>();
            maxTimeStep = minTimeStep = timeStep = .000005;
            adjustTimeStep = false;
        }
        @Override void needAnalyze() { analyzeFlag = true; }
        @Override void refreshBoardModificationControls() { }
        @Override void repaint() { }
        @Override void stop(String message, CircuitElm element) {
            stopMessage = message;
            circuitMatrix = null;
            stopElm = element;
        }
    }
}
