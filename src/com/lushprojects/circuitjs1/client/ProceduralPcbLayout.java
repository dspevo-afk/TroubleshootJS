package com.lushprojects.circuitjs1.client;

import java.util.Collections;
import java.util.Vector;

/** Shared physical planning for every leaf family, independent of fault and difficulty. */
final class ProceduralPcbLayout {
    private ProceduralPcbLayout() { }

    static long seed(String family, long root, NamedRandomStreams.Concern concern) {
        return new NamedRandomStreams(NamedRandomStreams.DERIVATION_VERSION, root, family, 1)
            .deviceSeed(concern, 1, concern == NamedRandomStreams.Concern.PLACEMENT ?
                "pcb-layout" : "pcb-routing");
    }

    static void declare(TroubleshootBoard board) {
        if (board == null) throw new IllegalArgumentException("Missing procedural board");
        PcbPlacementConstraints demand = board.getPlacementConstraints();
        // A family may declare its parts, regions, anchors and barriers. How the
        // board is packed and routed is the same for every family and part count.
        if (demand.usesSharedLayout()) return;
        if (!board.hasPlacementConstraints()) {
            board.setPlacementConstraints(demand.asSharedLayout());
            return;
        }
        // A diagnostic fixture may keep its own complete bottom-face declaration. Anything
        // else already declared is rejected before it can be routed under different rules.
        if (demand.routingLayer != PcbCopperLayer.BOTTOM || demand.placementPackingVersion !=
                PcbPlacementConstraints.CONNECTED_POCKET_PACKING_VERSION)
            throw new IllegalStateException("A declared board must select the shared layout itself");
    }

    /** Converts the declared routing face without changing the selected policy. */
    static PcbPlacementConstraints toBottomRoutingConstraints(
            PcbPlacementConstraints demand) {
        if (demand == null) throw new IllegalArgumentException("Missing physical demand");
        return new PcbPlacementConstraints(demand.getParts(), demand.getBarriers(),
            PcbCopperLayer.BOTTOM, demand.getPhysicalPolicyId(),
            demand.getPhysicalPolicyVersion(), demand.placementDensityVersion,
            demand.requiresTwoLayerRouting, demand.getTraceWidthProfile(),
            demand.placementPackingVersion, demand.compactionVersion);
    }

    static PcbBoardLayout generate(TroubleshootBoard board, long root, String family) {
        declare(board);
        if (reusable != null && reusable.matchesGenerationSeeds(
                    seed(family, root, NamedRandomStreams.Concern.PLACEMENT),
                    seed(family, root, NamedRandomStreams.Concern.ROUTING)) &&
                signature(board).equals(reusableBoard))
            return reusable.copySealed();
        SeededPcbLayoutGenerator.Session session = begin(board, root, family);
        while (!session.advance()) { }
        return session.result();
    }

    /** The same routing as generate, one attempt per advance, for a job that must stay responsive. */
    static SeededPcbLayoutGenerator.Session begin(TroubleshootBoard board, long root, String family) {
        declare(board);
        return new SeededPcbLayoutGenerator().begin(board,
            seed(family, root, NamedRandomStreams.Concern.PLACEMENT),
            seed(family, root, NamedRandomStreams.Concern.ROUTING), SupportedEnvelope.current());
    }

    private static PcbBoardLayout reusable;
    private static String reusableBoard;

    /**
     * Lets a proof rebuild its owner's board without routing the same copper again. Only the
     * same seeds and the same parts, pads and nets take the frozen layout. Pair with endReuse.
     */
    static void beginReuse(PcbBoardLayout routed, TroubleshootBoard board) {
        if (reusable != null) throw new IllegalStateException("A routed layout is already offered for reuse");
        if (routed == null || !routed.isSealed()) return;
        reusableBoard = signature(board);
        reusable = routed;
    }

    static void endReuse() { reusable = null; reusableBoard = null; }

    private static String signature(TroubleshootBoard board) {
        StringBuilder out = new StringBuilder();
        Vector<String> ids = board.getComponentIds();
        Collections.sort(ids);
        for (String id : ids)
            out.append(id).append(':').append(board.getComponent(id).getPhysicalPackage().getId()).append(';');
        ids = board.getPadIds();
        Collections.sort(ids);
        for (String id : ids) out.append(id).append('=').append(board.getPad(id).getNetId()).append(';');
        return out.toString();
    }
}
