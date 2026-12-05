# ACNH Handbook（Android）

《集合啦！动物森友会》中文岛屿手册的 Android 原生版本，从 Vue 3 网页手册迁移而来

- 全 Kotlin：应用代码、Gradle 构建逻辑、测试与内容转换工具
- Jetpack Compose + Material Design 3，固定品牌配色，不启用动态取色
- 完全离线：不申请 `INTERNET` 权限，不使用 WebView 或 JS 运行时
- 数据与 WebP 素材随 APK 打包，存档通过 DataStore 保存并兼容网页版备份文件

## 当前进度

| 里程碑 | 内容 | 状态 |
| --- | --- | --- |
| M0 | 仓库与工程骨架 | 进行中 |
| M1 | 内容快照与数据层 | 待开始 |
| M2 | 设计系统与导航壳 | 待开始 |
| M3 | 花卉与计算器 | 待开始 |
| M4 | 博物馆 | 待开始 |
| M5 | 岛民、NPC、流程与活动 | 待开始 |
| M6 | K.K. 唱片 | 待开始 |
| M7 | 料理与食材 | 待开始 |
| M8 | 统一备份与迁移 | 待开始 |
| M9 | QA 与发布 | 待开始 |

## 模块结构

```text
app/                Application、MainActivity、根导航与 Hilt 聚合
core/model          可序列化 DTO 与内容元数据
core/domain         纯 Kotlin 算法与 UseCase
core/data           assets 读取、DataStore、Repository
core/designsystem   MD3 主题、颜色、排版、形状、通用组件
core/testing        测试夹具与 Fake
feature/*           每个一级功能的 Compose UI
tools/content-sync  内容快照转换与校验工具
build-logic         Gradle convention plugins
```

## 构建

环境：JDK 17+、Android SDK Platform 36、Build Tools 36.1.0

```bash
./gradlew testDebugUnitTest lint assembleDebug
```

安装到已连接设备：

```bash
./gradlew installDebug
```

## 内容同步

内容工具把网页仓库的 JSON 与 WebP 复制进 `core/data/src/main/assets`，并生成带 SHA-256 的
`content-manifest.json`

```bash
./gradlew :tools:content-sync:run --args="--json ../acnh-island-handbook/src/data --images ../acnh-island-handbook/public/assets --assets core/data/src/main/assets --commit c003505"
```

## 许可

代码使用 MIT。Nintendo 游戏名称、角色与素材权利归 Nintendo，不在 MIT 授权范围内，详见
[NOTICE](NOTICE)
