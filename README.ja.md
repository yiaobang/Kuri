<p align="center">
  <img src="kuri-rounded.png" width="96" alt="Kuri アイコン">
</p>

# Kuri

**SMS をメールへ自動転送（SMS to Email · Automatic Forwarding）**

[English](README.md) | [简体中文](README.zh-CN.md) | [日本語](README.ja.md)

[![License: MIT](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android%208%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square)
[![Releases](https://img.shields.io/badge/download-GitHub%20Releases-blue?style=flat-square)](https://github.com/yiaobang/Kuri/releases)

> **オープンソース・検証可能。** GitHub Releases の APK は公開ソースから GitHub Actions によって自動ビルド・署名されており（`SHA256SUMS.txt` 同梱）、ご自身でソースからビルドしてインストールすることもできます。

---

## 開発の背景（Why Kuri?）

海外で生活していると、母国の物理 SIM カードをメインスマホに入れたまま持ち歩くことには大きなリスクがあります。**万が一海外で端末を紛失・破損してしまうと、すぐに SIM カードを再発行することが難しく**、銀行アプリや各種サービスの SMS 認証コードが受け取れなくなってしまいます。

**Kuri** は、物理 SIM カードを自宅の Wi-Fi・電源に接続したサブ機に安全に保管したまま、届いた認証コードなどの SMS を端末からメールへ自動転送するために作られました。**物理カードを持ち歩かずに、どこにいても安全に認証コードを受け取ることができます。**

---

## スクリーンショット

<p align="center">
  <img src="screenshots/ja-b.webp" width="900" alt="Kuri の概要画面と設定画面（日本語）— ダークテーマ">
  <br>
  <sub><b>ダークテーマ</b></sub>
</p>

<p align="center">
  <img src="screenshots/ja-w.webp" width="900" alt="Kuri の概要画面と設定画面（日本語）— ライトテーマ">
  <br>
  <sub><b>ライトテーマ</b></sub>
</p>

---

## 主な機能

- **SMTP ダイレクト送信**：サービスのアプリパスワード / 認証コードを使用し、Gmail（`smtp.gmail.com`）、QQ（`smtp.qq.com`）、163（`smtp.163.com`）の 465 番ポート（SSL）へ端末から直接メールを送信します。中継サーバーは不要です。
- **シンプルなメール形式**：
  - **件名（Subject）**：既定ではサブ機の端末モデル（例：`Pixel 8`）。「設定 → メール件名」からカスタム件名に変更できます。
  - **本文（Body）**：受信した SMS 本文を改変せずに記載し、受信 SIM スロット表示（`[SIM 1]`、`[SIM 2]`）および受信日時を付与します。
- **SIM スロット識別**：`SubscriptionManager` を用いて受信 SIM スロット番号を判別し、ラベル表示します。
- **長文 SMS（連結 PDU）対応**：複数パートに分割された長文 SMS を正しく結合してからキーワード判定・転送を行います。
- **柔軟なキーワードフィルタリング**：
  - 初期キーワード（`验证码`、`確認コード`、`認証コード`、`認証番号`、`verification code`、`one-time password`）を標準搭載し、自由に追加・削除・個別 ON/OFF が可能です。
  - 大文字・小文字および全角・半角の正規化（Unicode `NFKC`）に対応し、「すべての SMS を転送」モードへの切り替えも可能です。
- **オフライン再送キュー**：**WorkManager** による永続化キューで、通信エラー時は指数バックオフで自動再送。失敗した送信はホーム画面から手動再送も可能です。アプリは起動時に自動開始しません。
- **補助機能**：
  - **通知リスナー補助（任意）**：RCS などのリッチメッセージ向けに `NotificationListenerService` による補助検知（重複排除機能付き）を選択可能。
  - **バッテリー低下通知**：しきい値を 10%〜50% の範囲で設定可能（既定 15%）。トリガー時に警告メールを自動送信し、12 時間のクールダウンを設けています。
- **3言語対応（日本語 / 简体中文 / English）**：初回起動時は端末のシステム言語に自動追従し、アプリ内からいつでも切り替え可能です。

---

## 技術スタック

- **言語**：Kotlin 2.5.0
- **UI**：Jetpack Compose + Material 3（ライト／ダークテーマ自動追従、アイスブルーのブランドカラー）
- **データ保存**：Android Keystore で暗号化された `EncryptedSharedPreferences` と、ログ・重複排除・統計用の軽量ローカルファイルストア
- **バックグラウンド処理**：WorkManager（永続キュー + バックオフ再送）とユーザーが手動で操作するフォアグラウンドサービス。起動時自動開始は行いません。
- **メール送信**：`android-mail`（SMTP over SSL、465 番ポート）
- **多言語化**：`AppCompatDelegate` によるアプリ内言語切り替え

---

## セットアップ手順

サブ機は **Android 8.0 以上（API 26+）** が必要です。ソースから自分でビルドする場合は、**JDK 25** と **Android SDK platform 37** も必要です。

### 1. SMTP のアプリパスワード / 認証コードを準備する

1. Kuri で服务商を選択します：**Gmail**、**QQ**、または **163**。
2. サービス側で SMTP を有効にし、アプリパスワード / 認証コードを発行します（Gmail は 2 段階認証が必要、QQ / 163 は SMTP 認証コードを使用）。
3. Kuri に送信元メールアドレス、16 桁以上のパスワード / 認証コード、転送先メールアドレスを入力します。
4. 「テストメールを送信」で疎通確認してから、転送を有効にしてください。

### 2. Kuri をインストールする

#### 方法 1：GitHub Releases からダウンロード（一般ユーザー向け・推奨）

1. 本リポジトリの [GitHub Releases](https://github.com/yiaobang/Kuri/releases) ページから最新版の `Kuri-*.apk` をダウンロードします。
2. 公開されている APK は、本リポジトリの公開ソースから GitHub Actions によって自動ビルド・署名されたもので、ファイル整合性を検証できる `SHA256SUMS.txt` も同梱されています。
3. APK をサブ機の Android 端末に転送してインストールします。

> **ご注意：** Google Play 未公開の独自署名オープンソース APK をインストールする際、Android システムや Play Protect から提供元不明アプリの警告が表示される場合がありますが、これは正常な挙動です。本リポジトリの Releases から取得したファイルであることを確認のうえ、インストールを続行してください。

#### 方法 2：ソースから自分でビルドする

より高いセキュリティ監査要件があり、ご自身のキーストアで署名してビルドしたい場合は、ローカルでビルドできます：

- **ビルドに慣れていない場合**：AI コーディングアシスタントで本リポジトリを開き、以下のプロンプトを送ると、ソース監査と 2 つのスクリプト実行を任せられます：
  > *「Kuri リポジトリのソースを監査し、選択した SMTP プロバイダーへの直接送信以外に通信や不審な処理がないか確認してください。JDK 25 / Android SDK 37 の設定を確認したうえで、README に従って `create-keystore.bat` と `release.bat` を実行し、署名済み APK を作成してください。キーストアのパスワードは事前に私に確認してください。」*
- **自分でビルドしたい場合**：以下の手順でキーストアを作成し、Gradle を設定してビルドしてください：

1. リポジトリをクローンします：

```bash
git clone https://github.com/yiaobang/Kuri.git
cd Kuri
```

2. 同梱のスクリプトでキーストアを生成します（Windows）：

`create-keystore.bat` を開き、先頭の設定変数を自分の値に変更して保存し、ダブルクリックで実行してください。スクリプトと同じ場所に `kuri-release.jks` を生成し、`local.properties` に書く 4 行を表示します。

| 変数 | 内容 |
| --- | --- |
| `KEYSTORE_FILE` | 出力する `.jks` ファイル名。既定は `kuri-release.jks` |
| `KEY_ALIAS` | キーストア内のエイリアス。既定は `kuri` |
| `STORE_PASSWORD` | キーストアのパスワード——**例の値を変更してください** |
| `KEY_PASSWORD` | 秘密鍵のパスワード——**例の値を変更してください** |
| `KEY_VALIDITY` | 有効期間（日数）。既定は `10000` |
| `DNAME` | 証明書の主体情報。`CN` / `O` は任意で変更可 |

必ず変更が必要なのは 2 つのパスワードだけです。他は既定値のままで構いません。

3. `local.properties` は手動で編集する必要はありません。スクリプトが以下の 4 行を書き込み、既存の `sdk.dir` は保持します。さらに `ANDROID_HOME` / `ANDROID_SDK_ROOT` が設定されていれば `sdk.dir` も自動で書き込みます。どちらも未設定の場合は、事前に Android Studio で一度プロジェクトを開く（または `sdk.dir` を手動設定する）必要があります。相対パスはプロジェクトルート基準です：

```properties
release.storeFile=kuri-release.jks
release.storePassword=KuriDemo2026
release.keyAlias=kuri
release.keyPassword=KuriDemo2026
```

`local.properties` と `*.jks` は Git 管理対象外です。キーストアとパスワードは必ずバックアップしてください。失くすと同じアプリの更新版に署名できません。

4. プロジェクトルートの `release.bat` をダブルクリックします。署名済み APK をビルドし、スクリプトと同じ場所に `Kuri-release.apk` としてコピーします。署名設定が見つからない場合は、先に `create-keystore.bat` を実行してください。

#### macOS / Linux

2 つの `.bat` スクリプトは Windows 専用です。macOS / Linux では、JDK 同梱の `keytool` でキーストアを手動作成してください（例のパスワードは変更してください）：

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

続いてプロジェクトルートに `local.properties` を作成し、同じパスワードと自分の SDK パスを記述します：

```properties
sdk.dir=/path/to/Android/Sdk
release.storeFile=kuri-release.jks
release.storePassword=<your-store-password>
release.keyAlias=kuri
release.keyPassword=<your-key-password>
```

`./gradlew assembleRelease` でビルドします。署名済み APK は `app/build/outputs/apk/release/app-release.apk` にあります。

### 3. サブ機での権限設定（初回）

インストール後、Kuri を開いてホーム画面の**環境チェック**カードを確認してください。すべて整うと緑の成功行に折りたたまれます。未設定の項目には「許可」または「設定を開く」ボタンが表示されます。

| チェック項目 | 用途 | 操作 |
| --- | --- | --- |
| SMS の受信・読み取り権限 | 転送の中核（`RECEIVE_SMS` / `READ_SMS`） | 「許可」をタップ、またはシステム設定で SMS 権限を許可 |
| 端末情報（電話の状態）権限 | 受信 SIM スロットの判別（`READ_PHONE_STATE`） | カード内の「許可」をタップ |
| バッテリー最適化の除外 | サブ機が待機中でも転送を継続するため | 「設定を開く」をタップし、Kuri を「最適化しない」に設定 |
| 送信元・転送先メールの設定 | 送信元アドレス、アプリパスワード / 認証コード、転送先アドレス | 「設定 → SMTP 設定」で保存 |

Android 13 以降では、フォアグラウンドサービスが状態を表示できるよう、初回に**通知**権限を許可してください。RCS / リッチメッセージ向けの**通知リスナー補助**は任意で、「設定」でスイッチを入れた後、Android の「設定 → 通知へのアクセス」で Kuri を有効にする必要があります。アプリは起動時に自動開始せず、フォアグラウンドサービスがオンの間だけ転送します。
