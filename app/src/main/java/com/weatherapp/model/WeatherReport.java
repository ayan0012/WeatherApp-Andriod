package com.weatherapp.model;

import java.util.List;

/** Everything the view needs: where, current conditions, and the daily forecast. */
public final class WeatherReport {

    private final Location location;
    private final CurrentWeather current;
    private final List<DailyForecast> forecast;

    public WeatherReport(Location location,
                         CurrentWeather current,
                         List<DailyForecast> forecast) {
        this.location = location;
        this.current = current;
        this.forecast = forecast;
    }

    public Location location() {
        return location;
    }

    public CurrentWeather current() {
        return current;
    }

    public List<DailyForecast> forecast() {
        return forecast;
    }
}
