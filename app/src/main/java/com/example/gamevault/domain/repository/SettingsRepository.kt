package com.example.gamevault.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    /** true = dark, false = light, null = the user never chose, follow the system. */
    val darkTheme: Flow<Boolean?>
    suspend fun setDarkTheme(dark: Boolean)
}
