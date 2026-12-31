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
        MAX_SUPPLY_AMPS = .2, MAX_CONTACT_AMPS = .5;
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
        /** Which half of a chip, or -1 for any other part. */
        final int unit;
        /** A relay whose closing contact no longer closes, not its coil. */
        final boolean contact;
        Failure(String componentId, boolean shorted, int unit) { this(componentId, shorted, unit, false); }
        Failure(String componentId, boolean shorted, int unit, boolean contact) {
            this.componentId = componentId; this.shorted = shorted; this.unit = unit;
            this.contact = contact;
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
        return value >= (output < design.leds.size() ? LED_ON_AMPS :
            LOAD_ON * design.supplyVolts(design.outputs().get(output)));
    }

    private boolean isOff(int output, double value) {
        return value <= (output < design.leds.size() ? LED_OFF_AMPS :
            LOAD_OFF * design.supplyVolts(design.outputs().get(output)));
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
            if (design.dynamic()) ImportedBench.useFineSteps(sim);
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
        ChipCheck chip = design.hasChip() ? new ChipCheck(sim, bench) : null;
        for (int state = 0; state < design.stateCount(); state++) {
            String when = design.switches.isEmpty() ? "" : design.when(state) + ", ";
            result.healthy[state] = solve(sim, bench, state);
            checkRatings(bench, when);
            if (chip != null) chip.require(when);
            requireStillContacts(sim, bench, when);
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
                String when = design.switches.isEmpty() ? "" : design.when(state) + ", ";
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
        // A button sequence is declared step by step, so what it remembers is part of it.
        if ((chip != null || !design.relays.isEmpty()) && !design.sequenced())
            requireNoHistory(sim, bench, result);
        for (ImportedCircuit.Element part : design.resistors)
            result.tryFault(sim, bench, chip, part.id, false,
                new SwitchOpenFaultEffect(bench.resistors.get(part.id).openSwitch));
        for (ImportedCircuit.Element part : design.leds)
            result.tryFault(sim, bench, chip, part.id, false,
                new LedOpenFaultEffect(bench.lamps.get(part.id).isolation));
        for (ImportedCircuit.Element part : design.diodes) {
            result.tryFault(sim, bench, chip, part.id, false,
                new SwitchOpenFaultEffect(bench.diodes.get(part.id).openSwitch));
            result.tryFault(sim, bench, chip, part.id, true,
                new ResistiveShortFaultEffect(bench.bridges.get(part.id)));
        }
        for (ImportedCircuit.Element part : design.transistors)
            result.tryFault(sim, bench, chip, part.id, false, new TransistorCollectorOpenFaultEffect(
                bench.transistors.get(part.id).collectorSwitch));
        for (ImportedCircuit.Element part : design.capacitors) {
            result.tryFault(sim, bench, chip, part.id, false, new CapacitorPositiveLeadOpenFaultEffect(
                bench.capacitors.get(part.id).openSwitch));
            result.tryFault(sim, bench, chip, part.id, true,
                new ResistiveShortFaultEffect(bench.bridges.get(part.id)));
        }
        for (ImportedCircuit.Element part : design.relays) {
            result.tryFault(sim, bench, chip, part.id, false,
                new RelayFaultEffect(bench.relays.get(part.id), true));
            result.tryFault(sim, bench, chip, new Failure(part.id, false, -1, true),
                new RelayFaultEffect(bench.relays.get(part.id), false));
        }
        for (int unit = 0; unit < design.chipUnits().size(); unit++)
            result.tryFault(sim, bench, chip, "U1", false, unit,
                new ChipOutputOpenFaultEffect(bench.chip, unit));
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
        for (ImportedCircuit.Element part : design.relays) checkRelay(bench, part, when);
        for (VoltageElm source : new VoltageElm[] { bench.kit.supply, bench.secondSupply }) {
            if (source == null) continue;
            if (Math.abs(source.getCurrent()) > MAX_SUPPLY_AMPS)
                throw new IllegalArgumentException(when + "the circuit draws too much from its supply");
            // The bench sources never take current in, so being fed shows as too high a voltage.
            if (source.volts[1] - source.volts[0] > source.maxVoltage + .05)
                throw new IllegalArgumentException(when + "current is pushed back into a source; " +
                    "add a diode so the two sources cannot feed each other");
        }
    }

    /** A coil is either properly energized or left alone, and its contacts stay in their rating. */
    private static void checkRelay(ImportedBench bench, ImportedCircuit.Element part, String when) {
        ServiceRelayElm relay = bench.relays.get(part.id);
        double coil = Math.abs(relay.volts[relay.nCoil1] - relay.volts[relay.nCoil2]);
        if (coil > 1.2 * part.value)
            throw new IllegalArgumentException(when + part.id + "'s coil gets more than its " +
                (int) part.value + " V rating");
        if (coil > .2 * part.value && coil < .75 * part.value || relay.i_position == 2)
            throw new IllegalArgumentException(when + part.id + "'s coil gets too little voltage to " +
                "pull in or let go reliably");
        if (Math.abs(relay.switchCurrent[0]) > MAX_CONTACT_AMPS)
            throw new IllegalArgumentException(when + part.id + "'s contacts would carry more than " +
                "half an amp");
        for (ImportedCircuit.Element diode : bench.design.diodes) {
            boolean across = diode.nets[0] == part.nets[3] && diode.nets[1] == part.nets[4] ||
                diode.nets[0] == part.nets[4] && diode.nets[1] == part.nets[3];
            if (across && coil > .5 && bench.diodes.get(diode.id).element.getCurrent() > .001)
                throw new IllegalArgumentException(when + diode.id + " is across " + part.id +
                    "'s coil the wrong way round");
        }
    }

    /** A relay wired through its own normally closed contact buzzes and never settles. */
    private static void requireStillContacts(PrivateSim sim, ImportedBench bench, String when) {
        for (ImportedCircuit.Element part : bench.design.relays) {
            ServiceRelayElm relay = bench.relays.get(part.id);
            int position = relay.i_position;
            for (int i = 0; i < 40; i++) {
                sim.solverExecutor.advanceFor(.0005);
                if (relay.i_position != position)
                    throw new IllegalArgumentException(when + part.id + " keeps chattering; " +
                        "a relay that switches itself off is not supported");
            }
        }
    }

    /** The first capacitor still charged once the power has been off, or null. */
    private static String charged(PrivateSim sim, ImportedBench bench, String leftOut) {
        ImportedBench.discharge(sim, bench.powers(), bench.kit.elements);
        String result = null;
        for (ImportedCircuit.Element part : bench.design.capacitors)
            if (result == null && !part.id.equals(leftOut) &&
                    Math.abs(bench.capacitors.get(part.id).element.getVoltageDiff()) >
                        ActiveMeasurementReadiness.RESIDUAL_VOLTAGE_THRESHOLD_VOLTS * .8)
                result = part.id;
        for (SwitchElm power : bench.powers()) power.position = 0;
        return result;
    }

    /**
     * A chip with feedback, or a relay holding itself in, can stay where it was last put. The
     * expected behaviour is declared per switch position, so every position must read the same
     * whichever one came before it, with the power left on.
     */
    private static void requireNoHistory(PrivateSim sim, ImportedBench bench, ImportedAnalysis result) {
        ImportedDesign design = result.design;
        for (int before = 0; before < design.stateCount(); before++)
            for (int state = 0; state < design.stateCount(); state++) {
                if (before == state) continue;
                solve(sim, bench, before);
                bench.setState(state);
                ImportedBench.settle(sim, design);
                if (design.timed()) sim.solverExecutor.advanceFor(ImportedBench.LATE_SECONDS);
                double[] values = read(bench);
                for (int output = 0; output < values.length; output++)
                    if (!result.matches(state, output, result.healthy[state][0][output], values[output]))
                        throw new IllegalArgumentException("What the circuit does with " +
                            design.stateLabel(state) + " depends on what happened before it; " +
                            "feedback that remembers is not supported yet");
            }
    }

    private void tryFault(PrivateSim sim, ImportedBench bench, ChipCheck chip, String id,
            boolean shorted, GeneratedFaultEffect effect) {
        tryFault(sim, bench, chip, id, shorted, -1, effect);
    }

    private void tryFault(PrivateSim sim, ImportedBench bench, ChipCheck chip, String id,
            boolean shorted, int unit, GeneratedFaultEffect effect) {
        tryFault(sim, bench, chip, new Failure(id, shorted, unit), effect);
    }

    private void tryFault(PrivateSim sim, ImportedBench bench, ChipCheck chip, Failure failure,
            GeneratedFaultEffect effect) {
        effect.setApplied(true);
        Vector<Complaint> seen = new Vector<Complaint>();
        boolean workable = true;
        try {
            for (int state = 0; state < design.stateCount() && workable; state++) {
                double[][] values = solve(sim, bench, state);
                // A real chip could do anything with a floating or in-between input.
                if (chip != null && chip.problem() != null) workable = false;
                for (int output = 0; output < values[0].length; output++)
                    if (!matches(state, output, values[0][output], values[1][output]))
                        seen.add(new Complaint(output, state,
                            wrong(state, output, values[0][output], values[1][output])));
                // A broken-off capacitor holds nothing the meter can reach.
                if (design.timed() && workable) workable =
                    charged(sim, bench, failure.shorted ? null : failure.componentId) == null;
            }
        } catch (IllegalArgumentException unsolvable) {
            workable = false;
        } finally {
            effect.setApplied(false);
        }
        if (workable && !seen.isEmpty()) {
            faults.add(failure);
            for (Complaint complaint : seen) remember(complaint);
        } else harmless.add(failure);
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

    /** With push buttons the states are steps, which have to be asked for in order. */
    private static double[][] solve(PrivateSim sim, final ImportedBench bench, int state) {
        bench.setState(state);
        sim.stopMessage = null;
        double[][] result;
        try {
            if (bench.design.sequenced() && state == 0)
                ImportedBench.powerUp(sim, bench.design, bench.powers());
            result = ImportedBench.observe(sim, bench.design, bench.design.timed(), bench.powers(),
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

    /**
     * Whether the solved circuit is one the real chip could be trusted in. CircuitJS's gates and
     * comparators forgive things the parts do not, and draw no supply current.
     */
    private static final class ChipCheck {
        /** A test pull far weaker than any resistor that is meant to hold an input. */
        private static final double PULL_OHMS = 1e8, OPEN_OHMS = 1e14;
        private static final double MAX_OUTPUT_AMPS = .02, MIN_DIFFERENCE_VOLTS = .05,
            HEADROOM_VOLTS = 1.5;

        private final PrivateSim sim;
        private final ImportedBench bench;
        /** For each signal net on a chip input: a pull up and a pull down, open until tested. */
        private final Vector<String> nets = new Vector<String>();
        private final Vector<ResistorElm[]> pulls = new Vector<ResistorElm[]>();

        ChipCheck(PrivateSim sim, ImportedBench bench) {
            this.sim = sim;
            this.bench = bench;
            for (ImportedCircuit.Element unit : bench.design.chipUnits())
                for (int post = 0; post < 2; post++) {
                    String net = bench.design.net(unit, post);
                    if (net.equals("VCC") || net.equals("GND") || nets.contains(net)) continue;
                    nets.add(net);
                    Point from = bench.anchor(net);
                    ResistorElm[] pair = new ResistorElm[2];
                    for (int side = 0; side < 2; side++) {
                        Point to = bench.anchor(side == 0 ? "VCC" : "GND");
                        pair[side] = new ResistorElm(from.x, from.y);
                        pair[side].drag(to.x, to.y);
                        pair[side].setResistance(OPEN_OHMS);
                        sim.elmList.add(pair[side]);
                    }
                    pulls.add(pair);
                }
        }

        void require(String when) {
            String problem = problem();
            if (problem != null) throw new IllegalArgumentException(when + problem);
        }

        /** What is wrong with the chip as the circuit now stands, or null. */
        String problem() {
            ImportedDesign design = bench.design;
            double supply = design.volts;
            PoweredDualChipElm chip = bench.chip;
            double[] outputs = outputVolts();
            sim.solverExecutor.advanceSteps(7);
            double[] later = outputVolts();
            for (int unit = 0; unit < design.chipUnits().size(); unit++) {
                ImportedCircuit.Element element = design.chipUnits().get(unit);
                if (Math.abs(outputs[unit] - later[unit]) > .05 * supply)
                    return element.id + " keeps switching; oscillators and latches are not supported yet";
                double first = bench.netVolts(design.net(element, 0)),
                    second = bench.netVolts(design.net(element, 1));
                if (chip.getKind() == PoweredDualChipElm.Kind.HC2G00_NAND) {
                    for (double input : new double[] { first, second })
                        if (input > .28 * supply && input < .72 * supply)
                            return element.id + " has an input that is neither high nor low";
                } else {
                    if (Math.abs(first - second) < MIN_DIFFERENCE_VOLTS)
                        return element.id + " compares two voltages that are nearly equal";
                    if (Math.min(first, second) > supply - HEADROOM_VOLTS)
                        return element.id + " has both inputs too close to the supply for the " +
                            "comparator chip to read them";
                }
                if (Math.abs(chip.getCurrentIntoNode(chip.getKind().outputPin(unit))) > MAX_OUTPUT_AMPS)
                    return element.id + " would have to drive more than 20 mA";
            }
            String floating = floating();
            return floating == null ? null : floating +
                " has an input that nothing holds high or low; add a resistor to ground or the supply";
        }

        private double[] outputVolts() {
            double[] result = new double[bench.design.chipUnits().size()];
            for (int unit = 0; unit < result.length; unit++)
                result[unit] = bench.netVolts(bench.design.net(bench.design.chipUnits().get(unit), 2));
            return result;
        }

        /** The first unit with an input that follows a very weak pull, or null. */
        private String floating() {
            for (int i = 0; i < nets.size(); i++) {
                double[] read = new double[2];
                for (int side = 0; side < 2; side++) {
                    pulls.get(i)[side].setResistance(PULL_OHMS);
                    ImportedBench.analyze(sim);
                    sim.solverExecutor.advanceSteps(3);
                    read[side] = bench.netVolts(nets.get(i));
                    pulls.get(i)[side].setResistance(OPEN_OHMS);
                }
                ImportedBench.analyze(sim);
                sim.solverExecutor.advanceSteps(3);
                if (Math.abs(read[0] - read[1]) > .25 * bench.design.volts)
                    for (ImportedCircuit.Element unit : bench.design.chipUnits())
                        for (int post = 0; post < 2; post++)
                            if (bench.design.net(unit, post).equals(nets.get(i))) return unit.id;
            }
            return null;
        }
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
