package com.mohoyek.anbargardani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "count_line")
data class CountLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientSessionId: String,
    val idKala: Int,
    val codeSpeed: String,
    val nameKala: String,
    val count1: Double,
    val count2: Double?,
    val description: String?,
    val savedAt: Long
)
