package com.example.gamevault.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// No image here: drawable ids change between builds, so the cover is looked up by game id.
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val genre: String,
    val rating: Double,
    val releaseYear: Int,
    val description: String
)
