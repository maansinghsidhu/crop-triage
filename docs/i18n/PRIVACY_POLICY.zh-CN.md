# 隐私政策 — CropTriage (`com.northfield.croptriage`)

**生效日期：** 2026年12月27日
**开发商：** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK
**支持联系邮箱：** maanindersinghsidhu@gmail.com
**标准政策网址：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage

## 1. 离线优先架构与本地数据
CropTriage 旨在完全离线运行核心症状诊断、有机 IPM 稀释计算、CameraX 微距检查和单种植区处理记录。种植区、诊断结果和喷雾计划均使用 Android Room 和 DataStore 本地存储在您的设备上。我们不会向第三方广告商或数据经纪人收集、出售或分享您的本地园艺日志。

## 2. 相机权限（`android.permission.CAMERA`）
仅当您打开**微距补光网格**以检查叶片背面或拍摄病变照片时，才会请求相机访问权限。视频预览帧严格保留在设备本地，除非您明确触发**AI拍照诊断**，否则绝不会上传。

## 3. 可选的专业服务（Google 登录、Cloud Firestore &amp; Firebase AI Logic）
- **Google 登录与云端同步（可选）：** 如果您选择通过 Google Credential Manager 登录，您的 Firebase 认证 UID 和园艺记录将存储在我们的多租户架构 Cloud Firestore 数据库（`crop-triage`）内的独立用户专属文档树（`/users/{uid}/...`）中。
- **Gemini 2.5 Flash 照片诊断（专业版）：** 当您明确点击**拍摄并分析叶片**时，所选照片和症状备注将通过 HTTPS 安全发送至 Firebase AI Logic（`gemini-2.5-flash`），仅用于返回结构化的 IPM 诊断结果。
- **Google Play Billing：** 订阅和永久买断购买（`croptriage_pro_monthly`、`croptriage_pro_yearly`、`croptriage_pro_lifetime`）均由 Google Play Billing 独家处理；Northfield Software LTD 绝不会获取您的支付卡详细信息。

## 4. 数据导出与删除
您可以随时将台账导出为 CSV、纯文本、JSON 或 PDF。您可以在应用内删除任何单独的记录，或者通过联系 `maanindersinghsidhu@gmail.com` 或登出并删除本地应用数据，请求彻底删除可选的云同步记录。
