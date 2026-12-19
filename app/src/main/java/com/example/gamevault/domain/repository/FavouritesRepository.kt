package com.example.gamevault.domain.repository

import com.example.gamevault.domain.model.Favourite
import com.example.gamevault.domain.model.Game
import kotlinx.coroutines.flow.Flow

interface FavouritesRepository {
    fun observeFavourites(): Flow<List<Favourite>>
    suspend fun add(game: Game)
    suspend fun remove(gameId: Int)
    suspend fun setPlayed(gameId: Int, played: Boolean)
}
