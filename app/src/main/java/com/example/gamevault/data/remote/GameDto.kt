package com.example.gamevault.data.remote

import com.google.gson.annotations.SerializedName

data class GameDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("genre") val genre: String,
    @SerializedName("rating") val rating: Double,
    @SerializedName("releaseYear") val releaseYear: Int,
    @SerializedName("description") val description: String
)
