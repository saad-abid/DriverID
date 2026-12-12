package com.saad.driverid;

import com.saad.driverid.data.SpeedListener;
import com.saad.driverid.data.SpeedSource;

/**
 * A pretend car for tests: the test decides which speed is "measured".
 */
public class FakeSpeedSource implements SpeedSource {

    private SpeedListener listener;

    @Override
    public void start(SpeedListener listener) {
        this.listener = listener;
    }

    @Override
    public void stop() {
        listener = null;
    }

    /** Simulates the car reporting a new speed. */
    public void emitSpeed(float speedKmh) {
        listener.onSpeedChanged(speedKmh);
    }

    /** Simulates the car failing to give the speed. */
    public void emitError(String message) {
        listener.onSpeedError(message);
    }
}
