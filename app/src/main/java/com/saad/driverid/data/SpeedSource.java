package com.saad.driverid.data;

/**
 * Anything that can give us the vehicle speed.
 * The real one reads the car (CarSpeedSource); tests use a fake one,
 * so the logic can be tested without a car or an emulator.
 */
public interface SpeedSource {

    /** Start sending speed updates to the listener. */
    void start(SpeedListener listener);

    /** Stop sending updates and release resources. */
    void stop();
}
