package com.lushprojects.circuitjs1.client;

/**
 * U11 signal preamp: the customer's own sensor is the only thing that feeds it, and it is not on
 * the bench. The retest connects the sensor and listens to the output over whole cycles.
 */
final class SignalAmpFamilyState implements SweptFamilyState, GeneratedLiveTemporalSimulation {
    static final double SIGNAL_PEAK_VOLTS = .1, SIGNAL_HZ = 100, SIGNAL_OHMS = 600;
    /** RMS volts across the output load that the customer can use; a healthy board gives about 0.2. */
    static final double AUDIBLE_RMS_VOLTS = .12;
    /** 200 steps to a cycle of the sensor, and 20 to one at the generator's 1 kHz. */
    static final double STEP_SECONDS = .00005;
    /** Long enough for both coupling capacitors to settle, then ten measured cycles. */
    private static final double SETTLE_SECONDS = .12, MEASURE_SECONDS = .1;

    private final SwitchElm sensor;
    private final ResistorElm load;
    private final GeneratedBoardOperationCatalog operations = new GeneratedBoardOperationCatalog();
    private final GeneratedCustomerRetestProfile retestProfile;

    SignalAmpFamilyState(SwitchElm sensor, ResistorElm load) {
        if (sensor == null || load == null)
            throw new IllegalArgumentException("Missing signal preamp bench part");
        this.sensor = sensor;
        this.load = load;
        retestProfile = new GeneratedCustomerRetestProfile(
            "SIGNAL_AMP_CUSTOMER_RETEST",
            "Connect the customer's sensor. Its signal should come out of J3.",
            "Board powered during the functional check.",
            "The customer's 100 mV, 100 Hz sensor.",
            "The output to the amplifier.",
            "Ten cycles of the signal.",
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

    /**
     * The coupling capacitors take tenths of a second to charge and drain. Without this the live
     * circuit would crawl through that over minutes.
     */
    public double getLiveSolverAdvanceSeconds() { return .005; }

    SwitchElm sensorForDeveloperVerification() { return sensor; }

    private void connectSensor(CirSim sim, boolean connected) {
        // A CircuitJS switch conducts in position 0.
        sensor.position = connected ? 0 : 1;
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

    /** AC volts RMS across the output load over the next ten cycles. */
    private double loadRmsVolts(CirSim sim) {
        if (sim == null) return 0;
        double start = sim.t, previous = sim.t, sum = 0, squares = 0;
        while (sim.t - start < MEASURE_SECONDS - STEP_SECONDS / 2) {
            sim.solverExecutor.advanceSteps(1);
            if (sim.t <= previous) throw new IllegalStateException("Preamp observation did not advance");
            double volts = load.volts[0] - load.volts[1];
            sum += volts * (sim.t - previous);
            squares += volts * volts * (sim.t - previous);
            previous = sim.t;
        }
        double seconds = previous - start, mean = sum / seconds;
        return Math.sqrt(Math.max(0, squares / seconds - mean * mean));
    }

    /** What the customer hears with their sensor connected; the sensor is unplugged again after. */
    double outputRmsVolts(CirSim sim) {
        if (sim != null) sim.beginObservationalValidation();
        try {
            connectSensor(sim, true);
            return loadRmsVolts(sim);
        } finally {
            try { connectSensor(sim, false); }
            finally { if (sim != null) sim.endObservationalValidation(); }
        }
    }

    public boolean sweepHealthy(CirSim sim, GeneratedBoardInstance instance) {
        return outputRmsVolts(sim) > AUDIBLE_RMS_VOLTS;
    }

    public boolean sweepShows(CirSim sim, GeneratedBoardInstance instance,
            GeneratedObservedBehavior behavior) {
        return behavior == GeneratedObservedBehavior.AMP_NO_OUTPUT && !sweepHealthy(sim, instance);
    }

    /** There is nothing to set: the bench has no sensor until the player brings a signal. */
    public void present(CirSim sim, GeneratedBoardInstance instance, GeneratedObservedBehavior behavior) { }

    public void requireOwnedBy(GeneratedBoardInstance instance) {
        if (!instance.getSimulationElements().contains(sensor) ||
                !instance.getSimulationElements().contains(load))
            throw new IllegalArgumentException("Fresh preamp state captures a foreign element");
    }

    public boolean isFaultedTargetInstalled(GeneratedBoardInstance instance, String componentId) {
        return GeneratedBoardFamilyPolicy.isFaultedTargetInstalled(instance, componentId);
    }

    public String getSessionInputSignature() {
        if (sensor.position != 1)
            throw new IllegalStateException("The customer's sensor was left connected");
        return "SENSOR_UNPLUGGED";
    }

    public boolean isInputOperationActive(String id) { return false; }

    public GeneratedBoardOperationCatalog getOperationCatalog() { return operations; }
    public GeneratedCustomerRetestProfile getCustomerRetestProfile() { return retestProfile; }
}
