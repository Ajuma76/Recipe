package com.example.recipe.ui.navigation


import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.recipe.di.AppViewModelProvider
import com.example.recipe.ui.detail.RecipeDetailScreen
import com.example.recipe.ui.detail.RecipeDetailViewModel
import com.example.recipe.ui.favorites.FavoriteScreen
import com.example.recipe.ui.favorites.FavoritesViewModel
import com.example.recipe.ui.home.HomeScreen
import com.example.recipe.ui.home.HomeViewModel
import com.example.recipe.ui.mealPlan.MealPlanScreen
import com.example.recipe.ui.mealPlan.MealPlanViewModel
import com.example.recipe.ui.search.SearchScreen
import com.example.recipe.ui.search.SearchViewModel
import com.example.recipe.ui.settings.SettingsScreen
import com.example.recipe.ui.settings.SettingsViewModel


private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    BottomNavItem(Screen.Home,      "Home",      Icons.Filled.Home,         Icons.Outlined.Home),
    BottomNavItem(Screen.Search,    "Search",    Icons.Filled.Search,       Icons.Outlined.Search),
    BottomNavItem(Screen.MealPlan,  "Plan",      Icons.Filled.CalendarMonth,Icons.Outlined.CalendarMonth),
    BottomNavItem(Screen.Favorites, "Saved",     Icons.Filled.Bookmark,     Icons.Outlined.Bookmark),
    BottomNavItem(Screen.Settings,  "Settings",  Icons.Filled.Settings,     Icons.Outlined.Settings),
)


@Composable
fun RecipeNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Hide bottom bar on detail screen
    val showBottomBar = navItems.any {
        currentDestination?.hierarchy?.any {  d -> d.route == it.screen.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    navItems.forEach { item ->
                        val selected = currentDestination
                            ?.hierarchy
                            ?.any { it.route == item.screen.route } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route){
                val vm : HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
                HomeScreen(
                    viewModel = vm,
                    onRecipeClick = { id ->
                    navController.navigate(Screen.RecipeDetail.createRoute(id))
                })
            }

            composable(Screen.Search.route){
                val vm: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory)
                SearchScreen(
                    viewModel = vm,
                    onRecipeClick = { id->
                    navController.navigate(Screen.RecipeDetail.createRoute(id))
                })
            }

            composable(Screen.MealPlan.route){
                val vm: MealPlanViewModel = viewModel(factory = AppViewModelProvider.Factory)
                MealPlanScreen(
                    viewModel = vm,
                    onRecipeClick = { id->
                    navController.navigate(Screen.RecipeDetail.createRoute(id))
                })
            }

            composable(Screen.Favorites.route){
                val vm: FavoritesViewModel = viewModel(factory = AppViewModelProvider.Factory)
                FavoriteScreen(
                    viewModel = vm,
                    onRecipeClick = { id ->
                    navController.navigate(Screen.RecipeDetail.createRoute(id))
                })
            }

            composable(Screen.Settings.route){
                val vm: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
                SettingsScreen(viewModel = vm)
            }

            composable(
                Screen.RecipeDetail.route,
                arguments = listOf(navArgument(Screen.RecipeDetail.ARG_RECIPE_ID){
                    type = NavType.IntType
                })
            ){
                // SavedStateHandle is automatically populated with recipeId
                // by the ViewModel system — no manual argument extraction needed
                val vm : RecipeDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
                RecipeDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() } )
            }
        }
    }
}
