package com.mohoyek.anbargardani.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mohoyek.anbargardani.data.local.dao.CountDao
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.local.entity.CountSessionEntity

@Database(
    entities = [CountSessionEntity::class, CountLineEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun countDao(): CountDao
}
