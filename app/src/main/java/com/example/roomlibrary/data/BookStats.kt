package com.example.roomlibrary.data

import androidx.room.ColumnInfo

data class BookStats(
    @ColumnInfo(name = "bookCount")
    val bookCount: Long,
    @ColumnInfo(name = "totalPages")
    val totalPages: Long,
    @ColumnInfo(name = "averagePages")
    val averagePages: Double?
)
