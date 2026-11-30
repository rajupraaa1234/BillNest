package com.mobile.core.data.di

import android.content.Context
import com.mobile.core.data.local.ShopPreferences
import com.mobile.core.data.local.dao.BillDao
import com.mobile.core.data.local.dao.InventoryDao
import com.mobile.core.data.local.db.AppDatabase
import com.mobile.core.data.printer.BluetoothPrinterManager
import com.mobile.core.data.repository.BillRepository
import com.mobile.core.data.repository.BillRepositoryImpl
import com.mobile.core.data.repository.InventoryRepository
import com.mobile.core.data.repository.InventoryRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideInventoryDao(database: AppDatabase): InventoryDao {
        return database.inventoryDao()
    }

    @Provides
    @Singleton
    fun provideBillDao(database: AppDatabase): BillDao {
        return database.billDao()
    }

    @Provides
    @Singleton
    fun provideInventoryRepository(
        inventoryDao: InventoryDao
    ): InventoryRepository {
        return InventoryRepositoryImpl(inventoryDao)
    }

    @Provides
    @Singleton
    fun provideBillRepository(
        billDao: BillDao,
        inventoryDao: InventoryDao
    ): BillRepository {
        return BillRepositoryImpl(billDao, inventoryDao)
    }

    @Provides
    @Singleton
    fun provideShopPreferences(@ApplicationContext context: Context): ShopPreferences {
        return ShopPreferences(context)
    }

    @Provides
    @Singleton
    fun provideBluetoothPrinterManager(@ApplicationContext context: Context): BluetoothPrinterManager {
        return BluetoothPrinterManager(context)
    }
}
