package com.example.gamevault.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gamevault.domain.repository.AuthRepository
import com.example.gamevault.ui.screens.FavouritesRoute
import com.example.gamevault.ui.screens.GameDetailRoute
import com.example.gamevault.ui.screens.LibraryRoute
import com.example.gamevault.ui.screens.LoginRoute
import com.example.gamevault.viewmodel.GameViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authRepository: AuthRepository = koinInject()

    val startDestination = remember {
        if (authRepository.currentUserId != null) "library" else "login"
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable("login") {
            LoginRoute(
                onSignedIn = {
                    navController.navigate("library") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("library") {
            // ViewModels created here belong to this screen's back stack entry.
            LibraryRoute(
                gameViewModel = koinViewModel(),
                favouritesViewModel = koinViewModel(),
                onGameClick = { id -> navController.navigate("detail/$id") },
                onFavouritesClick = {
                    navController.navigate("favourites") { launchSingleTop = true }
                },
                onSignedOut = {
                    navController.navigate("login") {
                        popUpTo("library") { inclusive = true }
                    }
                }
            )
        }

        composable("favourites") { entry ->
            val libraryEntry = remember(entry) { navController.getBackStackEntry("library") }
            FavouritesRoute(
                favouritesViewModel = koinViewModel(viewModelStoreOwner = libraryEntry),
                onBackClick = { navController.popBackStack() },
                onGameClick = { id -> navController.navigate("detail/$id") }
            )
        }

        composable(
            route = "detail/{gameId}",
            arguments = listOf(navArgument("gameId") { type = NavType.IntType })
        ) { entry ->
            val libraryEntry = remember(entry) { navController.getBackStackEntry("library") }
            val gameId = entry.arguments?.getInt("gameId") ?: 0
            GameDetailRoute(
                gameViewModel = koinViewModel(viewModelStoreOwner = libraryEntry),
                favouritesViewModel = koinViewModel(viewModelStoreOwner = libraryEntry),
                gameId = gameId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
