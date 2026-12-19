package com.example.gamevault.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.gamevault.R
import com.example.gamevault.domain.model.WorkshopItem
import com.example.gamevault.presentation.LocationUiState
import com.example.gamevault.ui.theme.GameVaultTheme
import com.example.gamevault.ui.theme.Spacing

@Composable
fun RegionalWorkshopSection(
    locationUiState: LocationUiState,
    onFetchLocation: (Context) -> Unit,
    onPermissionDenied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) onFetchLocation(context) else onPermissionDenied()
    }

    val requestLocation = {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) onFetchLocation(context)
        else permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            when (locationUiState) {
                is LocationUiState.Idle -> {
                    Header(title = stringResource(R.string.workshop_title))
                    Text(
                        text = stringResource(R.string.workshop_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.xs)
                    )
                    Button(
                        onClick = requestLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.md)
                    ) { Text(stringResource(R.string.workshop_button)) }
                }

                is LocationUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(Spacing.md))
                        Text(
                            text = stringResource(R.string.workshop_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is LocationUiState.Success -> {
                    Header(
                        title = stringResource(R.string.workshop_near, locationUiState.city),
                        onRefresh = requestLocation
                    )
                    Text(
                        text = stringResource(R.string.workshop_showing, locationUiState.city),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(Spacing.md))
                    AnimatedVisibility(visible = locationUiState.workshopItems.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            contentPadding = PaddingValues(bottom = Spacing.xs)
                        ) {
                            items(
                                locationUiState.workshopItems,
                                key = { item -> "${locationUiState.city}_${item.id}_${item.region}" }
                            ) { item -> WorkshopCard(item = item) }
                        }
                    }
                }

                is LocationUiState.Error -> {
                    Header(
                        title = stringResource(R.string.workshop_access_needed),
                        isError = true,
                        onRefresh = requestLocation
                    )
                    Text(
                        text = stringResource(locationUiState.messageRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.xs)
                    )
                    OutlinedButton(
                        onClick = requestLocation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = Spacing.md)
                    ) { Text(stringResource(R.string.workshop_button)) }
                }
            }
        }
    }
}

@Composable
private fun Header(
    title: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    onRefresh: (() -> Unit)? = null
) {
    val tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(Spacing.sm))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (onRefresh != null) {
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.workshop_refresh),
                    tint = tint
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegionalWorkshopSectionIdlePreview() {
    GameVaultTheme {
        RegionalWorkshopSection(
            locationUiState = LocationUiState.Idle,
            onFetchLocation = {},
            onPermissionDenied = {},
            modifier = Modifier.padding(Spacing.md)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RegionalWorkshopSectionSuccessPreview() {
    GameVaultTheme {
        RegionalWorkshopSection(
            locationUiState = LocationUiState.Success(
                city = "Seattle",
                workshopItems = listOf(
                    WorkshopItem(
                        id = 1,
                        title = "Pacific Northwest HD Textures",
                        gameTitle = "ARK: Survival Evolved",
                        author = "EmeraldModder",
                        rating = 4.9,
                        downloads = 15400,
                        description = "Enhances wilderness textures with high-resolution flora and realistic weather.",
                        region = "Seattle"
                    )
                )
            ),
            onFetchLocation = {},
            onPermissionDenied = {},
            modifier = Modifier.padding(Spacing.md)
        )
    }
}
