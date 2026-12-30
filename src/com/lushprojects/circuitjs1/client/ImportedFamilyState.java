package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** The bench for an imported board: its switches, and what its author says the outputs do. */
class ImportedFamilyState implements SweptFamilyState {
    private static final String[][] SWITCH_OPERATIONS = {
        { GeneratedBoardOperationIds.SWITCH_A_ON, GeneratedBoardOperationIds.SWITCH_A_OFF },
        { GeneratedBoardOperationIds.SWITCH_B_ON, GeneratedBoardOperationIds.SWITCH_B_OFF }
    };

    /** A circuit with a capacitor changes over time, so the board on screen is run faster. */
    private static final class Timed extends ImportedFamilyState
            implements GeneratedLiveTemporalSimulation {
        Timed(ImportedAnalysis analysis, ImportedBench bench) { super(analysis, bench); }
        public double getLiveSolverAdvanceSeconds() { return .005; }
    }

    private final ImportedAnalysis analysis;
    private final ImportedDesign design;
    private final Vector<SwitchElm> switches;
    private final Vector<ResistorElm> loads;
    private final SwitchElm power;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;

    static ImportedFamilyState of(ImportedAnalysis analysis, ImportedBench bench) {
        return analysis.design.timed() ? new Timed(analysis, bench) :
            new ImportedFamilyState(analysis, bench);
    }

    private ImportedFamilyState(ImportedAnalysis analysis, ImportedBench bench) {
        this.analysis = analysis;
        design = analysis.design;
        switches = bench.switches;
        loads = bench.loads;
        power = bench.kit.powerSwitch;
        for (int i = 0; i < switches.size(); i++) {
            String id = design.switches.get(i).id;
            add(SWITCH_OPERATIONS[i][0], "Close " + id, i, true);
            add(SWITCH_OPERATIONS[i][1], "Open " + id, i, false);
        }
        retestProfile = new GeneratedCustomerRetestProfile(
            "IMPORTED_CIRCUIT_CUSTOMER_RETEST", expectedText(),
            "Board powered during the functional check.",
            design.switches.isEmpty() ? "None." : "The board's switches in every position.",
            "Every declared output.",
            design.timed() ? "Each switch position once, from switch-on." : "Each switch position once.",
            "No physical lead is left lifted and no board source is changed.",
            new GeneratedCustomerRetestProfile.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                if (!GeneratedCustomerRetestSupport.isReadyForPoweredObservation(sim, instance))
                    return GeneratedCustomerRetestSupport.failure();
                return sweepHealthy(sim, instance) ? GeneratedCustomerRetestSupport.success() :
                    GeneratedCustomerRetestSupport.failure();
            }
        });
        operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.CUSTOMER_RETEST,
            "Retest Customer", new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                return retestProfile.execute(sim, instance);
            }
        }));
    }

    /** The operation that puts one switch where a position wants it. */
    String operation(int index, boolean closed) { return SWITCH_OPERATIONS[index][closed ? 0 : 1]; }

    /** What the author declared, as the player reads it. */
    private String expectedText() {
        Vector<ImportedCircuit.Element> outputs = design.outputs();
        StringBuilder result = new StringBuilder();
        for (int state = 0; state < design.stateCount(); state++) {
            if (result.length() > 0) result.append(' ');
            result.append(design.switches.isEmpty() ? "When powered" : "With " + design.stateLabel(state))
                .append(':');
            for (int output = 0; output < outputs.size(); output++)
                result.append(output == 0 ? " " : ", ").append(design.outputName(outputs.get(output)))
                    .append(' ').append(design.expected(state, output).words);
            result.append('.');
        }
        return result.toString();
    }

    private void add(String id, String label, final int index, final boolean closed) {
        operations.add(new GeneratedBoardOperation(id, label, new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                // A CircuitJS switch conducts in position 0.
                switches.get(index).position = closed ? 0 : 1;
                solve(sim);
                return null;
            }
        }));
    }

    private boolean isClosed(int index) { return switches.get(index).position == 0; }

    private void solve(CirSim sim) {
        if (sim == null) return;
        if (design.timed()) ImportedBench.useFineSteps(sim);
        ImportedBench.analyze(sim);
        sim.solverExecutor.advanceSteps(20);
    }

    private double value(GeneratedBoardInstance instance, int output) {
        if (output < design.leds.size())
            return instance.getOperationalStates().getLedCurrent(design.leds.get(output).id);
        ResistorElm load = loads.get(output - design.leds.size());
        return Math.abs(load.volts[0] - load.volts[1]);
    }

    /**
     * Every output in every switch position, early and settled, leaving the switches and the
     * supply where they were.
     */
    double[][][] read(CirSim sim, final GeneratedBoardInstance instance) {
        int[] held = new int[switches.size()];
        for (int i = 0; i < held.length; i++) held[i] = switches.get(i).position;
        int heldPower = power.position;
        final int outputs = design.outputs().size();
        double[][][] result = new double[design.stateCount()][][];
        ImportedBench.Reading reading = new ImportedBench.Reading() {
            public double[] outputs() {
                double[] values = new double[outputs];
                for (int output = 0; output < outputs; output++) values[output] = value(instance, output);
                return values;
            }
        };
        // Switching on from empty needs a simulator to run time in, and a board that has power.
        boolean timed = design.timed() && sim != null && heldPower == 0;
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int state = 0; state < design.stateCount(); state++) {
                for (int i = 0; i < switches.size(); i++)
                    switches.get(i).position = design.closed(state, i) ? 0 : 1;
                if (sim == null) {
                    double[] values = reading.outputs();
                    result[state] = new double[][] { values, values };
                } else result[state] = ImportedBench.observe(sim, timed, power,
                    instance.getSimulationElements(), reading);
            }
        } finally {
            try {
                for (int i = 0; i < held.length; i++) switches.get(i).position = held[i];
                power.position = heldPower;
                solve(sim);
                // Let the board settle again where the player left it.
                if (timed) sim.solverExecutor.advanceFor(ImportedBench.LATE_SECONDS);
            } finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
        double[][][] values = read(sim, instance);
        for (int state = 0; state < values.length; state++)
            for (int output = 0; output < values[state][0].length; output++)
                if (!analysis.matches(state, output, values[state][0][output], values[state][1][output]))
                    return false;
        return true;
    }

    boolean shows(CirSim sim, GeneratedBoardInstance instance, ImportedAnalysis.Complaint complaint) {
        double[][] values = read(sim, instance)[complaint.state];
        double early = values[0][complaint.output], late = values[1][complaint.output];
        return !analysis.matches(complaint.state, complaint.output, early, late) &&
            analysis.wrong(complaint.state, complaint.output, early, late) == complaint.wrong;
    }

    void present(CirSim sim, GeneratedBoardInstance instance, int state) {
        for (int i = 0; i < switches.size(); i++)
            instance.invokeOperation(operation(i, design.closed(state, i)), sim);
    }

    public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior behavior) {
        return behavior == GeneratedObservedBehavior.IMPORTED_OUTPUT_WRONG &&
            !sweepHealthy(sim, instance);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance, GeneratedObservedBehavior behavior) {
        present(sim, instance, 0);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(power))
            throw new IllegalArgumentException("Fresh imported bench captures a foreign supply switch");
        for (SwitchElm element : switches)
            if (!instance.getSimulationElements().contains(element))
                throw new IllegalArgumentException("Fresh imported bench captures a foreign switch");
        for (ResistorElm element : loads)
            if (!instance.getSimulationElements().contains(element))
                throw new IllegalArgumentException("Fresh imported bench captures a foreign load");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        StringBuilder result = new StringBuilder("SWITCHES");
        for (int i = 0; i < switches.size(); i++) result.append(isClosed(i) ? "+CLOSED" : "+OPEN");
        return result.toString();
    }

    public boolean isInputOperationActive(String id) {
        for (int i = 0; i < switches.size(); i++) {
            if (SWITCH_OPERATIONS[i][0].equals(id)) return isClosed(i);
            if (SWITCH_OPERATIONS[i][1].equals(id)) return !isClosed(i);
        }
        return false;
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
