package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.ActivationMode
import com.example.model.AodDuration
import com.example.model.AodPresets
import com.example.model.BrightnessMode
import com.example.model.DismissGesture
import com.example.model.OrientationLock
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.StudioMonoFont
import com.example.viewmodel.AodStudioUiState
import com.example.viewmodel.AodStudioViewModel

@Composable
fun PresetsGalleryPanel(
    state: AodStudioUiState,
    viewModel: AodStudioViewModel,
    onShowMessage: (String) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var showJsonDialog by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioSectionCard(
            title = "Preset Studio & Backup",
            subtitle = "Save your custom setups or share JSON configs",
            icon = Icons.Rounded.AutoAwesome,
            badge = "${AodPresets.builtInPresets.size + state.customPresets.size} Looks"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showSaveDialog = true },
                    modifier = Modifier.weight(1f).testTag("save_preset_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text(" Save Current")
                }
                OutlinedButton(
                    onClick = { showJsonDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Code, contentDescription = null)
                    Text(" JSON Export")
                }
            }

            OutlinedButton(
                onClick = {
                    viewModel.resetAllToDefaults()
                    onShowMessage("Restored all 216 settings to defaults")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                Text(" Reset All 216 Controls")
            }
        }

        if (state.customPresets.isNotEmpty()) {
            StudioSectionCard(
                title = "Your Saved Presets",
                icon = Icons.Rounded.CheckCircle
            ) {
                state.customPresets.forEach { preset ->
                    val active = state.config.activePresetId == preset.id
                    Surface(
                        onClick = {
                            viewModel.applyPreset(preset)
                            onShowMessage("Applied ${preset.name}")
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else ObsidianSurfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.colorScheme.primary else ObsidianOutline
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    preset.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.deleteCustomPreset(preset.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete preset")
                            }
                        }
                    }
                }
            }
        }

        StudioSectionCard(
            title = "Curated AMOLED Presets",
            subtitle = "Tap any look to instantly transform media, fonts, corners & gauges",
            icon = Icons.Rounded.AutoAwesome
        ) {
            AodPresets.builtInPresets.forEach { preset ->
                val active = state.config.activePresetId == preset.id
                Surface(
                    onClick = {
                        viewModel.applyPreset(preset)
                        onShowMessage("Loaded ${preset.name}")
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) MaterialTheme.colorScheme.primaryContainer else ObsidianSurfaceVariant,
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) MaterialTheme.colorScheme.primary else ObsidianOutline
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianSurface
                                ) {
                                    Text(
                                        text = preset.category,
                                        fontFamily = StudioMonoFont,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = preset.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (active) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active preset",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Custom AOD Preset") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Preset Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Notes (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.saveCustomPreset(name, desc)
                    showSaveDialog = false
                    onShowMessage("Preset saved!")
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showJsonDialog) {
        var jsonInput by remember { mutableStateOf(viewModel.exportConfigJson()) }
        AlertDialog(
            onDismissRequest = { showJsonDialog = false },
            title = { Text("Export / Import Config JSON") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = jsonInput,
                        onValueChange = { jsonInput = it },
                        label = { Text("Configuration JSON") },
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            clipboard.setText(AnnotatedString(jsonInput))
                            onShowMessage("JSON copied to clipboard")
                        }) { Text("Copy") }
                        Button(onClick = {
                            viewModel.importConfigJson(jsonInput) { ok ->
                                onShowMessage(if (ok) "Configuration imported!" else "Invalid JSON format")
                                if (ok) showJsonDialog = false
                            }
                        }) { Text("Import") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showJsonDialog = false }) { Text("Done") }
            }
        )
    }
}

@Composable
fun ScreenOffBehaviorPanel(
    state: AodStudioUiState,
    viewModel: AodStudioViewModel,
    onLaunchAodNow: () -> Unit
) {
    val context = LocalContext.current
    val b = state.config.behavior

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.toggleServiceEnabled(true)
    }

    val toggleMasterService: (Boolean) -> Unit = { enable ->
        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.toggleServiceEnabled(true)
            } else {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            viewModel.toggleServiceEnabled(enable)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Screen-Off Activation
        StudioSectionCard(
            title = "Screen-Off AOD Service",
            subtitle = "Automatically launches when your screen turns off",
            icon = Icons.Rounded.PowerSettingsNew,
            badge = if (state.isServiceRunning) "ACTIVE" else "STANDBY"
        ) {
            StudioToggleRow(
                title = "Enable Always-On When Screen Is Off",
                subtitle = "Runs a lightweight monitor service for ACTION_SCREEN_OFF",
                checked = b.serviceEnabled,
                onCheckedChange = toggleMasterService
            )
            Button(
                onClick = onLaunchAodNow,
                modifier = Modifier.fillMaxWidth().testTag("launch_aod_screen_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Test Full-Screen Always-On Display Now")
            }
            StudioToggleRow(
                title = "Auto-Start After Device Reboot",
                checked = b.autoStartOnBoot,
                onCheckedChange = { a -> viewModel.updateBehavior { it.copy(autoStartOnBoot = a) } }
            )
            StudioToggleRow(
                title = "Silent Foreground Notification",
                checked = b.silentNotification,
                onCheckedChange = { s -> viewModel.updateBehavior { it.copy(silentNotification = s) } }
            )
        }

        // Duration (5, 15, 30, Never)
        StudioSectionCard(
            title = "Display Duration",
            subtitle = "Choose how long AOD remains lit after screen off",
            icon = Icons.Rounded.Timer,
            badge = b.duration.label
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AodDuration.entries.forEach { dur ->
                    val selected = b.duration == dur
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setDuration(dur) },
                        label = { Text(dur.label) },
                        modifier = Modifier.weight(1f).testTag("duration_${dur.label.lowercase()}")
                    )
                }
            }
            StudioToggleRow(
                title = "Smooth Pre-Sleep Dim Fade",
                subtitle = "Dims softly in the final 2 seconds before turning off",
                checked = b.fadeWarningBeforeTimeout,
                onCheckedChange = { f -> viewModel.updateBehavior { it.copy(fadeWarningBeforeTimeout = f) } }
            )
        }

        // Brightness & Night Mode
        StudioSectionCard(
            title = "OLED Luminance & Night Schedule",
            icon = Icons.Rounded.BrightnessMedium
        ) {
            StudioChipRow(
                label = "Brightness Mode",
                items = BrightnessMode.entries,
                selected = b.brightnessMode,
                itemLabel = { it.label },
                onSelected = { bm -> viewModel.updateBehavior { it.copy(brightnessMode = bm) } }
            )
            if (b.brightnessMode == BrightnessMode.MANUAL) {
                StudioSliderRow(
                    label = "Manual AOD Brightness",
                    value = b.manualBrightness,
                    valueRange = 0.04f..1.0f,
                    valueLabel = "${(b.manualBrightness * 100).toInt()}%",
                    onValueChange = { mb -> viewModel.updateBehavior { it.copy(manualBrightness = mb) } }
                )
            }
            StudioToggleRow(
                title = "Night Mode Auto-Dim",
                checked = b.nightDimEnabled,
                onCheckedChange = { nd -> viewModel.updateBehavior { it.copy(nightDimEnabled = nd) } }
            )
            if (b.nightDimEnabled) {
                StudioSliderRow(
                    label = "Night Start Hour",
                    value = b.nightDimStartHour.toFloat(),
                    valueRange = 0f..23f,
                    valueLabel = "%02d:00".format(b.nightDimStartHour),
                    onValueChange = { h -> viewModel.updateBehavior { it.copy(nightDimStartHour = h.toInt()) } }
                )
                StudioSliderRow(
                    label = "Night End Hour",
                    value = b.nightDimEndHour.toFloat(),
                    valueRange = 0f..23f,
                    valueLabel = "%02d:00".format(b.nightDimEndHour),
                    onValueChange = { h -> viewModel.updateBehavior { it.copy(nightDimEndHour = h.toInt()) } }
                )
                StudioSliderRow(
                    label = "Night Brightness",
                    value = b.nightDimBrightness,
                    valueRange = 0.03f..0.45f,
                    valueLabel = "${(b.nightDimBrightness * 100).toInt()}%",
                    onValueChange = { nb -> viewModel.updateBehavior { it.copy(nightDimBrightness = nb) } }
                )
            }
        }

        // Power Rules, Sensors & Gestures
        StudioSectionCard(
            title = "Sensors, Power Rules & Gestures",
            icon = Icons.Rounded.Sensors
        ) {
            StudioChipRow(
                label = "Activation Trigger Rule",
                items = ActivationMode.entries,
                selected = b.activationMode,
                itemLabel = { it.label },
                onSelected = { am -> viewModel.updateBehavior { it.copy(activationMode = am) } }
            )
            StudioSliderRow(
                label = "Minimum Battery Auto-Shutoff",
                value = b.minBatteryThreshold.toFloat(),
                valueRange = 5f..50f,
                valueLabel = "${b.minBatteryThreshold}%",
                onValueChange = { t -> viewModel.updateBehavior { it.copy(minBatteryThreshold = t.toInt()) } }
            )
            if (b.activationMode == ActivationMode.SCHEDULED) {
                StudioSliderRow(
                    label = "Active Window Start",
                    value = b.scheduleStartHour.toFloat(),
                    valueRange = 0f..23f,
                    valueLabel = "%02d:00".format(b.scheduleStartHour),
                    onValueChange = { h -> viewModel.updateBehavior { it.copy(scheduleStartHour = h.toInt()) } }
                )
                StudioSliderRow(
                    label = "Active Window End",
                    value = b.scheduleEndHour.toFloat(),
                    valueRange = 0f..23f,
                    valueLabel = "%02d:00".format(b.scheduleEndHour),
                    onValueChange = { h -> viewModel.updateBehavior { it.copy(scheduleEndHour = h.toInt()) } }
                )
            }
            StudioToggleRow(
                title = "Proximity Pocket Detection",
                subtitle = "Automatically blanks AOD when covered or in pocket",
                checked = b.pocketDetection,
                onCheckedChange = { p -> viewModel.updateBehavior { it.copy(pocketDetection = p) } }
            )
            StudioToggleRow(
                title = "Motion / Lift to Reset Timer",
                subtitle = "Uses accelerometer to re-light timed AOD on nudge",
                checked = b.motionToWake,
                onCheckedChange = { m -> viewModel.updateBehavior { it.copy(motionToWake = m) } }
            )
            StudioChipRow(
                label = "AOD Orientation Lock",
                items = OrientationLock.entries,
                selected = b.orientationLock,
                itemLabel = { it.label },
                onSelected = { o -> viewModel.updateBehavior { it.copy(orientationLock = o) } }
            )
            StudioChipRow(
                label = "Dismiss / Wake Gesture",
                items = DismissGesture.entries,
                selected = b.dismissGesture,
                itemLabel = { it.label },
                onSelected = { dg -> viewModel.updateBehavior { it.copy(dismissGesture = dg) } }
            )
            StudioToggleRow(
                title = "Tap to Temporarily Brighten",
                checked = b.tapToBrighten,
                onCheckedChange = { tb -> viewModel.updateBehavior { it.copy(tapToBrighten = tb) } }
            )
            StudioToggleRow(
                title = "Volume Buttons Dismiss AOD",
                checked = b.volumeButtonsDismiss,
                onCheckedChange = { vb -> viewModel.updateBehavior { it.copy(volumeButtonsDismiss = vb) } }
            )
            StudioToggleRow(
                title = "Immersive Sticky Fullscreen",
                checked = b.immersiveSticky,
                onCheckedChange = { im -> viewModel.updateBehavior { it.copy(immersiveSticky = im) } }
            )
            StudioToggleRow(
                title = "Show Subtle Dismiss Hint",
                checked = b.showDismissHint,
                onCheckedChange = { dh -> viewModel.updateBehavior { it.copy(showDismissHint = dh) } }
            )
            StudioToggleRow(
                title = "Haptic Feedback on Dismiss",
                checked = b.hapticFeedback,
                onCheckedChange = { hf -> viewModel.updateBehavior { it.copy(hapticFeedback = hf) } }
            )
        }
    }
}
