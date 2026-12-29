package com.koining.cardpocket.ui.controllers

import com.koining.cardpocket.data.VaultItem

/**
 * Stateless domain helper for VaultItem list mutations (upsert, favorite, trash, restore, delete),
 * keeping VaultViewModel focused on session lifecycle, encryption persistence, and navigation.
 */
object VaultItemsController {

    fun upsertItem(items: List<VaultItem>, item: VaultItem, now: Long = System.currentTimeMillis()): List<VaultItem> {
        val updated = item.copy(updatedAt = now, deletedAt = null)
        val mutable = items.toMutableList()
        val existingIdx = mutable.indexOfFirst { it.id == updated.id }
        if (existingIdx >= 0) {
            mutable[existingIdx] = updated
        } else {
            mutable.add(0, updated)
        }
        return mutable
    }

    fun toggleFavorite(items: List<VaultItem>, itemId: String, now: Long = System.currentTimeMillis()): List<VaultItem> =
        items.map {
            if (it.id == itemId) it.copy(isFavorite = !it.isFavorite, updatedAt = now) else it
        }

    fun moveToTrash(items: List<VaultItem>, itemId: String, now: Long = System.currentTimeMillis()): List<VaultItem> =
        items.map {
            if (it.id == itemId) it.copy(deletedAt = now, isFavorite = false, updatedAt = now) else it
        }

    fun restoreFromTrash(items: List<VaultItem>, itemId: String, now: Long = System.currentTimeMillis()): List<VaultItem> =
        items.map {
            if (it.id == itemId) it.copy(deletedAt = null, updatedAt = now) else it
        }

    fun permanentlyDelete(items: List<VaultItem>, itemId: String): Pair<VaultItem?, List<VaultItem>> {
        val target = items.find { it.id == itemId }
        val remaining = items.filterNot { it.id == itemId }
        return target to remaining
    }

    fun emptyTrash(items: List<VaultItem>): Pair<List<VaultItem>, List<VaultItem>> {
        val trashed = items.filter { it.isTrashed }
        val active = items.filterNot { it.isTrashed }
        return trashed to active
    }
}
