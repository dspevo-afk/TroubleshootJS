package com.lushprojects.circuitjs1.client;

/**
 * MCU-2 fan controller bench: the customer's temperature sensor on J2 (cool or hot), the
 * guard switch on J3 (closed or open) and the fan on J4. The controller counts solver time,
 * so the live circuit is advanced in real steps.
 */
final class FanControllerFamilyState implements SweptFamilyState, GeneratedLiveTemporalSimulation {
    static final double COOL_OHMS = 47000, HOT_OHMS = 3300;
    static final double STEP_SECONDS = .0002;
    /** Longer than the start-up delay and the run-on together. */
    static final double SETTLE_SECONDS = .04;
    private static final double RUNNING_AMPS = .02;

    /** What the fan and the status lamp did in each of the three bench conditions. */
    static final class Reading {
        /** Cool and closed, hot and closed, hot and open. */
        final boolean[] fan = new boolean[3], status = new boolean[3];

        private boolean fanFollows() { return !fan[0] && fan[1] && !fan[2]; }

        private boolean statusAlways(boolean lit) {
            for (boolean value : status)
                if (value != lit) return false;
            return true;
        }

        private boolean fanNever() { return !fan[0] && !fan[1] && !fan[2]; }

        boolean healthy() { return fanFollows() && statusAlways(true); }

        boolean shows(GeneratedObservedBehavior behavior) {
            if (behavior == GeneratedObservedBehavior.FAN_BOARD_DEAD)
                return statusAlways(false) && fanNever();
            if (behavior == GeneratedObservedBehavior.FAN_NEVER_RUNS)
                return statusAlways(true) && !fan[1];
            if (behavior == GeneratedObservedBehavior.FAN_ALWAYS_RUNS)
                return statusAlways(true) && fan[0];
            return behavior == GeneratedObservedBehavior.FAN_STATUS_DARK &&
                statusAlways(false) && fanFollows();
        }
    }

    /** The customer's sensor and guard switch, off the board. */
    final ResistorElm sensor;
    final SwitchElm guard;
    private final ResistorElm fan;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;

    FanControllerFamilyState(ResistorElm sensor, SwitchElm guard, ResistorElm fan) {
        if (sensor == null || guard == null || fan == null)
            throw new IllegalArgumentException("Missing fan controller bench part");
        this.sensor = sensor;
        this.guard = guard;
        this.fan = fan;
        add(GeneratedBoardOperationIds.SENSOR_CONDITION_LOW, "Sensor cool", Boolean.FALSE, null);
        add(GeneratedBoardOperationIds.SENSOR_CONDITION_HIGH, "Sensor hot", Boolean.TRUE, null);
        add(GeneratedBoardOperationIds.DOOR_CLOSED, "Close guard", null, Boolean.TRUE);
        add(GeneratedBoardOperationIds.DOOR_OPEN, "Open guard", null, Boolean.FALSE);
        retestProfile = new GeneratedCustomerRetestProfile(
            "FAN_CONTROLLER_CUSTOMER_RETEST",
            "The fan should run when the sensor is hot and the guard is closed, and at no other time. " +
                "The status lamp should stay lit.",
            "Board powered during the functional check.",
            "The temperature sensor and the guard switch.",
            "The fan and the status lamp.",
            "Cool, hot, and hot with the guard open.",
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

    private void add(String id, String label, final Boolean hot, final Boolean closed) {
        operations.add(new GeneratedBoardOperation(id, label, new GeneratedBoardOperation.Executor() {
            public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                apply(sim, hot == null ? isHot() : hot.booleanValue(),
                    closed == null ? isClosed() : closed.booleanValue());
                return null;
            }
        }));
    }

    public double getLiveSolverAdvanceSeconds() { return .002; }

    boolean isHot() { return sensor.resistance == HOT_OHMS; }
    boolean isClosed() { return guard.position == 0; }

    /** Set the two bench inputs and let the controller act on them. */
    void apply(CirSim sim, boolean hot, boolean closed) {
        sensor.setResistance(hot ? HOT_OHMS : COOL_OHMS);
        // A CircuitJS switch conducts in position 0.
        guard.position = closed ? 0 : 1;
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

    boolean fanRunning() {
        return Math.abs(fan.volts[0] - fan.volts[1]) / fan.resistance > RUNNING_AMPS;
    }

    /** The controller fitted at U1, or null while it is off the board. */
    static ApplianceControllerElm fittedController(GeneratedBoardInstance instance) {
        PhysicalPart<?> part = instance.getPhysicalBoardRuntime().getInstalledPart("U1");
        if (!(part instanceof PhysicalServicePart) ||
                !(((PhysicalServicePart) part).primary() instanceof ApplianceControllerElm))
            return null;
        return (ApplianceControllerElm) ((PhysicalServicePart) part).primary();
    }

    /** All three conditions, leaving the inputs and the program as they were. */
    Reading read(CirSim sim, GeneratedBoardInstance instance) {
        boolean hot = isHot(), closed = isClosed();
        ApplianceControllerElm controller = fittedController(instance);
        double[] memory = controller == null ? null : controller.snapshot();
        boolean[][] conditions = { { false, true }, { true, true }, { true, false } };
        Reading result = new Reading();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (int i = 0; i < conditions.length; i++) {
                apply(sim, conditions[i][0], conditions[i][1]);
                result.fan[i] = fanRunning();
                result.status[i] = instance.getOperationalStates().isIlluminated("LED1");
            }
        } finally {
            try {
                apply(sim, hot, closed);
                if (memory != null) controller.restore(memory);
            } finally { if (sim != null) sim.endObservationalValidation(); }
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
        boolean hot = behavior != GeneratedObservedBehavior.FAN_ALWAYS_RUNS;
        instance.invokeOperation(hot ? GeneratedBoardOperationIds.SENSOR_CONDITION_HIGH :
            GeneratedBoardOperationIds.SENSOR_CONDITION_LOW, sim);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(sensor) ||
                !instance.getSimulationElements().contains(guard) ||
                !instance.getSimulationElements().contains(fan))
            throw new IllegalArgumentException("Fresh fan state captures a foreign control");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (sensor.resistance != HOT_OHMS && sensor.resistance != COOL_OHMS)
            throw new IllegalStateException("The fan sensor is in an unsupported state");
        return (isHot() ? "HOT" : "COOL") + "+" + (isClosed() ? "CLOSED" : "OPEN");
    }

    public boolean isInputOperationActive(String id) {
        if (GeneratedBoardOperationIds.SENSOR_CONDITION_LOW.equals(id)) return !isHot();
        if (GeneratedBoardOperationIds.SENSOR_CONDITION_HIGH.equals(id)) return isHot();
        if (GeneratedBoardOperationIds.DOOR_CLOSED.equals(id)) return isClosed();
        return GeneratedBoardOperationIds.DOOR_OPEN.equals(id) && !isClosed();
    }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
