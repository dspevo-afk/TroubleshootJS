package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * IMPORT-1 and IMPORT-2: a pasted DC circuit, with diodes, transistors and capacitors, becomes a
 * board that can be broken and repaired.
 */
public final class ImportedCircuitContractTest {
    static int assertions;
    private static final String FAMILY = ImportedBoardGenerator.FAMILY_ID;

    /** 9 V, a switch, an LED with its resistor, a 470 ohm load and a resistor across the supply. */
    private static final String SWITCHED = "$ 1 0.000005 10.2 50 5 43 5e-11\n" +
        "v 96 256 96 96 0 0 40 9 0 0 0.5\n" +
        "s 96 96 192 96 0 0 false\n" +
        "w 192 96 288 96 0\n" +
        "r 288 96 288 160 0 1000\n" +
        "162 288 160 288 256 2 default-led 1 0 0 0.01\n" +
        "r 192 96 192 256 0 470\n" +
        "r 96 96 96 256 0 10000\n" +
        "w 96 256 192 256 0\n" +
        "w 192 256 288 256 0\n" +
        "g 96 256 96 288 0\n" +
        "o 1 64 0 4099 5 0.1 0 1\n";

    /** 5 V rail feeding two switched LEDs. */
    private static final String TWO_SWITCHES = "R 96 96 96 64 0 0 40 5 0 0 0.5\n" +
        "s 96 96 192 96 0 0 false\n" +
        "s 96 96 96 192 0 1 false\n" +
        "w 192 96 288 96 0\n" +
        "r 288 96 288 160 0 330\n" +
        "162 288 160 288 256 2 default-led 1 0 0 0.01\n" +
        "r 96 192 192 192 0 560\n" +
        "162 192 192 192 256 2 default-led 1 0 0 0.01\n" +
        "w 192 256 288 256 0\n" +
        "g 192 256 192 288 0\n";

    /** Either of two switches side by side lights one LED. */
    private static final String EITHER = "R 96 96 96 64 0 0 40 9 0 0 0.5\n" +
        "s 96 96 192 96 0 1 false\n" +
        "w 96 96 96 144 0\n" +
        "s 96 144 192 144 0 1 false\n" +
        "w 192 144 192 96 0\n" +
        "r 192 96 288 96 0 1000\n" +
        "162 288 96 288 192 2 default-led 1 0 0 0.01\n" +
        "g 288 192 288 224 0\n";

    /** S1 lights both LEDs through D1; S2 lights only LED2, because D1 blocks the way back. */
    private static final String STEERED = "v 96 256 96 96 0 0 40 9 0 0 0.5\n" +
        "s 96 96 192 96 0 1 false\n" +
        "s 96 96 96 176 0 1 false\n" +
        "r 192 96 192 176 0 1000\n" +
        "162 192 176 192 256 2 default-led 1 0 0 0.01\n" +
        "d 192 96 288 176 2 default\n" +
        "w 96 176 288 176 0\n" +
        "r 288 176 352 176 0 1000\n" +
        "162 352 176 352 256 2 default-led 1 0 0 0.01\n" +
        "w 96 256 192 256 0\n" +
        "w 192 256 352 256 0\n" +
        "g 96 256 96 288 0\n";

    /** S1 turns an NPN on, which lights LED1 from the supply. */
    private static final String TRANSISTOR = "v 96 320 96 96 0 0 40 9 0 0 0.5\n" +
        "s 96 96 192 96 0 1 false\n" +
        "r 192 96 192 208 0 10000\n" +
        "w 192 208 256 208 0\n" +
        "t 256 208 320 208 0 1 0.6 -8 100 default\n" +
        "r 256 208 256 320 0 47000\n" +
        "w 96 96 320 96 0\n" +
        "r 320 96 320 144 0 1000\n" +
        "162 320 144 320 192 2 default-led 1 0 0 0.01\n" +
        "w 320 224 320 320 0\n" +
        "w 96 320 256 320 0\n" +
        "w 256 320 320 320 0\n" +
        "g 96 320 96 352 0\n";

    /** The same transistor, held back while C1 charges: LED1 comes on a moment after S1 closes. */
    private static final String DELAYED = "v 96 320 96 96 0 0 40 9 0 0 0.5\n" +
        "s 96 96 160 96 0 1 false\n" +
        "r 160 96 160 208 0 4700\n" +
        "209 160 208 160 320 4 0.00022 0.001 0.001 1\n" +
        "w 160 208 208 208 0\n" +
        "r 208 208 208 320 0 1200\n" +
        "r 208 208 256 208 0 10000\n" +
        "t 256 208 320 208 0 1 0.6 -8 100 default\n" +
        "w 96 96 320 96 0\n" +
        "r 320 96 320 144 0 1000\n" +
        "162 320 144 320 192 2 default-led 1 0 0 0.01\n" +
        "w 320 224 320 320 0\n" +
        "w 96 320 160 320 0\n" +
        "w 160 320 208 320 0\n" +
        "w 208 320 320 320 0\n" +
        "g 96 320 96 352 0\n";

    /** C1 passes a pulse to the transistor, so LED1 flashes when S1 closes and then goes out. */
    private static final String FLASH = "v 96 320 96 96 0 0 40 9 0 0 0.5\n" +
        "s 96 96 160 96 0 1 false\n" +
        "r 160 96 160 320 0 1000\n" +
        "209 160 96 208 208 4 0.000033 0 0 1\n" +
        "r 208 208 256 208 0 4700\n" +
        "r 256 208 256 320 0 1000\n" +
        "t 256 208 320 208 0 1 0 0 100 default\n" +
        "w 96 96 96 64 0\n" +
        "w 96 64 320 64 0\n" +
        "r 320 64 320 144 0 1000\n" +
        "162 320 144 320 192 2 default-led 1 0 0 0.01\n" +
        "w 320 224 320 320 0\n" +
        "w 96 320 160 320 0\n" +
        "w 160 320 256 320 0\n" +
        "w 256 320 320 320 0\n" +
        "g 96 320 96 352 0\n";

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim;
        try {
            CirSim sim = configure(new Q30ServiceFlowContractTest.NativeServiceCirSim());
            reading();
            rejections();
            checking(sim);
            preparingAndPlaying(SWITCHED, "R2", "11/00", new String[] { "R1", "LED1" });
            preparingAndPlaying(TWO_SWITCHES, "", "10/00/11/01", new String[] { "R1", "R2", "LED1", "LED2" });
            preparingAndPlaying(EITHER, "", "0/1/1/1", new String[] { "R1", "LED1" });
            transistorPosts(sim);
            newParts();
            newChecks();
            preparingAndPlaying(STEERED, "", "00/11/01/11",
                new String[] { "R1", "R2", "LED1", "LED2", "D1", "D1!" });
            preparingAndPlaying(TRANSISTOR, "", "0/1", new String[] { "R1", "R3", "LED1", "Q1" });
            preparingAndPlaying(DELAYED, "", "0/d",
                new String[] { "R1", "R3", "R4", "LED1", "Q1", "C1", "C1!" });
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: imported circuit contracts assertions=" + assertions);
    }

    private static void reading() {
        ImportedCircuit circuit = ImportedCircuit.read(SWITCHED);
        check(circuit.problems().isEmpty(), "the sample reads cleanly: " + circuit.problems());
        check(circuit.elements().size() == 12, "every line is accounted for: " + circuit.elements().size());
        check("R1".equals(circuit.ofKind(ImportedCircuit.Kind.RESISTOR).get(0).id) &&
            circuit.ofKind(ImportedCircuit.Kind.RESISTOR).size() == 3, "resistors are named in order");
        check(circuit.netCount() == 4, "wires and ground join into four nets: " + circuit.netCount());
        ImportedDesign design = ImportedDesign.of(circuit, "R2");
        check(design.volts == 9 && design.resistors.size() == 2 && design.loads.size() == 1,
            "roles come from the drawing and the author");
        check("VCC".equals(design.net(circuit.element("S1"), 0)) &&
            "GND".equals(design.net(circuit.element("LED1"), 1)), "the supply names its nets");
        check("J2".equals(design.connector(circuit.element("S1"))) &&
            "J3".equals(design.connector(circuit.element("R2"))), "off-board parts get connectors");
        check("S1 closed".equals(design.stateLabel(0)) && "S1 open".equals(design.stateLabel(1)),
            "position 0 is the circuit as drawn");
        design.expect("11/00");
        String identity = design.identity();
        design.expect("10/00");
        check(!identity.equals(design.identity()), "declarations are part of the design's identity");
        ImportedDesign other = ImportedDesign.of(
            ImportedCircuit.read(SWITCHED.replace("1000", "1200")), "R2");
        other.expect("11/00");
        check(!identity.equals(other.identity()), "so is the source text");
    }

    /** The reader places an NPN's collector and emitter exactly where CircuitJS does. */
    private static void transistorPosts(CirSim sim) {
        int[][] ends = { { 64, 0 }, { -64, 0 }, { 0, 64 }, { 0, -64 }, { 96, 48 } };
        for (int[] end : ends)
            for (int flip = 0; flip < 2; flip++) {
                NTransistorElm element = new NTransistorElm(256, 256);
                element.x2 = 256 + end[0]; element.y2 = 256 + end[1];
                element.flags = flip;
                element.setPoints();
                String line = "t 256 256 " + element.x2 + " " + element.y2 + " " + flip +
                    " 1 0 0 100 default\n";
                // A wire to each leg joins it only if the reader put the post in the same place.
                Point collector = element.getPost(1), emitter = element.getPost(2);
                ImportedCircuit circuit = ImportedCircuit.read(line +
                    "w " + collector.x + " " + collector.y + " 800 800 0\n" +
                    "w " + emitter.x + " " + emitter.y + " 900 900 0\n");
                check(circuit.netCount() == 3, "legs of " + line);
                element.delete();
            }
    }

    private static void newParts() {
        ImportedCircuit circuit = ImportedCircuit.read(DELAYED);
        check(circuit.problems().isEmpty(), "the timer reads cleanly: " + circuit.problems());
        ImportedDesign design = ImportedDesign.of(circuit, "");
        check(design.timed() && design.transistors.size() == 1 && design.capacitors.get(0).polarized,
            "the timer has a transistor and a polarized capacitor");
        check(ImportedDesign.of(ImportedCircuit.read(TRANSISTOR), "").timed() == false,
            "no capacitor, no timing");
        rejected(TRANSISTOR.replace("t 256 208 320 208 0 1", "t 256 208 320 208 0 -1"), "", "PNP");
        rejected(TRANSISTOR.replace("-8 100 default", "-8 200 default"), "", "gain of 100");
        rejected(TRANSISTOR.replace("100 default", "100 spice-default"), "", "default transistor");
        rejected(STEERED.replace("176 2 default\n", "176 2 1N4148\n"), "", "default silicon diode");
        rejected(DELAYED.replace("0.00022 ", "0.0001 "), "", "1, 33 and 220 uF");
        rejected(DELAYED.replace("209 160 208 160 320 4 0.00022 0.001 0.001 1",
            "c 160 208 160 320 0 0.00001 0 0"), "", "10 nF, 100 nF and 1 uF");
        refusedByChecking(TRANSISTOR, "", "0/d", "Only a circuit with a capacitor");
    }

    private static void newChecks() {
        // A diode drawn the wrong way round stays that way, so the circuit does not do what was said.
        refusedByChecking(STEERED.replace("d 192 96 288 176", "d 288 176 192 96"), "", "00/11/01/11",
            "but in this circuit it is");
        refusedByChecking(DELAYED, "", "0/1", "it is on after a moment");
        refusedByChecking(TRANSISTOR, "", "1/1", "it is off");
        // Without R2 the capacitor cannot empty below the transistor's own drop.
        refusedByChecking(DELAYED.replace("r 208 208 208 320 0 1200\n", ""), "", "0/d", "keep its charge");
        // A long flash is still fading half a second after switch-on.
        refusedByChecking(FLASH.replace("r 208 208 256 208 0 4700", "r 208 208 256 208 0 10000")
            .replace("r 256 208 256 320 0 1000", "r 256 208 256 320 0 10000"), "", "0/b",
            "still changing");
        refusedByChecking(DELAYED.replace("209 160 208 160 320", "209 160 320 160 208"), "", "0/d",
            "backwards");
        ImportedAnalysis delayed = analysis(DELAYED, "", "0/d");
        boolean early = false;
        for (ImportedAnalysis.Complaint complaint : delayed.complaints)
            early |= complaint.wrong == ImportedAnalysis.Wrong.EARLY;
        check(early, "a broken-off capacitor makes the LED come on at once");
        check(named(delayed.harmless).contains("R2"),
            "a failure that would trap the charge is left out: " + named(delayed.harmless));
        ImportedAnalysis flash = analysis(FLASH, "", "0/b");
        check(!flash.faults.isEmpty(), "the flashing circuit has faults: " + named(flash.faults));
    }

    static Vector<String> named(Vector<ImportedAnalysis.Failure> failures) {
        Vector<String> result = new Vector<String>();
        for (ImportedAnalysis.Failure failure : failures)
            result.add(failure.componentId + (failure.shorted ? "!" : ""));
        return result;
    }

    private static void rejections() {
        rejected(SWITCHED + "l 288 160 288 256 0 0.001 0\n", "R2", "Inductor is not supported");
        rejected(SWITCHED.replace("0 0 40 9", "0 1 40 9"), "R2", "Only a steady DC source");
        rejected(TWO_SWITCHES.replaceFirst("0 1 false", "0 1 true"), "",
            "Push buttons and switches together");
        rejected(SWITCHED.replace("0 1000", "0 1100"), "R2", "E12");
        rejected(SWITCHED.replace("default-led", "fancy-led"), "R2", "default LED model");
        rejected(SWITCHED + "v 400 256 400 96 0 0 40 5 0 0 0.5\n", "R2", "A supply is not connected");
        rejected(SWITCHED + "v 400 256 400 96 0 0 40 5 0 0 0.5\nv 500 256 500 96 0 0 40 5 0 0 0.5\n",
            "R2", "at most two DC sources");
        rejected(SWITCHED.replace("v 96 256 96 96 0 0 40 9 0 0 0.5\n", ""), "R2", "Add one DC voltage source");
        rejected(SWITCHED.replace("g 96 256 96 288 0", "g 96 96 96 64 0"), "R2", "negative side");
        rejected(SWITCHED + "r 288 160 400 160 0 1000\n", "R2", "loose end");
        rejected(SWITCHED + "r 192 256 288 256 0 1000\n", "R2", "shorted by a wire");
        rejected(SWITCHED, "LED1", "Only a resistor can be marked");
        rejected(TWO_SWITCHES.replace("g 192 256 192 288 0\n", ""), "", "needs a ground symbol");
        rejected("this is not a circuit\n", "", "not a circuit element");
        boolean refused = false;
        try { ImportedCircuit.read(new String(new char[ImportedCircuit.MAX_CHARACTERS + 1])); }
        catch (IllegalArgumentException expected) { refused = true; }
        check(refused, "an oversized paste is refused");
    }

    static void rejected(String text, String loads, String reason) {
        try {
            ImportedDesign.of(ImportedCircuit.read(text), loads);
        } catch (IllegalArgumentException refusal) {
            check(refusal.getMessage().indexOf(reason) >= 0,
                "expected '" + reason + "' but was: " + refusal.getMessage());
            return;
        }
        throw new AssertionError("accepted although expected: " + reason);
    }

    static ImportedAnalysis analysis(String text, String loads, String expect) {
        ImportedDesign design = ImportedDesign.of(ImportedCircuit.read(text), loads);
        design.expect(expect);
        return ImportedAnalysis.run(design);
    }

    static void refusedByChecking(String text, String loads, String expect, String reason) {
        try {
            analysis(text, loads, expect);
        } catch (IllegalArgumentException refusal) {
            check(refusal.getMessage().indexOf(reason) >= 0,
                "expected '" + reason + "' but was: " + refusal.getMessage());
            return;
        }
        throw new AssertionError("accepted although expected: " + reason);
    }

    private static void checking(CirSim sim) {
        CirSim singleton = CirSim.theSim;
        ImportedAnalysis result = analysis(SWITCHED, "R2", "11/00");
        check(CircuitElm.sim == sim && CirSim.theSim == singleton, "checking leaves the live simulator alone");
        check("[R1, LED1]".equals(named(result.faults).toString()),
            "parts that matter: " + named(result.faults));
        check("[R3]".equals(named(result.harmless).toString()),
            "the resistor across the supply cannot show: " + named(result.harmless));
        check(result.healthy[0][1][0] > .005 && result.healthy[0][1][0] < .009, "LED current " +
            result.healthy[0][1][0]);
        check(result.healthy[0][1][1] > 8.8, "load volts " + result.healthy[0][1][1]);
        check(result.complaints.size() == 1 && result.complaints.get(0).wrong ==
            ImportedAnalysis.Wrong.DARK, "both faults leave the LED dark");
        refusedByChecking(SWITCHED, "R2", "10/00", "should be off, but in this circuit it is on");
        refusedByChecking(SWITCHED, "R2", "11/11", "should be on, but in this circuit it is off");
        refusedByChecking(TWO_SWITCHES.replace("0 330", "0 82"), "", "10/00/11/01", "too much current");
        refusedByChecking(SWITCHED.replace("0 470", "0 220"), "", "1/0", "too hot");
    }

    static void preparingAndPlaying(String text, String loads, String expect, String[] parts) {
        ImportedAnalysis result = analysis(text, loads, expect);
        check(result.faults.size() == parts.length, "admitted faults: " + named(result.faults));
        PlayerFamilyCatalog.importFamily(new ImportedFamilyCapability(result));
        check(PlayerFamilyCatalog.isRegistered(FAMILY) &&
            "Imported circuit".equals(PlayerFamilyCatalog.name(FAMILY)), "the import is a board family");
        long longest = 0;
        for (long seed = 0; seed < 8; seed++) {
            long started = System.currentTimeMillis();
            GeneratedBoardInstance owner = prepare(seed);
            longest = Math.max(longest, System.currentTimeMillis() - started);
            check(FAMILY.equals(owner.getCircuitFamilyId()), "board " + seed + " is the import");
            owner.getPcbLayout().validateGeometry(owner.getBoard());
            // The fault proof only runs in the rendered game; its size has to fit the job there.
            int steps = GeneratedDiagnosticProofService.minimumWorkUnits(owner, false);
            long other = owner.getTemporalBehavior() == null ? 5 : 4 +
                GeneratedRuntimeDeveloperSettlement.requiredProfileWorkUnits(owner.getTemporalBehavior(),
                    GeneratedTemporalBehavior.Profile.HEALTHY) +
                GeneratedRuntimeDeveloperSettlement.requiredProfileWorkUnits(owner.getTemporalBehavior(),
                    GeneratedTemporalBehavior.Profile.FAULTED);
            check(steps <= GenerationCoordinator.MAX_JOB_STEPS - other,
                "the proof fits the generation budget: " + steps + " + " + other);
            if (seed == 0) System.out.println("IMPORT_PROOF faults=" + parts.length + " units=" + steps);
        }
        System.out.println("IMPORT_PREPARE faults=" + parts.length + " seeds=8 longestMillis=" + longest);
        playEveryFault(result, parts);
    }

    /** Each listed failure shows on the built board and goes away when the part is replaced. */
    static void playEveryFault(ImportedAnalysis result, String[] parts) {
        ImportedBoardGenerator generator = new ImportedBoardGenerator(result);
        for (String part : parts) {
            String key = null;
            Fixture probe = install(generator, 3L, null);
            try {
                for (GeneratedFaultCandidate candidate : probe.owner.getFaultCandidates())
                    if (candidate.getHypothesisKey().contains(faultId(part)))
                        key = candidate.getHypothesisKey();
            } finally { detach(probe); }
            check(key != null, part + " is a hypothesis");
            faultAndRepair(generator, key, part);
        }
    }

    /** "R1" opens, "C1!" shorts, "U1:2" is a chip's second half and "K1:C" a relay's contact. */
    private static String faultId(String part) {
        boolean contact = part.endsWith(":C");
        return ImportedBoardGenerator.faultId(new ImportedAnalysis.Failure(
            part.replace("!", "").split(":")[0], part.endsWith("!"),
            part.indexOf(':') < 0 || contact ? -1 : part.charAt(part.length() - 1) - '1', contact));
    }

    private static void faultAndRepair(ImportedBoardGenerator generator, String key, String part) {
        Fixture f = install(generator, 3L, key);
        try {
            check(f.state.sweepHealthy(f.sim, f.owner), "healthy before the fault: " + part);
            f.owner.getFaultBinding().setApplied(true);
            check(!f.state.sweepHealthy(f.sim, f.owner), part + " changes what the board does");
            int complaints = 0;
            for (GeneratedScenario<GeneratedObservedBehavior> scenario :
                    f.owner.getChallengeDefinition().getScenarioCatalog().getCandidates())
                if (scenario.isCompatible(f.owner, f.sim.boardModificationController,
                        BoardPowerState.POWERED)) complaints++;
            check(complaints >= 1, part + " has a complaint the customer can report");
            String slot = part.replace("!", "").split(":")[0];
            if (part.startsWith("D")) {
                swap(f, slot, DiodeReplacementCatalog.REVERSED);
                check(!f.state.sweepHealthy(f.sim, f.owner), "a diode fitted backwards does not pass");
                swap(f, slot, DiodeReplacementCatalog.CORRECT);
            } else if (part.startsWith("Q")) swap(f, slot, NpnReplacementCatalog.CORRECT);
            else if (part.startsWith("C")) {
                swap(f, slot, CapacitorReplacementCatalog.WRONG_LOW);
                check(!f.state.sweepHealthy(f.sim, f.owner), "a much smaller capacitor does not pass");
                swap(f, slot, CapacitorReplacementCatalog.WRONG_HIGH);
            } else if (part.startsWith("R")) {
                double ohms = StandardPhysicalDefinitionProviders.RESISTOR
                    .require(f.owner.getPhysicalSpecifications(), part).getNominalResistanceOhms();
                swap(f, part, "R_CATALOG_1000000");
                check(!f.state.sweepHealthy(f.sim, f.owner), "a much larger resistor does not pass: " + part);
                swap(f, part, "R_CATALOG_" + (long) ohms);
            } else if (part.startsWith("K")) {
                boolean low = ((RelaySpecification) f.owner.getPhysicalSpecifications()
                    .getSpecification(slot)).nominalVolts == 5;
                if (low) {
                    swap(f, slot, ReplaceableRelayCapability.COIL_12V);
                    check(!f.state.sweepHealthy(f.sim, f.owner), "a 12 V coil does not pull in on 5 V");
                }
                swap(f, slot, low ? ReplaceableRelayCapability.COIL_5V :
                    ReplaceableRelayCapability.COIL_12V);
            } else if (part.startsWith("U")) {
                swap(f, "U1", ((PoweredChipSpecification) f.owner.getPhysicalSpecifications()
                    .getSpecification("U1")).getSpecificationId() + "_STANDARD");
            } else swap(f, part, LedReplacementCatalog.CORRECT);
            check(f.state.sweepHealthy(f.sim, f.owner), "the right part repairs " + part);
        } finally { detach(f); }
    }

    private static void swap(Fixture f, String slot, String catalogId) {
        f.sim.analyzeFlag = false;
        setPower(f, BoardPowerState.UNPOWERED);
        // A relay coil has to lose its current before anything may be lifted.
        if (f.owner.getPhysicalBoardRuntime().getCapability(MotorRelayReadiness.ID) != null) {
            f.sim.analyzeCircuit();
            f.sim.solverExecutor.advanceFor(.05);
        }
        PhysicalSlotMutationProvider provider =
            f.owner.getPhysicalBoardRuntime().getMutationProvider(slot);
        if (f.owner.getPhysicalBoardRuntime().getInstalledPart(slot) != null)
            check(provider.removeInstalledPart(), slot + " lifts out");
        f.sim.analyzeFlag = false;
        f.sim.generatedBoardVerificationPending = false;
        check(provider.installNewFromCatalog(catalogId), catalogId + " installs");
        f.sim.analyzeFlag = false;
        f.sim.generatedBoardVerificationPending = false;
        setPower(f, BoardPowerState.POWERED);
    }

    static GeneratedBoardInstance prepare(long seed) {
        GenerationRequest request = PlayerLaunchRequest.random(FAMILY, Long.toString(seed),
            PlayerFamilyCatalog.candidateProfile(FAMILY).name())
            .generation().candidate(0);
        check(request.canonical().indexOf("fnv1a=") > 0, "the request names the design");
        GenerationRequest.ConstructionSession session =
            request.resolve(new GenerationRequest.PlanCache()).beginConstruction();
        while (!session.advance()) { }
        return session.result().instance;
    }

    private static void setPower(Fixture f, BoardPowerState state) {
        f.sim.setBoardPowerStateForGeneratedTemporalProfile(state);
    }

    static CirSim configure(CirSim sim) {
        Q30ServiceFlowContractTest.configureSimulator(sim);
        CircuitElm.sim = sim;
        return sim;
    }

    /** The simulator is installed first: CircuitJS models capture it when constructed. */
    private static Fixture install(ImportedBoardGenerator generator, long seed, String hypothesis) {
        Q30ServiceFlowContractTest.NativeServiceCirSim sim =
            new Q30ServiceFlowContractTest.NativeServiceCirSim();
        configure(sim);
        GeneratedBoardInstance owner = hypothesis == null ? generator.generate(seed) :
            generator.generate(seed, hypothesis);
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
        // The game refuses a board whose copper and solver nodes disagree.
        owner.getPhysicalBoardRuntime().validateCommittedState(owner, modifications, sim.elmList);
        PcbConductorProjection.audit(owner, sim.elmList);
        // The diagnostic proof has to be well formed; its readings need the rendered board.
        GeneratedDiagnosticSolvabilityAdmission.validateStructural(owner);
        GeneratedDiagnosticObservationExecutor.validateAvailability(owner,
            owner.getDiagnosticProvider().getObservationProgram());
        assertions++;
        return new Fixture(sim, owner, (ImportedFamilyState) owner.getFamilyState());
    }

    private static void detach(Fixture f) {
        f.owner.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : f.owner.getSimulationElements()) {
            f.sim.elmList.remove(element);
            element.delete();
        }
    }

    static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }

    private static final class Fixture {
        final CirSim sim;
        final GeneratedBoardInstance owner;
        final ImportedFamilyState state;
        Fixture(CirSim sim, GeneratedBoardInstance owner, ImportedFamilyState state) {
            this.sim = sim; this.owner = owner; this.state = state;
        }
    }
}
