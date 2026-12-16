# Vyom: APK kaise download karein (simple guide)

Seedhi baat: APK is chat mein nahi ban sakta (yahan Android SDK nahi hai). Isliye 2 raaste hain.
**Raasta A** mein Android Studio nahi chahiye, GitHub free mein APK bana ke dega.

---

## Raasta A: GitHub se APK banwao (Android Studio nahi chahiye)

1. Chat se **Vyom-final.zip** download karo (file card par tap karo).
2. Zip ko PC par **Extract** karo. Andar ek `Vyom` folder milega.
3. github.com par free account banao, phir **New repository** > naam `vyom` > Create.
4. PC par **Command Prompt / Terminal** kholo, aur `Vyom` folder ke **andar** jaake yeh chalao
   (apna GitHub username daalo):

   ```
   cd Vyom
   git init
   git add .
   git commit -m "Vyom"
   git branch -M main
   git remote add origin https://github.com/APNA_USERNAME/vyom.git
   git push -u origin main
   ```
   (Git nahi hai to pehle git-scm.com se install kar lo.)

   Dhyan: repo ke **root** mein `app`, `build.gradle.kts`, `settings.gradle.kts` aur `.github` dikhne chahiye,
   `Vyom` naam ka ek aur folder nahi.
5. GitHub par repo ka **Actions** tab kholo. **Build Vyom APK** chal raha hoga (5 se 10 minute).
   Hari tick aa jaye to us run par click karo.
6. Neeche **Artifacts** mein **Vyom-debug-apk** par click karo. Ek zip download hoga, usse extract karo,
   andar **app-debug.apk** hai. Yehi aapki installable file hai.
7. Agar run par laal cross aaye: run kholo, laal step ka error text copy karo aur mujhe bhej do. Main fix kar dunga.

## TV par APK install kaise karein

**Tareeka 1 (sabse pakka, ADB):**
1. TV: Settings > System > About > "Android TV OS build" par 7 baar click. Phir Developer options mein **USB debugging** on.
2. PC aur TV ek hi Wi-Fi par rakho. TV ka IP: Settings > Network & Internet > Wi-Fi.
3. PC par: `adb connect TV_IP:5555` phir `adb install -r app-debug.apk`

**Tareeka 2 (bina PC ke):** `app-debug.apk` ko Google Drive ya pen drive mein daalo, TV par "File Commander" ya
"X-plore" jaisa file manager install karo, apk kholo, aur "Install unknown apps" allow karo.

Install ke baad **VYOM** app kholo, setup guide khud aa jayega. Home screen banane ke liye `SETUP.md` ka step 6 dekho.

---

## Raasta B: Android Studio se (agar PC par hai)
1. Zip extract karo, Android Studio mein **File > Open** > `Vyom` folder.
2. Sync khatam hone do (pehli baar internet chahiye).
3. **Build > Build APK(s)**. File yahan milegi: `app/build/outputs/apk/debug/app-debug.apk`
4. Phir upar wala "TV par install" karo.

---

Yeh APK "debug" version hai, apne TV par chalane ke liye bilkul theek hai.
