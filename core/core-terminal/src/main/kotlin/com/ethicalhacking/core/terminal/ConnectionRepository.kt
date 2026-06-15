package com.ethicalhacking.core.terminal

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.connStore by preferencesDataStore("terminal_connections")

@Singleton
class ConnectionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val gson = Gson()
    private val KEY = stringPreferencesKey("configs")

    val configs: Flow<List<ConnectionConfig>> = context.connStore.data.map { prefs ->
        val json = prefs[KEY] ?: return@map emptyList()
        val type = object : TypeToken<List<ConnectionConfigDto>>() {}.type
        (gson.fromJson<List<ConnectionConfigDto>>(json, type) ?: emptyList())
            .mapNotNull { it.toConfig() }
    }

    suspend fun getById(id: String): ConnectionConfig? =
        configs.first().firstOrNull { it.id == id }

    suspend fun save(config: ConnectionConfig) {
        context.connStore.edit { prefs ->
            val current: List<ConnectionConfig> = configs.first()
            val updated = current.filter { it.id != config.id } + config
            prefs[KEY] = gson.toJson(updated.map { ConnectionConfigDto.from(it) })
        }
    }

    suspend fun delete(id: String) {
        context.connStore.edit { prefs ->
            val current: List<ConnectionConfig> = configs.first()
            prefs[KEY] = gson.toJson(current.filter { it.id != id }.map { ConnectionConfigDto.from(it) })
        }
    }

    suspend fun setActive(id: String) {
        context.connStore.edit { prefs ->
            prefs[stringPreferencesKey("active_id")] = id
        }
    }

    val activeConfigId: Flow<String?> = context.connStore.data.map { prefs ->
        prefs[stringPreferencesKey("active_id")]
    }

    suspend fun getActive(): ConnectionConfig? {
        val id = activeConfigId.first() ?: return null
        return getById(id)
    }
}
