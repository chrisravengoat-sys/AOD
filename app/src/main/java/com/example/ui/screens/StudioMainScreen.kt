package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aod.AodOverlayActivity
import com.example.model.AodDuration
import com.example.model.CustomizationCatalog
import com.example.ui.components.AodCanvas
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.PureBlack
import com.example.ui.theme.StudioDisplayFont
import com.example.ui.theme.StudioMonoFont
import com.example.viewmodel.AodStudioUiState
import com.example.viewmodel.AodStudioViewModel
import com.example.viewmodel.StudioNavTab
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioMainScreen(
    viewModel: AodStudioViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showFeatureExplorer by remember { mutableStateOf(false) }

    val launchAodNow: () -> Unit = {
        val intent = Intent(context, AodOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        context.startActivity(intent)
    }

    val showToast: (String) -> Unit = { msg ->
        coroutineScope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (showFeatureExplorer) {
        BackHandler { showFeatureExplorer = false }
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.navigationBars,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            StudioTopBar(
                state = state,
                onOpenExplorer = { showFeatureExplorer = true },
                onLaunchAod = launchAodNow
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = ObsidianSurface,
                tonalElevation = 0.dp
            ) {
                StudioNavTab.entries.forEach { tab ->
                    val selected = state.activeTab == tab
                    val icon = when (tab) {
                        StudioNavTab.STUDIO -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
                        StudioNavTab.MEDIA -> if (selected) Icons.Rounded.Image else Icons.Outlined.Image
                        StudioNavTab.CLOCK_BATTERY -> if (selected) Icons.Rounded.AccessTime else Icons.Outlined.AccessTime
                        StudioNavTab.PRESETS -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
                        StudioNavTab.SCREEN_OFF -> if (selected) Icons.Rounded.PowerSettingsNew else Icons.Outlined.PowerSettingsNew
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.setActiveTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = {
                            Text(
                                text = tab.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 11.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideTablet = maxWidth >= 840.dp

            if (isWideTablet) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier.width(340.dp).fillMaxHeight().padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LivePreviewStage(
                            state = state,
                            viewModel = viewModel,
                            expanded = true,
                            onLaunchAodNow = launchAodNow
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 12.dp)
                    ) {
                        ActiveTabContent(
                            state = state,
                            viewModel = viewModel,
                            onLaunchAodNow = launchAodNow,
                            onShowMessage = showToast
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LivePreviewStage(
                        state = state,
                        viewModel = viewModel,
                        expanded = state.previewExpanded,
                        onLaunchAodNow = launchAodNow
                    )

                    ActiveTabContent(
                        state = state,
                        viewModel = viewModel,
                        onLaunchAodNow = launchAodNow,
                        onShowMessage = showToast
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (showFeatureExplorer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val filtered = viewModel.filteredFeatures(state.searchQuery)
        ModalBottomSheet(
            onDismissRequest = { showFeatureExplorer = false },
            sheetState = sheetState,
            containerColor = ObsidianSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Customization Explorer",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = StudioDisplayFont
                        )
                        Text(
                            text = "${CustomizationCatalog.totalCount} active studio controls",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${filtered.size} shown",
                            fontFamily = StudioMonoFont,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::setSearchQuery,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Search blurred corners, fonts, speed, 5s/15s/30s...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("feature_search_input")
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        Surface(
                            onClick = {
                                viewModel.jumpToFeature(entry)
                                showFeatureExplorer = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianSurfaceVariant,
                            border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = entry.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ObsidianSurface
                                ) {
                                    Text(
                                        text = entry.category.title,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTopBar(
    state: AodStudioUiState,
    onOpenExplorer: () -> Unit,
    onLaunchAod: () -> Unit
) {
    Surface(
        color = ObsidianBg,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Eclipse AOD",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = StudioDisplayFont,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (state.isServiceRunning) MaterialTheme.colorScheme.primaryContainer else ObsidianSurfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.isServiceRunning) Color(0xFF34D399)
                                        else Color(0xFF64748B)
                                    )
                            )
                            Text(
                                text = if (state.isServiceRunning) "ON" else "OFF",
                                fontFamily = StudioMonoFont,
                                fontSize = 10.sp,
                                color = if (state.isServiceRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = "${CustomizationCatalog.totalCount} controls • ${state.config.media.sourceType.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onOpenExplorer,
                    modifier = Modifier.testTag("open_feature_explorer_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search all 216 customization controls",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Button(
                    onClick = onLaunchAod,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("top_launch_aod_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Preview", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LivePreviewStage(
    state: AodStudioUiState,
    viewModel: AodStudioViewModel,
    expanded: Boolean,
    onLaunchAodNow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE AMOLED PREVIEW",
                    fontFamily = StudioMonoFont,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.setPreviewExpanded(!expanded) },
                        modifier = Modifier.testTag("toggle_preview_size_btn")
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                            contentDescription = if (expanded) "Compact preview" else "Expand preview",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Phone Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (expanded) 0.72f else 0.56f)
                    .aspectRatio(9f / 17f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(PureBlack)
                    .border(2.5.dp, Color(0xFF283247), RoundedCornerShape(30.dp))
                    .clickable(onClick = onLaunchAodNow)
                    .testTag("live_aod_preview_frame")
            ) {
                AodCanvas(
                    config = state.config,
                    telemetry = state.telemetry,
                    isLiveAodScreen = false
                )
            }

            // Fundamental Quick Controls Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.config.layout.pureBlackNoBg,
                    onClick = {
                        viewModel.updateLayout { it.copy(pureBlackNoBg = !it.pureBlackNoBg) }
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text(if (state.config.layout.pureBlackNoBg) "No BG (#000)" else "Tinted BG") },
                    modifier = Modifier.testTag("quick_nobg_chip")
                )

                FilterChip(
                    selected = state.config.layout.blurredCornersEnabled,
                    onClick = {
                        viewModel.updateLayout { it.copy(blurredCornersEnabled = !it.blurredCornersEnabled) }
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.BlurOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Blur Corners") },
                    modifier = Modifier.testTag("quick_blur_chip")
                )

                FilterChip(
                    selected = true,
                    onClick = {
                        val durations = AodDuration.entries
                        val nextIdx = (durations.indexOf(state.config.behavior.duration) + 1) % durations.size
                        viewModel.setDuration(durations[nextIdx])
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Duration: ${state.config.behavior.duration.label}") },
                    modifier = Modifier.testTag("quick_duration_chip")
                )

                FilterChip(
                    selected = state.config.media.playbackSpeed != 1.0f,
                    onClick = { viewModel.setActiveTab(StudioNavTab.MEDIA) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Speed: ${"%.2f".format(state.config.media.playbackSpeed)}x") },
                    modifier = Modifier.testTag("quick_speed_chip")
                )
            }
        }
    }
}

@Composable
private fun ActiveTabContent(
    state: AodStudioUiState,
    viewModel: AodStudioViewModel,
    onLaunchAodNow: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    AnimatedContent(targetState = state.activeTab, label = "studio_tab") { tab ->
        when (tab) {
            StudioNavTab.STUDIO -> LayoutCornersExtrasPanel(state = state, viewModel = viewModel)
            StudioNavTab.MEDIA -> MediaStudioPanel(state = state, viewModel = viewModel)
            StudioNavTab.CLOCK_BATTERY -> ClockAndBatteryPanel(state = state, viewModel = viewModel)
            StudioNavTab.PRESETS -> PresetsGalleryPanel(
                state = state,
                viewModel = viewModel,
                onShowMessage = onShowMessage
            )
            StudioNavTab.SCREEN_OFF -> ScreenOffBehaviorPanel(
                state = state,
                viewModel = viewModel,
                onLaunchAodNow = onLaunchAodNow
            )
        }
    }
}
