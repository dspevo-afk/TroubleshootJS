package com.lushprojects.circuitjs1.client;

/**
 * A board with one test control of two positions and one or two lamps to watch:
 * the E12 supply-sag boards and the signal selector.
 */
final class TwoStateLampFamilyState implements SweptFamilyState {
    /** Sets the board's one input to its second position or back. */
    interface Control { void set(boolean second); boolean agrees(boolean second); CircuitElm element(); }

    /** Lamp readings in the first and second positions, bit 0 for LED1 and bit 1 for LED2. */
    interface Judgement {
        boolean healthy(int first, int second);
        boolean shows(int first, int second, GeneratedObservedBehavior behavior);
        /** Whether the customer sees this complaint in the second position. */
        boolean seenInSecond(GeneratedObservedBehavior behavior);
    }

    private final Control control;
    private final Judgement judgement;
    private final String firstId, secondId, retestText;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;
    private boolean second;

    TwoStateLampFamilyState(String profileId, String retestText, String firstId, String firstLabel,
            String secondId, String secondLabel, Control control, Judgement judgement) {
        this.control = control;
        this.judgement = judgement;
        this.firstId = firstId;
        this.secondId = secondId;
        this.retestText = retestText;
        addInput(firstId, firstLabel, false);
        addInput(secondId, secondLabel, true);
        retestProfile = new GeneratedCustomerRetestProfile(profileId, retestText,
            "Board powered during the functional check.",
            firstLabel + " and " + secondLabel.toLowerCase() + ".",
            "The board's lamps.",
            "One pass through both positions.",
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

    private void addInput(String id, String label, final boolean value) {
        operations.add(new GeneratedBoardOperation(id, label, new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                apply(sim, value);
                return null;
            }
        }));
    }

    void apply(CirSim sim, boolean toSecond) {
        control.set(toSecond);
        second = toSecond;
        if (sim == null) return;
        if (sim.cv == null) {
            // Native contract harnesses have no canvas to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
        sim.solverExecutor.advanceSteps(8);
    }

    private static int lamps(GeneratedBoardInstance instance) {
        return (instance.getOperationalStates().isIlluminated("LED1") ? 1 : 0) |
            (instance.getOperationalStates().isIlluminated("LED2") ? 2 : 0);
    }

    /** The lamps in both positions, leaving the control as it was. */
    int[] read(CirSim sim, GeneratedBoardInstance instance) {
        boolean prior = second;
        int[] result = new int[2];
        if (sim != null) sim.beginObservationalValidation();
        try {
            apply(sim, false);
            result[0] = lamps(instance);
            apply(sim, true);
            result[1] = lamps(instance);
        } finally {
            try { apply(sim, prior); }
            finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
        int[] lamps = read(sim, instance);
        return judgement.healthy(lamps[0], lamps[1]);
    }

    public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior behavior) {
        int[] lamps = read(sim, instance);
        return judgement.shows(lamps[0], lamps[1], behavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance, GeneratedObservedBehavior behavior) {
        instance.invokeOperation(judgement.seenInSecond(behavior) ? secondId : firstId, sim);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(control.element()))
            throw new IllegalArgumentException("Fresh board state captures a foreign control");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (!control.agrees(second))
            throw new IllegalStateException("Test control disagrees with its source");
        return second ? secondId : firstId;
    }

    public boolean isInputOperationActive(String id) { return (second ? secondId : firstId).equals(id); }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }

    /** A supply that can be turned down to three quarters of its rating and back. */
    static Control supplySag(final DCVoltageElm supply) {
        final double rated = supply.maxVoltage;
        return new Control() {
            public void set(boolean sagged) { supply.maxVoltage = sagged ? rated * .75 : rated; }
            public boolean agrees(boolean sagged) {
                return supply.maxVoltage == (sagged ? rated * .75 : rated);
            }
            public CircuitElm element() { return supply; }
        };
    }

    /** An off-board switch, open in the first position. */
    static Control toggle(final SwitchElm contact) {
        return new Control() {
            // A CircuitJS switch conducts in position 0.
            public void set(boolean closed) { contact.position = closed ? 0 : 1; }
            public boolean agrees(boolean closed) { return contact.position == (closed ? 0 : 1); }
            public CircuitElm element() { return contact; }
        };
    }
}
