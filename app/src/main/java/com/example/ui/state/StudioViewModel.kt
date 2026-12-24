package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AspectRatioPreset
import com.example.data.model.AudioTrackClip
import com.example.data.model.BackgroundJob
import com.example.data.model.CameraMovement
import com.example.data.model.CaptionStyle
import com.example.data.model.ClipType
import com.example.data.model.EditDecisionList
import com.example.data.model.ExportRecord
import com.example.data.model.ExportResolution
import com.example.data.model.ExportSettings
import com.example.data.model.ExportUiState
import com.example.data.model.FilterPreset
import com.example.data.model.JobStatus
import com.example.data.model.JobType
import com.example.data.model.MediaClip
import com.example.data.model.ProviderCapability
import com.example.data.model.StoryboardScene
import com.example.data.model.StudioSettings
import com.example.data.model.SubtitleItem
import com.example.data.model.TemplateItem
import com.example.data.model.TextAnimation
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoCodec
import com.example.data.model.VideoEffects
import com.example.data.model.VideoProject
import com.example.data.model.VideoStyle
import com.example.data.repository.AiRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.data.repository.ProjectRepository
import com.example.data.repository.VideoGenerationResult
import com.example.media.MediaExportEngine
import com.example.media.VoiceoverEngine
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val projectRepository = ProjectRepository(application, db.studioDao())
    val aiRepository: AiRepository = PlaceholderAiRepository()
    val exportEngine = MediaExportEngine(application)
    val voiceoverEngine = VoiceoverEngine(application)

    val projects: StateFlow<List<VideoProject>> = projectRepository.projects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val jobs: StateFlow<List<BackgroundJob>> = projectRepository.jobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val exports: StateFlow<List<ExportRecord>> = projectRepository.exports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val settings: StateFlow<StudioSettings> = projectRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StudioSettings())

    val templates: List<TemplateItem> = projectRepository.starterTemplates
    val providerCapabilities: List<ProviderCapability> = aiRepository.getProviderCapabilities()

    private val _storageBytes = MutableStateFlow(0L)
    val storageBytes: StateFlow<Long> = _storageBytes.asStateFlow()

    private val _activeProject = MutableStateFlow<VideoProject?>(null)
    val activeProject: StateFlow<VideoProject?> = _activeProject.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val undoStack = mutableListOf<VideoProject>()
    private val redoStack = mutableListOf<VideoProject>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _timelineZoom = MutableStateFlow(1f)
    val timelineZoom: StateFlow<Float> = _timelineZoom.asStateFlow()

    private val _snapEnabled = MutableStateFlow(true)
    val snapEnabled: StateFlow<Boolean> = _snapEnabled.asStateFlow()

    private val _exportState = MutableStateFlow<ExportUiState>(ExportUiState.Idle)
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    // AI Studio transient state
    private val _enhancedPrompt = MutableStateFlow<String?>(null)
    val enhancedPrompt: StateFlow<String?> = _enhancedPrompt.asStateFlow()

    private val _storyboardPreview = MutableStateFlow<List<StoryboardScene>>(emptyList())
    val storyboardPreview: StateFlow<List<StoryboardScene>> = _storyboardPreview.asStateFlow()

    private val _aiStatusMessage = MutableStateFlow<String?>(null)
    val aiStatusMessage: StateFlow<String?> = _aiStatusMessage.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _autoEditPlan = MutableStateFlow<EditDecisionList?>(null)
    val autoEditPlan: StateFlow<EditDecisionList?> = _autoEditPlan.asStateFlow()

    private val _voiceoverScript = MutableStateFlow("")
    val voiceoverScript: StateFlow<String> = _voiceoverScript.asStateFlow()

    private val _socialHook = MutableStateFlow<Triple<String, String, List<String>>?>(null)
    val socialHook: StateFlow<Triple<String, String, List<String>>?> = _socialHook.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            projectRepository.seedInitialProjectsIfEmpty()
            refreshStorageUsage()
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    fun refreshStorageUsage() {
        viewModelScope.launch {
            _storageBytes.value = projectRepository.computeStorageBytes()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            val freed = projectRepository.clearTempCache()
            refreshStorageUsage()
            emitMessage("Cleared ${freed / 1024} KB of temporary cache.")
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            val current = settings.value
            projectRepository.saveSettings(current.copy(onboardingCompleted = true))
        }
    }

    fun updateSettings(transform: (StudioSettings) -> StudioSettings) {
        viewModelScope.launch {
            val updated = transform(settings.value)
            projectRepository.saveSettings(updated)
            emitMessage("Settings saved.")
        }
    }

    fun openProject(project: VideoProject) {
        undoStack.clear()
        redoStack.clear()
        _canUndo.value = false
        _canRedo.value = false
        _activeProject.value = project
        _selectedClipId.value = project.clips.firstOrNull()?.id
        _playheadMs.value = 0L
        _isPlaying.value = false
        _autoEditPlan.value = null
    }

    fun createNewProject(
        title: String,
        aspectRatio: AspectRatioPreset = AspectRatioPreset.PORTRAIT_9_16,
        fps: Int = settings.value.defaultFps,
        resolution: ExportResolution = settings.value.defaultResolution,
        onReady: (VideoProject) -> Unit = {}
    ) {
        viewModelScope.launch {
            val project = VideoProject(
                title = title.ifBlank { "New Video Project" },
                aspectRatio = aspectRatio,
                fps = fps,
                exportSettings = ExportSettings(
                    resolution = resolution,
                    codec = settings.value.defaultCodec,
                    fps = fps
                ),
                thumbnailDrawable = "img_hero_studio"
            )
            projectRepository.saveProject(project)
            openProject(project)
            onReady(project)
        }
    }

    fun createFromTemplate(template: TemplateItem, onReady: (VideoProject) -> Unit) {
        viewModelScope.launch {
            val project = projectRepository.createProjectFromTemplate(template)
            openProject(project)
            emitMessage("Created project from \"${template.title}\".")
            onReady(project)
        }
    }

    fun createSlideshowProject(
        title: String,
        imageUris: List<Uri>,
        durationPerImageSec: Int,
        transition: TransitionType,
        kenBurns: Boolean,
        aspectRatio: AspectRatioPreset,
        musicUri: Uri?,
        onReady: (VideoProject) -> Unit
    ) {
        viewModelScope.launch {
            val clips = if (imageUris.isNotEmpty()) {
                imageUris.mapIndexed { idx, uri ->
                    MediaClip(
                        name = "Slide ${idx + 1}",
                        uri = uri.toString(),
                        type = ClipType.IMAGE,
                        sourceDurationMs = durationPerImageSec * 1000L,
                        trimEndMs = durationPerImageSec * 1000L,
                        kenBurnsEnabled = kenBurns,
                        transitionAfter = transition
                    )
                }
            } else {
                val u1 = projectRepository.materializeDrawableAsFile("img_template_travel").toString()
                val u2 = projectRepository.materializeDrawableAsFile("img_template_cinema").toString()
                listOf(
                    MediaClip(
                        name = "Slide 1",
                        uri = u1,
                        type = ClipType.IMAGE,
                        sourceDurationMs = durationPerImageSec * 1000L,
                        trimEndMs = durationPerImageSec * 1000L,
                        kenBurnsEnabled = kenBurns,
                        transitionAfter = transition,
                        fallbackDrawableName = "img_template_travel"
                    ),
                    MediaClip(
                        name = "Slide 2",
                        uri = u2,
                        type = ClipType.IMAGE,
                        sourceDurationMs = durationPerImageSec * 1000L,
                        trimEndMs = durationPerImageSec * 1000L,
                        kenBurnsEnabled = kenBurns,
                        transitionAfter = transition,
                        fallbackDrawableName = "img_template_cinema"
                    )
                )
            }
            val audio = musicUri?.let {
                listOf(
                    AudioTrackClip(
                        name = "Slideshow Music",
                        uri = it.toString(),
                        durationMs = clips.sumOf { c -> c.effectiveDurationMs }
                    )
                )
            } ?: emptyList()

            val project = VideoProject(
                title = title.ifBlank { "Photo Slideshow" },
                aspectRatio = aspectRatio,
                clips = clips,
                audioTracks = audio,
                thumbnailDrawable = "img_template_travel"
            )
            projectRepository.saveProject(project)
            openProject(project)
            onReady(project)
        }
    }

    fun renameProject(project: VideoProject, newTitle: String) {
        viewModelScope.launch {
            val renamed = project.copy(title = newTitle.trim().ifBlank { project.title })
            projectRepository.saveProject(renamed)
            if (_activeProject.value?.id == project.id) _activeProject.value = renamed
            emitMessage("Project renamed.")
        }
    }

    fun duplicateProject(project: VideoProject) {
        viewModelScope.launch {
            projectRepository.duplicateProject(project)
            emitMessage("Project duplicated.")
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            projectRepository.deleteProject(projectId)
            if (_activeProject.value?.id == projectId) _activeProject.value = null
            emitMessage("Project deleted.")
        }
    }

    fun mutateActiveProject(recordUndo: Boolean = true, transform: (VideoProject) -> VideoProject) {
        val current = _activeProject.value ?: return
        if (recordUndo) {
            undoStack.add(current)
            if (undoStack.size > 30) undoStack.removeAt(0)
            redoStack.clear()
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = false
        }
        val updated = transform(current).copy(updatedAtMs = System.currentTimeMillis())
        _activeProject.value = updated
        if (settings.value.autosaveEnabled) {
            viewModelScope.launch { projectRepository.saveProject(updated) }
        }
    }

    fun saveActiveProjectExplicitly() {
        val current = _activeProject.value ?: return
        viewModelScope.launch {
            projectRepository.saveProject(current)
            emitMessage("Project saved locally.")
        }
    }

    fun undo() {
        val current = _activeProject.value ?: return
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.add(current)
        _activeProject.value = prev
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        if (settings.value.autosaveEnabled) {
            viewModelScope.launch { projectRepository.saveProject(prev) }
        }
    }

    fun redo() {
        val current = _activeProject.value ?: return
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.add(current)
        _activeProject.value = next
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        if (settings.value.autosaveEnabled) {
            viewModelScope.launch { projectRepository.saveProject(next) }
        }
    }

    fun selectClip(clipId: String?) {
        _selectedClipId.value = clipId
    }

    fun setPlayhead(ms: Long) {
        val maxMs = _activeProject.value?.totalDurationMs ?: 10000L
        _playheadMs.value = ms.coerceIn(0L, maxMs)
    }

    fun setPlaying(playing: Boolean) {
        _isPlaying.value = playing
    }

    fun setTimelineZoom(zoom: Float) {
        _timelineZoom.value = zoom.coerceIn(0.5f, 3f)
    }

    fun toggleSnap() {
        _snapEnabled.value = !_snapEnabled.value
    }

    fun importMediaUri(uri: Uri, type: ClipType, displayName: String? = null) {
        val duration = if (type == ClipType.VIDEO) exportEngine.inspectMediaDurationMs(uri).coerceAtLeast(1000L) else 4000L
        val clip = MediaClip(
            name = displayName ?: if (type == ClipType.VIDEO) "Video Clip" else "Photo Clip",
            uri = uri.toString(),
            type = type,
            sourceDurationMs = duration,
            trimStartMs = 0L,
            trimEndMs = duration,
            kenBurnsEnabled = type == ClipType.IMAGE
        )
        mutateActiveProject { p -> p.copy(clips = p.clips + clip) }
        _selectedClipId.value = clip.id
        emitMessage("Added ${if (type == ClipType.VIDEO) "video" else "photo"} to timeline.")
    }

    fun importAudioUri(uri: Uri, name: String = "Music Track", isVoiceover: Boolean = false, isSynthetic: Boolean = false) {
        val duration = exportEngine.inspectMediaDurationMs(uri).coerceAtLeast(2000L)
        val track = AudioTrackClip(
            name = name,
            uri = uri.toString(),
            startMs = _playheadMs.value,
            durationMs = duration,
            isVoiceover = isVoiceover,
            isSyntheticVoice = isSynthetic
        )
        mutateActiveProject { p -> p.copy(audioTracks = p.audioTracks + track) }
        emitMessage("Added audio track \"$name\".")
    }

    fun splitSelectedClipAtPlayhead() {
        val project = _activeProject.value ?: return
        val selectedId = _selectedClipId.value ?: project.clips.firstOrNull()?.id ?: return
        val index = project.clips.indexOfFirst { it.id == selectedId }
        if (index < 0) return
        val clip = project.clips[index]
        val offsetMs = project.clips.take(index).sumOf { it.effectiveDurationMs }
        val splitPointInside = (_playheadMs.value - offsetMs).coerceIn(600L, clip.effectiveDurationMs - 600L)
        val sourceSplit = clip.trimStartMs + (splitPointInside * clip.speed).toLong()
        if (sourceSplit <= clip.trimStartMs + 300L || sourceSplit >= clip.trimEndMs - 300L) {
            emitMessage("Move playhead inside the clip to split it.")
            return
        }
        val first = clip.copy(trimEndMs = sourceSplit)
        val second = clip.copy(
            id = UUID.randomUUID().toString(),
            name = "${clip.name} Pt.2",
            trimStartMs = sourceSplit
        )
        val updated = project.clips.toMutableList().apply {
            removeAt(index)
            add(index, second)
            add(index, first)
        }
        mutateActiveProject { it.copy(clips = updated) }
        _selectedClipId.value = second.id
        emitMessage("Split clip into two segments.")
    }

    fun duplicateSelectedClip() {
        val project = _activeProject.value ?: return
        val id = _selectedClipId.value ?: return
        val idx = project.clips.indexOfFirst { it.id == id }
        if (idx < 0) return
        val copy = project.clips[idx].copy(id = UUID.randomUUID().toString(), name = "${project.clips[idx].name} Copy")
        val updated = project.clips.toMutableList().apply { add(idx + 1, copy) }
        mutateActiveProject { it.copy(clips = updated) }
        _selectedClipId.value = copy.id
    }

    fun moveSelectedClip(delta: Int) {
        val project = _activeProject.value ?: return
        val id = _selectedClipId.value ?: return
        val idx = project.clips.indexOfFirst { it.id == id }
        val target = idx + delta
        if (idx < 0 || target !in project.clips.indices) return
        val updated = project.clips.toMutableList()
        val item = updated.removeAt(idx)
        updated.add(target, item)
        mutateActiveProject { it.copy(clips = updated) }
    }

    fun mergeSelectedWithNext() {
        val project = _activeProject.value ?: return
        val id = _selectedClipId.value ?: return
        val idx = project.clips.indexOfFirst { it.id == id }
        if (idx < 0 || idx >= project.clips.lastIndex) {
            emitMessage("Select a clip with another clip immediately after it to merge.")
            return
        }
        val a = project.clips[idx]
        val b = project.clips[idx + 1]
        if (a.uri != b.uri) {
            emitMessage("Adjacent clips use different media sources. Combine them automatically during MP4 export.")
            return
        }
        val merged = a.copy(trimEndMs = maxOf(a.trimEndMs, b.trimEndMs), name = a.name.replace(" Pt.2", ""))
        val updated = project.clips.toMutableList().apply {
            removeAt(idx + 1)
            set(idx, merged)
        }
        mutateActiveProject { it.copy(clips = updated) }
        emitMessage("Merged adjacent segments.")
    }

    fun deleteSelectedClip() {
        val id = _selectedClipId.value ?: return
        mutateActiveProject { p -> p.copy(clips = p.clips.filterNot { it.id == id }) }
        _selectedClipId.value = _activeProject.value?.clips?.firstOrNull()?.id
    }

    fun updateSelectedClip(transform: (MediaClip) -> MediaClip) {
        val id = _selectedClipId.value ?: return
        mutateActiveProject { p ->
            p.copy(clips = p.clips.map { if (it.id == id) transform(it) else it })
        }
    }

    fun applyFilterPreset(preset: FilterPreset) {
        mutateActiveProject { p ->
            p.copy(
                effects = VideoEffects(
                    preset = preset,
                    brightness = preset.brightness,
                    contrast = preset.contrast,
                    saturation = preset.saturation,
                    vignette = preset.vignette,
                    glow = preset.glow,
                    sharpen = preset.sharpen,
                    blur = preset.blur
                )
            )
        }
    }

    fun addTextOverlay(text: String, animation: TextAnimation = TextAnimation.FADE_IN) {
        if (text.isBlank()) return
        val overlay = TextOverlay(
            text = text.trim(),
            startMs = _playheadMs.value,
            durationMs = 3000L,
            animation = animation
        )
        mutateActiveProject { p -> p.copy(textOverlays = p.textOverlays + overlay) }
        emitMessage("Added text overlay.")
    }

    fun addSubtitle(text: String, language: String) {
        if (text.isBlank()) return
        val start = _playheadMs.value
        val item = SubtitleItem(startMs = start, endMs = start + 2800L, text = text.trim(), language = language)
        mutateActiveProject { p -> p.copy(subtitles = (p.subtitles + item).sortedBy { it.startMs }) }
    }

    fun draftAiSubtitles(language: String) {
        val project = _activeProject.value ?: return
        viewModelScope.launch {
            _aiLoading.value = true
            val drafted = aiRepository.draftSubtitles(project, language)
            mutateActiveProject { p -> p.copy(subtitles = drafted) }
            projectRepository.saveJob(
                BackgroundJob(
                    type = JobType.SUBTITLES,
                    title = "Sample Captions ($language)",
                    detail = "Generated ${drafted.size} placeholder subtitle lines for ${project.title}.",
                    status = JobStatus.COMPLETED,
                    progressPercent = 100
                )
            )
            _aiLoading.value = false
            emitMessage("Added sample $language captions (connect Firebase for live transcription).")
        }
    }

    fun exportSrt() {
        val project = _activeProject.value ?: return
        viewModelScope.launch {
            exportEngine.exportAndShareSrt(project.title, project.subtitles)
                .onSuccess { emitMessage("Exported ${it.name}.") }
                .onFailure { emitMessage(it.message ?: "Unable to export SRT.") }
        }
    }

    fun requestAutoEditPlan(instruction: String) {
        val project = _activeProject.value ?: return
        viewModelScope.launch {
            _aiLoading.value = true
            val plan = aiRepository.generateAutoEditPlan(instruction.ifBlank { "Make my video cinematic" }, project)
            _autoEditPlan.value = plan
            _aiLoading.value = false
        }
    }

    fun applyAutoEditPlan() {
        val plan = _autoEditPlan.value ?: return
        mutateActiveProject { project ->
            var next = project
            plan.actions.forEach { action ->
                action.targetAspectRatio?.let { next = next.copy(aspectRatio = it) }
                action.filterPreset?.let { preset ->
                    next = next.copy(
                        effects = VideoEffects(
                            preset = preset,
                            brightness = preset.brightness,
                            contrast = preset.contrast,
                            saturation = preset.saturation,
                            vignette = preset.vignette,
                            glow = preset.glow,
                            sharpen = preset.sharpen,
                            blur = preset.blur
                        )
                    )
                }
                action.transition?.let { tr ->
                    next = next.copy(clips = next.clips.map { it.copy(transitionAfter = tr) })
                }
                action.overlayText?.let { txt ->
                    next = next.copy(
                        textOverlays = next.textOverlays + TextOverlay(
                            text = txt,
                            startMs = action.targetTimeMs,
                            durationMs = 2800L,
                            animation = TextAnimation.POP
                        )
                    )
                }
            }
            next
        }
        _autoEditPlan.value = null
        emitMessage("Applied sample edit plan. Tap Undo anytime to revert.")
    }

    // AI Studio flows
    fun enhancePrompt(rawPrompt: String, style: VideoStyle) {
        viewModelScope.launch {
            _aiLoading.value = true
            _enhancedPrompt.value = aiRepository.enhancePrompt(rawPrompt, style)
            _aiLoading.value = false
        }
    }

    fun submitTextToVideo(
        prompt: String,
        style: VideoStyle,
        aspectRatio: AspectRatioPreset,
        durationSec: Int,
        resolution: String,
        resultCount: Int
    ) {
        viewModelScope.launch {
            _aiLoading.value = true
            when (val res = aiRepository.requestTextToVideo(prompt, style, aspectRatio, durationSec, resolution, resultCount)) {
                is VideoGenerationResult.ProviderUnavailable -> {
                    _storyboardPreview.value = res.storyboardPreview
                    _aiStatusMessage.value = res.message
                    projectRepository.saveJob(
                        BackgroundJob(
                            type = JobType.TEXT_TO_VIDEO,
                            title = "Text to Video (${style.label})",
                            detail = "${aspectRatio.label} • ${durationSec}s • Est. ${res.estimatedCredits} credits",
                            status = JobStatus.PROVIDER_REQUIRED,
                            errorMessage = "Configure Firebase & Veo video provider to render generated clips."
                        )
                    )
                }
            }
            _aiLoading.value = false
        }
    }

    fun submitImageToVideo(
        imageName: String,
        motionPrompt: String,
        movement: CameraMovement,
        style: VideoStyle,
        durationSec: Int
    ) {
        viewModelScope.launch {
            _aiLoading.value = true
            when (val res = aiRepository.requestImageToVideo(imageName, motionPrompt, movement, style, durationSec)) {
                is VideoGenerationResult.ProviderUnavailable -> {
                    _storyboardPreview.value = res.storyboardPreview
                    _aiStatusMessage.value = res.message
                    projectRepository.saveJob(
                        BackgroundJob(
                            type = JobType.IMAGE_TO_VIDEO,
                            title = "Image to Video (${movement.label})",
                            detail = "$imageName • ${durationSec}s • Est. ${res.estimatedCredits} credits",
                            status = JobStatus.PROVIDER_REQUIRED,
                            errorMessage = "Cloud animation provider not configured."
                        )
                    )
                }
            }
            _aiLoading.value = false
        }
    }

    fun createProjectFromStoryboard(title: String, aspectRatio: AspectRatioPreset, onReady: (VideoProject) -> Unit) {
        val scenes = _storyboardPreview.value
        viewModelScope.launch {
            val drawables = listOf("img_template_cinema", "img_template_travel", "img_template_fashion")
            val clips = (if (scenes.isNotEmpty()) scenes else listOf(StoryboardScene(1, 5, "Intro", "Pan", "Start"))).mapIndexed { i, scene ->
                val d = drawables[i % drawables.size]
                val uri = projectRepository.materializeDrawableAsFile(d).toString()
                MediaClip(
                    name = "Scene ${scene.sceneNumber}",
                    uri = uri,
                    type = ClipType.IMAGE,
                    sourceDurationMs = scene.durationSec * 1000L,
                    trimEndMs = scene.durationSec * 1000L,
                    kenBurnsEnabled = true,
                    transitionAfter = TransitionType.DISSOLVE,
                    fallbackDrawableName = d
                )
            }
            val subs = scenes.fold(0L to mutableListOf<SubtitleItem>()) { (cursor, list), s ->
                val end = cursor + s.durationSec * 1000L
                list.add(SubtitleItem(startMs = cursor, endMs = end, text = s.narrationLine))
                end to list
            }.second
            val project = VideoProject(
                title = title.ifBlank { "Storyboard Draft" },
                aspectRatio = aspectRatio,
                clips = clips,
                subtitles = subs,
                thumbnailDrawable = "img_template_cinema"
            )
            projectRepository.saveProject(project)
            openProject(project)
            onReady(project)
        }
    }

    fun generateVoiceoverScript(topic: String, language: String) {
        viewModelScope.launch {
            _aiLoading.value = true
            _voiceoverScript.value = aiRepository.generateVoiceoverScript(topic, language)
            _aiLoading.value = false
        }
    }

    fun updateVoiceoverScript(value: String) {
        _voiceoverScript.value = value
    }

    fun generateSocialPack(topic: String, platform: String) {
        viewModelScope.launch {
            _aiLoading.value = true
            _socialHook.value = aiRepository.generateSocialPack(topic, platform)
            _aiLoading.value = false
        }
    }

    fun synthesizeVoiceoverToActiveProject(
        text: String,
        languageTag: String,
        speed: Float,
        pitch: Float,
        onAdded: () -> Unit = {}
    ) {
        voiceoverEngine.synthesizeToWav(
            text = text,
            languageTag = languageTag,
            speed = speed,
            pitch = pitch,
            onComplete = { uri, durationMs ->
                viewModelScope.launch {
                    val label = if (languageTag.startsWith("hi")) "Hindi AI Voiceover" else "English AI Voiceover"
                    val track = AudioTrackClip(
                        name = label,
                        uri = uri.toString(),
                        startMs = _playheadMs.value,
                        durationMs = durationMs,
                        isVoiceover = true,
                        isSyntheticVoice = true
                    )
                    if (_activeProject.value != null) {
                        mutateActiveProject { p -> p.copy(audioTracks = p.audioTracks + track) }
                    } else {
                        val first = projects.value.firstOrNull()
                        if (first != null) {
                            projectRepository.saveProject(first.copy(audioTracks = first.audioTracks + track))
                        }
                    }
                    projectRepository.saveJob(
                        BackgroundJob(
                            type = JobType.VOICEOVER,
                            title = label,
                            detail = "Synthesized on-device WAV (${durationMs / 1000}s)",
                            status = JobStatus.COMPLETED,
                            progressPercent = 100,
                            outputRef = uri.toString()
                        )
                    )
                    refreshStorageUsage()
                    emitMessage("Saved real WAV voiceover and added to timeline.")
                    onAdded()
                }
            },
            onError = { err -> emitMessage(err) }
        )
    }

    // Real Media3 Transformer Export
    fun startExport(project: VideoProject, exportSettings: ExportSettings) {
        val jobId = UUID.randomUUID().toString()
        _exportState.value = ExportUiState.Rendering(project.title, 2, "Preparing timeline tracks…")
        viewModelScope.launch {
            projectRepository.saveJob(
                BackgroundJob(
                    id = jobId,
                    type = JobType.RENDER_EXPORT,
                    title = "Export: ${project.title}",
                    detail = "${exportSettings.resolution.label} • ${exportSettings.codec.label} • ${exportSettings.fps} FPS",
                    status = JobStatus.PROCESSING,
                    progressPercent = 2
                )
            )
        }
        exportEngine.startExport(
            project = project,
            settings = exportSettings,
            onProgress = { pct, stage ->
                _exportState.value = ExportUiState.Rendering(project.title, pct, stage)
            },
            onCompleted = { record ->
                viewModelScope.launch {
                    projectRepository.saveExportRecord(record)
                    projectRepository.saveProject(project.copy(status = "Exported", exportSettings = exportSettings))
                    projectRepository.saveJob(
                        BackgroundJob(
                            id = jobId,
                            type = JobType.RENDER_EXPORT,
                            title = "Export: ${project.title}",
                            detail = "Verified MP4 • ${record.resolutionLabel}",
                            status = JobStatus.COMPLETED,
                            progressPercent = 100,
                            outputRef = record.filePath
                        )
                    )
                    refreshStorageUsage()
                    _exportState.value = ExportUiState.Completed(record)
                    emitMessage("Export verified & saved as MP4.")
                }
            },
            onError = { errorMsg ->
                viewModelScope.launch {
                    projectRepository.saveJob(
                        BackgroundJob(
                            id = jobId,
                            type = JobType.RENDER_EXPORT,
                            title = "Export: ${project.title}",
                            detail = exportSettings.resolution.label,
                            status = JobStatus.FAILED,
                            errorMessage = errorMsg
                        )
                    )
                    _exportState.value = ExportUiState.Failed(errorMsg)
                }
            }
        )
    }

    fun cancelExport() {
        exportEngine.cancelExport()
        _exportState.value = ExportUiState.Cancelled
        emitMessage("Export cancelled.")
    }

    fun dismissExportDialog() {
        _exportState.value = ExportUiState.Idle
    }

    fun saveExportToGallery(record: ExportRecord) {
        viewModelScope.launch {
            exportEngine.saveVideoToGallery(record)
                .onSuccess { emitMessage("Saved to Gallery under Movies/AI Video Editor.") }
                .onFailure { emitMessage(it.message ?: "Could not save to gallery.") }
        }
    }

    fun shareExport(record: ExportRecord) {
        runCatching { exportEngine.shareVideo(record) }
            .onFailure { emitMessage("Unable to share video file.") }
    }

    fun deleteExport(record: ExportRecord) {
        viewModelScope.launch {
            projectRepository.deleteExportRecord(record)
            refreshStorageUsage()
            emitMessage("Export removed.")
        }
    }

    fun deleteJob(jobId: String) {
        viewModelScope.launch { projectRepository.deleteJob(jobId) }
    }

    override fun onCleared() {
        exportEngine.cancelExport()
        voiceoverEngine.release()
        super.onCleared()
    }
}
