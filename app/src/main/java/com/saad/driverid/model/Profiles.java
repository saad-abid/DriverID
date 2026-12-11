package com.saad.driverid.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The hard-coded demo drivers. In a real car they would come from the
 * car's user accounts or from the cloud.
 */
public final class Profiles {

    public static final List<DriverProfile> ALL = Collections.unmodifiableList(Arrays.asList(
            new DriverProfile("saad", "Saad", 0xFF1E88E5, "France Inter"),   // blue
            new DriverProfile("waseem", "waseem", 0xFF43A047, "FIP"),            // green
            new DriverProfile("fahd", "fahd", 0xFFFB8C00, "NRJ")           // orange
    ));

    private Profiles() {
        // Only static members: no instances.
    }

    /** Returns the driver with this id, or null if there is none. */
    public static DriverProfile findById(String id) {
        for (DriverProfile profile : ALL) {
            if (profile.getId().equals(id)) {
                return profile;
            }
        }
        return null;
    }
}
