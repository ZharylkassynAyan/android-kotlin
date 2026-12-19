package com.example.gamevault.data.remote

import retrofit2.http.GET

interface GameApiService {
    @GET("games")
    suspend fun getGames(): List<GameDto>
}
