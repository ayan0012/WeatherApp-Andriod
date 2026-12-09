package com.weatherapp.service;

/** One friendly exception type so the UI only handles one thing. */
public class WeatherException extends Exception {

    public WeatherException(String message) {
        super(message);
    }

    public WeatherException(String message, Throwable cause) {
        super(message, cause);
    }
}
