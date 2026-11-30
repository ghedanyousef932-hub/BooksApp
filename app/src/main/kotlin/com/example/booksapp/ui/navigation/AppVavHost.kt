package com.example.booksapp.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.booksapp.ui.screens.details.DetailsDestination as DetailsScreen
import com.example.booksapp.ui.screens.favorites.FavoritesDestination as FavoritesScreen
import com.example.booksapp.ui.screens.home.HomeDestination as HomeScreen
import com.example.booksapp.ui.screens.search.SearchDestination as SearchScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = HomeDestination,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
        modifier = modifier
    ) {
        composable<HomeDestination> {
            HomeScreen(
                onBookClick = {
                    navController.navigate(DetailsDestination(bookId = it))
                },

            )
        }
        composable<SearchDestination> {
            SearchScreen(
                onBookClick = {
                    navController.navigate(DetailsDestination(bookId = it))
                }
            )
        }
        composable<FavoritesDestination> {
            FavoritesScreen(
                onBookClick = {
                    navController.navigate(DetailsDestination(bookId = it))
                }
            )
        }
        composable<DetailsDestination> { backStackEntry ->
            val args = backStackEntry.toRoute<DetailsDestination>()
            DetailsScreen(
                bookId = args.bookId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
