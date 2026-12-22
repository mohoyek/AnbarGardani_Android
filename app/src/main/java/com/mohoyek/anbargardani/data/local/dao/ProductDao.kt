package com.mohoyek.anbargardani.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mohoyek.anbargardani.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Query("SELECT * FROM product ORDER BY nameKala")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM product WHERE idKala = :idKala")
    suspend fun getById(idKala: Int): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Query("SELECT COUNT(*) FROM product")
    suspend fun count(): Int

    @Query("DELETE FROM product")
    suspend fun clear()
}
