package com.example.gamevault.viewmodel

import com.example.gamevault.domain.model.WorkshopItem

sealed interface LocationUiState {
    data object Idle : LocationUiState
    data object Loading : LocationUiState
    data class Success(
        val city: String,
        val workshopItems: List<WorkshopItem> = emptyList()
    ) : LocationUiState
    data class Error(val message: String) : LocationUiState
}
