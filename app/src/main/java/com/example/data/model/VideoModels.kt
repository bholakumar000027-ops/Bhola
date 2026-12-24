package com.example.data.model

import java.util.UUID

enum class AspectRatioPreset(val label: String, val ratio: Float, val width: Int, val height: Int, val platformHint: String) {
    PORTRAIT_9_16("9:16", 9f / 16f, 1080, 1920, "Reels / Shorts / TikTok"),
    LANDSCAPE_16_9("16:9", 16f / 9f, 1920, 1080, "YouTube / Cinema"),
    SQUARE_1_1("1:1", 1f, 1080, 1080, "Instagram Feed"),
    CUSTOM_4_5("4:5", 4f / 5f, 1080, 1350, "Social Portrait")
}

enum class ExportResolution(val label: String, val shortSide: Int, val estimatedCredits: Int, val cloudNote: String = "") {
    HD_720("720p HD", 720, 0),
    FHD_1080("1080p Full HD", 1080, 0),
    UHD_4K("4K Ultra HD", 2160, 0, "Requires capable hardware encoder")
}

enum class VideoCodec(val label: String, val mimeType: String) {
    H264("H.264 (MP4)", "video/avc"),
    H265("H.265 (HEVC)", "video/hevc")
}

enum class TransitionType(val label: String) {
    NONE("Cut"),
    FADE("Fade"),
    DISSOLVE("Dissolve"),
    SLIDE("Slide"),
    ZOOM("Zoom"),
    WIPE("Wipe"),
    CROSSFADE("Crossfade")
}

enum class FilterPreset(
    val label: String,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val vignette: Float = 0f,
    val glow: Float = 0f,
    val sharpen: Float = 0f,
    val blur: Float = 0f
) {
    ORIGINAL("Original"),
    CINEMATIC("Cinematic", brightness = -0.05f, contrast = 1.22f, saturation = 0.88f, vignette = 0.35f),
    NEON_CYBER("Neon Cyber", brightness = 0.02f, contrast = 1.28f, saturation = 1.38f, glow = 0.32f, vignette = 0.25f),
    GOLDEN_HOUR("Golden Hour", brightness = 0.08f, contrast = 1.12f, saturation = 1.2f, vignette = 0.15f),
    NOIR_MONO("Noir Mono", brightness = -0.04f, contrast = 1.35f, saturation = 0f, vignette = 0.4f),
    VIVID_POP("Vivid Pop", brightness = 0.04f, contrast = 1.15f, saturation = 1.45f, sharpen = 0.25f),
    SOFT_DREAM("Soft Dream", brightness = 0.07f, contrast = 0.94f, saturation = 0.95f, glow = 0.45f, blur = 0.12f),
    DOCUMENTARY("Docu Crisp", brightness = 0f, contrast = 1.14f, saturation = 0.92f, sharpen = 0.35f)
}

enum class VideoStyle(val label: String) {
    CINEMATIC("Cinematic"),
    REALISTIC("Realistic"),
    ANIME("Anime"),
    CARTOON("Cartoon"),
    DOCUMENTARY("Documentary"),
    NATURE("Nature"),
    FASHION("Fashion"),
    ADVERTISEMENT("Advertisement"),
    GAMING("Gaming"),
    HISTORICAL("Historical")
}

enum class CameraMovement(val label: String) {
    ZOOM_IN("Zoom In"),
    ZOOM_OUT("Zoom Out"),
    PAN_LEFT("Pan Left"),
    PAN_RIGHT("Pan Right"),
    ORBIT("Orbit"),
    CINEMATIC_MOTION("Cinematic")
}

enum class ClipType { VIDEO, IMAGE }

enum class TextAnimation(val label: String) {
    NONE("Static"),
    FADE_IN("Fade In"),
    SLIDE_UP("Slide Up"),
    POP("Pop"),
    TYPEWRITER("Typewriter")
}

enum class CaptionStyle(val label: String) {
    CLEAN_DARK("Clean Pill"),
    BOLD_YELLOW("Viral Bold"),
    NEON_GLOW("Neon Outline"),
    MINIMAL("Minimal Serif")
}

enum class JobStatus(val label: String) {
    QUEUED("Queued"),
    PROCESSING("Processing"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
    PROVIDER_REQUIRED("Needs Provider")
}

enum class JobType(val label: String) {
    TEXT_TO_VIDEO("Text to Video"),
    IMAGE_TO_VIDEO("Image to Video"),
    AUTO_EDIT("AI Auto-Edit"),
    SUBTITLES("Auto Captions"),
    VOICEOVER("Voiceover TTS"),
    RENDER_EXPORT("MP4 Render"),
    ENHANCEMENT("Enhancement")
}

data class VideoEffects(
    val preset: FilterPreset = FilterPreset.ORIGINAL,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val vignette: Float = 0f,
    val glow: Float = 0f,
    val sharpen: Float = 0f,
    val blur: Float = 0f
)

data class MediaClip(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val uri: String,
    val type: ClipType,
    val sourceDurationMs: Long = 5000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val speed: Float = 1f,
    val volume: Float = 1f,
    val isMuted: Boolean = false,
    val isReversed: Boolean = false,
    val isFreezeFrame: Boolean = false,
    val rotationDegrees: Int = 0,
    val cropScale: Float = 1f,
    val kenBurnsEnabled: Boolean = false,
    val transitionAfter: TransitionType = TransitionType.NONE,
    val fallbackDrawableName: String? = null
) {
    val effectiveDurationMs: Long
        get() = if (isFreezeFrame) 2500L else ((trimEndMs - trimStartMs).coerceAtLeast(300L) / speed.coerceIn(0.25f, 4f)).toLong()
}

data class AudioTrackClip(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val uri: String,
    val startMs: Long = 0L,
    val durationMs: Long = 5000L,
    val volume: Float = 0.85f,
    val fadeInMs: Long = 400L,
    val fadeOutMs: Long = 600L,
    val isVoiceover: Boolean = false,
    val isSyntheticVoice: Boolean = false
)

data class TextOverlay(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long = 0L,
    val durationMs: Long = 3000L,
    val fontSizeSp: Float = 26f,
    val colorHex: Long = 0xFFFFFFFF,
    val hasBackground: Boolean = true,
    val hasOutline: Boolean = true,
    val hasShadow: Boolean = true,
    val positionX: Float = 0.5f,
    val positionY: Float = 0.22f,
    val animation: TextAnimation = TextAnimation.FADE_IN
)

data class SubtitleItem(
    val id: String = UUID.randomUUID().toString(),
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val language: String = "English"
)

data class ExportSettings(
    val resolution: ExportResolution = ExportResolution.FHD_1080,
    val codec: VideoCodec = VideoCodec.H264,
    val fps: Int = 30,
    val bitrateMbps: Int = 10,
    val burnInCaptions: Boolean = true
)

data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Project",
    val version: Int = 1,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.PORTRAIT_9_16,
    val fps: Int = 30,
    val clips: List<MediaClip> = emptyList(),
    val audioTracks: List<AudioTrackClip> = emptyList(),
    val textOverlays: List<TextOverlay> = emptyList(),
    val subtitles: List<SubtitleItem> = emptyList(),
    val captionStyle: CaptionStyle = CaptionStyle.CLEAN_DARK,
    val effects: VideoEffects = VideoEffects(),
    val exportSettings: ExportSettings = ExportSettings(),
    val status: String = "Draft",
    val thumbnailDrawable: String = "img_template_cinema",
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val totalDurationMs: Long
        get() = clips.sumOf { it.effectiveDurationMs }.coerceAtLeast(
            (textOverlays.maxOfOrNull { it.startMs + it.durationMs } ?: 0L)
        ).coerceAtLeast(3000L)
}

data class EditDecisionAction(
    val category: String,
    val description: String,
    val targetTimeMs: Long = 0L,
    val filterPreset: FilterPreset? = null,
    val transition: TransitionType? = null,
    val overlayText: String? = null,
    val targetAspectRatio: AspectRatioPreset? = null
)

data class EditDecisionList(
    val summary: String,
    val isPlaceholder: Boolean = true,
    val actions: List<EditDecisionAction> = emptyList()
)

data class StoryboardScene(
    val sceneNumber: Int,
    val durationSec: Int,
    val visualPrompt: String,
    val cameraDirection: String,
    val narrationLine: String
)

data class BackgroundJob(
    val id: String = UUID.randomUUID().toString(),
    val type: JobType,
    val title: String,
    val detail: String,
    val status: JobStatus,
    val progressPercent: Int = 0,
    val outputRef: String? = null,
    val errorMessage: String? = null,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class ExportRecord(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val projectTitle: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val resolutionLabel: String,
    val codecLabel: String,
    val fps: Int,
    val durationMs: Long,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class TemplateItem(
    val id: String,
    val title: String,
    val category: String,
    val aspectRatio: AspectRatioPreset,
    val durationSec: Int,
    val filterPreset: FilterPreset,
    val drawableName: String,
    val isProBadge: Boolean = false,
    val tagline: String,
    val starterOverlay: String
)

data class StudioSettings(
    val userName: String = "Local Creator",
    val planTier: String = "FREE",
    val creditsRemaining: Int = 120,
    val onboardingCompleted: Boolean = false,
    val liteEditingMode: Boolean = false,
    val autosaveEnabled: Boolean = true,
    val defaultResolution: ExportResolution = ExportResolution.FHD_1080,
    val defaultCodec: VideoCodec = VideoCodec.H264,
    val defaultFps: Int = 30
)

data class ProviderCapability(
    val title: String,
    val subtitle: String,
    val isAvailableLocally: Boolean,
    val statusLabel: String
)

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data class Rendering(val projectTitle: String, val progressPercent: Int, val stageLabel: String) : ExportUiState
    data class Completed(val record: ExportRecord) : ExportUiState
    data class Failed(val message: String) : ExportUiState
    data object Cancelled : ExportUiState
}
