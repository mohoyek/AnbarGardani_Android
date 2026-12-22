package com.mohoyek.anbargardani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.local.entity.CountSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CountDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: CountSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLine(line: CountLineEntity): Long

    @Update
    suspend fun updateLine(line: CountLineEntity)

    @Query("SELECT * FROM count_line WHERE id = :id")
    suspend fun getLineById(id: Long): CountLineEntity?

    @Query("SELECT * FROM count_line ORDER BY savedAt DESC")
    fun observeLines(): Flow<List<CountLineEntity>>

    @Query("DELETE FROM count_line WHERE id = :id")
    suspend fun deleteLine(id: Long)

    @Query("UPDATE count_line SET status = :status, shFactor = :shFactor WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, shFactor: Int?)

    @Query("DELETE FROM count_line")
    suspend fun clearLines()

    @Query("DELETE FROM count_session")
    suspend fun clearSessions()
}
