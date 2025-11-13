package com.uvg.martinez.adriana.myapplication.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AssetsResponse(
    val data: List<AssetDto>
)

@Serializable
data class AssetDetailResponse(
    val data: AssetDto
)

@Serializable
data class AssetDto(
    val id: String,
    val rank: String? = null,
    val symbol: String,
    val name: String,
    val supply: String? = null,
    val maxSupply: String? = null,
    val marketCapUsd: String? = null,
    val priceUsd: String? = null,
    val changePercent24Hr: String? = null
)

data class Asset(
    val id: String,
    val name: String,
    val symbol: String,
    val priceUsd: String?,
    val changePercent24Hr: String?,
    val supply: String?,
    val maxSupply: String?,
    val marketCapUsd: String?
)

fun AssetDto.toAsset(): Asset =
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
