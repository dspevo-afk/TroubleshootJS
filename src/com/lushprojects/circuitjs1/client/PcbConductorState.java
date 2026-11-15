package com.lushprojects.circuitjs1.client;

import java.util.TreeSet;

/** Sole current-copper owner. A metadata-only cut cannot masquerade as an electrical mutation. */
final class PcbConductorState {
    interface Projection {
        Prepared prepare(PcbConductorGraph.Snapshot before, PcbConductorGraph.Snapshot next);
    }
    interface Prepared {
        void apply();
        void verify(PcbConductorGraph.Snapshot expected);
        void rollback();
    }
    private final PcbConductorGraph graph;
    private Projection projection;
    private PcbConductorGraph.Snapshot current;
    private boolean changing, quarantined;

    PcbConductorState(PcbConductorGraph graph, Projection projection) {
        if (graph == null) throw new IllegalArgumentException("Missing pristine copper");
        this.graph = graph; this.projection = projection; this.current = graph.pristine();
    }
    /** The runtime adapter exists only once a simulator owns the board; bind it exactly once. */
    void bindProjection(Projection adapter) {
        if (adapter == null || projection != null) throw new IllegalStateException("Copper projection already bound");
        projection = adapter;
    }
    boolean hasProjection() { return projection != null; }
    PcbConductorGraph getPristine() { return graph; }
    PcbConductorGraph.Snapshot getCurrent() {
        if (quarantined) throw new IllegalStateException("Copper state is quarantined");
        return current;
    }
    boolean isQuarantined() { return quarantined; }
    PcbConductorGraph.Snapshot previewCut(String id, boolean cut) { return getCurrent().withCut(id,cut); }
    void replace(PcbConductorGraph.Snapshot expected, PcbConductorGraph.Snapshot next) {
        if (changing || quarantined || expected != current || next == null || next.getGraph() != graph)
            throw new IllegalStateException("Stale, foreign or unavailable copper mutation owner");
        if (projection == null)
            throw new UnsupportedOperationException("No live solver copper-mutation adapter is installed");
        changing = true;
        Prepared prepared = null;
        try {
            // Preparation must be side-effect free. All electrical writes belong to apply/rollback.
            prepared = projection.prepare(expected,next);
            if (prepared == null) throw new IllegalStateException("Missing prepared copper projection");
            prepared.apply();
            prepared.verify(next);
            current = next;
        } catch (Throwable failure) {
            if (prepared != null) {
                try { prepared.rollback(); prepared.verify(expected); }
                catch (Throwable cleanup) {
                    quarantined = true;
                    throw new IllegalStateException("Copper projection rollback could not be verified",cleanup);
                }
            }
            throw new IllegalStateException("Copper projection rejected; previous state retained",failure);
        } finally {
            changing = false;
        }
    }
    /**
     * Version 1 lists cut edge ids only. Version 2 is used only when a player jumper exists:
     * cut ids prefixed "C", then jumpers as "J" first-pad TAB second-pad. A version 2 text
     * with no jumper is not canonical, so every state has exactly one encoding and boards
     * without jumpers keep their version 1 bytes.
     */
    static String encode(PcbConductorGraph.Snapshot snapshot) {
        boolean v2 = !snapshot.getJumpers().isEmpty();
        StringBuilder out = new StringBuilder(prefix(snapshot.getGraph(), v2 ? 2 : 1));
        for (String id : snapshot.getCutEdgeIds()) out.append(v2 ? "C" : "").append(id).append('\n');
        for (PcbConductorGraph.Jumper jumper : snapshot.getJumpers())
            out.append('J').append(jumper.firstPad).append((char)9).append(jumper.secondPad).append('\n');
        return out.toString();
    }
    static PcbConductorGraph.Snapshot decode(PcbConductorGraph graph, String text) {
        if (graph == null || text == null || text.length() > 4194304)
            throw new IllegalArgumentException("Invalid current copper encoding");
        int version = text.startsWith(prefix(graph, 1)) ? 1 : text.startsWith(prefix(graph, 2)) ? 2 : 0;
        if (version == 0) throw new IllegalArgumentException("Foreign or retired copper realization");
        String tail = text.substring(prefix(graph, version).length());
        TreeSet<String> cuts = new TreeSet<String>();
        java.util.ArrayList<PcbConductorGraph.Jumper> jumpers = new java.util.ArrayList<PcbConductorGraph.Jumper>();
        if (!tail.isEmpty()) {
            if (!tail.endsWith("\n")) throw new IllegalArgumentException("Incomplete copper state");
            for (String line : tail.substring(0,tail.length()-1).split("\n",-1)) {
                if (version == 2 && line.startsWith("J")) {
                    int tab = line.indexOf((char)9);
                    if (tab < 0) throw new IllegalArgumentException("Malformed jumper record");
                    jumpers.add(new PcbConductorGraph.Jumper(line.substring(1,tab), line.substring(tab + 1)));
                } else {
                    String id = version == 2 ? (line.startsWith("C") ? line.substring(1) : null) : line;
                    if (id == null || !cuts.add(PcbConductorGraph.requireId(id)))
                        throw new IllegalArgumentException("Duplicate or malformed copper cut");
                }
            }
        }
        if (version == 2 && jumpers.isEmpty()) throw new IllegalArgumentException("Noncanonical copper state");
        PcbConductorGraph.Snapshot result = new PcbConductorGraph.Snapshot(graph,cuts,jumpers);
        if (!encode(result).equals(text)) throw new IllegalArgumentException("Noncanonical copper state");
        return result;
    }
    private static String prefix(PcbConductorGraph graph, int version) {
        return "P02-CUTS/" + version + "\n" + PcbConductorGraph.field(graph.toCanonical()) + "\n";
    }
}
