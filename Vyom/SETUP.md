# Vyom — setup guide

Vyom is a desktop-style home screen for Google TV / Android TV: menu bar, dock, Launchpad,
Spotlight search, desktop icons and a one-tap switch back to the normal TV home.
The name is Sanskrit for "sky". The logo (a V made of dots, with one red dot at the tip) is original: `branding/vyom-logo.svg`.

> Not tested on your TV yet. Android TV builds differ, so the troubleshooting section matters.

---

> **Short on time?** Read `HOW-TO-GET-APK.md` first: it shows how to get a ready-to-install APK with a free GitHub build (no Android Studio needed).

## 1. What you need
- A computer (Windows / Mac / Linux) with **Android Studio** (free, developer.android.com/studio).
- Your Google TV and the computer on the **same Wi-Fi**.
- Your keyboard and mouse (Bluetooth or USB) connected to the TV.

## 2. Build the app
1. Unzip, then in Android Studio: **File > Open** and choose the `Vyom` folder.
2. Wait for **Gradle sync** to finish (first time downloads about 1 GB; internet needed). The project has no `gradlew` file on purpose: Android Studio downloads Gradle 8.7 itself from `gradle/wrapper/gradle-wrapper.properties`. If it asks which Gradle to use, choose the wrapper properties option.
3. If asked to install SDK 34 or Build Tools, accept.
4. **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The file appears at
   `app/build/outputs/apk/debug/app-debug.apk`.

## 3. Turn on developer mode on the TV
1. TV **Settings > System > About**.
2. Click **Android TV OS build** (or "Build") **7 times** until it says you are a developer.
3. Go back: **Settings > System > Developer options**.
4. Turn on **USB debugging**. If you see **Wireless debugging**, turn that on too.

## 4. Connect your computer to the TV (ADB)
Install "Platform Tools" (comes with Android Studio, or download from developer.android.com/tools/releases/platform-tools).
Find the TV's IP: **Settings > Network & Internet > your Wi-Fi > IP address**.

Simple way (USB debugging over network):
```
adb connect TV_IP:5555
```
Wireless debugging way (Android 11+):
```
adb pair TV_IP:PAIR_PORT     (enter the pairing code shown on the TV)
adb connect TV_IP:CONNECT_PORT
```
The TV shows "Allow USB debugging?" → tick **Always allow** → OK. Check with `adb devices` (must say `device`).

## 5. Install Vyom
```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Or press the green **Run** button in Android Studio with the TV selected.
Open it from the TV apps row once ("Vyom"), you should see the splash and the desktop.

## 6. Make Vyom your home screen
Try in this order:

**A. Home settings (easiest):** in Vyom open the top-left menu > **Settings > Set as default home > Open Home settings**
and choose Vyom, if your TV has that screen.

**B. ADB:**
```
adb shell cmd package set-home-activity com.shiva.vyom/.MainActivity
```
Press Home on the remote. Vyom should open.

**C. Last resort (only if A and B fail):** Some Google TV builds hard-lock their own launcher.
You can disable it for your user:
```
adb shell pm list packages | grep -i launcher
adb shell pm disable-user --user 0 PACKAGE_NAME_OF_THE_TV_LAUNCHER
```
To undo any time: `adb shell pm enable PACKAGE_NAME_OF_THE_TV_LAUNCHER`.
Write the package name down first. Do not disable anything you cannot name.

## 7. Go back to the normal TV home
- In Vyom: top-left menu > **Switch to TV mode** (does not change your default home).
- Or undo the default: `adb shell pm enable PACKAGE_NAME_OF_THE_TV_LAUNCHER` (if you used step C),
  or uninstall Vyom: `adb uninstall com.shiva.vyom`.

## 8. Using it
| Action | How |
|---|---|
| Open an app | Click it in the dock, Launchpad or on the desktop |
| Spotlight search | **Ctrl + Space**, **Cmd + Space** or the Search key. Enter opens the top result; type a website like `github.com` and press Enter to open it |
| Launchpad (all apps) | Last icon in the dock |
| Add to dock / desktop | Long press or **right-click** an app in Launchpad |
| Remove / move | Right-click an icon to remove, drag desktop icons anywhere |
| Close panels | Esc or Back |
| Settings | Top-left **Vyom** menu |

## 9. Animations, haptics and sounds
- Dock icons spring up when hovered and bounce when opened. Panels fade/scale in. A short splash plays on start.
- **Performance mode** (Settings) turns all animations off. Use it if the TV gets warm or laggy.
- **Haptics:** a TV has no vibration motor, so nothing buzzes on the TV itself. The haptics work on phones/tablets
  and anything with a motor, and are silently ignored on TV.
- **Click sounds:** turn on Settings toggle "Click sounds" and also enable **Touch sounds** in the TV's
  Android sound settings, otherwise Android keeps them muted.

## 10. Real work (Claude, Codex, VS Code) on this desktop
Vyom is the desktop shell; the heavy work should run in the cloud so the TV stays cool:
- **Claude:** the dock/desktop "Claude" icon opens claude.ai in the TV browser.
- **Code:** the "Codespaces" icon opens GitHub Codespaces (free monthly hours) — full VS Code in the browser.
- **Local terminal:** install Termux (F-Droid) and it appears in the dock automatically.

Floating windows: Settings > "Open apps in floating windows". It only works if your TV has Android freeform windows
(Developer options > **Enable freeform windows**, then reboot). If not, apps open full screen as usual.

## 11. Troubleshooting
- **`adb: no devices`** → TV and PC must be on the same Wi-Fi; re-run `adb connect`; re-enable USB debugging.
- **Home button still opens the TV launcher** → use step 6B or 6C; some TV builds re-assert their launcher after reboot, then repeat 6B.
- **Black screen / stuck** → plug in a keyboard, press **Alt + Esc**, or run `adb shell pm enable PACKAGE_NAME_OF_THE_TV_LAUNCHER`, or `adb uninstall com.shiva.vyom`.
- **App icons missing** → the app's icon was not readable; it shows a coloured letter. Reopen Vyom to refresh.
- **Sync errors in Android Studio** → File > Sync Project with Gradle Files; send the error text and it can be fixed fast.
- **Laggy** → turn on Performance mode; close other apps; keep wallpaper as a gradient instead of a big photo.

---

## 12. Vyom Browser (desktop mode, still Chromium)
Every web link in Vyom (dock "Browser", Claude, Codespaces, Spotlight results) opens in **Vyom Browser**:
the same Chromium engine as Chrome (Android System WebView) in a Vyom-designed shell, tabs, dot-style start page,
and it **always loads sites as desktop Chrome**. Turn it off in Settings if you prefer plain Chrome.

| Action | Key |
|---|---|
| Focus address bar | Ctrl + L |
| New tab / close tab / next tab | Ctrl + T / Ctrl + W / Ctrl + Tab |
| Reload | Ctrl + R or F5 |
| Back / forward | Alt + Left / Alt + Right, or Back |
| Pin this page to the Vyom desktop | Ctrl + D or the pin icon |

Works: file upload buttons (if the TV has a file picker), downloads (saved to Downloads), popup windows and login popups
(they open as a new tab), full-screen video. Not supported yet: camera and microphone, and downloads created inside the page
(blob links). Google may refuse "Sign in with Google" inside any embedded browser; use email or GitHub sign-in where the site offers it.
If the TV has no Android System WebView, Vyom falls back to your normal browser.

## 13. "Add to Home screen" from Chrome (or any app)
Vyom accepts pinned shortcuts, but Android only sends them to the **default home app**, so finish step 6 first.
Chrome menu > **Add to Home screen** > confirm. The shortcut appears on the Vyom desktop.

Important: Android hides the real URL of those shortcuts from launchers, so they open **in Chrome**, not in Vyom Browser.
To get a site that always opens in desktop mode, open it in Vyom Browser and press **Pin** (Ctrl + D). That pins it to the
Vyom desktop and it reopens in Vyom Browser every time.

## 14. Dev tools: what really works on a TV
Settings > **Add dev tools to desktop** adds Claude Code, Codex, VS Code, Codespaces and GitHub icons.

| Tool | On the TV |
|---|---|
| **Claude Code** | Use the cloud version at claude.ai/code: connect a GitHub repo and give it tasks. Needs a paid Claude plan. The local `claude` command is documented for macOS, Windows, Ubuntu/Debian and Alpine with 4 GB+ RAM, not Android, and most Google TVs have 2 GB. |
| **Codex** | Use Codex in the cloud at chatgpt.com/codex (connect GitHub). The Codex CLI is documented for macOS, Windows and Linux, not Android. |
| **VS Code** | vscode.dev gives an editor in the browser (no terminal). For a full terminal and dev environment use GitHub Codespaces. |
| **Android Studio** | A desktop IDE for a PC. There is no Android TV version. Build on your PC, then install on the TV: `adb install -r app-debug.apk`. |

Everything heavy runs in the cloud, so the TV stays cool.

## 15. Desktop folders
Settings > **New folder on desktop**. Long-press (or right-click) an app in Launchpad or the dock > **Add to folder: ...**.
Click the folder on the desktop to open it, long-press an app inside to remove it, **Delete folder** removes the folder only.

## 16. What Android does not allow (so it is not in Vyom)
- **Running-app dots:** Android does not tell a home app which apps are running unless the user gives a special "Usage access" permission, so there are none. Alt+Tab opens the system recent-apps screen (needs Vyom Input).
- **Restart / Shut down buttons:** Vyom cannot restart the TV itself, but VYOM menu > **Power menu** opens the system power menu through Vyom Input.
- **Blur effects:** left out on purpose, to keep low-RAM TVs cool.
- **Android Studio on the TV and the local Claude Code / Codex commands:** see section 14.

---

## 17. First run: the setup guide
The first time Vyom opens it shows a **Setup guide** with four steps and live "DONE" marks:
1 make Vyom the home screen, 2 turn on Vyom Input, 3 pair your phone, 4 open the Dev Kit.
Reopen it any time: **VYOM menu (top left) > Setup and tutorial**.

## 18. Vyom Input service (needed to control the whole TV)
Vyom Input is an Android accessibility service. Android makes you switch it on yourself, once:
Settings > System > Accessibility > **Vyom Input** > On. Or from your PC:
```
adb shell settings put secure enabled_accessibility_services com.shiva.vyom/com.shiva.vyom.VyomInputService
adb shell settings put secure accessibility_enabled 1
```
(The first command replaces any other accessibility service you already use; add it to the existing list if you have one.)
If Android says "restricted setting", open Settings > Apps > Vyom > menu > **Allow restricted settings**, then try again.

## 19. Pair your phone as touchpad and keyboard
**VYOM menu > Pair phone** (or the "Pair phone" desktop icon) shows a QR code.
1. Put the phone on the same Wi-Fi as the TV.
2. Scan the QR code with the phone camera and open the link.
3. Use the page: **PAD** (one finger moves the cursor, tap = click, two fingers = scroll, LONG PRESS, DRAG),
   **KEYS** (type on the phone, text goes into the focused field on the TV), **MORE** (copy, paste, cut, select all,
   Spotlight, Terminal, notifications, power menu, lock, screenshot, volume).

The code in the link is private and can be renewed with **New code**. It only works while the TV and phone are on the same network.
Arrow keys and OK from the phone need Android 13+ on the TV; the cursor works on every version.

## 20. PC shortcuts with a physical keyboard (system-wide, needs Vyom Input)
| Keys | What happens |
|---|---|
| Ctrl + Space or Cmd + Space | Spotlight search |
| Alt + Tab | Recent apps |
| Ctrl + Alt + T | Terminal (Termux) |
| Win / Cmd + D | Home (Vyom desktop) |

Inside Vyom Browser: Ctrl+L, Ctrl+T, Ctrl+W, Ctrl+Tab, Ctrl+R / F5, Ctrl+D, Alt+Left/Right.
Android cannot give every PC key combination to every app; these are the ones Vyom can provide everywhere.

## 21. Cloud apps and Dev Kit
Claude, Claude Code, Codex and VS Code are on the dock from the first start. Each opens as its own app window
(slim title bar, no address bar or tabs), and all the heavy work runs in the cloud. **Dev Kit** (desktop icon or VYOM menu)
shows Termux status with a one-tap download from F-Droid (Vyom offers to install the .apk when it finishes), terminal
commands, your TV's IP address for `adb connect`, and a shortcut to Developer options.
The Android SDK and Android Studio cannot be installed on the TV: build on your PC, then `adb install -r app-debug.apk`.

## 22. Safe mode
If Vyom crashes twice within two minutes, the next start runs in safe mode (no splash, no animations) so the home screen
can never get stuck in a crash loop. Settings shows the last problem. It switches itself off after two calm minutes.

