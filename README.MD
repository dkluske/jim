<p align="center">
  <img src="concept/jim-icon-dark.svg" alt="jim app icon" width="112" />
</p>

<h1 align="center">jim</h1>

<p align="center">
  A focused workout planner and training log.<br />
  Build a plan, work through your sets, and keep your training history close.
</p>

---

## Train with a plan

**jim** helps you shape a weekly routine and follow it at the gym. Create workout plans with training days and
exercises, start a session from a plan, and record your sets as you go. Your home screen brings together the week, your
plans, and recent workouts.

### What you can do

- Create and edit workout plans, training days, and exercises.
- Set a weekly schedule with fixed training days or a flexible number of sessions per week.
- Run a workout with elapsed time, set progress, a rest timer, and previous performance for reference.
- Review completed workouts and the sets recorded in each session.
- Browse the app in English or German.

The app is under active development. Statistics and settings screens are still being built.

## Available platforms

The shared interface is built with Kotlin Multiplatform and Compose Multiplatform. App targets are:

- Android
- Desktop (Windows, macOS, and Linux packaging targets)
- iOS

## Run locally

You’ll need a compatible JDK and, for Android or iOS, the corresponding platform tools.

### Desktop

```bash
./gradlew :desktopApp:run
```

On Windows, use `gradlew.bat` in place of `./gradlew`.

### Android

Open the project in Android Studio and launch the `androidApp` run configuration on a device or emulator. To build a
debug APK:

```bash
./gradlew :androidApp:assembleDebug
```

The APK is written to `androidApp/build/outputs/apk/debug/`.

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run the iOS app target on a simulator or device.

## Project layout

| Directory     | Purpose                                             |
|---------------|-----------------------------------------------------|
| `sharedUI/`   | Shared Compose UI, workout features, and data layer |
| `androidApp/` | Android application entry point                     |
| `desktopApp/` | Desktop application entry point and packaging       |
| `iosApp/`     | Xcode project and iOS application entry point       |
| `concept/`    | Product flow notes and jim identity assets          |

## Brand assets

The app icon above uses the lime concept asset in [`concept/`](concept/). Alternate light and dark icons, plus the
standalone mark, are available there too.
