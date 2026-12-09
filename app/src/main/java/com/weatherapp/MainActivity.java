package com.weatherapp;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.weatherapp.model.CurrentWeather;
import com.weatherapp.model.DailyForecast;
import com.weatherapp.model.WeatherReport;
import com.weatherapp.service.OpenMeteoWeatherService;
import com.weatherapp.service.WeatherException;
import com.weatherapp.service.WeatherService;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Android replacement for {@code App + WeatherController}.
 *
 * <p>The desktop controller used JavaFX {@code Task}; here the network call
 * runs on a background executor and results are posted back to the UI thread.</p>
 */
public class MainActivity extends AppCompatActivity {

    private static final DateTimeFormatter DAY_FORMAT =
            DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH);

    private final WeatherService weatherService = new OpenMeteoWeatherService();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private TextInputEditText cityInput;
    private MaterialButton searchButton;
    private CircularProgressIndicator progress;
    private TextView statusText;
    private TextView locationText;
    private TextView temperatureText;
    private TextView descriptionText;
    private TextView feelsLikeText;
    private TextView humidityText;
    private TextView windText;
    private MaterialCardView currentCard;
    private MaterialCardView forecastCard;
    private LinearLayout forecastContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);
        applyWindowInsets();

        cityInput = findViewById(R.id.cityInput);
        searchButton = findViewById(R.id.searchButton);
        progress = findViewById(R.id.progress);
        statusText = findViewById(R.id.statusText);
        locationText = findViewById(R.id.locationText);
        temperatureText = findViewById(R.id.temperatureText);
        descriptionText = findViewById(R.id.descriptionText);
        feelsLikeText = findViewById(R.id.feelsLikeText);
        humidityText = findViewById(R.id.humidityText);
        windText = findViewById(R.id.windText);
        currentCard = findViewById(R.id.currentCard);
        forecastCard = findViewById(R.id.forecastCard);
        forecastContainer = findViewById(R.id.forecastContainer);

        searchButton.setOnClickListener(v -> onSearch());
        cityInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                onSearch();
                return true;
            }
            return false;
        });
    }

    private void onSearch() {
        if (executor.isShutdown()) {
            return;
        }
        String city = cityInput.getText() == null ? "" : cityInput.getText().toString();

        hideKeyboard();
        statusText.setVisibility(View.GONE);
        setLoading(true);

        executor.execute(() -> {
            try {
                WeatherReport report = weatherService.getWeather(city);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    showReport(report);
                    setLoading(false);
                });
            } catch (WeatherException e) {
                showError(e.getMessage());
            } catch (RuntimeException e) {
                showError("Unexpected error: " + e.getMessage());
            }
        });
    }

    private void showReport(WeatherReport report) {
        CurrentWeather current = report.current();

        locationText.setText(report.location().toString());
        temperatureText.setText(String.format(Locale.US, "%.1f°C", current.temperatureC()));
        descriptionText.setText(current.description());
        feelsLikeText.setText(String.format(Locale.US, "Feels like: %.1f°C", current.feelsLikeC()));
        humidityText.setText(String.format(Locale.US, "Humidity: %d%%", current.humidityPercent()));
        windText.setText(String.format(Locale.US, "Wind: %.1f km/h", current.windSpeedKmh()));

        forecastContainer.removeAllViews();
        for (DailyForecast day : report.forecast()) {
            TextView row = new TextView(this);
            row.setText(String.format(Locale.US, "%s   %.0f° / %.0f°   %s",
                    day.date().format(DAY_FORMAT),
                    day.maxTempC(),
                    day.minTempC(),
                    day.description()));
            row.setTextSize(15f);
            int vertical = dp(8);
            row.setPadding(0, vertical, 0, vertical);

            forecastContainer.addView(row);
        }

        currentCard.setVisibility(View.VISIBLE);
        forecastCard.setVisibility(report.forecast().isEmpty() ? View.GONE : View.VISIBLE);
        statusText.setVisibility(View.GONE);
    }

    private void showError(String message) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            statusText.setText(message);
            statusText.setVisibility(View.VISIBLE);
            setLoading(false);
        });
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        searchButton.setEnabled(!loading);
        cityInput.setEnabled(!loading);
    }

    /** Keeps content clear of the status bar, navigation bar and the on-screen keyboard. */
    private void applyWindowInsets() {
        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!night);
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) {
            return;
        }
        InputMethodManager imm =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }
}
