package com.mobile.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.mobile.core.data.local.entity.BillEntity
import com.mobile.core.data.local.entity.BillItemEntity
import com.mobile.core.data.local.entity.BillWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBill(bill: BillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBillItems(items: List<BillItemEntity>): List<Long>

    @Transaction
    @Query("SELECT * FROM bills ORDER BY createdAt DESC")
    fun getAllBillsWithItems(): Flow<List<BillWithItems>>

    @Transaction
    @Query("SELECT * FROM bills ORDER BY createdAt DESC")
    fun getAllBillsWithItemsListSync(): List<BillWithItems>

    @Transaction
    @Query("SELECT * FROM bills WHERE id = :billId")
    fun getBillWithItemsById(billId: Long): BillWithItems?

    @Query("DELETE FROM bills WHERE id = :billId")
    fun deleteBillById(billId: Long): Int
}
