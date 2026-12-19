package com.example.gamevault.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.gamevault.domain.repository.UserPreferencesRepository

class UserPreferencesRepositoryImpl(
    context: Context
) : UserPreferencesRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("gamevault_prefs", Context.MODE_PRIVATE)

    override fun getLastSearchQuery(): String {
        return prefs.getString("last_search_query", "") ?: ""
    }

    override fun saveLastSearchQuery(query: String) {
        prefs.edit().putString("last_search_query", query).apply()
    }
}
