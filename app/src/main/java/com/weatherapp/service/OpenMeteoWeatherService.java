package com.weatherapp.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.weatherapp.model.CurrentWeather;
import com.weatherapp.model.DailyForecast;
import com.weatherapp.model.Location;
import com.weatherapp.model.WeatherReport;
import com.weatherapp.util.WeatherCodeMapper;

/**
 * Open-Meteo backend.
 *
 * <p>This is the Android port of the desktop service: it uses
 * {@link HttpURLConnection} instead of {@code java.net.http.HttpClient}, which
 * is not part of the Android platform.</p>
 */
public class OpenMeteoWeatherService implements WeatherService {

    private static final String GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search";
    private static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast";
    private static final int FORECAST_DAYS = 5;
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 15_000;

    @Override
    public WeatherReport getWeather(String cityName) throws WeatherException {
        if (cityName == null || cityName.isBlank()) {
            throw new WeatherException("Please type a city name first.");
        }
        Location location = findLocation(cityName.trim());
        return fetchWeather(location);
    }

    // ---------- Step 1: find the city ----------
    private Location findLocation(String cityName) throws WeatherException {
        String url = GEOCODING_URL
                + "?name=" + URLEncoder.encode(cityName, StandardCharsets.UTF_8)
                + "&count=1&language=en&format=json";

        JsonObject root = getJson(url);
        if (!root.has("results") || root.getAsJsonArray("results").isEmpty()) {
            throw new WeatherException("City not found: \"" + cityName + "\". Check the spelling.");
        }
        try {
            JsonObject first = root.getAsJsonArray("results").get(0).getAsJsonObject();
            String country = first.has("country") ? first.get("country").getAsString() : "";
            return new Location(
                    first.get("name").getAsString(),
                    country,
                    first.get("latitude").getAsDouble(),
                    first.get("longitude").getAsDouble());
        } catch (RuntimeException e) {
            throw new WeatherException("Could not read the location data.", e);
        }
    }

    // ---------- Step 2: get the weather ----------
    private WeatherReport fetchWeather(Location location) throws WeatherException {
        String url = FORECAST_URL
                + "?latitude=" + location.latitude()
                + "&longitude=" + location.longitude()
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                + "&timezone=auto"
                + "&forecast_days=" + FORECAST_DAYS;

        JsonObject root = getJson(url);
        try {
            // Current weather
            JsonObject cur = root.getAsJsonObject("current");
            int curCode = cur.get("weather_code").getAsInt();
            CurrentWeather current = new CurrentWeather(
                    cur.get("temperature_2m").getAsDouble(),
                    cur.get("apparent_temperature").getAsDouble(),
                    cur.get("relative_humidity_2m").getAsInt(),
                    cur.get("wind_speed_10m").getAsDouble(),
                    curCode,
                    WeatherCodeMapper.describe(curCode));

            // Daily forecast (the API sends parallel arrays: index 0 = day 1, etc.)
            JsonObject daily = root.getAsJsonObject("daily");
            JsonArray dates = daily.getAsJsonArray("time");
            JsonArray maxes = daily.getAsJsonArray("temperature_2m_max");
            JsonArray mins = daily.getAsJsonArray("temperature_2m_min");
            JsonArray codes = daily.getAsJsonArray("weather_code");

            List<DailyForecast> forecast = new ArrayList<>();
            for (int i = 0; i < dates.size(); i++) {
                int code = codes.get(i).getAsInt();
                forecast.add(new DailyForecast(
                        LocalDate.parse(dates.get(i).getAsString()),
                        maxes.get(i).getAsDouble(),
                        mins.get(i).getAsDouble(),
                        code,
                        WeatherCodeMapper.describe(code)));
            }
            return new WeatherReport(location, current, forecast);
        } catch (RuntimeException e) {
            throw new WeatherException("The weather server sent data in an unexpected format.", e);
        }
    }

    // ---------- Shared HTTP helper ----------
    private JsonObject getJson(String url) throws WeatherException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            String body = readBody(stream);

            if (status != 200) {
                throw new WeatherException("Weather server error (HTTP " + status + ").");
            }
            return JsonParser.parseString(body).getAsJsonObject();
        } catch (IOException e) {
            throw new WeatherException("Network problem. Check your internet connection.", e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String readBody(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            char[] buffer = new char[4096];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                builder.append(buffer, 0, read);
            }
        }
        return builder.toString();
    }
}
