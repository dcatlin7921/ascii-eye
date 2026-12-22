# ASCII Eye · Android live wallpaper

**[Download the signed APK for Android](https://github.com/dcatlin7921/ascii-eye/releases/download/v1.0.1/ASCII-Eye-1.0.1.apk)** · [Release notes and SHA-256](https://github.com/dcatlin7921/ascii-eye/releases/tag/v1.0.1) · [Build from source](#build)

A live Android wallpaper drawn from a rotating sphere of letters and symbols. The eye looks around on its own, blinks and responds to touch.

Jesse C. Hale designed and developed the [original All-Seeing ASCII Eye](https://github.com/JesseCHale/HaleHound-All-Seeing-Eye). [dcatlin7921](https://github.com/dcatlin7921) adapted it for Android. This independent version runs offline and requests no Android permissions.

<img src="app/src/main/res/drawable-nodpi/eye_preview.png" alt="A red and gold iris made of ASCII characters surrounded by falling ash and sparks" width="320">

## Set the wallpaper

You need Android 8.0 or newer, live wallpaper support and OpenGL ES 3.0.

1. Download [`ASCII-Eye-1.0.1.apk`](https://github.com/dcatlin7921/ascii-eye/releases/download/v1.0.1/ASCII-Eye-1.0.1.apk) and open it on your phone. If Android asks, allow installation from the app you used to open the file. You can turn this off again after installation.
2. Open **ASCII Eye** and choose a mode. Try the gestures in the preview without adding to your wallpaper statistics.
3. Tap **Set wallpaper** and confirm the destination in Android’s picker.

- **Predator** follows your finger. Tap for a burst of embers.
- **Crimson Seal** has two rotating triangles. Three taps shatter them. The seal reforms in 2.6 seconds.
- **Thorny Bloom** spreads its petals when tapped and snaps shut at full extension.

Some launchers reserve gestures, including double-tap to lock. Space out taps or try them in the app. The eye keeps moving without touch.

Use **Layout** to position the eye independently on tall and near-square screens. A short-to-long side ratio of 0.70 or higher selects the inner layout. The editor simulates cover and inner proportions. The wallpaper measures the actual surface and insets. **Settings** controls the character grid, colours, touch, ambient particles and battery limits. The default is 30 redraws per second. Sleeping or hidden displays stop requesting frames.

## Privacy and permissions

The app uses no network access, camera, ads or analytics. Android restricts wallpaper binding to the system. Depending on your Android backup and transfer settings, your wallpaper preferences and lifetime counters can follow you to another device.

You can export counters as JSON in **Settings**. Diagnostics also include the app and Android versions, device model, settings, screen sizes and frame timings. Version 1.0.1 creates reports in private cache storage. Choose a recipient in the Android share sheet to grant temporary read access to that file. Updating leaves any reports previously created by 1.0.0 in its app-specific external folder.

## Verify your download

Version 1.0.1 updates the signed 1.0.0 installation of `com.dave.asciieye` in place. Keep the existing app installed to retain your settings and counters. Download [SHA256SUMS](https://github.com/dcatlin7921/ascii-eye/releases/download/v1.0.1/SHA256SUMS) beside the APK. On Linux, use the following commands with Android SDK Build Tools on your path.

```sh
sha256sum -c SHA256SUMS
apksigner verify --verbose --print-certs ASCII-Eye-1.0.1.apk
```

The signing certificate’s SHA-256 fingerprint is `502dc7c46844256a5af1b818d50f8e01991838c308b98a326f165083999c4834`. For security concerns, see [private reporting](SECURITY.md).

## How it works

`Anatomy` computes the iris and sclera textures. `Scene` advances the gaze and reflexes at 60 steps per second. `EyeArt` samples the curved eye at character positions. `Sprites` draws one indexed OpenGL batch per frame. Its glyph atlas and EGL lifecycle build on [ASCII Spruce for Android](https://github.com/dcatlin7921/ascii-spruce). The renderer generates the animation locally on native Android surfaces.

## Build

Install JDK 17, Android SDK Platform 36 and Build Tools 36.0.0. Set `ANDROID_HOME` to your SDK directory. The included wrapper uses Gradle 9.4.1 with a pinned distribution checksum. The Android Gradle Plugin version is 9.2.1. The first build needs access to the dependency repositories.

```sh
git clone --branch v1.0.1 https://github.com/dcatlin7921/ascii-eye.git
cd ascii-eye
export ANDROID_HOME="$HOME/Android/Sdk"
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleRelease :app:lintRelease
```

The test APK is `app/build/outputs/apk/debug/app-debug.apk`. The unsigned release is `app/build/outputs/apk/release/app-release-unsigned.apk`. Sign personal builds with your own key outside the checkout. Android requires the original signer for updates. Use an emulator or a different application ID to test a build signed with another key alongside the published app.

The icons and picker thumbnail are included. To regenerate them, run `tools/make-art` with JDK 17 and ImageMagick.

### Prompts for a coding assistant

**Build a test APK**

> Check JDK 17, Android SDK 36 and Build Tools 36.0.0 for ASCII Eye. Use this repository’s Gradle wrapper to run unit tests and build a debug APK. Show me the output path and how to test it on an emulator.

**Sign a personal release**

> Guide me through signing my own release of ASCII Eye using Android SDK Build Tools. Keep the key outside Git, use interactive password prompts and verify the package ID, alignment and certificate. Explain update compatibility before installation.

**Troubleshoot a build**

> Identify the first actionable error in my redacted Gradle output. Check the JDK, SDK path and dependency availability against this README. Suggest the smallest fix and a command that verifies it.

## License and credits

The [MIT License](LICENSE) covers Jesse C. Hale’s [original All-Seeing ASCII Eye](https://github.com/JesseCHale/HaleHound-All-Seeing-Eye/tree/4ccf95bd4c88659ae118f83b9981c430d1e2b509) and dcatlin7921’s Android adaptation. The [original browser code](https://github.com/JesseCHale/HaleHound-All-Seeing-Eye/blob/4ccf95bd4c88659ae118f83b9981c430d1e2b509/index.html) provided the basis for the iris, gaze and reflexes. Keep the copyright and permission notice with copies or substantial portions of the software.

Both this repository and the [APK](https://github.com/dcatlin7921/ascii-eye/blob/v1.0.1/app/src/main/assets/LICENSE.txt) preserve Jesse C. Hale’s [2026 MIT notice](https://github.com/JesseCHale/HaleHound-All-Seeing-Eye/blob/4ccf95bd4c88659ae118f83b9981c430d1e2b509/LICENSE) verbatim. **Settings → Help & credits** includes the [designer credits](app/src/main/assets/CREDITS.txt) and license text. The HaleHound™ name and branding belong to Jesse C. Hale. See his [trademark notice](https://github.com/JesseCHale/HaleHound-All-Seeing-Eye/blob/4ccf95bd4c88659ae118f83b9981c430d1e2b509/TRADEMARK.md).

The APK includes [third-party library credits and versions](app/src/main/assets/THIRD_PARTY_NOTICES.txt) and the [Apache License 2.0](app/src/main/assets/Apache-2.0.txt). The Gradle wrapper JAR carries its own Apache License 2.0 in `META-INF/LICENSE`.
