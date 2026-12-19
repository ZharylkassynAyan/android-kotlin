package com.example.gamevault.domain.usecase

import com.example.gamevault.domain.model.Game

class FilterGamesUseCase {

    operator fun invoke(games: List<Game>, query: String, genre: String): List<Game> {
        val text = query.trim()
        return games.filter { game ->
            (genre == ALL || game.genre == genre) && game.title.contains(text, ignoreCase = true)
        }
    }

    fun genres(games: List<Game>): List<String> = listOf(ALL) + games.map { it.genre }.distinct()

    companion object {
        const val ALL = "All"
    }
}
