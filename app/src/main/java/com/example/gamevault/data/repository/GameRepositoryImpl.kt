package com.example.gamevault.data.repository

import com.example.gamevault.R
import com.example.gamevault.data.remote.GameApiService
import com.example.gamevault.data.remote.GameDto
import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.repository.GameRepository

class GameRepositoryImpl(
    private val apiService: GameApiService
) : GameRepository {

    override suspend fun getGames(): List<Game> {
        val dtos = apiService.getGames()
        return dtos.map { it.toDomainModel() }
    }

    private fun GameDto.toDomainModel(): Game {
        val imageRes = when (id) {
            1 -> R.drawable.img_ark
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
        return Game(
            id = id,
            title = title,
            genre = genre,
            rating = rating,
            releaseYear = releaseYear,
            description = description,
            imageRes = imageRes
        )
    }
}
