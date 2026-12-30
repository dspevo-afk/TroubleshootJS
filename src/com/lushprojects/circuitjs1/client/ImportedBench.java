package com.lushprojects.circuitjs1.client;

import java.util.HashMap;
import java.util.Vector;

/**
 * The CircuitJS elements of an imported design, wired from the design's nets. The board is
 * built from these, and the same elements are solved on their own to check the design.
 */
final class ImportedBench {
    final ImportedDesign design;
    final ServiceBoardKit kit = new ServiceBoardKit();
    final HashMap<String, ServiceBoardKit.Resistor> resistors =
        new HashMap<String, ServiceBoardKit.Resistor>();
    final HashMap<String, ServiceBoardKit.Lamp> lamps = new HashMap<String, ServiceBoardKit.Lamp>();
    /** Off-board parts, in the design's order. */
    final Vector<SwitchElm> switches = new Vector<SwitchElm>();
    final Vector<ResistorElm> loads = new Vector<ResistorElm>();
    private final HashMap<String, Point> anchors = new HashMap<String, Point>();
    /** A piece of copper on each signal net, where its pads are read. */
    final HashMap<String, WireElm> copper = new HashMap<String, WireElm>();

    static BoardPhysicalSpecifications specifications(ImportedDesign design) {
        BoardPhysicalSpecifications specs = new BoardPhysicalSpecifications();
        ServiceBoardKit.connectorSpec(specs, "J1", "Power input connector");
        for (ImportedCircuit.Element part : design.switches)
            ServiceBoardKit.connectorSpec(specs, design.connector(part), "Switch " + part.id + " connector");
        for (ImportedCircuit.Element part : design.loads)
            ServiceBoardKit.connectorSpec(specs, design.connector(part),
                "Outside load connector: " + (long) part.value + " ohm");
        for (ImportedCircuit.Element part : design.resistors)
            ServiceBoardKit.resistorSpec(specs, part.id, part.value);
        for (ImportedCircuit.Element part : design.leds) ServiceBoardKit.ledSpec(specs, part.id);
        specs.addPowerInputNameplate(new PowerInputNameplate("VIN_INPUT", design.volts));
        return specs;
    }

    ImportedBench(ImportedDesign design, BoardPhysicalSpecifications specs) {
        this.design = design;
        kit.powerInput(design.volts);
        anchors.put("VCC", kit.vcc);
        anchors.put("GND", kit.gnd);
        Vector<String> inner = design.innerNets();
        for (int i = 0; i < inner.size(); i++) {
            Point anchor = new Point(400 + 80 * i, 96);
            anchors.put(inner.get(i), anchor);
            copper.put(inner.get(i), kit.copper(anchor, anchor.x, anchor.y - 32));
        }
        for (int i = 0; i < design.resistors.size(); i++) {
            ImportedCircuit.Element part = design.resistors.get(i);
            resistors.put(part.id, kit.resistor(part.id, anchor(part, 0), anchor(part, 1), part.value,
                320, 400 + 80 * i));
        }
        // An LED conducts from its first post to its second.
        for (int i = 0; i < design.leds.size(); i++) {
            ImportedCircuit.Element part = design.leds.get(i);
            lamps.put(part.id, kit.lamp(specs, part.id, anchor(part, 0), anchor(part, 1), 1200,
                224 + 128 * i));
        }
        int column = 480;
        for (ImportedCircuit.Element part : design.switches) {
            SwitchElm element = new SwitchElm(column, 304); element.drag(column, 368);
            element.position = part.closed ? 0 : 1;
            switches.add(element);
            connect(part, element, column);
            column += 96;
        }
        for (ImportedCircuit.Element part : design.loads) {
            ResistorElm element = new ResistorElm(column, 304); element.drag(column, 368);
            element.setResistance(part.value);
            loads.add(element);
            connect(part, element, column);
            column += 96;
        }
    }

    private void connect(ImportedCircuit.Element part, CircuitElm element, int column) {
        Point first = anchor(part, 0), second = anchor(part, 1);
        kit.add(ServiceBoardKit.wire(first.x, first.y, column, 304),
            ServiceBoardKit.wire(second.x, second.y, column, 368), element);
    }

    private Point anchor(ImportedCircuit.Element part, int post) {
        return anchors.get(design.net(part, post));
    }

    void setState(int state) {
        for (int i = 0; i < switches.size(); i++)
            // A CircuitJS switch conducts in position 0.
            switches.get(i).position = design.closed(state, i) ? 0 : 1;
    }

    /** Volts across an outside load. */
    double loadVolts(int index) {
        ResistorElm load = loads.get(index);
        return Math.abs(load.volts[0] - load.volts[1]);
    }
}
