package com.example.gamevault

import com.example.gamevault.domain.model.Game
import com.example.gamevault.domain.usecase.FilterGamesUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterGamesUseCaseTest {

    private val filter = FilterGamesUseCase()
    private val games = listOf(
        Game(1, "Hollow Knight", "Metroidvania", 4.8, 2017, "", 0),
        Game(2, "Dark Souls III", "Action RPG", 4.8, 2016, "", 0),
        Game(3, "Monster Hunter Rise", "Action RPG", 4.6, 2021, "", 0)
    )

    @Test
    fun `all genres and empty search return every game`() {
        assertEquals(games, filter(games, "", FilterGamesUseCase.ALL))
    }

    @Test
    fun `search ignores case and surrounding spaces`() {
        assertEquals(listOf(games[0]), filter(games, "  hollow ", FilterGamesUseCase.ALL))
    }

    @Test
    fun `genre and search work together`() {
        assertEquals(listOf(games[2]), filter(games, "rise", "Action RPG"))
        assertEquals(emptyList<Game>(), filter(games, "hollow", "Action RPG"))
    }

    @Test
    fun `genres starts with All and has no duplicates`() {
        assertEquals(listOf("All", "Metroidvania", "Action RPG"), filter.genres(games))
    }
}
