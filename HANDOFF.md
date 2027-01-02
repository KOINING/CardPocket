# CardPocket（卡包 + 接龙奇旅）项目交接文档

你现在接手的是 Android 原生应用 **CardPocket**（包名：`com.koining.cardpocket`）的后续开发。请在动手前先完整阅读以下信息、代码结构与硬性开发约束。

---

## 一、项目基本信息与当前仓库状态

- **仓库**：`https://github.com/KOINING/CardPocket`（主分支 `main`）
- **当前版本**：`v1.5.10`（`versionCode = 198`，`app/build.gradle.kts`，已合入并推送至 `main` 的最新基线）
- **仓库基线状态**：
  - `v1.5.10` 已包含自 `v1.5.9` 以来完成的 **11 批《solitaire(ish)》对标排查、玩法规则修正、皇家等级页无黄框重设、全量去黄框及动效/文案优化**，并已同步推送至远端 `main`。
  - 全量单元测试 **177/177 全部通过**，编译 **0 警告、0 报错**。
- **技术栈**：Kotlin + Jetpack Compose (Material 3) + Kotlinx Serialization
- **SDK 配置**：`compileSdk = 36`，`minSdk = 26`，`targetSdk = 35`，`abiFilters = arm64-v8a`
- **CI 构建**：推送到 `main` 后，GitHub Actions（`.github/workflows/android-apk.yml`）自动运行 `testDebugUnitTest assembleRelease`（启用 R8 混淆与固定签名）并发布 APK 到 `latest-debug` Release。
- **本地构建与测试命令**：
  ```bash
  # 运行单元测试（必须全部通过）
  ./gradlew testDebugUnitTest --no-daemon

  # 离线环境运行单元测试（如截图测试改写 docs/screenshots/ 需顺手还原）
  ./gradlew testDebugUnitTest --offline --no-daemon && git checkout -- docs/screenshots/ 2>/dev/null || true

  # 构建 Debug APK（产物：app/build/outputs/apk/debug/app-debug.apk）
  ./gradlew assembleDebug --no-daemon

  # 构建 Release APK（与 CI 一致，含 R8 混淆）
  ./gradlew assembleRelease --no-daemon
  ```

---

## 二、APP 功能概览

### 1. 主应用（纯本地离线加密卡包）
- **离线加密存储**：`PBKDF2WithHmacSHA256`（120,000 次迭代）+ `AES-256-GCM`，原子写入，`allowBackup="false"`。
- **银行卡 / 账号 / 证件 / 自定义卡片**：离线 BIN 识别、Google ML Kit 离线拍照 OCR、加密证件照附件（斜向防盗水印导出）、TOTP 动态验证码（RFC 6238）、密码强度体检与生成器。
- **安全锁与备份**：主密码 + Android Keystore 生物识别解锁、递增防暴力破解冷却、`FLAG_SECURE` 防截屏、30 秒自动清空剪贴板、`.cpbak.json` 加密备份导入/导出。
- **实用工具与休闲模块**：`ToolsHubScreen`、`LedgerScreen`、`SubscriptionsScreen`、`PrepaidCardsScreen`、`FocusTimerScreen`、`DailyFortuneScreen`，以及 `MiniGamesScreen`（2048、舒尔特方格、折光扫雷、极简数独、木鱼/解压、**接龙奇旅**）。
- **本地闪退日志捕获**：`MainActivity` 内置未捕获异常记录器，真机闪退后下次启动弹出带「复制并关闭」的日志窗口（ProGuard 保留 `SourceFile, LineNumberTable`）。

### 2. 「接龙奇旅」（对标《solitaire(ish)》的 Roguelike 接龙 + 经典接龙）
入口：`轻松小游戏` → `接龙奇旅`。

#### 核心玩法与规则现状
- **接龙奇旅（主模式）**：
  - 6 列牌桌 + 左上抽牌库/废牌区 + 顶栏技能卡槽 + 暂存槽（HOLD）+ 底部道具与 3 组改牌卡（Switcher：`升一点` / `变色` / `降一点`）。
  - **18 关标准通关 + 无尽模式**：每 3 关出现 1 位国王 Boss 挑战（`stage % 3 == 0`），第 18 关通关后可选择「荣誉结算」或「继续无尽模式」。
  - **独立镀膜（`CardCoating`）与图腾（`Totem`）**：与图腾独立共存的 4 种镀膜（箔金 `+15`、全息 `+0.35x`、电击相邻 `+12`、蜕变结算后点数永久 `+1`）；虚影牌（`isVirtual`）绝不洗白进 `masterDeck`，也不触发蜕变飘字；`DUPLICATE_STACK`、`Totem.CLONE`、`PerkId.GROWTH_SPURT` 均严格保留 `isVirtual`。
  - **改牌卡（Switcher）与道具规则**：改牌卡效果仅在本关生效（过关恢复原貌，不污染永久牌库），金币价格封顶 5 金；`CHAIN_GHOST` 尊重 `NO_TENS`/`BAN_ACES` 并在点击/拖拽时提供明确拒绝提示；`VIRTUAL_DEAL` 在发牌、结算和 0 分重洗时均过滤 `NO_TENS` 禁牌；`SWITCHER_SUPPLY` 与 `START_FULL_HAND` 支持多张持有按数量叠加。
  - **0 分结算与末手结束**：预览 0 分时结算按钮变为「重发」；若仅剩最后 1 次结算机会，按钮变为红色「结束」+ 关闭图标，确认弹窗为「确认结束本局？ / 确认结束」且不误播洗牌音效。
  - **商店与王冠祝福**：**已彻底移除商店商品锁定功能**（不要重新加回）；`EXTRA_DROP_CELL` / `EXTRA_HOLD_CELL` 满级后自动从商店池过滤；基础刷新费已 `<= 1` 时自动过滤 `CrownBlessing.THRIFT_SHOP`；跳过关卡奖励与 Boss 跳过警告按 `stage + 1` 计算。
  - **多档位存档与图鉴**：支持 `P1/P2/P3` 存档切换、每日挑战、每日目标（`chain5` 与 `chain6` 互斥）、成就（`STAGE_5`/`STAGE_10` 需实际过关才解锁）、Solidex 技能图鉴（含 136 张 `perk_*.webp` 卡面资源）、术语表与皇家等级页。
- **经典接龙（Classic Klondike）**：
  - 7 列桌面、4 个花色 `A→K` 基础堆、抽 1 / 抽 3 模式、3 张废牌扇形展开、整叠拖拽与落位高亮、撤销、智能提示、Draw-1 自动收牌（自动收牌触发废牌重洗时免扣 `-100` 分，自动收牌期间禁用 `抽1/抽3` 切换，空牌库无法抽/洗时置灰）。

---

## 三、核心目录与关键文件地图

### 入口与配置
- `MainActivity.kt`：主入口、导航路由、主题/防截屏配置、本地闪退日志捕获弹窗。
- `app/proguard-rules.pro`：保留 `kotlinx.serialization` serializer、枚举 `values()`/`valueOf(String)` 及 `SourceFile, LineNumberTable`。

### `data/` 核心引擎与音频
- `SolitaireRoguelikeEngine.kt`：奇旅全部数据模型、规则、计分与轨迹（`evaluateScoreWithTrace` / `submitScoreHand`）、镀膜/图腾/技能卡、商店/王冠祝福、跳过关卡、每日目标与成就、防溢出护栏、JSON 编解码（`ignoreUnknownKeys = true`）。
- `ClassicSolitaireEngine.kt`：经典克朗代克接龙规则、标准计分、拖拽/移动、撤销、提示、自动收牌（含 `waiveRecyclePenalty`）、统计与序列化。
- `SolitaireSfxPlayer.kt` & `SolitaireBgmPlayer.kt`：零依赖 PCM 程序化音效/BGM，支持逐拍升调与自定义本地音频，全链路 `runCatching` 兜底。

### `ui/screens/` 接龙奇旅界面（已完成模块化拆分）
- `SolitaireRoguelikeScreen.kt`：总路由、状态持久化、事件协调、计分回放与结算明细弹窗。
- `SolitaireTableScene.kt`：主牌桌界面、顶栏技能卡槽（⚠️ 见下方红线约束）、牌列交互、底栏道具与 Switcher、结算/重发/结束按钮。
- `SolitaireTableVfx.kt`：牌桌动效、飘字、Boss 入场横幅（`KingBossEntranceBanner`）与爆分特效。
- `SolitaireTableDialogs.kt`：牌桌内引导横幅（`SolitaireCoachMarkBanner`）、计分明细、结束/重开结算弹窗等。
- `SolitaireEvalScoring.kt`：计分回放与连击文案组件（统一 `Nx` 倍率格式）。
- `SolitaireItemOverlays.kt`：道具使用遮罩与选牌交互覆盖层。
- `SolitaireSetupScene.kt`：开局牌组选择页（无框半透明胶囊标签、经典牌组显示 `基础规则 · 5槽 3次结算 6金`、未解锁牌组提示）。
- `SolitaireLobbyScene.kt`：游戏大厅（主/副按钮布局、右上 `Lv` 徽章、`P1/P2/P3` 存档角标、每日目标条）。
- `SolitaireShopScene.kt`：商店界面、图腾附魔过场（尊重 `fastMode`/`reduceMotion`）、卡包开启弹窗（开包后才显示跳过）。
- `SolitaireStageClearScene.kt`：过关结算页、路线图奖励与 Boss 预告、第 18 关荣誉结算 / 无尽模式选择。
- `SolitaireMetaScenes.kt`：皇家等级页（已重设为无黄框暗色毛玻璃风格）、成就页、个人最佳纪录、术语表。
- `SolitaireCollectionScene.kt`：技能图鉴（Solidex）与分类筛选。
- `SolitaireProfileDialog.kt`：多存档槽位管理弹窗。
- `SolitaireCardArt.kt`：扑克牌面、卡背、技能卡面插画（`app/src/main/res/drawable-nodpi/perk_*.webp`）与角标映射。
- `SolitaireClassicScene.kt`：经典接龙 UI。
- `SolitaireDialogs.kt`：通用规则、暂停菜单与确认弹窗。

### `app/src/test/` 单元测试
- `SolitaireRoguelikeEngineTest.kt`（74 个用例）：奇旅引擎、镀膜/图腾轨迹、虚影牌、技能卡叠加、商店/祝福过滤、成就、每日目标、18 关无尽、防溢出等全链路测试。
- `ClassicSolitaireEngineTest.kt`（8 个用例）：经典接龙规则、标准计分与 Draw-1 自动收牌免扣分测试。
- `ui/MiniGamesSolitaireLaunchTest.kt`（2 个用例）：Robolectric 启动回归测试。
- 其余卡包/安全/工具/小游戏测试共 93 个用例，合计 **177 个单元测试**。

---

## 四、必须严格遵守的硬性红线与设计规范

1. **硬性禁区（绝对不要违反）**：
   - **严禁修改或提议修改** `SolitaireTableScene.kt` 中**牌桌顶栏技能卡槽**的拖拽隐藏占位逻辑与按压抬升动效。
   - **严禁重新加回**商店商品锁定功能（`toggleLockOffer` 等）。
   - **严禁在暗色卡片、弹窗、按钮、徽章上使用黄色边框**（`SolitaireGlowYellow` 边框已全量清理）；统一使用与任意牌桌绒布兼容的中性暗色毛玻璃底 + 极细浅白描边（`Color.White.copy(alpha = 0.24f..0.28f)`）。
   - **倍率文案全局统一使用 `Nx` 格式**（如 `1.5x`、`+0.35x`、`2x`、`3x连击`），禁止使用 `×N`。
2. **版本递增、打包与推送规则**：
   - **仅在用户明确要求打包或推送到 GitHub 时**，才递增 `app/build.gradle.kts` 的 `versionCode` / `versionName`。
   - 仅本地开发/优化时，**不要**改版本号，也**不要**自动 `git push`。
3. **验证与截图清理**：
   - 每次代码改动后必须运行 `./gradlew testDebugUnitTest --no-daemon`（离线加 `--offline`），确保全部测试通过且 0 编译警告。
   - 若测试改动了 `docs/screenshots/` 下的已跟踪文件，执行 `git checkout -- docs/screenshots/` 还原。
4. **UI 细节与真机稳定性**：
   - 顶部滚动页面统一使用 `ProgressiveBlurTopContainer`，并适配当前牌桌主题色与暗色模式。
   - 不要在半透明背景上叠加 `.shadow(...)`（会导致内部发暗矩形块）；圆形/胶囊按钮先 `.clip(...)` 再 `.clickable(...)`。
   - 新增持续性/大幅度动画必须尊重 `reduceMotion` 与 `vfxEnabled` / `fastMode`。
   - `LaunchedEffect` 定时回调不要捕获旧 `state` 快照；`AudioTrack` / `MediaPlayer` / `requestedOrientation` / `WindowInsetsControllerCompat` 调用保持 `runCatching` 兜底。
   - 不要对同一个文件并发执行多次编辑，避免互相覆盖。
   - 全程使用中文与用户交流，回复简洁直接。

---

## 五、`v1.5.10` 最新基线包含的核心优化（相对 `v1.5.9`）

- **玩法与引擎修正**：改牌卡本关临时生效 + 5 金封顶；术语统一为「镀膜 / 虚影牌 / 改牌卡」；`hasAnyValidMove` 纳入 Drop Cell 检查；`CHAIN_GHOST` / `VIRTUAL_DEAL` 严格遵守 `NO_TENS` / `BAN_ACES`；`DUPLICATE_STACK` / `Totem.CLONE` / `GROWTH_SPURT` 保留 `isVirtual` 不污染 `masterDeck`；满级槽位卡与冗余 `THRIFT_SHOP` 祝福自动过滤；`STAGE_5`/`STAGE_10` 成就需实际过关；每日目标 `chain5`/`chain6` 互斥；`SWITCHER_SUPPLY` 与 `START_FULL_HAND` 按持有张数叠加；蜕变镀膜仅在 `repIdx == 0 && !card.isVirtual` 单次飘字；经典接龙 Draw-1 自动收牌免扣 `-100` 废牌重洗罚分。
- **UI、文案与动效打磨**：皇家等级页全量重设为无黄框暗色毛玻璃风格；清理大厅、开局、商店、结算、引导与结算弹窗的全部黄框；开局页采用无框半透明胶囊并仅在经典牌组显示基础规则；末手 0 分改为红色「结束」与「确认结束本局？」确认框；计分明细补齐「完整接龙」与「全盘完美匹配」；全项目倍率格式统一为 `Nx`（含全息 `+0.35x`）；图腾附魔、Boss 入场横幅与结算页完整接入 `fastMode`/`reduceMotion`/`vfxEnabled`；卡包弹窗在开包后才显示跳过按钮。

---

## 六、收到本交接后请先做

1. 简短确认你已了解当前版本基线（`v1.5.10` / `versionCode = 198`，`main` 分支最新基线，177/177 单测全绿）与上述 4 条硬性红线（不动顶栏技能卡槽动效、不加回商店锁定、不用黄框、未要求不升版不推送）。
2. 等待用户给出下一项具体需求或优化方向。
