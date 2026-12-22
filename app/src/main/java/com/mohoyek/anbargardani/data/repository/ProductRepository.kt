package com.mohoyek.anbargardani.data.repository

import com.mohoyek.anbargardani.data.local.dao.ProductDao
import com.mohoyek.anbargardani.data.local.entity.ProductEntity
import com.mohoyek.anbargardani.data.remote.SqlServerClient
import com.mohoyek.anbargardani.data.remote.SqlSession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao,
    private val sqlServerClient: SqlServerClient,
    private val sqlSession: SqlSession
) {
    fun observeProducts(): Flow<List<ProductEntity>> = productDao.observeProducts()

    suspend fun findById(idKala: Int): ProductEntity? = productDao.getById(idKala)

    suspend fun clear() = productDao.clear()

    /**
     * Loads the real product list from SQL Server for the selected company,
     * fiscal year and warehouse, then replaces the local cache.
     */
    suspend fun syncFromServer(companyId: Int, fiscalYear: Int, warehouseId: Int) {
        val credentials = sqlSession.require()
        val products = sqlServerClient.loadProducts(credentials, companyId, fiscalYear, warehouseId)
        productDao.clear()
        productDao.insertAll(products)
    }
}
