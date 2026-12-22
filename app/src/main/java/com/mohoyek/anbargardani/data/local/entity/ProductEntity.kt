package com.mohoyek.anbargardani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "product")
data class ProductEntity(
    @PrimaryKey val idKala: Int,
    val codeSpeed: String?,
    val nameKala: String?,
    val vahedMain: String?,
    val vahedSub: String?,
    val teadadVahed: Double?,
    val fiMiangin: Double?,
    val idSherkat: Int,
    val salMali: Int
)
