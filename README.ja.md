# Kuri

**SMS を Gmail へ自動転送（SMS to Gmail · Automatic Forwarding）**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md)

**Kuri**（くり）は、**Kotlin** と **Jetpack Compose** で開発された、個人利用向けの軽量 Android バックグラウンドツールです。サブ機で受信した SMS のうち、指定したキーワードを含むメッセージを外部中継サーバーを介さず、端末から Gmail SMTP へ直接送信して自動転送します。

---

## 開発の背景（Why Kuri?）

海外で生活していると、母国の物理 SIM カードをメインスマホに入れたまま持ち歩くことには大きなリスクがあります。**万が一海外で端末を紛失・破損してしまうと、すぐに SIM カードを再発行することが難しく**、銀行アプリや各種サービスの SMS 認証コードが受け取れなくなってしまいます。

**Kuri** は、物理 SIM カードを自宅の Wi-Fi・電源に接続したサブ機に安全に保管したまま、届いた認証コードなどの SMS を端末から Gmail へ自動転送するために作られました。**物理カードを持ち歩かずに、どこにいても安全に認証コードを受け取ることができます。**

---

## 主な機能

- **Gmail SMTP ダイレクト送信**：Google アプリパスワードを使用し、端末から `smtp.gmail.com:465`（SSL）へ直接メールを送信します。
- **シンプルなメール形式**：
  - **件名（Subject）**：送信元の電話番号をそのまま使用（例：`+861069xxxx`）。
  - **本文（Body）**：受信した SMS 本文を改変せずに記載し、受信 SIM スロット表示（`[SIM 1]`、`[SIM 2]`、`[eSIM]`）および受信日時を付与します。
- **デュアル SIM・eSIM 識別**：`SubscriptionManager` を用いて物理 SIM スロット番号および eSIM を判別し、ラベル表示します。
- **長文 SMS（連結 PDU）対応**：複数パートに分割された長文 SMS を正しく結合してからキーワード判定・転送を行います。
- **柔軟なキーワードフィルタリング**：
  - 初期キーワード（`验证码`、`確認コード`、`認証コード`、`verification code`）を標準搭載し、自由に追加・削除・個別 ON/OFF が可能です。
  - 大文字・小文字および全角・半角の正規化（Unicode `NFKC`）に対応し、「すべての SMS を転送」モードへの切り替えも可能です。
- **オフライン再送キュー**：**Room 3** と **WorkManager** によりローカルキューを永続化。圏外・通信エラー時は指数バックオフで自動再送し、端末再起動後も処理を再開します（`BOOT_COMPLETED`）。
- **補助機能**：
  - **通知リスナー補助（任意）**：RCS などのリッチメッセージ向けに `NotificationListenerService` による補助検知（重複排除機能付き）を選択可能。
  - **バッテリー低下通知**：バッテリー残量が 15% 未満になった際、充電を促すアラートメールを自動送信します（12 時間のクールダウン付き）。
- **3言語対応（日本語 / 简体中文 / English）**：初回起動時は端末のシステム言語に自動追従し、アプリ内からいつでも切り替え可能です。

---

## 技術スタック

- **言語**：Kotlin 2.5.0
- **UI**：Jetpack Compose + Material 3（ライト／ダークテーマ対応）
- **データベース**：Room 3（`androidx.room3.*`）+ KSP
- **バックグラウンド処理**：WorkManager（`work-runtime-ktx`）
- **認証情報の暗号化保存**：Android Keystore / Tink / EncryptedSharedPreferences
- **メール送信**：`android-mail`（SMTP over SSL）

---

## セットアップ手順

### 1. Gmail の 16 桁アプリパスワードを取得する
1. **送信元**として使用する Google アカウントで **2 段階認証プロセス** を有効にします。
2. **Google アカウント管理 → セキュリティ → アプリパスワード** を開きます。
3. アプリ名（例：`Kuri`）を入力して **16 桁のアプリパスワード** を生成・コピーします。
4. Kuri の設定画面で**同じ Gmail アドレス**と 16 桁のパスワード、転送先の受信メールアドレスを入力し、「テストメールを送信」で疎通確認を行います。

### 2. ソースコードからビルド・インストール

#### 方法 A：ご自身の AI アシスタントでコード監査＆自動ビルド（推奨）
**Android Studio** や **VS Code** など、普段お使いの AI コーディングアシスタント搭載エディタで本リポジトリを開き、以下のプロンプトを送信してください：
> *「この Kuri リポジトリのソースコードを監査し、Gmail SMTP 以外への通信や不審な処理がないか確認してください。あわせて Gradle・JDK・Android SDK の設定を点検してローカル環境に適合させ、`./gradlew assembleDebug` を実行して APK をビルドしてください。」*

ビルド完了後、`app/build/outputs/apk/debug/app-debug.apk` を `adb install` でサブ機にインストールします。

#### 方法 B：ターミナルから手動でビルド
```bash
git clone [https://github.com/yiaobang/Kuri.git](https://github.com/yiaobang/Kuri.git)
cd Kuri
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk