package com.example.gamevault.domain.repository

import com.example.gamevault.domain.model.Game
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    /** Games saved on the device. Emits again whenever [refresh] stores new data. */
    fun observeGames(): Flow<List<Game>>

    /** Downloads the games and saves them. Throws if the network is not available. */
    suspend fun refresh()
}
