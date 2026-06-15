package com.ethicalhacking.core.remoteconfig

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

private val Context.configStore by preferencesDataStore(name = "remote_config_cache")

/**
 * Fetches config JSON from the config server and caches it in DataStore.
 * Always returns defaults immediately (never blocks), then updates in background.
 *
 * Server response format: same field names as RemoteConfig, any subset is valid.
 * Fields not present in server response keep their defaults.
 */
class RemoteConfigRepository(
    private val context: Context,
    private val configUrl: String,   // inject via BuildConfig.REMOTE_CONFIG_URL
) {
    private val gson = Gson()
    private val http = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val _config = MutableStateFlow(RemoteConfig())
    val config: StateFlow<RemoteConfig> = _config

    private object Keys {
        val CACHED_JSON    = stringPreferencesKey("remote_config_json")
        val LAST_FETCH_MS  = longPreferencesKey("remote_config_fetched_at")
    }

    // Call once at app startup — loads cache immediately, then fetches fresh in background
    suspend fun init() {
        // 1. Load cached config (instant, offline-safe)
        context.configStore.data.map { prefs ->
            prefs[Keys.CACHED_JSON]?.let { json ->
                runCatching { gson.fromJson(json, RemoteConfig::class.java) }.getOrNull()
            }
        }.collect { cached ->
            if (cached != null) _config.value = cached
            return@collect
        }
        // 2. Fetch fresh if cache is >1 hour old
        val lastFetch = context.configStore.data.map { it[Keys.LAST_FETCH_MS] ?: 0L }
        // fetch() is called separately on app resume
    }

    suspend fun fetch() = withContext(Dispatchers.IO) {
        runCatching {
            val response = http.newCall(Request.Builder().url(configUrl).build()).execute()
            if (response.isSuccessful) {
                val json = response.body?.string() ?: return@runCatching
                val fresh = gson.fromJson(json, RemoteConfig::class.java)
                _config.value = fresh
                context.configStore.edit { prefs ->
                    prefs[Keys.CACHED_JSON] = json
                    prefs[Keys.LAST_FETCH_MS] = System.currentTimeMillis()
                }
            }
        }
        // silently swallows network errors — app continues with cached/default config
    }

    val isForceUpdateRequired: Flow<Boolean> = config.map { cfg ->
        cfg.forceUpdateMessage.isNotBlank()
    }
}
