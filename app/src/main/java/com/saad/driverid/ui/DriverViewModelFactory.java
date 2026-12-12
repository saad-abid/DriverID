package com.saad.driverid.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.saad.driverid.data.SpeedSource;

/**
 * Android creates ViewModels for us, but by default only with an empty constructor.
 * This factory tells Android how to build a DriverViewModel with its SpeedSource.
 */
public class DriverViewModelFactory implements ViewModelProvider.Factory {

    private final SpeedSource speedSource;

    public DriverViewModelFactory(SpeedSource speedSource) {
        this.speedSource = speedSource;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new DriverViewModel(speedSource);
    }
}
