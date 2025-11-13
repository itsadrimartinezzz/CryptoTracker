package com.uvg.martinez.adriana.myapplication.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.*
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class CryptoApi {

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                }
            )
        }

        install(Logging) {
            level = LogLevel.BODY
        }


        defaultRequest {

            url("https://rest.coincap.io/v3/")


            header(
                HttpHeaders.Authorization,
                "Bearer 6f8c2f757cc81e9950a05aeed8292abff853114ebc731977f3f5a580b1e9371a"
            )
        }
    }


    suspend fun getAssets(): List<AssetDto> {
        val response: AssetsResponse = client.get("assets").body()
        return response.data
    }


    suspend fun getAssetById(id: String): AssetDto {
        val response: AssetDetailResponse = client.get("assets/$id").body()
        return response.data
    }
}
