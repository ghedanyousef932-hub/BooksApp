package com.example.booksapp.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.data.repository.BooksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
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
        _uiState.update { state ->
            if (newQuery.isBlank()) {
                state.copy(query = newQuery, searchResults = emptyList(), errorMessage = null)
            } else {
                state.copy(query = newQuery)
            }
        }
    }

    fun searchBooks() {
        val currentQuery = _uiState.value.query.trim()
        if (currentQuery.isEmpty()) return

        launchWithLoading("حدث خطأ أثناء البحث") {
            val results = booksRepository.searchBooks(query = currentQuery)
            _uiState.update { it.copy(searchResults = results) }
        }
    }

    fun loadDiscoverBooks() {
        launchWithLoading("تعذر تحميل قوائم الكتب") {
            val topRated = booksRepository.getTopRatedBooks()
            val newRelease = booksRepository.getNewReleaseBooks()
            _uiState.update {
                it.copy(
                    topRatedBooks = topRated,
                    newReleaseBooks = newRelease
                )
            }
        }
    }

    fun toggleFavorite(book: BookEntity) {
        viewModelScope.launch {
            booksRepository.toggleFavorite(book)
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

    private fun launchWithLoading(
        defaultError: String,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: defaultError) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun syncFavorites(
        books: List<BookEntity>,
        favoriteIds: Set<String>
    ): List<BookEntity> = books.map { book ->
        book.copy(isfavorite = favoriteIds.contains(book.id))
    }
}
