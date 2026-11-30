package com.example.booksapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.booksapp.data.local.entity.BookEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface BookDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<BookEntity>)

    @Query("SELECT * FROM books ORDER BY cachedAt DESC, id ASC")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE isfavorite = 1 ORDER BY cachedAt DESC, id ASC")
    fun getFavoriteBooks(): Flow<List<BookEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM books WHERE id = :id)")
    suspend fun bookExists(id: String): Boolean

    @Query("SELECT * FROM books WHERE id = :id")
    fun getBookById(id: String): Flow<BookEntity?>

    @Query("UPDATE books SET isfavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean)

    @Query("SELECT id FROM books WHERE isfavorite = 1")
    suspend fun getFavoriteBookIds(): List<String>

    @Query("DELETE FROM books WHERE isfavorite = 0")
    suspend fun clearNonFavoriteBooks()
}
