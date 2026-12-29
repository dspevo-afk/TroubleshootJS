package com.lushprojects.circuitjs1.client;

/** The display board's off-board 1/7 switch and its customer retest. */
final class SegmentDisplayFamilyState implements GeneratedBoardFamilyState, GeneratedActiveInputOperations {
    /** A segment counts as lit at the same current as a discrete lamp. */
    private static final double LIT_CURRENT = .001;

    /** Which segments are lit with the switch at 1 and at 7, bit per segment. */
    static final class Sweep {
        private static final int B = 1 << SevenSegmentElm.SEGMENT_B, C = 1 << SevenSegmentElm.SEGMENT_C,
            A = 1 << SevenSegmentElm.SEGMENT_A;
        static final int ONE = B | C, SEVEN = A | B | C;
        int one, seven;

        boolean healthy() { return one == ONE && seven == SEVEN; }

        boolean shows(GeneratedObservedBehavior behavior) {
            int ever = one | seven;
            switch (behavior) {
            case DISPLAY_BLANK: return ever == 0;
            case DISPLAY_SEVEN_SHOWS_ONE: return seven == ONE;
            case DISPLAY_UPPER_STROKE_DEAD: return (ever & B) == 0 && (ever & C) != 0;
            case DISPLAY_LOWER_STROKE_DEAD: return (ever & C) == 0 && (ever & B) != 0;
            default: return false;
            }
        }
    }

    private final SwitchElm mode;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;
    private boolean seven = true;

    SegmentDisplayFamilyState(SwitchElm mode) {
        if (mode == null) throw new IllegalArgumentException("Missing display mode switch");
        this.mode = mode;
        addInput(GeneratedBoardOperationIds.DIGIT_SELECT_ONE, "Switch to 1", false);
        addInput(GeneratedBoardOperationIds.DIGIT_SELECT_SEVEN, "Switch to 7", true);
        retestProfile = new GeneratedCustomerRetestProfile(
            "SEGMENT_DISPLAY_CUSTOMER_RETEST",
            "Try both switch positions. The display should show 1, and 7 with the top bar added.",
            "Board powered during the functional check.",
            "The switch at 1 and at 7.",
            "The seven-segment digit.",
            "One pass through both switch positions.",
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

    private void addInput(String id, String label, final boolean value) {
        operations.add(new GeneratedBoardOperation(id, label, new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                apply(sim, value);
                return null;
            }
        }));
    }

    static SegmentDisplayFamilyState of(GeneratedBoardInstance instance) {
        if (!(instance.getFamilyState() instanceof SegmentDisplayFamilyState))
            throw new IllegalStateException("Display family state is missing");
        return (SegmentDisplayFamilyState) instance.getFamilyState();
    }

    /** The display currently fitted at DS1, or null while it is off the board. */
    static SevenSegmentElm fittedDisplay(GeneratedBoardInstance instance) {
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart("DS1");
        if (!(part instanceof PhysicalServicePart) ||
                !(((PhysicalServicePart) part).primary() instanceof SevenSegmentElm))
            return null;
        return (SevenSegmentElm) ((PhysicalServicePart) part).primary();
    }

    /** The lit segments of the fitted display, bit per segment. */
    static int litSegments(GeneratedBoardInstance instance) {
        SevenSegmentElm display = fittedDisplay(instance);
        int lit = 0;
        for (int segment = 0; display != null && segment < SevenSegmentElm.SEGMENTS; segment++)
            if (display.getSegmentCurrent(segment) >= LIT_CURRENT) lit |= 1 << segment;
        return lit;
    }

    /** Read the digit in both switch positions and leave the switch as it was. */
    Sweep sweep(CirSim sim, GeneratedBoardInstance instance) {
        boolean prior = seven;
        Sweep result = new Sweep();
        if (sim != null) sim.beginObservationalValidation();
        try {
            apply(sim, false);
            result.one = litSegments(instance);
            apply(sim, true);
            result.seven = litSegments(instance);
        } finally {
            try { apply(sim, prior); }
            finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    void apply(CirSim sim, boolean showSeven) {
        // A CircuitJS switch conducts in position 0.
        mode.position = showSeven ? 0 : 1;
        seven = showSeven;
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
        if (!instance.getSimulationElements().contains(mode))
            throw new IllegalArgumentException("Fresh display state captures a foreign switch");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (mode.position != (seven ? 0 : 1))
            throw new IllegalStateException("Switch command disagrees with its source");
        return seven ? GeneratedBoardOperationIds.DIGIT_SELECT_SEVEN :
            GeneratedBoardOperationIds.DIGIT_SELECT_ONE;
    }

    public boolean isInputOperationActive(String id) {
        return (seven ? GeneratedBoardOperationIds.DIGIT_SELECT_SEVEN :
            GeneratedBoardOperationIds.DIGIT_SELECT_ONE).equals(id);
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
