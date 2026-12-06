# Apple Launcher (Android TV)

A lightweight, customizable Android TV launcher based on CleanYourTV, tuned for a TV-friendly home screen experience. Built to work on Android TV / Google TV devices.

**Version:** 1.0  
**Author:** tronshark  
**Package:** `com.tronshark.apple`

## About

Apple Launcher is a debloated/custom launcher for Android TV devices (tested on Mi TV / Android 9). It focuses on a clean home screen with a video/image wallpaper, clock, app dock, and quick settings.

## Features

- Custom home screen with app dock and focus highlight
- Live video wallpaper / image wallpaper (default bundled demo video)
- Clock + date on home screen
- Backdrop/idle screen with selectable clock face (Digital / Bold / Analog / None)
- Backdrop clock font styles and AM/PM display
- Custom font styles (bundled in APK) including Tron, Moana, Big Hero, Inside Out, Harry P, Rustic, Ice Age, Game of Thrones, Disney, Pirates
- Wallpaper picker (storage/USB) for photo or video
- Backdrop idle timer options (10s/15s/20s/30s/1min/2min/5min/10min/15min/30min)
- Android TV screensaver (`DreamService`) support
- Quick top controls (Inputs / Wi-Fi / Settings)
- About section in launcher settings

## Screenshots

### Home
![Home](screenshots/01-home.png)

### Launcher Settings
![Settings Top](screenshots/02-settings-top.png)
![Wallpaper Settings](screenshots/03-settings-wallpaper.png)
![Font Settings](screenshots/04-settings-fonts.png)
![Backdrop Settings](screenshots/05-settings-backdrop.png)
![About](screenshots/06-settings-about.png)

## How to Use

1. Install the APK on your Android TV (sideload).
2. Press **Home** and select **Apple launcher** as the default launcher.
3. Open **Launcher Settings** from the top-right settings icon.
4. Customize:
   - **Wallpaper**: choose photo/video from storage or USB.
   - **Clock backdrop**: choose backdrop video/image.
   - **Font style**: change launcher font.
   - **Backdrop clock face/font**: customize the backdrop clock.
   - **Backdrop idle timer**: auto-show backdrop after inactivity.
5. To use as TV screensaver, go to Android TV **Settings -> Device Preferences -> Screen saver** and select Apple Launcher / Clock.

## Build (Debug)

```bash
cd launcher
./gradlew :app:assembleDebug
```

APK output:

```text
launcher/app/build/outputs/apk/debug/app-debug.apk
```

## Compatibility

- Supports Android TV / Google TV devices (Leanback launcher compatible).
- Tested on Mi TV (MiTV-AXSO0, Android 9).
- Some features depend on device support (video codecs, screensaver settings path, OEM restrictions).

## Support

If you like this project, you can support me:

[![Buy me a coffee](https://img.buymeacoffee.com/button-api/?text=Buy%20me%20a%20coffee&emoji=&slug=tronshark&button_colour=FFDD00&font_colour=000000&font_family=Cookie&outline_colour=000000&coffee_colour=ffffff)](https://www.buymeacoffee.com/tronshark)
