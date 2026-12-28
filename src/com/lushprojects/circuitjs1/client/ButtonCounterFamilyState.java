package com.lushprojects.circuitjs1.client;

/** The button counter board's two off-board momentary buttons and its customer retest. */
final class ButtonCounterFamilyState implements GeneratedBoardFamilyState {
    /** Contacts are held this long, and then released this long, in solver time. */
    private static final double HOLD_SECONDS = .0002, RELEASE_SECONDS = .004;

    /** Lamps after: reset, five presses, reset. The count is ones plus twice twos. */
    static final class Sweep {
        static final int STEPS = 7;
        private static final int[] EXPECTED = { 0, 1, 2, 3, 0, 1, 0 };
        final boolean[] ones = new boolean[STEPS], twos = new boolean[STEPS];

        int count(int step) { return (ones[step] ? 1 : 0) + (twos[step] ? 2 : 0); }

        boolean healthy() {
            for (int step = 0; step < STEPS; step++)
                if (count(step) != EXPECTED[step]) return false;
            return true;
        }

        boolean shows(GeneratedObservedBehavior behavior) {
            boolean anyOnes = false, anyTwos = false;
            for (int step = 0; step < STEPS; step++) {
                anyOnes |= ones[step];
                anyTwos |= twos[step];
            }
            switch (behavior) {
            case COUNTER_ONES_LAMP_DEAD: return !anyOnes;
            case COUNTER_TWOS_LAMP_DEAD: return !anyTwos;
            case COUNTER_NEVER_COUNTS: return !anyOnes && !anyTwos;
            default: return false;
            }
        }
    }

    private final ResistorElm button, resetButton;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;

    ButtonCounterFamilyState(ResistorElm button, ResistorElm resetButton) {
        if (button == null || resetButton == null)
            throw new IllegalArgumentException("Missing button counter button");
        this.button = button;
        this.resetButton = resetButton;
        operations.add(new GeneratedBoardOperation(GeneratedBoardOperationIds.COUNT_BUTTON_PRESS,
            "Press count button", new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                pressCountButton(sim);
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
            "PUSH_COUNTER_CUSTOMER_RETEST",
            "Press reset, then the count button several times. The lamps should show one, two, " +
                "three (both lit) and then none, and reset should always clear them.",
            "Board powered during the functional check.",
            "Momentary presses of the count and reset buttons.",
            "The two count lamps.",
            "Reset, five presses and a final reset.",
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

    static ButtonCounterFamilyState of(GeneratedBoardInstance instance) {
        if (!(instance.getFamilyState() instanceof ButtonCounterFamilyState))
            throw new IllegalStateException("Button counter family state is missing");
        return (ButtonCounterFamilyState) instance.getFamilyState();
    }

    /** The counter currently fitted at U1, or null while it is off the board. */
    static PoweredDualChipElm fittedChip(GeneratedBoardInstance instance) {
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart("U1");
        if (!(part instanceof PhysicalServicePart) ||
                !(((PhysicalServicePart) part).primary() instanceof PoweredDualChipElm))
            return null;
        return (PoweredDualChipElm) ((PhysicalServicePart) part).primary();
    }

    /** Run the count from zero, then put the counter back the way it was. */
    Sweep sweep(CirSim sim, GeneratedBoardInstance instance) {
        PoweredDualChipElm chip = fittedChip(instance);
        int prior = chip == null ? 0 : chip.getCount();
        Sweep result = new Sweep();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int step = 0; step < Sweep.STEPS; step++) {
                if (step == 0 || step == Sweep.STEPS - 1) pressResetButton(sim);
                else pressCountButton(sim);
                result.ones[step] = instance.getOperationalStates().isIlluminated("LED1");
                result.twos[step] = instance.getOperationalStates().isIlluminated("LED2");
            }
        } finally {
            try {
                if (chip != null) {
                    chip.setCount(prior);
                    settle(sim, RELEASE_SECONDS);
                }
            } finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    /** The off-board count button's contact, for tests that hold it closed. */
    ResistorElm countContact() { return button; }

    void pressCountButton(CirSim sim) { press(sim, button, ButtonCounterGenerator.BUTTON_OHMS); }

    void pressResetButton(CirSim sim) { press(sim, resetButton, ButtonCounterGenerator.RESET_OHMS); }

    private void press(CirSim sim, ResistorElm contact, double closedOhms) {
        contact.setResistance(closedOhms);
        try { settle(sim, HOLD_SECONDS); }
        finally {
            contact.setResistance(ButtonCounterGenerator.OPEN_OHMS);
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
            throw new IllegalArgumentException("Fresh button counter state captures a foreign button");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    /** Both contacts are momentary, so a settled board always has them released. */
    public String getSessionInputSignature() {
        if (button.resistance != ButtonCounterGenerator.OPEN_OHMS ||
                resetButton.resistance != ButtonCounterGenerator.OPEN_OHMS)
            throw new IllegalStateException("A button is held outside a press");
        return "NO_SEMANTIC_INPUTS@1";
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
