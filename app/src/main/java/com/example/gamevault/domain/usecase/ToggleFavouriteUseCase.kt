package com.example.gamevault.domain.usecase

import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.FavouritesRepository

class ToggleFavouriteUseCase(
    private val favouritesRepository: FavouritesRepository
) {
    suspend operator fun invoke(game: Game, isFavourite: Boolean) {
        if (isFavourite) {
            favouritesRepository.remove(game.id)
        } else {
            favouritesRepository.add(game)
        }
    }
}
