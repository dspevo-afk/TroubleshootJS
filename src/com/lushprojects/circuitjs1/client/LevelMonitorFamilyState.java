package com.lushprojects.circuitjs1.client;

/** The level warning board's off-board sensor levels and its customer retest. */
final class LevelMonitorFamilyState implements GeneratedBoardFamilyState, GeneratedActiveInputOperations {
    /** Sensor resistance against R1: about an eighth, half and five sixths of the supply. */
    enum Level {
        LOW(1500, GeneratedBoardOperationIds.SENSOR_CONDITION_LOW, "Set sensor LOW"),
        NORMAL(10000, GeneratedBoardOperationIds.SENSOR_CONDITION_MID, "Set sensor NORMAL"),
        HIGH(47000, GeneratedBoardOperationIds.SENSOR_CONDITION_HIGH, "Set sensor HIGH");

        final double sensorOhms;
        final String operationId, label;

        Level(double sensorOhms, String operationId, String label) {
            this.sensorOhms = sensorOhms;
            this.operationId = operationId;
            this.label = label;
        }
    }

    /** Which lamps are lit at each sensor level, in Level order. */
    static final class Sweep {
        final boolean[] lowLamp = new boolean[3], highLamp = new boolean[3];

        boolean healthy() {
            return lowLamp[0] && !lowLamp[1] && !lowLamp[2] &&
                !highLamp[0] && !highLamp[1] && highLamp[2];
        }

        boolean shows(GeneratedObservedBehavior behavior) {
            switch (behavior) {
            case LEVEL_LOW_LAMP_DEAD: return !lowLamp[0];
            case LEVEL_HIGH_LAMP_DEAD: return !highLamp[2];
            case LEVEL_LOW_LAMP_STUCK: return lowLamp[1];
            case LEVEL_HIGH_LAMP_STUCK: return highLamp[1];
            default: return false;
            }
        }
    }

    private final ResistorElm sensor;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;
    private Level commanded = Level.NORMAL;

    LevelMonitorFamilyState(ResistorElm sensor) {
        if (sensor == null) throw new IllegalArgumentException("Missing level monitor sensor");
        this.sensor = sensor;
        for (final Level level : Level.values())
            operations.add(new GeneratedBoardOperation(level.operationId, level.label,
                new GeneratedBoardOperation.Executor() {
                public GeneratedCustomerRetestResult execute(CirSim sim, GeneratedBoardInstance instance) {
                    apply(sim, level);
                    return null;
                }
            }));
        retestProfile = new GeneratedCustomerRetestProfile(
            "LEVEL_MONITOR_CUSTOMER_RETEST",
            "Set the sensor LOW, NORMAL and HIGH. Only the matching warning lamp should light, " +
                "and neither at NORMAL.",
            "Board powered during the functional check.",
            "Sensor LOW, then NORMAL, then HIGH.",
            "The two warning lamps.",
            "One sweep of the three sensor levels.",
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

    static LevelMonitorFamilyState of(GeneratedBoardInstance instance) {
        if (!(instance.getFamilyState() instanceof LevelMonitorFamilyState))
            throw new IllegalStateException("Level monitor family state is missing");
        return (LevelMonitorFamilyState) instance.getFamilyState();
    }

    /** Read the lamps at all three levels and leave the sensor as it was. */
    Sweep sweep(CirSim sim, GeneratedBoardInstance instance) {
        Level prior = commanded;
        Sweep result = new Sweep();
        if (sim != null) sim.beginObservationalValidation();
        try {
            for (Level level : Level.values()) {
                apply(sim, level);
                result.lowLamp[level.ordinal()] = instance.getOperationalStates().isIlluminated("LED1");
                result.highLamp[level.ordinal()] = instance.getOperationalStates().isIlluminated("LED2");
            }
        } finally {
            try { apply(sim, prior); }
            finally { if (sim != null) sim.endObservationalValidation(); }
        }
        return result;
    }

    Level getCommandedLevel() { return commanded; }

    void apply(CirSim sim, Level level) {
        sensor.resistance = level.sensorOhms;
        commanded = level;
        if (sim == null) return;
        if (sim.cv == null) {
            // Native contract harnesses have no canvas to schedule a repaint on.
            sim.solverExecutor.invalidate();
            sim.analyzeFlag = true;
        } else sim.needAnalyze();
        sim.analyzeCircuit();
        // The chip's units follow the previous accepted step, so settle several.
        sim.solverExecutor.advanceSteps(8);
    }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(sensor))
            throw new IllegalArgumentException("Fresh level monitor state captures a foreign sensor");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (sensor.resistance != commanded.sensorOhms)
            throw new IllegalStateException("Sensor command disagrees with its source");
        return commanded.operationId;
    }

    public boolean isInputOperationActive(String id) { return commanded.operationId.equals(id); }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
