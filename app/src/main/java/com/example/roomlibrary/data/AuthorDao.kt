package com.example.roomlibrary.data

import androidx.room.Dao
import androidx.room.Query

@Dao
interface AuthorDao : BaseDao<Author> {
    @Query("SELECT * FROM authors ORDER BY name ASC")
    suspend fun getAll(): List<Author>

    @Query("SELECT * FROM authors WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Author?

    @Query("SELECT * FROM authors WHERE country = :country ORDER BY name ASC")
    suspend fun findByCountry(country: String): List<Author>
}
