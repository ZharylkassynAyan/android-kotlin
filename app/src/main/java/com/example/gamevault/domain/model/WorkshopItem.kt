package com.example.gamevault.domain.model

data class WorkshopItem(
    val id: Int,
    val title: String,
    val gameTitle: String,
    val author: String,
    val rating: Double,
    val downloads: Int,
    val description: String,
    val region: String,
    val tag: String = "Popular Near You"
)
