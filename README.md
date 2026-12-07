# ACNH Handbook（Android）

《集合啦！动物森友会》中文岛屿手册的 Android 原生版本，从 Vue 3 网页手册迁移并扩展移动端专属能力

- 全 Kotlin：应用代码、Gradle 构建逻辑、测试与内容转换工具
- 双设计风格：支持 **Material Design 3**（默认，Android 12+ 可选开启 Material You 动态壁纸取色）与 **Miuix / HyperOS**（固定采用 HyperOS 纯净中性画布与动森森林绿品牌主色）原生质感切换
- 完全离线：不申请 `INTERNET` 权限，不使用 WebView 或 JS 运行时
- 数据与 WebP 素材随 APK 打包，存档通过 DataStore 保存，支持全部合集与分模块 JSON 导入导出（兼容网页版备份格式）与 Jetpack Glance 今日岛务桌面微件

## 当前进度

| 里程碑 | 内容 | 状态 |
| --- | --- | --- |
| M0 | 仓库与工程骨架 | 完成 |
| M1 | 内容快照与数据层 | 完成 |
| M2 | 设计系统与导航壳 | 完成 |
| M3 | 花卉培育路线、杂交苗圃进度与配种计算器 | 完成 |
| M4 | 博物馆（艺术品真伪对照、生物时段、化石骨架） | 完成 |
| M5 | 岛民、NPC、现居 10 位管理、今日岛务看板与大头菜预测 | 完成 |
| M6 | K.K. 唱片与实时黑胶频谱唱盘 | 完成 |
| M7 | 料理食谱、已学会进度、食材图鉴与冰箱反查 | 完成 |
| M8 | 统一 JSON 备份迁移、跨模块联动与今日岛务桌面微件 | 完成 |
| M9 | Miuix / HyperOS 深度适配、全量 Self-Review 与端到端验收 | 完成 |

## 模块结构

```text
app/                Application、MainActivity、根导航、设置页、Glance 微件与 Hilt 聚合
core/model          可序列化 DTO 与内容元数据
core/domain         纯 Kotlin 算法与 UseCase（花卉遗传、生物时段、节日历、大头菜推演、备份编解码）
core/data           assets 读取、DataStore、Repository 与频谱缓存
core/designsystem   Material 3 / Miuix 双风格主题、G2 连续曲率、自适应组件与测试标签契约
core/testing        测试夹具
feature/*           五个一级功能模块的 Compose UI 与 ViewModel
tools/content-sync  内容快照转换与校验工具
build-logic         Gradle convention plugins
```

## 构建

环境：JDK 17+、Android SDK Platform 36、Build Tools 36.1.0

```bash
./gradlew test lint assembleDebug :tools:content-sync:verifyContent "-Pksp.incremental=false"
```

安装到已连接设备：

```bash
./gradlew installDebug
```

## 内容同步

内容工具把网页仓库的 JSON 与 WebP 复制进 `core/data/src/main/assets`，并生成带 SHA-256 的
`content-manifest.json`

```bash
./gradlew :tools:content-sync:run --args="--json ../acnh-island-handbook/src/data --images ../acnh-island-handbook/public/assets --assets core/data/src/main/assets --commit b4710f5"
```

## 作者与许可

作者：[Gamma12138](https://github.com/Gamma12138)

代码使用 MIT。Nintendo 游戏名称、角色与素材权利归 Nintendo，不在 MIT 授权范围内，详见
[NOTICE](NOTICE)
