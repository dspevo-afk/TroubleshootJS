package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * X03 part temperature in the real solver: what warms, how fast, and why the shared rail
 * board needs a thermometer.
 */
public final class ThermalContractTest {
    private static int assertions;
    private static final String[] RAIL_PARTS = { "C1", "D1", "D2" };
    private static final String[] RAIL_PADS = { "J1.1", "R1.2", "R2.2", "C1.+", "D1.K", "D2.K" };

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        BoardSim sim = new BoardSim();
        CircuitElm.sim = sim;
        try {
            voltsCannotTellThemApart(sim);
            temperatureDoes(sim);
            heatingAndCooling(sim);
            repairs(sim);
            otherBoards(sim);
        } finally { CircuitElm.sim = prior; CirSim.theSim = singleton; }
        System.out.println("PASS: thermal contracts assertions=" + assertions);
    }

    private static GeneratedBoardInstance rail(long seed) {
        return new WarmRailGenerator().generate(seed);
    }

    /** The three leaks give the same voltage at every pad, and it is far from healthy. */
    private static void voltsCannotTellThemApart(BoardSim sim) {
        for (long volts = 0; volts < 2; volts++) {
            double[][] seen = new double[3][RAIL_PADS.length];
            for (int which = 0; which < 3; which++) {
                Board board = open(sim, rail(volts + 2 * which));
                try {
                    board.advance(.02);
                    check(RAIL_PARTS[which].equals(board.faultedPart()),
                        "seed selects " + RAIL_PARTS[which]);
                    for (int pad = 0; pad < RAIL_PADS.length; pad++)
                        seen[which][pad] = board.volts(RAIL_PADS[pad]);
                    check(board.ledAmps() < WarmRailGenerator.LAMP_AMPS && board.ledAmps() > .001,
                        "the lamp is dim, not dark: " + board.ledAmps());
                    check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                        "a leaking board fails the retest");
                } finally { board.close(); }
            }
            for (int pad = 0; pad < RAIL_PADS.length; pad++)
                for (int which = 1; which < 3; which++)
                    check(Math.abs(seen[which][pad] - seen[0][pad]) < .01,
                        "the same volts at " + RAIL_PADS[pad]);
        }
    }

    /** Only the leaking one of the three is warm, and the series resistor is warmer still. */
    private static void temperatureDoes(BoardSim sim) {
        for (long seed = 0; seed < 6; seed++) {
            Board board = open(sim, rail(seed));
            try {
                board.charge();
                board.warm(600);
                String bad = board.faultedPart();
                for (String id : RAIL_PARTS)
                    check(bad.equals(id) ? board.celsius(id) > 40 :
                        board.celsius(id) < ThermalMonitor.AMBIENT_CELSIUS + 1,
                        seed + ": " + id + " at " + board.celsius(id) + " with " + bad + " leaking");
                check(board.celsius("R1") > 45 && board.celsius("R1") < 90,
                    "the series resistor runs hot but sound: " + board.celsius("R1"));
                for (String id : new String[] { "R2", "R3", "LED1" })
                    check(board.celsius(id) < ThermalMonitor.AMBIENT_CELSIUS + 12,
                        id + " stays cool: " + board.celsius(id));
                check(Double.isNaN(board.celsius("J1")), "a connector has no temperature");
                for (String id : RAIL_PARTS)
                    check(Math.abs(board.settled(id) - board.celsius(id)) < .5,
                        "a long warm-up reaches the settled reading: " + id);
                for (PartStressMonitor.Wear item : board.owner.getPhysicalBoardRuntime()
                        .getPartStress().wear())
                    check(item.damage == 0, "warmth does not damage " + item.key);
            } finally { board.close(); }
        }
    }

    /** One time constant gets 63% of the way, both warming and cooling. */
    private static void heatingAndCooling(BoardSim sim) {
        Board board = open(sim, rail(0));
        try {
            board.charge();
            double settled = board.settled("C1") - ThermalMonitor.AMBIENT_CELSIUS;
            check(Math.abs(board.celsius("C1") - ThermalMonitor.AMBIENT_CELSIUS) < .001,
                "a board starts at room temperature");
            board.warm(20);
            double once = board.celsius("C1") - ThermalMonitor.AMBIENT_CELSIUS;
            check(Math.abs(once / settled - (1 - Math.exp(-1))) < .01,
                "one time constant of warming: " + once / settled);
            // Many short steps reach the same place as one long one.
            Board again = open(sim, rail(0));
            try {
                again.charge();
                for (int step = 0; step < 200; step++) again.warm(.1);
                check(Math.abs(again.celsius("C1") - ThermalMonitor.AMBIENT_CELSIUS - once) < .05,
                    "the frame rate does not change the temperature");
            } finally { again.close(); }
        } finally { board.close(); }
        board = open(sim, rail(0));
        try {
            board.charge();
            board.warm(600);
            double hot = board.celsius("C1") - ThermalMonitor.AMBIENT_CELSIUS;
            board.power(BoardPowerState.UNPOWERED);
            board.advance(.02);
            board.warm(20);
            double cooled = board.celsius("C1") - ThermalMonitor.AMBIENT_CELSIUS;
            check(Math.abs(cooled / hot - Math.exp(-1)) < .01,
                "switching off does not cool it at once: " + cooled / hot);
            board.warm(600);
            check(board.celsius("C1") < ThermalMonitor.AMBIENT_CELSIUS + .1, "then it is cold");
        } finally { board.close(); }
    }

    /** Lifting or replacing the hot part clears the rail; replacing a cool one does not. */
    private static void repairs(BoardSim sim) {
        for (int which = 0; which < 3; which++) {
            Board board = open(sim, rail(2 * which));
            try {
                board.charge();
                board.warm(600);
                String bad = board.faultedPart();
                String good = RAIL_PARTS[(which + 1) % 3];
                board.swap(good, catalog(board.owner, good));
                board.advance(.02);
                check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                    "replacing " + good + " does not repair a leaking " + bad);
                PhysicalPart<?> suspect = board.installed(bad);
                double before = board.celsius(bad);
                board.swap(bad, catalog(board.owner, bad));
                check(board.celsius(bad) < ThermalMonitor.AMBIENT_CELSIUS + 1,
                    "the new part is cold");
                board.warm(5);
                double loose = board.owner.getPhysicalBoardRuntime().getThermal()
                    .celsius(suspect.getId());
                check(!suspect.isInstalled() && loose > ThermalMonitor.AMBIENT_CELSIUS + 1 &&
                    loose < before, "the removed part cools in the tray: " + loose);
                board.advance(.02);
                check(board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED,
                    "replacing " + bad + " repairs it");
                check(board.ledAmps() >= WarmRailGenerator.LAMP_AMPS, "the lamp is bright again");
            } finally { board.close(); }
        }
    }

    /** The thermometer reads other boards too. */
    private static void otherBoards(BoardSim sim) {
        for (String family : new String[] { "LED_INDICATOR", "NPN_LOW_SIDE_SWITCH",
                "NMOS_LOW_SIDE_SWITCH", "RELAY_OUTPUT", "DIODE_PROTECTED_INDICATOR",
                "PARALLEL_DUAL_INDICATOR" }) {
            Board board = open(sim, QuickPlayFamilyRegistry.generate(family, 0));
            try {
                board.heal();
                board.advance(.05);
                board.warm(600);
                int read = 0, warm = 0;
                for (String id : board.owner.getBoard().getComponentIds()) {
                    double celsius = board.celsius(id);
                    if (Double.isNaN(celsius)) continue;
                    read++;
                    if (celsius > ThermalMonitor.AMBIENT_CELSIUS + 1) warm++;
                    check(celsius >= ThermalMonitor.AMBIENT_CELSIUS && celsius < 150,
                        family + " " + id + " is plausible: " + celsius);
                }
                check(read > 1 && warm > 0, family + " has readings, some of them warm: " +
                    read + "/" + warm);
            } finally { board.close(); }
        }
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

        double ledAmps() { return owner.getOperationalStates().getLedCurrent("LED1"); }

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
