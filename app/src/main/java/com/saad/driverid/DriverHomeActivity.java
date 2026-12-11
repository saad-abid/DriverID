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
import com.saad.driverid.model.DriverProfile;
import com.saad.driverid.model.Profiles;

/**
 * Home screen of the selected driver: welcome message, theme colour, favourite radio,
 * and the car speed (after the driver allows the CAR_SPEED permission).
 */
public class DriverHomeActivity extends AppCompatActivity {

    /** Key of the driver id inside the Intent that opens this screen. */
    public static final String EXTRA_DRIVER_ID = "driver_id";

    private TextView speedText;

    // Shows Android's permission popup and gives us the answer (true = allowed).
    // It must be created when the Activity is created, so it is a field.
    private final ActivityResultLauncher<String> speedPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    onSpeedPermissionGranted();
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

        MaterialButton changeDriverButton = findViewById(R.id.change_driver_button);
        changeDriverButton.setBackgroundTintList(ColorStateList.valueOf(driver.getThemeColor()));
        changeDriverButton.setOnClickListener(view -> openDriverList());

        askForSpeedPermission();
    }

    /**
     * CAR_SPEED is a "dangerous" permission: the user must accept it at runtime.
     * If it was already accepted before, we do not show the popup again.
     */
    private void askForSpeedPermission() {
        boolean alreadyGranted = ContextCompat.checkSelfPermission(this, Car.PERMISSION_SPEED)
                == PackageManager.PERMISSION_GRANTED;
        if (alreadyGranted) {
            onSpeedPermissionGranted();
        } else {
            speedPermissionLauncher.launch(Car.PERMISSION_SPEED);
        }
    }

    private void onSpeedPermissionGranted() {
        // Next step: start reading the real speed from the car here.
        speedText.setText(R.string.speed_waiting);
    }

    /** Opens "Who is driving?" and tells it to show the list (not the remembered driver). */
    private void openDriverList() {
        Intent intent = new Intent(this, SelectDriverActivity.class);
        intent.putExtra(SelectDriverActivity.EXTRA_CHOOSE_DRIVER, true);
        startActivity(intent);
        finish(); // close this screen: only one of our screens is open at a time
    }
}
