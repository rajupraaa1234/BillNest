package com.mobile.core.data.repository

import com.mobile.core.data.local.dao.InventoryDao
import com.mobile.core.data.local.entity.toDomain
import com.mobile.core.data.local.entity.toEntity
import com.mobile.core.data.model.InventoryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class InventoryRepositoryImpl(
    private val inventoryDao: InventoryDao,
) : InventoryRepository {
    override fun getAllItems(): Flow<List<InventoryItem>> =
        inventoryDao.getAllItems().map { list ->
            list.map { it.toDomain() }
        }

    override fun getLowStockItems(): Flow<List<InventoryItem>> =
        inventoryDao.getLowStockItems().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getItemById(id: Int): InventoryItem? =
        withContext(Dispatchers.IO) {
            inventoryDao.getItemById(id)?.toDomain()
        }

    override suspend fun insertItem(item: InventoryItem): Long =
        withContext(Dispatchers.IO) {
            inventoryDao.insertItem(item.toEntity())
        }

    override suspend fun updateItem(item: InventoryItem) =
        withContext(Dispatchers.IO) {
            inventoryDao.updateItem(item.toEntity())
        }

    override suspend fun deleteItem(item: InventoryItem) =
        withContext(Dispatchers.IO) {
            inventoryDao.deleteItem(item.toEntity())
        }

    override suspend fun deleteItemById(id: Int): Unit =
        withContext(Dispatchers.IO) {
            inventoryDao.deleteItemById(id)
        }
}
