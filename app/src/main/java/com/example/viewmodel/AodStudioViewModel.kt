package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aod.AodMonitorService
import com.example.data.AodPreferencesRepository
import com.example.data.AodServiceStateBus
import com.example.data.BatteryTelemetry
import com.example.data.DeviceTelemetryMonitor
import com.example.model.AodConfig
import com.example.model.AodDuration
import com.example.model.AodPreset
import com.example.model.BehaviorConfig
import com.example.model.BatteryConfig
import com.example.model.ClockConfig
import com.example.model.CustomizationCatalog
import com.example.model.CustomizationFeatureEntry
import com.example.model.ExtrasConfig
import com.example.model.LayoutShapeConfig
import com.example.model.MediaConfig
import com.example.model.MediaSourceType
import com.example.model.StudioCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StudioNavTab(val label: String) {
    STUDIO("Studio"),
    MEDIA("Media"),
    CLOCK_BATTERY("Clock & Power"),
    PRESETS("Presets"),
    SCREEN_OFF("Screen-Off")
}

data class AodStudioUiState(
    val config: AodConfig = AodConfig(),
    val telemetry: BatteryTelemetry = BatteryTelemetry(),
    val customPresets: List<AodPreset> = emptyList(),
    val isServiceRunning: Boolean = false,
    val lastTriggeredTimeMs: Long? = null,
    val searchQuery: String = "",
    val activeTab: StudioNavTab = StudioNavTab.STUDIO,
    val activeCategory: StudioCategory = StudioCategory.LAYOUT_CORNERS,
    val previewExpanded: Boolean = false
)

class AodStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AodPreferencesRepository.getInstance(application)

    private val _searchQuery = MutableStateFlow("")
    private val _activeTab = MutableStateFlow(StudioNavTab.STUDIO)
    private val _activeCategory = MutableStateFlow(StudioCategory.LAYOUT_CORNERS)
    private val _previewExpanded = MutableStateFlow(false)

    val uiState: StateFlow<AodStudioUiState> = combine(
        repository.configFlow,
        DeviceTelemetryMonitor.observeBattery(application),
        repository.customPresetsFlow,
        AodServiceStateBus.isServiceRunning,
        AodServiceStateBus.lastTriggeredTimeMs,
        _searchQuery,
        _activeTab,
        _activeCategory,
        _previewExpanded
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        AodStudioUiState(
            config = values[0] as AodConfig,
            telemetry = values[1] as BatteryTelemetry,
            customPresets = values[2] as List<AodPreset>,
            isServiceRunning = values[3] as Boolean,
            lastTriggeredTimeMs = values[4] as Long?,
            searchQuery = values[5] as String,
            activeTab = values[6] as StudioNavTab,
            activeCategory = values[7] as StudioCategory,
            previewExpanded = values[8] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AodStudioUiState()
    )

    fun setActiveTab(tab: StudioNavTab) {
        _activeTab.value = tab
    }

    fun setActiveCategory(category: StudioCategory) {
        _activeCategory.value = category
    }

    fun setPreviewExpanded(expanded: Boolean) {
        _previewExpanded.value = expanded
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun filteredFeatures(query: String): List<CustomizationFeatureEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return CustomizationCatalog.allFeatures
        return CustomizationCatalog.allFeatures.filter {
            it.title.lowercase().contains(q) ||
                it.description.lowercase().contains(q) ||
                it.category.title.lowercase().contains(q)
        }
    }

    fun jumpToFeature(entry: CustomizationFeatureEntry) {
        _activeCategory.value = entry.category
        _activeTab.value = when (entry.category) {
            StudioCategory.MEDIA -> StudioNavTab.MEDIA
            StudioCategory.LAYOUT_CORNERS, StudioCategory.EXTRAS -> StudioNavTab.STUDIO
            StudioCategory.CLOCK, StudioCategory.BATTERY -> StudioNavTab.CLOCK_BATTERY
            StudioCategory.BEHAVIOR -> StudioNavTab.SCREEN_OFF
        }
    }

    fun updateMedia(transform: (MediaConfig) -> MediaConfig) {
        viewModelScope.launch {
            repository.updateConfig { it.copy(media = transform(it.media)) }
        }
    }

    fun updateLayout(transform: (LayoutShapeConfig) -> LayoutShapeConfig) {
        viewModelScope.launch {
            repository.updateConfig { it.copy(layout = transform(it.layout)) }
        }
    }

    fun updateClock(transform: (ClockConfig) -> ClockConfig) {
        viewModelScope.launch {
            repository.updateConfig { it.copy(clock = transform(it.clock)) }
        }
    }

    fun updateBattery(transform: (BatteryConfig) -> BatteryConfig) {
        viewModelScope.launch {
            repository.updateConfig { it.copy(battery = transform(it.battery)) }
        }
    }

    fun updateExtras(transform: (ExtrasConfig) -> ExtrasConfig) {
        viewModelScope.launch {
            repository.updateConfig { it.copy(extras = transform(it.extras)) }
        }
    }

    fun updateBehavior(transform: (BehaviorConfig) -> BehaviorConfig) {
        viewModelScope.launch {
            repository.updateConfig { it.copy(behavior = transform(it.behavior)) }
        }
    }

    fun setDuration(duration: AodDuration) {
        updateBehavior { it.copy(duration = duration) }
    }

    fun toggleServiceEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateConfig { it.copy(behavior = it.behavior.copy(serviceEnabled = enabled)) }
            repository.setServiceRunningFlag(enabled)
            val app = getApplication<Application>()
            if (enabled) {
                AodMonitorService.start(app)
            } else {
                AodMonitorService.stop(app)
            }
        }
    }

    fun onCustomMediaPicked(uri: Uri, explicitType: MediaSourceType? = null) {
        val app = getApplication<Application>()
        val mime = app.contentResolver.getType(uri)?.lowercase().orEmpty()
        val resolvedType = explicitType ?: when {
            mime.contains("video") || mime.contains("mp4") -> MediaSourceType.VIDEO_MP4
            mime.contains("gif") -> MediaSourceType.GIF
            else -> MediaSourceType.IMAGE
        }
        val persistedOk = runCatching {
            app.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }.isSuccess

        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val finalUriString = if (persistedOk) {
                uri.toString()
            } else {
                val ext = when (resolvedType) {
                    MediaSourceType.VIDEO_MP4 -> "mp4"
                    MediaSourceType.GIF -> "gif"
                    else -> "jpg"
                }
                val destFile = java.io.File(app.filesDir, "aod_custom_media.$ext")
                val copied = runCatching {
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    true
                }.getOrDefault(false)
                if (copied) Uri.fromFile(destFile).toString() else uri.toString()
            }
            repository.updateConfig {
                it.copy(
                    media = it.media.copy(
                        sourceType = resolvedType,
                        customUri = finalUriString,
                        customMimeType = mime
                    )
                )
            }
        }
    }

    fun applyPreset(preset: AodPreset) {
        viewModelScope.launch {
            repository.applyPreset(preset)
        }
    }

    fun saveCustomPreset(name: String, description: String) {
        viewModelScope.launch {
            repository.saveCustomPreset(name, description)
        }
    }

    fun deleteCustomPreset(id: String) {
        viewModelScope.launch {
            repository.deleteCustomPreset(id)
        }
    }

    fun exportConfigJson(): String = repository.exportConfigJson(uiState.value.config)

    fun importConfigJson(json: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = repository.importConfigJson(json)
            onResult(res.isSuccess)
        }
    }

    fun resetAllToDefaults() {
        viewModelScope.launch {
            repository.resetAll()
        }
    }
}
