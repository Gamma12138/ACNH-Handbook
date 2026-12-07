# 动森小手册（ACNH-Handbook）后续规划与功能路线图

> 本文件基于当前已落地的离线原生架构（`:app` + 5 个 `:feature:*` + 4 个 `:core:*` + `:tools:content-sync`），记录已落地的高价值新功能里程碑与 **Miuix / HyperOS UI** 第二套设计风格实现总结

---

## 一、已落地的功能方向（按玩家价值排序）

### 1.「我的小岛」现居 10 位邻居标记 + 今日待办看板（已完成）

**解决的核心痛点**
目前图鉴已支持记录全 417 位小动物的「相遇」与「获得照片」，但缺少“这 10 只目前正住在我岛上”的现居标记，导致日常游玩时仍需反复搜名字查偏好

**拟定能力**
- **现居居民标记（最多 10 位）**
  - 在岛民卡片与详情页新增「现居岛上」开关（上限 10 位时给出清晰提示与快捷替换）
  - 兼容升级 `IslandersSave`（保留现有 `met` / `photos` 字段向后兼容，新增 `residents: List<String>` 字段并同步更新 `SaveCodecs`）
- **「今日岛务」轻看板**
  - **今日 / 近期生日倒计时**：优先置顶现居邻居的生日提醒，其次展示当月或当日岛民生日
  - **现居送礼速查条**：一屏横向展示当前最多 10 位邻居喜欢的颜色、风格与推荐礼物安全提示
  - **此刻未捐鱼虫提醒**：结合玩家半球、当前时间与未捐赠记录，过滤出「此刻可抓且本月/下月即将离开」的高优先级生物
  - **当季进行中活动 / Nook 商店限定**：自动高亮 `EventStatus.Live` 节日与当期限定物品

---

### 2.「料理食谱已学会」收集度 & DIY 图鉴扩展（已完成食谱进度，DIY 保留扩展口）

**解决的核心痛点**
目前 5 个模块中，花卉、博物馆（316）、K.K. 唱片（107）、岛民（417 + NPC）均具备收集进度追踪与备份能力，唯独 141 道料理目前仅提供查询与冰箱反查，缺少「已学会 / 未学会」进度追踪

**拟定能力**
- 在 `ProgressRepository` 与 JSON 备份协议中新增 `cooking.learned`（不用保证向后兼容，因为这个项目就是我个人使用的）
- 在 `CookingScreen` 中增加「全部 / 已学会 / 未学会」状态分段与卡片快捷勾选、支持批量勾选，并在详情页与设置页存档概览中展示「料理已学会进度」
- 后续如有数据源扩展，可在此基础上平滑延伸至常规家具 DIY / 配方收集清单

---

### 3. 花卉培育步骤打卡（「我的杂交苗圃进度」）（已完成）

**解决的核心痛点**
蓝玫瑰、紫风信子等 4–5 步培育路线周期较长，玩家常常忘记岛上花田正处于路线第几步，或混淆商店白花与杂交中间代白花

**拟定能力**
- 在 `FlowersTab.Routes` 每条目标花色路线的 `第 N 步` 卡片旁增加轻量化「本步已完成 / 当前所在步骤」本地状态持久化
- 支持在路线页记录少量本地备注标签（例如花圃区域提示），并一键携带当前步骤双亲基因进入「配种计算」试算概率

---

### 4. 大头菜价格预测计算器（已完成）

**解决的核心痛点**
每周一至周六上下午大头菜报价波动计算是玩家高频离线刚需，纯数学区间推演非常适合完全无网环境

**拟定能力**
- 独立轻量工具页或收纳于岛务工具入口：录入周日买入价与周一至周六 AM/PM 报价
- 纯本地推演 4 种经典价格模型（波动型、大涨三期型、递减型、小涨四期型）概率分布、本周保底最低价与峰值预期区间
- 提供简洁折线范围图，明确区分“已知实际报价”与“模型预测范围”，绝不编造确定性结论

---

### 5. Android 系统级原生体验与跨模块联动（已完成）

- **岛民 ↔ 唱片双向直达跳转**
  - 在 `SongVinylDetailSheet` 的「最喜欢这首歌的岛民」列表中点击任意岛民头像/姓名，直接拉起该岛民详情或跳转定位
  - 在 `VillagerDetailSheet` 点击「喜欢的歌」，直接打开对应曲目的黑胶唱片详情与实时频谱弹窗
- **Material You 动态壁纸取色开关**
  - 在设置页「外观与风格」增加「使用系统壁纸动态取色」开关，默认仍保持动森森林绿品牌主色，允许追求原生 Android 14+ 统一感的用户切换动态取色
- **桌面微件（Jetpack Glance Widget）**
  - 提供轻量化桌面小组件：展示今日/即将到来的岛民或玩家生日、当前小时新登场且未捐赠的生物数量，点击直达对应模块

---

## 二、Miuix UI 风格适配（已完成）

项目已在 `:core:designsystem` 的 [StyleRegistry.kt](file:///c:/Users/jinpe/Workspaces/ACNH-Handbook/core/designsystem/src/main/kotlin/com/devil/acnhandbook/designsystem/StyleRegistry.kt) 与 [AcnhAdaptiveComponents.kt](file:///c:/Users/jinpe/Workspaces/ACNH-Handbook/core/designsystem/src/main/kotlin/com/devil/acnhandbook/designsystem/AcnhAdaptiveComponents.kt) 中完成 **Miuix (`0.8.8`) / HyperOS** 深度适配，同时保持业务 `:feature:*` 模块零 Miuix 直接依赖，默认维持 Material Design 3，可在设置页随时无缝切换

### 1. 架构目标与边界

- **状态与逻辑零改动**：所有 `ViewModel`、`core:domain`、`core:data` 完全复用，不感知底层渲染皮肤是 MD3 还是 Miuix
- **通过 CompositionLocal + 渲染器桥接**：通过扩展 `AcnhStyleRenderer`（或配套组件适配器 `LocalAcnhStyleComponents`），把顶栏、底部导航、弹窗、分段切换与卡片容器的差异收敛在 `:core:designsystem` 内部

### 2. 分层适配映射清单

| 设计语言部件 | Material 3（当前实现） | Miuix（规划映射） |
| :--- | :--- | :--- |
| **主题根容器** | `AcnhTheme` + MD3 `ColorScheme` | `MiuixTheme` + 动森森林绿语义色板映射 |
| **主导航框架** | `NavigationSuiteScaffold` (`NavigationBar` / `NavigationRail`) | 小屏接入 `Miuix` 悬浮/沉浸式 `BottomBar`，横屏/平板继续映射 `NavigationRail` 或侧边栏 |
| **顶部导航栏** | `TopAppBar` | `Miuix` 大标题可折叠 `TopAppBar` / 标准 `SmallTopAppBar` |
| **一级维度分段切换** | `SingleChoiceSegmentedButtonRow` / `SecondaryTabRow` | `TabRow` / Miuix 圆角胶囊分段控件（保留单屏可见与横屏紧凑高度） |
| **卡片与容器圆角** | `MaterialTheme.shapes` + `OutlinedCard` / `ElevatedCard` | Miuix 大圆角轻描边 `Card`（适配小米澎湃平滑曲率与层级底色） |
| **模态弹窗与底部面板** | `ModalBottomSheet` / `AlertDialog` | Miuix `SuperBottomSheet` / `SuperDialog`（保留预测性返回与防误触语义屏蔽） |
| **交互控件** | `FilterChip`、`Switch`、`AcnhCompactSlider` | Miuix `Slider` / `Checkbox` / 统一 `AcnhCompactSlider` 色彩适配器 |

### 3. 分阶段实施步骤

1. **阶段 M1：引入依赖与字体/色彩桥接**
   - 在 `gradle/libs.versions.toml` 与 `core:designsystem/build.gradle.kts` 引入稳定版 Miuix Compose 依赖
   - 在 `MiuixStyleRenderer` 实现 `isAvailable = true`，定义亮色与暗色两套动森生态主题 Token（确保正面绿 `primaryContainer` 与警示红/橙 `errorContainer` 在深浅模式下对比度均符合 `AGENTS.md` 第 5 条要求）
2. **阶段 M2：核心外壳与基础控件适配**
   - 适配 `AcnhHandbookApp` 导航容器、设置页 `SettingsScreen`、帮助弹窗 `HelpBottomSheet` 及 `core:designsystem` 共用组件（`AcnhSearchField`、`AcnhDropdownFilterChip`、`AcnhEmptyState`、`AcnhProgressBar`、`AcnhCompactSlider`）
3. **阶段 M3：五个业务模块逐页对齐与双风格真机回归**
   - 核查「花卉」「博物馆」「岛民」「唱片」「料理」在 Miuix 皮肤下的黑胶唱盘、32 频段 Canvas 频谱、两列网格密度与横屏适配
   - 真机截图对比 MD3 与 Miuix 在浅色/深色、横/竖屏与各类模态弹窗下的表现，确保无文字截断、无层级错位与无语义色冲突

---

## 三、质量保障与提交原则

- 任何新增能力或 UI 主题扩展均需同步补充对应的单元测试、Compose UI 端到端测试与 `:tools:content-sync:verifyContent` 校验
- 遵循 `AGENTS.md` 中的真机目视验收流程、移动端优先精简原则及中文 UI 无末句号规范
