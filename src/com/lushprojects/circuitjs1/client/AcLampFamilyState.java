package com.lushprojects.circuitjs1.client;

/**
 * E13 AC lamp board: one off-board switch asks for the lamp, and an off-board AC
 * lamp shows what the triac really does. The lamp is judged over whole cycles.
 */
final class AcLampFamilyState implements SweptFamilyState {
    static final int OFF = 0, ON = 1;
    /** RMS lamp current that counts as lit; the trigger path alone passes far less. */
    static final double LIT_RMS_AMPS = .25;
    /** The E05 AC recipe: no step longer than 50 us. */
    static final double STEP_SECONDS = .00005;
    /** One cycle to let the switching settle, then three measured cycles at 60 Hz. */
    private static final double SETTLE_SECONDS = 1.0 / 60, MEASURE_SECONDS = 3.0 / 60;
    private static final String[] IDS = { GeneratedBoardOperationIds.LAMP_SWITCH_OFF,
        GeneratedBoardOperationIds.LAMP_SWITCH_ON };
    private static final String[] LABELS = { "Lamp off", "Lamp on" };

    /** What the lamp did with the switch off and on. */
    static final class Reading {
        final double[] rmsAmps = new double[2];

        boolean lit(int command) { return rmsAmps[command] > LIT_RMS_AMPS; }

        boolean healthy() { return !lit(OFF) && lit(ON); }

        boolean shows(GeneratedObservedBehavior behavior) {
            if (behavior == GeneratedObservedBehavior.AC_LAMP_NEVER_ON) return !lit(ON);
            return behavior == GeneratedObservedBehavior.AC_LAMP_ALWAYS_ON && lit(OFF);
        }
    }

    private final SwitchElm control;
    private final ResistorElm lamp;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;
    private int command = OFF;

    AcLampFamilyState(SwitchElm control, ResistorElm lamp) {
        if (control == null || lamp == null)
            throw new IllegalArgumentException("Missing AC lamp board control");
        this.control = control;
        this.lamp = lamp;
        for (int i = 0; i < IDS.length; i++) addInput(i);
        retestProfile = new GeneratedCustomerRetestProfile(
            "AC_LAMP_CUSTOMER_RETEST",
            "Switch the lamp off and on. It should follow the switch.",
            "Board powered during the functional check.",
            "Lamp off and lamp on commands.",
            "The lamp.",
            "One pass through both commands.",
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

    private void addInput(final int value) {
        operations.add(new GeneratedBoardOperation(IDS[value], LABELS[value],
            new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                apply(sim, value);
                return null;
            }
        }));
    }

    SwitchElm controlForDeveloperVerification() { return control; }

    void apply(CirSim sim, int value) {
        // A CircuitJS switch conducts in position 0.
        control.position = value == ON ? 0 : 1;
        command = value;
        if (sim == null) return;
        sim.timeStep = sim.maxTimeStep = STEP_SECONDS;
        if (sim.cv == null) {
            // Native contract harnesses have no canvas to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
        sim.solverExecutor.advanceFor(SETTLE_SECONDS);
    }

    /** RMS lamp current over the next three cycles. */
    private double lampRmsAmps(CirSim sim) {
        if (sim == null) return Math.abs(lamp.volts[0] - lamp.volts[1]) / lamp.resistance;
        double start = sim.t, previous = sim.t, sum = 0;
        while (sim.t - start < MEASURE_SECONDS - STEP_SECONDS / 2) {
            sim.solverExecutor.advanceSteps(1);
            if (sim.t <= previous) throw new IllegalStateException("AC lamp observation did not advance");
            double amps = (lamp.volts[0] - lamp.volts[1]) / lamp.resistance;
            sum += amps * amps * (sim.t - previous);
            previous = sim.t;
        }
        return Math.sqrt(sum / (previous - start));
    }

    /** Both commands, leaving the switch as it was. */
    Reading read(CirSim sim, GeneratedBoardInstance instance) {
        int prior = command;
        Reading result = new Reading();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int value = 0; value < IDS.length; value++) {
                apply(sim, value);
                result.rmsAmps[value] = lampRmsAmps(sim);
            }
        } finally {
            try { apply(sim, prior); }
            finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
        return read(sim, instance).healthy();
    }

    public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior behavior) {
        return read(sim, instance).shows(behavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance, GeneratedObservedBehavior behavior) {
        instance.invokeOperation(IDS[behavior == GeneratedObservedBehavior.AC_LAMP_ALWAYS_ON ? OFF : ON],
            sim);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(control) ||
                !instance.getSimulationElements().contains(lamp))
            throw new IllegalArgumentException("Fresh AC lamp state captures a foreign control");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (control.position != (command == ON ? 0 : 1))
            throw new IllegalStateException("Lamp command disagrees with its switch");
        return IDS[command];
    }

    public boolean isInputOperationActive(String id) { return IDS[command].equals(id); }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
