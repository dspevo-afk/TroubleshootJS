package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E10 boards with memory: maintained switches and momentary buttons are worked in
 * a fixed sequence from power-up, and the lamps are read after each step. What a
 * board should show depends on what happened before, so single positions cannot
 * judge it.
 */
final class ScriptedLampFamilyState implements SweptFamilyState {
    /** Momentary contacts, closed and open. */
    static final double PRESSED_OHMS = 10, OPEN_OHMS = 1e9;

    /** One operator action: move a maintained switch, or press and release a button. */
    static final class Action {
        final String id, label;
        final SwitchElm toggle;
        final boolean closed;
        final ResistorElm button;

        private Action(String id, String label, SwitchElm toggle, boolean closed, ResistorElm button) {
            this.id = id;
            this.label = label;
            this.toggle = toggle;
            this.closed = closed;
            this.button = button;
        }

        static Action toggle(String id, String label, SwitchElm toggle, boolean closed) {
            return new Action(id, label, toggle, closed, null);
        }

        static Action press(String id, String label, ResistorElm button) {
            return new Action(id, label, null, false, button);
        }
    }

    /** What the lamps showed after each step of the script, bit 0 LED1 and bit 1 LED2. */
    interface Judgement {
        boolean shows(int[] lamps, GeneratedObservedBehavior behavior);
        /** The actions, from power-up, that leave the board showing this complaint. */
        String[] presentation(GeneratedObservedBehavior behavior);
    }

    private final Vector<Action> actions;
    private final String[] script;
    private final int[] expected;
    private final Judgement judgement;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;

    ScriptedLampFamilyState(String profileId, String retestText, Vector<Action> actions, String[] script,
            int[] expected, Judgement judgement) {
        this.actions = actions;
        this.script = script;
        this.expected = expected;
        this.judgement = judgement;
        for (final Action action : actions)
            operations.add(new GeneratedBoardOperation(action.id, action.label,
                new GeneratedBoardOperation.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                    run(sim, action);
                    return null;
                }
            }));
        retestProfile = new GeneratedCustomerRetestProfile(profileId, retestText,
            "Board powered during the functional check.",
            "The board's switches and buttons, worked in order from power-up.",
            "The board's lamps.",
            "One pass through the sequence.",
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

    private Action action(String id) {
        for (Action action : actions)
            if (action.id.equals(id)) return action;
        throw new IllegalArgumentException("Unknown board action: " + id);
    }

    /** The memory chip currently fitted at U1, or null while it is off the board. */
    static SequentialChipElm fittedChip(GeneratedBoardInstance instance) {
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart("U1");
        if (!(part instanceof PhysicalServicePart) ||
                !(((PhysicalServicePart) part).primary() instanceof SequentialChipElm))
            return null;
        return (SequentialChipElm) ((PhysicalServicePart) part).primary();
    }

    private void run(CirSim sim, Action action) {
        if (action.toggle != null) {
            // A CircuitJS switch conducts in position 0.
            action.toggle.position = action.closed ? 0 : 1;
            settle(sim);
            return;
        }
        action.button.setResistance(PRESSED_OHMS);
        try { settle(sim); }
        finally {
            action.button.setResistance(OPEN_OHMS);
            settle(sim);
        }
    }

    private static void settle(CirSim sim) {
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

    private int[] positions() {
        int[] result = new int[actions.size()];
        for (int i = 0; i < result.length; i++)
            result[i] = actions.get(i).toggle == null ? 0 : actions.get(i).toggle.position;
        return result;
    }

    /** The whole sequence from power-up, putting switches and the chip's memory back. */
    int[] read(CirSim sim, GeneratedBoardInstance instance) {
        int[] switches = positions();
        SequentialChipElm chip = fittedChip(instance);
        int memory = chip == null ? 0 : chip.getState();
        int[] result = new int[script.length];
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int i = 0; i < actions.size(); i++)
                if (actions.get(i).toggle != null) actions.get(i).toggle.position = 1;
            if (chip != null) chip.setState(0);
            settle(sim);
            for (int step = 0; step < script.length; step++) {
                run(sim, action(script[step]));
                result[step] = lamps(instance);
            }
        } finally {
            try {
                for (int i = 0; i < actions.size(); i++)
                    if (actions.get(i).toggle != null) actions.get(i).toggle.position = switches[i];
                if (chip != null) chip.setState(memory);
                settle(sim);
            } finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
        int[] lamps = read(sim, instance);
        for (int step = 0; step < expected.length; step++)
            if (lamps[step] != expected[step]) return false;
        return true;
    }

    public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior behavior) {
        return judgement.shows(read(sim, instance), behavior);
    }

    public void present(CirSim sim, GeneratedBoardInstance instance, GeneratedObservedBehavior behavior) {
        for (String id : judgement.presentation(behavior)) instance.invokeOperation(id, sim);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        for (Action action : actions)
            if (!instance.getSimulationElements().contains(
                    action.toggle != null ? action.toggle : action.button))
                throw new IllegalArgumentException("Fresh board state captures a foreign control");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    /** The maintained switches; buttons are always released on a settled board. */
    public String getSessionInputSignature() {
        StringBuilder result = new StringBuilder();
        for (Action action : actions) {
            if (action.button != null && action.button.resistance != OPEN_OHMS)
                throw new IllegalStateException("A button is held outside a press");
            if (action.toggle != null && isInputOperationActive(action.id))
                result.append(result.length() == 0 ? "" : "+").append(action.id);
        }
        return result.length() == 0 ? "NO_SEMANTIC_INPUTS@1" : result.toString();
    }

    public boolean isInputOperationActive(String id) {
        for (Action action : actions)
            if (action.id.equals(id))
                return action.toggle != null && action.toggle.position == (action.closed ? 0 : 1);
        return false;
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
