<div align="center">

# VYOM

### A desktop-inspired workspace experience for Android

**A configurable Android workspace built with Kotlin and Jetpack Compose.**

[Repository](https://github.com/puttishiva147/Vyom) · [Report an Issue](https://github.com/puttishiva147/Vyom/issues) · [View Build Workflows](https://github.com/puttishiva147/Vyom/actions)

</div>

---

## Overview

Vyom is an Android desktop-style workspace project designed to bring a more configurable, desktop-inspired interaction model to mobile devices. The project is built with **Kotlin** and **Jetpack Compose**, with workspace preferences and interface components maintained in the Android application.

The repository currently stores the Android source project in an encoded bundle. Its GitHub Actions workflow unpacks that bundle, applies the workflow's documented compatibility adjustment, builds the debug APK, and publishes it as an artifact.

> **Project status:** This repository documents the source and build workflow as they currently exist. Device-dependent behavior must be validated on supported hardware; a successful CI build does not establish that every workspace capability works across all Android devices.

## Project information

| Property | Details |
|---|---|
| Project | Vyom |
| Platform | Android |
| Primary language | Kotlin |
| UI framework | Jetpack Compose |
| Android SDK used by CI | API 35 |
| Java | 17 |
| Gradle | 8.7 |
| Application package | `com.shiva.vyom` |
| Default branch | `main` |
| Repository visibility | Public |

## Current implementation areas

The source and workflow currently reference the following areas:

- Desktop-inspired Android interface and reusable UI components.
- Centralized state for configurable workspace preferences.
- Settings related to performance and freeform-window behavior.
- Clock format and browser preference controls.
- Haptics and sound preferences.
- Dock sizing and wallpaper selection.
- Automated debug APK builds through GitHub Actions.

These entries describe project areas present in the source/workflow. They should not be interpreted as guarantees of system-wide desktop mode, unrestricted multi-window behavior, or support on every OEM implementation. Android version, device policy, and manufacturer restrictions can affect availability.

## Build and download

### Download a CI debug build

1. Open the [GitHub Actions page](https://github.com/puttishiva147/Vyom/actions).
2. Select **Build Vyom APK**.
3. Open a successful workflow run.
4. Download the `Vyom-debug-apk` artifact.

You can also trigger the workflow manually when the **Run workflow** option is available. The workflow is configured to use Java 17, Android SDK 35, and Gradle 8.7.

**Build type:** The documented workflow produces a debug APK. It is not presented as a production-signed release.

### Build locally

Use Android Studio with a compatible Android SDK and JDK 17. The source project is unpacked into the `Vyom/` directory during CI. The encoded source bundle is stored as `vyom-bundle.txt` and is extracted by the workflow before the Gradle build.

For a reproducible local build, inspect the workflow configuration and follow the same extraction and compatibility steps before running the Android Gradle build.

## Repository structure

| Path | Purpose |
|---|---|
| `vyom-bundle.txt` | Encoded Android project source bundle |
| `Vyom/` | Extracted Android project directory used by CI |
| `.github/workflows/` | GitHub Actions build automation |

The extracted `Vyom/` directory is generated during the workflow; it is not the repository's directly browsable source tree in the current layout.

## Compatibility and verification

Workspace behavior can depend on Android release, device manufacturer, window-management support, and runtime permissions. Before reporting a device-specific issue, include:

- Device manufacturer and model.
- Android version and build number.
- The workflow run or APK version tested.
- Exact reproduction steps.
- Expected and observed behavior.
- Relevant logs or screenshots, with personal information removed.

Please distinguish build failures from runtime or device-compatibility issues when opening reports.

## Contributing

Contributions, issue reports, and focused improvements are welcome. Before proposing a change:

1. Check existing issues and discussions for related work.
2. Describe the problem and the intended behavior.
3. Keep changes scoped and consistent with the existing Kotlin/Compose architecture.
4. Include verification details for functional changes.
5. Avoid claiming device-wide capabilities without testing them on the relevant hardware.

Use the repository's issue tracker to report bugs or suggest improvements.

## Project ownership

**Created and maintained by Putti Shiva Mallaya**

- GitHub: [@puttishiva147](https://github.com/puttishiva147)
- Repository: [puttishiva147/Vyom](https://github.com/puttishiva147/Vyom)

Vyom retains its own product identity and technical scope.

---

<div align="center">

**Shiva Technologies Group (STG)**

[shiva-technologies-group.vercel.app](https://shiva-technologies-group.vercel.app/)

<sub>Project documentation for the Vyom Android workspace.</sub>

</div>
