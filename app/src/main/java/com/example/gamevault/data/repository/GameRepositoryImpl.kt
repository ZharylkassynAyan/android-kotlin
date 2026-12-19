package com.example.gamevault.data.repository

import com.example.gamevault.data.local.GameDao
import com.example.gamevault.data.remote.GameApiService
import com.example.gamevault.data.toDomain
import com.example.gamevault.data.toEntity
import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// The database is the single source of truth: the screen reads from it, the network only fills it.
class GameRepositoryImpl(
    private val apiService: GameApiService,
    private val dao: GameDao
) : GameRepository {

    override fun observeGames(): Flow<List<Game>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun refresh() {
        dao.upsertAll(apiService.getGames().map { it.toEntity() })
    }
}
