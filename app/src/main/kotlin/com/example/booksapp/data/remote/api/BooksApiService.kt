package com.example.booksapp.data.remote.api

import com.example.booksapp.data.remote.dto.BookSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface BooksApiService {

    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("sort") sort: String? = null
    ): BookSearchResponseDto

    @GET("search.json")
    suspend fun getTopRatedBooks(
        @Query("q") query: String = "subject:fiction",
        @Query("sort") sort: String = "rating",
        @Query("page") page: Int = 1
    ): BookSearchResponseDto

    @GET("search.json")
    suspend fun getNewReleaseBooks(
        @Query("q") query: String = "first_publish_year:2025",
        @Query("sort") sort: String = "rating",
        @Query("page") page: Int = 1
    ): BookSearchResponseDto
}
