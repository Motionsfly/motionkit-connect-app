# MotionKit Connect — Android App (by Motionsfly)

Ye ek native Android app hai jo aapke **MotionKit plugin ke Connect tab** se phone ko connect
karta hai — bilkul wahi kaam jo abhi browser me QR kholne pe hota hai, bas ab ek proper
installed app ki tarah, MotionKit branding ke saath.

**Kaise kaam karta hai:**
1. App khulti hai → **Scan QR to Connect** button.
2. Camera se aap MotionKit → Connect tab ka QR scan karte ho.
3. App us QR ka URL (`http://<ip>:47810/?s=...` ya remote `https://<relay>/m/?s=...`) ko
   ek full-screen WebView me khol deta hai.
4. Aapka maujooda `mobile.html` hi chalta hai — live preview, trackpad, remote, shortcuts,
   files, drawing, wireless import — sab kuch waisa ka waisa, app ke andar.

> Browser wala QR system bhi pehle jaisa chalta rahega. Ye app uske **alawa** ek extra
> installable option hai.

- App name: **MotionKit Connect**
- Package: `com.motionsfly.motionkit.connect`
- minSdk 24 (Android 7+), targetSdk 34

---

## Aapko APK kaise milega — 2 tarike (dono ready hain)

APK ko compile + sign karna zaroori hota hai. Niche dono tarike diye hain — koi bhi ek use karo.

### Tarika 1 — GitHub pe auto-build (sabse aasaan, kuch install nahi karna)

1. [github.com](https://github.com) pe ek **naya PRIVATE repo** banao, naam: `motionkit-connect-app`
   (⚠️ private rakhna — isme aapki signing key committed hai).
2. Is folder ko us repo me push karo:
   ```bash
   cd MotionKitConnect
   git init
   git add .
   git commit -m "MotionKit Connect app"
   git branch -M main
   git remote add origin https://github.com/<aapka-username>/motionkit-connect-app.git
   git push -u origin main
   ```
3. Repo ke **Actions** tab me jao → "Build MotionKit Connect APK" workflow apne aap chal
   jaayega (ya "Run workflow" dabao).
4. Build complete hone pe, us run ke niche **Artifacts** → **MotionKit-Connect-APK**
   download karo. Andar `MotionKit-Connect.apk` hai.
5. Wo `.apk` phone me bhejo aur tap karke install karo.

> Har baar code update karke push karoge, GitHub naya APK bana dega — same signing key se,
> isliye update purane ke upar hi install ho jaayega.

### Tarika 2 — Apne PC pe build (android-tools aapke paas pehle se hai)

**Sabse smooth:** is folder ko **Android Studio** me kholo (File → Open → ye folder) aur
green **Run** dabao, ya **Build → Build APK(s)**. APK yahan banega:
`app/build/outputs/apk/release/app-release.apk`

**Ya command line se** (Java 17+ aur Android SDK PATH me hona chahiye):
- Windows: `build-windows.bat` pe double-click.
- Mac/Linux: `./build-mac-linux.sh`

Build ke baad `MotionKit-Connect.apk` isi folder me copy ho jaata hai.

---

## Phone me install

1. `.apk` file phone me copy karo (USB / WhatsApp / Drive / email).
2. Tap karo → "Unknown sources / Is source ko allow karo" aaye to allow kar do (sirf pehli baar).
3. Install → MotionKit Connect icon app drawer me aa jaayega.
4. Kholo → Scan QR → desktop ka Connect QR scan → connect!

> Pehli baar camera permission maangega (QR scan ke liye) — Allow karo.
> Local (LAN) mode me phone aur computer **same Wi-Fi** pe hone chahiye.

---

## Signing key (zaroori baat)

`motionsfly-release.jks` + `keystore.properties` isi project me hain — yahi aapki app ki
**permanent signing key** hai. 
- Ise **safe backup** rakho. Future me saare updates isi key se sign hone chahiye, warna
  update purane app ke upar install nahi hoga (pehle uninstall karna padega).
- Agar repo GitHub pe daal rahe ho to **private** hi rakhna.
- Password badalna ho to `keystore.properties` me change karke nayi key bana lena.

---

## Project structure

```
MotionKitConnect/
├─ app/
│  ├─ build.gradle.kts              # app config, deps, signing
│  └─ src/main/
│     ├─ AndroidManifest.xml
│     ├─ java/com/motionsfly/motionkit/connect/
│     │   ├─ MainActivity.kt        # branded landing + Scan button
│     │   ├─ ScannerActivity.kt     # CameraX + ZXing QR scanner
│     │   └─ ConnectActivity.kt     # full-screen WebView (loads mobile.html)
│     └─ res/                       # layouts, colors, theme, launcher icons
├─ .github/workflows/build-apk.yml  # GitHub auto-build
├─ build-windows.bat                # local 1-click build (Windows)
├─ build-mac-linux.sh               # local build (Mac/Linux)
├─ motionsfly-release.jks           # signing key (keep safe / private)
├─ keystore.properties
├─ gradlew / gradlew.bat / gradle/  # Gradle wrapper (8.7)
└─ settings.gradle.kts, build.gradle.kts
```

Versions: Gradle 8.7 · Android Gradle Plugin 8.5.2 · Kotlin 1.9.24 · JDK 17.
