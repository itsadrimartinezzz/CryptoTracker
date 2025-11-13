package com.uvg.martinez.adriana.myapplication.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uvg.martinez.adriana.myapplication.data.Asset
import kotlinx.serialization.Serializable


@Serializable
object AssetListRoute

@Serializable
data class AssetDetailRoute(val assetId: String)



@Composable
fun SimpleTopBar(
    title: String,
    showBack: Boolean = false,
    onBackClick: (() -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Baja todo el contenido para despegarlo del status bar
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBack && onBackClick != null) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }


            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}







@Composable
fun AssetListScreen(
    onAssetClick: (String) -> Unit,
    viewModel: AssetListViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            SimpleTopBar(title = "CryptoTracker")
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            state.indicatorText?.let {
                Text(
                    text = it,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            state.lastOfflineText?.let {
                Text(
                    text = it,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { viewModel.loadAssets() }) {
                    Text("Actualizar")
                }
                Button(onClick = { viewModel.saveOffline() }) {
                    Text("Ver offline")
                }
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.error != null && state.assets.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(state.error ?: "Error")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.assets) { asset ->
                            AssetListItem(
                                asset = asset,
                                onClick = { onAssetClick(asset.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AssetListItem(
    asset: Asset,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = asset.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = asset.symbol,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = formatPrice(asset.priceUsd),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            val change = asset.changePercent24Hr?.toDoubleOrNull()
            val changeText = formatPercent(asset.changePercent24Hr)
            val changeColor = when {
                change == null -> MaterialTheme.colorScheme.onSurface
                change >= 0.0 -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.error
            }

            Text(
                text = "24h: $changeText",
                color = changeColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}



@Composable
fun AssetDetailScreen(
    assetId: String,
    onBackClick: () -> Unit,
    viewModel: AssetDetailViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(assetId) {
        viewModel.loadAsset(assetId)
    }

    Scaffold(
        topBar = {
            SimpleTopBar(
                title = "Perfil del asset",
                showBack = true,
                onBackClick = onBackClick
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error != null && state.asset == null -> {
                Box(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.error ?: "Error")
                }
            }

            state.asset != null -> {
                val asset = state.asset!!
                Column(
                    modifier = Modifier
                        .padding(padding)
                        .padding(16.dp)
                        .fillMaxSize()
                ) {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = asset.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = asset.symbol,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Precio actual",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = formatPrice(asset.priceUsd),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            val change = asset.changePercent24Hr?.toDoubleOrNull()
                            val changeColor = when {
                                change == null -> MaterialTheme.colorScheme.onSurface
                                change >= 0.0 -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.error
                            }

                            Text(
                                text = "Cambio 24h: ${formatPercent(asset.changePercent24Hr)}",
                                color = changeColor,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))


                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Detalles de mercado",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Text("Supply: ${asset.supply ?: "N/A"}")
                            Text("Max Supply: ${asset.maxSupply ?: "N/A"}")
                            Text("Market Cap USD: ${asset.marketCapUsd ?: "N/A"}")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    state.indicatorText?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}



fun formatPrice(price: String?): String {
    return price?.toDoubleOrNull()?.let {
        "$" + String.format("%.2f", it)
    } ?: "N/A"
}

fun formatPercent(percent: String?): String {
    return percent?.toDoubleOrNull()?.let {
        String.format("%.2f%%", it)
    } ?: "N/A"
}
