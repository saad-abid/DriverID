package com.saad.driverid;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * First screen of the app. For now it only shows "Hello DriverID".
 * Later it will ask "Who is driving?" and list the driver profiles.
 */
public class SelectDriverActivity extends AppCompatActivity {

    // onCreate() is called by Android when the screen is created.
    // It is the Activity's "main": we set up the screen here.
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Show the layout described in res/layout/activity_select_driver.xml
        setContentView(R.layout.activity_select_driver);
    }
}
