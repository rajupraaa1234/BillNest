package com.mobile.core.data.repository

import com.mobile.core.data.model.InventoryItem
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {
    fun getAllItems(): Flow<List<InventoryItem>>

    fun getLowStockItems(): Flow<List<InventoryItem>>

    suspend fun getItemById(id: Int): InventoryItem?

    suspend fun insertItem(item: InventoryItem): Long

    suspend fun updateItem(item: InventoryItem)

    suspend fun deleteItem(item: InventoryItem)

    suspend fun deleteItemById(id: Int)
}
