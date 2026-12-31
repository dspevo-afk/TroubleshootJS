package com.lushprojects.circuitjs1.client;

import java.util.HashMap;

class GeneratedComponentOperationalStates {
    private static final double LED_ILLUMINATED_CURRENT = .001;
    /** Brightness steps the board can show, from dark to full. */
    static final int LED_GLOW_LEVELS = 12;
    /**
     * Below this the board shows no light. A resistor a hundred times its value leaves about
     * 0.1 mA, and that job's customer says the indicator does not light.
     */
    private static final double LED_VISIBLE_CURRENT = .0002;
    private final HashMap<String, LEDElm> leds = new HashMap<String, LEDElm>();

    void completePhysicalBindings(PhysicalBoardRuntime runtime) {
        for (PhysicalBoardSlot slot : runtime.getSlots()) {
            PhysicalPart<?> part = slot.getInstalledPart();
            if (!(part instanceof PhysicalLedPart)) continue;
            LEDElm led = ((PhysicalLedPart)part).getElement();
            LEDElm prior = leds.get(slot.getComponentId());
            if (prior != null && prior != led) throw new IllegalStateException("Foreign physical LED observation");
            if (prior == null) bindLed(slot.getComponentId(), led);
        }
    }

    void bindLed(String componentId, LEDElm led) {
        if (componentId == null || led == null || leds.containsKey(componentId))
            throw new IllegalArgumentException("Invalid LED operational state binding");
        leds.put(componentId, led);
    }

    void replaceLed(String componentId, LEDElm led) {
        if (componentId == null || led == null || !leds.containsKey(componentId))
            throw new IllegalArgumentException("Invalid LED operational state replacement");
        leds.put(componentId, led);
    }

    void requireOwnedBy(java.util.Vector<CircuitElm> elements) {
        for (LEDElm led : leds.values())
            if (!elements.contains(led))
                throw new IllegalArgumentException("Operational state references a foreign solver element");
    }

    /** Forward current through the installed LED. */
    double getLedCurrent(String componentId) {
        LEDElm led = leds.get(componentId);
        return led == null ? 0 : Math.max(0, led.getCurrent());
    }

    /** The LEDs that are lit now, in component order. */
    java.util.Vector<String> illuminated() {
        java.util.Vector<String> result = new java.util.Vector<String>();
        for (String id : new java.util.TreeSet<String>(leds.keySet()))
            if (isIlluminated(id)) result.add(id);
        return result;
    }

    boolean isIlluminated(String componentId) {
        LEDElm led = leds.get(componentId);
        return led != null && led.getCurrent() >= LED_ILLUMINATED_CURRENT;
    }

    /** How brightly the installed LED glows, from the current the solver puts through it. */
    int getLedGlow(String componentId) {
        LEDElm led = leds.get(componentId);
        return led == null ? 0 : glowLevel(led.getCurrent(), led.maxBrightnessCurrent);
    }

    /**
     * CircuitJS's own LED brightness curve, logarithmic in forward current. Reverse current
     * gives no light, and current past the LED's full-brightness rating adds none.
     */
    static int glowLevel(double current, double fullCurrent) {
        if (!(current >= LED_VISIBLE_CURRENT) || !(fullCurrent > 0))
            return 0;
        double brightness = Math.min(1, 1 + .2 * Math.log(current / fullCurrent));
        return brightness > 0 ? (int) Math.ceil(brightness * LED_GLOW_LEVELS) : 0;
    }
}
