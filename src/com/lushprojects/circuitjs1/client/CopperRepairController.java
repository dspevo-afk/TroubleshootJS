package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;

/**
 * Player copper repair (E08): solders jumper wires between two pads and removes them again
 * on the live CircuitJS graph. This is the one solver adapter for {@link PcbConductorState};
 * a board's family opts in with {@link GeneratedBoardInstance#enableCopperRepair()}.
 *
 * <p>A jumper is one real {@link ResistorElm} of {@link #JUMPER_OHMS} between the two pad posts.
 * It is not an ideal wire: the copper links of a cuttable net are closed switches, which the
 * solver treats as ideal, so an ideal wire beside an intact trace is a loop with no
 * resistance and stops the simulation. The jumper is registered as a
 * generated runtime element and inserted in canonical order, so the generated-runtime
 * invariant and the physical/solver island audit treat it like any other board copper.
 * A removed jumper keeps its registration and is re-inserted when the same pad pair is
 * soldered again, so a pad pair never owns two elements.</p>
 *
 * <p>A cut or restored trace edge moves the series switch of the net's declared
 * {@link CopperCutLink}: the switch is open exactly when the net's copper (jumpers excluded, they
 * are separate wires) no longer joins the link's two pads. Edges of nets without a link are
 * refused.</p>
 */
final class CopperRepairController implements PcbConductorState.Projection {
    /** A short solder wire. Far below anything the meter can resolve on these boards. */
    static final double JUMPER_OHMS = .001;
    private final CirSim sim;
    private final GeneratedBoardInstance instance;
    private final BoardModificationController modifications;
    private final Map<String, ResistorElm> wires = new HashMap<String, ResistorElm>();

    CopperRepairController(CirSim sim, GeneratedBoardInstance instance,
            BoardModificationController modifications) {
        this.sim = sim; this.instance = instance; this.modifications = modifications;
    }

    boolean hasJumper(String firstPad, String secondPad) {
        return instance.getCurrentConductorSnapshot().hasJumper(firstPad, secondPad);
    }

    /** Solders a jumper; returns false when the pair already has one. */
    boolean addJumper(String firstPad, String secondPad) {
        modifications.requireSafeMutation();
        modifications.requireDetachmentReady();
        PcbConductorGraph.Snapshot current = instance.getCurrentConductorSnapshot();
        if (current.hasJumper(firstPad, secondPad)) return false;
        instance.replaceCopper(current, current.withJumper(firstPad, secondPad));
        record(firstPad, secondPad, "SOLDERED");
        modifications.finishMutation(true);
        return true;
    }

    /** Desolders a jumper; returns false when the pair has none. */
    boolean removeJumper(String firstPad, String secondPad) {
        modifications.requireSafeMutation();
        modifications.requireDetachmentReady();
        PcbConductorGraph.Snapshot current = instance.getCurrentConductorSnapshot();
        if (!current.hasJumper(firstPad, secondPad)) return false;
        instance.replaceCopper(current, current.withoutJumper(firstPad, secondPad));
        record(firstPad, secondPad, "REMOVED");
        modifications.finishMutation(true);
        return true;
    }

    /** Journal the committed change with its pads in the jumper's canonical order. */
    private void record(String firstPad, String secondPad, String result) {
        PcbConductorGraph.Jumper jumper = new PcbConductorGraph.Jumper(firstPad, secondPad);
        instance.getPhysicalBoardRuntime().getSessionHistory().record(sim, "JUMPER",
            jumper.firstPad, jumper.secondPad, result);
    }

    /** Cuts a visible trace edge; false when it is already cut. */
    boolean cutTrace(String edgeId) { return changeCut(edgeId, true); }

    /** Re-solders a cut edge; false when it is intact. */
    boolean restoreTrace(String edgeId) { return changeCut(edgeId, false); }

    private boolean changeCut(String edgeId, boolean cut) {
        modifications.requireSafeMutation();
        modifications.requireDetachmentReady();
        PcbConductorGraph.Snapshot current = instance.getCurrentConductorSnapshot();
        if (current.getCutEdgeIds().contains(edgeId) == cut) return false;
        instance.replaceCopper(current, current.withCut(edgeId, cut));
        instance.getPhysicalBoardRuntime().getSessionHistory().record(sim, "CUT", edgeId,
            traceKey(edgeId), cut ? "CUT" : "RESTORED");
        modifications.finishMutation(true);
        return true;
    }

    /**
     * Where an edge actually lies: its net and both ends. Edge ids are running serials, so a
     * saved cut carries this too and cannot move to another trace if copper is split differently.
     */
    String traceKey(String edgeId) {
        PcbConductorGraph graph = instance.getPristineConductorGraph();
        PcbConductorGraph.Edge edge = graph.getEdges().get(edgeId);
        if (edge == null || edge.kind != PcbConductorGraph.Kind.TRACE) return null;
        String first = endKey(graph.getJunctions().get(edge.first));
        String second = endKey(graph.getJunctions().get(edge.second));
        return edge.netId + "/" + (first.compareTo(second) <= 0 ? first + "/" + second : second + "/" + first);
    }

    private static String endKey(PcbConductorGraph.Junction junction) {
        return junction.layer.name() + ":" + junction.x + ":" + junction.y;
    }

    private CopperCutLink linkForNet(String netId) {
        for (CopperCutLink link : instance.getCopperCutLinks())
            if (link.getNetId().equals(netId)) return link;
        return null;
    }

    /** The copper alone, as a snapshot without jumpers. */
    private static boolean copperJoins(PcbConductorGraph.Snapshot snapshot, CopperCutLink link) {
        return new PcbConductorGraph.Snapshot(snapshot.getGraph(), snapshot.getCutEdgeIds())
            .padsConnected(link.getFirstPadId(), link.getSecondPadId());
    }

    private PcbConductorState.Prepared prepareCut(PcbConductorGraph.Snapshot before,
            PcbConductorGraph.Snapshot next) {
        TreeSet<String> changed = new TreeSet<String>(before.getCutEdgeIds());
        changed.addAll(next.getCutEdgeIds());
        TreeSet<String> same = new TreeSet<String>(before.getCutEdgeIds());
        same.retainAll(next.getCutEdgeIds());
        changed.removeAll(same);
        if (changed.size() != 1) throw new IllegalStateException("One trace change per copper mutation");
        PcbConductorGraph.Edge edge = next.getGraph().getEdges().get(changed.first());
        if (edge == null || linkForNet(edge.netId) == null)
            throw new BoardModificationRejectedException("This trace cannot be cut on this board");
        return new CutChange(next);
    }

    public PcbConductorState.Prepared prepare(PcbConductorGraph.Snapshot before,
            PcbConductorGraph.Snapshot next) {
        boolean cutsChanged = !before.getCutEdgeIds().equals(next.getCutEdgeIds());
        if (cutsChanged) {
            if (!jumperIds(before).equals(jumperIds(next)))
                throw new IllegalStateException("One copper change per mutation");
            return prepareCut(before, next);
        }
        TreeSet<String> prior = jumperIds(before), wanted = jumperIds(next);
        TreeSet<String> added = new TreeSet<String>(wanted), removed = new TreeSet<String>(prior);
        added.removeAll(prior); removed.removeAll(wanted);
        if (added.size() + removed.size() != 1)
            throw new IllegalStateException("One jumper change per copper mutation");
        if (!added.isEmpty()) {
            PcbConductorGraph.Jumper jumper = find(next, added.first());
            return new Change(jumper, wires.get(jumper.id()) != null ? wires.get(jumper.id()) :
                newWire(jumper), true);
        }
        PcbConductorGraph.Jumper jumper = find(before, removed.first());
        ResistorElm wire = wires.get(jumper.id());
        if (wire == null) throw new IllegalStateException("Jumper has no solver wire");
        return new Change(jumper, wire, false);
    }

    private static TreeSet<String> jumperIds(PcbConductorGraph.Snapshot snapshot) {
        TreeSet<String> ids = new TreeSet<String>();
        for (PcbConductorGraph.Jumper jumper : snapshot.getJumpers()) ids.add(jumper.id());
        return ids;
    }

    private static PcbConductorGraph.Jumper find(PcbConductorGraph.Snapshot snapshot, String id) {
        for (PcbConductorGraph.Jumper jumper : snapshot.getJumpers()) if (jumper.id().equals(id)) return jumper;
        throw new IllegalStateException("Unknown jumper: " + id);
    }

    /** Side-effect free: builds the wire but registers and inserts nothing. */
    private ResistorElm newWire(PcbConductorGraph.Jumper jumper) {
        Point first = postOf(jumper.firstPad), second = postOf(jumper.secondPad);
        if (first.x == second.x && first.y == second.y)
            throw new BoardModificationRejectedException("Those pads are already one solder joint");
        ResistorElm wire = new ResistorElm(first.x, first.y);
        wire.drag(second.x, second.y);
        wire.setResistance(JUMPER_OHMS);
        return wire;
    }

    private Point postOf(String padId) {
        CircuitMeasurementEndpoint endpoint = instance.getSimulationBindings().getEndpoint(padId);
        if (!(endpoint instanceof CircuitPostMeasurementEndpoint))
            throw new IllegalStateException("Pad has no CircuitJS post: " + padId);
        CircuitPostMeasurementEndpoint post = (CircuitPostMeasurementEndpoint) endpoint;
        return post.getElement().getPost(post.getPostIndex());
    }

    private final class Change implements PcbConductorState.Prepared {
        private final PcbConductorGraph.Jumper jumper;
        private final String id;
        private final ResistorElm wire;
        private final boolean solder;
        private boolean registered, applied;

        Change(PcbConductorGraph.Jumper jumper, ResistorElm wire, boolean solder) {
            this.jumper = jumper; this.id = jumper.id(); this.wire = wire; this.solder = solder;
        }

        public void apply() {
            applied = true;
            if (solder) {
                if (!instance.ownsRuntimeSimulationElement(wire)) {
                    instance.registerRuntimeSimulationElement(wire);
                    instance.noteJumperWire(wire);
                    registered = true;
                }
                wires.put(id, wire);
                modifications.insertInCanonicalOrder(wire);
            } else {
                modifications.removeAllOccurrences(wire);
            }
        }

        public void verify(PcbConductorGraph.Snapshot expected) {
            int count = 0;
            for (CircuitElm active : sim.elmList) if (active == wire) count++;
            // The expected snapshot decides, so the same check proves apply and rollback.
            int wanted = expected.hasJumper(jumper.firstPad, jumper.secondPad) ? 1 : 0;
            if (count != wanted)
                throw new IllegalStateException("Jumper wire disagrees with the copper state: " + id);
            modifications.verifyStructuralState();
        }

        public void rollback() {
            if (!applied) return;
            applied = false;
            if (solder) {
                modifications.removeAllOccurrences(wire);
                if (registered) {
                    instance.forgetJumperWire(wire);
                    instance.unregisterRuntimeSimulationElement(wire);
                    wires.remove(id);
                    registered = false;
                }
            } else {
                modifications.insertInCanonicalOrder(wire);
            }
        }
    }

    /** Moves every declared link to the state the new copper requires, remembering the old one. */
    private final class CutChange implements PcbConductorState.Prepared {
        private final PcbConductorGraph.Snapshot target;
        private java.util.Vector<Boolean> previous;

        CutChange(PcbConductorGraph.Snapshot target) { this.target = target; }

        public void apply() {
            previous = new java.util.Vector<Boolean>();
            for (CopperCutLink link : instance.getCopperCutLinks()) previous.add(Boolean.valueOf(link.isOpen()));
            for (CopperCutLink link : instance.getCopperCutLinks())
                link.setOpen(!copperJoins(target, link));
        }

        public void verify(PcbConductorGraph.Snapshot expected) {
            for (CopperCutLink link : instance.getCopperCutLinks())
                if (link.isOpen() == copperJoins(expected, link))
                    throw new IllegalStateException("Cut link disagrees with the copper state: " + link.getNetId());
            modifications.verifyStructuralState();
        }

        public void rollback() {
            if (previous == null) return;
            java.util.Vector<CopperCutLink> links = instance.getCopperCutLinks();
            for (int i = 0; i < links.size(); i++) links.get(i).setOpen(previous.get(i).booleanValue());
            previous = null;
        }
    }
}
