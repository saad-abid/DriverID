package com.saad.driverid;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.saad.driverid.logic.DriverSwitchRules;

import org.junit.Test;

public class DriverSwitchRulesTest {

    @Test
    public void canSwitchDriver_whenStopped() {
        assertTrue(DriverSwitchRules.canSwitchDriver(0f));
    }

    @Test
    public void cannotSwitchDriver_whenMoving() {
        assertFalse(DriverSwitchRules.canSwitchDriver(0.5f));
        assertFalse(DriverSwitchRules.canSwitchDriver(50f));
    }
}
