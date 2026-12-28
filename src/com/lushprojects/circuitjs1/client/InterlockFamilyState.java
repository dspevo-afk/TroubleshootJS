package com.lushprojects.circuitjs1.client;

/** The guard interlock board's off-board door and guard switches and its customer retest. */
final class InterlockFamilyState implements GeneratedBoardFamilyState, GeneratedActiveInputOperations {
    /** Which lamps are lit in each switch state; index is 1 for door closed plus 2 for guard closed. */
    static final class Sweep {
        static final int BOTH_OPEN = 0, BOTH_CLOSED = 3;
        final boolean[] ready = new boolean[4], notReady = new boolean[4];

        boolean healthy() {
            for (int state = 0; state < 4; state++)
                if (ready[state] != (state == BOTH_CLOSED) || notReady[state] == (state == BOTH_CLOSED))
                    return false;
            return true;
        }

        boolean shows(GeneratedObservedBehavior behavior) {
            switch (behavior) {
            case INTERLOCK_READY_LAMP_DEAD: return !ready[BOTH_CLOSED];
            case INTERLOCK_NOT_READY_LAMP_DEAD: return !notReady[BOTH_OPEN];
            case INTERLOCK_READY_LAMP_STUCK: return ready[BOTH_OPEN];
            default: return false;
            }
        }
    }

    private final SwitchElm door, guard;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;
    private boolean doorClosed = true, guardClosed = true;

    InterlockFamilyState(SwitchElm door, SwitchElm guard) {
        if (door == null || guard == null) throw new IllegalArgumentException("Missing interlock switch");
        this.door = door;
        this.guard = guard;
        addInput(GeneratedBoardOperationIds.DOOR_OPEN, "Open door", true, false);
        addInput(GeneratedBoardOperationIds.DOOR_CLOSED, "Close door", true, true);
        addInput(GeneratedBoardOperationIds.GUARD_OPEN, "Open guard", false, false);
        addInput(GeneratedBoardOperationIds.GUARD_CLOSED, "Close guard", false, true);
        retestProfile = new GeneratedCustomerRetestProfile(
            "DOOR_INTERLOCK_CUSTOMER_RETEST",
            "Try every door and guard position. READY should light only with both closed, and " +
                "NOT READY in every other position.",
            "Board powered during the functional check.",
            "Door and guard each open and closed.",
            "The two status lamps.",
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

    private void addInput(String id, String label, final boolean forDoor, final boolean closed) {
        operations.add(new GeneratedBoardOperation(id, label, new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                apply(sim, forDoor ? closed : doorClosed, forDoor ? guardClosed : closed);
                return null;
            }
        }));
    }

    static InterlockFamilyState of(GeneratedBoardInstance instance) {
        if (!(instance.getFamilyState() instanceof InterlockFamilyState))
            throw new IllegalStateException("Interlock family state is missing");
        return (InterlockFamilyState) instance.getFamilyState();
    }

    /** Read the lamps in all four positions and leave the switches as they were. */
    Sweep sweep(CirSim sim, GeneratedBoardInstance instance) {
        boolean priorDoor = doorClosed, priorGuard = guardClosed;
        Sweep result = new Sweep();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int state = 0; state < 4; state++) {
                apply(sim, (state & 1) != 0, (state & 2) != 0);
                result.ready[state] = instance.getOperationalStates().isIlluminated("LED1");
                result.notReady[state] = instance.getOperationalStates().isIlluminated("LED2");
            }
        } finally {
            try { apply(sim, priorDoor, priorGuard); }
            finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    void apply(CirSim sim, boolean closeDoor, boolean closeGuard) {
        // A CircuitJS switch conducts in position 0.
        door.position = closeDoor ? 0 : 1;
        guard.position = closeGuard ? 0 : 1;
        doorClosed = closeDoor;
        guardClosed = closeGuard;
        if (sim == null) return;
        if (sim.cv == null) {
            // Native contract harnesses have no canvas to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
        // The second gate follows the first, so settle several accepted steps.
        sim.solverExecutor.advanceSteps(8);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(door) ||
                !instance.getSimulationElements().contains(guard))
            throw new IllegalArgumentException("Fresh interlock state captures a foreign switch");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (door.position != (doorClosed ? 0 : 1) || guard.position != (guardClosed ? 0 : 1))
            throw new IllegalStateException("Switch command disagrees with its source");
        return (doorClosed ? GeneratedBoardOperationIds.DOOR_CLOSED : GeneratedBoardOperationIds.DOOR_OPEN) +
            "+" + (guardClosed ? GeneratedBoardOperationIds.GUARD_CLOSED :
                GeneratedBoardOperationIds.GUARD_OPEN);
    }

    public boolean isInputOperationActive(String id) {
        return (doorClosed ? GeneratedBoardOperationIds.DOOR_CLOSED :
                GeneratedBoardOperationIds.DOOR_OPEN).equals(id) ||
            (guardClosed ? GeneratedBoardOperationIds.GUARD_CLOSED :
                GeneratedBoardOperationIds.GUARD_OPEN).equals(id);
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
