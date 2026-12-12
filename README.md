# DriverID

DriverID is a small Android Automotive OS app that identifies the driver, loads their personal settings and blocks driver changes while the car is moving.

## Why

I built this project to learn Android Automotive OS (AAOS) and to explore **driver identification** in connected cars: knowing who is driving lets the car load personal settings, and safety rules decide when the driver may interact with the screen.

## Features

- **"Who is driving?"** screen with one large button per driver (easy to tap on a car screen).
- **Personal settings** per driver: theme colour, favourite radio station, welcome message ("Bonjour Saad").
- **Live vehicle speed** read from the car with `CarPropertyManager` (`PERF_VEHICLE_SPEED`, converted from m/s to km/h).
- **Safety rule:** while the car is moving, the driver cannot be changed. The button is disabled and the app shows *"Stop the car to change driver"*. If the speed is unknown (permission denied, car error), switching is blocked too.
- **Remembers the last driver** when the app restarts.
- Runtime request of the `CAR_SPEED` permission, with a clear message if it is denied.
- Screens marked **distraction optimized**, so AAOS keeps showing them while driving.

## Screenshots

| Select driver | Driver home while moving |
|---|---|
| ![Select driver](docs/screenshots/select_driver.png) | ![Driver home while moving](docs/screenshots/driver_home_moving.png) |

**Demo:** the speed goes up (driver change blocked), then back to 0 (allowed again).

![Demo](docs/demo.gif)

## Tech stack

- **Language:** Java 11 (Gradle build files in Kotlin DSL)
- **Platform:** Android Automotive OS, `minSdk` 29, `compileSdk` 37, tested on an API 34 Automotive emulator
- **UI:** XML layouts, classic Views, Material Components
- **Architecture:** MVVM with one `ViewModel` and `LiveData`
- **Persistence:** `SharedPreferences`
- **Vehicle data:** `android.car` library (`Car`, `CarPropertyManager`, `VehiclePropertyIds.PERF_VEHICLE_SPEED`)
- **Tests:** JUnit 4 + `androidx.arch.core:core-testing`

## Architecture

```
 SelectDriverActivity ──Intent(driver id)──► DriverHomeActivity
   │ "Who is driving?"                          │ observes LiveData
   │                                            ▼
   ▼                                       DriverViewModel ──uses──► DriverSwitchRules
 DriverRepository                            │  speedKmh          canSwitchDriver(speedKmh)
 (SharedPreferences:                         │  canSwitchDriver    (pure Java)
  last driver id)                            │  message
                                             ▼
 Profiles / DriverProfile               SpeedSource (interface)
 (3 demo drivers)                         ├─ CarSpeedSource  → Car + CarPropertyManager (real car)
                                          └─ FakeSpeedSource → unit tests (no car needed)
```

- `SpeedSource` is an **interface**, so the ViewModel can be tested with a fake speed source, without a car or an emulator.
- The safety rule lives in a **pure Java** class (`DriverSwitchRules`), separate from the UI.

## Run it on the Automotive emulator

1. In Android Studio, open **SDK Manager > SDK Platforms**, tick *Show Package Details* and install an **Android Automotive x86_64** system image (API 34).
2. In **Device Manager**, create a virtual device from the **Automotive** category and start it.
3. Open this project and run the **app** configuration.

### Why the app is installed "from Play Store"

AAOS blocks normal apps while the car is moving. Screens marked `distractionOptimized` may stay visible, but only for apps installed from a trusted store. To test this on the emulator, install the app as if it came from Google Play:

- Android Studio: **Run > Edit Configurations > app > Install Flags** = `-i com.android.vending`, and tick **Always install with package manager**.
- Or from the command line:
  ```
  gradlew.bat assembleDebug
  adb install -r -i com.android.vending app/build/outputs/apk/debug/app-debug.apk
  ```

## Simulate the car speed

In the emulator: **⋯ (Extended controls) > Car data > Car sensor data**

1. Set **Ignition state** to **On** (with *Lock*, no driving data is sent).
2. Set **Gear** to **D (Drive)**.
3. Move **Car speed** (in mph): above 0 the driver change is blocked; at exactly 0 it is allowed again (use the arrow keys to land on 0).

## Run the tests

```
gradlew.bat test        (Windows)
./gradlew test          (macOS / Linux)
```

| Test | Checks |
|---|---|
| `DriverSwitchRulesTest` | switching allowed at 0 km/h, blocked above 0 |
| `DriverViewModelTest` | blocked while moving, allowed when speed returns to 0, blocked when the speed is unknown or not received yet |

## What I would add next

- A **phone companion app over BLE** to identify the driver automatically when they get in the car.
- **Cloud sync of profiles** (Firebase / GCP), so a driver's settings follow them from car to car.
- Migrating the UI to **Kotlin + Jetpack Compose**.
