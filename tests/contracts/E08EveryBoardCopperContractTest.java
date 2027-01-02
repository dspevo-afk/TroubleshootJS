package com.lushprojects.circuitjs1.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

/**
 * Cuts and jumpers on every playable board: giving each pad its own solder point changes no
 * electrical connection, every trace can be cut and resoldered on the real solver with the
 * copper audit following it, and a part can still be removed and refitted afterwards.
 */
public final class E08EveryBoardCopperContractTest {
    private static int assertions, trips;
    /** Unsolvable states a large board may switch off on; far above the seeds here, far below the states. */
    private static final int MAX_TRIPS_PER_BOARD = 20;

    public static void main(String[] args) throws Exception {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        BoardSim sim = new BoardSim();
        CircuitElm.sim = sim;
        try {
            for (String family : QuickPlayFamilyRegistry.getNormalPlayerFamilyIds())
                exercise(sim, family, QuickPlayFamilyRegistry.generate(family, 0));
            // The 30-part board's regulator and comparator are the hardest to solve when cut.
            for (long seed : new long[] { 13L, 1L, 2L, 3L })
                exercise(sim, "RB30_" + seed, new Rb30Generator().generate(seed));
            // The 56-part board is routed over several steps before it exists. How long every cut
            // takes to solve varies from seconds to minutes with the drawn layout (a recorded
            // limit), so this uses a seed that solves quickly.
            GenerationRequest.ConstructionSession routed = new PlayerLaunchRequest(Rb56Plan.FAMILY_ID, "1",
                DifficultyProfile.HARD.name()).generation().resolve(new GenerationRequest.PlanCache())
                .beginConstruction();
            while (!routed.advance()) { }
            exercise(sim, "RB56", routed.result().instance);
            exercise(sim, "TWO_CHANNEL", new PlayerLaunchRequest(
                ControlledIndicatorBlockContributions.FAMILY_ID, "0", DifficultyProfile.MEDIUM.name())
                .generation().resolve(new GenerationRequest.PlanCache()).construct().instance);
            unsolvableWiringSwitchesOff(sim);
        } finally {
            CircuitElm.sim = prior; CirSim.theSim = singleton;
        }
        System.out.println("PASS: E08 every-board copper contracts assertions=" + assertions);
    }

    /**
     * A cut the solver cannot settle at the game's own timestep must leave a usable board:
     * switched off, not retired, and whole again once the trace is resoldered.
     */
    private static void unsolvableWiringSwitchesOff(BoardSim sim) {
        GeneratedBoardInstance owner = new Rb30Generator().generate(13L);
        sim.stopMessage = null;
        sim.generatedBoardInstance = owner;
        sim.elmList = new Vector<CircuitElm>(owner.getSimulationElements());
        sim.t = 0;
        useGameTimestep(sim, owner);
        BoardModificationController modifications = new BoardModificationController(sim, owner);
        sim.boardModificationController = modifications;
        owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, sim.t);
        sim.getBoardPowerController().attach(owner.getExternalPowerBindings());
        owner.getPhysicalBoardRuntime().getSessionHistory().start();
        power(sim, owner, BoardPowerState.UNPOWERED, "trip initial");
        CopperRepairController repair = modifications.getCopperRepair();
        check(repair.cutTrace("edge/100"), "trip: a trace is cut");
        settle(sim, owner, "trip cut");
        Object unsolved = "forced";
        try {
            power(sim, owner, BoardPowerState.POWERED, "trip powered");
            sim.solverExecutor.advanceSteps(400);
        } catch (RuntimeException failure) { unsolved = failure; }
          catch (AssertionError stopped) { unsolved = stopped; }
        check(sim.tripReworkedBoard(unsolved), "trip: a reworked board switches off");
        check(sim.getBoardPowerController().getState() == BoardPowerState.UNPOWERED &&
            sim.stopMessage == null, "trip: the board is off and not retired");
        check(!sim.tripReworkedBoard("again"), "trip: resting that did not help is not repeated");
        settle(sim, owner, "trip rested");
        check(repair.restoreTrace("edge/100"), "trip: the cut can still be resoldered");
        settle(sim, owner, "trip resoldered");
        power(sim, owner, BoardPowerState.POWERED, "trip repaired");
        GeneratedBoardVerifier.verify(owner, BoardPowerState.POWERED, modifications, sim.elmList, false);
        for (CircuitElm element : owner.getSimulationElements()) element.delete();
    }

    /** The 30- and 56-part boards run the game's adaptive steps; small boards a fixed coarse one. */
    private static void useGameTimestep(BoardSim sim, GeneratedBoardInstance owner) {
        boolean large = large(owner);
        sim.maxTimeStep = sim.timeStep = !large ? .00005 :
            Rb56Plan.FAMILY_ID.equals(owner.getCircuitFamilyId()) ? Rb30Behavior.RB56_MAX_STEP_SECONDS :
            Rb30Behavior.SOLVER_MAX_STEP_SECONDS;
        sim.minTimeStep = large ? Rb30Behavior.SOLVER_MIN_STEP_SECONDS : .00005;
        sim.adjustTimeStep = large;
    }

    private static void exercise(BoardSim sim, String name, GeneratedBoardInstance owner) {
        long started = System.currentTimeMillis();
        trips = 0;
        try {
            sim.generatedBoardInstance = owner;
            sim.elmList = new Vector<CircuitElm>(owner.getSimulationElements());
            sim.t = 0;
            useGameTimestep(sim, owner);
            BoardModificationController modifications = new BoardModificationController(sim, owner);
            sim.boardModificationController = modifications;
            owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, sim.t);
            CopperRepairController repair = modifications.getCopperRepair();
            check(repair != null, name + ": every board takes copper repair");
            sim.getBoardPowerController().attach(owner.getExternalPowerBindings());
            owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, 0);
            owner.getPhysicalBoardRuntime().getSessionHistory().start();
            sim.a01MeasurementRunning = true;
            power(sim, owner, BoardPowerState.POWERED, name + " as built");
            GeneratedRepairStatus asBuilt = owner.getTemporalBehavior() != null ? null :
                retest(owner, modifications);
            power(sim, owner, BoardPowerState.UNPOWERED, name + " initial");
            discharged(sim, owner, name + " initial");
            check(!sim.tripReworkedBoard("untouched"), name + ": an untouched board never trips");

            Vector<CircuitElm> parts = new Vector<CircuitElm>();
            for (CircuitElm element : sim.elmList) if (!(element instanceof WireElm)) parts.add(element);
            String pristine = topology(parts);

            // A jumper between two pads of one net rebuilds the copper and changes nothing else.
            String[] pair = sameNetPads(owner);
            check(repair.addJumper(pair[0], pair[1]), name + ": a jumper is soldered");
            settle(sim, owner, name + " jumper");
            check(topology(parts).equals(pristine),
                name + ": giving every pad its own point joins and separates nothing");
            audit(sim, owner, name);
            GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
            check(repair.removeJumper(pair[0], pair[1]), name + ": the jumper is desoldered");
            power(sim, owner, BoardPowerState.POWERED, name + " healthy after rebuild");
            GeneratedBoardVerifier.verify(owner, BoardPowerState.POWERED, modifications, sim.elmList, false);
            power(sim, owner, BoardPowerState.UNPOWERED, name + " healthy after rebuild off");
            discharged(sim, owner, name + " healthy after rebuild");

            List<String> edges = new ArrayList<String>();
            for (PcbConductorGraph.Edge edge : owner.getPristineConductorGraph().getEdges().values())
                if (edge.kind == PcbConductorGraph.Kind.TRACE) edges.add(edge.id);
            check(!edges.isEmpty(), name + ": the board has traces");
            int splitting = 0;
            for (String edge : edges) {
                PcbConductorGraph.Snapshot before = owner.getCurrentConductorSnapshot();
                boolean splits = !before.withCut(edge, true).getCutEdgeIds().isEmpty() &&
                    !sameIslands(owner, before, before.withCut(edge, true));
                check(repair.cutTrace(edge), name + ": cut " + edge);
                settle(sim, owner, name + " cut " + edge);
                audit(sim, owner, name + " cut " + edge);
                if (splits && splitting++ % 4 == 0) {
                    power(sim, owner, BoardPowerState.POWERED, name + " powered with " + edge + " cut");
                    verifyPowered(sim, owner, modifications);
                    power(sim, owner, BoardPowerState.UNPOWERED, name + " off with " + edge + " cut");
                }
                check(repair.restoreTrace(edge), name + ": resolder " + edge);
                settle(sim, owner, name + " resolder " + edge);
                discharged(sim, owner, name + " resolder " + edge);
            }
            check(splitting > 0, name + ": some cut separates pads");
            check(topology(parts).equals(pristine), name + ": resoldering restores every connection");

            for (String edge : edges) {
                // As a player, wait; a charge the earlier cuts stranded stays until one is resoldered.
                waitForDischarge(sim, owner);
                if (!modifications.isDetachmentReady()) continue;
                check(repair.cutTrace(edge), name + ": cut all " + edge);
                settle(sim, owner, name + " cut all " + edge);
            }
            audit(sim, owner, name + " all cut");
            GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
            power(sim, owner, BoardPowerState.POWERED, name + " powered with every trace cut");
            power(sim, owner, BoardPowerState.UNPOWERED, name + " off with every trace cut");

            // A part comes out and goes back with the copper still cut.
            String component = owner.getConnectionBindings().getAll().firstElement().getComponentId();
            if (modifications.isDetachmentReady() && modifications.removeComponent(component)) {
                settle(sim, owner, name + " removed " + component);
                audit(sim, owner, name + " removed " + component);
                check(modifications.restoreComponent(component), name + ": the part is refitted");
                settle(sim, owner, name + " refitted " + component);
                audit(sim, owner, name + " refitted " + component);
                GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
            }
            for (String edge : edges) {
                if (!owner.getCurrentConductorSnapshot().getCutEdgeIds().contains(edge)) continue;
                check(repair.restoreTrace(edge), name + ": resolder all " + edge);
                settle(sim, owner, name + " resolder all " + edge);
            }
            check(topology(parts).equals(pristine), name + ": the whole board is restored");
            discharged(sim, owner, name + " restored");
            power(sim, owner, BoardPowerState.POWERED, name + " restored powered");
            // The customer retest reads the same points as before the copper was ever touched.
            if (asBuilt != null)
                check(retest(owner, modifications) == asBuilt, name + ": the retest verdict is unchanged");
            if (owner.getFamilyState() instanceof SensorControlFamilyState) {
                SensorControlGeneratedBoardValidator.isHealthyLow(owner);
                SensorControlGeneratedBoardValidator.isHealthyHigh(owner);
            }
            power(sim, owner, BoardPowerState.UNPOWERED, name + " restored off");

            // A jumper between different nets is a real short, which the solver carries.
            String[] across = differentNetPads(owner);
            check(repair.addJumper(across[0], across[1]), name + ": a wrong jumper is soldered");
            power(sim, owner, BoardPowerState.POWERED, name + " powered with a wrong jumper");
            power(sim, owner, BoardPowerState.UNPOWERED, name + " off with a wrong jumper");
            check(repair.removeJumper(across[0], across[1]), name + ": the wrong jumper is removed");
            check(trips <= MAX_TRIPS_PER_BOARD, name + ": unsolvable wirings stay rare: " + trips);
            System.out.println("COPPER " + name + " traces=" + edges.size() + " splitting=" + splitting +
                " switchedOff=" + trips +
                " ms=" + (System.currentTimeMillis() - started));
        } finally {
            sim.a01MeasurementRunning = false;
            sim.generatedBoardInstance = null; sim.boardModificationController = null;
            sim.solverExecutor.retire(); sim.solverExecutor.invalidate(); sim.circuitMatrix = null;
            sim.getBoardPowerController().detach();
            for (CircuitElm element : owner.getSimulationElements()) element.delete();
            sim.elmList.clear();
        }
    }

    private static GeneratedRepairStatus retest(GeneratedBoardInstance owner,
            BoardModificationController modifications) {
        return owner.getChallengeDefinition().getBehaviorContract().getRepairStatus(owner,
            modifications, BoardPowerState.POWERED, false);
    }

    /** Which posts of the non-wire elements share a solver node, independent of node numbers. */
    private static String topology(Vector<CircuitElm> parts) {
        Map<Integer, Integer> names = new HashMap<Integer, Integer>();
        StringBuilder result = new StringBuilder();
        for (CircuitElm element : parts)
            for (int post = 0; post < element.getPostCount(); post++) {
                Integer node = Integer.valueOf(element.getNode(post));
                if (!names.containsKey(node)) names.put(node, Integer.valueOf(names.size()));
                result.append(names.get(node)).append(',');
            }
        return result.toString();
    }

    private static boolean sameIslands(GeneratedBoardInstance owner, PcbConductorGraph.Snapshot first,
            PcbConductorGraph.Snapshot second) {
        Vector<String> pads = owner.getBoard().getPadIds();
        for (String a : pads) for (String b : pads)
            if (first.padsConnected(a, b) != second.padsConnected(a, b)) return false;
        return true;
    }

    private static String[] sameNetPads(GeneratedBoardInstance owner) {
        for (String net : owner.getBoard().getNetIds()) {
            Vector<String> pads = owner.getBoard().getNet(net).getPadIds();
            if (pads.size() > 1) return new String[] { pads.get(0), pads.get(1) };
        }
        throw new AssertionError("no net has two pads");
    }

    private static String[] differentNetPads(GeneratedBoardInstance owner) {
        Vector<String> pads = owner.getBoard().getPadIds();
        String first = pads.get(0), net = owner.getBoard().getPad(first).getNetId();
        for (String pad : pads)
            if (!owner.getBoard().getPad(pad).getNetId().equals(net)) return new String[] { first, pad };
        throw new AssertionError("only one net");
    }

    private static void audit(BoardSim sim, GeneratedBoardInstance owner, String what) {
        check(PcbConductorProjection.audit(owner, sim.elmList).pads == owner.getBoard().getPadIds().size(),
            what + ": the copper audit follows the board");
    }

    private static void power(BoardSim sim, GeneratedBoardInstance owner, BoardPowerState state,
            String what) {
        sim.getBoardPowerController().setState(state);
        owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(state);
        settle(sim, owner, what);
        if (state == BoardPowerState.UNPOWERED) waitForDischarge(sim, owner);
    }

    /** As a player does, give charged capacitors and coils time before touching the board. */
    private static void waitForDischarge(BoardSim sim, GeneratedBoardInstance owner) {
        for (int wait = 0; wait < 4000 && !sim.boardModificationController.isDetachmentReady(); wait++) {
            try {
                sim.solverExecutor.advanceSteps(500);
            } catch (RuntimeException unsolved) {
                // The game's own loop catches this too and switches a reworked board off.
                check(large(owner), "a small board always settles while discharging: " + unsolved);
                trips++;
                check(sim.tripReworkedBoard(unsolved), "the board switches off while discharging: " + unsolved);
                solve(sim, owner);
                sim.reworkTripArmed = true;
            }
            owner.getPhysicalBoardRuntime().observeSimulationTime(sim.t);
        }
    }

    private static void discharged(BoardSim sim, GeneratedBoardInstance owner, String what) {
        waitForDischarge(sim, owner);
        check(sim.stopMessage == null && sim.boardModificationController.isDetachmentReady(),
            what + ": stored energy discharges: " + sim.stopMessage);
    }

    private static void settle(BoardSim sim, GeneratedBoardInstance owner, String what) {
        try {
            solve(sim, owner);
        } catch (RuntimeException unsolved) {
            // Only the large boards have wirings the models cannot settle; those switch off.
            check(large(owner), what + ": a small board always settles: " + unsolved);
            trips++;
            check(sim.tripReworkedBoard(unsolved), what + ": the board switches off instead: " + unsolved);
            solve(sim, owner);
            sim.reworkTripArmed = true;
        }
        check(sim.stopMessage == null && sim.isGeneratedRuntimeSettled(),
            what + ": graph settles through the actual solver: " + sim.stopMessage);
    }

    private static void solve(BoardSim sim, GeneratedBoardInstance owner) {
        sim.solverExecutor.invalidate(); sim.analyzeCircuit(); sim.analyzeFlag = false;
        sim.solverExecutor.advanceSteps(8);
        owner.getPhysicalBoardRuntime().observeSimulationTime(sim.t);
    }

    private static boolean large(GeneratedBoardInstance owner) {
        return owner.getTemporalBehavior() instanceof Rb30Behavior ||
            Rb56Plan.FAMILY_ID.equals(owner.getCircuitFamilyId());
    }

    /** Verifies the powered board unless it just switched itself off. */
    private static void verifyPowered(BoardSim sim, GeneratedBoardInstance owner,
            BoardModificationController modifications) {
        if (sim.getBoardPowerController().getState() == BoardPowerState.POWERED)
            GeneratedBoardVerifier.verify(owner, BoardPowerState.POWERED, modifications, sim.elmList, false);
    }

    private static void check(boolean result, String reason) {
        assertions++;
        if (!result) throw new AssertionError(reason);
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
