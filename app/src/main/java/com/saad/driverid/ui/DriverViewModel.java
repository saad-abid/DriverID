package com.saad.driverid.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.saad.driverid.data.SpeedListener;
import com.saad.driverid.data.SpeedSource;
import com.saad.driverid.logic.DriverSwitchRules;

/**
 * Holds the state of the driver home screen: speed, "can switch driver?", and a message.
 *
 * ViewModel: survives screen re-creation (e.g. rotation), and keeps logic out of the Activity.
 * LiveData:  a value the screen can "observe"; the screen is told each time it changes.
 */
public class DriverViewModel extends ViewModel {

    public static final String MESSAGE_WAITING = "Waiting for the car speed…";
    public static final String MESSAGE_STOP_THE_CAR = "Stop the car to change driver";

    private final SpeedSource speedSource;

    // "Mutable" versions are private: only the ViewModel can change the values.
    private final MutableLiveData<Float> speedKmh = new MutableLiveData<>(null); // null = unknown
    private final MutableLiveData<Boolean> canSwitchDriver = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>(MESSAGE_WAITING);

    public DriverViewModel(SpeedSource speedSource) {
        this.speedSource = speedSource;
    }

    // The screen only gets read-only LiveData.
    public LiveData<Float> getSpeedKmh() {
        return speedKmh;
    }

    public LiveData<Boolean> getCanSwitchDriver() {
        return canSwitchDriver;
    }

    /** The message to show, or null when there is nothing to say. */
    public LiveData<String> getMessage() {
        return message;
    }

    public void startSpeedUpdates() {
        speedSource.start(new SpeedListener() {
            // postValue() (not setValue()) because the car may call us from a background
            // thread; LiveData then delivers the value to the screen on the main thread.
            @Override
            public void onSpeedChanged(float newSpeedKmh) {
                boolean canSwitch = DriverSwitchRules.canSwitchDriver(newSpeedKmh);
                speedKmh.postValue(newSpeedKmh);
                canSwitchDriver.postValue(canSwitch);
                message.postValue(canSwitch ? null : MESSAGE_STOP_THE_CAR);
            }

            @Override
            public void onSpeedError(String errorMessage) {
                onSpeedUnavailable(errorMessage);
            }
        });
    }

    public void stopSpeedUpdates() {
        speedSource.stop();
    }

    /**
     * Speed unknown (permission denied, car error...): we cannot prove the car is stopped,
     * so for safety we do not allow changing the driver.
     */
    public void onSpeedUnavailable(String reason) {
        speedKmh.postValue(null);
        canSwitchDriver.postValue(false);
        message.postValue(reason);
    }

    // Called by Android when the ViewModel is destroyed for good: release the car connection.
    @Override
    protected void onCleared() {
        speedSource.stop();
    }
}
