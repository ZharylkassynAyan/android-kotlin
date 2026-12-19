package com.example.gamevault.data.remote

import com.example.gamevault.data.gameImageRes
import com.example.gamevault.domain.model.Favourite
import com.example.gamevault.domain.model.Game
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class FavouriteDto(
    @DocumentId val id: String = "",
    val gameId: Int = 0,
    val title: String = "",
    val genre: String = "",
    val rating: Double = 0.0,
    val releaseYear: Int = 0,
    val description: String = "",
    val played: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

fun Game.toDto() = FavouriteDto(
    gameId = id,
    title = title,
    genre = genre,
    rating = rating,
    releaseYear = releaseYear,
    description = description
)

fun FavouriteDto.toFavourite() = Favourite(
    game = Game(
        id = gameId,
        title = title,
        genre = genre,
        rating = rating,
        releaseYear = releaseYear,
        description = description,
        imageRes = gameImageRes(gameId)
    ),
    played = played
)
