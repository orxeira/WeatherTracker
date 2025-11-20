# WeatherTracker

A simple, modern weather application for Android, built with Jetpack Compose and a focus on a clean, scalable, and testable architecture.

---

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

---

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

---

## Architecture

This project follows modern Android architecture guidelines, emphasizing a separation of concerns, testability, and scalability.

### Overall Structure

- **Multi-Module Architecture**: The project is split into `app`, `core`, `core-ui`, `data`, and `feature_weather` modules. This enforces separation, improves build times, and allows for features to be developed in isolation.
- **Clean Architecture**: The dependencies flow inwards: Features -> Domain (`core`) <- Data. The UI knows about the domain, but the domain knows nothing about the UI or the data sources.

### UI Layer (MVI & Jetpack Compose)

- **Pattern**: The UI follows a Model-View-Intent (MVI) pattern. Each screen observes a `ViewState` `StateFlow` from its `ViewModel`. User actions are sent as events to the ViewModel, which processes them and emits a new state. This creates a unidirectional data flow, making the UI predictable and easy to debug.
- **Stateless Composables**: We use a "Route/Screen" pattern where a stateful `Route` composable collects the state and passes it down to a stateless `Screen` composable. This makes the UI components highly previewable, testable, and reusable.

### Dependency Injection (Koin)

- **Justification**: Koin was chosen over Hilt for this project due to its simplicity and pure-Kotlin nature. It does not rely on annotation processing, which can lead to slightly faster build times. For a project of this scale, Koin provides all the necessary features for dependency inversion without the added complexity of code generation.

### Data Layer

- **Repository Pattern**: Acts as a single source of truth for all weather data.
- **DataSources**: The repository orchestrates a `WeatherLocalDataSource` (for database operations) and a `WeatherRemoteDataSource` (for network operations). This decouples the repository from the implementation details of Ktor and Room.
- **Networking (Ktor vs. Retrofit)**: Ktor was chosen because it is a modern, Kotlin-first networking library that integrates seamlessly with coroutines and `kotlinx.serialization`. Its programmatic API is flexible and type-safe.
- **Database (Room)**: Room is the standard for modern Android development. It provides a robust, compile-time-checked abstraction over SQLite.
- **Caching Strategy**: A "cache-then-network" strategy is implemented using `kotlinx.coroutines.flow.channelFlow`. When data is requested:
    1.  If the cache (Room database) is not empty, the cached data is emitted to the UI immediately.
    2.  A network refresh is then triggered in the background. If it succeeds, the new data is saved to Room, which automatically emits the update to the UI.
    3.  If the cache is empty, the flow waits for the network call to complete before emitting, ensuring the user doesn't see a blank screen on the first launch.

### Scalability and Future Improvements

The current architecture is highly scalable.

- **Adding New Features**: A new feature can be added as a self-contained `:feature_*` module, minimizing the impact on existing code.
- **Replacing Libraries**: The use of interfaces and the repository pattern means we could swap Ktor for Retrofit, or Room for another database, by only changing the data layer. The UI and domain layers would remain untouched.
- **Future Work**:
    - **UseCases**: Introduce UseCase classes between the ViewModels and the Repository to further encapsulate business logic.
    - **Real Location Provider**: Replace the `FakeLocationProvider` with a real implementation using Android's location services.
    - **Error Handling**: Implement more granular error handling (e.g., showing a Snackbar for background refresh failures instead of failing silently).
    - **Testing**: Expand UI test coverage to include more edge cases and component-level tests.
