package com.mobile.core.data.repository

import com.mobile.core.data.local.dao.BillDao
import com.mobile.core.data.local.dao.InventoryDao
import com.mobile.core.data.local.entity.BillEntity
import com.mobile.core.data.local.entity.BillItemEntity
import com.mobile.core.data.local.entity.BillWithItems
import com.mobile.core.data.model.Bill
import com.mobile.core.data.model.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillRepositoryImpl
    @Inject
    constructor(
        private val billDao: BillDao,
        private val inventoryDao: InventoryDao,
    ) : BillRepository {
        override fun getAllBills(): Flow<List<Bill>> =
            billDao.getAllBillsWithItems().map { list ->
                list.map { it.toDomain() }
            }

        override suspend fun createBill(bill: Bill): Long =
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val billEntity =
                    BillEntity(
                        id = bill.id,
                        billNumber = bill.billNumber,
                        customerName = bill.customerName,
                        customerPhone = bill.customerPhone,
                        paymentMode = bill.paymentMode,
                        subtotal = bill.subtotal,
                        discount = bill.discount,
                        tax = bill.tax,
                        totalAmount = bill.totalAmount,
                        createdAt = bill.createdAt,
                    )

                val itemEntities =
                    bill.items.map { cartItem ->
                        BillItemEntity(
                            billId = 0, // Will be set by DAO
                            productId = cartItem.product.id,
                            productName = cartItem.product.name,
                            unitPrice = cartItem.product.sellingPrice,
                            quantity = cartItem.quantity,
                            unit = cartItem.product.unit,
                            totalPrice = cartItem.itemTotal,
                        )
                    }

                val billId = billDao.insertBill(billEntity)
                val itemsWithBillId = itemEntities.map { it.copy(billId = billId) }
                billDao.insertBillItems(itemsWithBillId)

                // Deduct quantity from inventory
                for (cartItem in bill.items) {
                    val existingItem = inventoryDao.getItemById(cartItem.product.id)
                    if (existingItem != null) {
                        val newQty = (existingItem.quantity - cartItem.quantity).coerceAtLeast(0.0)
                        inventoryDao.updateItem(existingItem.copy(quantity = newQty))
                    }
                }

                billId
            }

        override suspend fun getBillById(id: Long): Bill? =
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                billDao.getBillWithItemsById(id)?.toDomain()
            }

        override suspend fun deleteBill(id: Long) =
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                billDao.deleteBillById(id)
                Unit
            }

        private fun BillWithItems.toDomain(): Bill {
            val cartItems =
                items.map { item ->
                    // Reconstruct minimal InventoryItem for display
                    val inventoryItem =
                        com.mobile.core.data.model.InventoryItem(
                            id = item.productId,
                            name = item.productName,
                            category = "",
                            pricingType = com.mobile.core.data.model.PricingType.PIECE,
                            costPrice = 0.0,
                            sellingPrice = item.unitPrice,
                            quantity = item.quantity,
                            unit = item.unit,
                        )
                    CartItem(
                        product = inventoryItem,
                        quantity = item.quantity,
                        itemTotal = item.totalPrice,
                    )
                }

            return Bill(
                id = bill.id,
                billNumber = bill.billNumber,
                customerName = bill.customerName,
                customerPhone = bill.customerPhone,
                paymentMode = bill.paymentMode,
                subtotal = bill.subtotal,
                discount = bill.discount,
                tax = bill.tax,
                totalAmount = bill.totalAmount,
                createdAt = bill.createdAt,
                items = cartItems,
            )
        }
    }
