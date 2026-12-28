# プライバシーポリシー — CropTriage (`com.northfield.croptriage`)

**発効日：** 2026年12月27日
**開発者：** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**サポート窓口：** maanindersinghsidhu@gmail.com
**標準ポリシーURL：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. オフラインファーストアーキテクチャとローカルデータ
CropTriageは、コアとなる症状トリアージ、有機IPM希釈計算、CameraXマクロ検査、単一ベッドの処理記録などを完全にオフラインで実行できるように設計されています。栽培ベッド、診断結果、散布スケジュールは、Android RoomとDataStoreを使用してデバイス上にローカル保存されます。当法人がお客様のローカルガーデンログを収集、販売、またはサードパーティの広告主やデータブローカーと共有することはありません。

## 2. カメラ権限（`android.permission.CAMERA`）
カメラアクセスは、葉の裏側を検査したり病変写真を撮影するために**マクロライトレティクル**を開いた場合にのみリクエストされます。ビデオプレビューフレームは厳格にデバイス内に留まり、ユーザーが明示的に**AIフォトトリアージ**を実行しない限り、外部にアップロードされることはありません。

## 3. オプションのプロサービス（Googleサインイン、Cloud Firestore &amp; Firebase AI Logic）
- **Googleサインインとクラウド同期（オプション）：** Google Credential Managerを介してサインインすることを選択した場合、Firebase認証UIDとガーデン記録は、テナントスコープのCloud Firestoreデータベース（`crop-triage`）内の、お客様専用のユーザー所有ドキュメントツリー（`/users/{uid}/...`）に保存されます。
- **Gemini 2.5 Flash 写真トリアージ（Pro）：** **葉を撮影して分析**を明示的にタップすると、選択された写真と症状のメモがHTTPS経由でFirebase AI Logic（`gemini-2.5-flash`）に安全に送信され、構造化されたIPM診断結果のみが返されます。
- **Google Play Billing：** サブスクリプションおよび買い切りの購入（`croptriage_pro_monthly`、`croptriage_pro_yearly`、`croptriage_pro_lifetime`）はGoogle Play Billingによって排他的に処理され、Northfield Software LTDがお支払いカードの詳細を受け取ることは一切ありません。

## 4. データのエクスポートと削除
いつでもCSV、プレーンテキスト、JSON、またはPDFとして台帳をエクスポートできます。アプリ内で個別のログを削除したり、`maanindersinghsidhu@gmail.com`へのご連絡、またはサインアウトしてローカルアプリデータを削除することにより、オプションのクラウド同期済み記録の完全な削除をリクエストすることができます。
