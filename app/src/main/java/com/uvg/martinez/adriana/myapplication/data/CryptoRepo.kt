package com.uvg.martinez.adriana.myapplication.data

import android.content.Context
import com.uvg.martinez.adriana.myapplication.data.local.AppDatabase
import com.uvg.martinez.adriana.myapplication.data.local.CryptoPreferencesKeys
import com.uvg.martinez.adriana.myapplication.data.local.dataStore
import com.uvg.martinez.adriana.myapplication.data.local.AssetEntity
import kotlinx.coroutines.flow.first
import androidx.datastore.preferences.core.edit
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class DataSource {
    REMOTE, LOCAL
}

data class AssetListResult(
    val assets: List<Asset>,
    val source: DataSource,
    val lastUpdate: String?
)

data class AssetDetailResult(
    val asset: Asset,
    val source: DataSource,
    val lastUpdate: String?
)

class CryptoRepository(
    private val appContext: Context
) {

    private val api = CryptoApi()
    private val db = AppDatabase.getInstance(appContext)
    private val assetDao = db.assetDao()
    private val dataStore = appContext.dataStore

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    suspend fun fetchAssets(): AssetListResult {
        return try {
            val remoteAssets = api.getAssets().map { it.toAsset() }
            AssetListResult(
                assets = remoteAssets,
                source = DataSource.REMOTE,
                lastUpdate = null
            )
        } catch (e: Exception) {
            val local = assetDao.getAssets().map { it.toDomain() }
            if (local.isNotEmpty()) {
                val lastUpdate = getLastUpdate()
                AssetListResult(
                    assets = local,
                    source = DataSource.LOCAL,
                    lastUpdate = lastUpdate
                )
            } else {
                throw e
            }
        }
    }

    suspend fun fetchAssetById(id: String): AssetDetailResult {
        return try {
            val dto = api.getAssetById(id)
            val asset = dto.toAsset()
            AssetDetailResult(
                asset = asset,
                source = DataSource.REMOTE,
                lastUpdate = null
            )
        } catch (e: Exception) {
            val local = assetDao.getAssetById(id)?.toDomain()
            if (local != null) {
                val lastUpdate = getLastUpdate()
                AssetDetailResult(
                    asset = local,
                    source = DataSource.LOCAL,
                    lastUpdate = lastUpdate
                )
            } else {
                throw e
            }
        }
    }

    suspend fun saveOffline(assets: List<Asset>) {
        val entities = assets.map { it.toEntity() }
        assetDao.clearAssets()
        assetDao.insertAssets(entities)
        setLastUpdate(
            LocalDateTime.now().format(formatter)
        )
    }

    private suspend fun getLastUpdate(): String? {
        val prefs = dataStore.data.first()
        return prefs[CryptoPreferencesKeys.LAST_UPDATE]
    }

    private suspend fun setLastUpdate(value: String) {
        dataStore.edit { prefs ->
            prefs[CryptoPreferencesKeys.LAST_UPDATE] = value
        }
    }
}

private fun AssetEntity.toDomain(): Asset =
    Asset(
        id = id,
        name = name,
        symbol = symbol,
        priceUsd = priceUsd,
        changePercent24Hr = changePercent24Hr,
        supply = supply,
        maxSupply = maxSupply,
        marketCapUsd = marketCapUsd
    )

private fun Asset.toEntity(): AssetEntity =
    AssetEntity(
        id = id,
        name = name,
        symbol = symbol,
        priceUsd = priceUsd,
        changePercent24Hr = changePercent24Hr,
        supply = supply,
        maxSupply = maxSupply,
        marketCapUsd = marketCapUsd
    )
