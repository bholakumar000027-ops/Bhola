package com.example.data.repository

import com.example.data.model.AspectRatioPreset
import com.example.data.model.CameraMovement
import com.example.data.model.EditDecisionAction
import com.example.data.model.EditDecisionList
import com.example.data.model.FilterPreset
import com.example.data.model.ProviderCapability
import com.example.data.model.StoryboardScene
import com.example.data.model.SubtitleItem
import com.example.data.model.TransitionType
import com.example.data.model.VideoProject
import com.example.data.model.VideoStyle
import kotlinx.coroutines.delay

sealed interface VideoGenerationResult {
    data class ProviderUnavailable(
        val message: String,
        val storyboardPreview: List<StoryboardScene>,
        val estimatedCredits: Int
    ) : VideoGenerationResult
}

interface AiRepository {
    val isLiveAiConnected: Boolean
    val isVideoProviderConnected: Boolean

    suspend fun enhancePrompt(rawPrompt: String, style: VideoStyle): String
    suspend fun generateStoryboard(prompt: String, style: VideoStyle, durationSec: Int): List<StoryboardScene>
    suspend fun requestTextToVideo(
        prompt: String,
        style: VideoStyle,
        aspectRatio: AspectRatioPreset,
        durationSec: Int,
        resolutionLabel: String,
        resultCount: Int
    ): VideoGenerationResult

    suspend fun requestImageToVideo(
        imageName: String,
        motionPrompt: String,
        movement: CameraMovement,
        style: VideoStyle,
        durationSec: Int
    ): VideoGenerationResult

    suspend fun generateAutoEditPlan(instruction: String, project: VideoProject): EditDecisionList
    suspend fun draftSubtitles(project: VideoProject, language: String): List<SubtitleItem>
    suspend fun generateVoiceoverScript(topic: String, language: String): String
    suspend fun generateSocialPack(topic: String, platform: String): Triple<String, String, List<String>>
    fun getProviderCapabilities(): List<ProviderCapability>
}

/**
 * Placeholder implementation used when Firebase AI Logic / live Gemini backend is not enabled.
 * Always clearly labels sample outputs and never simulates a fake video render or live API call.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiConnected: Boolean = false
    override val isVideoProviderConnected: Boolean = false

    override suspend fun enhancePrompt(rawPrompt: String, style: VideoStyle): String {
        delay(350)
        val base = rawPrompt.trim().ifEmpty { "A lone traveler walking through misty neon streets at dusk" }
        return "[Sample Preview] $base — ${style.label.lowercase()} 35mm anamorphic framing, volumetric rim light, " +
            "deliberate dolly-in camera motion, crisp depth of field, rich shadow detail, subtle film grain, cohesive color grade."
    }

    override suspend fun generateStoryboard(
        prompt: String,
        style: VideoStyle,
        durationSec: Int
    ): List<StoryboardScene> {
        delay(300)
        val subject = prompt.trim().ifEmpty { "Featured visual concept" }
        val slice = (durationSec / 3).coerceAtLeast(3)
        return listOf(
            StoryboardScene(
                sceneNumber = 1,
                durationSec = slice,
                visualPrompt = "[Sample] Opening wide establishing shot of $subject in ${style.label.lowercase()} lighting.",
                cameraDirection = "Slow push-in, low angle",
                narrationLine = "Every great story begins with a single spark."
            ),
            StoryboardScene(
                sceneNumber = 2,
                durationSec = slice,
                visualPrompt = "[Sample] Dynamic medium motion beat highlighting key textures and atmospheric contrast.",
                cameraDirection = "Smooth lateral tracking pan",
                narrationLine = "Shape every frame with rhythm, light, and intention."
            ),
            StoryboardScene(
                sceneNumber = 3,
                durationSec = (durationSec - slice * 2).coerceAtLeast(3),
                visualPrompt = "[Sample] Hero close-up reveal transitioning to a clean dark end card for title overlay.",
                cameraDirection = "Measured zoom-out to center frame",
                narrationLine = "Bring your vision to life."
            )
        )
    }

    override suspend fun requestTextToVideo(
        prompt: String,
        style: VideoStyle,
        aspectRatio: AspectRatioPreset,
        durationSec: Int,
        resolutionLabel: String,
        resultCount: Int
    ): VideoGenerationResult {
        delay(400)
        val estimatedCredits = (durationSec * 2 + if (resolutionLabel.contains("1080")) 10 else 4) * resultCount
        val scenes = generateStoryboard(prompt, style, durationSec)
        return VideoGenerationResult.ProviderUnavailable(
            message = "No live video generation provider (e.g., Google Veo) or Firebase backend is configured. " +
                "Generated a sample $durationSec-second ${aspectRatio.label} storyboard preview instead—save it as a timeline project to edit and export real MP4 video on-device.",
            storyboardPreview = scenes,
            estimatedCredits = estimatedCredits
        )
    }

    override suspend fun requestImageToVideo(
        imageName: String,
        motionPrompt: String,
        movement: CameraMovement,
        style: VideoStyle,
        durationSec: Int
    ): VideoGenerationResult {
        delay(400)
        val scenes = listOf(
            StoryboardScene(
                sceneNumber = 1,
                durationSec = durationSec,
                visualPrompt = "[Sample] Animate \"$imageName\" using ${movement.label} (${style.label}): ${motionPrompt.ifBlank { "subtle atmospheric motion" }}",
                cameraDirection = movement.label,
                narrationLine = "Tip: Add this still directly to your timeline with Ken Burns motion to export a real MP4 right now."
            )
        )
        return VideoGenerationResult.ProviderUnavailable(
            message = "Cloud image-to-video generation requires a configured video provider. " +
                "You can still import this image into the Timeline Editor with Ken Burns pan/zoom and export a real MP4 via Media3.",
            storyboardPreview = scenes,
            estimatedCredits = durationSec * 3
        )
    }

    override suspend fun generateAutoEditPlan(instruction: String, project: VideoProject): EditDecisionList {
        delay(350)
        val lower = instruction.lowercase()
        val actions = mutableListOf<EditDecisionAction>()

        when {
            "reel" in lower || "short" in lower || "vertical" in lower || "tiktok" in lower -> {
                actions.add(
                    EditDecisionAction(
                        category = "Canvas",
                        description = "Switch aspect ratio to 9:16 vertical for Reels & Shorts",
                        targetAspectRatio = AspectRatioPreset.PORTRAIT_9_16
                    )
                )
                actions.add(
                    EditDecisionAction(
                        category = "Filter",
                        description = "Apply Vivid Pop grade for higher mobile scroll-stop contrast",
                        filterPreset = FilterPreset.VIVID_POP
                    )
                )
            }
            "fashion" in lower -> {
                actions.add(
                    EditDecisionAction(
                        category = "Filter",
                        description = "Apply Neon Cyber color grade with subtle glow",
                        filterPreset = FilterPreset.NEON_CYBER
                    )
                )
            }
            "travel" in lower || "montage" in lower -> {
                actions.add(
                    EditDecisionAction(
                        category = "Filter",
                        description = "Apply Golden Hour warmth and crisp contrast",
                        filterPreset = FilterPreset.GOLDEN_HOUR
                    )
                )
            }
            "noir" in lower || "b&w" in lower || "black" in lower -> {
                actions.add(
                    EditDecisionAction(
                        category = "Filter",
                        description = "Apply Noir Mono high-contrast grade",
                        filterPreset = FilterPreset.NOIR_MONO
                    )
                )
            }
            else -> {
                actions.add(
                    EditDecisionAction(
                        category = "Filter",
                        description = "Apply Cinematic color grade and soft vignette",
                        filterPreset = FilterPreset.CINEMATIC
                    )
                )
            }
        }

        actions.add(
            EditDecisionAction(
                category = "Transitions",
                description = "Apply smooth Dissolve transitions between timeline clips",
                transition = if ("fast" in lower || "gaming" in lower) TransitionType.ZOOM else TransitionType.DISSOLVE
            )
        )

        if ("intro" in lower || "title" in lower || "hook" in lower || "reel" in lower || "outro" in lower) {
            actions.add(
                EditDecisionAction(
                    category = "Text Overlay",
                    description = "Insert punchy opening title overlay at 00:00",
                    targetTimeMs = 0L,
                    overlayText = project.title.ifBlank { "WATCH THIS" }.uppercase()
                )
            )
        }

        if ("outro" in lower) {
            actions.add(
                EditDecisionAction(
                    category = "Text Overlay",
                    description = "Insert closing call-to-action overlay near end",
                    targetTimeMs = (project.totalDurationMs - 2500L).coerceAtLeast(0L),
                    overlayText = "FOLLOW FOR MORE"
                )
            )
        }

        return EditDecisionList(
            summary = "[Sample Edit Plan] Structured ${actions.size}-step timeline edit for \"$instruction\". Enable Firebase AI Logic for live Gemini edit planning.",
            isPlaceholder = true,
            actions = actions
        )
    }

    override suspend fun draftSubtitles(project: VideoProject, language: String): List<SubtitleItem> {
        delay(300)
        val total = project.totalDurationMs.coerceAtLeast(6000L)
        val step = (total / 3L).coerceAtLeast(1800L)
        val lines = when (language) {
            "Hindi" -> listOf(
                "[नमूना] हर एक फ्रेम को खास बनाइए।",
                "[नमूना] लाइट, रिदम और स्टोरी का सही संतुलन।",
                "[नमूना] अपना वीडियो तुरंत एक्सपोर्ट करें।"
            )
            "Hinglish" -> listOf(
                "[Sample] Har frame ko cinematic vibe do.",
                "[Sample] Smooth transitions aur crisp pacing set karo.",
                "[Sample] Ready? Direct MP4 export maaro!"
            )
            else -> listOf(
                "[Sample] Capture attention in the very first frame.",
                "[Sample] Balance color, motion, and pacing across cuts.",
                "[Sample] Export your story cleanly in Full HD."
            )
        }
        return lines.mapIndexed { idx, line ->
            val start = idx * step
            val end = ((idx + 1) * step).coerceAtMost(total)
            SubtitleItem(startMs = start, endMs = end.coerceAtLeast(start + 1000L), text = line, language = language)
        }
    }

    override suspend fun generateVoiceoverScript(topic: String, language: String): String {
        delay(300)
        val clean = topic.trim().ifEmpty { "creative filmmaking" }
        return when (language) {
            "Hindi" -> "[नमूना स्क्रिप्ट] $clean की दुनिया में आपका स्वागत है। हर शॉट के पीछे एक कहानी होती है। सही लाइट, संगीत और एडिटिंग के साथ अपने आइडिया को एक शानदार वीडियो में बदलें।"
            "Hinglish" -> "[Sample Script] Welcome to $clean! Har shot ke peeche ek story hoti hai. Clean cuts, crisp captions aur smooth color grade ke saath apne idea ko life do."
            else -> "[Sample Script] Welcome to $clean. Great videos aren't built by accident — they're crafted beat by beat. Trim tight, grade with purpose, and bring your ideas to life."
        }
    }

    override suspend fun generateSocialPack(topic: String, platform: String): Triple<String, String, List<String>> {
        delay(250)
        val clean = topic.trim().ifEmpty { "Next-Gen Video Edit" }
        val hook = "[Sample Hook] Stop scrolling — see how $clean transforms in 15 seconds."
        val title = "[Sample] $clean | $platform Cut"
        val tags = listOf("#AIVideoEditor", "#ReelsCreator", "#VideoEditing", "#CinematicCut", "#ContentCreator", "#Shorts")
        return Triple(hook, title, tags)
    }

    override fun getProviderCapabilities(): List<ProviderCapability> = listOf(
        ProviderCapability(
            title = "Color Grading & Enhancement",
            subtitle = "Real on-device Media3 RGB, Contrast, Saturation & Cinematic presets",
            isAvailableLocally = true,
            statusLabel = "On-Device Ready"
        ),
        ProviderCapability(
            title = "Multi-Track Timeline & MP4 Export",
            subtitle = "Native Media3 Transformer H.264 / H.265 export + Gallery save",
            isAvailableLocally = true,
            statusLabel = "On-Device Ready"
        ),
        ProviderCapability(
            title = "On-Device Speech Voiceover (TTS)",
            subtitle = "Android TextToSpeech synthesis to real .WAV timeline tracks",
            isAvailableLocally = true,
            statusLabel = "On-Device Ready"
        ),
        ProviderCapability(
            title = "SRT Caption Authoring & Export",
            subtitle = "Manual timestamped captions + live preview + .SRT export",
            isAvailableLocally = true,
            statusLabel = "On-Device Ready"
        ),
        ProviderCapability(
            title = "AI Video Background Removal",
            subtitle = "Requires configured cloud segmentation provider (e.g., Cloud Run worker)",
            isAvailableLocally = false,
            statusLabel = "Provider Required"
        ),
        ProviderCapability(
            title = "AI Background Replacement",
            subtitle = "Requires configured matting / compositing cloud service",
            isAvailableLocally = false,
            statusLabel = "Provider Required"
        ),
        ProviderCapability(
            title = "AI Noise Reduction & Stabilization",
            subtitle = "Requires dedicated cloud enhancement pipeline",
            isAvailableLocally = false,
            statusLabel = "Provider Required"
        ),
        ProviderCapability(
            title = "AI 4K Resolution Upscaling",
            subtitle = "Requires external super-resolution GPU endpoint",
            isAvailableLocally = false,
            statusLabel = "Provider Required"
        ),
        ProviderCapability(
            title = "Gemini & Veo Cloud Generation",
            subtitle = "Requires enabling Firebase AI Logic & configured video provider",
            isAvailableLocally = false,
            statusLabel = "Firebase Required"
        )
    )
}
