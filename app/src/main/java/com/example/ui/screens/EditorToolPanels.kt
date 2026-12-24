package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.automirrored.rounded.MergeType
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CaptionStyle
import com.example.data.model.EditDecisionList
import com.example.data.model.FilterPreset
import com.example.data.model.MediaClip
import com.example.data.model.TextAnimation
import com.example.data.model.TransitionType
import com.example.data.model.VideoEffects
import com.example.data.model.VideoProject
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudioBadge
import com.example.ui.components.formatTimecode
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ImportToolPanel(
    onPickVideo: () -> Unit,
    onPickImage: () -> Unit,
    onPickAudio: () -> Unit,
    onOpenVoiceover: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Import Media (Zero-Permission Picker)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ActionTile("Video Clip", Icons.Rounded.Videocam, BrandViolet, onPickVideo, Modifier.weight(1f))
            ActionTile("Photo", Icons.Rounded.Image, BrandCyan, onPickImage, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ActionTile("Music / Audio", Icons.Rounded.MusicNote, StatusSuccess, onPickAudio, Modifier.weight(1f))
            ActionTile("AI Voiceover", Icons.Rounded.GraphicEq, BrandMagenta, onOpenVoiceover, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ActionTile(label: String, icon: ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = StudioCard,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = modifier.height(62.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }
    }
}

@Composable
fun ClipToolPanel(
    clip: MediaClip?,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onMerge: () -> Unit,
    onDelete: () -> Unit,
    onUpdate: ((MediaClip) -> MediaClip) -> Unit
) {
    if (clip == null) {
        Text("Select or import a clip to edit trim, speed, rotation, crop, and order.", color = TextMuted)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(clip.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            StudioBadge(text = "${clip.type.name} • ${formatTimecode(clip.effectiveDurationMs)}", tint = BrandCyan)
        }

        // Action row
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniToolBtn("Split", Icons.AutoMirrored.Rounded.CallSplit, onClick = onSplit)
            MiniToolBtn("Dup", Icons.Rounded.ContentCopy, onClick = onDuplicate)
            MiniToolBtn("Left", Icons.AutoMirrored.Rounded.ArrowBack, onClick = onMoveLeft)
            MiniToolBtn("Right", Icons.AutoMirrored.Rounded.ArrowForward, onClick = onMoveRight)
            MiniToolBtn("Merge", Icons.AutoMirrored.Rounded.MergeType, onClick = onMerge)
            MiniToolBtn("Rotate", Icons.AutoMirrored.Rounded.RotateRight) {
                onUpdate { it.copy(rotationDegrees = (it.rotationDegrees + 90) % 360) }
            }
            MiniToolBtn(if (clip.isMuted) "Unmute" else "Mute", if (clip.isMuted) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff) {
                onUpdate { it.copy(isMuted = !it.isMuted) }
            }
            MiniToolBtn("Reverse", Icons.Rounded.SwapHoriz, active = clip.isReversed) {
                onUpdate { it.copy(isReversed = !it.isReversed) }
            }
            MiniToolBtn("Freeze", Icons.Rounded.Videocam, active = clip.isFreezeFrame) {
                onUpdate { it.copy(isFreezeFrame = !it.isFreezeFrame) }
            }
            MiniToolBtn("Delete", Icons.Rounded.Delete, tint = StatusError, onClick = onDelete)
        }

        // Trim End & Speed & Crop sliders
        LabeledSlider("Trim End (${formatTimecode(clip.trimEndMs)})", clip.trimEndMs.toFloat(), 500f..clip.sourceDurationMs.coerceAtLeast(1000L).toFloat()) { v ->
            onUpdate { it.copy(trimEndMs = v.toLong().coerceAtLeast(it.trimStartMs + 500L)) }
        }
        LabeledSlider("Speed (${String.format("%.2fx", clip.speed)})", clip.speed, 0.25f..3.0f) { v ->
            onUpdate { it.copy(speed = v) }
        }
        LabeledSlider("Crop / Zoom (${String.format("%.2fx", clip.cropScale)})", clip.cropScale, 1.0f..2.2f) { v ->
            onUpdate { it.copy(cropScale = v) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ken Burns Pan/Zoom (Photos)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Switch(checked = clip.kenBurnsEnabled, onCheckedChange = { on -> onUpdate { it.copy(kenBurnsEnabled = on) } })
        }
    }
}

@Composable
private fun MiniToolBtn(
    label: String,
    icon: ImageVector,
    tint: Color = TextPrimary,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (active) BrandViolet.copy(alpha = 0.25f) else StudioCard,
        border = BorderStroke(1.dp, if (active) BrandViolet else StudioBorder),
        modifier = Modifier.height(52.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, label, tint = if (active) BrandCyan else tint, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
fun AudioToolPanel(
    project: VideoProject,
    onPickAudio: () -> Unit,
    onOpenVoiceover: () -> Unit,
    onUpdateProject: ((VideoProject) -> VideoProject) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ActionTile("Import Music", Icons.Rounded.MusicNote, StatusSuccess, onPickAudio, Modifier.weight(1f))
            ActionTile("Add Voiceover", Icons.Rounded.GraphicEq, BrandMagenta, onOpenVoiceover, Modifier.weight(1f))
        }
        if (project.audioTracks.isEmpty()) {
            Text("No audio tracks yet. Import music or synthesize real WAV narration in Voiceover Studio.", color = TextMuted)
        } else {
            project.audioTracks.forEach { track ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    if (track.isSyntheticVoice) "Synthetic TTS Voiceover • ${formatTimecode(track.durationMs)}"
                                    else "Audio Track • ${formatTimecode(track.durationMs)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (track.isSyntheticVoice) BrandMagenta else TextMuted
                                )
                            }
                            IconButton(onClick = {
                                onUpdateProject { p -> p.copy(audioTracks = p.audioTracks.filterNot { it.id == track.id }) }
                            }) {
                                Icon(Icons.Rounded.Delete, "Remove audio", tint = StatusError)
                            }
                        }
                        LabeledSlider("Volume ${(track.volume * 100).toInt()}%", track.volume, 0f..1f) { vol ->
                            onUpdateProject { p ->
                                p.copy(audioTracks = p.audioTracks.map { if (it.id == track.id) it.copy(volume = vol) else it })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TextToolPanel(
    project: VideoProject,
    onAddText: (String, TextAnimation) -> Unit,
    onUpdateProject: ((VideoProject) -> VideoProject) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var anim by remember { mutableStateOf(TextAnimation.FADE_IN) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            label = { Text("Add overlay text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextAnimation.entries.forEach { a ->
                FilterChip(
                    selected = anim == a,
                    onClick = { anim = a },
                    label = { Text(a.label) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }
        GradientActionButton(
            text = "Add Text Overlay",
            icon = Icons.Rounded.Add,
            enabled = draft.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onAddText(draft, anim)
                draft = ""
            }
        )
        project.textOverlays.forEach { ov ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ov.text, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text("${formatTimecode(ov.startMs)} • ${ov.animation.label}", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                    }
                    Row {
                        IconButton(onClick = {
                            onUpdateProject { p ->
                                p.copy(textOverlays = p.textOverlays.map {
                                    if (it.id == ov.id) it.copy(positionY = when {
                                        it.positionY < 0.4f -> 0.5f
                                        it.positionY < 0.7f -> 0.85f
                                        else -> 0.22f
                                    }) else it
                                })
                            }
                        }) {
                            Text("Pos", color = BrandCyan, style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = {
                            onUpdateProject { p -> p.copy(textOverlays = p.textOverlays.filterNot { it.id == ov.id }) }
                        }) {
                            Icon(Icons.Rounded.Delete, "Delete overlay", tint = StatusError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransitionsToolPanel(
    selectedClip: MediaClip?,
    onApplyToSelected: (TransitionType) -> Unit,
    onApplyToAll: (TransitionType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Transition after ${selectedClip?.name ?: "clip"}",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TransitionType.entries.forEach { tr ->
                val active = selectedClip?.transitionAfter == tr
                FilterChip(
                    selected = active,
                    onClick = { onApplyToSelected(tr) },
                    label = { Text(tr.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandViolet.copy(alpha = 0.28f)),
                    modifier = Modifier.height(48.dp)
                )
            }
        }
        OutlinedButton(
            onClick = { onApplyToAll(selectedClip?.transitionAfter ?: TransitionType.DISSOLVE) },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Apply Current Transition to All Clips")
        }
    }
}

@Composable
fun EffectsToolPanel(
    effects: VideoEffects,
    onApplyPreset: (FilterPreset) -> Unit,
    onUpdateEffects: (VideoEffects) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Cinematic Filter Presets", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPreset.entries.forEach { preset ->
                val selected = effects.preset == preset
                FilterChip(
                    selected = selected,
                    onClick = { onApplyPreset(preset) },
                    label = { Text(preset.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandCyan.copy(alpha = 0.25f)),
                    modifier = Modifier.height(48.dp)
                )
            }
        }
        LabeledSlider("Brightness (${String.format("%.2f", effects.brightness)})", effects.brightness, -0.4f..0.4f) {
            onUpdateEffects(effects.copy(brightness = it))
        }
        LabeledSlider("Contrast (${String.format("%.2f", effects.contrast)})", effects.contrast, 0.5f..1.8f) {
            onUpdateEffects(effects.copy(contrast = it))
        }
        LabeledSlider("Saturation (${String.format("%.2f", effects.saturation)})", effects.saturation, 0f..1.8f) {
            onUpdateEffects(effects.copy(saturation = it))
        }
        LabeledSlider("Vignette (${(effects.vignette * 100).toInt()}%)", effects.vignette, 0f..0.8f) {
            onUpdateEffects(effects.copy(vignette = it))
        }
        LabeledSlider("Glow (${(effects.glow * 100).toInt()}%)", effects.glow, 0f..0.8f) {
            onUpdateEffects(effects.copy(glow = it))
        }
        LabeledSlider("Blur (${(effects.blur * 100).toInt()}%)", effects.blur, 0f..0.6f) {
            onUpdateEffects(effects.copy(blur = it))
        }
    }
}

@Composable
fun CaptionsToolPanel(
    project: VideoProject,
    aiLoading: Boolean,
    onAddSubtitle: (String, String) -> Unit,
    onDraftAiSubtitles: (String) -> Unit,
    onExportSrt: () -> Unit,
    onUpdateProject: ((VideoProject) -> VideoProject) -> Unit
) {
    var language by remember { mutableStateOf("English") }
    var text by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AiNoticeBanner("Live audio transcription needs Firebase / speech API. You can draft sample captions or edit manually & export real .SRT.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("English", "Hindi", "Hinglish").forEach { lang ->
                FilterChip(
                    selected = language == lang,
                    onClick = { language = lang },
                    label = { Text(lang) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            CaptionStyle.entries.forEach { style ->
                FilterChip(
                    selected = project.captionStyle == style,
                    onClick = { onUpdateProject { it.copy(captionStyle = style) } },
                    label = { Text(style.label) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onDraftAiSubtitles(language) },
                enabled = !aiLoading,
                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Draft Sample")
            }
            OutlinedButton(
                onClick = onExportSrt,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export .SRT")
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Add caption at playhead") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = {
                    if (text.isNotBlank()) {
                        onAddSubtitle(text, language)
                        text = ""
                    }
                },
                shape = CircleShape,
                color = BrandCyan,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, "Add caption", tint = StudioBackgroundColor)
                }
            }
        }
        project.subtitles.forEach { sub ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${formatTimecode(sub.startMs)} → ${formatTimecode(sub.endMs)} • ${sub.language}", style = MaterialTheme.typography.labelSmall, color = BrandCyan)
                        Text(sub.text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                    IconButton(onClick = {
                        onUpdateProject { p -> p.copy(subtitles = p.subtitles.filterNot { it.id == sub.id }) }
                    }) {
                        Icon(Icons.Rounded.Delete, "Delete caption", tint = StatusError)
                    }
                }
            }
        }
    }
}

private val StudioBackgroundColor = Color(0xFF080B14)

@Composable
fun AiAutoEditPanel(
    aiLoading: Boolean,
    plan: EditDecisionList?,
    onRequestPlan: (String) -> Unit,
    onApplyPlan: () -> Unit
) {
    var instruction by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AiNoticeBanner("AI Auto-Editor returns a clearly labeled sample edit decision list until Firebase AI Logic is connected.")
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Make my video cinematic", "Create a 30s reel", "Travel montage", "Fashion drop with intro & outro").forEach { preset ->
                FilterChip(
                    selected = false,
                    onClick = { instruction = preset },
                    label = { Text(preset) },
                    modifier = Modifier.height(44.dp)
                )
            }
        }
        OutlinedTextField(
            value = instruction,
            onValueChange = { instruction = it },
            label = { Text("Describe how to edit your timeline") },
            modifier = Modifier.fillMaxWidth()
        )
        GradientActionButton(
            text = if (aiLoading) "Building Edit Plan…" else "Generate Edit Decision List",
            icon = Icons.Rounded.AutoAwesome,
            enabled = !aiLoading,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onRequestPlan(instruction) }
        )
        if (aiLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally), color = BrandCyan)
        }
        plan?.let { edl ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StudioCardElevated,
                border = BorderStroke(1.dp, BrandViolet),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioBadge(text = "SAMPLE EDIT PLAN", tint = BrandMagenta)
                    Text(edl.summary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    edl.actions.forEach { act ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(BrandCyan))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${act.category}: ${act.description}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                    Button(
                        onClick = onApplyPlan,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Apply Edit Plan to Timeline", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = BrandCyan,
                activeTrackColor = BrandCyan,
                inactiveTrackColor = StudioBorder
            )
        )
    }
}
