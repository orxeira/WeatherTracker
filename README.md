# WeatherTracker

A simple weather application for Android, built with Jetpack Compose.

## Setup and Configuration

This project requires an API key from OpenWeatherMap to fetch weather data.

### 1. Obtain an API Key

- Go to [OpenWeatherMap](https://openweathermap.org/) and create a free account.
- Navigate to your account page and find the "API keys" tab.
- Subscribe to the **One Call API 3.0** plan (the free tier includes 1,000 calls per day).
- Copy your generated API key.

### 2. Add API Key to Project

- In the root directory of this project, create a file named `local.properties` (if it does not already exist).
- Add the following line to the `local.properties` file, replacing `"YOUR_API_KEY"` with the key you just copied:

  ```properties
  OPENWEATHER_API_KEY="YOUR_API_KEY"
  ```

- The project is configured to read this key at build time and will not expose it in version control.

## Building the Project

Once the API key is configured, you can build and run the project using standard methods.

### Using Android Studio

1.  Click **File** > **Sync Project with Gradle Files**.
2.  Select the `app` run configuration from the dropdown menu.
3.  Click the **Run** button (or press `Shift` + `F10`).

### Using the Command Line

Open a terminal in the project's root directory and run the following command to build and install the debug APK on a connected device or emulator:

```bash
./gradlew installDebug
```
