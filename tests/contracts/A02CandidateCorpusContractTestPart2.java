package com.lushprojects.circuitjs1.client;

/** The other half of A02's current diagnostic corpus. */
public final class A02CandidateCorpusContractTestPart2 {
    private A02CandidateCorpusContractTestPart2() { }

    public static void main(String[] args) {
        CirSim sim = new CirSim();
        sim.gridSize = 16;
        sim.gridMask = ~(sim.gridSize - 1);
        sim.gridRound = sim.gridSize / 2 - 1;
        CircuitElm.sim = sim;
        A02CandidateContractTest.testCurrentDiagnosticCorpus(1);
        System.out.println("PASS: A02CandidateCorpusContractTestPart2");
    }
}
