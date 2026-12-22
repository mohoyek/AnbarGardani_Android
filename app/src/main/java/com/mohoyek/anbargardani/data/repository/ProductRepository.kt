package com.mohoyek.anbargardani.data.repository

import com.mohoyek.anbargardani.data.local.dao.ProductDao
import com.mohoyek.anbargardani.data.local.entity.ProductEntity
import com.mohoyek.anbargardani.domain.model.Product
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao,
    private val mockProductRepository: MockProductRepository
) {
    suspend fun seedIfNeeded() {
        if (productDao.count() == 0) {
            productDao.insertAll(mockProductRepository.getProducts().map { it.toEntity() })
        }
    }

    suspend fun reseed() {
        productDao.clear()
        productDao.insertAll(mockProductRepository.getProducts().map { it.toEntity() })
    }

    fun observeProducts(): Flow<List<ProductEntity>> = productDao.observeProducts()

    suspend fun findById(idKala: Int): ProductEntity? = productDao.getById(idKala)

    suspend fun clear() = productDao.clear()
}

private fun Product.toEntity() = ProductEntity(
    idKala = idKala,
    codeSpeed = codeSpeed,
    nameKala = name,
    vahedMain = vahedMain,
    vahedSub = vahedSub,
    teadadVahed = teadadVahed,
    fiMiangin = fiMiangin,
    idSherkat = 4,
    salMali = 1405
)
