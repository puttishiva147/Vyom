<div align="center">

<img src="Vyom/branding/vyom-logo.svg" alt="Official Vyom logo" width="180" />

# VYOM

### A desktop-inspired workspace for Android

**A configurable Android workspace built with Kotlin and Jetpack Compose.**

[Explore the source](https://github.com/puttishiva147/Vyom/tree/main/Vyom) · [Builds & APK artifacts](https://github.com/puttishiva147/Vyom/actions) · [Report an issue](https://github.com/puttishiva147/Vyom/issues)

</div>

---

## About Vyom

Vyom is an Android desktop-style workspace project focused on bringing a configurable, desktop-inspired interaction model to mobile devices. It is built with **Kotlin** and **Jetpack Compose**.

The repository contains the Android project in the `Vyom/` directory, alongside a source bundle and GitHub Actions build workflow. The project includes workspace interface components and settings for supported preferences.

> **Compatibility note:** Actual behavior depends on Android version, device capabilities, and manufacturer restrictions. The presence of a setting or source component does not guarantee system-wide desktop mode or unrestricted freeform windows on every device.

## Project at a glance

| Detail | Value |
|---|---|
| Product | Vyom |
| Platform | Android |
| Language | Kotlin |
| UI toolkit | Jetpack Compose |
| Application package | `com.shiva.vyom` |
| Android SDK used by CI | API 35 |
| Java | 17 |
| Gradle | 8.7 |
| Default branch | `main` |

## Current project areas

- Desktop-inspired Android workspace interface.
- Reusable UI components and centralized workspace preferences.
- Settings related to performance and freeform behavior.
- Clock format and browser preference controls.
- Haptics and sound preferences.
- Dock sizing and wallpaper selection.
- GitHub Actions workflow for building a debug APK.

These are documented source-level areas, not claims of universal device support. Validate device-dependent behavior on the target hardware.

## Get Vyom

### Download a build

1. Visit the [GitHub Actions workflows](https://github.com/puttishiva147/Vyom/actions).
2. Open **Build Vyom APK**.
3. Select a completed successful run.
4. Download the `Vyom-debug-apk` artifact.

The current documented workflow produces a **debug APK**, not a separately configured production-signed release.

### Build from source

The Android project is located in `Vyom/`. Open that directory in a compatible Android Studio setup with JDK 17 and the required Android SDK.

The repository also contains `vyom-bundle.txt`; the CI workflow unpacks the source bundle before building. Review the workflow configuration for the exact CI extraction and compatibility steps.

## Repository layout

| Path | Description |
|---|---|
| `Vyom/` | Android application project |
| `Vyom/branding/vyom-logo.svg` | Original Vyom product logo |
| `vyom-bundle.txt` | Encoded source bundle used by CI |
| `Vyom-final.zip` | Project archive |
| `.github/workflows/` | Build automation |
| `CONTRIBUTING.md` | Contribution guidance |
| `SECURITY.md` | Security reporting policy |

## Compatibility and issue reports

For useful bug reports, include:

- Device manufacturer and model.
- Android version and build number.
- APK or workflow run tested.
- Clear reproduction steps.
- Expected versus actual behavior.
- Relevant logs or screenshots with private information removed.

Please identify whether an issue is a build failure, an application runtime issue, or a device-specific limitation.

## Contributing

Contributions and focused issue reports are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting changes. Keep changes aligned with the existing Kotlin and Jetpack Compose architecture, and include verification details for functional changes.

For security-sensitive reports, follow [SECURITY.md](SECURITY.md) rather than posting exploit details publicly.

## Branding and ownership

The logo displayed at the top of this README is the **existing original Vyom logo** stored in the Android project at `Vyom/branding/vyom-logo.svg`. It is reused here without redesign.

**Created by Putti Shiva Mallaya**

- GitHub: [@puttishiva147](https://github.com/puttishiva147)
- Project repository: [puttishiva147/Vyom](https://github.com/puttishiva147/Vyom)

Vyom's product identity and technical scope remain distinct.

---

<div align="center">

**Shiva Technologies Group (STG)**

[Official website](https://shiva-technologies-group.vercel.app/)

<sub>Project documentation and source repository for Vyom.</sub>

</div>

---

<div align="center">
  <a href="https://shiva-technologies-group.vercel.app/"><img src="STG-logo.svg" alt="Official Shiva Technologies Group logo" width="180" /></a>
  <p><strong>SHIVA TECHNOLOGIES GROUP (STG)</strong></p>
</div>


## Credits

- **Project:** Vyom
- **Corporate portfolio:** SHIVA TECHNOLOGIES GROUP (STG)
- **Founder and project creator:** Putti Shiva Mallaya
- **Official corporate website:** https://shiva-technologies-group.vercel.app/
