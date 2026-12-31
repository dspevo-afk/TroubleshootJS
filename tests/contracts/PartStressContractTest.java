package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** X02 stress damage in the real solver: what survives, what fails, and what the failure does. */
public final class PartStressContractTest {
    private static int assertions;
    private static final double LED_LIT_AMPS = .003;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        BoardSim sim = new BoardSim();
        CircuitElm.sim = sim;
        try {
            safeOperation(sim);
            overloadedLed(sim);
            currentLimitProtects(sim);
            overdrivenTransistor(sim);
            overvoltedRelayCoil(sim);
            shortFailures(sim);
            saveFormat();
        } finally { CircuitElm.sim = prior; CirSim.theSim = singleton; }
        System.out.println("PASS: part stress contracts assertions=" + assertions);
    }

    /** A board used as built, faulted or repaired, never wears itself out. */
    private static void safeOperation(BoardSim sim) {
        for (String family : new String[] { "LED_INDICATOR", "NPN_LOW_SIDE_SWITCH",
                "NMOS_LOW_SIDE_SWITCH", "RELAY_OUTPUT", "DIODE_PROTECTED_INDICATOR", "RC_DELAY" }) {
            Board board = open(sim, QuickPlayFamilyRegistry.generate(family, 0));
            try {
                board.advance(1);
                board.retest();
                board.heal();
                board.advance(1);
                // A timed board's retest needs a reference only the game's preparation captures.
                GeneratedRepairStatus healthy = board.retest();
                check(board.owner.getTemporalBehavior() != null ||
                    healthy == GeneratedRepairStatus.CORRECTLY_RESTORED,
                    family + " healthy board passes its retest");
                for (PartStressMonitor.Wear item : board.stress().wear())
                    check(item.damage == 0 && !item.failed, family + " does not wear " + item.key);
            } finally { board.close(); }
        }
    }

    /** Shorting the series resistor puts the whole supply across the LED. */
    private static void overloadedLed(BoardSim sim) {
        Board board = open(sim, QuickPlayFamilyRegistry.generate("LED_INDICATOR", 0));
        try {
            board.heal();
            PartStressMonitor.Wear led = board.wear(PartStressMonitor.LED);
            board.jumper("R1.1", "R1.2");
            board.advance(.02);
            check(!led.failed && led.damage > .2 && led.damage < .5,
                "a brief overload only wears the LED: " + led.damage);
            board.removeJumper("R1.1", "R1.2");
            double worn = led.damage;
            board.advance(1);
            check(led.damage == worn && !led.failed, "normal current adds no damage");
            board.jumper("R1.1", "R1.2");
            board.advance(.1);
            check(led.failed, "the accumulated overload burns the LED out");
            board.removeJumper("R1.1", "R1.2");
            check(Math.abs(led.element.getCurrent()) < 1e-6, "a burned LED carries nothing");
            check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                "a burned LED fails the retest");
            board.power(BoardPowerState.UNPOWERED);
            board.advance(.05);
            board.power(BoardPowerState.POWERED);
            check(led.failed && Math.abs(led.element.getCurrent()) < 1e-6,
                "cycling the power does not heal it");
            board.swap("LED1", LedReplacementCatalog.CORRECT);
            check(board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED, "a new LED repairs it");
            check(led.failed && !led.part.isInstalled(), "the burned part stays burned in the tray");
            check(board.wear(PartStressMonitor.LED) != led &&
                board.wear(PartStressMonitor.LED).damage == 0, "the new LED starts unworn");
        } finally { board.close(); }
    }

    /** The same mistake does no harm with the bench supply's current limit turned down. */
    private static void currentLimitProtects(BoardSim sim) {
        Board board = open(sim, QuickPlayFamilyRegistry.generate("LED_INDICATOR", 0));
        try {
            board.heal();
            for (String input : board.owner.getBoard().getPowerInputIds()) {
                LimitedDcSupplyElm supply = board.owner.getExternalPowerBindings().getBinding(input)
                    .getLimitedSupply();
                supply.configure(supply.getOutputVoltage() > 7 ? 9 : 5, .04);
            }
            board.analyze();
            board.jumper("R1.1", "R1.2");
            board.advance(2);
            PartStressMonitor.Wear led = board.wear(PartStressMonitor.LED);
            check(!led.failed && led.damage == 0 && led.element.getCurrent() > .03,
                "a 40 mA limit keeps the shorted LED within its rating: " + led.element.getCurrent());
        } finally { board.close(); }
    }

    /** Shorting the base resistor drives the transistor's junction from the control source. */
    private static void overdrivenTransistor(BoardSim sim) {
        Board board = open(sim, QuickPlayFamilyRegistry.generate("NPN_LOW_SIDE_SWITCH", 0));
        try {
            board.heal();
            PartStressMonitor.Wear transistor = board.wear(PartStressMonitor.BJT);
            board.jumper("RB.1", "RB.2");
            board.advance(2);
            check(transistor.failed, "base overcurrent destroys the transistor");
            board.removeJumper("RB.1", "RB.2");
            TransistorElm element = (TransistorElm) transistor.element;
            check(Math.abs(element.volts[1] - element.volts[2]) < .05,
                "it failed shorted from collector to emitter");
            check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                "the load can no longer be switched off");
            board.swap("Q1", NpnReplacementCatalog.CORRECT);
            check(board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED,
                "a new transistor repairs it");
        } finally { board.close(); }
    }

    /** A 5 V relay fitted where a 12 V coil belongs. */
    private static void overvoltedRelayCoil(BoardSim sim) {
        Board board = open(sim, new ImportedBoardGenerator(ImportedCircuitContractTest.analysis(
            ImportedRelayContractTest.RELAY, "", "01/10")).generate(1));
        try {
            board.heal();
            board.swap("K1", ReplaceableRelayCapability.COIL_5V);
            PartStressMonitor.Wear coil = null;
            for (PartStressMonitor.Wear item : board.stress().wear())
                if (item.kind == PartStressMonitor.COIL && item.part.isInstalled()) coil = item;
            check(coil != null && coil.damage == 0, "the fitted relay has its own coil");
            board.jumper("J2.1", "J2.2");
            board.advance(1);
            check(!coil.failed && coil.damage > 0, "the coil heats slowly: " + coil.damage);
            for (int second = 0; second < 8 && !coil.failed; second++) board.advance(1);
            check(coil.failed, "twelve volts burns out a five volt coil");
            board.advance(.2);
            ServiceRelayElm relay = (ServiceRelayElm) coil.element;
            check(relay.isCoilDropped() && Math.abs(relay.coilCurrent) < .001,
                "a burned coil no longer pulls in");
            board.swap("K1", ReplaceableRelayCapability.COIL_12V);
            board.advance(2);
            for (PartStressMonitor.Wear item : board.stress().wear())
                if (item.kind == PartStressMonitor.COIL && item.part.isInstalled())
                    check(!item.failed && item.damage == 0, "the right relay is not stressed");
        } finally { board.close(); }
    }

    /** Failures the bench's current limit cannot normally reach are still real in the graph. */
    private static void shortFailures(BoardSim sim) {
        String[][] cases = { { "DIODE_PROTECTED_INDICATOR", "" + PartStressMonitor.DIODE },
            { "NMOS_LOW_SIDE_SWITCH", "" + PartStressMonitor.MOSFET },
            { "RC_DELAY", "" + PartStressMonitor.CAPACITOR } };
        for (String[] entry : cases) {
            Board board = open(sim, QuickPlayFamilyRegistry.generate(entry[0], 0));
            try {
                board.heal();
                PartStressMonitor.Wear item = board.wear(Integer.parseInt(entry[1]));
                board.stress().restore(item, 1, true);
                board.analyze();
                board.advance(1);
                int high = item.kind == PartStressMonitor.MOSFET ? 2 : 0;
                int low = 1;
                check(Math.abs(item.element.volts[high] - item.element.volts[low]) < .1,
                    entry[0] + " a failed " + item.key + " conducts straight across");
                // A timed board's retest needs a reference only the game's preparation captures.
                boolean timed = board.owner.getTemporalBehavior() != null;
                check(timed || board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                    entry[0] + " the short fails the retest");
                board.stress().restore(item, 0, false);
                board.analyze();
                board.advance(1);
                check(timed ? Math.abs(item.element.volts[high] - item.element.volts[low]) > .5 :
                        board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED,
                    entry[0] + " the same board is sound without the failure");
            } finally { board.close(); }
        }
    }

    private static void saveFormat() {
        String replay = "tsj-alpha/7/EASY/LED_INDICATOR/0";
        Vector<PlayerSessionSave.Wear> wear = new Vector<PlayerSessionSave.Wear>();
        PlayerSessionSave unworn = save(replay, wear);
        check(unworn.encode().indexOf("WEAR") < 0, "an unworn board writes no wear section");
        wear.add(new PlayerSessionSave.Wear("LED1_ORIGINAL/0", 1.25, true));
        wear.add(new PlayerSessionSave.Wear("Q1_ORIGINAL/0", .5, false));
        String text = save(replay, wear).encode();
        Vector<PlayerSessionSave.Wear> read = PlayerSessionSave.parse(text).getWear();
        check(read.size() == 2 && read.get(0).failed && read.get(0).damage == 1.25 &&
            !read.get(1).failed && read.get(1).key.equals("Q1_ORIGINAL/0"), "wear round trips");
        check(PlayerSessionSave.parse(unworn.encode()).getWear().isEmpty(), "absent means unworn");
        rejected(text.replace("6:FAILED", "4:WORN"));
        rejected(text.replace("WEAR\n2\n", "WEAR\n0\n"));
        rejected(unworn.encode().replace("END\n", "WEAR\n0\nEND\n"));
        try {
            new PlayerSessionSave.Wear("R1/0", 0, false);
            throw new AssertionError("undamaged parts must not be saved");
        } catch (IllegalArgumentException expected) { assertions++; }
    }

    private static PlayerSessionSave save(String replay, Vector<PlayerSessionSave.Wear> wear) {
        return new PlayerSessionSave(replay, "build", "realization", "state",
            new Vector<PlayerSessionSave.Operation>(), new Vector<PlayerSessionSave.Source>(),
            new Vector<PlayerSessionSave.Stress>(), new Vector<PlayerSessionSave.Fuse>(), wear);
    }

    private static void rejected(String text) {
        try {
            PlayerSessionSave.parse(text);
            throw new AssertionError("malformed wear was accepted: " + text);
        } catch (IllegalArgumentException expected) { assertions++; }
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

        PartStressMonitor stress() { return owner.getPhysicalBoardRuntime().getPartStress(); }

        /** The installed part's mechanism of one kind. */
        PartStressMonitor.Wear wear(int kind) {
            for (PartStressMonitor.Wear item : stress().wear())
                if (item.kind == kind && item.part.isInstalled()) return item;
            throw new AssertionError("no installed part of kind " + kind);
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

        /** Removes the generated fault, leaving a sound board. */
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

        void jumper(String first, String second) {
            power(BoardPowerState.UNPOWERED);
            check(modifications.getCopperRepair().addJumper(first, second), "a jumper is soldered");
            power(BoardPowerState.POWERED);
        }

        void removeJumper(String first, String second) {
            power(BoardPowerState.UNPOWERED);
            check(modifications.getCopperRepair().removeJumper(first, second), "it is removed");
            power(BoardPowerState.POWERED);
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
            maxTimeStep = minTimeStep = timeStep = .00005; adjustTimeStep = false;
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
