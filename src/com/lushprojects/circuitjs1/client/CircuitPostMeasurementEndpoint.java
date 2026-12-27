package com.lushprojects.circuitjs1.client;

class CircuitPostMeasurementEndpoint implements CircuitMeasurementEndpoint {
    private CircuitElm element;
    private int postIndex;
    /** Where the board was built to hold this point; unchanged when the point later moves. */
    private final CircuitElm builtElement;
    private final int builtPostIndex;

    CircuitPostMeasurementEndpoint(CircuitElm element, int postIndex) {
        this.element = element;
        this.postIndex = postIndex;
        this.builtElement = element;
        this.builtPostIndex = postIndex;
    }

    boolean builtAs(CircuitPostMeasurementEndpoint other) {
        return builtElement == other.builtElement && builtPostIndex == other.builtPostIndex;
    }

    /** A board pad moves to its own solder point when copper is first cut or bridged. */
    void retarget(CircuitElm element, int postIndex) {
        this.element = element;
        this.postIndex = postIndex;
    }

    CircuitElm getElement() {
        return element;
    }

    int getPostIndex() {
        return postIndex;
    }
}