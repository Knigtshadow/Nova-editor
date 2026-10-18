package com.example.viewmodel

import android.app.Activity
import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAiRepository
import com.example.auth.AuthManager
import com.example.engine.KeyframeEngine
import com.example.model.AIActionType
import com.example.model.AITimelineAction
import com.example.model.AnimatableProperty
import com.example.model.AuthUser
import com.example.model.CanvasAspectRatio
import com.example.model.ChatMessage
import com.example.model.ColorGradeSettings
import com.example.model.EasingCurve
import com.example.model.EditorLayer
import com.example.model.KeyframePoint
import com.example.model.LayerBlendMode
import com.example.model.LayerType
import com.example.model.LutPreset
import com.example.model.MusicTrack
import com.example.model.TransformProperties
import com.example.model.VeoJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class TabletVideoEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val authManager = AuthManager(application)
    private val aiRepository = GeminiAiRepository()

    val currentUser: StateFlow<AuthUser?> = authManager.currentUser

    // Playback Engine State
    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _totalDurationMs = MutableStateFlow(14000L)
    val totalDurationMs: StateFlow<Long> = _totalDurationMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private var playbackJob: Job? = null

    // Canvas Aspect Ratio
    private val _activeAspectRatio = MutableStateFlow(CanvasAspectRatio.NINE_SIXTEEN)
    val activeAspectRatio: StateFlow<CanvasAspectRatio> = _activeAspectRatio.asStateFlow()

    // Timeline Zoom & Selection
    private val _zoomLevel = MutableStateFlow(1.0f) // 0.5f .. 3.0f
    val zoomLevel: StateFlow<Float> = _zoomLevel.asStateFlow()

    private val _isSnappingEnabled = MutableStateFlow(true)
    val isSnappingEnabled: StateFlow<Boolean> = _isSnappingEnabled.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<String?>("layer_video_01")
    val selectedLayerId: StateFlow<String?> = _selectedLayerId.asStateFlow()

    // Unlimited Layer Stack
    private val _layers = MutableStateFlow<List<EditorLayer>>(createInitialLayers())
    val layers: StateFlow<List<EditorLayer>> = _layers.asStateFlow()

    // AI Director & Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(createInitialChat())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _veoJobs = MutableStateFlow<List<VeoJob>>(emptyList())
    val veoJobs: StateFlow<List<VeoJob>> = _veoJobs.asStateFlow()

    private val _royaltyFreeLibrary = MutableStateFlow<List<MusicTrack>>(createMusicLibrary())
    val royaltyFreeLibrary: StateFlow<List<MusicTrack>> = _royaltyFreeLibrary.asStateFlow()

    // Modals
    private val _showAuthDialog = MutableStateFlow(false)
    val showAuthDialog: StateFlow<Boolean> = _showAuthDialog.asStateFlow()

    private val _showExportDialog = MutableStateFlow(false)
    val showExportDialog: StateFlow<Boolean> = _showExportDialog.asStateFlow()

    private val _statusNotification = MutableStateFlow<String?>("NovaCut Studio Ready • Tablet 60FPS Mode")
    val statusNotification: StateFlow<String?> = _statusNotification.asStateFlow()

    // Active Inspector Tab
    private val _activeInspectorTab = MutableStateFlow(InspectorTab.TRANSFORM)
    val activeInspectorTab: StateFlow<InspectorTab> = _activeInspectorTab.asStateFlow()

    init {
        // Default start position
        _playheadMs.value = 1200L
    }

    // Playback Controls
    fun togglePlayPause() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            val frameIntervalMs = 16L // ~60fps
            while (isActive && _isPlaying.value) {
                val nextTime = _playheadMs.value + (frameIntervalMs * 1.5f).toLong()
                if (nextTime >= _totalDurationMs.value) {
                    _playheadMs.value = 0L // Loop
                } else {
                    _playheadMs.value = nextTime
                }
                delay(frameIntervalMs)
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    fun seekTo(timeMs: Long) {
        _playheadMs.value = timeMs.coerceIn(0L, _totalDurationMs.value)
    }

    fun stepFrame(forward: Boolean) {
        val delta = if (forward) 33L else -33L
        seekTo(_playheadMs.value + delta)
    }

    fun setAspectRatio(ratio: CanvasAspectRatio) {
        _activeAspectRatio.value = ratio
        postStatus("Canvas Aspect Ratio set to ${ratio.label} (${ratio.subtitle})")
    }

    fun setZoom(zoom: Float) {
        _zoomLevel.value = zoom.coerceIn(0.4f, 3.5f)
    }

    fun setInspectorTab(tab: InspectorTab) {
        _activeInspectorTab.value = tab
    }

    fun selectLayer(id: String?) {
        _selectedLayerId.value = id
    }

    fun getSelectedLayer(): EditorLayer? {
        return _layers.value.find { it.id == _selectedLayerId.value }
    }

    // Layer Management
    fun addLayer(type: LayerType) {
        val id = "layer_${System.currentTimeMillis()}"
        val name = when (type) {
            LayerType.VIDEO -> "A-Roll Footage"
            LayerType.B_ROLL -> "Veo B-Roll Layer"
            LayerType.TEXT -> "Kinetic Title"
            LayerType.AUDIO -> "Audio Stem"
            LayerType.GRAPHIC -> "Overlay Graphic"
            LayerType.ADJUSTMENT -> "Color LUT Layer"
        }
        val defaultText = if (type == LayerType.TEXT) "NEW TITLE" else ""
        val newLayer = EditorLayer(
            id = id,
            name = name,
            type = type,
            startMs = _playheadMs.value,
            durationMs = 4000L,
            customText = defaultText,
            previewTint = when (type) {
                LayerType.VIDEO -> Color(0xFF1E3A8A)
                LayerType.B_ROLL -> Color(0xFF581C87)
                LayerType.TEXT -> Color(0xFF854D0E)
                LayerType.AUDIO -> Color(0xFF065F46)
                LayerType.GRAPHIC -> Color(0xFF831843)
                LayerType.ADJUSTMENT -> Color(0xFF0F766E)
            }
        )
        _layers.value = listOf(newLayer) + _layers.value
        _selectedLayerId.value = id
        postStatus("Added ${newLayer.name} at ${formatTimecode(_playheadMs.value)}")
    }

    fun deleteLayer(id: String) {
        val remaining = _layers.value.filter { it.id != id }
        _layers.value = remaining
        if (_selectedLayerId.value == id) {
            _selectedLayerId.value = remaining.firstOrNull()?.id
        }
        postStatus("Deleted layer")
    }

    fun duplicateLayer(id: String) {
        val layer = _layers.value.find { it.id == id } ?: return
        val dupId = "layer_${System.currentTimeMillis()}"
        val duplicated = layer.copy(
            id = dupId,
            name = "${layer.name} (Copy)",
            startMs = layer.startMs + 500L
        )
        val index = _layers.value.indexOf(layer)
        val list = _layers.value.toMutableList()
        list.add(index + 1, duplicated)
        _layers.value = list
        _selectedLayerId.value = dupId
        postStatus("Duplicated ${layer.name}")
    }

    fun toggleLayerVisibility(id: String) {
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(isVisible = !it.isVisible) else it
        }
    }

    fun toggleLayerLock(id: String) {
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(isLocked = !it.isLocked) else it
        }
    }

    fun splitClipAtPlayhead(id: String) {
        val layer = _layers.value.find { it.id == id } ?: return
        val currentPlayhead = _playheadMs.value
        if (currentPlayhead <= layer.startMs || currentPlayhead >= layer.startMs + layer.durationMs) {
            postStatus("Playhead must be inside clip to split")
            return
        }

        val firstHalfDuration = currentPlayhead - layer.startMs
        val secondHalfDuration = layer.durationMs - firstHalfDuration

        val updatedFirst = layer.copy(durationMs = firstHalfDuration)
        val secondPart = layer.copy(
            id = "layer_${System.currentTimeMillis()}",
            name = "${layer.name} (Part 2)",
            startMs = currentPlayhead,
            durationMs = secondHalfDuration
        )

        val list = _layers.value.toMutableList()
        val index = list.indexOf(layer)
        list[index] = updatedFirst
        list.add(index + 1, secondPart)
        _layers.value = list
        postStatus("Split clip at ${formatTimecode(currentPlayhead)}")
    }

    fun toggleSnapping() {
        _isSnappingEnabled.value = !_isSnappingEnabled.value
        postStatus(if (_isSnappingEnabled.value) "Magnetic Snapping ON" else "Magnetic Snapping OFF")
    }

    fun trimClipStartToPlayhead(id: String) {
        val layer = _layers.value.find { it.id == id } ?: return
        val currentPlayhead = _playheadMs.value
        val clipEnd = layer.startMs + layer.durationMs
        if (currentPlayhead >= clipEnd - 200L) {
            postStatus("Cannot trim start past clip end")
            return
        }
        val newStart = currentPlayhead.coerceAtLeast(0L)
        val newDuration = clipEnd - newStart
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(startMs = newStart, durationMs = newDuration) else it
        }
        postStatus("Trimmed in-point to ${formatTimecode(newStart)}")
    }

    fun trimClipEndToPlayhead(id: String) {
        val layer = _layers.value.find { it.id == id } ?: return
        val currentPlayhead = _playheadMs.value
        if (currentPlayhead <= layer.startMs + 200L) {
            postStatus("Cannot trim end before clip start")
            return
        }
        val newDuration = currentPlayhead - layer.startMs
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(durationMs = newDuration) else it
        }
        postStatus("Trimmed out-point to ${formatTimecode(currentPlayhead)}")
    }

    fun fitTimelineToScreen() {
        _zoomLevel.value = 1.0f
        postStatus("Timeline scale reset to 100%")
    }

    // Keyframing & Transform
    fun updateTransform(layerId: String, newTransform: TransformProperties) {
        _layers.value = _layers.value.map {
            if (it.id == layerId) it.copy(transform = newTransform) else it
        }
    }

    fun toggleKeyframeAtPlayhead(layerId: String, property: AnimatableProperty, currentValue: Float) {
        val layer = _layers.value.find { it.id == layerId } ?: return
        val currentTime = _playheadMs.value

        val existingKf = layer.keyframes.find { it.property == property && kotlin.math.abs(it.timeMs - currentTime) < 50 }
        val updatedKeyframes = if (existingKf != null) {
            layer.keyframes.filter { it.id != existingKf.id }
        } else {
            val newKf = KeyframePoint(
                id = UUID.randomUUID().toString(),
                timeMs = currentTime,
                property = property,
                value = currentValue,
                easing = EasingCurve.EASE_IN_OUT
            )
            layer.keyframes + newKf
        }

        _layers.value = _layers.value.map {
            if (it.id == layerId) it.copy(keyframes = updatedKeyframes) else it
        }
        postStatus(if (existingKf != null) "Removed keyframe" else "Added keyframe for ${property.displayName}")
    }

    fun setKeyframeEasing(layerId: String, keyframeId: String, easing: EasingCurve) {
        _layers.value = _layers.value.map { layer ->
            if (layer.id == layerId) {
                val updatedKfs = layer.keyframes.map {
                    if (it.id == keyframeId) it.copy(easing = easing) else it
                }
                layer.copy(keyframes = updatedKfs)
            } else layer
        }
    }

    fun setLayerExpression(layerId: String, expression: String?) {
        _layers.value = _layers.value.map {
            if (it.id == layerId) it.copy(expression = expression?.ifBlank { null }) else it
        }
        postStatus(if (expression.isNullOrBlank()) "Expression cleared" else "Expression applied: $expression")
    }

    fun setColorGrade(layerId: String, grade: ColorGradeSettings) {
        _layers.value = _layers.value.map {
            if (it.id == layerId) it.copy(colorGrade = grade) else it
        }
    }

    fun updateCustomText(layerId: String, text: String) {
        _layers.value = _layers.value.map {
            if (it.id == layerId) it.copy(customText = text) else it
        }
    }

    // AI Intelligence & Autonomous Timeline Insertion
    fun sendDirectorChat(userMessage: String) {
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = "user",
            text = userMessage
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiThinking.value = true

        viewModelScope.launch {
            val response = aiRepository.consultCreativeDirector(
                userPrompt = userMessage,
                conversationHistory = _chatMessages.value,
                currentTimelineDurationMs = _totalDurationMs.value,
                activeLayersCount = _layers.value.size
            )
            _chatMessages.value = _chatMessages.value + response
            _isAiThinking.value = false
        }
    }

    fun executeAiTimelineAction(action: AITimelineAction) {
        val newLayer = when (action.type) {
            AIActionType.INSERT_VEO_BROLL -> {
                EditorLayer(
                    id = "layer_veo_${System.currentTimeMillis()}",
                    name = "Veo: ${action.promptOrQuery.take(20)}",
                    type = LayerType.B_ROLL,
                    startMs = action.targetTimeMs,
                    durationMs = action.durationMs,
                    transform = TransformProperties(scaleX = 1.0f, scaleY = 1.0f),
                    keyframes = listOf(
                        KeyframePoint(UUID.randomUUID().toString(), action.targetTimeMs, AnimatableProperty.OPACITY, 0f),
                        KeyframePoint(UUID.randomUUID().toString(), action.targetTimeMs + 500L, AnimatableProperty.OPACITY, 1f, EasingCurve.EASE_OUT)
                    ),
                    previewTint = Color(0xFF581C87)
                )
            }
            AIActionType.INSERT_TRENDING_AUDIO -> {
                EditorLayer(
                    id = "layer_audio_${System.currentTimeMillis()}",
                    name = "Audio: ${action.promptOrQuery.take(22)}",
                    type = LayerType.AUDIO,
                    startMs = action.targetTimeMs,
                    durationMs = action.durationMs,
                    volume = 0.85f,
                    previewTint = Color(0xFF065F46)
                )
            }
            AIActionType.INSERT_KINETIC_TEXT, AIActionType.ADD_AUTO_CAPTIONS -> {
                EditorLayer(
                    id = "layer_text_${System.currentTimeMillis()}",
                    name = "Text: ${action.promptOrQuery.take(18)}",
                    type = LayerType.TEXT,
                    startMs = action.targetTimeMs,
                    durationMs = action.durationMs,
                    customText = action.promptOrQuery,
                    expression = "wiggle(4, 12)",
                    transform = TransformProperties(posY = -200f, scaleX = 1.2f, scaleY = 1.2f),
                    keyframes = listOf(
                        KeyframePoint(UUID.randomUUID().toString(), action.targetTimeMs, AnimatableProperty.SCALE, 0.4f),
                        KeyframePoint(UUID.randomUUID().toString(), action.targetTimeMs + 300L, AnimatableProperty.SCALE, 1.2f, EasingCurve.BOUNCE)
                    ),
                    previewTint = Color(0xFF854D0E)
                )
            }
            AIActionType.APPLY_COLOR_GRADE -> {
                EditorLayer(
                    id = "layer_lut_${System.currentTimeMillis()}",
                    name = "Cyberpunk LUT Overlay",
                    type = LayerType.ADJUSTMENT,
                    startMs = action.targetTimeMs,
                    durationMs = action.durationMs,
                    colorGrade = ColorGradeSettings(lut = LutPreset.CYBERPUNK, saturation = 25f, contrast = 20f),
                    previewTint = Color(0xFF0F766E)
                )
            }
        }

        _layers.value = listOf(newLayer) + _layers.value
        _selectedLayerId.value = newLayer.id
        seekTo(action.targetTimeMs)
        postStatus("✨ AI inserted '${action.title}' at ${formatTimecode(action.targetTimeMs)}")
    }

    fun searchGroundedTrend(query: String) {
        _isAiThinking.value = true
        postStatus("🔍 Searching Google live trends for: $query...")
        viewModelScope.launch {
            val action = aiRepository.searchTrendsAndPlanInsertion(query, _playheadMs.value)
            _isAiThinking.value = false
            executeAiTimelineAction(action)
        }
    }

    fun generateAutoCaptions(theme: String) {
        _isAiThinking.value = true
        postStatus("⚡ Generating fast auto-captions via Gemini 3.1 Flash Lite...")
        viewModelScope.launch {
            val captionActions = aiRepository.generateAutoCaptions(theme)
            _isAiThinking.value = false
            for (action in captionActions) {
                executeAiTimelineAction(action)
            }
            postStatus("Added ${captionActions.size} synced kinetic captions")
        }
    }

    fun triggerVeoGeneration(prompt: String) {
        val aspect = if (_activeAspectRatio.value == CanvasAspectRatio.SIXTEEN_NINE) "16:9" else "9:16"
        _isAiThinking.value = true
        postStatus("🎬 Requesting Veo 3 generation: '$prompt' ($aspect)...")
        viewModelScope.launch {
            val job = aiRepository.generateVeoVideo(prompt, aspect)
            _veoJobs.value = listOf(job) + _veoJobs.value
            _isAiThinking.value = false
            // Auto insert as B-roll
            val action = AITimelineAction(
                id = UUID.randomUUID().toString(),
                type = AIActionType.INSERT_VEO_BROLL,
                title = "Veo 3: ${prompt.take(20)}",
                description = "Generated with veo-3.1-fast-generate-preview",
                targetTimeMs = _playheadMs.value,
                durationMs = 5000L,
                promptOrQuery = prompt
            )
            executeAiTimelineAction(action)
        }
    }

    // Auth & Dialogs
    fun openAuthDialog() {
        _showAuthDialog.value = true
    }

    fun closeAuthDialog() {
        _showAuthDialog.value = false
    }

    fun openExportDialog() {
        _showExportDialog.value = true
    }

    fun closeExportDialog() {
        _showExportDialog.value = false
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            authManager.signInWithGoogle(activity) { success, _ ->
                if (success) {
                    postStatus("Signed in with Google! Gemini Pro features active.")
                    closeAuthDialog()
                }
            }
        }
    }

    fun signOut() {
        authManager.signOut()
        postStatus("Signed out")
    }

    private fun postStatus(msg: String) {
        _statusNotification.value = msg
    }

    fun clearStatus() {
        _statusNotification.value = null
    }

    companion object {
        fun formatTimecode(ms: Long): String {
            val totalSec = ms / 1000
            val minutes = totalSec / 60
            val seconds = totalSec % 60
            val millis = (ms % 1000) / 10
            return String.format("%02d:%02d.%02d", minutes, seconds, millis)
        }
    }

    private fun createInitialLayers(): List<EditorLayer> {
        return listOf(
            EditorLayer(
                id = "layer_text_01",
                name = "Kinetic Title (Wiggle)",
                type = LayerType.TEXT,
                startMs = 500L,
                durationMs = 3800L,
                customText = "NOVACUT AI STUDIO",
                expression = "wiggle(3.5, 18)",
                transform = TransformProperties(posY = -240f, scaleX = 1.3f, scaleY = 1.3f),
                keyframes = listOf(
                    KeyframePoint(UUID.randomUUID().toString(), 500L, AnimatableProperty.SCALE, 0.4f),
                    KeyframePoint(UUID.randomUUID().toString(), 900L, AnimatableProperty.SCALE, 1.3f, EasingCurve.BOUNCE),
                    KeyframePoint(UUID.randomUUID().toString(), 3900L, AnimatableProperty.OPACITY, 1.0f),
                    KeyframePoint(UUID.randomUUID().toString(), 4300L, AnimatableProperty.OPACITY, 0.0f, EasingCurve.EASE_OUT)
                ),
                previewTint = Color(0xFF854D0E)
            ),
            EditorLayer(
                id = "layer_broll_01",
                name = "Veo: Neon Cyber City",
                type = LayerType.B_ROLL,
                startMs = 4000L,
                durationMs = 4500L,
                transform = TransformProperties(scaleX = 1.0f, scaleY = 1.0f),
                keyframes = listOf(
                    KeyframePoint(UUID.randomUUID().toString(), 4000L, AnimatableProperty.OPACITY, 0f),
                    KeyframePoint(UUID.randomUUID().toString(), 4400L, AnimatableProperty.OPACITY, 1f, EasingCurve.EASE_IN_OUT),
                    KeyframePoint(UUID.randomUUID().toString(), 8100L, AnimatableProperty.OPACITY, 1f),
                    KeyframePoint(UUID.randomUUID().toString(), 8500L, AnimatableProperty.OPACITY, 0f, EasingCurve.EASE_IN_OUT)
                ),
                colorGrade = ColorGradeSettings(lut = LutPreset.CYBERPUNK, saturation = 20f),
                previewTint = Color(0xFF581C87)
            ),
            EditorLayer(
                id = "layer_video_01",
                name = "Main A-Roll (Creator Intro)",
                type = LayerType.VIDEO,
                startMs = 0L,
                durationMs = 14000L,
                transform = TransformProperties(),
                colorGrade = ColorGradeSettings(lut = LutPreset.TEAL_ORANGE, contrast = 12f),
                previewTint = Color(0xFF1E3A8A)
            ),
            EditorLayer(
                id = "layer_audio_01",
                name = "Cyber Drift Phonk 135BPM",
                type = LayerType.AUDIO,
                startMs = 0L,
                durationMs = 14000L,
                volume = 0.8f,
                previewTint = Color(0xFF065F46)
            ),
            EditorLayer(
                id = "layer_audio_sfx_01",
                name = "Swoosh Impact SFX",
                type = LayerType.AUDIO,
                startMs = 500L,
                durationMs = 1200L,
                volume = 1.0f,
                previewTint = Color(0xFF047857)
            )
        )
    }

    private fun createInitialChat(): List<ChatMessage> {
        return listOf(
            ChatMessage(
                id = "welcome_1",
                role = "model",
                text = "Welcome to NovaCut AI Tablet Studio! I am your Executive Creative Director. I've analyzed your sequence (14.0s). Try asking me to generate a Veo B-Roll, search live sound trends, or auto-caption your video.",
                isThinking = false
            )
        )
    }

    private fun createMusicLibrary(): List<MusicTrack> {
        return listOf(
            MusicTrack("m1", "Midnight Cyber Drift", "NovaSound Lab", "Phonk", 135, 180000L, isTrending = true, listOf(0.3f, 0.7f, 0.9f, 0.6f, 0.8f, 1.0f, 0.5f, 0.7f, 0.4f)),
            MusicTrack("m2", "Lo-Fi Coffee Study", "Tokyo Night Echo", "Lo-Fi", 84, 150000L, isTrending = false, listOf(0.4f, 0.5f, 0.4f, 0.6f, 0.5f, 0.4f, 0.5f, 0.3f)),
            MusicTrack("m3", "Epic Cinematic Ascension", "Aethelgard", "Cinematic", 120, 210000L, isTrending = true, listOf(0.2f, 0.3f, 0.6f, 0.8f, 1.0f, 0.9f, 0.7f, 0.4f)),
            MusicTrack("m4", "Neon Pulse Hyperpop", "Glitch Girl", "Hyperpop", 160, 140000L, isTrending = true, listOf(0.7f, 0.9f, 0.8f, 1.0f, 0.9f, 0.8f, 0.9f, 0.7f))
        )
    }
}

enum class InspectorTab(val title: String) {
    LAYERS("Layers"),
    TRANSFORM("Transform"),
    KEYFRAMES("Keyframes"),
    EXPRESSIONS("Expressions"),
    COLOR_LUT("Color LUT"),
    AI_DIRECTOR("AI Director")
}
