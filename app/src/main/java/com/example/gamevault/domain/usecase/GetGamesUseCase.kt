package com.example.gamevault.domain.usecase

import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow

class GetGamesUseCase(
    private val gameRepository: GameRepository
) {
    fun observe(): Flow<List<Game>> = gameRepository.observeGames()

    suspend fun refresh() {
        gameRepository.refresh()
    }
}
