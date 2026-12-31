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
 * - Long-chain scoring formula: (sum(baseChips) + chainBonus) * (baseMult + flatMult) * product(xMult)
 * - 20 curated Perk Cards (chips, mult, xMult, retrigger, scaling, economy, rule bends)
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
    enum class Totem(val title: String, val badge: String) {
        GOLD("金边", "金"),
        GLASS("玻璃", "玻"),
        ECHO("回响", "回"),
        IRON("铁盾", "铁"),
        MAGIC("魔术", "魔"),
        CLONE("复制", "复"),
        LUCKY("幸运", "运")
    }

    @Serializable
    data class Card(
        val id: Int,
        val rank: Int, // 1..13 (A..K)
        val suit: Suit,
        val faceUp: Boolean = true,
        val colorFlipped: Boolean = false,
        val wild: Boolean = false,
        val totem: Totem? = null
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
        ECHO("极速复触", "自带首牌二重奏与 1 张回响图腾")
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
        KING_ANCHOR("王者压阵", "若某链底牌是 K，该链额外 +60 分", 7, "筹码"),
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
        ULTRA_CHAIN("通天长链", "长度 ≥6 的牌链乘区 ×1.8", 9, "乘区"),
        RAINBOW_MULT("红黑协奏", "红黑交替且 ≥3 张时乘区 ×1.35", 8, "乘区"),
        FLIP_MASTER("变色大师", "被「变色刷」改过的牌乘区 ×1.5", 7, "乘区"),
        BIG_TABLE("稳健倍增", "全盘同时存在 ≥2 条计分链时 ×1.4", 8, "乘区"),
        TRIPLE_TABLE("三线开花", "全盘同时存在 ≥3 条计分链时 ×1.65", 9, "乘区"),
        EIGHT_CHAIN("八连神迹", "长度 ≥8 的牌链乘区 ×2.4", 10, "乘区"),
        KING_MULT("帝王威仪", "链内包含 K 时乘区 ×1.25", 8, "乘区"),
        ACE_MULT("王牌加冕", "链内包含 A 时乘区 ×1.3", 8, "乘区"),
        NO_RED_BONUS("纯黑之誓", "某链全为黑牌时乘区 ×1.5", 8, "乘区"),
        NO_BLACK_BONUS("纯红之誓", "某链全为红牌时乘区 ×1.5", 8, "乘区"),

        // 成长型 (Scaling)
        SEVEN_WONDERS("幸运七", "每结算一张 7，永久 +0.15 倍率", 8, "成长"),
        COMBO_GROWER("长链蓄能", "每次结算含 ≥4 的链永久 +0.12 倍率", 8, "成长"),
        BOSS_SLAYER("弑王印记", "击败国王挑战后永久 +0.5 倍率", 9, "成长"),
        ACE_COLLECTOR("王牌收藏", "每结算一张 A，永久 +0.18 倍率", 8, "成长"),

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
        FIVE_CHAIN_X("五连狂潮", "长度 ≥5 的牌链乘区 ×1.45", 8, "乘区"),
        SEVEN_CHAIN_X("七连神话", "长度 ≥7 的牌链乘区 ×2.1", 9, "乘区"),
        NINE_CHAIN_X("九连终章", "长度 ≥9 的牌链乘区 ×2.8", 10, "乘区"),
        HEART_X("红心狂热", "同链含 ≥2 张红心乘区 ×1.35", 8, "乘区"),
        SPADE_X("黑桃风暴", "同链含 ≥2 张黑桃乘区 ×1.35", 8, "乘区"),
        DIAMOND_X("方块折射", "同链含 ≥2 张方块乘区 ×1.35", 8, "乘区"),
        CLUB_X("梅花突围", "同链含 ≥2 张梅花乘区 ×1.35", 8, "乘区"),
        FOUR_SUITS_X("四色归一", "同链集齐 4 种花色乘区 ×2.0", 9, "乘区"),
        ROYAL_FAMILY_X("皇室盛典", "同链含 J+Q+K 乘区 ×2.2", 10, "乘区"),
        GOLD_CARD_X("鎏金增幅", "每张金边牌乘区 ×1.2", 8, "乘区"),
        IRON_CARD_X("钢铁意志", "每张铁盾牌乘区 ×1.25", 8, "乘区"),
        ECHO_CARD_X("回响放大", "每张回响牌乘区 ×1.25", 8, "乘区"),
        CLUTCH_X("背水一战", "本关最后 1 次结算乘区 ×1.8", 8, "乘区"),
        BOSS_POWER_X("挑战者", "国王挑战关卡乘区 ×1.6", 8, "乘区"),
        UNDERDOG_X("绝地反击", "当前分不足目标一半乘区 ×1.4", 7, "乘区"),
        OVERKILL_X("道具大师", "持有 ≥3 种道具时乘区 ×1.3", 8, "乘区"),

        // 扩充：成长型 (Scaling +10)
        TWO_GROWER("双数积淀", "每结算一张 2 永久 +0.08 倍率", 7, "成长"),
        THREE_GROWER("三元成长", "每结算一张 3 永久 +0.09 倍率", 7, "成长"),
        FOUR_GROWER("四季轮回", "每结算一张 4 永久 +0.10 倍率", 7, "成长"),
        FIVE_GROWER("五星凝聚", "每结算一张 5 永久 +0.11 倍率", 7, "成长"),
        SIX_GROWER("六艺精进", "每结算一张 6 永久 +0.12 倍率", 7, "成长"),
        EIGHT_GROWER("八极蓄力", "每结算一张 8 永久 +0.13 倍率", 8, "成长"),
        NINE_GROWER("九霄攀升", "每结算一张 9 永久 +0.14 倍率", 8, "成长"),
        TEN_GROWER("十全蓄势", "每结算一张 10 永久 +0.15 倍率", 8, "成长"),
        FACE_GROWER("宫廷历练", "每结算 J/Q/K 永久 +0.08 倍率", 8, "成长"),
        STAGE_GROWER("步步高升", "每通关 1 关永久 +0.18 倍率", 8, "成长"),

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
        CHEAP_REROLL("精明买家", "商店刷新费用 -1（最低 1）", 7, "规则"),
        SHOP_DISCOUNT("会员折扣", "商店全部商品便宜 1 金币（最低 2）", 8, "规则"),
        LUCKY_DRAW("循环巧手", "结算后牌库为空自动回收废牌", 6, "规则"),
        START_FULL_HAND("补给空投", "每通关 1 关额外获 1 件随机道具", 8, "规则"),
        SWEET_TREAT("甜蜜重叠", "允许 A 直接叠在 A 上延长牌链", 8, "规则"),

        // 扩充：经济型 (Economy +7)
        CHAIN4_GOLD("长链赏金", "每条 ≥4 的牌链结算 +1 金币", 6, "经济"),
        CHAIN6_GOLD("巨链悬赏", "每条 ≥6 的牌链结算 +3 金币", 7, "经济"),
        ACE_GOLD("王牌赏金", "每结算 1 张 A 额外 +1 金币", 7, "经济"),
        HEART_GOLD("红心馈赠", "每满 2 张红心结算 +1 金币", 6, "经济"),
        SPADE_GOLD("黑桃掠夺", "每满 2 张黑桃结算 +1 金币", 6, "经济"),
        STAGE_PAYDAY("发薪日", "每次通关额外发放 +5 金币", 7, "经济"),
        BOSS_BOUNTY("弑王赏金", "击败国王挑战额外 +10 金币", 8, "经济"),
        SEVEN_CROWN("七星乘区", "链内包含 7 时乘区 ×1.35", 8, "乘区"),
        SEVEN_GOLD("七福临门", "每结算 1 张 7 额外 +1 金币", 7, "经济")
    }

    @Serializable
    enum class PowerItemType(
        val title: String,
        val shortTitle: String,
        val desc: String,
        val cost: Int
    ) {
        COLOR_FLIP("变色刷", "变色", "翻转选中牌的红/黑属性", 4),
        RANK_UP("升一点", "+1点", "将选中牌点数 +1（K→A）", 4),
        RANK_DOWN("降一点", "-1点", "将选中牌点数 -1（A→K）", 4),
        TOTEM_GOLD("金边图腾", "金边", "给选中牌挂载金边图腾(+10底分/+1 金币)", 5),
        TOTEM_GLASS("玻璃图腾", "玻璃", "给选中牌挂载玻璃图腾(×1.35乘区)", 6),
        TOTEM_ECHO("回响图腾", "回响", "给选中牌挂载回响图腾(额外结算1次)", 6),
        TOTEM_IRON("铁盾图腾", "铁盾", "给选中牌挂载铁盾图腾(+20底分)", 4),
        TOTEM_MAGIC("魔术图腾", "魔术", "挂载魔术图腾(结算 30% 产 1 张随机道具)", 6),
        TOTEM_CLONE("复制图腾", "复制", "挂载复制图腾(链尾结算复制同点数进牌库)", 6),
        TOTEM_LUCKY("幸运图腾", "幸运", "挂载幸运图腾(结算 35% +3 金币/+0.35 倍率)", 5),
        RESHUFFLE("重洗抽屉", "重洗", "将废牌堆重洗回牌库", 3),
        WILD_CARD("百搭鬼牌", "百搭", "将选中牌变成万能连接牌", 5),
        DUPLICATE_STACK("复制牌叠", "复制", "复制选中牌至该列尾部的序列入牌库", 6)
    }

    @Serializable
    enum class KingChallenge(
        val title: String,
        val desc: String
    ) {
        RED_TYRANT("红心暴君", "本关所有红色牌基础底分减半"),
        SHADOW_TABLE("暗影牌桌", "开局每列最底下的 2~3 张牌背面朝上"),
        SHORT_CHAIN_TAX("短链税", "长度不足 4 的牌链本关不计分"),
        LOCKED_COLUMN("锁链之王", "开局锁定第 6 列，结算 1 次后解锁"),
        HIGH_ULTIMATUM("高额通牒", "目标分数 ×1.4，通关额外奖励 +8 金币"),
        NO_TENS("十点抹除", "本关移除牌库中所有 10，构筑更需规划"),
        BLACK_TYRANT("黑夜之王", "本关所有黑色牌基础底分减半"),
        ASCENDING_ORDER("逆序暴政", "本关牌桌改为点数升序叠牌（如 5→6→7）"),
        SAME_COLOR_OATH("同色之誓", "本关牌桌只能红叠红 / 黑叠黑"),
        MISER_TAX("吝啬税官", "本关结算次数 -1（至少 2 次），通关额外 +6 金币")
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
    data class ScoreBreakdown(
        val totalScore: Double,
        val chainCount: Int,
        val maxChainLength: Int,
        val baseChips: Double,
        val flatMult: Double,
        val xMult: Double,
        val bonusCoins: Int,
        val triggeredPerks: List<PerkId>,
        val heightBonusChips: Double = 0.0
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
        val perksNow = maxOf(dailyRun?.perks?.size ?: 0, if (sameDay) meta.dailyBestPerksToday else 0)
        val bossesNow = maxOf(dailyRun?.bossesDefeated ?: 0, if (sameDay) meta.dailyBossesToday else 0)
        val claimed = if (sameDay) meta.dailyClaimedGoalIds else emptySet()
        val pool = listOf(
            DailyGoal("chain6", "单局凑出 6 连牌链", 2, bestChain >= 6 || "chain6" in claimed),
            DailyGoal("stage2", "当日推进到第 2 关", 2, stageNow >= 2 || meta.dailyCompletedDate == dateKey || "stage2" in claimed),
            DailyGoal("score120", "单次结算 ≥ 120 分", 3, bestSingle >= 120.0 || "score120" in claimed),
            DailyGoal("perk3", "同时装备 3 张技能卡", 2, perksNow >= 3 || "perk3" in claimed),
            DailyGoal("boss1", "挑战并通关国王关", 3, bossesNow >= 1 || meta.dailyCompletedDate == dateKey || "boss1" in claimed),
            DailyGoal("chain5", "单局凑出 5 连牌链", 2, bestChain >= 5 || "chain5" in claimed)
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
            dailyBestPerksToday = maxOf(rolledMeta.dailyBestPerksToday, state.perks.size),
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

    data class HintMove(
        val selection: Selection,
        val targetCol: Int
    )

    @Serializable
    data class MetaProgress(
        val metaCoins: Int = 0,
        val bestStage: Int = 1,
        val bestSingleScore: Double = 0.0,
        val bestChainLength: Int = 0,
        val extraPerkSlotLevel: Int = 0, // max 2
        val starterFlipLevel: Int = 0,   // max 2
        val starterCoinLevel: Int = 0,   // max 3
        val starterHandLevel: Int = 0,   // max 2
        val starterRerollDiscountLevel: Int = 0, // max 2
        val starterRankUpLevel: Int = 0, // max 2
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
        val maxPerkSlots: Int get() = 5 + extraPerkSlotLevel.coerceIn(0, 2)
        val starterFlips: Int get() = 1 + starterFlipLevel.coerceIn(0, 2)
        val starterCoins: Int get() = 6 + starterCoinLevel.coerceIn(0, 3) * 3
        val starterExtraHands: Int get() = starterHandLevel.coerceIn(0, 2)
        val starterRerollDiscount: Int get() = starterRerollDiscountLevel.coerceIn(0, 2)
        val starterRankUps: Int get() = 1 + starterRankUpLevel.coerceIn(0, 2)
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
        val sevenGrowthBonus: Double = 0.0,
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
        val maxHoldSlots: Int = 1,
        val totalCoinsEarned: Int = 0,
        val totalInterestEarned: Int = 0,
        val cardsBought: Int = 0,
        val cardsSold: Int = 0,
        val pendingPackType: BoosterPackType? = null,
        val pendingPackChoices: List<BoosterChoice> = emptyList(),
        val runDiscoveredPerks: Set<PerkId> = emptySet()
    )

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
        val startRow: Int = -1
    )

    private fun buildStandardDeck(startId: Int, random: Random): Pair<List<Card>, Int> {
        var id = startId
        val cards = mutableListOf<Card>()
        for (suit in Suit.entries) {
            for (rank in 1..13) {
                cards.add(Card(id = id++, rank = rank, suit = suit, faceUp = false))
            }
        }
        return cards.shuffled(random) to id
    }

    const val MAX_FINITE_SCORE: Double = 1.0e18

    fun targetScoreForStage(stage: Int): Double {
        val safeStage = stage.coerceAtLeast(1)
        val raw = when (safeStage) {
            1 -> 180.0
            2 -> 340.0
            3 -> 620.0
            else -> 620.0 * Math.pow(1.48, (safeStage - 3).toDouble())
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

    fun kingChallengeForStage(
        stage: Int,
        random: Random = Random.Default,
        bossOrder: List<KingChallenge> = emptyList()
    ): KingChallenge? {
        if (stage <= 0 || stage % 3 != 0) return null
        val list = if (bossOrder.size == KingChallenge.entries.size) bossOrder else KingChallenge.entries
        return list[((stage / 3) - 1) % list.size]
    }

    /**
     * Predicts the next upcoming King Boss stage number and its challenge so players can plan ahead.
     */
    fun nextKingChallengePreview(
        currentStage: Int,
        bossOrder: List<KingChallenge> = emptyList()
    ): Pair<Int, KingChallenge> {
        val nextBossStage = ((currentStage / 3) + 1) * 3
        val challenge = kingChallengeForStage(nextBossStage, bossOrder = bossOrder) ?: KingChallenge.entries.first()
        return nextBossStage to challenge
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

    fun todaySeedKey(date: java.time.LocalDate = java.time.LocalDate.now()): String =
        String.format(java.util.Locale.US, "%04d%02d%02d", date.year, date.monthValue, date.dayOfMonth)

    fun newRun(
        meta: MetaProgress = MetaProgress(),
        deck: StarterDeck = StarterDeck.CLASSIC,
        isDaily: Boolean = false,
        dailyDate: java.time.LocalDate = java.time.LocalDate.now(),
        random: Random? = null,
        limitReshuffles: Boolean = true
    ): RunState {
        val seedKey = if (isDaily) todaySeedKey(dailyDate) else ""
        val rng = random ?: if (isDaily) Random(seedKey.toLongOrNull() ?: 20261229L) else Random.Default

        val initialItems = mutableMapOf(
            PowerItemType.COLOR_FLIP to (meta.starterFlips + if (deck == StarterDeck.TRICKSTER) 2 else 0),
            PowerItemType.RANK_UP to (meta.starterRankUps + if (deck == StarterDeck.TRICKSTER || deck == StarterDeck.ROYAL) 1 else 0),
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
            StarterDeck.GAMBLER -> -2
            else -> 0
        }).coerceAtLeast(2)
        val initialHands = 3 + meta.starterExtraHands + if (deck == StarterDeck.GAMBLER) 1 else 0
        val initialRerollCost = (2 - meta.starterRerollDiscount).coerceAtLeast(1)

        val base = RunState(
            stage = 1,
            targetScore = targetScoreForStage(1),
            currentScore = 0.0,
            handsLeft = initialHands,
            maxHands = initialHands,
            coins = initialCoins,
            perks = initialPerks,
            maxPerkSlots = meta.maxPerkSlots,
            items = initialItems,
            rerollCost = initialRerollCost,
            starterDeck = deck,
            isDaily = isDaily,
            dailySeedKey = seedKey,
            phase = Phase.PLAYING,
            limitReshuffles = limitReshuffles
        )
        return dealStageBoard(base.copy(bossOrder = KingChallenge.entries.shuffled(rng)), rng)
    }

    fun dealStageBoard(state: RunState, random: Random = Random.Default): RunState {
        val resolvedOrder = if (state.bossOrder.size == KingChallenge.entries.size) {
            state.bossOrder
        } else {
            KingChallenge.entries.shuffled(random)
        }
        val challenge = kingChallengeForStage(state.stage, random, resolvedOrder)
        val (rawDeck, nextId) = buildStandardDeck(state.nextCardId, random)
        val deck = if (challenge == KingChallenge.NO_TENS) {
            rawDeck.filter { it.rank != 10 }
        } else rawDeck
        var cursor = 0
        val cols = MutableList(6) { mutableListOf<Card>() }
        for (c in 0 until 6) {
            val count = when {
                challenge == KingChallenge.SHADOW_TABLE -> if (c < 3) 3 else 4
                else -> 2 + (c % 2)
            }
            for (r in 0 until count) {
                val isTop = r == count - 1
                val card = deck[cursor++].copy(faceUp = isTop)
                cols[c].add(card)
            }
        }
        val remainingStock = deck.subList(cursor, deck.size).map { it.copy(faceUp = false) }
        val baseTarget = targetScoreForStage(state.stage)
        val adjustedTarget = if (challenge == KingChallenge.HIGH_ULTIMATUM) {
            ((baseTarget * 1.4) / 10.0).roundToLong() * 10.0
        } else baseTarget
        val initialHands = if (challenge == KingChallenge.MISER_TAX) {
            (state.maxHands - 1).coerceAtLeast(2)
        } else state.maxHands
        return state.copy(
            bossOrder = resolvedOrder,
            targetScore = adjustedTarget,
            currentScore = 0.0,
            handsLeft = initialHands,
            stock = remainingStock,
            waste = emptyList(),
            holdCards = emptyList(),
            tableau = cols.map { it.toList() },
            kingChallenge = challenge,
            lockedColumnIndex = if (challenge == KingChallenge.LOCKED_COLUMN) 5 else -1,
            phase = Phase.PLAYING,
            nextCardId = nextId,
            reshufflesUsedThisStage = 0
        )
    }

    fun canStackOn(
        movingTop: Card,
        targetTop: Card?,
        perks: List<PerkId>,
        challenge: KingChallenge? = null
    ): Boolean {
        if (targetTop == null) {
            return movingTop.rank == 13 || movingTop.wild || PerkId.ANY_ON_EMPTY in perks
        }
        if (!targetTop.faceUp) return false
        if (movingTop.wild || targetTop.wild) return true

        if (PerkId.SWEET_TREAT in perks && movingTop.rank == 1 && targetTop.rank == 1) return true

        val colorOk = if (challenge == KingChallenge.SAME_COLOR_OATH) {
            movingTop.isRed == targetTop.isRed
        } else {
            movingTop.isRed != targetTop.isRed
        }
        val expectedNextRank = if (challenge == KingChallenge.ASCENDING_ORDER) {
            targetTop.rank + 1
        } else {
            targetTop.rank - 1
        }
        val rankOk = movingTop.rank == expectedNextRank ||
            (PerkId.ACE_WRAP in perks && movingTop.rank == 13 && targetTop.rank == 1) ||
            (PerkId.ACE_WRAP in perks && movingTop.rank == 1 && targetTop.rank == 13)
        return colorOk && rankOk
    }

    fun isMovableStack(
        cards: List<Card>,
        startRow: Int,
        perks: List<PerkId>,
        challenge: KingChallenge? = null
    ): Boolean {
        if (startRow !in cards.indices) return false
        if (!cards[startRow].faceUp) return false
        for (i in startRow until cards.lastIndex) {
            if (!canStackOn(cards[i + 1], cards[i], perks, challenge)) return false
        }
        return true
    }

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
        } else if (state.waste.isNotEmpty()) {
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
            val card = state.waste.lastOrNull() ?: return null
            if (!canStackOn(card, destTop, state.perks, state.kingChallenge)) return null
            val newTableau = state.tableau.toMutableList()
            newTableau[targetCol] = destCol + card.copy(faceUp = true)
            return state.copy(
                waste = state.waste.dropLast(1),
                tableau = newTableau
            )
        } else {
            val fromCol = selection.colIndex
            if (fromCol !in state.tableau.indices || fromCol == targetCol || fromCol == state.lockedColumnIndex) return null
            val srcCol = state.tableau[fromCol]
            if (!isMovableStack(srcCol, selection.startRow, state.perks, state.kingChallenge)) return null
            val moving = srcCol.subList(selection.startRow, srcCol.size)
            if (!canStackOn(moving.first(), destTop, state.perks, state.kingChallenge)) return null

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
            state.waste.isNotEmpty()
        } else {
            val col = state.tableau.getOrNull(selection.colIndex) ?: return false
            if (selection.colIndex == state.lockedColumnIndex) return false
            col.isNotEmpty() && selection.startRow == col.lastIndex && col.last().faceUp
        }
    }

    fun moveToHold(state: RunState, selection: Selection): RunState? {
        if (!canMoveToHold(state, selection)) return null
        return if (selection.fromWaste) {
            val card = state.waste.lastOrNull() ?: return null
            state.copy(
                waste = state.waste.dropLast(1),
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
        if (!canStackOn(card, destCol.lastOrNull(), state.perks, state.kingChallenge)) return null
        val newHold = state.holdCards.toMutableList().apply { removeAt(holdIndex) }
        val newTableau = state.tableau.toMutableList()
        newTableau[targetCol] = destCol + card.copy(faceUp = true)
        return state.copy(
            holdCards = newHold,
            tableau = newTableau
        )
    }

    fun useItemOnCard(
        state: RunState,
        item: PowerItemType,
        selection: Selection?
    ): RunState? {
        if (state.phase != Phase.PLAYING) return null
        val count = state.items[item] ?: 0
        if (count <= 0) return null

        val nextItems = state.items.toMutableMap()
        if (count == 1) nextItems.remove(item) else nextItems[item] = count - 1

        if (item == PowerItemType.RESHUFFLE) {
            val pool = (state.stock + state.waste).map { it.copy(faceUp = false) }.shuffled()
            if (pool.isEmpty()) return null
            return state.copy(stock = pool, waste = emptyList(), items = nextItems)
        }

        if (selection == null) return null

        if (item == PowerItemType.DUPLICATE_STACK) {
            if (selection.fromWaste) {
                val top = state.waste.lastOrNull() ?: return null
                val maxExisting = (state.tableau.flatten() + state.stock + state.waste + state.holdCards).maxOfOrNull { it.id } ?: 499
                val nextId = maxOf(state.nextCardId, maxExisting + 1)
                return state.copy(
                    stock = state.stock + top.copy(id = nextId, faceUp = false),
                    nextCardId = nextId + 1,
                    items = nextItems
                )
            }
            val col = selection.colIndex
            if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
            val list = state.tableau[col]
            if (!isMovableStack(list, selection.startRow, state.perks, state.kingChallenge)) return null
            val maxExisting = (state.tableau.flatten() + state.stock + state.waste + state.holdCards).maxOfOrNull { it.id } ?: 499
            val baseId = maxOf(state.nextCardId, maxExisting + 1)
            val cloned = list.subList(selection.startRow, list.size).mapIndexed { idx, c ->
                c.copy(id = baseId + idx, faceUp = false)
            }
            return state.copy(
                stock = state.stock + cloned,
                nextCardId = baseId + cloned.size,
                items = nextItems
            )
        }

        fun transform(c: Card): Card = when (item) {
            PowerItemType.COLOR_FLIP -> c.copy(colorFlipped = !c.colorFlipped)
            PowerItemType.RANK_UP -> c.copy(rank = if (c.rank >= 13) 1 else c.rank + 1)
            PowerItemType.RANK_DOWN -> c.copy(rank = if (c.rank <= 1) 13 else c.rank - 1)
            PowerItemType.TOTEM_GOLD -> c.copy(totem = Totem.GOLD)
            PowerItemType.TOTEM_GLASS -> c.copy(totem = Totem.GLASS)
            PowerItemType.TOTEM_ECHO -> c.copy(totem = Totem.ECHO)
            PowerItemType.TOTEM_IRON -> c.copy(totem = Totem.IRON)
            PowerItemType.TOTEM_MAGIC -> c.copy(totem = Totem.MAGIC)
            PowerItemType.TOTEM_CLONE -> c.copy(totem = Totem.CLONE)
            PowerItemType.TOTEM_LUCKY -> c.copy(totem = Totem.LUCKY)
            PowerItemType.WILD_CARD -> c.copy(wild = true)
            PowerItemType.RESHUFFLE, PowerItemType.DUPLICATE_STACK -> c
        }

        return if (selection.fromWaste) {
            val top = state.waste.lastOrNull() ?: return null
            state.copy(
                waste = state.waste.dropLast(1) + transform(top),
                items = nextItems
            )
        } else {
            val col = selection.colIndex
            if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
            val list = state.tableau[col]
            if (selection.startRow !in list.indices || !list[selection.startRow].faceUp) return null
            val updatedCol = list.toMutableList()
            updatedCol[selection.startRow] = transform(updatedCol[selection.startRow])
            val newTableau = state.tableau.toMutableList()
            newTableau[col] = updatedCol
            state.copy(tableau = newTableau, items = nextItems)
        }
    }

    enum class PaidTableAction(
        val title: String,
        val shortTitle: String,
        val cost: Int
    ) {
        RANK_UP("升一点", "升点", 2),
        COLOR_FLIP("反转红黑", "改色", 2),
        RANK_DOWN("降一点", "降点", 2)
    }

    /**
     * Spend coins directly on the table via the 3 right-hand Switcher stacks
     * (mirrors solitaire(ish): Rank Up, Color Flip, Rank Down).
     */
    fun usePaidTableAction(
        state: RunState,
        action: PaidTableAction,
        selection: Selection?,
        random: Random = Random.Default
    ): RunState? {
        if (state.phase != Phase.PLAYING) return null
        if (state.coins < action.cost) return null
        val effectiveSel = selection ?: if (state.waste.isNotEmpty()) Selection(fromWaste = true) else null
        if (effectiveSel == null) return null

        fun transform(c: Card): Card = when (action) {
            PaidTableAction.RANK_UP -> c.copy(rank = if (c.rank >= 13) 1 else c.rank + 1)
            PaidTableAction.COLOR_FLIP -> c.copy(colorFlipped = !c.colorFlipped)
            PaidTableAction.RANK_DOWN -> c.copy(rank = if (c.rank <= 1) 13 else c.rank - 1)
        }

        return if (effectiveSel.fromWaste) {
            val top = state.waste.lastOrNull() ?: return null
            state.copy(
                coins = state.coins - action.cost,
                waste = state.waste.dropLast(1) + transform(top)
            )
        } else {
            val col = effectiveSel.colIndex
            if (col !in state.tableau.indices || col == state.lockedColumnIndex) return null
            val list = state.tableau[col]
            if (effectiveSel.startRow !in list.indices || !list[effectiveSel.startRow].faceUp) return null
            val updatedCol = list.toMutableList()
            updatedCol[effectiveSel.startRow] = transform(updatedCol[effectiveSel.startRow])
            val newTableau = state.tableau.toMutableList()
            newTableau[col] = updatedCol
            state.copy(coins = state.coins - action.cost, tableau = newTableau)
        }
    }

    /**
     * Extract the longest valid face-up alternating descending tail chain from each column.
     */
    fun extractScoringChains(state: RunState): List<List<Card>> {
        val minLen = if (state.kingChallenge == KingChallenge.SHORT_CHAIN_TAX) 4 else 2
        val chains = mutableListOf<List<Card>>()
        for (col in state.tableau) {
            if (col.isEmpty() || !col.last().faceUp) continue
            var start = col.lastIndex
            while (start > 0 && col[start - 1].faceUp && canStackOn(col[start], col[start - 1], state.perks, state.kingChallenge)) {
                start--
            }
            val chain = col.subList(start, col.size)
            if (chain.size >= minLen) {
                chains.add(chain)
            }
        }
        return chains
    }

    fun calculateScorePreview(state: RunState): ScoreBreakdown {
        val chains = extractScoringChains(state)
        if (chains.isEmpty()) {
            return ScoreBreakdown(
                totalScore = 0.0,
                chainCount = 0,
                maxChainLength = 0,
                baseChips = 0.0,
                flatMult = 1.0,
                xMult = 1.0,
                bonusCoins = 0,
                triggeredPerks = emptyList()
            )
        }

        val triggered = mutableSetOf<PerkId>()
        var totalChips = 0.0
        var flatMult = 1.0 + state.sevenGrowthBonus
        var xMult = 1.0
        var maxLen = 0
        var bonusCoins = 0

        if (PerkId.BIG_TABLE in state.perks && chains.size >= 2) {
            xMult *= 1.4
            triggered.add(PerkId.BIG_TABLE)
        }
        if (PerkId.TRIPLE_TABLE in state.perks && chains.size >= 3) {
            xMult *= 1.65
            triggered.add(PerkId.TRIPLE_TABLE)
        }
        if (PerkId.FULL_HOUSE_FEEL in state.perks) {
            flatMult += chains.size * 0.35
            triggered.add(PerkId.FULL_HOUSE_FEEL)
        }
        if (PerkId.GOLD_MINER in state.perks) {
            bonusCoins += 2
            triggered.add(PerkId.GOLD_MINER)
        }
        val emptyCols = state.tableau.count { it.isEmpty() }
        if (PerkId.EMPTY_COL_CHIPS in state.perks && emptyCols > 0) {
            totalChips += emptyCols * 25.0
            triggered.add(PerkId.EMPTY_COL_CHIPS)
        }
        if (PerkId.EMPTY_COL_MULT in state.perks && emptyCols > 0) {
            flatMult += emptyCols * 0.5
            triggered.add(PerkId.EMPTY_COL_MULT)
        }
        if (PerkId.WASTE_CHIPS in state.perks && state.waste.size >= 5) {
            totalChips += (state.waste.size / 5) * 12.0
            triggered.add(PerkId.WASTE_CHIPS)
        }
        if (PerkId.STOCK_CHIPS in state.perks && state.stock.size >= 5) {
            totalChips += (state.stock.size / 5) * 10.0
            triggered.add(PerkId.STOCK_CHIPS)
        }
        if (PerkId.RICH_MULT in state.perks && state.coins >= 10) {
            flatMult += (state.coins / 10) * 0.3
            triggered.add(PerkId.RICH_MULT)
        }
        if (PerkId.PERK_COUNT_MULT in state.perks && state.perks.isNotEmpty()) {
            flatMult += state.perks.size * 0.2
            triggered.add(PerkId.PERK_COUNT_MULT)
        }
        if (PerkId.CLUTCH_X in state.perks && state.handsLeft == 1) {
            xMult *= 1.8
            triggered.add(PerkId.CLUTCH_X)
        }
        if (PerkId.BOSS_POWER_X in state.perks && state.kingChallenge != null) {
            xMult *= 1.6
            triggered.add(PerkId.BOSS_POWER_X)
        }
        if (PerkId.UNDERDOG_X in state.perks && state.currentScore < state.targetScore * 0.5) {
            xMult *= 1.4
            triggered.add(PerkId.UNDERDOG_X)
        }
        if (PerkId.OVERKILL_X in state.perks && state.items.count { it.value > 0 } >= 3) {
            xMult *= 1.3
            triggered.add(PerkId.OVERKILL_X)
        }

        var diamondCount = 0
        var heartCount = 0
        var spadeCount = 0

        for (chain in chains) {
            maxLen = maxOf(maxLen, chain.size)
            val chainBonus = when {
                chain.size >= 8 -> chain.size * 18.0
                chain.size >= 5 -> chain.size * 12.0
                chain.size >= 3 -> chain.size * 7.0
                else -> 6.0
            }
            totalChips += chainBonus

            if (PerkId.PAIR_MULTI in state.perks && chain.size >= 2) {
                flatMult += 0.4
                triggered.add(PerkId.PAIR_MULTI)
            }
            if (PerkId.SHORT_BURST_MULT in state.perks && chain.size == 2) {
                flatMult += 0.9
                triggered.add(PerkId.SHORT_BURST_MULT)
            }
            if (PerkId.THREE_CHAIN_MULT in state.perks && chain.size >= 3) {
                flatMult += 0.6
                triggered.add(PerkId.THREE_CHAIN_MULT)
            }
            if (PerkId.LONG_CHAIN_PRO in state.perks && chain.size >= 4) {
                flatMult += 1.4
                triggered.add(PerkId.LONG_CHAIN_PRO)
            }
            if (PerkId.CHAIN4_GOLD in state.perks && chain.size >= 4) {
                bonusCoins += 1
                triggered.add(PerkId.CHAIN4_GOLD)
            }
            if (PerkId.FIVE_CHAIN_X in state.perks && chain.size >= 5) {
                xMult *= 1.45
                triggered.add(PerkId.FIVE_CHAIN_X)
            }
            if (PerkId.HIGH_STACK_CHIPS in state.perks && chain.size >= 5) {
                totalChips += 50.0
                triggered.add(PerkId.HIGH_STACK_CHIPS)
            }
            if (PerkId.ULTRA_CHAIN in state.perks && chain.size >= 6) {
                xMult *= 1.8
                triggered.add(PerkId.ULTRA_CHAIN)
            }
            if (PerkId.CHAIN6_GOLD in state.perks && chain.size >= 6) {
                bonusCoins += 3
                triggered.add(PerkId.CHAIN6_GOLD)
            }
            if (PerkId.SEVEN_CHAIN_X in state.perks && chain.size >= 7) {
                xMult *= 2.1
                triggered.add(PerkId.SEVEN_CHAIN_X)
            }
            if (PerkId.EIGHT_CHAIN in state.perks && chain.size >= 8) {
                xMult *= 2.4
                triggered.add(PerkId.EIGHT_CHAIN)
            }
            if (PerkId.NINE_CHAIN_X in state.perks && chain.size >= 9) {
                xMult *= 2.8
                triggered.add(PerkId.NINE_CHAIN_X)
            }
            if (PerkId.LOW_RUN_CHIPS in state.perks && chain.all { it.rank <= 6 }) {
                totalChips += 70.0
                triggered.add(PerkId.LOW_RUN_CHIPS)
            }
            if (PerkId.HIGH_RUN_CHIPS in state.perks && chain.all { it.rank >= 8 }) {
                totalChips += 70.0
                triggered.add(PerkId.HIGH_RUN_CHIPS)
            }
            if (PerkId.KING_ANCHOR in state.perks && chain.first().rank == 13) {
                totalChips += 60.0
                triggered.add(PerkId.KING_ANCHOR)
            }
            if (PerkId.KING_MULT in state.perks && chain.any { it.rank == 13 }) {
                xMult *= 1.25
                triggered.add(PerkId.KING_MULT)
            }
            if (PerkId.KING_CHAIN_MULT in state.perks && chain.any { it.rank == 13 }) {
                flatMult += 0.8
                triggered.add(PerkId.KING_CHAIN_MULT)
            }
            if (PerkId.ACE_MULT in state.perks && chain.any { it.rank == 1 }) {
                xMult *= 1.3
                triggered.add(PerkId.ACE_MULT)
            }
            if (PerkId.ACE_CHAIN_MULT in state.perks && chain.any { it.rank == 1 }) {
                flatMult += 0.8
                triggered.add(PerkId.ACE_CHAIN_MULT)
            }
            if (PerkId.SEVEN_CROWN in state.perks && chain.any { it.rank == 7 }) {
                xMult *= 1.35
                triggered.add(PerkId.SEVEN_CROWN)
            }
            if (PerkId.EVEN_CHAIN_MULT in state.perks && chain.count { it.rank % 2 == 0 } >= 2) {
                flatMult += 0.5
                triggered.add(PerkId.EVEN_CHAIN_MULT)
            }
            if (PerkId.ODD_CHAIN_MULT in state.perks && chain.count { it.rank % 2 == 1 } >= 2) {
                flatMult += 0.5
                triggered.add(PerkId.ODD_CHAIN_MULT)
            }
            val suitSet = chain.map { it.suit }.toSet()
            if (PerkId.SUIT_MIX_MULT in state.perks && suitSet.size >= 3) {
                flatMult += 0.9
                triggered.add(PerkId.SUIT_MIX_MULT)
            }
            if (PerkId.FOUR_SUITS_X in state.perks && suitSet.size >= 4) {
                xMult *= 2.0
                triggered.add(PerkId.FOUR_SUITS_X)
            }
            val suitCounts = chain.groupingBy { it.suit }.eachCount()
            if (PerkId.FLUSH_PAIR_MULT in state.perks && suitCounts.values.any { it >= 2 }) {
                flatMult += 0.6
                triggered.add(PerkId.FLUSH_PAIR_MULT)
            }
            if (PerkId.HEART_X in state.perks && (suitCounts[Suit.HEARTS] ?: 0) >= 2) {
                xMult *= 1.35; triggered.add(PerkId.HEART_X)
            }
            if (PerkId.SPADE_X in state.perks && (suitCounts[Suit.SPADES] ?: 0) >= 2) {
                xMult *= 1.35; triggered.add(PerkId.SPADE_X)
            }
            if (PerkId.DIAMOND_X in state.perks && (suitCounts[Suit.DIAMONDS] ?: 0) >= 2) {
                xMult *= 1.35; triggered.add(PerkId.DIAMOND_X)
            }
            if (PerkId.CLUB_X in state.perks && (suitCounts[Suit.CLUBS] ?: 0) >= 2) {
                xMult *= 1.35; triggered.add(PerkId.CLUB_X)
            }
            val ranksSet = chain.map { it.rank }.toSet()
            if (PerkId.ROYAL_FAMILY_X in state.perks && 11 in ranksSet && 12 in ranksSet && 13 in ranksSet) {
                xMult *= 2.2; triggered.add(PerkId.ROYAL_FAMILY_X)
            }
            if (PerkId.NO_RED_BONUS in state.perks && chain.all { !it.isRed }) {
                xMult *= 1.5
                triggered.add(PerkId.NO_RED_BONUS)
            }
            if (PerkId.NO_BLACK_BONUS in state.perks && chain.all { it.isRed }) {
                xMult *= 1.5
                triggered.add(PerkId.NO_BLACK_BONUS)
            }
            if (PerkId.RAINBOW_MULT in state.perks && chain.size >= 3) {
                val rhythmMatched = if (state.kingChallenge == KingChallenge.SAME_COLOR_OATH) {
                    (0 until chain.lastIndex).all { chain[it].isRed == chain[it + 1].isRed }
                } else {
                    (0 until chain.lastIndex).all { chain[it].isRed != chain[it + 1].isRed }
                }
                if (rhythmMatched) {
                    xMult *= 1.35
                    triggered.add(PerkId.RAINBOW_MULT)
                }
            }

            chain.forEachIndexed { idx, card ->
                val repeats = 1 +
                    (if (idx == 0 && PerkId.HEAD_RETRIGGER in state.perks) { triggered.add(PerkId.HEAD_RETRIGGER); 1 } else 0) +
                    (if (idx == chain.lastIndex && PerkId.TAIL_RETRIGGER in state.perks) { triggered.add(PerkId.TAIL_RETRIGGER); 1 } else 0) +
                    (if (idx == 0 && card.suit == Suit.HEARTS && PerkId.HEART_RETRIGGER in state.perks) { triggered.add(PerkId.HEART_RETRIGGER); 1 } else 0) +
                    (if (idx == chain.lastIndex && card.suit == Suit.SPADES && PerkId.SPADE_RETRIGGER in state.perks) { triggered.add(PerkId.SPADE_RETRIGGER); 1 } else 0) +
                    (if (card.rank == 1 && PerkId.ACE_RETRIGGER in state.perks) { triggered.add(PerkId.ACE_RETRIGGER); 1 } else 0) +
                    (if (card.rank == 2 && PerkId.TWO_RETRIGGER in state.perks) { triggered.add(PerkId.TWO_RETRIGGER); 1 } else 0) +
                    (if (card.rank == 3 && PerkId.THREE_RETRIGGER in state.perks) { triggered.add(PerkId.THREE_RETRIGGER); 1 } else 0) +
                    (if (card.rank == 4 && PerkId.FOUR_RETRIGGER in state.perks) { triggered.add(PerkId.FOUR_RETRIGGER); 1 } else 0) +
                    (if (card.rank == 5 && PerkId.FIVE_RETRIGGER in state.perks) { triggered.add(PerkId.FIVE_RETRIGGER); 1 } else 0) +
                    (if (card.rank == 7 && PerkId.SEVEN_RETRIGGER in state.perks) { triggered.add(PerkId.SEVEN_RETRIGGER); 1 } else 0) +
                    (if (card.rank == 13 && PerkId.KING_RETRIGGER in state.perks) { triggered.add(PerkId.KING_RETRIGGER); 1 } else 0) +
                    (if (card.colorFlipped && PerkId.FLIP_RETRIGGER in state.perks) { triggered.add(PerkId.FLIP_RETRIGGER); 1 } else 0) +
                    (if (card.totem == Totem.ECHO) 1 else 0) +
                    (if (card.totem != null && PerkId.TOTEM_RETRIGGER in state.perks) { triggered.add(PerkId.TOTEM_RETRIGGER); 1 } else 0)

                repeat(repeats) {
                    var chips = card.baseChipValue
                    if ((state.kingChallenge == KingChallenge.RED_TYRANT && card.isRed) ||
                        (state.kingChallenge == KingChallenge.BLACK_TYRANT && !card.isRed)
                    ) {
                        chips *= 0.5
                    }
                    if (idx == 0 && PerkId.FIRST_CARD_CHIPS in state.perks) { chips += 30.0; triggered.add(PerkId.FIRST_CARD_CHIPS) }
                    if (idx == chain.lastIndex && PerkId.LAST_CARD_CHIPS in state.perks) { chips += 30.0; triggered.add(PerkId.LAST_CARD_CHIPS) }
                    // Card totems
                    when (card.totem) {
                        Totem.GOLD -> {
                            chips += 10.0; bonusCoins += 1
                            if (PerkId.GOLD_CARD_X in state.perks) { xMult *= 1.2; triggered.add(PerkId.GOLD_CARD_X) }
                        }
                        Totem.GLASS -> xMult *= 1.35
                        Totem.IRON -> {
                            chips += 20.0
                            if (PerkId.IRON_CARD_X in state.perks) { xMult *= 1.25; triggered.add(PerkId.IRON_CARD_X) }
                        }
                        Totem.ECHO -> {
                            if (PerkId.ECHO_CARD_X in state.perks) { xMult *= 1.25; triggered.add(PerkId.ECHO_CARD_X) }
                        }
                        Totem.MAGIC -> {
                            chips += 8.0
                        }
                        Totem.CLONE -> {
                            chips += 10.0
                        }
                        Totem.LUCKY -> {
                            chips += 6.0
                        }
                        null -> Unit
                    }
                    if (card.totem != null && PerkId.TOTEM_CHIPS in state.perks) {
                        chips += 35.0; triggered.add(PerkId.TOTEM_CHIPS)
                    }
                    // Suit perks
                    when (card.suit) {
                        Suit.HEARTS -> {
                            heartCount++
                            if (PerkId.HEART_WARM in state.perks) { chips += 14.0; triggered.add(PerkId.HEART_WARM) }
                            if (PerkId.HEART_MULT in state.perks) { flatMult += 0.16; triggered.add(PerkId.HEART_MULT) }
                        }
                        Suit.SPADES -> {
                            spadeCount++
                            if (PerkId.SPADE_EDGE in state.perks) { chips += 14.0; triggered.add(PerkId.SPADE_EDGE) }
                            if (PerkId.SPADE_MULT in state.perks) { flatMult += 0.16; triggered.add(PerkId.SPADE_MULT) }
                        }
                        Suit.DIAMONDS -> {
                            diamondCount++
                            if (PerkId.DIAMOND_SHINE in state.perks) { chips += 12.0; triggered.add(PerkId.DIAMOND_SHINE) }
                            if (PerkId.DIAMOND_MULT in state.perks) { flatMult += 0.16; triggered.add(PerkId.DIAMOND_MULT) }
                        }
                        Suit.CLUBS -> {
                            if (PerkId.CLUB_FORT in state.perks) { chips += 14.0; triggered.add(PerkId.CLUB_FORT) }
                            if (PerkId.CLUB_MULT in state.perks) { flatMult += 0.16; triggered.add(PerkId.CLUB_MULT) }
                        }
                    }
                    // Color perks
                    if (card.isRed) {
                        if (PerkId.RED_BOOST in state.perks) { chips += 8.0; triggered.add(PerkId.RED_BOOST) }
                        if (PerkId.RED_CHAIN_MULT in state.perks) { flatMult += 0.08; triggered.add(PerkId.RED_CHAIN_MULT) }
                    } else {
                        if (PerkId.BLACK_BOOST in state.perks) { chips += 8.0; triggered.add(PerkId.BLACK_BOOST) }
                        if (PerkId.BLACK_CHAIN_MULT in state.perks) { flatMult += 0.08; triggered.add(PerkId.BLACK_CHAIN_MULT) }
                    }
                    // Per-rank chips
                    when (card.rank) {
                        1 -> {
                            if (PerkId.RANK_A_CHIPS in state.perks) { chips += 24.0; triggered.add(PerkId.RANK_A_CHIPS) }
                            if (PerkId.ACE_GOLD in state.perks) { bonusCoins += 1; triggered.add(PerkId.ACE_GOLD) }
                            if (PerkId.ACE_COLLECTOR in state.perks) { triggered.add(PerkId.ACE_COLLECTOR) }
                        }
                        2 -> {
                            if (PerkId.RANK_2_CHIPS in state.perks) { chips += 22.0; triggered.add(PerkId.RANK_2_CHIPS) }
                            if (PerkId.TWO_GROWER in state.perks) { triggered.add(PerkId.TWO_GROWER) }
                        }
                        3 -> {
                            if (PerkId.RANK_3_CHIPS in state.perks) { chips += 20.0; triggered.add(PerkId.RANK_3_CHIPS) }
                            if (PerkId.THREE_GROWER in state.perks) { triggered.add(PerkId.THREE_GROWER) }
                        }
                        4 -> {
                            if (PerkId.RANK_4_CHIPS in state.perks) { chips += 20.0; triggered.add(PerkId.RANK_4_CHIPS) }
                            if (PerkId.FOUR_GROWER in state.perks) { triggered.add(PerkId.FOUR_GROWER) }
                        }
                        5 -> {
                            if (PerkId.RANK_5_CHIPS in state.perks) { chips += 20.0; triggered.add(PerkId.RANK_5_CHIPS) }
                            if (PerkId.FIVE_GROWER in state.perks) { triggered.add(PerkId.FIVE_GROWER) }
                        }
                        6 -> {
                            if (PerkId.RANK_6_CHIPS in state.perks) { chips += 20.0; triggered.add(PerkId.RANK_6_CHIPS) }
                            if (PerkId.SIX_GROWER in state.perks) { triggered.add(PerkId.SIX_GROWER) }
                        }
                        7 -> {
                            if (PerkId.RANK_7_CHIPS in state.perks) { chips += 22.0; triggered.add(PerkId.RANK_7_CHIPS) }
                            if (PerkId.SEVEN_MULT in state.perks) { flatMult += 0.5; triggered.add(PerkId.SEVEN_MULT) }
                            if (PerkId.SEVEN_GOLD in state.perks) { bonusCoins += 1; triggered.add(PerkId.SEVEN_GOLD) }
                            if (PerkId.SEVEN_WONDERS in state.perks) { triggered.add(PerkId.SEVEN_WONDERS) }
                        }
                        8 -> {
                            if (PerkId.RANK_8_CHIPS in state.perks) { chips += 22.0; triggered.add(PerkId.RANK_8_CHIPS) }
                            if (PerkId.EIGHT_GROWER in state.perks) { triggered.add(PerkId.EIGHT_GROWER) }
                        }
                        9 -> {
                            if (PerkId.RANK_9_CHIPS in state.perks) { chips += 22.0; triggered.add(PerkId.RANK_9_CHIPS) }
                            if (PerkId.NINE_GROWER in state.perks) { triggered.add(PerkId.NINE_GROWER) }
                        }
                        10 -> {
                            if (PerkId.RANK_10_CHIPS in state.perks) { chips += 24.0; triggered.add(PerkId.RANK_10_CHIPS) }
                            if (PerkId.TEN_MULT in state.perks) { flatMult += 0.35; triggered.add(PerkId.TEN_MULT) }
                            if (PerkId.TEN_GROWER in state.perks) { triggered.add(PerkId.TEN_GROWER) }
                        }
                        13 -> if (PerkId.RANK_K_CHIPS in state.perks) { chips += 28.0; triggered.add(PerkId.RANK_K_CHIPS) }
                    }
                    if (PerkId.FACE_GROWER in state.perks && card.rank in 11..13) {
                        triggered.add(PerkId.FACE_GROWER)
                    }
                    // Group rank perks
                    if (PerkId.LOW_CARD_POWER in state.perks && card.rank in 1..4) {
                        chips *= 2.0; triggered.add(PerkId.LOW_CARD_POWER)
                    }
                    if (PerkId.LOW_MULT in state.perks && card.rank in 1..3) {
                        flatMult += 0.22; triggered.add(PerkId.LOW_MULT)
                    }
                    if (PerkId.ROYAL_CROWN in state.perks && card.rank in 11..13) {
                        chips += 12.0; triggered.add(PerkId.ROYAL_CROWN)
                    }
                    if (PerkId.FACE_MULT in state.perks && card.rank in 11..13) {
                        flatMult += 0.2; triggered.add(PerkId.FACE_MULT)
                    }
                    if (PerkId.TEN_PLUS in state.perks && card.rank >= 10) {
                        chips += 10.0; triggered.add(PerkId.TEN_PLUS)
                    }
                    if (PerkId.MIDDLE_CORE in state.perks && card.rank in 5..8) {
                        chips += 10.0; triggered.add(PerkId.MIDDLE_CORE)
                    }
                    if (PerkId.QUEEN_GRACE in state.perks && card.rank == 12) {
                        chips += 25.0; triggered.add(PerkId.QUEEN_GRACE)
                    }
                    if (PerkId.JACK_SPARK in state.perks && card.rank == 11) {
                        chips += 22.0; triggered.add(PerkId.JACK_SPARK)
                    }
                    if (PerkId.PRIME_MULT in state.perks && card.rank in setOf(2, 3, 5, 7, 11, 13)) {
                        flatMult += 0.18; triggered.add(PerkId.PRIME_MULT)
                    }
                    if (PerkId.EVEN_FLOW in state.perks && card.rank % 2 == 0) {
                        chips += 6.0; flatMult += 0.1; triggered.add(PerkId.EVEN_FLOW)
                    }
                    if (PerkId.ODD_FLOW in state.perks && card.rank % 2 == 1) {
                        chips += 6.0; flatMult += 0.1; triggered.add(PerkId.ODD_FLOW)
                    }
                    if (card.colorFlipped) {
                        if (PerkId.COLOR_FLIP_CHIPS in state.perks) { chips += 40.0; triggered.add(PerkId.COLOR_FLIP_CHIPS) }
                        if (PerkId.FLIP_MASTER in state.perks) { xMult *= 1.5; triggered.add(PerkId.FLIP_MASTER) }
                    }
                    if (PerkId.MIDAS_TOUCH in state.perks && (card.rank == 13 || card.totem == Totem.GOLD)) {
                        bonusCoins += 1; triggered.add(PerkId.MIDAS_TOUCH)
                    }
                    totalChips += chips
                }
            }
        }
        if (PerkId.DIAMOND_SHINE in state.perks && diamondCount >= 3) {
            bonusCoins += diamondCount / 3
        }
        if (PerkId.HEART_GOLD in state.perks && heartCount >= 2) {
            bonusCoins += heartCount / 2; triggered.add(PerkId.HEART_GOLD)
        }
        if (PerkId.SPADE_GOLD in state.perks && spadeCount >= 2) {
            bonusCoins += spadeCount / 2; triggered.add(PerkId.SPADE_GOLD)
        }

        if (PerkId.COMBO_GROWER in state.perks && maxLen >= 4) {
            triggered.add(PerkId.COMBO_GROWER)
        }
        val heightBonusChips = chains.sumOf { heightBonusForLength(it.size) }
        totalChips += heightBonusChips

        val total = floor(totalChips * flatMult * xMult).coerceAtLeast(0.0)
        return ScoreBreakdown(
            totalScore = total,
            chainCount = chains.size,
            maxChainLength = maxLen,
            baseChips = totalChips,
            flatMult = flatMult,
            xMult = xMult,
            bonusCoins = bonusCoins,
            triggeredPerks = triggered.toList(),
            heightBonusChips = heightBonusChips
        )
    }

    /**
     * Real stack-height bonus matching the horizontal dashed lines on the portrait table:
     * 4+ cards -> +20 chips, 6+ cards -> +50 chips, 8+ cards -> +100 chips.
     */
    fun heightBonusForLength(length: Int): Double = when {
        length >= 8 -> 100.0
        length >= 6 -> 50.0
        length >= 4 -> 20.0
        else -> 0.0
    }

    fun submitScoreHand(
        state: RunState,
        meta: MetaProgress,
        random: Random = Random.Default
    ): Triple<RunState, ScoreBreakdown, MetaProgress> {
        if (state.phase != Phase.PLAYING) {
            return Triple(state, calculateScorePreview(state), meta)
        }
        val preview = calculateScorePreview(state)
        val chains = extractScoringChains(state)
        var growthGain = if (PerkId.COMBO_GROWER in state.perks && preview.maxChainLength >= 4) 0.12 else 0.0
        chains.forEach { chain ->
            chain.forEachIndexed { idx, card ->
                val repeats = 1 +
                    (if (idx == 0 && PerkId.HEAD_RETRIGGER in state.perks) 1 else 0) +
                    (if (idx == chain.lastIndex && PerkId.TAIL_RETRIGGER in state.perks) 1 else 0) +
                    (if (idx == 0 && card.suit == Suit.HEARTS && PerkId.HEART_RETRIGGER in state.perks) 1 else 0) +
                    (if (idx == chain.lastIndex && card.suit == Suit.SPADES && PerkId.SPADE_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.rank == 1 && PerkId.ACE_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.rank == 2 && PerkId.TWO_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.rank == 3 && PerkId.THREE_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.rank == 4 && PerkId.FOUR_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.rank == 5 && PerkId.FIVE_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.rank == 7 && PerkId.SEVEN_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.rank == 13 && PerkId.KING_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.colorFlipped && PerkId.FLIP_RETRIGGER in state.perks) 1 else 0) +
                    (if (card.totem == Totem.ECHO) 1 else 0) +
                    (if (card.totem != null && PerkId.TOTEM_RETRIGGER in state.perks) 1 else 0)
                val perTrigger = when (card.rank) {
                    1 -> if (PerkId.ACE_COLLECTOR in state.perks) 0.18 else 0.0
                    2 -> if (PerkId.TWO_GROWER in state.perks) 0.08 else 0.0
                    3 -> if (PerkId.THREE_GROWER in state.perks) 0.09 else 0.0
                    4 -> if (PerkId.FOUR_GROWER in state.perks) 0.10 else 0.0
                    5 -> if (PerkId.FIVE_GROWER in state.perks) 0.11 else 0.0
                    6 -> if (PerkId.SIX_GROWER in state.perks) 0.12 else 0.0
                    7 -> if (PerkId.SEVEN_WONDERS in state.perks) 0.15 else 0.0
                    8 -> if (PerkId.EIGHT_GROWER in state.perks) 0.13 else 0.0
                    9 -> if (PerkId.NINE_GROWER in state.perks) 0.14 else 0.0
                    10 -> if (PerkId.TEN_GROWER in state.perks) 0.15 else 0.0
                    in 11..13 -> if (PerkId.FACE_GROWER in state.perks) 0.08 else 0.0
                    else -> 0.0
                }
                growthGain += perTrigger * repeats
            }
        }
        val genItems = state.items.toMutableMap()
        var genStock = state.stock
        var genNextId = state.nextCardId
        var luckyCoins = 0
        var luckyMult = 0.0
        chains.forEach { ch ->
            ch.forEachIndexed { idx, card ->
                when (card.totem) {
                    Totem.MAGIC -> if (random.nextFloat() < 0.30f) {
                        val rItem = PowerItemType.entries[random.nextInt(PowerItemType.entries.size)]
                        genItems[rItem] = (genItems[rItem] ?: 0) + 1
                    }
                    Totem.CLONE -> if (idx == ch.lastIndex) {
                        genStock = genStock + card.copy(id = genNextId++, faceUp = false, totem = null)
                    }
                    Totem.LUCKY -> if (random.nextFloat() < 0.35f) {
                        luckyCoins += 3
                        luckyMult += 0.35
                    }
                    else -> Unit
                }
            }
        }
        val newSevenGrowth = state.sevenGrowthBonus + growthGain + luckyMult

        val newScore = state.currentScore + preview.totalScore
        val remainingHands = (state.handsLeft - 1).coerceAtLeast(0)
        val unlockedCol = -1
        val updatedMetaBest = meta.copy(
            bestStage = maxOf(meta.bestStage, state.stage),
            bestSingleScore = maxOf(meta.bestSingleScore, preview.totalScore),
            bestChainLength = maxOf(meta.bestChainLength, preview.maxChainLength),
            discoveredPerks = meta.discoveredPerks + state.perks,
            dailyBestScore = if (state.isDaily) maxOf(meta.dailyBestScore, newScore) else meta.dailyBestScore,
            dailyBestStage = if (state.isDaily) maxOf(meta.dailyBestStage, state.stage) else meta.dailyBestStage
        )

        if (newScore >= state.targetScore) {
            val thriftCoins = if (PerkId.THRIFT_BONUS in state.perks) remainingHands * 4 else 0
            val interestCoins = if (PerkId.RICH_INTEREST in state.perks) (state.coins / 10) * 2 else 0
            val ultimatumBonus = when (state.kingChallenge) {
                KingChallenge.HIGH_ULTIMATUM -> 8
                KingChallenge.MISER_TAX -> 6
                else -> 0
            }
            val paydayCoins = if (PerkId.STAGE_PAYDAY in state.perks) 5 else 0
            val bossBounty = if (state.kingChallenge != null && PerkId.BOSS_BOUNTY in state.perks) 10 else 0
            val bossSlayerGrow = if (state.kingChallenge != null && PerkId.BOSS_SLAYER in state.perks) 0.5 else 0.0
            val stageGrow = if (PerkId.STAGE_GROWER in state.perks) 0.18 else 0.0
            val baseClearCoins = 4
            val bossClearCoins = (if (state.kingChallenge != null) 6 else 0) + bossBounty
            val extraBonusCoins = preview.bonusCoins + ultimatumBonus + paydayCoins + luckyCoins
            val stageRewardCoins = baseClearCoins + bossClearCoins + thriftCoins + interestCoins + extraBonusCoins
            val metaGain = 3 + state.stage + (if (state.kingChallenge != null) 5 else 0)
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
                isBoss = state.kingChallenge != null
            )
            val carriedLocked = state.shopOffers.filter { it.locked && !it.purchased }
            val shopOffers = generateShopOffers(state.perks, random, preserved = carriedLocked)
            if (PerkId.START_FULL_HAND in state.perks) {
                val randomItem = PowerItemType.entries[random.nextInt(PowerItemType.entries.size)]
                genItems[randomItem] = (genItems[randomItem] ?: 0) + 1
            }
            val nextItems = genItems
            val nextRerollCost = (3 - meta.starterRerollDiscount - if (PerkId.CHEAP_REROLL in state.perks) 1 else 0).coerceAtLeast(1)
            val next = state.copy(
                currentScore = if (newScore.isFinite()) newScore.coerceAtMost(MAX_FINITE_SCORE) else MAX_FINITE_SCORE,
                handsLeft = remainingHands,
                coins = state.coins + stageRewardCoins,
                totalCoinsEarned = state.totalCoinsEarned + stageRewardCoins,
                totalInterestEarned = state.totalInterestEarned + interestCoins,
                items = nextItems,
                sevenGrowthBonus = newSevenGrowth + bossSlayerGrow + stageGrow,
                nextCardId = genNextId,
                lockedColumnIndex = unlockedCol,
                phase = Phase.SHOP,
                shopOffers = shopOffers,
                rerollCost = nextRerollCost,
                lastEarnedMeta = metaGain,
                bestSingleHandScore = maxOf(state.bestSingleHandScore, preview.totalScore),
                bestChainLength = maxOf(state.bestChainLength, preview.maxChainLength),
                bossesDefeated = state.bossesDefeated + if (state.kingChallenge != null) 1 else 0,
                lastStageReward = stageReward,
                honorCleared18 = state.honorCleared18 || (!state.isEndless && state.stage == 18)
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

        // Remove scored chains and flip newly exposed cards
        val nextTableau = state.tableau.map { col ->
            if (col.isEmpty() || !col.last().faceUp) return@map col
            var start = col.lastIndex
            while (start > 0 && col[start - 1].faceUp && canStackOn(col[start], col[start - 1], state.perks, state.kingChallenge)) {
                start--
            }
            val minLen = if (state.kingChallenge == KingChallenge.SHORT_CHAIN_TAX) 4 else 2
            val len = col.size - start
            if (len >= minLen) {
                val left = col.subList(0, start).toMutableList()
                if (left.isNotEmpty() && !left.last().faceUp) {
                    left[left.lastIndex] = left.last().copy(faceUp = true)
                }
                left
            } else {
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
                stock = genStock,
                nextCardId = genNextId,
                tableau = nextTableau,
                sevenGrowthBonus = newSevenGrowth,
                lockedColumnIndex = unlockedCol,
                phase = Phase.GAME_OVER,
                lastEarnedMeta = consolationMeta,
                bestSingleHandScore = maxOf(state.bestSingleHandScore, preview.totalScore),
                bestChainLength = maxOf(state.bestChainLength, preview.maxChainLength)
            )
            val withHistory = recordRunHistory(gameOverState, updatedMetaBest.copy(metaCoins = updatedMetaBest.metaCoins + consolationMeta))
            val (finalMeta, _) = applyAchievementRewards(gameOverState, withHistory)
            val resolvedPreview = if (luckyCoins > 0) preview.copy(bonusCoins = preview.bonusCoins + luckyCoins) else preview
            return Triple(gameOverState, resolvedPreview, finalMeta)
        }

        var stockLeft = genStock
        var wasteLeft = state.waste
        if (stockLeft.isEmpty() && wasteLeft.isNotEmpty() && PerkId.LUCKY_DRAW in state.perks) {
            stockLeft = wasteLeft.reversed().map { it.copy(faceUp = false) }
            wasteLeft = emptyList()
        }
        val refilled = nextTableau.map { col ->
            if (col.isEmpty() && stockLeft.isNotEmpty()) {
                val top = stockLeft.last().copy(faceUp = true)
                stockLeft = stockLeft.dropLast(1)
                listOf(top)
            } else col
        }

        val handCoins = preview.bonusCoins + luckyCoins
        return Triple(
            state.copy(
                currentScore = newScore,
                handsLeft = remainingHands,
                coins = state.coins + handCoins,
                totalCoinsEarned = state.totalCoinsEarned + handCoins,
                items = genItems,
                stock = stockLeft,
                nextCardId = genNextId,
                waste = wasteLeft,
                tableau = refilled,
                sevenGrowthBonus = newSevenGrowth,
                lockedColumnIndex = unlockedCol,
                bestSingleHandScore = maxOf(state.bestSingleHandScore, preview.totalScore),
                bestChainLength = maxOf(state.bestChainLength, preview.maxChainLength)
            ),
            if (luckyCoins > 0) preview.copy(bonusCoins = preview.bonusCoins + luckyCoins) else preview,
            updatedMetaBest
        )
    }

    fun generateShopOffers(
        ownedPerks: List<PerkId>,
        random: Random = Random.Default,
        preserved: List<ShopOffer> = emptyList()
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
                .filter { it !in ownedPerks && it !in existingPerkIds }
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

    fun openBoosterPack(
        state: RunState,
        packType: BoosterPackType,
        random: Random = Random.Default
    ): Pair<RunState, List<BoosterChoice>>? {
        if (state.phase != Phase.SHOP) return null
        if (state.coins < packType.cost) return null
        val choices: List<BoosterChoice> = when (packType) {
            BoosterPackType.PERK_PACK -> {
                if (state.perks.size >= state.maxPerkSlots) return null
                val pool = PerkId.entries
                    .filter { it !in state.perks }
                    .shuffled(random)
                    .take(3)
                if (pool.isEmpty()) return null
                pool.mapIndexed { idx, perk -> BoosterChoice(id = "bp_perk_${idx}_${perk.name}", perk = perk) }
            }
            BoosterPackType.ITEM_PACK -> {
                val pool = PowerItemType.entries.shuffled(random).take(3)
                pool.mapIndexed { idx, item -> BoosterChoice(id = "bp_item_${idx}_${item.name}", item = item) }
            }
        }
        return state.copy(
            coins = state.coins - packType.cost,
            pendingPackType = packType,
            pendingPackChoices = choices
        ) to choices
    }

    fun claimBoosterChoice(state: RunState, choice: BoosterChoice): RunState? {
        if (state.phase != Phase.SHOP) return null
        return when {
            choice.perk != null -> {
                if (choice.perk in state.perks) return null
                if (choice.perk == PerkId.EXTRA_PERK_SLOT) {
                    state.copy(
                        perks = state.perks + choice.perk,
                        maxPerkSlots = state.maxPerkSlots + 1,
                        pendingPackType = null,
                        pendingPackChoices = emptyList()
                    )
                } else if (state.perks.size < state.maxPerkSlots) {
                    val extraHand = if (choice.perk == PerkId.EXTRA_HAND) 1 else 0
                    val nextReroll = if (choice.perk == PerkId.CHEAP_REROLL) {
                        (state.rerollCost - 1).coerceAtLeast(1)
                    } else state.rerollCost
                    state.copy(
                        perks = state.perks + choice.perk,
                        maxHands = state.maxHands + extraHand,
                        rerollCost = nextReroll,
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
                    items = nextItems,
                    pendingPackType = null,
                    pendingPackChoices = emptyList()
                )
            }
            else -> null
        }
    }

    fun skipBoosterPack(state: RunState, packType: BoosterPackType): RunState {
        if (state.phase != Phase.SHOP) return state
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
            if (offer.perk in state.perks) return null
            if (state.perks.size >= state.maxPerkSlots && offer.perk != PerkId.EXTRA_PERK_SLOT) return null
            val extraHand = if (offer.perk == PerkId.EXTRA_HAND) 1 else 0
            val extraSlot = if (offer.perk == PerkId.EXTRA_PERK_SLOT) 1 else 0
            val nextReroll = if (offer.perk == PerkId.CHEAP_REROLL) {
                (state.rerollCost - 1).coerceAtLeast(1)
            } else state.rerollCost
            state.copy(
                coins = state.coins - offer.cost,
                cardsBought = state.cardsBought + 1,
                perks = state.perks + offer.perk,
                maxHands = state.maxHands + extraHand,
                maxPerkSlots = state.maxPerkSlots + extraSlot,
                rerollCost = nextReroll,
                shopOffers = nextOffers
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

    fun rerollShop(state: RunState, random: Random = Random.Default): RunState? {
        if (state.phase != Phase.SHOP || state.coins < state.rerollCost) return null
        val step = if (PerkId.CHEAP_REROLL in state.perks) 1 else 2
        val kept = state.shopOffers.filter { it.locked && !it.purchased }
        return state.copy(
            coins = state.coins - state.rerollCost,
            rerollCost = state.rerollCost + step,
            shopOffers = generateShopOffers(state.perks, random, preserved = kept)
        )
    }

    fun advanceToNextStage(state: RunState, random: Random = Random.Default): RunState {
        if (state.phase != Phase.SHOP) return state
        val carriedLocked = state.shopOffers.filter { it.locked && !it.purchased }
        val next = state.copy(
            stage = state.stage + 1,
            phase = Phase.PLAYING,
            pendingPackType = null,
            pendingPackChoices = emptyList(),
            shopOffers = carriedLocked
        )
        return dealStageBoard(next, random)
    }

    /**
     * Skips the upcoming non-Boss stage (Skip Blind), awarding +4 bonus coins and jumping
     * directly to the stage after it. Boss stages (multiples of 3) cannot be skipped.
     */
    fun skipToNextStage(state: RunState, random: Random = Random.Default): RunState? {
        if (state.phase != Phase.SHOP) return null
        val nextStage = state.stage + 1
        if (nextStage % 3 == 0) return null
        val carriedLocked = state.shopOffers.filter { it.locked && !it.purchased }
        val next = state.copy(
            stage = nextStage + 1,
            coins = state.coins + 4,
            totalCoinsEarned = state.totalCoinsEarned + 4,
            phase = Phase.PLAYING,
            shopOffers = carriedLocked
        )
        return dealStageBoard(next, random)
    }

    /**
     * Marks a Stage 18-cleared run as continuing into Endless mode.
     */
    fun continueEndless(state: RunState): RunState =
        state.copy(isEndless = true)

    /**
     * Finishes a Stage 18-cleared run with Honor Victory, recording run history and awarding bonus meta tokens.
     */
    fun finishHonorRun(state: RunState, meta: MetaProgress): Pair<RunState, MetaProgress> {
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
        val canRecycle = state.waste.isNotEmpty() && state.coins >= nextReshuffleCost(state)
        if (canRecycle) return true

        val wasteCard = state.waste.lastOrNull()
        if (wasteCard != null) {
            for (c in state.tableau.indices) {
                if (c == state.lockedColumnIndex) continue
                if (canStackOn(wasteCard, state.tableau[c].lastOrNull(), state.perks, state.kingChallenge)) return true
            }
        }
        for (holdCard in state.holdCards) {
            for (c in state.tableau.indices) {
                if (c == state.lockedColumnIndex) continue
                if (canStackOn(holdCard, state.tableau[c].lastOrNull(), state.perks, state.kingChallenge)) return true
            }
        }
        for (srcCol in state.tableau.indices) {
            if (srcCol == state.lockedColumnIndex) continue
            val col = state.tableau[srcCol]
            for (r in col.indices) {
                if (!isMovableStack(col, r, state.perks, state.kingChallenge)) continue
                val card = col[r]
                for (dstCol in state.tableau.indices) {
                    if (dstCol == srcCol || dstCol == state.lockedColumnIndex) continue
                    if (canStackOn(card, state.tableau[dstCol].lastOrNull(), state.perks, state.kingChallenge)) return true
                }
            }
        }
        return false
    }

    fun evaluateAchievements(state: RunState, meta: MetaProgress): Set<String> {
        val set = meta.unlockedAchievements.toMutableSet()
        if (state.stage >= 1 && state.phase == Phase.SHOP) set.add("FIRST_STAGE")
        if (state.stage >= 5 || meta.bestStage >= 5) set.add("STAGE_5")
        if (state.stage >= 10 || meta.bestStage >= 10) set.add("STAGE_10")
        if (state.bestChainLength >= 6 || meta.bestChainLength >= 6) set.add("CHAIN_6")
        if (state.bestChainLength >= 8 || meta.bestChainLength >= 8) set.add("CHAIN_8")
        if (state.bestChainLength >= 10 || meta.bestChainLength >= 10) set.add("CHAIN_10")
        if (state.bestSingleHandScore >= 1000.0 || meta.bestSingleScore >= 1000.0) set.add("SCORE_1000")
        if (state.bestSingleHandScore >= 3000.0 || meta.bestSingleScore >= 3000.0) set.add("SCORE_3000")
        if (state.bossesDefeated >= 1) set.add("BOSS_1")
        if (state.bossesDefeated >= 3) set.add("BOSS_3")
        val totalDiscovered = (meta.discoveredPerks + state.perks).size
        if (totalDiscovered >= 10) set.add("PERKS_10")
        if (totalDiscovered >= 30) set.add("PERKS_30")
        if (state.coins >= 25) set.add("RICH_25")
        if (state.shopOffers.count { it.locked && !it.purchased } >= 2) set.add("FULL_LOCK")
        return set
    }

    /**
     * Returns the best legal move hint (prioritizes uncovering face-down cards and building longer chains).
     */
    fun findHintMove(state: RunState): HintMove? {
        var bestHint: HintMove? = null
        var bestPriority = Int.MIN_VALUE

        // 1. Tableau-to-tableau moves
        for (srcCol in state.tableau.indices) {
            if (srcCol == state.lockedColumnIndex) continue
            val col = state.tableau[srcCol]
            for (r in col.indices) {
                if (!isMovableStack(col, r, state.perks, state.kingChallenge)) continue
                val moving = col[r]
                val exposesFaceDown = r > 0 && !col[r - 1].faceUp
                val emptiesCol = r == 0
                for (dstCol in state.tableau.indices) {
                    if (dstCol == srcCol || dstCol == state.lockedColumnIndex) continue
                    val dstTop = state.tableau[dstCol].lastOrNull()
                    if (!canStackOn(moving, dstTop, state.perks, state.kingChallenge)) continue
                    // Skip useless king-to-empty-column shuffling
                    if (emptiesCol && dstTop == null) continue
                    val priority = (if (exposesFaceDown) 30 else 0) +
                        (if (dstTop != null) 15 else 0) +
                        (col.size - r) * 2 +
                        state.tableau[dstCol].size
                    if (priority > bestPriority) {
                        bestPriority = priority
                        bestHint = HintMove(Selection(fromWaste = false, colIndex = srcCol, startRow = r), dstCol)
                    }
                }
            }
        }

        // 2. Waste-to-tableau moves
        val wasteTop = state.waste.lastOrNull()
        if (wasteTop != null) {
            for (dstCol in state.tableau.indices) {
                if (dstCol == state.lockedColumnIndex) continue
                val dstTop = state.tableau[dstCol].lastOrNull()
                if (!canStackOn(wasteTop, dstTop, state.perks, state.kingChallenge)) continue
                val priority = (if (dstTop != null) 22 else 8) + state.tableau[dstCol].size
                if (priority > bestPriority) {
                    bestPriority = priority
                    bestHint = HintMove(Selection(fromWaste = true), dstCol)
                }
            }
        }
        return bestHint
    }

    fun achievementRewardCoins(id: String): Int = when (id) {
        "FIRST_STAGE", "CLASSIC_FIRST_WIN" -> 3
        "CHAIN_6", "PERKS_10", "FULL_LOCK", "CLASSIC_DRAW3_WIN" -> 4
        "STAGE_5", "CHAIN_8", "SCORE_1000", "BOSS_1", "RICH_25", "CLASSIC_SPEED_3M" -> 5
        "PERKS_30", "CLASSIC_WIN_5" -> 6
        "STAGE_10", "CHAIN_10", "SCORE_3000", "BOSS_3" -> 8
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
        "FULL_LOCK" -> "精打细算"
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

    fun upgradeMeta(meta: MetaProgress, kind: String): MetaProgress? {
        return when (kind) {
            "slot" -> {
                val cost = 20 + meta.extraPerkSlotLevel * 20
                if (meta.extraPerkSlotLevel >= 2 || meta.metaCoins < cost) null
                else meta.copy(metaCoins = meta.metaCoins - cost, extraPerkSlotLevel = meta.extraPerkSlotLevel + 1)
            }
            "flip" -> {
                val cost = 15 + meta.starterFlipLevel * 15
                if (meta.starterFlipLevel >= 2 || meta.metaCoins < cost) null
                else meta.copy(metaCoins = meta.metaCoins - cost, starterFlipLevel = meta.starterFlipLevel + 1)
            }
            "coin" -> {
                val cost = 12 + meta.starterCoinLevel * 12
                if (meta.starterCoinLevel >= 3 || meta.metaCoins < cost) null
                else meta.copy(metaCoins = meta.metaCoins - cost, starterCoinLevel = meta.starterCoinLevel + 1)
            }
            "hand" -> {
                val cost = 14 + meta.starterHandLevel * 16
                if (meta.starterHandLevel >= 2 || meta.metaCoins < cost) null
                else meta.copy(metaCoins = meta.metaCoins - cost, starterHandLevel = meta.starterHandLevel + 1)
            }
            "reroll" -> {
                val cost = 10 + meta.starterRerollDiscountLevel * 12
                if (meta.starterRerollDiscountLevel >= 2 || meta.metaCoins < cost) null
                else meta.copy(metaCoins = meta.metaCoins - cost, starterRerollDiscountLevel = meta.starterRerollDiscountLevel + 1)
            }
            "rankup" -> {
                val cost = 8 + meta.starterRankUpLevel * 10
                if (meta.starterRankUpLevel >= 2 || meta.metaCoins < cost) null
                else meta.copy(metaCoins = meta.metaCoins - cost, starterRankUpLevel = meta.starterRankUpLevel + 1)
            }
            else -> null
        }
    }

    fun sellPerk(state: RunState, perk: PerkId, meta: MetaProgress = MetaProgress()): RunState? {
        if (perk !in state.perks) return null
        val nextMaxSlots = if (perk == PerkId.EXTRA_PERK_SLOT) (state.maxPerkSlots - 1).coerceAtLeast(1) else state.maxPerkSlots
        if (perk == PerkId.EXTRA_PERK_SLOT && state.perks.size - 1 > nextMaxSlots) return null
        val refund = (perk.cost / 2).coerceAtLeast(2)
        val nextMaxHands = if (perk == PerkId.EXTRA_HAND) (state.maxHands - 1).coerceAtLeast(2) else state.maxHands
        val baseShopReroll = (3 - meta.starterRerollDiscount).coerceAtLeast(1)
        val nextReroll = if (perk == PerkId.CHEAP_REROLL && state.phase == Phase.SHOP) {
            if (meta.starterRerollDiscount >= 2 && state.rerollCost <= 1) {
                state.rerollCost
            } else {
                (state.rerollCost + 1).coerceAtLeast(baseShopReroll)
            }
        } else {
            state.rerollCost
        }
        return state.copy(
            perks = state.perks - perk,
            coins = state.coins + refund,
            totalCoinsEarned = state.totalCoinsEarned + refund,
            cardsSold = state.cardsSold + 1,
            maxHands = nextMaxHands,
            handsLeft = state.handsLeft.coerceAtMost(nextMaxHands),
            maxPerkSlots = nextMaxSlots,
            rerollCost = nextReroll
        )
    }

    /**
     * Anti-deadlock action when no scoring chain exists (e.g., Short Chain Tax):
     * consumes 1 hand, recycles stock + waste + tableau face-up cards, and deals a fresh board.
     */
    fun redrawBoardOnZeroScore(
        state: RunState,
        meta: MetaProgress,
        random: Random = Random.Default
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
        val pool = (state.stock + state.waste + state.holdCards + state.tableau.flatten())
            .map { it.copy(faceUp = false) }
            .shuffled(random)
        var cursor = 0
        val cols = MutableList(6) { mutableListOf<Card>() }
        for (c in 0 until 6) {
            val count = (2 + (c % 2)).coerceAtMost(pool.size - cursor)
            for (r in 0 until count) {
                cols[c].add(pool[cursor++].copy(faceUp = r == count - 1))
            }
        }
        val nextStock = if (cursor < pool.size) pool.subList(cursor, pool.size) else emptyList()
        return state.copy(
            handsLeft = remainingHands,
            stock = nextStock,
            waste = emptyList(),
            holdCards = emptyList(),
            tableau = cols.map { it.toList() },
            lockedColumnIndex = -1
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
        PerkId.BOSS_SLAYER -> 1 to "每击败 1 位国王成长"
        PerkId.STAGE_PAYDAY -> 1 to "每过 1 个关卡触发"
        PerkId.STAGE_GROWER -> 1 to "每过 1 个关卡成长"
        else -> null
    }

    fun formatScore(score: Double): String {
        val v = abs(score)
        return when {
            v >= 10_000_000.0 -> String.format(java.util.Locale.US, "%.2e", score)
            v >= 1_000_000.0 -> String.format(java.util.Locale.US, "%.2fm", score / 1_000_000.0)
            v >= 10_000.0 -> String.format(java.util.Locale.US, "%.2fk", score / 1_000.0)
            else -> String.format(java.util.Locale.US, "%,d", score.roundToLong())
        }
    }

    fun formatMult(mult: Double): String {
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
