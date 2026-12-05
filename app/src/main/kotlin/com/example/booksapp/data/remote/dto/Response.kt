package com.example.booksapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BookSearchResponseDto(
	@SerializedName("numFound")
	val numFound: Int? = null,

	@SerializedName("start")
	val start: Int? = null,

	@SerializedName("docs")
	val docs: List<BookDto>? = null
)

data class BookDto(
	@SerializedName("key")
	val key: String? = null, // مثال: "/works/OL17618370W"

	@SerializedName("title")
	val title: String? = null,

	@SerializedName("author_name")
	val authorName: List<String>? = null,

	@SerializedName("first_publish_year")
	val firstPublishYear: Int? = null,

	@SerializedName("cover_i")
	val coverI: Long? = null,

	@SerializedName("edition_count")
	val editionCount: Int? = null,

	@SerializedName("language")
	val language: List<String>? = null
) {
	val coverUrl: String?
		get() = coverI?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }


	val displayAuthor: String
		get() = authorName?.firstOrNull() ?: "Unknown Author"

	// معرّف نظيف للكتاب بدون "/works/"
	val id: String
		get() = key?.removePrefix("/works/") ?: ""
}