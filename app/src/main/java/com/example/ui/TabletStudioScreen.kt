package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CanvasMonitor
import com.example.ui.components.ExportDialog
import com.example.ui.components.GoogleAuthDialog
import com.example.ui.components.InspectorDock
import com.example.ui.components.MasterTimeline
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioDarkBg
import com.example.ui.theme.StudioSurfaceHigh
import com.example.viewmodel.TabletVideoEditorViewModel
import kotlinx.coroutines.delay

@Composable
fun TabletStudioScreen(
    viewModel: TabletVideoEditorViewModel,
    modifier: Modifier = Modifier
) {
    val playheadMs by viewModel.playheadMs.collectAsState()
    val totalDurationMs by viewModel.totalDurationMs.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val activeAspect by viewModel.activeAspectRatio.collectAsState()
    val zoomLevel by viewModel.zoomLevel.collectAsState()
    val isSnappingEnabled by viewModel.isSnappingEnabled.collectAsState()
    val selectedLayerId by viewModel.selectedLayerId.collectAsState()
    val layers by viewModel.layers.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isAiThinking by viewModel.isAiThinking.collectAsState()
    val activeTab by viewModel.activeInspectorTab.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val showAuthDialog by viewModel.showAuthDialog.collectAsState()
    val showExportDialog by viewModel.showExportDialog.collectAsState()
    val statusNotification by viewModel.statusNotification.collectAsState()

    // Auto-dismiss status notification after 3.5 seconds
    LaunchedEffect(statusNotification) {
        if (statusNotification != null) {
            delay(3500)
            viewModel.clearStatus()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDarkBg)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Studio Top Bar
            StudioTopBar(
                projectName = "Cyberpunk_Social_Workstation_01",
                activeAspect = activeAspect,
                onAspectChange = { viewModel.setAspectRatio(it) },
                playheadMs = playheadMs,
                totalDurationMs = totalDurationMs,
                currentUser = currentUser,
                onOpenAuth = { viewModel.openAuthDialog() },
                onOpenExport = { viewModel.openExportDialog() }
            )

            if (isLandscape) {
                // --- LANDSCAPE LAYOUT (Workstation Side-by-Side Mode) ---
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    // Left Column: Canvas Preview Monitor
                    CanvasMonitor(
                        activeAspect = activeAspect,
                        layers = layers,
                        selectedLayerId = selectedLayerId,
                        playheadMs = playheadMs,
                        totalDurationMs = totalDurationMs,
                        isPlaying = isPlaying,
                        onTogglePlay = { viewModel.togglePlayPause() },
                        onStepFrame = { viewModel.stepFrame(it) },
                        onSeekTo = { viewModel.seekTo(it) },
                        onSplitClip = { viewModel.splitClipAtPlayhead(it) },
                        onToggleKeyframe = { id, prop, v -> viewModel.toggleKeyframeAtPlayhead(id, prop, v) },
                        onUpdateTransform = { id, t -> viewModel.updateTransform(id, t) },
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                    )

                    // Right Column: Dedicated Inspector Dock
                    InspectorDock(
                        activeTab = activeTab,
                        onTabSelected = { viewModel.setInspectorTab(it) },
                        layers = layers,
                        selectedLayer = viewModel.getSelectedLayer(),
                        playheadMs = playheadMs,
                        chatMessages = chatMessages,
                        isAiThinking = isAiThinking,
                        onSelectLayer = { viewModel.selectLayer(it) },
                        onAddLayer = { viewModel.addLayer(it) },
                        onDeleteLayer = { viewModel.deleteLayer(it) },
                        onDuplicateLayer = { viewModel.duplicateLayer(it) },
                        onToggleVisibility = { viewModel.toggleLayerVisibility(it) },
                        onToggleLock = { viewModel.toggleLayerLock(it) },
                        onUpdateTransform = { id, t -> viewModel.updateTransform(id, t) },
                        onToggleKeyframe = { id, prop, v -> viewModel.toggleKeyframeAtPlayhead(id, prop, v) },
                        onSetKeyframeEasing = { lId, kId, e -> viewModel.setKeyframeEasing(lId, kId, e) },
                        onSetExpression = { id, expr -> viewModel.setLayerExpression(id, expr) },
                        onSetColorGrade = { id, grade -> viewModel.setColorGrade(id, grade) },
                        onUpdateCustomText = { id, text -> viewModel.updateCustomText(id, text) },
                        onSendChat = { viewModel.sendDirectorChat(it) },
                        onExecuteAction = { viewModel.executeAiTimelineAction(it) },
                        onSearchGroundedTrend = { viewModel.searchGroundedTrend(it) },
                        onTriggerVeo = { viewModel.triggerVeoGeneration(it) },
                        onGenerateCaptions = { viewModel.generateAutoCaptions(it) },
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    )
                }

                // Bottom Span: Full-Width Master Timeline Deck with all integrated tools
                MasterTimeline(
                    layers = layers,
                    selectedLayerId = selectedLayerId,
                    playheadMs = playheadMs,
                    totalDurationMs = totalDurationMs,
                    zoomLevel = zoomLevel,
                    isPlaying = isPlaying,
                    isSnappingEnabled = isSnappingEnabled,
                    onTogglePlay = { viewModel.togglePlayPause() },
                    onSeekTo = { viewModel.seekTo(it) },
                    onSelectLayer = { viewModel.selectLayer(it) },
                    onZoomChange = { viewModel.setZoom(it) },
                    onFitTimeline = { viewModel.fitTimelineToScreen() },
                    onToggleSnapping = { viewModel.toggleSnapping() },
                    onSplitClip = { viewModel.splitClipAtPlayhead(it) },
                    onTrimStart = { viewModel.trimClipStartToPlayhead(it) },
                    onTrimEnd = { viewModel.trimClipEndToPlayhead(it) },
                    onDuplicateLayer = { viewModel.duplicateLayer(it) },
                    onDeleteLayer = { viewModel.deleteLayer(it) },
                    onAddLayer = { viewModel.addLayer(it) },
                    onToggleKeyframe = { id, prop, v -> viewModel.toggleKeyframeAtPlayhead(id, prop, v) },
                    onToggleVisibility = { viewModel.toggleLayerVisibility(it) },
                    onToggleLock = { viewModel.toggleLayerLock(it) },
                    modifier = Modifier.height(220.dp)
                )
            } else {
                // --- PORTRAIT LAYOUT (Adaptive Vertical Studio Mode) ---
                // Upper Section: Canvas Preview Monitor
                CanvasMonitor(
                    activeAspect = activeAspect,
                    layers = layers,
                    selectedLayerId = selectedLayerId,
                    playheadMs = playheadMs,
                    totalDurationMs = totalDurationMs,
                    isPlaying = isPlaying,
                    onTogglePlay = { viewModel.togglePlayPause() },
                    onStepFrame = { viewModel.stepFrame(it) },
                    onSeekTo = { viewModel.seekTo(it) },
                    onSplitClip = { viewModel.splitClipAtPlayhead(it) },
                    onToggleKeyframe = { id, prop, v -> viewModel.toggleKeyframeAtPlayhead(id, prop, v) },
                    onUpdateTransform = { id, t -> viewModel.updateTransform(id, t) },
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxWidth()
                )

                // Middle Section: Master Timeline with complete integrated tools
                MasterTimeline(
                    layers = layers,
                    selectedLayerId = selectedLayerId,
                    playheadMs = playheadMs,
                    totalDurationMs = totalDurationMs,
                    zoomLevel = zoomLevel,
                    isPlaying = isPlaying,
                    isSnappingEnabled = isSnappingEnabled,
                    onTogglePlay = { viewModel.togglePlayPause() },
                    onSeekTo = { viewModel.seekTo(it) },
                    onSelectLayer = { viewModel.selectLayer(it) },
                    onZoomChange = { viewModel.setZoom(it) },
                    onFitTimeline = { viewModel.fitTimelineToScreen() },
                    onToggleSnapping = { viewModel.toggleSnapping() },
                    onSplitClip = { viewModel.splitClipAtPlayhead(it) },
                    onTrimStart = { viewModel.trimClipStartToPlayhead(it) },
                    onTrimEnd = { viewModel.trimClipEndToPlayhead(it) },
                    onDuplicateLayer = { viewModel.duplicateLayer(it) },
                    onDeleteLayer = { viewModel.deleteLayer(it) },
                    onAddLayer = { viewModel.addLayer(it) },
                    onToggleKeyframe = { id, prop, v -> viewModel.toggleKeyframeAtPlayhead(id, prop, v) },
                    onToggleVisibility = { viewModel.toggleLayerVisibility(it) },
                    onToggleLock = { viewModel.toggleLayerLock(it) },
                    modifier = Modifier
                        .weight(0.32f)
                        .fillMaxWidth()
                )

                // Lower Section: Material 3 Tabbed Inspector Dock (Transforms, Keyframes, Expressions, Color, AI)
                InspectorDock(
                    activeTab = activeTab,
                    onTabSelected = { viewModel.setInspectorTab(it) },
                    layers = layers,
                    selectedLayer = viewModel.getSelectedLayer(),
                    playheadMs = playheadMs,
                    chatMessages = chatMessages,
                    isAiThinking = isAiThinking,
                    onSelectLayer = { viewModel.selectLayer(it) },
                    onAddLayer = { viewModel.addLayer(it) },
                    onDeleteLayer = { viewModel.deleteLayer(it) },
                    onDuplicateLayer = { viewModel.duplicateLayer(it) },
                    onToggleVisibility = { viewModel.toggleLayerVisibility(it) },
                    onToggleLock = { viewModel.toggleLayerLock(it) },
                    onUpdateTransform = { id, t -> viewModel.updateTransform(id, t) },
                    onToggleKeyframe = { id, prop, v -> viewModel.toggleKeyframeAtPlayhead(id, prop, v) },
                    onSetKeyframeEasing = { lId, kId, e -> viewModel.setKeyframeEasing(lId, kId, e) },
                    onSetExpression = { id, expr -> viewModel.setLayerExpression(id, expr) },
                    onSetColorGrade = { id, grade -> viewModel.setColorGrade(id, grade) },
                    onUpdateCustomText = { id, text -> viewModel.updateCustomText(id, text) },
                    onSendChat = { viewModel.sendDirectorChat(it) },
                    onExecuteAction = { viewModel.executeAiTimelineAction(it) },
                    onSearchGroundedTrend = { viewModel.searchGroundedTrend(it) },
                    onTriggerVeo = { viewModel.triggerVeoGeneration(it) },
                    onGenerateCaptions = { viewModel.generateAutoCaptions(it) },
                    modifier = Modifier
                        .weight(0.30f)
                        .fillMaxWidth()
                )
            }
        }

        // Floating Status Notification Pill
        AnimatedVisibility(
            visible = statusNotification != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = if (isLandscape) 230.dp else 260.dp)
        ) {
            statusNotification?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioSurfaceHigh.copy(alpha = 0.95f))
                        .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = msg,
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Google Sign-In Sheet / Modal
        if (showAuthDialog) {
            GoogleAuthDialog(
                currentUser = currentUser,
                onDismiss = { viewModel.closeAuthDialog() },
                onSignInWithGoogle = { viewModel.signInWithGoogle(it) },
                onSignOut = { viewModel.signOut() }
            )
        }

        // Export 4K Modal
        if (showExportDialog) {
            ExportDialog(
                activeAspect = activeAspect,
                onDismiss = { viewModel.closeExportDialog() }
            )
        }
    }
}
