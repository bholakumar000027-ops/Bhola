package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AspectRatioPreset
import com.example.data.model.ExportResolution
import com.example.data.model.ExportSettings
import com.example.data.model.ExportUiState
import com.example.data.model.VideoCodec
import com.example.data.model.VideoProject
import com.example.ui.components.formatFileSize
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.AiStudioTab
import com.example.ui.screens.ExportsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudioToolTarget
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.state.StudioViewModel
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSecondaryBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class TopDest(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    CREATE("AI Studio", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    PROJECTS("Projects", Icons.Rounded.Folder, Icons.Outlined.Folder),
    EXPORTS("Exports", Icons.Rounded.DownloadDone, Icons.Outlined.DownloadDone)
}

sealed interface AppRoute {
    data object Splash : AppRoute
    data object Onboarding : AppRoute
    data class Main(val tab: TopDest = TopDest.HOME) : AppRoute
    data object Editor : AppRoute
    data object Settings : AppRoute
}

@Composable
fun StudioApp(viewModel: StudioViewModel) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val jobs by viewModel.jobs.collectAsStateWithLifecycle()
    val exports by viewModel.exports.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val storageBytes by viewModel.storageBytes.collectAsStateWithLifecycle()
    val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val playheadMs by viewModel.playheadMs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val timelineZoom by viewModel.timelineZoom.collectAsStateWithLifecycle()
    val snapEnabled by viewModel.snapEnabled.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    val enhancedPrompt by viewModel.enhancedPrompt.collectAsStateWithLifecycle()
    val storyboard by viewModel.storyboardPreview.collectAsStateWithLifecycle()
    val aiStatusMsg by viewModel.aiStatusMessage.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val autoEditPlan by viewModel.autoEditPlan.collectAsStateWithLifecycle()
    val voiceoverScript by viewModel.voiceoverScript.collectAsStateWithLifecycle()
    val socialHook by viewModel.socialHook.collectAsStateWithLifecycle()
    val ttsReady by viewModel.voiceoverEngine.isReady.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceoverEngine.isSpeaking.collectAsStateWithLifecycle()

    var route by remember { mutableStateOf<AppRoute>(AppRoute.Splash) }
    var aiInitialTab by remember { mutableStateOf(AiStudioTab.TEXT_TO_VIDEO) }
    var projectsFilter by remember { mutableStateOf("All") }
    var showNewProjectDialog by remember { mutableStateOf(false) }
    var exportDialogTarget by remember { mutableStateOf<VideoProject?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when (val current = route) {
        AppRoute.Splash -> SplashScreen(
            onFinished = {
                route = if (settings.onboardingCompleted) AppRoute.Main(TopDest.HOME) else AppRoute.Onboarding
            }
        )
        AppRoute.Onboarding -> OnboardingScreen(
            onComplete = {
                viewModel.completeOnboarding()
                route = AppRoute.Main(TopDest.HOME)
            }
        )
        AppRoute.Editor -> {
            val proj = activeProject ?: projects.firstOrNull()
            if (proj == null) {
                route = AppRoute.Main(TopDest.HOME)
            } else {
                VideoEditorScreen(
                    project = proj,
                    selectedClipId = selectedClipId,
                    playheadMs = playheadMs,
                    isPlaying = isPlaying,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    timelineZoom = timelineZoom,
                    snapEnabled = snapEnabled,
                    liteMode = settings.liteEditingMode,
                    aiLoading = aiLoading,
                    autoEditPlan = autoEditPlan,
                    onBack = {
                        viewModel.setPlaying(false)
                        route = AppRoute.Main(TopDest.HOME)
                    },
                    onSave = { viewModel.saveActiveProjectExplicitly() },
                    onUndo = { viewModel.undo() },
                    onRedo = { viewModel.redo() },
                    onOpenExport = { exportDialogTarget = proj },
                    onOpenVoiceover = {
                        aiInitialTab = AiStudioTab.VOICEOVER
                        route = AppRoute.Main(TopDest.CREATE)
                    },
                    onSelectClip = { viewModel.selectClip(it) },
                    onSetPlayhead = { viewModel.setPlayhead(it) },
                    onSetPlaying = { viewModel.setPlaying(it) },
                    onSetTimelineZoom = { viewModel.setTimelineZoom(it) },
                    onToggleSnap = { viewModel.toggleSnap() },
                    onImportMedia = { uri, type, name -> viewModel.importMediaUri(uri, type, name) },
                    onImportAudio = { uri, name -> viewModel.importAudioUri(uri, name) },
                    onSplitClip = { viewModel.splitSelectedClipAtPlayhead() },
                    onDuplicateClip = { viewModel.duplicateSelectedClip() },
                    onMoveClip = { viewModel.moveSelectedClip(it) },
                    onMergeClip = { viewModel.mergeSelectedWithNext() },
                    onDeleteClip = { viewModel.deleteSelectedClip() },
                    onUpdateSelectedClip = { viewModel.updateSelectedClip(it) },
                    onUpdateProject = { viewModel.mutateActiveProject(transform = it) },
                    onApplyFilter = { viewModel.applyFilterPreset(it) },
                    onAddText = { txt, anim -> viewModel.addTextOverlay(txt, anim) },
                    onAddSubtitle = { txt, lang -> viewModel.addSubtitle(txt, lang) },
                    onDraftAiSubtitles = { lang -> viewModel.draftAiSubtitles(lang) },
                    onExportSrt = { viewModel.exportSrt() },
                    onRequestAutoEdit = { viewModel.requestAutoEditPlan(it) },
                    onApplyAutoEdit = { viewModel.applyAutoEditPlan() }
                )
            }
        }
        AppRoute.Settings -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioBackground)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                SettingsScreen(
                    settings = settings,
                    storageBytes = storageBytes,
                    onBack = { route = AppRoute.Main(TopDest.HOME) },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onClearCache = { viewModel.clearCache() }
                )
            }
        }
        is AppRoute.Main -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize().background(StudioBackground)) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    containerColor = StudioBackground,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = StudioSecondaryBg,
                                contentColor = TextPrimary
                            ) {
                                TopDest.entries.forEach { dest ->
                                    val selected = current.tab == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { route = AppRoute.Main(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = BrandCyan,
                                            selectedTextColor = TextPrimary,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted,
                                            indicatorColor = BrandViolet.copy(alpha = 0.25f)
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = StudioSecondaryBg,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                TopDest.entries.forEach { dest ->
                                    val selected = current.tab == dest
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { route = AppRoute.Main(dest) },
                                        icon = {
                                            Icon(
                                                if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            when (current.tab) {
                                TopDest.HOME -> HomeDashboardScreen(
                                    projects = projects,
                                    exports = exports,
                                    templates = viewModel.templates,
                                    settings = settings,
                                    storageBytes = storageBytes,
                                    onCreateNewProject = { showNewProjectDialog = true },
                                    onOpenProject = {
                                        viewModel.openProject(it)
                                        route = AppRoute.Editor
                                    },
                                    onSelectTemplate = { tpl ->
                                        viewModel.createFromTemplate(tpl) {
                                            route = AppRoute.Editor
                                        }
                                    },
                                    onNavigateTool = { target ->
                                        when (target) {
                                            StudioToolTarget.TEXT_TO_VIDEO -> {
                                                aiInitialTab = AiStudioTab.TEXT_TO_VIDEO
                                                route = AppRoute.Main(TopDest.CREATE)
                                            }
                                            StudioToolTarget.IMAGE_TO_VIDEO -> {
                                                aiInitialTab = AiStudioTab.IMAGE_TO_VIDEO
                                                route = AppRoute.Main(TopDest.CREATE)
                                            }
                                            StudioToolTarget.REELS_MAKER -> {
                                                aiInitialTab = AiStudioTab.REELS
                                                route = AppRoute.Main(TopDest.CREATE)
                                            }
                                            StudioToolTarget.SLIDESHOW -> {
                                                aiInitialTab = AiStudioTab.SLIDESHOW
                                                route = AppRoute.Main(TopDest.CREATE)
                                            }
                                            StudioToolTarget.VOICEOVER -> {
                                                aiInitialTab = AiStudioTab.VOICEOVER
                                                route = AppRoute.Main(TopDest.CREATE)
                                            }
                                            StudioToolTarget.ENHANCE -> {
                                                aiInitialTab = AiStudioTab.ENHANCE
                                                route = AppRoute.Main(TopDest.CREATE)
                                            }
                                            StudioToolTarget.TEMPLATES -> {
                                                projectsFilter = "Templates"
                                                route = AppRoute.Main(TopDest.PROJECTS)
                                            }
                                            StudioToolTarget.VIDEO_EDITOR -> {
                                                val targetProj = activeProject ?: projects.firstOrNull()
                                                if (targetProj != null) {
                                                    viewModel.openProject(targetProj)
                                                    route = AppRoute.Editor
                                                } else {
                                                    showNewProjectDialog = true
                                                }
                                            }
                                        }
                                    },
                                    onOpenProjectsTab = {
                                        projectsFilter = "All"
                                        route = AppRoute.Main(TopDest.PROJECTS)
                                    },
                                    onOpenExportsTab = { route = AppRoute.Main(TopDest.EXPORTS) },
                                    onOpenSettings = { route = AppRoute.Settings }
                                )
                                TopDest.CREATE -> AiStudioScreen(
                                    initialTab = aiInitialTab,
                                    aiLoading = aiLoading,
                                    enhancedPrompt = enhancedPrompt,
                                    storyboardPreview = storyboard,
                                    aiStatusMessage = aiStatusMsg,
                                    voiceoverScript = voiceoverScript,
                                    socialHook = socialHook,
                                    ttsReady = ttsReady,
                                    isSpeaking = isSpeaking,
                                    providerCapabilities = viewModel.providerCapabilities,
                                    onEnhancePrompt = { p, s -> viewModel.enhancePrompt(p, s) },
                                    onSubmitTextToVideo = { p, s, r, d, res, cnt -> viewModel.submitTextToVideo(p, s, r, d, res, cnt) },
                                    onSubmitImageToVideo = { img, p, m, s, d -> viewModel.submitImageToVideo(img, p, m, s, d) },
                                    onSaveStoryboardToEditor = { t, r ->
                                        viewModel.createProjectFromStoryboard(t, r) { route = AppRoute.Editor }
                                    },
                                    onCreateSlideshowProject = { t, imgs, sec, tr, kb, r, m ->
                                        viewModel.createSlideshowProject(t, imgs, sec, tr, kb, r, m) { route = AppRoute.Editor }
                                    },
                                    onGenerateSocialPack = { topic, plat -> viewModel.generateSocialPack(topic, plat) },
                                    onGenerateVoiceoverScript = { topic, lang -> viewModel.generateVoiceoverScript(topic, lang) },
                                    onVoiceoverScriptChange = { viewModel.updateVoiceoverScript(it) },
                                    onPreviewVoice = { txt, lang, spd, pch -> viewModel.voiceoverEngine.previewSpeak(txt, lang, spd, pch) },
                                    onStopVoice = { viewModel.voiceoverEngine.stop() },
                                    onSynthesizeVoiceToProject = { txt, lang, spd, pch ->
                                        viewModel.synthesizeVoiceoverToActiveProject(txt, lang, spd, pch)
                                    }
                                )
                                TopDest.PROJECTS -> ProjectsScreen(
                                    projects = projects,
                                    templates = viewModel.templates,
                                    initialFilter = projectsFilter,
                                    onCreateNew = { showNewProjectDialog = true },
                                    onOpenProject = {
                                        viewModel.openProject(it)
                                        route = AppRoute.Editor
                                    },
                                    onRenameProject = { p, title -> viewModel.renameProject(p, title) },
                                    onDuplicateProject = { viewModel.duplicateProject(it) },
                                    onDeleteProject = { viewModel.deleteProject(it) },
                                    onExportProject = { exportDialogTarget = it },
                                    onUseTemplate = { tpl ->
                                        viewModel.createFromTemplate(tpl) { route = AppRoute.Editor }
                                    }
                                )
                                TopDest.EXPORTS -> ExportsScreen(
                                    exportState = exportState,
                                    exports = exports,
                                    jobs = jobs,
                                    onCancelExport = { viewModel.cancelExport() },
                                    onSaveToGallery = { viewModel.saveExportToGallery(it) },
                                    onShareExport = { viewModel.shareExport(it) },
                                    onDeleteExport = { viewModel.deleteExport(it) },
                                    onDeleteJob = { viewModel.deleteJob(it) },
                                    onOpenEditor = {
                                        val first = activeProject ?: projects.firstOrNull()
                                        if (first != null) {
                                            viewModel.openProject(first)
                                            route = AppRoute.Editor
                                        } else showNewProjectDialog = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Create New Project Dialog
    if (showNewProjectDialog) {
        var title by remember { mutableStateOf("") }
        var ratio by remember { mutableStateOf(AspectRatioPreset.PORTRAIT_9_16) }
        var fps by remember { mutableIntStateOf(settings.defaultFps) }
        AlertDialog(
            onDismissRequest = { showNewProjectDialog = false },
            containerColor = StudioCard,
            title = { Text("Create New Project", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Project title") },
                        placeholder = { Text("e.g., Summer Travel Reel") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Aspect Ratio", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(AspectRatioPreset.PORTRAIT_9_16, AspectRatioPreset.LANDSCAPE_16_9, AspectRatioPreset.SQUARE_1_1).forEach { r ->
                            FilterChip(selected = ratio == r, onClick = { ratio = r }, label = { Text(r.label) }, modifier = Modifier.height(44.dp))
                        }
                    }
                    Text("Frame Rate", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(24, 30, 60).forEach { f ->
                            FilterChip(selected = fps == f, onClick = { fps = f }, label = { Text("${f} FPS") }, modifier = Modifier.height(44.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNewProjectDialog = false
                        viewModel.createNewProject(title, ratio, fps) {
                            route = AppRoute.Editor
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandViolet)
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewProjectDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Export Settings Dialog
    exportDialogTarget?.let { target ->
        var res by remember { mutableStateOf(settings.defaultResolution) }
        var codec by remember { mutableStateOf(settings.defaultCodec) }
        var fps by remember { mutableIntStateOf(target.fps) }
        AlertDialog(
            onDismissRequest = { exportDialogTarget = null },
            containerColor = StudioCard,
            title = { Text("Export MP4 — ${target.title}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Native Media3 Transformer encoder outputs a verified MP4 file.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    Text("Resolution", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ExportResolution.entries.forEach { r ->
                            FilterChip(selected = res == r, onClick = { res = r }, label = { Text(r.label.substringBefore(" ")) }, modifier = Modifier.height(44.dp))
                        }
                    }
                    Text("Codec", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VideoCodec.entries.forEach { c ->
                            FilterChip(selected = codec == c, onClick = { codec = c }, label = { Text(c.label) }, modifier = Modifier.height(44.dp))
                        }
                    }
                    Text("Frame Rate", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(24, 30, 60).forEach { f ->
                            FilterChip(selected = fps == f, onClick = { fps = f }, label = { Text("${f} FPS") }, modifier = Modifier.height(44.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        exportDialogTarget = null
                        viewModel.startExport(target, ExportSettings(resolution = res, codec = codec, fps = fps))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandViolet)
                ) { Text("Render MP4") }
            },
            dismissButton = {
                TextButton(onClick = { exportDialogTarget = null }) { Text("Cancel") }
            }
        )
    }

    // Export Progress / Result Modal
    if (exportState !is ExportUiState.Idle && exportState !is ExportUiState.Cancelled) {
        AlertDialog(
            onDismissRequest = { if (exportState !is ExportUiState.Rendering) viewModel.dismissExportDialog() },
            containerColor = StudioCard,
            title = {
                Text(
                    when (exportState) {
                        is ExportUiState.Rendering -> "Rendering MP4…"
                        is ExportUiState.Completed -> "Export Verified!"
                        is ExportUiState.Failed -> "Export Failed"
                        else -> ""
                    },
                    color = TextPrimary
                )
            },
            text = {
                when (val s = exportState) {
                    is ExportUiState.Rendering -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.stageLabel, color = TextSecondary)
                        LinearProgressIndicator(
                            progress = { s.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = BrandCyan,
                            trackColor = StudioBorder
                        )
                        Text("${s.progressPercent}% complete", style = MaterialTheme.typography.labelSmall, color = BrandCyan)
                    }
                    is ExportUiState.Completed -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = StatusSuccess)
                        Text("${s.record.projectTitle}\n${s.record.resolutionLabel} • ${s.record.codecLabel} • ${formatFileSize(s.record.fileSizeBytes)}", color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.saveExportToGallery(s.record) }, modifier = Modifier.weight(1f)) {
                                Text("Save Gallery")
                            }
                            OutlinedButton(onClick = { viewModel.shareExport(s.record) }, modifier = Modifier.weight(1f)) {
                                Text("Share")
                            }
                        }
                    }
                    is ExportUiState.Failed -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.ErrorOutline, null, tint = StatusError)
                        Text(s.message, color = TextSecondary)
                    }
                    else -> Unit
                }
            },
            confirmButton = {
                if (exportState is ExportUiState.Rendering) {
                    OutlinedButton(onClick = { viewModel.cancelExport() }) { Text("Cancel", color = StatusError) }
                } else {
                    Button(onClick = {
                        val wasComplete = exportState is ExportUiState.Completed
                        viewModel.dismissExportDialog()
                        if (wasComplete) route = AppRoute.Main(TopDest.EXPORTS)
                    }) { Text(if (exportState is ExportUiState.Completed) "View Exports" else "Close") }
                }
            }
        )
    }
}
