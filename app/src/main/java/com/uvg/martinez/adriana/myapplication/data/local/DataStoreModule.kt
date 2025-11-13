package com.uvg.martinez.adriana.myapplication.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore by preferencesDataStore(name = "crypto_prefs")

object CryptoPreferencesKeys {
    val LAST_UPDATE = stringPreferencesKey("last_update")
}
