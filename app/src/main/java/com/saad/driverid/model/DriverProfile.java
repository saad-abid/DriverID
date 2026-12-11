package com.saad.driverid.model;

/**
 * One driver and their personal settings.
 * Immutable: all fields are final and set once in the constructor.
 */
public class DriverProfile {

    private final String id;
    private final String name;
    private final int themeColor;      // colour as ARGB int, e.g. 0xFF1E88E5
    private final String favouriteRadio;

    public DriverProfile(String id, String name, int themeColor, String favouriteRadio) {
        this.id = id;
        this.name = name;
        this.themeColor = themeColor;
        this.favouriteRadio = favouriteRadio;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getThemeColor() {
        return themeColor;
    }

    public String getFavouriteRadio() {
        return favouriteRadio;
    }

    /** The message shown on the home screen, e.g. "Bonjour Saad". */
    public String getWelcomeMessage() {
        return "Bonjour " + name;
    }
}
