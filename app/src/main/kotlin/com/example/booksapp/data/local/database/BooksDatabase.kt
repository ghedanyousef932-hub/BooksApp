package com.example.booksapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.booksapp.data.local.dao.BookDao
import com.example.booksapp.data.local.entity.BookEntity

@Database(entities = [BookEntity::class], version = 1, exportSchema = false)
abstract class BooksDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}