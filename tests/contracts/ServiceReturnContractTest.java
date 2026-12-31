package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * X04 return visits in the real solver: a repair that passes its retest and then fails in
 * service, one that holds, and no visit at all for a sound board.
 */
public final class ServiceReturnContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        BoardSim sim = new BoardSim();
        CircuitElm.sim = sim;
        try {
            casualtyOnlyComesBack(sim);
            curingTheCauseHolds(sim);
            aPlainFailedResistorHolds(sim);
            soundBoardsDoNotComeBack(sim);
            visitsAreRemembered(sim);
        } finally { CircuitElm.sim = prior; CirSim.theSim = singleton; }
        System.out.println("PASS: service return contracts assertions=" + assertions);
    }

    private static GeneratedBoardInstance twin(long seed) {
        return new TwinLampGenerator().generate(seed);
    }

    private static boolean leaks(long seed) { return ((seed >> 1) & 3) < 2; }
    private static String feed(long seed) { return ((seed >> 1) & 1) == 0 ? "R1" : "R2"; }
    private static String filter(long seed) { return "R1".equals(feed(seed)) ? "C1" : "C2"; }
    private static String lamp(long seed) { return "R1".equals(feed(seed)) ? "LED1" : "LED2"; }
    private static String other(long seed) { return "R1".equals(feed(seed)) ? "LED2" : "LED1"; }

    /** Replacing the burned resistor passes the retest, then burns the new one. */
    private static void casualtyOnlyComesBack(BoardSim sim) {
        for (long seed = 0; seed < 8; seed++) {
            if (!leaks(seed)) continue;
            Board board = open(sim, twin(seed));
            try {
                board.advance(.02);
                check(feed(seed).equals(board.faultedPart()), "seed " + seed + " burns " + feed(seed));
                check(board.amps(lamp(seed)) < TwinLampGenerator.DARK_AMPS &&
                    board.amps(other(seed)) > .008, "one lamp is out");
                check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED, "as received");
                board.swap(feed(seed), catalog(board.owner, feed(seed)));
                board.advance(.02);
                check(board.amps(lamp(seed)) >= TwinLampGenerator.LAMP_AMPS &&
                    board.amps(lamp(seed)) < .008, "the lamp works but is dim: " +
                    board.amps(lamp(seed)));
                check(board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED,
                    "a new resistor alone passes the retest");
                PhysicalPart<?> fitted = board.installed(feed(seed));
                board.advance(.5);
                check(!board.burned(fitted), "it does not fail during the retest");
                ServiceInterval.run(sim, board.owner);
                check(board.burned(fitted), "it fails in service");
                check(!sim.analyzeFlag, "the board is left settled for the retest");
                check(board.amps(lamp(seed)) < TwinLampGenerator.DARK_AMPS &&
                    board.amps(other(seed)) > .008, "the same lamp is out again");
                check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                    "the returned board fails");
                check(board.installed(feed(seed)) == fitted, "the board keeps the burned part");

                // The second visit: cure the leak as well.
                board.swap(filter(seed), "C_CERAMIC_1UF_25V");
                board.advance(.02);
                check(board.amps(lamp(seed)) < TwinLampGenerator.DARK_AMPS,
                    "a new capacitor alone leaves the burned resistor open");
                board.swap(feed(seed), catalog(board.owner, feed(seed)));
                board.advance(.02);
                check(board.amps(lamp(seed)) > .008, "full brightness again");
                ServiceInterval.run(sim, board.owner);
                check(board.amps(lamp(seed)) > .008 &&
                    !board.burned(board.installed(feed(seed))), "and now it holds");
            } finally { board.close(); }
        }
    }

    /** Both parts replaced the first time never comes back. */
    private static void curingTheCauseHolds(BoardSim sim) {
        for (long seed = 0; seed < 4; seed++) {
            Board board = open(sim, twin(seed));
            try {
                board.swap(filter(seed), "C_CERAMIC_1UF_25V");
                board.swap(feed(seed), catalog(board.owner, feed(seed)));
                board.advance(.02);
                check(board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED, "repaired");
                check(board.servedWithoutWear() &&
                    board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED,
                    "a complete repair holds: " + seed);
            } finally { board.close(); }
        }
    }

    /** Half the boards have no cause behind the open resistor, so one part is enough. */
    private static void aPlainFailedResistorHolds(BoardSim sim) {
        for (long seed = 4; seed < 8; seed++) {
            Board board = open(sim, twin(seed));
            try {
                check(!leaks(seed) && feed(seed).equals(board.faultedPart()), "a plain open");
                board.swap(feed(seed), catalog(board.owner, feed(seed)));
                board.advance(.02);
                check(board.amps(lamp(seed)) > .008, "full brightness");
                check(board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED, "repaired");
                check(board.servedWithoutWear() &&
                    board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED,
                    "the repair holds");
            } finally { board.close(); }
        }
    }

    /** No board comes back on its own: a sound one is never over a rating. */
    private static void soundBoardsDoNotComeBack(BoardSim sim) {
        for (String family : QuickPlayFamilyRegistry.getNormalPlayerFamilyIds()) {
            Board board = open(sim, QuickPlayFamilyRegistry.generate(family, 0));
            try {
                board.heal();
                board.advance(.05);
                check(board.servedWithoutWear(), family + " is not worn by ordinary service");
            } finally { board.close(); }
        }
    }

    private static void visitsAreRemembered(BoardSim sim) {
        Board board = open(sim, twin(0));
        try {
            PlayerSessionHistory history = board.owner.getPhysicalBoardRuntime().getSessionHistory();
            check(history.returnComplaint() == null && !history.heldInService(), "no visit yet");
            history.record(sim, "HANDBACK", "CUSTOMER", "LED1+LED2", "RETURNED");
            check(history.returnComplaint().contains("LED1 and LED2 went out again"),
                "the complaint names what was lost: " + history.returnComplaint());
            history.record(sim, "REMOVE", "R1", "R1_ORIGINAL", "");
            check(history.returnComplaint() != null, "work on the bench keeps the visit open");
            history.record(sim, "HANDBACK", "CUSTOMER", "NONE", "HELD");
            check(history.returnComplaint() == null && history.heldInService(), "it held");
            history.record(sim, "HANDBACK", "CUSTOMER", "NONE", "RETURNED");
            check(history.returnComplaint().contains("stopped working properly again"),
                "a failure with no lamp lost");
            history.record(sim, "RESET", "", "", "");
            check(history.returnComplaint() == null, "a reset board has no visit");
        } finally { board.close(); }
        try {
            new PlayerSessionSave.Operation("HANDBACK", "CUSTOMER", "NONE", "MAYBE");
            check(false, "an unknown outcome is refused");
        } catch (IllegalArgumentException expected) { check(true, "refused"); }
    }

    private static String catalog(GeneratedBoardInstance owner, String id) {
        return owner.getDiagnosticProvider().getCorrectCatalogId(owner, id);
    }

    private static Board open(BoardSim sim, GeneratedBoardInstance owner) {
        sim.generatedBoardInstance = owner;
        sim.elmList = new Vector<CircuitElm>(owner.getSimulationElements());
        sim.t = 0;
        sim.stopMessage = null;
        BoardModificationController modifications = new BoardModificationController(sim, owner);
        sim.boardModificationController = modifications;
        owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, 0);
        sim.getBoardPowerController().attach(owner.getExternalPowerBindings());
        owner.getPhysicalBoardRuntime().getSessionHistory().start();
        sim.a01MeasurementRunning = true;
        owner.getFaultBinding().setApplied(true);
        Board board = new Board(sim, owner, modifications);
        board.power(BoardPowerState.POWERED);
        return board;
    }

    private static final class Board {
        final BoardSim sim;
        final GeneratedBoardInstance owner;
        final BoardModificationController modifications;

        Board(BoardSim sim, GeneratedBoardInstance owner, BoardModificationController modifications) {
            this.sim = sim; this.owner = owner; this.modifications = modifications;
        }

        String faultedPart() { return owner.getFaultBinding().getFault().getTargetComponentId(); }

        PhysicalPart<?> installed(String componentId) {
            return owner.getPhysicalBoardRuntime().getInstalledPart(componentId);
        }

        double celsius(String componentId) {
            return owner.getPhysicalBoardRuntime().getThermal()
                .celsius(installed(componentId).getId());
        }

        double settled(String componentId) {
            return owner.getPhysicalBoardRuntime().getThermal()
                .settledCelsius(installed(componentId).getId());
        }

        /** Charges the rail, then drops the power solved while it was still charging. */
        void charge() {
            advance(.02);
            owner.getPhysicalBoardRuntime().getThermal().advance(1e-9, false);
            advance(.005);
        }

        /** Bench time passes over the power the solver last found. */
        void warm(double seconds) {
            owner.getPhysicalBoardRuntime().getThermal().advance(seconds,
                sim.getBoardPowerController().isElectricallyUnpowered());
        }

        double volts(String padId) {
            CircuitPostMeasurementEndpoint at = (CircuitPostMeasurementEndpoint)
                owner.getSimulationBindings().getEndpoint(padId);
            return at.getElement().getPostVoltage(at.getPostIndex());
        }



        double amps(String led) { return owner.getOperationalStates().getLedCurrent(led); }

        boolean burned(PhysicalPart<?> part) {
            return ((PhysicalResistorPart) part).getSecondaryOpenPath().isOpen();
        }

        /** Total wear on every part, to compare before and after a spell in service. */
        double wear() {
            double total = 0;
            for (PartStressMonitor.Wear item : owner.getPhysicalBoardRuntime()
                    .getPartStress().wear()) total += item.damage;
            for (PhysicalBoardRuntimeCapability capability :
                    owner.getPhysicalBoardRuntime().getCapabilities()) {
                if (!(capability instanceof ReplaceableResistorBoardCapability)) continue;
                ReplaceableResistorBoardCapability slot =
                    (ReplaceableResistorBoardCapability) capability;
                for (ResistorStressState state : slot.getStressDamageSystem().getStates())
                    total += state.getAccumulatedDamage();
            }
            return total;
        }

        /** Returns the board to service and says whether that added any wear. */
        boolean servedWithoutWear() {
            double before = wear();
            ServiceInterval.run(sim, owner);
            return wear() - before < 1e-6;
        }

        void analyze() {
            sim.solverExecutor.invalidate(); sim.analyzeCircuit(); sim.analyzeFlag = false;
            sim.solverExecutor.advanceSteps(8);
            owner.getPhysicalBoardRuntime().observeSimulationTime(sim.t);
            if (sim.analyzeFlag) {
                sim.solverExecutor.invalidate(); sim.analyzeCircuit(); sim.analyzeFlag = false;
                sim.solverExecutor.advanceSteps(8);
            }
            check(sim.stopMessage == null, "the board still solves: " + sim.stopMessage);
        }

        void advance(double seconds) {
            sim.solverExecutor.advanceFor(seconds);
            owner.getPhysicalBoardRuntime().observeSimulationTime(sim.t);
            if (sim.analyzeFlag) analyze();
        }

        void power(BoardPowerState state) {
            sim.getBoardPowerController().setState(state);
            owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(state);
            analyze();
        }

        void heal() {
            owner.getFaultBinding().setApplied(false);
            analyze();
        }

        GeneratedRepairStatus retest() {
            GeneratedRepairStatus status = owner.getChallengeDefinition().getBehaviorContract()
                .getRepairStatus(owner, modifications, BoardPowerState.POWERED, false);
            if (sim.analyzeFlag) analyze();
            return status;
        }

        void swap(String slot, String catalogId) {
            power(BoardPowerState.UNPOWERED);
            for (int wait = 0; wait < 40 && !modifications.isDetachmentReady(); wait++) advance(.05);
            PhysicalSlotMutationProvider provider =
                owner.getPhysicalBoardRuntime().getMutationProvider(slot);
            check(provider.removeInstalledPart(), slot + " comes out");
            analyze();
            check(provider.installNewFromCatalog(catalogId), catalogId + " goes in");
            analyze();
            power(BoardPowerState.POWERED);
        }

        void close() {
            sim.a01MeasurementRunning = false;
            sim.generatedBoardInstance = null; sim.boardModificationController = null;
            sim.solverExecutor.retire(); sim.solverExecutor.invalidate(); sim.circuitMatrix = null;
            sim.getBoardPowerController().detach();
            for (CircuitElm element : owner.getSimulationElements()) element.delete();
            sim.elmList.clear();
        }
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class BoardSim extends CirSim {
        BoardSim() {
            gridSize = 16; gridMask = ~15; gridRound = 7; elmList = new Vector<CircuitElm>();
            adjustables = new Vector<Adjustable>(); undoStack = new Vector<String>(); redoStack = new Vector<String>();
            maxTimeStep = minTimeStep = timeStep = .000005; adjustTimeStep = false;
        }
        @Override void runCircuit(boolean didAnalyze) { solverExecutor.advanceSteps(8); }
        @Override void needAnalyze() { if (elmList != null && CircuitElm.sim == this) solverExecutor.invalidate(); analyzeFlag = true; }
        @Override void stop(String message, CircuitElm element) { stopMessage = message; circuitMatrix = null; stopElm = element; setSimRunning(false); analyzeFlag = false; }
        @Override public void setSimRunning(boolean running) { simRunning = running; }
        @Override void repaint() { }
        @Override void requestGeneratedBoardVerification() { }
        @Override void refreshBoardModificationControls() { }
        @Override void refreshChallengeInteractionState() { }
    }
}
