package com.mohoyek.anbargardani.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mohoyek.anbargardani.data.local.dao.CountDao
import com.mohoyek.anbargardani.data.local.dao.ProductDao
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.local.entity.CountSessionEntity
import com.mohoyek.anbargardani.data.local.entity.ProductEntity

@Database(
    entities = [CountSessionEntity::class, CountLineEntity::class, ProductEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun countDao(): CountDao
    abstract fun productDao(): ProductDao
}
