package com.mobile.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mobile.core.data.local.entity.InventoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    @Query("SELECT * FROM inventory ORDER BY createdAt DESC")
    fun getAllItems(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory ORDER BY createdAt DESC")
    fun getAllItemsListSync(): List<InventoryEntity>

    @Query("SELECT * FROM inventory WHERE quantity <= minStockThreshold ORDER BY quantity ASC")
    fun getLowStockItems(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory WHERE id = :id")
    fun getItemById(id: Int): InventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertItem(item: InventoryEntity): Long

    @Update
    fun updateItem(item: InventoryEntity)

    @Delete
    fun deleteItem(item: InventoryEntity)

    @Query("DELETE FROM inventory WHERE id = :id")
    fun deleteItemById(id: Int): Int
}
