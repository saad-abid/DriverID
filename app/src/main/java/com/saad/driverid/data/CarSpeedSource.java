package com.saad.driverid.data;

import android.car.Car;
import android.car.VehiclePropertyIds;
import android.car.hardware.CarPropertyValue;
import android.car.hardware.property.CarPropertyManager;
import android.content.Context;

/**
 * Reads the real vehicle speed through the Android Automotive car API.
 *
 * Car                = our connection to the car service (the part of Android that talks to the vehicle).
 * CarPropertyManager = reads "vehicle properties": speed, gear, fuel level, ...
 * PERF_VEHICLE_SPEED = the speed property, in metres per second.
 */
public class CarSpeedSource implements SpeedSource {

    private static final float MS_TO_KMH = 3.6f; // 1 m/s = 3.6 km/h

    private final Context context;
    private Car car;
    private CarPropertyManager propertyManager;
    private CarPropertyManager.CarPropertyEventCallback callback;

    public CarSpeedSource(Context context) {
        // Application context: lives as long as the app, so we never keep a closed screen in memory.
        this.context = context.getApplicationContext();
    }

    @Override
    public void start(SpeedListener listener) {
        if (car != null) {
            return; // already running
        }

        // 1. Connect to the car service. Returns null if this device has no car service.
        car = Car.createCar(context);
        if (car == null) {
            listener.onSpeedError("Speed unavailable: no car service");
            return;
        }

        // 2. Get the manager that reads vehicle properties.
        propertyManager = (CarPropertyManager) car.getCarManager(Car.PROPERTY_SERVICE);
        if (propertyManager == null
                || propertyManager.getCarPropertyConfig(VehiclePropertyIds.PERF_VEHICLE_SPEED) == null) {
            listener.onSpeedError("Speed unavailable on this car");
            stop();
            return;
        }

        // 3. The callback the car calls each time the speed changes.
        callback = new CarPropertyManager.CarPropertyEventCallback() {
            @Override
            public void onChangeEvent(CarPropertyValue value) {
                if (value.getStatus() != CarPropertyValue.STATUS_AVAILABLE) {
                    listener.onSpeedError("Speed unavailable right now");
                    return;
                }
                float speedMs = (Float) value.getValue();
                // The speed is negative when reversing; we show it as positive.
                listener.onSpeedChanged(Math.abs(speedMs) * MS_TO_KMH);
            }

            @Override
            public void onErrorEvent(int propertyId, int areaId) {
                listener.onSpeedError("Speed unavailable: error from the car");
            }
        };

        // 4. Subscribe. SENSOR_RATE_UI = a few updates per second, enough for a screen.
        // (registerCallback is deprecated from Android 15, but our car runs Android 14,
        //  where its replacement does not exist yet.)
        boolean registered = propertyManager.registerCallback(
                callback, VehiclePropertyIds.PERF_VEHICLE_SPEED, CarPropertyManager.SENSOR_RATE_UI);
        if (!registered) {
            listener.onSpeedError("Speed unavailable: permission missing?");
            stop();
        }
    }

    @Override
    public void stop() {
        // Always clean up: unsubscribe, then disconnect from the car service.
        if (propertyManager != null && callback != null) {
            propertyManager.unregisterCallback(callback);
        }
        if (car != null) {
            car.disconnect();
        }
        callback = null;
        propertyManager = null;
        car = null;
    }
}
