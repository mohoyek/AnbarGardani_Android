package com.mohoyek.anbargardani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.local.entity.CountSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CountDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: CountSessionEntity)

    @Insert
    suspend fun insertLine(line: CountLineEntity): Long

    @Query("SELECT * FROM count_line ORDER BY savedAt DESC")
    fun observeLines(): Flow<List<CountLineEntity>>
}
