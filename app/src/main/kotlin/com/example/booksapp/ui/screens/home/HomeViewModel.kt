package com.example.booksapp.ui.screens.home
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
import javax.inject.Inject // 👈 أهم سطر: javax مش jakarta!
// 📦 صندوق يجمع كل حالات شاشة الهوم (الكتب + التحميل + الخطأ)
data class HomeUiState(
    val books: List<BookEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val booksRepository: BooksRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeBooks()
        refreshBooks()
    }

    // 1️⃣ مراقبة الكتب من الداتابيز لايف وتحديث الشاشة تلقائياً
    private fun observeBooks() {
        viewModelScope.launch {
            booksRepository.getBooks().collect { booksList ->
                _uiState.update { it.copy(books = booksList) }
            }
        }
    }

    // 2️⃣ جلب الكتب من النت مع حماية التطبيق بـ try / catch / finally
    fun refreshBooks() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
                booksRepository.refreshBooks()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    // 3️⃣ زرار القلب ❤️
    fun toggleFavorite(book: BookEntity) {
        viewModelScope.launch {
            booksRepository.toggleFavorite(book)
        }
    }
}
