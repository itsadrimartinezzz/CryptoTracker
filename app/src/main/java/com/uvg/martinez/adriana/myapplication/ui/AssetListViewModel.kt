package com.uvg.martinez.adriana.myapplication.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uvg.martinez.adriana.myapplication.data.Asset
import com.uvg.martinez.adriana.myapplication.data.CryptoRepository
import com.uvg.martinez.adriana.myapplication.data.DataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AssetListState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val assets: List<Asset> = emptyList(),
    val indicatorText: String? = null,
    val lastOfflineText: String? = null
)

class AssetListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = CryptoRepository(application.applicationContext)

    private val _state = MutableStateFlow(AssetListState())
    val state: StateFlow<AssetListState> = _state

    init {
        loadAssets()
    }

    fun loadAssets() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = repository.fetchAssets()
                val indicator = when (result.source) {
                    DataSource.REMOTE -> "Bienvenido a CryptoApp usted esta viendo los ultimos datos"
                    DataSource.LOCAL -> result.lastUpdate?.let { "Viendo data del $it" }
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        assets = result.assets,
                        error = null,
                        indicatorText = indicator,
                        lastOfflineText = result.lastUpdate?.let { date ->
                            "Última data offline: $date"
                        }
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar datos",
                        assets = emptyList(),
                        indicatorText = null
                    )
                }
            }
        }
    }

    fun saveOffline() {
        viewModelScope.launch {
            val currentAssets = state.value.assets
            if (currentAssets.isEmpty()) return@launch

            try {
                repository.saveOffline(currentAssets)
                loadAssets()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "Error al guardar data offline"
                    )
                }
            }
        }
    }
}
