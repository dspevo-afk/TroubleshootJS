package com.lushprojects.circuitjs1.client;

/**
 * X08: a small test voltage behind a known resistance. 40 mV turns no junction on and is
 * under the strictest discharge limit any board applies (0.05 V on relay boards), so a
 * test never leaves a capacitor that the meter would then refuse.
 */
final class CapacitanceMeasurementStimulus implements ActiveMeasurementStimulus {
    static final double TEST_VOLTAGE = .04;
    static final double INTERNAL_RESISTANCE = 1000;

    private final DCVoltageElm source;
    private final ResistorElm internalResistor, referenceResistor;
    private final GroundElm referenceGround;
    private final double volts;

    CapacitanceMeasurementStimulus(CirSim sim, CircuitPostMeasurementEndpoint red,
            CircuitPostMeasurementEndpoint black) {
        Point redPoint = red.getElement().getPost(red.getPostIndex());
        Point blackPoint = black.getElement().getPost(black.getPostIndex());
        /* Drive away from whatever charge is already there, so a second reading of the
         * same isolated capacitor moves it again. */
        double start = red.getElement().getPostVoltage(red.getPostIndex()) -
            black.getElement().getPostVoltage(black.getPostIndex());
        volts = start > 0 ? -TEST_VOLTAGE : TEST_VOLTAGE;
        Point midpoint = ResistanceMeasurementStimulus.findUnusedPoint(sim, redPoint, blackPoint);
        source = new DCVoltageElm(midpoint.x, midpoint.y);
        source.setPosition(midpoint.x, midpoint.y, redPoint.x, redPoint.y);
        source.maxVoltage = volts;
        internalResistor = new ResistorElm(blackPoint.x, blackPoint.y);
        internalResistor.setPosition(blackPoint.x, blackPoint.y, midpoint.x, midpoint.y);
        internalResistor.setResistance(INTERNAL_RESISTANCE);
        Point referencePoint = ResistanceMeasurementStimulus.findUnusedPoint(sim, midpoint,
            redPoint);
        referenceResistor = new ResistorElm(blackPoint.x, blackPoint.y);
        referenceResistor.setPosition(blackPoint.x, blackPoint.y, referencePoint.x,
            referencePoint.y);
        referenceResistor.setResistance(ResistanceMeasurementStimulus.REFERENCE_RESISTANCE);
        referenceGround = new GroundElm(referencePoint.x, referencePoint.y);
        referenceGround.setPosition(referencePoint.x, referencePoint.y, referencePoint.x,
            referencePoint.y + 32);
    }

    /** The signed voltage this test applies from black to red. */
    double getTestVolts() { return volts; }

    public void install(CirSim sim) {
        sim.elmList.add(source);
        sim.elmList.add(internalResistor);
        sim.elmList.add(referenceResistor);
        sim.elmList.add(referenceGround);
    }

    public void remove(CirSim sim) {
        sim.elmList.remove(source);
        sim.elmList.remove(internalResistor);
        sim.elmList.remove(referenceResistor);
        sim.elmList.remove(referenceGround);
    }

    public CircuitElm[] getTemporaryElements() {
        return new CircuitElm[] { source, internalResistor, referenceResistor, referenceGround };
    }
}
