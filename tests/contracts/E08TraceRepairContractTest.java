package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * E08: the cracked-trace LED indicator. Every seed must produce a real crack that darkens the
 * LED, name two pads the crack separates, and clear when exactly those pads are bridged.
 */
public final class E08TraceRepairContractTest {
    private static int assertions;
    private static final InstrumentMode OHM = new InstrumentMode("RESISTANCE");

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        final MeterSim sim = new MeterSim();
        CircuitElm.sim = sim;
        boolean sawVin = false, sawLed = false;
        try {
            for (long seed : new long[] { 0, 1, 2, 3, 4, 5, 6, 7 }) {
                GeneratedBoardInstance owner = null;
                try {
                    owner = QuickPlayFamilyRegistry.generate(LedIndicatorGenerator.TRACE_REPAIR_FAMILY_ID, seed);
                    owner.getPhysicalBoardRuntime().getSessionHistory().start();
                    check(LedIndicatorGenerator.TRACE_REPAIR_FAMILY_ID.equals(owner.getCircuitFamilyId()) &&
                            owner.isCopperRepairEnabled(), "the family consumes copper repair: " + seed);
                    GeneratedFaultBinding binding = owner.getFaultBinding();
                    check(binding.getFault().getType() == GeneratedFaultType.TRACE_CRACK &&
                            binding.getEffect() instanceof TraceCrackFaultEffect &&
                            binding.getFaultLocus().getType() == GeneratedFaultLocusType.TRACE_SEGMENT,
                        "the selected fault is a trace crack: " + seed);
                    TraceCrackFaultEffect crack = (TraceCrackFaultEffect) binding.getEffect();
                    String path = binding.getFault().getTargetComponentId();
                    sawVin |= "VIN_R1_TRACE".equals(path);
                    sawLed |= "R1_LED_TRACE".equals(path);
                    check(owner.getFaultCandidates().size() == 4 &&
                            GeneratedFaultServiceabilityAdmission.getAdmittedCandidateCount(
                                owner.getFaultCandidates()) == 4,
                        "two cracks and two part decoys are all admitted hypotheses: " + seed);
                    check(!binding.isApplied(), "a generated board starts with its fault not yet applied");
                    binding.setApplied(true);
                    check(binding.isApplied(), "applying the crack opens its switch");

                    sim.generatedBoardInstance = owner;
                    sim.elmList = new Vector<CircuitElm>(owner.getSimulationElements());
                    sim.boardModificationController = new BoardModificationController(sim, owner);
                    BoardModificationController modifications = sim.boardModificationController;
                    CopperRepairController repair = modifications.getCopperRepair();
                    check(repair != null, "the board has a copper repair controller");
                    sim.getBoardPowerController().attach(owner.getExternalPowerBindings());
                    owner.getPhysicalBoardRuntime().installRegisteredCapabilities(sim, owner, modifications, 0);

                    // Powered and cracked: the symptom is the customer's, and board verification accepts
                    // the split net.
                    sim.getBoardPowerController().setState(BoardPowerState.POWERED);
                    owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
                    sim.a01MeasurementRunning = true;
                    settle(sim, owner);
                    new LedIndicatorFaultValidator().verify(owner, modifications, BoardPowerState.POWERED);
                    GeneratedBoardVerifier.verify(owner, BoardPowerState.POWERED, modifications,
                        sim.elmList, false);
                    check(new LedIndicatorRepairValidator().getRepairStatus(owner, modifications,
                            BoardPowerState.POWERED, false) == GeneratedRepairStatus.STILL_FAULTED_OR_NONFUNCTIONAL,
                        "an unrepaired cracked board is still faulted: " + seed);

                    // Unpowered: the crack reads open, copper elsewhere reads closed.
                    sim.getBoardPowerController().setState(BoardPowerState.UNPOWERED);
                    owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.UNPOWERED);
                    sim.a01MeasurementRunning = true;
                    settle(sim, owner);
                    double across = measure(sim, owner, crack.getFirstPadId(), crack.getSecondPadId());
                    check(across > ResistanceInstrumentMode.MAX_RESISTANCE,
                        "the cracked trace reads open across its pads: " + across + " seed " + seed);
                    check(PcbConductorProjection.audit(owner, sim.elmList).pads == 6,
                        "the audit counts a crack as copper: " + seed);
                    GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);

                    final CircuitMeasurementEndpoint[] probePoints = endpoints(owner);
                    // Each trace can be reached from exactly one face: hidden copper is not a target.
                    for (PcbConductorGraph.Surface surface : owner.getPristineConductorGraph().getSurfaces())
                        if (surface.edgeId != null)
                            check(surface.canProbe(PcbBoardSide.TOP) != surface.canProbe(PcbBoardSide.BOTTOM),
                                "a trace is visible from one side only: " + surface.id);
                    final String unsoldered = PlayerSessionState.semanticSignature(sim);
                    // The wrong bridge short-circuits R1 or the supply; the right one closes the trace.
                    check(repair.addJumper(crack.getFirstPadId(), crack.getSecondPadId()),
                        "the jumper across the crack is soldered: " + seed);
                    settle(sim, owner);
                    double bridged = measure(sim, owner, crack.getFirstPadId(), crack.getSecondPadId());
                    check(bridged < .01, "the jumper closes the cracked trace: " + bridged + " seed " + seed);
                    GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
                    check(PcbConductorProjection.audit(owner, sim.elmList).pads == 6,
                        "the audit still matches with the jumper: " + seed);

                    // The soldered jumper is journaled and saved with its pads in canonical order.
                    Vector<PlayerSessionSave.Operation> journal =
                        owner.getPhysicalBoardRuntime().getSessionHistory().operations();
                    check(journal.size() == 1 && "JUMPER".equals(journal.get(0).kind) &&
                            "SOLDERED".equals(journal.get(0).result) &&
                            journal.get(0).owner.compareTo(journal.get(0).argument) < 0,
                        "one canonical JUMPER journal entry: " + seed);
                    PlayerSessionSave saved = PlayerSessionState.capture(sim,
                        PlayerLaunchRequest.parse("tsj-alpha/7/EASY/LED_INDICATOR_B/" + seed), journal, "contract");
                    PlayerSessionSave parsed = PlayerSessionSave.parse(saved.encode());
                    check(parsed.encode().equals(saved.encode()) && parsed.getHistory().size() == 1,
                        "a save with a jumper round-trips: " + seed);
                    check(saved.stateSignature.equals(PlayerSessionState.semanticSignature(sim)) &&
                            !saved.stateSignature.equals(unsoldered),
                        "the saved state signature changes with the soldered jumper: " + seed);

                    // Power on: the LED lights at the designed current, and the repair validator agrees.
                    sim.getBoardPowerController().setState(BoardPowerState.POWERED);
                    owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
                    settle(sim, owner);
                    GeneratedRepairStatus status = new LedIndicatorRepairValidator().getRepairStatus(owner,
                        modifications, BoardPowerState.POWERED, false);
                    check(status == GeneratedRepairStatus.CORRECTLY_RESTORED,
                        "a jumper across the crack restores the indicator: " + status + " seed " + seed);
                    GeneratedBoardVerifier.verify(owner, BoardPowerState.POWERED, modifications,
                        sim.elmList, false);

                    // Wrong wiring has real consequences: bypassing R1 overdrives the LED, and tying
                    // the supply to ground is a real short. Neither counts as a repair.
                    sim.getBoardPowerController().setState(BoardPowerState.UNPOWERED);
                    owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.UNPOWERED);
                    settle(sim, owner);
                    check(repair.removeJumper(crack.getFirstPadId(), crack.getSecondPadId()),
                        "the correct jumper is desoldered: " + seed);
                    settle(sim, owner);
                    for (String[] wrong : new String[][] { { "J1.1", "LED1.A" }, { "J1.1", "LED1.K" } }) {
                        check(repair.addJumper(wrong[0], wrong[1]), "a wrong jumper can be soldered: " + wrong[1]);
                        settle(sim, owner);
                        sim.getBoardPowerController().setState(BoardPowerState.POWERED);
                        owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
                        settle(sim, owner);
                        check(new LedIndicatorRepairValidator().getRepairStatus(owner, modifications,
                                BoardPowerState.POWERED, false) != GeneratedRepairStatus.CORRECTLY_RESTORED,
                            "a jumper from J1.1 to " + wrong[1] + " is not a repair: " + seed);
                        sim.getBoardPowerController().setState(BoardPowerState.UNPOWERED);
                        owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.UNPOWERED);
                        settle(sim, owner);
                        check(repair.removeJumper(wrong[0], wrong[1]), "the wrong jumper is desoldered");
                        settle(sim, owner);
                    }

                    // A jumper alongside an intact trace is redundant copper, not a fault: a player
                    // who solders across the good trace must still have a working simulation.
                    for (CopperCutLink link : owner.getCopperCutLinks()) {
                        if (link.getFirstPadId().equals(crack.getFirstPadId())) continue;
                        check(repair.addJumper(link.getFirstPadId(), link.getSecondPadId()),
                            "a jumper is soldered beside an intact trace: " + seed);
                        settle(sim, owner);
                        check(measure(sim, owner, link.getFirstPadId(), link.getSecondPadId()) < .01 &&
                                PcbConductorProjection.audit(owner, sim.elmList).pads == 6,
                            "the meter and audit work with a jumper beside an intact trace: " + seed);
                        sim.getBoardPowerController().setState(BoardPowerState.POWERED);
                        owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
                        settle(sim, owner);
                        sim.getBoardPowerController().setState(BoardPowerState.UNPOWERED);
                        owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.UNPOWERED);
                        settle(sim, owner);
                        check(repair.removeJumper(link.getFirstPadId(), link.getSecondPadId()),
                            "the redundant jumper is desoldered: " + seed);
                        settle(sim, owner);
                    }

                    // Cuts: only a net with a declared solver link can be cut, and the cut really opens it.
                    CopperCutLink target = null;
                    for (CopperCutLink link : owner.getCopperCutLinks())
                        if (!link.getFirstPadId().equals(crack.getFirstPadId())) target = link;
                    check(target != null && owner.getCopperCutLinks().size() == 2, "two cuttable nets: " + seed);
                    final String edgeId = separatingTraceEdge(owner, target);
                    final String groundEdge = firstTraceEdge(owner, "GND");
                    check(edgeId != null && groundEdge != null, "traces exist on the cut and ground nets");
                    final String intactSignature = PlayerSessionState.semanticSignature(sim);
                    final PcbConductorGraph.Snapshot intact = owner.getCurrentConductorSnapshot();
                    final Vector<CircuitElm> intactGraph = new Vector<CircuitElm>(sim.elmList);
                    boolean groundRefused = false;
                    try { repair.cutTrace(groundEdge); }
                    catch (IllegalStateException expected) {
                        groundRefused = expected.getCause() instanceof BoardModificationRejectedException;
                    }
                    check(groundRefused, "the shared ground has no solver link: " + seed);
                    check(owner.getCurrentConductorSnapshot() == intact && sim.elmList.equals(intactGraph),
                        "a refused cut changes neither the state nor the graph: " + seed);
                    check(repair.cutTrace(edgeId), "a trace is cut: " + seed);
                    settle(sim, owner);
                    check(!repair.cutTrace(edgeId), "an already cut trace is not cut twice");
                    check(owner.getCurrentConductorSnapshot().getCutEdgeIds().contains(edgeId) &&
                            !owner.getCurrentConductorSnapshot().padsConnected(target.getFirstPadId(), target.getSecondPadId()),
                        "the copper state records the cut and separates the pads");
                    double openCut = measure(sim, owner, target.getFirstPadId(), target.getSecondPadId());
                    check(openCut > ResistanceInstrumentMode.MAX_RESISTANCE,
                        "a cut trace reads open across its pads: " + openCut + " seed " + seed);
                    check(PcbConductorProjection.audit(owner, sim.elmList).pads == 6,
                        "the audit follows the cut: " + seed);
                    GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
                    sim.getBoardPowerController().setState(BoardPowerState.POWERED);
                    owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.POWERED);
                    settle(sim, owner);
                    GeneratedBoardVerifier.verify(owner, BoardPowerState.POWERED, modifications, sim.elmList, false);
                    sim.getBoardPowerController().setState(BoardPowerState.UNPOWERED);
                    owner.getPhysicalBoardRuntime().onBoardPowerStateChanged(BoardPowerState.UNPOWERED);
                    settle(sim, owner);
                    Vector<PlayerSessionSave.Operation> cutJournal =
                        owner.getPhysicalBoardRuntime().getSessionHistory().operations();
                    PlayerSessionSave cutSave = PlayerSessionState.capture(sim,
                        PlayerLaunchRequest.parse("tsj-alpha/7/EASY/LED_INDICATOR_B/" + seed), cutJournal, "contract");
                    check(PlayerSessionSave.parse(cutSave.encode()).encode().equals(cutSave.encode()) &&
                            cutJournal.lastElement().kind.equals("CUT") &&
                            cutJournal.lastElement().owner.equals(edgeId) &&
                            cutJournal.lastElement().argument.equals(repair.traceKey(edgeId)) &&
                            cutJournal.lastElement().argument.startsWith(target.getNetId() + "/") &&
                            !cutSave.stateSignature.equals(intactSignature),
                        "a cut is journaled, saved and changes the state signature: " + seed);
                    // A save pins the cut to its geometry, so no two edges share a key.
                    java.util.HashSet<String> keys = new java.util.HashSet<String>();
                    for (PcbConductorGraph.Edge any : owner.getPristineConductorGraph().getEdges().values())
                        if (any.kind == PcbConductorGraph.Kind.TRACE)
                            check(keys.add(repair.traceKey(any.id)), "trace keys are distinct: " + any.id);
                    check(repair.traceKey("edge/999999") == null, "an unknown edge has no key");
                    // A jumper bypasses the cut; the audit counts the jumper, not the copper.
                    check(repair.addJumper(target.getFirstPadId(), target.getSecondPadId()),
                        "a jumper across a cut is soldered");
                    settle(sim, owner);
                    check(measure(sim, owner, target.getFirstPadId(), target.getSecondPadId()) < .01,
                        "the jumper bypasses the cut: " + seed);
                    check(PcbConductorProjection.audit(owner, sim.elmList).pads == 6,
                        "the audit follows a jumper across a cut: " + seed);
                    check(repair.removeJumper(target.getFirstPadId(), target.getSecondPadId()),
                        "the bypass is removed");
                    settle(sim, owner);
                    check(repair.restoreTrace(edgeId), "the cut is resoldered: " + seed);
                    settle(sim, owner);
                    check(!repair.restoreTrace(edgeId), "an intact trace is not resoldered twice");
                    check(measure(sim, owner, target.getFirstPadId(), target.getSecondPadId()) < .01,
                        "a resoldered trace conducts again: " + seed);
                    // A cut that leaves another copper path keeps the net joined, in copper and in the solver.
                    for (PcbConductorGraph.Edge other : owner.getPristineConductorGraph().getEdges().values()) {
                        if (other.kind != PcbConductorGraph.Kind.TRACE || !other.netId.equals(target.getNetId()) ||
                                other.id.equals(edgeId) ||
                                intact.withCut(other.id, true).padsConnected(target.getFirstPadId(), target.getSecondPadId()) == false)
                            continue;
                        check(repair.cutTrace(other.id), "a redundant edge is cut: " + seed);
                        settle(sim, owner);
                        check(owner.getCurrentConductorSnapshot().padsConnected(target.getFirstPadId(), target.getSecondPadId()) &&
                                measure(sim, owner, target.getFirstPadId(), target.getSecondPadId()) < .01 &&
                                PcbConductorProjection.audit(owner, sim.elmList).pads == 6,
                            "cutting one of several branches keeps the net joined: " + seed);
                        check(repair.restoreTrace(other.id), "the redundant edge is resoldered");
                        settle(sim, owner);
                        break;
                    }
                    // Every branch of both cuttable nets cut at once: each net is fully open, the
                    // ground is untouched, and resoldering returns the intact board.
                    Vector<String> everyEdge = new Vector<String>();
                    for (CopperCutLink link : owner.getCopperCutLinks())
                        for (PcbConductorGraph.Edge other : owner.getPristineConductorGraph().getEdges().values())
                            if (other.kind == PcbConductorGraph.Kind.TRACE && other.netId.equals(link.getNetId()))
                                everyEdge.add(other.id);
                    for (String id : everyEdge) { check(repair.cutTrace(id), "cut " + id); settle(sim, owner); }
                    for (CopperCutLink link : owner.getCopperCutLinks())
                        check(measure(sim, owner, link.getFirstPadId(), link.getSecondPadId()) >
                                ResistanceInstrumentMode.MAX_RESISTANCE,
                            "a fully cut net reads open: " + link.getNetId() + " seed " + seed);
                    check(PcbConductorProjection.audit(owner, sim.elmList).pads == 6,
                        "the audit follows every cut: " + seed);
                    GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
                    for (String id : everyEdge) { check(repair.restoreTrace(id), "resolder " + id); settle(sim, owner); }
                    CircuitMeasurementEndpoint[] after = endpoints(owner);
                    for (int i = 0; i < probePoints.length; i++)
                        check(GeneratedComponentConnectionBindings.sameEndpoint(probePoints[i], after[i]),
                            "jumpers and cuts leave every probe point where it was: " + seed);
                    // The state signature also carries service time, which the powered check advanced,
                    // so the copper encoding is the exact intact-state comparison.
                    check(PcbConductorState.encode(owner.getCurrentConductorSnapshot()).equals(
                            PcbConductorState.encode(intact)),
                        "cut and restore return to the intact copper state: " + seed);
                    GeneratedRuntimeInvariant.verify(sim, owner, modifications, sim.elmList);
                } finally {
                    sim.generatedBoardInstance = null; sim.boardModificationController = null;
                    sim.a01MeasurementRunning = false;
                    sim.solverExecutor.retire(); sim.solverExecutor.invalidate(); sim.circuitMatrix = null;
                    sim.getBoardPowerController().detach();
                    if (owner != null) for (CircuitElm element : owner.getSimulationElements()) element.delete();
                    sim.elmList.clear();
                }
            }
            check(sawVin && sawLed, "both crack locations occur across the seeds");
            refusesBranchedNet();
        } finally {
            CircuitElm.sim = prior; CirSim.theSim = singleton;
        }
        System.out.println("PASS: E08 trace repair contracts assertions=" + assertions);
    }

    /** A three-pad net cannot be expressed by one cut switch, so declaring it is refused. */
    private static void refusesBranchedNet() {
        GeneratedBoardInstance board = QuickPlayFamilyRegistry.generate(
            QuickPlayFamilyRegistry.PARALLEL_DUAL_INDICATOR, 0);
        board.enableCopperRepair();
        Vector<String> pads = null; String netId = null;
        for (String id : board.getBoard().getNetIds())
            if (board.getBoard().getNet(id).getPadIds().size() > 2) {
                netId = id; pads = new Vector<String>(board.getBoard().getNet(id).getPadIds());
            }
        check(pads != null, "the parallel indicator has a branched net");
        SwitchElm any = null;
        for (CircuitElm element : board.getSimulationElements())
            if (element instanceof SwitchElm) any = (SwitchElm) element;
        Vector<CopperCutLink> links = new Vector<CopperCutLink>();
        links.add(new CopperCutLink(netId, any, pads.get(0), pads.get(1)));
        boolean refused = false;
        try { board.declareCopperCutLinks(links); }
        catch (IllegalArgumentException expected) { refused = true; }
        check(refused && board.getCopperCutLinks().isEmpty(), "a branched net takes no cut link");
        for (CircuitElm element : board.getSimulationElements()) element.delete();
    }

    private static CircuitMeasurementEndpoint[] endpoints(GeneratedBoardInstance owner) {
        String[] pads = { "J1.1", "J1.2", "R1.1", "R1.2", "LED1.A", "LED1.K" };
        CircuitMeasurementEndpoint[] result = new CircuitMeasurementEndpoint[pads.length];
        for (int i = 0; i < pads.length; i++) result[i] = owner.getSimulationBindings().getEndpoint(pads[i]);
        return result;
    }

    /** A trace edge of the link's net whose cut really separates the link's two pads. */
    private static String separatingTraceEdge(GeneratedBoardInstance owner, CopperCutLink link) {
        PcbConductorGraph.Snapshot pristine = owner.getPristineConductorGraph().pristine();
        for (PcbConductorGraph.Edge edge : owner.getPristineConductorGraph().getEdges().values())
            if (edge.kind == PcbConductorGraph.Kind.TRACE && edge.netId.equals(link.getNetId()) &&
                    !pristine.withCut(edge.id, true).padsConnected(link.getFirstPadId(), link.getSecondPadId()))
                return edge.id;
        return null;
    }

    private static String firstTraceEdge(GeneratedBoardInstance owner, String netId) {
        for (PcbConductorGraph.Edge edge : owner.getPristineConductorGraph().getEdges().values())
            if (edge.kind == PcbConductorGraph.Kind.TRACE && edge.netId.equals(netId)) return edge.id;
        return null;
    }

    private static double measure(MeterSim sim, GeneratedBoardInstance owner, String redPad, String blackPad) {
        CircuitPostMeasurementEndpoint red = (CircuitPostMeasurementEndpoint)
            owner.getSimulationBindings().getEndpoint(redPad);
        CircuitPostMeasurementEndpoint black = (CircuitPostMeasurementEndpoint)
            owner.getSimulationBindings().getEndpoint(blackPad);
        double value = sim.measureResistance(red, black, OHM);
        settle(sim, owner);
        return value;
    }

    private static void settle(MeterSim sim, GeneratedBoardInstance owner) {
        sim.solverExecutor.invalidate(); sim.analyzeCircuit(); sim.analyzeFlag = false;
        sim.solverExecutor.advanceSteps(8);
        owner.getPhysicalBoardRuntime().observeSimulationTime(sim.t);
        check(sim.stopMessage == null && sim.isGeneratedRuntimeSettled(), "graph settles through the actual solver");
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
