package com.example.gamevault.presentation

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamevault.R
import com.example.gamevault.domain.model.Favourite
import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.FavouritesRepository
import com.example.gamevault.domain.usecase.ToggleFavouriteUseCase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface FavouritesUiState {
    data object Loading : FavouritesUiState
    data class Error(@StringRes val messageRes: Int) : FavouritesUiState
    data class Success(val favourites: List<Favourite>) : FavouritesUiState {
        val ids: Set<Int> get() = favourites.map { it.game.id }.toSet()
    }
}

class FavouritesViewModel(
    private val repository: FavouritesRepository,
    private val toggleFavourite: ToggleFavouriteUseCase,
    private val analytics: FirebaseAnalytics
) : ViewModel() {

    private val retry = MutableStateFlow(0)

    // One-time messages for a Snackbar (a failed write, for example).
    private val _messages = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val messages: SharedFlow<Int> = _messages.asSharedFlow()

    // Live list: Firestore snapshots -> UiState. Changing `retry` restarts the listener.
    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<FavouritesUiState> = retry
        .flatMapLatest {
            repository.observeFavourites()
                .map<List<Favourite>, FavouritesUiState> { FavouritesUiState.Success(it) }
                .onStart { emit(FavouritesUiState.Loading) }
                .catch { emit(FavouritesUiState.Error(R.string.error_load_favourites)) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavouritesUiState.Loading)

    fun onRetry() = retry.update { it + 1 }

    fun onFavouriteClick(game: Game) {
        val isFavourite = (state.value as? FavouritesUiState.Success)?.ids?.contains(game.id) == true
        viewModelScope.launch {
            try {
                if (!isFavourite) {
                    analytics.logEvent("favourite_added") { param("genre", game.genre) }
                }
                toggleFavourite(game, isFavourite)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GameVault", "Favourite write failed", e)
                _messages.tryEmit(R.string.error_favourite_failed)
            }
        }
    }

    fun onPlayedChange(gameId: Int, played: Boolean) {
        analytics.logEvent("game_played_toggled") { param("played", if (played) "yes" else "no") }
        viewModelScope.launch {
            try {
                repository.setPlayed(gameId, played)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GameVault", "Played update failed", e)
                _messages.tryEmit(R.string.error_favourite_failed)
            }
        }
    }

    // Screen views for all three screens are logged here, since this ViewModel exists on all of them.
    fun logScreen(name: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, name)
        }
    }
}
