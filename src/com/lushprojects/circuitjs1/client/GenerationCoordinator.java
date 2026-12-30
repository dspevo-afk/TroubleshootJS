package com.lushprojects.circuitjs1.client;

import com.google.gwt.user.client.Timer;
import java.util.LinkedHashMap;
import java.util.Map;

/** One serial generation owner per CirSim; browser turns never race candidates. */
final class GenerationCoordinator {
    // Temporal profiles yield between their existing completed solver calls.
    // All normal request contracts retain the same cumulative allowance and
    // independent per-unit/work guards. Private measurement is separate.
    static final long MAX_JOB_MILLIS = 90000;
    static final long MAX_DIAGNOSTIC_MEASUREMENT_JOB_MILLIS = 300000;
    static final long MAX_STEP_MILLIS = 5000;
    // Charge individual proof operations, not a whole hypothesis as one unit.
    static final int MAX_JOB_STEPS = 640;
    private static final int MAX_UNITS_PER_TURN = 16;
    private static final long TURN_TARGET_MILLIS = 8;
    interface Completion { void complete(GenerationJob job, GeneratedBoardInstance published); }
    interface ControlledP09NegativeForDeveloperVerification {
        void verifyAndReject(GeneratedBoardInstance candidate, int candidateOrdinal);
        boolean verified(GeneratedBoardInstance candidate, int candidateOrdinal,
            SupportedEnvelope.Rejected rejection);
    }
    private final CirSim sim;
    private final GenerationRequest.PlanCache plans = new GenerationRequest.PlanCache();
    /* D01 retains only completed, value-only proof artifacts.  It is owned by
     * this simulator's generation lifecycle, never by a board or a solver. */
    private final GeneratedDiagnosticProofCache diagnosticProofs =
        new GeneratedDiagnosticProofCache();
    /* Private coordinator timing probes have their own value-only cache.  Their
     * deliberately extended wall window must never warm normal player proof
     * admission or evict an ordinary completed artifact. */
    private final GeneratedDiagnosticProofCache diagnosticMeasurementProofs =
        new GeneratedDiagnosticProofCache();
    private final QuickPlayBoardHistory recentBoards = new QuickPlayBoardHistory();
    private GenerationJob job;
    private Services services;
    private Timer continuation, watchdog;
    private long startedAt, lastProgressAt;
    private int expectedProofUnits;
    private ForegroundGenerationClock foregroundClock;
    private boolean foregroundBudget;
    private boolean advancing;
    private int yields;
    private long cancelledAt, cancellationLatency, maxAdvanceMillis;
    private long lastRoutingElapsedMillis, lastProofElapsedMillis;
    private int lastCompletedProofWorkUnits;
    private final Map<String, long[]> diagnosticMeasurementWorkTimings =
        new LinkedHashMap<String, long[]>();
    private Map<String, long[]> lastDiagnosticMeasurementWorkTimings =
        new LinkedHashMap<String, long[]>();
    private GeneratedDiagnosticProofService.CleanupAudit lastCleanupAudit;
    enum TurnFailure { ENTER, PAUSE }
    private static TurnFailure injectedTurnFailure;
    static void setTurnFailureForDeveloperVerification(TurnFailure failure) {
        injectedTurnFailure = failure;
    }

    GenerationCoordinator(CirSim sim) {
        if (sim == null) throw new IllegalArgumentException("Missing generation simulator");
        this.sim = sim;
        if (com.google.gwt.core.client.GWT.isClient()) installVisibilityListener();
    }
    boolean isRunning() { return job != null && job.isRunning(); }
    boolean isBetweenSteps() { return isRunning() && !advancing; }
    boolean isAdvancing() { return advancing; }
    GenerationJob getJob() { return job; }
    int getYieldCount() { return yields; }
    int getProgressPercent() { return job == null ? 0 : GenerationProgress.percent(job.getStage(),
        job.getCandidateStageWorkCount(GenerationJob.Stage.HYPOTHESES), expectedProofUnits,
        job.getOutcome() == GenerationJob.Outcome.PASS); }
    int getCandidateCount() { return services == null ? 0 : services.selection.candidateCount(); }
    String getProgressLabel() {
        String label = GenerationProgress.label(job == null ? null : job.getStage());
        return getCandidateCount() > 1 ? "Candidate " + Math.max(1, job.getCandidateIndex() + 1) +
            " of " + getCandidateCount() + ": " + label : label;
    }
    long getProgressElapsedMillis() { return Math.max(0, (long)MonotonicClock.millis() - startedAt); }
    long getProgressAgeMillis() { return Math.max(0, (long)MonotonicClock.millis() - lastProgressAt); }

    boolean isProgressPaused() { return foregroundBudget && foregroundClock != null && foregroundClock.isPaused(); }
    long getProgressActiveMillis() { return foregroundClock == null ? 0 : foregroundClock.elapsedMillis((long)MonotonicClock.millis()); }
    int getPlanCacheHits() { return plans.getHits(); }
    int getPlanCacheMisses() { return plans.getMisses(); }
    int getDiagnosticProofCacheHits() { return diagnosticProofs.getHits(); }
    int getDiagnosticProofCacheMisses() { return diagnosticProofs.getMisses(); }
    int getDiagnosticProofCacheSize() { return diagnosticProofs.size(); }
    int getDiagnosticMeasurementProofCacheHits() { return diagnosticMeasurementProofs.getHits(); }
    int getDiagnosticMeasurementProofCacheMisses() { return diagnosticMeasurementProofs.getMisses(); }
    int getDiagnosticMeasurementProofCacheSize() { return diagnosticMeasurementProofs.size(); }
    void clearDiagnosticMeasurementProofCacheForDeveloperVerification() {
        if (isRunning() || advancing)
            throw new IllegalStateException("Diagnostic measurement cache cannot change during generation");
        diagnosticMeasurementProofs.clear();
    }
    void clearDiagnosticProofCacheForDeveloperVerification() {
        if (isRunning() || advancing)
            throw new IllegalStateException("Diagnostic proof cache cannot change during generation");
        diagnosticProofs.clear();
    }
    long getCancellationLatencyMillis() { return cancellationLatency; }
    long getMaxAdvanceMillis() { return maxAdvanceMillis; }
    int getSessionRestoreCompletedWorkUnitsForDeveloperVerification() {
        return services == null || services.restorePublication == null ? 0 :
            services.restorePublication.completedUnits;
    }
    int getSessionRestoreRequiredWorkUnitsForDeveloperVerification() {
        return services == null || services.restoredSession == null ? 0 :
            PlayerSessionState.restoreWorkUnits(services.restoredSession);
    }
    boolean isSessionRestorePublicationReadyForDeveloperVerification() {
        int required = getSessionRestoreRequiredWorkUnitsForDeveloperVerification();
        return isRunning() && job.getStage() == GenerationJob.Stage.PUBLISH && required > 0 &&
            getSessionRestoreCompletedWorkUnitsForDeveloperVerification() == required;
    }
    long getLastRoutingElapsedMillisForDeveloperVerification() { return lastRoutingElapsedMillis; }
    long getLastProofElapsedMillisForDeveloperVerification() { return lastProofElapsedMillis; }
    int getLastCompletedProofWorkUnitsForDeveloperVerification() { return lastCompletedProofWorkUnits; }
    Map<String, long[]> getLastDiagnosticMeasurementWorkTimingsForDeveloperVerification() {
        return copyWorkTimings(lastDiagnosticMeasurementWorkTimings);
    }
    GeneratedDiagnosticProofService.CleanupAudit getCleanupAuditForDeveloperVerification() {
        return lastCleanupAudit;
    }
    boolean retainsSavedOwnersForDeveloperVerification() {
        return services != null && services.hasSavedOwners();
    }
    boolean retainsControlledP09NegativeForDeveloperVerification() {
        return services != null && services.controlledP09Negative != null;
    }
    boolean retainsObservationForDeveloperVerification() {
        return services != null && services.proof != null &&
            services.proof.retainsObservationForDeveloperVerification();
    }
    void retryFailedCleanupForDeveloperVerification() {
        if (isRunning() || advancing || services == null || !services.hasSavedOwners())
            throw new IllegalStateException("No terminal generation cleanup to retry");
        services.abort();
        services.releaseSavedOwners();
    }

    /** Developer driver of the exact same stage implementation, with explicit turns. */
    void startForDeveloperVerification(GenerationRequest request) {
        start(request, null, true, false, normalMaximumJobMillis(request), false, null);
        if (watchdog != null) { watchdog.cancel(); watchdog = null; }
        if (continuation != null) { continuation.cancel(); continuation = null; }
    }
    /**
     * Validate an opt-in normal-request diagnostic before the shared start path
     * can cancel an existing job or mutate simulator state.
     */
    long validateAsynchronousDeveloperVerificationRequest(GenerationRequest request) {
        if (!sim.troubleshootDebug || !sim.developerVerifierRunning)
            throw new IllegalStateException(
                "Owner-driven normal diagnostics require an active developer-verification scope");
        if (pageHidden())
            throw new IllegalStateException(
                "Owner-driven normal diagnostics require a visible page");
        if (request == null || request.isPrivateDiagnosticQualification())
            throw new IllegalArgumentException(
                "Owner-driven diagnostics require a normal player request");
        return normalMaximumJobMillis(request);
    }
    /**
     * Starts a cold normal-player job on the production coordinator's browser
     * continuation and watchdog. This is diagnostic-only and keeps the ordinary
     * normal request authority, cache bypass, foreground clock and all limits.
     */
    void startAsynchronousForDeveloperVerification(GenerationRequest request) {
        long maximumJobMillis = validateAsynchronousDeveloperVerificationRequest(request);
        start(request, null, true, false, maximumJobMillis, false, null);
    }
    boolean usesForegroundBudgetForDeveloperVerification() { return foregroundBudget; }
    boolean isPageVisibleForDeveloperVerification() { return !pageHidden(); }
    /** One-shot controlled P09 negative available only inside the developer verifier. */
    void startForDeveloperVerification(GenerationRequest request,
            ControlledP09NegativeForDeveloperVerification controlledP09Negative) {
        if (controlledP09Negative == null || !sim.troubleshootDebug ||
                !sim.developerVerifierRunning)
            throw new IllegalStateException(
                "Controlled P09 negative requires an active developer-verification scope");
        start(request, null, true, false, normalMaximumJobMillis(request), false,
            controlledP09Negative);
        if (watchdog != null) { watchdog.cancel(); watchdog = null; }
        if (continuation != null) { continuation.cancel(); continuation = null; }
    }
    /** Developer-only manual turns using the normal cache-enabled stages. */
    void startForDiagnosticCacheVerification(GenerationRequest request) {
        start(request, null, true, true, normalMaximumJobMillis(request), false, null);
        if (watchdog != null) { watchdog.cancel(); watchdog = null; }
        if (continuation != null) { continuation.cancel(); continuation = null; }
    }
    /**
     * Private measurement entry point.  Validate every capability before the
     * normal start path can cancel a job or change simulator state.
     */
    void startForDiagnosticCacheVerification(GenerationRequest request,
            long maximumJobMillis) {
        if (request == null || !request.isPrivateDiagnosticQualification())
            throw new IllegalArgumentException(
                "Diagnostic cache measurement requires an immutable private qualification request");
        if (!sim.troubleshootDebug || !sim.developerVerifierRunning)
            throw new IllegalStateException(
                "Diagnostic cache measurement requires debug and developer-verifier scope");
        if (maximumJobMillis < MAX_JOB_MILLIS ||
                maximumJobMillis > MAX_DIAGNOSTIC_MEASUREMENT_JOB_MILLIS)
            throw new IllegalArgumentException("Diagnostic measurement deadline is outside 90000..300000 ms");
        start(request, null, true, true, maximumJobMillis, true, null);
        if (watchdog != null) { watchdog.cancel(); watchdog = null; }
        if (continuation != null) { continuation.cancel(); continuation = null; }
    }
    void advanceForDeveloperVerification() {
        if (continuation != null) { continuation.cancel(); continuation = null; }
        advance();
    }

    void start(GenerationRequest request, Completion completion, boolean asynchronous) {
        start(request, completion, asynchronous, true, normalMaximumJobMillis(request), false, null);
    }

    void startSessionRestore(GenerationRequest request, PlayerSessionSave saved, Completion completion) {
        if (saved == null || !PlayerLaunchRequest.parse(saved.replay).generation().canonical().equals(request.canonical()))
            throw new IllegalArgumentException("Saved challenge differs from the restore request");
        start(request, completion, true, false, normalMaximumJobMillis(request), false, null, saved);
    }

    /**
     * Private held-family restart reconstruction. Identity and scope failures
     * are rejected before the shared start path can cancel current work.
     */
    void startSessionRestoreForQualification(GenerationRequest request, PlayerSessionSave saved) {
        if (request == null || saved == null)
            throw new IllegalArgumentException("Missing private session restore identity");
        if (!sim.troubleshootDebug || !sim.developerVerifierRunning)
            throw new IllegalStateException(
                "Private session restore requires debug and developer-verifier scope");
        if (!request.isPrivateDiagnosticQualification() || request.isCandidateSearch() ||
                !Rb56Plan.FAMILY_ID.equals(request.getFamilyId()))
            throw new IllegalArgumentException(
                "Private session restore requires the held exact qualification request");
        PlayerSessionReplay identity = PlayerSessionReplay.parse(saved.replay);
        if (!identity.isPrivateQualification() || !identity.matches(request))
            throw new IllegalArgumentException(
                "Saved private session differs from the exact qualification request");
        start(request, null, true, false, MAX_JOB_MILLIS, true, null, saved);
        if (watchdog != null) { watchdog.cancel(); watchdog = null; }
        if (continuation != null) { continuation.cancel(); continuation = null; }
    }
    /** An imported circuit is what its author drew, so no difficulty is promised for it. */
    private static boolean requiresDifficultyMatch(GenerationRequest request) {
        return request.getDifficulty() != null &&
            !ImportedBoardGenerator.FAMILY_ID.equals(request.getFamilyId());
    }

    private static long normalMaximumJobMillis(GenerationRequest request) {
        if (request == null) throw new IllegalArgumentException("Missing generation request");
        GenerationExecutionPolicy policy = request.getExecutionPolicy();
        if (policy == null) throw new IllegalArgumentException("Missing generation execution contract");
        policy.requireRequest(request);
        PlayerFamilyCatalog.requireNormalPlayerEnabled(request.getFamilyId());
        return policy.maximumJobMillis;
    }

    /**
     * Developer verification keeps the serial proof oracle cold and explicit.
     * Normal player generation alone may reuse a completed value artifact.
     */
    private void start(GenerationRequest request, Completion completion, boolean asynchronous,
            boolean allowDiagnosticProofReuse, long maximumJobMillis,
            boolean measurementOnly,
            ControlledP09NegativeForDeveloperVerification controlledP09Negative) {
        start(request, completion, asynchronous, allowDiagnosticProofReuse, maximumJobMillis,
            measurementOnly, controlledP09Negative, null);
    }

    private void start(GenerationRequest request, Completion completion, boolean asynchronous,
            boolean allowDiagnosticProofReuse, long maximumJobMillis, boolean measurementOnly,
            ControlledP09NegativeForDeveloperVerification controlledP09Negative, PlayerSessionSave saved) {
        if (request == null || advancing)
            throw new IllegalStateException("Generation cannot start inside an active stage");
        if (request.isPrivateDiagnosticQualification() != measurementOnly)
            throw new IllegalStateException(
                "Private qualification requests require the diagnostic measurement entry point");
        if (measurementOnly && (!sim.troubleshootDebug || !sim.developerVerifierRunning ||
                maximumJobMillis < MAX_JOB_MILLIS ||
                maximumJobMillis > MAX_DIAGNOSTIC_MEASUREMENT_JOB_MILLIS))
            throw new IllegalStateException("Diagnostic measurement scope or deadline changed before start");
        if (controlledP09Negative != null &&
                (measurementOnly || !sim.troubleshootDebug || !sim.developerVerifierRunning))
            throw new IllegalStateException(
                "Controlled P09 negative escaped its developer-verification scope");
        if (!measurementOnly && maximumJobMillis != normalMaximumJobMillis(request))
            throw new IllegalStateException("Normal generation deadline differs from its execution contract");
        cancel();
        if (services != null && services.hasSavedOwners())
            throw new IllegalStateException("Previous generation has incomplete cleanup");
        if (!sim.isGeneratedRuntimeSettled() || sim.activeMeasurementOverlay)
            throw new IllegalStateException("Generation requires an idle settled owner");
        foregroundBudget = asynchronous && !sim.troubleshootDebug;
        foregroundClock = new ForegroundGenerationClock((long)MonotonicClock.millis(),
            foregroundBudget && pageHidden());
        GeneratedDiagnosticProofCache proofCache = measurementOnly ?
            diagnosticMeasurementProofs : diagnosticProofs;
        if (measurementOnly) diagnosticMeasurementWorkTimings.clear();
        services = new Services(request, completion, allowDiagnosticProofReuse,
            proofCache, measurementOnly, controlledP09Negative, saved);
        job = new GenerationJob(services, maximumJobMillis, MAX_JOB_STEPS, MAX_STEP_MILLIS);
        yields = 0; cancelledAt = 0; cancellationLatency = 0; maxAdvanceMillis = 0;
        lastRoutingElapsedMillis = 0; lastProofElapsedMillis = 0;
        lastCompletedProofWorkUnits = 0;
        lastCleanupAudit = null;
        startedAt = lastProgressAt = (long)MonotonicClock.millis(); expectedProofUnits = 0;
        sim.setGenerationBusy(true, "Preparing board...");
        try {
            if (asynchronous) { if (!isProgressPaused()) { schedule(); watch(job); } }
            else while (isRunning()) advance();
        } catch (Throwable failure) {
            job.failInfrastructure(failure);
            completed();
        }
    }

    private void visibilityChanged() {
        if (!foregroundBudget || !isRunning() || advancing) return;
        boolean hidden = pageHidden();
        foregroundClock.setPaused((long)MonotonicClock.millis(), hidden);
        if (hidden) {
            if (continuation != null) { continuation.cancel(); continuation = null; }
            if (watchdog != null) { watchdog.cancel(); watchdog = null; }
        } else {
            if (continuation == null) schedule();
            if (watchdog == null) watch(job);
        }
        if (sim.playerSessionController != null) sim.playerSessionController.refresh();
    }
    private static boolean pageHidden() {
        return com.google.gwt.core.client.GWT.isClient() && nativePageHidden();
    }
    private static native boolean nativePageHidden() /*-{ return !!$doc.hidden; }-*/;
    private native void installVisibilityListener() /*-{
        var owner = this;
        $doc.addEventListener('visibilitychange', $entry(function() {
            owner.@com.lushprojects.circuitjs1.client.GenerationCoordinator::visibilityChanged()();
        }));
    }-*/;

    private void watch(final GenerationJob watched) {
        if (watchdog != null) watchdog.cancel();
        watchdog = new Timer() {
            public void run() {
                if (job != watched || advancing || isProgressPaused()) return;
                if (!watched.isRunning()) { completed(); return; }
                try { watched.checkpoint(); }
                catch (Throwable failure) {
                    watched.advance(); // Complete the marked terminal job's exact abort.
                    completed(); return;
                }
                if (continuation == null) GenerationCoordinator.this.schedule();
            }
        };
        watchdog.scheduleRepeating(1000);
    }

    private void schedule() {
        final GenerationJob scheduledJob = job;
        continuation = new Timer() {
            public void run() {
                if (job != scheduledJob || !scheduledJob.isRunning()) return;
                continuation = null;
                if (foregroundBudget && pageHidden()) { visibilityChanged(); return; }
                long turnStarted = (long)MonotonicClock.millis();
                for (int unit = 0; unit < MAX_UNITS_PER_TURN && scheduledJob.isRunning(); unit++) {
                    advance();
                    if (scheduledJob.isRunning() && scheduledJob.getStage() == GenerationJob.Stage.PUBLISH &&
                            services != null && services.restoredSession != null) break;
                    if ((long)MonotonicClock.millis() - turnStarted >= TURN_TARGET_MILLIS) break;
                }
                if (scheduledJob.isRunning()) { yields++; GenerationCoordinator.this.schedule(); }
            }
        };
        continuation.schedule(1);
    }
    private void advance() {
        if (!isRunning() || advancing) return;
        advancing = true;
        long began = (long)MonotonicClock.millis();
        boolean entered = false;
        try {
            try {
                if (injectedTurnFailure == TurnFailure.ENTER)
                    throw new IllegalStateException("Injected generation scope entry failure");
                GenerationWorkScope.enter(job);
                entered = true;
                job.advance();
            } catch (Throwable failure) {
                job.failInfrastructure(failure);
            } finally {
                if (entered) {
                    try { GenerationWorkScope.exit(job); }
                    catch (Throwable failure) { job.failInfrastructure(failure); }
                }
            }
            if (isRunning()) {
                try {
                    if (injectedTurnFailure == TurnFailure.PAUSE)
                        throw new IllegalStateException("Injected generation pause failure");
                    services.pause();
                    sim.setGenerationBusy(true, "Preparing board...");
                } catch (Throwable failure) { job.failInfrastructure(failure); }
            }
        } finally {
            maxAdvanceMillis = Math.max(maxAdvanceMillis, Math.max(0, (long)MonotonicClock.millis() - began));
            lastProgressAt = (long)MonotonicClock.millis();
            advancing = false;
        }
        if (!isRunning()) completed();
    }
    void cancel() {
        if (!isRunning()) return;
        if (continuation != null) { continuation.cancel(); continuation = null; }
        cancelledAt = (long)MonotonicClock.millis();
        // UI cancellation runs between stages; checkpoint cancellation also works
        // inside a stage without ever issuing a partial receipt.
        boolean wasAdvancing = advancing;
        advancing = true;
        try { job.cancel(); }
        finally { advancing = wasAdvancing; }
        if (!wasAdvancing) completed();
    }
    private void completed() {
        if (services == null || services.notified) return;
        final Services finished = services;
        final GenerationJob terminal = job;
        finished.notified = true;
        lastRoutingElapsedMillis = finished.getRoutingElapsedMillis();
        lastProofElapsedMillis = finished.getProofElapsedMillis();
        lastDiagnosticMeasurementWorkTimings = copyWorkTimings(
            diagnosticMeasurementWorkTimings);
        if (continuation != null) { continuation.cancel(); continuation = null; }
        if (watchdog != null) { watchdog.cancel(); watchdog = null; }
        if (cancelledAt != 0) cancellationLatency = Math.max(0, (long)MonotonicClock.millis() - cancelledAt);
        // Presentation failure must not strand the public session in PREPARING.
        // Deliver exactly once even when restoring old UI controls throws.
        try {
            sim.setGenerationBusy(false, terminal.getOutcome() == GenerationJob.Outcome.PASS ? "" :
                terminal.getOutcome() == GenerationJob.Outcome.CANCELLED ? "Board preparation cancelled." :
                "The board could not be prepared.");
        } finally {
            try {
                if (terminal.getOutcome() != GenerationJob.Outcome.INFRASTRUCTURE_FAILURE || finished.cleanupComplete)
                    finished.releaseSavedOwners();
            } finally {
                if (finished.completion != null)
                    finished.completion.complete(terminal,
                        terminal.getOutcome() == GenerationJob.Outcome.PASS ? finished.candidate : null);
            }
        }
    }

    private static Map<String, long[]> copyWorkTimings(Map<String, long[]> source) {
        Map<String, long[]> copy = new LinkedHashMap<String, long[]>();
        for (Map.Entry<String, long[]> entry : source.entrySet()) {
            long[] values = entry.getValue();
            long[] copied = new long[values.length];
            System.arraycopy(values, 0, copied, 0, values.length);
            copy.put(entry.getKey(), copied);
        }
        return copy;
    }

    private void recordMeasurementWorkTiming(String label, long elapsedMillis) {
        long[] timing = diagnosticMeasurementWorkTimings.get(label);
        if (timing == null) {
            timing = new long[3];
            diagnosticMeasurementWorkTimings.put(label, timing);
        }
        timing[0]++;
        timing[1] += Math.max(0, elapsedMillis);
        timing[2] = Math.max(timing[2], Math.max(0, elapsedMillis));
    }

    private final class Services implements GenerationJob.Services, GenerationJob.PublicationPreparation {
        private final GenerationRequest selection;
        private GenerationRequest request;
        private final Completion completion;
        private final PlayerSessionSave restoredSession;
        private final boolean allowDiagnosticProofReuse;
        private final GeneratedDiagnosticProofCache proofCache;
        private final boolean measurementOnly;
        private GeneratedBoardInstance original;
        private GeneratedChallengeController originalController;
        private Object originalGraph;
        private GenerationRequest.Prepared prepared;
        private String realizationManifest;
        private GeneratedBoardInstance candidate;
        private String candidateNoveltyFingerprint;
        private GenerationRequest.ConstructionSession constructionSession;
        private FreshGeneratedRuntimeInstallation.Staged installation;
        private GeneratedDiagnosticProofService.Session proof;
        private GeneratedDiagnosticProofReceipt proofReceipt;
        private GeneratedDiagnosticContextKey proofContextKey;
        private String dependencyContext;
        private String rawTemporalDependencyCanonical;
        private boolean proofCacheHit;
        private boolean proofCachePublicationPending;
        private GeneratedDiagnosticProofCache.Entry pendingProofCacheEntry;
        private DifficultyAssessment difficulty;
        private ControlledP09NegativeForDeveloperVerification controlledP09Negative;
        private boolean notified, cleanupComplete;
        private RestorePublicationPermit restorePublication;

        /** Pristine proof authorizes only this exact private reconstruction. */
        private final class RestorePublicationPermit {
            private final GenerationJob ownedJob = job;
            private final GenerationRequest ownedRequest = request;
            private final String manifest = request.canonical();
            private final GeneratedBoardInstance owner = candidate;
            private final GeneratedChallengeController controller = sim.getGeneratedChallengeController();
            private final Object graph = sim.elmList;
            private final FreshGeneratedRuntimeInstallation.Staged staged = installation;
            private final PlayerSessionSave saved = restoredSession;
            private final GeneratedDiagnosticProofReceipt baselineProof = proofReceipt;
            private final GeneratedDiagnosticContextKey baselineKey = proofContextKey;
            private final String context = dependencyContext, temporal = rawTemporalDependencyCanonical;
            private final int expectedUnits = PlayerSessionState.restoreWorkUnits(restoredSession);
            private final String configuration = GenerationDependencyContext.captureRestoreConfiguration(sim);
            private String yieldContext = captureRestoreContext();
            private String yieldSemantic = PlayerSessionState.semanticSignature(sim);
            private String yieldContinuity = captureRestoreContinuity();
            private int completedUnits;
            private boolean consumed;

            void require(String expected) {
                if (consumed || services != Services.this || job != ownedJob ||
                        ownedJob.getOutcome() != GenerationJob.Outcome.RUNNING ||
                        ownedJob.getStage() != GenerationJob.Stage.PUBLISH ||
                        request != ownedRequest || !manifest.equals(request.canonical()) ||
                        candidate != owner || installation != staged || restoredSession != saved ||
                        sim.getGeneratedBoardInstance() != owner || sim.getGeneratedChallengeController() != controller ||
                        sim.elmList != graph || !staged.ownsCandidate() ||
                        proofReceipt != baselineProof || proofContextKey != baselineKey ||
                        !context.equals(expected) || !context.equals(dependencyContext) ||
                        !temporal.equals(rawTemporalDependencyCanonical) ||
                        completedUnits != expectedUnits ||
                        staged.getCompletedSessionRestoreUnits() != expectedUnits ||
                        !staged.hasCompletedSessionRestore(saved) ||
                        job.getCandidateStageWorkCount(GenerationJob.Stage.PUBLISH) != expectedUnits + 1)
                    throw new GenerationJob.Stale("Restored publication permit is incomplete, foreign or consumed");
                requireYieldBoundary();
                staged.requireRestoredSession(saved);
            }
            void requireYieldBoundary() {
                if (consumed || services != Services.this || job != ownedJob || request != ownedRequest ||
                        ownedJob.getOutcome() != GenerationJob.Outcome.RUNNING ||
                        ownedJob.getStage() != GenerationJob.Stage.PUBLISH ||
                        candidate != owner || installation != staged || restoredSession != saved ||
                        sim.getGeneratedBoardInstance() != owner || sim.getGeneratedChallengeController() != controller ||
                        sim.elmList != graph || !staged.ownsCandidate())
                    throw new GenerationJob.Stale("Session reconstruction lost its exact owner between units");
                if (controller.getDiagnosticProofReceipt() != baselineProof)
                    throw new GenerationJob.Stale("Session reconstruction changed its pristine diagnostic proof receipt");
                staged.enterStep();
                requireFixedDependencies();
                if (!yieldContext.equals(captureRestoreContext()) ||
                        !yieldSemantic.equals(PlayerSessionState.semanticSignature(sim)) ||
                        !yieldContinuity.equals(captureRestoreContinuity()))
                    throw new GenerationJob.Stale("Session reconstruction state changed between owned units");
            }
            private void requireFixedDependencies() {
                if (!temporal.equals(captureRawTemporalDependency()) ||
                        !configuration.equals(GenerationDependencyContext.captureRestoreConfiguration(sim)))
                    throw new GenerationJob.Stale("Session reconstruction changed retained proof configuration");
            }
            void completedUnit() {
                requireFixedDependencies();
                yieldContext = captureRestoreContext();
                yieldSemantic = PlayerSessionState.semanticSignature(sim);
                yieldContinuity = captureRestoreContinuity();
                completedUnits++;
            }
            void consume(String expected) { require(expected); consumed = true; }
            void revoke() { consumed = true; }
        }

        private String captureRestoreContext() {
            return GenerationDependencyContext.capture(sim, candidate, request.canonical(), realizationManifest).canonical();
        }
        private String captureRestoreContinuity() {
            return Long.toHexString(Double.doubleToLongBits(sim.t)) + "/" + sim.timeStepCount + "/" +
                Long.toHexString(Double.doubleToLongBits(sim.timeStepAccum));
        }

        Services(GenerationRequest request, Completion completion, boolean allowDiagnosticProofReuse,
                GeneratedDiagnosticProofCache proofCache, boolean measurementOnly,
                ControlledP09NegativeForDeveloperVerification controlledP09Negative, PlayerSessionSave saved) {
            restoredSession = saved;
            if (proofCache == null)
                throw new IllegalArgumentException("Missing diagnostic proof cache owner");
            this.selection = request; this.request = request.candidate(0); this.completion = completion;
            this.allowDiagnosticProofReuse = allowDiagnosticProofReuse;
            this.proofCache = proofCache;
            this.measurementOnly = measurementOnly;
            this.controlledP09Negative = controlledP09Negative;
            original = sim.getGeneratedBoardInstance();
            originalController = sim.getGeneratedChallengeController();
            originalGraph = sim.elmList;
        }
        long getRoutingElapsedMillis() {
            return candidate == null || candidate.getPcbLayout() == null ? 0 :
                Math.max(0, candidate.getPcbLayout().getGenerationRoutingMillis());
        }
        long getProofElapsedMillis() {
            return proof == null ? 0 : Math.max(0, proof.getElapsedMillis());
        }
        public int candidateCount() { return selection.candidateCount(); }
        public String manifest(int index) { return selection.candidateManifest(index); }
        public void beginCandidate(int index) {
            if (installation != null || candidate != null || proof != null || proofReceipt != null ||
                    constructionSession != null)
                throw new IllegalStateException("Previous candidate still owns resources");
            request = selection.candidate(index);
            expectedProofUnits = 0; cleanupComplete = false; proofContextKey = null;
            candidateNoveltyFingerprint = null;
            lastCompletedProofWorkUnits = 0;
            dependencyContext = null; rawTemporalDependencyCanonical = null; proofCacheHit = false;
            proofCachePublicationPending = false;
            pendingProofCacheEntry = null;
        }
        public String resolve() {
            try { prepared = request.resolve(plans); }
            catch (ChallengeContractException incompatible) {
                switch (incompatible.getCode()) {
                case UNSUPPORTED_VERSION:
                case UNSUPPORTED_ID:
                case UNSUPPORTED_CONSTRAINT:
                case CONTRADICTORY_CONSTRAINT:
                case EMPTY_CANDIDATES:
                    throw new GenerationJob.Rejected(incompatible.getMessage(), incompatible);
                default:
                    // Malformed internal declarations remain programming errors.
                    throw incompatible;
                }
            }
            return prepared.canonical();
        }
        public String healthy() {
            job.checkpoint();
            if (installation == null) {
                try {
                    if(constructionSession==null)constructionSession=prepared.beginConstruction();
                    if(!constructionSession.advance())return null;
                    GenerationRequest.Construction construction = constructionSession.result();
                    candidate = construction.instance;
                    realizationManifest = construction.realizationManifest;
                    constructionSession=null;
                }
                catch (PcbRoutingRejectedException rejection) { throw new GenerationJob.Rejected(rejection.getMessage()); }
                catch (BoundedGeneratedBoardAssembler.AssemblyFailure failure) {
                    if (!failure.isCleanupSucceeded())
                        throw new GenerationJob.Failure(GenerationJob.Outcome.INFRASTRUCTURE_FAILURE,
                            "Generation assembly cleanup failed", failure);
                    if (failure.getCause() instanceof PcbRoutingRejectedException)
                        throw new GenerationJob.Rejected(failure.getCause().getMessage());
                    throw failure;
                }
                job.checkpoint();
                if (candidate == null || candidate.getPcbLayout() == null)
                    throw new IllegalStateException("Native generation returned incomplete physical ownership");
                if (!measurementOnly) request.getExecutionPolicy().requireOwner(candidate);
                int proofUnits = GeneratedDiagnosticProofService.requiredWorkUnits(candidate,
                    request.requiresExplicitCompletion());
                expectedProofUnits = proofUnits;
                int minimumProofUnits = GeneratedDiagnosticProofService.minimumWorkUnits(candidate,
                    request.requiresExplicitCompletion());
                long otherUnits = candidate.getTemporalBehavior() == null ? 5 :
                    4 + GeneratedRuntimeDeveloperSettlement.requiredProfileWorkUnits(
                        candidate.getTemporalBehavior(), GeneratedTemporalBehavior.Profile.HEALTHY) +
                    GeneratedRuntimeDeveloperSettlement.requiredProfileWorkUnits(
                        candidate.getTemporalBehavior(), GeneratedTemporalBehavior.Profile.FAULTED);
                if (restoredSession != null) otherUnits += PlayerSessionState.restoreWorkUnits(restoredSession);
                if (minimumProofUnits > MAX_JOB_STEPS - otherUnits)
                    throw new GenerationJob.Failure(GenerationJob.Outcome.WORK_EXHAUSTED,
                        "Diagnostic program exceeds the current generation work budget");
                if (request.isComposition()) candidate.getPhysicalBoardRuntime().validateSupportedCompositionProviders();
                installation = new FreshGeneratedRuntimeInstallation.Staged(sim, candidate);
                installation.prepare(request.requiresExplicitCompletion());
            } else {
                installation.finishPreparation();
            }
            if (!installation.isPreparationComplete()) return null;
            GeneratedChallengeLifecycleEvidence evidence = sim.getGeneratedChallengeController().getLifecycleEvidence();
            if (!evidence.healthyFamilyValidated || !evidence.selectedFaultValidated)
                throw new IllegalStateException("Generation did not prove healthy and faulty CircuitJS behavior");
            return "CircuitJS:healthy-and-selected-fault:PASS;fresh-materialization-includes-layout;elements=" +
                candidate.getSimulationElements().size();
        }
        public String physical() {
            if (controlledP09Negative != null) {
                if (!sim.troubleshootDebug || !sim.developerVerifierRunning)
                    throw new IllegalStateException(
                        "Controlled P09 negative lost its developer-verification scope");
                int ordinal = job.getCandidateIndex();
                try {
                    controlledP09Negative.verifyAndReject(candidate, ordinal);
                } catch (SupportedEnvelope.Rejected rejection) {
                    if (!controlledP09Negative.verified(candidate, ordinal, rejection))
                        throw new IllegalStateException(
                            "Controlled P09 hook raised an unverified envelope rejection", rejection);
                    throw new GenerationJob.Rejected(
                        "Controlled P09 negative at candidate ordinal " + ordinal +
                        ": " + rejection.reason, rejection);
                }
            }
            try {
                installation.validatePhysical();
            } catch (Throwable failure) {
                throw new IllegalStateException(
                    "Generated board failed physical admission validation", failure);
            }
            if (selection.isCandidateSearch()) {
                candidateNoveltyFingerprint = PhysicalBoardFingerprint.novelty(candidate);
                recentBoards.requireNovel(candidateNoveltyFingerprint);
            }
            try {
                String dependency = dependencies();
                job.preflightProofWork(GeneratedDiagnosticProofService.minimumWorkUnits(candidate,
                    request.requiresExplicitCompletion()), expectedProofUnits, restoredSession == null ? 0 :
                    PlayerSessionState.restoreWorkUnits(restoredSession));
                return dependency;
            } catch (Throwable failure) {
                if (failure instanceof GenerationJob.Failure)
                    throw (GenerationJob.Failure) failure;
                throw new IllegalStateException(
                    "Generated board failed dependency-context capture", failure);
            }
        }
        public boolean proveNext() {
            if (proof == null && proofReceipt == null) {
                installation.enterStep();
                requireCurrentProofContext("diagnostic proof start");
                if (allowDiagnosticProofReuse)
                    proofReceipt = GeneratedDiagnosticProofService.reuseCachedIfPresent(sim,
                        candidate, sim.getGeneratedChallengeController(), proofCache,
                        proofContextKey);
                if (proofReceipt != null) {
                    proofCacheHit = true;
                    expectedProofUnits = 1;
                    lastCompletedProofWorkUnits = 1;
                    requireCurrentProofContext("warm diagnostic proof completion");
                    assessDifficulty();
                    if (job.getCandidateStageWorkCount(GenerationJob.Stage.HYPOTHESES) !=
                            completedProofWorkUnits())
                        throw new IllegalStateException(
                            "Warm diagnostic operation count differs from its declared program");
                    return false;
                }
                proof = GeneratedDiagnosticProofService.begin(sim, candidate,
                    sim.getGeneratedChallengeController(), new GeneratedDiagnosticProofService.Checkpoint() {
                        public void check() { job.checkpoint(); }
                    });
            }
            String measurementWorkLabel = measurementOnly ?
                proof.nextWorkLabelForDeveloperVerification() : null;
            long measurementWorkStarted = measurementOnly ? (long)MonotonicClock.millis() : 0;
            boolean more;
            try { more = proof.step(); }
            finally {
                if (measurementOnly)
                    recordMeasurementWorkTiming(measurementWorkLabel,
                        (long)MonotonicClock.millis() - measurementWorkStarted);
            }
            if (!more) {
                proofReceipt = proof.finish(proofContextKey);
                lastCompletedProofWorkUnits = proof.getCompletedWorkUnits();
                requireCurrentProofContext("serial diagnostic proof completion");
                if (allowDiagnosticProofReuse) {
                    /* Preflight the immutable artifact while this candidate is
                     * still private.  The cache itself remains untouched until
                     * after final publication below. */
                    pendingProofCacheEntry = proofCache.prepare(proofContextKey,
                        candidate, proofReceipt);
                    proofCachePublicationPending = true;
                }
                assessDifficulty();
                if (job.getCandidateStageWorkCount(GenerationJob.Stage.HYPOTHESES) !=
                        completedProofWorkUnits())
                    throw new IllegalStateException("Diagnostic operation count differs from its declared program");
            }
            return more;
        }
        public String symptom() {
            installation.enterStep();
            if (proofReceipt == null)
                throw new IllegalStateException("Generation has no completed diagnostic proof receipt");
            if (job.getCandidateStageWorkCount(GenerationJob.Stage.HYPOTHESES) !=
                    completedProofWorkUnits())
                throw new IllegalStateException("Diagnostic operation count differs from its declared program");
            sim.getGeneratedChallengeController().completeGenerationPresentation();
            return "selected-fault-validated;complete-hypotheses=" +
                proofReceipt.getEvidence().size() +
                ";scenario-compatible;answer-private";
        }
        public String dependencies() {
            if (restorePublication != null)
                throw new GenerationJob.Stale("Pristine dependency capture cannot follow session reconstruction");
            installation.enterStep();
            GenerationDependencyContext context = GenerationDependencyContext.capture(sim, candidate,
                request.canonical(), realizationManifest);
            GeneratedDiagnosticContextKey currentKey = context.diagnosticKey();
            String currentRawTemporalDependency = captureRawTemporalDependency();
            if (proofContextKey != null && (!proofContextKey.equals(currentKey) ||
                    rawTemporalDependencyCanonical == null ||
                    !rawTemporalDependencyCanonical.equals(currentRawTemporalDependency)))
                throw new GenerationJob.Stale(
                    "Generation dependency context changed before proof publication");
            proofContextKey = currentKey;
            dependencyContext = context.canonical();
            rawTemporalDependencyCanonical = currentRawTemporalDependency;
            return dependencyContext;
        }

        public boolean preparePublication() {
            if (restoredSession == null) return false;
            installation.enterStep();
            if (restorePublication == null) {
                if (selection.isCandidateSearch())
                    throw new GenerationJob.Stale("Session restoration requires its exact candidate");
                requireCurrentProofContext("session reconstruction authorization");
                requirePublicationAdmission();
                prepareQuickPlaySession();
                restorePublication = new RestorePublicationPermit();
            }
            if (installation.hasCompletedSessionRestore(restoredSession)) return false;
            if (restorePublication.consumed)
                throw new GenerationJob.Stale("Session reconstruction permit was revoked");
            restorePublication.requireYieldBoundary();
            installation.advanceSessionRestore(restoredSession);
            restorePublication.completedUnit();
            // Even the last reconstruction unit yields before the atomic commit.
            return true;
        }

        public void requirePublicationDependencies(String expected) {
            if (restoredSession == null) {
                if (!expected.equals(dependencies()))
                    throw new GenerationJob.Stale("Generation dependency context changed");
            } else {
                if (restorePublication == null)
                    throw new GenerationJob.Stale("Missing restored publication permit");
                restorePublication.require(expected);
            }
        }

        private void requirePublicationAdmission() {
            if (measurementOnly && (!sim.troubleshootDebug || !sim.developerVerifierRunning ||
                    !request.isPrivateDiagnosticQualification()))
                throw new GenerationJob.Stale(
                    "Private diagnostic measurement scope changed before publication");
            if (!measurementOnly) {
                PlayerFamilyCatalog.requireNormalPlayerEnabled(request.getFamilyId());
                request.getExecutionPolicy().requireOwner(candidate);
            }
            if (requiresDifficultyMatch(request)) {
                if (difficulty == null) throw new IllegalStateException("Missing difficulty admission evidence");
                difficulty.require(request.getDifficulty());
            }
        }

        private void prepareQuickPlaySession() {
            if (request.isQuickPlay()) {
                QuickPlaySelection selected = new QuickPlaySelection(request.getDescriptor().getDeviceIntent().getId(),
                    request.getDescriptor().getRootSeed());
                sim.quickPlaySession = QuickPlaySession.forCandidate(selected, candidate);
            }
        }
        public void publish(GenerationReceipt receipt) {
            if (receipt == null) throw new IllegalStateException("Missing generation proof receipt");
            if (restoredSession == null) requireCurrentProofContext("generation publication");
            requirePublicationAdmission();
            String physicalFingerprint = null;
            if (selection.isCandidateSearch()) {
                physicalFingerprint = PhysicalBoardFingerprint.novelty(candidate);
                if (candidateNoveltyFingerprint == null ||
                        !candidateNoveltyFingerprint.equals(physicalFingerprint))
                    throw new GenerationJob.Stale(
                        "Physical candidate changed after novelty admission");
                recentBoards.requireNovel(physicalFingerprint);
            }
            if (restoredSession == null) prepareQuickPlaySession();
            else {
                if (restorePublication == null)
                    throw new GenerationJob.Stale("Missing restored publication permit");
                restorePublication.consume(receipt.getDependencies());
            }
            installation.publish(restoredSession);
            if (physicalFingerprint != null) recentBoards.published(physicalFingerprint);
            /* A proof artifact becomes reusable only after the same candidate
             * passed final dependency validation and its fresh publication.
             * A failed/cancelled candidate never leaves a cache entry behind. */
            if (proofCachePublicationPending) {
                if (pendingProofCacheEntry == null)
                    throw new IllegalStateException("Missing preflighted diagnostic cache entry");
                proofCache.storePrepared(pendingProofCacheEntry);
                proofCachePublicationPending = false;
                pendingProofCacheEntry = null;
            }
        }
        public void abort() {
            Throwable failure = null;
            cleanupComplete = false;
            if (restorePublication != null) restorePublication.revoke();
            if (proof != null) {
                try { proof.cancel(); }
                catch (Throwable cleanup) { failure = cleanup; }
                finally { lastCleanupAudit = proof.getCleanupAudit(); }
                if (proof.hasPendingPrivateCleanup()) {
                    IllegalStateException incomplete = new IllegalStateException("Diagnostic private cleanup is incomplete");
                    if (failure == null) failure = incomplete;
                    else failure.addSuppressed(incomplete);
                }
            }
            try {
                if (proof != null && proof.hasPendingPrivateCleanup()) {
                    // Keep both exact private and protected owners reachable.
                    // Restoring the outer snapshot here would orphan an inner
                    // graph whose disposal or restoration did not complete.
                    throw new IllegalStateException("Private proof cleanup must finish before outer restoration");
                }
                if (installation != null) installation.abort();
                else if (candidate != null) {
                    candidate.getExternalPowerBindings().setConnected(false);
                    for (CircuitElm element : candidate.getSimulationElements()) {
                        if (sim.elmList.contains(element))
                            throw new IllegalStateException("Generation cleanup found a live element");
                        element.delete();
                    }
                }
            } catch (Throwable cleanup) {
                if (failure == null) failure = cleanup;
                else if (failure != cleanup) failure.addSuppressed(cleanup);
            }
            if (failure instanceof Error) throw (Error)failure;
            if (failure instanceof RuntimeException) throw (RuntimeException)failure;
            if (failure != null) throw new IllegalStateException("Generation cleanup failed", failure);
            cleanupComplete = true;
            // Restore succeeded before making the next exact candidate eligible.
            // The protected original stays owned until the entire launch terminates.
            installation = null; proof = null; candidate = null; constructionSession = null;
            restorePublication = null;
            proofReceipt = null; proofContextKey = null; dependencyContext = null;
            rawTemporalDependencyCanonical = null;
            proofCacheHit = false; proofCachePublicationPending = false;
            pendingProofCacheEntry = null;
            prepared = null; realizationManifest = null; difficulty = null;
        }
        public boolean isCurrent() {
            if (services != this) return false;
            if (installation == null)
                return sim.getGeneratedBoardInstance() == original &&
                    sim.getGeneratedChallengeController() == originalController && sim.elmList == originalGraph;
            return installation.ownsCandidate() || (proof != null &&
                FreshGeneratedRuntimeInstallation.isInProgress(sim) && proof.ownsWorkingOwner());
        }
        public long nowMillis() {
            long wall = (long)MonotonicClock.millis();
            return foregroundBudget ? foregroundClock.nowMillis(wall) : wall;
        }
        void pause() {
            if (proof != null && job.getStage() == GenerationJob.Stage.HYPOTHESES) proof.pause();
            else if (installation != null) installation.pause();
        }
        void releaseSavedOwners() {
            if (proof != null) lastCleanupAudit = proof.getCleanupAudit();
            original = null; originalController = null; originalGraph = null;
            installation = null; proof = null; proofReceipt = null; proofContextKey = null;
            restorePublication = null;
            dependencyContext = null; rawTemporalDependencyCanonical = null;
            proofCacheHit = false; proofCachePublicationPending = false;
            pendingProofCacheEntry = null;
            prepared = null; constructionSession = null;
            candidateNoveltyFingerprint = null;
            controlledP09Negative = null;
            if (job.getOutcome() != GenerationJob.Outcome.PASS) candidate = null;
        }
        boolean hasSavedOwners() {
            return original != null || originalGraph != null || originalController != null ||
                installation != null || proof != null || constructionSession != null;
        }

        private int completedProofWorkUnits() {
            int actual = proofCacheHit ? 1 : proof.getCompletedWorkUnits();
            int maximum = proofCacheHit ? 1 : GeneratedDiagnosticProofService.requiredWorkUnits(candidate,
                request.requiresExplicitCompletion());
            if (actual < 1 || actual > maximum)
                throw new IllegalStateException("Diagnostic operation count exceeds its declared bound");
            return actual;
        }

        private void assessDifficulty() {
            if (request.getDifficulty() == null) return;
            difficulty = DifficultyAssessment.assess(candidate, proofReceipt);
            if (requiresDifficultyMatch(request) && difficulty.profile != request.getDifficulty())
                throw new GenerationJob.Rejected("The proved board does not match the requested difficulty");
        }

        /**
         * The same complete dependency capture must survive physical
         * validation, a cold or warm diagnostic proof, and final publication.
         * Cache entries are not allowed to turn a state change into a valid
         * receipt merely because their lookup began earlier.
         */
        private void requireCurrentProofContext(String boundary) {
            if (proofContextKey == null || dependencyContext == null ||
                    rawTemporalDependencyCanonical == null)
                throw new IllegalStateException("Missing generation dependency context at " + boundary);
            GenerationDependencyContext current = GenerationDependencyContext.capture(sim, candidate,
                request.canonical(), realizationManifest);
            if (!proofContextKey.equals(current.diagnosticKey()) ||
                    !dependencyContext.equals(current.canonical()) ||
                    !rawTemporalDependencyCanonical.equals(captureRawTemporalDependency()))
                throw new GenerationJob.Stale("Generation dependency context changed at " + boundary);
        }

        /**
         * Cache lookup identifies declared model/recipe inputs. This exact,
         * owner-bound reading identity separately guards a captured temporal
         * reference from mutation between proof and publication.
         */
        private String captureRawTemporalDependency() {
            if (candidate == null)
                throw new IllegalStateException("Missing generated board for temporal dependency capture");
            GeneratedTemporalBehavior temporal = candidate.getTemporalBehavior();
            if (temporal == null) return "NONE";
            GeneratedTemporalDependency dependency = temporal.getDependency(candidate);
            if (dependency == null)
                throw new IllegalStateException("Temporal behavior returned no raw dependency contract");
            return dependency.canonical();
        }
    }
}
