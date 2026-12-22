package com.mohoyek.anbargardani.data.repository

import com.mohoyek.anbargardani.data.local.dao.CountDao
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountRepository @Inject constructor(
    private val dao: CountDao,
    private val settingsRepository: SettingsRepository
) {
    fun observeLines(): Flow<List<CountLineEntity>> = dao.observeLines()

    suspend fun getLine(id: Long): CountLineEntity? = dao.getLineById(id)

    suspend fun insertLine(line: CountLineEntity): Long = dao.insertLine(line)

    suspend fun updateLine(line: CountLineEntity) = dao.updateLine(line)

    suspend fun deleteLine(id: Long) = dao.deleteLine(id)

    suspend fun updateStatus(id: Long, status: String, shFactor: Int?) =
        dao.updateStatus(id, status, shFactor)

    suspend fun currentSessionId(): String = settingsRepository.getOrCreateClientSessionId()

    suspend fun clearAll() {
        dao.clearLines()
        dao.clearSessions()
    }
}
