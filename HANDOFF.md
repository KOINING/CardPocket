# CardPocket（卡包 + 接龙奇旅）项目交接文档

你现在接手的是 Android 原生应用 **CardPocket**（包名：`com.koining.cardpocket`）的后续开发。请在动手前先完整阅读以下信息与开发规范。

---

## 一、项目基本信息

- **仓库**：`https://github.com/KOINING/CardPocket`（主分支 `main`）
- **当前版本**：`v1.3.43`（`versionCode = 178`，本交接文档提交；最新功能/修复基线提交为 `bdf178b` / `v1.3.42`）
- **技术栈**：Kotlin + Jetpack Compose (Material 3) + Kotlinx Serialization
- **SDK 配置**：`compileSdk = 36`，`minSdk = 26`，`targetSdk = 35`，`abiFilters = arm64-v8a`
- **CI 构建**：推送到 `main` 后，GitHub Actions（`.github/workflows/android-apk.yml`）自动运行 `testDebugUnitTest assembleRelease`（启用 R8 混淆与固定签名）并发布 APK 到 `latest-debug` Release。
- **本地构建与测试命令**：
  ```bash
  # 运行单元测试（必须全部通过）
  ./gradlew testDebugUnitTest --no-daemon

  # 构建 Debug APK（产物：app/build/outputs/apk/debug/app-debug.apk）
  ./gradlew assembleDebug --no-daemon

  # 构建 Release APK（与 CI 一致，含 R8 混淆）
  ./gradlew assembleRelease --no-daemon
  ```

---

## 二、APP 功能与使用介绍

### 1. 主应用（纯本地离线加密卡包）
- **离线加密存储**：`PBKDF2WithHmacSHA256`（120,000 次迭代）+ `AES-256-GCM`，原子写入，`allowBackup="false"`。
- **银行卡 / 账号 / 证件 / 自定义卡片**：
  - 离线 BIN 识别主流银行与卡组织、Google ML Kit 离线拍照 OCR。
  - 加密证件照附件（支持斜向防盗水印导出）。
  - TOTP 动态验证码（RFC 6238）、密码强度体检、随机密码生成器。
- **安全锁**：主密码 + Android Keystore 生物识别解锁、防暴力破解递增冷却、`FLAG_SECURE` 防截屏、30 秒自动清空剪贴板、`.cpbak.json` 加密备份导入/导出。
- **实用工具与休闲模块**：
  - `ToolsHubScreen`（工具中心）、`LedgerScreen`（记账）、`SubscriptionsScreen`（订阅）、`PrepaidCardsScreen`（预付卡）、`FocusTimerScreen`（专注计时）、`DailyFortuneScreen`（每日运势）。
  - `MiniGamesScreen`（轻松小游戏）：内含 2048、舒尔特方格、折光扫雷（`MinesGameSection`）、极简数独（`SudokuGameSection`）、木鱼/解压（`WoodenFishSection` / `StressToyScreen`）以及重点打磨的 **「接龙奇旅」**。
- **本地闪退日志捕获**：`MainActivity` 已内置轻量未捕获异常记录器，若真机发生闪退，下次打开 App 会弹出带「复制并关闭」按钮的日志窗口（ProGuard 已保留 `SourceFile, LineNumberTable`）。

### 2. 「接龙奇旅」（参考《solitaire(ish)》的 Roguelike 接龙 + 经典接龙）
入口：`轻松小游戏` → `接龙奇旅`。

#### 游戏模式
- **接龙奇旅（主模式）**：
  - 6 列牌桌 + 左上蓝背抽牌库/废牌区 + 右侧特权卡槽（自由摆放、触发抬升发光、上拖出售）。
  - **基础规则**：红黑交替降序接龙（支持 `闭环接龙`、`自由落座`、`甜蜜重叠` 等规则卡改写）；牌链达到可计分条件后点击右下 ▶ 提交结算，越过桌面虚线（4+/6+/8+ 张）有额外高度底分奖励。
  - **18 关标准通关**：每 3 关出现 1 位国王挑战（Boss），共 6 位国王。**第 18 关通关**后弹出选择：**「荣誉结算」**（额外奖励 +15 皇家徽记）或 **「继续无尽模式」**（牌桌关卡显示 `无尽 · 第 X 关`）。
  - **底层道具与 Switcher（Layer 4）**：左侧为白色极简无字图标道具卡（点击使用，**长按**弹出说明气泡）；右侧为 3 组白色叠堆 Switcher（`升一点 ▲▲` / `变色 ◐` / `降一点 ▼▼`，消耗金币），点击顶层卡有弹跳反馈。
  - **过关结算与商店**：结算页（`SolitaireStageClearScene`）展示得分与金币明细（通关/Boss/节俭/利息/额外奖励），商店支持锁定商品（递增金币消耗）、刷新、跳过非 Boss 关（+4 金币）、稀有度徽章/边框。
  - **防溢出护栏**：`targetScoreForStage` 与 `calculateScorePreview` 均有 `Double.isFinite` 及 `MAX_FINITE_SCORE = 1.0e18` 护栏，防止高关出现 `Infinity`/`NaN`。
- **每日挑战**：固定日期种子（`todaySeedKey`），支持连胜统计与每日最佳纪录。
- **经典接龙（Classic Klondike）**：
  - 7 列桌面、4 个花色 `A→K` 基础堆、抽 1 / 抽 3 模式（局中切换需确认）。
  - 支持点击移牌、**桌面整叠拖拽 + 合法落位列亮黄边框**、撤销、智能提示、自动收牌、独立计时器与胜场统计。
- **外围系统**：
  - **技能图鉴（Solidex）**：分类/搜索浏览与解锁记录。
  - **皇家强化（Upgrades）**：使用「皇家徽记」永久升级初始金币、特权槽上限、结算次数等。
  - **成就与个人最佳纪录**：独立成就页顶部提供 **「个人最佳纪录」** 卡片，支持按 **`奇旅 / 每日 / 经典`** 筛选；支持 `"经典"` 成就筛选。
  - **音频与偏好**：内置程序化 BGM（`SolitaireBgmPlayer` + 支持自定义本地音频导入，已做 16-bit PCM 偶数帧缓冲对齐与后台线程 `runCatching` 兜底）与程序化音效（`SolitaireSfxPlayer`，支持计分连击逐拍升调 `pitch` 及后台线程兜底）。暂停菜单提供 **`快速计分`** 与 **`减少动效`** 两个独立开关。

---

## 三、核心目录与关键文件地图

### 入口与诊断
- `MainActivity.kt`：主入口、导航路由、主题/防截屏配置、**本地闪退日志捕获弹窗**。
- `app/proguard-rules.pro`：保留 `kotlinx.serialization` serializer、枚举 `values()` / `valueOf(String)` 以及 `SourceFile, LineNumberTable`。

### `data/` 核心引擎
- `SolitaireRoguelikeEngine.kt`：「接龙奇旅」全部数据模型、规则、计分预览/结算、商店、成就、防溢出护栏、`PerkId`（含 `SEVEN_CROWN` / `SEVEN_GOLD` 等 `7` 流派平衡卡）、第 18 关 `honorCleared18` / `isEndless` / `continueEndless()` / `finishHonorRun()`、JSON 编解码（`ignoreUnknownKeys = true`）。
- `ClassicSolitaireEngine.kt`：经典克朗代克接龙规则、拖拽/移动、撤销、提示、自动收牌、统计与序列化。
- `SolitaireSfxPlayer.kt`：零依赖 PCM 程序化音效，支持 `play(sfx, pitch = 1f)`，全链路 `runCatching` 兜底。
- `SolitaireBgmPlayer.kt`：BGM 播放与音量/自定义音频管理，偶数帧缓冲对齐与全链路 `runCatching` 兜底。

### `ui/screens/` 接龙奇旅界面
- `SolitaireRoguelikeScreen.kt`：总路由、状态持久化（SharedPreferences）、方向/系统栏 `runCatching` 兜底、主牌桌 `SolitaireTableScene`（已完整绑定 `reduceMotion` 与 `onPlaySfx`）、Layer 4（道具卡长按气泡 + Switcher 叠堆弹跳）、逐拍升调计分回放、拖拽出售特权卡、暂停菜单（含 `快速计分` / `减少动效`）。
- `SolitaireStageClearScene.kt`：过关结算页、金币滚动动画、飘浮背景卡（尊重 `reduceMotion`）、第 18 关「荣誉结算 / 继续无尽模式」选择栏。
- `SolitaireClassicScene.kt`：经典接龙 UI（顶部 `LobbyIconPill` + `抽1/抽3` 毛玻璃胶囊、Waste 滑入翻牌、Foundation 脉冲、3D 翻牌、整叠拖拽与亮黄落位框）。
- `SolitaireLobbyScene.kt`：游戏首页（1 主按钮 + 2 并排副按钮布局、右上悬浮图标组、每日目标条）。
- `SolitaireShopScene.kt`：商店界面（稀有度徽章/边框、锁定角标）。
- `SolitaireMetaScenes.kt`：技能图鉴（Solidex）、皇家强化（Upgrades）、成就徽章页 + **个人最佳纪录筛选卡片**。
- `SolitaireCardArt.kt`：扑克牌面、卡背、技能卡面插画与角标映射（`SEVEN_` 前缀统一映射 `"7"`）。
- `SolitaireDialogs.kt`：规则说明、牌型/底分说明、暂停与确认弹窗。

### `app/src/test/` 单元测试
- `SolitaireRoguelikeEngineTest.kt`：奇旅引擎、商店、跳过关卡、防溢出、第 18 关通关/无尽/`SEVEN_CROWN`/`SEVEN_GOLD` 等测试。
- `ClassicSolitaireEngineTest.kt`：经典接龙规则与统计测试。
- `ui/MiniGamesSolitaireLaunchTest.kt`：Robolectric 启动回归测试（覆盖全新状态与第 5 关存档状态点击「接龙奇旅」卡片）。

---

## 四、必须严格遵守的开发规则与用户偏好

1. **版本递增与推送规则（非常重要）**：
   - **只有明确要求推送代码到 GitHub 时**，才递增 `app/build.gradle.kts` 中的 `versionCode` 与 `versionName`。
   - 如果只是本地修改、**没有推送**，**不要**递增版本号，也**不要**在回复末尾写「递增版本至 v1.3.xx」，只需说明「此次更改未推送」。
   - 未经明确要求，**不要**自动 `git push`。
2. **验证与截图清理**：
   - 每次代码改动后运行 `./gradlew testDebugUnitTest --no-daemon` 确保全部测试通过。
   - 如果单元测试改动了 `docs/screenshots/` 下的已跟踪截图文件，执行 `git checkout -- docs/screenshots/` 恢复，提交前用 `git status --short` 确认无无关改动。
3. **UI 与视觉统一规范**：
   - 顶部滚动页面（图鉴、设置、皇家强化、成就等）统一使用项目现有的 `ProgressiveBlurTopContainer`，并适配当前牌桌主题色与暗色模式。
   - **不要**在半透明背景上叠加 `.shadow(...)`（会导致按钮内部出现一块更暗的矩形阴影）；需要阴影时使用实色背景或仅在 `alpha >= 0.99f` 时加阴影。
   - 圆形/胶囊按钮水波纹保持圆形/胶囊裁剪（先 `.clip(...)` 再 `.clickable(...)`），避免方形水波纹。
   - 「接龙奇旅」左侧道具卡保持极简无字图标卡面（对齐《solitaire(ish)》），详细信息用长按气泡展示。
4. **真机稳定性与无障碍**：
   - 所有新增的持续性/大幅度动画（飘浮、洗牌抖动、翻滚、弹跳等）必须尊重 `reduceMotion`（暂停菜单 `减少动效` 开关）。
   - 计分回放保持支持「长按加速」与「点此跳过」，文案不要自相矛盾。
   - `LaunchedEffect` 中的定时回调（如经典模式计时器）不要捕获旧的 `state` 快照，应使用独立回调（如 `onTickSecond()`）更新最新状态。
   - 涉及 `AudioTrack`、`MediaPlayer`、`requestedOrientation`、`WindowInsetsControllerCompat` 的调用保持 `runCatching` 兜底，避免真机/分屏/R8 环境下闪退。
5. **编辑习惯**：
   - **不要**对同一个文件并发调用多次编辑工具（此前曾导致参数绑定被覆盖）。
   - 保持改动最小、清晰，不破坏现有未涉及的注释和逻辑。
   - 使用中文与用户交流，回复简洁直接。

---

## 五、近期已完成里程碑
- `fc69656` (`v1.3.35`)：过关结算页、逐牌 `+X` / 特权卡斜标回放、重洗徽标、新解锁弹窗。
- `5098f93` (`v1.3.36`)：独立经典克朗代克接龙模式、技能卡前后翻阅、牌库分布统计、4 项经典成就。
- `6402132` (`v1.3.37`)：`SWEET_TREAT` / `WILD_CARD` / `DUPLICATE_STACK`、长按加速、金币滚动动画、成就进度条。
- `6d739d2` (`v1.3.38`)：Boss 入场横幅与预告、点击跳过回放、跳过非 Boss 关(+4币)、稀有度徽章/边框、经典 3D 翻牌、大厅每日目标。
- `f97f7b4` (`v1.3.39`)：修复经典计时器回退、Layer 4 重构为白色道具卡 + 3 组 Switcher 叠堆、大厅 1+2 按钮布局、洗牌扇抖动。
- `f878213` (`v1.3.40`)：真正的 `减少动效`、Switcher 按压弹跳、SFX 逐拍升调、经典模式整叠拖拽+落位高亮、第 18 关荣誉结算/无尽模式、防溢出护栏、`SEVEN_CROWN`/`SEVEN_GOLD`、个人最佳纪录筛选卡片、道具卡长按气泡。
- `8247677` (`v1.3.41`)：加固方向/系统栏、BGM 偶数帧缓冲对齐与后台线程、SFX 线程异常兜底，补齐 ProGuard 枚举 keep 规则，新增 `MiniGamesSolitaireLaunchTest`。
- `bdf178b` (`v1.3.42`)：补回 `SolitaireTableScene`（`reduceMotion`/`onPlaySfx`）与 `SolitaireStageClearScene`（第 18 关荣誉结算/无尽选择）缺失参数绑定；新增 `MainActivity` 本地闪退日志弹窗与 `SourceFile,LineNumberTable`；**已确认真机不再闪退**。

---

## 六、收到本交接后请先做
1. 简短确认你已了解当前版本、已修复的真机闪退基线（`v1.3.42` / `bdf178b`）及上述开发规则（尤其是「未推送不递增版本」、「不对同一文件并发编辑」和「单元测试全绿」）。
2. 等待我提出下一项具体需求或优化方向。
