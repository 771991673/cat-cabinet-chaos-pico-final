# Testing Cat Cabinet Chaos （猫猫推瓶砸瓷）

## What it is
A PICO OS 6 spatial-window game. You are a cat on a cabinet counter: push
bottles and blue-and-white porcelain off the edge while the owner is looking
away, then hide in a cardboard box (or hold hide) before the owner turns
around. Three timed levels: 8 items / 60s, 11 / 70s, 14 / 80s. Successful
hiding scores +25; being caught costs -50 and one of three hearts.

## Build
Requires JDK 17 or 21 and Android SDK Platform 35 / Build Tools 35.0.0.

```bash
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.catcabinet.chaos/.LaunchActivity
```

## Run in the PICO emulator
Install the APK in the PICO OS 6 emulator and launch
`com.catcabinet.chaos/.LaunchActivity`. The game opens as a spatial window.

## Controls
- Left stick: move · Right stick: first-person look
- A: start / push / continue · X: toggle first/third-person cat view
- Hold either grip: hide · Right-stick press: pause
- No 6DoF controllers: ray tap on the on-screen buttons, drag the virtual
  joystick to move, drag to look in first person.
- Keyboard/mouse fallback: WASD/arrows move, Space push, hold Shift/C/K to
  hide, V toggles view.

## Built with AI
Developed with AI coding tools (OpenCode as the main model, Cursor as the
AI IDE) for the PICO Space Program "Build with AI" competition.
