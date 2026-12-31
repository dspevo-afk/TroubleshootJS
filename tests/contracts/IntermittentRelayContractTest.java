package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** X01 intermittent faults in the real solver: when each one shows, how it reads and its repair. */
public final class IntermittentRelayContractTest {
    private static int assertions;
    private static final String FAMILY = RelayOutputGenerator.INTERMITTENT_FAMILY_ID;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            for (long seed = 2; seed <= 3; seed++) {
                healthy(seed);
                crackedResistor(seed);
                warmCoil(seed);
                missingContact(seed);
            }
            catalog();
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: intermittent relay contracts assertions=" + assertions);
    }

    /** Seeds 2 and 3 cover the transistor and the MOSFET driver. */
    private static void healthy(long seed) {
        Fixture f = install(seed, null);
        try {
            String readings = readings(f);
            check(readings.equals("FIRST 12/5/5 HELD 12/5/5 WARM 12/5/5 SECOND 12/5/5"),
                "a sound board stays on: " + readings);
            check(retest(f), "a sound board passes the customer retest");
        } finally { detach(f); }
    }

    private static void crackedResistor(long seed) {
        Fixture f = faulted(seed, GeneratedFaultType.RESISTOR_INTERMITTENT_OPEN);
        try {
            String readings = readings(f);
            // The drive and the coil vanish together while the crack is open.
            check(readings.equals("FIRST 12/5/5 HELD 0/0/0 WARM 12/5/5 SECOND 12/5/5"),
                "a cracked drive resistor cuts out and comes back: " + readings);
            check(!retest(f), "the cracked resistor fails the retest");
            command(f, false);
            check(!crack(f).isOpen(), "the crack closes when the drive goes");
            setPower(f, BoardPowerState.UNPOWERED);
            settle(f, .05);
            check(!crack(f).isOpen(), "so it measures sound with the power off");
            setPower(f, BoardPowerState.POWERED);
            swap(f, "K1", ReplaceableRelayCapability.COIL_5V);
            check(!retest(f), "a new relay does not cure the resistor");
            swap(f, "RDRIVE", "R_CATALOG_1000");
            check(retest(f), "the right resistor repairs the board");
        } finally { detach(f); }
    }

    private static void warmCoil(long seed) {
        Fixture f = faulted(seed, GeneratedFaultType.RELAY_COIL_DROPOUT);
        try {
            String readings = readings(f);
            // The coil stays powered but lets go once warm, and works again after a rest.
            check(readings.equals("FIRST 12/5/5 HELD 12/5/5 WARM 0/5/5 SECOND 12/5/5"),
                "a warm coil drops out: " + readings);
            command(f, true);
            settle(f, 1.0);
            check(relay(f).isCoilDropped() && Math.abs(relay(f).coilCurrent) < .001,
                "a dropped coil carries almost no current");
            command(f, false);
            settle(f, ServiceRelayElm.COOL_SECONDS + .05);
            check(!relay(f).isCoilDropped(), "and recovers once the drive goes");
            check(!retest(f), "the warm coil fails the retest");
            swap(f, "RDRIVE", "R_CATALOG_1000");
            check(!retest(f), "a new resistor does not cure the coil");
            swap(f, "K1", ReplaceableRelayCapability.COIL_5V);
            check(retest(f), "a new relay repairs the board");
        } finally { detach(f); }
    }

    private static void missingContact(long seed) {
        Fixture f = faulted(seed, GeneratedFaultType.RELAY_CONTACT_INTERMITTENT);
        try {
            relay(f).reset();
            String readings = readings(f);
            // The coil is powered, but the working contact does not close.
            check(readings.equals("FIRST 12/5/5 HELD 12/5/5 WARM 12/5/5 SECOND 0/5/5"),
                "every second operation misses: " + readings);
            check(!retest(f), "the missing contact fails the retest");
            check(!retest(f), "and fails it again whatever the count");
            PhysicalPart<?> original = f.owner.getPhysicalBoardRuntime().getInstalledPart("K1");
            String originalId = original.getId();
            f.sim.analyzeFlag = false;
            setPower(f, BoardPowerState.UNPOWERED);
            settle(f, .05);
            PhysicalSlotMutationProvider slot =
                f.owner.getPhysicalBoardRuntime().getMutationProvider("K1");
            check(slot.removeInstalledPart(), "the relay comes out");
            quiet(f);
            check(slot.install(originalId), "and goes back in");
            quiet(f);
            setPower(f, BoardPowerState.POWERED);
            check(!retest(f), "a reseated relay keeps its defect");
            swap(f, "K1", ReplaceableRelayCapability.COIL_5V);
            check(retest(f), "a new relay repairs the board");
        } finally { detach(f); }
    }

    private static void catalog() {
        check(PlayerFamilyCatalog.families().contains(FAMILY), "the board is in the menu");
        check(FAMILY.equals(PlayerFamilyCatalog.fromRoute("intermittent")), "and has its own route");
        check(FAMILY.equals(QuickPlayFamilyRegistry.INTERMITTENT_RELAY), "under one identity");
        Vector<String> types = new Vector<String>();
        for (long seed = 0; seed < 6; seed++) {
            GenerationRequest.ConstructionSession staged = GenerationRequest.leaf(FAMILY, seed, false)
                .resolve(new GenerationRequest.PlanCache()).beginConstruction();
            while (!staged.advance()) { }
            GeneratedBoardInstance owner = staged.result().instance;
            String type = owner.getFaultBinding().getFault().getType().name();
            if (!types.contains(type)) types.add(type);
            check(owner.getFaultCandidates().size() == 3, "three hypotheses");
            for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                    owner.getChallengeDefinition().getScenarioCatalog().getCandidates()) {
                String text = scenario.getComplaintText().toLowerCase();
                check(text.indexOf("relay") < 0 && text.indexOf("resistor") < 0 &&
                    text.indexOf("coil") < 0 && text.indexOf("contact") < 0,
                    "the complaint names no part: " + text);
            }
        }
        check(types.size() == 3, "seeds reach all three faults: " + types);
    }

    /** The diagnostic recipe's own sequence, as load volts / coil volts / drive. */
    private static String readings(Fixture f) {
        command(f, false);
        settle(f, RelayOutputBehavior.REST_SECONDS);
        command(f, true);
        String result = read(f, "FIRST");
        settle(f, .475);
        result += " " + read(f, "HELD");
        settle(f, .5);
        result += " " + read(f, "WARM");
        command(f, false);
        settle(f, RelayOutputBehavior.REST_SECONDS);
        command(f, true);
        return result + " " + read(f, "SECOND");
    }

    /** The load, then whether the coil is powered, then whether the transistor is being driven. */
    private static String read(Fixture f, String when) {
        long load = Math.round(volts(f, "J4.1") - volts(f, "J4.2"));
        long coil = Math.round(volts(f, "K1.A1") - volts(f, "K1.A2"));
        double base = volts(f, "RDRIVE.2") - volts(f, "J1.2");
        return when + " " + load + "/" + coil + "/" + (base > .3 ? 5 : 0);
    }

    private static boolean retest(Fixture f) {
        return f.behavior.getCustomerRetestProfile().execute(f.sim, f.owner).isPassed();
    }

    private static void command(Fixture f, boolean on) {
        f.behavior.getOperationCatalog().invoke(on ? GeneratedBoardOperationIds.CONTROL_INPUT_HIGH :
            GeneratedBoardOperationIds.CONTROL_INPUT_LOW, f.sim, f.owner);
    }

    private static void settle(Fixture f, double seconds) {
        f.sim.advanceGeneratedTemporalProfile(seconds);
    }

    private static void setPower(Fixture f, BoardPowerState state) {
        f.sim.setBoardPowerStateForGeneratedTemporalProfile(state);
    }

    private static void quiet(Fixture f) {
        f.sim.analyzeFlag = false;
        f.sim.generatedBoardVerificationPending = false;
    }

    private static void swap(Fixture f, String slot, String catalogId) {
        f.sim.analyzeFlag = false;
        setPower(f, BoardPowerState.UNPOWERED);
        settle(f, .05);
        PhysicalSlotMutationProvider provider =
            f.owner.getPhysicalBoardRuntime().getMutationProvider(slot);
        check(provider.removeInstalledPart(), slot + " comes out");
        quiet(f);
        check(provider.installNewFromCatalog(catalogId), catalogId + " goes in");
        quiet(f);
        setPower(f, BoardPowerState.POWERED);
    }

    private static CrackedResistorElm crack(Fixture f) {
        for (CircuitElm element : f.owner.getSimulationElements())
            if (element instanceof CrackedResistorElm) return (CrackedResistorElm) element;
        throw new AssertionError("no drive resistor");
    }

    private static ServiceRelayElm relay(Fixture f) {
        for (CircuitElm element : f.owner.getSimulationElements())
            if (element instanceof ServiceRelayElm) return (ServiceRelayElm) element;
        throw new AssertionError("no relay");
    }

    private static double volts(Fixture f, String padId) {
        CircuitPostMeasurementEndpoint p = (CircuitPostMeasurementEndpoint)
            f.owner.getSimulationBindings().getEndpoint(padId);
        return p.getElement().getPostVoltage(p.getPostIndex());
    }

    private static Fixture faulted(long seed, GeneratedFaultType type) {
        Fixture f = install(seed, type);
        f.owner.getFaultBinding().setApplied(true);
        f.sim.solverExecutor.invalidate();
        f.sim.analyzeFlag = true;
        f.sim.analyzeCircuit();
        return f;
    }

    /** The simulator is installed first: CircuitJS models capture it when constructed. */
    private static Fixture install(long seed, GeneratedFaultType type) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        Q30ServiceFlowContractTest.configureSimulator(sim);
        CircuitElm.sim = sim;
        GeneratedBoardInstance owner = new RelayOutputGenerator().generateIntermittent(seed, type);
        sim.elmList = new Vector<CircuitElm>(owner.getSimulationElements());
        sim.adjustables = new Vector<Adjustable>();
        sim.undoStack = new Vector<String>();
        sim.redoStack = new Vector<String>();
        sim.generatedBoardInstance = owner;
        BoardModificationController modifications = new BoardModificationController(sim, owner);
        sim.boardModificationController = modifications;
        owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, 0);
        sim.getBoardPowerController().attach(owner.getExternalPowerBindings());
        owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
        final GeneratedScenario<GeneratedObservedBehavior> scenario = owner.getChallengeDefinition()
            .getScenarioCatalog().getCandidates().firstElement();
        sim.generatedChallengeController = new GeneratedChallengeController(sim, owner) {
            @Override boolean allowsWorkbenchInteraction() { return true; }
            @Override GeneratedScenario<GeneratedObservedBehavior> getScenario() { return scenario; }
        };
        owner.getFaultBinding().setApplied(false);
        sim.analyzeCircuit();
        sim.solverExecutor.advanceSteps(100);
        owner.getPhysicalBoardRuntime().validateCommittedState(owner, modifications, sim.elmList);
        // The game fingerprints every dependency before it will prove a board.
        GenerationDependencyContext.capture(sim, owner, "intermittent-request", "intermittent-realization");
        PcbConductorProjection.audit(owner, sim.elmList);
        GeneratedDiagnosticSolvabilityAdmission.validateStructural(owner);
        GeneratedDiagnosticObservationExecutor.validateAvailability(owner,
            owner.getDiagnosticProvider().getObservationProgram());
        assertions++;
        return new Fixture(sim, owner, (RelayOutputBehavior) owner.getFamilyState());
    }

    private static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final RelayOutputBehavior behavior;
        Fixture(CirSim sim, GeneratedBoardInstance owner, RelayOutputBehavior behavior) {
            this.sim = sim; this.owner = owner; this.behavior = behavior;
        }
    }
}
