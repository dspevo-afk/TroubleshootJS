package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.Vector;

/**
 * Player copper repair (E08): cuts and resolders board traces and solders jumper wires between
 * pads on the live CircuitJS graph. This is the one solver adapter for {@link PcbConductorState}
 * and works on every board with physical copper.
 *
 * <p>The first change rebuilds the board's copper with {@link CopperFabric}: each pad gets its own
 * solder point and the copper between pads becomes links that a cut removes and a resolder puts
 * back.</p>
 *
 * <p>A jumper is one real {@link ResistorElm} of {@link #JUMPER_OHMS} between two pads. It is not
 * an ideal wire: copper links are ideal, so an ideal wire beside an intact trace is a loop with no
 * resistance and stops the simulation. A removed jumper stays registered and is re-inserted when
 * the same pad pair is soldered again, so a pad pair never owns two elements.</p>
 */
final class CopperRepairController implements PcbConductorState.Projection {
    /** A short solder wire. Far below anything the meter can resolve on these boards. */
    static final double JUMPER_OHMS = .001;
    private CirSim sim;
    private final GeneratedBoardInstance instance;
    private BoardModificationController modifications;
    private final Map<String, ResistorElm> wires = new HashMap<String, ResistorElm>();
    private final CopperFabric fabric;

    CopperRepairController(CirSim sim, GeneratedBoardInstance instance,
            BoardModificationController modifications) {
        this.sim = sim; this.instance = instance; this.modifications = modifications;
        this.fabric = new CopperFabric(sim, instance, modifications);
    }

    /** A later controller of the same board carries on with what is already cut and bridged. */
    void takeOver(CirSim next, BoardModificationController controller) {
        sim = next; modifications = controller;
        fabric.takeOver(next, controller);
    }

    boolean isReworked() { return fabric.isMaterialized(); }

    boolean hasJumper(String firstPad, String secondPad) {
        return instance.getCurrentConductorSnapshot().hasJumper(firstPad, secondPad);
    }

    /** Solders a jumper; returns false when the pair already has one. */
    boolean addJumper(String firstPad, String secondPad) {
        modifications.requireSafeMutation();
        modifications.requireDetachmentReady();
        PcbConductorGraph.Snapshot current = instance.getCurrentConductorSnapshot();
        if (current.hasJumper(firstPad, secondPad)) return false;
        fabric.materialize();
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
        // A cut can strand a charged capacitor with no path to discharge, so resoldering one
        // does not wait for stored energy: it is what gives that energy its path back.
        if (cut) modifications.requireDetachmentReady();
        PcbConductorGraph.Snapshot current = instance.getCurrentConductorSnapshot();
        if (current.getCutEdgeIds().contains(edgeId) == cut) return false;
        PcbConductorGraph.Edge target = current.getGraph().getEdges().get(edgeId);
        if (target == null || target.kind != PcbConductorGraph.Kind.TRACE)
            throw new BoardModificationRejectedException("Only a board trace can be cut");
        fabric.materialize();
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

    void beforeAnalysis() { fabric.noteCutGrounds(); }

    /** Lead board ends of an emptied slot return to their solder points. */
    void reseat(String componentId) { fabric.reseat(componentId); }

    private PcbConductorState.Prepared prepareCut(PcbConductorGraph.Snapshot before,
            PcbConductorGraph.Snapshot next) {
        TreeSet<String> changed = new TreeSet<String>(before.getCutEdgeIds());
        changed.addAll(next.getCutEdgeIds());
        TreeSet<String> same = new TreeSet<String>(before.getCutEdgeIds());
        same.retainAll(next.getCutEdgeIds());
        changed.removeAll(same);
        if (changed.size() != 1) throw new IllegalStateException("One trace change per copper mutation");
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

    /** Adds and removes copper links until they match the pads the new copper joins. */
    private final class CutChange implements PcbConductorState.Prepared {
        private final PcbConductorGraph.Snapshot target;
        private Vector<CircuitElm> previous;

        CutChange(PcbConductorGraph.Snapshot target) { this.target = target; }

        public void apply() {
            previous = new Vector<CircuitElm>();
            for (CircuitElm link : fabric.getLinks().values())
                if (sim.elmList.contains(link)) previous.add(link);
            TreeSet<String> wanted = fabric.desired(target);
            for (Map.Entry<String, CircuitElm> link : fabric.getLinks().entrySet())
                if (!wanted.contains(link.getKey())) modifications.removeAllOccurrences(link.getValue());
            for (String key : wanted) modifications.insertInCanonicalOrder(fabric.link(key));
        }

        public void verify(PcbConductorGraph.Snapshot expected) {
            TreeSet<String> wanted = fabric.desired(expected);
            Map<String, CircuitElm> links = fabric.getLinks();
            if (!links.keySet().containsAll(wanted))
                throw new IllegalStateException("Uncut copper has no solver link");
            for (Map.Entry<String, CircuitElm> link : links.entrySet()) {
                int count = 0;
                for (CircuitElm active : sim.elmList) if (active == link.getValue()) count++;
                if (count != (wanted.contains(link.getKey()) ? 1 : 0))
                    throw new IllegalStateException("Copper link disagrees with the copper state: " + link.getKey());
            }
            modifications.verifyStructuralState();
        }

        public void rollback() {
            if (previous == null) return;
            for (CircuitElm link : fabric.getLinks().values()) modifications.removeAllOccurrences(link);
            for (CircuitElm link : previous) modifications.insertInCanonicalOrder(link);
            previous = null;
        }
    }
}
