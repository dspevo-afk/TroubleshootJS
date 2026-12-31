package com.lushprojects.circuitjs1.client;

class CircuitMeasurementAdapter implements CircuitMeasurementBoundary {
    private final CirSim sim;
    private final BoardPowerController boardPowerController;

    CircuitMeasurementAdapter(CirSim sim) {
        if (sim == null)
            throw new IllegalArgumentException("Missing CircuitJS simulation");
        this.sim = sim;
        boardPowerController = sim.getBoardPowerController();
    }

    public double measureDcVoltage(ProbeTarget redProbe, ProbeTarget blackProbe) {
        VoltageMeasurementResult result = measureDcVoltageResult(redProbe, blackProbe);
        return result.isNumeric() ? result.getValue() : Double.NaN;
    }

    public VoltageMeasurementResult measureDcVoltageResult(ProbeTarget redProbe,
            ProbeTarget blackProbe) {
        CircuitPostMeasurementEndpoint[] endpoints = endpoints(redProbe, blackProbe);
        return endpoints == null ? VoltageMeasurementResult.unavailable(null) :
            sim.measureDcVoltageResult(endpoints[0], endpoints[1]);
    }

    public VoltageMeasurementResult measureAcVoltage(ProbeTarget redProbe,
            ProbeTarget blackProbe) {
        CircuitPostMeasurementEndpoint[] endpoints = endpoints(redProbe, blackProbe);
        return endpoints == null ? VoltageMeasurementResult.unavailable(null) :
            sim.measureAcVoltage(endpoints[0], endpoints[1]);
    }

    public MeasurementReferencePolicy.Result assessDifferentialReference(ProbeTarget redProbe,
            ProbeTarget blackProbe) {
        CircuitPostMeasurementEndpoint[] endpoints = endpoints(redProbe, blackProbe);
        return endpoints == null ? new MeasurementReferencePolicy.Result(
            MeasurementReferencePolicy.Decision.UNPROVEN, "INVALID_PROBES") :
            sim.assessMeasurementReference(endpoints[0], endpoints[1]);
    }

    public SolverTimeObservationService.Subscription observeDifferentialVoltage(
            ProbeTarget redProbe, ProbeTarget blackProbe) {
        CircuitPostMeasurementEndpoint[] endpoints = endpoints(redProbe, blackProbe);
        return endpoints == null ? null : sim.observeDifferentialVoltage(endpoints[0], endpoints[1]);
    }

    public void stopObservingDifferentialVoltage(
            SolverTimeObservationService.Subscription samples) {
        sim.stopObservingDifferentialVoltage(samples);
    }

    public ActiveMeasurementReadiness getActiveMeasurementReadiness(ProbeTarget redProbe,
            ProbeTarget blackProbe) {
        return getActiveMeasurementReadiness(redProbe, blackProbe, null);
    }

    public ActiveMeasurementReadiness getActiveMeasurementReadiness(ProbeTarget redProbe,
            ProbeTarget blackProbe, InstrumentMode mode) {
        CircuitPostMeasurementEndpoint[] endpoints = endpoints(redProbe, blackProbe);
        if (endpoints == null)
            return ActiveMeasurementReadiness.POWER_OFF;
        if (!boardPowerController.isElectricallyUnpowered())
            return ActiveMeasurementReadiness.POWER_OFF;
        return sim.getActiveMeasurementReadiness(endpoints[0], endpoints[1], mode);
    }

    public boolean isActiveMeasurementAllowed(ProbeTarget redProbe, ProbeTarget blackProbe) {
        return getActiveMeasurementReadiness(redProbe, blackProbe).isReady();
    }

    public boolean isActiveMeasurementAllowed(ProbeTarget redProbe, ProbeTarget blackProbe,
            InstrumentMode mode) {
        return getActiveMeasurementReadiness(redProbe, blackProbe, mode).isReady();
    }

    public double measureResistance(ProbeTarget redProbe, ProbeTarget blackProbe) {
        return measureResistance(redProbe, blackProbe, null);
    }

    public double measureResistance(ProbeTarget redProbe, ProbeTarget blackProbe,
            InstrumentMode mode) {
        if (!isActiveMeasurementAllowed(redProbe, blackProbe, mode))
            return Double.NaN;
        ActiveMeasurementSession session = new ActiveMeasurementSession(sim, redProbe, blackProbe);
        try {
            if (!session.hasValidTargets())
                return Double.NaN;
            if (!(session.getRedEndpoint() instanceof CircuitPostMeasurementEndpoint) ||
                    !(session.getBlackEndpoint() instanceof CircuitPostMeasurementEndpoint))
                return Double.NaN;
            double reading = sim.measureResistance(
                (CircuitPostMeasurementEndpoint) session.getRedEndpoint(),
                (CircuitPostMeasurementEndpoint) session.getBlackEndpoint(), mode);
            // Admission belongs before injection. Residual energy after a clean
            // transaction blocks the next test; it does not erase this sample.
            return session.hasValidTargets() && !sim.activeMeasurementOverlay &&
                sim.stopMessage == null && sim.isGeneratedRuntimeSettled() ? reading : Double.NaN;
        } finally {
            session.close();
        }
    }

    public CapacitanceReading measureCapacitance(ProbeTarget redProbe, ProbeTarget blackProbe,
            InstrumentMode mode) {
        if (!isActiveMeasurementAllowed(redProbe, blackProbe, mode))
            return null;
        ActiveMeasurementSession session = new ActiveMeasurementSession(sim, redProbe, blackProbe);
        try {
            if (!session.hasValidTargets() ||
                    !(session.getRedEndpoint() instanceof CircuitPostMeasurementEndpoint) ||
                    !(session.getBlackEndpoint() instanceof CircuitPostMeasurementEndpoint))
                return null;
            CapacitanceReading reading = sim.measureCapacitance(
                (CircuitPostMeasurementEndpoint) session.getRedEndpoint(),
                (CircuitPostMeasurementEndpoint) session.getBlackEndpoint(), mode);
            return session.hasValidTargets() && !sim.activeMeasurementOverlay &&
                sim.stopMessage == null && sim.isGeneratedRuntimeSettled() ? reading : null;
        } finally {
            session.close();
        }
    }

    public DiodeMeasurementResult measureDiode(ProbeTarget redProbe, ProbeTarget blackProbe) {
        return measureDiode(redProbe, blackProbe, new InstrumentMode("DIODE"));
    }

    public DiodeMeasurementResult measureDiode(ProbeTarget redProbe, ProbeTarget blackProbe,
            InstrumentMode mode) {
        if (!isActiveMeasurementAllowed(redProbe, blackProbe, mode))
            return null;
        ActiveMeasurementSession session = new ActiveMeasurementSession(sim, redProbe, blackProbe);
        try {
            if (!session.hasValidTargets() ||
                    !(session.getRedEndpoint() instanceof CircuitPostMeasurementEndpoint) ||
                    !(session.getBlackEndpoint() instanceof CircuitPostMeasurementEndpoint))
                return null;
            return sim.measureDiode((CircuitPostMeasurementEndpoint) session.getRedEndpoint(),
                (CircuitPostMeasurementEndpoint) session.getBlackEndpoint(), mode);
        } finally {
            session.close();
        }
    }

    private CircuitPostMeasurementEndpoint[] endpoints(ProbeTarget redProbe, ProbeTarget blackProbe) {
        if (redProbe == null || blackProbe == null || !redProbe.isValid() || !blackProbe.isValid())
            return null;
        CircuitMeasurementEndpoint red = redProbe.getMeasurementEndpoint();
        CircuitMeasurementEndpoint black = blackProbe.getMeasurementEndpoint();
        if (!(red instanceof CircuitPostMeasurementEndpoint) ||
                !(black instanceof CircuitPostMeasurementEndpoint))
            return null;
        return new CircuitPostMeasurementEndpoint[] { (CircuitPostMeasurementEndpoint) red,
            (CircuitPostMeasurementEndpoint) black };
    }
}
