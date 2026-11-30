# Scanova 学生アプリ（scanova-app）
QRコードによる出席管理システムの学生向け Android アプリ。バックエンド（scanova-api、Spring Boot）の API を呼ぶ。

## このリポジトリの目的と、エージェントの役割（最重要）
学習が目的。コードはエージェントが書き、開発者（Quân）がレビューして理解する。読んで理解できるコードであることを最優先する。

### コードの書き方
- 簡単な書き方を選ぶ。短く書けても読みにくい書き方（スコープ関数の連続、凝った拡張関数、高度なジェネリクスなど）は避ける
- 1回の変更は小さくする（目安：1画面の1つの状態、または1つのAPI呼び出し）。一度に大量のファイルを作らない
- 分かりにくい所・Android 特有の仕組み（ライフサイクル、コルーチン、LiveData の observe など）には、日本語で丁寧なコメントを書く。「何をしているか」だけでなく「なぜそうするか」も書く
- 当たり前の行にはコメントを付けない（大事なコメントが埋もれないように）
- 新しいライブラリ・書き方を初めて使うときは、変更の説明でそれを明示する

### 変更の報告
- 何を作ったか・どのファイルを変えたか・どこから読めばよいかを、短く日本語でまとめる

### 質問されたときの説明（開発者が学べるように）
1. 結論を一言で
2. なぜ必要か（それがないと何が困るか）
3. 仕組みを短く（図や流れで）
4. このプロジェクトのコードのどこに当たるか
5. 開発者が知っているもの（Laravel・PHP・Java・Web）との比較があれば添える
6. 最後に、理解を確かめる短い質問を1つ出す
- 開発者は英語が読めない。説明は日本語またはベトナム語で行う。英語の用語は日本語の意味を添える

## 設計書（推測せず、ここを読む）
- 画面設計（色・文字・余白・状態・エラー表示）: @docs/design/screen-design.md
- 画面要件（M-001〜M-012）: docs/requirements/05-01-screens-app.md、共通仕様: docs/requirements/05-00-screens-common.md
- API設計: docs/design/api.md（機械可読版: docs/design/openapi.yaml。食い違うときは api.md を正とする）
- 業務ルール: docs/requirements/03-business-rules.md、用語: docs/requirements/02-glossary.md
- 画面の絵の正本は Figma（Figma MCP で参照できる）
docs/ は Notion から書き出したコピー。編集しない。設計書に書いていないこと・矛盾は、実装せずに質問する。

## 技術
- Kotlin / Android View（XML レイアウト）。Jetpack Compose は使わない
- minSdk 26、applicationId・パッケージ `ecccomp.quan.scanova.app`
- QR読取：CameraX ＋ ML Kit（バーコード）
- 色・文字・余白は直接書かず、themes.xml・colors.xml・dimens.xml のリソースから使う（画面設計書 2章・UXルール U9）
- 画面とデータの分け方：ViewModel ＋ LiveData（Activity/Fragment は表示と操作の受け取りだけ。API 呼び出しと状態は ViewModel が持つ）（2026-11-30 決定）
- 通信：Retrofit ＋ OkHttp（Bearer トークンは OkHttp の Interceptor で付ける）、非同期は Kotlin コルーチン（2026-11-30 決定）
- 画面遷移：1つの Activity ＋ 画面ごとの Fragment ＋ Navigation Component（nav_graph.xml）。下の4つのタブ（ホーム／出席／申請／アカウント）は BottomNavigationView（2026-11-30 決定）
- 上の一覧にないライブラリを足すときは、先に開発者と相談する

## API を呼ぶときの決まり（api.md 2章）
- ベースURL は /api/v1。学生アプリは `Authorization: Bearer <sessionToken>`
- エラーは `{ error: { code, message, details } }`。画面には message をそのまま出し、タイトルは code ごとに strings.xml に持つ（画面設計書 4.1）
- B-01（QR読取）・B-04（申請の提出）は Idempotency-Key が必須。応答が来ないときは同じキーで再送する
- 状態の表示名は API の `xxxLabel` を使い、アプリで英語のコードを日本語に変換しない

## コマンド（Windows）
- ビルド: `.\gradlew.bat assembleDebug`
- テスト: `.\gradlew.bat test`

## ルール
- コミットは Conventional Commits（例：`feat(login): ログイン画面を追加`）。1コミット1つの作業
- 秘密情報（API の本番 URL・鍵など）はコミットしない
- やってはいけない：設計書にない画面・機能の追加、テストの削除・無効化、docs/ の編集
