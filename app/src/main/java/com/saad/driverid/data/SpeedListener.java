package com.saad.driverid.data;

/** Receives speed updates from a {@link SpeedSource}. */
public interface SpeedListener {

    /** Called each time the car reports a new speed, in km/h. */
    void onSpeedChanged(float speedKmh);

    /** Called when the speed cannot be read (no car service, property unavailable...). */
    void onSpeedError(String message);
}
