package com.example.booksapp.ui.screens.search
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.ui.components.BookCard
import com.example.booksapp.ui.theme.BooksAppTheme

@Composable
fun SearchDestination(
    onBookClick: (String) -> Unit = {},
    viewModel: SearchViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchContent(
        uiState = uiState,
        onBookClick = { bookId ->
            viewModel.cacheBook(bookId)
            onBookClick(bookId)
        },        onFavoriteClick = viewModel::toggleFavorite,
        onQueryChange = viewModel::onQueryChange,
        onSearchClick = viewModel::searchBooks,
        onRetryClick = viewModel::loadDiscoverBooks,
        modifier = modifier
    )
}

@Composable
fun SearchContent(
    uiState: SearchUiState,
    onBookClick: (String) -> Unit,
    onFavoriteClick: (BookEntity) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search books...") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            leadingIcon = {
                IconButton(onClick = {
                    keyboardController?.hide()
                    onSearchClick()
                }) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search"
                    )
                }
            },
            trailingIcon = {
                if (uiState.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    keyboardController?.hide()
                    onSearchClick()
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        val isInitialLoading = uiState.isLoading &&
            uiState.topRatedBooks.isEmpty() &&
            uiState.newReleaseBooks.isEmpty()
        val isSearchLoading = uiState.isLoading &&
            uiState.query.isNotBlank() &&
            uiState.searchResults.isEmpty()

        when {
            isInitialLoading || isSearchLoading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null &&
                uiState.searchResults.isEmpty() &&
                uiState.topRatedBooks.isEmpty() &&
                uiState.newReleaseBooks.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = {
                            if (uiState.query.isNotBlank()) onSearchClick() else onRetryClick()
                        }) {
                            Text("Retry")
                        }
                    }
                }
            }

            uiState.searchResults.isNotEmpty() -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(
                        items = uiState.searchResults,
                        key = { it.id }
                    ) { book ->
                        BookCard(
                            book = book,
                            onBookClick = { onBookClick(book.id) },
                            onFavoriteClick = { onFavoriteClick(book) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    if (uiState.errorMessage != null && uiState.query.isNotBlank()) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    if (uiState.topRatedBooks.isNotEmpty()) {
                        BooksHorizontalSection(
                            title = "Release",
                            books = uiState.topRatedBooks,
                            onBookClick = onBookClick,
                            onFavoriteClick = onFavoriteClick
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (uiState.newReleaseBooks.isNotEmpty()) {
                        BooksHorizontalSection(
                            title = "New Release",
                            books = uiState.newReleaseBooks,
                            onBookClick = onBookClick,
                            onFavoriteClick = onFavoriteClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BooksHorizontalSection(
    title: String,
    books: List<BookEntity>,
    onBookClick: (String) -> Unit,
    onFavoriteClick: (BookEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
        )
        Spacer(modifier = Modifier.height(14.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = books,
                key = { it.id }
            ) { book ->
                BookCard(
                    book = book,
                    onBookClick = { onBookClick(book.id) },
                    onFavoriteClick = { onFavoriteClick(book) }
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SearchContentPreview() {
    val sampleBooks = listOf(
        BookEntity("1", "Words of Radiance", "Brandon Sanderson", 2014, "", isfavorite = true),
        BookEntity("2", "Project Hail Mary", "Andy Weir", 2021, "", isfavorite = false),
        BookEntity("3", "Onyx Storm", "Rebecca Yarros", 2025, "", isfavorite = false)
    )
    BooksAppTheme {
        SearchContent(
            uiState = SearchUiState(
                topRatedBooks = sampleBooks,
                newReleaseBooks = sampleBooks
            ),
            onBookClick = {},
            onFavoriteClick = {},
            onQueryChange = {},
            onSearchClick = {},
            onRetryClick = {}
        )
    }
}
