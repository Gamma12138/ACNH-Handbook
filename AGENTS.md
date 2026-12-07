# ACNH-Handbook Agent Guidelines

## 核心开发与验收准则

1. **禁止只靠静态代码猜测界面与数据对齐**
   - 迁移网页功能与样式前，优先启动原始网页端并用 `chrome-devtools-mcp` / 浏览器真实截图核对布局、文案、素材与逻辑
   - 完成 UI、配色、动画或布局调整后，必须安装到真机截图目视核验（包括浅色/深色模式、弹窗、横竖屏）

2. **移动端优先，不做机械 1:1 桌面端照搬**
   - 手机竖屏宽度有限，主动精简桌面端装饰性英文标签、冗长副标题、角色语录与重复计数，避免卡片拥挤换行
   - 横屏与小高度视口下避免多层固定顶部控件（`TopAppBar` + 分段栏 + 搜索框 + 分类栏 + 筛选栏）共同占满可视区

3. **视觉重心、比例与细节克制**
   - Hero 卡片右侧插画直接融入绿色主背景（不套多余圆形气泡底框），按比例展示立绘尺寸；功能性小图标（如半球切换）采用标准 `24.dp` 描边图标对齐角落并用 `48.dp` 点击热区，不悬空居中
   - `LinearProgressIndicator` 统一关闭默认 `stopIndicator` 结尾圆点与多余间隙，防止 `0%` 或浅色轨道末端出现孤立杂点

4. **筛选控件按维度严格分层**
   - 不得将“一级分类（全部/鱼类/昆虫/海洋）”、“属性条件（真伪/可抓/下月离开）”、“捐赠状态”与“排序方式”混排在同一行横向 Chip 中
   - 一级分类使用独立分段或下划线 `TabRow` 保证单屏可见；次级条件、状态与排序通过折叠菜单或独立分区清晰隔离，并提供快捷重置手段

5. **状态语义色严禁冲突或反直觉**
   - 正向/安全状态（如 `绝无赝品`、`此刻可抓`）使用正向绿系（`primaryContainer`）
   - 风险/警示状态（如 `有赝品`、`存在赝品`、`下月离开`）必须使用警示暖红/橙系（`errorContainer`），鉴伪要点卡片不得混用与语义无关的青蓝（`tertiaryContainer`）或绿底
   - 深色模式下注意徽章圆点、分隔线与容器色对比度，避免 `tertiaryContainer` 等暗色调在深绿背景上隐身

6. **数据命名与内容贴合玩家习惯**
   - 配种结果与亲本展示完整可读花名（如 `粉玫瑰`、`商店白玫瑰`、`特殊粉玫瑰`），避免 `x种子` 等生硬机器拼接（如 `18 种白色基因型` 优于 `18 种白基因型`）
   - 指南、卡片与帮助说明严禁编造原数据或原手册中不存在的数值与图片资产
   - `amiibo`、`DIY` 等游戏专有英文术语保持原文，不得自行翻译为“联动卡片”等非玩家惯用译法

7. **中文文案规范（继承全局规则）**
   - README、说明文段落末句不加句号「。」；UI 短文本（按钮、标签、标题、空状态、错误提示等）及多句说明最后一句不加句号「。」，内部句间标点保留
   - 英文段落、代码注释、提交信息、命令与路径保持原样

8. **Android 工程与提交约定**
   - 阶段验收命令：`./gradlew test lint assembleDebug :tools:content-sync:verifyContent "-Pksp.incremental=false"`，只在完成一个里程碑或即将发布时执行
   - 修改按模块和职责自主分批提交，保持工作区干净

## 编译性能（未发布阶段优先）

本项目在 Windows 上有三个固定成本：冷 Gradle daemon、配置缓存未命中、资源打包与杀软扫描。增量编译本身是生效的，慢通常来自每次构建都退化成冷启动。日常迭代按下面执行，把完整验证留到阶段验收

1. **日常只跑单模块或单任务**
   - 只改 UI：`./gradlew :app:assembleDebug --offline`
   - 只改纯逻辑：`./gradlew :core:domain:test --offline` 或 `:core:model:test --offline`
   - 只改内容工具：`./gradlew :tools:content-sync:compileKotlin --offline`
   - 日常不要带 `lint`、`test`、`verifyContent`，这些留给阶段验收与 CI

2. **固定任务集，保护配置缓存**
   - 同一阶段反复用同一条命令，不要每次更换任务组合，配置缓存按任务集与参数做键
   - 判断命中：输出出现 `Configuration cache entry reused` 与大量 `UP-TO-DATE` 即正常；出现 `Calculating task graph` 说明这次是冷启动

3. **让 Gradle daemon 活着**
   - 在同一个常驻终端或 Android Studio 里连续构建，不要每次新开 shell，也不要在构建后立刻收掉进程树
   - 实测同一 shell 连续两次 `gradlew help`：冷启动 41 s，复用 2.9 s，固定成本全在冷启动

4. **改动以下文件等于全量重编，动手前先想清楚**
   - `gradle/libs.versions.toml`、`gradle.properties`、`build-logic/**` 会让配置缓存与所有模块失效
   - 改 `:core:model` 或 `:core:domain` 会级联重编 `:app` 与 5 个 feature 模块，尽量一次性改完再构建

5. **KSP 与 Hilt**
   - 日常不加 `-Pksp.incremental=false`，只在发布验收时加
   - Hilt 的 `hiltAggregateDeps`、`hiltJavaCompile` 与 `transformDebugClassesWithAsm` 每个变体都要跑，频繁改带 Hilt 注解的页面时接受这段成本，不要反复 clean

6. **资源与 APK**
   - 2,463 个 asset、42.76 MB 图片、57 MB APK，任何 assets 变动都会触发 `mergeDebugAssets`、`compressDebugAssets`、`packageDebug`
   - 只改 Kotlin/Compose 文案时不要碰 `core/data/src/main/assets`

7. **不要 clean**
   - Gradle 用 up-to-date 与构建缓存自行处理过期产物，`clean` 只会让下一次构建从零开始

8. **杀软排除（机器级一次性配置）**
   - 给 Windows Defender 与火绒加排除：项目根目录、`%USERPROFILE%\.gradle`、`%USERPROFILE%\.android`、`%LOCALAPPDATA%\Android\Sdk`
   - 没有排除时实时扫描会反复读 1.7 GB 构建产物与 9,000+ 个构建缓存文件

9. **阶段验收才跑完整命令**
   - `./gradlew test lint assembleDebug :tools:content-sync:verifyContent "-Pksp.incremental=false"`
   - 这是唯一需要关掉 KSP 增量的场景，用来确认全量下也干净通过
