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
    private static final double MAX_RESISTOR_WATTS = .2, MAX_SUPPLY_AMPS = .2;

    /** What is wrong with one output in one switch position. */
    enum Wrong { DARK, LIT, LEVEL }

    static final class Complaint {
        final int output, state;
        final Wrong wrong;
        Complaint(int output, int state, Wrong wrong) {
            this.output = output; this.state = state; this.wrong = wrong;
        }
    }

    final ImportedDesign design;
    /** Current through each LED or volts across each load, by switch position then output. */
    final double[][] healthy;
    /** Board parts whose open failure changes what the customer sees. */
    final Vector<String> faults = new Vector<String>();
    /** Board parts whose failure would change nothing. */
    final Vector<String> harmless = new Vector<String>();
    final Vector<Complaint> complaints = new Vector<Complaint>();

    private ImportedAnalysis(ImportedDesign design, double[][] healthy) {
        this.design = design; this.healthy = healthy;
    }

    boolean matches(int state, int output, double value) {
        boolean led = output < design.leds.size();
        if (!design.expected(state, output))
            return value <= (led ? LED_OFF_AMPS : LOAD_OFF * design.volts);
        return isOn(output, value) &&
            Math.abs(value - healthy[state][output]) <= LEVEL_TOLERANCE * healthy[state][output];
    }

    /** Only meaningful for a value that does not match. */
    Wrong wrong(int state, int output, double value) {
        if (!design.expected(state, output)) return Wrong.LIT;
        boolean led = output < design.leds.size();
        return value <= (led ? LED_OFF_AMPS : LOAD_OFF * design.volts) ? Wrong.DARK : Wrong.LEVEL;
    }

    private boolean isOn(int output, double value) {
        return value >= (output < design.leds.size() ? LED_ON_AMPS : LOAD_ON * design.volts);
    }

    static ImportedAnalysis run(ImportedDesign design) {
        CirSim priorSim = CircuitElm.sim;
        CirSim priorSingleton = CirSim.theSim;
        String priorDiodeModel = DiodeElm.lastModelName;
        PrivateSim sim = new PrivateSim();
        ImportedBench bench = null;
        CircuitElm.sim = sim;
        CirSim.theSim = sim;
        try {
            bench = new ImportedBench(design, ImportedBench.specifications(design));
            sim.elmList = new Vector<CircuitElm>(bench.kit.elements);
            return analyze(sim, bench);
        } finally {
            if (bench != null) for (CircuitElm element : bench.kit.elements) element.delete();
            DiodeElm.lastModelName = priorDiodeModel;
            CircuitElm.sim = priorSim;
            CirSim.theSim = priorSingleton;
        }
    }

    private static ImportedAnalysis analyze(PrivateSim sim, ImportedBench bench) {
        ImportedDesign design = bench.design;
        Vector<ImportedCircuit.Element> outputs = design.outputs();
        double[][] healthy = new double[design.stateCount()][];
        for (int state = 0; state < design.stateCount(); state++) {
            healthy[state] = solve(sim, bench, state);
            String when = design.switches.isEmpty() ? "" : "With " + design.stateLabel(state) + ", ";
            for (ImportedCircuit.Element part : design.resistors) {
                ResistorElm element = bench.resistors.get(part.id).element;
                double volts = element.volts[0] - element.volts[1];
                if (volts * volts / part.value > MAX_RESISTOR_WATTS)
                    throw new IllegalArgumentException(when + part.id + " would run too hot");
            }
            if (Math.abs(bench.kit.supply.getCurrent()) > MAX_SUPPLY_AMPS)
                throw new IllegalArgumentException(when + "the circuit draws too much from its supply");
        }
        ImportedAnalysis result = new ImportedAnalysis(design, healthy);
        for (int state = 0; state < design.stateCount(); state++)
            for (int output = 0; output < outputs.size(); output++) {
                double value = healthy[state][output];
                String when = design.switches.isEmpty() ? "" : "With " + design.stateLabel(state) + ", ";
                String name = design.outputName(outputs.get(output));
                if (output < design.leds.size() && value > LED_MAX_AMPS)
                    throw new IllegalArgumentException(when + name + " would get too much current");
                if (!result.matches(state, output, value)) {
                    boolean on = design.expected(state, output);
                    throw new IllegalArgumentException(when + "you said " + name + " should be " +
                        (on ? "on" : "off") + ", but in this circuit it is " +
                        (result.isOn(output, value) ? "on" : value <= (output < design.leds.size() ?
                            LED_OFF_AMPS : LOAD_OFF * design.volts) ? "off" : "only partly on"));
                }
            }
        for (ImportedCircuit.Element part : design.resistors)
            result.tryFault(sim, bench, part.id, bench.resistors.get(part.id).openSwitch);
        for (ImportedCircuit.Element part : design.leds)
            result.tryFault(sim, bench, part.id, bench.lamps.get(part.id).isolation);
        if (result.faults.isEmpty())
            throw new IllegalArgumentException("No single failed part would change what this circuit does");
        return result;
    }

    private void tryFault(PrivateSim sim, ImportedBench bench, String id, SwitchElm openSwitch) {
        openSwitch.position = 1;
        boolean seen = false;
        for (int state = 0; state < design.stateCount(); state++) {
            double[] values = solve(sim, bench, state);
            for (int output = 0; output < values.length; output++)
                if (!matches(state, output, values[output])) {
                    seen = true;
                    remember(new Complaint(output, state, wrong(state, output, values[output])));
                }
        }
        openSwitch.position = 0;
        (seen ? faults : harmless).add(id);
    }

    private void remember(Complaint next) {
        for (Complaint known : complaints)
            if (known.output == next.output && known.state == next.state && known.wrong == next.wrong) return;
        complaints.add(next);
    }

    private static double[] solve(PrivateSim sim, ImportedBench bench, int state) {
        bench.setState(state);
        sim.solverExecutor.invalidate();
        sim.analyzeFlag = true;
        sim.analyzeCircuit();
        if (sim.stopMessage == null) sim.solverExecutor.advanceSteps(20);
        if (sim.stopMessage != null)
            throw new IllegalArgumentException("The simulator cannot solve this circuit");
        ImportedDesign design = bench.design;
        double[] result = new double[design.leds.size() + design.loads.size()];
        for (int i = 0; i < design.leds.size(); i++)
            result[i] = Math.max(0, bench.lamps.get(design.leds.get(i).id).led.getCurrent());
        for (int i = 0; i < design.loads.size(); i++)
            result[design.leds.size() + i] = bench.loadVolts(i);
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
