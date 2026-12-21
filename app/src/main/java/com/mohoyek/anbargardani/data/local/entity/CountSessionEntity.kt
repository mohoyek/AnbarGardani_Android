package com.mohoyek.anbargardani.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "count_session")
data class CountSessionEntity(
    @PrimaryKey val clientSessionId: String,
    val company: Int,
    val year: Int,
    val warehouse: Int,
    val createdAt: Long,
    val status: String // "OPEN" or "READY_TO_SUBMIT"
)
