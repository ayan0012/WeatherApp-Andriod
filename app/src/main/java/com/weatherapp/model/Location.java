package com.weatherapp.model;

/** A resolved place returned by the geocoding API. */
public final class Location {

    private final String name;
    private final String country;
    private final double latitude;
    private final double longitude;

    public Location(String name, String country, double latitude, double longitude) {
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String name() {
        return name;
    }

    public String country() {
        return country;
    }

    public double latitude() {
        return latitude;
    }

    public double longitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return country == null || country.isBlank() ? name : name + ", " + country;
    }
}
