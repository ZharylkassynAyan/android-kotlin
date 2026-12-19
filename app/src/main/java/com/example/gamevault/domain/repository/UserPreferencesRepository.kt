package com.example.gamevault.domain.repository

interface UserPreferencesRepository {
    fun getLastSearchQuery(): String
    fun saveLastSearchQuery(query: String)
}
