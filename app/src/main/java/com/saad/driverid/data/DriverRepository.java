package com.saad.driverid.data;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers the last selected driver, even after the app is closed.
 *
 * SharedPreferences is a small key-value file that Android keeps for our app
 * (like a tiny Map of String to String, saved on disk).
 */
public class DriverRepository {

    private static final String PREFS_NAME = "driver_prefs";
    private static final String KEY_LAST_DRIVER_ID = "last_driver_id";

    private final SharedPreferences prefs;

    public DriverRepository(Context context) {
        // MODE_PRIVATE: only our app can read this file.
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveLastDriverId(String driverId) {
        // apply() writes to disk in the background, so the screen does not freeze.
        prefs.edit().putString(KEY_LAST_DRIVER_ID, driverId).apply();
    }

    /** Returns the saved driver id, or null if no driver was ever selected. */
    public String getLastDriverId() {
        return prefs.getString(KEY_LAST_DRIVER_ID, null);
    }
}
