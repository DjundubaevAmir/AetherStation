package com.bovorstudio.aetherstation.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bovorstudio.aetherstation.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.aetherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_prefs")

class PreferencesManager(context: Context) {
    private val dataStore = context.applicationContext.aetherDataStore

    val activeCommanderIdFlow: Flow<Long?> = dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_COMMANDER_ID]?.takeIf { it > 0L }
    }

    val settingsFlow: Flow<UserSettings> = dataStore.data.map { prefs ->
        UserSettings(
            defaultSpeedName = prefs[KEY_DEFAULT_SPEED] ?: "PAUSED",
            hapticsEnabled = prefs[KEY_HAPTICS_ENABLED] ?: true,
            hintsEnabled = prefs[KEY_HINTS_ENABLED] ?: true
        )
    }

    suspend fun getActiveCommanderId(): Long? = activeCommanderIdFlow.first()

    suspend fun setActiveCommanderId(commanderId: Long?) {
        dataStore.edit { prefs ->
            if (commanderId == null) {
                prefs.remove(KEY_ACTIVE_COMMANDER_ID)
            } else {
                prefs[KEY_ACTIVE_COMMANDER_ID] = commanderId
            }
        }
    }

    suspend fun getLastSlotNumber(): Int {
        return dataStore.data.map { it[KEY_LAST_SLOT_NUMBER] ?: 1 }.first()
    }

    suspend fun setLastSlotNumber(slotNumber: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_SLOT_NUMBER] = slotNumber.coerceIn(1, 3)
        }
    }

    suspend fun setDefaultSpeed(speedName: String) {
        dataStore.edit { it[KEY_DEFAULT_SPEED] = speedName }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_HAPTICS_ENABLED] = enabled }
    }

    suspend fun setHintsEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_HINTS_ENABLED] = enabled }
    }

    companion object {
        private val KEY_ACTIVE_COMMANDER_ID = longPreferencesKey("active_commander_id")
        private val KEY_LAST_SLOT_NUMBER = intPreferencesKey("last_slot_number")
        private val KEY_DEFAULT_SPEED = stringPreferencesKey("default_speed")
        private val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        private val KEY_HINTS_ENABLED = booleanPreferencesKey("hints_enabled")
    }
}
