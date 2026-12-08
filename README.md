<p align="center">
  <img src="icon_LiquidFrame.png" alt="LiquidFrame" width="120">
</p>

<h1 align="center">LiquidFrame</h1>

<p align="left">
  <a href="https://t.me/+4OPxhYOr3RgwMzUx">Telegram</a> 
</p>

[简体中文](README_CN.md)

LiquidFrame is an LSPosed module that replaces the watermark on supported Xiaomi Camera output paths with a liquid-glass capsule. The repository also includes a standalone app for previewing the material.

This project is not affiliated with or endorsed by Xiaomi, Leica or Apple.

## Latest version: v2.4.1

- The bottom dock now contains Home, Settings and About; runtime logs sit at the bottom of Home.
- Material and capsule controls share one Settings page. Parameter groups use Miuix glass tabs instead of collapsible sections.
- The About page uses a developer avatar bundled in the APK; the app does not request it from GitHub at runtime.
- Home provides the camera restart action, and HyperOS/device details come from system properties.

## Features

- Replaces the stock watermark on supported camera paths.
- Reads device, time, exposure and location data from the current capture record. Missing fields are omitted.
- Renders refraction, dispersion, blur and edge effects on the CPU.
- Includes a Compose settings screen built on Miuix, the HyperOS design system.

## Preview

These images were rendered off-device with `docs/RenderSamples.kt`; they are not camera samples.

| Original panel | Frosted | Liquid glass |
| --- | --- | --- |
| ![Original panel](docs/01-watermark-only-crop.png) | ![Frosted](docs/02-frosted-only-crop.png) | ![Liquid glass](docs/03-liquid-glass-crop.png) |

![Dispersion](docs/04-high-dispersion-crop.png)

## Requirements

**Module (`app/`)**

- Android 8.0 (API 26) or later
- Xiaomi Camera, usually `com.android.camera` or `com.miui.camera`
- LSPosed or a framework compatible with Xposed API 82
- Root access

## Install

1. Install the module APK.
2. Enable LiquidFrame in LSPosed and select the Xiaomi Camera package installed on the device.
3. Force-stop the camera, reopen it and adjust the watermark in the module settings.
4. Take a test photo and confirm that the installed camera version reaches a supported replacement path.

Camera internals vary by release, so compatibility with every camera version is not guaranteed. Disable the module if the camera behaves unexpectedly. Include the camera version and module log when reporting an issue.

## Build

Use JDK 21 and Android SDK Platform 37.

```bash
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/`.

See [SIGNING_SETUP.md](SIGNING_SETUP.md) for release signing.

## Repository

- `app/` — LSPosed module, settings UI and CPU material renderer
- `tools/` — camera APK / DEX analysis and matcher checks
- `docs/` — off-device render samples

## License

Apache License 2.0. Third-party notices are listed in [NOTICE](NOTICE).