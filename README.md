# Weather App — Android

Native Android version of the desktop JavaFX app. It reuses the original
model / service / util code and replaces the JavaFX view and controller with
an Android `Activity` and XML layout.

## Requirements

- Android Studio (Koala or newer recommended) **or** the Android command-line SDK
- Android SDK Platform 35 + Build-Tools (Android Studio can install these)
- JDK 17+ (use Android Studio's bundled JDK if possible)

## Open & run

1. Open the `android` folder in Android Studio (`File > Open`, select this folder).
2. Let Gradle sync. If prompted, accept the SDK Platform 35 / Build-Tools install.
3. Pick a device or emulator (API 26 or newer) and press **Run**.

From the command line (with `ANDROID_HOME` pointing at an SDK):

```powershell
cd android
./gradlew installDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Prebuilt APK

A signed debug APK is included at the repository root:

- `WeatherApp-debug.apk` (also `android/app/build/outputs/apk/debug/app-debug.apk`)

Install it on a connected device/emulator with:

```powershell
adb install -r WeatherApp-debug.apk
```

Package `com.weatherapp`, versionName `1.0`, minSdk 26, targetSdk 35.
It is debug-signed, which is fine for sideloading/testing but not for Play Store
distribution (create a release keystore for that).

## Local toolchain used for this build

Android Studio is not required if an SDK + JDK 17 are present. This APK was built
with:

- JDK 17: `C:\Users\Admin\.weatherapp-build\jdk\jdk-17.0.21.1+2`
- Android SDK: `C:\Users\Admin\.weatherapp-build\sdk`
  (platform-tools, `platforms;android-35`, `build-tools;35.0.0`)
- `android/local.properties` points at that SDK

Rebuild from scratch:

```powershell
$env:JAVA_HOME = "C:\Users\Admin\.weatherapp-build\jdk\jdk-17.0.21.1+2"
$env:ANDROID_HOME = "C:\Users\Admin\.weatherapp-build\sdk"
Set-Location android
.\gradlew.bat assembleDebug
```

## What changed vs. the desktop app

| Desktop (JavaFX) | Android |
| --- | --- |
| `App` + `weather.fxml` | `MainActivity` + `res/layout/activity_main.xml` |
| `WeatherController` (FXML bindings) | `MainActivity` (view references, click/IME handlers) |
| JavaFX `Task` + `Thread` | `ExecutorService` + `runOnUiThread` |
| `java.net.http.HttpClient` | `HttpURLConnection` (not available on Android) |
| Java `record` models | Immutable classes with the same accessor names |

The models, `WeatherService` interface, `OpenMeteoWeatherService` logic,
`WeatherException`, and `WeatherCodeMapper` are direct ports, so the API
behaviour is unchanged (Open-Meteo geocoding + 5-day forecast).

## Notes

- `INTERNET` permission is declared in the manifest.
- `minSdk` is 26, so `java.time` and adaptive launcher icons are available
  without extra desugaring.
- The network call runs off the UI thread; results are posted back to it.
- Content is padded using window insets so it stays clear of the status bar,
  navigation bar, and keyboard on Android 15 edge-to-edge.
