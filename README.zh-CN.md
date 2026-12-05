# Kuri

**将短信自动转发至 Gmail（SMS to Gmail · Automatic Forwarding）**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md)

**Kuri** 是一款轻量、简洁的个人自用 Android 后台工具，基于 **Kotlin** 与 **Jetpack Compose** 开发。适合安装在备用手机上，当收到包含自定义关键词的短信时，无需任何第三方中转服务器，直接通过手机连接 Gmail SMTP 自动转发至你的指定邮箱。

---

## 为什么要做 Kuri？

长期身处国外时，如果把国内的实体 SIM 卡随身装在主力机里，一旦手机在海外丢失或损坏，**短期内几乎无法补办实体卡**，会导致银行卡、各类账号和绑定了国内手机号的 App 全部收不到短信验证码、陷入被动。

**Kuri** 的解决思路很简单：把实体 SIM 卡安全留在家里，插在一台长期连着 Wi-Fi 和电源的备用 Android 手机上，收到验证码短信后由手机直连 Gmail 自动转发到邮箱——**人在外面不用带实体卡，也能随时随地安全收码**。

---

## 核心特性

- **手机直连 Gmail SMTP**：使用 Google 应用专用密码直连 `smtp.gmail.com:465`（SSL）发信，零第三方中转依赖。
- **原汁原味的邮件格式**：
  - **邮件标题**：直接使用发件人号码（如 `+861069xxxx`）。
  - **邮件正文**：保持原始短信内容原封不动，并清晰附带接收卡槽标记（`[SIM 1]`、`[SIM 2]` 或 `[eSIM]`）与接收时间。
- **多卡槽与 eSIM 识别**：自动识别双卡槽序号及 eSIM 卡片并在记录与邮件中标注。
- **长短信自动拼接**：完整合并多片 PDU 短信后再进行关键词匹配与发送，避免长验证码被截断。
- **灵活的关键词过滤**：
  - 内置常见验证码关键词（`验证码`、`確認コード`、`認証コード`、`verification code`），支持自由增删与独立开关。
  - 支持大小写与全半角（Unicode `NFKC`）归一化匹配，也可一键切换「转发全部短信」。
- **弱网重试与持久化队列**：基于 **Room 3** 与 **WorkManager** 实现本地队列，断网自动指数退避重试，重启后自动恢复（`BOOT_COMPLETED`）。
- **实用兜底与提醒**：
  - **通知监听兜底（可选）**：支持开启 `NotificationListenerService` 捕获 RCS / 富媒体短信通知，并与短信广播自动去重。
  - **备用机低电量提醒**：电量低于 15% 时自动发送提醒邮件（内置 12 小时防刷屏冷却）。
- **中 / 日 / 英三语支持**：默认跟随手机本地系统语言，支持在应用内随时热切换。

---

## 技术栈

- **开发语言**：Kotlin 2.5.0
- **界面框架**：Jetpack Compose + Material 3（支持浅色 / 深色模式）
- **本地数据库**：Room 3（`androidx.room3.*`）+ KSP
- **后台调度**：WorkManager（`work-runtime-ktx`）
- **安全存储**：本地加密凭据存储（Android Keystore / Tink / EncryptedSharedPreferences）
- **邮件传输**：`android-mail`（SSL SMTP）

---

## 使用前准备

### 1. 获取 Gmail 16 位应用专用密码
1. 登录准备作为**发件人**的 Google 账号，确保已开启**两步验证（2-Step Verification）**。
2. 前往 **Google 账号 → 安全性 → 应用专用密码**（或在账号设置顶部直接搜索「应用专用密码」）。
3. 创建一个新应用名称（如 `Kuri`），生成并复制 **16 位应用专用密码**。
4. 在 Kuri 设置页填入**同一个 Gmail 发件地址**与该 16 位密码，填写目的收件邮箱，点击「发送测试邮件」验证连通性即可。

### 2. 自行编译与安装

#### 方式一：使用你自己的 AI 助手检查源码并自动打包（推荐）
你可以直接用 **Android Studio**、**VS Code** 或任意带 AI 编程助手的编辑器打开本仓库，发送下面这段提示词，让自己的 AI 帮你完成**安全审计 + 环境检查 + 自动出包**：
> *“请帮我审计当前 Kuri 仓库的全部源码，确认除了直连 Gmail SMTP 外没有任何隐藏网络请求或恶意逻辑；同时检查 Gradle、JDK 和 Android SDK 配置，自动适配我的本机环境并执行 `./gradlew assembleDebug` 打包出 APK，遇到报错请直接修复。”*

打包成功后，在 `app/build/outputs/apk/debug/app-debug.apk` 找到安装包，数据线连接备用机执行 `adb install` 即可安装。

#### 方式二：手动终端命令打包
```bash
git clone [https://github.com/yiaobang/Kuri.git](https://github.com/yiaobang/Kuri.git)
cd Kuri
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk