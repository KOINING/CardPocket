package com.koining.cardpocket.security

import com.koining.cardpocket.data.VaultSettings

/**
 * Escalating brute-force cooldown guard for master password unlock:
 * - Every 5 consecutive failures triggers an escalating lockout:
 *   5 fails -> 30s, 10 fails -> 60s (1m), 15+ fails -> 300s (5m).
 */
object LockoutGuard {
    const val ATTEMPTS_PER_STAGE = 5
    private val stageDurationsSeconds = longArrayOf(30L, 60L, 300L)

    fun remainingCooldownSeconds(
        settings: VaultSettings,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val diff = settings.lockoutUntilMillis - nowMillis
        if (diff <= 0L) return 0L
        return (diff + 999L) / 1000L
    }

    fun recordFailedAttempt(
        settings: VaultSettings,
        nowMillis: Long = System.currentTimeMillis()
    ): VaultSettings {
        val newAttempts = settings.failedUnlockAttempts + 1
        return if (newAttempts % ATTEMPTS_PER_STAGE == 0) {
            val stageIdx = (newAttempts / ATTEMPTS_PER_STAGE - 1)
                .coerceIn(0, stageDurationsSeconds.lastIndex)
            val cooldownMs = stageDurationsSeconds[stageIdx] * 1000L
            settings.copy(
                failedUnlockAttempts = newAttempts,
                lockoutUntilMillis = nowMillis + cooldownMs
            )
        } else {
            settings.copy(failedUnlockAttempts = newAttempts)
        }
    }

    fun resetOnSuccess(settings: VaultSettings): VaultSettings =
        if (settings.failedUnlockAttempts == 0 && settings.lockoutUntilMillis == 0L) {
            settings
        } else {
            settings.copy(
                failedUnlockAttempts = 0,
                lockoutUntilMillis = 0L
            )
        }

    fun formatCooldownText(remainingSeconds: Long): String {
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        return if (mins > 0) {
            "主密码连续输错次数过多，请 ${mins} 分 ${secs} 秒后再试"
        } else {
            "主密码连续输错次数过多，请 ${secs} 秒后再试"
        }
    }
}
