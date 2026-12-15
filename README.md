# Vyom

<p align="center">
  <a href="https://shiva-technologies-group.vercel.app/"><img src="https://img.shields.io/badge/Explore%20STG-Official%20Website-C9A96E?style=for-the-badge&labelColor=111111" alt="Explore Shiva Technologies Group" /></a>
</p>

**Vyom is an Android desktop-style workspace project built with Kotlin and Jetpack Compose.** The repository packages the Android project source in an encoded bundle and uses GitHub Actions to unpack, build, and publish a debug APK.

The project is intended to bring a configurable desktop-like experience to Android. The current source/workflow references workspace settings for performance, freeform-window behavior, a 24-hour clock, browser selection, haptics, sounds, dock sizing, and wallpaper selection. Availability and behavior of these controls should be verified on the target device; this README does not claim that every desktop or window-management capability is supported by every Android device.

## Project details

| Field | Value |
|---|---|
| Project | Vyom |
| Platform | Android |
| Language / UI | Kotlin / Jetpack Compose |
| Android SDK used by CI | API 35 |
| Java | 17 |
| Gradle | 8.7 |
| Source package path | `com.shiva.vyom` |
| Default branch | `main` |
| Repository | [puttishiva147/Vyom](https://github.com/puttishiva147/Vyom) |

## Current project areas

- Desktop-style Android interface and reusable UI components.
- Central desktop state for user-configurable workspace preferences.
- Settings references for performance and freeform behavior.
- Clock format, browser preference, haptics, and sound preferences.
- Dock sizing and wallpaper selection.
- GitHub Actions workflow for building and publishing a debug APK.

These are source-level project areas, not a guarantee of device-wide desktop mode, unrestricted freeform windows, or OEM-independent behavior. Android version, device capabilities, and system restrictions may affect the experience.

## Build and download

The repository includes a GitHub Actions workflow named **Build Vyom APK**.

1. Open the repository's **Actions** tab.
2. Select **Build Vyom APK**.
3. Choose **Run workflow**, or push a commit to `main`.
4. Open the completed run and download the `Vyom-debug-apk` artifact.

The workflow uses Java 17, Android SDK 35, and Gradle 8.7. It unpacks the project bundle before running `gradle assembleDebug`. The resulting APK is a debug build, not a separately configured production signing release.

## Source layout

The Android project is unpacked into the `Vyom/` directory during CI. The source bundle is stored in the repository as `vyom-bundle.txt`; the workflow decodes and extracts it before building. The workflow also applies its documented source compatibility adjustment before packaging the build.

## Development and verification

Use Android Studio with a compatible Android SDK and JDK 17 to inspect and build the unpacked Android project. Verify the generated APK on the intended Android device, especially any feature that depends on window-management support, background behavior, or OEM-specific capabilities.

Do not treat a successful CI build as proof that all workspace features work on every device. Report device model, Android version, reproduction steps, and build/run details when filing an issue.

## Ownership and credits

- **Project creator:** Putti Shiva Mallaya
- **GitHub:** [@puttishiva147](https://github.com/puttishiva147)
- **Repository:** [puttishiva147/Vyom](https://github.com/puttishiva147/Vyom)

---

## Shiva Technologies Group (STG)

This project is part of the Shiva Technologies Group (STG) product portfolio. The Vyom product identity and project-specific technical scope remain distinct.

<div align="center">
  <img src="STG-logo.svg" alt="Shiva Technologies Group (STG) official wordmark" width="240" />
  <p><strong>Developed &amp; Maintained by Shiva Technologies Group (STG)</strong></p>
  <p>This project is part of the STG product portfolio. Its product identity, technical scope, licence, and third-party attributions remain as documented above.</p>
</div>


## Repository standards
[Contributing guidelines](CONTRIBUTING.md) · [Security policy](SECURITY.md)
