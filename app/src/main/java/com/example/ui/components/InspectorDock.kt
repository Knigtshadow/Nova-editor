package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.KeyframeEngine
import com.example.model.AITimelineAction
import com.example.model.AnimatableProperty
import com.example.model.ChatMessage
import com.example.model.ColorGradeSettings
import com.example.model.EasingCurve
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
import com.example.viewmodel.InspectorTab
import com.example.viewmodel.TabletVideoEditorViewModel

@Composable
fun InspectorDock(
    activeTab: InspectorTab,
    onTabSelected: (InspectorTab) -> Unit,
    layers: List<EditorLayer>,
    selectedLayer: EditorLayer?,
    playheadMs: Long,
    chatMessages: List<ChatMessage>,
    isAiThinking: Boolean,
    onSelectLayer: (String) -> Unit,
    onAddLayer: (LayerType) -> Unit,
    onDeleteLayer: (String) -> Unit,
    onDuplicateLayer: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onUpdateTransform: (String, TransformProperties) -> Unit,
    onToggleKeyframe: (String, AnimatableProperty, Float) -> Unit,
    onSetKeyframeEasing: (String, String, EasingCurve) -> Unit,
    onSetExpression: (String, String?) -> Unit,
    onSetColorGrade: (String, ColorGradeSettings) -> Unit,
    onUpdateCustomText: (String, String) -> Unit,
    onSendChat: (String) -> Unit,
    onExecuteAction: (AITimelineAction) -> Unit,
    onSearchGroundedTrend: (String) -> Unit,
    onTriggerVeo: (String) -> Unit,
    onGenerateCaptions: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(StudioSurface)
            .border(width = 1.dp, color = StudioBorder)
    ) {
        // Tab Row Header
        ScrollableTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = StudioDarkBg,
            contentColor = NeonCyan,
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab.ordinal]),
                    color = NeonCyan,
                    height = 2.dp
                )
            }
        ) {
            InspectorTab.values().forEach { tab ->
                val isSelected = tab == activeTab
                Tab(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    text = {
                        Text(
                            text = tab.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) NeonCyan else TextSecondary
                        )
                    }
                )
            }
        }

        // Active Tab Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            when (activeTab) {
                InspectorTab.LAYERS -> {
                    LayersTabContent(
                        layers = layers,
                        selectedLayerId = selectedLayer?.id,
                        onSelectLayer = onSelectLayer,
                        onAddLayer = onAddLayer,
                        onDeleteLayer = onDeleteLayer,
                        onDuplicateLayer = onDuplicateLayer,
                        onToggleVisibility = onToggleVisibility,
                        onToggleLock = onToggleLock
                    )
                }

                InspectorTab.TRANSFORM -> {
                    if (selectedLayer != null) {
                        TransformTabContent(
                            layer = selectedLayer,
                            playheadMs = playheadMs,
                            onUpdateTransform = { onUpdateTransform(selectedLayer.id, it) },
                            onToggleKeyframe = { prop, v -> onToggleKeyframe(selectedLayer.id, prop, v) },
                            onUpdateCustomText = { onUpdateCustomText(selectedLayer.id, it) }
                        )
                    } else {
                        EmptyLayerNotice("Select a layer from the timeline to edit transforms.")
                    }
                }

                InspectorTab.KEYFRAMES -> {
                    if (selectedLayer != null) {
                        KeyframesTabContent(
                            layer = selectedLayer,
                            playheadMs = playheadMs,
                            onToggleKeyframe = { prop, v -> onToggleKeyframe(selectedLayer.id, prop, v) },
                            onSetEasing = { kfId, easing -> onSetKeyframeEasing(selectedLayer.id, kfId, easing) }
                        )
                    } else {
                        EmptyLayerNotice("Select a layer to view and edit keyframes.")
                    }
                }

                InspectorTab.EXPRESSIONS -> {
                    if (selectedLayer != null) {
                        ExpressionsTabContent(
                            layer = selectedLayer,
                            playheadMs = playheadMs,
                            onSetExpression = { onSetExpression(selectedLayer.id, it) }
                        )
                    } else {
                        EmptyLayerNotice("Select a layer to write procedural expressions.")
                    }
                }

                InspectorTab.COLOR_LUT -> {
                    if (selectedLayer != null) {
                        ColorLutTabContent(
                            layer = selectedLayer,
                            onSetColorGrade = { onSetColorGrade(selectedLayer.id, it) }
                        )
                    } else {
                        EmptyLayerNotice("Select a video or B-roll layer to grade colors.")
                    }
                }

                InspectorTab.AI_DIRECTOR -> {
                    AiDirectorTabContent(
                        chatMessages = chatMessages,
                        isAiThinking = isAiThinking,
                        playheadMs = playheadMs,
                        onSendChat = onSendChat,
                        onExecuteAction = onExecuteAction,
                        onSearchGroundedTrend = onSearchGroundedTrend,
                        onTriggerVeo = onTriggerVeo,
                        onGenerateCaptions = onGenerateCaptions
                    )
                }
            }
        }
    }
}

@Composable
private fun LayersTabContent(
    layers: List<EditorLayer>,
    selectedLayerId: String?,
    onSelectLayer: (String) -> Unit,
    onAddLayer: (LayerType) -> Unit,
    onDeleteLayer: (String) -> Unit,
    onDuplicateLayer: (String) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleLock: (String) -> Unit
) {
    var showAddMenu by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STACK HIERARCHY (${layers.size} LAYERS)",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )

            ElevatedButton(
                onClick = { showAddMenu = !showAddMenu },
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = NeonCyan,
                    contentColor = Color(0xFF001F25)
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Layer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (showAddMenu) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(StudioSurfaceHigh)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LayerType.values().forEach { type ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(StudioSurfaceVariant)
                            .clickable {
                                onAddLayer(type)
                                showAddMenu = false
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(type.label, color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(layers) { layer ->
                val isSelected = layer.id == selectedLayerId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) StudioSurfaceHigh else StudioSurfaceVariant)
                        .border(1.dp, if (isSelected) NeonCyan else StudioBorder, RoundedCornerShape(6.dp))
                        .clickable { onSelectLayer(layer.id) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(layer.previewTint)
                        )
                        Column {
                            Text(
                                text = layer.name,
                                color = if (isSelected) NeonCyan else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${layer.type.label} • ${TabletVideoEditorViewModel.formatTimecode(layer.startMs)}",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleVisibility(layer.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (layer.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Visibility",
                                tint = if (layer.isVisible) TextPrimary else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = { onToggleLock(layer.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (layer.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = "Lock",
                                tint = if (layer.isLocked) KeyframeAmber else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        IconButton(
                            onClick = { onDuplicateLayer(layer.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Duplicate",
                                tint = TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        IconButton(
                            onClick = { onDeleteLayer(layer.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = CutRed,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransformTabContent(
    layer: EditorLayer,
    playheadMs: Long,
    onUpdateTransform: (TransformProperties) -> Unit,
    onToggleKeyframe: (AnimatableProperty, Float) -> Unit,
    onUpdateCustomText: (String) -> Unit
) {
    val t = layer.transform

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "TRANSFORM & MOTION • ${layer.name.uppercase()}",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }

        if (layer.type == LayerType.TEXT) {
            item {
                Text("Kinetic Title Text", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = layer.customText,
                    onValueChange = onUpdateCustomText,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        }

        // Position X
        item {
            TransformPropertySlider(
                title = "Position X",
                value = t.posX,
                range = -600f..600f,
                unit = "px",
                hasKeyframe = layer.keyframes.any { it.property == AnimatableProperty.POSITION_X },
                onValueChange = { onUpdateTransform(t.copy(posX = it)) },
                onToggleKeyframe = { onToggleKeyframe(AnimatableProperty.POSITION_X, t.posX) }
            )
        }

        // Position Y
        item {
            TransformPropertySlider(
                title = "Position Y",
                value = t.posY,
                range = -600f..600f,
                unit = "px",
                hasKeyframe = layer.keyframes.any { it.property == AnimatableProperty.POSITION_Y },
                onValueChange = { onUpdateTransform(t.copy(posY = it)) },
                onToggleKeyframe = { onToggleKeyframe(AnimatableProperty.POSITION_Y, t.posY) }
            )
        }

        // Scale
        item {
            TransformPropertySlider(
                title = "Scale",
                value = t.scaleX,
                range = 0.1f..3.0f,
                unit = "x",
                hasKeyframe = layer.keyframes.any { it.property == AnimatableProperty.SCALE },
                onValueChange = { onUpdateTransform(t.copy(scaleX = it, scaleY = it)) },
                onToggleKeyframe = { onToggleKeyframe(AnimatableProperty.SCALE, t.scaleX) }
            )
        }

        // Rotation
        item {
            TransformPropertySlider(
                title = "Rotation",
                value = t.rotation,
                range = -180f..180f,
                unit = "°",
                hasKeyframe = layer.keyframes.any { it.property == AnimatableProperty.ROTATION },
                onValueChange = { onUpdateTransform(t.copy(rotation = it)) },
                onToggleKeyframe = { onToggleKeyframe(AnimatableProperty.ROTATION, t.rotation) }
            )
        }

        // Opacity
        item {
            TransformPropertySlider(
                title = "Opacity",
                value = t.opacity,
                range = 0f..1f,
                unit = "%",
                hasKeyframe = layer.keyframes.any { it.property == AnimatableProperty.OPACITY },
                onValueChange = { onUpdateTransform(t.copy(opacity = it)) },
                onToggleKeyframe = { onToggleKeyframe(AnimatableProperty.OPACITY, t.opacity) }
            )
        }
    }
}

@Composable
private fun TransformPropertySlider(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    unit: String,
    hasKeyframe: Boolean,
    onValueChange: (Float) -> Unit,
    onToggleKeyframe: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(StudioSurfaceVariant)
            .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Keyframe Stopwatch Toggle
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (hasKeyframe) KeyframeAmber.copy(alpha = 0.2f) else StudioDarkBg)
                        .border(1.dp, if (hasKeyframe) KeyframeAmber else StudioBorder, CircleShape)
                        .clickable { onToggleKeyframe() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("◇", color = if (hasKeyframe) KeyframeAmber else TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Text(title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Text(
                text = "${if (unit == "%") (value * 100).toInt() else value.toInt()}$unit",
                color = NeonCyan,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NeonCyan,
                activeTrackColor = NeonCyan,
                inactiveTrackColor = StudioBorder
            )
        )
    }
}

@Composable
private fun KeyframesTabContent(
    layer: EditorLayer,
    playheadMs: Long,
    onToggleKeyframe: (AnimatableProperty, Float) -> Unit,
    onSetEasing: (String, EasingCurve) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "KEYFRAME GRAPH & EASING CURVES",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (layer.keyframes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No keyframes set on this layer.\nTap any stopwatch ◇ in the Transform tab to start animating.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(layer.keyframes.sortedBy { it.timeMs }) { kf ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioSurfaceVariant)
                            .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("◇", color = KeyframeAmber, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(kf.property.displayName, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "@ ${TabletVideoEditorViewModel.formatTimecode(kf.timeMs)}",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Easing Selector Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            EasingCurve.values().forEach { curve ->
                                val isSelected = curve == kf.easing
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isSelected) ElectricViolet else StudioDarkBg)
                                        .clickable { onSetEasing(kf.id, curve) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = curve.label,
                                        color = if (isSelected) Color.White else TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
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
private fun ExpressionsTabContent(
    layer: EditorLayer,
    playheadMs: Long,
    onSetExpression: (String?) -> Unit
) {
    var formulaText by remember(layer.id) { mutableStateOf(layer.expression ?: "") }

    val liveEvaluated = remember(formulaText, playheadMs) {
        KeyframeEngine.evaluateExpression(formulaText, AnimatableProperty.POSITION_X, 0f, playheadMs)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "AFTER EFFECTS PROCEDURAL EXPRESSION ENGINE",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )

        Text(
            text = "Type math expressions or tap preset formulas to programmatically drive layer motion over time.",
            color = TextMuted,
            fontSize = 12.sp
        )

        OutlinedTextField(
            value = formulaText,
            onValueChange = { formulaText = it },
            label = { Text("Expression Formula") },
            placeholder = { Text("e.g. wiggle(4, 25) or sin(time * 3) * 20") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = StudioBorder,
                focusedTextColor = HyperLime,
                unfocusedTextColor = TextPrimary
            )
        )

        // Preset Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "wiggle(4, 20)" to "Wiggle",
                "pulse(2.0, 0.4)" to "Pulse",
                "shake(18)" to "Shake",
                "bounce(3.5)" to "Bounce",
                "spin(90)" to "Spin"
            ).forEach { (code, label) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(StudioSurfaceHigh)
                        .clickable {
                            formulaText = code
                            onSetExpression(code)
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(label, color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Live Telemetry Readout
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(StudioDarkBg)
                .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
                .padding(10.dp)
        ) {
            Column {
                Text("REAL-TIME EVALUATION MONITOR", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Time: ${TabletVideoEditorViewModel.formatTimecode(playheadMs)} ➔ Output: ${String.format("%.2f", liveEvaluated)}",
                    color = HyperLime,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ElevatedButton(
                onClick = { onSetExpression(formulaText) },
                colors = ButtonDefaults.elevatedButtonColors(containerColor = NeonCyan, contentColor = Color(0xFF001F25)),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Apply Expression", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            ElevatedButton(
                onClick = {
                    formulaText = ""
                    onSetExpression(null)
                },
                colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceHigh, contentColor = CutRed),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Clear", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ColorLutTabContent(
    layer: EditorLayer,
    onSetColorGrade: (ColorGradeSettings) -> Unit
) {
    val grade = layer.colorGrade

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "CINEMATIC LUT & SHADER COLOR GRADING",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        }

        item {
            Text("Cinematic 3D LUT Presets", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LutPreset.values().forEach { preset ->
                    val isSelected = preset == grade.lut
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) StudioSurfaceHigh else StudioSurfaceVariant)
                            .border(1.dp, if (isSelected) preset.primaryColor else StudioBorder, RoundedCornerShape(6.dp))
                            .clickable { onSetColorGrade(grade.copy(lut = preset)) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(preset.primaryColor)
                        )
                        Text(
                            text = preset.displayName,
                            color = if (isSelected) preset.primaryColor else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Text("Color Balance Controls", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        item {
            GradeSlider("Saturation", grade.saturation, -50f..50f) { onSetColorGrade(grade.copy(saturation = it)) }
        }
        item {
            GradeSlider("Contrast", grade.contrast, -50f..50f) { onSetColorGrade(grade.copy(contrast = it)) }
        }
        item {
            GradeSlider("Brightness", grade.brightness, -50f..50f) { onSetColorGrade(grade.copy(brightness = it)) }
        }
        item {
            GradeSlider("Temperature", grade.temperature, -50f..50f) { onSetColorGrade(grade.copy(temperature = it)) }
        }
    }
}

@Composable
private fun GradeSlider(title: String, value: Float, range: ClosedFloatingPointRange<Float>, onValueChange: (Float) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(StudioSurfaceVariant)
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, color = TextPrimary, fontSize = 11.sp)
            Text("${value.toInt()}", color = NeonCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
        )
    }
}

@Composable
private fun AiDirectorTabContent(
    chatMessages: List<ChatMessage>,
    isAiThinking: Boolean,
    playheadMs: Long,
    onSendChat: (String) -> Unit,
    onExecuteAction: (AITimelineAction) -> Unit,
    onSearchGroundedTrend: (String) -> Unit,
    onTriggerVeo: (String) -> Unit,
    onGenerateCaptions: (String) -> Unit
) {
    var promptInput by remember { mutableStateOf("") }
    var trendInput by remember { mutableStateOf("trending phonk beat drop") }
    var veoPromptInput by remember { mutableStateOf("Cinematic neon reflection cyber street") }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "GEMINI & VEO AUTONOMOUS TIMELINE AGENT",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick AI Action Shortcuts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ElevatedButton(
                onClick = { onSearchGroundedTrend(trendInput) },
                colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceHigh, contentColor = NeonCyan),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f).height(32.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Search Trends", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            ElevatedButton(
                onClick = { onTriggerVeo(veoPromptInput) },
                colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceHigh, contentColor = ElectricViolet),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f).height(32.dp)
            ) {
                Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Veo 3 B-Roll", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            ElevatedButton(
                onClick = { onGenerateCaptions("Viral social hooks") },
                colors = ButtonDefaults.elevatedButtonColors(containerColor = StudioSurfaceHigh, contentColor = HyperLime),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f).height(32.dp)
            ) {
                Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Auto Captions", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chat Message Thread
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatMessages) { msg ->
                val isUser = msg.role == "user"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isUser) StudioSurfaceHigh else StudioSurfaceVariant)
                        .border(1.dp, if (isUser) NeonCyan.copy(alpha = 0.5f) else StudioBorder, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isUser) "CREATOR" else "AI CREATIVE DIRECTOR (GEMINI 4 ARGON)",
                            color = if (isUser) NeonCyan else ElectricViolet,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (msg.thinkingProcess != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Thinking: ${msg.thinkingProcess}",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = msg.text, color = TextPrimary, fontSize = 12.sp)

                    // Suggested Timeline Action Button
                    if (msg.suggestedAction != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        ElevatedButton(
                            onClick = { onExecuteAction(msg.suggestedAction) },
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = NeonCyan,
                                contentColor = Color(0xFF001F25)
                            ),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth().height(32.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Apply to Timeline @ ${TabletVideoEditorViewModel.formatTimecode(msg.suggestedAction.targetTimeMs)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (isAiThinking) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = NeonCyan, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gemini is analyzing video and searching trends...", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chat Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                placeholder = { Text("Ask co-pilot to analyze or insert elements...", fontSize = 11.sp) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(NeonCyan)
                    .clickable {
                        if (promptInput.isNotBlank()) {
                            onSendChat(promptInput)
                            promptInput = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color(0xFF001F25))
            }
        }
    }
}

@Composable
private fun EmptyLayerNotice(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            color = TextMuted,
            fontSize = 12.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
