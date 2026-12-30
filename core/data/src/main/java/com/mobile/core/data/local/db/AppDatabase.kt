package com.mobile.core.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mobile.core.data.local.dao.BillDao
import com.mobile.core.data.local.dao.InventoryDao
import com.mobile.core.data.local.entity.BillEntity
import com.mobile.core.data.local.entity.BillItemEntity
import com.mobile.core.data.local.entity.InventoryEntity

@Database(
    entities = [InventoryEntity::class, BillEntity::class, BillItemEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun inventoryDao(): InventoryDao

    abstract fun billDao(): BillDao

    companion object {
        @Volatile
        @Suppress("PropertyName")
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                val instance =
                    Room
                        .databaseBuilder(
                            context.applicationContext,
                            AppDatabase::class.java,
                            "billnest_database",
                        ).fallbackToDestructiveMigration()
                        .build()
                INSTANCE = instance
                instance
            }
    }
}
