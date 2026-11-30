package com.example.booksapp.data.repository

import com.example.booksapp.data.local.dao.BookDao
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.data.remote.api.BooksApiService
import com.example.booksapp.data.remote.dto.BookSearchResponseDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates remote API requests and local Room database caching using an offline-first strategy.
 */
@Singleton
class BooksRepository @Inject constructor(
    private val booksApiService: BooksApiService,
    private val bookDao: BookDao
) {
    fun getBooks(): Flow<List<BookEntity>> = bookDao.getAllBooks()

    fun getFavoriteBooks(): Flow<List<BookEntity>> = bookDao.getFavoriteBooks()

    fun getBookById(id: String): Flow<BookEntity?> = bookDao.getBookById(id)

    suspend fun refreshBooks(query: String = "android", page: Int = 1) {
        val books = searchBooks(query, page)
        bookDao.insertBooks(books)
    }

    suspend fun searchBooks(query: String, page: Int = 1, sort: String? = null): List<BookEntity> {
        val response = booksApiService.searchBooks(query, page, sort)
        return mapResponseToEntities(response)
    }

    suspend fun getTopRatedBooks(page: Int = 1): List<BookEntity> {
        val response = booksApiService.getTopRatedBooks(page = page)
        return mapResponseToEntities(response)
    }

    suspend fun getNewReleaseBooks(page: Int = 1): List<BookEntity> {
        val response = booksApiService.getNewReleaseBooks(page = page)
        return mapResponseToEntities(response)
    }

    suspend fun toggleFavorite(book: BookEntity) {
        val newFavoriteState = !book.isfavorite
        if (bookDao.bookExists(book.id)) {
            bookDao.updateFavoriteStatus(book.id, newFavoriteState)
        } else {
            bookDao.insertBook(book.copy(isfavorite = newFavoriteState))
        }
    }
     suspend fun cacheBook(book: BookEntity) {
         if (!bookDao.bookExists(book.id)) {
             bookDao.insertBook(book)
         }
     }

    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean) {
        bookDao.updateFavoriteStatus(id, isFavorite)
    }

    suspend fun clearNonFavoriteBooks() {
        bookDao.clearNonFavoriteBooks()
    }

    private suspend fun mapResponseToEntities(response: BookSearchResponseDto): List<BookEntity> {
        // Keep previously favorited books marked when mapping API results.
        val favoriteIds = bookDao.getFavoriteBookIds()
        val booksList = mutableListOf<BookEntity>()

        val docs = response.docs ?: return emptyList()
        val baseTimestamp = System.currentTimeMillis()

        for ((index, dto) in docs.withIndex()) {
            if (dto.id.isNotBlank()) {
                val isFav = favoriteIds.contains(dto.id)
                val entity = BookEntity(
                    id = dto.id,
                    title = dto.title ?: "Unknown Title",
                    authorName = dto.displayAuthor,
                    PublishYear = dto.firstPublishYear ?: 0,
                    coverUrl = dto.coverUrl ?: "",
                    isfavorite = isFav,
                    cachedAt = baseTimestamp - index
                )
                booksList.add(entity)
            }
        }

        return booksList
    }
}
