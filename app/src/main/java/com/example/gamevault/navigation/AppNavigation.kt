package com.example.gamevault.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gamevault.domain.repository.AuthRepository
import com.example.gamevault.presentation.SettingsViewModel
import com.example.gamevault.ui.screens.FavouritesRoute
import com.example.gamevault.ui.screens.GameDetailRoute
import com.example.gamevault.ui.screens.LibraryRoute
import com.example.gamevault.ui.screens.LoginRoute
import com.example.gamevault.ui.theme.GameVaultTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun AppRoot() {
    val settingsViewModel: SettingsViewModel = koinViewModel()
    val darkSetting by settingsViewModel.darkTheme.collectAsStateWithLifecycle()

    GameVaultTheme(darkTheme = darkSetting ?: isSystemInDarkTheme()) {
        AppNavigation(settingsViewModel)
    }
}

@Composable
fun AppNavigation(settingsViewModel: SettingsViewModel) {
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
                locationViewModel = koinViewModel(),
                settingsViewModel = settingsViewModel,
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
