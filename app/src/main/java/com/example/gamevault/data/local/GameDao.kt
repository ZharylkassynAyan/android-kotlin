package com.example.gamevault.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY id")
    fun observeAll(): Flow<List<GameEntity>>

    @Upsert
    suspend fun upsertAll(games: List<GameEntity>)
}
