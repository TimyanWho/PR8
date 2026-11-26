package com.example.roomlibrary.data

data class BookWithAuthor(
    val bookId: Long,
    val bookTitle: String,
    val bookYear: Int,
    val bookPages: Int,
    val bookFormat: String,
    val authorName: String,
    val authorCountry: String
)
