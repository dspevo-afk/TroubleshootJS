package com.lushprojects.circuitjs1.client;

/**
 * E14 motor boards: two off-board switches ask for forward, reverse or stop, an
 * off-board motor winding shows what the board really does.
 */
final class MotorDriveFamilyState implements SweptFamilyState {
    static final int STOP = 0, FORWARD = 1, REVERSE = 2;
    /** Enough of the winding's current to count as the motor running. */
    private static final double RUNNING_AMPS = .03;
    private static final String[] IDS = { GeneratedBoardOperationIds.MOTOR_STOP,
        GeneratedBoardOperationIds.MOTOR_FORWARD, GeneratedBoardOperationIds.MOTOR_REVERSE };
    private static final String[] LABELS = { "Stop", "Forward", "Reverse" };

    /** What the motor did in each command. */
    static final class Reading {
        /** 1 running forward, -1 running in reverse, 0 stopped. */
        final int[] motor = new int[3];

        boolean healthy() { return motor[STOP] == 0 && motor[FORWARD] == 1 && motor[REVERSE] == -1; }

        boolean shows(GeneratedObservedBehavior behavior) {
            if (behavior == GeneratedObservedBehavior.MOTOR_NO_FORWARD) return motor[FORWARD] != 1;
            return behavior == GeneratedObservedBehavior.MOTOR_NO_REVERSE && motor[REVERSE] != -1;
        }
    }

    private final SwitchElm forward, reverse;
    private final ResistorElm motor;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;
    private int command = STOP;

    MotorDriveFamilyState(SwitchElm forward, SwitchElm reverse, ResistorElm motor) {
        if (forward == null || reverse == null || motor == null)
            throw new IllegalArgumentException("Missing motor board control");
        this.forward = forward;
        this.reverse = reverse;
        this.motor = motor;
        for (int i = 0; i < IDS.length; i++) addInput(i);
        retestProfile = new GeneratedCustomerRetestProfile(
            "MOTOR_DRIVE_CUSTOMER_RETEST",
            "Try stop, forward and reverse. The motor should follow each.",
            "Board powered during the functional check.",
            "Stop, forward and reverse commands.",
            "The motor.",
            "One pass through the three commands.",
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

    void apply(CirSim sim, int value) {
        // A CircuitJS switch conducts in position 0.
        forward.position = value == FORWARD ? 0 : 1;
        reverse.position = value == REVERSE ? 0 : 1;
        command = value;
        if (sim == null) return;
        if (sim.cv == null) {
            // Native contract harnesses have no canvas to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
        // A relay's contacts move within about 0.3 ms of its coil being switched.
        sim.solverExecutor.advanceSteps((int) Math.max(8, Math.min(400,
            Math.ceil(.002 / sim.maxTimeStep))));
    }

    int motorDirection() {
        double amps = (motor.volts[0] - motor.volts[1]) / motor.resistance;
        return amps > RUNNING_AMPS ? 1 : amps < -RUNNING_AMPS ? -1 : 0;
    }

    /** All three commands, leaving the switches as they were. */
    Reading read(CirSim sim, GeneratedBoardInstance instance) {
        int prior = command;
        Reading result = new Reading();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int value = 0; value < IDS.length; value++) {
                apply(sim, value);
                result.motor[value] = motorDirection();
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
        boolean back = behavior == GeneratedObservedBehavior.MOTOR_NO_REVERSE;
        instance.invokeOperation(IDS[back ? REVERSE : FORWARD], sim);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(forward) ||
                !instance.getSimulationElements().contains(reverse) ||
                !instance.getSimulationElements().contains(motor))
            throw new IllegalArgumentException("Fresh motor state captures a foreign control");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (forward.position != (command == FORWARD ? 0 : 1) ||
                reverse.position != (command == REVERSE ? 0 : 1))
            throw new IllegalStateException("Motor command disagrees with its switches");
        return IDS[command];
    }

    public boolean isInputOperationActive(String id) { return IDS[command].equals(id); }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
