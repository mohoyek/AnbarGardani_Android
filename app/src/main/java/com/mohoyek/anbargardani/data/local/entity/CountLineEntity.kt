package com.mohoyek.anbargardani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "count_line")
data class CountLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientSessionId: String,
    val idKala: Int,
    val codeSpeed: String?,
    val nameKala: String?,
    val vahedMain: String?,
    val vahedSub: String?,
    val teadadVahed: Double?,
    val fiMiangin: Double?,
    val isTwoUnit: Boolean,

    // First count (required)
    val count1Main: Double,
    val count1Sub: Double?,

    // Second count / verification (optional)
    val count2Main: Double? = null,
    val count2Sub: Double? = null,

    val description: String?,
    val counterName: String,
    val countDate: String,

    val savedAt: Long,
    val status: String = "DRAFT",
    val shFactor: Int? = null
)
