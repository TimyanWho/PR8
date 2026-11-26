package com.example.roomlibrary.console

import android.util.Log
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first
import com.example.roomlibrary.data.AppDatabase
import com.example.roomlibrary.data.Author
import com.example.roomlibrary.data.Book
import com.example.roomlibrary.data.BookFormat
import kotlin.system.measureTimeMillis

class Console(private val db: AppDatabase) {
    private val tag = "ROOM_LAB"

    suspend fun run(script: List<String>) {
        for (line in script) {
            Log.d(tag, "> $line")
            try {
                execute(line)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка: ${e.message ?: e.javaClass.simpleName}")
            }
        }
        Log.d(tag, "Выполнение сценария завершено.")
    }

    private suspend fun execute(line: String) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return

        val commandParts = trimmed.split(Regex("\\s+"), limit = 2)
        val command = commandParts[0].lowercase()
        val payload = commandParts.getOrNull(1).orEmpty()

        when (command) {
            "add" -> add(payload)
            "addmany" -> addMany(payload)
            "update" -> update(payload)
            "delete" -> delete(payload)
            "list" -> listRecords(payload)
            "find" -> find(payload)
            "stat" -> showStatistics()
            "join" -> showJoin()
            "seed1000" -> seed1000(payload)
            else -> Log.d(tag, "Неизвестная команда: $command")
        }
    }

    private suspend fun add(payload: String) {
        val fields = payload.split('|')

        when (fields.firstOrNull()?.lowercase()) {
            "author" -> {
                require(fields.size == 3) { "Формат: add author|Имя|Страна" }
                val name = fields[1].trim()
                val country = fields[2].trim()
                require(name.isNotBlank()) { "Имя автора не может быть пустым" }
                require(country.isNotBlank()) { "Страна не может быть пустой" }

                val id = db.authorDao().insert(Author(name = name, country = country))
                Log.d(tag, "Добавлен автор: id=$id, name=$name")
            }

            "book" -> {
                require(fields.size == 6) {
                    "Формат: add book|authorId|Название|Год|Страницы|Формат"
                }
                val authorId = fields[1].toLong()
                val title = fields[2].trim()
                val year = fields[3].toInt()
                val pages = fields[4].toInt()
                val format = BookFormat.valueOf(fields[5].trim().uppercase())

                require(title.isNotBlank()) { "Название книги не может быть пустым" }
                require(year > 0) { "Некорректный год" }
                require(pages > 0) { "Количество страниц должно быть больше нуля" }

                val id = db.bookDao().insert(
                    Book(
                        authorId = authorId,
                        title = title,
                        year = year,
                        pages = pages,
                        format = format
                    )
                )
                Log.d(tag, "Добавлена книга: id=$id, title=$title")
            }

            else -> Log.d(tag, "Неизвестный тип записи")
        }
    }

    private suspend fun addMany(payload: String) {
        val parts = payload.split('|', limit = 2)
        require(parts.size == 2) { "Не указан список записей" }

        when (parts[0].lowercase()) {
            "authors" -> {
                val authors = parts[1].split(';').map { record ->
                    val fields = record.split(',', limit = 2)
                    require(fields.size == 2) { "Для автора нужны имя и страна" }
                    val name = fields[0].trim()
                    val country = fields[1].trim()
                    require(name.isNotBlank()) { "Имя автора не может быть пустым" }
                    require(country.isNotBlank()) { "Страна не может быть пустой" }
                    Author(name = name, country = country)
                }

                val ids = db.withTransaction { db.authorDao().insertAll(authors) }
                Log.d(tag, "Добавлено авторов: ${ids.size}")
            }

            "books" -> {
                val books = parts[1].split(';').map { record ->
                    val fields = record.split(',')
                    require(fields.size == 5) {
                        "Для книги нужны authorId, название, год, страницы и формат"
                    }
                    val title = fields[1].trim()
                    val pages = fields[3].toInt()
                    require(title.isNotBlank()) { "Название книги не может быть пустым" }
                    require(pages > 0) { "Некорректное количество страниц" }

                    Book(
                        authorId = fields[0].toLong(),
                        title = title,
                        year = fields[2].toInt(),
                        pages = pages,
                        format = BookFormat.valueOf(fields[4].trim().uppercase())
                    )
                }

                val ids = db.withTransaction { db.bookDao().insertAll(books) }
                Log.d(tag, "Добавлено книг: ${ids.size}")
            }

            else -> Log.d(tag, "Неизвестный тип массового добавления")
        }
    }

    private suspend fun update(payload: String) {
        val fields = payload.split('|')

        when (fields.firstOrNull()?.lowercase()) {
            "author" -> {
                require(fields.size == 4) { "Формат: update author|id|Имя|Страна" }
                val id = fields[1].toLong()
                val old = db.authorDao().getById(id)
                    ?: throw IllegalArgumentException("Автор с id=$id не найден")
                val name = fields[2].trim()
                val country = fields[3].trim()
                require(name.isNotBlank()) { "Имя автора не может быть пустым" }
                require(country.isNotBlank()) { "Страна не может быть пустой" }
                db.authorDao().update(old.copy(name = name, country = country))
                Log.d(tag, "Автор id=$id изменён")
            }

            "book" -> {
                require(fields.size == 7) {
                    "Формат: update book|id|authorId|Название|Год|Страницы|Формат"
                }
                val id = fields[1].toLong()
                val old = db.bookDao().getById(id)
                    ?: throw IllegalArgumentException("Книга с id=$id не найдена")
                val title = fields[3].trim()
                val pages = fields[5].toInt()
                require(title.isNotBlank()) { "Название книги не может быть пустым" }
                require(pages > 0) { "Некорректное количество страниц" }
                db.bookDao().update(
                    old.copy(
                        authorId = fields[2].toLong(),
                        title = title,
                        year = fields[4].toInt(),
                        pages = pages,
                        format = BookFormat.valueOf(fields[6].trim().uppercase())
                    )
                )
                Log.d(tag, "Книга id=$id изменена")
            }

            else -> Log.d(tag, "Неизвестный тип записи")
        }
    }

    private suspend fun delete(payload: String) {
        val fields = payload.split('|')
        require(fields.size == 2) { "Формат: delete author|id или delete book|id" }
        val id = fields[1].toLong()

        when (fields[0].lowercase()) {
            "author" -> {
                val author = db.authorDao().getById(id)
                    ?: throw IllegalArgumentException("Автор с id=$id не найден")
                db.authorDao().delete(author)
                Log.d(tag, "Автор id=$id удалён вместе со своими книгами")
            }

            "book" -> {
                val book = db.bookDao().getById(id)
                    ?: throw IllegalArgumentException("Книга с id=$id не найдена")
                db.bookDao().delete(book)
                Log.d(tag, "Книга id=$id удалена")
            }

            else -> Log.d(tag, "Неизвестный тип записи")
        }
    }

    private suspend fun listRecords(payload: String) {
        val type = payload.trim().lowercase()

        if (type.isEmpty() || type == "authors") {
            val authors = db.authorDao().getAll()
                .filter { it.name.isNotBlank() }
                .map { it }
                .sortedBy { it.name }

            Log.d(tag, "--- AUTHORS ---")
            authors.forEach {
                Log.d(tag, "Author(id=${it.id}, name=${it.name}, country=${it.country})")
            }
        }

        if (type.isEmpty() || type == "books") {
            val authors = db.authorDao().getAll().associateBy { it.id }
            val books = db.bookDao().getAll()
                .filter { it.pages > 0 }
                .map { it }
                .sortedBy { it.title }

            Log.d(tag, "--- BOOKS ---")
            books.forEach { book ->
                val authorName = authors[book.authorId]?.name ?: "Неизвестен"
                Log.d(
                    tag,
                    "Book(id=${book.id}, title=${book.title}, author=$authorName, " +
                        "year=${book.year}, pages=${book.pages}, format=${book.format})"
                )
            }
        }

        if (type.isNotEmpty() && type != "authors" && type != "books") {
            Log.d(tag, "Используйте list, list authors или list books")
        }
    }

    private suspend fun find(payload: String) {
        val fields = payload.trim().split(Regex("\\s+"))
        require(fields.size == 2) { "Формат: find authorId year" }

        val authorId = fields[0].toLong()
        val year = fields[1].toInt()
        var memoryResult = emptyList<Book>()

        val memoryTime = measureTimeMillis {
            memoryResult = db.bookDao().getAll()
                .filter { it.authorId == authorId && it.year > year }
                .sortedWith(compareBy<Book> { it.year }.thenBy { it.id })
        }

        var queryResult = emptyList<Book>()
        val queryTime = measureTimeMillis {
            queryResult = db.bookDao().findBooksByAuthorAfterYear(authorId, year)
        }

        Log.d(tag, "--- FIND RESULT ---")
        Log.d(tag, "Автор id=$authorId, год > $year")
        Log.d(tag, "Через getAll().filter: ${memoryResult.size} книг, $memoryTime ms")
        Log.d(tag, "Через @Query: ${queryResult.size} книг, $queryTime ms")
        Log.d(tag, "Результаты совпадают: ${memoryResult == queryResult}")

        memoryResult.take(10).forEach {
            Log.d(tag, "Найдено: ${it.title}, ${it.year}, ${it.pages} стр.")
        }

        val flowResult = db.bookDao()
            .observeBooksByAuthorAfterYear(authorId, year)
            .first()
        Log.d(tag, "Flow вернул ${flowResult.size} книг")
    }

    private suspend fun showStatistics() {
        val stats = db.bookDao().getStats()
        Log.d(tag, "--- STATISTICS ---")
        Log.d(tag, "Количество книг: ${stats.bookCount}")
        Log.d(tag, "Общее количество страниц: ${stats.totalPages}")
        Log.d(
            tag,
            "Среднее количество страниц: ${stats.averagePages?.let { "%.2f".format(it) } ?: "0"}"
        )
    }

    private suspend fun showJoin() {
        val result = db.bookDao().getBooksWithAuthors()
        Log.d(tag, "--- BOOKS WITH AUTHORS ---")
        result.forEach {
            Log.d(
                tag,
                "${it.bookTitle} (${it.bookYear}) — ${it.authorName}, " +
                    "${it.authorCountry}; ${it.bookPages} стр.; ${it.bookFormat}"
            )
        }
        Log.d(tag, "Всего объединённых записей: ${result.size}")
    }

    private suspend fun seed1000(payload: String) {
        val authorId = payload.trim().toLong()
        require(db.authorDao().getById(authorId) != null) {
            "Автор с id=$authorId не найден"
        }

        val books = (1..1000).map { number ->
            Book(
                authorId = authorId,
                title = "Benchmark book $number",
                year = 1800 + number % 225,
                pages = 100 + number % 900,
                format = BookFormat.EBOOK
            )
        }

        val ids = db.withTransaction { db.bookDao().insertAll(books) }
        Log.d(tag, "Для проверки производительности добавлено книг: ${ids.size}")
    }
}
