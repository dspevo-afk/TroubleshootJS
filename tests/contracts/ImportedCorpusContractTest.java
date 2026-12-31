package com.lushprojects.circuitjs1.client;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.Vector;

/**
 * IMPORT-5: circuits as people draw them each end as a playable board or as a stated refusal
 * at a stated step, the same way every time.
 */
public final class ImportedCorpusContractTest {
    private static final String FOLDER = "tests/fixtures/import-corpus/";
    private static int assertions;

    /** Where an import stopped, and why; or that a board was made. */
    private static final class Outcome {
        final String category, detail;
        final ImportedAnalysis analysis;
        Outcome(String category, String detail, ImportedAnalysis analysis) {
            this.category = category; this.detail = detail; this.analysis = analysis;
        }
        public String toString() { return category + (detail.length() > 0 ? ": " + detail : ""); }
    }

    public static void main(String[] args) throws Exception {
        CirSim prior = CircuitElm.sim;
        try {
            ImportedCircuitContractTest.configure(new Q30ServiceFlowContractTest.NativeServiceCirSim());
            int playable = 0, refused = 0;
            for (String line : read(FOLDER + "manifest.txt").split("\n")) {
                if (line.length() == 0 || line.startsWith("#")) continue;
                String[] entry = line.split("\\|", -1);
                String text = read(FOLDER + entry[0] + ".txt");
                Outcome outcome = evaluate(text, entry[1], entry[2]);
                System.out.println("CORPUS " + entry[0] + " -> " + outcome);
                boolean play = "PLAY".equals(entry[3]);
                String expected = play ? "QUALIFIED" : entry[3];
                check(expected.equals(outcome.category), entry[0] + " should be " + expected +
                    " but is " + outcome);
                if (!"QUALIFIED".equals(expected)) {
                    check(outcome.detail.indexOf(entry[4]) >= 0, entry[0] + " reason: " + outcome);
                    check(outcome.toString().equals(evaluate(text, entry[1], entry[2]).toString()),
                        entry[0] + " is reported the same way twice");
                    refused++;
                    continue;
                }
                playable++;
                if (play) ImportedCircuitContractTest.playEveryFault(outcome.analysis,
                    parts(outcome.analysis));
            }
            check(playable >= 12 && refused >= 10, "the corpus holds both kinds: " + playable + "/" +
                refused);
        } finally { CircuitElm.sim = prior; }
        System.out.println("PASS: imported corpus contracts assertions=" + assertions);
    }

    private static Outcome evaluate(String text, String loads, String expect) {
        ImportedDesign design;
        try { design = ImportedDesign.of(ImportedCircuit.read(text), loads); }
        catch (IllegalArgumentException refusal) {
            String why = refusal.getMessage();
            return new Outcome(why.indexOf("mark a resistor") >= 0 ? "NEEDS_AUTHOR_INPUT" :
                "UNSUPPORTED_CAPABILITY", why, null);
        }
        ImportedAnalysis analysis;
        try {
            design.expect(expect);
            analysis = ImportedAnalysis.run(design);
        } catch (IllegalArgumentException refusal) {
            return new Outcome("HEALTHY_VERIFICATION_FAILED", refusal.getMessage(), null);
        }
        PlayerFamilyCatalog.importFamily(new ImportedFamilyCapability(analysis));
        try {
            GeneratedBoardInstance owner = ImportedCircuitContractTest.prepare(1);
            owner.getPcbLayout().validateGeometry(owner.getBoard());
            int steps = GeneratedDiagnosticProofService.minimumWorkUnits(owner, false);
            for (CircuitElm element : owner.getSimulationElements()) element.delete();
            // Room is left for the job's other steps.
            if (steps > GenerationCoordinator.MAX_JOB_STEPS - 40)
                return new Outcome("DIAGNOSTIC_REJECTED", "too much to check: " + steps, null);
        } catch (RuntimeException failure) {
            return new Outcome("PHYSICALIZATION_REJECTED", String.valueOf(failure.getMessage()), null);
        }
        return new Outcome("QUALIFIED", "", analysis);
    }

    private static String[] parts(ImportedAnalysis analysis) {
        Vector<String> parts = new Vector<String>();
        for (ImportedAnalysis.Failure fault : analysis.faults)
            parts.add(fault.componentId + (fault.shorted ? "!" : "") +
                (fault.unit >= 0 ? ":" + (fault.unit + 1) : "") + (fault.contact ? ":C" : ""));
        return parts.toArray(new String[parts.size()]);
    }

    /** UTF-8 text with line endings made plain, from the repository's root. */
    private static String read(String path) throws java.io.IOException {
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(path), "UTF-8"));
        StringBuilder text = new StringBuilder();
        try {
            for (String line = reader.readLine(); line != null; line = reader.readLine())
                text.append(line).append('\n');
        } finally { reader.close(); }
        return text.toString();
    }

    private static void check(boolean condition, String what) {
        assertions++;
        if (!condition) throw new AssertionError(what);
    }
}
