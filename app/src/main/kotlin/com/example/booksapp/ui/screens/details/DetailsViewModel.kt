package com.example.booksapp.ui.screens.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.data.repository.BooksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val booksRepository: BooksRepository
) : ViewModel() {

    // 1️⃣ مكان بنشيل فيه الكتاب عشان الشاشة تعرضه (القراءة بس للشاشة)
    private val _book = MutableStateFlow<BookEntity?>(null)
    val book: StateFlow<BookEntity?> = _book.asStateFlow()

    private var loadJob: Job? = null

    // 2️⃣ دالة عادية (بدون suspend!) بتجيب الكتاب وتراقبه لايف من الداتابيز
    fun loadBook(id: String) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            booksRepository.getBookById(id).collect { result ->
                _book.value = result
            }
        }
    }

    // 3️⃣ دالة عادية لزرار القلب ❤️ بتشغل الكوروتين جواها
    fun toggleFavorite(book: BookEntity) {
        viewModelScope.launch {
            booksRepository.toggleFavorite(book)
        }
    }
}

