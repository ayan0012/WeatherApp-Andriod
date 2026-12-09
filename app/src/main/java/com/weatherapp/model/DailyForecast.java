package com.weatherapp.model;

import java.time.LocalDate;

/** One day of the forecast. */
public final class DailyForecast {

    private final LocalDate date;
    private final double maxTempC;
    private final double minTempC;
    private final int weatherCode;
    private final String description;

    public DailyForecast(LocalDate date,
                         double maxTempC,
                         double minTempC,
                         int weatherCode,
                         String description) {
        this.date = date;
        this.maxTempC = maxTempC;
        this.minTempC = minTempC;
        this.weatherCode = weatherCode;
        this.description = description;
    }

    public LocalDate date() {
        return date;
    }

    public double maxTempC() {
        return maxTempC;
    }

    public double minTempC() {
        return minTempC;
    }

    public int weatherCode() {
        return weatherCode;
    }

    public String description() {
        return description;
    }
}
