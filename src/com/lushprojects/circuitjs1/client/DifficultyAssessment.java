package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** Immutable, private aggregate over a complete current diagnostic proof.
 * No selected fault or owner determines the profile. Physics/tolerances are inputs only. */
final class DifficultyAssessment {
    static final int VERSION = 3;
    static final int CALIBRATION_FEATURE_VERSION = 1;
    final int components, hypotheses, repairClasses, physicalOwners, readings, bestSingleRemaining;
    final int minExecutedEvidenceDepth, maxExecutedEvidenceDepth, minWitnessActions, maxWitnessActions;
    final int meterModes, inputTransitions, declaredRailTargets, temporalSamples;
    final boolean parallelPaths;
    final DifficultyProfile profile;
    final String programIdentity;

    private DifficultyAssessment(GeneratedBoardInstance board, GeneratedDiagnosticProofReceipt receipt,
            boolean assignCalibratedProfile) {
        board.requireNormalPhysicalAdmission();
        receipt.requireAssessmentOwner(board);
        Vector<GeneratedDiagnosticSolvabilityEvidence> evidence = receipt.getEvidence();
        if (evidence.isEmpty() || evidence.size() > 12) throw new IllegalArgumentException("Uncalibrated hypothesis population");
        GeneratedDiagnosticProgram program = board.getDiagnosticProvider().getObservationProgram();
        if (!receipt.getProgramIdentity().equals(program.canonical())) throw new IllegalArgumentException("Stale difficulty program");
        GeneratedDiagnosticObservationExecutor.validateAvailability(board, program);
        GeneratedDiagnosticPartitionPlan partition = receipt.getPartitionPlan();
        if (partition == null) throw new IllegalArgumentException("Difficulty proof has no adaptive partition");
        partition.validateEvidenceRoutes(evidence);
        GeneratedDiagnosticSolvabilityEvidence first = evidence.firstElement();
        hypotheses = evidence.size(); components = board.getBoard().getComponentIds().size();
        physicalOwners = first.getAdmittedPhysicalOwnerCount();
        int low = Integer.MAX_VALUE, high = 0;
        int shortest = Integer.MAX_VALUE, longest = 0;
        int expectedWitnessActions = 5; // isolate, remove, catalog replacement, power on, customer retest
        for (GeneratedDiagnosticProgram.Step step : program.getSteps())
            if (step.kind != GeneratedDiagnosticProgram.Kind.SETTLE) expectedWitnessActions++;
        int[] repairs = new int[hypotheses];
        int distinct = 0;
        for (int a = 0; a < hypotheses; a++) {
            GeneratedDiagnosticSolvabilityEvidence proof = evidence.get(a);
            if (!proof.isRepairReachable() || !proof.isCustomerRetestPassed() || !proof.isStateIsolated() ||
                    proof.getSeed() != board.getSeed() || !proof.getFamilyId().equals(board.getCircuitFamilyId()) ||
                    proof.getAdmittedCandidateCount() != hypotheses || proof.getAdmittedPhysicalOwnerCount() != physicalOwners)
                throw new IllegalArgumentException("Incomplete or foreign difficulty evidence");
            low = Math.min(low, proof.getMeasuredExecutionDepth()); high = Math.max(high, proof.getMeasuredExecutionDepth());
            // A jumper repair has no separate part-removal action to witness.
            int proofWitnessActions = proof.getExecutedRepairActionIds().contains(
                WorkbenchOperation.SOLDER_JUMPER) ? expectedWitnessActions - 1 : expectedWitnessActions;
            if (proof.getCompletedSemanticActions() != proofWitnessActions)
                throw new IllegalArgumentException("Incomplete executed legal-action witness");
            shortest = Math.min(shortest, proof.getCompletedSemanticActions());
            longest = Math.max(longest, proof.getCompletedSemanticActions());
            repairs[a] = distinct;
            for (int b = 0; b < a; b++) if (proof.getRepairSemantics().isEquivalentTo(evidence.get(b).getRepairSemantics())) {
                repairs[a] = repairs[b]; break;
            }
            if (repairs[a] == distinct) distinct++;
        }
        repairClasses = distinct; minExecutedEvidenceDepth = low; maxExecutedEvidenceDepth = high;
        minWitnessActions = shortest; maxWitnessActions = longest;
        meterModes = first.getExecutedMeterModeIds().size(); inputTransitions = first.getExecutedInputPowerTransitions().size();
        declaredRailTargets = first.getDeclaredRailDomainIds().size(); temporalSamples = first.getExecutedTemporalWaitSamples().size();
        parallelPaths = first.hasDeclaredParallelPathAmbiguity(); programIdentity = program.canonical();
        Vector<int[]> measurements = new Vector<int[]>();
        for (GeneratedDiagnosticProgram.Step step : program.getSteps()) {
            switch (step.kind) {
            case DC_VOLTAGE: case AC_VOLTAGE: case RESISTANCE: case CONTINUITY: case TEMPERATURE: case CAPACITANCE:
                measurements.add(new int[] {sampleIndex(first, step.id)}); break;
            case DIODE:
                measurements.add(new int[] {sampleIndex(first, step.id + "_VOLTAGE"), sampleIndex(first, step.id + "_CURRENT")}); break;
            default: break;
            }
        }
        boolean[][][] comparisons = new boolean[measurements.size()][hypotheses][hypotheses];
        Vector<Vector<GeneratedDiagnosticSample>> observations = new Vector<Vector<GeneratedDiagnosticSample>>();
        for (GeneratedDiagnosticSolvabilityEvidence proof : evidence) observations.add(proof.getSolverSamples());
        for (int m = 0; m < measurements.size(); m++) for (int a = 0; a < hypotheses; a++) for (int b = 0; b < hypotheses; b++) {
            boolean same = true;
            for (int sample : measurements.get(m)) same &= sameSample(observations.get(a).get(sample), observations.get(b).get(sample));
            comparisons[m][a][b] = same;
        }
        DiagnosticReduction reduction = new DiagnosticReduction(comparisons, repairs);
        // The certified partition bounds a legal execution route, while the
        // reduction counts distinct player readings needed to distinguish
        // repairs.  They are intentionally different: a static route may
        // include a second measurement without changing the public difficulty
        // band of an otherwise EASY board.
        readings = reduction.readings;
        bestSingleRemaining = reduction.bestSingleRemaining;
        profile = assignCalibratedProfile ? classifyAdmittedEvidence(components, physicalOwners, repairClasses, readings,
            minExecutedEvidenceDepth, meterModes, inputTransitions, declaredRailTargets, temporalSamples, parallelPaths,
            maximumAdmittedParts(board)) : null;
    }

    static DifficultyAssessment assess(GeneratedBoardInstance board, GeneratedDiagnosticProofReceipt receipt) {
        if (board == null || receipt == null || board.isDeveloperOnlyFaultRoute())
            throw new IllegalArgumentException("Difficulty requires a current normal proof");
        return new DifficultyAssessment(board, receipt, true);
    }
    /** Private calibration facts, not an available profile or a normal admission grant.
     * The caller must consume the still-current cold proof before any player mutation. */
    static DifficultyAssessment calibrationFeatures(GeneratedBoardInstance board, GeneratedDiagnosticProofReceipt receipt) {
        if (board == null || receipt == null || board.isDeveloperOnlyFaultRoute() ||
                !Rb56Plan.FAMILY_ID.equals(board.getCircuitFamilyId()) || board.getPhysicalAdmission() == null ||
                !MediumBoardNormalAdmission.RB56_IDENTITY.equals(board.getPhysicalAdmission().identity()) ||
                board.getBoard().getComponentIds().size() < Rb56Plan.MIN_PACKAGES ||
                board.getBoard().getComponentIds().size() > Rb56Plan.MAX_PACKAGES ||
                receipt.getContextKey() == null || !receipt.getContextKey().isTrustedCapture() ||
                receipt.isWarmReuseForDeveloperVerification())
            throw new IllegalArgumentException("Calibration requires a current cold RB56 proof");
        return new DifficultyAssessment(board, receipt, false);
    }
    static DifficultyProfile classify(int parts, int owners, int repairs, int readings, int depth,
            int modes, int inputs, int railTargets, int temporal, boolean parallel) {
        if (parts < 1 || parts > 20 || owners < 1 || repairs < 1 || readings < 0 || depth < 1 || modes < 1)
            throw new IllegalArgumentException("Outside the calibrated small-board envelope");
        return classifyAdmittedEvidence(parts, owners, repairs, readings, depth, modes, inputs,
            railTargets, temporal, parallel, 20);
    }
    private static int maximumAdmittedParts(GeneratedBoardInstance board) {
        return Rb56Plan.FAMILY_ID.equals(board.getCircuitFamilyId()) &&
            board.getPhysicalAdmission() != null && MediumBoardNormalAdmission.RB56_IDENTITY.equals(
                board.getPhysicalAdmission().identity()) ? Rb56Plan.MAX_PACKAGES : 40;
    }
    private static DifficultyProfile classifyAdmittedEvidence(int parts, int owners, int repairs,
            int readings, int depth, int modes, int inputs, int railTargets, int temporal,
            boolean parallel, int maximumParts) {
        if (parts < 1 || parts > maximumParts || owners < 1 || repairs < 1 || readings < 0 ||
                depth < 1 || modes < 1)
            throw new IllegalArgumentException("Outside the admitted physical board envelope");
        // Initial alpha bands: a simple DC measurement/repair versus interacting
        // input, timing or parallel-path reasoning across multiple possible owners.
        // The component envelope limits scope; it never adds difficulty points.
        boolean interacting = temporal > 0 || (parallel && modes >= 2);
        return readings >= 2 && owners >= 2 && repairs >= 2 && interacting ? DifficultyProfile.MEDIUM : DifficultyProfile.EASY;
    }
    void require(DifficultyProfile requested) {
        if (requested == null || !requested.isAvailable() || requested != profile)
            throw new IllegalArgumentException("The proved board does not match the requested difficulty");
    }
    String canonical() {
        return (profile == null ? "tsj-difficulty-calibration/" + CALIBRATION_FEATURE_VERSION + ";status=UNCALIBRATED" :
            "difficulty/" + VERSION + ";profile=" + profile) + aggregateCanonical();
    }
    /** Counts only: no sample values, program text, hypothesis keys or selected owner. */
    private String aggregateCanonical() {
        return ";parts=" + components + ";hypotheses=" + hypotheses +
            ";repairs=" + repairClasses + ";owners=" + physicalOwners + ";readings=" + readings +
            ";singleRemaining=" + bestSingleRemaining + ";executedEvidenceDepth=" + minExecutedEvidenceDepth + "-" + maxExecutedEvidenceDepth +
            ";legalWitnessActions=" + minWitnessActions + "-" + maxWitnessActions +
            ";modes=" + meterModes + ";inputs=" + inputTransitions + ";railTargets=" + declaredRailTargets +
            ";temporal=" + temporalSamples + ";parallel=" + parallelPaths;
    }
    private static int sampleIndex(GeneratedDiagnosticSolvabilityEvidence proof, String id) {
        Vector<GeneratedDiagnosticSample> samples = proof.getSolverSamples();
        for (int i = 0; i < samples.size(); i++) if (id.equals(samples.get(i).getSampleId())) return i;
        throw new IllegalArgumentException("Difficulty measurement is absent from the proof");
    }
    private static boolean sameSample(GeneratedDiagnosticSample a, GeneratedDiagnosticSample b) {
        if (!a.getSampleId().equals(b.getSampleId())) throw new IllegalArgumentException("Difficulty sample schema differs");
        return a.getOutcome() == b.getOutcome() && (a.isOverRange() || Math.abs(a.getValue() - b.getValue()) <=
            Math.max(a.getComparisonTolerance(), b.getComparisonTolerance()));
    }
}
