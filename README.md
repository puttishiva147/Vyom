<div align="center">

<img src="Vyom/branding/vyom-logo.svg" alt="Official Vyom logo" width="180" />

# VYOM

### A desktop environment for Google TV and Android TV

**Turn your TV into a desktop-style workspace—with a browser, desktop apps, remote input and a cloud-powered Developer Kit.**

[Explore the source](https://github.com/puttishiva147/Vyom/tree/main/Vyom) · [Builds & APK artifacts](https://github.com/puttishiva147/Vyom/actions) · [Report an issue](https://github.com/puttishiva147/Vyom/issues)

</div>

---

## About Vyom

Vyom is a **desktop-style home environment for Google TV and Android TV**. It replaces the conventional TV home experience with a desktop workspace built around a menu bar, dock, Launchpad, Spotlight search, desktop icons, folders and a dedicated browser.

Vyom also brings a TV-focused **Developer Kit** to the desktop. It provides entry points to cloud development tools such as Claude Code, Codex, VS Code and GitHub Codespaces, alongside TV setup utilities and Termux access. The heavy development workloads run in the cloud; Vyom does not claim to turn a television into a local Android Studio workstation.

Built with **Kotlin** and **Jetpack Compose**, Vyom includes a desktop-mode browser, keyboard shortcuts, floating-window support where the TV firmware permits it, and phone-based touchpad and keyboard control.

> **Compatibility note:** Google TV and Android TV devices differ by Android version, firmware and hardware. Features such as default-home replacement, accessibility input and freeform windows may require setup or may be restricted by the manufacturer.

## Project at a glance

| Detail | Value |
|---|---|
| Product | Vyom |
| Platform | Google TV / Android TV |
| Product type | TV desktop environment and launcher |
| Language | Kotlin |
| UI toolkit | Jetpack Compose |
| Application package | `com.shiva.vyom` |
| Android SDK used by CI | API 35 |
| Java | 17 |
| Gradle | 8.7 |
| Default branch | `main` |

## Core experience

- **TV desktop:** menu bar, dock, desktop icons, folders and Launchpad.
- **Spotlight:** keyboard-driven app and web search.
- **Vyom Browser:** Chromium-based WebView shell with desktop-site mode, tabs, keyboard shortcuts and desktop pinning.
- **Developer Kit:** quick access to Claude Code, Codex, VS Code, GitHub Codespaces, GitHub and Termux, plus TV developer setup utilities.
- **Phone control:** pair a phone on the same local network and use it as a touchpad and keyboard.
- **Keyboard-first navigation:** desktop-style shortcuts for search, app switching, terminal and home.
- **Window behaviour:** resizable app activities and optional floating windows on compatible TV firmware.
- **Performance controls:** options to reduce animation and visual overhead on lower-powered TVs.
- **TV home integration:** set Vyom as the default home app where the device allows it, with a route back to the original TV home.

The Developer Kit provides cloud development entry points and setup helpers. It does not claim that Android Studio or local desktop-only developer CLIs can run natively on a typical TV. Device-dependent capabilities must be verified on the target hardware.

## Get Vyom for Google TV / Android TV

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

The logo displayed at the top of this README is the **existing original Vyom TV logo**, stored at `Vyom/branding/vyom-logo.svg`. It is reused unchanged; no replacement or redesign has been introduced.

**Created by Putti Shiva Mallaya**

- GitHub: [@puttishiva147](https://github.com/puttishiva147)
- Project repository: [puttishiva147/Vyom](https://github.com/puttishiva147/Vyom)

Vyom is the TV desktop environment. **Vyom+ is the separate Android mobile launcher and companion app**; the two products have distinct repositories and roles.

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
