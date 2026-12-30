package com.mobile.core.data.repository

import android.content.Context
import android.net.Uri
import com.mobile.core.data.local.ShopPreferences
import com.mobile.core.data.local.dao.BillDao
import com.mobile.core.data.local.dao.InventoryDao
import com.mobile.core.data.local.entity.BillEntity
import com.mobile.core.data.local.entity.BillItemEntity
import com.mobile.core.data.local.entity.InventoryEntity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DataBackupEntryPoint {
    fun dataBackupRepository(): DataBackupRepository
}

data class BackupSummary(
    val productsCount: Int,
    val billsCount: Int,
    val shopName: String,
)

@Singleton
class DataBackupRepository
    @Inject
    constructor(
        private val inventoryDao: InventoryDao,
        private val billDao: BillDao,
        private val shopPreferences: ShopPreferences,
    ) {
        suspend fun exportDataToJson(
            context: Context,
            uri: Uri,
        ): Result<BackupSummary> =
            withContext(Dispatchers.IO) {
                try {
                    val rootJson = JSONObject()
                    rootJson.put("appName", "BillNest")
                    rootJson.put("version", 1)
                    rootJson.put("exportTimestamp", System.currentTimeMillis())

                    // 1. Shop Details
                    val shopJson = JSONObject()
                    shopJson.put("shopName", shopPreferences.shopName)
                    shopJson.put("shopAddress", shopPreferences.shopAddress)
                    shopJson.put("shopPhone", shopPreferences.shopPhone)
                    shopJson.put("businessType", shopPreferences.businessType)
                    shopJson.put("logoUri", shopPreferences.shopLogoUri ?: "")
                    rootJson.put("shopDetails", shopJson)

                    // 2. Inventory Items
                    val inventoryList = inventoryDao.getAllItemsListSync()
                    val inventoryArray = JSONArray()
                    for (item in inventoryList) {
                        val itemJson = JSONObject()
                        itemJson.put("id", item.id)
                        itemJson.put("name", item.name)
                        itemJson.put("category", item.category)
                        itemJson.put("pricingType", item.pricingType)
                        itemJson.put("costPrice", item.costPrice)
                        itemJson.put("sellingPrice", item.sellingPrice)
                        itemJson.put("quantity", item.quantity)
                        itemJson.put("unit", item.unit)
                        itemJson.put("barcode", item.barcode ?: "")
                        itemJson.put("description", item.description ?: "")
                        itemJson.put("createdAt", item.createdAt)
                        inventoryArray.put(itemJson)
                    }
                    rootJson.put("inventory", inventoryArray)

                    // 3. Bills & Items
                    val billsList = billDao.getAllBillsWithItemsListSync()
                    val billsArray = JSONArray()
                    for (billWithItems in billsList) {
                        val billJson = JSONObject()
                        billJson.put("id", billWithItems.bill.id)
                        billJson.put("billNumber", billWithItems.bill.billNumber)
                        billJson.put("customerName", billWithItems.bill.customerName)
                        billJson.put("customerPhone", billWithItems.bill.customerPhone)
                        billJson.put("paymentMode", billWithItems.bill.paymentMode)
                        billJson.put("subtotal", billWithItems.bill.subtotal)
                        billJson.put("discount", billWithItems.bill.discount)
                        billJson.put("tax", billWithItems.bill.tax)
                        billJson.put("totalAmount", billWithItems.bill.totalAmount)
                        billJson.put("createdAt", billWithItems.bill.createdAt)

                        val itemsArray = JSONArray()
                        for (itemEntity in billWithItems.items) {
                            val itemJson = JSONObject()
                            itemJson.put("productId", itemEntity.productId)
                            itemJson.put("productName", itemEntity.productName)
                            itemJson.put("unitPrice", itemEntity.unitPrice)
                            itemJson.put("quantity", itemEntity.quantity)
                            itemJson.put("unit", itemEntity.unit)
                            itemJson.put("totalPrice", itemEntity.totalPrice)
                            itemsArray.put(itemJson)
                        }
                        billJson.put("items", itemsArray)
                        billsArray.put(billJson)
                    }
                    rootJson.put("bills", billsArray)

                    // Write JSON to output stream
                    context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                        outputStream.write(rootJson.toString(2).toByteArray(Charsets.UTF_8))
                        outputStream.flush()
                    } ?: return@withContext Result.failure(Exception("Unable to open file for writing"))

                    Result.success(
                        BackupSummary(
                            productsCount = inventoryList.size,
                            billsCount = billsList.size,
                            shopName = shopPreferences.shopName,
                        ),
                    )
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

        suspend fun importDataFromJson(
            context: Context,
            uri: Uri,
        ): Result<BackupSummary> =
            withContext(Dispatchers.IO) {
                try {
                    val jsonStringBuilder = StringBuilder()
                    context.contentResolver.openInputStream(uri)?.use { inputStream ->
                        BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                            var line: String? = reader.readLine()
                            while (line != null) {
                                jsonStringBuilder.append(line)
                                line = reader.readLine()
                            }
                        }
                    } ?: return@withContext Result.failure(Exception("Unable to open backup file"))

                    val rootJson = JSONObject(jsonStringBuilder.toString())

                    // 1. Restore Shop Details
                    val shopObj = rootJson.optJSONObject("shopDetails")
                    if (shopObj != null) {
                        val name = shopObj.optString("shopName")
                        if (name.isNotBlank()) shopPreferences.shopName = name

                        val address = shopObj.optString("shopAddress")
                        if (address.isNotBlank()) shopPreferences.shopAddress = address

                        val phone = shopObj.optString("shopPhone")
                        if (phone.isNotBlank()) shopPreferences.shopPhone = phone

                        val bType = shopObj.optString("businessType")
                        if (bType.isNotBlank()) shopPreferences.businessType = bType

                        val logo = shopObj.optString("logoUri")
                        if (logo.isNotBlank()) shopPreferences.shopLogoUri = logo

                        shopPreferences.isSetupComplete = true
                    }

                    // 2. Restore Inventory
                    var importedProductsCount = 0
                    val inventoryArray = rootJson.optJSONArray("inventory")
                    if (inventoryArray != null) {
                        for (i in 0 until inventoryArray.length()) {
                            val itemObj = inventoryArray.getJSONObject(i)
                            val entity =
                                InventoryEntity(
                                    id = itemObj.optInt("id", 0),
                                    name = itemObj.optString("name", "Product"),
                                    category = itemObj.optString("category", "General"),
                                    pricingType = itemObj.optString("pricingType", "PIECE"),
                                    costPrice = itemObj.optDouble("costPrice", 0.0),
                                    sellingPrice = itemObj.optDouble("sellingPrice", 0.0),
                                    quantity = itemObj.optDouble("quantity", 0.0),
                                    unit = itemObj.optString("unit", "Pcs"),
                                    barcode = itemObj.optString("barcode").ifEmpty { null },
                                    description = itemObj.optString("description").ifEmpty { null },
                                    createdAt = itemObj.optLong("createdAt", System.currentTimeMillis()),
                                )
                            inventoryDao.insertItem(entity)
                            importedProductsCount++
                        }
                    }

                    // 3. Restore Bills
                    var importedBillsCount = 0
                    val billsArray = rootJson.optJSONArray("bills")
                    if (billsArray != null) {
                        for (i in 0 until billsArray.length()) {
                            val billObj = billsArray.getJSONObject(i)
                            val billEntity =
                                BillEntity(
                                    id = billObj.optLong("id", 0),
                                    billNumber = billObj.optString("billNumber", "BN-${System.currentTimeMillis()}"),
                                    customerName = billObj.optString("customerName", "Walk-in Customer"),
                                    customerPhone = billObj.optString("customerPhone", ""),
                                    paymentMode = billObj.optString("paymentMode", "CASH"),
                                    subtotal = billObj.optDouble("subtotal", 0.0),
                                    discount = billObj.optDouble("discount", 0.0),
                                    tax = billObj.optDouble("tax", 0.0),
                                    totalAmount = billObj.optDouble("totalAmount", 0.0),
                                    createdAt = billObj.optLong("createdAt", System.currentTimeMillis()),
                                )
                            val insertedBillId = billDao.insertBill(billEntity)

                            val itemsArray = billObj.optJSONArray("items")
                            if (itemsArray != null) {
                                val billItemsList = mutableListOf<BillItemEntity>()
                                for (j in 0 until itemsArray.length()) {
                                    val itemObj = itemsArray.getJSONObject(j)
                                    billItemsList.add(
                                        BillItemEntity(
                                            billId = insertedBillId,
                                            productId = itemObj.optInt("productId", 0),
                                            productName = itemObj.optString("productName", "Item"),
                                            unitPrice = itemObj.optDouble("unitPrice", 0.0),
                                            quantity = itemObj.optDouble("quantity", 1.0),
                                            unit = itemObj.optString("unit", "Pcs"),
                                            totalPrice = itemObj.optDouble("totalPrice", 0.0),
                                        ),
                                    )
                                }
                                if (billItemsList.isNotEmpty()) {
                                    billDao.insertBillItems(billItemsList)
                                }
                            }
                            importedBillsCount++
                        }
                    }

                    Result.success(
                        BackupSummary(
                            productsCount = importedProductsCount,
                            billsCount = importedBillsCount,
                            shopName = shopPreferences.shopName,
                        ),
                    )
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
    }
