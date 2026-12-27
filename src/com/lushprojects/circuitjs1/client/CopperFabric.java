package com.lushprojects.circuitjs1.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.Vector;

/**
 * Makes every board net cuttable on the live CircuitJS graph.
 *
 * <p>A generated net is drawn as a schematic web of wires, which says nothing about where the
 * physical traces run. The first time a player cuts a trace, this replaces that web once, for the
 * whole board: every pad gets its own solder point holding everything physically at that pad (its
 * lead, cable or source), a permanent leak resistance from there to ground becomes the pad's
 * measurement endpoint, and the copper between pads becomes separate links that exist only while the copper graph still
 * joins those pads. The old wires are left dangling on one pad of their net, so nothing that
 * holds one loses its node. Joined copper is electrically identical before and after.</p>
 *
 * <p>A board nobody cuts is never changed.</p>
 */
final class CopperFabric {
    private static final int BASE_X = 200000, BASE_Y = 96000, PITCH = 32;
    /**
     * Board surface leakage from each solder point. A cut can leave parts with no path to ground,
     * which the solver cannot settle; this gives them one, far above the ohmmeter's open limit.
     */
    private static final double LEAKAGE_OHMS = 1e9;

    private CirSim sim;
    private final GeneratedBoardInstance instance;
    private BoardModificationController modifications;
    private final Map<String, Point> points = new HashMap<String, Point>();
    private final Map<String, Integer> leadPosts = new HashMap<String, Integer>();
    /** Every link ever needed, by "first|second" pad pair; a link stays registered once made. */
    private final Map<String, CircuitElm> links = new LinkedHashMap<String, CircuitElm>();
    private boolean materialized;
    private int stubs;

    CopperFabric(CirSim sim, GeneratedBoardInstance instance,
            BoardModificationController modifications) {
        this.sim = sim; this.instance = instance; this.modifications = modifications;
    }

    void takeOver(CirSim next, BoardModificationController controller) {
        sim = next; modifications = controller;
    }

    boolean isMaterialized() { return materialized; }

    /** One post to move onto a pad's solder point. */
    private static final class Move {
        final CircuitElm element; final int post; final String pad;
        Move(CircuitElm element, int post, String pad) {
            this.element = element; this.post = post; this.pad = pad;
        }
    }

    /**
     * Gives every pad its own solder point, keeping the joined copper electrically unchanged.
     * Everything is worked out first; nothing is touched unless the whole board is supported.
     */
    void materialize() {
        if (materialized) return;
        TroubleshootBoard board = instance.getBoard();
        GeneratedComponentConnectionBindings connections = instance.getConnectionBindings();
        Vector<CircuitElm> canonical = instance.getSimulationElements();
        IdentityHashMap<CircuitElm, String> leads = new IdentityHashMap<CircuitElm, String>();
        for (GeneratedComponentConnectionBinding binding : connections.getAll())
            leads.put(binding.getConnectionElement(), binding.getPadId());

        Map<String, String> harness = new HashMap<String, String>();
        IdentityHashMap<CircuitElm, Boolean> notCopper = new IdentityHashMap<CircuitElm, Boolean>();
        GeneratedComponentBindings components = instance.getComponentBindings();
        for (String id : board.getComponentIds()) {
            if (components.hasComponentBinding(id)) {
                for (CircuitElm element : components.getElements(id)) notCopper.put(element, Boolean.TRUE);
                for (CircuitElm element : components.getAuxiliaryElements(id))
                    notCopper.put(element, Boolean.TRUE);
            }
            CircuitPostMeasurementEndpoint[] cable = connections.getConnectorHarness(id);
            if (cable == null) continue;
            Vector<String> pads = board.getComponent(id).getPadIds();
            for (int i = 0; i < cable.length && i < pads.size(); i++) {
                harness.put(postKey(canonical, cable[i].getElement(), cable[i].getPostIndex()), pads.get(i));
                notCopper.put(cable[i].getElement(), Boolean.TRUE);
            }
        }
        for (GeneratedFaultCandidate candidate : instance.getFaultCandidates())
            if (candidate.getFault().getType() != GeneratedFaultType.TRACE_CRACK)
                for (CircuitElm element : candidate.getPrivateSimulationElements())
                    notCopper.put(element, Boolean.TRUE);

        // Copper is every other wire, plus the series switch a hairline crack sits in.
        Map<String, String> parent = new HashMap<String, String>();
        Vector<CircuitElm> copper = new Vector<CircuitElm>();
        IdentityHashMap<CircuitElm, Boolean> cracks = new IdentityHashMap<CircuitElm, Boolean>();
        Map<String, CircuitElm> crackLinks = crackLinks();
        for (CircuitElm element : crackLinks.values()) cracks.put(element, Boolean.TRUE);
        for (CircuitElm element : canonical) {
            boolean wire = element instanceof WireElm && !leads.containsKey(element) &&
                !notCopper.containsKey(element) && !instance.isJumperWire(element);
            if (!wire && !cracks.containsKey(element)) continue;
            if (wire) copper.add(element);
            union(parent, at(element, 0), at(element, 1));
        }

        Map<String, String> rootNet = new HashMap<String, String>();
        for (String pad : board.getPadIds()) {
            CircuitPostMeasurementEndpoint where = boardPost(pad);
            String root = find(parent, at(where.getElement(), where.getPostIndex()));
            String net = board.getPad(pad).getNetId(), prior = rootNet.put(root, net);
            if (prior != null && !prior.equals(net))
                throw unsupported("two nets share copper: " + prior + " and " + net);
        }

        List<Move> moves = new ArrayList<Move>();
        for (CircuitElm element : canonical) {
            if (copper.contains(element) || cracks.containsKey(element) || instance.isJumperWire(element))
                continue;
            String leadPad = leads.get(element);
            for (int post = 0; post < element.getPostCount(); post++) {
                String net = rootNet.get(find(parent, at(element, post)));
                if (net == null) continue;
                String pad = harness.get(postKey(canonical, element, post));
                if (pad == null) pad = leadPad != null ? leadPad : owner(element, post, net, parent, rootNet);
                if (!board.getPad(pad).getNetId().equals(net))
                    throw unsupported("a part of pad " + pad + " is on another net");
                if (element.getPostCount() > 2) throw unsupported("a multi-pin part sits on copper");
                if (leadPad != null) leadPosts.put(leadPad, Integer.valueOf(post));
                moves.add(new Move(element, post, pad));
            }
        }

        int index = 0;
        for (String pad : board.getPadIds()) points.put(pad, new Point(BASE_X + PITCH * index++, BASE_Y));
        Vector<IdentityHashMap<CircuitPostMeasurementEndpoint, Boolean>> holders =
            new Vector<IdentityHashMap<CircuitPostMeasurementEndpoint, Boolean>>();
        Vector<String> padIds = board.getPadIds();
        // Collect every holder of each pad's endpoint before any element moves.
        for (String pad : padIds) holders.add(endpointHolders(pad));
        for (Move move : moves) place(move.element, move.post, points.get(move.pad));
        for (CircuitElm wire : copper) {
            String net = rootNet.get(find(parent, at(wire, 0)));
            if (net == null) continue;
            park(wire, points.get(board.getNet(net).getPadIds().get(0)));
        }
        Point earth = stubPoint();
        GroundElm ground = new GroundElm(earth.x, earth.y);
        ground.drag(earth.x, earth.y + PITCH);
        register(ground);
        for (int i = 0; i < padIds.size(); i++) {
            Point point = points.get(padIds.get(i));
            ResistorElm anchor = new ResistorElm(point.x, point.y);
            anchor.drag(earth.x, earth.y);
            anchor.resistance = LEAKAGE_OHMS;
            register(anchor);
            for (CircuitPostMeasurementEndpoint endpoint : holders.get(i).keySet())
                endpoint.retarget(anchor, 0);
        }
        materialized = true;
        for (String key : desired(instance.getCurrentConductorSnapshot()))
            modifications.insertInCanonicalOrder(link(key));
    }

    private void register(CircuitElm element) {
        instance.registerRuntimeSimulationElement(element);
        modifications.insertInCanonicalOrder(element);
    }

    /** The pad pairs that copper (jumpers excluded) joins under this snapshot. */
    TreeSet<String> desired(PcbConductorGraph.Snapshot snapshot) {
        PcbConductorGraph.Snapshot copper =
            new PcbConductorGraph.Snapshot(snapshot.getGraph(), snapshot.getCutEdgeIds());
        TroubleshootBoard board = instance.getBoard();
        Map<String, CircuitElm> crackLinks = crackLinks();
        TreeSet<String> result = new TreeSet<String>();
        for (String net : board.getNetIds()) {
            Vector<String> pads = new Vector<String>(board.getNet(net).getPadIds());
            // The two pads either side of a crack are chained directly, so its switch is their link.
            for (String key : crackLinks.keySet()) {
                String[] pair = key.split("\\|");
                if (pads.contains(pair[0]) && pads.contains(pair[1])) {
                    pads.remove(pair[0]); pads.remove(pair[1]);
                    pads.add(0, pair[0]); pads.add(1, pair[1]);
                }
            }
            Map<Integer, String> previous = new HashMap<Integer, String>();
            for (String pad : pads) {
                String prior = previous.put(Integer.valueOf(copper.islandOfPad(pad)), pad);
                if (prior != null) result.add(prior + "|" + pad);
            }
        }
        return result;
    }

    /** The link for one pad pair, made and registered on first use. */
    CircuitElm link(String key) {
        CircuitElm existing = links.get(key);
        if (existing != null) return existing;
        String[] pair = key.split("\\|");
        Point first = points.get(pair[0]), second = points.get(pair[1]);
        CircuitElm link = crackLinks().get(key);
        if (link == null) {
            link = new WireElm(first.x, first.y);
            link.drag(second.x, second.y);
            instance.registerRuntimeSimulationElement(link);
        } else {
            link.x = first.x; link.y = first.y; link.x2 = second.x; link.y2 = second.y; link.setPoints();
        }
        instance.noteJumperWire(link);
        links.put(key, link);
        return link;
    }

    Map<String, CircuitElm> getLinks() { return new LinkedHashMap<String, CircuitElm>(links); }

    /** Before each analysis, notes which powered parts a cut has left without their ground. */
    void noteCutGrounds() {
        if (!materialized) return;
        Map<String, String> joined = new HashMap<String, String>();
        for (CircuitElm element : sim.elmList)
            if (element instanceof WireElm || instance.isJumperWire(element) &&
                    !(element instanceof SwitchElm && ((SwitchElm) element).position != 0))
                union(joined, at(element, 0), at(element, 1));
        Map<String, Boolean> grounded = new HashMap<String, Boolean>();
        for (CircuitElm element : sim.elmList)
            if (element instanceof GroundElm) grounded.put(find(joined, at(element, 0)), Boolean.TRUE);
        for (CircuitElm element : sim.elmList)
            if (element instanceof AbstractRailRegulatorElm) {
                AbstractRailRegulatorElm regulator = (AbstractRailRegulatorElm) element;
                regulator.copperReworked = true;
                regulator.groundCut = !grounded.containsKey(
                    find(joined, at(element, AbstractRailRegulatorElm.RETURN_POST)));
            } else if (element instanceof E04SensorControlModel.DecisionElement)
                ((E04SensorControlModel.DecisionElement) element).groundCut = !grounded.containsKey(
                    find(joined, at(element, E04SensorControlModel.DecisionElement.RETURN_POST)));
            else if (element instanceof E06AveragedConverterElm)
                ((E06AveragedConverterElm) element).copperReworked = true;
    }

    /** An emptied slot restores its original lead coordinates; put its board ends back. */
    void reseat(String componentId) {
        if (!materialized) return;
        for (GeneratedComponentConnectionBinding binding :
                instance.getConnectionBindings().getForComponentOrEmpty(componentId)) {
            Integer post = leadPosts.get(binding.getPadId());
            if (post != null) place(binding.getConnectionElement(), post.intValue(),
                points.get(binding.getPadId()));
        }
    }

    private Map<String, CircuitElm> crackLinks() {
        Map<String, CircuitElm> result = new LinkedHashMap<String, CircuitElm>();
        for (GeneratedFaultCandidate candidate : instance.getFaultCandidates()) {
            if (candidate.getFault().getType() != GeneratedFaultType.TRACE_CRACK) continue;
            TraceCrackFaultEffect crack = (TraceCrackFaultEffect) candidate.getBinding().getEffect();
            result.put(crack.getFirstPadId() + "|" + crack.getSecondPadId(), crack.getSwitch());
        }
        return result;
    }

    /** Where the board holds a pad: its lead's board end, or its endpoint when wired directly. */
    private CircuitPostMeasurementEndpoint boardPost(String pad) {
        GeneratedComponentConnectionBinding binding = instance.getConnectionBindings().getOrNull(pad);
        CircuitMeasurementEndpoint endpoint = binding != null ? binding.getBoardEndpoint() :
            instance.getSimulationBindings().getEndpoint(pad);
        if (!(endpoint instanceof CircuitPostMeasurementEndpoint))
            throw unsupported("pad has no CircuitJS post: " + pad);
        return (CircuitPostMeasurementEndpoint) endpoint;
    }

    private IdentityHashMap<CircuitPostMeasurementEndpoint, Boolean> endpointHolders(String pad) {
        IdentityHashMap<CircuitPostMeasurementEndpoint, Boolean> result =
            new IdentityHashMap<CircuitPostMeasurementEndpoint, Boolean>();
        add(result, instance.getSimulationBindings().getEndpoint(pad));
        add(result, instance.getDeveloperBoardEndpointOracle().getEndpoint(pad));
        GeneratedComponentConnectionBinding binding = instance.getConnectionBindings().getOrNull(pad);
        if (binding != null) { add(result, binding.getBoardEndpoint()); return result; }
        BoardPad boardPad = instance.getBoard().getPad(pad);
        PhysicalBoardSlot slot = instance.getPhysicalBoardRuntime().getSlot(boardPad.getComponentId());
        PhysicalPart<?> part = slot == null ? null : slot.getInstalledPart();
        if (part instanceof FixedPhysicalPart)
            for (PhysicalPartTerminal terminal : part.getTerminals())
                if (boardPad.getTerminalId().equals(terminal.getTerminalName()))
                    add(result, terminal.getEndpoint());
        return result;
    }

    private static void add(IdentityHashMap<CircuitPostMeasurementEndpoint, Boolean> holders,
            CircuitMeasurementEndpoint endpoint) {
        if (endpoint instanceof CircuitPostMeasurementEndpoint)
            holders.put((CircuitPostMeasurementEndpoint) endpoint, Boolean.TRUE);
    }

    /**
     * Which pad an unleaded element on a net belongs to. Ground and external sources or loads
     * come in at a connector; with several connectors on the net, the one that also carries the
     * element's other end.
     */
    private String owner(CircuitElm element, int post, String net, Map<String, String> parent,
            Map<String, String> rootNet) {
        TroubleshootBoard board = instance.getBoard();
        Vector<String> pads = board.getNet(net).getPadIds(), connectors = new Vector<String>();
        for (String pad : pads)
            if (isConnector(board.getPad(pad).getComponentId())) connectors.add(pad);
        if (element.getPostCount() == 2) {
            String other = rootNet.get(find(parent, at(element, 1 - post)));
            if (other != null)
                for (String far : board.getNet(other).getPadIds())
                    for (String near : connectors)
                        if (board.getPad(near).getComponentId().equals(board.getPad(far).getComponentId()))
                            return near;
        }
        return connectors.isEmpty() ? pads.get(0) : connectors.get(0);
    }

    private boolean isConnector(String componentId) {
        return "CONNECTOR".equals(instance.getBoard().getComponent(componentId).getType());
    }

    private static void place(CircuitElm element, int post, Point target) {
        if (post == 0) { element.x = target.x; element.y = target.y; }
        else { element.x2 = target.x; element.y2 = target.y; }
        element.setPoints();
        if (!element.getPost(post).equals(target))
            throw unsupported("a pad element cannot be moved: " + element.getClass().getName());
    }

    /** Leaves a superseded wire hanging off one pad: same node, no current, nothing joined. */
    private void park(CircuitElm wire, Point point) {
        Point stub = stubPoint();
        wire.x = point.x; wire.y = point.y; wire.x2 = stub.x; wire.y2 = stub.y; wire.setPoints();
    }

    private Point stubPoint() {
        int index = stubs++;
        return new Point(BASE_X + PITCH * (index % 512), BASE_Y + 64 + PITCH * (index / 512));
    }

    private static String at(CircuitElm element, int post) {
        Point point = element.getPost(post);
        return point.x + ":" + point.y;
    }

    private static String postKey(Vector<CircuitElm> canonical, CircuitElm element, int post) {
        return canonical.indexOf(element) + "#" + post;
    }

    private static String find(Map<String, String> parent, String key) {
        if (!parent.containsKey(key)) parent.put(key, key);
        while (!parent.get(key).equals(key)) key = parent.get(key);
        return key;
    }

    private static void union(Map<String, String> parent, String first, String second) {
        String a = find(parent, first), b = find(parent, second);
        if (!a.equals(b)) parent.put(a, b);
    }

    private static BoardModificationRejectedException unsupported(String why) {
        return new BoardModificationRejectedException("This board's copper cannot be cut: " + why);
    }
}
