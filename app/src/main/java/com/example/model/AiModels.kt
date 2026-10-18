package com.example.model

enum class VeoJobStatus {
    QUEUED,
    GENERATING,
    COMPLETED,
    FAILED
}

data class VeoJob(
    val id: String,
    val prompt: String,
    val aspectRatio: String, // "16:9" or "9:16"
    val status: VeoJobStatus,
    val durationSec: Int = 5,
    val progress: Float = 0f,
    val videoAssetUri: String? = null
)

enum class AIActionType {
    INSERT_VEO_BROLL,
    INSERT_TRENDING_AUDIO,
    ADD_AUTO_CAPTIONS,
    APPLY_COLOR_GRADE,
    INSERT_KINETIC_TEXT
}

data class AITimelineAction(
    val id: String,
    val type: AIActionType,
    val title: String,
    val description: String,
    val targetTimeMs: Long,
    val durationMs: Long,
    val promptOrQuery: String,
    val metadata: Map<String, String> = emptyMap()
)

data class ChatMessage(
    val id: String,
    val role: String, // "user" or "model"
    val text: String,
    val isThinking: Boolean = false,
    val thinkingProcess: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val suggestedAction: AITimelineAction? = null
)

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val genre: String,
    val bpm: Int,
    val durationMs: Long,
    val isTrending: Boolean = false,
    val waveformPreview: List<Float> = emptyList()
)

data class ThumbnailJob(
    val id: String,
    val prompt: String,
    val size: String, // "1K", "2K", "4K"
    val aspectRatio: String, // "16:9", "9:16", "1:1"
    val status: String,
    val generatedBase64: String? = null
)
