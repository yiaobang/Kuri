# Kuri

**SMS to Gmail · Automatic Forwarding**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md)

**Kuri** is a lightweight, personal, open-source Android utility built with **Kotlin** and **Jetpack Compose**. It runs quietly on a spare Android phone to automatically forward incoming SMS messages matching custom keywords directly to your Gmail inbox via SMTP—no third-party relay server required.

---

## Why Kuri?

Living abroad, keeping a domestic physical SIM card in a daily driver carries a real risk: **if the phone is lost or damaged overseas, replacing that SIM card immediately is nearly impossible**, which can lock you out of banking apps, social accounts, and essential services relying on SMS verification codes.

By leaving the physical SIM safely at home in a dedicated spare Android phone connected to Wi-Fi and power, **Kuri** quietly forwards incoming verification codes straight to your Gmail inbox—so you can receive codes anywhere without carrying the physical card around.

---

## Key Features

- **Direct Gmail SMTP Delivery**: Sends emails directly from your device to `smtp.gmail.com:465` (SSL) using a Google App Password.
- **Original Message Preservation**:
  - **Email Subject**: Sender's phone number (e.g., `+861069xxxx`).
  - **Email Body**: Exact original SMS text, appended with a clean SIM slot badge (`[SIM 1]`, `[SIM 2]`, or `[eSIM]`) and timestamp.
- **Multi-SIM & eSIM Identification**: Detects physical SIM slots and eSIM profiles via `SubscriptionManager` and labels each forwarded message accordingly.
- **Long SMS Concatenation**: Properly reassembles multi-part SMS PDUs before keyword matching and delivery.
- **Flexible Keyword Filtering**:
  - Pre-configured with common verification keywords (`验证码`, `確認コード`, `認証コード`, `verification code`).
  - Supports Unicode `NFKC` & case-insensitive matching, per-keyword toggles, or "Forward All" mode.
- **Reliable Offline Queue**: Backed by **Room 3** and **WorkManager** with exponential backoff retries on network failures and automatic recovery after device reboot (`BOOT_COMPLETED`).
- **Optional Safeguards**:
  - **Notification Listener Fallback**: Optional `NotificationListenerService` fallback for RCS / rich messages with deduplication.
  - **Low Battery Alert**: Sends a reminder email when battery drops below 15% (with a 12-hour cooldown).
- **Trilingual UI (EN / 中文 / 日本語)**: Defaults to the device's system language with instant in-app switching via `AppCompatDelegate`.

---

## Tech Stack

- **Language**: Kotlin 2.5.0
- **UI**: Jetpack Compose + Material 3 (Adaptive Light/Dark theme)
- **Persistence**: Room 3 (`androidx.room3.*`) + KSP
- **Background Tasks**: WorkManager (`work-runtime-ktx`)
- **Security**: Encrypted local credential storage (Android Keystore / Tink / EncryptedSharedPreferences)
- **Mail Transport**: `android-mail` (SMTP over SSL)

---

## Prerequisites & Setup

### 1. Generate a Gmail App Password
1. Enable **2-Step Verification** on the Google Account you plan to use as the **Sender Address**.
2. Go to **Google Account → Security → App passwords** (or search "App passwords" in account settings).
3. Create a new app password (e.g., named `Kuri`) and copy the **16-character password**.
4. Enter the **same Gmail address** as the Sender Address in Kuri, paste the 16-character password, and set your desired Destination Email(s).

### 2. Build & Install from Source

#### Option A: Use Your Own AI Assistant to Audit & Build (Recommended)
You don't have to configure everything manually—open this repository in **Android Studio**, **VS Code**, or any IDE with your own AI coding assistant, and send the following prompt:
> *"Please audit the source code in this Kuri repository to confirm there are no hidden network endpoints or malicious behaviors (only direct Gmail SMTP), inspect the Gradle/JDK/Android SDK configuration, adapt to my local environment if needed, and run `./gradlew assembleDebug` to build the APK."*

Once built, locate `app/build/outputs/apk/debug/app-debug.apk` and install it onto your spare phone via `adb install`.

#### Option B: Build Manually via Terminal
```bash
git clone [https://github.com/yiaobang/Kuri.git](https://github.com/yiaobang/Kuri.git)
cd Kuri
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk