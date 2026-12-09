<p align="center">
  <img src="kuri-rounded.png" width="96" alt="Kuri logo">
</p>

# Kuri

**SMS to Email · Automatic Forwarding**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md)

[![License: MIT](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android%208%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square)
[![Releases](https://img.shields.io/badge/download-GitHub%20Releases-blue?style=flat-square)](https://github.com/yiaobang/Kuri/releases)

> **Open-source & verifiable.** Prebuilt Release APKs are automatically built and signed by GitHub Actions directly from public source (with `SHA256SUMS.txt`), or you can build from source yourself.

---

## Why Kuri?

Living abroad, keeping a domestic physical SIM card in a daily driver carries a real risk: **if the phone is lost or damaged overseas, replacing that SIM card immediately is nearly impossible**, which can lock you out of banking apps, social accounts, and essential services relying on SMS verification codes.

By leaving the physical SIM safely at home in a dedicated spare Android phone connected to Wi-Fi and power, **Kuri** quietly forwards incoming verification codes straight to your inbox—so you can receive codes anywhere without carrying the physical card around.

---

## Screenshots

<p align="center">
  <img src="screenshots/en-b.webp" width="900" alt="Kuri overview and settings screens in English — dark theme">
  <br>
  <sub><b>Dark theme</b></sub>
</p>

<p align="center">
  <img src="screenshots/en-w.webp" width="900" alt="Kuri overview and settings screens in English — light theme">
  <br>
  <sub><b>Light theme</b></sub>
</p>

---

## Key Features

- **Direct SMTP Delivery**: Sends directly from your device to Gmail (`smtp.gmail.com`), QQ (`smtp.qq.com`) or 163 (`smtp.163.com`) over SSL on port 465 using a provider app password / authorization code—no relay server.
- **Original Message Preservation**:
  - **Email Subject**: Defaults to the spare phone's device model (e.g., `Pixel 8`); switch to a custom subject in **Settings → Email subject**.
  - **Email Body**: Exact original SMS text, appended with a clean SIM slot badge (`[SIM 1]`, `[SIM 2]`) and timestamp.
- **Multi-SIM Identification**: Detects the source SIM slot via `SubscriptionManager` and labels each forwarded message accordingly.
- **Long SMS Concatenation**: Properly reassembles multi-part SMS PDUs before keyword matching and delivery.
- **Flexible Keyword Filtering**:
  - Built-in verification keywords (`验证码`, `確認コード`, `認証コード`, `認証番号`, `verification code`, `one-time password`), fully editable with per-keyword toggles.
  - Unicode `NFKC` and case-insensitive matching, or a one-tap **Forward All** mode.
- **Durable Offline Queue**: WorkManager-backed persistent queue with exponential backoff; failed deliveries can also be retried from the home screen. The app never auto-starts at boot.
- **Optional Safeguards**:
  - **Notification Listener Fallback**: Optional `NotificationListenerService` fallback for RCS / rich messages with deduplication.
  - **Low Battery Alert**: Configurable 10–50% threshold (default 15%) with a 12-hour cooldown.
- **Trilingual UI (EN / 简体中文 / 日本語)**: Defaults to the device's system language with instant in-app switching via `AppCompatDelegate`.

---

## Tech Stack

- **Language**: Kotlin 2.5.0
- **UI**: Jetpack Compose + Material 3 (adaptive light/dark theme, ice-blue brand palette)
- **Persistence**: Android Keystore-backed `EncryptedSharedPreferences` plus lightweight on-device file stores for logs, deduplication, and stats
- **Background Work**: WorkManager (durable queue, backoff) and a user-controlled foreground service; no boot receiver or auto-start
- **Mail Transport**: `android-mail` (SMTP over SSL, port 465)
- **Localization**: `AppCompatDelegate` with in-app language switching

---

## Prerequisites & Setup

The spare phone needs **Android 8.0+ (API 26)**. If you choose to build from source, you will also need **JDK 25** and **Android SDK platform 37**.

### 1. Prepare an SMTP app password

1. Pick a provider in Kuri: **Gmail**, **QQ**, or **163**.
2. Enable SMTP access and generate a provider app password / authorization code. Gmail requires 2-Step Verification; QQ and 163 use SMTP authorization codes.
3. In Kuri, enter that sender address, the 16+ character credential, and one or more destination email addresses.
4. Tap **Send test email** to verify delivery before enabling forwarding.

### 2. Install Kuri

#### Option 1: Download from GitHub Releases (Recommended)

1. Go to the [GitHub Releases](https://github.com/yiaobang/Kuri/releases) page and download the latest `Kuri-*.apk`.
2. Every release APK is automatically built and signed by GitHub Actions directly from this repository's public source code, and comes with a `SHA256SUMS.txt` file so you can verify file integrity.
3. Transfer the APK to your spare Android phone and install it.

> **Note:** Because Kuri is not published on Google Play, Android or Play Protect may show an "unknown source" or "unrecognized app" warning when installing an independently signed open-source APK. This is expected—confirm the file came from this repository's Releases and choose to continue installing.

#### Option 2: Build from Source

If you prefer to audit the code and sign the APK with your own keystore, you can build locally:

- **New to Android builds?** Open this repository in your AI coding assistant and send it this prompt; it can audit the source and run the two scripts for you:
  > *"Audit this Kuri repository to confirm there are no hidden network endpoints or malicious behaviors (only direct SMTP to the selected provider), verify the JDK 25 / Android SDK 37 setup, then run `create-keystore.bat` and `release.bat` to produce a signed APK. Ask me before choosing keystore passwords."*
- **Comfortable with the command line?** Follow the steps below to create your own keystore, configure Gradle, and build:

1. Clone the repository:

```bash
git clone https://github.com/yiaobang/Kuri.git
cd Kuri
```

2. Generate the keystore with the bundled script (Windows):

Edit the configurable variables at the top of `create-keystore.bat`, save, then double-click the file. It creates `kuri-release.jks` next to the script and prints the four `local.properties` lines you need.

| Variable | Meaning |
| --- | --- |
| `KEYSTORE_FILE` | Output `.jks` filename; default `kuri-release.jks` |
| `KEY_ALIAS` | Alias inside the keystore; default `kuri` |
| `STORE_PASSWORD` | Keystore password — **replace the example** |
| `KEY_PASSWORD` | Private key password — **replace the example** |
| `KEY_VALIDITY` | Validity in days; default `10000` |
| `DNAME` | Certificate subject; adjust `CN` / `O` if you like |

Only the two passwords really need changing; the rest can stay as-is.

3. You don't need to edit `local.properties` manually: the script writes these four lines there, preserves any existing `sdk.dir`, and writes `sdk.dir` itself when `ANDROID_HOME` / `ANDROID_SDK_ROOT` is set. If neither is set, open the project once in Android Studio (or set `sdk.dir` manually) before building. Relative paths are resolved from the project root:

```properties
release.storeFile=kuri-release.jks
release.storePassword=KuriDemo2026
release.keyAlias=kuri
release.keyPassword=KuriDemo2026
```

`local.properties` and `*.jks` are gitignored. Back up the keystore and passwords—if you lose them, you cannot sign future updates of the same app.

4. Double-click `release.bat` in the project root. It builds the signed APK and copies it to `Kuri-release.apk` next to the script. If the signing config is missing, run `create-keystore.bat` first.

#### macOS / Linux

The two `.bat` scripts are Windows-only. On macOS or Linux, create the keystore manually with the `keytool` bundled with your JDK (replace both example passwords):

```bash
keytool -genkeypair -v \
  -keystore kuri-release.jks \
  -alias kuri \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -storepass '<your-store-password>' \
  -keypass '<your-key-password>' \
  -dname "CN=Kuri, OU=Personal, O=Kuri, L=Unknown, ST=Unknown, C=CN"
```

Then create `local.properties` in the project root with the matching values and your SDK path:

```properties
sdk.dir=/path/to/Android/Sdk
release.storeFile=kuri-release.jks
release.storePassword=<your-store-password>
release.keyAlias=kuri
release.keyPassword=<your-key-password>
```

Build with `./gradlew assembleRelease`; the signed APK is at `app/build/outputs/apk/release/app-release.apk`.

### 3. Grant permissions on the spare phone (first run)

After installing, open Kuri and check the **Environment checks** card on the home screen. When everything is ready it collapses into a single green success line; otherwise each pending item shows a **Grant** or **Open settings** action.

| Check | Why it is needed | What to do |
| --- | --- | --- |
| SMS receive & read | Core forwarding (`RECEIVE_SMS` / `READ_SMS`) | Tap **Grant**, or allow SMS permission in system Settings |
| Phone state | Labels the source SIM slot (`READ_PHONE_STATE`) | Tap **Grant** in the card |
| Battery optimization whitelist | Keeps forwarding alive while the spare phone is idle | Tap **Open settings** and choose "Don't optimize" for Kuri |
| Sender & recipient configuration | Sender address, app password / authorization code, at least one recipient | Open **Settings → SMTP configuration** and save |

On Android 13+, allow **Notifications** when prompted so the foreground service can show its status. The optional **notification listener fallback** for RCS / rich messages is switched on in **Settings**, then must be enabled for Kuri under Android **Settings → Notification access**. Kuri never auto-starts at boot: forwarding runs only while the foreground service is on.
