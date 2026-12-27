package com.lushprojects.circuitjs1.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Pure, serial generation coordinator.  The service owns all live state; this
 * class only owns ordering, budgets, lifecycle and the receipt boundary.
 */
final class GenerationJob {
    static final int MAX_CANDIDATES = 80;
    private static final int STAGE_COUNT = 6;
    private static final int POST_HYPOTHESIS_WORK_UNITS = 2;

    interface Services {
        int candidateCount();
        String manifest(int candidate);
        void beginCandidate(int index);
        String resolve();
        String healthy();
        String physical();
        boolean proveNext();
        String symptom();
        String dependencies();
        void publish(GenerationReceipt receipt);
        void abort();
        boolean isCurrent();
        long nowMillis();
    }

    /** Private preparation may span bounded units before the one atomic publication. */
    interface PublicationPreparation {
        boolean preparePublication();
        void requirePublicationDependencies(String expected);
    }

    enum Stage {
        RESOLVE,
        HEALTHY,
        PHYSICAL,
        HYPOTHESES,
        SYMPTOM,
        PUBLISH
    }

    enum Outcome {
        RUNNING,
        PASS,
        EXPECTED_REJECTION,
        CANCELLED,
        STALE,
        PROGRAMMING_FAILURE,
        INFRASTRUCTURE_FAILURE,
        WORK_EXHAUSTED,
        TIMEOUT
    }

    /** A typed failure returned by checkpoint-sensitive callers. */
    static class Failure extends IllegalStateException {
        final Outcome outcome;

        Failure(Outcome outcome, String message) {
            super(message);
            if (outcome == null)
                throw new IllegalArgumentException("Missing generation failure outcome");
            this.outcome = outcome;
        }

        Failure(Outcome outcome, String message, Throwable cause) {
            super(message, cause);
            if (outcome == null)
                throw new IllegalArgumentException("Missing generation failure outcome");
            this.outcome = outcome;
        }

        Outcome getOutcome() {
            return outcome;
        }
    }

    /**
     * The only exception a service may use to reject one candidate and permit
     * canonical retry.  All other RuntimeExceptions and Errors are terminal.
     */
    static class Rejected extends RuntimeException {
        Rejected() {
            super();
        }

        Rejected(String message) {
            super(message);
        }

        Rejected(String message, Throwable cause) {
            super(message, cause);
        }

        Rejected(Throwable cause) {
            super(cause);
        }
    }

    /** Base type for failures thrown by checkpoint(). */
    static class CheckpointFailure extends Failure {
        CheckpointFailure(Outcome outcome, String message) {
            super(outcome, message);
        }
    }

    static final class Cancelled extends CheckpointFailure {
        Cancelled(String message) {
            super(Outcome.CANCELLED, message);
        }
    }

    static final class Deadline extends CheckpointFailure {
        Deadline(String message) {
            super(Outcome.TIMEOUT, message);
        }
    }

    static final class Stale extends CheckpointFailure {
        Stale(String message) {
            super(Outcome.STALE, message);
        }
    }

    private static final class Candidate {
        final int sourceIndex;
        final String manifest;

        Candidate(int sourceIndex, String manifest) {
            this.sourceIndex = sourceIndex;
            this.manifest = manifest;
        }
    }

    private final Services services;
    private final long maxJobMillis;
    private final int maxSteps;
    private final long maxStepMillis;
    private final long startedMillis;
    private final Candidate[] candidates;
    private final Object issuerToken = new Object();

    private long lastObservedMillis;
    private long completedElapsedMillis;
    private int nextCandidatePosition;
    private int candidateIndex = -1;
    private int stepCount;
    private int candidateStepCount;
    private int proofStepCount;
    private int maximumProofWorkUnits;
    private int reservedPostProofUnits;
    private boolean candidateActive;
    private boolean needsAbort;
    private boolean abortAttempted;
    private boolean unitActive;
    private boolean publicationPreparationComplete;
    private long unitStartedMillis;

    private Stage stage = Stage.RESOLVE;
    private Outcome outcome = Outcome.RUNNING;
    private Throwable failure;
    private GenerationReceipt receipt;
    private String physicalDependencies;
    private final String[] stageReceipts = new String[STAGE_COUNT];
    private final long[] stageElapsedMillis = new long[STAGE_COUNT];
    private final int[] stageWorkCounts = new int[STAGE_COUNT];
    private final int[] candidateStageWorkCounts = new int[STAGE_COUNT];
    private Stage openStageTelemetry;
    private int openStageTelemetryCandidate = -1;
    private long openStageTelemetryStartedMillis;
    private long openStageTelemetryLastFinishedMillis;
    private long openStageTelemetryBaseMillis;
    private final ArrayList<Attempt> attempts = new ArrayList<Attempt>();

    static final class Attempt {
        final int ordinal, workUnits, proofUnits;
        final String manifest;
        final Stage stage;
        final Outcome outcome;
        Attempt(int ordinal, String manifest, Stage stage, Outcome outcome, int workUnits, int proofUnits) {
            this.ordinal=ordinal; this.manifest=manifest; this.stage=stage; this.outcome=outcome;
            this.workUnits=workUnits; this.proofUnits=proofUnits;
        }
    }
    java.util.List<Attempt> getAttempts() {
        return Collections.unmodifiableList(new ArrayList<Attempt>(attempts));
    }
    int getCandidateStageWorkCount(Stage requestedStage) {
        if (requestedStage == null) throw new IllegalArgumentException("Missing generation stage");
        return candidateStageWorkCounts[requestedStage.ordinal()];
    }
    private void recordAttempt(Outcome result) {
        if (candidateIndex < 0 || (!attempts.isEmpty() && attempts.get(attempts.size()-1).ordinal==candidateIndex)) return;
        attempts.add(new Attempt(candidateIndex, currentManifest(), stage, result,
            candidateStepCount, candidateStageWorkCounts[Stage.HYPOTHESES.ordinal()]));
    }

    GenerationJob(Services services, long maxJobMillis, int maxSteps, long maxStepMillis) {
        if (services == null)
            throw new IllegalArgumentException("Generation services are required");
        if (maxJobMillis <= 0)
            throw new IllegalArgumentException("Generation wall budget must be positive");
        if (maxSteps <= 0)
            throw new IllegalArgumentException("Generation work budget must be positive");
        if (maxStepMillis <= 0)
            throw new IllegalArgumentException("Generation work-unit budget must be positive");
        this.services = services;
        this.maxJobMillis = maxJobMillis;
        this.maxSteps = maxSteps;
        this.maxStepMillis = maxStepMillis;
        this.startedMillis = services.nowMillis();
        this.lastObservedMillis = startedMillis;

        int count = services.candidateCount();
        if (count <= 0 || count > MAX_CANDIDATES)
            throw new IllegalArgumentException("Generation candidate count is outside 1.." +
                MAX_CANDIDATES);
        ArrayList<Candidate> collected = new ArrayList<Candidate>(count);
        for (int sourceIndex = 0; sourceIndex < count; sourceIndex++) {
            String manifest = services.manifest(sourceIndex);
            requireText(manifest, "candidate manifest");
            collected.add(new Candidate(sourceIndex, manifest));
        }
        Collections.sort(collected, new Comparator<Candidate>() {
            public int compare(Candidate left, Candidate right) {
                int byManifest = left.manifest.compareTo(right.manifest);
                if (byManifest != 0)
                    return byManifest;
                return left.sourceIndex < right.sourceIndex ? -1 :
                    (left.sourceIndex == right.sourceIndex ? 0 : 1);
            }
        });
        for (int i = 1; i < collected.size(); i++) {
            if (collected.get(i - 1).manifest.equals(collected.get(i).manifest))
                throw new IllegalArgumentException("Candidate manifests must be unique");
        }
        this.candidates = collected.toArray(new Candidate[collected.size()]);
    }

    boolean advance() {
        if (outcome != Outcome.RUNNING) {
            if (needsAbort)
                finishAbort();
            return false;
        }
        final Stage attempted = stage;
        long stageStarted = lastObservedMillis;
        boolean stageAttempted = false;
        boolean telemetryRecorded = false;
        unitActive = false;
        try {
            // A browser yield may have elapsed since the previous unit.  The
            // global checkpoint accounts for that time before starting the
            // active work-unit clock.
            checkpoint();
            stageStarted = lastObservedMillis;
            unitStartedMillis = lastObservedMillis;
            unitActive = true;
            if (stepCount >= maxSteps)
                throw new Failure(Outcome.WORK_EXHAUSTED,
                    "Generation work budget exhausted at " + maxSteps + " steps");
            if (attempted == Stage.HYPOTHESES && maximumProofWorkUnits > 0) {
                if (proofStepCount >= maximumProofWorkUnits)
                    throw new Failure(Outcome.WORK_EXHAUSTED,
                        "Diagnostic proof exhausted its declared maximum work (" +
                        maximumProofWorkUnits + " units)");
                if (getRemainingStepCount() <= reservedPostProofUnits)
                    throw new Failure(Outcome.WORK_EXHAUSTED,
                        "Diagnostic proof cannot consume reserved publication work");
            }
            stepCount++;
            if (candidateActive)
                candidateStepCount++;
            stageAttempted = true;
            stageWorkCounts[attempted.ordinal()]++;
            candidateStageWorkCounts[attempted.ordinal()]++;
            boolean more = runStage(attempted);
            recordStageTelemetry(attempted, stageStarted, lastObservedMillis,
                outcome != Outcome.RUNNING || stage != attempted);
            telemetryRecorded = true;
            if (outcome == Outcome.PASS)
                completedElapsedMillis = elapsedAt(lastObservedMillis);
            return more;
        } catch (Rejected rejected) {
            long rejectedFinished = sampleFailureMillis();
            try {
                checkUnitClock();
            } catch (CheckpointFailure deadline) {
                addSuppressed(deadline, rejected);
                unitActive = false;
                if (stageAttempted && !telemetryRecorded)
                    recordStageTelemetry(attempted, stageStarted, rejectedFinished, true);
                else
                    closeOpenStageTelemetry(rejectedFinished);
                return failTerminal(deadline, deadline.getOutcome());
            }
            unitActive = false;
            if (stageAttempted && !telemetryRecorded)
                recordStageTelemetry(attempted, stageStarted, rejectedFinished, true);
            return handleRejection(rejected);
        } catch (CheckpointFailure checkpointFailure) {
            unitActive = false;
            if (stageAttempted && !telemetryRecorded)
                recordStageTelemetry(attempted, stageStarted, lastObservedMillis, true);
            else
                closeOpenStageTelemetry(lastObservedMillis);
            return failTerminal(checkpointFailure, checkpointFailure.getOutcome());
        } catch (Failure boundedFailure) {
            long failureFinished = sampleFailureMillis();
            unitActive = false;
            if (stageAttempted && !telemetryRecorded)
                recordStageTelemetry(attempted, stageStarted, failureFinished, true);
            else
                closeOpenStageTelemetry(failureFinished);
            return failTerminal(boundedFailure, boundedFailure.getOutcome());
        } catch (Throwable unexpected) {
            unitActive = false;
            long failureFinished = sampleFailureMillis();
            if (stageAttempted && !telemetryRecorded)
                recordStageTelemetry(attempted, stageStarted, failureFinished, true);
            else
                closeOpenStageTelemetry(failureFinished);
            // A solver that kept missing its wall budget is this computer being
            // too slow just now, not a defect in the board or the generator.
            boolean tooSlow = unexpected instanceof SolverExecutionBoundary.Failure &&
                ((SolverExecutionBoundary.Failure) unexpected).outcome ==
                    SolverExecutionBoundary.Outcome.DEADLINE;
            return failTerminal(unexpected, tooSlow ? Outcome.TIMEOUT : Outcome.PROGRAMMING_FAILURE);
        } finally {
            unitActive = false;
        }
    }

    void cancel() {
        if (outcome != Outcome.RUNNING)
            return;
        sampleFailureMillis();
        Cancelled cancelled = new Cancelled("Generation cancelled");
        markTerminal(cancelled.getOutcome(), cancelled);
        unitActive = false;
        finishAbort();
    }

    /**
     * Records a coordinator or owner-boundary failure and restores the live
     * service before returning control to the caller.  A committed publication
     * cannot be rolled back; callers receive their original runtime failure or
     * error in that case.
     */
    void failInfrastructure(Throwable infrastructureFailure) {
        if (infrastructureFailure == null)
            infrastructureFailure = new IllegalStateException(
                "Missing generation infrastructure failure");
        if (outcome == Outcome.PASS) {
            rethrowCommittedInfrastructure(infrastructureFailure);
            return;
        }
        unitActive = false;
        if (outcome == Outcome.RUNNING) {
            sampleFailureMillis();
            markTerminal(Outcome.INFRASTRUCTURE_FAILURE, infrastructureFailure);
            // Scope entry can fail before a candidate is active.  It still
            // owns a live generation service that must receive one abort.
            needsAbort = true;
            finishAbort();
            completedElapsedMillis = elapsedAt(lastObservedMillis);
            return;
        }

        // Preserve an already classified pre-publication failure while making
        // the coordinator failure visible as the secondary cause.
        if (failure == null)
            failure = infrastructureFailure;
        else
            addSuppressed(failure, infrastructureFailure);
        outcome = Outcome.INFRASTRUCTURE_FAILURE;
        if (needsAbort) {
            Throwable primary = failure;
            boolean aborted = finishAbort();
            if (!aborted && primary != null && failure != primary) {
                Throwable abortFailure = failure;
                addSuppressed(primary, abortFailure);
                failure = primary;
            }
        }
        completedElapsedMillis = elapsedAt(lastObservedMillis);
    }

    private static void rethrowCommittedInfrastructure(Throwable infrastructureFailure) {
        if (infrastructureFailure instanceof RuntimeException)
            throw (RuntimeException) infrastructureFailure;
        if (infrastructureFailure instanceof Error)
            throw (Error) infrastructureFailure;
        throw new IllegalStateException(
            "Infrastructure failure after generation publication", infrastructureFailure);
    }

    /**
     * Called by a live service at bounded points inside a stage.  A completed
     * publication intentionally does not ask the old owner whether it is
     * still current.
     */
    void checkpoint() {
        if (outcome == Outcome.PASS)
            return;
        if (outcome != Outcome.RUNNING) {
            if (failure instanceof CheckpointFailure)
                throw (CheckpointFailure) failure;
            throw new Failure(outcome, "Generation is " + outcome);
        }
        if (!services.isCurrent()) {
            sampleFailureMillis();
            Stale stale = new Stale("Generation owner is stale");
            markTerminal(stale.getOutcome(), stale);
            throw stale;
        }
        checkClock();
        checkUnitClock();
    }

    boolean isRunning() {
        return outcome == Outcome.RUNNING;
    }

    Outcome getOutcome() {
        return outcome;
    }

    Stage getStage() {
        return stage;
    }

    GenerationReceipt getReceipt() {
        return receipt;
    }

    Throwable getFailure() {
        return failure;
    }

    int getStepCount() {
        return stepCount;
    }

    int getCandidateStepCount() {
        return candidateStepCount;
    }

    int getRemainingStepCount() {
        return maxSteps - stepCount;
    }

    /** Reserves fixed proof plus mandatory post-proof work before proof starts. */
    void preflightProofWork(int proofUnits) {
        preflightProofWork(proofUnits, 0);
    }

    void preflightProofWork(int proofUnits, int additionalMandatoryUnits) {
        preflightProofWork(proofUnits, proofUnits, additionalMandatoryUnits);
    }

    /**
     * Admit mandatory proof work without charging optional first-ready waits
     * before they occur. Actual proof units retain their declared maximum and
     * may not consume the reserved symptom, restore or publication tail.
     */
    void preflightProofWork(int minimumProofUnits, int maximumProofUnits,
            int additionalMandatoryUnits) {
        if (!unitActive || !candidateActive || stage != Stage.PHYSICAL)
            throw new IllegalStateException(
                "Diagnostic work can only be preflighted after physical validation");
        if (minimumProofUnits < 1 || maximumProofUnits < minimumProofUnits)
            throw new IllegalArgumentException("Invalid diagnostic proof work bounds");
        if (additionalMandatoryUnits < 0)
            throw new IllegalArgumentException("Additional publication work cannot be negative");
        long tail = (long) POST_HYPOTHESIS_WORK_UNITS + additionalMandatoryUnits;
        long required = minimumProofUnits + tail;
        if (required > getRemainingStepCount())
            throw new Failure(Outcome.WORK_EXHAUSTED,
                "Remaining generation work budget cannot complete diagnostic proof and publication");
        maximumProofWorkUnits = maximumProofUnits;
        reservedPostProofUnits = (int) tail;
    }

    int getCandidateIndex() {
        return candidateIndex;
    }

    long getElapsedMillis() {
        if (outcome != Outcome.RUNNING)
            return completedElapsedMillis;
        return elapsedAt(lastObservedMillis);
    }

    /** Returns the observed wall span through the latest completed unit/checkpoint. */
    long getStageElapsedMillis(Stage requestedStage) {
        if (requestedStage == null)
            throw new IllegalArgumentException("Missing generation stage");
        return stageElapsedMillis[requestedStage.ordinal()];
    }

    int getStageWorkCount(Stage requestedStage) {
        if (requestedStage == null)
            throw new IllegalArgumentException("Missing generation stage");
        return stageWorkCounts[requestedStage.ordinal()];
    }

    /**
     * Validates an issued receipt immediately before publication.  The receipt
     * is tied to this exact job and to the dependency context captured at the
     * physical stage; equal text from another job is not sufficient.
     */
    void validateReceipt(GenerationReceipt candidateReceipt) {
        if (candidateReceipt == null)
            throw new IllegalStateException("Missing generation receipt");
        if (outcome == Outcome.PASS && candidateReceipt == receipt)
            return;
        if (outcome != Outcome.RUNNING)
            throw new Stale("Generation receipt is outside the live publication boundary");
        if (!candidateReceipt.belongsTo(issuerToken) || !candidateReceipt.isCompleteInternal() ||
                candidateReceipt.getMaxJobMillisInternal() != maxJobMillis ||
                candidateReceipt.getMaxStepMillisInternal() != maxStepMillis ||
                candidateReceipt.getMaxStepsInternal() != maxSteps || candidateReceipt.getManifest() == null ||
                !candidateReceipt.getManifest().equals(currentManifest()) ||
                candidateReceipt.getDependencies() == null || physicalDependencies == null ||
                !candidateReceipt.getDependencies().equals(physicalDependencies) ||
                candidateReceipt.getStageCount() != STAGE_COUNT ||
                candidateReceipt.getStageReceiptInternal(Stage.RESOLVE.ordinal()) == null ||
                candidateReceipt.getStageReceiptInternal(Stage.HEALTHY.ordinal()) == null ||
                candidateReceipt.getStageReceiptInternal(Stage.PHYSICAL.ordinal()) == null ||
                candidateReceipt.getStageReceiptInternal(Stage.HYPOTHESES.ordinal()) == null ||
                candidateReceipt.getStageReceiptInternal(Stage.SYMPTOM.ordinal()) == null ||
                candidateReceipt.getStageReceiptInternal(Stage.PUBLISH.ordinal()) == null)
            throw new Stale("Foreign or incomplete generation receipt");
        for (int i = 0; i < STAGE_COUNT; i++) {
            if (stageReceipts[i] == null ||
                    !stageReceipts[i].equals(candidateReceipt.getStageReceiptInternal(i)))
                throw new Stale("Generation receipt lineage changed");
        }
        if (services instanceof PublicationPreparation) {
            if (!publicationPreparationComplete)
                throw new Stale("Generation publication preparation is incomplete");
            ((PublicationPreparation) services).requirePublicationDependencies(physicalDependencies);
        } else {
            String currentDependencies = services.dependencies();
            requireText(currentDependencies, "generation dependencies");
            if (!candidateReceipt.getDependencies().equals(currentDependencies))
                throw new Stale("Generation dependency context changed");
        }
    }

    private boolean runStage(Stage attempted) {
        switch (attempted) {
        case RESOLVE:
            runResolve();
            return true;
        case HEALTHY:
            runHealthy();
            return true;
        case PHYSICAL:
            runPhysical();
            return true;
        case HYPOTHESES:
            runHypotheses();
            return true;
        case SYMPTOM:
            runSymptom();
            return true;
        case PUBLISH:
            return runPublish();
        default:
            throw new IllegalStateException("Unknown generation stage");
        }
    }

    private void runResolve() {
        if (!candidateActive) {
            if (nextCandidatePosition >= candidates.length)
                throw new Failure(Outcome.WORK_EXHAUSTED, "No generation candidate remains");
            candidateIndex = nextCandidatePosition;
            nextCandidatePosition++;
            resetCandidateAttempt();
            candidateActive = true;
            services.beginCandidate(candidates[candidateIndex].sourceIndex);
            checkpoint();
        }
        String resolved = services.resolve();
        checkpoint();
        stageReceipts[Stage.RESOLVE.ordinal()] = requireText(resolved, "resolve stage output");
        stage = Stage.HEALTHY;
    }

    private void runHealthy() {
        String healthy = services.healthy();
        checkpoint();
        if (healthy == null)
            return;
        stageReceipts[Stage.HEALTHY.ordinal()] = requireText(healthy, "healthy stage output");
        stage = Stage.PHYSICAL;
    }

    private void runPhysical() {
        String physical = services.physical();
        checkpoint();
        stageReceipts[Stage.PHYSICAL.ordinal()] = requireText(physical, "physical stage output");
        String dependencies = services.dependencies();
        requireText(dependencies, "generation dependencies");
        checkpoint();
        physicalDependencies = dependencies;
        stage = Stage.HYPOTHESES;
    }

    private void runHypotheses() {
        boolean more = services.proveNext();
        checkpoint();
        proofStepCount++;
        if (more)
            return;
        if (physicalDependencies == null)
            throw new IllegalStateException("Hypotheses have no physical dependency context");
        stageReceipts[Stage.HYPOTHESES.ordinal()] = "workUnits=" + proofStepCount +
            ";complete=true;dependencies=" + physicalDependencies;
        stage = Stage.SYMPTOM;
    }

    private void runSymptom() {
        String symptom = services.symptom();
        checkpoint();
        stageReceipts[Stage.SYMPTOM.ordinal()] = requireText(symptom, "symptom stage output");
        stage = Stage.PUBLISH;
    }

    private boolean runPublish() {
        if (physicalDependencies == null)
            throw new IllegalStateException("Publish has no physical dependency context");
        for (int i = Stage.RESOLVE.ordinal(); i <= Stage.SYMPTOM.ordinal(); i++) {
            if (stageReceipts[i] == null)
                throw new IllegalStateException("Publish has an incomplete stage lineage");
        }
        if (!publicationPreparationComplete) {
            if (services instanceof PublicationPreparation &&
                    ((PublicationPreparation) services).preparePublication()) {
                checkpoint();
                return true;
            }
            publicationPreparationComplete = true;
        }
        stageReceipts[Stage.PUBLISH.ordinal()] = "complete=true;atomic=true";
        GenerationReceipt candidateReceipt = GenerationReceipt.issue(issuerToken,
            currentManifest(), physicalDependencies, stageReceipts, stepCount,
            elapsedAt(lastObservedMillis), stageElapsedMillis, stageWorkCounts, maxJobMillis,
            maxStepMillis, maxSteps);
        validateReceipt(candidateReceipt);
        checkpoint();
        if (!services.isCurrent()) {
            Stale stale = new Stale("Generation owner changed before publication");
            markTerminal(stale.getOutcome(), stale);
            throw stale;
        }
        services.publish(candidateReceipt);
        observeAfterPublish();
        receipt = candidateReceipt;
        completedElapsedMillis = elapsedAt(lastObservedMillis);
        candidateActive = false;
        needsAbort = false;
        failure = null;
        outcome = Outcome.PASS;
        recordAttempt(Outcome.PASS);
        return false;
    }

    private boolean handleRejection(Rejected rejected) {
        if (outcome != Outcome.RUNNING) {
            addSuppressed(failure, rejected);
            finishAbort();
            return false;
        }
        try {
            checkClock();
        } catch (CheckpointFailure deadline) {
            addSuppressed(deadline, rejected);
            finishAbort();
            return false;
        } catch (Throwable clockFailure) {
            return failTerminal(clockFailure, Outcome.PROGRAMMING_FAILURE);
        }
        failure = rejected;
        needsAbort = true;
        if (!finishAbort()) return false;
        recordAttempt(Outcome.EXPECTED_REJECTION);
        if (nextCandidatePosition >= candidates.length) {
            candidateActive = false;
            outcome = Outcome.EXPECTED_REJECTION;
            completedElapsedMillis = elapsedAt(lastObservedMillis);
            return false;
        }
        candidateActive = false;
        candidateIndex = -1;
        stage = Stage.RESOLVE;
        clearCandidateLineage();
        failure = null;
        outcome = Outcome.RUNNING;
        abortAttempted = false;
        return true;
    }

    private boolean failTerminal(Throwable primary, Outcome desired) {
        if (outcome == Outcome.PASS)
            return false;
        if (outcome == Outcome.RUNNING)
            markTerminal(desired, primary);
        else if (failure == null)
            failure = primary;
        finishAbort();
        completedElapsedMillis = elapsedAt(lastObservedMillis);
        return false;
    }

    private void markTerminal(Outcome terminal, Throwable primary) {
        if (outcome != Outcome.RUNNING)
            return;
        if (!unitActive)
            closeOpenStageTelemetry(lastObservedMillis);
        outcome = terminal;
        failure = primary;
        needsAbort = true;
        completedElapsedMillis = elapsedAt(lastObservedMillis);
    }

    private boolean finishAbort() {
        if (!needsAbort || abortAttempted)
            return outcome != Outcome.INFRASTRUCTURE_FAILURE;
        abortAttempted = true;
        try {
            services.abort();
            needsAbort = false;
            candidateActive = false;
            if (outcome != Outcome.RUNNING) recordAttempt(outcome);
            return true;
        } catch (Throwable abortFailure) {
            addSuppressed(abortFailure, failure);
            failure = abortFailure;
            outcome = Outcome.INFRASTRUCTURE_FAILURE;
            recordAttempt(outcome);
            needsAbort = false;
            completedElapsedMillis = elapsedAt(lastObservedMillis);
            return false;
        }
    }

    private void resetCandidateAttempt() {
        clearCandidateLineage();
        candidateStepCount = 1;
        // RESOLVE entered before the candidate was initialized.
        candidateStageWorkCounts[Stage.RESOLVE.ordinal()] = 1;
        stage = Stage.RESOLVE;
        abortAttempted = false;
        needsAbort = false;
        failure = null;
    }

    private void clearCandidateLineage() {
        for (int i = 0; i < STAGE_COUNT; i++) {
            stageReceipts[i] = null;
            candidateStageWorkCounts[i] = 0;
        }
        proofStepCount = 0;
        maximumProofWorkUnits = 0;
        reservedPostProofUnits = 0;
        physicalDependencies = null;
        publicationPreparationComplete = false;
    }

    /**
     * Records the wall span for one contiguous stage visit. Repeated work units
     * in the same candidate keep the original start sample, so time between
     * yielded turns is included. Candidate and stage boundaries close the
     * visit before another one can start.
     */
    private void recordStageTelemetry(Stage completedStage, long stageStarted,
            long stageFinished, boolean closeVisit) {
        int index = completedStage.ordinal();
        if (openStageTelemetry != completedStage ||
                openStageTelemetryCandidate != candidateIndex) {
            if (openStageTelemetry != null)
                closeOpenStageTelemetry(openStageTelemetryLastFinishedMillis);
            openStageTelemetry = completedStage;
            openStageTelemetryCandidate = candidateIndex;
            openStageTelemetryStartedMillis = stageStarted;
            openStageTelemetryLastFinishedMillis = stageStarted;
            openStageTelemetryBaseMillis = stageElapsedMillis[index];
        }
        long finished = monotonicStageFinish(stageFinished);
        long span = elapsedBetween(openStageTelemetryStartedMillis, finished);
        stageElapsedMillis[index] = saturatedAdd(openStageTelemetryBaseMillis, span);
        openStageTelemetryLastFinishedMillis = finished;
        if (closeVisit)
            closeOpenStageTelemetry(finished);
    }

    private void closeOpenStageTelemetry(long stageFinished) {
        if (openStageTelemetry == null)
            return;
        int index = openStageTelemetry.ordinal();
        long finished = monotonicStageFinish(stageFinished);
        long span = elapsedBetween(openStageTelemetryStartedMillis, finished);
        stageElapsedMillis[index] = saturatedAdd(openStageTelemetryBaseMillis, span);
        openStageTelemetry = null;
        openStageTelemetryCandidate = -1;
        openStageTelemetryStartedMillis = 0;
        openStageTelemetryLastFinishedMillis = 0;
        openStageTelemetryBaseMillis = 0;
    }

    private long monotonicStageFinish(long requestedFinish) {
        if (requestedFinish < openStageTelemetryStartedMillis)
            return openStageTelemetryStartedMillis;
        if (requestedFinish < openStageTelemetryLastFinishedMillis)
            return openStageTelemetryLastFinishedMillis;
        return requestedFinish;
    }

    private static long elapsedBetween(long started, long finished) {
        if (finished < started)
            return 0;
        long elapsed = finished - started;
        return elapsed < 0 ? Long.MAX_VALUE : elapsed;
    }

    private static long saturatedAdd(long first, long second) {
        if (Long.MAX_VALUE - first < second)
            return Long.MAX_VALUE;
        return first + second;
    }

    private long sampleFailureMillis() {
        try {
            long sampled = services.nowMillis();
            if (sampled >= lastObservedMillis)
                lastObservedMillis = sampled;
        } catch (Throwable ignored) {
            // Failure telemetry must never replace the stage's primary error.
        }
        return lastObservedMillis;
    }

    private void checkClock() {
        long now = services.nowMillis();
        if (now < lastObservedMillis) {
            Deadline deadline = new Deadline("Generation clock regressed");
            markTerminal(deadline.getOutcome(), deadline);
            throw deadline;
        }
        lastObservedMillis = now;
        if (elapsedAt(now) >= maxJobMillis) {
            Deadline deadline = new Deadline("Generation wall budget exhausted");
            markTerminal(deadline.getOutcome(), deadline);
            throw deadline;
        }
    }

    private void checkUnitClock() {
        if (!unitActive)
            return;
        long elapsed;
        if (lastObservedMillis < unitStartedMillis)
            elapsed = Long.MAX_VALUE;
        else {
            elapsed = lastObservedMillis - unitStartedMillis;
            if (elapsed < 0)
                elapsed = Long.MAX_VALUE;
        }
        if (elapsed >= maxStepMillis) {
            Deadline deadline = new Deadline("Generation work-unit budget exhausted");
            markTerminal(deadline.getOutcome(), deadline);
            throw deadline;
        }
    }

    private void observeAfterPublish() {
        try {
            long now = services.nowMillis();
            if (now >= lastObservedMillis)
                lastObservedMillis = now;
        } catch (Throwable ignored) {
            // Publication has already crossed the intentional owner boundary.
            // Telemetry cannot turn an atomic publication into a failed one.
        }
    }

    private long elapsedAt(long now) {
        if (now < startedMillis)
            return 0;
        long elapsed = now - startedMillis;
        return elapsed < 0 ? Long.MAX_VALUE : elapsed;
    }

    private String currentManifest() {
        if (candidateIndex < 0 || candidateIndex >= candidates.length)
            throw new IllegalStateException("No active generation candidate");
        return candidates[candidateIndex].manifest;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.trim().length() == 0)
            throw new IllegalStateException("Missing " + label);
        return value;
    }

    private static void addSuppressed(Throwable target, Throwable suppressed) {
        if (target == null || suppressed == null || target == suppressed)
            return;
        target.addSuppressed(suppressed);
    }
}
