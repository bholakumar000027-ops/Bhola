package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AspectRatioPreset
import com.example.data.model.CameraMovement
import com.example.data.model.ProviderCapability
import com.example.data.model.StoryboardScene
import com.example.data.model.TransitionType
import com.example.data.model.VideoStyle
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.GradientActionButton
import com.example.ui.components.ProviderStatusChip
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioBadge
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class AiStudioTab(val label: String) {
    TEXT_TO_VIDEO("Text to Video"),
    IMAGE_TO_VIDEO("Image to Video"),
    REELS("Reels Maker"),
    SLIDESHOW("Slideshow"),
    VOICEOVER("Voiceover"),
    ENHANCE("BG & Enhance")
}

@Composable
fun AiStudioScreen(
    initialTab: AiStudioTab,
    aiLoading: Boolean,
    enhancedPrompt: String?,
    storyboardPreview: List<StoryboardScene>,
    aiStatusMessage: String?,
    voiceoverScript: String,
    socialHook: Triple<String, String, List<String>>?,
    ttsReady: Boolean,
    isSpeaking: Boolean,
    providerCapabilities: List<ProviderCapability>,
    onEnhancePrompt: (String, VideoStyle) -> Unit,
    onSubmitTextToVideo: (String, VideoStyle, AspectRatioPreset, Int, String, Int) -> Unit,
    onSubmitImageToVideo: (String, String, CameraMovement, VideoStyle, Int) -> Unit,
    onSaveStoryboardToEditor: (String, AspectRatioPreset) -> Unit,
    onCreateSlideshowProject: (String, List<Uri>, Int, TransitionType, Boolean, AspectRatioPreset, Uri?) -> Unit,
    onGenerateSocialPack: (String, String) -> Unit,
    onGenerateVoiceoverScript: (String, String) -> Unit,
    onVoiceoverScriptChange: (String) -> Unit,
    onPreviewVoice: (String, String, Float, Float) -> Unit,
    onStopVoice: () -> Unit,
    onSynthesizeVoiceToProject: (String, String, Float, Float) -> Unit
) {
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("AI Creation Studio", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("Generate concepts, slideshows, Reels & real TTS voiceovers", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiStudioTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    FilterChip(
                        selected = selected,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandViolet.copy(alpha = 0.28f),
                            selectedLabelColor = TextPrimary,
                            labelColor = TextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = StudioBorder,
                            selectedBorderColor = BrandViolet
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        item {
            when (activeTab) {
                AiStudioTab.TEXT_TO_VIDEO -> TextToVideoSection(
                    aiLoading = aiLoading,
                    enhancedPrompt = enhancedPrompt,
                    storyboard = storyboardPreview,
                    statusMessage = aiStatusMessage,
                    onEnhance = onEnhancePrompt,
                    onGenerate = onSubmitTextToVideo,
                    onSaveToEditor = onSaveStoryboardToEditor
                )
                AiStudioTab.IMAGE_TO_VIDEO -> ImageToVideoSection(
                    aiLoading = aiLoading,
                    statusMessage = aiStatusMessage,
                    onGenerate = onSubmitImageToVideo,
                    onOpenInSlideshow = { uri ->
                        onCreateSlideshowProject(
                            "Animated Photo Clip",
                            listOf(uri),
                            5,
                            TransitionType.FADE,
                            true,
                            AspectRatioPreset.PORTRAIT_9_16,
                            null
                        )
                    }
                )
                AiStudioTab.REELS -> ReelsMakerSection(
                    aiLoading = aiLoading,
                    socialHook = socialHook,
                    onGeneratePack = onGenerateSocialPack,
                    onLaunchReel = { title, ratio, uris, music ->
                        onCreateSlideshowProject(title, uris, 3, TransitionType.ZOOM, true, ratio, music)
                    }
                )
                AiStudioTab.SLIDESHOW -> SlideshowSection(
                    onBuildSlideshow = onCreateSlideshowProject
                )
                AiStudioTab.VOICEOVER -> VoiceoverSection(
                    script = voiceoverScript,
                    aiLoading = aiLoading,
                    ttsReady = ttsReady,
                    isSpeaking = isSpeaking,
                    onScriptChange = onVoiceoverScriptChange,
                    onGenerateScript = onGenerateVoiceoverScript,
                    onPreview = onPreviewVoice,
                    onStop = onStopVoice,
                    onSynthesizeToTimeline = onSynthesizeVoiceToProject
                )
                AiStudioTab.ENHANCE -> EnhanceCapabilitiesSection(providerCapabilities)
            }
        }
    }
}

@Composable
private fun TextToVideoSection(
    aiLoading: Boolean,
    enhancedPrompt: String?,
    storyboard: List<StoryboardScene>,
    statusMessage: String?,
    onEnhance: (String, VideoStyle) -> Unit,
    onGenerate: (String, VideoStyle, AspectRatioPreset, Int, String, Int) -> Unit,
    onSaveToEditor: (String, AspectRatioPreset) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var style by remember { mutableStateOf(VideoStyle.CINEMATIC) }
    var ratio by remember { mutableStateOf(AspectRatioPreset.PORTRAIT_9_16) }
    var durationSec by remember { mutableIntStateOf(12) }
    var resolution by remember { mutableStateOf("1080p") }
    var resultsCount by remember { mutableIntStateOf(1) }

    val estCredits = (durationSec * 2 + if (resolution == "1080p") 10 else 4) * resultsCount

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AiNoticeBanner("No video provider (Veo) or Firebase AI Logic is configured. Prompt enhancement & generation produce clearly labeled sample storyboards you can edit & export on-device.")

        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Describe your video scene") },
            placeholder = { Text("e.g., Neon-lit futuristic rain street at midnight, slow dolly-in...") },
            minLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("t2v_prompt_input")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { onEnhance(prompt, style) },
                enabled = !aiLoading,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Enhance")
            }
            StudioBadge(text = "EST. $estCredits CR", tint = BrandMagenta)
        }

        enhancedPrompt?.let { enhanced ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StudioCardElevated,
                border = BorderStroke(1.dp, BrandCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Enhanced Prompt (Sample Preview)", style = MaterialTheme.typography.labelSmall, color = BrandCyan)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(enhanced, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(onClick = { prompt = enhanced }, modifier = Modifier.height(40.dp)) {
                        Text("Use Prompt")
                    }
                }
            }
        }

        Text("Video Style", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VideoStyle.entries.forEach { st ->
                FilterChip(
                    selected = style == st,
                    onClick = { style = st },
                    label = { Text(st.label) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }

        Text("Aspect Ratio & Output", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(AspectRatioPreset.PORTRAIT_9_16, AspectRatioPreset.LANDSCAPE_16_9, AspectRatioPreset.SQUARE_1_1).forEach { r ->
                FilterChip(
                    selected = ratio == r,
                    onClick = { ratio = r },
                    label = { Text(r.label) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("720p", "1080p").forEach { res ->
                FilterChip(selected = resolution == res, onClick = { resolution = res }, label = { Text(res) }, modifier = Modifier.height(44.dp))
            }
            listOf(6, 12, 18).forEach { d ->
                FilterChip(selected = durationSec == d, onClick = { durationSec = d }, label = { Text("${d}s") }, modifier = Modifier.height(44.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Results:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            listOf(1, 2, 4).forEach { n ->
                FilterChip(selected = resultsCount == n, onClick = { resultsCount = n }, label = { Text("$n") }, modifier = Modifier.height(44.dp))
            }
        }

        GradientActionButton(
            text = if (aiLoading) "Checking Provider…" else "Generate Storyboard / Check Provider",
            icon = Icons.Rounded.AutoAwesome,
            enabled = !aiLoading,
            gradient = BrandAccentGradient,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("t2v_generate_btn"),
            onClick = { onGenerate(prompt, style, ratio, durationSec, resolution, resultsCount) }
        )

        statusMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StatusWarning.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, StatusWarning.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
        }

        if (storyboard.isNotEmpty()) {
            storyboard.forEach { scene ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StudioBadge(text = "SCENE ${scene.sceneNumber}", tint = BrandCyan)
                            StudioBadge(text = "${scene.durationSec}s", tint = BrandViolet)
                        }
                        Text(scene.visualPrompt, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text("Camera: ${scene.cameraDirection}", style = MaterialTheme.typography.labelMedium, color = BrandMagenta)
                        Text("Narration: \"${scene.narrationLine}\"", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
            Button(
                onClick = { onSaveToEditor(prompt.take(28).ifBlank { "AI Storyboard" }, ratio) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.MovieCreation, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Build Editable Timeline Project")
            }
        }
    }
}

@Composable
private fun ImageToVideoSection(
    aiLoading: Boolean,
    statusMessage: String?,
    onGenerate: (String, String, CameraMovement, VideoStyle, Int) -> Unit,
    onOpenInSlideshow: (Uri) -> Unit
) {
    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var prompt by remember { mutableStateOf("") }
    var movement by remember { mutableStateOf(CameraMovement.CINEMATIC_MOTION) }
    var style by remember { mutableStateOf(VideoStyle.CINEMATIC) }
    var durationSec by remember { mutableIntStateOf(6) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        pickedUri = uri
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AiNoticeBanner("Cloud AI image-to-video requires a configured video provider. You can also send your chosen image straight to the timeline with smooth Ken Burns motion to export a real MP4.")
        Surface(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            shape = RoundedCornerShape(18.dp),
            color = StudioCard,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (pickedUri != null) {
                    StudioAsyncImage(
                        model = pickedUri,
                        fallbackDrawable = R.drawable.img_template_cinema,
                        contentDescription = "Selected source frame",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, tint = BrandCyan, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tap to Pick Source Image", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Zero-permission Android Photo Picker", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                }
            }
        }
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Describe camera & subject movement") },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Camera Movement", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CameraMovement.entries.forEach { m ->
                FilterChip(selected = movement == m, onClick = { movement = m }, label = { Text(m.label) }, modifier = Modifier.height(44.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(4, 6, 10).forEach { d ->
                FilterChip(selected = durationSec == d, onClick = { durationSec = d }, label = { Text("${d}s") }, modifier = Modifier.height(44.dp))
            }
        }
        GradientActionButton(
            text = if (aiLoading) "Checking Provider…" else "Request AI Animation",
            icon = Icons.Rounded.AutoAwesome,
            enabled = !aiLoading,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onGenerate(pickedUri?.lastPathSegment ?: "Source Frame", prompt, movement, style, durationSec) }
        )
        pickedUri?.let { uri ->
            OutlinedButton(
                onClick = { onOpenInSlideshow(uri) },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Animate On-Device with Ken Burns & Export MP4")
            }
        }
        statusMessage?.let {
            Surface(shape = RoundedCornerShape(12.dp), color = StudioCardElevated, border = BorderStroke(1.dp, StatusWarning)) {
                Text(it, modifier = Modifier.padding(12.dp), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ReelsMakerSection(
    aiLoading: Boolean,
    socialHook: Triple<String, String, List<String>>?,
    onGeneratePack: (String, String) -> Unit,
    onLaunchReel: (String, AspectRatioPreset, List<Uri>, Uri?) -> Unit
) {
    var platform by remember { mutableStateOf("Instagram Reels") }
    var ratio by remember { mutableStateOf(AspectRatioPreset.PORTRAIT_9_16) }
    var topic by remember { mutableStateOf("") }
    var mediaUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var musicUri by remember { mutableStateOf<Uri?>(null) }

    val multiPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        if (uris.isNotEmpty()) mediaUris = uris
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        musicUri = uri
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AiNoticeBanner("Hook, title, and hashtag suggestions are labeled sample previews until Firebase AI Logic is enabled.")
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Instagram Reels", "YouTube Shorts", "TikTok").forEach { p ->
                FilterChip(
                    selected = platform == p,
                    onClick = { platform = p },
                    label = { Text(p) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(AspectRatioPreset.PORTRAIT_9_16, AspectRatioPreset.SQUARE_1_1, AspectRatioPreset.LANDSCAPE_16_9).forEach { r ->
                FilterChip(selected = ratio == r, onClick = { ratio = r }, label = { Text(r.label) }, modifier = Modifier.height(44.dp))
            }
        }
        OutlinedTextField(
            value = topic,
            onValueChange = { topic = it },
            label = { Text("Reel topic / hook idea") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Photos (${mediaUris.size})")
            }
            OutlinedButton(
                onClick = { audioPicker.launch(arrayOf("audio/*")) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.MusicNote, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (musicUri != null) "Music Added" else "Add Music")
            }
        }
        OutlinedButton(
            onClick = { onGeneratePack(topic, platform) },
            enabled = !aiLoading,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Generate Hook, Title & Hashtags")
        }
        socialHook?.let { (hook, title, tags) ->
            Surface(shape = RoundedCornerShape(14.dp), color = StudioCard, border = BorderStroke(1.dp, StudioBorder)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = BrandCyan)
                    Text(hook, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text(tags.joinToString(" "), style = MaterialTheme.typography.labelMedium, color = BrandMagenta)
                }
            }
        }
        GradientActionButton(
            text = "Create $platform Timeline",
            icon = Icons.Rounded.MovieCreation,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onLaunchReel(topic.ifBlank { "$platform Cut" }, ratio, mediaUris, musicUri) }
        )
    }
}

@Composable
private fun SlideshowSection(
    onBuildSlideshow: (String, List<Uri>, Int, TransitionType, Boolean, AspectRatioPreset, Uri?) -> Unit
) {
    var title by remember { mutableStateOf("Photo Montage") }
    var images by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var durationSec by remember { mutableFloatStateOf(3f) }
    var transition by remember { mutableStateOf(TransitionType.DISSOLVE) }
    var kenBurns by remember { mutableStateOf(true) }
    var ratio by remember { mutableStateOf(AspectRatioPreset.PORTRAIT_9_16) }
    var musicUri by remember { mutableStateOf<Uri?>(null) }

    val multiPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(15)) { uris ->
        if (uris.isNotEmpty()) images = images + uris
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        musicUri = uri
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Slideshow title") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Add Photos (${images.size})") }
            OutlinedButton(onClick = { audioPicker.launch(arrayOf("audio/*")) }, modifier = Modifier.weight(1f).height(48.dp)) {
                Text(if (musicUri != null) "Music Set" else "Pick Music")
            }
        }
        images.forEachIndexed { idx, uri ->
            Surface(shape = RoundedCornerShape(12.dp), color = StudioCard, border = BorderStroke(1.dp, StudioBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StudioAsyncImage(uri, R.drawable.img_template_travel, "Slide ${idx + 1}", Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Slide ${idx + 1}", modifier = Modifier.weight(1f), color = TextPrimary)
                    IconButton(enabled = idx > 0, onClick = {
                        val copy = images.toMutableList()
                        val item = copy.removeAt(idx)
                        copy.add(idx - 1, item)
                        images = copy
                    }) { Icon(Icons.Rounded.ArrowUpward, "Move up", tint = TextSecondary) }
                    IconButton(enabled = idx < images.lastIndex, onClick = {
                        val copy = images.toMutableList()
                        val item = copy.removeAt(idx)
                        copy.add(idx + 1, item)
                        images = copy
                    }) { Icon(Icons.Rounded.ArrowDownward, "Move down", tint = TextSecondary) }
                    IconButton(onClick = { images = images.filterIndexed { i, _ -> i != idx } }) {
                        Icon(Icons.Rounded.Delete, "Remove slide", tint = StatusError)
                    }
                }
            }
        }
        Text("Duration per Photo: ${durationSec.toInt()}s", color = TextSecondary)
        Slider(value = durationSec, onValueChange = { durationSec = it }, valueRange = 2f..8f, colors = SliderDefaults.colors(thumbColor = BrandCyan, activeTrackColor = BrandCyan))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TransitionType.entries.forEach { t ->
                FilterChip(selected = transition == t, onClick = { transition = t }, label = { Text(t.label) }, modifier = Modifier.height(44.dp))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Ken Burns Pan & Zoom", color = TextPrimary)
            Switch(checked = kenBurns, onCheckedChange = { kenBurns = it })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(AspectRatioPreset.PORTRAIT_9_16, AspectRatioPreset.LANDSCAPE_16_9, AspectRatioPreset.SQUARE_1_1).forEach { r ->
                FilterChip(selected = ratio == r, onClick = { ratio = r }, label = { Text(r.label) }, modifier = Modifier.height(44.dp))
            }
        }
        GradientActionButton(
            text = "Build Slideshow & Open Editor",
            icon = Icons.Rounded.MovieCreation,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onBuildSlideshow(title, images, durationSec.toInt(), transition, kenBurns, ratio, musicUri) }
        )
    }
}

@Composable
private fun VoiceoverSection(
    script: String,
    aiLoading: Boolean,
    ttsReady: Boolean,
    isSpeaking: Boolean,
    onScriptChange: (String) -> Unit,
    onGenerateScript: (String, String) -> Unit,
    onPreview: (String, String, Float, Float) -> Unit,
    onStop: () -> Unit,
    onSynthesizeToTimeline: (String, String, Float, Float) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("English") }
    var speed by remember { mutableFloatStateOf(1.0f) }
    var pitch by remember { mutableFloatStateOf(1.0f) }

    val langTag = if (language == "Hindi") "hi-IN" else "en-US"

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AiNoticeBanner("Voice synthesis uses your device's real Android TextToSpeech engine to create real .WAV timeline tracks. All AI narration is clearly marked as synthetic voice.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            StudioBadge(text = if (ttsReady) "TTS READY" else "TTS INIT…", tint = if (ttsReady) BrandCyan else StatusWarning)
            StudioBadge(text = "SYNTHETIC AI VOICE", tint = BrandMagenta)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("English", "Hindi", "Hinglish").forEach { lang ->
                FilterChip(selected = language == lang, onClick = { language = lang }, label = { Text(lang) }, modifier = Modifier.height(44.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Topic for sample script") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { onGenerateScript(topic, language) },
                enabled = !aiLoading,
                modifier = Modifier.height(48.dp)
            ) { Text("Draft") }
        }
        OutlinedTextField(
            value = script,
            onValueChange = onScriptChange,
            label = { Text("Narration script") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Speaking Speed: ${String.format("%.2fx", speed)}", color = TextSecondary)
        Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.6f..1.6f)
        Text("Voice Pitch: ${String.format("%.2f", pitch)}", color = TextSecondary)
        Slider(value = pitch, onValueChange = { pitch = it }, valueRange = 0.7f..1.4f)

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { if (isSpeaking) onStop() else onPreview(script, langTag, speed, pitch) },
                enabled = ttsReady && script.isNotBlank(),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isSpeaking) "Stop" else "Preview")
            }
            GradientActionButton(
                text = "Save WAV & Add",
                icon = Icons.Rounded.GraphicEq,
                enabled = ttsReady && script.isNotBlank(),
                modifier = Modifier.weight(1f),
                onClick = { onSynthesizeToTimeline(script, langTag, speed, pitch) }
            )
        }
    }
}

@Composable
private fun EnhanceCapabilitiesSection(capabilities: List<ProviderCapability>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AiNoticeBanner("Only tools backed by an available on-device engine or configured cloud provider are marked Ready.")
        capabilities.forEach { cap ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(cap.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        ProviderStatusChip(isLocal = cap.isAvailableLocally, label = cap.statusLabel)
                    }
                    Text(cap.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
            }
        }
    }
}
