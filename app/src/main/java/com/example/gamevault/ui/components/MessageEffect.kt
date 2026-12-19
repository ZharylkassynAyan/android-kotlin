package com.example.gamevault.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.Flow

/** Shows every string-resource id that arrives on [messages] as a Snackbar. */
@Composable
fun MessageEffect(messages: Flow<Int>, hostState: SnackbarHostState) {
    val context = LocalContext.current
    LaunchedEffect(messages) {
        messages.collect { hostState.showSnackbar(context.getString(it)) }
    }
}
