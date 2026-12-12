package com.saad.driverid;

import android.car.Car;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.saad.driverid.data.CarSpeedSource;
import com.saad.driverid.data.SpeedListener;
import com.saad.driverid.data.SpeedSource;
import com.saad.driverid.model.DriverProfile;
import com.saad.driverid.model.Profiles;

/**
 * Home screen of the selected driver: welcome message, theme colour, favourite radio,
 * and the live car speed (after the driver allows the CAR_SPEED permission).
 */
public class DriverHomeActivity extends AppCompatActivity {

    /** Key of the driver id inside the Intent that opens this screen. */
    public static final String EXTRA_DRIVER_ID = "driver_id";

    private TextView speedText;
    private SpeedSource speedSource;

    // Shows Android's permission popup and gives us the answer (true = allowed).
    // It must be created when the Activity is created, so it is a field.
    private final ActivityResultLauncher<String> speedPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    startSpeedUpdates();
                } else {
                    speedText.setText(R.string.speed_permission_denied);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_home);

        // getIntent() is the Intent that opened this screen; read the driver id from it.
        String driverId = getIntent().getStringExtra(EXTRA_DRIVER_ID);
        DriverProfile driver = Profiles.findById(driverId);
        if (driver == null) {
            // Unknown driver: close this screen and go back to the driver list.
            finish();
            return;
        }

        TextView welcomeText = findViewById(R.id.welcome_text);
        welcomeText.setText(driver.getWelcomeMessage());
        welcomeText.setBackgroundColor(driver.getThemeColor());

        TextView radioText = findViewById(R.id.radio_text);
        radioText.setText(getString(R.string.favourite_radio, driver.getFavouriteRadio()));

        speedText = findViewById(R.id.speed_text);
        speedSource = new CarSpeedSource(this);

        MaterialButton changeDriverButton = findViewById(R.id.change_driver_button);
        changeDriverButton.setBackgroundTintList(ColorStateList.valueOf(driver.getThemeColor()));
        changeDriverButton.setOnClickListener(view -> openDriverList());

        // CAR_SPEED is a "dangerous" permission: the user must accept it at runtime.
        if (!hasSpeedPermission()) {
            speedPermissionLauncher.launch(Car.PERMISSION_SPEED);
        }
    }

    // Lifecycle: onStart() = the screen becomes visible, onStop() = it is hidden.
    // We only listen to the car while the screen is visible.
    @Override
    protected void onStart() {
        super.onStart();
        if (hasSpeedPermission()) {
            startSpeedUpdates();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        speedSource.stop();
    }

    private boolean hasSpeedPermission() {
        return ContextCompat.checkSelfPermission(this, Car.PERMISSION_SPEED)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void startSpeedUpdates() {
        speedText.setText(R.string.speed_waiting);
        speedSource.start(new SpeedListener() {
            // runOnUiThread: screen views may only be changed from the main (UI) thread,
            // and we do not control which thread the car uses for its callbacks.
            @Override
            public void onSpeedChanged(float speedKmh) {
                runOnUiThread(() ->
                        speedText.setText(getString(R.string.speed_kmh, Math.round(speedKmh))));
            }

            @Override
            public void onSpeedError(String message) {
                runOnUiThread(() -> speedText.setText(message));
            }
        });
    }

    /** Opens "Who is driving?" and tells it to show the list (not the remembered driver). */
    private void openDriverList() {
        Intent intent = new Intent(this, SelectDriverActivity.class);
        intent.putExtra(SelectDriverActivity.EXTRA_CHOOSE_DRIVER, true);
        startActivity(intent);
        finish(); // close this screen: only one of our screens is open at a time
    }
}
