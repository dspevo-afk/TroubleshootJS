package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * CircuitJS-backed implementation of one generated fault.  The effect owns
 * only private simulation infrastructure and never owns board identity.
 */
interface GeneratedFaultEffect {
    void setApplied(boolean applied);
    boolean isApplied();
    CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal);
    Vector<CircuitElm> getPrivateSimulationElements();
    CircuitElm getValueMutationTarget();
}

/** The defect lives in the chip itself, so it leaves the board with the removed part. */
class ChipOutputOpenFaultEffect implements GeneratedFaultEffect {
    private final PoweredDualChipElm chip;
    private final int unit;

    ChipOutputOpenFaultEffect(PoweredDualChipElm chip, int unit) {
        if (chip == null || unit < 0 || unit >= chip.getKind().outputCount())
            throw new IllegalArgumentException("Missing chip output fault target");
        this.chip = chip;
        this.unit = unit;
    }

    public void setApplied(boolean applied) { chip.setOutputDead(unit, applied); }

    public boolean isApplied() { return chip.isOutputDead(unit); }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement != chip || terminal < 0 || terminal >= chip.getPostCount())
            throw new IllegalArgumentException("Invalid faulted component terminal");
        return new CircuitPostMeasurementEndpoint(chip, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() { return new Vector<CircuitElm>(); }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** The defect lives in the display, so it leaves the board with the removed part. */
class DisplayBondOpenFaultEffect implements GeneratedFaultEffect {
    private final SevenSegmentElm display;
    private final int bond;

    DisplayBondOpenFaultEffect(SevenSegmentElm display, int bond) {
        if (display == null || bond < 0 || bond > SevenSegmentElm.COMMON)
            throw new IllegalArgumentException("Missing display bond fault target");
        this.display = display;
        this.bond = bond;
    }

    public void setApplied(boolean applied) { display.setDead(bond, applied); }

    public boolean isApplied() { return display.isDead(bond); }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement != display || terminal < 0 || terminal >= display.getPostCount())
            throw new IllegalArgumentException("Invalid faulted component terminal");
        return new CircuitPostMeasurementEndpoint(display, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() { return new Vector<CircuitElm>(); }
    public CircuitElm getValueMutationTarget() { return null; }
}

/** The defect lives in the chip, so it leaves the board with the removed part. */
class ServiceChipFaultEffect implements GeneratedFaultEffect {
    private final ServiceChipElm chip;
    private final int mode;

    ServiceChipFaultEffect(ServiceChipElm chip, int mode) {
        if (chip == null || mode < 0 || mode >= chip.failureModes())
            throw new IllegalArgumentException("Missing chip failure target");
        this.chip = chip;
        this.mode = mode;
    }

    public void setApplied(boolean applied) { chip.setFailed(mode, applied); }

    public boolean isApplied() { return chip.isFailed(mode); }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement != chip || terminal < 0 || terminal >= chip.getPostCount())
            throw new IllegalArgumentException("Invalid faulted component terminal");
        return new CircuitPostMeasurementEndpoint(chip, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() { return new Vector<CircuitElm>(); }
    public CircuitElm getValueMutationTarget() { return null; }
}

class SwitchOpenFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm switchElement;

    SwitchOpenFaultEffect(SwitchElm switchElement) {
        if (switchElement == null)
            throw new IllegalArgumentException("Missing fault switch");
        this.switchElement = switchElement;
    }

    public void setApplied(boolean applied) {
        boolean open = switchElement.position == 1;
        if (open != applied)
            switchElement.toggle();
    }

    public boolean isApplied() { return switchElement.position == 1; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement == null || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Invalid faulted component terminal");
        if (terminal == 0)
            return new CircuitPostMeasurementEndpoint(backingElement, 0);
        return new CircuitPostMeasurementEndpoint(switchElement, 1);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(switchElement);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** Internal open of a two-terminal LED, exposing both package leads. */
class LedOpenFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm switchElement;

    LedOpenFaultEffect(SwitchElm switchElement) {
        if (switchElement == null)
            throw new IllegalArgumentException("Missing LED open switch");
        this.switchElement = switchElement;
    }

    public void setApplied(boolean applied) {
        boolean open = switchElement.position == 1;
        if (open != applied)
            switchElement.toggle();
    }

    public boolean isApplied() { return switchElement.position == 1; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (!(backingElement instanceof LEDElm) || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Invalid LED terminal");
        return terminal == 0 ? new CircuitPostMeasurementEndpoint(switchElement, 0) :
            new CircuitPostMeasurementEndpoint(backingElement, 1);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(switchElement);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** A lead-open capacitor fault exposes the board-side positive lead, not a fake meter value. */
class CapacitorPositiveLeadOpenFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm switchElement;

    CapacitorPositiveLeadOpenFaultEffect(SwitchElm switchElement) {
        if (switchElement == null)
            throw new IllegalArgumentException("Missing capacitor open switch");
        this.switchElement = switchElement;
    }

    public void setApplied(boolean applied) {
        boolean open = switchElement.position == 1;
        if (open != applied)
            switchElement.toggle();
    }

    public boolean isApplied() { return switchElement.position == 1; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement == null || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Invalid open capacitor terminal");
        return terminal == 0 ? new CircuitPostMeasurementEndpoint(switchElement, 0) :
            new CircuitPostMeasurementEndpoint(backingElement, 1);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(switchElement);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/**
 * A shorted capacitor keeps its board-facing positive lead distinct from the
 * capacitor body.  The private bypass is therefore part of the original
 * physical part, rather than a board-level shortcut that a later replacement
 * could accidentally inherit.
 */
class CapacitorShortFaultEffect implements GeneratedFaultEffect {
    private static final double OPEN_SHUNT_RESISTANCE_OHMS = 1e12;
    private static final double SHORT_SHUNT_RESISTANCE_OHMS = .1;
    private final ResistorElm bypassResistor;
    private final SwitchElm positiveLeadSwitch;
    private boolean applied;

    CapacitorShortFaultEffect(ResistorElm bypassResistor, SwitchElm positiveLeadSwitch) {
        if (bypassResistor == null || positiveLeadSwitch == null)
            throw new IllegalArgumentException("Missing capacitor short infrastructure");
        this.bypassResistor = bypassResistor;
        this.positiveLeadSwitch = positiveLeadSwitch;
        setApplied(false);
    }

    public void setApplied(boolean applied) {
        bypassResistor.setResistance(applied ? SHORT_SHUNT_RESISTANCE_OHMS :
            OPEN_SHUNT_RESISTANCE_OHMS);
        this.applied = applied;
    }

    public boolean isApplied() { return applied; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement == null || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Invalid shorted capacitor terminal");
        return terminal == 0 ? new CircuitPostMeasurementEndpoint(positiveLeadSwitch, 0) :
            new CircuitPostMeasurementEndpoint(backingElement, 1);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(bypassResistor);
        result.add(positiveLeadSwitch);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

class ResistorIncorrectValueFaultEffect implements GeneratedFaultEffect {
    private final ResistorElm resistor;
    private final double healthyValue;
    private final double effectiveValue;
    private boolean applied;

    ResistorIncorrectValueFaultEffect(ResistorElm resistor, double healthyValue,
            double effectiveValue) {
        if (resistor == null || healthyValue <= 0 || effectiveValue <= 0 ||
                Double.isNaN(healthyValue) || Double.isInfinite(healthyValue) ||
                Double.isNaN(effectiveValue) || Double.isInfinite(effectiveValue) ||
                Math.abs(effectiveValue - healthyValue) <= Math.max(1e-9,
                    Math.abs(healthyValue) * 1e-9))
            throw new IllegalArgumentException("Invalid resistor fault value");
        this.resistor = resistor;
        this.healthyValue = healthyValue;
        this.effectiveValue = effectiveValue;
    }

    public void setApplied(boolean applied) {
        if (this.applied == applied)
            return;
        resistor.setResistance(applied ? effectiveValue : healthyValue);
        this.applied = applied;
    }

    public boolean isApplied() { return applied; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement != resistor || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Resistor fault backing mismatch");
        return new CircuitPostMeasurementEndpoint(resistor, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        return new Vector<CircuitElm>();
    }

    public CircuitElm getValueMutationTarget() { return resistor; }
}

/** X08: the value moves with the physical part, so replacing it is the repair. */
class CapacitorValueFaultEffect implements GeneratedFaultEffect {
    private final CapacitorElm capacitor;
    private final double healthyFarads, faultFarads;
    private boolean applied;

    CapacitorValueFaultEffect(CapacitorElm capacitor, double healthyFarads, double faultFarads) {
        if (capacitor == null || !(healthyFarads > 0) || !(faultFarads > 0) ||
                !(faultFarads < healthyFarads))
            throw new IllegalArgumentException("Invalid capacitor fault value");
        this.capacitor = capacitor;
        this.healthyFarads = healthyFarads;
        this.faultFarads = faultFarads;
    }

    public void setApplied(boolean applied) {
        if (this.applied == applied)
            return;
        capacitor.setCapacitance(applied ? faultFarads : healthyFarads);
        this.applied = applied;
    }

    public boolean isApplied() { return applied; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement != capacitor || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Capacitor fault backing mismatch");
        return new CircuitPostMeasurementEndpoint(capacitor, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        return new Vector<CircuitElm>();
    }

    public CircuitElm getValueMutationTarget() { return capacitor; }
}

class SwitchParallelShortFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm bypassSwitch;

    SwitchParallelShortFaultEffect(SwitchElm bypassSwitch) {
        if (bypassSwitch == null)
            throw new IllegalArgumentException("Missing short fault bypass");
        this.bypassSwitch = bypassSwitch;
        setApplied(false);
    }

    public void setApplied(boolean applied) {
        boolean closed = bypassSwitch.position == 0;
        if (closed != applied)
            bypassSwitch.toggle();
    }

    public boolean isApplied() { return bypassSwitch.position == 0; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement == null || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Invalid shorted component terminal");
        return new CircuitPostMeasurementEndpoint(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(bypassSwitch);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** A short inside a two-lead part, as a resistance across it that falls to nearly nothing. */
class ResistiveShortFaultEffect implements GeneratedFaultEffect {
    static final double SOUND_OHMS = 1e12;
    private static final double SHORTED_OHMS = .1;
    private final ResistorElm bridge;
    private final double faultOhms;
    private boolean applied;

    ResistiveShortFaultEffect(ResistorElm bridge) { this(bridge, SHORTED_OHMS); }

    /** A leak is the same defect with enough resistance left to drop volts and get warm. */
    ResistiveShortFaultEffect(ResistorElm bridge, double faultOhms) {
        if (bridge == null || !(faultOhms > 0) || !(faultOhms < SOUND_OHMS))
            throw new IllegalArgumentException("Missing short bridge");
        this.bridge = bridge;
        this.faultOhms = faultOhms;
        setApplied(false);
    }

    public void setApplied(boolean applied) {
        bridge.setResistance(applied ? faultOhms : SOUND_OHMS);
        this.applied = applied;
    }

    public boolean isApplied() { return applied; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (backingElement == null || terminal < 0 || terminal > 1)
            throw new IllegalArgumentException("Invalid shorted component terminal");
        return new CircuitPostMeasurementEndpoint(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(bridge);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/**
 * X04: one part burned open because another leaks. The burned part is the fault the job is
 * about; the leak that caused it rides along on its own part and leaves with that part, so
 * replacing only the casualty restores the board for a while.
 */
class CascadeFaultEffect implements GeneratedFaultEffect {
    private final GeneratedFaultEffect casualty;
    private final GeneratedFaultBinding cause;

    CascadeFaultEffect(SwitchElm casualtySwitch, GeneratedFaultBinding cause) {
        if (cause == null) throw new IllegalArgumentException("Missing underlying fault");
        this.casualty = new SwitchOpenFaultEffect(casualtySwitch);
        this.cause = cause;
    }

    public void setApplied(boolean applied) {
        casualty.setApplied(applied);
        cause.setApplied(applied);
    }

    public boolean isApplied() { return casualty.isApplied(); }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        return casualty.getPublicTerminal(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        return casualty.getPrivateSimulationElements();
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** Collector series-open equivalent owned by the original three-terminal part. */
class TransistorCollectorOpenFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm switchElement;

    TransistorCollectorOpenFaultEffect(SwitchElm switchElement) {
        if (switchElement == null)
            throw new IllegalArgumentException("Missing transistor collector-open switch");
        this.switchElement = switchElement;
    }

    public void setApplied(boolean applied) {
        boolean open = switchElement.position == 1;
        if (open != applied)
            switchElement.toggle();
    }

    public boolean isApplied() { return switchElement.position == 1; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (!(backingElement instanceof TransistorElm) || terminal < 0 || terminal > 2)
            throw new IllegalArgumentException("Invalid transistor terminal");
        return terminal == 1 ? new CircuitPostMeasurementEndpoint(switchElement, 1) :
            new CircuitPostMeasurementEndpoint(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(switchElement);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** Low-ohm collector/emitter shunt owned by the original transistor body. */
class TransistorCeShortFaultEffect implements GeneratedFaultEffect {
    private static final double OPEN_SHUNT_RESISTANCE_OHMS = 1e12;
    private static final double SHORT_SHUNT_RESISTANCE_OHMS = .1;
    private final ResistorElm bypassResistor;
    private boolean applied;

    TransistorCeShortFaultEffect(ResistorElm bypassResistor) {
        if (bypassResistor == null)
            throw new IllegalArgumentException("Missing transistor C-E shunt");
        this.bypassResistor = bypassResistor;
        setApplied(false);
    }

    public void setApplied(boolean applied) {
        bypassResistor.setResistance(applied ? SHORT_SHUNT_RESISTANCE_OHMS :
            OPEN_SHUNT_RESISTANCE_OHMS);
        this.applied = applied;
    }

    public boolean isApplied() { return applied; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (!(backingElement instanceof TransistorElm) || terminal < 0 || terminal > 2)
            throw new IllegalArgumentException("Invalid transistor terminal");
        return new CircuitPostMeasurementEndpoint(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(bypassResistor);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** Drain/source open owned by the original NMOS body; post 2 is drain. */
class NmosfetDsOpenFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm switchElement;

    NmosfetDsOpenFaultEffect(SwitchElm switchElement) {
        if (switchElement == null)
            throw new IllegalArgumentException("Missing NMOS D-S open switch");
        this.switchElement = switchElement;
    }

    public void setApplied(boolean applied) {
        boolean open = switchElement.position == 1;
        if (open != applied)
            switchElement.toggle();
    }

    public boolean isApplied() { return switchElement.position == 1; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (!(backingElement instanceof NMosfetElm) || terminal < 0 || terminal > 2)
            throw new IllegalArgumentException("Invalid NMOS terminal");
        return terminal == 2 ? new CircuitPostMeasurementEndpoint(switchElement, 1) :
            new CircuitPostMeasurementEndpoint(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(switchElement);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}

/** Low-ohm D-S shunt owned by the original NMOS body. */
class NmosfetDsShortFaultEffect implements GeneratedFaultEffect {
    private static final double OPEN_SHUNT_RESISTANCE_OHMS = 1e12;
    private static final double SHORT_SHUNT_RESISTANCE_OHMS = .1;
    private final ResistorElm bypassResistor;
    private final SwitchElm boardPathSwitch;
    private boolean applied;
    private boolean boardPathEnabled = true;

    NmosfetDsShortFaultEffect(ResistorElm bypassResistor, SwitchElm boardPathSwitch) {
        if (bypassResistor == null || boardPathSwitch == null)
            throw new IllegalArgumentException("Missing NMOS D-S shunt");
        this.bypassResistor = bypassResistor;
        this.boardPathSwitch = boardPathSwitch;
        setApplied(false);
    }

    public void setApplied(boolean applied) {
        bypassResistor.setResistance(applied ? SHORT_SHUNT_RESISTANCE_OHMS :
            OPEN_SHUNT_RESISTANCE_OHMS);
        this.applied = applied;
        setBoardPathSwitchClosed(applied && boardPathEnabled);
    }

    public boolean isApplied() { return applied; }

    void setBoardPathEnabled(boolean enabled) {
        boardPathEnabled = enabled;
        setBoardPathSwitchClosed(applied && enabled);
    }

    boolean isBoardPathEnabled() { return boardPathEnabled; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (!(backingElement instanceof NMosfetElm) || terminal < 0 || terminal > 2)
            throw new IllegalArgumentException("Invalid NMOS terminal");
        return new CircuitPostMeasurementEndpoint(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(bypassResistor);
        result.add(boardPathSwitch);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }

    private void setBoardPathSwitchClosed(boolean closed) {
        boolean isClosed = boardPathSwitch.position == 0;
        if (isClosed != closed)
            boardPathSwitch.toggle();
    }
}

/** Gate-path open owned by the original NMOS body, leaving board gate visible. */
class NmosfetGateOpenFaultEffect implements GeneratedFaultEffect {
    private final SwitchElm switchElement;

    NmosfetGateOpenFaultEffect(SwitchElm switchElement) {
        if (switchElement == null)
            throw new IllegalArgumentException("Missing NMOS gate open switch");
        this.switchElement = switchElement;
    }

    public void setApplied(boolean applied) {
        boolean open = switchElement.position == 1;
        if (open != applied)
            switchElement.toggle();
    }

    public boolean isApplied() { return switchElement.position == 1; }

    public CircuitMeasurementEndpoint getPublicTerminal(CircuitElm backingElement, int terminal) {
        if (!(backingElement instanceof NMosfetElm) || terminal < 0 || terminal > 2)
            throw new IllegalArgumentException("Invalid NMOS terminal");
        return terminal == 0 ? new CircuitPostMeasurementEndpoint(switchElement, 1) :
            new CircuitPostMeasurementEndpoint(backingElement, terminal);
    }

    public Vector<CircuitElm> getPrivateSimulationElements() {
        Vector<CircuitElm> result = new Vector<CircuitElm>();
        result.add(switchElement);
        return result;
    }

    public CircuitElm getValueMutationTarget() { return null; }
}
