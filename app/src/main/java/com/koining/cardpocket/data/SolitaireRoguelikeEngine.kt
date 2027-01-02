package com.koining.cardpocket.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.random.Random

/**
 * Pure Kotlin engine for Stage 1 of「接龙奇旅」(Solitaire Roguelike MVP):
 * - Landscape 6-column Klondike-inspired stacking (red/black alternating, descending rank)
 * - solitaire(ish) per-stack scoring formula: sum_over_stacks(stackBasePoints * stackBonus)
 * - Curated Perk Cards (chips, +bonus, xBonus, compounding growth, retrigger, economy, rule bends)
 * - Active Power Items (color flip, rank +1/-1, reshuffle waste into stock)
 * - 3 King Challenges (every 3rd stage)
 * - Between-stage Shop + reroll + persistent Meta Coins & starter upgrades
 * - Full kotlinx.serialization state persistence
 */
object SolitaireRoguelikeEngine {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Serializable
    enum class Suit(val symbol: String, val isRedDefault: Boolean) {
        SPADES("♠", false),
        HEARTS("♥", true),
        DIAMONDS("♦", true),
        CLUBS("♣", false)
    }

    @Serializable
    enum class Totem(val title: String, val badge: String, val desc: String) {
        GOLD("金边", "金", "基础底分 +10，结算 +1 金币"),
        GLASS("玻璃", "玻", "结算倍率 1.35x"),
        ECHO("回响", "回", "额外触发一次单牌计分"),
        IRON("铁盾", "铁", "基础底分 +20"),
        MAGIC("魔术", "魔", "基础底分 +8，30% 概率生成 1 张随机道具"),
        CLONE("复制", "复", "基础底分 +10，位于链尾结算时复制 1 张进牌库"),
        LUCKY("幸运", "运", "每次结算 +6 底分；35% 概率同时 +3 金币且同点数永久 +4 底分"),
        REFRESHER("刷新", "刷", "基础底分 +6，结算返还 1 次免费重洗并翻 1 张暗牌"),
        MYSTERY("谜题", "?", "结算时随机触发金边/玻璃/铁盾/幸运效果")
    }

    @Serializable
    enum class CardCoating(val title: String, val badge: String, val desc: String) {
        FOIL("箔金", "箔", "独立镀膜：基础底分 +15"),
        HOLO("全息", "全", "独立镀膜：结算倍率 +0.35"),
        ELECTRIC("电击", "电", "独立镀膜：激活链中相邻牌各 +12 底分"),
        SHIFTER("蜕变", "变", "独立镀膜：每次参与结算后点数永久 +1（K→A）")
    }

    @Serializable
    data class Card(
        val id: Int,
        val rank: Int, // 1..13 (A..K)
        val suit: Suit,
        val faceUp: Boolean = true,
        val colorFlipped: Boolean = false,
        val wild: Boolean = false,
        val totem: Totem? = null,
        val isVirtual: Boolean = false,
        val coating: CardCoating? = null
    ) {
        val isRed: Boolean
            get() = if (colorFlipped) !suit.isRedDefault else suit.isRedDefault

        val rankLabel: String
            get() = when (rank) {
                1 -> "A"
                11 -> "J"
                12 -> "Q"
                13 -> "K"
                else -> rank.toString()
            }

        val baseChipValue: Double
            get() = when (rank) {
                1 -> 15.0
                in 11..13 -> 12.0
                else -> rank.toDouble() + 2.0
            }
    }

    @Serializable
    enum class StarterDeck(val title: String, val desc: String) {
        CLASSIC("均衡牌组", "标准开局，稳定攀升"),
        ALCHEMIST("炼金牌组", "+6 初始金币，开局经济优势"),
        TRICKSTER("魔术牌组", "+2 变色刷、+1 升点，自带变色大师"),
        GAMBLER("长链赌徒", "结算次数 +1、初始金币 -2，自带三连节奏"),
        ROYAL("皇家宫廷", "自带王冠加分，+1 升点，主攻 J/Q/K"),
        ECHO("极速复触", "自带首牌二重奏与 1 张回响图腾"),
        HALF_DECK("半副精简", "仅含红心与黑桃 26 张牌，更易精准叠出长链"),
        FACE_DOWN("暗影盲牌", "开局暗牌更多，结算次数 +1、初始金币 +4")
    }

    @Serializable
    enum class PerkId(
        val title: String,
        val desc: String,
        val cost: Int,
        val category: String
    ) {
        // 筹码型 (Chips)
        RED_BOOST("绯红加冕", "所有红牌结算底分 +8", 5, "筹码"),
        BLACK_BOOST("玄墨锋刃", "所有黑牌结算底分 +8", 5, "筹码"),
        LOW_CARD_POWER("小牌逆袭", "A/2/3/4 结算底分翻倍", 6, "筹码"),
        ROYAL_CROWN("王冠加分", "每张 J/Q/K 结算底分 +12", 6, "筹码"),
        KING_ANCHOR("王者压阵", "若某链底牌是 K，该链额外 +60 底分", 7, "筹码"),
        EVEN_FLOW("偶数律动", "所有偶数牌底分 +6，倍率 +0.1", 5, "筹码"),
        ODD_FLOW("奇数突击", "所有奇数牌底分 +6，倍率 +0.1", 5, "筹码"),
        HEART_WARM("红心余温", "每张红心牌结算底分 +14", 5, "筹码"),
        SPADE_EDGE("黑桃锋芒", "每张黑桃牌结算底分 +14", 5, "筹码"),
        DIAMOND_SHINE("方块流光", "每张方块牌结算底分 +12，每满 3 张 +1 金币", 6, "筹码"),
        CLUB_FORT("梅花壁垒", "每张梅花牌结算底分 +14", 5, "筹码"),
        TEN_PLUS("十点以上", "10/J/Q/K 额外底分 +10", 5, "筹码"),
        MIDDLE_CORE("中坚力量", "5/6/7/8 结算底分 +10", 5, "筹码"),
        HIGH_STACK_CHIPS("高塔基石", "每条 ≥5 的链额外 +50 底分", 6, "筹码"),
        QUEEN_GRACE("皇后礼赞", "每张 Q 结算底分 +25", 6, "筹码"),
        JACK_SPARK("骑士冲锋", "每张 J 结算底分 +22", 6, "筹码"),

        // 倍率型 (+Mult)
        PAIR_MULTI("双子共鸣", "每条 ≥2 的牌链倍率 +0.4", 5, "倍率"),
        LONG_CHAIN_PRO("长龙之势", "长度 ≥4 的牌链倍率 +1.4", 7, "倍率"),
        THREE_CHAIN_MULT("三连节奏", "长度 ≥3 的牌链倍率 +0.6", 5, "倍率"),
        FULL_HOUSE_FEEL("满桌生辉", "全盘每有 1 条计分链倍率 +0.35", 6, "倍率"),
        RED_CHAIN_MULT("红潮涌动", "每结算 1 张红牌倍率 +0.08", 6, "倍率"),
        BLACK_CHAIN_MULT("夜幕蔓延", "每结算 1 张黑牌倍率 +0.08", 6, "倍率"),
        FACE_MULT("宫廷合鸣", "每结算 1 张 J/Q/K 倍率 +0.2", 7, "倍率"),
        LOW_MULT("轻盈加速", "每结算 1 张 A/2/3 倍率 +0.22", 7, "倍率"),
        PRIME_MULT("质数韵律", "2/3/5/7/11/13 倍率 +0.18", 7, "倍率"),

        // 乘区型 (xMult)
        ULTRA_CHAIN("通天长链", "长度 ≥6 的牌链倍率 1.8x", 9, "倍乘"),
        RAINBOW_MULT("红黑协奏", "红黑交替且 ≥3 张时倍率 1.35x", 8, "倍乘"),
        FLIP_MASTER("变色大师", "被「变色刷」改过的牌倍率 1.5x", 7, "倍乘"),
        BIG_TABLE("稳健倍增", "全盘同时存在 ≥2 条计分链时倍率 1.4x", 8, "倍乘"),
        TRIPLE_TABLE("三线开花", "全盘同时存在 ≥3 条计分链时倍率 1.65x", 9, "倍乘"),
        EIGHT_CHAIN("八连神迹", "长度 ≥8 的牌链倍率 2.4x", 10, "倍乘"),
        KING_MULT("帝王威仪", "链内包含 K 时倍率 1.25x", 8, "倍乘"),
        ACE_MULT("王牌加冕", "链内包含 A 时倍率 1.3x", 8, "倍乘"),
        NO_RED_BONUS("纯黑之誓", "某链全为黑牌时倍率 1.5x", 8, "倍乘"),
        NO_BLACK_BONUS("纯红之誓", "某链全为红牌时倍率 1.5x", 8, "倍乘"),

        // 成长型 (Scaling)
        SEVEN_WONDERS("幸运七", "初始倍率 1.20x，每结算 1 张 7 永久 +0.12x，含 7 牌叠乘当前倍率", 8, "成长"),
        COMBO_GROWER("长链蓄能", "初始倍率 1.20x，含 ≥4 的链连乘当前倍率并永久 +0.15x", 8, "成长"),
        BOSS_SLAYER("弑王印记", "初始倍率 1.25x，每次结算连乘当前倍率，击败国王永久 +0.35x", 9, "成长"),
        ACE_COLLECTOR("王牌收藏", "初始倍率 1.25x，每结算 1 张 A 永久 +0.15x，含 A 牌叠乘当前倍率", 8, "成长"),

        // 复触型 (Retrigger)
        ACE_RETRIGGER("王牌回响", "每条链里的 A 额外再结算 1 次", 8, "复触"),
        HEAD_RETRIGGER("首牌二重奏", "每条链第 1 张牌额外再结算 1 次", 7, "复触"),
        TAIL_RETRIGGER("尾牌回响", "每条链最后 1 张牌额外再结算 1 次", 7, "复触"),
        SEVEN_RETRIGGER("七星连珠", "每条链里的 7 额外再结算 1 次", 8, "复触"),
        TOTEM_RETRIGGER("图腾共振", "带有图腾的牌额外再结算 1 次", 9, "复触"),

        // 规则型 (Rules)
        ANY_ON_EMPTY("自由落座", "空列可放置任意牌（不限于 K）", 6, "规则"),
        ACE_WRAP("闭环接龙", "A 可以接在 2 下，也可接在 K 下", 7, "规则"),
        EXTRA_HAND("从容不迫", "每关结算次数上限 +1（购买生效）", 9, "规则"),

        // 经济型 (Economy)
        GOLD_MINER("炼金手感", "每次结算额外 +2 金币", 6, "经济"),
        THRIFT_BONUS("节俭大师", "过关时每剩 1 次结算 +4 金币", 6, "经济"),
        RICH_INTEREST("复利金库", "过关时每满 10 金币额外 +2 金币", 7, "经济"),
        MIDAS_TOUCH("点石成金", "每结算 1 张 K 或金边牌 +1 金币", 7, "经济"),

        // 扩充：筹码型 (Chips +20)
        RANK_A_CHIPS("王牌基石", "每张 A 结算底分 +24", 6, "筹码"),
        RANK_2_CHIPS("双点序曲", "每张 2 结算底分 +22", 5, "筹码"),
        RANK_3_CHIPS("三角稳固", "每张 3 结算底分 +20", 5, "筹码"),
        RANK_4_CHIPS("四方印记", "每张 4 结算底分 +20", 5, "筹码"),
        RANK_5_CHIPS("五福临门", "每张 5 结算底分 +20", 5, "筹码"),
        RANK_6_CHIPS("六六大顺", "每张 6 结算底分 +20", 5, "筹码"),
        RANK_7_CHIPS("七彩微光", "每张 7 结算底分 +22", 5, "筹码"),
        RANK_8_CHIPS("八方来财", "每张 8 结算底分 +22", 5, "筹码"),
        RANK_9_CHIPS("九转回响", "每张 9 结算底分 +22", 5, "筹码"),
        RANK_10_CHIPS("十全十美", "每张 10 结算底分 +24", 6, "筹码"),
        RANK_K_CHIPS("君主威光", "每张 K 结算底分 +28", 6, "筹码"),
        FIRST_CARD_CHIPS("先锋加分", "每条计分链首牌底分 +30", 6, "筹码"),
        LAST_CARD_CHIPS("压轴加分", "每条计分链尾牌底分 +30", 6, "筹码"),
        EMPTY_COL_CHIPS("虚席以待", "牌桌每有 1 个空列底分 +25", 6, "筹码"),
        WASTE_CHIPS("废牌余温", "废牌区每有 5 张牌底分 +12", 5, "筹码"),
        STOCK_CHIPS("牌库底蕴", "牌库每剩余 5 张牌底分 +10", 5, "筹码"),
        COLOR_FLIP_CHIPS("异色馈赠", "每张变色牌结算底分 +40", 6, "筹码"),
        TOTEM_CHIPS("图腾铭刻", "每张图腾牌结算底分 +35", 6, "筹码"),
        LOW_RUN_CHIPS("小牌阵列", "整条链点数均 ≤6 时底分 +70", 7, "筹码"),
        HIGH_RUN_CHIPS("高牌阵列", "整条链点数均 ≥8 时底分 +70", 7, "筹码"),

        // 扩充：倍率型 (+Mult +16)
        HEART_MULT("红心旋律", "每张红心牌倍率 +0.16", 6, "倍率"),
        SPADE_MULT("黑桃锐度", "每张黑桃牌倍率 +0.16", 6, "倍率"),
        DIAMOND_MULT("方块棱镜", "每张方块牌倍率 +0.16", 6, "倍率"),
        CLUB_MULT("梅花回响", "每张梅花牌倍率 +0.16", 6, "倍率"),
        EMPTY_COL_MULT("空列增幅", "牌桌每有 1 个空列倍率 +0.5", 7, "倍率"),
        SHORT_BURST_MULT("短链爆破", "长度恰为 2 的链倍率 +0.9", 6, "倍率"),
        SEVEN_MULT("幸运加倍", "每结算 1 张 7 倍率 +0.5", 7, "倍率"),
        TEN_MULT("十倍节拍", "每结算 1 张 10 倍率 +0.35", 6, "倍率"),
        ACE_CHAIN_MULT("王牌领衔", "包含 A 的计分链倍率 +0.8", 7, "倍率"),
        KING_CHAIN_MULT("国王坐镇", "包含 K 的计分链倍率 +0.8", 7, "倍率"),
        EVEN_CHAIN_MULT("双数协奏", "链内含 ≥2 张偶数牌倍率 +0.5", 6, "倍率"),
        ODD_CHAIN_MULT("单数共振", "链内含 ≥2 张奇数牌倍率 +0.5", 6, "倍率"),
        SUIT_MIX_MULT("百花齐放", "同链含 ≥3 种花色倍率 +0.9", 7, "倍率"),
        FLUSH_PAIR_MULT("同花默契", "同链出现 ≥2 张同花倍率 +0.6", 6, "倍率"),
        RICH_MULT("富豪气场", "当前每持有 10 金币倍率 +0.3", 7, "倍率"),
        PERK_COUNT_MULT("技能共鸣", "每持有 1 张技能卡倍率 +0.2", 7, "倍率"),

        // 扩充：乘区型 (xMult +16)
        FIVE_CHAIN_X("五连狂潮", "长度 ≥5 的牌链倍率 1.45x", 8, "倍乘"),
        SEVEN_CHAIN_X("七连神话", "长度 ≥7 的牌链倍率 2.1x", 9, "倍乘"),
        NINE_CHAIN_X("九连终章", "长度 ≥9 的牌链倍率 2.8x", 10, "倍乘"),
        HEART_X("红心狂热", "同链含 ≥2 张红心倍率 1.35x", 8, "倍乘"),
        SPADE_X("黑桃风暴", "同链含 ≥2 张黑桃倍率 1.35x", 8, "倍乘"),
        DIAMOND_X("方块折射", "同链含 ≥2 张方块倍率 1.35x", 8, "倍乘"),
        CLUB_X("梅花突围", "同链含 ≥2 张梅花倍率 1.35x", 8, "倍乘"),
        FOUR_SUITS_X("四色归一", "同链集齐 4 种花色倍率 2.0x", 9, "倍乘"),
        ROYAL_FAMILY_X("皇室盛典", "同链含 J+Q+K 倍率 2.2x", 10, "倍乘"),
        GOLD_CARD_X("鎏金增幅", "每张金边牌倍率 1.2x", 8, "倍乘"),
        IRON_CARD_X("钢铁意志", "每张铁盾牌倍率 1.25x", 8, "倍乘"),
        ECHO_CARD_X("回响放大", "每张回响牌倍率 1.25x", 8, "倍乘"),
        CLUTCH_X("背水一战", "本关最后 1 次结算倍率 1.8x", 8, "倍乘"),
        BOSS_POWER_X("挑战者", "国王挑战关卡倍率 1.6x", 8, "倍乘"),
        UNDERDOG_X("绝地反击", "当前分不足目标一半倍率 1.4x", 7, "倍乘"),
        OVERKILL_X("道具大师", "持有 ≥3 种道具时倍率 1.3x", 8, "倍乘"),

        // 扩充：成长型 (Scaling +10)
        TWO_GROWER("双数积淀", "初始倍率 1.12x，每结算 1 张 2 永久 +0.08x，含 2 牌叠乘当前倍率", 7, "成长"),
        THREE_GROWER("三元成长", "初始倍率 1.12x，每结算 1 张 3 永久 +0.08x，含 3 牌叠乘当前倍率", 7, "成长"),
        FOUR_GROWER("四季轮回", "初始倍率 1.14x，每结算 1 张 4 永久 +0.09x，含 4 牌叠乘当前倍率", 7, "成长"),
        FIVE_GROWER("五星凝聚", "初始倍率 1.15x，每结算 1 张 5 永久 +0.10x，含 5 牌叠乘当前倍率", 7, "成长"),
        SIX_GROWER("六艺精进", "初始倍率 1.15x，每结算 1 张 6 永久 +0.10x，含 6 牌叠乘当前倍率", 7, "成长"),
        EIGHT_GROWER("八极蓄力", "初始倍率 1.16x，每结算 1 张 8 永久 +0.11x，含 8 牌叠乘当前倍率", 8, "成长"),
        NINE_GROWER("九霄攀升", "初始倍率 1.18x，每结算 1 张 9 永久 +0.12x，含 9 牌叠乘当前倍率", 8, "成长"),
        TEN_GROWER("十全蓄势", "初始倍率 1.20x，每结算 1 张 10 永久 +0.12x，含 10 牌叠乘当前倍率", 8, "成长"),
        FACE_GROWER("宫廷历练", "初始倍率 1.12x，每结算 1 张 J/Q/K 永久 +0.04x，含人头牌叠乘当前倍率", 8, "成长"),
        STAGE_GROWER("步步高升", "初始倍率 1.15x，每次结算连乘当前倍率，每通关永久 +0.15x", 8, "成长"),

        // 扩充：复触型 (Retrigger +8)
        TWO_RETRIGGER("双倍回响", "每条链里的 2 额外再结算 1 次", 7, "复触"),
        THREE_RETRIGGER("三元复触", "每条链里的 3 额外再结算 1 次", 7, "复触"),
        FOUR_RETRIGGER("四方回声", "每条链里的 4 额外再结算 1 次", 8, "复触"),
        FIVE_RETRIGGER("五星共振", "每条链里的 5 额外再结算 1 次", 8, "复触"),
        HEART_RETRIGGER("红心首击", "红心作为链首牌额外再结算 1 次", 7, "复触"),
        SPADE_RETRIGGER("黑桃尾击", "黑桃作为链尾牌额外再结算 1 次", 7, "复触"),
        FLIP_RETRIGGER("异色回响", "被变色刷改过的牌再结算 1 次", 8, "复触"),
        KING_RETRIGGER("君王重击", "每条链里的 K 额外再结算 1 次", 8, "复触"),

        // 扩充：规则型 (Rules +5)
        EXTRA_PERK_SLOT("扩容腰包", "技能槽上限 +1（购买立即生效）", 10, "规则"),
        CHEAP_REROLL("精明买家", "商店刷新费 -1（最低 1），且每次刷新涨价减半（+1）", 7, "规则"),
        SHOP_DISCOUNT("会员折扣", "商店全部商品便宜 1 金币（最低 2）", 8, "规则"),
        LUCKY_DRAW("循环巧手", "结算后牌库为空自动回收废牌", 6, "规则"),
        START_FULL_HAND("补给空投", "每通关 1 关额外获 1 件随机道具", 8, "规则"),
        SWEET_TREAT("甜蜜重叠", "允许 A 直接叠在 A 上延长牌链", 8, "规则"),
        EXTRA_DROP_CELL("翻牌扩容", "翻牌区落位格 +1（上限 3），同时展示多张翻开牌", 7, "规则"),
        EXTRA_HOLD_CELL("暂存扩容", "暂存区槽位 +1（上限 3）", 7, "规则"),
        SWITCHER_SUPPLY("改牌补给", "每关开局免费获得 2 张随机改牌卡", 8, "规则"),
        SAME_RANK_STACK("同点叠放", "允许同点数异色牌直接叠放（如红 7 叠黑 7）", 9, "规则"),
        TWO_STEP_BRIDGE("跨阶接龙", "允许异色牌跨 2 点接龙（如黑 9 下可接红 7）", 10, "规则"),

        // 扩充：经济型 (Economy +7)
        CHAIN4_GOLD("长链赏金", "每条 ≥4 的牌链结算 +1 金币", 6, "经济"),
        CHAIN6_GOLD("巨链悬赏", "每条 ≥6 的牌链结算 +3 金币", 7, "经济"),
        ACE_GOLD("王牌赏金", "每结算 1 张 A 额外 +1 金币", 7, "经济"),
        HEART_GOLD("红心馈赠", "每满 2 张红心结算 +1 金币", 6, "经济"),
        SPADE_GOLD("黑桃掠夺", "每满 2 张黑桃结算 +1 金币", 6, "经济"),
        STAGE_PAYDAY("发薪日", "每次通关额外发放 +5 金币", 7, "经济"),
        BOSS_BOUNTY("弑王赏金", "击败国王挑战额外 +10 金币", 8, "经济"),
        SEVEN_CROWN("七星加冕", "链内包含 7 时倍率 1.35x", 8, "倍乘"),
        SEVEN_GOLD("七福临门", "每结算 1 张 7 额外 +1 金币", 7, "经济"),
        GROWTH_SPURT("野蛮生长", "每次结算将最长叠尾牌连同图腾完整复制 1 张进永久牌库", 10, "成长"),
        VIRTUAL_SEVEN("幻影七星", "每关开局生成 1 张虚影 7，且每条计分叠额外视作包含 2 张虚影 7 触发全部 7 点技能", 9, "复触"),
        VIRTUAL_ACE("幻影王牌", "每关开局生成 1 张虚影 A，且每条计分叠额外视作包含 1 张虚影 A 触发全部 A 点技能", 9, "复触"),
        VIRTUAL_DEAL("虚影补牌", "每关开局与每轮重发额外生成 2 张本关临时虚影牌，轻松拉长叠牌高度", 7, "规则"),
        VIRTUAL_AMPLIFIER("虚影增幅", "每张参与计分的虚影牌额外 +18 底分并使当前牌叠倍率 1.18x", 8, "倍乘"),
        VIRTUAL_MIRROR("虚影镜像", "每次使用改牌卡（变色/+1/-1）后，生成 1 张临时虚影百搭牌进暂存区或牌桌", 9, "规则")
    }

    @Serializable
    enum class PowerItemType(
        val title: String,
        val shortTitle: String,
        val desc: String,
        val cost: Int
    ) {
        COLOR_FLIP("变色刷", "变色", "翻转选中牌的红/黑属性", 3),
        RANK_UP("升一点", "+1点", "将选中牌点数 +1（K→A）", 3),
        RANK_DOWN("降一点", "-1点", "将选中牌点数 -1（A→K）", 3),
        TOTEM_GOLD("金边图腾", "金边", "给选中牌挂载金边图腾(+10底分/+1 金币)", 5),
        TOTEM_GLASS("玻璃图腾", "玻璃", "给选中牌挂载玻璃图腾(倍率 1.35x)", 6),
        TOTEM_ECHO("回响图腾", "回响", "给选中牌挂载回响图腾(额外结算1次)", 6),
        TOTEM_IRON("铁盾图腾", "铁盾", "给选中牌挂载铁盾图腾(+20底分)", 4),
        TOTEM_MAGIC("魔术图腾", "魔术", "挂载魔术图腾(+8底分，结算 30% 产 1 张随机道具)", 6),
        TOTEM_CLONE("复制图腾", "复制", "挂载复制图腾(+10底分，链尾结算复制同点数进牌库)", 6),
        TOTEM_LUCKY("幸运图腾", "幸运", "给选中牌挂载幸运图腾：每次结算 +6 底分，并有 35% 概率同时获得 +3 金币且本局同点数牌永久 +4 底分", 5),
        RESHUFFLE("随机洗牌", "洗牌", "将抽牌堆与废牌堆合并并随机打乱", 3),
        WILD_CARD("百搭鬼牌", "百搭", "将选中牌变成万能连接牌", 5),
        DUPLICATE_STACK("复制牌叠", "复制", "复制选中牌至该列尾部的序列入牌库", 6),
        RANK_FORGE("点数锻造", "锻造", "永久强化本局所有同点数牌底分 +6", 5),
        BURN_CARD("焚毁删牌", "焚毁", "永久移除选中牌", 5),
        SUIT_STAMP("花色印章", "换花", "将选中牌切换为下一种花色（♠→♥→♣→♦）", 4),
        TOTEM_REFRESHER("刷新图腾", "刷新", "挂载刷新图腾(+6底分，结算返还 1 次免费重洗并翻 1 张暗牌)", 6),
        TOTEM_MYSTERY("谜题图腾", "谜题", "挂载谜题图腾(结算触发金边/玻璃/铁盾/幸运惊喜效果)", 5),
        COATING_FOIL("箔金镀膜", "箔膜", "叠加箔金镀膜(+15底分，与图腾共存)", 5),
        COATING_HOLO("全息镀膜", "全膜", "叠加全息镀膜(+0.35倍率，与图腾共存)", 6),
        COATING_ELECTRIC("电击镀膜", "电膜", "叠加电击镀膜(相邻牌各+12底分，与图腾共存)", 6),
        COATING_SHIFTER("蜕变镀膜", "变膜", "叠加蜕变镀膜(每次结算后点数+1，与图腾共存)", 5),
        CHAIN_GHOST("顺延虚影", "虚链", "在选中牌下方生成 2 张顺延虚影牌，直接拉长牌链", 5)
    }

    @Serializable
    enum class KingChallenge(
        val title: String,
        val desc: String,
        val introLine: String
    ) {
        RED_TYRANT("红心暴君", "本关所有红色牌基础底分减半", "「本王讨厌刺眼的红！本关所有红牌底分通通减半！」"),
        SHADOW_TABLE("暗影牌桌", "开局每列最底下的 2~3 张牌背面朝上", "「熄灭宫廷烛火——先摸黑翻开底牌再谈得分！」"),
        SHORT_CHAIN_TAX("短链税", "长度不足 4 的牌链本关不计分", "「三两张碎牌也敢呈给本王？不满 4 连一律不计分！」"),
        LOCKED_COLUMN("锁链之王", "开局锁定第 6 列，结算 1 次后解锁", "「第 6 列已上皇家铁链，先结算一轮再替你解封！」"),
        HIGH_ULTIMATUM("高额通牒", "目标分数 1.4x，通关额外奖励 +8 金币", "「提高国库税额！目标分暴涨，敢过关就赏你 8 金！」"),
        NO_TENS("十点抹除", "本关移除牌库中所有 10，构筑更需规划", "「本王已没收牌库里所有 10，看你怎么衔接高点数！」"),
        BLACK_TYRANT("黑夜之王", "本关所有黑色牌基础底分减半", "「黑桃与梅花统统退散！本关黑牌底分减半！」"),
        ASCENDING_ORDER("逆序暴政", "本关牌桌改为点数升序叠牌（如 5→6→7）", "「今日规矩倒过来——给我按升序（5→6→7）往上叠！」"),
        SAME_COLOR_OATH("同色之誓", "本关牌桌只能红叠红 / 黑叠黑", "「红黑分明！本关只准红叠红、黑叠黑！」"),
        MISER_TAX("吝啬税官", "本关结算次数 -1（至少 2 次），通关额外 +6 金币", "「少废话，扣你 1 次结算机会！速战速决赏 6 金！」"),
        BAN_ACES("禁绝王牌", "本关移除牌库中所有 A（局内可用降点将 2 转为 A）", "「本王已没收所有 A！想保住王牌？先藏好再说！」"),
        SEALED_PERK("皇权封印", "本关第 1 张技能卡被封印，结算时不生效", "「收缴你的头号利器——本关第 1 张技能卡暂时失效！」")
    }

    @Serializable
    enum class CrownBlessing(
        val title: String,
        val badge: String,
        val desc: String
    ) {
        ROYAL_POCKET("王室腰包", "槽+1", "永久增加 1 个技能卡槽"),
        EXTRA_HOLD("黄金暗袋", "存+1", "永久增加 1 个暂存卡槽"),
        EXTRA_DROP("翻牌暗格", "落+1", "永久增加 1 个翻牌落位格"),
        EXTRA_HAND("王者续命", "手+1", "每关结算次数永久 +1"),
        ROYAL_STIPEND("皇家津贴", "+4金", "今后每关过关额外 +4 金币"),
        THRIFT_SHOP("特许商证", "折-1", "商店刷新起价永久 -1 金币，最低 1 金"),
        CROWN_FORGE("宫廷锻造", "全+4", "所有 J / Q / K 永久底分 +4")
    }

    data class NextStagePreview(
        val stage: Int,
        val targetScore: Double,
        val kingChallenge: KingChallenge?,
        val extraKingChallenges: List<KingChallenge> = emptyList()
    ) {
        val activeChallenges: List<KingChallenge>
            get() = listOfNotNull(kingChallenge) + extraKingChallenges
    }

    @Serializable
    enum class Phase {
        PLAYING, SHOP, GAME_OVER
    }

    @Serializable
    data class ShopOffer(
        val id: String,
        val perk: PerkId? = null,
        val item: PowerItemType? = null,
        val cost: Int,
        val purchased: Boolean = false,
        val locked: Boolean = false
    )

    @Serializable
    data class StackScoreBreakdown(
        val colIndex: Int,
        val chainLength: Int,
        val stackPoints: Double,
        val stackBonus: Double,
        val stackScore: Double
    )

    enum class TraceKind { POINTS, ADD_BONUS, MULT_BONUS, GROWTH, GOLD }

    sealed class ScoreTraceEvent {
        data class StackStart(
            val colIndex: Int,
            val anchorCardId: Int,
            val chainLen: Int,
            val startBonus: Double
        ) : ScoreTraceEvent()

        data class CardScore(
            val cardId: Int,
            val addPoints: Double,
            val repeatIndex: Int,
            val repeatTotal: Int,
            val addBonus: Double = 0.0
        ) : ScoreTraceEvent()

        data class CardTotemEffect(
            val cardId: Int,
            val label: String,
            val kind: TraceKind,
            val addPoints: Double = 0.0,
            val addBonus: Double = 0.0,
            val multBonus: Double = 1.0
        ) : ScoreTraceEvent()

        data class PerkEffect(
            val perk: PerkId,
            val label: String,
            val kind: TraceKind,
            val addPoints: Double = 0.0,
            val addBonus: Double = 0.0,
            val multBonus: Double = 1.0
        ) : ScoreTraceEvent()

        data class StackFinish(
            val colIndex: Int,
            val anchorCardId: Int,
            val stackPoints: Double,
            val stackBonus: Double,
            val stackScore: Double
        ) : ScoreTraceEvent()
    }

    @Serializable
    data class PointCardOffer(
        val id: String,
        val title: String,
        val desc: String,
        val targetRanks: List<Int>,
        val bonusPoints: Int,
        val bonusMult: Double = 0.0,
        val cost: Int,
        val purchased: Boolean = false
    )

    @Serializable
    data class ScoreBreakdown(
        val totalScore: Double,
        val chainCount: Int,
        val maxChainLength: Int,
        val baseChips: Double,
        val bonusMult: Double,
        val bonusCoins: Int,
        val triggeredPerks: List<PerkId>,
        val stacks: List<StackScoreBreakdown> = emptyList(),
        val maxStackBonus: Double = 1.0,
        val updatedGrowthMults: Map<PerkId, Double> = emptyMap(),
        val solitaireCount: Int = 0,
        val isPerfectBoard: Boolean = false,
        val virtualCardsScored: Int = 0
    )

    @Serializable
    data class DailyRecord(
        val date: String,
        val score: Double,
        val stage: Int
    )

    data class DailyGoal(
        val id: String,
        val title: String,
        val rewardCoins: Int,
        val isCompleted: Boolean
    )

    fun dailyGoalsForDate(
        dateKey: String = todaySeedKey(),
        run: RunState? = null,
        meta: MetaProgress = MetaProgress()
    ): List<DailyGoal> {
        val seed = dateKey.hashCode().toLong()
        val rng = Random(seed)
        val sameDay = meta.dailyGoalsDate == dateKey
        val dailyRun = run?.takeIf { it.isDaily && (it.dailySeedKey.isBlank() || it.dailySeedKey == dateKey) }
        val bestChain = maxOf(dailyRun?.bestChainLength ?: 0, if (sameDay) meta.dailyBestChainToday else 0)
        val bestSingle = maxOf(dailyRun?.bestSingleHandScore ?: 0.0, if (sameDay) meta.dailyBestSingleToday else 0.0)
        val stageNow = maxOf(dailyRun?.stage ?: 0, if (sameDay) meta.dailyBestStageToday else 0)
        val perksNow = maxOf(dailyRun?.allPerks?.size ?: 0, if (sameDay) meta.dailyBestPerksToday else 0)
        val bossesNow = maxOf(dailyRun?.bossesDefeated ?: 0, if (sameDay) meta.dailyBossesToday else 0)
        val claimed = if (sameDay) meta.dailyClaimedGoalIds else emptySet()
        val chainGoal = if (rng.nextBoolean()) {
            DailyGoal("chain6", "单局凑出 6 连牌链", 2, bestChain >= 6 || "chain6" in claimed)
        } else {
            DailyGoal("chain5", "单局凑出 5 连牌链", 2, bestChain >= 5 || "chain5" in claimed)
        }
        val pool = listOf(
            chainGoal,
            DailyGoal("stage2", "当日推进到第 2 关", 2, stageNow >= 2 || meta.dailyCompletedDate == dateKey || "stage2" in claimed),
            DailyGoal("score120", "单次结算 ≥ 120 分", 3, bestSingle >= 120.0 || "score120" in claimed),
            DailyGoal("perk3", "同时装备 3 张技能卡", 2, perksNow >= 3 || "perk3" in claimed),
            DailyGoal("boss1", "挑战并通关国王关", 3, bossesNow >= 1 || meta.dailyCompletedDate == dateKey || "boss1" in claimed)
        )
        return pool.shuffled(rng).take(3)
    }

    fun applyDailyGoalRewards(
        state: RunState,
        meta: MetaProgress,
        dateKey: String = state.dailySeedKey.ifBlank { todaySeedKey() }
    ): Pair<MetaProgress, List<DailyGoal>> {
        if (!state.isDaily) return meta to emptyList()
        val sameDay = meta.dailyGoalsDate == dateKey
        val rolledMeta = if (sameDay) meta else meta.copy(
            dailyGoalsDate = dateKey,
            dailyClaimedGoalIds = emptySet(),
            dailyBestChainToday = 0,
            dailyBestSingleToday = 0.0,
            dailyBestStageToday = 0,
            dailyBestPerksToday = 0,
            dailyBossesToday = 0
        )
        val progressed = rolledMeta.copy(
            dailyBestChainToday = maxOf(rolledMeta.dailyBestChainToday, state.bestChainLength),
            dailyBestSingleToday = maxOf(rolledMeta.dailyBestSingleToday, state.bestSingleHandScore),
            dailyBestStageToday = maxOf(rolledMeta.dailyBestStageToday, state.stage),
            dailyBestPerksToday = maxOf(rolledMeta.dailyBestPerksToday, state.allPerks.size),
            dailyBossesToday = maxOf(rolledMeta.dailyBossesToday, state.bossesDefeated)
        )
        val goals = dailyGoalsForDate(dateKey, state, progressed)
        val newlyCompleted = goals.filter { it.isCompleted && it.id !in progressed.dailyClaimedGoalIds }
        if (newlyCompleted.isEmpty()) return progressed to emptyList()
        val bonus = newlyCompleted.sumOf { it.rewardCoins }
        val updated = progressed.copy(
            metaCoins = progressed.metaCoins + bonus,
            dailyClaimedGoalIds = progressed.dailyClaimedGoalIds + newlyCompleted.map { it.id }
        )
        return updated to newlyCompleted
    }

    @Serializable
    data class RunHistoryEntry(
        val date: String,
        val deckTitle: String,
        val stage: Int,
        val bestSingleScore: Double,
        val bossesDefeated: Int,
        val isDaily: Boolean = false
    )


    data class RoyalXpMilestone(
        val rank: Int,
        val requiredXp: Int,
        val title: String,
        val unlockSummary: String
    )

    val ROYAL_XP_MILESTONES: List<RoyalXpMilestone> = listOf(
        RoyalXpMilestone(1, 0, "见习牌手", "经典卡组与标准 5 槽公平开局"),
        RoyalXpMilestone(2, 15, "变色学徒", "解锁「骗术卡组」与「赌徒卡组」"),
        RoyalXpMilestone(3, 35, "宫廷侍从", "解锁「王室卡组」与「炼金卡组」"),
        RoyalXpMilestone(4, 65, "回响导师", "解锁「回响卡组」"),
        RoyalXpMilestone(5, 100, "暗影挑战者", "解锁「半副牌组」与「暗影牌组」"),
        RoyalXpMilestone(6, 140, "每日契约者", "每日挑战专属连胜徽章与称号"),
        RoyalXpMilestone(7, 190, "破规先驱", "破规能力卡图鉴大师头衔"),
        RoyalXpMilestone(8, 250, "弑王爵士", "无尽模式大师头衔"),
        RoyalXpMilestone(9, 320, "皇家典藏家", "图鉴典藏家荣誉头衔"),
        RoyalXpMilestone(10, 400, "纸牌之王", "最高皇家段位与王冠徽章")
    )

    const val MAX_ROYAL_XP_RANK: Int = 10
    const val HONOR_CLEAR_STAGE: Int = 12

    fun requiredRankForDeck(deck: StarterDeck): Int = when (deck) {
        StarterDeck.CLASSIC -> 1
        StarterDeck.TRICKSTER, StarterDeck.GAMBLER -> 2
        StarterDeck.ROYAL, StarterDeck.ALCHEMIST -> 3
        StarterDeck.ECHO -> 4
        StarterDeck.HALF_DECK, StarterDeck.FACE_DOWN -> 5
    }

    fun isDeckUnlocked(deck: StarterDeck, meta: MetaProgress): Boolean =
        meta.xpRank >= requiredRankForDeck(deck) || meta.discoveredPerks.size >= PerkId.entries.size

    @Serializable
    data class MetaProgress(
        val metaCoins: Int = 0, // Cumulative Royal XP (kept field name for save compatibility)
        val bestStage: Int = 1,
        val bestSingleScore: Double = 0.0,
        val bestChainLength: Int = 0,
        val extraPerkSlotLevel: Int = 0, // legacy save compatibility (no longer grants stat buffs)
        val starterFlipLevel: Int = 0,   // legacy save compatibility
        val starterCoinLevel: Int = 0,   // legacy save compatibility
        val starterHandLevel: Int = 0,   // legacy save compatibility
        val starterRerollDiscountLevel: Int = 0, // legacy save compatibility
        val starterRankUpLevel: Int = 0, // legacy save compatibility
        val discoveredPerks: Set<PerkId> = emptySet(),
        val dailyCompletedDate: String = "",
        val dailyBestScore: Double = 0.0,
        val dailyBestStage: Int = 0,
        val dailyStreak: Int = 0,
        val dailyGoalsDate: String = "",
        val dailyClaimedGoalIds: Set<String> = emptySet(),
        val dailyBestChainToday: Int = 0,
        val dailyBestSingleToday: Double = 0.0,
        val dailyBestStageToday: Int = 0,
        val dailyBestPerksToday: Int = 0,
        val dailyBossesToday: Int = 0,
        val dailyHistory: List<DailyRecord> = emptyList(),
        val recentRuns: List<RunHistoryEntry> = emptyList(),
        val unlockedAchievements: Set<String> = emptySet()
    ) {
        // Fair uniform run baseline aligned with solitaire(ish) (no numerical meta stat inflation)
        val maxPerkSlots: Int get() = 5
        val starterFlips: Int get() = 1
        val starterCoins: Int get() = 6
        val starterExtraHands: Int get() = 0
        val starterRerollDiscount: Int get() = 0
        val starterRankUps: Int get() = 1

        val xpRank: Int
            get() = ROYAL_XP_MILESTONES.lastOrNull { metaCoins >= it.requiredXp }?.rank ?: 1

        val xpRankTitle: String
            get() = ROYAL_XP_MILESTONES.firstOrNull { it.rank == xpRank }?.title ?: "见习牌手"

        val currentRankBaseXp: Int
            get() = ROYAL_XP_MILESTONES.firstOrNull { it.rank == xpRank }?.requiredXp ?: 0

        val nextRankRequiredXp: Int?
            get() = ROYAL_XP_MILESTONES.firstOrNull { it.rank == xpRank + 1 }?.requiredXp
    }

    @Serializable
    data class RunState(
        val stage: Int = 1,
        val targetScore: Double = 180.0,
        val currentScore: Double = 0.0,
        val handsLeft: Int = 3,
        val maxHands: Int = 3,
        val coins: Int = 6,
        val stock: List<Card> = emptyList(),
        val waste: List<Card> = emptyList(),
        val tableau: List<List<Card>> = List(6) { emptyList() },
        val perks: List<PerkId> = emptyList(),
        val maxPerkSlots: Int = 5,
        val items: Map<PowerItemType, Int> = emptyMap(),
        val perkGrowthMults: Map<PerkId, Double> = emptyMap(),
        val kingChallenge: KingChallenge? = null,
        val bossOrder: List<KingChallenge> = emptyList(),
        val lockedColumnIndex: Int = -1,
        val starterDeck: StarterDeck = StarterDeck.CLASSIC,
        val isDaily: Boolean = false,
        val dailySeedKey: String = "",
        val phase: Phase = Phase.PLAYING,
        val shopOffers: List<ShopOffer> = emptyList(),
        val rerollCost: Int = 3,
        val nextCardId: Int = 100,
        val lastEarnedMeta: Int = 0,
        val bestSingleHandScore: Double = 0.0,
        val bestChainLength: Int = 0,
        val bossesDefeated: Int = 0,
        val limitReshuffles: Boolean = true,
        val reshufflesUsedThisStage: Int = 0,
        val lastStageReward: StageRewardBreakdown? = null,
        val isEndless: Boolean = false,
        val honorCleared18: Boolean = false,
        val holdCards: List<Card> = emptyList(),
        val maxHoldSlots: Int = 0,
        val maxDropCells: Int = 1,
        val dropsUsedThisTurn: Int = 0,
        val switcherUsesThisStage: Map<PowerItemType, Int> = emptyMap(),
        val mysteryCardDrawsThisStage: Int = 0,
        val totalCoinsEarned: Int = 0,
        val totalInterestEarned: Int = 0,
        val cardsBought: Int = 0,
        val cardsSold: Int = 0,
        val pendingPackType: BoosterPackType? = null,
        val pendingPackChoices: List<BoosterChoice> = emptyList(),
        val runDiscoveredPerks: Set<PerkId> = emptySet(),
        val rankBonusChips: Map<Int, Int> = emptyMap(),
        val rankMultBonuses: Map<Int, Double> = emptyMap(),
        val pointCardOffer: PointCardOffer? = null,
        val pointCardsBought: Int = 0,
        val virtualCardsScoredTotal: Int = 0,
        val virtualCardsDiscardedTotal: Int = 0,
        val maxSolitairesInHand: Int = 0,
        val perfectBoardsCount: Int = 0,
        val runSeedCode: String = "",
        val crownBlessings: List<CrownBlessing> = emptyList(),
        val pendingCrownBlessings: List<CrownBlessing> = emptyList(),
        val bestStackBonus: Double = 1.0,
        val rngCounter: Int = 0,
        val masterDeck: List<Card> = emptyList(),
        val powerCards: List<PerkId> = emptyList(),
        val extraKingChallenges: List<KingChallenge> = emptyList(),
        val duplicatorUsedThisShop: Boolean = false
    ) {
        val allPerks: List<PerkId>
            get() = perks + powerCards

        val activeChallenges: List<KingChallenge>
            get() = listOfNotNull(kingChallenge) + extraKingChallenges

        fun hasChallenge(challenge: KingChallenge): Boolean =
            challenge == kingChallenge || challenge in extraKingChallenges

        val remainingDropsThisTurn: Int
            get() = (maxDropCells - dropsUsedThisTurn).coerceAtLeast(0)
    }

    @Serializable
    data class StageRewardBreakdown(
        val stage: Int,
        val stageScore: Double,
        val targetScore: Double,
        val baseCoins: Int,
        val bossCoins: Int,
        val thriftCoins: Int,
        val interestCoins: Int,
        val bonusCoins: Int,
        val totalCoins: Int,
        val metaGain: Int,
        val isBoss: Boolean = false
    )

    @Serializable
    data class Selection(
        val fromWaste: Boolean = false,
        val colIndex: Int = -1,
        val startRow: Int = -1,
        val wasteIndex: Int = -1
    )

    val SWITCHER_TYPES: Set<PowerItemType> = setOf(
        PowerItemType.RANK_UP,
        PowerItemType.COLOR_FLIP,
        PowerItemType.RANK_DOWN
    )

    /**
     * solitaire(ish)-style on-table coin price for a Switcher (starts at 2 coins per stage and increases by +1 per coin-paid use).
     */
    fun switcherCoinCost(state: RunState, type: PowerItemType): Int {
        if (type !in SWITCHER_TYPES) return 0
        return (2 + (state.switcherUsesThisStage[type] ?: 0)).coerceAtMost(5)
    }

    fun canUseSwitcher(state: RunState, type: PowerItemType): Boolean {
        if (type !in SWITCHER_TYPES) return false
        if (state.phase != Phase.PLAYING) return false
        if ((state.items[type] ?: 0) > 0) return true
        return state.coins >= switcherCoinCost(state, type)
    }

    /**
     * solitaire(ish)-style on-table purchase for an empty Switcher slot:
     * Spends [switcherCoinCost] coins to place 1 ready card into the slot and increments
     * this stage's coin-purchase counter so subsequent purchases scale cleanly.
     */
    fun buySwitcherOnTable(state: RunState, type: PowerItemType): RunState? {
        if (type !in SWITCHER_TYPES) return null
        if (state.phase != Phase.PLAYING) return null
        if ((state.items[type] ?: 0) > 0) return null
        val cost = switcherCoinCost(state, type)
        if (state.coins < cost) return null
        val nextItems = state.items.toMutableMap().apply {
            this[type] = (this[type] ?: 0) + 1
        }
        val nextUses = state.switcherUsesThisStage.toMutableMap().apply {
            this[type] = (this[type] ?: 0) + 1
        }
        return state.copy(
            coins = state.coins - cost,
            items = nextItems,
            switcherUsesThisStage = nextUses
        )
    }

    /**
     * solitaire(ish)-style bottom-left '?' mystery active card draw slot:
     * Costs 2 coins on first draw of a stage, scaling +2 per subsequent draw in the same stage.
     */
    fun mysteryCardDrawCost(state: RunState): Int =
        2 + state.mysteryCardDrawsThisStage.coerceAtLeast(0) * 2

    fun canDrawMysteryCard(state: RunState): Boolean =
        state.phase == Phase.PLAYING && state.coins >= mysteryCardDrawCost(state)

    fun drawMysteryActiveCard(
        state: RunState,
        random: Random? = null
    ): Pair<RunState, PowerItemType>? {
        if (!canDrawMysteryCard(state)) return null
        val cost = mysteryCardDrawCost(state)
        val pool = PowerItemType.entries.filter { it !in SWITCHER_TYPES }
        if (pool.isEmpty()) return null
        val (seededRng, nextCounter) = nextRunRandom(state, 523)
        val rng = random ?: seededRng
        val drawn = pool[rng.nextInt(pool.size)]
        val nextItems = state.items.toMutableMap()
        nextItems[drawn] = (nextItems[drawn] ?: 0) + 1
        val nextState = state.copy(
            coins = state.coins - cost,
            items = nextItems,
            mysteryCardDrawsThisStage = state.mysteryCardDrawsThisStage + 1,
            rngCounter = nextCounter
        )
        return nextState to drawn
    }

    /**
     * Indices in `state.waste` currently exposed in the 1..3 Deck Drop cells next to the Stock pile.
     */
    fun visibleDeckDropIndices(state: RunState): List<Int> {
        if (state.waste.isEmpty()) return emptyList()
        val slots = state.maxDropCells.coerceIn(1, 3)
        val start = (state.waste.size - slots).coerceAtLeast(0)
        return (start until state.waste.size).toList()
    }

    fun resolveWasteIndex(state: RunState, selection: Selection): Int? {
        if (!selection.fromWaste || state.waste.isEmpty()) return null
        val visible = visibleDeckDropIndices(state)
        if (visible.isEmpty()) return null
        if (selection.wasteIndex < 0) return visible.last()
        return selection.wasteIndex.takeIf { it in visible }
    }

    private fun buildStandardDeck(
        startId: Int,
        random: Random,
        starterDeck: StarterDeck = StarterDeck.CLASSIC
    ): Pair<List<Card>, Int> {
        var id = startId
        val cards = mutableListOf<Card>()
        val suits = if (starterDeck == StarterDeck.HALF_DECK) {
            listOf(Suit.HEARTS, Suit.SPADES)
        } else {
            Suit.entries
        }
        for (suit in suits) {
            for (rank in 1..13) {
                cards.add(Card(id = id++, rank = rank, suit = suit, faceUp = false))
            }
        }
        return cards.shuffled(random) to id
    }

    const val MAX_FINITE_SCORE: Double = 1.0e300

    private fun safeMult(a: Double, b: Double): Double {
        val r = a * b
        return if (r.isFinite()) r.coerceAtMost(MAX_FINITE_SCORE) else MAX_FINITE_SCORE
    }

    private fun safeAdd(a: Double, b: Double): Double {
        val r = a + b
        return if (r.isFinite()) r.coerceAtMost(MAX_FINITE_SCORE) else MAX_FINITE_SCORE
    }

    fun growthPerkSpec(perk: PerkId): Pair<Double, Double>? = when (perk) {
        PerkId.SEVEN_WONDERS -> 1.20 to 0.12
        PerkId.ACE_COLLECTOR -> 1.25 to 0.15
        PerkId.TWO_GROWER -> 1.12 to 0.08
        PerkId.THREE_GROWER -> 1.12 to 0.08
        PerkId.FOUR_GROWER -> 1.14 to 0.09
        PerkId.FIVE_GROWER -> 1.15 to 0.10
        PerkId.SIX_GROWER -> 1.15 to 0.10
        PerkId.EIGHT_GROWER -> 1.16 to 0.11
        PerkId.NINE_GROWER -> 1.18 to 0.12
        PerkId.TEN_GROWER -> 1.20 to 0.12
        PerkId.FACE_GROWER -> 1.12 to 0.04
        PerkId.COMBO_GROWER -> 1.20 to 0.15
        PerkId.BOSS_SLAYER -> 1.25 to 0.35
        PerkId.STAGE_GROWER -> 1.15 to 0.15
        else -> null
    }

    fun currentGrowthMult(state: RunState, perk: PerkId): Double =
        state.perkGrowthMults[perk] ?: growthPerkSpec(perk)?.first ?: 1.0

    data class HeightBonusTier(
        val minLength: Int,
        val baseAddBonus: Double,
        val yFraction: Float
    )

    val HEIGHT_BONUS_TIERS: List<HeightBonusTier> = listOf(
        HeightBonusTier(minLength = 4, baseAddBonus = 1.2, yFraction = 0.28f),
        HeightBonusTier(minLength = 6, baseAddBonus = 1.5, yFraction = 0.44f),
        HeightBonusTier(minLength = 8, baseAddBonus = 2.0, yFraction = 0.60f),
        HeightBonusTier(minLength = 10, baseAddBonus = 4.0, yFraction = 0.75f),
        HeightBonusTier(minLength = 12, baseAddBonus = 8.0, yFraction = 0.89f)
    )

    fun heightTierScale(state: RunState): Double = 1.0

    fun stackBonusForLength(length: Int, tierScale: Double = 1.0): Double {
        var total = 1.0
        for (tier in HEIGHT_BONUS_TIERS) {
            if (length >= tier.minLength) {
                total = safeAdd(total, safeMult(tier.baseAddBonus, tierScale))
            }
        }
        return total
    }

    private const val BASE_SHOP_REROLL_COST = 3

    fun activeRegularPerks(state: RunState): List<PerkId> {
        return if (state.hasChallenge(KingChallenge.SEALED_PERK) && state.perks.isNotEmpty()) {
            state.perks.drop(1)
        } else {
            state.perks
        }
    }

    private fun applyUltimatumTarget(baseTarget: Double, hasUltimatum: Boolean): Double {
        if (!hasUltimatum) return baseTarget
        val raw = safeMult(baseTarget, 1.4)
        return if (raw > 1.0e15) {
            floor(raw / 1000.0) * 1000.0
        } else {
            (raw / 10.0).roundToLong() * 10.0
        }.coerceAtMost(MAX_FINITE_SCORE)
    }

    fun targetScoreForStage(stage: Int): Double {
        val safeStage = stage.coerceAtLeast(1)
        val bossMult = if (safeStage % 3 == 0) 1.15 else 1.0
        val raw = when (safeStage) {
            1 -> 200.0
            2 -> 400.0
            3 -> 850.0
            else -> 750.0 * Math.pow(1.60, (safeStage - 3).toDouble()) * bossMult
        }
        if (!raw.isFinite() || raw >= MAX_FINITE_SCORE) {
            return MAX_FINITE_SCORE
        }
        return if (raw > 1.0e15) {
            floor(raw / 1000.0) * 1000.0
        } else {
            val rounded = (raw / 10.0).roundToLong() * 10L
            rounded.coerceAtLeast(100L).toDouble()
        }
    }

    fun isPowerCard(perk: PerkId): Boolean = perk.category == "规则"

    private fun areChallengesCompatible(existing: List<KingChallenge>, candidate: KingChallenge): Boolean {
        if (candidate in existing) return false
        val combined = existing + candidate
        if (KingChallenge.RED_TYRANT in combined && KingChallenge.BLACK_TYRANT in combined) return false
        // Ascending stages require Aces on empty columns; banning all Aces would permanently lock empty slots.
        if (KingChallenge.BAN_ACES in combined && KingChallenge.ASCENDING_ORDER in combined) return false
        // Avoid double rank-removal stacked with harsh chain-length or hand-reduction taxes.
        if (KingChallenge.NO_TENS in combined && KingChallenge.BAN_ACES in combined &&
            (KingChallenge.SHORT_CHAIN_TAX in combined || KingChallenge.MISER_TAX in combined)
        ) return false
        return true
    }

    /**
     * Returns all active King Challenges for a Boss stage (stages divisible by 3).
     * Stages 3 & 6: 1 rule; Stages 9..18: 2 stacked rules; Stage 21+ (Endless): up to 3 stacked rules.
     */
    fun kingChallengesForStage(
        stage: Int,
        bossOrder: List<KingChallenge> = emptyList()
    ): List<KingChallenge> {
        if (stage <= 0 || stage % 3 != 0) return emptyList()
        val list = if (bossOrder.size == KingChallenge.entries.size) bossOrder else KingChallenge.entries
        val bossIndex = (stage / 3) - 1
        val desiredCount = when {
            stage >= 21 -> 3
            stage >= 9 -> 2
            else -> 1
        }.coerceAtMost(list.size)
        val result = mutableListOf(list[bossIndex % list.size])
        var offset = 1
        while (result.size < desiredCount && offset < list.size * 2) {
            val candidate = list[(bossIndex + offset * 3 + 1) % list.size]
            if (areChallengesCompatible(result, candidate)) {
                result.add(candidate)
            }
            offset++
        }
        return result
    }

    fun kingChallengeForStage(
        stage: Int,
        random: Random = Random.Default,
        bossOrder: List<KingChallenge> = emptyList()
    ): KingChallenge? = kingChallengesForStage(stage, bossOrder).firstOrNull()

    /**
     * Predicts the next upcoming King Boss stage number and its primary challenge.
     */
    fun nextKingChallengePreview(
        currentStage: Int,
        bossOrder: List<KingChallenge> = emptyList()
    ): Pair<Int, KingChallenge> {
        val nextBossStage = ((currentStage / 3) + 1) * 3
        val challenge = kingChallengeForStage(nextBossStage, bossOrder = bossOrder) ?: KingChallenge.entries.first()
        return nextBossStage to challenge
    }

    /**
     * Predicts the next upcoming King Boss stage number and all stacked challenges for that stage.
     */
    fun nextKingChallengesPreview(
        currentStage: Int,
        bossOrder: List<KingChallenge> = emptyList()
    ): Pair<Int, List<KingChallenge>> {
        val nextBossStage = ((currentStage / 3) + 1) * 3
        val challenges = kingChallengesForStage(nextBossStage, bossOrder = bossOrder)
            .ifEmpty { listOf(KingChallenge.entries.first()) }
        return nextBossStage to challenges
    }

    private fun syncCardInMasterDeck(masterDeck: List<Card>, updated: Card): List<Card> {
        if (masterDeck.isEmpty()) return masterDeck
        var found = false
        val mapped = masterDeck.map { c ->
            if (c.id == updated.id) {
                found = true
                updated.copy(faceUp = false)
            } else {
                c
            }
        }
        return if (found) mapped else masterDeck
    }

    enum class PerkRarity(val label: String) {
        COMMON("普通"),
        RARE("稀有"),
        LEGENDARY("传说")
    }

    fun perkRarity(perk: PerkId): PerkRarity = when {
        perk.cost >= 8 -> PerkRarity.LEGENDARY
        perk.cost >= 6 -> PerkRarity.RARE
        else -> PerkRarity.COMMON
    }

    private const val SEED_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generateSeedCode(random: Random = Random.Default): String =
        buildString(8) { repeat(8) { append(SEED_ALPHABET[random.nextInt(SEED_ALPHABET.length)]) } }

    fun normalizeSeedCode(raw: String): String =
        raw.trim().uppercase(java.util.Locale.US).filter { it.isLetterOrDigit() }.take(12)

    fun seedCodeToLong(code: String): Long {
        val norm = normalizeSeedCode(code)
        var h = 1125899906842597L
        for (ch in norm) {
            h = h * 31L + ch.code.toLong()
        }
        return h
    }

    fun stageRandomFor(state: RunState, stageSalt: Int): Random =
        if (state.runSeedCode.isNotBlank()) {
            Random(seedCodeToLong(state.runSeedCode) xor (stageSalt.toLong() * 0x9E3779B97F4A7C15UL.toLong()))
        } else {
            Random.Default
        }

    fun nextRunRandom(state: RunState, salt: Int = 0): Pair<Random, Int> {
        val nextCounter = state.rngCounter + 1
        val rng = if (state.runSeedCode.isNotBlank()) {
            stageRandomFor(state, state.stage * 1009 + nextCounter * 37 + salt)
        } else {
            Random.Default
        }
        return rng to nextCounter
    }

    fun todaySeedKey(date: java.time.LocalDate = java.time.LocalDate.now()): String =
        String.format(java.util.Locale.US, "%04d%02d%02d", date.year, date.monthValue, date.dayOfMonth)

    fun newRun(
        meta: MetaProgress = MetaProgress(),
        deck: StarterDeck = StarterDeck.CLASSIC,
        isDaily: Boolean = false,
        dailyDate: java.time.LocalDate = java.time.LocalDate.now(),
        random: Random? = null,
        limitReshuffles: Boolean = true,
        customSeed: String = ""
    ): RunState {
        val seedKey = if (isDaily) todaySeedKey(dailyDate) else ""
        val normalizedCustom = normalizeSeedCode(customSeed)
        val resolvedSeedCode = when {
            isDaily -> "DAILY$seedKey"
            normalizedCustom.isNotBlank() -> normalizedCustom
            else -> generateSeedCode(random ?: Random.Default)
        }
        val rng = random ?: when {
            isDaily -> Random(seedKey.toLongOrNull() ?: 20261229L)
            else -> Random(seedCodeToLong(resolvedSeedCode))
        }

        val initialItems = mutableMapOf(
            PowerItemType.COLOR_FLIP to (meta.starterFlips.coerceAtLeast(1) + if (deck == StarterDeck.TRICKSTER) 2 else 0),
            PowerItemType.RANK_UP to (meta.starterRankUps.coerceAtLeast(1) + if (deck == StarterDeck.TRICKSTER || deck == StarterDeck.ROYAL) 1 else 0),
            PowerItemType.RANK_DOWN to 1,
            PowerItemType.RESHUFFLE to 1
        )
        if (deck == StarterDeck.ECHO) {
            initialItems[PowerItemType.TOTEM_ECHO] = (initialItems[PowerItemType.TOTEM_ECHO] ?: 0) + 1
        }
        val initialPerks = when (deck) {
            StarterDeck.TRICKSTER -> listOf(PerkId.FLIP_MASTER)
            StarterDeck.GAMBLER -> listOf(PerkId.THREE_CHAIN_MULT)
            StarterDeck.ROYAL -> listOf(PerkId.ROYAL_CROWN)
            StarterDeck.ECHO -> listOf(PerkId.HEAD_RETRIGGER)
            else -> emptyList()
        }
        val initialCoins = (meta.starterCoins + when (deck) {
            StarterDeck.ALCHEMIST -> 6
            StarterDeck.FACE_DOWN -> 4
            StarterDeck.GAMBLER -> -2
            else -> 0
        }).coerceAtLeast(2)
        val initialHands = 3 + meta.starterExtraHands + if (deck == StarterDeck.GAMBLER || deck == StarterDeck.FACE_DOWN) 1 else 0
        val initialRerollCost = (BASE_SHOP_REROLL_COST - meta.starterRerollDiscount).coerceAtLeast(1)

        val (initialDeck, nextId) = buildStandardDeck(100, rng, deck)
        val base = RunState(
            stage = 1,
            targetScore = targetScoreForStage(1),
            currentScore = 0.0,
            handsLeft = initialHands,
            maxHands = initialHands,
            coins = initialCoins,
            perks = initialPerks.filterNot { isPowerCard(it) },
            powerCards = initialPerks.filter { isPowerCard(it) },
            maxPerkSlots = meta.maxPerkSlots,
            maxHoldSlots = 0,
            items = initialItems,
            rerollCost = initialRerollCost,
            nextCardId = nextId,
            starterDeck = deck,
            isDaily = isDaily,
            dailySeedKey = seedKey,
            phase = Phase.PLAYING,
            limitReshuffles = limitReshuffles,
            runSeedCode = resolvedSeedCode,
            masterDeck = initialDeck.map { it.copy(faceUp = false) }
        )
        return dealStageBoard(base.copy(bossOrder = KingChallenge.entries.shuffled(rng)), rng)
    }

    fun dealStageBoard(state: RunState, random: Random = Random.Default): RunState {
        val resolvedOrder = if (state.bossOrder.size == KingChallenge.entries.size) {
            state.bossOrder
        } else {
            KingChallenge.entries.shuffled(random)
        }
        val challenges = kingChallengesForStage(state.stage, resolvedOrder)
        val primaryChallenge = challenges.firstOrNull()
        val extraChallenges = challenges.drop(1)

        val (resolvedMaster, initialNextId) = if (state.masterDeck.isNotEmpty()) {
            state.masterDeck.filterNot { it.isVirtual } to state.nextCardId
        } else {
            val (fresh, newNextId) = buildStandardDeck(state.nextCardId, random, state.starterDeck)
            fresh.map { it.copy(faceUp = false) } to newNextId
        }
        val maxMasterId = resolvedMaster.maxOfOrNull { it.id } ?: 499
        var nextId = maxOf(initialNextId, maxMasterId + 1)
        val rawDeck = resolvedMaster.map { it.copy(faceUp = false) }.shuffled(random)
        val deck = rawDeck.filter { card ->
            (KingChallenge.NO_TENS !in challenges || card.rank != 10) &&
            (KingChallenge.BAN_ACES !in challenges || card.rank != 1)
        }
        var cursor = 0
        val cols = MutableList(6) { mutableListOf<Card>() }
        for (c in 0 until 6) {
            val count = when {
                state.starterDeck == StarterDeck.HALF_DECK -> if (KingChallenge.SHADOW_TABLE in challenges) 2 else 1 + (c % 2)
                KingChallenge.SHADOW_TABLE in challenges || state.starterDeck == StarterDeck.FACE_DOWN -> if (c < 3) 3 else 4
                else -> 2 + (c % 2)
            }
            for (r in 0 until count) {
                if (cursor >= deck.size) break
                val isTop = r == count - 1
                val card = deck[cursor++].copy(faceUp = isTop)
                cols[c].add(card)
            }
        }
        val remainingStock = deck.subList(cursor, deck.size).map { it.copy(faceUp = false) }
        // Inject stage-scoped physical virtual cards for VIRTUAL_SEVEN & VIRTUAL_DEAL (never into locked column)
        val suitsAll = Suit.entries
        val openCols = if (KingChallenge.LOCKED_COLUMN in challenges) (0 until 5).toList() else (0 until 6).toList()
        val virtualSevenCopies = state.allPerks.count { it == PerkId.VIRTUAL_SEVEN }
        repeat(virtualSevenCopies) {
            val colIdx = openCols[random.nextInt(openCols.size)]
            cols[colIdx].add(
                Card(
                    id = nextId++,
                    rank = 7,
                    suit = suitsAll[random.nextInt(suitsAll.size)],
                    faceUp = true,
                    isVirtual = true
                )
            )
        }
        val virtualAceCopies = if (KingChallenge.BAN_ACES in challenges) 0 else state.allPerks.count { it == PerkId.VIRTUAL_ACE }
        repeat(virtualAceCopies) {
            val colIdx = openCols[random.nextInt(openCols.size)]
            cols[colIdx].add(
                Card(
                    id = nextId++,
                    rank = 1,
                    suit = suitsAll[random.nextInt(suitsAll.size)],
                    faceUp = true,
                    isVirtual = true
                )
            )
        }
        val virtualDealCopies = state.allPerks.count { it == PerkId.VIRTUAL_DEAL }
        val virtualDealRanks = (4..11).filter { !(KingChallenge.NO_TENS in challenges && it == 10) }
        repeat(virtualDealCopies * 2) { idx ->
            val colIdx = openCols[(idx + random.nextInt(openCols.size)) % openCols.size]
            val vRank = virtualDealRanks[random.nextInt(virtualDealRanks.size)]
            cols[colIdx].add(
                Card(
                    id = nextId++,
                    rank = vRank,
                    suit = suitsAll[random.nextInt(suitsAll.size)],
                    faceUp = true,
                    isVirtual = true
                )
            )
        }
        val baseTarget = targetScoreForStage(state.stage)
        val adjustedTarget = applyUltimatumTarget(baseTarget, KingChallenge.HIGH_ULTIMATUM in challenges)
        val initialHands = if (KingChallenge.MISER_TAX in challenges) {
            (state.maxHands - 1).coerceAtLeast(2)
        } else state.maxHands
        val switcherSupplyCopies = state.allPerks.count { it == PerkId.SWITCHER_SUPPLY }
        val stageItems = if (switcherSupplyCopies > 0) {
            val switchers = listOf(PowerItemType.COLOR_FLIP, PowerItemType.RANK_UP, PowerItemType.RANK_DOWN)
            state.items.toMutableMap().apply {
                repeat(switcherSupplyCopies * 2) {
                    val picked = switchers[random.nextInt(switchers.size)]
                    this[picked] = (this[picked] ?: 0) + 1
                }
            }
        } else state.items
        return state.copy(
            bossOrder = resolvedOrder,
            targetScore = adjustedTarget,
            currentScore = 0.0,
            handsLeft = initialHands,
            stock = remainingStock,
            waste = emptyList(),
            holdCards = emptyList(),
            dropsUsedThisTurn = 0,
            switcherUsesThisStage = emptyMap(),
            mysteryCardDrawsThisStage = 0,
            items = stageItems,
            tableau = cols.map { it.toList() },
            kingChallenge = primaryChallenge,
            extraKingChallenges = extraChallenges,
            lockedColumnIndex = if (KingChallenge.LOCKED_COLUMN in challenges) 5 else -1,
            phase = Phase.PLAYING,
            nextCardId = nextId,
            reshufflesUsedThisStage = 0,
            masterDeck = resolvedMaster
        )
    }

    fun canStackOn(
        movingTop: Card,
        targetTop: Card?,
        perks: List<PerkId>,
        challenges: Collection<KingChallenge>
    ): Boolean {
        if (targetTop == null) {
            val emptyAnchorRank = if (KingChallenge.ASCENDING_ORDER in challenges) 1 else 13
            return movingTop.rank == emptyAnchorRank || movingTop.wild || PerkId.ANY_ON_EMPTY in perks
        }
        if (!targetTop.faceUp) return false
        if (movingTop.wild || targetTop.wild) return true

        if (PerkId.SWEET_TREAT in perks && movingTop.rank == 1 && targetTop.rank == 1) return true

        val colorOk = if (KingChallenge.SAME_COLOR_OATH in challenges) {
            movingTop.isRed == targetTop.isRed
        } else {
            movingTop.isRed != targetTop.isRed
        }
        val stepDir = if (KingChallenge.ASCENDING_ORDER in challenges) 1 else -1
        val expectedNextRank = targetTop.rank + stepDir
        val twoStepRank = targetTop.rank + stepDir * 2
        val rankOk = movingTop.rank == expectedNextRank ||
            (PerkId.SAME_RANK_STACK in perks && movingTop.rank == targetTop.rank) ||
            (PerkId.TWO_STEP_BRIDGE in perks && movingTop.rank == twoStepRank) ||
            (PerkId.ACE_WRAP in perks && movingTop.rank == 13 && targetTop.rank == 1) ||
            (PerkId.ACE_WRAP in perks && movingTop.rank == 1 && targetTop.rank == 13)
        return colorOk && rankOk
    }

    fun canStackOn(
        movingTop: Card,
        targetTop: Card?,
        perks: List<PerkId>,
        challenge: KingChallenge? = null
    ): Boolean = canStackOn(movingTop, targetTop, perks, listOfNotNull(challenge))

    /**
     * Checks whether [movingTop] can auto-stack onto [targetTop] without automatically
     * moving or burying a wild bridge card. Wild-card placements remain valid via [canStackOn]
     * for explicit manual target taps and drag-and-drop.
     */
    fun canAutoStackOn(
        movingTop: Card,
        targetTop: Card?,
        perks: List<PerkId>,
        challenges: Collection<KingChallenge>
    ): Boolean {
        if (movingTop.wild || targetTop?.wild == true) return false
        return canStackOn(movingTop, targetTop, perks, challenges)
    }

    fun isMovableStack(
        cards: List<Card>,
        startRow: Int,
        perks: List<PerkId>,
        challenges: Collection<KingChallenge>
    ): Boolean {
        if (startRow !in cards.indices) return false
        if (!cards[startRow].faceUp) return false
        for (i in startRow until cards.lastIndex) {
            if (!canStackOn(cards[i + 1], cards[i], perks, challenges)) return false
        }
        return true
    }

    fun isMovableStack(
        cards: List<Card>,
        startRow: Int,
        perks: List<PerkId>,
        challenge: KingChallenge? = null
    ): Boolean = isMovableStack(cards, startRow, perks, listOfNotNull(challenge))

    fun nextReshuffleCost(state: RunState): Int {
        if (!state.limitReshuffles) return 0
        return (state.reshufflesUsedThisStage - 1).coerceAtLeast(0)
    }

    fun drawCard(state: RunState): RunState {
        if (state.phase != Phase.PLAYING) return state
        return if (state.stock.isNotEmpty()) {
            val top = state.stock.last().copy(faceUp = true)
            state.copy(
                stock = state.stock.dropLast(1),
                waste = state.waste + top
            )
        } else if (state.waste.size > 1) {
            val reshuffleCost = nextReshuffleCost(state)
            if (reshuffleCost > 0 && state.coins < reshuffleCost) return state
            val recycled = state.waste.reversed().map { it.copy(faceUp = false) }
            val top = recycled.last().copy(faceUp = true)
            state.copy(
                stock = recycled.dropLast(1),
                waste = listOf(top),
                coins = state.coins - reshuffleCost,
                reshufflesUsedThisStage = state.reshufflesUsedThisStage + 1
            )
        } else {
            state
        }
    }

    fun moveSelection(
        state: RunState,
        selection: Selection,
        targetCol: Int
    ): RunState? {
        if (state.phase != Phase.PLAYING || targetCol !in state.tableau.indices) return null
        if (targetCol == state.lockedColumnIndex) return null
        val destCol = state.tableau[targetCol]
        val destTop = destCol.lastOrNull()

        if (selection.fromWaste) {
            val wIdx = resolveWasteIndex(state, selection) ?: return null
            val card = state.waste[wIdx]
            if (!canStackOn(card, destTop, state.allPerks, state.activeChallenges)) return null
            val newTableau = state.tableau.toMutableList()
            newTableau[targetCol] = destCol + card.copy(faceUp = true)
            val newWaste = state.waste.toMutableList().apply { removeAt(wIdx) }
            return state.copy(
                waste = newWaste,
                tableau = newTableau
            )
        } else {
            val fromCol = selection.colIndex
            if (fromCol !in state.tableau.indices || fromCol == targetCol || fromCol == state.lockedColumnIndex) return null
            val srcCol = state.tableau[fromCol]
            if (!isMovableStack(srcCol, selection.startRow, state.allPerks, state.activeChallenges)) return null
            val moving = srcCol.subList(selection.startRow, srcCol.size)
            if (!canStackOn(moving.first(), destTop, state.allPerks, state.activeChallenges)) return null

            val remaining = srcCol.subList(0, selection.startRow).toMutableList()
            if (remaining.isNotEmpty() && !remaining.last().faceUp) {
                remaining[remaining.lastIndex] = remaining.last().copy(faceUp = true)
            }
            val newTableau = state.tableau.toMutableList()
            newTableau[fromCol] = remaining
            newTableau[targetCol] = destCol + moving
            return state.copy(tableau = newTableau)
        }
    }

    fun canMoveToHold(state: RunState, selection: Selection): Boolean {
        if (state.phase != Phase.PLAYING) return false
        if (state.holdCards.size >= state.maxHoldSlots) return false
        return if (selection.fromWaste) {
            resolveWasteIndex(state, selection) != null
        } else {
            val col = state.tableau.getOrNull(selection.colIndex) ?: return false
            if (selection.colIndex == state.lockedColumnIndex) return false
            col.isNotEmpty() && selection.startRow == col.lastIndex && col.last().faceUp
        }
    }

    fun moveToHold(state: RunState, selection: Selection): RunState? {
        if (!canMoveToHold(state, selection)) return null
        return if (selection.fromWaste) {
            val wIdx = resolveWasteIndex(state, selection) ?: return null
            val card = state.waste[wIdx]
            val newWaste = state.waste.toMutableList().apply { removeAt(wIdx) }
            state.copy(
                waste = newWaste,
                holdCards = state.holdCards + card.copy(faceUp = true)
            )
        } else {
            val colIdx = selection.colIndex
            val srcCol = state.tableau[colIdx]
            val card = srcCol.last()
            val remaining = srcCol.dropLast(1).toMutableList()
            if (remaining.isNotEmpty() && !remaining.last().faceUp) {
                remaining[remaining.lastIndex] = remaining.last().copy(faceUp = true)
            }
            val newTableau = state.tableau.toMutableList()
            newTableau[colIdx] = remaining
            state.copy(
                tableau = newTableau,
                holdCards = state.holdCards + card.copy(faceUp = true)
            )
        }
    }

    fun retrieveFromHold(state: RunState, holdIndex: Int, targetCol: Int): RunState? {
        if (state.phase != Phase.PLAYING) return null
        if (holdIndex !in state.holdCards.indices) return null
        if (targetCol !in state.tableau.indices || targetCol == state.lockedColumnIndex) return null
        val card = state.holdCards[holdIndex]
        val destCol = state.tableau[targetCol]
        if (!canStackOn(card, destCol.lastOrNull(), state.allPerks, state.activeChallenges)) return null
        val newHold = state.holdCards.toMutableList().apply { removeAt(holdIndex) }
        val newTableau = state.tableau.toMutableList()
        newTableau[targetCol] = destCol + card.copy(faceUp = true)
        return state.copy(
            holdCards = newHold,
            tableau = newTableau
        )
    }

    fun canDropCard(state: RunState, selection: Selection?): Boolean {
        if (state.phase != Phase.PLAYING) return false
        if (state.dropsUsedThisTurn >= state.maxDropCells) return false
        if (selection == null) return false
        return if (selection.fromWaste) {
            resolveWasteIndex(state, selection) != null
        } else {
            val col = state.tableau.getOrNull(selection.colIndex) ?: return false
            if (selection.colIndex == state.lockedColumnIndex) return false
            col.isNotEmpty() && selection.startRow == col.lastIndex && col.last().faceUp
        }
    }

    fun dropCard(state: RunState, selection: Selection?): RunState? {
        if (!canDropCard(state, selection)) return null
        val sel = selection ?: return null
        return if (sel.fromWaste) {
            val wIdx = resolveWasteIndex(state, sel) ?: return null
            val card = state.waste[wIdx]
            val nextWaste = state.waste.toMutableList().apply { removeAt(wIdx) }
            state.copy(
                waste = nextWaste,
                stock = if (card.isVirtual) state.stock else listOf(card.copy(faceUp = false)) + state.stock,
                dropsUsedThisTurn = state.dropsUsedThisTurn + 1,
                virtualCardsDiscardedTotal = state.virtualCardsDiscardedTotal + if (card.isVirtual) 1 else 0
            )
        } else {
            val colIdx = sel.colIndex
            val srcCol = state.tableau[colIdx]
            val card = srcCol.last()
            val remaining = srcCol.dropLast(1).toMutableList()
            if (remaining.isNotEmpty() && !remaining.last().faceUp) {
                remaining[remaining.lastIndex] = remaining.last().copy(faceUp = true)
            }
            val newTableau = state.tableau.toMutableList()
            newTableau[colIdx] = remaining
            state.copy(
                tableau = newTableau,
                waste = if (card.isVirtual) state.waste else state.waste + card.copy(faceUp = true),
                dropsUsedThisTurn = state.dropsUsedThisTurn + 1,
                virtualCardsDiscardedTotal = state.virtualCardsDiscardedTotal + if (card.isVirtual) 1 else 0
            )
        }
    }

    fun findAutoTargetForHold(state: RunState, holdIndex: Int): Int? {
        if (state.phase != Phase.PLAYING) return null
        val card = state.holdCards.getOrNull(holdIndex) ?: return null
        if (card.wild) return null
        // Prefer stacking onto an existing non-empty column before claiming an empty column
        for (colIdx in state.tableau.indices) {
            if (colIdx == state.lockedColumnIndex) continue
            val dest = state.tableau[colIdx]
            if (dest.isNotEmpty() && canAutoStackOn(card, dest.last(), state.allPerks, state.activeChallenges)) {
                return colIdx
            }
        }
        for (colIdx in state.tableau.indices) {
            if (colIdx == state.lockedColumnIndex) continue
            val dest = state.tableau[colIdx]
            if (dest.isEmpty() && canAutoStackOn(card, null, state.allPerks, state.activeChallenges)) {
                return colIdx
            }
        }
        return null
    }

    fun canDropHoldCard(state: RunState, holdIndex: Int): Boolean {
        if (state.phase != Phase.PLAYING) return false
        if (state.dropsUsedThisTurn >= state.maxDropCells) return false
        return holdIndex in state.holdCards.indices
    }

    fun dropHoldCard(state: RunState, holdIndex: Int): RunState? {
        if (!canDropHoldCard(state, holdIndex)) return null
        val card = state.holdCards[holdIndex]
        val nextHold = state.holdCards.toMutableList().apply { removeAt(holdIndex) }
        return state.copy(
            holdCards = nextHold,
            stock = if (card.isVirtual) state.stock else listOf(card.copy(faceUp = false)) + state.stock,
            dropsUsedThisTurn = state.dropsUsedThisTurn + 1,
            virtualCardsDiscardedTotal = state.virtualCardsDiscardedTotal + if (card.isVirtual) 1 else 0
        )
    }

    fun isPermanentCardUpgradeItem(item: PowerItemType): Boolean =
        item.name.startsWith("TOTEM_") || item.name.startsWith("COATING_") || item == PowerItemType.WILD_CARD

    private fun applyCardTransform(item: PowerItemType, c: Card): Card = when (item) {
        PowerItemType.COLOR_FLIP -> c.copy(colorFlipped = !c.colorFlipped)
        PowerItemType.RANK_UP -> c.copy(rank = if (c.rank >= 13) 1 else c.rank + 1)
        PowerItemType.RANK_DOWN -> c.copy(rank = if (c.rank <= 1) 13 else c.rank - 1)
        PowerItemType.SUIT_STAMP -> {
            val nextSuit = when (c.suit) {
                Suit.SPADES -> Suit.HEARTS
                Suit.HEARTS -> Suit.CLUBS
                Suit.CLUBS -> Suit.DIAMONDS
                Suit.DIAMONDS -> Suit.SPADES
            }
            c.copy(suit = nextSuit, colorFlipped = false)
        }
        PowerItemType.TOTEM_GOLD -> c.copy(totem = Totem.GOLD)
        PowerItemType.TOTEM_GLASS -> c.copy(totem = Totem.GLASS)
        PowerItemType.TOTEM_ECHO -> c.copy(totem = Totem.ECHO)
        PowerItemType.TOTEM_IRON -> c.copy(totem = Totem.IRON)
        PowerItemType.TOTEM_MAGIC -> c.copy(totem = Totem.MAGIC)
        PowerItemType.TOTEM_CLONE -> c.copy(totem = Totem.CLONE)
        PowerItemType.TOTEM_LUCKY -> c.copy(totem = Totem.LUCKY)
        PowerItemType.TOTEM_REFRESHER -> c.copy(totem = Totem.REFRESHER)
        PowerItemType.TOTEM_MYSTERY -> c.copy(totem = Totem.MYSTERY)
        PowerItemType.COATING_FOIL -> c.copy(coating = CardCoating.FOIL)
        PowerItemType.COATING_HOLO -> c.copy(coating = CardCoating.HOLO)
        PowerItemType.COATING_ELECTRIC -> c.copy(coating = CardCoating.ELECTRIC)
        PowerItemType.COATING_SHIFTER -> c.copy(coating = CardCoating.SHIFTER)
        PowerItemType.WILD_CARD -> c.copy(wild = true)
        PowerItemType.RESHUFFLE, PowerItemType.DUPLICATE_STACK, PowerItemType.RANK_FORGE, PowerItemType.BURN_CARD, PowerItemType.CHAIN_GHOST -> c
    }

    /**
     * Returns a user-facing rejection reason if applying [item] to [target] would be a no-op
     * or waste a permanent deck upgrade on a temporary virtual card / already-wild card.
     */
    fun itemApplyRejectionReason(item: PowerItemType, target: Card): String? {
        if (target.wild && (item in SWITCHER_TYPES || item == PowerItemType.SUIT_STAMP || item == PowerItemType.WILD_CARD)) {
            return "百搭牌已可任意连接，无需使用「${item.shortTitle}」"
        }
        if (target.wild && item == PowerItemType.RANK_FORGE) {
            return "百搭牌无固定点数，无法使用「${item.shortTitle}」"
        }
        if (target.isVirtual && item == PowerItemType.BURN_CARD) {
            return "虚影牌过关后会自动消散，无需使用「${item.shortTitle}」"
        }
        if (target.isVirtual && isPermanentCardUpgradeItem(item)) {
            return "虚影牌过关后会消散，无法施加永久「${item.shortTitle}」"
        }
        if (item !in setOf(
                PowerItemType.RESHUFFLE,
                PowerItemType.DUPLICATE_STACK,
                PowerItemType.RANK_FORGE,
                PowerItemType.BURN_CARD,
                PowerItemType.CHAIN_GHOST
            ) && applyCardTransform(item, target) == target
        ) {
            return "该牌已拥有相同「${item.shortTitle}」效果"
        }
        return null
    }

    /**
     * Context-aware rejection reason for applying an item to a specific [selection] on the table,
     * covering selection-level rules such as CHAIN_GHOST (waste rejection, locked column, rank boundary,
     * and Boss-banned ranks) as well as card-level rules via [itemApplyRejectionReason].
     */
    fun itemSelectionRejectionReason(
        state: RunState,
        item: PowerItemType,
        selection: Selection?
    ): String? {
        if (selection == null) return null
        if (item == PowerItemType.CHAIN_GHOST) {
            if (selection.fromWaste) {
                return "「虚影续链」只能对牌列使用，无法对弃牌堆使用"
            }
            val col = selection.colIndex
            if (col !in state.tableau.indices) return null
            if (col == state.lockedColumnIndex) {
                return "该牌列已锁定，无法使用「虚影续链」"
            }
            val list = state.tableau[col]
            val anchor = list.lastOrNull() ?: return null
            if (!anchor.faceUp) return null
            val ascending = state.hasChallenge(KingChallenge.ASCENDING_ORDER)
            val allowWrap = PerkId.ACE_WRAP in state.allPerks
            val nextRank = if (ascending) {
                if (anchor.rank >= 13) (if (allowWrap) 1 else null) else anchor.rank + 1
            } else {
                if (anchor.rank <= 1) (if (allowWrap) 13 else null) else anchor.rank - 1
            }
            val banned = nextRank == null ||
                (nextRank == 10 && state.hasChallenge(KingChallenge.NO_TENS)) ||
                (nextRank == 1 && state.hasChallenge(KingChallenge.BAN_ACES))
            if (banned) {
                return "该牌列末尾已无法继续续接合法点数"
            }
            return null
        }
        val targetCard = when {
            selection.fromWaste -> resolveWasteIndex(state, selection)?.let { state.waste[it] }
            selection.colIndex in state.tableau.indices -> state.tableau[selection.colIndex].getOrNull(selection.startRow)
            else -> null
        }
        return targetCard?.let { itemApplyRejectionReason(item, it) }
    }

    fun useItemOnCard(
        state: RunState,
        item: PowerItemType,
        selection: Selection?
    ): RunState? {
        if (state.phase != Phase.PLAYING) return null
        val count = state.items[item] ?: 0
        val payWithCoins = count <= 0 && item in SWITCHER_TYPES
        val coinCost = if (payWithCoins) switcherCoinCost(state, item) else 0
        if (count <= 0 && (!payWithCoins || state.coins < coinCost)) return null

        val nextItems = state.items.toMutableMap()
        if (count > 0) {
            if (count == 1) nextItems.remove(item) else nextItems[item] = count - 1
        }
        val nextCoins = state.coins - coinCost
        val nextSwitcherUses = if (payWithCoins) {
            state.switcherUsesThisStage.toMutableMap().apply {
                this[item] = (this[item] ?: 0) + 1
            }
        } else {
            state.switcherUsesThisStage
        }

        if (item == PowerItemType.RESHUFFLE) {
            val (rng, nextCounter) = nextRunRandom(state, 101)
            val pool = (state.stock + state.waste).map { it.copy(faceUp = false) }.shuffled(rng)
            if (pool.isEmpty()) return null
            return state.copy(stock = pool, waste = emptyList(), items = nextItems, rngCounter = nextCounter)
        }

        if (selection == null) return null

        if (item == PowerItemType.RANK_FORGE) {
            val targetCard = if (selection.fromWaste) {
                val wIdx = resolveWasteIndex(state, selection) ?: return null
                state.waste[wIdx]
            } else {
                val col = selection.colIndex
                if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
                val list = state.tableau[col]
                if (selection.startRow !in list.indices || !list[selection.startRow].faceUp) return null
                list[selection.startRow]
            }
            if (targetCard.wild) return null
            val targetRank = targetCard.rank
            val updatedBonus = state.rankBonusChips.toMutableMap()
            updatedBonus[targetRank] = (updatedBonus[targetRank] ?: 0) + 6
            return state.copy(rankBonusChips = updatedBonus, items = nextItems)
        }

        if (item == PowerItemType.BURN_CARD) {
            return if (selection.fromWaste) {
                val wIdx = resolveWasteIndex(state, selection) ?: return null
                val target = state.waste[wIdx]
                if (target.isVirtual) return null
                if (state.masterDeck.isNotEmpty() && state.masterDeck.size <= 6) return null
                val newWaste = state.waste.toMutableList().apply { removeAt(wIdx) }
                state.copy(
                    waste = newWaste,
                    masterDeck = state.masterDeck.filterNot { it.id == target.id },
                    items = nextItems
                )
            } else {
                val col = selection.colIndex
                if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
                val list = state.tableau[col]
                if (selection.startRow !in list.indices || !list[selection.startRow].faceUp) return null
                val target = list[selection.startRow]
                if (target.isVirtual) return null
                if (state.masterDeck.isNotEmpty() && state.masterDeck.size <= 6) return null
                val nextCol = list.toMutableList().apply { removeAt(selection.startRow) }
                if (nextCol.isNotEmpty() && !nextCol.last().faceUp) {
                    nextCol[nextCol.lastIndex] = nextCol.last().copy(faceUp = true)
                }
                val newTableau = state.tableau.toMutableList()
                newTableau[col] = nextCol
                state.copy(
                    tableau = newTableau,
                    masterDeck = state.masterDeck.filterNot { it.id == target.id },
                    items = nextItems,
                    virtualCardsDiscardedTotal = state.virtualCardsDiscardedTotal + if (target.isVirtual) 1 else 0
                )
            }
        }

        if (item == PowerItemType.DUPLICATE_STACK) {
            if (selection.fromWaste) {
                val wIdx = resolveWasteIndex(state, selection) ?: return null
                val top = state.waste[wIdx]
                val maxExisting = (state.tableau.flatten() + state.stock + state.waste + state.holdCards + state.masterDeck).maxOfOrNull { it.id } ?: 499
                val nextId = maxOf(state.nextCardId, maxExisting + 1)
                val clonedCard = top.copy(id = nextId, faceUp = false, isVirtual = top.isVirtual)
                return state.copy(
                    stock = state.stock + clonedCard,
                    masterDeck = if (state.masterDeck.isNotEmpty() && !clonedCard.isVirtual) state.masterDeck + clonedCard else state.masterDeck,
                    nextCardId = nextId + 1,
                    items = nextItems
                )
            }
            val col = selection.colIndex
            if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
            val list = state.tableau[col]
            if (!isMovableStack(list, selection.startRow, state.allPerks, state.activeChallenges)) return null
            val maxExisting = (state.tableau.flatten() + state.stock + state.waste + state.holdCards + state.masterDeck).maxOfOrNull { it.id } ?: 499
            val baseId = maxOf(state.nextCardId, maxExisting + 1)
            val cloned = list.subList(selection.startRow, list.size).mapIndexed { idx, c ->
                c.copy(id = baseId + idx, faceUp = false, isVirtual = c.isVirtual)
            }
            val permanentClones = cloned.filterNot { it.isVirtual }
            return state.copy(
                stock = state.stock + cloned,
                masterDeck = if (state.masterDeck.isNotEmpty() && permanentClones.isNotEmpty()) state.masterDeck + permanentClones else state.masterDeck,
                nextCardId = baseId + cloned.size,
                items = nextItems
            )
        }

        if (item == PowerItemType.CHAIN_GHOST) {
            if (selection.fromWaste) return null
            val col = selection.colIndex
            if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
            val list = state.tableau[col]
            if (list.isEmpty() || !list.last().faceUp) return null
            val anchor = list.last()
            val ascending = state.hasChallenge(KingChallenge.ASCENDING_ORDER)
            val sameColor = state.hasChallenge(KingChallenge.SAME_COLOR_OATH)
            val maxExisting = (state.tableau.flatten() + state.stock + state.waste + state.holdCards + state.masterDeck).maxOfOrNull { it.id } ?: 499
            var genId = maxOf(state.nextCardId, maxExisting + 1)
            val allowWrap = PerkId.ACE_WRAP in state.allPerks
            val ghosts = mutableListOf<Card>()
            var prev = anchor
            for (step in 0 until 2) {
                val nextRank = if (ascending) {
                    if (prev.rank >= 13) {
                        if (allowWrap) 1 else break
                    } else prev.rank + 1
                } else {
                    if (prev.rank <= 1) {
                        if (allowWrap) 13 else break
                    } else prev.rank - 1
                }
                if ((nextRank == 10 && state.hasChallenge(KingChallenge.NO_TENS)) ||
                    (nextRank == 1 && state.hasChallenge(KingChallenge.BAN_ACES))
                ) {
                    break
                }
                val wantRed = if (sameColor) prev.isRed else !prev.isRed
                val nextSuit = if (wantRed) Suit.HEARTS else Suit.SPADES
                val g = Card(
                    id = genId++,
                    rank = nextRank,
                    suit = nextSuit,
                    faceUp = true,
                    isVirtual = true
                )
                ghosts.add(g)
                prev = g
            }
            if (ghosts.isEmpty()) return null
            val newTableau = state.tableau.toMutableList()
            newTableau[col] = list + ghosts
            return state.copy(
                tableau = newTableau,
                nextCardId = genId,
                items = nextItems
            )
        }

        val persistToMasterDeck = item !in SWITCHER_TYPES
        val baseNext = if (selection.fromWaste) {
            val wIdx = resolveWasteIndex(state, selection) ?: return null
            val top = state.waste[wIdx]
            if (itemApplyRejectionReason(item, top) != null) return null
            val updated = applyCardTransform(item, top)
            val newWaste = state.waste.toMutableList().apply { this[wIdx] = updated }
            state.copy(
                waste = newWaste,
                masterDeck = if (updated.isVirtual || !persistToMasterDeck) state.masterDeck else syncCardInMasterDeck(state.masterDeck, updated),
                items = nextItems,
                coins = nextCoins,
                switcherUsesThisStage = nextSwitcherUses
            )
        } else {
            val col = selection.colIndex
            if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
            val list = state.tableau[col]
            if (selection.startRow !in list.indices || !list[selection.startRow].faceUp) return null
            val targetCard = list[selection.startRow]
            if (itemApplyRejectionReason(item, targetCard) != null) return null
            val updated = applyCardTransform(item, targetCard)
            val updatedCol = list.toMutableList()
            updatedCol[selection.startRow] = updated
            val newTableau = state.tableau.toMutableList()
            newTableau[col] = updatedCol
            state.copy(
                tableau = newTableau,
                masterDeck = if (updated.isVirtual || !persistToMasterDeck) state.masterDeck else syncCardInMasterDeck(state.masterDeck, updated),
                items = nextItems,
                coins = nextCoins,
                switcherUsesThisStage = nextSwitcherUses
            )
        }
        val isSwitcher = item == PowerItemType.COLOR_FLIP || item == PowerItemType.RANK_UP || item == PowerItemType.RANK_DOWN
        if (isSwitcher && PerkId.VIRTUAL_MIRROR in baseNext.allPerks) {
            val (rng, nextCounter) = nextRunRandom(baseNext, 137)
            val maxExisting = (baseNext.tableau.flatten() + baseNext.stock + baseNext.waste + baseNext.holdCards + baseNext.masterDeck).maxOfOrNull { it.id } ?: 499
            val safeNextId = maxOf(baseNext.nextCardId, maxExisting + 1)
            val vCard = Card(
                id = safeNextId,
                rank = 1 + rng.nextInt(13),
                suit = Suit.entries[rng.nextInt(Suit.entries.size)],
                faceUp = true,
                wild = true,
                isVirtual = true
            )
            return if (baseNext.holdCards.size < baseNext.maxHoldSlots) {
                baseNext.copy(
                    holdCards = baseNext.holdCards + vCard,
                    nextCardId = safeNextId + 1,
                    rngCounter = nextCounter
                )
            } else {
                val targetCol = baseNext.tableau.indices
                    .filter { it != baseNext.lockedColumnIndex }
                    .minByOrNull { baseNext.tableau[it].size } ?: 0
                val nextTab = baseNext.tableau.toMutableList()
                nextTab[targetCol] = nextTab[targetCol] + vCard
                baseNext.copy(
                    tableau = nextTab,
                    nextCardId = safeNextId + 1,
                    rngCounter = nextCounter
                )
            }
        }
        return baseNext
    }


    /**
     * Extract the longest valid face-up alternating descending tail chain from each column.
     */
    fun extractScoringChainsWithCol(state: RunState): List<Pair<Int, List<Card>>> {
        val minLen = if (state.hasChallenge(KingChallenge.SHORT_CHAIN_TAX)) 4 else 2
        val chains = mutableListOf<Pair<Int, List<Card>>>()
        for ((colIdx, col) in state.tableau.withIndex()) {
            if (colIdx == state.lockedColumnIndex) continue
            if (col.isEmpty() || !col.last().faceUp) continue
            var start = col.lastIndex
            while (start > 0 && col[start - 1].faceUp && canStackOn(col[start], col[start - 1], state.allPerks, state.activeChallenges)) {
                start--
            }
            val chain = col.subList(start, col.size)
            if (chain.size >= minLen) {
                chains.add(colIdx to chain)
            }
        }
        return chains
    }

    fun extractScoringChains(state: RunState): List<List<Card>> =
        extractScoringChainsWithCol(state).map { it.second }

    fun calculateScorePreview(state: RunState): ScoreBreakdown =
        evaluateScoreWithTrace(state).first

    fun evaluateScoreWithTrace(state: RunState): Pair<ScoreBreakdown, List<ScoreTraceEvent>> {
        val indexedChains = extractScoringChainsWithCol(state)
        if (indexedChains.isEmpty()) {
            return ScoreBreakdown(
                totalScore = 0.0,
                chainCount = 0,
                maxChainLength = 0,
                baseChips = 0.0,
                bonusMult = 1.0,
                bonusCoins = 0,
                triggeredPerks = emptyList(),
                stacks = emptyList(),
                maxStackBonus = 1.0,
                updatedGrowthMults = state.perkGrowthMults
            ) to emptyList()
        }

        val triggered = mutableSetOf<PerkId>()
        val trace = mutableListOf<ScoreTraceEvent>()
        val stacks = mutableListOf<StackScoreBreakdown>()
        val simGrowth = state.perkGrowthMults.toMutableMap()
        val activePerksForEval = activeRegularPerks(state)
        val perkCounts = activePerksForEval.groupingBy { it }.eachCount()
        fun countOf(perk: PerkId): Int = perkCounts[perk] ?: 0
        val chainCount = indexedChains.size
        val emptyCols = state.tableau.count { it.isEmpty() }

        var totalPointsAll = 0.0
        var totalScoreAll = 0.0
        var maxLen = 0
        var maxStackBonus = 1.0
        var bonusCoins = 0

        repeat(countOf(PerkId.GOLD_MINER)) {
            bonusCoins += 2
            triggered.add(PerkId.GOLD_MINER)
            trace.add(ScoreTraceEvent.PerkEffect(PerkId.GOLD_MINER, "+2 金币", TraceKind.GOLD))
        }

        var diamondCount = 0
        var heartCount = 0
        var spadeCount = 0

        for ((colIdx, chain) in indexedChains) {
            maxLen = maxOf(maxLen, chain.size)
            var stackPoints = 0.0
            var stackBonus = stackBonusForLength(chain.size, heightTierScale(state))
            val anchorId = chain.last().id
            val stackRankGrowthPerks = LinkedHashSet<PerkId>()
            trace.add(ScoreTraceEvent.StackStart(colIdx, anchorId, chain.size, stackBonus))

            // 1. Per-card base scoring & retrigger loop (solitaire(ish) core engine)
            chain.forEachIndexed { idx, card ->
                fun retriggerBonus(cond: Boolean, perk: PerkId): Int {
                    if (!cond) return 0
                    val c = countOf(perk)
                    if (c > 0) triggered.add(perk)
                    return c
                }
                val repeats = 1 +
                    retriggerBonus(idx == 0, PerkId.HEAD_RETRIGGER) +
                    retriggerBonus(idx == chain.lastIndex, PerkId.TAIL_RETRIGGER) +
                    retriggerBonus(idx == 0 && card.suit == Suit.HEARTS, PerkId.HEART_RETRIGGER) +
                    retriggerBonus(idx == chain.lastIndex && card.suit == Suit.SPADES, PerkId.SPADE_RETRIGGER) +
                    retriggerBonus(card.rank == 1, PerkId.ACE_RETRIGGER) +
                    retriggerBonus(card.rank == 2, PerkId.TWO_RETRIGGER) +
                    retriggerBonus(card.rank == 3, PerkId.THREE_RETRIGGER) +
                    retriggerBonus(card.rank == 4, PerkId.FOUR_RETRIGGER) +
                    retriggerBonus(card.rank == 5, PerkId.FIVE_RETRIGGER) +
                    retriggerBonus(card.rank == 7, PerkId.SEVEN_RETRIGGER) +
                    retriggerBonus(card.rank == 13, PerkId.KING_RETRIGGER) +
                    retriggerBonus(card.colorFlipped, PerkId.FLIP_RETRIGGER) +
                    (if (card.totem == Totem.ECHO) 1 else 0) +
                    retriggerBonus(card.totem != null, PerkId.TOTEM_RETRIGGER)

                repeat(repeats) { repIdx ->
                    var chips = card.baseChipValue + (state.rankBonusChips[card.rank] ?: 0).toDouble()
                    if ((state.hasChallenge(KingChallenge.RED_TYRANT) && card.isRed) ||
                        (state.hasChallenge(KingChallenge.BLACK_TYRANT) && !card.isRed)
                    ) {
                        chips *= 0.5
                    }
                    fun applyCardChips(perk: PerkId, pts: Double) {
                        val c = countOf(perk)
                        if (c > 0) { chips += pts * c; triggered.add(perk) }
                    }
                    var cardAddBonus = 0.0
                    fun applyCardBonus(perk: PerkId, delta: Double) {
                        val c = countOf(perk)
                        if (c > 0) {
                            val add = delta * c
                            stackBonus = safeAdd(stackBonus, add)
                            cardAddBonus = safeAdd(cardAddBonus, add)
                            triggered.add(perk)
                        }
                    }
                    if (idx == 0) applyCardChips(PerkId.FIRST_CARD_CHIPS, 30.0)
                    if (idx == chain.lastIndex) applyCardChips(PerkId.LAST_CARD_CHIPS, 30.0)

                    // Suit & color chip/bonus perks
                    when (card.suit) {
                        Suit.HEARTS -> {
                            heartCount++
                            applyCardChips(PerkId.HEART_WARM, 14.0)
                            applyCardBonus(PerkId.HEART_MULT, 0.16)
                        }
                        Suit.SPADES -> {
                            spadeCount++
                            applyCardChips(PerkId.SPADE_EDGE, 14.0)
                            applyCardBonus(PerkId.SPADE_MULT, 0.16)
                        }
                        Suit.DIAMONDS -> {
                            diamondCount++
                            applyCardChips(PerkId.DIAMOND_SHINE, 12.0)
                            applyCardBonus(PerkId.DIAMOND_MULT, 0.16)
                        }
                        Suit.CLUBS -> {
                            applyCardChips(PerkId.CLUB_FORT, 14.0)
                            applyCardBonus(PerkId.CLUB_MULT, 0.16)
                        }
                    }
                    if (card.isRed) {
                        applyCardChips(PerkId.RED_BOOST, 8.0)
                        applyCardBonus(PerkId.RED_CHAIN_MULT, 0.08)
                    } else {
                        applyCardChips(PerkId.BLACK_BOOST, 8.0)
                        applyCardBonus(PerkId.BLACK_CHAIN_MULT, 0.08)
                    }

                    // Per-rank chip & bonus perks
                    when (card.rank) {
                        1 -> {
                            applyCardChips(PerkId.RANK_A_CHIPS, 24.0)
                            val aceGoldC = countOf(PerkId.ACE_GOLD); if (aceGoldC > 0) { bonusCoins += aceGoldC; triggered.add(PerkId.ACE_GOLD) }
                        }
                        2 -> applyCardChips(PerkId.RANK_2_CHIPS, 22.0)
                        3 -> applyCardChips(PerkId.RANK_3_CHIPS, 20.0)
                        4 -> applyCardChips(PerkId.RANK_4_CHIPS, 20.0)
                        5 -> applyCardChips(PerkId.RANK_5_CHIPS, 20.0)
                        6 -> applyCardChips(PerkId.RANK_6_CHIPS, 20.0)
                        7 -> {
                            applyCardChips(PerkId.RANK_7_CHIPS, 22.0)
                            applyCardBonus(PerkId.SEVEN_MULT, 0.5)
                            val sevenGoldC = countOf(PerkId.SEVEN_GOLD); if (sevenGoldC > 0) { bonusCoins += sevenGoldC; triggered.add(PerkId.SEVEN_GOLD) }
                        }
                        8 -> applyCardChips(PerkId.RANK_8_CHIPS, 22.0)
                        9 -> applyCardChips(PerkId.RANK_9_CHIPS, 22.0)
                        10 -> {
                            applyCardChips(PerkId.RANK_10_CHIPS, 24.0)
                            applyCardBonus(PerkId.TEN_MULT, 0.35)
                        }
                        13 -> applyCardChips(PerkId.RANK_K_CHIPS, 28.0)
                    }
                    if (card.rank in 1..4) {
                        val lowC = countOf(PerkId.LOW_CARD_POWER)
                        if (lowC > 0) { repeat(lowC) { chips *= 2.0 }; triggered.add(PerkId.LOW_CARD_POWER) }
                    }
                    if (card.rank in 1..3) applyCardBonus(PerkId.LOW_MULT, 0.22)
                    if (card.rank in 11..13) {
                        applyCardChips(PerkId.ROYAL_CROWN, 12.0)
                        applyCardBonus(PerkId.FACE_MULT, 0.2)
                    }
                    if (card.rank >= 10) applyCardChips(PerkId.TEN_PLUS, 10.0)
                    if (card.rank in 5..8) applyCardChips(PerkId.MIDDLE_CORE, 10.0)
                    if (card.rank == 12) applyCardChips(PerkId.QUEEN_GRACE, 25.0)
                    if (card.rank == 11) applyCardChips(PerkId.JACK_SPARK, 22.0)
                    if (card.rank in setOf(2, 3, 5, 7, 11, 13)) applyCardBonus(PerkId.PRIME_MULT, 0.18)
                    if (card.rank % 2 == 0) {
                        applyCardChips(PerkId.EVEN_FLOW, 6.0)
                        applyCardBonus(PerkId.EVEN_FLOW, 0.1)
                    }
                    if (card.rank % 2 == 1) {
                        applyCardChips(PerkId.ODD_FLOW, 6.0)
                        applyCardBonus(PerkId.ODD_FLOW, 0.1)
                    }
                    if (card.colorFlipped) applyCardChips(PerkId.COLOR_FLIP_CHIPS, 40.0)
                    if (card.totem != null) applyCardChips(PerkId.TOTEM_CHIPS, 35.0)
                    val midasC = countOf(PerkId.MIDAS_TOUCH); if (midasC > 0 && (card.rank == 13 || card.totem == Totem.GOLD)) { bonusCoins += midasC; triggered.add(PerkId.MIDAS_TOUCH) }

                    val rankMult = state.rankMultBonuses[card.rank] ?: 0.0
                    if (rankMult > 0.0) {
                        stackBonus = safeAdd(stackBonus, rankMult)
                        cardAddBonus = safeAdd(cardAddBonus, rankMult)
                    }
                    stackPoints = safeAdd(stackPoints, chips)
                    trace.add(ScoreTraceEvent.CardScore(card.id, chips, repIdx, repeats, addBonus = cardAddBonus))

                    // Card totems
                    when (card.totem) {
                        Totem.GOLD -> {
                            stackPoints = safeAdd(stackPoints, 10.0)
                            bonusCoins += 1
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "金边 +10", TraceKind.POINTS, addPoints = 10.0))
                            repeat(countOf(PerkId.GOLD_CARD_X)) {
                                stackBonus = safeMult(stackBonus, 1.2)
                                triggered.add(PerkId.GOLD_CARD_X)
                                trace.add(ScoreTraceEvent.PerkEffect(PerkId.GOLD_CARD_X, "1.2x", TraceKind.MULT_BONUS, multBonus = 1.2))
                            }
                        }
                        Totem.GLASS -> {
                            stackBonus = safeMult(stackBonus, 1.35)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "玻璃 1.35x", TraceKind.MULT_BONUS, multBonus = 1.35))
                        }
                        Totem.IRON -> {
                            stackPoints = safeAdd(stackPoints, 20.0)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "铁盾 +20", TraceKind.POINTS, addPoints = 20.0))
                            repeat(countOf(PerkId.IRON_CARD_X)) {
                                stackBonus = safeMult(stackBonus, 1.25)
                                triggered.add(PerkId.IRON_CARD_X)
                                trace.add(ScoreTraceEvent.PerkEffect(PerkId.IRON_CARD_X, "1.25x", TraceKind.MULT_BONUS, multBonus = 1.25))
                            }
                        }
                        Totem.ECHO -> {
                            repeat(countOf(PerkId.ECHO_CARD_X)) {
                                stackBonus = safeMult(stackBonus, 1.25)
                                triggered.add(PerkId.ECHO_CARD_X)
                                trace.add(ScoreTraceEvent.PerkEffect(PerkId.ECHO_CARD_X, "1.25x", TraceKind.MULT_BONUS, multBonus = 1.25))
                            }
                        }
                        Totem.MAGIC -> {
                            stackPoints = safeAdd(stackPoints, 8.0)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "魔法 +8", TraceKind.POINTS, addPoints = 8.0))
                        }
                        Totem.CLONE -> {
                            stackPoints = safeAdd(stackPoints, 10.0)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "复制 +10", TraceKind.POINTS, addPoints = 10.0))
                        }
                        Totem.LUCKY -> {
                            stackPoints = safeAdd(stackPoints, 6.0)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "幸运 +6", TraceKind.GOLD, addPoints = 6.0))
                        }
                        Totem.REFRESHER -> {
                            stackPoints = safeAdd(stackPoints, 6.0)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "刷新 +6", TraceKind.POINTS, addPoints = 6.0))
                        }
                        Totem.MYSTERY -> {
                            when ((card.id + state.stage + repIdx) and 3) {
                                0 -> {
                                    stackPoints = safeAdd(stackPoints, 10.0)
                                    bonusCoins += 1
                                    trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "谜题→金边 +10", TraceKind.GOLD, addPoints = 10.0))
                                }
                                1 -> {
                                    stackBonus = safeMult(stackBonus, 1.35)
                                    trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "谜题→玻璃 1.35x", TraceKind.MULT_BONUS, multBonus = 1.35))
                                }
                                2 -> {
                                    stackPoints = safeAdd(stackPoints, 20.0)
                                    trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "谜题→铁盾 +20", TraceKind.POINTS, addPoints = 20.0))
                                }
                                else -> {
                                    stackPoints = safeAdd(stackPoints, 6.0)
                                    bonusCoins += 2
                                    trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "谜题→幸运 +2金", TraceKind.GOLD, addPoints = 6.0))
                                }
                            }
                        }
                        null -> Unit
                    }

                    // Orthogonal CardCoating (coexists with Totem)
                    when (card.coating) {
                        CardCoating.FOIL -> {
                            stackPoints = safeAdd(stackPoints, 15.0)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "箔金 +15", TraceKind.POINTS, addPoints = 15.0))
                        }
                        CardCoating.HOLO -> {
                            stackBonus = safeAdd(stackBonus, 0.35)
                            trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "全息 +0.35x", TraceKind.ADD_BONUS, addBonus = 0.35))
                        }
                        CardCoating.ELECTRIC -> {
                            val neighbors = (if (idx > 0) 1 else 0) + (if (idx < chain.lastIndex) 1 else 0)
                            val arcPts = neighbors * 12.0
                            if (arcPts > 0.0) {
                                stackPoints = safeAdd(stackPoints, arcPts)
                                trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "电击 +${formatScore(arcPts)}", TraceKind.POINTS, addPoints = arcPts))
                            }
                        }
                        CardCoating.SHIFTER -> {
                            if (repIdx == 0 && !card.isVirtual) {
                                trace.add(ScoreTraceEvent.CardTotemEffect(card.id, "蜕变 点数+1", TraceKind.GROWTH))
                            }
                        }
                        null -> Unit
                    }

                    // Point Card permanent rank multiplier bonus already applied & traced in CardScore above
                    // Physical Virtual Card amplifier
                    if (card.isVirtual) {
                        repeat(countOf(PerkId.VIRTUAL_AMPLIFIER)) {
                            stackPoints = safeAdd(stackPoints, 18.0)
                            stackBonus = safeMult(stackBonus, 1.18)
                            triggered.add(PerkId.VIRTUAL_AMPLIFIER)
                            trace.add(ScoreTraceEvent.PerkEffect(PerkId.VIRTUAL_AMPLIFIER, "虚影 +18 · 1.18x", TraceKind.MULT_BONUS, addPoints = 18.0, multBonus = 1.18))
                        }
                    }

                    // Per-card multiplicative & compounding growth perks (solitaire(ish) snowball)
                    if (card.colorFlipped) {
                        repeat(countOf(PerkId.FLIP_MASTER)) {
                            stackBonus = safeMult(stackBonus, 1.5)
                            triggered.add(PerkId.FLIP_MASTER)
                            trace.add(ScoreTraceEvent.PerkEffect(PerkId.FLIP_MASTER, "1.5x", TraceKind.MULT_BONUS, multBonus = 1.5))
                        }
                    }

                    val rankGrowthPerk = when (card.rank) {
                        1 -> PerkId.ACE_COLLECTOR
                        2 -> PerkId.TWO_GROWER
                        3 -> PerkId.THREE_GROWER
                        4 -> PerkId.FOUR_GROWER
                        5 -> PerkId.FIVE_GROWER
                        6 -> PerkId.SIX_GROWER
                        7 -> PerkId.SEVEN_WONDERS
                        8 -> PerkId.EIGHT_GROWER
                        9 -> PerkId.NINE_GROWER
                        10 -> PerkId.TEN_GROWER
                        in 11..13 -> PerkId.FACE_GROWER
                        else -> null
                    }
                    if (rankGrowthPerk != null && countOf(rankGrowthPerk) > 0) {
                        val spec = growthPerkSpec(rankGrowthPerk)
                        if (spec != null) {
                            val cur = simGrowth[rankGrowthPerk] ?: spec.first
                            val nextVal = cur + spec.second
                            simGrowth[rankGrowthPerk] = nextVal
                            stackRankGrowthPerks.add(rankGrowthPerk)
                            triggered.add(rankGrowthPerk)
                        }
                    }
                }
            }

            // Virtual 7s injected per stack by VIRTUAL_SEVEN (solitaire(ish) signature engine)
            val virtualSevenCopies = countOf(PerkId.VIRTUAL_SEVEN)
            if (virtualSevenCopies > 0) {
                triggered.add(PerkId.VIRTUAL_SEVEN)
                val vRepeats = 1 + countOf(PerkId.SEVEN_RETRIGGER)
                if (countOf(PerkId.SEVEN_RETRIGGER) > 0) triggered.add(PerkId.SEVEN_RETRIGGER)
                val totalVirtualSevens = virtualSevenCopies * 2
                val sevenSpec = growthPerkSpec(PerkId.SEVEN_WONDERS)
                var virtualPointsTotal = 0.0
                var virtualBonusTotal = 0.0
                repeat(totalVirtualSevens) {
                    repeat(vRepeats) {
                        var vChips = 9.0 + (state.rankBonusChips[7] ?: 0).toDouble()
                        val rank7Mult = state.rankMultBonuses[7] ?: 0.0
                        if (rank7Mult > 0.0) {
                            stackBonus = safeAdd(stackBonus, rank7Mult)
                            virtualBonusTotal = safeAdd(virtualBonusTotal, rank7Mult)
                        }
                        if (countOf(PerkId.RANK_7_CHIPS) > 0) {
                            vChips += 22.0 * countOf(PerkId.RANK_7_CHIPS)
                            triggered.add(PerkId.RANK_7_CHIPS)
                        }
                        if (countOf(PerkId.MIDDLE_CORE) > 0) {
                            vChips += 10.0 * countOf(PerkId.MIDDLE_CORE)
                            triggered.add(PerkId.MIDDLE_CORE)
                        }
                        if (countOf(PerkId.ODD_FLOW) > 0) {
                            vChips += 7.0 * countOf(PerkId.ODD_FLOW)
                            triggered.add(PerkId.ODD_FLOW)
                        }
                        if (countOf(PerkId.SEVEN_MULT) > 0) {
                            val addB = 0.5 * countOf(PerkId.SEVEN_MULT)
                            stackBonus = safeAdd(stackBonus, addB)
                            virtualBonusTotal = safeAdd(virtualBonusTotal, addB)
                            triggered.add(PerkId.SEVEN_MULT)
                        }
                        if (countOf(PerkId.PRIME_MULT) > 0) {
                            val addB = 0.15 * countOf(PerkId.PRIME_MULT)
                            stackBonus = safeAdd(stackBonus, addB)
                            virtualBonusTotal = safeAdd(virtualBonusTotal, addB)
                            triggered.add(PerkId.PRIME_MULT)
                        }
                        if (countOf(PerkId.SEVEN_GOLD) > 0) {
                            bonusCoins += countOf(PerkId.SEVEN_GOLD)
                            triggered.add(PerkId.SEVEN_GOLD)
                        }
                        virtualPointsTotal = safeAdd(virtualPointsTotal, vChips)
                        stackPoints = safeAdd(stackPoints, vChips)
                        if (sevenSpec != null && countOf(PerkId.SEVEN_WONDERS) > 0) {
                            val cur = simGrowth[PerkId.SEVEN_WONDERS] ?: sevenSpec.first
                            simGrowth[PerkId.SEVEN_WONDERS] = cur + sevenSpec.second
                            stackRankGrowthPerks.add(PerkId.SEVEN_WONDERS)
                            triggered.add(PerkId.SEVEN_WONDERS)
                        }
                    }
                }
                val vLabel = if (virtualBonusTotal > 0.001) {
                    "+${totalVirtualSevens}张虚拟7 (+${formatScore(virtualPointsTotal)} · +${formatMult(virtualBonusTotal)})"
                } else {
                    "+${totalVirtualSevens}张虚拟7 (+${formatScore(virtualPointsTotal)})"
                }
                trace.add(
                    ScoreTraceEvent.PerkEffect(
                        perk = PerkId.VIRTUAL_SEVEN,
                        label = vLabel,
                        kind = TraceKind.POINTS,
                        addPoints = virtualPointsTotal,
                        addBonus = virtualBonusTotal
                    )
                )
            }

            // Virtual Aces injected per stack by VIRTUAL_ACE (solitaire(ish) Virtual Ace engine)
            val virtualAceCopies = countOf(PerkId.VIRTUAL_ACE)
            if (virtualAceCopies > 0) {
                triggered.add(PerkId.VIRTUAL_ACE)
                val vRepeats = 1 + countOf(PerkId.ACE_RETRIGGER)
                if (countOf(PerkId.ACE_RETRIGGER) > 0) triggered.add(PerkId.ACE_RETRIGGER)
                val aceSpec = growthPerkSpec(PerkId.ACE_COLLECTOR)
                var virtualPointsTotal = 0.0
                var virtualBonusTotal = 0.0
                repeat(virtualAceCopies) {
                    repeat(vRepeats) {
                        var vChips = 15.0 + (state.rankBonusChips[1] ?: 0).toDouble()
                        val rank1Mult = state.rankMultBonuses[1] ?: 0.0
                        if (rank1Mult > 0.0) {
                            stackBonus = safeAdd(stackBonus, rank1Mult)
                            virtualBonusTotal = safeAdd(virtualBonusTotal, rank1Mult)
                        }
                        if (countOf(PerkId.RANK_A_CHIPS) > 0) {
                            vChips += 24.0 * countOf(PerkId.RANK_A_CHIPS)
                            triggered.add(PerkId.RANK_A_CHIPS)
                        }
                        if (countOf(PerkId.LOW_CARD_POWER) > 0) {
                            vChips += 9.0 * countOf(PerkId.LOW_CARD_POWER)
                            triggered.add(PerkId.LOW_CARD_POWER)
                        }
                        if (countOf(PerkId.ODD_FLOW) > 0) {
                            vChips += 7.0 * countOf(PerkId.ODD_FLOW)
                            triggered.add(PerkId.ODD_FLOW)
                        }
                        if (countOf(PerkId.LOW_MULT) > 0) {
                            val addB = 0.15 * countOf(PerkId.LOW_MULT)
                            stackBonus = safeAdd(stackBonus, addB)
                            virtualBonusTotal = safeAdd(virtualBonusTotal, addB)
                            triggered.add(PerkId.LOW_MULT)
                        }
                        if (countOf(PerkId.ACE_GOLD) > 0) {
                            bonusCoins += countOf(PerkId.ACE_GOLD)
                            triggered.add(PerkId.ACE_GOLD)
                        }
                        virtualPointsTotal = safeAdd(virtualPointsTotal, vChips)
                        stackPoints = safeAdd(stackPoints, vChips)
                        if (aceSpec != null && countOf(PerkId.ACE_COLLECTOR) > 0) {
                            val cur = simGrowth[PerkId.ACE_COLLECTOR] ?: aceSpec.first
                            simGrowth[PerkId.ACE_COLLECTOR] = cur + aceSpec.second
                            stackRankGrowthPerks.add(PerkId.ACE_COLLECTOR)
                            triggered.add(PerkId.ACE_COLLECTOR)
                        }
                    }
                }
                val vAceLabel = if (virtualBonusTotal > 0.001) {
                    "+${virtualAceCopies}张虚拟A (+${formatScore(virtualPointsTotal)} · +${formatMult(virtualBonusTotal)})"
                } else {
                    "+${virtualAceCopies}张虚拟A (+${formatScore(virtualPointsTotal)})"
                }
                trace.add(
                    ScoreTraceEvent.PerkEffect(
                        perk = PerkId.VIRTUAL_ACE,
                        label = vAceLabel,
                        kind = TraceKind.POINTS,
                        addPoints = virtualPointsTotal,
                        addBonus = virtualBonusTotal
                    )
                )
            }

            // 2. Stack-level & table-wide additive chips/bonus perks (supports duplicate perks via countOf)
            fun addStackPoints(perk: PerkId, pts: Double) {
                repeat(countOf(perk)) {
                    stackPoints = safeAdd(stackPoints, pts)
                    triggered.add(perk)
                    trace.add(ScoreTraceEvent.PerkEffect(perk, "+${formatScore(pts)}", TraceKind.POINTS, addPoints = pts))
                }
            }
            fun addStackBonus(perk: PerkId, delta: Double) {
                repeat(countOf(perk)) {
                    stackBonus = safeAdd(stackBonus, delta)
                    triggered.add(perk)
                    trace.add(ScoreTraceEvent.PerkEffect(perk, "+${formatMult(delta)}", TraceKind.ADD_BONUS, addBonus = delta))
                }
            }
            fun multStackBonus(perk: PerkId, factor: Double) {
                repeat(countOf(perk)) {
                    stackBonus = safeMult(stackBonus, factor)
                    triggered.add(perk)
                    trace.add(ScoreTraceEvent.PerkEffect(perk, "${formatMult(factor)}x", TraceKind.MULT_BONUS, multBonus = factor))
                }
            }

            if (countOf(PerkId.EMPTY_COL_CHIPS) > 0 && emptyCols > 0) addStackPoints(PerkId.EMPTY_COL_CHIPS, emptyCols * 25.0)
            if (countOf(PerkId.WASTE_CHIPS) > 0 && state.waste.size >= 5) addStackPoints(PerkId.WASTE_CHIPS, (state.waste.size / 5) * 12.0)
            if (countOf(PerkId.STOCK_CHIPS) > 0 && state.stock.size >= 5) addStackPoints(PerkId.STOCK_CHIPS, (state.stock.size / 5) * 10.0)
            if (countOf(PerkId.HIGH_STACK_CHIPS) > 0 && chain.size >= 5) addStackPoints(PerkId.HIGH_STACK_CHIPS, 50.0)
            if (countOf(PerkId.LOW_RUN_CHIPS) > 0 && chain.all { it.rank <= 6 }) addStackPoints(PerkId.LOW_RUN_CHIPS, 70.0)
            if (countOf(PerkId.HIGH_RUN_CHIPS) > 0 && chain.all { it.rank >= 8 }) addStackPoints(PerkId.HIGH_RUN_CHIPS, 70.0)
            if (countOf(PerkId.KING_ANCHOR) > 0 && chain.first().rank == 13) addStackPoints(PerkId.KING_ANCHOR, 60.0)

            if (countOf(PerkId.FULL_HOUSE_FEEL) > 0) addStackBonus(PerkId.FULL_HOUSE_FEEL, chainCount * 0.35)
            if (countOf(PerkId.EMPTY_COL_MULT) > 0 && emptyCols > 0) addStackBonus(PerkId.EMPTY_COL_MULT, emptyCols * 0.5)
            if (countOf(PerkId.RICH_MULT) > 0 && state.coins >= 10) addStackBonus(PerkId.RICH_MULT, (state.coins / 10) * 0.3)
            if (countOf(PerkId.PERK_COUNT_MULT) > 0 && state.allPerks.isNotEmpty()) addStackBonus(PerkId.PERK_COUNT_MULT, state.allPerks.size * 0.2)
            if (countOf(PerkId.PAIR_MULTI) > 0 && chain.size >= 2) addStackBonus(PerkId.PAIR_MULTI, 0.4)
            if (countOf(PerkId.SHORT_BURST_MULT) > 0 && chain.size == 2) addStackBonus(PerkId.SHORT_BURST_MULT, 0.9)
            if (countOf(PerkId.THREE_CHAIN_MULT) > 0 && chain.size >= 3) addStackBonus(PerkId.THREE_CHAIN_MULT, 0.6)
            if (countOf(PerkId.LONG_CHAIN_PRO) > 0 && chain.size >= 4) addStackBonus(PerkId.LONG_CHAIN_PRO, 1.4)
            if (countOf(PerkId.KING_CHAIN_MULT) > 0 && chain.any { it.rank == 13 }) addStackBonus(PerkId.KING_CHAIN_MULT, 0.8)
            if (countOf(PerkId.ACE_CHAIN_MULT) > 0 && chain.any { it.rank == 1 }) addStackBonus(PerkId.ACE_CHAIN_MULT, 0.8)
            if (countOf(PerkId.EVEN_CHAIN_MULT) > 0 && chain.count { it.rank % 2 == 0 } >= 2) addStackBonus(PerkId.EVEN_CHAIN_MULT, 0.5)
            if (countOf(PerkId.ODD_CHAIN_MULT) > 0 && chain.count { it.rank % 2 == 1 } >= 2) addStackBonus(PerkId.ODD_CHAIN_MULT, 0.5)

            val suitSet = chain.map { it.suit }.toSet()
            val suitCounts = chain.groupingBy { it.suit }.eachCount()
            val ranksSet = chain.map { it.rank }.toSet()
            if (countOf(PerkId.SUIT_MIX_MULT) > 0 && suitSet.size >= 3) addStackBonus(PerkId.SUIT_MIX_MULT, 0.9)
            if (countOf(PerkId.FLUSH_PAIR_MULT) > 0 && suitCounts.values.any { it >= 2 }) addStackBonus(PerkId.FLUSH_PAIR_MULT, 0.6)

            // 3. Stack-level & table-wide multiplicative bonus perks
            if (countOf(PerkId.BIG_TABLE) > 0 && chainCount >= 2) multStackBonus(PerkId.BIG_TABLE, 1.4)
            if (countOf(PerkId.TRIPLE_TABLE) > 0 && chainCount >= 3) multStackBonus(PerkId.TRIPLE_TABLE, 1.65)
            if (countOf(PerkId.CLUTCH_X) > 0 && state.handsLeft == 1) multStackBonus(PerkId.CLUTCH_X, 1.8)
            if (countOf(PerkId.BOSS_POWER_X) > 0 && state.activeChallenges.isNotEmpty()) multStackBonus(PerkId.BOSS_POWER_X, 1.6)
            if (countOf(PerkId.UNDERDOG_X) > 0 && state.currentScore < state.targetScore * 0.5) multStackBonus(PerkId.UNDERDOG_X, 1.4)
            if (countOf(PerkId.OVERKILL_X) > 0 && state.items.count { it.value > 0 } >= 3) multStackBonus(PerkId.OVERKILL_X, 1.3)

            if (countOf(PerkId.FIVE_CHAIN_X) > 0 && chain.size >= 5) multStackBonus(PerkId.FIVE_CHAIN_X, 1.45)
            if (countOf(PerkId.ULTRA_CHAIN) > 0 && chain.size >= 6) multStackBonus(PerkId.ULTRA_CHAIN, 1.8)
            if (countOf(PerkId.SEVEN_CHAIN_X) > 0 && chain.size >= 7) multStackBonus(PerkId.SEVEN_CHAIN_X, 2.1)
            if (countOf(PerkId.EIGHT_CHAIN) > 0 && chain.size >= 8) multStackBonus(PerkId.EIGHT_CHAIN, 2.4)
            if (countOf(PerkId.NINE_CHAIN_X) > 0 && chain.size >= 9) multStackBonus(PerkId.NINE_CHAIN_X, 2.8)
            if (countOf(PerkId.KING_MULT) > 0 && chain.any { it.rank == 13 }) multStackBonus(PerkId.KING_MULT, 1.25)
            if (countOf(PerkId.ACE_MULT) > 0 && (chain.any { it.rank == 1 } || countOf(PerkId.VIRTUAL_ACE) > 0)) multStackBonus(PerkId.ACE_MULT, 1.3)
            if (countOf(PerkId.SEVEN_CROWN) > 0 && (chain.any { it.rank == 7 } || virtualSevenCopies > 0)) multStackBonus(PerkId.SEVEN_CROWN, 1.35)
            if (countOf(PerkId.FOUR_SUITS_X) > 0 && suitSet.size >= 4) multStackBonus(PerkId.FOUR_SUITS_X, 2.0)
            if (countOf(PerkId.HEART_X) > 0 && (suitCounts[Suit.HEARTS] ?: 0) >= 2) multStackBonus(PerkId.HEART_X, 1.35)
            if (countOf(PerkId.SPADE_X) > 0 && (suitCounts[Suit.SPADES] ?: 0) >= 2) multStackBonus(PerkId.SPADE_X, 1.35)
            if (countOf(PerkId.DIAMOND_X) > 0 && (suitCounts[Suit.DIAMONDS] ?: 0) >= 2) multStackBonus(PerkId.DIAMOND_X, 1.35)
            if (countOf(PerkId.CLUB_X) > 0 && (suitCounts[Suit.CLUBS] ?: 0) >= 2) multStackBonus(PerkId.CLUB_X, 1.35)
            if (countOf(PerkId.ROYAL_FAMILY_X) > 0 && 11 in ranksSet && 12 in ranksSet && 13 in ranksSet) multStackBonus(PerkId.ROYAL_FAMILY_X, 2.2)
            if (countOf(PerkId.NO_RED_BONUS) > 0 && chain.all { !it.isRed }) multStackBonus(PerkId.NO_RED_BONUS, 1.5)
            if (countOf(PerkId.NO_BLACK_BONUS) > 0 && chain.all { it.isRed }) multStackBonus(PerkId.NO_BLACK_BONUS, 1.5)
            if (countOf(PerkId.RAINBOW_MULT) > 0 && chain.size >= 3) {
                val rhythmMatched = if (state.hasChallenge(KingChallenge.SAME_COLOR_OATH)) {
                    (0 until chain.lastIndex).all { chain[it].isRed == chain[it + 1].isRed }
                } else {
                    (0 until chain.lastIndex).all { chain[it].isRed != chain[it + 1].isRed }
                }
                if (rhythmMatched) multStackBonus(PerkId.RAINBOW_MULT, 1.35)
            }

            // Stack/Stage scaling multipliers (rank-growth perks grow per card, multiply once per copy per stack)
            for (growthPerk in stackRankGrowthPerks) {
                val cur = simGrowth[growthPerk] ?: growthPerkSpec(growthPerk)?.first ?: 1.0
                repeat(countOf(growthPerk)) {
                    stackBonus = safeMult(stackBonus, cur)
                    trace.add(
                        ScoreTraceEvent.PerkEffect(
                            perk = growthPerk,
                            label = "×${formatMult(cur)}",
                            kind = TraceKind.GROWTH,
                            multBonus = cur
                        )
                    )
                }
            }
            val comboGrowerCopies = countOf(PerkId.COMBO_GROWER)
            val comboSpec = growthPerkSpec(PerkId.COMBO_GROWER)
            if (comboGrowerCopies > 0 && chain.size >= 4 && comboSpec != null) {
                val spec = comboSpec
                val cur = simGrowth[PerkId.COMBO_GROWER] ?: spec.first
                val nextVal = cur + spec.second
                repeat(comboGrowerCopies) { copyIdx ->
                    stackBonus = safeMult(stackBonus, cur)
                    val label = if (copyIdx == 0) "×${formatMult(cur)} → ×${formatMult(nextVal)}" else "×${formatMult(cur)}"
                    trace.add(ScoreTraceEvent.PerkEffect(PerkId.COMBO_GROWER, label, TraceKind.GROWTH, multBonus = cur))
                }
                simGrowth[PerkId.COMBO_GROWER] = nextVal
                triggered.add(PerkId.COMBO_GROWER)
            }
            if (countOf(PerkId.BOSS_SLAYER) > 0) {
                val cur = simGrowth[PerkId.BOSS_SLAYER] ?: growthPerkSpec(PerkId.BOSS_SLAYER)?.first ?: 1.0
                multStackBonus(PerkId.BOSS_SLAYER, cur)
            }
            if (countOf(PerkId.STAGE_GROWER) > 0) {
                val cur = simGrowth[PerkId.STAGE_GROWER] ?: growthPerkSpec(PerkId.STAGE_GROWER)?.first ?: 1.0
                multStackBonus(PerkId.STAGE_GROWER, cur)
            }

            val c4Gold = countOf(PerkId.CHAIN4_GOLD)
            if (c4Gold > 0 && chain.size >= 4) {
                bonusCoins += c4Gold; triggered.add(PerkId.CHAIN4_GOLD)
                trace.add(ScoreTraceEvent.PerkEffect(PerkId.CHAIN4_GOLD, "+$c4Gold 金币", TraceKind.GOLD))
            }
            val c6Gold = countOf(PerkId.CHAIN6_GOLD)
            if (c6Gold > 0 && chain.size >= 6) {
                bonusCoins += 3 * c6Gold; triggered.add(PerkId.CHAIN6_GOLD)
                trace.add(ScoreTraceEvent.PerkEffect(PerkId.CHAIN6_GOLD, "+${3 * c6Gold} 金币", TraceKind.GOLD))
            }

            // solitaire(ish) Solitaire 13+ Chain Bonus (×1.5 independent multiplier per full 13-card stack)
            if (chain.size >= 13) {
                stackBonus = safeMult(stackBonus, 1.5)
                trace.add(ScoreTraceEvent.CardTotemEffect(anchorId, "完整接龙 1.5x", TraceKind.MULT_BONUS, multBonus = 1.5))
            }

            val stackScore = floor(safeMult(stackPoints, stackBonus)).coerceAtLeast(0.0)
            stacks.add(StackScoreBreakdown(colIdx, chain.size, stackPoints, stackBonus, stackScore))
            trace.add(ScoreTraceEvent.StackFinish(colIdx, anchorId, stackPoints, stackBonus, stackScore))

            totalPointsAll = safeAdd(totalPointsAll, stackPoints)
            totalScoreAll = safeAdd(totalScoreAll, stackScore)
            maxStackBonus = maxOf(maxStackBonus, stackBonus)
        }

        val solitaireCount = stacks.count { it.chainLength >= 13 }
        if (solitaireCount >= 2) {
            val multiSolCoins = solitaireCount * 2
            bonusCoins += multiSolCoins
            val solAnchorId = indexedChains.lastOrNull()?.second?.lastOrNull()?.id ?: -1
            if (solAnchorId >= 0) {
                trace.add(ScoreTraceEvent.CardTotemEffect(solAnchorId, "${solitaireCount}条完整接龙 +$multiSolCoins 金币", TraceKind.GOLD))
            }
        }

        // Perfect Board Bonus: every card on the tableau (no loose or face-down cards) is matched in a scoring chain (>= 8 cards)
        val totalCardsOnBoard = state.tableau.sumOf { it.size }
        val totalScoredCards = indexedChains.sumOf { it.second.size }
        val isPerfectBoard = totalScoredCards >= 8 && totalScoredCards == totalCardsOnBoard
        if (isPerfectBoard) {
            totalScoreAll = safeMult(totalScoreAll, 1.25)
            bonusCoins += 3
            val perfectAnchorId = indexedChains.lastOrNull()?.second?.lastOrNull()?.id ?: -1
            if (perfectAnchorId >= 0) {
                trace.add(ScoreTraceEvent.CardTotemEffect(perfectAnchorId, "全盘完美 1.25x +3金", TraceKind.MULT_BONUS, multBonus = 1.25))
            }
        }
        val virtualCardsScored = indexedChains.sumOf { (_, ch) -> ch.count { it.isVirtual } }

        val diaGoldC = countOf(PerkId.DIAMOND_SHINE)
        if (diaGoldC > 0 && diamondCount >= 3) {
            val diaCoins = (diamondCount / 3) * diaGoldC
            bonusCoins += diaCoins
            triggered.add(PerkId.DIAMOND_SHINE)
            trace.add(ScoreTraceEvent.PerkEffect(PerkId.DIAMOND_SHINE, "+$diaCoins 金币", TraceKind.GOLD))
        }
        val heartGoldC = countOf(PerkId.HEART_GOLD)
        if (heartGoldC > 0 && heartCount >= 2) {
            val heartCoins = (heartCount / 2) * heartGoldC
            bonusCoins += heartCoins
            triggered.add(PerkId.HEART_GOLD)
            trace.add(ScoreTraceEvent.PerkEffect(PerkId.HEART_GOLD, "+$heartCoins 金币", TraceKind.GOLD))
        }
        val spadeGoldC = countOf(PerkId.SPADE_GOLD)
        if (spadeGoldC > 0 && spadeCount >= 2) {
            val spadeCoins = (spadeCount / 2) * spadeGoldC
            bonusCoins += spadeCoins
            triggered.add(PerkId.SPADE_GOLD)
            trace.add(ScoreTraceEvent.PerkEffect(PerkId.SPADE_GOLD, "+$spadeCoins 金币", TraceKind.GOLD))
        }

        val orderedTriggered = activeRegularPerks(state).filter { it in triggered }
        val effectiveBonus = when {
            stacks.size == 1 && !isPerfectBoard -> stacks.first().stackBonus
            totalPointsAll > 0.0 -> (totalScoreAll / totalPointsAll).coerceAtLeast(1.0)
            else -> 1.0
        }

        return ScoreBreakdown(
            totalScore = floor(totalScoreAll).coerceAtLeast(0.0),
            chainCount = chainsCount(stacks),
            maxChainLength = maxLen,
            baseChips = totalPointsAll,
            bonusMult = effectiveBonus,
            bonusCoins = bonusCoins,
            triggeredPerks = orderedTriggered,
            stacks = stacks,
            maxStackBonus = maxStackBonus,
            updatedGrowthMults = simGrowth.toMap(),
            solitaireCount = solitaireCount,
            isPerfectBoard = isPerfectBoard,
            virtualCardsScored = virtualCardsScored
        ) to trace
    }

    private fun chainsCount(stacks: List<StackScoreBreakdown>): Int = stacks.size

    fun submitScoreHand(
        state: RunState,
        meta: MetaProgress,
        random: Random? = null
    ): Triple<RunState, ScoreBreakdown, MetaProgress> {
        if (state.phase != Phase.PLAYING) {
            return Triple(state, calculateScorePreview(state), meta)
        }
        val (seededRng, nextCounter) = nextRunRandom(state, 203)
        val rng = random ?: seededRng
        val preview = calculateScorePreview(state)
        val chains = extractScoringChains(state)
        val genItems = state.items.toMutableMap()
        val nextRankBonus = state.rankBonusChips.toMutableMap()
        var genStock = state.stock
        var genMasterDeck = state.masterDeck
        val maxExistingId = (state.tableau.flatten() + state.stock + state.waste + state.holdCards + state.masterDeck).maxOfOrNull { it.id } ?: 499
        var genNextId = maxOf(state.nextCardId, maxExistingId + 1)
        var luckyCoins = 0
        var refresherCount = 0
        val shiftedCardIds = mutableSetOf<Int>()
        chains.forEach { ch ->
            ch.forEachIndexed { idx, card ->
                when (card.totem) {
                    Totem.MAGIC -> if (rng.nextFloat() < 0.30f) {
                        val rItem = PowerItemType.entries[rng.nextInt(PowerItemType.entries.size)]
                        genItems[rItem] = (genItems[rItem] ?: 0) + 1
                    }
                    Totem.CLONE -> if (idx == ch.lastIndex) {
                        val cloned = card.copy(id = genNextId++, faceUp = false, totem = null, isVirtual = card.isVirtual)
                        genStock = genStock + cloned
                        if (genMasterDeck.isNotEmpty() && !cloned.isVirtual) {
                            genMasterDeck = genMasterDeck + cloned
                        }
                    }
                    Totem.LUCKY -> if (rng.nextFloat() < 0.35f) {
                        luckyCoins += 3
                        nextRankBonus[card.rank] = (nextRankBonus[card.rank] ?: 0) + 4
                    }
                    Totem.REFRESHER -> refresherCount++
                    else -> Unit
                }
                if (card.coating == CardCoating.SHIFTER && !card.isVirtual) {
                    shiftedCardIds.add(card.id)
                    val shifted = card.copy(rank = if (card.rank >= 13) 1 else card.rank + 1)
                    genMasterDeck = syncCardInMasterDeck(genMasterDeck, shifted)
                }
            }
        }
        val nextReshufflesUsed = (state.reshufflesUsedThisStage - refresherCount).coerceAtLeast(0)
        val activePerksNow = activeRegularPerks(state)
        val growthSpurtCount = activePerksNow.count { it == PerkId.GROWTH_SPURT }
        if (growthSpurtCount > 0 && chains.isNotEmpty()) {
            val anchorCard = chains.maxByOrNull { it.size }?.lastOrNull()
            if (anchorCard != null) {
                repeat(growthSpurtCount) {
                    val exactCopy = anchorCard.copy(id = genNextId++, faceUp = false, isVirtual = anchorCard.isVirtual)
                    genStock = genStock + exactCopy
                    if (genMasterDeck.isNotEmpty() && !exactCopy.isVirtual) {
                        genMasterDeck = genMasterDeck + exactCopy
                    }
                }
            }
        }
        val nextGrowthMults = preview.updatedGrowthMults.toMutableMap()
        val newScore = safeAdd(state.currentScore, preview.totalScore)
        val remainingHands = (state.handsLeft - 1).coerceAtLeast(0)
        val unlockedCol = -1
        val nextBestBonus = maxOf(state.bestStackBonus, preview.maxStackBonus)
        val updatedMetaBest = meta.copy(
            bestStage = maxOf(meta.bestStage, state.stage),
            bestSingleScore = maxOf(meta.bestSingleScore, preview.totalScore),
            bestChainLength = maxOf(meta.bestChainLength, preview.maxChainLength),
            discoveredPerks = meta.discoveredPerks + state.allPerks,
            dailyBestScore = if (state.isDaily) maxOf(meta.dailyBestScore, newScore) else meta.dailyBestScore,
            dailyBestStage = if (state.isDaily) maxOf(meta.dailyBestStage, state.stage) else meta.dailyBestStage
        )

        if (newScore >= state.targetScore) {
            val thriftCoins = activePerksNow.count { it == PerkId.THRIFT_BONUS } * remainingHands * 4
            val interestCoins = activePerksNow.count { it == PerkId.RICH_INTEREST } * (state.coins / 10) * 2
            val ultimatumBonus =
                (if (state.hasChallenge(KingChallenge.HIGH_ULTIMATUM)) 8 else 0) +
                (if (state.hasChallenge(KingChallenge.MISER_TAX)) 6 else 0)
            val paydayCoins = activePerksNow.count { it == PerkId.STAGE_PAYDAY } * 5
            val crownStipendCoins = state.crownBlessings.count { it == CrownBlessing.ROYAL_STIPEND } * 4
            val bossBounty = if (state.activeChallenges.isNotEmpty()) activePerksNow.count { it == PerkId.BOSS_BOUNTY } * 10 else 0
            if (state.activeChallenges.isNotEmpty() && PerkId.BOSS_SLAYER in activePerksNow) {
                growthPerkSpec(PerkId.BOSS_SLAYER)?.let { spec ->
                    nextGrowthMults[PerkId.BOSS_SLAYER] = (nextGrowthMults[PerkId.BOSS_SLAYER] ?: spec.first) + spec.second
                }
            }
            if (PerkId.STAGE_GROWER in activePerksNow) {
                growthPerkSpec(PerkId.STAGE_GROWER)?.let { spec ->
                    nextGrowthMults[PerkId.STAGE_GROWER] = (nextGrowthMults[PerkId.STAGE_GROWER] ?: spec.first) + spec.second
                }
            }
            val baseClearCoins = 4
            val bossClearCoins = (if (state.activeChallenges.isNotEmpty()) 6 else 0) + bossBounty
            val extraBonusCoins = preview.bonusCoins + ultimatumBonus + paydayCoins + crownStipendCoins + luckyCoins
            val stageRewardCoins = baseClearCoins + bossClearCoins + thriftCoins + interestCoins + extraBonusCoins
            val metaGain = 3 + state.stage + (if (state.activeChallenges.isNotEmpty()) 5 else 0)
            val stageReward = StageRewardBreakdown(
                stage = state.stage,
                stageScore = newScore,
                targetScore = state.targetScore,
                baseCoins = baseClearCoins,
                bossCoins = bossClearCoins,
                thriftCoins = thriftCoins,
                interestCoins = interestCoins,
                bonusCoins = extraBonusCoins,
                totalCoins = stageRewardCoins,
                metaGain = metaGain,
                isBoss = state.activeChallenges.isNotEmpty()
            )
            val carriedLocked = state.shopOffers.filter { it.locked && !it.purchased }
            val shopOffers = generateShopOffers(state.allPerks, rng, preserved = carriedLocked, maxDropCells = state.maxDropCells, maxHoldSlots = state.maxHoldSlots)
            val pointCardOffer = generatePointCardOffer(state.stage, rng, state.allPerks)
            val startFullHandCopies = state.allPerks.count { it == PerkId.START_FULL_HAND }
            repeat(startFullHandCopies) {
                val randomItem = PowerItemType.entries[rng.nextInt(PowerItemType.entries.size)]
                genItems[randomItem] = (genItems[randomItem] ?: 0) + 1
            }
            val nextItems = genItems
            val crownRerollDiscount = state.crownBlessings.count { it == CrownBlessing.THRIFT_SHOP }
            val nextRerollCost = (3 - meta.starterRerollDiscount - crownRerollDiscount - if (PerkId.CHEAP_REROLL in state.allPerks) 1 else 0).coerceAtLeast(1)
            val nextPendingBlessings = if (state.activeChallenges.isNotEmpty()) {
                val baseRerollBeforeCheap = BASE_SHOP_REROLL_COST - meta.starterRerollDiscount - crownRerollDiscount
                CrownBlessing.entries
                    .filter { b ->
                        (b != CrownBlessing.EXTRA_HOLD || state.maxHoldSlots < 3) &&
                            (b != CrownBlessing.EXTRA_DROP || state.maxDropCells < 3) &&
                            (b != CrownBlessing.THRIFT_SHOP || baseRerollBeforeCheap > 1)
                    }
                    .shuffled(rng)
                    .take(3)
            } else {
                emptyList()
            }
            val next = state.copy(
                currentScore = newScore,
                handsLeft = remainingHands,
                coins = state.coins + stageRewardCoins,
                totalCoinsEarned = state.totalCoinsEarned + stageRewardCoins,
                totalInterestEarned = state.totalInterestEarned + interestCoins,
                items = nextItems,
                rankBonusChips = nextRankBonus,
                perkGrowthMults = nextGrowthMults,
                masterDeck = genMasterDeck,
                nextCardId = genNextId,
                lockedColumnIndex = unlockedCol,
                phase = Phase.SHOP,
                shopOffers = shopOffers,
                pointCardOffer = pointCardOffer,
                duplicatorUsedThisShop = false,
                virtualCardsScoredTotal = state.virtualCardsScoredTotal + preview.virtualCardsScored,
                maxSolitairesInHand = maxOf(state.maxSolitairesInHand, preview.solitaireCount),
                perfectBoardsCount = state.perfectBoardsCount + if (preview.isPerfectBoard) 1 else 0,
                rerollCost = nextRerollCost,
                lastEarnedMeta = metaGain,
                bestSingleHandScore = maxOf(state.bestSingleHandScore, preview.totalScore),
                bestChainLength = maxOf(state.bestChainLength, preview.maxChainLength),
                bestStackBonus = nextBestBonus,
                bossesDefeated = state.bossesDefeated + if (state.activeChallenges.isNotEmpty()) 1 else 0,
                lastStageReward = stageReward,
                honorCleared18 = state.honorCleared18 || (!state.isEndless && state.stage == HONOR_CLEAR_STAGE),
                pendingCrownBlessings = nextPendingBlessings,
                rngCounter = nextCounter
            )
            val (rewardedMeta, _) = applyAchievementRewards(next, updatedMetaBest.copy(metaCoins = updatedMetaBest.metaCoins + metaGain))
            val finalMeta = if (state.isDaily && state.stage >= 3) {
                updateDailyStreak(rewardedMeta, state.dailySeedKey.ifBlank { todaySeedKey() }, newScore, state.stage)
            } else {
                rewardedMeta
            }
            val resolvedPreview = if (luckyCoins > 0) preview.copy(bonusCoins = preview.bonusCoins + luckyCoins) else preview
            return Triple(next, resolvedPreview, finalMeta)
        }

        // Turn refresh: clear all scored stacks to waste (preventing repeat-scoring the same cards),
        // flip newly exposed face-down cards or draw fresh replacements, and keep unstacked loose cards.
        val workingStock = genStock.toMutableList()
        val workingWaste = state.waste.toMutableList()
        var looseVirtualDiscarded = 0
        fun drawReplacementCard(): Card? {
            if (workingStock.isEmpty() && workingWaste.isNotEmpty()) {
                workingStock.addAll(workingWaste.reversed().map { it.copy(faceUp = false) })
                workingWaste.clear()
            }
            return if (workingStock.isNotEmpty()) workingStock.removeAt(workingStock.lastIndex).copy(faceUp = true) else null
        }
        val minLen = if (state.hasChallenge(KingChallenge.SHORT_CHAIN_TAX)) 4 else 2
        val nextTableau = state.tableau.mapIndexed { colIdx, col ->
            if (colIdx == state.lockedColumnIndex) return@mapIndexed col
            if (col.isEmpty()) {
                val fresh = drawReplacementCard()
                return@mapIndexed if (fresh != null) listOf(fresh) else emptyList()
            }
            if (!col.last().faceUp) {
                val updated = col.toMutableList()
                updated[updated.lastIndex] = updated.last().copy(faceUp = true)
                return@mapIndexed updated
            }
            var start = col.lastIndex
            while (start > 0 && col[start - 1].faceUp && canStackOn(col[start], col[start - 1], state.allPerks, state.activeChallenges)) {
                start--
            }
            val len = col.size - start
            if (len >= minLen) {
                // Clear scored stack into waste (virtual cards vanish cleanly), then flip exposed card or refill empty column
                val scored = col.subList(start, col.size)
                looseVirtualDiscarded += scored.count { it.isVirtual }
                workingWaste.addAll(scored.filterNot { it.isVirtual }.map { c ->
                    val nextRank = if (c.id in shiftedCardIds) (if (c.rank >= 13) 1 else c.rank + 1) else c.rank
                    c.copy(rank = nextRank, faceUp = true)
                })
                val left = col.subList(0, start).toMutableList()
                if (left.isNotEmpty()) {
                    if (!left.last().faceUp) {
                        left[left.lastIndex] = left.last().copy(faceUp = true)
                    }
                } else {
                    val fresh = drawReplacementCard()
                    if (fresh != null) left.add(fresh)
                }
                left
            } else {
                // Keep unstacked loose card(s) on board for the next turn
                col
            }
        }

        if (remainingHands <= 0) {
            val consolationMeta = (state.stage * 2).coerceAtLeast(1)
            val handCoins = preview.bonusCoins + luckyCoins
            val gameOverState = state.copy(
                currentScore = newScore,
                handsLeft = 0,
                coins = state.coins + handCoins,
                totalCoinsEarned = state.totalCoinsEarned + handCoins,
                items = genItems,
                rankBonusChips = nextRankBonus,
                stock = workingStock,
                waste = workingWaste,
                masterDeck = genMasterDeck,
                nextCardId = genNextId,
                tableau = nextTableau,
                perkGrowthMults = nextGrowthMults,
                lockedColumnIndex = unlockedCol,
                phase = Phase.GAME_OVER,
                lastEarnedMeta = consolationMeta,
                bestSingleHandScore = maxOf(state.bestSingleHandScore, preview.totalScore),
                bestChainLength = maxOf(state.bestChainLength, preview.maxChainLength),
                bestStackBonus = nextBestBonus,
                virtualCardsScoredTotal = state.virtualCardsScoredTotal + preview.virtualCardsScored,
                virtualCardsDiscardedTotal = state.virtualCardsDiscardedTotal + looseVirtualDiscarded,
                maxSolitairesInHand = maxOf(state.maxSolitairesInHand, preview.solitaireCount),
                perfectBoardsCount = state.perfectBoardsCount + if (preview.isPerfectBoard) 1 else 0,
                rngCounter = nextCounter
            )
            val withHistory = recordRunHistory(gameOverState, updatedMetaBest.copy(metaCoins = updatedMetaBest.metaCoins + consolationMeta))
            val (finalMeta, _) = applyAchievementRewards(gameOverState, withHistory)
            val resolvedPreview = if (luckyCoins > 0) preview.copy(bonusCoins = preview.bonusCoins + luckyCoins) else preview
            return Triple(gameOverState, resolvedPreview, finalMeta)
        }

        var stockLeft: List<Card> = workingStock
        var wasteLeft: List<Card> = workingWaste
        if (stockLeft.isEmpty() && wasteLeft.isNotEmpty() && PerkId.LUCKY_DRAW in state.allPerks) {
            stockLeft = wasteLeft.reversed().map { it.copy(faceUp = false) }
            wasteLeft = emptyList()
        }
        val refilledMutable = nextTableau.map { col ->
            if (col.isEmpty() && stockLeft.isNotEmpty()) {
                val top = stockLeft.last().copy(faceUp = true)
                stockLeft = stockLeft.dropLast(1)
                mutableListOf(top)
            } else col.toMutableList()
        }
        val virtualDealCopies = state.allPerks.count { it == PerkId.VIRTUAL_DEAL }
        val virtualDealRanks = (4..11).filter { !(state.hasChallenge(KingChallenge.NO_TENS) && it == 10) }
        repeat(virtualDealCopies * 2) { idx ->
            val colIdx = (idx + rng.nextInt(refilledMutable.size)) % refilledMutable.size
            refilledMutable[colIdx].add(
                Card(
                    id = genNextId++,
                    rank = virtualDealRanks[rng.nextInt(virtualDealRanks.size)],
                    suit = Suit.entries[rng.nextInt(Suit.entries.size)],
                    faceUp = true,
                    isVirtual = true
                )
            )
        }
        if (refresherCount > 0) {
            var flipsLeft = refresherCount
            for (col in refilledMutable) {
                if (flipsLeft <= 0) break
                val hiddenIdx = col.indexOfLast { !it.faceUp }
                if (hiddenIdx >= 0) {
                    col[hiddenIdx] = col[hiddenIdx].copy(faceUp = true)
                    flipsLeft--
                }
            }
        }
        val refilled = refilledMutable.map { it.toList() }

        val handCoins = preview.bonusCoins + luckyCoins
        return Triple(
            state.copy(
                currentScore = newScore,
                handsLeft = remainingHands,
                reshufflesUsedThisStage = nextReshufflesUsed,
                coins = state.coins + handCoins,
                totalCoinsEarned = state.totalCoinsEarned + handCoins,
                items = genItems,
                rankBonusChips = nextRankBonus,
                stock = stockLeft,
                masterDeck = genMasterDeck,
                nextCardId = genNextId,
                waste = wasteLeft,
                dropsUsedThisTurn = 0,
                tableau = refilled,
                virtualCardsScoredTotal = state.virtualCardsScoredTotal + preview.virtualCardsScored,
                virtualCardsDiscardedTotal = state.virtualCardsDiscardedTotal + looseVirtualDiscarded,
                maxSolitairesInHand = maxOf(state.maxSolitairesInHand, preview.solitaireCount),
                perfectBoardsCount = state.perfectBoardsCount + if (preview.isPerfectBoard) 1 else 0,
                perkGrowthMults = nextGrowthMults,
                lockedColumnIndex = unlockedCol,
                bestSingleHandScore = maxOf(state.bestSingleHandScore, preview.totalScore),
                bestChainLength = maxOf(state.bestChainLength, preview.maxChainLength),
                bestStackBonus = nextBestBonus,
                rngCounter = nextCounter
            ),
            if (luckyCoins > 0) preview.copy(bonusCoins = preview.bonusCoins + luckyCoins) else preview,
            updatedMetaBest
        )
    }

    fun generateShopOffers(
        ownedPerks: List<PerkId>,
        random: Random = Random.Default,
        preserved: List<ShopOffer> = emptyList(),
        maxDropCells: Int = 1,
        maxHoldSlots: Int = 0
    ): List<ShopOffer> {
        val discount = if (PerkId.SHOP_DISCOUNT in ownedPerks) 1 else 0
        val lockedKept = preserved.filter {
            it.locked && !it.purchased && (it.perk == null || it.perk !in ownedPerks)
        }.take(4)
        val result = lockedKept.toMutableList()
        val existingPerkIds = result.mapNotNull { it.perk }.toSet()
        val existingItems = result.mapNotNull { it.item }.toSet()

        val targetPerks = 2 - result.count { it.perk != null }
        if (targetPerks > 0) {
            val availablePerks = PerkId.entries
                .filter {
                    it !in ownedPerks &&
                        it !in existingPerkIds &&
                        (it != PerkId.EXTRA_DROP_CELL || maxDropCells < 3) &&
                        (it != PerkId.EXTRA_HOLD_CELL || maxHoldSlots < 3)
                }
                .shuffled(random)
            availablePerks.take(targetPerks).forEachIndexed { idx, p ->
                result.add(ShopOffer(id = "perk_${p.name}_${random.nextInt(10000)}_$idx", perk = p, cost = (p.cost - discount).coerceAtLeast(2)))
            }
        }
        val targetItems = (4 - result.size).coerceAtLeast(0)
        if (targetItems > 0) {
            val items = PowerItemType.entries.filter { it !in existingItems }.shuffled(random)
            items.take(targetItems).forEachIndexed { idx, item ->
                result.add(ShopOffer(id = "item_${item.name}_${random.nextInt(10000)}_$idx", item = item, cost = (item.cost - discount).coerceAtLeast(2)))
            }
        }
        return result.take(4)
    }

    /**
     * Escalating lock cost: 1st lock = 1 coin, 2nd lock = 2 coins, 3rd lock = 3 coins, etc.
     * Every lock-ON action deducts this coin cost immediately. Unlocking is free with no refund.
     */
    fun lockCostFor(state: RunState): Int {
        val currentLocked = state.shopOffers.count { it.locked && !it.purchased }
        return 1 + currentLocked
    }

    fun toggleLockOffer(state: RunState, offerId: String): RunState? {
        if (state.phase != Phase.SHOP) return null
        val idx = state.shopOffers.indexOfFirst { it.id == offerId }
        if (idx < 0) return null
        val offer = state.shopOffers[idx]
        if (offer.purchased) return null
        val nextOffers = state.shopOffers.toMutableList()
        return if (offer.locked) {
            // Unlocking is free (no coin refund)
            nextOffers[idx] = offer.copy(locked = false)
            state.copy(shopOffers = nextOffers)
        } else {
            val cost = lockCostFor(state)
            if (state.coins < cost) return null
            nextOffers[idx] = offer.copy(locked = true)
            state.copy(
                coins = state.coins - cost,
                shopOffers = nextOffers
            )
        }
    }

    const val PERK_DUPLICATOR_COST = 12

    enum class BoosterPackType(
        val title: String,
        val subtitle: String,
        val cost: Int,
        val skipRefund: Int
    ) {
        PERK_PACK("技能盲包", "翻开 3 张 · 任选 1 张", 6, 2),
        ITEM_PACK("道具盲包", "图腾/道具 · 3 选 1", 4, 1)
    }

    @Serializable
    data class BoosterChoice(
        val id: String,
        val perk: PerkId? = null,
        val item: PowerItemType? = null
    )

    fun boosterPackCostFor(state: RunState, packType: BoosterPackType): Int {
        val discount = if (PerkId.SHOP_DISCOUNT in state.allPerks) 1 else 0
        return (packType.cost - discount).coerceAtLeast(2)
    }

    fun perkDuplicatorCostFor(state: RunState): Int {
        val discount = if (PerkId.SHOP_DISCOUNT in state.allPerks) 1 else 0
        return (PERK_DUPLICATOR_COST - discount).coerceAtLeast(2)
    }

    fun openBoosterPack(
        state: RunState,
        packType: BoosterPackType,
        random: Random? = null
    ): Pair<RunState, List<BoosterChoice>>? {
        if (state.phase != Phase.SHOP || state.pendingPackChoices.isNotEmpty()) return null
        val effectiveCost = boosterPackCostFor(state, packType)
        if (state.coins < effectiveCost) return null
        val (seededRng, nextCounter) = nextRunRandom(state, 307)
        val rng = random ?: seededRng
        val choices: List<BoosterChoice> = when (packType) {
            BoosterPackType.PERK_PACK -> {
                val slotsFull = state.perks.size >= state.maxPerkSlots
                val pool = PerkId.entries
                    .filter {
                        it !in state.allPerks &&
                            (!slotsFull || isPowerCard(it)) &&
                            (it != PerkId.EXTRA_DROP_CELL || state.maxDropCells < 3) &&
                            (it != PerkId.EXTRA_HOLD_CELL || state.maxHoldSlots < 3)
                    }
                    .shuffled(rng)
                    .take(3)
                if (pool.isEmpty()) return null
                pool.mapIndexed { idx, perk -> BoosterChoice(id = "bp_perk_${idx}_${perk.name}", perk = perk) }
            }
            BoosterPackType.ITEM_PACK -> {
                val pool = PowerItemType.entries.shuffled(rng).take(3)
                pool.mapIndexed { idx, item -> BoosterChoice(id = "bp_item_${idx}_${item.name}", item = item) }
            }
        }
        return state.copy(
            coins = state.coins - effectiveCost,
            pendingPackType = packType,
            pendingPackChoices = choices,
            rngCounter = nextCounter
        ) to choices
    }

    fun claimBoosterChoice(state: RunState, choice: BoosterChoice): RunState? {
        if (state.phase != Phase.SHOP || (state.pendingPackChoices.isNotEmpty() && choice !in state.pendingPackChoices)) return null
        return when {
            choice.perk != null -> {
                if (choice.perk in state.allPerks) return null
                if (isPowerCard(choice.perk)) {
                    val extraHand = if (choice.perk == PerkId.EXTRA_HAND) 1 else 0
                    val extraSlot = if (choice.perk == PerkId.EXTRA_PERK_SLOT) 1 else 0
                    val nextDropCells = if (choice.perk == PerkId.EXTRA_DROP_CELL) (state.maxDropCells + 1).coerceAtMost(3) else state.maxDropCells
                    val nextHoldSlots = if (choice.perk == PerkId.EXTRA_HOLD_CELL) (state.maxHoldSlots + 1).coerceAtMost(3) else state.maxHoldSlots
                    val nextReroll = if (choice.perk == PerkId.CHEAP_REROLL) {
                        (state.rerollCost - 1).coerceAtLeast(1)
                    } else state.rerollCost
                    val discountedOffers = if (choice.perk == PerkId.SHOP_DISCOUNT) {
                        state.shopOffers.map { if (it.purchased) it else it.copy(cost = (it.cost - 1).coerceAtLeast(2)) }
                    } else state.shopOffers
                    val discountedPoint = if (choice.perk == PerkId.SHOP_DISCOUNT) {
                        state.pointCardOffer?.let { if (it.purchased) it else it.copy(cost = (it.cost - 1).coerceAtLeast(2)) }
                    } else state.pointCardOffer
                    state.copy(
                        cardsBought = state.cardsBought + 1,
                        powerCards = state.powerCards + choice.perk,
                        maxHands = state.maxHands + extraHand,
                        maxPerkSlots = state.maxPerkSlots + extraSlot,
                        maxDropCells = nextDropCells,
                        maxHoldSlots = nextHoldSlots,
                        rerollCost = nextReroll,
                        shopOffers = discountedOffers,
                        pointCardOffer = discountedPoint,
                        pendingPackType = null,
                        pendingPackChoices = emptyList()
                    )
                } else if (state.perks.size < state.maxPerkSlots) {
                    state.copy(
                        cardsBought = state.cardsBought + 1,
                        perks = state.perks + choice.perk,
                        pendingPackType = null,
                        pendingPackChoices = emptyList()
                    )
                } else {
                    null
                }
            }
            choice.item != null -> {
                val nextItems = state.items.toMutableMap()
                nextItems[choice.item] = (nextItems[choice.item] ?: 0) + 1
                state.copy(
                    cardsBought = state.cardsBought + 1,
                    items = nextItems,
                    pendingPackType = null,
                    pendingPackChoices = emptyList()
                )
            }
            else -> null
        }
    }

    fun skipBoosterPack(state: RunState, packType: BoosterPackType): RunState {
        if (state.phase != Phase.SHOP || state.pendingPackChoices.isEmpty()) return state
        return state.copy(
            coins = state.coins + packType.skipRefund,
            totalCoinsEarned = state.totalCoinsEarned + packType.skipRefund,
            pendingPackType = null,
            pendingPackChoices = emptyList()
        )
    }

    fun buyOffer(state: RunState, offerId: String): RunState? {
        if (state.phase != Phase.SHOP) return null
        val idx = state.shopOffers.indexOfFirst { it.id == offerId }
        if (idx < 0) return null
        val offer = state.shopOffers[idx]
        if (offer.purchased || state.coins < offer.cost) return null

        val nextOffers = state.shopOffers.toMutableList()
        nextOffers[idx] = offer.copy(purchased = true, locked = false)

        return if (offer.perk != null) {
            if (offer.perk in state.allPerks) return null
            val isPower = isPowerCard(offer.perk)
            if (!isPower && state.perks.size >= state.maxPerkSlots) return null
            val extraHand = if (offer.perk == PerkId.EXTRA_HAND) 1 else 0
            val extraSlot = if (offer.perk == PerkId.EXTRA_PERK_SLOT) 1 else 0
            val nextDropCells = if (offer.perk == PerkId.EXTRA_DROP_CELL) (state.maxDropCells + 1).coerceAtMost(3) else state.maxDropCells
            val nextHoldSlots = if (offer.perk == PerkId.EXTRA_HOLD_CELL) (state.maxHoldSlots + 1).coerceAtMost(3) else state.maxHoldSlots
            val nextReroll = if (offer.perk == PerkId.CHEAP_REROLL) {
                (state.rerollCost - 1).coerceAtLeast(1)
            } else state.rerollCost
            val discountedOffers = if (offer.perk == PerkId.SHOP_DISCOUNT) {
                nextOffers.map { if (it.purchased) it else it.copy(cost = (it.cost - 1).coerceAtLeast(2)) }
            } else nextOffers
            val discountedPoint = if (offer.perk == PerkId.SHOP_DISCOUNT) {
                state.pointCardOffer?.let { if (it.purchased) it else it.copy(cost = (it.cost - 1).coerceAtLeast(2)) }
            } else state.pointCardOffer
            state.copy(
                coins = state.coins - offer.cost,
                cardsBought = state.cardsBought + 1,
                perks = if (isPower) state.perks else state.perks + offer.perk,
                powerCards = if (isPower) state.powerCards + offer.perk else state.powerCards,
                maxHands = state.maxHands + extraHand,
                maxPerkSlots = state.maxPerkSlots + extraSlot,
                maxDropCells = nextDropCells,
                maxHoldSlots = nextHoldSlots,
                rerollCost = nextReroll,
                shopOffers = discountedOffers,
                pointCardOffer = discountedPoint
            )
        } else if (offer.item != null) {
            val nextItems = state.items.toMutableMap()
            nextItems[offer.item] = (nextItems[offer.item] ?: 0) + 1
            state.copy(
                coins = state.coins - offer.cost,
                cardsBought = state.cardsBought + 1,
                items = nextItems,
                shopOffers = nextOffers
            )
        } else null
    }

    fun totemForItem(item: PowerItemType?): Totem? = when (item) {
        PowerItemType.TOTEM_GOLD -> Totem.GOLD
        PowerItemType.TOTEM_GLASS -> Totem.GLASS
        PowerItemType.TOTEM_ECHO -> Totem.ECHO
        PowerItemType.TOTEM_IRON -> Totem.IRON
        PowerItemType.TOTEM_MAGIC -> Totem.MAGIC
        PowerItemType.TOTEM_CLONE -> Totem.CLONE
        PowerItemType.TOTEM_LUCKY -> Totem.LUCKY
        PowerItemType.TOTEM_REFRESHER -> Totem.REFRESHER
        PowerItemType.TOTEM_MYSTERY -> Totem.MYSTERY
        else -> null
    }

    fun coatingForItem(item: PowerItemType?): CardCoating? = when (item) {
        PowerItemType.COATING_FOIL -> CardCoating.FOIL
        PowerItemType.COATING_HOLO -> CardCoating.HOLO
        PowerItemType.COATING_ELECTRIC -> CardCoating.ELECTRIC
        PowerItemType.COATING_SHIFTER -> CardCoating.SHIFTER
        else -> null
    }

    fun isDirectDeckAttachItem(item: PowerItemType?): Boolean =
        totemForItem(item) != null || coatingForItem(item) != null

    /**
     * Live single-card base point display for the solitaire(ish)-style Deck Cards view:
     * base rank points + permanent rank forge bonus + totem/coating flat bonuses.
     */
    fun cardDisplayPoints(state: RunState, card: Card): Int {
        var pts = card.baseChipValue
        pts += (state.rankBonusChips[card.rank] ?: 0).toDouble()
        when (card.totem) {
            Totem.GOLD -> pts += 10.0
            Totem.IRON -> pts += 20.0
            Totem.MAGIC -> pts += 8.0
            Totem.CLONE -> pts += 10.0
            Totem.LUCKY -> pts += 6.0
            Totem.REFRESHER -> pts += 6.0
            else -> Unit
        }
        if (card.coating == CardCoating.FOIL) {
            pts += 15.0
        }
        return pts.roundToLong().toInt().coerceAtLeast(1)
    }

    /**
     * solitaire(ish)-style shop Totem / Coating direct attachment:
     * Purchases the shop offer and permanently stamps the Totem or Coating directly onto
     * the chosen card in masterDeck (mirroring to any active zone holding that card id).
     */
    fun buyOfferAndAttachToDeckCard(state: RunState, offerId: String, targetCardId: Int): RunState? {
        if (state.phase != Phase.SHOP) return null
        val idx = state.shopOffers.indexOfFirst { it.id == offerId }
        if (idx < 0) return null
        val offer = state.shopOffers[idx]
        if (offer.purchased || state.coins < offer.cost) return null
        val item = offer.item ?: return null
        val totem = totemForItem(item)
        val coating = coatingForItem(item)
        if (totem == null && coating == null) return null

        val targetCard = state.masterDeck.firstOrNull { it.id == targetCardId }
            ?: state.stock.firstOrNull { it.id == targetCardId }
            ?: state.waste.firstOrNull { it.id == targetCardId }
            ?: state.holdCards.firstOrNull { it.id == targetCardId }
            ?: state.tableau.asSequence().flatten().firstOrNull { it.id == targetCardId }
            ?: return null
        if (totem != null && targetCard.totem == totem) return null
        if (coating != null && targetCard.coating == coating) return null

        fun stamp(c: Card): Card = if (c.id == targetCardId) {
            c.copy(
                totem = totem ?: c.totem,
                coating = coating ?: c.coating
            )
        } else c

        val nextOffers = state.shopOffers.toMutableList()
        nextOffers[idx] = offer.copy(purchased = true, locked = false)

        return state.copy(
            coins = state.coins - offer.cost,
            cardsBought = state.cardsBought + 1,
            shopOffers = nextOffers,
            masterDeck = state.masterDeck.map(::stamp),
            stock = state.stock.map(::stamp),
            waste = state.waste.map(::stamp),
            holdCards = state.holdCards.map(::stamp),
            tableau = state.tableau.map { col -> col.map(::stamp) }
        )
    }

    fun rerollShop(state: RunState, random: Random? = null): RunState? {
        if (state.phase != Phase.SHOP || state.coins < state.rerollCost) return null
        val (seededRng, nextCounter) = nextRunRandom(state, 409)
        val rng = random ?: seededRng
        val step = if (PerkId.CHEAP_REROLL in state.allPerks) 1 else 2
        val kept = state.shopOffers.filter { it.locked && !it.purchased }
        return state.copy(
            coins = state.coins - state.rerollCost,
            rerollCost = state.rerollCost + step,
            shopOffers = generateShopOffers(state.allPerks, rng, preserved = kept, maxDropCells = state.maxDropCells, maxHoldSlots = state.maxHoldSlots),
            pointCardOffer = generatePointCardOffer(state.stage, rng, state.allPerks),
            rngCounter = nextCounter
        )
    }

    /**
     * solitaire(ish) Point Card slot: permanent rank base-point or multiplier upgrade in shop.
     */
    fun generatePointCardOffer(
        stage: Int,
        random: Random = Random.Default,
        ownedPerks: List<PerkId> = emptyList()
    ): PointCardOffer {
        val discount = if (PerkId.SHOP_DISCOUNT in ownedPerks) 1 else 0
        val pool = listOf(
            PointCardOffer("pt_seven_$stage", "七星点数卡", "本局所有 7 底分永久 +8", listOf(7), bonusPoints = 8, bonusMult = 0.0, cost = (5 - discount).coerceAtLeast(2)),
            PointCardOffer("pt_royal_$stage", "皇家铸造卡", "本局所有 J/Q/K 底分永久 +6", listOf(11, 12, 13), bonusPoints = 6, bonusMult = 0.0, cost = (6 - discount).coerceAtLeast(2)),
            PointCardOffer("pt_ace_$stage", "王牌倍增卡", "本局所有 A 底分永久 +4、计分倍率 +0.18x", listOf(1), bonusPoints = 4, bonusMult = 0.18, cost = (6 - discount).coerceAtLeast(2)),
            PointCardOffer("pt_even_$stage", "偶数精研卡", "本局所有偶数牌（2/4/6/8/10）底分永久 +4", listOf(2, 4, 6, 8, 10), bonusPoints = 4, bonusMult = 0.0, cost = (5 - discount).coerceAtLeast(2)),
            PointCardOffer("pt_odd_$stage", "奇数精研卡", "本局所有奇数牌（3/5/7/9）底分永久 +5", listOf(3, 5, 7, 9), bonusPoints = 5, bonusMult = 0.0, cost = (5 - discount).coerceAtLeast(2)),
            PointCardOffer("pt_mid_$stage", "中坚强化卡", "本局所有 6/7/8 底分永久 +6、倍率 +0.08x", listOf(6, 7, 8), bonusPoints = 6, bonusMult = 0.08, cost = (6 - discount).coerceAtLeast(2))
        )
        return pool[random.nextInt(pool.size)]
    }

    fun buyPointCardOffer(state: RunState): RunState? {
        if (state.phase != Phase.SHOP) return null
        val offer = state.pointCardOffer ?: return null
        if (offer.purchased || state.coins < offer.cost) return null
        val nextPoints = state.rankBonusChips.toMutableMap()
        val nextMults = state.rankMultBonuses.toMutableMap()
        for (rank in offer.targetRanks) {
            if (offer.bonusPoints > 0) {
                nextPoints[rank] = (nextPoints[rank] ?: 0) + offer.bonusPoints
            }
            if (offer.bonusMult > 0.0) {
                nextMults[rank] = (nextMults[rank] ?: 0.0) + offer.bonusMult
            }
        }
        return state.copy(
            coins = state.coins - offer.cost,
            cardsBought = state.cardsBought + 1,
            pointCardsBought = state.pointCardsBought + 1,
            rankBonusChips = nextPoints,
            rankMultBonuses = nextMults,
            pointCardOffer = offer.copy(purchased = true)
        )
    }

    /**
     * solitaire(ish) Perk Duplicator Ticket: duplicates a random owned regular Perk
     * into `state.perks`, bypassing `maxPerkSlots` (once per shop visit).
     */
    fun buyPerkDuplicatorTicket(state: RunState, random: Random? = null): Pair<RunState, PerkId>? {
        if (state.phase != Phase.SHOP) return null
        if (state.duplicatorUsedThisShop) return null
        if (state.perks.isEmpty()) return null
        val effectiveCost = perkDuplicatorCostFor(state)
        if (state.coins < effectiveCost) return null
        val (seededRng, nextCounter) = nextRunRandom(state, 419)
        val rng = random ?: seededRng
        val duplicated = state.perks[rng.nextInt(state.perks.size)]
        val nextState = state.copy(
            coins = state.coins - effectiveCost,
            cardsBought = state.cardsBought + 1,
            perks = state.perks + duplicated,
            duplicatorUsedThisShop = true,
            rngCounter = nextCounter
        )
        return nextState to duplicated
    }

    fun chooseCrownBlessing(state: RunState, blessing: CrownBlessing): RunState {
        if (blessing !in state.pendingCrownBlessings) return state
        val updated = when (blessing) {
            CrownBlessing.ROYAL_POCKET -> state.copy(maxPerkSlots = state.maxPerkSlots + 1)
            CrownBlessing.EXTRA_HOLD -> state.copy(maxHoldSlots = (state.maxHoldSlots + 1).coerceAtMost(3))
            CrownBlessing.EXTRA_DROP -> state.copy(maxDropCells = (state.maxDropCells + 1).coerceAtMost(3))
            CrownBlessing.EXTRA_HAND -> state.copy(maxHands = state.maxHands + 1)
            CrownBlessing.ROYAL_STIPEND -> state
            CrownBlessing.THRIFT_SHOP -> state.copy(rerollCost = (state.rerollCost - 1).coerceAtLeast(1))
            CrownBlessing.CROWN_FORGE -> {
                val nextMap = state.rankBonusChips.toMutableMap()
                for (r in 11..13) {
                    nextMap[r] = (nextMap[r] ?: 0) + 4
                }
                state.copy(rankBonusChips = nextMap)
            }
        }
        return updated.copy(
            crownBlessings = updated.crownBlessings + blessing,
            pendingCrownBlessings = emptyList()
        )
    }

    fun previewNextStage(state: RunState): NextStagePreview {
        val nextStage = state.stage + 1
        val order = if (state.bossOrder.size == KingChallenge.entries.size) state.bossOrder else KingChallenge.entries
        val challenges = kingChallengesForStage(nextStage, order)
        val baseTarget = targetScoreForStage(nextStage)
        val adjustedTarget = applyUltimatumTarget(baseTarget, KingChallenge.HIGH_ULTIMATUM in challenges)
        return NextStagePreview(
            stage = nextStage,
            targetScore = adjustedTarget,
            kingChallenge = challenges.firstOrNull(),
            extraKingChallenges = challenges.drop(1)
        )
    }

    fun advanceToNextStage(state: RunState, random: Random? = null): RunState {
        if (state.phase != Phase.SHOP || state.pendingCrownBlessings.isNotEmpty()) return state
        val carriedLocked = state.shopOffers.filter { it.locked && !it.purchased }
        val nextStage = state.stage + 1
        val rng = random ?: stageRandomFor(state, nextStage)
        val next = state.copy(
            stage = nextStage,
            phase = Phase.PLAYING,
            pendingPackType = null,
            pendingPackChoices = emptyList(),
            pendingCrownBlessings = emptyList(),
            pointCardOffer = null,
            shopOffers = carriedLocked
        )
        return dealStageBoard(next, rng)
    }

    /**
     * Skips the upcoming non-Boss stage (Skip Blind), awarding +4 bonus coins and jumping
     * directly to the stage after it. Boss stages (multiples of 3) cannot be skipped.
     */
    fun skipStageRewardCoins(stage: Int): Int = when {
        stage >= 7 -> 6
        stage >= 4 -> 5
        else -> 4
    }

    fun skipToNextStage(state: RunState, random: Random? = null): RunState? {
        if (state.phase != Phase.SHOP || state.pendingCrownBlessings.isNotEmpty()) return null
        val nextStage = state.stage + 1
        if (nextStage % 3 == 0) return null
        val skipCoins = skipStageRewardCoins(nextStage)
        val carriedLocked = state.shopOffers.filter { it.locked && !it.purchased }
        val destStage = nextStage + 1
        val rng = random ?: stageRandomFor(state, destStage)
        val next = state.copy(
            stage = destStage,
            coins = state.coins + skipCoins,
            totalCoinsEarned = state.totalCoinsEarned + skipCoins,
            phase = Phase.PLAYING,
            pendingPackType = null,
            pendingPackChoices = emptyList(),
            pendingCrownBlessings = emptyList(),
            pointCardOffer = null,
            shopOffers = carriedLocked
        )
        return dealStageBoard(next, rng)
    }

    /**
     * Marks a Stage 12-cleared run as continuing into Endless mode.
     */
    fun continueEndless(state: RunState): RunState =
        state.copy(isEndless = true)

    /**
     * Finishes a Stage 12-cleared run with Honor Victory, recording run history and awarding bonus meta tokens.
     */
    fun finishHonorRun(state: RunState, meta: MetaProgress): Pair<RunState, MetaProgress> {
        if (state.phase == Phase.GAME_OVER) return state to meta
        val honorBonus = 15
        val finished = state.copy(
            phase = Phase.GAME_OVER,
            lastEarnedMeta = state.lastEarnedMeta + honorBonus
        )
        val withHistory = recordRunHistory(finished, meta.copy(metaCoins = meta.metaCoins + honorBonus))
        val (finalMeta, _) = applyAchievementRewards(finished, withHistory)
        return finished to finalMeta
    }

    /**
     * Checks whether any legal move remains on the board (from waste or tableau).
     * Returns true if at least one move can be made, or if stock can still be drawn/recycled.
     */
    fun hasAnyValidMove(state: RunState): Boolean {
        if (state.stock.isNotEmpty()) return true
        val canRecycle = state.waste.size > 1 && state.coins >= nextReshuffleCost(state)
        if (canRecycle) return true

        for (wIdx in visibleDeckDropIndices(state)) {
            val wasteCard = state.waste[wIdx]
            for (c in state.tableau.indices) {
                if (c == state.lockedColumnIndex) continue
                if (canStackOn(wasteCard, state.tableau[c].lastOrNull(), state.allPerks, state.activeChallenges)) return true
            }
        }
        for (holdCard in state.holdCards) {
            for (c in state.tableau.indices) {
                if (c == state.lockedColumnIndex) continue
                if (canStackOn(holdCard, state.tableau[c].lastOrNull(), state.allPerks, state.activeChallenges)) return true
            }
        }
        for (srcCol in state.tableau.indices) {
            if (srcCol == state.lockedColumnIndex) continue
            val col = state.tableau[srcCol]
            for (r in col.indices) {
                if (!isMovableStack(col, r, state.allPerks, state.activeChallenges)) continue
                val card = col[r]
                for (dstCol in state.tableau.indices) {
                    if (dstCol == srcCol || dstCol == state.lockedColumnIndex) continue
                    if (canStackOn(card, state.tableau[dstCol].lastOrNull(), state.allPerks, state.activeChallenges)) return true
                }
            }
        }
        // Check if an empty HOLD slot can uncover a face-down card on the tableau
        val canUseHold = state.holdCards.size < state.maxHoldSlots
        if (canUseHold) {
            for (c in state.tableau.indices) {
                if (c == state.lockedColumnIndex) continue
                val col = state.tableau[c]
                if (col.size >= 2 && col.last().faceUp && !col[col.lastIndex - 1].faceUp) {
                    return true
                }
            }
        }
        // Check if a remaining Drop Cell can uncover a face-down tableau card or reveal a hidden waste card
        val canUseDrop = state.dropsUsedThisTurn < state.maxDropCells
        if (canUseDrop) {
            if (state.waste.size > visibleDeckDropIndices(state).size) return true
            for (c in state.tableau.indices) {
                if (c == state.lockedColumnIndex) continue
                val col = state.tableau[c]
                if (col.size >= 2 && col.last().faceUp && !col[col.lastIndex - 1].faceUp) {
                    return true
                }
            }
        }
        return false
    }

    fun evaluateAchievements(state: RunState, meta: MetaProgress): Set<String> {
        val set = meta.unlockedAchievements.toMutableSet()
        if (state.stage >= 1 && state.phase == Phase.SHOP) set.add("FIRST_STAGE")
        if ((state.stage >= 5 && state.phase == Phase.SHOP) || state.stage >= 6 || meta.bestStage >= 6) set.add("STAGE_5")
        if ((state.stage >= 10 && state.phase == Phase.SHOP) || state.stage >= 11 || meta.bestStage >= 11) set.add("STAGE_10")
        if (state.bestChainLength >= 6 || meta.bestChainLength >= 6) set.add("CHAIN_6")
        if (state.bestChainLength >= 8 || meta.bestChainLength >= 8) set.add("CHAIN_8")
        if (state.bestChainLength >= 10 || meta.bestChainLength >= 10) set.add("CHAIN_10")
        if (state.bestSingleHandScore >= 1000.0 || meta.bestSingleScore >= 1000.0) set.add("SCORE_1000")
        if (state.bestSingleHandScore >= 3000.0 || meta.bestSingleScore >= 3000.0) set.add("SCORE_3000")
        if (state.bossesDefeated >= 1) set.add("BOSS_1")
        if (state.bossesDefeated >= 3) set.add("BOSS_3")
        val totalDiscovered = (meta.discoveredPerks + state.allPerks).size
        if (totalDiscovered >= 10) set.add("PERKS_10")
        if (totalDiscovered >= 30) set.add("PERKS_30")
        if (state.coins >= 25) set.add("RICH_25")
        if (state.cardsBought >= 6) set.add("SHOP_BUY_6")
        if (state.bestChainLength >= 13 || state.maxSolitairesInHand >= 1) set.add("SOLITAIRE_13")
        if (state.perfectBoardsCount >= 1) set.add("PERFECT_BOARD")
        if (state.virtualCardsScoredTotal >= 5) set.add("VIRTUAL_MASTER")
        if (state.pointCardsBought >= 2) set.add("POINT_INVESTOR")
        return set
    }

    fun achievementRewardCoins(id: String): Int = when (id) {
        "FIRST_STAGE", "CLASSIC_FIRST_WIN" -> 3
        "CHAIN_6", "PERKS_10", "SHOP_BUY_6", "CLASSIC_DRAW3_WIN" -> 4
        "STAGE_5", "CHAIN_8", "SCORE_1000", "BOSS_1", "RICH_25", "CLASSIC_SPEED_3M" -> 5
        "PERKS_30", "CLASSIC_WIN_5", "VIRTUAL_MASTER", "POINT_INVESTOR" -> 6
        "STAGE_10", "CHAIN_10", "SCORE_3000", "BOSS_3", "SOLITAIRE_13", "PERFECT_BOARD" -> 8
        else -> 3
    }

    fun achievementTitle(id: String): String = when (id) {
        "FIRST_STAGE" -> "初战告捷"
        "STAGE_5" -> "牌桌老手"
        "STAGE_10" -> "传奇接龙"
        "BOSS_1" -> "弑王勇士"
        "BOSS_3" -> "屠龙宗师"
        "CHAIN_6" -> "六连高手"
        "CHAIN_8" -> "八连神迹"
        "CHAIN_10" -> "通天长龙"
        "SCORE_1000" -> "千分破局"
        "SCORE_3000" -> "爆分大师"
        "PERKS_10" -> "初窥门径"
        "PERKS_30" -> "战术收藏家"
        "RICH_25" -> "小有积蓄"
        "SHOP_BUY_6" -> "精打细算"
        "SOLITAIRE_13" -> "完整接龙"
        "PERFECT_BOARD" -> "全盘清台"
        "VIRTUAL_MASTER" -> "虚影大师"
        "POINT_INVESTOR" -> "点数宗师"
        "CLASSIC_FIRST_WIN" -> "经典首胜"
        "CLASSIC_SPEED_3M" -> "疾风收牌"
        "CLASSIC_DRAW3_WIN" -> "抽三达人"
        "CLASSIC_WIN_5" -> "接龙名家"
        else -> id
    }

    fun applyAchievementRewards(state: RunState, meta: MetaProgress): Pair<MetaProgress, List<String>> {
        val nextSet = evaluateAchievements(state, meta)
        val newlyUnlocked = (nextSet - meta.unlockedAchievements).toList()
        if (newlyUnlocked.isEmpty()) return meta to emptyList()
        val reward = newlyUnlocked.sumOf { achievementRewardCoins(it) }
        return meta.copy(
            unlockedAchievements = nextSet,
            metaCoins = meta.metaCoins + reward
        ) to newlyUnlocked
    }

    fun updateDailyStreak(
        meta: MetaProgress,
        dateKey: String,
        score: Double,
        stage: Int
    ): MetaProgress {
        val newStreak = when {
            meta.dailyCompletedDate == dateKey -> meta.dailyStreak.coerceAtLeast(1)
            else -> {
                val yesterdayKey = runCatching {
                    val cur = java.time.LocalDate.of(
                        dateKey.substring(0, 4).toInt(),
                        dateKey.substring(4, 6).toInt(),
                        dateKey.substring(6, 8).toInt()
                    )
                    todaySeedKey(cur.minusDays(1))
                }.getOrNull()
                if (yesterdayKey != null && meta.dailyCompletedDate == yesterdayKey) {
                    meta.dailyStreak + 1
                } else {
                    1
                }
            }
        }
        val existing = meta.dailyHistory.firstOrNull { it.date == dateKey }
        val updatedEntry = DailyRecord(
            date = dateKey,
            score = maxOf(existing?.score ?: 0.0, score),
            stage = maxOf(existing?.stage ?: 1, stage)
        )
        val newHistory = (listOf(updatedEntry) + meta.dailyHistory.filterNot { it.date == dateKey }).take(7)
        return meta.copy(
            dailyCompletedDate = dateKey,
            dailyBestScore = maxOf(meta.dailyBestScore, score),
            dailyBestStage = maxOf(meta.dailyBestStage, stage),
            dailyStreak = newStreak,
            dailyHistory = newHistory
        )
    }

    fun recordRunHistory(state: RunState, meta: MetaProgress, dateKey: String = todaySeedKey()): MetaProgress {
        val entry = RunHistoryEntry(
            date = dateKey,
            deckTitle = state.starterDeck.title,
            stage = state.stage,
            bestSingleScore = state.bestSingleHandScore,
            bossesDefeated = state.bossesDefeated,
            isDaily = state.isDaily
        )
        return meta.copy(
            recentRuns = (listOf(entry) + meta.recentRuns).take(10),
            dailyBestStage = if (state.isDaily) maxOf(meta.dailyBestStage, state.stage) else meta.dailyBestStage
        )
    }

    /**
     * Numerical meta upgrades have been replaced by the Royal XP Rank & Content Unlock Track.
     * Kept as a no-op returning null for API compatibility.
     */
    @Suppress("UNUSED_PARAMETER")
    fun upgradeMeta(meta: MetaProgress, kind: String): MetaProgress? = null

    fun reorderPerk(state: RunState, fromIndex: Int, toIndex: Int): RunState {
        if (fromIndex == toIndex) return state
        if (fromIndex !in state.perks.indices || toIndex !in state.perks.indices) return state
        val mutable = state.perks.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        return state.copy(perks = mutable)
    }

    fun sellPerk(state: RunState, perk: PerkId, meta: MetaProgress = MetaProgress()): RunState? {
        val inPerks = perk in state.perks
        val inPower = perk in state.powerCards
        if (!inPerks && !inPower) return null
        val nextMaxSlots = if (perk == PerkId.EXTRA_PERK_SLOT) (state.maxPerkSlots - 1).coerceAtLeast(1) else state.maxPerkSlots
        val remainingPerksCount = if (inPerks) state.perks.size - 1 else state.perks.size
        if (perk == PerkId.EXTRA_PERK_SLOT && remainingPerksCount > nextMaxSlots) return null
        val refund = (perk.cost / 2).coerceAtLeast(2)
        val nextMaxHands = if (perk == PerkId.EXTRA_HAND) (state.maxHands - 1).coerceAtLeast(2) else state.maxHands
        val nextMaxDrops = if (perk == PerkId.EXTRA_DROP_CELL) (state.maxDropCells - 1).coerceAtLeast(1) else state.maxDropCells
        val nextMaxHolds = if (perk == PerkId.EXTRA_HOLD_CELL) (state.maxHoldSlots - 1).coerceAtLeast(0) else state.maxHoldSlots
        if (perk == PerkId.EXTRA_HOLD_CELL && state.holdCards.size > nextMaxHolds) return null
        val crownRerollDiscount = state.crownBlessings.count { it == CrownBlessing.THRIFT_SHOP }
        val totalBaseDiscount = meta.starterRerollDiscount + crownRerollDiscount
        val baseShopReroll = (BASE_SHOP_REROLL_COST - totalBaseDiscount).coerceAtLeast(1)
        val nextReroll = if (perk == PerkId.CHEAP_REROLL && state.phase == Phase.SHOP) {
            val remainingCheapReroll = (state.allPerks.count { it == PerkId.CHEAP_REROLL } - 1).coerceAtLeast(0)
            val minReroll = (baseShopReroll - if (remainingCheapReroll > 0) 1 else 0).coerceAtLeast(1)
            if (remainingCheapReroll > 0 || (totalBaseDiscount >= 2 && state.rerollCost <= 1)) {
                state.rerollCost.coerceAtLeast(minReroll)
            } else {
                (state.rerollCost + 1).coerceAtLeast(minReroll)
            }
        } else {
            state.rerollCost
        }
        val revertShopDiscount = perk == PerkId.SHOP_DISCOUNT &&
            state.phase == Phase.SHOP &&
            (state.allPerks.count { it == PerkId.SHOP_DISCOUNT } - 1) <= 0
        val nextShopOffers = if (revertShopDiscount) {
            state.shopOffers.map { offer ->
                if (offer.purchased) offer else {
                    val maxBaseCost = offer.perk?.cost ?: offer.item?.cost ?: (offer.cost + 1)
                    offer.copy(cost = (offer.cost + 1).coerceAtMost(maxBaseCost))
                }
            }
        } else state.shopOffers
        val nextPointOffer = if (revertShopDiscount) {
            state.pointCardOffer?.let { pt ->
                if (pt.purchased) pt else pt.copy(cost = pt.cost + 1)
            }
        } else state.pointCardOffer
        val nextPerks = if (inPerks) state.perks - perk else state.perks
        val nextPowerCards = if (inPower) state.powerCards - perk else state.powerCards
        val nextGrowthMults = if (perk !in nextPerks && perk !in nextPowerCards && perk in state.perkGrowthMults) {
            state.perkGrowthMults - perk
        } else {
            state.perkGrowthMults
        }
        return state.copy(
            perks = nextPerks,
            powerCards = nextPowerCards,
            perkGrowthMults = nextGrowthMults,
            coins = state.coins + refund,
            totalCoinsEarned = state.totalCoinsEarned + refund,
            cardsSold = state.cardsSold + 1,
            maxHands = nextMaxHands,
            handsLeft = state.handsLeft.coerceAtMost(nextMaxHands),
            maxPerkSlots = nextMaxSlots,
            maxDropCells = nextMaxDrops,
            maxHoldSlots = nextMaxHolds,
            rerollCost = nextReroll,
            shopOffers = nextShopOffers,
            pointCardOffer = nextPointOffer
        )
    }

    /**
     * Anti-deadlock action when no scoring chain exists (e.g., Short Chain Tax):
     * consumes 1 hand, recycles stock + waste + tableau face-up cards, and deals a fresh board.
     */
    fun redrawBoardOnZeroScore(
        state: RunState,
        meta: MetaProgress,
        random: Random? = null
    ): Pair<RunState, MetaProgress> {
        if (state.phase != Phase.PLAYING) return state to meta
        val remainingHands = (state.handsLeft - 1).coerceAtLeast(0)
        if (remainingHands <= 0) {
            val consolationMeta = (state.stage * 2).coerceAtLeast(1)
            val gameOver = state.copy(
                handsLeft = 0,
                lockedColumnIndex = -1,
                phase = Phase.GAME_OVER,
                lastEarnedMeta = consolationMeta
            )
            val withHistory = recordRunHistory(
                gameOver,
                meta.copy(
                    metaCoins = meta.metaCoins + consolationMeta,
                    bestStage = maxOf(meta.bestStage, state.stage)
                )
            )
            val (finalMeta, _) = applyAchievementRewards(gameOver, withHistory)
            return gameOver to finalMeta
        }
        val (seededRng, nextCounter) = nextRunRandom(state, 503)
        val rng = random ?: seededRng
        val pool = (state.stock + state.waste + state.tableau.flatten())
            .filterNot { it.isVirtual }
            .map { it.copy(faceUp = false) }
            .shuffled(rng)
        val challenges = state.activeChallenges
        var cursor = 0
        val cols = MutableList(6) { mutableListOf<Card>() }
        for (c in 0 until 6) {
            val rawCount = when {
                state.starterDeck == StarterDeck.HALF_DECK -> if (KingChallenge.SHADOW_TABLE in challenges) 2 else 1 + (c % 2)
                KingChallenge.SHADOW_TABLE in challenges || state.starterDeck == StarterDeck.FACE_DOWN -> if (c < 3) 3 else 4
                else -> 2 + (c % 2)
            }
            val count = rawCount.coerceAtMost(pool.size - cursor)
            for (r in 0 until count) {
                cols[c].add(pool[cursor++].copy(faceUp = r == count - 1))
            }
        }
        val nextStock = if (cursor < pool.size) pool.subList(cursor, pool.size) else emptyList()
        val maxExistingId = (pool + state.masterDeck + state.holdCards).maxOfOrNull { it.id } ?: 499
        var genNextId = maxOf(state.nextCardId, maxExistingId + 1)
        val openCols = cols.indices.toList()
        val virtualDealCopies = state.allPerks.count { it == PerkId.VIRTUAL_DEAL }
        val virtualDealRanks = (4..11).filter { !(KingChallenge.NO_TENS in challenges && it == 10) }
        repeat(virtualDealCopies * 2) { idx ->
            val colIdx = openCols[(idx + rng.nextInt(openCols.size)) % openCols.size]
            cols[colIdx].add(
                Card(
                    id = genNextId++,
                    rank = virtualDealRanks[rng.nextInt(virtualDealRanks.size)],
                    suit = Suit.entries[rng.nextInt(Suit.entries.size)],
                    faceUp = true,
                    isVirtual = true
                )
            )
        }
        return state.copy(
            handsLeft = remainingHands,
            dropsUsedThisTurn = 0,
            stock = nextStock,
            waste = emptyList(),
            holdCards = state.holdCards,
            tableau = cols.map { it.toList() },
            lockedColumnIndex = -1,
            nextCardId = genNextId,
            rngCounter = nextCounter
        ) to meta
    }


    /**
     * Optional bottom-left circular stage/trigger badge (solitaire(ish)-style)
     * returning (count, redCaption) for perks tied to specific stage/round counts.
     */
    fun perkStageBadge(perk: PerkId): Pair<Int, String>? = when (perk) {
        PerkId.CLUTCH_X -> 1 to "仅在本关最后 1 次结算生效"
        PerkId.BOSS_POWER_X -> 1 to "仅在国王挑战关卡生效"
        PerkId.BOSS_BOUNTY -> 1 to "每击败 1 位国王生效"
        PerkId.STAGE_PAYDAY -> 1 to "每过 1 个关卡触发"
        else -> null
    }

    private fun formatScientific(value: Double): String {
        if (!value.isFinite()) return "∞"
        val raw = String.format(java.util.Locale.US, "%.2e", value)
        return raw.replace("e+0", "e").replace("e+", "e")
    }

    @Volatile
    var useCompactLargeUnits: Boolean = false

    fun formatScore(score: Double, compactUnits: Boolean = useCompactLargeUnits): String {
        if (!score.isFinite()) return "∞"
        val v = abs(score)
        return when {
            compactUnits && v >= 1_000_000_000_000_000_000.0 -> formatScientific(score)
            compactUnits && v >= 1_000_000_000_000_000.0 -> String.format(java.util.Locale.US, "%.2fQa", score / 1_000_000_000_000_000.0)
            compactUnits && v >= 1_000_000_000_000.0 -> String.format(java.util.Locale.US, "%.2fT", score / 1_000_000_000_000.0)
            compactUnits && v >= 1_000_000_000.0 -> String.format(java.util.Locale.US, "%.2fB", score / 1_000_000_000.0)
            v >= 1_000_000_000.0 -> formatScientific(score)
            v >= 1_000_000.0 -> String.format(java.util.Locale.US, "%.2fM", score / 1_000_000.0)
            v >= 10_000.0 -> String.format(java.util.Locale.US, "%.2fK", score / 1_000.0)
            else -> String.format(java.util.Locale.US, "%,d", score.roundToLong())
        }
    }

    data class CardInspectionInfo(
        val card: Card,
        val baseChips: Double,
        val rankBonusChips: Int,
        val rankMultBonus: Double,
        val expectedRepeats: Int,
        val tyrantHalved: Boolean,
        val tags: List<String>
    )

    fun inspectCardBreakdown(
        state: RunState,
        card: Card,
        chain: List<Card> = emptyList(),
        indexInChain: Int = -1
    ): CardInspectionInfo {
        val activePerks = activeRegularPerks(state)
        val perkCounts = activePerks.groupingBy { it }.eachCount()
        fun cOf(p: PerkId) = perkCounts[p] ?: 0
        val idx = indexInChain
        val lastIdx = chain.lastIndex
        val repeats = 1 +
            (if (idx == 0) cOf(PerkId.HEAD_RETRIGGER) else 0) +
            (if (idx >= 0 && idx == lastIdx) cOf(PerkId.TAIL_RETRIGGER) else 0) +
            (if (idx == 0 && card.suit == Suit.HEARTS) cOf(PerkId.HEART_RETRIGGER) else 0) +
            (if (idx >= 0 && idx == lastIdx && card.suit == Suit.SPADES) cOf(PerkId.SPADE_RETRIGGER) else 0) +
            (if (card.rank == 1) cOf(PerkId.ACE_RETRIGGER) else 0) +
            (if (card.rank == 2) cOf(PerkId.TWO_RETRIGGER) else 0) +
            (if (card.rank == 3) cOf(PerkId.THREE_RETRIGGER) else 0) +
            (if (card.rank == 4) cOf(PerkId.FOUR_RETRIGGER) else 0) +
            (if (card.rank == 5) cOf(PerkId.FIVE_RETRIGGER) else 0) +
            (if (card.rank == 7) cOf(PerkId.SEVEN_RETRIGGER) else 0) +
            (if (card.rank == 13) cOf(PerkId.KING_RETRIGGER) else 0) +
            (if (card.colorFlipped) cOf(PerkId.FLIP_RETRIGGER) else 0) +
            (if (card.totem == Totem.ECHO) 1 else 0) +
            (if (card.totem != null) cOf(PerkId.TOTEM_RETRIGGER) else 0)
        val tyrantHalved = (state.hasChallenge(KingChallenge.RED_TYRANT) && card.isRed) ||
            (state.hasChallenge(KingChallenge.BLACK_TYRANT) && !card.isRed)
        val tags = buildList {
            if (card.isVirtual) add("虚影牌（本关临时）")
            if (card.wild) add("百搭万能连接")
            if (card.colorFlipped) add("已变色（红黑翻转）")
            card.totem?.let { add("图腾：${it.title}（${it.desc}）") }
            card.coating?.let { add("镀膜：${it.title}（${it.desc}）") }
        }
        return CardInspectionInfo(
            card = card,
            baseChips = card.baseChipValue,
            rankBonusChips = state.rankBonusChips[card.rank] ?: 0,
            rankMultBonus = state.rankMultBonuses[card.rank] ?: 0.0,
            expectedRepeats = repeats,
            tyrantHalved = tyrantHalved,
            tags = tags
        )
    }

    fun formatMult(mult: Double): String {
        if (!mult.isFinite()) return "∞"
        val v = abs(mult)
        if (v >= 10_000.0) return formatScore(mult)
        val rounded = (mult * 100.0).roundToLong() / 100.0
        val raw = String.format(java.util.Locale.US, "%.2f", rounded)
        return raw.trimEnd('0').trimEnd('.')
    }

    fun encodeRun(state: RunState): String = json.encodeToString(state)
    fun decodeRun(raw: String?): RunState? = if (raw.isNullOrBlank()) null else {
        runCatching { json.decodeFromString<RunState>(raw) }.getOrNull()
    }

    fun encodeMeta(meta: MetaProgress): String = json.encodeToString(meta)
    fun decodeMeta(raw: String?): MetaProgress = if (raw.isNullOrBlank()) MetaProgress() else {
        runCatching { json.decodeFromString<MetaProgress>(raw) }.getOrDefault(MetaProgress())
    }
}
