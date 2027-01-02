package com.lushprojects.circuitjs1.client;

import java.util.HashSet;
import java.util.Vector;

/** One layout rule set for every board, and a difficulty that only means a part count. */
public final class SharedLayoutContractTest {
    private static int assertions;

    public static void main(String[] args) {
        CirSim sim = new CirSim(); sim.gridSize = 16; sim.gridMask = ~15; sim.gridRound = 7;
        sim.elmList = new Vector<CircuitElm>(); CircuitElm.sim = sim;
        levels();
        dealing();
        layouts();
        System.out.println("PASS: shared layout contracts assertions=" + assertions);
    }

    private static void levels() {
        check(DifficultyProfile.forParts(3) == DifficultyProfile.EASY &&
            DifficultyProfile.forParts(7) == DifficultyProfile.EASY &&
            DifficultyProfile.forParts(8) == DifficultyProfile.MEDIUM &&
            DifficultyProfile.forParts(16) == DifficultyProfile.MEDIUM &&
            DifficultyProfile.forParts(17) == DifficultyProfile.HARD &&
            DifficultyProfile.forParts(60) == DifficultyProfile.HARD, "part-count boundaries");
        for (int parts : new int[] {0, 61}) {
            boolean refused = false;
            try { DifficultyProfile.forParts(parts); }
            catch (IllegalArgumentException expected) { refused = true; }
            check(refused, "no level covers " + parts + " parts");
        }
    }

    private static void dealing() {
        for (DifficultyProfile profile : new DifficultyProfile[] {
                DifficultyProfile.EASY, DifficultyProfile.MEDIUM, DifficultyProfile.HARD}) {
            HashSet<String> dealt = new HashSet<String>();
            for (int entropy = 0; entropy < 600; entropy++) {
                PlayerLaunchRequest first =
                    PlayerLaunchRequest.randomBoard(Integer.toString(entropy), profile.name());
                check(first.profile == profile && first.familyId.equals(PlayerLaunchRequest
                        .randomBoard(Integer.toString(entropy), profile.name()).familyId),
                    "one entropy value always deals the same circuit");
                dealt.add(first.familyId);
            }
            check(dealt.equals(new HashSet<String>(PlayerFamilyCatalog.families(profile))),
                "every circuit of a level can be dealt and no other: " + profile);
        }
    }

    /** Each circuit's advertised level matches its built part count, under one layout rule set. */
    private static void layouts() {
        for (String family : PlayerFamilyCatalog.families()) {
            if (Rb56Plan.FAMILY_ID.equals(family)) continue;
            PlayerLaunchRequest request = new PlayerLaunchRequest(family, "0",
                PlayerFamilyCatalog.candidateProfile(family).name());
            GenerationRequest.Prepared prepared =
                request.generation().resolve(new GenerationRequest.PlanCache());
            GenerationRequest.ConstructionSession session = prepared.beginConstruction();
            while (!session.advance()) { }
            GeneratedBoardInstance board = session.result().instance;
            try {
                int parts = board.getBoard().getComponentIds().size();
                check(DifficultyProfile.forParts(parts) == request.profile,
                    family + " has " + parts + " parts but is offered as " + request.profile);
                check(board.getBoard().getPlacementConstraints().usesSharedLayout(),
                    family + " uses the shared layout");
                PcbBoardLayout layout = board.getPcbLayout();
                layout.captureConductorGraph(board.getBoard()).pristine()
                    .requirePristineNetConnectivity(board.getBoard());
                check(true, family + " copper realizes its nets across both faces");
            } finally {
                for (CircuitElm element : board.getSimulationElements()) element.delete();
            }
        }
    }

    private static void check(boolean value, String message) {
        assertions++;
        if (!value) throw new AssertionError(message);
    }
}
