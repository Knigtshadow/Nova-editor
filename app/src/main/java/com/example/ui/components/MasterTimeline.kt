package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimatableProperty
import com.example.model.EditorLayer
import com.example.model.LayerType
import com.example.ui.theme.CutRed
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.HyperLime
import com.example.ui.theme.KeyframeAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioDarkBg
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.StudioSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.TabletVideoEditorViewModel

@Composable
fun MasterTimeline(
    layers: List<EditorLayer>,
    selectedLayerId: String?,
    playheadMs: Long,
    totalDurationMs: Long,
    zoomLevel: Float,
    isPlaying: Boolean,
    isSnappingEnabled: Boolean,
    onTogglePlay: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSelectLayer: (String) -> Unit,
    onZoomChange: (Float) -> Unit,
    onFitTimeline: () -> Unit,
    onToggleSnapping: () -> Unit,
    onSplitClip: (String) -> Unit,
    onTrimStart: (String) -> Unit,
    onTrimEnd: (String) -> Unit,
    onDuplicateLayer: (String) -> Unit,
    onDeleteLayer: (String) -> Unit,
    onAddLayer: (LayerType) -> Unit,
    onToggleKeyframe: (String, AnimatableProperty, Float) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddLayerMenu by remember { mutableStateOf(false) }

    // Width calculation: 1000ms = 120dp * zoomLevel
    val pxPerSec = 120.dp * zoomLevel
    val totalTimelineWidth = ((totalDurationMs / 1000f) * pxPerSec.value).dp.coerceAtLeast(1100.dp)
    val headerWidth = 170.dp

    val horizontalScrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioDarkBg)
            .border(width = 1.dp, color = StudioBorder)
    ) {
        // --- 1. Comprehensive Organized Timeline Tools Bar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(StudioSurface)
                .border(width = 1.dp, color = StudioBorder)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Group A: Playback & Timecode
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Quick Play/Pause
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(NeonCyan)
                        .clickable { onTogglePlay() }
                        .testTag("timeline_play_pause"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Toggle Play",
                        tint = Color(0xFF001F25),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Timecode Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(StudioDarkBg)
                        .border(1.dp, StudioBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = TabletVideoEditorViewModel.formatTimecode(playheadMs),
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Group B: Primary Editing Tools (Split, Trim In, Trim Out, Duplicate, Delete)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Split Tool
                TimelineToolButton(
                    icon = Icons.Default.ContentCut,
                    label = "Split",
                    tint = CutRed,
                    enabled = selectedLayerId != null,
                    onClick = {
                        if (selectedLayerId != null) onSplitClip(selectedLayerId)
                    }
                )

                // Trim Start to Playhead
                TimelineToolButton(
                    icon = Icons.Default.VerticalAlignTop,
                    label = "Trim In",
                    tint = TextPrimary,
                    enabled = selectedLayerId != null,
                    onClick = {
                        if (selectedLayerId != null) onTrimStart(selectedLayerId)
                    }
                )

                // Trim End to Playhead
                TimelineToolButton(
                    icon = Icons.Default.VerticalAlignBottom,
                    label = "Trim Out",
                    tint = TextPrimary,
                    enabled = selectedLayerId != null,
                    onClick = {
                        if (selectedLayerId != null) onTrimEnd(selectedLayerId)
                    }
                )

                // Add Keyframe ◇
                TimelineToolButton(
                    icon = null,
                    customChar = "◇",
                    label = "Keyframe",
                    tint = KeyframeAmber,
                    enabled = selectedLayerId != null,
                    onClick = {
                        val sel = layers.find { it.id == selectedLayerId }
                        if (sel != null) {
                            onToggleKeyframe(sel.id, AnimatableProperty.SCALE, sel.transform.scaleX)
                        }
                    }
                )

                // Duplicate Clip
                TimelineToolButton(
                    icon = Icons.Default.ContentCopy,
                    label = "Duplicate",
                    tint = TextSecondary,
                    enabled = selectedLayerId != null,
                    onClick = {
                        if (selectedLayerId != null) onDuplicateLayer(selectedLayerId)
                    }
                )

                // Delete Clip
                TimelineToolButton(
                    icon = Icons.Default.Delete,
                    label = "Delete",
                    tint = CutRed,
                    enabled = selectedLayerId != null,
                    onClick = {
                        if (selectedLayerId != null) onDeleteLayer(selectedLayerId)
                    }
                )

                // Add Layer / Track Button with Dropdown
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioSurfaceHigh)
                            .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .clickable { showAddLayerMenu = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("add_track_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                        Text("+ Track", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    DropdownMenu(
                        expanded = showAddLayerMenu,
                        onDismissRequest = { showAddLayerMenu = false },
                        modifier = Modifier.background(StudioSurfaceHigh).border(1.dp, StudioBorder)
                    ) {
                        LayerType.values().forEach { type ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "+ ${type.label}",
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                onClick = {
                                    onAddLayer(type)
                                    showAddLayerMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Group C: View & Timeline Settings (Snap, Zoom, Fit)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Snap to Cuts toggle
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSnappingEnabled) NeonCyan.copy(alpha = 0.15f) else StudioSurfaceVariant)
                        .border(1.dp, if (isSnappingEnabled) NeonCyan else StudioBorder, RoundedCornerShape(6.dp))
                        .clickable { onToggleSnapping() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isSnappingEnabled) HyperLime else TextMuted)
                        )
                        Text(
                            text = "Snap",
                            color = if (isSnappingEnabled) NeonCyan else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Fit Timeline to Screen
                IconButton(
                    onClick = onFitTimeline,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitScreen,
                        contentDescription = "Fit to Screen",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Zoom Out
                IconButton(
                    onClick = { onZoomChange(zoomLevel - 0.2f) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Zoom Out",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "${(zoomLevel * 100).toInt()}%",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )

                // Zoom In
                IconButton(
                    onClick = { onZoomChange(zoomLevel + 0.2f) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Zoom In",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // --- 2. Timeline Tracks Body: Left Track Control Columns & Right Lane Deck ---
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Track Headers
            Column(
                modifier = Modifier
                    .width(headerWidth)
                    .fillMaxHeight()
                    .background(StudioSurface)
                    .border(width = 1.dp, color = StudioBorder)
            ) {
                // Header spacer aligning with ruler
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(StudioSurfaceHigh)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text("TRACK HIERARCHY", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(layers) { layer ->
                        val isSelected = layer.id == selectedLayerId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(if (isSelected) StudioSurfaceHigh else StudioSurface)
                                .border(1.dp, if (isSelected) NeonCyan.copy(alpha = 0.5f) else StudioBorder)
                                .clickable { onSelectLayer(layer.id) }
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(layer.previewTint)
                                )
                                Text(
                                    text = layer.name.take(13),
                                    color = if (isSelected) NeonCyan else TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Visibility / Mute
                                IconButton(
                                    onClick = { onToggleVisibility(layer.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (layer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = if (layer.isVisible) TextSecondary else TextMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }

                                // Lock
                                IconButton(
                                    onClick = { onToggleLock(layer.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (layer.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = null,
                                        tint = if (layer.isLocked) KeyframeAmber else TextMuted,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Right Scrollable Canvas with Ruler, Tracks & Draggable Playhead
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(horizontalScrollState)
            ) {
                Column(modifier = Modifier.width(totalTimelineWidth).fillMaxHeight()) {
                    // Timecode Ruler
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(StudioSurfaceHigh)
                            .pointerInput(totalDurationMs, totalTimelineWidth) {
                                detectDragGestures { change, _ ->
                                    val ratio = (change.position.x / size.width).coerceIn(0f, 1f)
                                    onSeekTo((ratio * totalDurationMs).toLong())
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val durationSec = totalDurationMs / 1000f
                            val stepSec = 1f
                            val pxPerSecCalc = size.width / durationSec

                            var currentSec = 0f
                            while (currentSec <= durationSec) {
                                val x = currentSec * pxPerSecCalc
                                // Major tick
                                drawLine(
                                    color = Color(0x55FFFFFF),
                                    start = Offset(x, 14f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 1.5f
                                )
                                // Minor sub-ticks (4 per second = frame markers)
                                for (sub in 1..3) {
                                    val subX = x + (pxPerSecCalc * sub / 4f)
                                    drawLine(
                                        color = Color(0x22FFFFFF),
                                        start = Offset(subX, 20f),
                                        end = Offset(subX, size.height),
                                        strokeWidth = 1f
                                    )
                                }
                                currentSec += stepSec
                            }
                        }

                        // Time stamps labels
                        val durationSec = (totalDurationMs / 1000).toInt()
                        for (s in 0..durationSec step 2) {
                            val offsetRatio = s.toFloat() / (totalDurationMs / 1000f)
                            Text(
                                text = String.format("%02d:%02d", s / 60, s % 60),
                                color = TextSecondary,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .padding(start = (totalTimelineWidth * offsetRatio) + 4.dp, top = 2.dp)
                            )
                        }
                    }

                    // Track Lanes with Clips and Keyframe Diamonds
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(layers) { layer ->
                            val isSelected = layer.id == selectedLayerId
                            val startRatio = (layer.startMs.toFloat() / totalDurationMs).coerceIn(0f, 1f)
                            val durationRatio = (layer.durationMs.toFloat() / totalDurationMs).coerceIn(0.01f, 1f)

                            val blockWidth = totalTimelineWidth * durationRatio
                            val blockOffset = totalTimelineWidth * startRatio

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .background(StudioDarkBg)
                                    .border(0.5.dp, StudioBorder)
                            ) {
                                // Background grid line
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawLine(
                                        color = Color(0x10FFFFFF),
                                        start = Offset(0f, size.height),
                                        end = Offset(size.width, size.height),
                                        strokeWidth = 1f
                                    )
                                }

                                // Clip Block on Timeline
                                Box(
                                    modifier = Modifier
                                        .offset(x = blockOffset)
                                        .width(blockWidth)
                                        .fillMaxHeight()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(layer.previewTint.copy(alpha = if (isSelected) 0.85f else 0.55f))
                                        .border(
                                            1.5.dp,
                                            if (isSelected) NeonCyan else layer.previewTint,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .clickable { onSelectLayer(layer.id) }
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = layer.name,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${layer.durationMs / 1000f}s",
                                            color = Color(0xCCFFFFFF),
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    // Keyframe Diamonds Overlay
                                    for (kf in layer.keyframes) {
                                        val kfRelMs = kf.timeMs - layer.startMs
                                        if (kfRelMs in 0..layer.durationMs) {
                                            val kfRatio = kfRelMs.toFloat() / layer.durationMs
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = (blockWidth * kfRatio) - 5.dp)
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(KeyframeAmber)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Global Playhead Line (Hyper Lime)
                val playheadRatio = (playheadMs.toFloat() / totalDurationMs).coerceIn(0f, 1f)
                val playheadOffset = totalTimelineWidth * playheadRatio

                Box(
                    modifier = Modifier
                        .offset(x = playheadOffset - 6.dp)
                        .width(12.dp)
                        .fillMaxHeight()
                        .pointerInput(totalDurationMs, totalTimelineWidth) {
                            detectDragGestures { change, _ ->
                                val ratio = (change.position.x / totalTimelineWidth.toPx()).coerceIn(0f, 1f)
                                onSeekTo((ratio * totalDurationMs).toLong())
                            }
                        }
                ) {
                    // Playhead Needle Head
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(12.dp)
                            .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(HyperLime)
                    )

                    // Vertical Needle Line
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(HyperLime)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    customChar: String? = null,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (enabled) StudioSurfaceHigh else StudioSurfaceVariant)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) tint else TextMuted,
                modifier = Modifier.size(14.dp)
            )
        } else if (customChar != null) {
            Text(
                text = customChar,
                color = if (enabled) tint else TextMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = label,
            color = if (enabled) TextPrimary else TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
