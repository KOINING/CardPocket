package com.koining.cardpocket.ui.controllers

import com.koining.cardpocket.data.LedgerEntry
import com.koining.cardpocket.data.PrepaidCardItem
import com.koining.cardpocket.data.PrepaidCardRecord
import com.koining.cardpocket.data.SubscriptionItem
import com.koining.cardpocket.security.ToolsCalculator

/**
 * Domain controller encapsulating pure CRUD transformations for Subscriptions,
 * Prepaid Cards, and Ledger entries independently of VaultViewModel.
 */
object ToolsDataController {

    fun upsertSubscription(
        current: List<SubscriptionItem>,
        item: SubscriptionItem,
        nowMillis: Long = System.currentTimeMillis()
    ): List<SubscriptionItem> {
        val stamped = item.copy(updatedAt = nowMillis)
        return if (current.any { it.id == item.id }) {
            current.map { if (it.id == item.id) stamped else it }
        } else {
            listOf(stamped) + current
        }
    }

    fun deleteSubscription(current: List<SubscriptionItem>, id: String): List<SubscriptionItem> =
        current.filterNot { it.id == id }

    fun renewSubscription(
        current: List<SubscriptionItem>,
        id: String,
        nowMillis: Long = System.currentTimeMillis()
    ): List<SubscriptionItem> = current.map { sub ->
        if (sub.id == id) {
            sub.copy(
                nextBillingDate = ToolsCalculator.advanceBillingDate(sub.nextBillingDate, sub.cycle),
                updatedAt = nowMillis
            )
        } else {
            sub
        }
    }

    fun upsertPrepaidCard(
        current: List<PrepaidCardItem>,
        item: PrepaidCardItem,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PrepaidCardItem> {
        val stamped = item.copy(updatedAt = nowMillis)
        return if (current.any { it.id == item.id }) {
            current.map { if (it.id == item.id) stamped else it }
        } else {
            listOf(stamped) + current
        }
    }

    fun deletePrepaidCard(current: List<PrepaidCardItem>, id: String): List<PrepaidCardItem> =
        current.filterNot { it.id == id }

    fun adjustPrepaidCardBalance(
        current: List<PrepaidCardItem>,
        id: String,
        delta: Double,
        note: String,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PrepaidCardItem> = current.map { card ->
        if (card.id == id) {
            val newBalance = (card.balance + delta).coerceAtLeast(0.0)
            val newInitial = if (delta > 0 && newBalance > card.initialBalance) {
                newBalance
            } else {
                card.initialBalance.coerceAtLeast(newBalance)
            }
            val record = PrepaidCardRecord(delta = delta, note = note.trim())
            card.copy(
                balance = newBalance,
                initialBalance = newInitial,
                records = (listOf(record) + card.records).take(30),
                updatedAt = nowMillis
            )
        } else {
            card
        }
    }

    fun upsertLedgerEntry(
        current: List<LedgerEntry>,
        entry: LedgerEntry
    ): List<LedgerEntry> = if (current.any { it.id == entry.id }) {
        current.map { if (it.id == entry.id) entry else it }
    } else {
        listOf(entry) + current
    }

    fun deleteLedgerEntry(current: List<LedgerEntry>, id: String): List<LedgerEntry> =
        current.filterNot { it.id == id }
}
