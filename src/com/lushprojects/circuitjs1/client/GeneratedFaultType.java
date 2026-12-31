package com.lushprojects.circuitjs1.client;

enum GeneratedFaultType {
    RELAY_COIL_OPEN,
    RELAY_CONTACT_OPEN,
    RESISTOR_OPEN,
    RESISTOR_INCORRECT_VALUE,
    LED_OPEN,
    DIODE_OPEN,
    DIODE_SHORT,
    CAPACITOR_OPEN,
    CAPACITOR_SHORT,
    CONNECTOR_OPEN_PATH,
    TRANSISTOR_CE_OPEN,
    TRANSISTOR_CE_SHORT,
    BASE_RESISTOR_OPEN,
    LOAD_PATH_OPEN,
    NMOS_DS_OPEN,
    NMOS_DS_SHORT,
    NMOS_GATE_OPEN,
    /** E08: a hairline crack in one copper trace; repaired by a player jumper. */
    TRACE_CRACK,
    /** E09: one output stage inside a chip no longer drives; the whole chip is replaced. */
    IC_OUTPUT_OPEN,
    /** E11: a failed bond inside a display; the whole display is replaced. */
    DISPLAY_BOND_OPEN,
    /** E12: a failure inside a chip other than an open output; the chip is replaced. */
    IC_INTERNAL_FAILURE,
    /** X01: a cracked resistor that opens and closes while voltage is on it. */
    RESISTOR_INTERMITTENT_OPEN,
    /** X01: a relay coil that opens once it has been driven for a while. */
    RELAY_COIL_DROPOUT,
    /** X01: a relay contact that misses every second operation. */
    RELAY_CONTACT_INTERMITTENT,
    /** X03: a diode that leaks across itself; it drops some volts and runs warm. */
    DIODE_LEAK,
    /** X03: the same leak inside a capacitor. */
    CAPACITOR_LEAK,
    /** X08: a dried-out capacitor that has lost most of its value. */
    CAPACITOR_INCORRECT_VALUE
}
