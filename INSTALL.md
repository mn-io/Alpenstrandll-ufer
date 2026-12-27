# Install on your phone

**Contents:** [Requirements](#requirements) · [Install](#install) · [First start](#first-start) · [Update](#update) · [Build the APK](#build-the-apk) · [Troubleshooting](#troubleshooting)

## Requirements
- Android 8 or later (tested on Android 16)
- The APK: from [releases](https://github.com/mn-io/Alpenstrandll-ufer/releases/) or [built yourself](#build-the-apk)

## Install

### Without a computer
1. Copy the APK to the phone and tap it in the file manager.
2. Allow installing from this source when Android asks.
3. Tap **Install**.

### With USB
1. On the phone, open **Settings > About phone** and tap **Build number** seven times.
2. Turn on **USB debugging** in the developer options.
3. Connect the phone, accept the prompt on it, then run:

```
adb devices                       # the phone must be listed as "device"
adb install -r path/to/app.apk
```

## First start
1. Open the app once. This starts tracking; after a reboot it starts by itself.
2. Tap the airplane button and turn airplane mode on. The app shows "Airplane mode on since …".
3. Turn it off again. The period appears in the list.

Recommended: set the app's battery usage to **Unrestricted** (**Settings > Apps > Alpenstrandläufer > Battery**), so Android does not stop tracking overnight.

## Update
Install the new APK over the old one; recorded periods are kept.

This only works if both APKs are signed with the same `debug.keystore`. **Uninstalling the app deletes all recorded periods.**

## Build the APK
Needs JDK 17 or later and the Android SDK (`sdk.dir=/path/to/sdk` in `local.properties`, or `ANDROID_HOME`).

```
# only once, if you have no debug.keystore yet; keep a backup of it, updates need the same key
keytool -genkey -v -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -validity 10000

./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Troubleshooting

| Problem | Solution |
|---|---|
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` or "App not installed" | The installed app has a different signature. Build with its `debug.keystore`, or uninstall it first (deletes all periods). |
| Phone shows as `unauthorized` | Unlock it and accept the USB debugging prompt. |
| Android blocks the APK | Install it with USB instead. |
| Periods are missing | Open the app once and set battery usage to **Unrestricted**. Do not use **Force stop**: it stops tracking until you open the app again. |
| `JAVA_HOME is set to an invalid directory` | Run `export JAVA_HOME=/path/to/jdk`. |
