package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** Package-private v1 boundary for seeded, solver-backed generated faults. */
class GeneratedFaultEngine {
    private GeneratedFaultEngine() {
    }

    static GeneratedFaultCandidate resistorOpen(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.RESISTOR_OPEN,
            componentId, familyId, seed), new SwitchOpenFaultEffect(switchElement));
    }

    /** A resistor burned open by a leak that is still there behind it. */
    static GeneratedFaultCandidate resistorBurnedByLeak(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement, GeneratedFaultBinding leak) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.RESISTOR_OPEN,
            componentId, familyId, seed), new CascadeFaultEffect(switchElement, leak));
    }

    static GeneratedFaultCandidate resistorIncorrectValue(String id, String familyId,
            long seed, String componentId, ResistorElm resistor, double healthyValue,
            double effectiveValue) {
        if (healthyValue <= 0 || effectiveValue <= 0 ||
                Double.isNaN(healthyValue) || Double.isInfinite(healthyValue) ||
                Double.isNaN(effectiveValue) || Double.isInfinite(effectiveValue) ||
                Math.abs(effectiveValue - healthyValue) <= Math.max(1e-9,
                    Math.abs(healthyValue) * 1e-9))
            throw new IllegalArgumentException("Invalid resistor fault value");
        return candidate(new GeneratedFault(id, GeneratedFaultType.RESISTOR_INCORRECT_VALUE,
            componentId, familyId, seed, healthyValue, effectiveValue),
            new ResistorIncorrectValueFaultEffect(resistor, healthyValue, effectiveValue));
    }

    static GeneratedFaultCandidate ledOpen(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.LED_OPEN,
            componentId, familyId, seed), new LedOpenFaultEffect(switchElement));
    }

    static GeneratedFaultCandidate diodeOpen(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.DIODE_OPEN,
            componentId, familyId, seed), new SwitchOpenFaultEffect(switchElement));
    }

    static GeneratedFaultCandidate diodeShort(String id, String familyId, long seed,
            String componentId, SwitchElm bypassSwitch) {
        return diodeShort(id, familyId, seed, componentId, bypassSwitch, true);
    }

    static GeneratedFaultCandidate capacitorOpen(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.CAPACITOR_OPEN,
            componentId, familyId, seed), new SwitchOpenFaultEffect(switchElement));
    }

    static GeneratedFaultCandidate capacitorPositiveLeadOpen(String id, String familyId,
            long seed, String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.CAPACITOR_OPEN,
            componentId, familyId, seed), new CapacitorPositiveLeadOpenFaultEffect(switchElement));
    }

    /** The same open lead on a ceramic capacitor, whose pins are numbered rather than signed. */
    static GeneratedFaultCandidate ceramicCapacitorOpen(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        GeneratedFault fault = new GeneratedFault(id, GeneratedFaultType.CAPACITOR_OPEN,
            componentId, familyId, seed);
        return new GeneratedFaultCandidate(new GeneratedFaultBinding(fault,
            new CapacitorPositiveLeadOpenFaultEffect(switchElement),
            GeneratedFaultServiceabilityCatalog.capacitorLeadOpen(componentId, "1")), true);
    }

    static GeneratedFaultCandidate capacitorShort(String id, String familyId, long seed,
            String componentId, SwitchElm bypassSwitch) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.CAPACITOR_SHORT,
            componentId, familyId, seed), new SwitchParallelShortFaultEffect(bypassSwitch));
    }

    static GeneratedFaultCandidate capacitorShuntShort(String id, String familyId, long seed,
            String componentId, ResistorElm bypassResistor, SwitchElm positiveLeadSwitch) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.CAPACITOR_SHORT,
            componentId, familyId, seed), new CapacitorShortFaultEffect(bypassResistor,
                positiveLeadSwitch));
    }

    static GeneratedFaultCandidate diodeShort(String id, String familyId, long seed,
            String componentId, SwitchElm bypassSwitch, boolean compatible) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.DIODE_SHORT,
            componentId, familyId, seed), new SwitchParallelShortFaultEffect(bypassSwitch), compatible);
    }

    /** A shorted two-lead part that keeps a little resistance, so switches cannot loop on it. */
    static GeneratedFaultCandidate resistiveShort(String id, GeneratedFaultType type, String familyId,
            long seed, String componentId, ResistorElm bridge) {
        return candidate(new GeneratedFault(id, type, componentId, familyId, seed),
            new ResistiveShortFaultEffect(bridge));
    }

    /** X03: a part that leaks across itself instead of shorting outright. */
    static GeneratedFaultCandidate leak(String id, GeneratedFaultType type, String familyId,
            long seed, String componentId, ResistorElm bridge, double ohms) {
        return candidate(new GeneratedFault(id, type, componentId, familyId, seed),
            new ResistiveShortFaultEffect(bridge, ohms));
    }

    /** X08: a capacitor that keeps only a fraction of its rated value. */
    static GeneratedFaultCandidate capacitorValue(String id, String familyId, long seed,
            String componentId, CapacitorElm capacitor, double healthyFarads, double faultFarads) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.CAPACITOR_INCORRECT_VALUE,
            componentId, familyId, seed),
            new CapacitorValueFaultEffect(capacitor, healthyFarads, faultFarads));
    }

    static GeneratedFaultCandidate transistorCollectorOpen(String id, String familyId,
            long seed, String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.TRANSISTOR_CE_OPEN,
            componentId, familyId, seed), new TransistorCollectorOpenFaultEffect(switchElement));
    }

    static GeneratedFaultCandidate transistorCeShort(String id, String familyId,
            long seed, String componentId, ResistorElm bypassResistor) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.TRANSISTOR_CE_SHORT,
            componentId, familyId, seed), new TransistorCeShortFaultEffect(bypassResistor));
    }

    static GeneratedFaultCandidate baseResistorOpen(String id, String familyId,
            long seed, String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.BASE_RESISTOR_OPEN,
            componentId, familyId, seed), new SwitchOpenFaultEffect(switchElement));
    }

    static GeneratedFaultCandidate loadPathOpen(String id, String familyId,
            long seed, String componentId, SwitchElm switchElement) {
        // Option B: the solver effect remains available to an explicit
        // developer-forced route, but it is not a normal admitted candidate.
        return candidate(new GeneratedFault(id, GeneratedFaultType.LOAD_PATH_OPEN,
            componentId, familyId, seed), new SwitchOpenFaultEffect(switchElement), false);
    }

    static GeneratedFaultCandidate nmosDsOpen(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.NMOS_DS_OPEN,
            componentId, familyId, seed), new NmosfetDsOpenFaultEffect(switchElement));
    }

    static GeneratedFaultCandidate nmosDsShort(String id, String familyId, long seed,
            String componentId, ResistorElm bypassResistor, SwitchElm boardPathSwitch) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.NMOS_DS_SHORT,
            componentId, familyId, seed), new NmosfetDsShortFaultEffect(bypassResistor,
                boardPathSwitch));
    }

    static GeneratedFaultCandidate nmosGateOpen(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.NMOS_GATE_OPEN,
            componentId, familyId, seed), new NmosfetGateOpenFaultEffect(switchElement));
    }

    static GeneratedFaultCandidate connectorOpenPath(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement) {
        return connectorOpenPath(id, familyId, seed, componentId, switchElement, true);
    }

    static GeneratedFaultCandidate connectorOpenPath(String id, String familyId, long seed,
            String componentId, SwitchElm switchElement, boolean compatible) {
        GeneratedFault fault = new GeneratedFault(id, GeneratedFaultType.CONNECTOR_OPEN_PATH,
            componentId, familyId, seed);
        GeneratedFaultBinding binding = new GeneratedFaultBinding(fault,
            new SwitchOpenFaultEffect(switchElement));
        return new GeneratedFaultCandidate(binding, compatible);
    }

    /** E09: one of a chip's two output stages stops driving. */
    static GeneratedFaultCandidate chipOutputOpen(String id, String familyId, long seed,
            String componentId, PoweredDualChipElm chip, int unit) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.IC_OUTPUT_OPEN,
            componentId, familyId, seed), new ChipOutputOpenFaultEffect(chip, unit));
    }

    /** E11: one segment bond, or the common bond, inside a display is open. */
    static GeneratedFaultCandidate displayBondOpen(String id, String familyId, long seed,
            String componentId, SevenSegmentElm display, int bond) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.DISPLAY_BOND_OPEN,
            componentId, familyId, seed), new DisplayBondOpenFaultEffect(display, bond));
    }

    /** E12: one output transistor inside a driver array no longer conducts. */
    static GeneratedFaultCandidate arrayChannelOpen(String id, String familyId, long seed,
            String componentId, DarlingtonArrayElm array, int channel) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.IC_OUTPUT_OPEN,
            componentId, familyId, seed), new ServiceChipFaultEffect(array, channel));
    }

    /** E12: one of a chip's declared internal failures. */
    static GeneratedFaultCandidate chipFailed(String id, String familyId, long seed,
            String componentId, ServiceChipElm chip, int mode) {
        return candidate(new GeneratedFault(id, GeneratedFaultType.IC_INTERNAL_FAILURE,
            componentId, familyId, seed), new ServiceChipFaultEffect(chip, mode));
    }

    /** X01: a part that fails only while it is being driven. */
    static GeneratedFaultCandidate intermittent(String id, GeneratedFaultType type, String familyId,
            long seed, String componentId, CircuitElm part) {
        return candidate(new GeneratedFault(id, type, componentId, familyId, seed),
            new IntermittentFaultEffect(part, type));
    }

    /** E08: a hairline crack at a series switch where one trace joins two pads. */
    static GeneratedFaultCandidate traceCrack(String id, String familyId, long seed,
            String pathId, SwitchElm switchElement, String firstPadId, String secondPadId) {
        GeneratedFault fault = new GeneratedFault(id, GeneratedFaultType.TRACE_CRACK, pathId,
            familyId, seed);
        return new GeneratedFaultCandidate(new GeneratedFaultBinding(fault,
            new TraceCrackFaultEffect(switchElement, firstPadId, secondPadId)), true);
    }

    static GeneratedFaultCandidate incompatible(GeneratedFault fault,
            GeneratedFaultEffect effect) {
        return new GeneratedFaultCandidate(new GeneratedFaultBinding(fault, effect), false);
    }

    static GeneratedFaultCandidate select(long seed, Vector<GeneratedFaultCandidate> candidates) {
        Vector<GeneratedFaultCandidate> admitted =
            GeneratedFaultServiceabilityAdmission.getAdmittedCandidates(candidates);
        if (admitted.isEmpty())
            throw new IllegalStateException("No serviceable generated fault candidates");
        int index = (int) (seed % admitted.size());
        if (index < 0)
            index += admitted.size();
        GeneratedFaultCandidate selected = admitted.elementAt(index);
        GeneratedFaultServiceabilityAdmission.validateCandidate(selected);
        return selected;
    }

    static GeneratedFaultCandidate select(GeneratedFaultType requiredType,
            Vector<GeneratedFaultCandidate> candidates) {
        for (GeneratedFaultCandidate candidate :
                GeneratedFaultServiceabilityAdmission.getAdmittedCandidates(candidates))
            if (candidate.getFault().getType() == requiredType) {
                GeneratedFaultServiceabilityAdmission.validateCandidate(candidate);
                return candidate;
            }
        throw new IllegalStateException("No compatible generated fault candidate for type: " +
            requiredType);
    }

    /** Selects a normal candidate by its stable semantic hypothesis identity. */
    static GeneratedFaultCandidate selectHypothesis(String hypothesisKey,
            Vector<GeneratedFaultCandidate> candidates) {
        if (hypothesisKey == null || hypothesisKey.length() == 0)
            throw new IllegalArgumentException("Missing generated fault hypothesis key");
        for (GeneratedFaultCandidate candidate :
                GeneratedFaultServiceabilityAdmission.getAdmittedCandidates(candidates))
            if (hypothesisKey.equals(candidate.getHypothesisKey())) {
                GeneratedFaultServiceabilityAdmission.validateCandidate(candidate);
                return candidate;
            }
        throw new IllegalStateException("No admitted generated fault hypothesis: " + hypothesisKey);
    }

    /** Explicit developer-only selection, including intentionally unadmitted effects. */
    static GeneratedFaultCandidate selectForDeveloperVerification(GeneratedFaultType requiredType,
            Vector<GeneratedFaultCandidate> candidates) {
        for (GeneratedFaultCandidate candidate : candidates)
            if (candidate != null && candidate.getFault().getType() == requiredType)
                return candidate;
        throw new IllegalStateException("No generated fault candidate for developer type: " +
            requiredType);
    }

    static void clearAll(Vector<GeneratedFaultCandidate> candidates) {
        for (GeneratedFaultCandidate candidate : candidates)
            if (candidate != null)
                candidate.getBinding().setApplied(false);
    }

    private static GeneratedFaultCandidate candidate(GeneratedFault fault,
            GeneratedFaultEffect effect) {
        return candidate(fault, effect, true);
    }

    private static GeneratedFaultCandidate candidate(GeneratedFault fault,
            GeneratedFaultEffect effect, boolean compatible) {
        return new GeneratedFaultCandidate(new GeneratedFaultBinding(fault, effect), compatible);
    }
}
