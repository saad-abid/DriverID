package com.saad.driverid;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.saad.driverid.data.DriverRepository;
import com.saad.driverid.model.DriverProfile;
import com.saad.driverid.model.Profiles;

/**
 * First screen: "Who is driving?" with one large button per driver.
 * If a driver was remembered from last time, it skips straight to their home screen.
 */
public class SelectDriverActivity extends AppCompatActivity {

    /** Set to true in the Intent when the user tapped "Change driver": always show the list. */
    public static final String EXTRA_CHOOSE_DRIVER = "choose_driver";

    private DriverRepository driverRepository;

    // onCreate() is called by Android when the screen is created.
    // It is the Activity's "main": we set up the screen here.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        driverRepository = new DriverRepository(this);

        // App start (not "Change driver"): reopen the remembered driver, if there is one.
        boolean userWantsToChoose = getIntent().getBooleanExtra(EXTRA_CHOOSE_DRIVER, false);
        if (!userWantsToChoose) {
            DriverProfile lastDriver = Profiles.findById(driverRepository.getLastDriverId());
            if (lastDriver != null) {
                openDriverHome(lastDriver);
                return;
            }
        }

        // Show the layout described in res/layout/activity_select_driver.xml
        setContentView(R.layout.activity_select_driver);

        // The empty row from the layout; we fill it with one button per driver.
        LinearLayout driverButtons = findViewById(R.id.driver_buttons);
        for (DriverProfile profile : Profiles.ALL) {
            driverButtons.addView(createDriverButton(profile));
        }
    }

    /** A big button in the driver's colour. Big = easy to tap in a car. */
    private MaterialButton createDriverButton(DriverProfile profile) {
        MaterialButton button = new MaterialButton(this);
        button.setText(profile.getName());
        button.setTextSize(32);
        button.setAllCaps(false);   // show the name as written, not in CAPITALS
        button.setSingleLine(true);
        button.setBackgroundTintList(ColorStateList.valueOf(profile.getThemeColor()));

        // Each button takes an equal share of the width (weight 1) and is 200dp high.
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dpToPx(200), 1f);
        params.setMargins(dpToPx(16), 0, dpToPx(16), 0);
        button.setLayoutParams(params);

        button.setOnClickListener(view -> {
            driverRepository.saveLastDriverId(profile.getId());
            openDriverHome(profile);
        });
        return button;
    }

    /**
     * An Intent is a message to Android: "open this screen".
     * We attach the driver id as an "extra" so the next screen knows who was chosen.
     */
    private void openDriverHome(DriverProfile profile) {
        Intent intent = new Intent(this, DriverHomeActivity.class);
        intent.putExtra(DriverHomeActivity.EXTRA_DRIVER_ID, profile.getId());
        startActivity(intent);
        // Close this screen, so "Back" from the home screen leaves the app
        // instead of returning to the driver list.
        finish();
    }

    /** Android sizes are in dp (same physical size on every screen); code needs pixels. */
    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
