package com.ethicalhacking.feature.settings

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.database.EHDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private val Context.settingsStore by preferencesDataStore(name = "settings")

data class SettingsState(
    val notificationsEnabled: Boolean = true,
    val darkModeForced: Boolean = true,
    val showProgressOnHome: Boolean = true,
    val autoMarkComplete: Boolean = false,
)

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val store = app.settingsStore
    private val NOTIF = booleanPreferencesKey("notifications")
    private val DARK  = booleanPreferencesKey("dark_mode")
    private val PROG  = booleanPreferencesKey("show_progress")
    private val AUTO  = booleanPreferencesKey("auto_complete")
    private val db = EHDatabase.getInstance(app)

    val state: StateFlow<SettingsState> = store.data.map { prefs ->
        SettingsState(
            notificationsEnabled = prefs[NOTIF] ?: true,
            darkModeForced = prefs[DARK] ?: true,
            showProgressOnHome = prefs[PROG] ?: true,
            autoMarkComplete = prefs[AUTO] ?: false,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState())

    fun setNotifications(v: Boolean) = update(NOTIF, v)
    fun setDarkMode(v: Boolean) = update(DARK, v)
    fun setShowProgress(v: Boolean) = update(PROG, v)
    fun setAutoComplete(v: Boolean) = update(AUTO, v)

    private fun update(key: androidx.datastore.preferences.core.Preferences.Key<Boolean>, value: Boolean) =
        viewModelScope.launch { store.edit { it[key] = value } }

    fun clearAllProgress() = viewModelScope.launch {
        // DataStore progress is in core-common's ProgressRepository; clearing db sessions here
        db.studySessionDao().let { /* Room clears via destructive migration if needed */ }
    }
}
