package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/** Central scenario wording and solver predicates for the first families. */
final class GeneratedScenarioLibrary {
    private GeneratedScenarioLibrary() {
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> ledIndicator() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "LED_INDICATOR_DARK", "INDICATOR_DOES_NOT_LIGHT", "Indicator does not light.",
            GeneratedObservedBehavior.DARK_INDICATOR, new DarkIndicatorCompatibility("LED1")));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> parallelIndicators() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "PARALLEL_ASYMMETRIC_INDICATORS", "INDICATORS_DO_NOT_MATCH",
            "The two indicators do not behave the same.",
            GeneratedObservedBehavior.ASYMMETRIC_INDICATORS,
            new ParallelAsymmetryCompatibility()));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> diodeIndicator(
            boolean includeDeveloperShort) {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "DIODE_INDICATOR_DARK", "INDICATOR_DOES_NOT_LIGHT", "Indicator does not light.",
            GeneratedObservedBehavior.DARK_INDICATOR, new DarkIndicatorCompatibility("LED1")));
        if (includeDeveloperShort)
            candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
                "DIODE_INDICATOR_BRIGHT", "INDICATOR_UNUSUALLY_BRIGHT",
                "The indicator is brighter than expected.",
                GeneratedObservedBehavior.DIODE_SHORT_HIGH_CURRENT,
                new DiodeShortHighCurrentCompatibility()));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> rcDelay() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "RC_DELAY_IMMEDIATE", "STARTS_TOO_SOON",
            "The controller responds immediately after power-up.",
            GeneratedObservedBehavior.RC_DELAY_TOO_FAST,
            new RcTemporalCompatibility()));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "RC_DELAY_NO_START", "DOES_NOT_REACH_OPERATING_STATE",
            "The controller never responds after power-up.",
            GeneratedObservedBehavior.RC_DELAY_STUCK_LOW,
            new RcTemporalCompatibility()));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> timerFlasher() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "TIMER_FLASHER_SLOW", "FLASHES_TOO_SLOWLY",
            "The indicator flashes much more slowly than it used to.",
            GeneratedObservedBehavior.TIMER_TOO_SLOW, new RcTemporalCompatibility()));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "TIMER_FLASHER_STUCK_ON", "INDICATOR_STAYS_ON",
            "The indicator comes on and stays on. It never flashes.",
            GeneratedObservedBehavior.TIMER_STUCK_ON, new RcTemporalCompatibility()));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "TIMER_FLASHER_DARK", "INDICATOR_DOES_NOT_LIGHT",
            "The indicator never lights.",
            GeneratedObservedBehavior.TIMER_STUCK_OFF, new RcTemporalCompatibility()));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> timerPulse() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "TIMER_PULSE_LONG", "PULSE_TOO_LONG",
            "After pressing START, the light stays on far longer than it should.",
            GeneratedObservedBehavior.TIMER_TOO_SLOW, new RcTemporalCompatibility()));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "TIMER_PULSE_STUCK_ON", "PULSE_NEVER_ENDS",
            "After pressing START, the light comes on and never turns off.",
            GeneratedObservedBehavior.TIMER_STUCK_ON, new RcTemporalCompatibility()));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "TIMER_PULSE_DEAD", "START_DOES_NOTHING",
            "Pressing START does nothing.",
            GeneratedObservedBehavior.TIMER_STUCK_OFF, new RcTemporalCompatibility()));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> npnLowSideSwitch() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "NPN_LOAD_NOT_SWITCHING", "CONTROLLED_LOAD_DOES_NOT_SWITCH_ON",
            "The controlled load does not switch on.",
            GeneratedObservedBehavior.NPN_LOAD_NOT_SWITCHING,
            new NpnLoadCompatibility(false), new NpnLoadPresentation()));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "NPN_LOAD_STUCK_ACTIVE", "CONTROLLED_LOAD_STAYS_ACTIVE",
            "The controlled load stays active when control is low.",
            GeneratedObservedBehavior.NPN_LOAD_STUCK_ACTIVE,
            new NpnLoadCompatibility(true), new NpnLoadPresentation()));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> nmosLowSideSwitch() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "NMOS_LOAD_NOT_SWITCHING", "CONTROLLED_LOAD_DOES_NOT_SWITCH_ON",
            "The controlled load does not turn on.",
            GeneratedObservedBehavior.NMOS_LOAD_NOT_SWITCHING,
            new NmosLoadCompatibility(false), new NmosLoadPresentation()));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "NMOS_LOAD_STUCK_ACTIVE", "CONTROLLED_LOAD_STAYS_ACTIVE",
            "The controlled load remains on when control is low.",
            GeneratedObservedBehavior.NMOS_LOAD_STUCK_ACTIVE,
            new NmosLoadCompatibility(true), new NmosLoadPresentation()));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> levelMonitor() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        LevelMonitorScenarioCompatibility compatibility = new LevelMonitorScenarioCompatibility();
        String[][] complaints = {
            { "LEVEL_LOW_NEVER", "LOW_WARNING_NEVER_LIGHTS", "The LOW warning lamp never comes on." },
            { "LEVEL_HIGH_NEVER", "HIGH_WARNING_NEVER_LIGHTS", "The HIGH warning lamp never comes on." },
            { "LEVEL_LOW_STUCK", "LOW_WARNING_ON_AT_NORMAL",
                "The LOW warning lamp is on even when the level is normal." },
            { "LEVEL_HIGH_STUCK", "HIGH_WARNING_ON_AT_NORMAL",
                "The HIGH warning lamp is on even when the level is normal." } };
        GeneratedObservedBehavior[] behaviors = { GeneratedObservedBehavior.LEVEL_LOW_LAMP_DEAD,
            GeneratedObservedBehavior.LEVEL_HIGH_LAMP_DEAD, GeneratedObservedBehavior.LEVEL_LOW_LAMP_STUCK,
            GeneratedObservedBehavior.LEVEL_HIGH_LAMP_STUCK };
        for (int i = 0; i < complaints.length; i++)
            candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(complaints[i][0],
                complaints[i][1], complaints[i][2], behaviors[i], compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> interlock() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        InterlockScenarioCompatibility compatibility = new InterlockScenarioCompatibility();
        String[][] complaints = {
            { "INTERLOCK_READY_NEVER", "READY_NEVER_LIGHTS",
                "The READY lamp never comes on, even with everything shut." },
            { "INTERLOCK_NOT_READY_NEVER", "NOT_READY_NEVER_LIGHTS",
                "The NOT READY lamp never comes on." },
            { "INTERLOCK_READY_STUCK", "READY_ON_WITH_DOOR_OPEN",
                "The READY lamp stays on with the door and guard open." } };
        GeneratedObservedBehavior[] behaviors = { GeneratedObservedBehavior.INTERLOCK_READY_LAMP_DEAD,
            GeneratedObservedBehavior.INTERLOCK_NOT_READY_LAMP_DEAD,
            GeneratedObservedBehavior.INTERLOCK_READY_LAMP_STUCK };
        for (int i = 0; i < complaints.length; i++)
            candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(complaints[i][0],
                complaints[i][1], complaints[i][2], behaviors[i], compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> toggleLight() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        ToggleLightScenarioCompatibility compatibility = new ToggleLightScenarioCompatibility();
        String[][] complaints = {
            { "TOGGLE_ON_NEVER", "ON_NEVER_LIGHTS",
                "The ON lamp never comes on, however often the button is pressed." },
            { "TOGGLE_STANDBY_NEVER", "STANDBY_NEVER_LIGHTS", "The STANDBY lamp never comes on." },
            { "TOGGLE_BUTTON_DOES_NOTHING", "BUTTON_DOES_NOTHING",
                "Pressing the button changes nothing." } };
        GeneratedObservedBehavior[] behaviors = { GeneratedObservedBehavior.TOGGLE_ON_LAMP_DEAD,
            GeneratedObservedBehavior.TOGGLE_STANDBY_LAMP_DEAD,
            GeneratedObservedBehavior.TOGGLE_BUTTON_IGNORED };
        for (int i = 0; i < complaints.length; i++)
            candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(complaints[i][0],
                complaints[i][1], complaints[i][2], behaviors[i], compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> buttonCounter() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        ButtonCounterScenarioCompatibility compatibility = new ButtonCounterScenarioCompatibility();
        String[][] complaints = {
            { "COUNTER_ONES_NEVER", "ONES_LAMP_NEVER_LIGHTS", "The ONES lamp never comes on." },
            { "COUNTER_TWOS_NEVER", "TWOS_LAMP_NEVER_LIGHTS", "The TWOS lamp never comes on." },
            { "COUNTER_DOES_NOT_COUNT", "BOARD_DOES_NOT_COUNT",
                "It does not count. Pressing the button lights nothing." } };
        GeneratedObservedBehavior[] behaviors = { GeneratedObservedBehavior.COUNTER_ONES_LAMP_DEAD,
            GeneratedObservedBehavior.COUNTER_TWOS_LAMP_DEAD,
            GeneratedObservedBehavior.COUNTER_NEVER_COUNTS };
        for (int i = 0; i < complaints.length; i++)
            candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(complaints[i][0],
                complaints[i][1], complaints[i][2], behaviors[i], compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> segmentDisplay() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        SegmentDisplayScenarioCompatibility compatibility = new SegmentDisplayScenarioCompatibility();
        String[][] complaints = {
            { "DISPLAY_STAYS_DARK", "DISPLAY_NEVER_LIGHTS", "The display stays completely dark." },
            { "DISPLAY_SEVEN_AS_ONE", "SEVEN_LOOKS_LIKE_ONE",
                "With the switch at 7 it still only shows a 1." },
            { "DISPLAY_UPPER_STROKE", "UPPER_STROKE_MISSING",
                "The upper right bar of the digit never lights." },
            { "DISPLAY_LOWER_STROKE", "LOWER_STROKE_MISSING",
                "The lower right bar of the digit never lights." } };
        GeneratedObservedBehavior[] behaviors = { GeneratedObservedBehavior.DISPLAY_BLANK,
            GeneratedObservedBehavior.DISPLAY_SEVEN_SHOWS_ONE,
            GeneratedObservedBehavior.DISPLAY_UPPER_STROKE_DEAD,
            GeneratedObservedBehavior.DISPLAY_LOWER_STROKE_DEAD };
        for (int i = 0; i < complaints.length; i++)
            candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(complaints[i][0],
                complaints[i][1], complaints[i][2], behaviors[i], compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> lampDriver() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        LampDriverScenarioCompatibility compatibility = new LampDriverScenarioCompatibility();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("DRIVER_LAMP_A_NEVER",
            "A_LAMP_NEVER_LIGHTS", "Lamp A never comes on, even with switch A on.",
            GeneratedObservedBehavior.DRIVER_A_LAMP_DEAD, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("DRIVER_LAMP_B_NEVER",
            "B_LAMP_NEVER_LIGHTS", "Lamp B never comes on, even with switch B on.",
            GeneratedObservedBehavior.DRIVER_B_LAMP_DEAD, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> supplyWarning() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("WARNING_NEVER_LIGHTS",
            "NO_WARNING_ON_SAG", "The warning lamp stays dark even when the supply sags.",
            GeneratedObservedBehavior.WARNING_LAMP_NEVER, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("WARNING_ALWAYS_LIT",
            "WARNING_WITHOUT_SAG", "The warning lamp is on even with a good supply.",
            GeneratedObservedBehavior.WARNING_LAMP_ALWAYS, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> warmRail() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("POWER_LAMP_DIM",
            "DIM_AND_WARM", "The power lamp is very dim, and the board smells warm after a while.",
            GeneratedObservedBehavior.SUPPLY_RAIL_LOADED, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> timedLamp() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("DELAY_LAMP_EARLY",
            "TOO_SOON",
            "The lamp should wait about two seconds after power on. Now it comes on almost at once.",
            GeneratedObservedBehavior.LAMP_DELAY_TOO_SHORT, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> twinLamp() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("ONE_LAMP_OUT",
            "ONE_DARK", "One of the two panel lamps has gone out.",
            GeneratedObservedBehavior.ONE_LAMP_DARK, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> batteryCheck() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("BATTERY_OK_NEVER",
            "OK_LAMP_NEVER_LIGHTS", "The OK lamp stays dark even with a full supply.",
            GeneratedObservedBehavior.BATTERY_LAMP_NEVER, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("BATTERY_OK_ALWAYS",
            "OK_LAMP_STAYS_ON", "The OK lamp stays on when the supply runs low.",
            GeneratedObservedBehavior.BATTERY_LAMP_ALWAYS, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> signalSelector() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("SELECTOR_BOTH_DARK",
            "NEITHER_LAMP_LIGHTS", "Neither lamp lights in either switch position.",
            GeneratedObservedBehavior.SELECTOR_BOTH_DEAD, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("SELECTOR_LAMP_ONE_DARK",
            "LAMP_ONE_NEVER_LIGHTS", "Lamp 1 never lights.",
            GeneratedObservedBehavior.SELECTOR_ONE_DEAD, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("SELECTOR_LAMP_TWO_DARK",
            "LAMP_TWO_NEVER_LIGHTS", "Lamp 2 never lights.",
            GeneratedObservedBehavior.SELECTOR_TWO_DEAD, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> motorDrive() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("MOTOR_WILL_NOT_GO_FORWARD",
            "NO_FORWARD", "The motor will not run forward.",
            GeneratedObservedBehavior.MOTOR_NO_FORWARD, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("MOTOR_WILL_NOT_REVERSE",
            "NO_REVERSE", "The motor will not run in reverse.",
            GeneratedObservedBehavior.MOTOR_NO_REVERSE, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> fanController() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("FAN_BOARD_DOES_NOTHING",
            "DEAD", "Nothing happens: no status lamp and no fan.",
            GeneratedObservedBehavior.FAN_BOARD_DEAD, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("FAN_WILL_NOT_RUN",
            "NEVER_RUNS", "The status lamp is lit but the fan never runs.",
            GeneratedObservedBehavior.FAN_NEVER_RUNS, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("FAN_WILL_NOT_STOP",
            "ALWAYS_RUNS", "The fan keeps running when it is cool.",
            GeneratedObservedBehavior.FAN_ALWAYS_RUNS, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("FAN_STATUS_LAMP_DARK",
            "STATUS_DARK", "The fan works but the status lamp stays dark.",
            GeneratedObservedBehavior.FAN_STATUS_DARK, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> acLamp() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("AC_LAMP_WILL_NOT_LIGHT",
            "NEVER_ON", "The lamp never comes on.",
            GeneratedObservedBehavior.AC_LAMP_NEVER_ON, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("AC_LAMP_STUCK_ON",
            "ALWAYS_ON", "The lamp stays on with the switch off.",
            GeneratedObservedBehavior.AC_LAMP_ALWAYS_ON, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> signalAmp() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("SIGNAL_AMP_SILENT",
            "NO_OUTPUT", "The sensor's signal never comes out of the preamp.",
            GeneratedObservedBehavior.AMP_NO_OUTPUT, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> alarmLatch() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("ALARM_SILENT",
            "ALARM_NEVER_LIGHTS", "The alarm lamp never comes on when the sensor trips.",
            GeneratedObservedBehavior.ALARM_NEVER_SOUNDS, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("ALARM_HELD",
            "ALARM_STAYS_ON", "The alarm stays on after pressing reset.",
            GeneratedObservedBehavior.ALARM_WILL_NOT_RESET, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("ARMED_DARK",
            "ARMED_NEVER_LIGHTS", "The armed lamp never lights.",
            GeneratedObservedBehavior.ARMED_LAMP_DEAD, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> shiftLight() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("SHIFT_DARK",
            "NEITHER_LAMP_LIGHTS", "Neither lamp ever lights, whatever the data switch says.",
            GeneratedObservedBehavior.SHIFT_NOTHING_LIGHTS, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("SHIFT_FIRST_DARK",
            "FIRST_NEVER_LIGHTS", "The first lamp never lights.",
            GeneratedObservedBehavior.SHIFT_FIRST_DEAD, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("SHIFT_SECOND_DARK",
            "SECOND_NEVER_LIGHTS", "The second lamp never lights.",
            GeneratedObservedBehavior.SHIFT_SECOND_DEAD, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> jkControl() {
        SweptScenarioCompatibility compatibility = new SweptScenarioCompatibility();
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("JK_NO_SET",
            "WILL_NOT_SET", "It will not switch on: only the OFF lamp ever lights.",
            GeneratedObservedBehavior.JK_WILL_NOT_SET, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("JK_NO_CLEAR",
            "WILL_NOT_CLEAR", "Once switched on it will not switch off.",
            GeneratedObservedBehavior.JK_WILL_NOT_CLEAR, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("JK_ON_DARK",
            "ON_NEVER_LIGHTS", "The ON lamp never lights.",
            GeneratedObservedBehavior.JK_ON_LAMP_DEAD, compatibility, compatibility));
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>("JK_OFF_DARK",
            "OFF_NEVER_LIGHTS", "The OFF lamp never lights.",
            GeneratedObservedBehavior.JK_OFF_LAMP_DEAD, compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    static GeneratedScenarioCatalog<GeneratedObservedBehavior> sensorControl() {
        Vector<GeneratedScenario<GeneratedObservedBehavior>> candidates =
            new Vector<GeneratedScenario<GeneratedObservedBehavior>>();
        SensorControlScenarioCompatibility compatibility =
            new SensorControlScenarioCompatibility();
        candidates.add(new GeneratedScenario<GeneratedObservedBehavior>(
            "SENSOR_CONTROL_OUTPUT_NOT_TRACKING", "SENSOR_OUTPUT_NOT_TRACKING",
            "The sensor-controlled output does not follow the sensor condition.",
            GeneratedObservedBehavior.SENSOR_CONTROL_OUTPUT_NOT_TRACKING,
            compatibility, compatibility));
        return new GeneratedScenarioCatalog<GeneratedObservedBehavior>(candidates);
    }

    private static class DarkIndicatorCompatibility
            implements GeneratedScenarioCompatibility<GeneratedObservedBehavior> {
        private final String ledId;

        DarkIndicatorCompatibility(String ledId) {
            this.ledId = ledId;
        }

        public boolean matches(GeneratedBoardInstance instance,
                BoardModificationController modifications, BoardPowerState powerState,
                GeneratedObservedBehavior observedBehavior) {
            if (powerState != BoardPowerState.POWERED || instance.getOperationalStates() == null ||
                    instance.getComponentBindings().getSingleElement(ledId) == null)
                return false;
            CircuitElm element = instance.getComponentBindings().getSingleElement(ledId);
            return element instanceof LEDElm &&
                Math.abs(((LEDElm) element).getCurrent()) < .001 &&
                !instance.getOperationalStates().isIlluminated(ledId);
        }
    }

    private static class ParallelAsymmetryCompatibility
            implements GeneratedScenarioCompatibility<GeneratedObservedBehavior> {
        public boolean matches(GeneratedBoardInstance instance,
                BoardModificationController modifications, BoardPowerState powerState,
                GeneratedObservedBehavior observedBehavior) {
            if (powerState != BoardPowerState.POWERED)
                return false;
            ResistorElm r1 = resistor(instance, "R1");
            ResistorElm r2 = resistor(instance, "R2");
            LEDElm led1 = led(instance, "LED1");
            LEDElm led2 = led(instance, "LED2");
            double branch1 = Math.abs(r1.getCurrent());
            double branch2 = Math.abs(r2.getCurrent());
            boolean illuminationDiffers = instance.getOperationalStates().isIlluminated("LED1") !=
                instance.getOperationalStates().isIlluminated("LED2");
            return branch1 >= 0 && branch2 >= 0 &&
                (illuminationDiffers || Math.abs(branch1 - branch2) > .001);
        }

        private ResistorElm resistor(GeneratedBoardInstance instance, String id) {
            CircuitElm element = instance.getComponentBindings().getSingleElement(id);
            if (!(element instanceof ResistorElm))
                throw new IllegalStateException("Parallel scenario binding is not a resistor: " + id);
            return (ResistorElm) element;
        }

        private LEDElm led(GeneratedBoardInstance instance, String id) {
            CircuitElm element = instance.getComponentBindings().getSingleElement(id);
            if (!(element instanceof LEDElm))
                throw new IllegalStateException("Parallel scenario binding is not an LED: " + id);
            return (LEDElm) element;
        }
    }

    private static class DiodeShortHighCurrentCompatibility
            implements GeneratedScenarioCompatibility<GeneratedObservedBehavior> {
        public boolean matches(GeneratedBoardInstance instance,
                BoardModificationController modifications, BoardPowerState powerState,
                GeneratedObservedBehavior observedBehavior) {
            if (powerState != BoardPowerState.POWERED)
                return false;
            CircuitElm diodeElement = instance.getComponentBindings().getSingleElement("D1");
            CircuitElm resistorElement = instance.getComponentBindings().getSingleElement("R1");
            CircuitElm ledElement = instance.getComponentBindings().getSingleElement("LED1");
            if (!(diodeElement instanceof DiodeElm) || !(resistorElement instanceof ResistorElm) ||
                    !(ledElement instanceof LEDElm))
                return false;
            double supply = instance.getPhysicalSpecifications().getPowerInputNameplate("VIN_INPUT")
                .getNominalVoltage();
            double resistance = ((ResistorElm) resistorElement).getResistance();
            double expectedHealthyCurrent = (supply - .7 - 2.1) / resistance;
            double ledCurrent = Math.abs(((LEDElm) ledElement).getCurrent());
            double diodeDrop = voltage(instance, "D1.A") - voltage(instance, "D1.K");
            return Math.abs(diodeElement.getCurrent()) < .000001 && diodeDrop <= .01 &&
                ledCurrent > expectedHealthyCurrent * 1.05 &&
                instance.getOperationalStates().isIlluminated("LED1");
        }

        private double voltage(GeneratedBoardInstance instance, String padId) {
            CircuitPostMeasurementEndpoint endpoint = (CircuitPostMeasurementEndpoint)
                instance.getSimulationBindings().getEndpoint(padId);
            return endpoint.getElement().getPostVoltage(endpoint.getPostIndex());
        }
    }

    private static class RcTemporalCompatibility
            implements GeneratedScenarioCompatibility<GeneratedObservedBehavior> {
        public boolean matches(GeneratedBoardInstance instance,
                BoardModificationController modifications, BoardPowerState powerState,
                GeneratedObservedBehavior observedBehavior) {
            GeneratedTemporalBehavior temporal = instance.getTemporalBehavior();
            return powerState == BoardPowerState.POWERED && temporal != null &&
                temporal.getObservedBehavior() == observedBehavior;
        }
    }

    private static class NpnLoadCompatibility
            implements GeneratedScenarioCompatibility<GeneratedObservedBehavior> {
        private final boolean stuckActive;

        NpnLoadCompatibility(boolean stuckActive) { this.stuckActive = stuckActive; }

        public boolean matches(GeneratedBoardInstance instance,
                BoardModificationController modifications, BoardPowerState powerState,
                GeneratedObservedBehavior observedBehavior) {
            if (powerState != BoardPowerState.POWERED ||
                    !(instance.getFamilyState() instanceof NpnLowSideSwitchFamilyState))
                return false;
            NpnLowSideSwitchFamilyState state =
                (NpnLowSideSwitchFamilyState) instance.getFamilyState();
            boolean priorCommandedOn = state.isCommandedOn();
            CirSim sim = CircuitElm.sim;
            if (sim != null)
                sim.beginObservationalValidation();
            try {
                if (stuckActive) {
                    instance.invokeOperation(GeneratedBoardOperationIds.CONTROL_INPUT_LOW, sim);
                    return NpnLowSideSwitchGeneratedBoardValidator.loadCurrent(instance) > .005;
                }
                instance.invokeOperation(GeneratedBoardOperationIds.CONTROL_INPUT_HIGH, sim);
                return NpnLowSideSwitchGeneratedBoardValidator.loadCurrent(instance) < .000001;
            } finally {
                try {
                    instance.invokeOperation(priorCommandedOn ?
                        GeneratedBoardOperationIds.CONTROL_INPUT_HIGH :
                        GeneratedBoardOperationIds.CONTROL_INPUT_LOW, sim);
                } finally {
                    if (sim != null)
                        sim.endObservationalValidation();
                }
            }
        }
    }

    private static class NpnLoadPresentation
            implements GeneratedScenarioPresentation<GeneratedObservedBehavior> {
        public void present(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior observedBehavior) {
            if (!(instance.getFamilyState() instanceof NpnLowSideSwitchFamilyState) ||
                    (observedBehavior != GeneratedObservedBehavior.NPN_LOAD_NOT_SWITCHING &&
                        observedBehavior != GeneratedObservedBehavior.NPN_LOAD_STUCK_ACTIVE))
                throw new IllegalStateException("NPN scenario presentation has no family state");
            boolean commandedOn = observedBehavior == GeneratedObservedBehavior.NPN_LOAD_NOT_SWITCHING;
            instance.invokeOperation(commandedOn ? GeneratedBoardOperationIds.CONTROL_INPUT_HIGH :
                GeneratedBoardOperationIds.CONTROL_INPUT_LOW, sim);
        }
    }

    private static class NmosLoadCompatibility
            implements GeneratedScenarioCompatibility<GeneratedObservedBehavior> {
        private final boolean stuckActive;

        NmosLoadCompatibility(boolean stuckActive) { this.stuckActive = stuckActive; }

        public boolean matches(GeneratedBoardInstance instance,
                BoardModificationController modifications, BoardPowerState powerState,
                GeneratedObservedBehavior observedBehavior) {
            if (powerState != BoardPowerState.POWERED ||
                    !(instance.getFamilyState() instanceof NmosLowSideSwitchFamilyState))
                return false;
            NmosLowSideSwitchFamilyState state =
                (NmosLowSideSwitchFamilyState) instance.getFamilyState();
            boolean priorCommandedOn = state.isCommandedOn();
            CirSim sim = CircuitElm.sim;
            if (sim != null) sim.beginObservationalValidation();
            try {
                instance.invokeOperation(stuckActive ? GeneratedBoardOperationIds.CONTROL_INPUT_LOW :
                    GeneratedBoardOperationIds.CONTROL_INPUT_HIGH, sim);
                return stuckActive ?
                    NmosLowSideSwitchGeneratedBoardValidator.loadCurrent(instance) > .005 :
                    NmosLowSideSwitchGeneratedBoardValidator.loadCurrent(instance) < .000001;
            } finally {
                try {
                    instance.invokeOperation(priorCommandedOn ?
                        GeneratedBoardOperationIds.CONTROL_INPUT_HIGH :
                        GeneratedBoardOperationIds.CONTROL_INPUT_LOW, sim);
                } finally {
                    if (sim != null) sim.endObservationalValidation();
                }
            }
        }
    }

    private static class NmosLoadPresentation
            implements GeneratedScenarioPresentation<GeneratedObservedBehavior> {
        public void present(CirSim sim, GeneratedBoardInstance instance,
                GeneratedObservedBehavior observedBehavior) {
            if (!(instance.getFamilyState() instanceof NmosLowSideSwitchFamilyState) ||
                    (observedBehavior != GeneratedObservedBehavior.NMOS_LOAD_NOT_SWITCHING &&
                        observedBehavior != GeneratedObservedBehavior.NMOS_LOAD_STUCK_ACTIVE))
                throw new IllegalStateException("NMOS scenario presentation has no family state");
            boolean commandedOn = observedBehavior == GeneratedObservedBehavior.NMOS_LOAD_NOT_SWITCHING;
            instance.invokeOperation(commandedOn ? GeneratedBoardOperationIds.CONTROL_INPUT_HIGH :
                GeneratedBoardOperationIds.CONTROL_INPUT_LOW, sim);
        }
    }
}
