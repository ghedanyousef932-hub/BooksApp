package com.example.booksapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "books")
data class BookEntity (
    @PrimaryKey val id: String,
    val title: String,
    val authorName: String,
    val PublishYear: Int,
    val coverUrl: String,
    val isfavorite: Boolean = false,
    val IsSaved: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis(),


)