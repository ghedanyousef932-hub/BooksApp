package com.example.booksapp.ui.screens.home
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.booksapp.R
import com.example.booksapp.data.local.entity.BookEntity
import com.example.booksapp.ui.components.BookCard
import com.example.booksapp.ui.theme.BooksAppTheme

private val PromoBannerBackground = Color(0xFFFDF1C6)
private val PromoBannerBorder = Color(0xFF333333)
private val IndicatorInactiveColor = Color(0xFFE0E0E0)

private val AuthorAvatars = listOf(
    R.drawable.img_author_1,
    R.drawable.img_author_2,
    R.drawable.img_author_3,
    R.drawable.img_author_4
)

private val PromoMessages = listOf(
    "Premium free for\nthe next 3 Months",
    "Read anywhere with\nOffline Mode",
    "Save your favorite\nbooks in one tap",
    "Explore Top Rated &\nNew Releases"
)

private val FallbackAuthors = listOf(
    "Alice Schertle",
    "Donn Felker",
    "Neil Smyth",
    "Robert C. Martin"
)

@Composable
fun HomeDestination(
    onBookClick: (String) -> Unit = {},
    onAuthorClick: (String) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        onBookClick = onBookClick,
        onFavoriteClick = { book -> viewModel.toggleFavorite(book) },
        onRetryClick = { viewModel.refreshBooks() },
        onAuthorClick = onAuthorClick,
        modifier = modifier,
    )
}

@Composable
fun HomeContent(
    uiState: HomeUiState,
    onBookClick: (String) -> Unit,
    onFavoriteClick: (BookEntity) -> Unit,
    onRetryClick: () -> Unit,
    onAuthorClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 16.dp)
    ) {
        Text(
            text = "Discover Books",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(345.dp)
        ) {
            when {
                uiState.isLoading && uiState.books.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.errorMessage != null && uiState.books.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onRetryClick) {
                            Text("Retry")
                        }
                    }
                }

                uiState.books.isEmpty() -> {
                    Text(
                        text = "No books found",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyHorizontalGrid(
                        rows = GridCells.Fixed(1),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(17.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.books,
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
        }

        Spacer(modifier = Modifier.height(16.dp))

        PromoBannerSection()

        Spacer(modifier = Modifier.height(24.dp))

        val authors = remember(uiState.books) {
            val fromBooks = uiState.books
                .map { it.authorName }
                .filter { it.isNotBlank() && it != "Unknown Author" }
                .distinct()
            if (fromBooks.isNotEmpty()) fromBooks.take(6) else FallbackAuthors
        }

        PopularAuthorsSection(
            authors = authors,
            onAuthorClick = onAuthorClick,
        )
    }
}

@Composable
private fun PromoBannerSection(
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { PromoMessages.size })

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PromoBannerBackground),
                border = BorderStroke(1.5.dp, PromoBannerBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = PromoMessages[page],
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E1E2D)
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Image(
                        painter = painterResource(id = R.drawable.ic_premium_diamond),
                        contentDescription = "Premium",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(pagerState.pageCount) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) Color.Black else IndicatorInactiveColor)
                )
            }
        }
    }
}

@Composable
private fun PopularAuthorsSection(
    authors: List<String>,
    onAuthorClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Popular Authors",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )


        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(authors) { index, authorName ->
                val avatarRes = AuthorAvatars[index % AuthorAvatars.size]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onAuthorClick(authorName) }
                        .padding(vertical = 4.dp)
                ) {
                    Image(
                        painter = painterResource(id = avatarRes),
                        contentDescription = authorName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = authorName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeContentPreview() {
    BooksAppTheme {
        HomeContent(
            uiState = HomeUiState(
                books = listOf(
                    BookEntity("1", "Clean Architecture", "Robert C. Martin", 2017, "", isfavorite = true),
                    BookEntity("2", "Kotlin in Action", "Dmitry Jemerov", 2017, "", isfavorite = false),
                    BookEntity("3", "Android Programming", "Bill Phillips", 2021, "", isfavorite = false),
                    BookEntity("4", "Effective Java", "Joshua Bloch", 2018, "", isfavorite = true)
                )
            ),
            onBookClick = {},
            onFavoriteClick = {},
            onRetryClick = {}
        )
    }
}
