package com.example.roomlibrary.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao : BaseDao<Book> {
    @Query("SELECT * FROM books ORDER BY title ASC")
    suspend fun getAll(): List<Book>

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Book?

    @Query(
        """
        SELECT * FROM books
        WHERE authorId = :authorId AND year > :year
        ORDER BY year ASC, id ASC
        """
    )
    suspend fun findBooksByAuthorAfterYear(authorId: Long, year: Int): List<Book>

    @Query(
        """
        SELECT * FROM books
        WHERE authorId = :authorId AND year > :year
        ORDER BY year ASC, id ASC
        """
    )
    fun observeBooksByAuthorAfterYear(authorId: Long, year: Int): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE pages >= :minPages ORDER BY pages DESC")
    suspend fun findByMinPages(minPages: Int): List<Book>

    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' ORDER BY title ASC")
    suspend fun searchByTitle(query: String): List<Book>

    @Query(
        """
        SELECT
            COUNT(*) AS bookCount,
            COALESCE(SUM(pages), 0) AS totalPages,
            AVG(pages) AS averagePages
        FROM books
        """
    )
    suspend fun getStats(): BookStats

    @Query(
        """
        SELECT
            books.id AS bookId,
            books.title AS bookTitle,
            books.year AS bookYear,
            books.pages AS bookPages,
            books.format AS bookFormat,
            authors.name AS authorName,
            authors.country AS authorCountry
        FROM books
        INNER JOIN authors ON books.authorId = authors.id
        ORDER BY authors.name ASC, books.title ASC
        """
    )
    suspend fun getBooksWithAuthors(): List<BookWithAuthor>
}
