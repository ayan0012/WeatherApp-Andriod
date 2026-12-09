package com.weatherapp.service;

import com.weatherapp.model.WeatherReport;

/** What the UI needs from the backend. Any provider can implement this. */
public interface WeatherService {
    WeatherReport getWeather(String cityName) throws WeatherException;
}
