package com.koining.cardpocket.data

import com.koining.cardpocket.security.EncryptedPayload
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ItemType(val displayName: String) {
    BANK_CARD("银行卡"),
    ACCOUNT("账号密码"),
    CUSTOM_CARD("证件与卡片")
}

@Serializable
enum class CardColorTheme(val displayName: String) {
    SAPPHIRE("深海蓝"),
    OBSIDIAN("曜石黑"),
    EMERALD("翡翠绿"),
    AMBER_GOLD("琥珀金"),
    CRIMSON("绯红金"),
    AURORA_PURPLE("极光紫")
}

@Serializable
data class CustomField(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "",
    val value: String = "",
    val isSensitive: Boolean = false
)

@Serializable
data class AttachmentMeta(
    val id: String,
    val label: String = "证件照",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class BankCardData(
    val bankName: String = "",
    val cardNetwork: String = "",
    val cardCategory: String = "储蓄卡",
    val cardNumber: String = "",
    val holderName: String = "",
    val expiryDate: String = "",
    val cvv: String = "",
    val pin: String = "",
    val billingDay: String = "",
    val repaymentDay: String = "",
    val colorTheme: CardColorTheme = CardColorTheme.SAPPHIRE
)

@Serializable
data class AccountData(
    val serviceName: String = "",
    val websiteUrl: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val totpSecret: String = "",
    val recoveryNote: String = ""
)

@Serializable
data class CustomCardData(
    val categoryLabel: String = "证件/会员卡",
    val identifierNumber: String = "",
    val fields: List<CustomField> = emptyList()
)

@Serializable
data class VaultItem(
    val id: String = UUID.randomUUID().toString(),
    val type: ItemType,
    val title: String,
    val subtitle: String = "",
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val notes: String = "",
    val bankCard: BankCardData? = null,
    val account: AccountData? = null,
    val customCard: CustomCardData? = null,
    val attachments: List<AttachmentMeta> = emptyList(),
    val deletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isTrashed: Boolean get() = deletedAt != null
}

@Serializable
data class VaultData(
    val version: Int = 1,
    val items: List<VaultItem> = emptyList()
)

@Serializable
data class VaultSettings(
    val autoLockMinutes: Int = 3,
    val preventScreenshots: Boolean = true,
    val lockOnBackground: Boolean = true,
    val biometricEnabled: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val lastBackupAt: Long = 0L,
    val changesSinceLastBackup: Int = 0,
    val failedUnlockAttempts: Int = 0,
    val lockoutUntilMillis: Long = 0L
)

@Serializable
data class VaultBackupEnvelope(
    val app: String = "CardPocket",
    val formatVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val payload: EncryptedPayload
)

object SampleDataProvider {
    fun createSampleItems(): List<VaultItem> {
        val now = System.currentTimeMillis()
        return listOf(
            VaultItem(
                type = ItemType.BANK_CARD,
                title = "招商银行 一卡通",
                subtitle = "工资卡 · 储蓄卡",
                tags = listOf("常用", "工资"),
                isFavorite = true,
                notes = "开户行：北京中关村支行（示例数据，可随时修改或删除）",
                bankCard = BankCardData(
                    bankName = "招商银行",
                    cardCategory = "储蓄卡",
                    cardNumber = "6214830188886621",
                    holderName = "ZHANG SAN",
                    expiryDate = "08/29",
                    cvv = "",
                    pin = "123456",
                    colorTheme = CardColorTheme.CRIMSON
                ),
                createdAt = now,
                updatedAt = now
            ),
            VaultItem(
                type = ItemType.BANK_CARD,
                title = "中国银行 全币种白金卡",
                subtitle = "海淘/出行 · 信用卡",
                tags = listOf("信用卡", "海淘"),
                isFavorite = true,
                notes = "免年费政策：每年消费满 5 笔",
                bankCard = BankCardData(
                    bankName = "中国银行",
                    cardCategory = "信用卡",
                    cardNumber = "4563510099124408",
                    holderName = "ZHANG SAN",
                    expiryDate = "02/27",
                    cvv = "839",
                    pin = "654321",
                    billingDay = "15日",
                    repaymentDay = "05日",
                    colorTheme = CardColorTheme.OBSIDIAN
                ),
                createdAt = now - 1000,
                updatedAt = now - 1000
            ),
            VaultItem(
                type = ItemType.BANK_CARD,
                title = "建设银行 龙卡储蓄卡",
                subtitle = "日常备用 · 储蓄卡",
                tags = listOf("备用", "储蓄"),
                isFavorite = false,
                notes = "日常水电煤自动代扣卡",
                bankCard = BankCardData(
                    bankName = "中国建设银行",
                    cardCategory = "储蓄卡",
                    cardNumber = "6217000010089912",
                    holderName = "ZHANG SAN",
                    expiryDate = "06/30",
                    colorTheme = CardColorTheme.SAPPHIRE
                ),
                createdAt = now - 1500,
                updatedAt = now - 1500
            ),
            VaultItem(
                type = ItemType.ACCOUNT,
                title = "GitHub 开发者账号",
                subtitle = "dev@example.com",
                tags = listOf("工作", "开发"),
                isFavorite = true,
                notes = "已开启两步验证，支持实时生成 6 位 TOTP 动态码",
                account = AccountData(
                    serviceName = "GitHub",
                    websiteUrl = "https://github.com",
                    username = "koining_dev",
                    email = "dev@example.com",
                    phone = "13800138000",
                    password = "Cp#9xK2!mQ7vL4@n",
                    totpSecret = "JBSWY3DPEHPK3PXP",
                    recoveryNote = "2FA Recovery: 84F2-9A1C"
                ),
                createdAt = now - 2000,
                updatedAt = now - 2000
            ),
            VaultItem(
                type = ItemType.CUSTOM_CARD,
                title = "家庭 Wi-Fi 与门禁信息",
                subtitle = "居家常用",
                tags = listOf("家庭", "常用"),
                isFavorite = false,
                notes = "路由器管理后台地址 192.168.1.1",
                customCard = CustomCardData(
                    categoryLabel = "安全笔记",
                    identifierNumber = "Home_5G_Mesh",
                    fields = listOf(
                        CustomField(label = "Wi-Fi 密码", value = "Home@2026#Safe", isSensitive = true),
                        CustomField(label = "门禁卡号", value = "A-0419-8820", isSensitive = false),
                        CustomField(label = "物业电话", value = "400-800-1234", isSensitive = false)
                    )
                ),
                createdAt = now - 3000,
                updatedAt = now - 3000
            )
        )
    }
}
