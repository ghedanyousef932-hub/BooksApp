package com.example.booksapp.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.ui.components.FavCard
import com.example.booksapp.ui.theme.BooksAppTheme

@Composable
fun FavoritesDestination(
    onBookClick: (String) -> Unit = {},
    viewModel: FavoritesViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val favoriteBooks by viewModel.favoriteBooks.collectAsStateWithLifecycle()

    FavoritesContent(
        favoriteBooks = favoriteBooks,
        onBookClick = onBookClick,
        onFavoriteClick = viewModel::toggleFavorite,
        modifier = modifier
    )
}

@Composable
fun FavoritesContent(
    favoriteBooks: List<BookEntity>,
    onBookClick: (String) -> Unit,
    onFavoriteClick: (BookEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Favorites",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        )

        if (favoriteBooks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No favorites found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(
                    items = favoriteBooks,
                    key = { it.id }
                ) { book ->
                    FavCard(
                        book = book,
                        onBookClick = { onBookClick(book.id) },
                        onFavoriteClick = { onFavoriteClick(book) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FavoritesContentPreview() {
    val sampleBooks = listOf(
        BookEntity("1", "Clean Architecture", "Robert C. Martin", 2017, "", isfavorite = true),
        BookEntity("2", "Kotlin in Action", "Dmitry Jemerov", 2017, "", isfavorite = true),
        BookEntity("3", "Android Programming", "Bill Phillips", 2021, "", isfavorite = true),
        BookEntity("4", "Effective Java", "Joshua Bloch", 2018, "", isfavorite = true)
    )
    BooksAppTheme {
        FavoritesContent(
            favoriteBooks = sampleBooks,
            onBookClick = {},
            onFavoriteClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesEmptyPreview() {
    BooksAppTheme {
        FavoritesContent(
            favoriteBooks = emptyList(),
            onBookClick = {},
            onFavoriteClick = {}
        )
    }
}
