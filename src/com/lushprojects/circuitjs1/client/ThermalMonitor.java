package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/**
 * X03: surface temperature of the parts of one board, derived from the power CircuitJS
 * solves in each one.
 *
 * <p>The model is a single thermal mass per part. It settles at
 * {@code AMBIENT + kelvinPerWatt * meanPower} and moves toward that with its time constant,
 * the same way whether it is warming or cooling. The values are typical free-air figures
 * for the kind of part, not a model of a particular package: parts do not warm each other,
 * and the board and airflow are ignored. Temperature is an observation only. It never
 * damages a part (X02 owns damage) and never changes the circuit.</p>
 */
final class ThermalMonitor {
    static final double AMBIENT_CELSIUS = 25;
    /**
     * Reading every part on every solver step would slow the solver, and heat moves over
     * seconds. A prime stride does not stay in step with a periodic drive.
     */
    private static final int SAMPLE_STEPS = 31;
    private int unsampledSteps;
    private double unsampledSeconds;

    /** How one kind of part sheds heat. */
    private static final class Mass {
        final double kelvinPerWatt, seconds;
        Mass(double kelvinPerWatt, double seconds) {
            this.kelvinPerWatt = kelvinPerWatt;
            this.seconds = seconds;
        }
    }

    private static final Mass SMALL_RESISTOR = new Mass(200, 12), POWER_RESISTOR = new Mass(50, 20),
        LED = new Mass(300, 8), DIODE = new Mass(100, 10), TRANSISTOR = new Mass(200, 10),
        MOSFET = new Mass(60, 15), ELECTROLYTIC = new Mass(60, 20), CERAMIC = new Mass(150, 6),
        RELAY = new Mass(60, 60);

    private static final class Part {
        final PhysicalPart<?> part;
        final Mass mass;
        final Vector<CircuitElm> elements;
        double joules, seconds, watts, rise;

        Part(PhysicalPart<?> part, Mass mass, Vector<CircuitElm> elements) {
            this.part = part;
            this.mass = mass;
            this.elements = elements;
        }
    }

    private final PhysicalBoardRuntime runtime;
    private final Vector<Part> parts = new Vector<Part>();
    private final HashMap<String, Part> byId = new HashMap<String, Part>();
    private int scannedParts;

    ThermalMonitor(PhysicalBoardRuntime runtime) { this.runtime = runtime; }

    private void scan() {
        int count = runtime.getPartCount();
        // The inventory only grows, or loses a purchase that failed to complete.
        if (count < scannedParts) { parts.clear(); byId.clear(); scannedParts = 0; }
        while (scannedParts < count) {
            PhysicalPart<?> part = runtime.getPart(runtime.getPartId(scannedParts++));
            Vector<CircuitElm> elements = elements(part);
            Mass mass = mass(part, elements);
            if (mass == null) continue;
            Part entry = new Part(part, mass, elements);
            parts.add(entry);
            byId.put(part.getId(), entry);
        }
    }

    /** The part's own elements and any element its fault adds inside it, such as a leak. */
    private static Vector<CircuitElm> elements(PhysicalPart<?> part) {
        Vector<CircuitElm> result = new Vector<CircuitElm>(
            part.getElectricalBacking().getCircuitElements());
        GeneratedFaultBinding fault =
            part instanceof PhysicalCapacitorPart ? ((PhysicalCapacitorPart) part).getFaultBinding() :
            part instanceof PhysicalDiodePart ? ((PhysicalDiodePart) part).getFaultBinding() :
            part instanceof PhysicalResistorPart ? ((PhysicalResistorPart) part).getFaultBinding() :
            part instanceof PhysicalLedPart ? ((PhysicalLedPart) part).getFaultBinding() :
            part instanceof PhysicalNpnPart ? ((PhysicalNpnPart) part).getFaultBinding() :
            part instanceof PhysicalNmosPart ? ((PhysicalNmosPart) part).getFaultBinding() : null;
        if (fault != null)
            for (CircuitElm element : fault.getPrivateSimulationElements())
                if (element instanceof ResistorElm && !result.contains(element)) result.add(element);
        return result;
    }

    /** Null for parts whose dissipation is not solved: chips, connectors, transformers. */
    private static Mass mass(PhysicalPart<?> part, Vector<CircuitElm> elements) {
        if (part.getSpecification() instanceof CapacitorSpecification)
            return ((CapacitorSpecification) part.getSpecification()).isPolarized() ?
                ELECTROLYTIC : CERAMIC;
        for (CircuitElm element : elements) {
            if (element instanceof LEDElm) return LED;
            if (element instanceof DiodeElm) return DIODE;
            if (element instanceof TransistorElm) return TRANSISTOR;
            if (element instanceof MosfetElm) return MOSFET;
            if (element instanceof ServiceRelayElm) return RELAY;
        }
        if (part instanceof PhysicalResistorPart)
            return ((PhysicalResistorPart) part).getRatedWattage() >= 1 ?
                POWER_RESISTOR : SMALL_RESISTOR;
        if (part.getSpecification() instanceof ResistorNameplate)
            return ((ResistorNameplate) part.getSpecification()).getRatedWattage() >= 1 ?
                POWER_RESISTOR : SMALL_RESISTOR;
        return null;
    }

    /** Watts leaving the part as heat in the solved state the elements now hold. */
    private static double watts(Vector<CircuitElm> elements) {
        double total = 0;
        for (CircuitElm element : elements) {
            double value = 0;
            if (element instanceof ResistorElm || element instanceof DiodeElm)
                value = element.getVoltageDiff() * element.getCurrent();
            else if (element instanceof TransistorElm) {
                TransistorElm transistor = (TransistorElm) element;
                value = (transistor.volts[1] - transistor.volts[2]) * transistor.ic +
                    (transistor.volts[0] - transistor.volts[2]) * transistor.ib;
            } else if (element instanceof MosfetElm)
                value = element.getVoltageDiff() * element.getCurrent();
            else if (element instanceof ServiceRelayElm) {
                ServiceRelayElm relay = (ServiceRelayElm) element;
                if (!relay.isCoilDropped()) value = relay.coilVolts() * relay.coilVolts() / relay.coilR;
            }
            total += Math.abs(value);
        }
        return Double.isNaN(total) || Double.isInfinite(total) ? 0 : total;
    }

    /** Called once per accepted solver step, so a switching load is averaged over its cycle. */
    void acceptStep(double seconds) {
        unsampledSeconds += seconds;
        if (++unsampledSteps < SAMPLE_STEPS) return;
        scan();
        for (Part entry : parts) {
            entry.joules += watts(entry.elements) * unsampledSeconds;
            entry.seconds += unsampledSeconds;
        }
        unsampledSteps = 0;
        unsampledSeconds = 0;
    }

    /**
     * Lets {@code elapsedSeconds} of bench time pass. Heating uses the mean power solved
     * since the last call; an unpowered board only cools.
     */
    void advance(double elapsedSeconds, boolean unpowered) {
        scan();
        if (!(elapsedSeconds > 0) || Double.isInfinite(elapsedSeconds)) return;
        for (Part entry : parts) {
            if (entry.seconds > 0) entry.watts = entry.joules / entry.seconds;
            entry.joules = entry.seconds = 0;
            // A part out of the board has no supply, whatever its elements last solved.
            double power = unpowered || !entry.part.isInstalled() ? 0 : entry.watts;
            double settled = entry.mass.kelvinPerWatt * power;
            entry.rise += (settled - entry.rise) * (1 - Math.exp(-elapsedSeconds / entry.mass.seconds));
        }
    }

    /** Surface temperature now, or NaN for a part this model does not cover. */
    double celsius(String partId) {
        scan();
        Part entry = byId.get(partId);
        return entry == null ? Double.NaN : AMBIENT_CELSIUS + entry.rise;
    }

    /**
     * Temperature the part would reach if the present solved state held, or NaN if the part
     * is not modelled. The solvability proof uses it instead of waiting out the warm-up.
     */
    double settledCelsius(String partId) {
        scan();
        Part entry = byId.get(partId);
        if (entry == null) return Double.NaN;
        double power = entry.part.isInstalled() ? watts(entry.elements) : 0;
        return AMBIENT_CELSIUS + entry.mass.kelvinPerWatt * power;
    }
}
