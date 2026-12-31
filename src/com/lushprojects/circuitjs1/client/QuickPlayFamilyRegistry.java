package com.lushprojects.circuitjs1.client;

import java.util.Vector;

/**
 * Synchronous leaf-generation boundary for Quick Play. Staged catalog entries
 * are owned by PlayerFamilyCatalog and are not generated through this registry.
 */
final class QuickPlayFamilyRegistry {
    static final String RELAY_OUTPUT = "RELAY_OUTPUT";
    static final String INTERMITTENT_RELAY = RelayOutputGenerator.INTERMITTENT_FAMILY_ID;
    static final String LED_INDICATOR = "LED_INDICATOR";
    static final String LED_TRACE_REPAIR = LedIndicatorGenerator.TRACE_REPAIR_FAMILY_ID;
    static final String DIODE_PROTECTED_INDICATOR = "DIODE_PROTECTED_INDICATOR";
    static final String PARALLEL_DUAL_INDICATOR = "PARALLEL_DUAL_INDICATOR";
    static final String RC_DELAY = "RC_DELAY";
    static final String NPN_LOW_SIDE_SWITCH = "NPN_LOW_SIDE_SWITCH";
    static final String NMOS_LOW_SIDE_SWITCH = "NMOS_LOW_SIDE_SWITCH";
    static final String SENSOR_CONTROL = "SENSOR_CONTROL";
    static final String TIMER_555 = Timer555Generator.FAMILY_ID;
    static final String LEVEL_MONITOR = LevelMonitorGenerator.FAMILY_ID;
    static final String DOOR_INTERLOCK = InterlockGenerator.FAMILY_ID;
    static final String PUSH_TOGGLE = ToggleLightGenerator.FAMILY_ID;
    static final String PUSH_COUNTER = ButtonCounterGenerator.FAMILY_ID;
    static final String SEGMENT_DISPLAY = SegmentDisplayGenerator.FAMILY_ID;
    static final String LAMP_DRIVER = LampDriverGenerator.FAMILY_ID;
    static final String SUPPLY_WARNING = SupplyWarningGenerator.FAMILY_ID;
    static final String BATTERY_CHECK = BatteryCheckGenerator.FAMILY_ID;
    static final String SIGNAL_SELECTOR = SignalSelectorGenerator.FAMILY_ID;
    static final String FAN_CONTROLLER = FanControllerGenerator.FAMILY_ID;
    static final String SIGNAL_AMP = SignalAmpGenerator.FAMILY_ID;
    static final String AC_LAMP = AcLampGenerator.FAMILY_ID;
    static final String JK_CONTROL = JkSelectorGenerator.FAMILY_ID;
    static final String SHIFT_LIGHT = ShiftLightGenerator.FAMILY_ID;
    static final String ALARM_LATCH = AlarmLatchGenerator.FAMILY_ID;
    static final String MOTOR_REVERSING = RelayReversingGenerator.FAMILY_ID;
    static final String MOTOR_DRIVER = MotorDriverGenerator.FAMILY_ID;
    static final String WARM_RAIL = WarmRailGenerator.FAMILY_ID;
    static final String TWIN_LAMP = TwinLampGenerator.FAMILY_ID;
    static final String TIMED_LAMP = TimedLampGenerator.FAMILY_ID;
    private QuickPlayFamilyRegistry() { }

    static Vector<String> getNormalPlayerFamilyIds() {
        Vector<String> result = new Vector<String>();
        result.add(LED_INDICATOR);
        result.add(DIODE_PROTECTED_INDICATOR);
        result.add(PARALLEL_DUAL_INDICATOR);
        result.add(RC_DELAY);
        result.add(TIMER_555);
        result.add(LEVEL_MONITOR);
        result.add(DOOR_INTERLOCK);
        result.add(PUSH_TOGGLE);
        result.add(PUSH_COUNTER);
        result.add(SEGMENT_DISPLAY);
        result.add(LAMP_DRIVER);
        result.add(SUPPLY_WARNING);
        result.add(BATTERY_CHECK);
        result.add(SIGNAL_SELECTOR);
        result.add(MOTOR_DRIVER);
        result.add(MOTOR_REVERSING);
        result.add(ALARM_LATCH);
        result.add(SHIFT_LIGHT);
        result.add(JK_CONTROL);
        result.add(AC_LAMP);
        result.add(SIGNAL_AMP);
        result.add(FAN_CONTROLLER);
        result.add(NPN_LOW_SIDE_SWITCH);
        result.add(NMOS_LOW_SIDE_SWITCH);
        result.add(RELAY_OUTPUT);
        result.add(INTERMITTENT_RELAY);
        result.add(WARM_RAIL);
        result.add(TWIN_LAMP);
        result.add(TIMED_LAMP);
        result.add(SENSOR_CONTROL);
        result.add(Rb15Plan.FAMILY_ID);
        result.add(LED_TRACE_REPAIR);
        return result;
    }

    static boolean isNormalPlayerEligible(String familyId) {
        return Rb15Plan.FAMILY_ID.equals(familyId) || SENSOR_CONTROL.equals(familyId) ||
            INTERMITTENT_RELAY.equals(familyId) || WARM_RAIL.equals(familyId) ||
            TWIN_LAMP.equals(familyId) || TIMED_LAMP.equals(familyId) ||
            RELAY_OUTPUT.equals(familyId) || LED_INDICATOR.equals(familyId) ||
            LED_TRACE_REPAIR.equals(familyId) ||
            DIODE_PROTECTED_INDICATOR.equals(familyId) ||
            PARALLEL_DUAL_INDICATOR.equals(familyId) || RC_DELAY.equals(familyId) ||
            TIMER_555.equals(familyId) || LEVEL_MONITOR.equals(familyId) ||
            DOOR_INTERLOCK.equals(familyId) || PUSH_TOGGLE.equals(familyId) ||
            PUSH_COUNTER.equals(familyId) || SEGMENT_DISPLAY.equals(familyId) ||
            LAMP_DRIVER.equals(familyId) || SUPPLY_WARNING.equals(familyId) ||
            BATTERY_CHECK.equals(familyId) || SIGNAL_SELECTOR.equals(familyId) || FAN_CONTROLLER.equals(familyId) || SIGNAL_AMP.equals(familyId) || AC_LAMP.equals(familyId) || JK_CONTROL.equals(familyId) || SHIFT_LIGHT.equals(familyId) || ALARM_LATCH.equals(familyId) || MOTOR_REVERSING.equals(familyId) || MOTOR_DRIVER.equals(familyId) ||
            NPN_LOW_SIDE_SWITCH.equals(familyId) || NMOS_LOW_SIDE_SWITCH.equals(familyId);
    }

    static GeneratedBoardInstance generate(String familyId, long seed) {
        if (Rb15Plan.FAMILY_ID.equals(familyId)) return new RelayOutputGenerator().generateResolved(seed,null,Rb15Plan.resolve(seed));
        if (RELAY_OUTPUT.equals(familyId)) return new RelayOutputGenerator().generate(seed);
        if (INTERMITTENT_RELAY.equals(familyId))
            return new RelayOutputGenerator().generateIntermittent(seed, null);
        if (WARM_RAIL.equals(familyId))
            return new WarmRailGenerator().generate(seed);
        if (TIMED_LAMP.equals(familyId))
            return new TimedLampGenerator().generate(seed);
        if (TWIN_LAMP.equals(familyId))
            return new TwinLampGenerator().generate(seed);
        if (LED_INDICATOR.equals(familyId))
            return new LedIndicatorGenerator().generate(seed);
        if (LED_TRACE_REPAIR.equals(familyId))
            return new LedIndicatorGenerator().generateTraceRepair(seed);
        if (DIODE_PROTECTED_INDICATOR.equals(familyId))
            return new DiodeProtectedIndicatorGenerator().generate(seed);
        if (PARALLEL_DUAL_INDICATOR.equals(familyId))
            return new ParallelDualIndicatorGenerator().generate(seed);
        if (RC_DELAY.equals(familyId))
            return new RcDelayGenerator().generate(seed);
        if (TIMER_555.equals(familyId))
            return new Timer555Generator().generate(seed);
        if (LEVEL_MONITOR.equals(familyId))
            return new LevelMonitorGenerator().generate(seed);
        if (DOOR_INTERLOCK.equals(familyId))
            return new InterlockGenerator().generate(seed);
        if (PUSH_TOGGLE.equals(familyId))
            return new ToggleLightGenerator().generate(seed);
        if (PUSH_COUNTER.equals(familyId))
            return new ButtonCounterGenerator().generate(seed);
        if (SEGMENT_DISPLAY.equals(familyId))
            return new SegmentDisplayGenerator().generate(seed);
        if (LAMP_DRIVER.equals(familyId))
            return new LampDriverGenerator().generate(seed);
        if (SUPPLY_WARNING.equals(familyId))
            return new SupplyWarningGenerator().generate(seed);
        if (BATTERY_CHECK.equals(familyId))
            return new BatteryCheckGenerator().generate(seed);
        if (MOTOR_DRIVER.equals(familyId))
            return new MotorDriverGenerator().generate(seed);
        if (MOTOR_REVERSING.equals(familyId))
            return new RelayReversingGenerator().generate(seed);
        if (ALARM_LATCH.equals(familyId))
            return new AlarmLatchGenerator().generate(seed);
        if (SHIFT_LIGHT.equals(familyId))
            return new ShiftLightGenerator().generate(seed);
        if (JK_CONTROL.equals(familyId))
            return new JkSelectorGenerator().generate(seed);
        if (AC_LAMP.equals(familyId))
            return new AcLampGenerator().generate(seed);
        if (SIGNAL_AMP.equals(familyId))
            return new SignalAmpGenerator().generate(seed);
        if (FAN_CONTROLLER.equals(familyId))
            return new FanControllerGenerator().generate(seed);
        if (SIGNAL_SELECTOR.equals(familyId))
            return new SignalSelectorGenerator().generate(seed);
        if (NPN_LOW_SIDE_SWITCH.equals(familyId))
            return new NpnLowSideSwitchGenerator().generate(seed);
        if (NMOS_LOW_SIDE_SWITCH.equals(familyId))
            return new NmosLowSideSwitchGenerator().generate(seed);
        if (SENSOR_CONTROL.equals(familyId))
            return new SensorControlGenerator().generate(seed);
        throw new IllegalArgumentException("Quick Play family is not normal-player eligible: " +
            familyId);
    }

    /** Preserve full signed-long entropy; admission, not a whitelist, selects a playable board. */
    static long selectNormalPlayerSeed(String familyId, long selectionValue) {
        if (!isNormalPlayerEligible(familyId))
            throw new IllegalArgumentException("Unknown normal-player family: " + familyId);
        return selectionValue;
    }
}
