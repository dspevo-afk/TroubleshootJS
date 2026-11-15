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
                        PlayerLaunchRequest.parse("tsj-alpha/7/EASY/LED_TRACE_REPAIR/" + seed), journal, "contract");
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
        } finally {
            CircuitElm.sim = prior; CirSim.theSim = singleton;
        }
        System.out.println("PASS: E08 trace repair contracts assertions=" + assertions);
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
