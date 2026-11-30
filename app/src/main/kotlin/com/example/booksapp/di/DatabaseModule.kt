package com.example.booksapp.di

import android.app.Application
import androidx.room.Room
import com.example.booksapp.data.local.dao.BookDao
import com.example.booksapp.data.local.database.BooksDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideBooksDatabase(application: Application): BooksDatabase {
        return Room.databaseBuilder(
            application,
            BooksDatabase::class.java,
            "books_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideBookDao(database: BooksDatabase): BookDao {
        return database.bookDao()
    }
}