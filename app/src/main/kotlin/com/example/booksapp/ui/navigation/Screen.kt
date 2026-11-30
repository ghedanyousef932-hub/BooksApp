package com.example.booksapp.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeDestination
@Serializable
object SearchDestination
@Serializable
object FavoritesDestination
@Serializable
data class DetailsDestination(val bookId: String = "")