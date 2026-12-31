package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** Focused F3 regressions against the production candidate/admission seams. */
public final class A02CandidateContractTest {
    private static final String FAMILY = "A02_F3_FIXTURE";

    public static void main(String[] args) {
        testPredicateCases();
        testMixedSelectionUsesAdmittedPopulation();
        testEmptyPopulationFailsExplicitly();
        testSameOwnerHypothesesRemainDistinct();
        testDuplicateAndConflictingKeysFailClosed();
        testContractAndProofPopulationUseKeys();
        testCanonicalKeyIsRuntimeStable();
        testActualRouteRegenerationAndLayoutVersion();
        testProofPopulationDivergenceFailsClosed();
        System.out.println("PASS: A02CandidateContractTest");
    }

    static final int CORPUS_PARTS = 2;

    private static void testPredicateCases() {
        require(!GeneratedFaultServiceabilityAdmission.isAdmitted(null),
            "null candidate was admitted");
        GeneratedFaultServiceability valid = validServiceability("R1");
        GeneratedFault fault = fault("F3_VALID", GeneratedFaultType.RESISTOR_OPEN, "R1");
        GeneratedFaultCandidate incompatible = candidate(fault, valid, false);
        require(!incompatible.isAdmitted() &&
                !GeneratedFaultServiceabilityAdmission.isAdmitted(incompatible),
            "incompatible candidate was admitted");

        GeneratedFaultBinding missingBinding = new GeneratedFaultBinding(fault,
            new SwitchOpenFaultEffect(new SwitchElm(0, 0)), null);
        GeneratedFaultCandidate missing = new GeneratedFaultCandidate(missingBinding, true);
        require(!missing.isAdmitted() &&
                !GeneratedFaultServiceabilityAdmission.isAdmitted(missing),
            "candidate without serviceability was admitted");

        GeneratedFaultCandidate noRepair = candidate(fault, nonAdmissibleServiceability("R1"), true);
        require(!noRepair.isAdmitted() &&
                !GeneratedFaultServiceabilityAdmission.isAdmitted(noRepair),
            "candidate with non-admissible serviceability was admitted");

        GeneratedFaultCandidate admitted = candidate(fault, valid, true);
        require(admitted.isAdmitted() &&
                GeneratedFaultServiceabilityAdmission.isAdmitted(admitted),
            "compatible candidate with admissible serviceability was rejected");
    }

    private static void testMixedSelectionUsesAdmittedPopulation() {
        Vector<GeneratedFaultCandidate> mixed = new Vector<GeneratedFaultCandidate>();
        mixed.add(candidate(fault("F3_BAD_OPEN", GeneratedFaultType.RESISTOR_OPEN, "RBAD"),
            nonAdmissibleServiceability("RBAD"), true));
        GeneratedFaultCandidate good = candidate(
            fault("F3_GOOD_OPEN", GeneratedFaultType.RESISTOR_OPEN, "RGOOD"),
            validServiceability("RGOOD"), true);
        mixed.add(good);

        require(GeneratedFaultServiceabilityAdmission.getAdmittedCandidateCount(mixed) == 1,
            "mixed candidate count included an unserviceable candidate");
        require(GeneratedFaultServiceabilityAdmission.getPhysicalOwnerCount(mixed) == 1,
            "mixed owner count included an unserviceable candidate");
        require(GeneratedFaultEngine.select(0, mixed) == good,
            "seeded selection did not exclude an unserviceable candidate");
        require(GeneratedFaultEngine.select(GeneratedFaultType.RESISTOR_OPEN, mixed) == good,
            "type selection did not exclude an unserviceable candidate");
        require(GeneratedFaultEngine.selectHypothesis(good.getHypothesisKey(), mixed) == good,
            "hypothesis selection did not use the admitted population");
    }

    private static void testEmptyPopulationFailsExplicitly() {
        try {
            GeneratedFaultEngine.select(0, new Vector<GeneratedFaultCandidate>());
            throw new AssertionError("empty admitted population was selectable");
        } catch (IllegalStateException expected) {
            require(expected.getMessage().indexOf("No serviceable") >= 0,
                "empty selection rejection was not explicit");
        }
        Vector<GeneratedFaultCandidate> onlyInvalid = new Vector<GeneratedFaultCandidate>();
        onlyInvalid.add(candidate(fault("F3_INVALID", GeneratedFaultType.RESISTOR_OPEN, "R1"),
            nonAdmissibleServiceability("R1"), true));
        try {
            GeneratedFaultEngine.select(0, onlyInvalid);
            throw new AssertionError("all-invalid population was selectable");
        } catch (IllegalStateException expected) {
            require(expected.getMessage().indexOf("No serviceable") >= 0,
                "all-invalid selection rejection was not explicit");
        }
    }

    private static void testSameOwnerHypothesesRemainDistinct() {
        GeneratedFaultCandidate open = candidate(
            fault("F3_R1_OPEN", GeneratedFaultType.RESISTOR_OPEN, "R1"),
            validServiceability("R1"), true);
        GeneratedFaultCandidate incorrect = candidate(
            new GeneratedFault("F3_R1_INCORRECT", GeneratedFaultType.RESISTOR_INCORRECT_VALUE,
                "R1", FAMILY, 17, 330, 33000), validServiceability("R1"), true);
        require(!open.getHypothesisKey().equals(incorrect.getHypothesisKey()),
            "same-owner hypotheses share a semantic key");
        Vector<GeneratedFaultCandidate> candidates = vector(open, incorrect);
        require(GeneratedFaultServiceabilityAdmission.getAdmittedCandidateCount(candidates) == 2,
            "same-owner hypotheses were collapsed in the count");
        require(GeneratedFaultServiceabilityAdmission.getPhysicalOwnerCount(candidates) == 1,
            "same-owner hypotheses changed physical-owner count");
        require(GeneratedFaultEngine.selectHypothesis(open.getHypothesisKey(), candidates) == open &&
                GeneratedFaultEngine.selectHypothesis(incorrect.getHypothesisKey(), candidates) == incorrect,
            "same-owner hypotheses were not independently selectable");
        Vector<String> keys = GeneratedFaultServiceabilityAdmission.getHypothesisKeys(candidates);
        require(keys.size() == 2 && keys.contains(open.getHypothesisKey()) &&
                keys.contains(incorrect.getHypothesisKey()),
            "same-owner hypotheses disappeared from the proof population");
    }

    private static void testDuplicateAndConflictingKeysFailClosed() {
        GeneratedFault duplicateFault = fault("F3_DUPLICATE", GeneratedFaultType.RESISTOR_OPEN, "R1");
        Vector<GeneratedFaultCandidate> duplicates = vector(
            candidate(duplicateFault, validServiceability("R1"), true),
            candidate(fault("F3_DUPLICATE", GeneratedFaultType.RESISTOR_OPEN, "R1"),
                validServiceability("R1"), true));
        expectDuplicate(duplicates, "exact duplicate hypothesis key");

        // The fault identity is the same, while the physical serviceability
        // record points at a different owner.  The key collision is therefore
        // a conflicting record and must not be resolved by collection order.
        Vector<GeneratedFaultCandidate> conflict = vector(
            candidate(fault("F3_CONFLICT", GeneratedFaultType.RESISTOR_OPEN, "R1"),
                validServiceability("R1"), true),
            candidate(fault("F3_CONFLICT", GeneratedFaultType.RESISTOR_OPEN, "R1"),
                validServiceability("R2"), true));
        expectDuplicate(conflict, "conflicting hypothesis key");
    }

    private static void testContractAndProofPopulationUseKeys() {
        GeneratedFaultCandidate open = candidate(
            fault("F3_CONTRACT_OPEN", GeneratedFaultType.RESISTOR_OPEN, "R1"),
            validServiceability("R1"), true);
        GeneratedFaultCandidate incorrect = candidate(
            new GeneratedFault("F3_CONTRACT_INCORRECT",
                GeneratedFaultType.RESISTOR_INCORRECT_VALUE, "R1", FAMILY, 0, 680, 68000),
            validServiceability("R1"), true);
        Vector<GeneratedFaultCandidate> candidates = vector(open, incorrect);
        GeneratedDiagnosticSolvabilityContract contract =
            GeneratedDiagnosticSolvabilityContract.forDeveloperFixture(
                FAMILY, "A02_TOPOLOGY", 0, candidates);
        Vector<String> expected = GeneratedFaultServiceabilityAdmission.getHypothesisKeys(candidates);
        require(contract.getAdmittedCandidateCount() == 2 &&
                contract.getAdmittedPhysicalOwnerCount() == 1 &&
                contract.getHypothesisKeys().equals(expected),
            "contract population diverged from canonical admitted keys");

        Vector<GeneratedFaultCandidate> reversed = vector(incorrect, open);
        require(GeneratedFaultServiceabilityAdmission.getHypothesisKeys(reversed).equals(expected),
            "hypothesis identity depended on collection order");
    }

    private static void testCanonicalKeyIsRuntimeStable() {
        GeneratedFault fault = new GeneratedFault("F3_KEY_BITS",
            GeneratedFaultType.RESISTOR_INCORRECT_VALUE, "R1", FAMILY, 0,
            330.0, 270.5);
        // The key deliberately uses IEEE-754 bits so this exact fixture has
        // one spelling under JDK8 and the bundled GWT2.7 emulation.
        require(fault.getHypothesisKey().equals(
            "fault-hypothesis-v1|14:A02_F3_FIXTURE24:RESISTOR_INCORRECT_VALUE" +
            "2:R111:F3_KEY_BITS19:464451303758626816019:4643466302516625408"),
            "hypothesis key used a runtime-dependent decimal spelling");
    }

    private static void testActualRouteRegenerationAndLayoutVersion() {
        // CircuitElm.drag uses the production simulator's grid owner.  Set up
        // the same minimal runtime context as the native geometry contract so
        // these calls exercise the real generators rather than a test model.
        CirSim sim = new CirSim();
        sim.gridSize = 16;
        sim.gridMask = ~(sim.gridSize - 1);
        sim.gridRound = sim.gridSize / 2 - 1;
        CircuitElm.sim = sim;
        GeneratedBoardInstance current = QuickPlayFamilyRegistry.generate(
            QuickPlayFamilyRegistry.LED_INDICATOR, 0);
        Vector<GeneratedBoardInstance> replays = new Vector<GeneratedBoardInstance>();
        try {
            testActualOwnerEnumeration(current);
            Vector<GeneratedFaultCandidate> currentCandidates =
                GeneratedFaultServiceabilityAdmission.getAdmittedCandidates(
                    current.getFaultCandidates());
            require(!currentCandidates.isEmpty(),
                "current production route had no admitted hypotheses");
            for (GeneratedFaultCandidate candidate : currentCandidates) {
                GeneratedBoardInstance replay = regenerate(current, candidate);
                replays.add(replay);
                require(replay.getPcbLayout().getLayoutAlgorithmVersion() ==
                        current.getPcbLayout().getLayoutAlgorithmVersion() &&
                    replay.getFaultBinding().getFault().getHypothesisKey().equals(
                        candidate.getHypothesisKey()),
                    "current proof route changed layout or hypothesis identity");
            }

        } finally {
            dispose(current);
            for (GeneratedBoardInstance replay : replays) dispose(replay);
        }
    }

    /** The current verifier corpus must retain every accepted seed/type case. */
    static void testCurrentDiagnosticCorpus(int part) {
        String[] expected = {
            "LED_INDICATOR/0/RESISTOR_OPEN/R1", "LED_INDICATOR/0/RESISTOR_INCORRECT_VALUE/R1",
            "LED_INDICATOR/0/LED_OPEN/LED1", "DIODE_PROTECTED_INDICATOR/0/DIODE_OPEN/D1",
            "PARALLEL_DUAL_INDICATOR/0/RESISTOR_OPEN/R1",
            "PARALLEL_DUAL_INDICATOR/0/RESISTOR_INCORRECT_VALUE/R1",
            "PARALLEL_DUAL_INDICATOR/0/RESISTOR_OPEN/R2",
            "PARALLEL_DUAL_INDICATOR/0/RESISTOR_INCORRECT_VALUE/R2",
            "RC_DELAY/0/CAPACITOR_OPEN/C1", "RC_DELAY/2/CAPACITOR_SHORT/C1",
            "TIMER_555/0/RESISTOR_INCORRECT_VALUE/RA", "TIMER_555/0/CAPACITOR_SHORT/C1",
            "TIMER_555/0/RESISTOR_OPEN/RA",
            "NPN_LOW_SIDE_SWITCH/0/TRANSISTOR_CE_OPEN/Q1",
            "NPN_LOW_SIDE_SWITCH/1/TRANSISTOR_CE_SHORT/Q1",
            "NPN_LOW_SIDE_SWITCH/2/BASE_RESISTOR_OPEN/RB",
            "NMOS_LOW_SIDE_SWITCH/0/NMOS_DS_OPEN/Q1",
            "NMOS_LOW_SIDE_SWITCH/1/NMOS_DS_SHORT/Q1", "NMOS_LOW_SIDE_SWITCH/2/NMOS_GATE_OPEN/Q1",
            "RELAY_OUTPUT/0/RELAY_COIL_OPEN/K1", "RELAY_OUTPUT/2/RELAY_CONTACT_OPEN/K1",
            "RELAY_OUTPUT/4/BASE_RESISTOR_OPEN/RDRIVE",
            "INTERMITTENT_RELAY/0/RESISTOR_INTERMITTENT_OPEN/RDRIVE",
            "INTERMITTENT_RELAY/2/RELAY_COIL_DROPOUT/K1",
            "INTERMITTENT_RELAY/4/RELAY_CONTACT_INTERMITTENT/K1",
            "WARM_RAIL/0/CAPACITOR_LEAK/C1", "WARM_RAIL/0/DIODE_LEAK/D1",
            "WARM_RAIL/0/DIODE_LEAK/D2",
            "TWIN_LAMP/0/RESISTOR_OPEN/R1/FEED_A_BURNED",
            "TWIN_LAMP/0/RESISTOR_OPEN/R1/FEED_A_OPEN",
            "TWIN_LAMP/0/RESISTOR_OPEN/R2/FEED_B_BURNED",
            "TWIN_LAMP/0/RESISTOR_OPEN/R2/FEED_B_OPEN",
            "TIMED_LAMP/0/CAPACITOR_INCORRECT_VALUE/C1",
            "TIMED_LAMP/0/CAPACITOR_INCORRECT_VALUE/C2",
            "TIMED_LAMP/0/RESISTOR_INCORRECT_VALUE/R1",
            "SENSOR_CONTROL/0/RESISTOR_OPEN/RBIAS",
            "SENSOR_CONTROL/0/RESISTOR_OPEN/RREF",
            "SENSOR_CONTROL/0/RESISTOR_OPEN/RFB",
            "RB15_CONTROL/0/RELAY_COIL_OPEN/K1", "RB15_CONTROL/0/RELAY_CONTACT_OPEN/K1",
            "RB15_CONTROL/0/BASE_RESISTOR_OPEN/RDRIVE",
            "LED_INDICATOR_B/0/TRACE_CRACK/VIN_R1_TRACE", "LED_INDICATOR_B/0/TRACE_CRACK/R1_LED_TRACE",
            "LED_INDICATOR_B/0/RESISTOR_OPEN/R1", "LED_INDICATOR_B/0/LED_OPEN/LED1",
            "LEVEL_MONITOR/0/RESISTOR_OPEN/R1", "LEVEL_MONITOR/0/RESISTOR_OPEN/R2",
            "LEVEL_MONITOR/0/RESISTOR_OPEN/R4", "LEVEL_MONITOR/0/RESISTOR_OPEN/R5",
            "LEVEL_MONITOR/0/LED_OPEN/LED1",
            "LEVEL_MONITOR/0/IC_OUTPUT_OPEN/U1/LEVEL_U1_OUT1_OPEN",
            "LEVEL_MONITOR/0/IC_OUTPUT_OPEN/U1/LEVEL_U1_OUT2_OPEN",
            "DOOR_INTERLOCK/0/RESISTOR_OPEN/R3", "DOOR_INTERLOCK/0/RESISTOR_OPEN/R4",
            "DOOR_INTERLOCK/0/LED_OPEN/LED1", "DOOR_INTERLOCK/0/LED_OPEN/LED2",
            "DOOR_INTERLOCK/0/IC_OUTPUT_OPEN/U1/INTERLOCK_U1_GATE1_OPEN",
            "DOOR_INTERLOCK/0/IC_OUTPUT_OPEN/U1/INTERLOCK_U1_GATE2_OPEN",
            "PUSH_TOGGLE/0/RESISTOR_OPEN/R2", "PUSH_TOGGLE/0/RESISTOR_OPEN/R3",
            "PUSH_TOGGLE/0/RESISTOR_OPEN/R4", "PUSH_TOGGLE/0/CAPACITOR_SHORT/C1",
            "PUSH_TOGGLE/0/LED_OPEN/LED1", "PUSH_TOGGLE/0/LED_OPEN/LED2",
            "PUSH_TOGGLE/0/IC_OUTPUT_OPEN/U1/TOGGLE_U1_Q_OPEN",
            "PUSH_TOGGLE/0/IC_OUTPUT_OPEN/U1/TOGGLE_U1_NQ_OPEN",
            "PUSH_COUNTER/0/RESISTOR_OPEN/R2", "PUSH_COUNTER/0/RESISTOR_OPEN/R3",
            "PUSH_COUNTER/0/RESISTOR_OPEN/R4", "PUSH_COUNTER/0/CAPACITOR_SHORT/C1",
            "PUSH_COUNTER/0/LED_OPEN/LED1", "PUSH_COUNTER/0/LED_OPEN/LED2",
            "PUSH_COUNTER/0/IC_OUTPUT_OPEN/U1/COUNTER_U1_1Q0_OPEN",
            "PUSH_COUNTER/0/IC_OUTPUT_OPEN/U1/COUNTER_U1_1Q1_OPEN",
            "SEGMENT_DISPLAY/0/RESISTOR_OPEN/R1", "SEGMENT_DISPLAY/0/RESISTOR_OPEN/R2",
            "SEGMENT_DISPLAY/0/RESISTOR_OPEN/R3",
            "SEGMENT_DISPLAY/0/DISPLAY_BOND_OPEN/DS1/DISPLAY_DS1_SEGMENT_A_OPEN",
            "SEGMENT_DISPLAY/0/DISPLAY_BOND_OPEN/DS1/DISPLAY_DS1_SEGMENT_B_OPEN",
            "SEGMENT_DISPLAY/0/DISPLAY_BOND_OPEN/DS1/DISPLAY_DS1_SEGMENT_C_OPEN",
            "SEGMENT_DISPLAY/0/DISPLAY_BOND_OPEN/DS1/DISPLAY_DS1_COMMON_OPEN",
            "LAMP_DRIVER/0/RESISTOR_OPEN/R1", "LAMP_DRIVER/0/RESISTOR_OPEN/R2",
            "LAMP_DRIVER/0/RESISTOR_OPEN/R3", "LAMP_DRIVER/0/RESISTOR_OPEN/R4",
            "LAMP_DRIVER/0/LED_OPEN/LED1", "LAMP_DRIVER/0/LED_OPEN/LED2",
            "LAMP_DRIVER/0/IC_OUTPUT_OPEN/U1/DRIVER_U1_CHANNEL1_OPEN",
            "LAMP_DRIVER/0/IC_OUTPUT_OPEN/U1/DRIVER_U1_CHANNEL2_OPEN",
            "SUPPLY_WARNING/0/RESISTOR_OPEN/R2",
            "SUPPLY_WARNING/0/RESISTOR_OPEN/R3",
            "SUPPLY_WARNING/0/LED_OPEN/LED1",
            "SUPPLY_WARNING/0/IC_INTERNAL_FAILURE/U1/WARNING_U1_NEVER_ASSERTS",
            "SUPPLY_WARNING/0/IC_INTERNAL_FAILURE/U1/WARNING_U1_STUCK_ASSERTED",
            "BATTERY_CHECK/0/RESISTOR_OPEN/R1",
            "BATTERY_CHECK/0/RESISTOR_OPEN/R2",
            "BATTERY_CHECK/0/RESISTOR_OPEN/R3",
            "BATTERY_CHECK/0/LED_OPEN/LED1",
            "BATTERY_CHECK/0/IC_INTERNAL_FAILURE/U1/BATTERY_U1_NEVER_CONDUCTS",
            "BATTERY_CHECK/0/IC_INTERNAL_FAILURE/U1/BATTERY_U1_SHORTED",
            "MOTOR_DRIVER/0/RESISTOR_OPEN/R1",
            "MOTOR_DRIVER/0/RESISTOR_OPEN/R2",
            "MOTOR_DRIVER/0/IC_INTERNAL_FAILURE/U1/MOTOR_U1_A_HIGH_OPEN",
            "MOTOR_DRIVER/0/IC_INTERNAL_FAILURE/U1/MOTOR_U1_A_LOW_OPEN",
            "MOTOR_DRIVER/0/IC_INTERNAL_FAILURE/U1/MOTOR_U1_B_HIGH_OPEN",
            "MOTOR_DRIVER/0/IC_INTERNAL_FAILURE/U1/MOTOR_U1_B_LOW_OPEN",
            "MOTOR_REVERSING/0/RELAY_COIL_OPEN/K1",
            "MOTOR_REVERSING/0/RELAY_CONTACT_OPEN/K1",
            "MOTOR_REVERSING/0/RELAY_COIL_OPEN/K2",
            "MOTOR_REVERSING/0/RELAY_CONTACT_OPEN/K2",
            "ALARM_LATCH/0/RESISTOR_OPEN/R1",
            "ALARM_LATCH/0/RESISTOR_OPEN/R2",
            "ALARM_LATCH/0/RESISTOR_OPEN/R3",
            "ALARM_LATCH/0/RESISTOR_OPEN/R4",
            "ALARM_LATCH/0/LED_OPEN/LED1",
            "ALARM_LATCH/0/LED_OPEN/LED2",
            "ALARM_LATCH/0/IC_INTERNAL_FAILURE/U1/ALARM_LATCH_U1_Q_DEAD",
            "ALARM_LATCH/0/IC_INTERNAL_FAILURE/U1/ALARM_LATCH_U1_NQ_DEAD",
            "SHIFT_LIGHT/0/RESISTOR_OPEN/R1",
            "SHIFT_LIGHT/0/RESISTOR_OPEN/R2",
            "SHIFT_LIGHT/0/RESISTOR_OPEN/R3",
            "SHIFT_LIGHT/0/RESISTOR_OPEN/R4",
            "SHIFT_LIGHT/0/LED_OPEN/LED1",
            "SHIFT_LIGHT/0/LED_OPEN/LED2",
            "SHIFT_LIGHT/0/IC_INTERNAL_FAILURE/U1/SHIFT_LIGHT_U1_QA_DEAD",
            "SHIFT_LIGHT/0/IC_INTERNAL_FAILURE/U1/SHIFT_LIGHT_U1_QB_DEAD",
            "JK_CONTROL/0/RESISTOR_OPEN/R1",
            "JK_CONTROL/0/RESISTOR_OPEN/R2",
            "JK_CONTROL/0/RESISTOR_OPEN/R3",
            "JK_CONTROL/0/RESISTOR_OPEN/R4",
            "JK_CONTROL/0/RESISTOR_OPEN/R5",
            "JK_CONTROL/0/LED_OPEN/LED1",
            "JK_CONTROL/0/LED_OPEN/LED2",
            "JK_CONTROL/0/IC_INTERNAL_FAILURE/U1/JK_CONTROL_U1_Q_DEAD",
            "JK_CONTROL/0/IC_INTERNAL_FAILURE/U1/JK_CONTROL_U1_NQ_DEAD",
            "AC_LAMP/0/RESISTOR_OPEN/R1",
            "AC_LAMP/0/RESISTOR_OPEN/R2",
            "AC_LAMP/0/IC_INTERNAL_FAILURE/U1/AC_LAMP_U1_LED_OPEN",
            "AC_LAMP/0/IC_INTERNAL_FAILURE/U1/AC_LAMP_U1_OUTPUT_OPEN",
            "AC_LAMP/0/IC_INTERNAL_FAILURE/Q1/AC_LAMP_Q1_OPEN",
            "AC_LAMP/0/IC_INTERNAL_FAILURE/Q1/AC_LAMP_Q1_SHORT",
            "SIGNAL_AMP/0/RESISTOR_OPEN/R1",
            "SIGNAL_AMP/0/RESISTOR_OPEN/R3",
            "SIGNAL_AMP/0/RESISTOR_OPEN/R4",
            "SIGNAL_AMP/0/CAPACITOR_OPEN/C1",
            "SIGNAL_AMP/0/CAPACITOR_OPEN/C2",
            "SIGNAL_AMP/0/TRANSISTOR_CE_OPEN/Q1",
            "FAN_CONTROLLER/0/RESISTOR_OPEN/R1",
            "FAN_CONTROLLER/0/RESISTOR_OPEN/R3",
            "FAN_CONTROLLER/0/RESISTOR_OPEN/R4",
            "FAN_CONTROLLER/0/RESISTOR_OPEN/R5",
            "FAN_CONTROLLER/0/TRANSISTOR_CE_OPEN/Q1",
            "FAN_CONTROLLER/0/IC_INTERNAL_FAILURE/U1/FAN_U1_OUT_DEAD",
            "FAN_CONTROLLER/0/IC_INTERNAL_FAILURE/U1/FAN_U1_LED_DEAD",
            "SIGNAL_SELECTOR/0/RESISTOR_OPEN/R1",
            "SIGNAL_SELECTOR/0/RESISTOR_OPEN/R2",
            "SIGNAL_SELECTOR/0/LED_OPEN/LED1",
            "SIGNAL_SELECTOR/0/LED_OPEN/LED2",
            "SIGNAL_SELECTOR/0/IC_INTERNAL_FAILURE/U1/SELECTOR_U1_B1_DEAD",
            "SIGNAL_SELECTOR/0/IC_INTERNAL_FAILURE/U1/SELECTOR_U1_B2_DEAD"
        };
        try {
            java.lang.reflect.Method normal = Task41DeveloperVerifier.class
                .getDeclaredMethod("normalRoutes", Vector.class);
            normal.setAccessible(true);
            // Building every family's routes outgrew one bounded run, so the families
            // alternate between the two A02CandidateCorpus suites.
            Vector<String> families = new Vector<String>(), own = new Vector<String>();
            for (String id : QuickPlayFamilyRegistry.getNormalPlayerFamilyIds()) {
                if (families.size() % CORPUS_PARTS == part) own.add(id);
                families.add(id);
            }
            for (String fixture : expected)
                require(families.contains(fixture.substring(0, fixture.indexOf('/'))),
                    "corpus fixture names no normal family: " + fixture);
            Vector<?> routes = (Vector<?>) normal.invoke(null, own);
            Vector<String> actual = new Vector<String>();
            // One family's faults share a fixture board, and routing it again for each would
            // outgrow the bounded run. As the player's own proof does, route it once and offer
            // the frozen layout; only identical parts, nets and seeds can take it.
            String routedFor = null;
            for (Object route : routes) {
                Class<?> routeClass = route.getClass();
                java.lang.reflect.Field family = routeClass.getDeclaredField("familyId");
                java.lang.reflect.Field seed = routeClass.getDeclaredField("seed");
                java.lang.reflect.Field type = routeClass.getDeclaredField("type");
                java.lang.reflect.Field key = routeClass.getDeclaredField("hypothesisKey");
                family.setAccessible(true); seed.setAccessible(true);
                type.setAccessible(true); key.setAccessible(true);
                java.lang.reflect.Method generate = routeClass.getDeclaredMethod("generate");
                generate.setAccessible(true);
                String fixtureBoard = family.get(route) + "/" + seed.get(route);
                boolean sameBoard = fixtureBoard.equals(routedFor);
                if (!sameBoard) ProceduralPcbLayout.endReuse();
                GeneratedBoardInstance regenerated = (GeneratedBoardInstance) generate.invoke(route);
                if (!sameBoard) {
                    ProceduralPcbLayout.beginReuse(regenerated.getPcbLayout(), regenerated.getBoard());
                    routedFor = fixtureBoard;
                }
                try {
                    GeneratedFault fault = regenerated.getFaultBinding().getFault();
                    String fixture = family.get(route) + "/" + seed.get(route) + "/" + type.get(route) + "/" +
                        fault.getTargetComponentId();
                    // A two-unit chip has one dead-output fault per unit on the same part,
                    // a display one open bond per segment, and a twin lamp feed resistor can
                    // be burned by the leak behind it or simply have failed open.
                    if (QuickPlayFamilyRegistry.TWIN_LAMP.equals(family.get(route)) ||
                            fault.getType() == GeneratedFaultType.IC_OUTPUT_OPEN ||
                            fault.getType() == GeneratedFaultType.DISPLAY_BOND_OPEN ||
                            fault.getType() == GeneratedFaultType.IC_INTERNAL_FAILURE) fixture += "/" + fault.getId();
                    require(!actual.contains(fixture), "duplicate corpus fixture: " + fixture);
                    actual.add(fixture);
                    require(key.get(route).equals(regenerated.getFaultBinding().getFault()
                        .getHypothesisKey()), "current corpus regenerated a different hypothesis");
                } finally { dispose(regenerated); }
            }
            ProceduralPcbLayout.endReuse();
            int owned = 0;
            for (String fixture : expected)
                if (own.contains(fixture.substring(0, fixture.indexOf('/')))) {
                    owned++;
                    require(actual.contains(fixture), "missing current corpus fixture: " + fixture);
                }
            require(actual.size() == owned, "current corpus size changed: " + actual);
        } catch (Exception failure) {
            throw new AssertionError("actual current Task41 corpus: " + failure, failure);
        } finally { ProceduralPcbLayout.endReuse(); }
    }

    private static GeneratedBoardInstance regenerate(GeneratedBoardInstance owner,
            GeneratedFaultCandidate candidate) {
        return owner.getDiagnosticProvider().generateHypothesis(candidate);
    }

    /** Exercise the production service actual non-null-owner enumeration with a disposable catalog. */
    @SuppressWarnings("unchecked")
    private static void testActualOwnerEnumeration(GeneratedBoardInstance owner) {
        Vector<GeneratedFaultCandidate> catalog = null;
        Vector<GeneratedFaultCandidate> saved = null;
        try {
            java.lang.reflect.Field catalogField = GeneratedBoardInstance.class
                .getDeclaredField("faultCandidates");
            catalogField.setAccessible(true);
            catalog = (Vector<GeneratedFaultCandidate>) catalogField.get(owner);
            saved = new Vector<GeneratedFaultCandidate>(catalog);
            catalog.clear();
            for (GeneratedFaultCandidate candidate : saved)
                if ("R1".equals(candidate.getFault().getTargetComponentId()) && candidate.isAdmitted())
                    catalog.add(candidate);
            require(catalog.size() == 2 &&
                GeneratedFaultServiceabilityAdmission.getPhysicalOwnerCount(catalog) == 1,
                "real same-owner fixture must contain two supported hypotheses and one owner");
            GeneratedFaultCandidate bad = candidate(new GeneratedFault("F3_BAD_LIVE_OPEN",
                GeneratedFaultType.RESISTOR_OPEN, "R1", owner.getCircuitFamilyId(), owner.getSeed()),
                nonAdmissibleServiceability("R1"), true);
            catalog.add(0, bad);
            Vector<GeneratedFaultCandidate> routes = GeneratedDiagnosticProofService.hypothesesFor(owner);
            Vector<String> actualKeys = new Vector<String>();
            for (GeneratedFaultCandidate candidateRoute : routes) actualKeys.add(candidateRoute.getHypothesisKey());
            java.util.Collections.sort(actualKeys);
            require(actualKeys.equals(GeneratedFaultServiceabilityAdmission.getHypothesisKeys(catalog)) &&
                actualKeys.size() == 2, "actual proof enumeration lost same-owner hypotheses or admitted bad open");
            catalog.clear();
            catalog.add(bad);
            try {
                GeneratedDiagnosticProofService.hypothesesFor(owner);
                throw new AssertionError("empty admitted owner received a detached fallback");
            } catch (IllegalStateException expected) {
                require(expected.getMessage().contains("live owner has no admitted"),
                    "empty live population failed at the wrong boundary");
            }
        } catch (Exception failure) {
            throw new AssertionError("actual owner proof enumeration: " + failure);
        } finally {
            if (catalog != null && saved != null) { catalog.clear(); catalog.addAll(saved); }
        }
    }

    private static void testProofPopulationDivergenceFailsClosed() {
        GeneratedFaultCandidate open = candidate(
            fault("F3_PROOF_OPEN", GeneratedFaultType.RESISTOR_OPEN, "R1"),
            validServiceability("R1"), true);
        GeneratedFaultCandidate incorrect = candidate(
            new GeneratedFault("F3_PROOF_INCORRECT",
                GeneratedFaultType.RESISTOR_INCORRECT_VALUE, "R1", FAMILY, 0,
                680, 68000), validServiceability("R1"), true);
        Vector<GeneratedFaultCandidate> candidates = vector(open, incorrect);
        Vector<String> missing = GeneratedFaultServiceabilityAdmission
            .getHypothesisKeys(candidates);
        missing.remove(0);
        expectPopulationDivergence(candidates, missing, "missing proof hypothesis");

        Vector<String> substituted = GeneratedFaultServiceabilityAdmission
            .getHypothesisKeys(candidates);
        substituted.set(0, "fault-hypothesis-v1|substituted");
        expectPopulationDivergence(candidates, substituted, "substituted proof hypothesis");

        Vector<String> duplicate = GeneratedFaultServiceabilityAdmission
            .getHypothesisKeys(candidates);
        duplicate.add(duplicate.firstElement());
        expectPopulationDivergence(candidates, duplicate, "duplicate proof hypothesis");
    }

    private static void expectPopulationDivergence(
            Vector<GeneratedFaultCandidate> candidates, Vector<String> proved, String label) {
        try {
            GeneratedFaultServiceabilityAdmission.validateHypothesisPopulation(candidates, proved);
            throw new AssertionError(label + " was silently accepted");
        } catch (IllegalArgumentException expected) {
            // Missing/duplicate keys are malformed proof receipts.
        } catch (IllegalStateException expected) {
            // A same-size but substituted population is a divergence.
        }
    }

    private static void dispose(GeneratedBoardInstance instance) {
        if (instance == null) return;
        instance.getExternalPowerBindings().setConnected(false);
        for (CircuitElm element : instance.getSimulationElements()) element.delete();
    }

    private static void expectDuplicate(Vector<GeneratedFaultCandidate> candidates, String label) {
        try {
            GeneratedFaultServiceabilityAdmission.getAdmittedCandidates(candidates);
            throw new AssertionError(label + " was silently accepted");
        } catch (IllegalArgumentException expected) {
            require(expected.getMessage().indexOf("Duplicate admitted hypothesis key") >= 0,
                label + " rejection was not deterministic");
        }
    }

    private static GeneratedFaultCandidate candidate(GeneratedFault fault,
            GeneratedFaultServiceability serviceability, boolean compatible) {
        return new GeneratedFaultCandidate(new GeneratedFaultBinding(fault,
            new SwitchOpenFaultEffect(new SwitchElm(0, 0)), serviceability), compatible);
    }

    private static GeneratedFault fault(String id, GeneratedFaultType type, String target) {
        return new GeneratedFault(id, type, target, FAMILY, 0);
    }

    private static GeneratedFaultServiceability validServiceability(String owner) {
        return new GeneratedFaultServiceability(GeneratedFaultLocus.componentInternal(owner),
            new String[] { GeneratedFaultServiceability.OBSERVE_COMPONENT_TERMINALS },
            new String[] { WorkbenchOperation.REMOVE },
            new String[] { WorkbenchOperation.CATALOG_INSTALL },
            GeneratedBoardOperationIds.CUSTOMER_RETEST);
    }

    private static GeneratedFaultServiceability nonAdmissibleServiceability(String owner) {
        return new GeneratedFaultServiceability(GeneratedFaultLocus.componentInternal(owner),
            new String[] { GeneratedFaultServiceability.OBSERVE_COMPONENT_TERMINALS },
            new String[] { WorkbenchOperation.REMOVE }, new String[0],
            GeneratedBoardOperationIds.CUSTOMER_RETEST);
    }

    private static Vector<GeneratedFaultCandidate> vector(GeneratedFaultCandidate first,
            GeneratedFaultCandidate second) {
        Vector<GeneratedFaultCandidate> result = new Vector<GeneratedFaultCandidate>();
        result.add(first); result.add(second);
        return result;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
