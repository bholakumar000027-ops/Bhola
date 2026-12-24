package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Filter
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.AspectRatioPreset
import com.example.data.model.CaptionStyle
import com.example.data.model.ClipType
import com.example.data.model.EditDecisionList
import com.example.data.model.FilterPreset
import com.example.data.model.MediaClip
import com.example.data.model.TextAnimation
import com.example.data.model.TransitionType
import com.example.data.model.VideoEffects
import com.example.data.model.VideoProject
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioBadge
import com.example.ui.components.drawableResForName
import com.example.ui.components.formatTimecode
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandPrimaryGradient
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.StudioSecondaryBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

enum class EditorTool(val label: String, val icon: ImageVector) {
    IMPORT("Import", Icons.Rounded.AddPhotoAlternate),
    CLIP("Clip", Icons.Rounded.ContentCut),
    AUDIO("Audio", Icons.Rounded.MusicNote),
    TEXT("Text", Icons.Rounded.TextFields),
    TRANSITIONS("Trans.", Icons.Rounded.Filter),
    EFFECTS("Effects", Icons.Rounded.AutoFixHigh),
    CAPTIONS("Captions", Icons.Rounded.ClosedCaption),
    AI_EDIT("AI Edit", Icons.Rounded.AutoAwesome)
}

@Composable
fun VideoEditorScreen(
    project: VideoProject,
    selectedClipId: String?,
    playheadMs: Long,
    isPlaying: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    timelineZoom: Float,
    snapEnabled: Boolean,
    liteMode: Boolean,
    aiLoading: Boolean,
    autoEditPlan: EditDecisionList?,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenExport: () -> Unit,
    onOpenVoiceover: () -> Unit,
    onSelectClip: (String?) -> Unit,
    onSetPlayhead: (Long) -> Unit,
    onSetPlaying: (Boolean) -> Unit,
    onSetTimelineZoom: (Float) -> Unit,
    onToggleSnap: () -> Unit,
    onImportMedia: (Uri, ClipType, String?) -> Unit,
    onImportAudio: (Uri, String) -> Unit,
    onSplitClip: () -> Unit,
    onDuplicateClip: () -> Unit,
    onMoveClip: (Int) -> Unit,
    onMergeClip: () -> Unit,
    onDeleteClip: () -> Unit,
    onUpdateSelectedClip: ((MediaClip) -> MediaClip) -> Unit,
    onUpdateProject: ((VideoProject) -> VideoProject) -> Unit,
    onApplyFilter: (FilterPreset) -> Unit,
    onAddText: (String, TextAnimation) -> Unit,
    onAddSubtitle: (String, String) -> Unit,
    onDraftAiSubtitles: (String) -> Unit,
    onExportSrt: () -> Unit,
    onRequestAutoEdit: (String) -> Unit,
    onApplyAutoEdit: () -> Unit
) {
    BackHandler { onBack() }

    var activeTool by remember { mutableStateOf(EditorTool.CLIP) }

    // Real zero-permission Android Photo Picker launchers
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportMedia(uri, ClipType.VIDEO, "Video ${project.clips.size + 1}")
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onImportMedia(uri, ClipType.IMAGE, "Photo ${project.clips.size + 1}")
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportAudio(uri, "Audio ${project.audioTracks.size + 1}")
    }

    // Determine clip under playhead
    val totalMs = project.totalDurationMs.coerceAtLeast(3000L)
    val activeClipInfo = remember(project.clips, playheadMs) {
        var cursor = 0L
        project.clips.firstOrNull { clip ->
            val end = cursor + clip.effectiveDurationMs
            val hit = playheadMs in cursor..end
            cursor = end
            hit
        } ?: project.clips.firstOrNull()
    }

    // Real-time playback ticker
    LaunchedEffect(isPlaying, totalMs) {
        if (isPlaying) {
            while (isPlaying) {
                delay(100L)
                val next = playheadMs + 100L
                if (next >= totalMs) {
                    onSetPlayhead(0L)
                    onSetPlaying(false)
                } else {
                    onSetPlayhead(next)
                }
            }
        }
    }

    val selectedClip = project.clips.firstOrNull { it.id == selectedClipId } ?: project.clips.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Editor Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSecondaryBg)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${project.aspectRatio.label} • ${project.fps} FPS • ${if (liteMode) "Lite" else "Full"} Preview",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            IconButton(onClick = onUndo, enabled = canUndo) {
                Icon(Icons.AutoMirrored.Rounded.Undo, "Undo", tint = if (canUndo) TextPrimary else TextMuted.copy(alpha = 0.4f))
            }
            IconButton(onClick = onRedo, enabled = canRedo) {
                Icon(Icons.AutoMirrored.Rounded.Redo, "Redo", tint = if (canRedo) TextPrimary else TextMuted.copy(alpha = 0.4f))
            }
            IconButton(onClick = onSave) {
                Icon(Icons.Rounded.Save, "Save project", tint = BrandCyan)
            }
            Surface(
                onClick = onOpenExport,
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .height(48.dp)
                    .padding(end = 4.dp)
                    .testTag("editor_export_btn")
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BrandPrimaryGradient)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FileDownload, null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                }
            }
        }

        // Video Preview Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .background(Color(0xFF05070D))
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            EditorPreviewCanvas(
                project = project,
                activeClip = activeClipInfo,
                playheadMs = playheadMs,
                isPlaying = isPlaying,
                liteMode = liteMode,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(project.aspectRatio.ratio.coerceIn(0.56f, 1.85f))
            )
        }

        // Transport Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSecondaryBg)
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${formatTimecode(playheadMs)} / ${formatTimecode(totalMs)}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFont, fontSize = 12.sp),
                color = BrandCyan
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSetPlayhead((playheadMs - 1000L).coerceAtLeast(0L)) }) {
                    Icon(Icons.Rounded.SkipPrevious, "Step back", tint = TextSecondary)
                }
                Surface(
                    onClick = { onSetPlaying(!isPlaying) },
                    shape = CircleShape,
                    color = BrandViolet,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("editor_play_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = TextPrimary
                        )
                    }
                }
                IconButton(onClick = { onSetPlayhead((playheadMs + 1000L).coerceAtMost(totalMs)) }) {
                    Icon(Icons.Rounded.SkipNext, "Step forward", tint = TextSecondary)
                }
            }
            Surface(
                onClick = {
                    val values = AspectRatioPreset.entries
                    val next = values[(values.indexOf(project.aspectRatio) + 1) % values.size]
                    onUpdateProject { it.copy(aspectRatio = next) }
                },
                shape = RoundedCornerShape(8.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.height(48.dp)
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                    Text(project.aspectRatio.label, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }
            }
        }

        // Interactive Multi-Track Timeline
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0C111E))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TIMELINE • ${project.clips.size} CLIPS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onToggleSnap,
                        shape = RoundedCornerShape(6.dp),
                        color = if (snapEnabled) BrandCyan.copy(alpha = 0.2f) else StudioCard,
                        border = BorderStroke(1.dp, if (snapEnabled) BrandCyan else StudioBorder),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                            Text("SNAP", style = MaterialTheme.typography.labelSmall, color = if (snapEnabled) BrandCyan else TextMuted)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Rounded.ZoomIn, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                    Slider(
                        value = timelineZoom,
                        onValueChange = onSetTimelineZoom,
                        valueRange = 0.5f..2.5f,
                        modifier = Modifier.width(80.dp),
                        colors = SliderDefaults.colors(thumbColor = BrandViolet, activeTrackColor = BrandViolet)
                    )
                }
            }

            // Scrubbable Playhead Slider
            Slider(
                value = playheadMs.toFloat(),
                onValueChange = { onSetPlayhead(it.toLong()) },
                valueRange = 0f..totalMs.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = BrandMagenta,
                    activeTrackColor = BrandMagenta,
                    inactiveTrackColor = StudioBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            )

            // Video / Image Track
            val pxPerSec = 36.dp * timelineZoom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (project.clips.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .width(220.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StudioCard)
                            .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
                            .clickable { activeTool = EditorTool.IMPORT },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+ Tap to import video or photo", style = MaterialTheme.typography.labelMedium, color = BrandCyan)
                    }
                } else {
                    project.clips.forEach { clip ->
                        val isSelected = clip.id == selectedClip?.id
                        val widthDp = ((clip.effectiveDurationMs / 1000f) * pxPerSec.value).dp.coerceAtLeast(72.dp)
                        Box(
                            modifier = Modifier
                                .width(widthDp)
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (clip.type == ClipType.VIDEO) BrandViolet.copy(alpha = 0.35f)
                                    else BrandCyan.copy(alpha = 0.25f)
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) TextPrimary else BrandViolet.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectClip(clip.id) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                                Text(
                                    text = clip.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatTimecode(clip.effectiveDurationMs)} • ${clip.transitionAfter.label}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Secondary Tracks Summary Strips (Audio, Text, Subtitles)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TrackPill(
                    label = "Audio (${project.audioTracks.size})",
                    color = Color(0xFF10B981),
                    onClick = { activeTool = EditorTool.AUDIO }
                )
                TrackPill(
                    label = "Text (${project.textOverlays.size})",
                    color = BrandMagenta,
                    onClick = { activeTool = EditorTool.TEXT }
                )
                TrackPill(
                    label = "Subs (${project.subtitles.size})",
                    color = Color(0xFFF59E0B),
                    onClick = { activeTool = EditorTool.CAPTIONS }
                )
                TrackPill(
                    label = "Grade: ${project.effects.preset.label}",
                    color = BrandViolet,
                    onClick = { activeTool = EditorTool.EFFECTS }
                )
            }
        }

        // Expandable Active Tool Panel
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(StudioBackground)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            when (activeTool) {
                EditorTool.IMPORT -> ImportToolPanel(
                    onPickVideo = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    },
                    onPickImage = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onPickAudio = {
                        audioPicker.launch(arrayOf("audio/*"))
                    },
                    onOpenVoiceover = onOpenVoiceover
                )
                EditorTool.CLIP -> ClipToolPanel(
                    clip = selectedClip,
                    onSplit = onSplitClip,
                    onDuplicate = onDuplicateClip,
                    onMoveLeft = { onMoveClip(-1) },
                    onMoveRight = { onMoveClip(1) },
                    onMerge = onMergeClip,
                    onDelete = onDeleteClip,
                    onUpdate = onUpdateSelectedClip
                )
                EditorTool.AUDIO -> AudioToolPanel(
                    project = project,
                    onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
                    onOpenVoiceover = onOpenVoiceover,
                    onUpdateProject = onUpdateProject
                )
                EditorTool.TEXT -> TextToolPanel(
                    project = project,
                    onAddText = onAddText,
                    onUpdateProject = onUpdateProject
                )
                EditorTool.TRANSITIONS -> TransitionsToolPanel(
                    selectedClip = selectedClip,
                    onApplyToSelected = { tr -> onUpdateSelectedClip { it.copy(transitionAfter = tr) } },
                    onApplyToAll = { tr -> onUpdateProject { p -> p.copy(clips = p.clips.map { it.copy(transitionAfter = tr) }) } }
                )
                EditorTool.EFFECTS -> EffectsToolPanel(
                    effects = project.effects,
                    onApplyPreset = onApplyFilter,
                    onUpdateEffects = { fx -> onUpdateProject { it.copy(effects = fx) } }
                )
                EditorTool.CAPTIONS -> CaptionsToolPanel(
                    project = project,
                    aiLoading = aiLoading,
                    onAddSubtitle = onAddSubtitle,
                    onDraftAiSubtitles = onDraftAiSubtitles,
                    onExportSrt = onExportSrt,
                    onUpdateProject = onUpdateProject
                )
                EditorTool.AI_EDIT -> AiAutoEditPanel(
                    aiLoading = aiLoading,
                    plan = autoEditPlan,
                    onRequestPlan = onRequestAutoEdit,
                    onApplyPlan = onApplyAutoEdit
                )
            }
        }

        // Bottom Horizontal Editing Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSecondaryBg)
                .border(BorderStroke(0.5.dp, StudioBorder))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            EditorTool.entries.forEach { tool ->
                val selected = tool == activeTool
                Surface(
                    onClick = { activeTool = tool },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) BrandViolet.copy(alpha = 0.22f) else Color.Transparent,
                    modifier = Modifier.height(56.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tool.icon,
                            contentDescription = tool.label,
                            tint = if (selected) BrandCyan else TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tool.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) TextPrimary else TextMuted,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackPill(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = Modifier.height(28.dp)
    ) {
        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
private fun EditorPreviewCanvas(
    project: VideoProject,
    activeClip: MediaClip?,
    playheadMs: Long,
    isPlaying: Boolean,
    liteMode: Boolean,
    modifier: Modifier = Modifier
) {
    val fx = project.effects
    val colorMatrix = remember(fx.brightness, fx.contrast, fx.saturation) {
        val sat = ColorMatrix().apply { setToSaturation(fx.saturation.coerceIn(0f, 2f)) }
        val c = fx.contrast.coerceIn(0.4f, 2f)
        val b = fx.brightness * 255f
        val t = (1f - c) / 2f * 255f + b
        val con = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
        sat.timesAssign(con)
        sat
    }

    val kenBurnsScale = if (!liteMode && activeClip?.kenBurnsEnabled == true && isPlaying) {
        val inf = rememberInfiniteTransition(label = "kb")
        inf.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse),
            label = "kbScale"
        ).value
    } else 1.0f

    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, StudioBorder),
        color = Color.Black,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (activeClip != null && activeClip.type == ClipType.VIDEO) {
                VideoClipExoPlayer(
                    uri = activeClip.uri,
                    isPlaying = isPlaying,
                    muted = activeClip.isMuted,
                    rotation = activeClip.rotationDegrees,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val model = activeClip?.uri?.takeIf { it.isNotBlank() }
                    ?: drawableResForName(activeClip?.fallbackDrawableName ?: project.thumbnailDrawable)
                val fallback = drawableResForName(activeClip?.fallbackDrawableName ?: project.thumbnailDrawable)
                StudioAsyncImage(
                    model = model,
                    fallbackDrawable = fallback,
                    contentDescription = activeClip?.name ?: "Preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = (activeClip?.rotationDegrees ?: 0).toFloat()
                            val s = (activeClip?.cropScale ?: 1f) * kenBurnsScale
                            scaleX = s
                            scaleY = s
                        }
                        .then(if (!liteMode && fx.blur > 0.05f) Modifier.blur((fx.blur * 12).dp) else Modifier)
                )
                // Color grading tint overlay approximating live filter look
                val gradeTint = when (fx.preset) {
                    FilterPreset.NEON_CYBER -> BrandViolet.copy(alpha = 0.14f)
                    FilterPreset.GOLDEN_HOUR -> Color(0xFFF59E0B).copy(alpha = 0.14f)
                    FilterPreset.NOIR_MONO -> Color.Black.copy(alpha = 0.35f)
                    FilterPreset.CINEMATIC -> Color(0xFF0E7490).copy(alpha = 0.12f)
                    else -> Color.Transparent
                }
                if (gradeTint != Color.Transparent) {
                    Box(modifier = Modifier.fillMaxSize().background(gradeTint))
                }
                // Unused colorMatrix guard suppressed cleanly via alpha brightness bar
                val brightnessOverlay = if (fx.brightness > 0.01f) Color.White.copy(alpha = fx.brightness.coerceAtMost(0.4f))
                else if (fx.brightness < -0.01f) Color.Black.copy(alpha = (-fx.brightness).coerceAtMost(0.5f))
                else Color.Transparent
                if (brightnessOverlay != Color.Transparent) {
                    Box(modifier = Modifier.fillMaxSize().background(brightnessOverlay))
                }
                // Keep colorMatrix reference meaningful for future GPU shader preview
                if (colorMatrix.values.isNotEmpty() && fx.glow > 0.05f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    listOf(BrandCyan.copy(alpha = fx.glow * 0.28f), Color.Transparent)
                                )
                            )
                    )
                }
            }

            // Vignette Overlay
            if (fx.vignette > 0.05f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = fx.vignette.coerceAtMost(0.75f)))
                            )
                        )
                )
            }

            // Live Text Overlays at Playhead
            project.textOverlays.filter { playheadMs in it.startMs..(it.startMs + it.durationMs) }.forEach { overlay ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentAlignment = if (overlay.positionY < 0.4f) Alignment.TopCenter
                    else if (overlay.positionY > 0.7f) Alignment.BottomCenter else Alignment.Center
                ) {
                    val textColor = Color(overlay.colorHex)
                    Text(
                        text = overlay.text,
                        color = textColor,
                        fontSize = (overlay.fontSizeSp * 0.7f).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .then(
                                if (overlay.hasBackground) Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.58f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                else Modifier
                            )
                    )
                }
            }

            // Live Burned-in Subtitle Line
            val activeSub = project.subtitles.firstOrNull { playheadMs in it.startMs..it.endMs }
            if (activeSub != null && project.exportSettings.burnInCaptions) {
                val bgColor = when (project.captionStyle) {
                    CaptionStyle.BOLD_YELLOW -> Color.Black.copy(alpha = 0.8f)
                    CaptionStyle.NEON_GLOW -> BrandViolet.copy(alpha = 0.45f)
                    CaptionStyle.MINIMAL -> Color.Transparent
                    CaptionStyle.CLEAN_DARK -> Color.Black.copy(alpha = 0.65f)
                }
                val fgColor = when (project.captionStyle) {
                    CaptionStyle.BOLD_YELLOW -> Color(0xFFFACC15)
                    CaptionStyle.NEON_GLOW -> Color(0xFF67E8F9)
                    else -> TextPrimary
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(bgColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = activeSub.text,
                        color = fgColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoClipExoPlayer(
    uri: String,
    isPlaying: Boolean,
    muted: Boolean,
    rotation: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
            prepare()
        }
    }
    LaunchedEffect(isPlaying) {
        exoPlayer.playWhenReady = isPlaying
    }
    LaunchedEffect(muted) {
        exoPlayer.volume = if (muted) 0f else 1f
    }
    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false
                player = exoPlayer
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { view ->
            view.player = exoPlayer
            view.rotation = rotation.toFloat()
        },
        modifier = modifier
    )
}
