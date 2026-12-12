package com.saad.driverid;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.saad.driverid.ui.DriverViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class DriverViewModelTest {

    // Makes LiveData update immediately in tests (there is no Android main thread here).
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private FakeSpeedSource fakeSpeedSource;
    private DriverViewModel viewModel;

    @Before
    public void setUp() {
        fakeSpeedSource = new FakeSpeedSource();
        viewModel = new DriverViewModel(fakeSpeedSource);
        viewModel.startSpeedUpdates();
    }

    @Test
    public void blocksSwitching_whenCarIsMoving() {
        fakeSpeedSource.emitSpeed(50f);

        assertFalse(viewModel.getCanSwitchDriver().getValue());
        assertEquals(DriverViewModel.MESSAGE_STOP_THE_CAR, viewModel.getMessage().getValue());
        assertEquals(50f, viewModel.getSpeedKmh().getValue(), 0.01f);
    }

    @Test
    public void allowsSwitching_whenSpeedReturnsToZero() {
        fakeSpeedSource.emitSpeed(50f);
        fakeSpeedSource.emitSpeed(0f);

        assertTrue(viewModel.getCanSwitchDriver().getValue());
        assertNull(viewModel.getMessage().getValue());
    }

    @Test
    public void blocksSwitching_whenSpeedIsUnknown() {
        fakeSpeedSource.emitError("Speed unavailable");

        assertFalse(viewModel.getCanSwitchDriver().getValue());
        assertNull(viewModel.getSpeedKmh().getValue());
        assertEquals("Speed unavailable", viewModel.getMessage().getValue());
    }

    @Test
    public void blocksSwitching_beforeFirstSpeedArrives() {
        assertFalse(viewModel.getCanSwitchDriver().getValue());
        assertEquals(DriverViewModel.MESSAGE_WAITING, viewModel.getMessage().getValue());
    }
}
