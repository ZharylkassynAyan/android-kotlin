package com.example.gamevault

import com.example.gamevault.data.getWorkshopItemsForCity
import com.example.gamevault.presentation.LocationUiState
import com.example.gamevault.presentation.LocationViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LocationViewModelTest {

    private lateinit var viewModel: LocationViewModel

    @Before
    fun setUp() {
        viewModel = LocationViewModel()
    }

    @Test
    fun `initial location state is Idle`() {
        assertEquals(LocationUiState.Idle, viewModel.locationUiState.value)
    }

    @Test
    fun `onPermissionDenied updates state to Error`() {
        viewModel.onPermissionDenied()
        val state = viewModel.locationUiState.value
        assertTrue(state is LocationUiState.Error)
        assertEquals(R.string.location_permission_denied, (state as LocationUiState.Error).messageRes)
    }

    @Test
    fun `getWorkshopItemsForCity returns items for Seattle`() {
        val items = getWorkshopItemsForCity("Seattle")
        assertTrue(items.isNotEmpty())
        assertTrue(items.any { it.region == "Seattle" })
    }

    @Test
    fun `getWorkshopItemsForCity returns items for Almaty`() {
        val items = getWorkshopItemsForCity("Almaty")
        assertTrue(items.isNotEmpty())
        assertTrue(items.any { it.region == "Almaty" })
    }

    @Test
    fun `getWorkshopItemsForCity returns items for unknown city`() {
        val items = getWorkshopItemsForCity("Tokyo")
        assertTrue(items.isNotEmpty())
        assertTrue(items.any { it.region == "Tokyo" })
    }
}
