package com.micklab.pdf.ui.docs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.micklab.pdf.R
import com.micklab.pdf.ui.common.SectionCard
import com.micklab.pdf.ui.common.ToolScaffold
import com.micklab.pdf.ui.navigation.PdfDestination

/** Static in-app documents (manual / privacy / licenses), each copyable to the clipboard. */
@Composable
fun DocumentScreen(destination: PdfDestination, onBack: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val lang = LocalConfiguration.current.locales[0].language
    val text = documentText(destination, lang)

    ToolScaffold(title = stringResource(destination.titleRes), onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedButton(onClick = { clipboard.setText(AnnotatedString(text)) }) {
                Icon(Icons.Default.ContentCopy, null)
                Text("  " + stringResource(R.string.doc_copy_body))
            }
            SectionCard(title = stringResource(destination.titleRes)) {
                Text(text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun documentText(destination: PdfDestination, lang: String): String = when (destination) {
    PdfDestination.MANUAL -> manualForLang(lang)
    PdfDestination.PRIVACY -> privacyForLang(lang)
    PdfDestination.LICENSES -> licensesForLang(lang)
    else -> ""
}

private fun manualForLang(lang: String) = when (lang) {
    "ja" -> MANUAL
    "fr" -> MANUAL_FR
    "de" -> MANUAL_DE
    "es" -> MANUAL_ES
    "it" -> MANUAL_IT
    "pt" -> MANUAL_PT
    "zh" -> MANUAL_ZH
    "ko" -> MANUAL_KO
    else -> MANUAL_EN
}

private fun privacyForLang(lang: String) = when (lang) {
    "ja" -> PRIVACY
    "fr" -> PRIVACY_FR
    "de" -> PRIVACY_DE
    "es" -> PRIVACY_ES
    "it" -> PRIVACY_IT
    "pt" -> PRIVACY_PT
    "zh" -> PRIVACY_ZH
    "ko" -> PRIVACY_KO
    else -> PRIVACY_EN
}

private fun licensesForLang(lang: String) = when (lang) {
    "ja" -> LICENSES
    "fr" -> LICENSES_FR
    "de" -> LICENSES_DE
    "es" -> LICENSES_ES
    "it" -> LICENSES_IT
    "pt" -> LICENSES_PT
    "zh" -> LICENSES_ZH
    "ko" -> LICENSES_KO
    else -> LICENSES_EN
}

private val MANUAL = """
■ 操作マニュアル

── はじめに ──
・このアプリは Android 端末を「OCR API サーバー」にします。PDF や画像を HTTP で送ると、認識した文字を JSON で返します。OCR は端末内（Tesseract / PaddleOCR / ローカル LLM Vision）で実行します。
・ホームは上から「OCR API サーバー（状態・開始/停止・ポート・接続先）」「OCR / AI-OCR」「PDF 変換と構成」「PDF 作成と編集」「環境設定」「処理状況 / ログ」の順に並びます。2 つ目以降は見出しをタップすると開閉します。
・最初に「環境設定 → OCR 設定・モデル管理」で使う言語の OCR モデルをダウンロードしてください（初回のみ通信）。モデルが未取得のまま起動すると設定画面への案内が表示されます（「今後表示しない」で非表示にできます）。
・広告はありません。

── OCR API サーバー ──
■ 開始と停止
1) ホーム最上部の「API を開始」をタップします。状態が「稼働中」になり、接続先（例: http://192.168.1.10:8765/ocr）が表示されます。タップでコピーできます。
2) 同じ端末の他アプリは http://127.0.0.1:<ポート>、同じ Wi-Fi の PC・他端末は http://<端末IP>:<ポート> で接続します。
3) 停止は「API を停止」、通知の「停止」、またはアプリごと止める「終了」です。
・ポート（既定 8765）は停止中に変更できます。
・「処理状況 / ログ」に開始・停止・リクエスト・エラーの履歴が表示されます（「クリア」で消去）。

■ 常時稼働
・一度開始すると、アプリを閉じても通知付きのバックグラウンドサービスとして動き続けます。プロセス終了・タスクのスワイプ削除・端末再起動の後も自動で再開し、ウォッチドッグが停止を検知して復帰させます。
・止まるのは「API を停止」「終了」、通知の「停止」、他アプリからの STOP_SERVICE を受けたときだけです。
・ホームの「バッテリー最適化から除外する」を許可すると、スリープ中の応答と自動復帰が安定します。
・OCR 処理中は WakeLock と Wi-Fi ロックを保持するため、画面オフでも処理は継続します。
・稼働中であることを示すため通知権限が必要です（Android 13 以降）。

■ 他アプリからの開始/停止（Intent）
他アプリから次の明示的 Intent を送ると、画面を開かずに API を開始/停止できます。Android 11 以降は呼び出し側の AndroidManifest.xml に <queries><package android:name="com.micklab.pdf"/></queries> が必要です。
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  （任意: int extra "port"、1024〜65535。省略時は保存済みポート）
  STOP : action = com.micklab.pdf.STOP_SERVICE
  送り方: startForegroundService(intent)（呼び出し側が画面表示中であること）
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
・メーカー独自の自動起動制限（例: ZTE/Nubia の AutoLaunch）でサービスの直接起動が拒否される端末では、透明な起動用 Activity を使います。
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE（任意: int extra "port"）を startActivity(intent) で送ります。画面は表示されずすぐ閉じます。
・起動の確認は GET /health で行えます。

■ エンドポイント
  POST http://<端末IP>:<ポート>/ocr
  POST http://127.0.0.1:<ポート>/ocr  （端末内からの場合）
  GET  http://<端末IP>:<ポート>/health  → {"status":"ok"}

■ リクエスト形式
  Content-Type: multipart/form-data
  フィールド:
    file   (必須)   画像（PNG/JPEG/WebP/BMP）または PDF
    engine (省略可) tesseract（既定）| paddleocr | llm
    lang   (省略可) 言語コード。カンマ区切りで複数指定可（既定: eng）
             例: eng / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (省略可) PDF のレンダリング解像度 36〜600（既定 150）
  ※ 指定した engine と lang のモデルを事前にダウンロードしておく必要があります。engine=llm は LLM の接続設定が必要です。

■ レスポンス（成功時 HTTP 200, application/json）
  {
    "pages": [
      {
        "page": 1,
        "text": "認識されたテキスト",
        "confidence": 0.92,
        "source": "OCR",
        "width": 1080,
        "height": 2400,
        "blocks": [
          { "text": "1 行分のテキスト", "confidence": 0.95,
            "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } }
        ]
      }
    ],
    "engine": "Tesseract",
    "languages": ["jpn", "eng"],
    "dpi": 150,
    "pageCount": 1
  }
・blocks は認識した行ごとのテキストと位置です。box は OCR した画像（width × height。PDF は dpi でレンダリングした後のサイズ）上のピクセル座標で、原点は左上です。
・Tesseract と PaddleOCR は box を返します。位置を持たない LLM Vision では box を省略します。

■ エラーレスポンス
  HTTP 400: {"error":"Missing 'file' field"}    — file フィールドが未指定
  HTTP 400: {"error":"Could not decode image"}  — 画像デコード失敗
  HTTP 400: {"error":"Unknown engine: xxx"}     — engine 名が不正
  HTTP 500: {"error":"..."}                     — OCR 処理エラー

■ 使用例（curl）
# 画像を英語 Tesseract で OCR
curl -X POST http://192.168.1.10:8765/ocr -F "file=@document.jpg" -F "lang=eng"

# PDF を日本語+英語で OCR（複数ページ、300 dpi）
curl -X POST http://192.168.1.10:8765/ocr -F "file=@scan.pdf;type=application/pdf" -F "lang=jpn,eng" -F "dpi=300"

# 縦書きの日本語を PaddleOCR で
curl -X POST http://192.168.1.10:8765/ocr -F "file=@tategaki.png" -F "engine=paddleocr" -F "lang=jpn_vert"

# LLM Vision（LLM 設定済みの場合）
curl -X POST http://127.0.0.1:8765/ocr -F "file=@image.jpg" -F "engine=llm" -F "lang=jpn"

■ Python 使用例
import requests

with open("document.pdf", "rb") as f:
    resp = requests.post(
        "http://192.168.1.10:8765/ocr",
        files={"file": ("document.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "jpn,eng"},
    )
for page in resp.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ 注意事項
・API に認証はありません。信頼できるローカルネットワーク内でのみ使用し、インターネットには公開しないでください。
・大きな PDF は処理に時間がかかります（1 ページあたり数秒〜数十秒）。
・端末メーカー独自の省電力機能による強制停止からは復帰できない場合があります。その場合はアプリを開くと再開します。

── OCR / AI-OCR（画面から実行）──
・OCR / テキスト抽出: PDF・画像から文字を抽出します。埋め込みテキスト（元からある文字）と OCR を区別し、JSON でも出力します。大きな文書はバックグラウンド実行が可能です。
  - Tesseract（軽量）: 日本語・日本語（縦書き）・英語・中国語（簡体/繁体）・韓国語・ギリシャ語・ロシア語・アラビア語・ヘブライ語・数式
  - PaddleOCR（高品質）: 日本語・日本語（縦書き）・英語・中国語（簡体/繁体）・韓国語・ロシア語（キリル文字）・アラビア語
・PDF サマリ（要約）: ファイル全体・ページごとを LLM で要約します。「OCR→LLM」または「Vision（ページ画像を直接 LLM へ）」を選べます。
・AI プロンプト: 任意の指示（例: 要点を箇条書きに）で、全体またはページごとに LLM 処理します（OCR→LLM / Vision）。
・LLM は既定でコンパニオンアプリ（com.micklab.llama）の端末内サーバーに接続し、停止していれば自動で起動を試みます。Ollama / OpenAI 互換サーバーも指定できます。

── PDF 変換と構成 ──
・入力ファイルは読み取りのみで、元ファイルは変更しません。結果は常に新しいファイルとして保存します。
・出力先は各画面の「出力先」で選べます。未指定なら端末の「Download/PDFToolkit」に保存します。
・分解（ページ抽出）: 抽出するページを選び、1 つにまとめる／ページごとに分ける、を選んで出力。
・統合（結合）: 複数の PDF を選び、順序を整えて 1 つに結合します。
・並べ替え: サムネイルをドラッグしてページ順を入れ替え、新しい PDF として保存します。
・PDF 画像化: 各ページを PNG / JPEG に変換します。DPI を指定できます。
・画像 → PDF 化: 複数の画像を選び、順序を指定して 1 つの PDF にまとめます。

── PDF 作成と編集 ──
1) 「PDF を選択」で PDF を開くか、「白紙から新規作成」で用紙サイズ・背景色を指定して空ページを作成します。PDF の仕様上、テキストの追加・変更・移動でフォントや書式が元と変わる場合がある旨の注意が表示されます。
2) プレビュー下部の「◀ 前／次 ▶」でページを移動します。「ページを追加・挿入」で白紙ページをこのページの前／後・末尾に挿入、「このページを削除」で削除できます。
3) テキスト: 文字を入力（改行可）→ サイズ・色・スタイル・フォントを選び「追加」。ドラッグで移動します。
4) 画像: 画像を選ぶと配置されます。ドラッグで移動、拡大縮小・回転できます。
5) 図形: 四角／楕円、枠線色・塗り・線の太さを選び、キャンバス上をドラッグして描きます。
6) 描画: ブラシの色・太さを選び、フリーハンドで描きます。
7) 背景: 色を選び「適用」でページ全体に背景色を敷きます。
8) 既存の文字を編集: プレビュー上の文字をタップして選択し、「置換後の文」を入力するか「元の文字を削除」を選びます。サイズ・色・スタイル・フォントも変更できます。明示的に変更しない限り元の書式を引き継ぎます。
9) レイヤー: 追加・編集した項目が一覧表示されます。タップで選択、▲▼で重なり順の変更、× で削除。
10) 「決定」で一時 PDF に反映して実際の見た目でプレビューを更新します。「適用して保存」で最終的な PDF を出力します。未保存のまま戻ると確認が表示されます。
※ 書体は Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2（すべて SIL OFL）から選べます。選択時に初回のみダウンロードし、以後はオフラインで使えます。アラビア語・ヘブライ語（右→左）は自動で連結整形・双方向並べ替えを行います。

── 環境設定 ──
・OCR 設定・モデル管理: Tesseract / PaddleOCR の言語モデル、編集用フォントの取得、LLM の接続 URL・モデル選択・接続確認。
・言語: アプリの表示言語を切り替えます。
・操作マニュアル / プライバシーポリシー / 権利表記: 本ドキュメント類（各画面で本文をコピーできます）。

── 通信について ──
・OCR と PDF 処理は端末内で完結します。通信するのは「OCR モデル・フォントの初回ダウンロード」「LLM 利用時の設定サーバーへの送信（既定は端末内 127.0.0.1）」「OCR API への接続（受信）」だけです。広告・トラッキングはありません。
""".trimIndent()

private val PRIVACY = """
■ プライバシーポリシー

・本アプリの PDF・画像・OCR の処理は、原則として端末内で完結します。ファイルの内容を当方のサーバへ送信・収集することはありません。
・OCR API サーバーを有効にした場合、端末内の他アプリや LAN 上の機器から送られたファイルを端末内で処理し、結果を送信元へ返します。受け取ったファイルは処理後に破棄し、保存や当方への送信は行いません。API に認証はないため、信頼できるネットワークでのみ有効にしてください。
・ネットワーク通信を行うのは次の場合のみです:
  - OCR モデル（Tesseract / PaddleOCR）やフォントの初回ダウンロード。
  - LLM（Vision・サマリ・AI プロンプト・engine=llm）を利用する場合の、設定した LLM サーバへのリクエスト。既定の接続先は端末内(127.0.0.1)ですが、外部サーバを指定した場合はページ画像や抽出テキストがそのサーバへ送信されます。送信先はご自身の設定に依存します。
  - OCR API サーバーへの接続の受け付けと応答。
・入力ファイルは読み取りのみで、元ファイルを書き換えることはありません。出力は常に新規ファイルとして作成します。
・広告は表示しません。広告 ID の取得、アプリ独自の解析・トラッキングも行いません。

ご不明点はアプリ提供元へお問い合わせください。
""".trimIndent()

private val LICENSES = """
■ 権利表記・オープンソースライセンス

本アプリは以下のオープンソースソフトウェア/フォントを利用しています。各ライセンスの全文は各プロジェクトの配布物をご参照ください。

・Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
・Tesseract OCR (tesseract4android) — Apache License 2.0
・ONNX Runtime (onnxruntime-android) — MIT License
・PaddleOCR モデル (PP-OCR / RapidOCR 配布) — Apache License 2.0
・フォント（すべて SIL Open Font License 1.1）:
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
・AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
・Dagger Hilt — Apache License 2.0
・Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
・Coil — Apache License 2.0

上記フォントはいずれも SIL OFL 1.1 に基づき、アプリへの同梱および PDF への埋め込み（有償アプリを含む）が許諾されています。
""".trimIndent()

private val MANUAL_EN = """
■ User Manual

── Getting started ──
• This app turns your Android device into an "OCR API server". Send it a PDF or an image over HTTP and it returns the recognized text as JSON. OCR runs on the device (Tesseract / PaddleOCR / local LLM Vision).
• The home screen shows, from top to bottom: "OCR API server (status, start/stop, port, endpoints)", "OCR / AI-OCR", "Convert & compose PDF", "Create & edit PDF", "Settings" and "Processing status / log". Tap a heading (from the second one on) to expand or collapse it.
• First, download the OCR models for the languages you need under "Settings → OCR settings and models" (one-time download). If no model is present at launch, a prompt offers to open Settings (dismissable with "don't show again").
• The app contains no ads.

── OCR API server ──
■ Start and stop
1) Tap "Start API" at the top of the home screen. The status becomes "running" and the endpoint (e.g. http://192.168.1.10:8765/ocr) is shown; tap it to copy.
2) Other apps on the same device use http://127.0.0.1:<port>; PCs and devices on the same Wi-Fi use http://<device-IP>:<port>.
3) Stop it with "Stop API", "Stop" on the notification, or "Exit" (quits the app as well).
• The port (default 8765) can be changed while the API is stopped.
• "Processing status / log" lists start, stop, request and error events ("Clear" empties it).

■ Always on
• Once started it keeps running as a background service with a notification after you close the app. It resumes after the process is killed, the task is swiped away or the device reboots, and a watchdog brings it back if it stops.
• It only stops on "Stop API", "Exit", "Stop" on the notification, or a STOP_SERVICE Intent from another app.
• Allow "Exempt from battery optimization" on the home screen for reliable responses during sleep and reliable auto-recovery.
• A wake lock and Wi-Fi lock are held while a request is processed, so OCR continues with the screen off.
• Notification permission is needed to show that the server is running (Android 13+).

■ Starting/stopping from another app (Intent)
Another app can start/stop the API without opening this screen by sending this explicit Intent. On Android 11+ the caller's AndroidManifest.xml needs <queries><package android:name="com.micklab.pdf"/></queries>.
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (optional int extra "port", 1024-65535; the saved port if omitted)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  Send with startForegroundService(intent) (the caller must be in the foreground).
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
• On devices whose vendor auto-start control (e.g. ZTE/Nubia "AutoLaunch") blocks starting the service directly, use the invisible launcher Activity instead:
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  Send action = com.micklab.pdf.START_SERVICE (optional int extra "port") with startActivity(intent). Nothing is shown; it closes immediately.
• Use GET /health to confirm it is up.

■ Endpoints
  POST http://<device-IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr   (from the same device)
  GET  http://<device-IP>:<port>/health  → {"status":"ok"}

■ Request format
  Content-Type: multipart/form-data
  Fields:
    file   (required) Image (PNG/JPEG/WebP/BMP) or PDF
    engine (optional) tesseract (default) | paddleocr | llm
    lang   (optional) Language code(s), comma-separated (default: eng)
             e.g. eng / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (optional) PDF render resolution 36-600 (default 150)
  Note: the models for the chosen engine and languages must be downloaded first. engine=llm requires the LLM connection settings.

■ Response (HTTP 200, application/json)
  {
    "pages": [
      {
        "page": 1,
        "text": "Recognized text here",
        "confidence": 0.92,
        "source": "OCR",
        "width": 1080,
        "height": 2400,
        "blocks": [
          { "text": "One line of text", "confidence": 0.95,
            "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } }
        ]
      }
    ],
    "engine": "Tesseract",
    "languages": ["eng"],
    "dpi": 150,
    "pageCount": 1
  }
• blocks lists each recognized line with its text and position. box is in pixels on the OCR'd image (width × height; for PDFs, the size after rendering at dpi), origin top-left.
• Tesseract and PaddleOCR return box; LLM Vision has no positions, so box is omitted.

■ Error responses
  HTTP 400: {"error":"Missing 'file' field"}    — no file field
  HTTP 400: {"error":"Could not decode image"}  — invalid image data
  HTTP 400: {"error":"Unknown engine: xxx"}     — bad engine name
  HTTP 500: {"error":"..."}                     — OCR processing error

■ Examples (curl)
# OCR an image with English Tesseract
curl -X POST http://192.168.1.10:8765/ocr -F "file=@document.jpg" -F "lang=eng"

# OCR a multi-page PDF in Japanese+English at 300 dpi
curl -X POST http://192.168.1.10:8765/ocr -F "file=@scan.pdf;type=application/pdf" -F "lang=jpn,eng" -F "dpi=300"

# PaddleOCR with Simplified Chinese
curl -X POST http://192.168.1.10:8765/ocr -F "file=@chinese.png" -F "engine=paddleocr" -F "lang=chi_sim"

# LLM Vision (requires the LLM to be configured)
curl -X POST http://127.0.0.1:8765/ocr -F "file=@image.jpg" -F "engine=llm" -F "lang=eng"

■ Python example
import requests

with open("document.pdf", "rb") as f:
    resp = requests.post(
        "http://192.168.1.10:8765/ocr",
        files={"file": ("document.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"},
    )
for page in resp.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ Notes
• The API has no authentication. Use it only on trusted local networks and never expose it to the internet.
• Large PDFs take time (a few seconds to tens of seconds per page).
• A force-stop by a vendor-specific battery manager may not be recoverable; opening the app starts it again.

── OCR / AI-OCR (run from the app) ──
• OCR / text extraction: extract text from PDFs/images. Embedded text (already in the file) and OCR text are distinguished and can be exported as JSON. Large documents can run in the background.
  - Tesseract (lightweight): Japanese, Japanese (vertical), English, Chinese (Simplified/Traditional), Korean, Greek, Russian, Arabic, Hebrew, math
  - PaddleOCR (higher quality): Japanese, Japanese (vertical), English, Chinese (Simplified/Traditional), Korean, Russian (Cyrillic), Arabic
• PDF summary: summarize the whole file or each page with an LLM, via "OCR→LLM" or "Vision (page images sent directly to the LLM)".
• AI prompt: run your own instruction (e.g. "list the key points") over the whole file or each page (OCR→LLM / Vision).
• By default the LLM is the on-device server of the companion app (com.micklab.llama); if it is down, the app tries to start it. Ollama / OpenAI-compatible servers can also be set.

── Convert & compose PDF ──
• Input files are read-only; the original is never modified. Results are always saved as new files.
• Choose the location in each screen's "Output folder". If unset, files go to "Download/PDFToolkit" on the device.
• Split (extract pages): select pages, then combine into one PDF or one PDF per page.
• Merge: choose several PDFs, set the order, and combine them into one.
• Reorder: drag thumbnails to change the page order and save as a new PDF.
• PDF to images: convert each page to PNG / JPEG at a chosen DPI.
• Images to PDF: choose several images, set the order, and combine into one PDF.

── Create & edit PDF ──
1) Open a PDF with "Choose PDF", or create a blank page with "Start from blank" (page size and background color). A notice explains that, due to the PDF format, adding/changing/moving text may change fonts or formatting.
2) Move between pages with "◀ Prev / Next ▶". "Add / insert page" inserts a blank page before/after the current page or at the end; "Delete this page" removes it.
3) Text: type text (line breaks allowed), choose size/color/style/font and tap "Add". Drag to move.
4) Image: choose an image to place it. Drag to move; resize and rotate.
5) Shape: choose rectangle/ellipse, stroke color, fill and stroke width, then drag on the canvas.
6) Draw: choose brush color and width and draw freehand.
7) Background: choose a color and "Apply" to fill the whole page.
8) Edit existing text: tap text in the preview to select it, then enter "Replacement text" or choose "Delete original text". Size, color, style and font can also be changed; the original formatting is kept unless you change it.
9) Layers: added/edited items are listed. Tap to select, ▲▼ to change stacking order, × to delete.
10) "Apply" bakes the edits into a temporary PDF and refreshes the preview; "Apply and save" writes the final PDF. Leaving with unsaved edits asks for confirmation.
* Fonts: Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (all SIL OFL). Each downloads once when first selected and then works offline. Arabic and Hebrew (right-to-left) are shaped and reordered automatically.

── Settings ──
• OCR settings and models: download Tesseract / PaddleOCR language models and editing fonts; set the LLM connection URL and model, and test the connection.
• Language: switch the app's display language.
• User manual / Privacy policy / Licenses: these documents (you can copy the text on each screen).

── Network use ──
• OCR and PDF processing run on the device. The network is used only for the first download of OCR models / fonts, requests to the configured LLM server (default: 127.0.0.1 on the device), and incoming connections to the OCR API. There are no ads and no tracking.
""".trimIndent()

private val PRIVACY_EN = """
■ Privacy Policy

• This app's PDF, image, and OCR processing complete on the device as a rule. File contents are never sent to or collected by our servers.
• When the OCR API server is enabled, files sent by other apps on the device or by devices on the LAN are processed on the device and the result is returned to the sender. Received files are discarded after processing; they are not stored or sent to us. The API has no authentication, so enable it only on networks you trust.
• Network communication happens only in these cases:
  - The first download of OCR models (Tesseract / PaddleOCR) or fonts.
  - Requests to the LLM server you configured when using an LLM (Vision, summary, AI prompt, engine=llm). The default endpoint is on-device (127.0.0.1), but if you specify an external server, page images and extracted text are sent to that server. The destination depends on your own settings.
  - Accepting and answering connections to the OCR API server.
• Input files are read-only; the original file is never rewritten. Output is always created as a new file.
• The app shows no ads. It does not collect the advertising ID and performs no analytics or tracking.

For questions, please contact the app provider.
""".trimIndent()

private val LICENSES_EN = """
■ Credits and Open-Source Licenses

This app uses the following open-source software/fonts. For the full text of each license, please refer to each project's distribution.

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• PaddleOCR models (PP-OCR / distributed via RapidOCR) — Apache License 2.0
• Fonts (all SIL Open Font License 1.1):
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

The fonts above are bundled in the app and embedded into PDFs under SIL OFL 1.1 (including in a paid app).
""".trimIndent()

// ── French ────────────────────────────────────────────────────────────────────

private val MANUAL_FR = """
■ Manuel d'utilisation

── Prise en main ──
• Cette application transforme votre appareil Android en « serveur API OCR » : envoyez un PDF ou une image en HTTP, le texte reconnu est renvoyé en JSON. L'OCR s'exécute sur l'appareil (Tesseract / PaddleOCR / LLM Vision local).
• L'accueil affiche de haut en bas : « Serveur API OCR (état, démarrer/arrêter, port, points de terminaison) », « OCR / AI-OCR », « Convertir et composer un PDF », « Créer et modifier un PDF », « Paramètres » et « État du traitement / journal ».
• Téléchargez d'abord les modèles OCR des langues voulues dans « Paramètres → Paramètres OCR et modèles » (une seule fois).
• L'application ne contient aucune publicité.

── Serveur API OCR ──
■ Démarrer / arrêter
1) Appuyez sur « Démarrer l'API » en haut de l'accueil. Le point de terminaison (ex. http://192.168.1.10:8765/ocr) s'affiche ; appuyez pour le copier.
2) Depuis le même appareil : http://127.0.0.1:<port> ; depuis le même Wi-Fi : http://<IP-appareil>:<port>.
3) Arrêt : « Arrêter l'API », « Arrêter » dans la notification, ou « Quitter ». Le port (8765 par défaut) se modifie à l'arrêt. « État du traitement / journal » liste les démarrages, requêtes et erreurs.

■ Toujours actif
• Une fois démarré, il tourne en arrière-plan (avec notification) et reprend après fermeture de l'appli, arrêt du processus ou redémarrage ; un watchdog le relance s'il s'arrête.
• Activez « Exclure de l'optimisation de la batterie » pour plus de fiabilité. Pendant une requête, l'appareil reste éveillé (OCR même écran éteint).

■ Démarrer / arrêter depuis une autre application (Intent)
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (int extra "port", 1024-65535)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  startForegroundService(intent)  /  <queries><package android:name="com.micklab.pdf"/></queries>
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
  Si le constructeur bloque le démarrage direct du service (ex. ZTE/Nubia « AutoLaunch »), utilisez l'Activity de lancement invisible :
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE (int extra "port")  →  startActivity(intent)

■ Points de terminaison
  POST http://<IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr
  GET  http://<IP>:<port>/health  → {"status":"ok"}

■ Requête (champs)
  Content-Type: multipart/form-data
    file   (obligatoire)  image (PNG/JPEG/WebP/BMP) / PDF
    engine (optionnel)  tesseract (défaut) | paddleocr | llm
    lang   (optionnel)  eng (défaut) / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (optionnel)  36-600 (défaut 150, PDF)

■ Réponse (HTTP 200)
  { "pages": [ { "page": 1, "text": "...", "confidence": 0.92, "source": "OCR",
                 "width": 1080, "height": 2400,
                 "blocks": [ { "text": "...", "confidence": 0.95,
                               "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } } ] } ],
    "engine": "Tesseract", "languages": ["eng"], "dpi": 150, "pageCount": 1 }
• blocks : texte et position de chaque ligne. box est en pixels sur l'image OCR (width × height ; pour un PDF, taille après rendu à dpi), origine en haut à gauche. LLM Vision n'a pas de position : box est omis.
■ Erreurs: HTTP 400 / 500 + {"error":"..."}

■ curl
curl -X POST http://192.168.1.10:8765/ocr -F "file=@doc.pdf" -F "lang=eng" -F "dpi=300"
curl -X POST http://192.168.1.10:8765/ocr -F "file=@img.png" -F "engine=paddleocr" -F "lang=chi_sim"

■ Python
import requests
with open("doc.pdf", "rb") as f:
    r = requests.post("http://192.168.1.10:8765/ocr",
        files={"file": ("doc.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"})
for page in r.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ Remarques
• Pas d'authentification : utilisez l'API uniquement sur un réseau local de confiance, jamais exposée à Internet.
• Les gros PDFs prennent du temps (quelques secondes à quelques dizaines de secondes par page).

── OCR / AI-OCR (depuis l'application) ──
• OCR / Extraction de texte : distingue le texte intégré et le texte OCR, export JSON, exécution en arrière-plan possible.
  - Tesseract : japonais (horizontal/vertical), anglais, chinois (simplifié/traditionnel), coréen, grec, russe, arabe, hébreu, maths
  - PaddleOCR : japonais (horizontal/vertical), anglais, chinois (simplifié/traditionnel), coréen, russe (cyrillique), arabe
• Résumé PDF et Prompt IA : traitement LLM du fichier entier ou page par page (OCR→LLM / Vision).
• Par défaut, le LLM est le serveur local de l'application compagnon (com.micklab.llama), démarré automatiquement si besoin. Ollama / compatible OpenAI également possibles.

── Convertir et composer un PDF ──
• L'original n'est jamais modifié ; les résultats sont enregistrés comme nouveaux fichiers (par défaut « Download/PDFToolkit »).
• Scinder, Fusionner, Réorganiser, PDF en images (PNG/JPEG, DPI), Images en PDF.

── Créer et modifier un PDF ──
• Ouvrez un PDF ou partez d'une page vierge. Ajoutez texte, images, formes, dessin et fond ; modifiez ou supprimez le texte existant ; gérez les calques (sélection, ordre, suppression).
• « Ajouter / insérer une page » et « Supprimer cette page » gèrent les pages. « Appliquer et enregistrer » produit le PDF final.
• Polices : Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (SIL OFL). Téléchargées à la première sélection, puis hors ligne. Arabe et hébreu (droite à gauche) mis en forme automatiquement.

── Paramètres ──
• Paramètres OCR et modèles : modèles Tesseract / PaddleOCR, polices, connexion LLM.
• Langue : langue d'affichage de l'application.
• Manuel / Politique de confidentialité / Licences (texte copiable).

── Réseau ──
• Le réseau sert uniquement au premier téléchargement des modèles/polices, aux requêtes vers le serveur LLM configuré (127.0.0.1 par défaut) et aux connexions entrantes vers l'API OCR. Ni publicité ni suivi.
""".trimIndent()

private val PRIVACY_FR = """
■ Politique de confidentialité

• Le traitement des PDFs, images et OCR s'effectue en principe sur l'appareil. Le contenu des fichiers n'est jamais envoyé à nos serveurs ni collecté.
• Lorsque le serveur API OCR est activé, les fichiers envoyés par d'autres applications ou par des appareils du réseau local sont traités sur l'appareil et le résultat est renvoyé à l'expéditeur. Ils sont supprimés après traitement et ne nous sont jamais transmis. L'API n'a pas d'authentification : ne l'activez que sur un réseau de confiance.
• Les communications réseau n'ont lieu que dans les cas suivants :
  - Premier téléchargement des modèles OCR (Tesseract / PaddleOCR) ou des polices.
  - Requêtes vers le serveur LLM configuré (Vision, résumé, prompt IA, engine=llm). Par défaut sur l'appareil (127.0.0.1) ; si vous indiquez un serveur externe, les images de page et le texte extrait lui sont envoyés.
  - Réception et réponse aux connexions vers le serveur API OCR.
• Les fichiers source sont en lecture seule ; la sortie est toujours un nouveau fichier.
• Aucune publicité, aucune collecte de l'identifiant publicitaire, aucune analyse ni aucun suivi.

Pour toute question, veuillez contacter le fournisseur de l'application.
""".trimIndent()

private val LICENSES_FR = """
■ Crédits et licences open-source

Cette application utilise les logiciels open-source et polices suivants. Pour le texte complet de chaque licence, veuillez consulter la distribution de chaque projet.

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• Modèles PaddleOCR (PP-OCR / distribués via RapidOCR) — Apache License 2.0
• Polices (toutes sous SIL Open Font License 1.1) :
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

Les polices ci-dessus sont intégrées dans l'application et incorporées dans les PDFs sous SIL OFL 1.1 (y compris dans une application payante).
""".trimIndent()

// ── German ────────────────────────────────────────────────────────────────────

private val MANUAL_DE = """
■ Bedienungsanleitung

── Erste Schritte ──
• Diese App macht Ihr Android-Gerät zum „OCR-API-Server“: Senden Sie ein PDF oder Bild per HTTP und erhalten Sie den erkannten Text als JSON. Die OCR läuft auf dem Gerät (Tesseract / PaddleOCR / lokales LLM Vision).
• Die Startseite zeigt von oben: „OCR-API-Server (Status, Start/Stopp, Port, Endpunkte)“, „OCR / AI-OCR“, „PDF konvertieren und zusammenstellen“, „PDF erstellen und bearbeiten“, „Einstellungen“ und „Verarbeitungsstatus / Protokoll“.
• Laden Sie zuerst die OCR-Modelle der benötigten Sprachen unter „Einstellungen → OCR-Einstellungen und Modelle“ (einmalig).
• Die App enthält keine Werbung.

── OCR-API-Server ──
■ Starten / Stoppen
1) Tippen Sie oben auf der Startseite auf „API starten“. Der Endpunkt (z. B. http://192.168.1.10:8765/ocr) wird angezeigt; Tippen kopiert ihn.
2) Vom selben Gerät: http://127.0.0.1:<Port>; aus demselben WLAN: http://<Geräte-IP>:<Port>.
3) Stoppen: „API stoppen“, „Stopp“ in der Benachrichtigung oder „Beenden“. Der Port (Standard 8765) ist im gestoppten Zustand änderbar. „Verarbeitungsstatus / Protokoll“ listet Starts, Anfragen und Fehler.

■ Dauerbetrieb
• Einmal gestartet läuft er im Hintergrund (mit Benachrichtigung) und startet nach Schließen der App, Prozessende oder Neustart automatisch neu; ein Watchdog holt ihn zurück.
• „Von der Akkuoptimierung ausnehmen“ erhöht die Zuverlässigkeit. Während einer Anfrage bleibt das Gerät wach (OCR auch bei ausgeschaltetem Bildschirm).

■ Start / Stopp aus anderen Apps (Intent)
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (int extra "port", 1024-65535)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  startForegroundService(intent)  /  <queries><package android:name="com.micklab.pdf"/></queries>
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
  Blockiert der Hersteller den direkten Dienststart (z. B. ZTE/Nubia „AutoLaunch“), die unsichtbare Start-Activity verwenden:
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE (int extra "port")  →  startActivity(intent)

■ Endpunkte
  POST http://<IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr
  GET  http://<IP>:<port>/health  → {"status":"ok"}

■ Anfrage (Felder)
  Content-Type: multipart/form-data
    file   (Pflicht)  image (PNG/JPEG/WebP/BMP) / PDF
    engine (optional)  tesseract (Standard) | paddleocr | llm
    lang   (optional)  eng (Standard) / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (optional)  36-600 (Standard 150, PDF)

■ Antwort (HTTP 200)
  { "pages": [ { "page": 1, "text": "...", "confidence": 0.92, "source": "OCR",
                 "width": 1080, "height": 2400,
                 "blocks": [ { "text": "...", "confidence": 0.95,
                               "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } } ] } ],
    "engine": "Tesseract", "languages": ["eng"], "dpi": 150, "pageCount": 1 }
• blocks: Text und Position jeder Zeile. box in Pixeln auf dem OCR-Bild (width × height; bei PDF die Größe nach dem Rendern mit dpi), Ursprung oben links. LLM Vision liefert keine Positionen, box entfällt.
■ Fehler: HTTP 400 / 500 + {"error":"..."}

■ curl
curl -X POST http://192.168.1.10:8765/ocr -F "file=@doc.pdf" -F "lang=eng" -F "dpi=300"
curl -X POST http://192.168.1.10:8765/ocr -F "file=@img.png" -F "engine=paddleocr" -F "lang=chi_sim"

■ Python
import requests
with open("doc.pdf", "rb") as f:
    r = requests.post("http://192.168.1.10:8765/ocr",
        files={"file": ("doc.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"})
for page in r.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ Hinweise
• Keine Authentifizierung: nur in vertrauenswürdigen lokalen Netzen verwenden, nie ins Internet freigeben.
• Große PDFs brauchen Zeit (Sekunden bis Dutzende Sekunden pro Seite).

── OCR / AI-OCR (in der App) ──
• OCR / Textextraktion: unterscheidet eingebetteten und OCR-Text, JSON-Export, Hintergrundausführung möglich.
  - Tesseract: Japanisch (horizontal/vertikal), Englisch, Chinesisch (vereinfacht/traditionell), Koreanisch, Griechisch, Russisch, Arabisch, Hebräisch, Mathematik
  - PaddleOCR: Japanisch (horizontal/vertikal), Englisch, Chinesisch (vereinfacht/traditionell), Koreanisch, Russisch (Kyrillisch), Arabisch
• PDF-Zusammenfassung und KI-Prompt: LLM-Verarbeitung der ganzen Datei oder pro Seite (OCR→LLM / Vision).
• Standard-LLM ist der lokale Server der Begleit-App (com.micklab.llama), der bei Bedarf automatisch gestartet wird. Ollama / OpenAI-kompatible Server sind ebenfalls möglich.

── PDF konvertieren und zusammenstellen ──
• Das Original wird nie verändert; Ergebnisse werden als neue Dateien gespeichert (Standard „Download/PDFToolkit“).
• Teilen, Zusammenführen, Neu anordnen, PDF zu Bildern (PNG/JPEG, DPI), Bilder zu PDF.

── PDF erstellen und bearbeiten ──
• PDF öffnen oder mit leerer Seite beginnen. Text, Bilder, Formen, Zeichnungen und Hintergrund hinzufügen; vorhandenen Text ersetzen oder löschen; Ebenen verwalten (Auswahl, Reihenfolge, Löschen).
• „Seite hinzufügen/einfügen“ und „Diese Seite löschen“ verwalten Seiten. „Anwenden und speichern“ erzeugt das finale PDF.
• Schriften: Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (SIL OFL). Download bei erster Auswahl, danach offline. Arabisch und Hebräisch (rechts nach links) werden automatisch geformt.

── Einstellungen ──
• OCR-Einstellungen und Modelle: Tesseract-/PaddleOCR-Modelle, Schriften, LLM-Verbindung.
• Sprache: Anzeigesprache der App.
• Anleitung / Datenschutz / Lizenzen (Text kopierbar).

── Netzwerk ──
• Netzwerk nur für den ersten Download von Modellen/Schriften, Anfragen an den eingestellten LLM-Server (Standard 127.0.0.1) und eingehende Verbindungen zur OCR-API. Keine Werbung, kein Tracking.
""".trimIndent()

private val PRIVACY_DE = """
■ Datenschutzerklärung

• Die Verarbeitung von PDFs, Bildern und OCR erfolgt grundsätzlich auf dem Gerät. Dateiinhalte werden nie an unsere Server gesendet oder gesammelt.
• Ist der OCR-API-Server aktiviert, werden Dateien anderer Apps auf dem Gerät oder von Geräten im LAN auf dem Gerät verarbeitet und das Ergebnis an den Absender zurückgegeben. Empfangene Dateien werden danach verworfen und weder gespeichert noch an uns gesendet. Die API hat keine Authentifizierung – nur in vertrauenswürdigen Netzen aktivieren.
• Netzwerkkommunikation nur in diesen Fällen:
  - Erster Download von OCR-Modellen (Tesseract / PaddleOCR) oder Schriften.
  - Anfragen an den eingestellten LLM-Server (Vision, Zusammenfassung, KI-Prompt, engine=llm). Standard ist das Gerät selbst (127.0.0.1); bei einem externen Server werden Seitenbilder und extrahierter Text dorthin gesendet.
  - Annahme und Beantwortung von Verbindungen zum OCR-API-Server.
• Eingabedateien werden nur gelesen; Ausgaben sind immer neue Dateien.
• Keine Werbung, keine Erfassung der Werbe-ID, keine Analyse und kein Tracking.

Bei Fragen wenden Sie sich bitte an den App-Anbieter.
""".trimIndent()

private val LICENSES_DE = """
■ Danksagungen und Open-Source-Lizenzen

Diese App verwendet die folgende Open-Source-Software und Schriften. Den vollständigen Lizenztext finden Sie in der jeweiligen Projektverteilung.

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• PaddleOCR-Modelle (PP-OCR / verteilt über RapidOCR) — Apache License 2.0
• Schriften (alle SIL Open Font License 1.1):
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

Die oben genannten Schriften sind in der App gebündelt und unter SIL OFL 1.1 in PDFs eingebettet (auch in einer kostenpflichtigen App).
""".trimIndent()

// ── Spanish ───────────────────────────────────────────────────────────────────

private val MANUAL_ES = """
■ Manual de usuario

── Primeros pasos ──
• Esta app convierte tu dispositivo Android en un «servidor API OCR»: envía un PDF o una imagen por HTTP y recibe el texto reconocido en JSON. El OCR se ejecuta en el dispositivo (Tesseract / PaddleOCR / LLM Vision local).
• El inicio muestra de arriba abajo: «Servidor API OCR (estado, iniciar/detener, puerto, endpoints)», «OCR / AI-OCR», «Convertir y componer PDF», «Crear y editar PDF», «Ajustes» y «Estado del proceso / registro».
• Primero descarga los modelos OCR de los idiomas necesarios en «Ajustes → Ajustes OCR y modelos» (una sola vez).
• La app no contiene anuncios.

── Servidor API OCR ──
■ Iniciar / detener
1) Toca «Iniciar API» en la parte superior del inicio. Se muestra el endpoint (p. ej. http://192.168.1.10:8765/ocr); tócalo para copiarlo.
2) Desde el mismo dispositivo: http://127.0.0.1:<puerto>; desde la misma Wi-Fi: http://<IP-dispositivo>:<puerto>.
3) Detener: «Detener API», «Detener» en la notificación o «Salir». El puerto (8765 por defecto) se cambia con la API detenida. «Estado del proceso / registro» muestra inicios, peticiones y errores.

■ Siempre activo
• Una vez iniciado sigue en segundo plano (con notificación) y se reanuda tras cerrar la app, finalizar el proceso o reiniciar; un watchdog lo recupera si se detiene.
• Activa «Excluir de la optimización de batería» para más fiabilidad. Durante una petición el dispositivo se mantiene despierto (OCR con la pantalla apagada).

■ Iniciar / detener desde otra app (Intent)
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (int extra "port", 1024-65535)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  startForegroundService(intent)  /  <queries><package android:name="com.micklab.pdf"/></queries>
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
  Si el fabricante bloquea el inicio directo del servicio (p. ej. ZTE/Nubia «AutoLaunch»), usa la Activity de arranque invisible:
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE (int extra "port")  →  startActivity(intent)

■ Endpoints
  POST http://<IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr
  GET  http://<IP>:<port>/health  → {"status":"ok"}

■ Petición (campos)
  Content-Type: multipart/form-data
    file   (obligatorio)  image (PNG/JPEG/WebP/BMP) / PDF
    engine (opcional)  tesseract (por defecto) | paddleocr | llm
    lang   (opcional)  eng (por defecto) / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (opcional)  36-600 (por defecto 150, PDF)

■ Respuesta (HTTP 200)
  { "pages": [ { "page": 1, "text": "...", "confidence": 0.92, "source": "OCR",
                 "width": 1080, "height": 2400,
                 "blocks": [ { "text": "...", "confidence": 0.95,
                               "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } } ] } ],
    "engine": "Tesseract", "languages": ["eng"], "dpi": 150, "pageCount": 1 }
• blocks: texto y posición de cada línea. box en píxeles sobre la imagen OCR (width × height; en PDF, el tamaño tras renderizar a dpi), origen arriba a la izquierda. LLM Vision no da posiciones: se omite box.
■ Errores: HTTP 400 / 500 + {"error":"..."}

■ curl
curl -X POST http://192.168.1.10:8765/ocr -F "file=@doc.pdf" -F "lang=eng" -F "dpi=300"
curl -X POST http://192.168.1.10:8765/ocr -F "file=@img.png" -F "engine=paddleocr" -F "lang=chi_sim"

■ Python
import requests
with open("doc.pdf", "rb") as f:
    r = requests.post("http://192.168.1.10:8765/ocr",
        files={"file": ("doc.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"})
for page in r.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ Notas
• Sin autenticación: úsala solo en redes locales de confianza y nunca la expongas a Internet.
• Los PDF grandes tardan (de segundos a decenas de segundos por página).

── OCR / AI-OCR (desde la app) ──
• OCR / Extracción de texto: distingue texto incrustado y texto OCR, exporta JSON y puede ejecutarse en segundo plano.
  - Tesseract: japonés (horizontal/vertical), inglés, chino (simplificado/tradicional), coreano, griego, ruso, árabe, hebreo, matemáticas
  - PaddleOCR: japonés (horizontal/vertical), inglés, chino (simplificado/tradicional), coreano, ruso (cirílico), árabe
• Resumen PDF y Prompt IA: procesamiento LLM del archivo completo o por página (OCR→LLM / Vision).
• Por defecto el LLM es el servidor local de la app complementaria (com.micklab.llama), que se inicia automáticamente si hace falta. También se admiten servidores Ollama / compatibles con OpenAI.

── Convertir y componer PDF ──
• El original nunca se modifica; los resultados se guardan como archivos nuevos (por defecto «Download/PDFToolkit»).
• Dividir, Unir, Reordenar, PDF a imágenes (PNG/JPEG, DPI), Imágenes a PDF.

── Crear y editar PDF ──
• Abre un PDF o empieza con una página en blanco. Añade texto, imágenes, formas, dibujo y fondo; reemplaza o elimina texto existente; gestiona capas (selección, orden, eliminación).
• «Añadir/insertar página» y «Eliminar esta página» gestionan las páginas. «Aplicar y guardar» genera el PDF final.
• Fuentes: Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (SIL OFL). Se descargan al elegirlas por primera vez y luego funcionan sin conexión. Árabe y hebreo (de derecha a izquierda) se ajustan automáticamente.

── Ajustes ──
• Ajustes OCR y modelos: modelos Tesseract / PaddleOCR, fuentes, conexión LLM.
• Idioma: idioma de la interfaz.
• Manual / Política de privacidad / Licencias (texto copiable).

── Red ──
• La red solo se usa para la primera descarga de modelos/fuentes, las peticiones al servidor LLM configurado (127.0.0.1 por defecto) y las conexiones entrantes a la API OCR. Sin anuncios ni rastreo.
""".trimIndent()

private val PRIVACY_ES = """
■ Política de privacidad

• El procesamiento de PDF, imágenes y OCR se realiza, por norma, en el dispositivo. El contenido de los archivos nunca se envía a nuestros servidores ni se recopila.
• Con el servidor API OCR activado, los archivos enviados por otras apps del dispositivo o por equipos de la LAN se procesan en el dispositivo y el resultado se devuelve al remitente. Después se descartan; no se guardan ni se nos envían. La API no tiene autenticación: actívala solo en redes de confianza.
• La comunicación de red solo ocurre en estos casos:
  - Primera descarga de modelos OCR (Tesseract / PaddleOCR) o fuentes.
  - Peticiones al servidor LLM configurado (Vision, resumen, prompt IA, engine=llm). Por defecto en el dispositivo (127.0.0.1); si indicas un servidor externo, las imágenes de página y el texto extraído se envían a ese servidor.
  - Recepción y respuesta de conexiones al servidor API OCR.
• Los archivos de entrada son de solo lectura; la salida siempre es un archivo nuevo.
• Sin anuncios, sin recopilación del ID de publicidad, sin análisis ni rastreo.

Para cualquier consulta, contacta con el proveedor de la app.
""".trimIndent()

private val LICENSES_ES = """
■ Créditos y licencias de código abierto

Esta aplicación usa el siguiente software de código abierto y fuentes. Para el texto completo de cada licencia, consulta la distribución de cada proyecto.

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• Modelos PaddleOCR (PP-OCR / distribuidos vía RapidOCR) — Apache License 2.0
• Fuentes (todas bajo SIL Open Font License 1.1):
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

Las fuentes anteriores están incluidas en la aplicación e integradas en PDFs bajo SIL OFL 1.1 (incluso en una aplicación de pago).
""".trimIndent()

// ── Italian ───────────────────────────────────────────────────────────────────

private val MANUAL_IT = """
■ Manuale d'uso

── Per iniziare ──
• Questa app trasforma il dispositivo Android in un «server API OCR»: invia un PDF o un'immagine via HTTP e ricevi il testo riconosciuto in JSON. L'OCR gira sul dispositivo (Tesseract / PaddleOCR / LLM Vision locale).
• La home mostra dall'alto: «Server API OCR (stato, avvio/arresto, porta, endpoint)», «OCR / AI-OCR», «Converti e componi PDF», «Crea e modifica PDF», «Impostazioni» e «Stato elaborazione / log».
• Scarica prima i modelli OCR delle lingue necessarie in «Impostazioni → Impostazioni OCR e modelli» (una sola volta).
• L'app non contiene pubblicità.

── Server API OCR ──
■ Avvio / arresto
1) Tocca «Avvia API» in alto nella home. Viene mostrato l'endpoint (es. http://192.168.1.10:8765/ocr); toccalo per copiarlo.
2) Dallo stesso dispositivo: http://127.0.0.1:<porta>; dalla stessa Wi-Fi: http://<IP-dispositivo>:<porta>.
3) Arresto: «Ferma API», «Ferma» nella notifica o «Esci». La porta (predefinita 8765) si cambia ad API ferma. «Stato elaborazione / log» elenca avvii, richieste ed errori.

■ Sempre attivo
• Una volta avviato resta in background (con notifica) e riparte dopo la chiusura dell'app, l'arresto del processo o il riavvio; un watchdog lo ripristina se si ferma.
• Attiva «Escludi dall'ottimizzazione batteria» per maggiore affidabilità. Durante una richiesta il dispositivo resta attivo (OCR anche a schermo spento).

■ Avvio / arresto da altre app (Intent)
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (int extra "port", 1024-65535)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  startForegroundService(intent)  /  <queries><package android:name="com.micklab.pdf"/></queries>
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
  Se il produttore blocca l'avvio diretto del servizio (es. ZTE/Nubia «AutoLaunch»), usa l'Activity di avvio invisibile:
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE (int extra "port")  →  startActivity(intent)

■ Endpoint
  POST http://<IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr
  GET  http://<IP>:<port>/health  → {"status":"ok"}

■ Richiesta (campi)
  Content-Type: multipart/form-data
    file   (obbligatorio)  image (PNG/JPEG/WebP/BMP) / PDF
    engine (facoltativo)  tesseract (predefinito) | paddleocr | llm
    lang   (facoltativo)  eng (predefinito) / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (facoltativo)  36-600 (predefinito 150, PDF)

■ Risposta (HTTP 200)
  { "pages": [ { "page": 1, "text": "...", "confidence": 0.92, "source": "OCR",
                 "width": 1080, "height": 2400,
                 "blocks": [ { "text": "...", "confidence": 0.95,
                               "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } } ] } ],
    "engine": "Tesseract", "languages": ["eng"], "dpi": 150, "pageCount": 1 }
• blocks: testo e posizione di ogni riga. box è in pixel sull'immagine OCR (width × height; per i PDF, la dimensione dopo il rendering a dpi), origine in alto a sinistra. LLM Vision non fornisce posizioni: box è omesso.
■ Errori: HTTP 400 / 500 + {"error":"..."}

■ curl
curl -X POST http://192.168.1.10:8765/ocr -F "file=@doc.pdf" -F "lang=eng" -F "dpi=300"
curl -X POST http://192.168.1.10:8765/ocr -F "file=@img.png" -F "engine=paddleocr" -F "lang=chi_sim"

■ Python
import requests
with open("doc.pdf", "rb") as f:
    r = requests.post("http://192.168.1.10:8765/ocr",
        files={"file": ("doc.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"})
for page in r.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ Note
• Nessuna autenticazione: usala solo su reti locali affidabili e non esporla mai a Internet.
• I PDF grandi richiedono tempo (da secondi a decine di secondi per pagina).

── OCR / AI-OCR (dall'app) ──
• OCR / Estrazione testo: distingue testo incorporato e testo OCR, esporta JSON, può girare in background.
  - Tesseract: giapponese (orizzontale/verticale), inglese, cinese (semplificato/tradizionale), coreano, greco, russo, arabo, ebraico, matematica
  - PaddleOCR: giapponese (orizzontale/verticale), inglese, cinese (semplificato/tradizionale), coreano, russo (cirillico), arabo
• Riepilogo PDF e Prompt IA: elaborazione LLM dell'intero file o per pagina (OCR→LLM / Vision).
• Per impostazione predefinita l'LLM è il server locale dell'app companion (com.micklab.llama), avviato automaticamente se necessario. Supportati anche server Ollama / compatibili OpenAI.

── Converti e componi PDF ──
• L'originale non viene mai modificato; i risultati sono salvati come nuovi file (predefinito «Download/PDFToolkit»).
• Dividi, Unisci, Riordina, PDF in immagini (PNG/JPEG, DPI), Immagini in PDF.

── Crea e modifica PDF ──
• Apri un PDF o parti da una pagina vuota. Aggiungi testo, immagini, forme, disegno e sfondo; sostituisci o elimina il testo esistente; gestisci i livelli (selezione, ordine, eliminazione).
• «Aggiungi/inserisci pagina» ed «Elimina questa pagina» gestiscono le pagine. «Applica e salva» genera il PDF finale.
• Font: Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (SIL OFL). Scaricati alla prima selezione, poi offline. Arabo ed ebraico (da destra a sinistra) sono gestiti automaticamente.

── Impostazioni ──
• Impostazioni OCR e modelli: modelli Tesseract / PaddleOCR, font, connessione LLM.
• Lingua: lingua dell'interfaccia.
• Manuale / Privacy / Licenze (testo copiabile).

── Rete ──
• La rete è usata solo per il primo download di modelli/font, le richieste al server LLM configurato (predefinito 127.0.0.1) e le connessioni in entrata all'API OCR. Nessuna pubblicità né tracciamento.
""".trimIndent()

private val PRIVACY_IT = """
■ Informativa sulla privacy

• L'elaborazione di PDF, immagini e OCR avviene, di norma, sul dispositivo. Il contenuto dei file non viene mai inviato ai nostri server né raccolto.
• Con il server API OCR attivo, i file inviati da altre app del dispositivo o da dispositivi della LAN sono elaborati sul dispositivo e il risultato è restituito al mittente. Poi vengono eliminati; non sono salvati né inviati a noi. L'API non ha autenticazione: attivala solo su reti affidabili.
• La comunicazione di rete avviene solo in questi casi:
  - Primo download dei modelli OCR (Tesseract / PaddleOCR) o dei font.
  - Richieste al server LLM configurato (Vision, riepilogo, prompt IA, engine=llm). Predefinito sul dispositivo (127.0.0.1); se indichi un server esterno, le immagini delle pagine e il testo estratto vengono inviati a quel server.
  - Ricezione e risposta alle connessioni al server API OCR.
• I file di input sono di sola lettura; l'output è sempre un nuovo file.
• Nessuna pubblicità, nessuna raccolta dell'ID pubblicitario, nessuna analisi né tracciamento.

Per domande, contatta il fornitore dell'app.
""".trimIndent()

private val LICENSES_IT = """
■ Crediti e licenze open-source

Questa app utilizza i seguenti software open-source e font. Per il testo completo di ogni licenza, consulta la distribuzione di ciascun progetto.

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• Modelli PaddleOCR (PP-OCR / distribuiti tramite RapidOCR) — Apache License 2.0
• Font (tutti sotto SIL Open Font License 1.1):
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

I font di cui sopra sono inclusi nell'app e incorporati nei PDF ai sensi di SIL OFL 1.1 (anche in un'app a pagamento).
""".trimIndent()

// ── Portuguese ────────────────────────────────────────────────────────────────

private val MANUAL_PT = """
■ Manual do usuário

── Primeiros passos ──
• Este app transforma seu aparelho Android em um «servidor API OCR»: envie um PDF ou imagem via HTTP e receba o texto reconhecido em JSON. O OCR roda no aparelho (Tesseract / PaddleOCR / LLM Vision local).
• A tela inicial mostra de cima para baixo: «Servidor API OCR (status, iniciar/parar, porta, endpoints)», «OCR / AI-OCR», «Converter e compor PDF», «Criar e editar PDF», «Configurações» e «Status do processamento / log».
• Primeiro baixe os modelos OCR dos idiomas necessários em «Configurações → Configurações de OCR e modelos» (uma única vez).
• O app não contém anúncios.

── Servidor API OCR ──
■ Iniciar / parar
1) Toque em «Iniciar API» no topo da tela inicial. O endpoint (ex.: http://192.168.1.10:8765/ocr) é exibido; toque para copiar.
2) Do mesmo aparelho: http://127.0.0.1:<porta>; da mesma Wi-Fi: http://<IP-do-aparelho>:<porta>.
3) Parar: «Parar API», «Parar» na notificação ou «Sair». A porta (padrão 8765) pode ser alterada com a API parada. «Status do processamento / log» lista inícios, requisições e erros.

■ Sempre ativo
• Depois de iniciado, roda em segundo plano (com notificação) e volta após fechar o app, encerrar o processo ou reiniciar; um watchdog o recupera se parar.
• Ative «Excluir da otimização de bateria» para mais confiabilidade. Durante uma requisição o aparelho fica acordado (OCR com a tela desligada).

■ Iniciar / parar a partir de outro app (Intent)
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (int extra "port", 1024-65535)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  startForegroundService(intent)  /  <queries><package android:name="com.micklab.pdf"/></queries>
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
  Se o fabricante bloquear o início direto do serviço (ex.: ZTE/Nubia «AutoLaunch»), use a Activity de inicialização invisível:
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE (int extra "port")  →  startActivity(intent)

■ Endpoints
  POST http://<IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr
  GET  http://<IP>:<port>/health  → {"status":"ok"}

■ Requisição (campos)
  Content-Type: multipart/form-data
    file   (obrigatório)  image (PNG/JPEG/WebP/BMP) / PDF
    engine (opcional)  tesseract (padrão) | paddleocr | llm
    lang   (opcional)  eng (padrão) / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (opcional)  36-600 (padrão 150, PDF)

■ Resposta (HTTP 200)
  { "pages": [ { "page": 1, "text": "...", "confidence": 0.92, "source": "OCR",
                 "width": 1080, "height": 2400,
                 "blocks": [ { "text": "...", "confidence": 0.95,
                               "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } } ] } ],
    "engine": "Tesseract", "languages": ["eng"], "dpi": 150, "pageCount": 1 }
• blocks: texto e posição de cada linha. box em pixels na imagem do OCR (width × height; em PDF, o tamanho após renderizar em dpi), origem no canto superior esquerdo. LLM Vision não tem posições: box é omitido.
■ Erros: HTTP 400 / 500 + {"error":"..."}

■ curl
curl -X POST http://192.168.1.10:8765/ocr -F "file=@doc.pdf" -F "lang=eng" -F "dpi=300"
curl -X POST http://192.168.1.10:8765/ocr -F "file=@img.png" -F "engine=paddleocr" -F "lang=chi_sim"

■ Python
import requests
with open("doc.pdf", "rb") as f:
    r = requests.post("http://192.168.1.10:8765/ocr",
        files={"file": ("doc.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"})
for page in r.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ Observações
• Sem autenticação: use apenas em redes locais confiáveis e nunca exponha à Internet.
• PDFs grandes demoram (de segundos a dezenas de segundos por página).

── OCR / AI-OCR (pelo app) ──
• OCR / Extração de texto: distingue texto incorporado e texto OCR, exporta JSON e pode rodar em segundo plano.
  - Tesseract: japonês (horizontal/vertical), inglês, chinês (simplificado/tradicional), coreano, grego, russo, árabe, hebraico, matemática
  - PaddleOCR: japonês (horizontal/vertical), inglês, chinês (simplificado/tradicional), coreano, russo (cirílico), árabe
• Resumo de PDF e Prompt de IA: processamento por LLM do arquivo inteiro ou por página (OCR→LLM / Vision).
• Por padrão o LLM é o servidor local do app complementar (com.micklab.llama), iniciado automaticamente se necessário. Servidores Ollama / compatíveis com OpenAI também são aceitos.

── Converter e compor PDF ──
• O original nunca é alterado; os resultados são salvos como arquivos novos (padrão «Download/PDFToolkit»).
• Dividir, Mesclar, Reordenar, PDF para imagens (PNG/JPEG, DPI), Imagens para PDF.

── Criar e editar PDF ──
• Abra um PDF ou comece com uma página em branco. Adicione texto, imagens, formas, desenho e fundo; substitua ou exclua texto existente; gerencie camadas (seleção, ordem, exclusão).
• «Adicionar/inserir página» e «Excluir esta página» gerenciam as páginas. «Aplicar e salvar» gera o PDF final.
• Fontes: Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (SIL OFL). Baixadas na primeira seleção e depois funcionam offline. Árabe e hebraico (direita para esquerda) são ajustados automaticamente.

── Configurações ──
• Configurações de OCR e modelos: modelos Tesseract / PaddleOCR, fontes, conexão LLM.
• Idioma: idioma da interface.
• Manual / Política de privacidade / Licenças (texto copiável).

── Rede ──
• A rede é usada apenas no primeiro download de modelos/fontes, em requisições ao servidor LLM configurado (padrão 127.0.0.1) e em conexões recebidas pela API OCR. Sem anúncios e sem rastreamento.
""".trimIndent()

private val PRIVACY_PT = """
■ Política de privacidade

• O processamento de PDFs, imagens e OCR ocorre, em regra, no aparelho. O conteúdo dos arquivos nunca é enviado aos nossos servidores nem coletado.
• Com o servidor API OCR ativado, arquivos enviados por outros apps do aparelho ou por dispositivos da LAN são processados no aparelho e o resultado é devolvido ao remetente. Depois são descartados; não são salvos nem enviados a nós. A API não tem autenticação: ative-a apenas em redes confiáveis.
• A comunicação de rede só ocorre nestes casos:
  - Primeiro download de modelos OCR (Tesseract / PaddleOCR) ou fontes.
  - Requisições ao servidor LLM configurado (Vision, resumo, prompt de IA, engine=llm). O padrão é o próprio aparelho (127.0.0.1); se você indicar um servidor externo, imagens das páginas e texto extraído são enviados a ele.
  - Recebimento e resposta de conexões ao servidor API OCR.
• Arquivos de entrada são somente leitura; a saída é sempre um arquivo novo.
• Sem anúncios, sem coleta do ID de publicidade, sem análises nem rastreamento.

Em caso de dúvidas, entre em contato com o fornecedor do app.
""".trimIndent()

private val LICENSES_PT = """
■ Créditos e licenças de código aberto

Este aplicativo usa os seguintes softwares de código aberto e fontes. Para o texto completo de cada licença, consulte a distribuição de cada projeto.

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• Modelos PaddleOCR (PP-OCR / distribuídos via RapidOCR) — Apache License 2.0
• Fontes (todas sob SIL Open Font License 1.1):
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

As fontes acima estão incluídas no aplicativo e incorporadas em PDFs sob SIL OFL 1.1 (inclusive em um aplicativo pago).
""".trimIndent()

// ── Chinese (Simplified) ──────────────────────────────────────────────────────

private val MANUAL_ZH = """
■ 使用手册

── 入门 ──
• 本应用将 Android 设备变成「OCR API 服务器」：通过 HTTP 发送 PDF 或图片，即以 JSON 返回识别出的文字。OCR 在设备端执行（Tesseract / PaddleOCR / 本地 LLM Vision）。
• 主页从上到下依次为：「OCR API 服务器（状态、启动/停止、端口、连接地址）」「OCR / AI-OCR」「PDF 转换与编排」「PDF 创建与编辑」「设置」「处理状态 / 日志」。
• 请先在「设置 → OCR 设置与模型管理」中下载所需语言的 OCR 模型（仅首次联网）。
• 本应用不含广告。

── OCR API 服务器 ──
■ 启动 / 停止
1) 点击主页顶部的「启动 API」。会显示连接地址（如 http://192.168.1.10:8765/ocr），点击即可复制。
2) 同一设备：http://127.0.0.1:<端口>；同一 Wi-Fi：http://<设备IP>:<端口>。
3) 停止：「停止 API」、通知中的「停止」或「退出」。端口（默认 8765）可在停止时修改。「处理状态 / 日志」显示启动、请求和错误记录。

■ 常驻运行
• 启动后会以带通知的后台服务持续运行；关闭应用、进程被结束或设备重启后会自动恢复，看门狗会在停止时将其拉起。
• 允许「排除电池优化」可提高稳定性。处理请求期间设备保持唤醒（熄屏也能继续 OCR）。

■ 从其他应用启动 / 停止（Intent）
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (int extra "port", 1024-65535)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  startForegroundService(intent)  /  <queries><package android:name="com.micklab.pdf"/></queries>
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
  若厂商的自启动管控（如 ZTE/Nubia「AutoLaunch」）拒绝直接启动服务，请使用不可见的启动 Activity：
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE (int extra "port")  →  startActivity(intent)

■ 接口
  POST http://<IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr
  GET  http://<IP>:<port>/health  → {"status":"ok"}

■ 请求（字段）
  Content-Type: multipart/form-data
    file   （必填）  image (PNG/JPEG/WebP/BMP) / PDF
    engine （可选）  tesseract (默认) | paddleocr | llm
    lang   （可选）  eng (默认) / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    （可选）  36-600 (默认 150, PDF)

■ 响应（HTTP 200）
  { "pages": [ { "page": 1, "text": "...", "confidence": 0.92, "source": "OCR",
                 "width": 1080, "height": 2400,
                 "blocks": [ { "text": "...", "confidence": 0.95,
                               "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } } ] } ],
    "engine": "Tesseract", "languages": ["eng"], "dpi": 150, "pageCount": 1 }
• blocks：每行识别文字及其位置。box 为 OCR 图像（width × height；PDF 为按 dpi 渲染后的尺寸）上的像素坐标，原点在左上角。LLM Vision 没有位置信息，省略 box。
■ 错误: HTTP 400 / 500 + {"error":"..."}

■ curl
curl -X POST http://192.168.1.10:8765/ocr -F "file=@doc.pdf" -F "lang=eng" -F "dpi=300"
curl -X POST http://192.168.1.10:8765/ocr -F "file=@img.png" -F "engine=paddleocr" -F "lang=chi_sim"

■ Python
import requests
with open("doc.pdf", "rb") as f:
    r = requests.post("http://192.168.1.10:8765/ocr",
        files={"file": ("doc.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"})
for page in r.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ 注意事项
• 无身份验证：仅在可信的局域网内使用，切勿暴露到互联网。
• 大型 PDF 需要较长时间（每页数秒至数十秒）。

── OCR / AI-OCR（在应用内执行）──
• OCR / 文本提取：区分内嵌文字与 OCR 文字，可输出 JSON，支持后台执行。
  - Tesseract：日语（横排/竖排）、英语、中文（简体/繁体）、韩语、希腊语、俄语、阿拉伯语、希伯来语、数学公式
  - PaddleOCR：日语（横排/竖排）、英语、中文（简体/繁体）、韩语、俄语（西里尔）、阿拉伯语
• PDF 摘要与 AI 提示词：对整个文件或逐页进行 LLM 处理（OCR→LLM / Vision）。
• LLM 默认连接配套应用（com.micklab.llama）的本机服务器，未运行时会尝试自动启动。也可指定 Ollama / OpenAI 兼容服务器。

── PDF 转换与编排 ──
• 不会修改原文件；结果始终另存为新文件（默认「Download/PDFToolkit」）。
• 拆分、合并、重新排序、PDF 转图片（PNG/JPEG，可设 DPI）、图片转 PDF。

── PDF 创建与编辑 ──
• 打开 PDF 或从空白页开始。添加文字、图片、图形、手绘和背景；替换或删除现有文字；管理图层（选择、顺序、删除）。
• 「添加/插入页面」与「删除此页」用于管理页面。「应用并保存」输出最终 PDF。
• 字体：Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (SIL OFL)。首次选择时下载，之后可离线使用。阿拉伯语和希伯来语（从右到左）会自动整形。

── 设置 ──
• OCR 设置与模型管理：Tesseract / PaddleOCR 模型、字体、LLM 连接。
• 语言：切换应用显示语言。
• 使用手册 / 隐私政策 / 版权声明（可复制正文）。

── 网络 ──
• 仅在首次下载模型/字体、向设置的 LLM 服务器发送请求（默认 127.0.0.1）以及接收 OCR API 连接时使用网络。无广告、无跟踪。
""".trimIndent()

private val PRIVACY_ZH = """
■ 隐私政策

• 本应用的 PDF、图片和 OCR 处理原则上在设备上完成。文件内容绝不会发送到我们的服务器或被收集。
• 启用 OCR API 服务器后，设备上其他应用或局域网设备发送的文件会在本设备上处理，并将结果返回给发送方。处理后即丢弃，不会保存或发送给我们。API 没有身份验证，请仅在可信网络中启用。
• 仅在以下情况下进行网络通信：
  - 首次下载 OCR 模型（Tesseract / PaddleOCR）或字体。
  - 使用 LLM（Vision、摘要、AI 提示词、engine=llm）时向你设置的 LLM 服务器发送请求。默认在本机（127.0.0.1）；若指定外部服务器，页面图像和提取的文字将发送到该服务器。
  - 接收并响应对 OCR API 服务器的连接。
• 输入文件仅读取，输出始终为新文件。
• 不显示广告，不收集广告 ID，不进行任何分析或跟踪。

如有疑问，请联系应用提供者。
""".trimIndent()

private val LICENSES_ZH = """
■ 版权说明与开源许可证

本应用使用了以下开源软件/字体。各许可证全文请参阅各项目的发行版。

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• PaddleOCR 模型 (PP-OCR / 通过 RapidOCR 分发) — Apache License 2.0
• 字体（均为 SIL Open Font License 1.1）：
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

上述字体在 SIL OFL 1.1 许可下打包于应用中并嵌入 PDF（包括付费应用）。
""".trimIndent()

// ── Korean ────────────────────────────────────────────────────────────────────

private val MANUAL_KO = """
■ 사용 설명서

── 시작하기 ──
• 이 앱은 Android 기기를 「OCR API 서버」로 만듭니다. HTTP로 PDF나 이미지를 보내면 인식한 텍스트를 JSON으로 반환합니다. OCR은 기기 내(Tesseract / PaddleOCR / 로컬 LLM Vision)에서 실행됩니다.
• 홈은 위에서부터 「OCR API 서버(상태·시작/중지·포트·접속 주소)」「OCR / AI-OCR」「PDF 변환 및 구성」「PDF 작성 및 편집」「환경 설정」「처리 상태 / 로그」 순서입니다.
• 먼저 「환경 설정 → OCR 설정 및 모델 관리」에서 필요한 언어의 OCR 모델을 다운로드하세요(최초 1회).
• 이 앱에는 광고가 없습니다.

── OCR API 서버 ──
■ 시작 / 중지
1) 홈 상단의 「API 시작」을 누릅니다. 접속 주소(예: http://192.168.1.10:8765/ocr)가 표시되며 탭하면 복사됩니다.
2) 같은 기기: http://127.0.0.1:<포트>, 같은 Wi-Fi: http://<기기IP>:<포트>.
3) 중지: 「API 중지」, 알림의 「중지」 또는 「종료」. 포트(기본 8765)는 중지 상태에서 변경할 수 있습니다. 「처리 상태 / 로그」에 시작·요청·오류 기록이 표시됩니다.

■ 상시 실행
• 한 번 시작하면 알림이 있는 백그라운드 서비스로 계속 실행되며, 앱 종료·프로세스 종료·재부팅 후에도 자동으로 다시 시작됩니다. 워치독이 중지를 감지해 복구합니다.
• 「배터리 최적화에서 제외」를 허용하면 안정성이 높아집니다. 요청 처리 중에는 기기가 깨어 있어 화면이 꺼져도 OCR이 계속됩니다.

■ 다른 앱에서 시작 / 중지(Intent)
  component: com.micklab.pdf / com.micklab.pdf.api.OcrApiService
  START: action = com.micklab.pdf.START_SERVICE  (int extra "port", 1024-65535)
  STOP : action = com.micklab.pdf.STOP_SERVICE
  startForegroundService(intent)  /  <queries><package android:name="com.micklab.pdf"/></queries>
  adb shell am start-foreground-service -n com.micklab.pdf/.api.OcrApiService -a com.micklab.pdf.START_SERVICE --ei port 8765
  제조사의 자동 실행 제한(예: ZTE/Nubia 「AutoLaunch」)으로 서비스 직접 시작이 거부되는 기기에서는 보이지 않는 시작용 Activity를 사용합니다:
  component: com.micklab.pdf / com.micklab.pdf.api.ApiStartActivity
  action = com.micklab.pdf.START_SERVICE (int extra "port")  →  startActivity(intent)

■ 엔드포인트
  POST http://<IP>:<port>/ocr
  POST http://127.0.0.1:<port>/ocr
  GET  http://<IP>:<port>/health  → {"status":"ok"}

■ 요청(필드)
  Content-Type: multipart/form-data
    file   (필수)  image (PNG/JPEG/WebP/BMP) / PDF
    engine (선택)  tesseract (기본) | paddleocr | llm
    lang   (선택)  eng (기본) / jpn / jpn_vert / jpn,eng / chi_sim / chi_tra / kor / rus / ara
    dpi    (선택)  36-600 (기본 150, PDF)

■ 응답(HTTP 200)
  { "pages": [ { "page": 1, "text": "...", "confidence": 0.92, "source": "OCR",
                 "width": 1080, "height": 2400,
                 "blocks": [ { "text": "...", "confidence": 0.95,
                               "box": { "left": 40, "top": 120, "right": 620, "bottom": 168 } } ] } ],
    "engine": "Tesseract", "languages": ["eng"], "dpi": 150, "pageCount": 1 }
• blocks: 줄마다 인식한 텍스트와 위치. box는 OCR 이미지(width × height, PDF는 dpi로 렌더링한 크기) 위의 픽셀 좌표이며 원점은 왼쪽 위입니다. LLM Vision은 위치가 없어 box를 생략합니다.
■ 오류: HTTP 400 / 500 + {"error":"..."}

■ curl
curl -X POST http://192.168.1.10:8765/ocr -F "file=@doc.pdf" -F "lang=eng" -F "dpi=300"
curl -X POST http://192.168.1.10:8765/ocr -F "file=@img.png" -F "engine=paddleocr" -F "lang=chi_sim"

■ Python
import requests
with open("doc.pdf", "rb") as f:
    r = requests.post("http://192.168.1.10:8765/ocr",
        files={"file": ("doc.pdf", f, "application/pdf")},
        data={"engine": "tesseract", "lang": "eng"})
for page in r.json()["pages"]:
    for b in page["blocks"]:
        print(b.get("box"), b["text"])

■ 주의 사항
• 인증이 없습니다. 신뢰할 수 있는 로컬 네트워크에서만 사용하고 인터넷에 노출하지 마세요.
• 큰 PDF는 시간이 걸립니다(페이지당 수 초~수십 초).

── OCR / AI-OCR(앱에서 실행) ──
• OCR / 텍스트 추출: 내장 텍스트와 OCR 텍스트를 구분하고 JSON으로 출력하며 백그라운드 실행이 가능합니다.
  - Tesseract: 일본어(가로/세로), 영어, 중국어(간체/번체), 한국어, 그리스어, 러시아어, 아랍어, 히브리어, 수식
  - PaddleOCR: 일본어(가로/세로), 영어, 중국어(간체/번체), 한국어, 러시아어(키릴), 아랍어
• PDF 요약과 AI 프롬프트: 파일 전체 또는 페이지별 LLM 처리(OCR→LLM / Vision).
• LLM은 기본적으로 컴패니언 앱(com.micklab.llama)의 기기 내 서버에 연결하며, 꺼져 있으면 자동 시작을 시도합니다. Ollama / OpenAI 호환 서버도 지정할 수 있습니다.

── PDF 변환 및 구성 ──
• 원본은 변경하지 않으며 결과는 항상 새 파일로 저장합니다(기본 「Download/PDFToolkit」).
• 분할, 병합, 순서 변경, PDF를 이미지로(PNG/JPEG, DPI), 이미지를 PDF로.

── PDF 작성 및 편집 ──
• PDF를 열거나 빈 페이지에서 시작합니다. 텍스트·이미지·도형·그리기·배경을 추가하고, 기존 텍스트를 바꾸거나 삭제하며, 레이어(선택·순서·삭제)를 관리합니다.
• 「페이지 추가/삽입」과 「이 페이지 삭제」로 페이지를 관리합니다. 「적용 후 저장」으로 최종 PDF를 출력합니다.
• 글꼴: Noto Sans JP / Noto Serif JP / M PLUS Rounded 1c / Zen Kaku Gothic New / Klee One / Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR / Noto Sans Arabic / Noto Sans Hebrew / Noto Sans Math / Noto Sans Symbols 2 (SIL OFL). 처음 선택할 때 다운로드하며 이후 오프라인으로 사용합니다. 아랍어·히브리어(오른쪽→왼쪽)는 자동으로 처리됩니다.

── 환경 설정 ──
• OCR 설정 및 모델 관리: Tesseract / PaddleOCR 모델, 글꼴, LLM 연결.
• 언어: 앱 표시 언어 전환.
• 사용 설명서 / 개인정보처리방침 / 저작권 표시(본문 복사 가능).

── 네트워크 ──
• 모델·글꼴의 최초 다운로드, 설정한 LLM 서버로의 요청(기본 127.0.0.1), OCR API로 들어오는 연결에만 네트워크를 사용합니다. 광고와 추적이 없습니다.
""".trimIndent()

private val PRIVACY_KO = """
■ 개인정보처리방침

• 이 앱의 PDF·이미지·OCR 처리는 원칙적으로 기기 내에서 완료됩니다. 파일 내용을 당사 서버로 전송하거나 수집하지 않습니다.
• OCR API 서버를 활성화하면 기기 내 다른 앱이나 LAN의 기기가 보낸 파일을 기기에서 처리하고 결과를 보낸 쪽에 반환합니다. 처리 후 폐기하며 저장하거나 당사로 전송하지 않습니다. API에는 인증이 없으므로 신뢰할 수 있는 네트워크에서만 활성화하세요.
• 네트워크 통신은 다음 경우에만 발생합니다:
  - OCR 모델(Tesseract / PaddleOCR) 또는 글꼴의 최초 다운로드.
  - LLM(Vision, 요약, AI 프롬프트, engine=llm) 사용 시 설정한 LLM 서버로의 요청. 기본값은 기기 내(127.0.0.1)이며, 외부 서버를 지정하면 페이지 이미지와 추출 텍스트가 해당 서버로 전송됩니다.
  - OCR API 서버로의 연결 수신 및 응답.
• 입력 파일은 읽기 전용이며 출력은 항상 새 파일입니다.
• 광고를 표시하지 않으며 광고 ID 수집, 분석, 추적을 하지 않습니다.

문의 사항은 앱 제공자에게 연락해 주세요.
""".trimIndent()

private val LICENSES_KO = """
■ 크레딧 및 오픈소스 라이선스

이 앱은 다음 오픈소스 소프트웨어/폰트를 사용합니다. 각 라이선스 전문은 각 프로젝트의 배포물을 참조하세요.

• Apache PDFBox (pdfbox-android / tom-roush) — Apache License 2.0
• Tesseract OCR (tesseract4android) — Apache License 2.0
• ONNX Runtime (onnxruntime-android) — MIT License
• PaddleOCR 모델 (PP-OCR / RapidOCR 경유 배포) — Apache License 2.0
• 폰트(모두 SIL Open Font License 1.1):
  - Noto Sans JP / Noto Serif JP
  - Noto Sans / Noto Sans SC / Noto Sans TC / Noto Sans KR
  - Noto Sans Arabic / Noto Sans Hebrew
  - Noto Sans Math / Noto Sans Symbols 2
  - M PLUS Rounded 1c
  - Zen Kaku Gothic New
  - Klee One
• AndroidX / Jetpack Compose / Material Components / WorkManager — Apache License 2.0
• Dagger Hilt — Apache License 2.0
• Kotlin / Kotlin Coroutines / kotlinx.serialization — Apache License 2.0
• Coil — Apache License 2.0

위의 폰트는 SIL OFL 1.1에 따라 앱에 포함되고 PDF에 내장됩니다(유료 앱 포함).
""".trimIndent()
