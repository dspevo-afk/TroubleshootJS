package com.lushprojects.circuitjs1.client;

/** Stable semantic operation identities; these are deliberately not solver IDs. */
final class GeneratedBoardOperationIds {
    static final String CONTROL_INPUT_HIGH = "CONTROL_INPUT_HIGH";
    static final String CONTROL_INPUT_LOW = "CONTROL_INPUT_LOW";
    static final String SENSOR_CONDITION_LOW = "SENSOR_CONDITION_LOW";
    static final String SENSOR_CONDITION_MID = "SENSOR_CONDITION_MID";
    static final String SENSOR_CONDITION_HIGH = "SENSOR_CONDITION_HIGH";
    // Compatibility aliases for callers that describe the same public
    // operation as a sensor input rather than a sensor condition.
    static final String SENSOR_INPUT_LOW = SENSOR_CONDITION_LOW;
    static final String SENSOR_INPUT_MID = SENSOR_CONDITION_MID;
    static final String SENSOR_INPUT_HIGH = SENSOR_CONDITION_HIGH;
    static final String DOOR_OPEN = "DOOR_OPEN";
    static final String DOOR_CLOSED = "DOOR_CLOSED";
    static final String GUARD_OPEN = "GUARD_OPEN";
    static final String GUARD_CLOSED = "GUARD_CLOSED";
    /** Momentary press and release of an off-board pushbutton. */
    static final String START_BUTTON_PRESS = "START_BUTTON_PRESS";
    static final String LIGHT_BUTTON_PRESS = "LIGHT_BUTTON_PRESS";
    static final String COUNT_BUTTON_PRESS = "COUNT_BUTTON_PRESS";
    static final String RESET_BUTTON_PRESS = "RESET_BUTTON_PRESS";
    static final String DIGIT_SELECT_ONE = "DIGIT_SELECT_ONE";
    static final String DIGIT_SELECT_SEVEN = "DIGIT_SELECT_SEVEN";
    static final String SWITCH_A_ON = "SWITCH_A_ON";
    static final String SWITCH_A_OFF = "SWITCH_A_OFF";
    static final String SWITCH_B_ON = "SWITCH_B_ON";
    static final String SWITCH_B_OFF = "SWITCH_B_OFF";
    static final String SUPPLY_NORMAL = "SUPPLY_NORMAL";
    static final String SUPPLY_SAGGED = "SUPPLY_SAGGED";
    static final String SELECT_LAMP_ONE = "SELECT_LAMP_ONE";
    static final String SELECT_LAMP_TWO = "SELECT_LAMP_TWO";
    static final String MOTOR_STOP = "MOTOR_STOP";
    static final String MOTOR_FORWARD = "MOTOR_FORWARD";
    static final String MOTOR_REVERSE = "MOTOR_REVERSE";
    static final String SENSOR_TRIP = "SENSOR_TRIP";
    static final String ALARM_RESET = "ALARM_RESET";
    static final String DATA_ONE = "DATA_ONE";
    static final String DATA_ZERO = "DATA_ZERO";
    static final String CLOCK_PRESS = "CLOCK_PRESS";
    static final String J_ON = "J_ON";
    static final String J_OFF = "J_OFF";
    static final String K_ON = "K_ON";
    static final String K_OFF = "K_OFF";
    static final String LAMP_SWITCH_ON = "LAMP_SWITCH_ON";
    static final String LAMP_SWITCH_OFF = "LAMP_SWITCH_OFF";
    static final String CUSTOMER_RETEST = "CUSTOMER_RETEST";

    private GeneratedBoardOperationIds() { }
}
