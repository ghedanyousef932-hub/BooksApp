package com.example.booksapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.booksapp.ui.navigation.DetailsDestination
import com.example.booksapp.ui.navigation.FavoritesDestination
import com.example.booksapp.ui.navigation.HomeDestination
import com.example.booksapp.ui.navigation.SearchDestination
import com.example.booksapp.ui.theme.BottomNavBackground
import com.example.booksapp.ui.theme.BottomNavSelected
import com.example.booksapp.ui.theme.BottomNavUnselected
import com.example.booksapp.ui.theme.PrimaryPurpleContainer
import kotlin.reflect.KClass

/**
 * تعريف عناصر شريط التنقل السفلي مع الأيقونات والوجهات
 */
sealed class BottomNavItem<T : Any>(
    val title: String,
    val destination: T,
    val routeClass: KClass<T>,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Home : BottomNavItem<HomeDestination>(
        title = "Home",
        destination = HomeDestination,
        routeClass = HomeDestination::class,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    data object Search : BottomNavItem<SearchDestination>(
        title = "Search",
        destination = SearchDestination,
        routeClass = SearchDestination::class,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search
    )

    data object Favorites : BottomNavItem<FavoritesDestination>(
        title = "Saved",
        destination = FavoritesDestination,
        routeClass = FavoritesDestination::class,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder
    )
    data object Details : BottomNavItem<DetailsDestination>(
        title = "Details",
        destination = DetailsDestination(),
        routeClass = DetailsDestination::class,
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description
    )

    companion object {
        val items = listOf(Home, Search, Favorites, Details)
    }
}

/**
 * شريط التنقل السفلي المتناسق مع تصميم الفيجما وثيم التطبيق
 */
@Composable
fun BottomNavBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        modifier = modifier,
        containerColor = BottomNavBackground
    ) {
        BottomNavItem.items.forEach { item ->
            val isSelected = currentDestination?.hierarchy?.any {
                it.hasRoute(item.routeClass)
            } == true

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (item is BottomNavItem.Home) {
                        navController.popBackStack(HomeDestination, inclusive = false)
                    } else {
                        navController.navigate(item.destination) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BottomNavSelected,
                    selectedTextColor = BottomNavSelected,
                    indicatorColor = PrimaryPurpleContainer,
                    unselectedIconColor = BottomNavUnselected,
                    unselectedTextColor = BottomNavUnselected
                )
            )
        }
    }
}
