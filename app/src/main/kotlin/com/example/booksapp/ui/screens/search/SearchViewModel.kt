package com.example.booksapp.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.data.repository.BooksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val searchResults: List<BookEntity> = emptyList(),
    val topRatedBooks: List<BookEntity> = emptyList(),
    val newReleaseBooks: List<BookEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val booksRepository: BooksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        observeFavorites()
        loadDiscoverBooks()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            booksRepository.getFavoriteBooks().collect { favoriteBooks ->
                val favoriteIds = favoriteBooks.map { it.id }.toSet()
                _uiState.update { state ->
                    state.copy(
                        searchResults = syncFavorites(state.searchResults, favoriteIds),
                        topRatedBooks = syncFavorites(state.topRatedBooks, favoriteIds),
                        newReleaseBooks = syncFavorites(state.newReleaseBooks, favoriteIds)
                    )
                }
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        if (newQuery.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList(), errorMessage = null) }
        }
    }

    fun searchBooks() {
        val currentQuery = _uiState.value.query.trim()
        if (currentQuery.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val results = booksRepository.searchBooks(query = currentQuery)
                _uiState.update { it.copy(searchResults = results) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "حدث خطأ أثناء البحث") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun loadDiscoverBooks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val topRated = booksRepository.getTopRatedBooks()
                _uiState.update { it.copy(topRatedBooks = topRated) }

                val newRelease = booksRepository.getNewReleaseBooks()
                _uiState.update { it.copy(newReleaseBooks = newRelease) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "تعذر تحميل قوائم الكتب") }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun toggleFavorite(book: BookEntity) {
        viewModelScope.launch {
            // Repository already toggles isfavorite in the database
            // After toggle, refresh all affected lists from the database
            booksRepository.toggleFavorite(book)
            // Refresh search results list
            val updatedSearchResults = updateFavoriteInList(
                _uiState.value.searchResults,
                book.id,
                !book.isfavorite  // Repository already flipped it, so get the new value
            )
            // Refresh top rated books list
            val updatedTopRated = updateFavoriteInList(
                _uiState.value.topRatedBooks,
                book.id,
                !book.isfavorite
            )
            // Refresh new release books list
            val updatedNewRelease = updateFavoriteInList(
                _uiState.value.newReleaseBooks,
                book.id,
                !book.isfavorite
            )
            _uiState.update { state ->
                state.copy(
                    searchResults = updatedSearchResults,
                    topRatedBooks = updatedTopRated,
                    newReleaseBooks = updatedNewRelease
                )
            }
        }
    }

    fun cacheBook(bookId: String) {
        val state = _uiState.value
        val book = (state.searchResults + state.topRatedBooks + state.newReleaseBooks)
            .firstOrNull { it.id == bookId } ?: return
        viewModelScope.launch {
            booksRepository.cacheBook(book)
        }
    }
    private fun syncFavorites(
        books: List<BookEntity>,
        favoriteIds: Set<String>
    ): List<BookEntity> = books.map { book ->
        book.copy(isfavorite = favoriteIds.contains(book.id))
    }

    private fun updateFavoriteInList(
        books: List<BookEntity>,
        bookId: String,
        isFavorite: Boolean
    ): List<BookEntity> {
        val updatedList = mutableListOf<BookEntity>()
        for (item in books) {
            if (item.id == bookId) {
                updatedList.add(item.copy(isfavorite = isFavorite))
            } else {
                updatedList.add(item)
            }
        }
        return updatedList
    }
}
