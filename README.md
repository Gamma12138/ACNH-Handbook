# 动森小手册 · ACNH Handbook（Android）

一款面向《集合啦！动物森友会》（Animal Crossing: New Horizons 3.0）玩家的纯离线 Android 原生岛屿手册，基于 Jetpack Compose、Kotlin 与 Material 3 构建，从网页手册完整演进并扩展移动端专属交互体验

## 核心特性

- **完全离线运行**：零网络权限，不依赖 WebView 或外部接口，全部游戏图鉴、WebP 图示与音频频谱数据随 APK 本地打包，个人进度存放于本机 DataStore
- **任天堂官方四语言本地化**：完整支持**简体中文 / 繁體中文 / 日本語 / English** 与 Android 13+ 系统级 Per-App Language 联动，全量采用任天堂官方游戏译名，切换语言不影响存档与实体 ID
- **双原生设计语言**：内置 **Material Design 3（融合选择性 MD3 Expressive 弹簧动效、连通式按钮组、波浪进度条与悬浮批量工具栏）**，支持 Android 12+ Material You 动态壁纸取色；同时完整适配 **Miuix / HyperOS** 风格，支持浅色 / 深色 / 跟随系统自由切换
- **岛屿条例全局联动**：支持配置早鸟条例、夜猫条例、优美岛条例与经济复苏条例四项官方条例，实时联动岛民起床/入睡作息与此刻清醒状态、商店实时营业状态、生物/化石/料理 +20% 商店收购价以及花卉繁殖提示
- **跨设备存档互通与桌面微件**：支持全量备份合集与分模块 JSON 导入导出（兼容网页版备份格式），内置 Jetpack Glance「今日岛务」桌面微件，点击可直达今日看板

## 功能模块

| 模块 | 主要能力 |
| :--- | :--- |
| **小岛（主页）** | **今日**：今日岛务看板、实时商店营业状态、现居 10 位岛民送礼与清醒状态速查、此刻未捐紧迫生物（支持一键捐赠与跳转博物馆）及大头菜行情预测器<br>**岛民 / NPC**：417 位岛民（含官方作息、照片箴言、房屋外观与现居管理）、52 位常驻 NPC 与 19 位历代档案，独立追踪相遇与照片<br>**流程与速查**：每日随机轮换的岛民好感相处指南（含 0–255 照片概率模拟）、NPC 解锁路线，以及**岛屿速查**（岛屿条例、设施与巴猎岛 2.0 广场实时摊位、星薇占卜吉凶表、交互式岛屿评价计算器、房屋贷款与 2.0/3.0 仓库扩容、工具耐久与金色工具解锁进度）<br>**活动**：按南北半球与农历/复活节自动换算的节日日历、Nook 购物季节商品、NPC 委托与生日倒计时 |
| **博物馆** | 43 件艺术品真品/赝品并排对比与全屏缩放细看、200 种生物（鱼/虫/海洋）按南北半球（支持页内一键切换）与当前时段筛选「此刻可抓 / 下月离开」及未捐生物最佳时段推算、73 件化石按骨架分组收集与长按批量标记 |
| **花卉** | 8 种花卉完整基因培育路线、苗圃步骤打卡与备注、支持一键自交与基因型展开的 `R/Y/W/S` 孟德尔配种计算器与原理指南 |
| **唱片** | 107 首 K.K. 唱片按心情/隐藏点歌筛选、实时旋转黑胶唱盘与预烘焙频谱可视化、MD3E 波浪播放进度条以及喜爱该唱片的岛民双向跳转 |
| **料理** | 141 道料理食谱按类别与售价排序、多份批量总价与原料计算、42 种食材图鉴与「冰箱反查」（勾选现有食材即刻列出可做与差 1 样料理） |

## 工程架构

```text
app/                Application、MainActivity、根导航壳、设置页、Glance 桌面微件与 Hilt 聚合
core/model          可序列化图鉴 DTO、多语言 Overlay 投影与偏好枚举
core/domain         纯 Kotlin 业务引擎（花卉遗传、生物时段、岛民作息、节日历、大头菜推演、存档编解码）
core/data           assets 本地加载、DataStore 进度仓库与黑胶频谱缓存
core/designsystem   Material 3 / MD3E 与 Miuix 双风格主题、自适应组件、矢量图标与测试标签契约
core/testing        单元测试夹具
feature/*           五大功能模块（flowers / museum / islanders / songs / cooking）的 Compose UI 与 ViewModel
tools/content-sync  内容快照转换、四语言 Overlay 与 SHA-256 完整性校验工具
build-logic         Gradle Convention Plugins
```

## 构建与验收

环境要求：JDK 21（Gradle Daemon 工具链，字节码目标 17）、Android SDK Platform 37.2（`compileSdk 37.2` / `targetSdk 37` / `minSdk 26`）

```bash
# 完整阶段验收（全模块单测 + Lint + Debug 构建 + 四语言内容完整性校验）
./gradlew test lint assembleDebug :tools:content-sync:verifyContent "-Pksp.incremental=false"

# 安装至已连接真机或模拟器
./gradlew installDebug

# 真机模块化端到端测试（覆盖全模块交互、四语言热切换、双风格与存档持久化）
./gradlew :app:connectedDebugAndroidTest
```

## 内容同步

内容同步工具负责将上游网页手册的 JSON 数据、四语言本地化 Overlay 与 WebP 素材同步至 `core/data/src/main/assets`，并生成带 SHA-256 校验的 `content-manifest.json`

```bash
./gradlew :tools:content-sync:run --args="--json ../acnh-island-handbook/src/data --images ../acnh-island-handbook/public/assets --assets core/data/src/main/assets --commit b4710f5"
```

## 作者与许可

作者：[Gamma12138](https://github.com/Gamma12138)

项目代码基于 MIT 协议开源。Nintendo 游戏名称、角色形象、译名与相关素材权利归 Nintendo 所有，不在 MIT 授权范围内，详见 [NOTICE](NOTICE)
