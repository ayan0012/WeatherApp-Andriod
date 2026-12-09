package com.weatherapp.model;

/** Current conditions for the selected location. */
public final class CurrentWeather {

    private final double temperatureC;
    private final double feelsLikeC;
    private final int humidityPercent;
    private final double windSpeedKmh;
    private final int weatherCode;
    private final String description;

    public CurrentWeather(double temperatureC,
                          double feelsLikeC,
                          int humidityPercent,
                          double windSpeedKmh,
                          int weatherCode,
                          String description) {
        this.temperatureC = temperatureC;
        this.feelsLikeC = feelsLikeC;
        this.humidityPercent = humidityPercent;
        this.windSpeedKmh = windSpeedKmh;
        this.weatherCode = weatherCode;
        this.description = description;
    }

    public double temperatureC() {
        return temperatureC;
    }

    public double feelsLikeC() {
        return feelsLikeC;
    }

    public int humidityPercent() {
        return humidityPercent;
    }

    public double windSpeedKmh() {
        return windSpeedKmh;
    }

    public int weatherCode() {
        return weatherCode;
    }

    public String description() {
        return description;
    }
}
