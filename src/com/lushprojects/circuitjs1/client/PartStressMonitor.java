package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * Owns electrical stress damage to the physical parts of one board, other than the resistor
 * and fuse damage their own owners already keep. Each accepted solver step is measured
 * against the part's envelope; excess stress accumulates in simulation time and a part that
 * reaches the limit fails in the real graph. The failure belongs to that physical part, so
 * it follows the part out of the board and only a different part is healthy.
 */
final class PartStressMonitor {
    /** Forward current, continuous. */
    static final double LED_AMPS = .05, DIODE_AMPS = 1;
    static final double ZENER_WATTS = .5;
    static final double BJT_COLLECTOR_AMPS = .6, BJT_BASE_AMPS = .1, BJT_WATTS = .625;
    static final double MOSFET_DRAIN_AMPS = .8, MOSFET_WATTS = 1;
    /** Volts a polarized capacitor survives backwards. */
    static final double REVERSE_CAPACITOR_VOLTS = 1.5;
    /** Share of its nominal voltage a relay coil survives continuously. */
    static final double COIL_OVERVOLTAGE = 1.5;
    /** Resistance of a part that failed shorted, and of one that failed open. */
    static final double SHORT_OHMS = .1, OPEN_OHMS = 1e9;
    private static final double FAILURE_DAMAGE = 1;
    /** Board time run per drawn frame while a part is over its limit. */
    static final double STRAIN_STEP_SECONDS = .002;

    static final int DIODE = 0, LED = 1, ZENER = 2, BJT = 3, MOSFET = 4, CAPACITOR = 5,
        COIL = 6;

    /** One failure mechanism of one backing element of one physical part. */
    static final class Wear {
        final PhysicalPart<?> part;
        final CircuitElm element;
        final String key;
        final int kind;
        double damage, peakRatio;
        boolean failed, applied;

        private Wear(PhysicalPart<?> part, CircuitElm element, String key, int kind) {
            this.part = part;
            this.element = element;
            this.key = key;
            this.kind = kind;
        }
    }

    private final PhysicalBoardRuntime runtime;
    private final Vector<Wear> wear = new Vector<Wear>();
    private int scannedParts;
    private boolean pending, straining;

    PartStressMonitor(PhysicalBoardRuntime runtime) { this.runtime = runtime; }

    /** Every mechanism of every part, including removed originals and loose purchases. */
    Vector<Wear> wear() {
        int count = runtime.getPartCount();
        // The inventory only grows, or loses a purchase that failed to complete.
        if (count < scannedParts) { wear.clear(); scannedParts = 0; }
        while (scannedParts < count) scan(runtime.getPart(runtime.getPartId(scannedParts++)));
        return wear;
    }

    private void scan(PhysicalPart<?> part) {
        int index = 0;
        for (CircuitElm element : part.getElectricalBacking().getCircuitElements()) {
            String key = part.getId() + "/" + index++;
            if (element instanceof LEDElm) add(part, element, key, LED);
            else if (element instanceof ZenerElm) add(part, element, key, ZENER);
            else if (element instanceof DiodeElm) add(part, element, key, DIODE);
            else if (element instanceof TransistorElm) add(part, element, key, BJT);
            else if (element instanceof MosfetElm) add(part, element, key, MOSFET);
            else if (element instanceof CapacitorElm) add(part, element, key, CAPACITOR);
            else if (element instanceof ServiceRelayElm) add(part, element, key, COIL);
        }
    }

    private void add(PhysicalPart<?> part, CircuitElm element, String key, int kind) {
        wear.add(new Wear(part, element, key, kind));
    }

    /** Called once per accepted solver step of the board's own graph. */
    void acceptStep(double seconds) {
        straining = false;
        for (Wear item : wear()) {
            if (item.failed) continue;
            double ratio = ratio(item);
            // Also rejects a part whose values are not finite.
            if (!(ratio > 1) || Double.isInfinite(ratio)) {
                if (ratio > item.peakRatio && !Double.isInfinite(ratio)) item.peakRatio = ratio;
                continue;
            }
            if (ratio > item.peakRatio) item.peakRatio = ratio;
            straining = true;
            double excess = ratio - 1;
            // A coil heats far more slowly than a semiconductor junction.
            item.damage += excess * excess * (item.kind == COIL ? .5 : 1) * seconds;
            if (item.damage >= FAILURE_DAMAGE) {
                item.failed = true;
                pending = true;
            }
        }
    }

    /** How hard the part is being driven, as a share of what it survives continuously. */
    private static double ratio(Wear item) {
        CircuitElm element = item.element;
        switch (item.kind) {
        case LED: return element.getCurrent() / LED_AMPS;
        case DIODE: return element.getCurrent() / DIODE_AMPS;
        case ZENER: return Math.abs(element.getVoltageDiff() * element.getCurrent()) / ZENER_WATTS;
        case BJT: {
            TransistorElm transistor = (TransistorElm) element;
            double base = transistor.volts[0];
            double power = Math.abs((transistor.volts[1] - transistor.volts[2]) * transistor.ic +
                (base - transistor.volts[2]) * transistor.ib);
            return Math.max(power / BJT_WATTS, Math.max(Math.abs(transistor.ic) / BJT_COLLECTOR_AMPS,
                Math.abs(transistor.ib) / BJT_BASE_AMPS));
        }
        case MOSFET: {
            MosfetElm mosfet = (MosfetElm) element;
            return Math.max(Math.abs(mosfet.getVoltageDiff() * mosfet.getCurrent()) / MOSFET_WATTS,
                Math.abs(mosfet.getCurrent()) / MOSFET_DRAIN_AMPS);
        }
        case CAPACITOR: return capacitorRatio(item.part, (CapacitorElm) element);
        default: {
            ServiceRelayElm relay = (ServiceRelayElm) element;
            double nominal = relay.coilR == 125 ? 5 : relay.coilR == 720 ? 12 : 0;
            return nominal == 0 ? 0 : relay.coilVolts() / (nominal * COIL_OVERVOLTAGE);
        }
        }
    }

    private static double capacitorRatio(PhysicalPart<?> part, CapacitorElm capacitor) {
        if (!(part.getSpecification() instanceof CapacitorSpecification)) return 0;
        CapacitorSpecification specification = (CapacitorSpecification) part.getSpecification();
        double volts = capacitor.getVoltageDiff();
        if (specification.isPolarized() && volts < 0) return -volts / REVERSE_CAPACITOR_VOLTS;
        return Math.abs(volts) / specification.getRatedVoltage();
    }

    /**
     * Whether a part was over its limit at the last step. A steady board is otherwise drawn
     * with very little simulated time passing, so an overload would take minutes to matter.
     */
    boolean isStraining() { return straining; }

    /** Damage so far to each mechanism, taken before a sample of running time. */
    double[] damageNow() {
        Vector<Wear> items = wear();
        double[] result = new double[items.size()];
        for (int i = 0; i < result.length; i++) result[i] = items.get(i).damage;
        return result;
    }

    /** Stretches the damage done during a sample over a longer time in service. */
    void serve(double[] before, double times) {
        for (int i = 0; i < before.length; i++) {
            Wear item = wear.get(i);
            double done = item.damage - before[i];
            if (item.failed || !(done > 0)) continue;
            item.damage = before[i] + done * times;
            if (item.damage >= FAILURE_DAMAGE) {
                item.failed = true;
                pending = true;
            }
        }
    }

    /** Makes new failures part of the graph. Called only between solver operations. */
    void commit(CirSim sim) {
        if (!pending) return;
        pending = false;
        for (Wear item : wear) apply(item);
        sim.needAnalyze();
    }

    private static void apply(Wear item) {
        item.applied = item.failed;
        if (item.kind == LED) ((LEDElm) item.element).burnedOpen = item.failed;
        else if (item.kind == COIL) ((ServiceRelayElm) item.element).coilBurned = item.failed;
    }

    /** Parts that failed shorted conduct across their own pins, installed or loose. */
    void stampFailures(CirSim sim) {
        for (Wear item : wear) {
            if (!item.applied || item.kind == LED || item.kind == COIL ||
                    !sim.elmList.contains(item.element)) continue;
            int[] nodes = item.element.nodes;
            // Collector to emitter, or drain to source; otherwise straight across.
            if (item.kind == BJT || item.kind == MOSFET)
                sim.stampResistor(nodes[1], nodes[2], SHORT_OHMS);
            else sim.stampResistor(nodes[0], nodes[1], SHORT_OHMS);
        }
    }

    Wear find(String key) {
        for (Wear item : wear())
            if (item.key.equals(key)) return item;
        return null;
    }

    /** Saved damage is restored exactly; a part that had failed stays failed. */
    static void requireState(double damage, boolean failed) {
        if (!LowVoltageSourceModel.finite(damage) || damage < 0 ||
                failed != (damage >= FAILURE_DAMAGE))
            throw new IllegalArgumentException("Part damage disagrees with its failure state");
    }

    void restore(Wear item, double damage, boolean failed) {
        requireState(damage, failed);
        item.damage = damage;
        item.failed = failed;
        apply(item);
    }
}
