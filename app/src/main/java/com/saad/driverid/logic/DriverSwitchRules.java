package com.saad.driverid.logic;

/**
 * The safety rule, in plain Java (no Android code), so it is easy to test.
 */
public final class DriverSwitchRules {

    private DriverSwitchRules() {
        // Only static methods: no instances.
    }

    /** The driver can only be changed when the car is stopped (0 km/h). */
    public static boolean canSwitchDriver(float speedKmh) {
        return speedKmh <= 0f;
    }
}
