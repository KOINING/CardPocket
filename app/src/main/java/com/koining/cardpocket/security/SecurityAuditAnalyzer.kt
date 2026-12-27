package com.koining.cardpocket.security

import com.koining.cardpocket.data.ItemType
import com.koining.cardpocket.data.VaultItem

enum class AuditSeverity(val label: String) {
    HIGH("高风险"),
    MEDIUM("建议优化"),
    LOW("安全提示")
}

enum class AuditIssueType(val label: String) {
    WEAK_PASSWORD("弱密码"),
    REUSED_PASSWORD("重复密码"),
    WEAK_CARD_PIN("简单银行卡密码"),
    MISSING_2FA("未配置 2FA 动态码")
}

data class SecurityAuditIssue(
    val itemId: String,
    val itemTitle: String,
    val itemType: ItemType,
    val issueType: AuditIssueType,
    val severity: AuditSeverity,
    val description: String
)

data class SecurityAuditReport(
    val score: Int,
    val ratingLabel: String,
    val totalAccounts: Int,
    val weakPasswordCount: Int,
    val reusedPasswordCount: Int,
    val weakPinCount: Int,
    val missing2FaCount: Int,
    val issues: List<SecurityAuditIssue>
)

object SecurityAuditAnalyzer {
    private val trivialPins = setOf(
        "000000", "111111", "222222", "333333", "444444",
        "555555", "666666", "777777", "888888", "999999",
        "123456", "654321", "123123", "112233", "0000", "1234", "4321"
    )

    fun analyze(items: List<VaultItem>): SecurityAuditReport {
        val activeItems = items.filterNot { it.isTrashed }
        val issues = mutableListOf<SecurityAuditIssue>()

        val accountEntries = activeItems.mapNotNull { item ->
            when {
                item.type == ItemType.ACCOUNT && item.account != null ->
                    Triple(item, item.account.password, item.account.totpSecret)
                item.type == ItemType.GOOGLE_ACCOUNT && item.googleAccount != null ->
                    Triple(item, item.googleAccount.password, item.googleAccount.totpSecret)
                else -> null
            }
        }
        val passwordGroups = mutableMapOf<String, MutableList<VaultItem>>()

        var weakPasswordCount = 0
        var missing2FaCount = 0
        var weakPinCount = 0

        for ((item, pwd, totpSecret) in accountEntries) {
            if (pwd.isNotEmpty()) {
                passwordGroups.getOrPut(pwd) { mutableListOf() }.add(item)
                val strength = PasswordUtils.evaluateStrength(pwd)
                if (strength == PasswordStrength.WEAK || strength == PasswordStrength.FAIR) {
                    weakPasswordCount++
                    issues += SecurityAuditIssue(
                        itemId = item.id,
                        itemTitle = item.title,
                        itemType = item.type,
                        issueType = AuditIssueType.WEAK_PASSWORD,
                        severity = if (strength == PasswordStrength.WEAK) AuditSeverity.HIGH else AuditSeverity.MEDIUM,
                        description = "密码强度为「${strength.label}」，建议使用内置生成器替换为 16 位以上强密码"
                    )
                }
            }
            if (totpSecret.isBlank()) {
                missing2FaCount++
                issues += SecurityAuditIssue(
                    itemId = item.id,
                    itemTitle = item.title,
                    itemType = item.type,
                    issueType = AuditIssueType.MISSING_2FA,
                    severity = AuditSeverity.LOW,
                    description = "尚未绑定 TOTP 两步验证密钥，建议为重要账号开启 2FA"
                )
            }
        }

        var reusedPasswordCount = 0
        for ((_, group) in passwordGroups) {
            if (group.size > 1) {
                reusedPasswordCount += group.size
                val peerTitles = group.map { it.title }
                for (item in group) {
                    val others = peerTitles.filterNot { it == item.title }.take(2).joinToString("、")
                    issues += SecurityAuditIssue(
                        itemId = item.id,
                        itemTitle = item.title,
                        itemType = item.type,
                        issueType = AuditIssueType.REUSED_PASSWORD,
                        severity = AuditSeverity.HIGH,
                        description = "与「$others」等共 ${group.size} 个账号共用相同密码，存在撞库风险"
                    )
                }
            }
        }

        // Check trivial bank card PINs
        for (item in activeItems) {
            val pin = item.bankCard?.pin?.trim().orEmpty()
            if (pin.isNotEmpty() && (pin in trivialPins || pin.toSet().size == 1)) {
                weakPinCount++
                issues += SecurityAuditIssue(
                    itemId = item.id,
                    itemTitle = item.title,
                    itemType = item.type,
                    issueType = AuditIssueType.WEAK_CARD_PIN,
                    severity = AuditSeverity.MEDIUM,
                    description = "银行卡密码过于简单（连续或重复数字），建议修改为无规律组合"
                )
            }
        }

        val penalty = (weakPasswordCount * 16) +
            (reusedPasswordCount * 12) +
            (weakPinCount * 8) +
            (missing2FaCount * 3)

        val score = (100 - penalty).coerceIn(0, 100)
        val rating = when {
            score >= 90 -> "极佳"
            score >= 75 -> "良好"
            score >= 55 -> "需改善"
            else -> "存在风险"
        }

        val sortedIssues = issues.sortedBy { it.severity.ordinal }
        return SecurityAuditReport(
            score = score,
            ratingLabel = rating,
            totalAccounts = accountEntries.size,
            weakPasswordCount = weakPasswordCount,
            reusedPasswordCount = reusedPasswordCount,
            weakPinCount = weakPinCount,
            missing2FaCount = missing2FaCount,
            issues = sortedIssues
        )
    }
}
