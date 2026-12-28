package com.lushprojects.circuitjs1.client;

/** The push-button light board's two off-board momentary buttons and its customer retest. */
final class ToggleLightFamilyState implements GeneratedBoardFamilyState {
    /** Contacts are held this long, and then released this long, in solver time. */
    private static final double HOLD_SECONDS = .0002, RELEASE_SECONDS = .004;

    /** Lamps after: reset, press, press, press, reset. */
    static final class Sweep {
        static final int STEPS = 5;
        final boolean[] on = new boolean[STEPS], standby = new boolean[STEPS];

        boolean healthy() {
            for (int step = 0; step < STEPS; step++) {
                boolean lit = step == 1 || step == 3;
                if (on[step] != lit || standby[step] == lit) return false;
            }
            return true;
        }

        boolean shows(GeneratedObservedBehavior behavior) {
            switch (behavior) {
            case TOGGLE_ON_LAMP_DEAD: return !on[1];
            case TOGGLE_STANDBY_LAMP_DEAD: return !standby[0];
            case TOGGLE_BUTTON_IGNORED: return on[1] == on[0] && standby[1] == standby[0];
            default: return false;
            }
        }
    }

    private final ResistorElm button, resetButton;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;

    ToggleLightFamilyState(ResistorElm button, ResistorElm resetButton) {
        if (button == null || resetButton == null)
            throw new IllegalArgumentException("Missing toggle light button");
        this.button = button;
        this.resetButton = resetButton;
        operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.LIGHT_BUTTON_PRESS,
            "Press light button", new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                pressLightButton(sim);
                return null;
            }
        }));
        operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.RESET_BUTTON_PRESS,
            "Press reset", new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                pressResetButton(sim);
                return null;
            }
        }));
        retestProfile = new GeneratedCustomerRetestProfile(
            "PUSH_TOGGLE_CUSTOMER_RETEST",
            "Press reset, then the light button several times. Each press should switch between " +
                "ON and STANDBY, and reset should always return to STANDBY.",
            "Board powered during the functional check.",
            "Momentary presses of the light and reset buttons.",
            "The two status lamps.",
            "Reset, three presses and a final reset.",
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

    static ToggleLightFamilyState of(GeneratedBoardInstance instance) {
        if (!(instance.getFamilyState() instanceof ToggleLightFamilyState))
            throw new IllegalStateException("Toggle light family state is missing");
        return (ToggleLightFamilyState) instance.getFamilyState();
    }

    /** The flip-flop currently fitted at U1, or null while it is off the board. */
    static PoweredDualChipElm fittedChip(GeneratedBoardInstance instance) {
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart("U1");
        if (!(part instanceof PhysicalServicePart) ||
                !(((PhysicalServicePart) part).primary() instanceof PoweredDualChipElm))
            return null;
        return (PoweredDualChipElm) ((PhysicalServicePart) part).primary();
    }

    /** Run reset and three presses, then put the flip-flop back the way it was. */
    Sweep sweep(CirSim sim, GeneratedBoardInstance instance) {
        PoweredDualChipElm chip = fittedChip(instance);
        boolean prior = chip != null && chip.getStoredBit();
        Sweep result = new Sweep();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int step = 0; step < Sweep.STEPS; step++) {
                if (step == 0 || step == Sweep.STEPS - 1) pressResetButton(sim);
                else pressLightButton(sim);
                result.on[step] = instance.getOperationalStates().isIlluminated("LED1");
                result.standby[step] = instance.getOperationalStates().isIlluminated("LED2");
            }
        } finally {
            try {
                if (chip != null) {
                    chip.setStoredBit(prior);
                    settle(sim, RELEASE_SECONDS);
                }
            } finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    /** The off-board light button's contact, for tests that hold it closed. */
    ResistorElm lightContact() { return button; }

    void pressLightButton(CirSim sim) { press(sim, button, ToggleLightGenerator.BUTTON_OHMS); }

    void pressResetButton(CirSim sim) { press(sim, resetButton, ToggleLightGenerator.RESET_OHMS); }

    private void press(CirSim sim, ResistorElm contact, double closedOhms) {
        contact.setResistance(closedOhms);
        try { settle(sim, HOLD_SECONDS); }
        finally {
            contact.setResistance(ToggleLightGenerator.OPEN_OHMS);
            settle(sim, RELEASE_SECONDS);
        }
    }

    private static void settle(CirSim sim, double seconds) {
        if (sim == null) return;
        if (sim.cv == null) {
            // Native contract harnesses have no canvas to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
        sim.solverExecutor.advanceSteps((int) Math.max(8, Math.min(4000,
            Math.ceil(seconds / sim.maxTimeStep))));
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(button) ||
                !instance.getSimulationElements().contains(resetButton))
            throw new IllegalArgumentException("Fresh toggle light state captures a foreign button");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    /** Both contacts are momentary, so a settled board always has them released. */
    public String getSessionInputSignature() {
        if (button.resistance != ToggleLightGenerator.OPEN_OHMS ||
                resetButton.resistance != ToggleLightGenerator.OPEN_OHMS)
            throw new IllegalStateException("A button is held outside a press");
        return "NO_SEMANTIC_INPUTS@1";
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
