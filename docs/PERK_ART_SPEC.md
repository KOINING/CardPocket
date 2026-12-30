# 接龙奇旅特权卡（Perk）插画资源规范（路线 B）

`SolitairePerkArtCard` 已支持**按 `perkId` 自动加载自定义插画资源**，未放入图片资源的技能卡会自动回退到现有代码矢量绘制（`drawPerkArtwork`），支持分批平滑替换，无需修改 Kotlin 代码。

## 1. 文件命名与存放目录
- **目录**：`app/src/main/res/drawable-nodpi/`
- **命名规则**：`perk_<enum小写名称>.webp`（例如：`SEVEN_CROWN` → `perk_seven_crown.webp`，`SEVEN_GOLD` → `perk_seven_gold.webp`）
- **资源保留**：`app/src/main/res/raw/keep.xml` 已配置 `tools:keep="@drawable/perk_*"`，防止 Release 构建开启 `isShrinkResources = true` 时被误删。

## 2. 画布尺寸与导出标准
- **尺寸比例**：`256 × 360 px`（宽高比约 `0.71`，与商店和图鉴 `aspectRatio(0.72f)` 完全匹配）
- **格式与体积**：**WebP**（质量 `85–90`），单张建议控制在 **4–10 KB**
- **安全区留白**：
  - 左上角 `36 × 28 px`：预留给商店星级稀有度角标（`★/★★/★★★`）
  - 底部 `48 px`：图鉴缩略模式下会覆盖标题栏，主体视觉尽量居中偏上
  - **禁止出现任何文字/数字标签**（避免与 UI 标题重复或被缩小后模糊）

## 3. 统一美术风格（对齐《solitaire(ish)》商用质感）
- **画风**：扁平几何矢量插画（Flat Geometric Vector），干净俐落的色块与圆润倒角，无复杂写实笔触、无噪点、无外框/白边（外框与光带由代码统一绘制）。
- **色彩**：高辨识度纯色/柔和双色渐变底 + 1 个高对比主体视觉符号，确保 `64 × 88 dp` 缩略图下仍能一秒认出。
- **推荐提示词模板**：
  > Minimalist flat geometric vector card illustration of [主体物品/意象], clean bold shapes, cozy playful mobile card game style inspired by solitaire(ish), solid vibrant [主色调] background, centered slightly above middle, high contrast, no text, no letters, no numbers, no frame, no border, aspect ratio 2:3.

## 4. 首批建议试点替换顺序
1. 传说与高频视觉重灾区：`SEVEN_CROWN`、`SEVEN_GOLD`、`SEVEN_CHAIN_X`、`RANK_7_CHIPS`
2. 规则改写类：`ACE_WRAP`、`ANY_ON_EMPTY`、`SWEET_TREAT`
3. 经济与倍率核心：`COIN_MAGNET`、`INTEREST_BOOST`、`ITEM_MASTER`

## 5. 测试与对比方式
进入游戏 → **技能图鉴** → 点击筛选行右侧 **「全部翻转」** 开关，即可在 UI 中临时翻开全部技能卡（不会改动真实解锁进度），直观对比新旧卡面效果。
