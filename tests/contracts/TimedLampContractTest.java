package com.lushprojects.circuitjs1.client;

/**
 * X08 delayed lamp board: each fault lights the lamp too soon, only each capacitor's own
 * reading tells the two parallel capacitors apart, and only the right part repairs it.
 */
public final class TimedLampContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim prior = CircuitElm.sim, singleton = CirSim.theSim;
        ServiceReturnContractTest.BoardSim sim = new ServiceReturnContractTest.BoardSim();
        CircuitElm.sim = sim;
        try {
            inCircuitBankIsRefused(sim);
            timedLampFaultsAndRepairs(sim);
        } finally { CircuitElm.sim = prior; CirSim.theSim = singleton; }
        System.out.println("PASS: timed lamp contracts assertions=" + assertions);
    }

    private static void inCircuitBankIsRefused(ServiceReturnContractTest.BoardSim sim) {
        ServiceReturnContractTest.Board board = timed(sim, 0);
        try {
            check(CapacitanceContractTest.read(sim, (PhysicalCapacitorPart) board.installed("C1")) == null,
                "a powered board gives no capacitance reading");
            CapacitanceContractTest.drain(board);
            CapacitanceReading reading = CapacitanceContractTest.read(sim, (PhysicalCapacitorPart) board.installed("C1"));
            check(reading != null && reading.status == CapacitanceReading.Status.PATH,
                "with both leads in, the resistors are a path: " +
                (reading == null ? "none" : reading.status.name()));
        } finally { board.close(); }
    }

    private static void timedLampFaultsAndRepairs(ServiceReturnContractTest.BoardSim sim) {
        for (long seed = 0; seed < 6; seed++) {
            ServiceReturnContractTest.Board board = timed(sim, seed);
            try {
                String bad = board.faultedPart(), label = "seed " + seed + " " + bad;
                TimedLampGenerator.FamilyState state =
                    (TimedLampGenerator.FamilyState) board.owner.getFamilyState();
                double faulted = state.secondsToLight(sim, board.owner);
                check(faulted > 0 && faulted < TimedLampGenerator.SOONEST_SECONDS,
                    label + " lights too soon: " + faulted);
                board.heal();
                double sound = state.secondsToLight(sim, board.owner);
                check(sound >= TimedLampGenerator.SOONEST_SECONDS + .2 &&
                    sound <= TimedLampGenerator.LATEST_SECONDS - .2,
                    label + " sound board has margin: " + sound);
                board.owner.getFaultBinding().setApplied(true);
                board.analyze();

                CapacitanceContractTest.drain(board);
                for (String id : new String[] { "C1", "C2" }) {
                    String pad = id + ".+";
                    check(board.modifications.liftLead(id, pad), label + " lifts " + pad);
                    board.analyze();
                    CapacitanceReading reading =
                        CapacitanceContractTest.read(sim, (PhysicalCapacitorPart) board.installed(id));
                    double expected = id.equals(bad) ? 1.65e-6 : 33e-6;
                    check(reading != null && reading.status == CapacitanceReading.Status.VALUE &&
                        CapacitanceContractTest.near(reading.farads, expected, .02), label + " " + id + " reads " +
                        (reading == null ? "none" : reading.status + " " + reading.farads));
                    check(board.modifications.reconnectLead(id, pad), label + " reconnects");
                    board.analyze();
                    CapacitanceContractTest.drain(board);
                }
                board.power(BoardPowerState.POWERED);
                check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                    label + " fails its retest as delivered");

                if (bad.startsWith("C")) {
                    String good = "C1".equals(bad) ? "C2" : "C1";
                    board.swap(good, "C_CATALOG_33UF_16V");
                    check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                        label + " replacing the sound capacitor does not help");
                    board.swap(bad, "C_CATALOG_220UF_16V");
                    check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                        label + " a much larger capacitor makes the lamp late");
                    board.swap(bad, "C_CATALOG_1UF_16V");
                    check(board.retest() != GeneratedRepairStatus.CORRECTLY_RESTORED,
                        label + " a much smaller capacitor stays early");
                    board.swap(bad, "C_CATALOG_33UF_16V");
                } else {
                    board.swap("R1", ServiceReturnContractTest.catalog(board.owner, "R1"));
                }
                check(board.retest() == GeneratedRepairStatus.CORRECTLY_RESTORED,
                    label + " the right part passes");
            } finally { board.close(); }
        }
    }

    private static ServiceReturnContractTest.Board timed(ServiceReturnContractTest.BoardSim sim,
            long seed) {
        return ServiceReturnContractTest.open(sim, new TimedLampGenerator().generate(seed));
    }

    private static void check(boolean condition, String description) {
        assertions++;
        if (!condition) throw new AssertionError(description);
    }
}
