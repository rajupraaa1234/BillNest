package com.mobile.core.data.repository

import com.mobile.core.data.model.Bill
import kotlinx.coroutines.flow.Flow

interface BillRepository {
    fun getAllBills(): Flow<List<Bill>>

    suspend fun createBill(bill: Bill): Long

    suspend fun getBillById(id: Long): Bill?

    suspend fun deleteBill(id: Long)
}
