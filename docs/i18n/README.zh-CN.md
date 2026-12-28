# CropTriage — 园艺害虫、营养诊断与有机 IPM 台账

**离线诊断园艺病害与营养缺乏，结合有机 IPM 与采收前安全间隔期（PHI）保障安全丰收。**

CropTriage (`com.northfield.croptriage`) 是一款专为家庭菜园种植者、果园管理者和市场园艺师打造的离线优先 Android 农艺工具。它将涵盖 **42 种可食用作物与果树**的确定性**“症状诊断决策树”**、**“交互式叶片部位症状图谱”**、**“OMRI 列名有机 IPM 稀释计算器”**、**“采收前安全间隔期（PHI）倒计时”**以及用于叶背害虫检查的**“CameraX 微距补光网格”**完美结合。

## 核心功能

### 免费版（100% 离线、无广告、无强制登录）
- **症状诊断决策树**：在 42 种蔬菜和果树中精准区分移动性（`N`、`P`、`K`、`Mg`）与非移动性（`Ca`、`Fe`、`B`）营养缺乏、真菌病害及刺吸式害虫。
- **交互式叶片部位图谱**：点击新叶/顶部冠层、老叶/底部冠层、茎部/叶背面，可视化失绿、同心圆斑、白粉病与相似症状警告。
- **有机 IPM 药箱混合计算器**：针对 12 种 OMRI 列名有机资材，提供美制（`gal / fl oz / tbsp / tsp`）与公制（`L / mL`）精准稀释比例，并附带传粉昆虫傍晚喷雾安全窗口提示。
- **CameraX 微距补光网格**：内置 1x-4x 微距放大镜、毫米网格与手电筒切换，方便检查叶背红蜘蛛与孢子。
- **种植区日志与采收安全小组件**：通过通知、桌面 Glance 小组件、CSV 及纯文本导出追踪活跃的 PHI 解除日期。

### CropTriage Pro 专业版（Google Play Billing v8）
- **Gemini 2.5 Flash 多模态病变诊断**：分析叶片、茎部与果实照片，提供结构化 JSON OMRI IPM 建议及 PHI 限制。
- **无限种植区与果园区块**：追踪跨多个区块与多年的季节性病原体压力。
- **可打印的 IPM 合规 PDF**：导出整洁的市场园艺喷雾与采收解禁台账。
- **多设备云端同步**：可选的 Google 登录备份与独立架构的 Cloud Firestore 同步。

## 隐私承诺
- 核心诊断、计算器、相机网格和种植区日志完全在本地 Room / DataStore 中 **100% 离线运行**。
- **零广告、零追踪 SDK、零强制账号墙**。
- 云端同步和 AI 照片诊断仅在用户明确请求时调用。
- 请参阅 [PRIVACY_POLICY.md](PRIVACY_POLICY.md) 或 [在线隐私政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crop-triage)。

## 从源码构建
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
