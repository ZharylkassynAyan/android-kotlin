package com.example.gamevault.data

import com.example.gamevault.R
import com.example.gamevault.data.local.GameEntity
import com.example.gamevault.data.remote.GameDto
import com.example.gamevault.domain.model.Game

fun GameDto.toEntity() = GameEntity(
    id = id,
    title = title,
    genre = genre,
    rating = rating,
    releaseYear = releaseYear,
    description = description
)

fun GameEntity.toDomain() = Game(
    id = id,
    title = title,
    genre = genre,
    rating = rating,
    releaseYear = releaseYear,
    description = description,
    imageRes = gameImageRes(id)
)

fun gameImageRes(gameId: Int): Int = when (gameId) {
    2 -> R.drawable.img_dbh
    3 -> R.drawable.img_ds
    4 -> R.drawable.img_hk
    5 -> R.drawable.img_ksh
    6 -> R.drawable.img_mhr
    7 -> R.drawable.img_sn
    8 -> R.drawable.img_sof
    9 -> R.drawable.img_strw
    10 -> R.drawable.img_ter
    else -> R.drawable.img_ark
}
