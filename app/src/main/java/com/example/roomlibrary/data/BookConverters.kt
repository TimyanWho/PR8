package com.example.roomlibrary.data

import androidx.room.TypeConverter

enum class BookFormat {
    PAPER,
    EBOOK,
    AUDIO
}

class BookConverters {
    @TypeConverter
    fun fromBookFormat(format: BookFormat): String = format.name

    @TypeConverter
    fun toBookFormat(value: String): BookFormat = BookFormat.valueOf(value)
}
