package com.lushprojects.circuitjs1.client;

/** The lamp driver board's two off-board switches and its customer retest. */
final class LampDriverFamilyState implements GeneratedBoardFamilyState, GeneratedActiveInputOperations {
    /** Which lamps light in each switch state; index is 1 for switch A plus 2 for switch B. */
    static final class Sweep {
        final boolean[] lampA = new boolean[4], lampB = new boolean[4];

        boolean healthy() {
            for (int state = 0; state < 4; state++)
                if (lampA[state] != ((state & 1) != 0) || lampB[state] != ((state & 2) != 0))
                    return false;
            return true;
        }

        boolean shows(GeneratedObservedBehavior behavior) {
            switch (behavior) {
            case DRIVER_A_LAMP_DEAD: return !lampA[1] && !lampA[3];
            case DRIVER_B_LAMP_DEAD: return !lampB[2] && !lampB[3];
            default: return false;
            }
        }
    }

    private final SwitchElm switchA, switchB;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;
    private boolean onA = true, onB = true;

    LampDriverFamilyState(SwitchElm switchA, SwitchElm switchB) {
        if (switchA == null || switchB == null) throw new IllegalArgumentException("Missing driver switch");
        this.switchA = switchA;
        this.switchB = switchB;
        addInput(GeneratedBoardOperationIds.SWITCH_A_ON, "Switch A on", true, true);
        addInput(GeneratedBoardOperationIds.SWITCH_A_OFF, "Switch A off", true, false);
        addInput(GeneratedBoardOperationIds.SWITCH_B_ON, "Switch B on", false, true);
        addInput(GeneratedBoardOperationIds.SWITCH_B_OFF, "Switch B off", false, false);
        retestProfile = new GeneratedCustomerRetestProfile(
            "LAMP_DRIVER_CUSTOMER_RETEST",
            "Try every switch position. Lamp A should follow switch A and lamp B switch B.",
            "Board powered during the functional check.",
            "Both switches each on and off.",
            "The two lamps.",
            "One pass through the four switch positions.",
            "No physical lead is left lifted and no board source is changed.",
            new GeneratedCustomerRetestProfile.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                if (!GeneratedCustomerRetestSupport.isReadyForPoweredObservation(sim, instance))
                    return GeneratedCustomerRetestSupport.failure();
                return sweep(sim, instance).healthy() ? GeneratedCustomerRetestSupport.success() :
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

    private void addInput(String id, String label, final boolean forA, final boolean on) {
        operations.add(new GeneratedBoardOperation(id, label, new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                apply(sim, forA ? on : onA, forA ? onB : on);
                return null;
            }
        }));
    }

    static LampDriverFamilyState of(GeneratedBoardInstance instance) {
        if (!(instance.getFamilyState() instanceof LampDriverFamilyState))
            throw new IllegalStateException("Lamp driver family state is missing");
        return (LampDriverFamilyState) instance.getFamilyState();
    }

    /** Read the lamps in all four positions and leave the switches as they were. */
    Sweep sweep(CirSim sim, GeneratedBoardInstance instance) {
        boolean priorA = onA, priorB = onB;
        Sweep result = new Sweep();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int state = 0; state < 4; state++) {
                apply(sim, (state & 1) != 0, (state & 2) != 0);
                result.lampA[state] = instance.getOperationalStates().isIlluminated("LED1");
                result.lampB[state] = instance.getOperationalStates().isIlluminated("LED2");
            }
        } finally {
            try { apply(sim, priorA, priorB); }
            finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    void apply(CirSim sim, boolean closeA, boolean closeB) {
        // A CircuitJS switch conducts in position 0.
        switchA.position = closeA ? 0 : 1;
        switchB.position = closeB ? 0 : 1;
        onA = closeA;
        onB = closeB;
        if (sim == null) return;
        if (sim.cv == null) {
            // Native contract harnesses have no canvas to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
        sim.solverExecutor.advanceSteps(8);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(switchA) ||
                !instance.getSimulationElements().contains(switchB))
            throw new IllegalArgumentException("Fresh lamp driver state captures a foreign switch");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (switchA.position != (onA ? 0 : 1) || switchB.position != (onB ? 0 : 1))
            throw new IllegalStateException("Switch command disagrees with its source");
        return (onA ? GeneratedBoardOperationIds.SWITCH_A_ON : GeneratedBoardOperationIds.SWITCH_A_OFF) +
            "+" + (onB ? GeneratedBoardOperationIds.SWITCH_B_ON : GeneratedBoardOperationIds.SWITCH_B_OFF);
    }

    public boolean isInputOperationActive(String id) {
        return (onA ? GeneratedBoardOperationIds.SWITCH_A_ON :
                GeneratedBoardOperationIds.SWITCH_A_OFF).equals(id) ||
            (onB ? GeneratedBoardOperationIds.SWITCH_B_ON :
                GeneratedBoardOperationIds.SWITCH_B_OFF).equals(id);
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
