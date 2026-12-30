package com.mobile.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mobile.core.data.model.InventoryItem
import com.mobile.core.data.model.PricingType

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val pricingType: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val quantity: Double,
    val unit: String,
    val minStockThreshold: Double = 5.0,
    val barcode: String? = null,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

fun InventoryEntity.toDomain(): InventoryItem =
    InventoryItem(
        id = id,
        name = name,
        category = category,
        pricingType =
            try {
                PricingType.valueOf(pricingType)
            } catch (_: Exception) {
                PricingType.PIECE
            },
        costPrice = costPrice,
        sellingPrice = sellingPrice,
        quantity = quantity,
        unit = unit,
        minStockThreshold = minStockThreshold,
        barcode = barcode,
        description = description,
        createdAt = createdAt,
    )

fun InventoryItem.toEntity(): InventoryEntity =
    InventoryEntity(
        id = id,
        name = name,
        category = category,
        pricingType = pricingType.name,
        costPrice = costPrice,
        sellingPrice = sellingPrice,
        quantity = quantity,
        unit = unit,
        minStockThreshold = minStockThreshold,
        barcode = barcode,
        description = description,
        createdAt = createdAt,
    )
