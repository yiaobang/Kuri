<p align="center">
  <img src="kuri-rounded.png" width="96" alt="Kuri 图标">
</p>

# Kuri

**短信自动转发至邮箱（SMS to Email · Automatic Forwarding）**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md)

[![License: MIT](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android%208%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square)
[![Releases](https://img.shields.io/badge/download-GitHub%20Releases-blue?style=flat-square)](https://github.com/yiaobang/Kuri/releases)

> **开源可验证。** GitHub Releases 中的安装包由 GitHub Actions 直接从公开源码自动构建并签名（附带 `SHA256SUMS.txt` 校验文件），也可自行从源码编译安装。

---

## 为什么要做 Kuri？

长期身处国外时，如果把国内的实体 SIM 卡随身装在主力机里，一旦手机在海外丢失或损坏，**短期内几乎无法补办实体卡**，会导致银行卡、各类账号和绑定了国内手机号的 App 全部收不到短信验证码、陷入被动。

**Kuri** 的解决思路很简单：把实体 SIM 卡安全留在家里，插在一台长期连着 Wi-Fi 和电源的备用 Android 手机上，收到验证码短信后由手机直连 SMTP 自动转发到你的邮箱——**人在外面不用带实体卡，也能随时随地安全收码**。

---

## 界面预览

<p align="center">
  <img src="screenshots/cn-b.webp" width="900" alt="Kuri 概览页与设置页（简体中文）— 深色主题">
  <br>
  <sub><b>深色主题</b></sub>
</p>

<p align="center">
  <img src="screenshots/cn-w.webp" width="900" alt="Kuri 概览页与设置页（简体中文）— 浅色主题">
  <br>
  <sub><b>浅色主题</b></sub>
</p>

---

## 核心特性

- **手机直连 SMTP 发信**：使用服务商应用密码 / 授权码，直连 Gmail（`smtp.gmail.com`）、QQ（`smtp.qq.com`）或 163（`smtp.163.com`）的 465 端口（SSL），零第三方中转依赖。
- **原汁原味的邮件格式**：
  - **邮件标题**：默认使用备用机的设备型号（如 `Pixel 8`），可在「设置 → 邮件标题」中改为自定义标题。
  - **邮件正文**：保持原始短信内容原封不动，并清晰附带接收卡槽标记（`[SIM 1]`、`[SIM 2]`）与接收时间。
- **多卡槽识别**：自动识别接收卡槽序号并在记录与邮件中标注。
- **长短信自动拼接**：完整合并多片 PDU 短信后再进行关键词匹配与发送，避免长验证码被截断。
- **灵活的关键词过滤**：
  - 内置常见验证码关键词（`验证码`、`確認コード`、`認証コード`、`認証番号`、`verification code`、`one-time password`），支持自由增删与独立开关。
  - 支持大小写与全半角（Unicode `NFKC`）归一化匹配，也可一键切换「转发全部短信」。
- **弱网重试与持久化队列**：基于 **WorkManager** 的本地队列，断网自动指数退避重试，失败记录也可在首页手动重发；应用不会开机自启。
- **实用兜底与提醒**：
  - **通知监听兜底（可选）**：支持开启 `NotificationListenerService` 捕获 RCS / 富媒体短信通知，并与短信广播自动去重。
  - **备用机低电量提醒**：阈值可在 10%–50% 间调整（默认 15%），触发后自动发送提醒邮件（内置 12 小时防刷屏冷却）。
- **中 / 日 / 英三语支持**：默认跟随手机本地系统语言，支持在应用内随时热切换。

---

## 技术栈

- **开发语言**：Kotlin 2.5.0
- **界面框架**：Jetpack Compose + Material 3（浅色 / 深色自适应，冰蓝品牌配色）
- **本地存储**：Android Keystore 加密的 `EncryptedSharedPreferences`，以及用于日志、去重与统计的轻量本地文件存储
- **后台任务**：WorkManager（持久化队列 + 退避重试）与由用户手动控制的前台服务；无开机广播、无自动启动
- **邮件传输**：`android-mail`（SMTP over SSL，465 端口）
- **多语言**：`AppCompatDelegate`，支持应用内切换

---

## 使用前准备

备用手机需 **Android 8.0+（API 26）**；如选择从源码自行编译，还需准备 **JDK 25** 与 **Android SDK platform 37**。

### 1. 准备 SMTP 应用密码 / 授权码

1. 在 Kuri 中选择服务商：**Gmail**、**QQ** 或 **163**。
2. 在服务商处开启 SMTP 并生成应用密码 / 授权码（Gmail 需开启两步验证，QQ / 163 使用 SMTP 授权码）。
3. 在 Kuri 中填写发件邮箱、16 位以上的密码 / 授权码，以及一个或多个目的收件邮箱。
4. 点击「发送测试邮件」确认连通性，再开启转发。

### 2. 安装 Kuri

#### 方式一：从 GitHub Releases 下载安装（推荐普通用户）

1. 前往本仓库的 [GitHub Releases](https://github.com/yiaobang/Kuri/releases) 页面下载最新版 `Kuri-*.apk`。
2. 该安装包由 GitHub Actions 直接从本仓库公开源码自动构建并签名，同时附带 `SHA256SUMS.txt` 校验文件，可用于核对文件完整性。
3. 将 APK 传至备用 Android 手机并安装。

> **提示：** 由于本应用未上架 Google Play，安装独立签名的开源 APK 时，系统或 Play Protect 可能会弹出「未知来源」或风险提示，属于正常现象；确认下载来源为本仓库 Releases 后选择继续安装即可。

#### 方式二：从源码自行编译

如果你有更高的安全审计需求，希望使用自己的密钥库本地签名构建，可按以下方式编译安装：

- **小白 / 初次接触 Android 打包**：用你自己的 AI 编码助手打开本仓库，把下面这段提示词发给他，让他审计源码并代跑两个脚本：
  > *“请审计 Kuri 仓库源码，确认除了直连所选 SMTP 服务商外无其他网络请求或恶意逻辑；检查 JDK 25 / Android SDK 37 环境，然后按 README 运行 `create-keystore.bat` 和 `release.bat` 生成签名 APK。密钥库密码请先问我再填。”*
- **熟悉 Android 打包**：按下面步骤创建密钥库、配置 Gradle 并自行构建：

1. 克隆仓库：

```bash
git clone https://github.com/yiaobang/Kuri.git
cd Kuri
```

1. 用根目录自带的脚本生成密钥库（Windows）：

打开 `create-keystore.bat`，修改顶部几个可配置变量，保存后双击运行。脚本会在同目录生成 `kuri-release.jks`，并打印出需要写入 `local.properties` 的四行配置。

| 变量               | 说明                                   |
| ---------------- | ------------------------------------ |
| `KEYSTORE_FILE`  | 输出的 `.jks` 文件名，默认 `kuri-release.jks` |
| `KEY_ALIAS`      | 密钥库内的别名，默认 `kuri`                    |
| `STORE_PASSWORD` | 密钥库密码——**请替换示例值**                    |
| `KEY_PASSWORD`   | 私钥密码——**请替换示例值**                     |
| `KEY_VALIDITY`   | 有效期（天），默认 `10000`                    |
| `DNAME`          | 证书主体信息，`CN` / `O` 可按需修改              |

真正必须改的只有两个密码，其余保持默认即可。

1. 不需要手动改 `local.properties`：脚本会自动写入下面四行，保留已有的 `sdk.dir`；如果设置了 `ANDROID_HOME` / `ANDROID_SDK_ROOT`，也会自动写入 `sdk.dir`。两者都没设置时，请先用 Android Studio 打开一次项目（或手动设置 `sdk.dir`）再构建。相对路径按项目根目录解析：

```properties
release.storeFile=kuri-release.jks
release.storePassword=KuriDemo2026
release.keyAlias=kuri
release.keyPassword=KuriDemo2026
```

`local.properties` 与 `*.jks` 都已被 Git 忽略。请务必备份密钥库和密码；丢失后无法为同一应用签署后续更新。

1. 双击项目根目录的 `release.bat`。它会构建签名包并复制为同目录下的 `Kuri-release.apk`。如果提示签名配置缺失，请先运行 `create-keystore.bat`。

#### macOS / Linux

两个 `.bat` 脚本仅适用于 Windows。在 macOS / Linux 上，请用 JDK 自带的 `keytool` 手动创建密钥库（示例密码请替换）：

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

然后在项目根目录创建 `local.properties`，填入与上面一致的密码和自己的 SDK 路径：

```properties
sdk.dir=/path/to/Android/Sdk
release.storeFile=kuri-release.jks
release.storePassword=<your-store-password>
release.keyAlias=kuri
release.keyPassword=<your-key-password>
```

执行 `./gradlew assembleRelease`，签名包位于 `app/build/outputs/apk/release/app-release.apk`。

### 3. 备用手机上的权限配置（首次使用）

安装后打开 Kuri，查看首页的**环境自检**卡片：全部就绪时会自动收起为一行绿色成功提示；否则每一项未完成的检查都会显示「授予」或「打开设置」按钮。

| 检查项       | 用途                                    | 操作                      |
| --------- | ------------------------------------- | ----------------------- |
| 短信接收与读取权限 | 转发短信的核心权限（`RECEIVE_SMS` / `READ_SMS`） | 点击「授予」，或在系统设置中允许短信权限    |
| 手机状态权限    | 识别接收卡槽（`READ_PHONE_STATE`）          | 点击卡片中的「授予」              |
| 电池优化白名单   | 备用机锁屏闲置时保持转发不被系统冻结                    | 点击「打开设置」，为 Kuri 选择「不优化」 |
| 发件与收件邮箱配置 | 发件地址、应用密码 / 授权码、至少一个收件地址              | 打开「设置 → SMTP 配置」保存      |

Android 13+ 首次运行时请允许**通知**权限，以便前台服务显示运行状态。可选的**通知监听兜底**用于 RCS / 富媒体短信：先在「设置」中打开开关，再到 Android「设置 → 通知使用权」中允许 Kuri。应用不会开机自启，只有当前台服务开启时才会转发。
