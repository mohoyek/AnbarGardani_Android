package com.mohoyek.anbargardani.data.repository

import com.mohoyek.anbargardani.data.local.dao.CountDao
import com.mohoyek.anbargardani.data.local.entity.CountLineEntity
import com.mohoyek.anbargardani.data.local.entity.CountSessionEntity
import com.mohoyek.anbargardani.domain.model.Product
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CountRepository @Inject constructor(
    private val dao: CountDao
) {
    @Volatile
    var currentSessionId: String? = null
        private set

    /**
     * Creates one session per app launch. If a session already exists
     * for this launch, the existing session ID is returned.
     */
    suspend fun getOrCreateSession(company: Int, year: Int, warehouse: Int): String {
        currentSessionId?.let { return it }
        val sessionId = UUID.randomUUID().toString()
        dao.insertSession(
            CountSessionEntity(
                clientSessionId = sessionId,
                company = company,
                year = year,
                warehouse = warehouse,
                createdAt = System.currentTimeMillis(),
                status = "OPEN"
            )
        )
        currentSessionId = sessionId
        return sessionId
    }

    suspend fun saveLine(
        product: Product,
        count1: Double,
        count2: Double?,
        description: String?
    ): Long {
        val sessionId = currentSessionId
            ?: getOrCreateSession(company = 4, year = 1405, warehouse = 1)
        return dao.insertLine(
            CountLineEntity(
                clientSessionId = sessionId,
                idKala = product.idKala,
                codeSpeed = product.codeSpeed,
                nameKala = product.name,
                count1 = count1,
                count2 = count2,
                description = description?.takeIf { it.isNotBlank() },
                savedAt = System.currentTimeMillis()
            )
        )
    }

    fun observeLines(): Flow<List<CountLineEntity>> = dao.observeLines()
}
