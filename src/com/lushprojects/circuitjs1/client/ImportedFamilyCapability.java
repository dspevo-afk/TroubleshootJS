package com.lushprojects.circuitjs1.client;

/**
 * Offers one checked imported design to the game as a board family. Its request names the
 * source text and declarations, so no plan or proof carries over to a different design.
 */
final class ImportedFamilyCapability implements StagedFamilyCapability {
    private final ImportedAnalysis analysis;
    private final DifficultyProfile profile;

    ImportedFamilyCapability(ImportedAnalysis analysis) {
        if (analysis == null) throw new IllegalArgumentException("Missing checked design");
        this.analysis = analysis;
        profile = DifficultyProfile.forParts(
            new ImportedBoardGenerator(analysis).createBoard().getComponentIds().size());
    }

    public String familyId() { return ImportedBoardGenerator.FAMILY_ID; }
    public String displayName() { return "Imported circuit"; }
    public String routeId() { return "imported"; }
    public DifficultyProfile candidateProfile() { return profile; }
    public GenerationExecutionPolicy executionPolicy() { return GenerationExecutionPolicy.SMALL_BOARD; }
    public String physicalAdmissionIdentity() { return SupportedEnvelope.current().identity(); }
    public boolean supportsPrivateQualification() { return false; }

    public Plan resolve(long seed) { return new SeededPlan(seed); }

    public String canonicalIdentity(Plan plan) {
        return analysis.design.identity() + ";seed=" + Long.toString(seeded(plan).seed);
    }

    public String canonicalRequest(Plan plan, RequestIdentity request) {
        return "tsj-generation-request/6;imported@1;native;" + request.descriptorCanonical +
            ";design=" + canonicalIdentity(plan) + ";replay=" + request.replayEpoch +
            ";quickPlay=" + request.quickPlay + ";layout=" + request.layoutVersion +
            ";physicalAdmission=" + request.physicalAdmissionIdentity +
            ";executionPolicy=" + request.executionPolicyCanonical +
            ";familyExecution=" + request.familyExecutionCanonical +
            ";admission=" + request.admissionVersion + ";search=" + request.candidateSearch +
            ";difficulty=" + request.difficulty + "@" + request.difficultyVersion +
            ";assessment=" + request.assessmentVersion;
    }

    public ConstructionSession beginConstruction(final Plan plan) {
        final long seed = seeded(plan).seed;
        final ImportedBoardGenerator generator = new ImportedBoardGenerator(analysis);
        final TroubleshootBoard board = generator.createBoard();
        // Routing is spread over job steps; a circuit that cannot be routed ends the job there.
        final SeededPcbLayoutGenerator.Session routing =
            ProceduralPcbLayout.begin(board, seed, ImportedBoardGenerator.FAMILY_ID);
        return new ConstructionSession() {
            private GenerationRequest.Construction result;

            public boolean advance() {
                if (result != null) throw new IllegalStateException("Construction already completed");
                if (!routing.advance()) return false;
                PcbBoardLayout routed = routing.result();
                routed.seal();
                GeneratedBoardInstance instance;
                ProceduralPcbLayout.beginReuse(routed, board);
                try { instance = generator.generate(seed); }
                finally { ProceduralPcbLayout.endReuse(); }
                result = new GenerationRequest.Construction(instance, canonicalIdentity(plan));
                return true;
            }

            public GenerationRequest.Construction result() {
                if (result == null) throw new IllegalStateException("Construction is incomplete");
                return result;
            }
        };
    }

    private static SeededPlan seeded(Plan plan) {
        if (!(plan instanceof SeededPlan))
            throw new IllegalArgumentException("Resolved plan belongs to a different family capability");
        return (SeededPlan) plan;
    }

    private static final class SeededPlan implements Plan {
        final long seed;
        SeededPlan(long seed) { this.seed = seed; }
    }
}
