package com.example.gamevault.domain.repository

import com.example.gamevault.domain.model.Game

interface GameRepository {
    suspend fun getGames(): List<Game>
}
