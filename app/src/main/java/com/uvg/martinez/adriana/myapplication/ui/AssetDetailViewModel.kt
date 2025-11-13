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

data class AssetDetailState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val asset: Asset? = null,
    val indicatorText: String? = null
)

class AssetDetailViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = CryptoRepository(application.applicationContext)

    private val _state = MutableStateFlow(AssetDetailState())
    val state: StateFlow<AssetDetailState> = _state

    fun loadAsset(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = repository.fetchAssetById(id)
                val indicator = when (result.source) {
                    DataSource.REMOTE -> "Usted esta viendo los datos más reciente para ver una versión más reciente de click en * Actualizar *"
                    DataSource.LOCAL -> result.lastUpdate?.let { "Viendo data del $it" }
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        asset = result.asset,
                        error = null,
                        indicatorText = indicator
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar el asset",
                        asset = null,
                        indicatorText = null
                    )
                }
            }
        }
    }
}
