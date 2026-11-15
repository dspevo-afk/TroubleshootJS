package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E08: a player jumper is a real solver wire between two pad posts. Independent oracles are
 * the meter's own in-circuit resistance (a jumper across a resistor reads about zero, removing
 * it restores the resistor) and the physical/solver island audit.
 */
public final class E08JumperContractTest {
    private static int assertions;
    private static final InstrumentMode OHM = new InstrumentMode("RESISTANCE");

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        final MeterSim sim = new MeterSim();
        GeneratedBoardInstance owner = null;
        Throwable failure = null;
        CircuitElm.sim = sim;
        try {
            owner = new LedIndicatorGenerator().generate(3);
            check(!owner.isCopperRepairEnabled(), "copper repair is opt-in");
            owner.enableCopperRepair();
            sim.generatedBoardInstance = owner;
            sim.elmList = new Vector<CircuitElm>(owner.getSimulationElements());
            sim.boardModificationController = new BoardModificationController(sim, owner);
            final BoardModificationController modifications = sim.boardModificationController;
            final CopperRepairController repair = modifications.getCopperRepair();
            check(repair != null, "an enabled board gets a copper repair controller");
            sim.getBoardPowerController().attach(owner.getExternalPowerBindings());
            owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, 0);
            sim.getBoardPowerController().setState(BoardPowerState.UNPOWERED);
            owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.UNPOWERED);
            sim.a01MeasurementRunning = true;
            settle(sim, owner);
            GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);

            final String VIN = "J1.1", RES_OUT = "R1.2", LED_A = "LED1.A", RES_IN = "R1.1";
            CircuitMeasurementEndpoint vin = owner.getSimulationBindings().getEndpoint(VIN);
            CircuitMeasurementEndpoint ledAnode = owner.getSimulationBindings().getEndpoint(LED_A);
            // J1.1 to LED1.A runs through R1 and the board copper: the resistor is the only part.
            double resistor = measure(sim, (CircuitPostMeasurementEndpoint) vin,
                (CircuitPostMeasurementEndpoint) ledAnode);
            check(resistor > 100 && resistor < 2000, "the unrepaired path reads the resistor: " + resistor);
            final PcbConductorGraph.Snapshot pristine = owner.getCurrentConductorSnapshot();
            final int canonicalBefore = owner.getSimulationElements().size();
            final Vector<CircuitElm> activeBefore = new Vector<CircuitElm>(sim.elmList);
            check(!pristine.padsConnected(VIN, LED_A), "pristine copper keeps VIN and LED_NODE apart");

            // Solder a jumper across R1: VIN to the LED node.
            check(repair.addJumper(VIN, LED_A), "a jumper is soldered");
            check(owner.getCurrentConductorSnapshot().hasJumper(LED_A, VIN) &&
                    owner.getCurrentConductorSnapshot().padsConnected(VIN, LED_A),
                "the copper state records the jumper and joins both pads");
            check(owner.getSimulationElements().size() == canonicalBefore + 1 &&
                    sim.elmList.size() == activeBefore.size() + 1,
                "one registered, active solver wire per jumper");
            settle(sim, owner);
            check(!repair.addJumper(LED_A, VIN), "the same pad pair cannot be soldered twice");
            double bridged = measure(sim, (CircuitPostMeasurementEndpoint) vin,
                (CircuitPostMeasurementEndpoint) ledAnode);
            check(bridged < .01, "a jumper across R1 reads about zero ohms: " + bridged);
            GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
            // The audit throws unless physical islands (with the jumper) match the solver islands.
            check(PcbConductorProjection.audit(owner, sim.elmList).pads == 6, "audit covers all six pads with the jumper");

            // Remove it: the resistor is back, the wire stays registered, order is canonical.
            check(repair.removeJumper(VIN, LED_A), "a jumper is desoldered");
            check(sim.elmList.equals(activeBefore), "removal restores the exact active graph");
            settle(sim, owner);
            check(!repair.removeJumper(VIN, LED_A), "an absent jumper cannot be removed");
            check(owner.getSimulationElements().size() == canonicalBefore + 1,
                "a desoldered wire stays registered so the pair never owns two elements");
            settle(sim, owner);
            double restored = measure(sim, (CircuitPostMeasurementEndpoint) vin,
                (CircuitPostMeasurementEndpoint) ledAnode);
            check(Math.abs(restored - resistor) < .01, "removing the jumper restores R1: " + restored);
            check(repair.addJumper(VIN, LED_A) && owner.getSimulationElements().size() == canonicalBefore + 1,
                "soldering the pair again reuses its wire");
            settle(sim, owner);
            check(repair.removeJumper(VIN, LED_A), "second desolder");
            settle(sim, owner);

            // A cross-net jumper is a real short; the audit still agrees with the copper.
            check(repair.addJumper(RES_IN, RES_OUT), "a jumper across the other resistor pads");
            settle(sim, owner);
            check(PcbConductorProjection.audit(owner, sim.elmList).pads == 6, "audit agrees with a cross-net short");
            check(repair.removeJumper(RES_IN, RES_OUT), "and it can be removed");
            settle(sim, owner);

            // Refusals leave everything unchanged.
            final PcbConductorGraph.Snapshot unchanged = owner.getCurrentConductorSnapshot();
            final Vector<CircuitElm> graph = new Vector<CircuitElm>(sim.elmList);
            rejects(new Runnable() { public void run() { repair.addJumper("J1.2", "LED1.K"); } },
                "pads that share one solver post cannot take a jumper");
            check(owner.getCurrentConductorSnapshot() == unchanged && sim.elmList.equals(graph),
                "a refused jumper changes neither the state nor the graph");
            String someEdge = null;
            for (PcbConductorGraph.Edge edge : owner.getPristineConductorGraph().getEdges().values())
                if (edge.kind == PcbConductorGraph.Kind.TRACE) { someEdge = edge.id; break; }
            final String edgeId = someEdge;
            check(edgeId != null, "the LED board has cuttable copper");
            rejects(new Runnable() { public void run() {
                owner0(sim).replaceCopper(unchanged, unchanged.withCut(edgeId, true));
            } }, "cuts stay refused until a trace has a declared solver link");
            check(owner.getCurrentConductorSnapshot() == unchanged && sim.elmList.equals(graph),
                "a refused cut changes neither the state nor the graph");

            sim.getBoardPowerController().setState(BoardPowerState.POWERED);
            owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
            rejects(new Runnable() { public void run() { repair.addJumper(VIN, LED_A); } },
                "a powered board refuses soldering");
            sim.getBoardPowerController().setState(BoardPowerState.UNPOWERED);
            owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.UNPOWERED);
            check(!new LedIndicatorGenerator().generate(3).isCopperRepairEnabled() &&
                    new BoardModificationController(sim, new LedIndicatorGenerator().generate(3)).getCopperRepair() == null,
                "a board that did not opt in has no copper repair");
        } catch (RuntimeException error) { failure = error; throw error;
        } catch (Error error) { failure = error; throw error;
        } finally {
            sim.a01MeasurementRunning = false;
            sim.generatedBoardInstance = null; sim.boardModificationController = null;
            sim.solverExecutor.retire(); sim.solverExecutor.invalidate(); sim.circuitMatrix = null;
            sim.getBoardPowerController().detach();
            if (owner != null) for (CircuitElm element : owner.getSimulationElements()) element.delete();
            sim.elmList.clear();
            CircuitElm.sim = prior; CirSim.theSim = singleton;
        }
        System.out.println("PASS: E08 jumper contracts assertions=" + assertions);
    }

    private static GeneratedBoardInstance owner0(MeterSim sim) { return sim.generatedBoardInstance; }

    private static void rejects(Runnable operation, String reason) {
        boolean rejected = false;
        try { operation.run(); } catch (RuntimeException expected) { rejected = true; }
        check(rejected, reason);
    }

    private static void settle(MeterSim sim, GeneratedBoardInstance owner) {
        sim.solverExecutor.invalidate(); sim.analyzeCircuit(); sim.analyzeFlag = false;
        sim.solverExecutor.advanceSteps(8);
        owner.getPhysicalBoardRuntime().observeSimulationTime(sim.t);
        check(sim.stopMessage == null && sim.isGeneratedRuntimeSettled(), "graph settles through the actual solver");
    }

    private static double measure(MeterSim sim, CircuitPostMeasurementEndpoint red,
            CircuitPostMeasurementEndpoint black) {
        Vector<CircuitElm> graph = new Vector<CircuitElm>(sim.elmList);
        double value = sim.measureResistance(red, black, OHM);
        check(sim.elmList.equals(graph) && !sim.activeMeasurementOverlay && sim.stopMessage == null,
            "the meter transaction restores the graph");
        // A restored measurement queues a fresh analysis; settle before the next mutation.
        settle(sim, sim.generatedBoardInstance);
        return value;
    }

    private static void check(boolean result, String reason) {
        assertions++;
        if (!result) throw new AssertionError(reason);
    }

    private static final class MeterSim extends CirSim {
        MeterSim() {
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
