package com.example.booksapp.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.data.repository.BooksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val booksRepository: BooksRepository
) : ViewModel() {

    // 1️⃣ ليستة الكتب المفضلة (تبدأ بليستة فاضية emptyList)
    private val _favoriteBooks = MutableStateFlow<List<BookEntity>>(emptyList())
    val favoriteBooks: StateFlow<List<BookEntity>> = _favoriteBooks.asStateFlow()

    // 2️⃣ يبدأ يراقب المفضلة تلقائياً أول ما الشاشة تتعمل
    init {
        loadFavoriteBooks()
    }

    // 3️⃣ خليناها private عشان تتنادى مرة واحدة في init وتفضل تراقب التغييرات لايف
    private fun loadFavoriteBooks() {
        viewModelScope.launch {
            booksRepository.getFavoriteBooks().collect { books ->
                _favoriteBooks.value = books
            }
        }
    }

    // 4️⃣ دالة زرار القلب ❤️ عشان يشيل الكتاب من المفضلة
    fun toggleFavorite(book: BookEntity) {
        viewModelScope.launch {
            booksRepository.toggleFavorite(book)
        }
    }
}