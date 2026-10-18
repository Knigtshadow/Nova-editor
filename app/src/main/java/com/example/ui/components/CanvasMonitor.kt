package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.KeyframeEngine
import com.example.model.AnimatableProperty
import com.example.model.CanvasAspectRatio
import com.example.model.EditorLayer
import com.example.model.LayerType
import com.example.model.LutPreset
import com.example.model.TransformProperties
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
fun CanvasMonitor(
    activeAspect: CanvasAspectRatio,
    layers: List<EditorLayer>,
    selectedLayerId: String?,
    playheadMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onStepFrame: (Boolean) -> Unit,
    onSeekTo: (Long) -> Unit,
    onSplitClip: (String) -> Unit,
    onToggleKeyframe: (String, AnimatableProperty, Float) -> Unit,
    onUpdateTransform: (String, TransformProperties) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDarkBg)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Preview Screen Header (Resolution & Aspect label)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) HyperLime else CutRed)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPlaying) "PLAYING (60 FPS)" else "PREVIEW PAUSED",
                    color = if (isPlaying) HyperLime else TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = "${activeAspect.label} Canvas (${activeAspect.subtitle})",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Letterboxed Stage Canvas
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF07090D))
                .border(1.dp, StudioBorder, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            val containerWidth = maxWidth
            val containerHeight = maxHeight

            // Compute fitted frame within container constraints
            val targetRatio = activeAspect.ratio
            val containerRatio = containerWidth / containerHeight

            val (frameWidth, frameHeight) = if (containerRatio > targetRatio) {
                // Height constrained
                Pair(containerHeight * targetRatio, containerHeight)
            } else {
                // Width constrained
                Pair(containerWidth, containerWidth / targetRatio)
            }

            Box(
                modifier = Modifier
                    .size(frameWidth, frameHeight)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF0F141C))
                    .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                    .pointerInput(selectedLayerId) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            if (selectedLayerId != null) {
                                val currentLayer = layers.find { it.id == selectedLayerId }
                                if (currentLayer != null && !currentLayer.isLocked) {
                                    val currentT = currentLayer.transform
                                    onUpdateTransform(
                                        selectedLayerId,
                                        currentT.copy(
                                            posX = currentT.posX + dragAmount.x,
                                            posY = currentT.posY + dragAmount.y
                                        )
                                    )
                                }
                            }
                        }
                    }
            ) {
                // Custom Canvas Drawing all active layers at playhead
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasW = size.width
                    val canvasH = size.height

                    // Draw subtle safe-margin guides
                    drawRect(
                        color = Color(0x15FFFFFF),
                        topLeft = Offset(canvasW * 0.05f, canvasH * 0.05f),
                        size = Size(canvasW * 0.90f, canvasH * 0.90f),
                        style = Stroke(width = 1f)
                    )

                    // Render layers from bottom to top
                    val reversedLayers = layers.filter { it.isVisible }.reversed()

                    for (layer in reversedLayers) {
                        // Check if active at current playhead
                        if (playheadMs in layer.startMs..(layer.startMs + layer.durationMs)) {
                            val resolvedT = KeyframeEngine.resolveLayerTransform(layer, playheadMs)

                            val centerX = canvasW / 2f + resolvedT.posX
                            val centerY = canvasH / 2f + resolvedT.posY

                            translate(centerX - canvasW / 2f, centerY - canvasH / 2f) {
                                rotate(resolvedT.rotation, pivot = Offset(canvasW / 2f, canvasH / 2f)) {
                                    scale(resolvedT.scaleX, resolvedT.scaleY, pivot = Offset(canvasW / 2f, canvasH / 2f)) {
                                        when (layer.type) {
                                            LayerType.VIDEO, LayerType.B_ROLL -> {
                                                // Simulated video rendering with cinematic gradient & LUT tint
                                                val lutColor = when (layer.colorGrade.lut) {
                                                    LutPreset.CYBERPUNK -> Color(0xFF00F0FF)
                                                    LutPreset.GOLDEN_HOUR -> Color(0xFFFFB703)
                                                    LutPreset.FILM_NOIR -> Color(0xFF94A3B8)
                                                    LutPreset.VIVID_POP -> Color(0xFFFF2A6D)
                                                    LutPreset.TEAL_ORANGE -> Color(0xFF06B6D4)
                                                    LutPreset.NONE -> Color(0xFF3B82F6)
                                                }

                                                drawRect(
                                                    brush = Brush.verticalGradient(
                                                        listOf(
                                                            Color(0xFF1E293B).copy(alpha = resolvedT.opacity),
                                                            lutColor.copy(alpha = 0.25f * resolvedT.opacity),
                                                            Color(0xFF0F172A).copy(alpha = resolvedT.opacity)
                                                        )
                                                    ),
                                                    topLeft = Offset(0f, 0f),
                                                    size = Size(canvasW, canvasH)
                                                )

                                                // Stylized motion graphics lines
                                                val scanlineY = ((playheadMs % 2000L) / 2000f) * canvasH
                                                drawLine(
                                                    color = lutColor.copy(alpha = 0.4f * resolvedT.opacity),
                                                    start = Offset(0f, scanlineY),
                                                    end = Offset(canvasW, scanlineY),
                                                    strokeWidth = 2f
                                                )
                                            }

                                            LayerType.TEXT -> {
                                                // Kinetic text overlay rendering
                                                val paint = android.graphics.Paint().apply {
                                                    color = android.graphics.Color.WHITE
                                                    textSize = (canvasW * 0.08f).coerceIn(32f, 68f)
                                                    textAlign = android.graphics.Paint.Align.CENTER
                                                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                                                    alpha = (resolvedT.opacity * 255).toInt()
                                                    setShadowLayer(16f, 0f, 0f, android.graphics.Color.CYAN)
                                                }
                                                drawContext.canvas.nativeCanvas.drawText(
                                                    layer.customText.ifBlank { "NOVACUT AI" },
                                                    canvasW / 2f,
                                                    canvasH / 2f,
                                                    paint
                                                )
                                            }

                                            LayerType.GRAPHIC -> {
                                                // Dynamic sticker / vector badge
                                                drawCircle(
                                                    color = NeonCyan.copy(alpha = 0.35f * resolvedT.opacity),
                                                    radius = canvasW * 0.15f,
                                                    center = Offset(canvasW / 2f, canvasH / 2f)
                                                )
                                                drawCircle(
                                                    color = ElectricViolet.copy(alpha = 0.8f * resolvedT.opacity),
                                                    radius = canvasW * 0.12f,
                                                    center = Offset(canvasW / 2f, canvasH / 2f),
                                                    style = Stroke(width = 3f)
                                                )
                                            }

                                            LayerType.ADJUSTMENT -> {
                                                // Global LUT tint overlay
                                                drawRect(
                                                    color = Color(0xFF00F0FF).copy(alpha = 0.12f * resolvedT.opacity),
                                                    size = Size(canvasW, canvasH)
                                                )
                                            }

                                            LayerType.AUDIO -> {
                                                // Audio does not draw visible canvas elements
                                            }
                                        }

                                        // Draw Bounding Box Gizmo for selected layer
                                        if (layer.id == selectedLayerId && layer.type != LayerType.AUDIO) {
                                            drawRect(
                                                color = NeonCyan,
                                                topLeft = Offset(4f, 4f),
                                                size = Size(canvasW - 8f, canvasH - 8f),
                                                style = Stroke(width = 2f)
                                            )
                                            // Corner anchor handles
                                            val handleRadius = 6f
                                            drawCircle(KeyframeAmber, handleRadius, Offset(4f, 4f))
                                            drawCircle(KeyframeAmber, handleRadius, Offset(canvasW - 4f, 4f))
                                            drawCircle(KeyframeAmber, handleRadius, Offset(4f, canvasH - 4f))
                                            drawCircle(KeyframeAmber, handleRadius, Offset(canvasW - 4f, canvasH - 4f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive Overlay Tag for Selected Layer
                val currentSelected = layers.find { it.id == selectedLayerId }
                if (currentSelected != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(StudioSurfaceHigh.copy(alpha = 0.85f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Layer: ${currentSelected.name} (X:${currentSelected.transform.posX.toInt()}, Y:${currentSelected.transform.posY.toInt()})",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Transport & Playback Control Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(StudioSurface)
                .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Timecode Readout
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = TabletVideoEditorViewModel.formatTimecode(playheadMs),
                    color = NeonCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "/ ${TabletVideoEditorViewModel.formatTimecode(totalDurationMs)}",
                    color = TextMuted,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Transport Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Jump to Start
                IconButton(
                    onClick = { onSeekTo(0L) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Jump to Start",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Step Back
                IconButton(
                    onClick = { onStepFrame(false) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FastRewind,
                        contentDescription = "Step Back",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Play / Pause Primary Button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NeonCyan)
                        .clickable { onTogglePlay() }
                        .testTag("play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color(0xFF001F25),
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Step Forward
                IconButton(
                    onClick = { onStepFrame(true) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FastForward,
                        contentDescription = "Step Forward",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Jump to End
                IconButton(
                    onClick = { onSeekTo(totalDurationMs) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Jump to End",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Quick Tool Shortcuts: Split Clip & Add Keyframe
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Split Clip
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioSurfaceVariant)
                        .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
                        .clickable {
                            if (selectedLayerId != null) onSplitClip(selectedLayerId)
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("split_clip_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCut,
                        contentDescription = "Split Clip",
                        tint = CutRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Split",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Add Keyframe Diamond
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioSurfaceVariant)
                        .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
                        .clickable {
                            val current = layers.find { it.id == selectedLayerId }
                            if (current != null) {
                                onToggleKeyframe(current.id, AnimatableProperty.SCALE, current.transform.scaleX)
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("add_keyframe_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "◇",
                        color = KeyframeAmber,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "+ Key",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
