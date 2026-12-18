package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AodConfig
import com.example.model.AodPreset
import com.example.model.AodPresets
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.aodDataStore: DataStore<Preferences> by preferencesDataStore(name = "eclipse_aod_prefs")

class AodPreferencesRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val configAdapter = moshi.adapter(AodConfig::class.java)
    private val presetListType = Types.newParameterizedType(List::class.java, AodPreset::class.java)
    private val presetListAdapter = moshi.adapter<List<AodPreset>>(presetListType)

    private object Keys {
        val CONFIG_JSON = stringPreferencesKey("aod_config_json")
        val CUSTOM_PRESETS_JSON = stringPreferencesKey("custom_presets_json")
        val SERVICE_RUNNING = booleanPreferencesKey("service_running")
    }

    val configFlow: Flow<AodConfig> = context.aodDataStore.data.map { prefs ->
        val raw = prefs[Keys.CONFIG_JSON]
        if (raw.isNullOrBlank()) {
            AodConfig()
        } else {
            runCatching { configAdapter.fromJson(raw) }.getOrNull() ?: AodConfig()
        }
    }

    val customPresetsFlow: Flow<List<AodPreset>> = context.aodDataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_PRESETS_JSON]
        if (raw.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { presetListAdapter.fromJson(raw) }.getOrNull() ?: emptyList()
        }
    }

    suspend fun getCurrentConfig(): AodConfig = configFlow.first()

    suspend fun updateConfig(transform: (AodConfig) -> AodConfig) {
        context.aodDataStore.edit { prefs ->
            val current = prefs[Keys.CONFIG_JSON]?.let {
                runCatching { configAdapter.fromJson(it) }.getOrNull()
            } ?: AodConfig()
            val updated = transform(current)
            prefs[Keys.CONFIG_JSON] = configAdapter.toJson(updated)
        }
    }

    suspend fun setConfig(config: AodConfig) {
        context.aodDataStore.edit { prefs ->
            prefs[Keys.CONFIG_JSON] = configAdapter.toJson(config)
        }
    }

    suspend fun applyPreset(preset: AodPreset) {
        updateConfig { current ->
            // Preserve user's active screen-off service state while applying visual preset
            preset.config.copy(
                behavior = preset.config.behavior.copy(
                    serviceEnabled = current.behavior.serviceEnabled,
                    duration = current.behavior.duration
                )
            )
        }
    }

    suspend fun saveCustomPreset(name: String, description: String) {
        val current = getCurrentConfig()
        val id = "custom_${System.currentTimeMillis()}"
        val newPreset = AodPreset(
            id = id,
            name = name.ifBlank { "Custom Look" },
            category = "Custom",
            description = description.ifBlank { "Saved user configuration" },
            isBuiltIn = false,
            config = current.copy(activePresetId = id)
        )
        context.aodDataStore.edit { prefs ->
            val existing = prefs[Keys.CUSTOM_PRESETS_JSON]?.let {
                runCatching { presetListAdapter.fromJson(it) }.getOrNull()
            } ?: emptyList()
            val updatedList = listOf(newPreset) + existing
            prefs[Keys.CUSTOM_PRESETS_JSON] = presetListAdapter.toJson(updatedList)
            prefs[Keys.CONFIG_JSON] = configAdapter.toJson(newPreset.config)
        }
    }

    suspend fun deleteCustomPreset(presetId: String) {
        context.aodDataStore.edit { prefs ->
            val existing = prefs[Keys.CUSTOM_PRESETS_JSON]?.let {
                runCatching { presetListAdapter.fromJson(it) }.getOrNull()
            } ?: emptyList()
            val filtered = existing.filterNot { it.id == presetId }
            prefs[Keys.CUSTOM_PRESETS_JSON] = presetListAdapter.toJson(filtered)
        }
    }

    fun exportConfigJson(config: AodConfig): String {
        return configAdapter.indent("  ").toJson(config)
    }

    suspend fun importConfigJson(rawJson: String): Result<Unit> {
        return runCatching {
            val parsed = configAdapter.fromJson(rawJson)
                ?: error("Invalid configuration JSON")
            setConfig(parsed)
        }
    }

    suspend fun resetAll() {
        setConfig(AodPresets.builtInPresets.first().config)
    }

    suspend fun setServiceRunningFlag(running: Boolean) {
        context.aodDataStore.edit { prefs ->
            prefs[Keys.SERVICE_RUNNING] = running
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: AodPreferencesRepository? = null

        fun getInstance(context: Context): AodPreferencesRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AodPreferencesRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}

object AodServiceStateBus {
    private val _isServiceRunning = MutableStateFlow(false)
    val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

    private val _lastTriggeredTimeMs = MutableStateFlow<Long?>(null)
    val lastTriggeredTimeMs: StateFlow<Long?> = _lastTriggeredTimeMs.asStateFlow()

    fun setRunning(running: Boolean) {
        _isServiceRunning.value = running
    }

    fun markTriggered() {
        _lastTriggeredTimeMs.value = System.currentTimeMillis()
    }
}
