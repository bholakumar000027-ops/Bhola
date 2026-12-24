package com.example.ui.screens

import android.net.Uri
import android.view.ViewGroup
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.BackgroundJob
import com.example.data.model.ExportRecord
import com.example.data.model.ExportUiState
import com.example.data.model.JobStatus
import com.example.ui.components.EmptyStudioCard
import com.example.ui.components.StudioBadge
import com.example.ui.components.formatFileSize
import com.example.ui.components.formatTimecode
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun ExportsScreen(
    exportState: ExportUiState,
    exports: List<ExportRecord>,
    jobs: List<BackgroundJob>,
    onCancelExport: () -> Unit,
    onSaveToGallery: (ExportRecord) -> Unit,
    onShareExport: (ExportRecord) -> Unit,
    onDeleteExport: (ExportRecord) -> Unit,
    onDeleteJob: (String) -> Unit,
    onOpenEditor: () -> Unit
) {
    var previewRecord by remember { mutableStateOf<ExportRecord?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Exports & Queue", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                Text("Verified on-device MP4 renders & background job status", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }

        if (exportState is ExportUiState.Rendering) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, BrandCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Rendering: ${exportState.projectTitle}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            StudioBadge("${exportState.progressPercent}%", tint = BrandCyan)
                        }
                        LinearProgressIndicator(
                            progress = { exportState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = BrandCyan,
                            trackColor = StudioBorder
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(exportState.stageLabel, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            OutlinedButton(onClick = onCancelExport, modifier = Modifier.height(40.dp)) {
                                Text("Cancel", color = StatusError)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Verified Export History (${exports.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        }

        if (exports.isEmpty()) {
            item {
                EmptyStudioCard(
                    title = "No MP4 exports yet",
                    subtitle = "Open any project or template in the Editor and tap Export to render a real Media3 MP4 video.",
                    actionLabel = "Open Editor",
                    onAction = onOpenEditor,
                    icon = Icons.Rounded.DownloadDone
                )
            }
        } else {
            items(exports, key = { it.id }) { rec ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.projectTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    "${rec.resolutionLabel} • ${rec.codecLabel} • ${rec.fps} FPS • ${formatFileSize(rec.fileSizeBytes)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Text("Duration: ${formatTimecode(rec.durationMs)}", style = MaterialTheme.typography.labelSmall, color = BrandCyan)
                            }
                            IconButton(onClick = { onDeleteExport(rec) }) {
                                Icon(Icons.Rounded.Delete, "Delete export", tint = StatusError)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { previewRecord = rec },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandViolet),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play")
                            }
                            OutlinedButton(
                                onClick = { onSaveToGallery(rec) },
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Rounded.SaveAlt, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gallery")
                            }
                            IconButton(onClick = { onShareExport(rec) }) {
                                Icon(Icons.Rounded.Share, "Share video", tint = BrandCyan)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WorkHistory, null, tint = BrandMagenta, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Background Jobs (${jobs.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
        }

        if (jobs.isEmpty()) {
            item {
                Text("AI, voiceover, caption, and render jobs appear here with real status tracking.", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        } else {
            items(jobs, key = { it.id }) { job ->
                val tint = when (job.status) {
                    JobStatus.COMPLETED -> StatusSuccess
                    JobStatus.PROCESSING -> BrandCyan
                    JobStatus.QUEUED -> BrandViolet
                    JobStatus.PROVIDER_REQUIRED -> StatusWarning
                    JobStatus.FAILED, JobStatus.CANCELLED -> StatusError
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StudioBadge(job.status.label, tint = tint)
                                StudioBadge(job.type.label, tint = TextSecondary)
                            }
                            Text(job.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(job.detail, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                            job.errorMessage?.let { err ->
                                Text(err, style = MaterialTheme.typography.labelSmall, color = StatusWarning)
                            }
                        }
                        IconButton(onClick = { onDeleteJob(job.id) }) {
                            Icon(Icons.Rounded.Delete, "Dismiss job", tint = TextMuted)
                        }
                    }
                }
            }
        }
    }

    previewRecord?.let { rec ->
        ExportVideoPreviewDialog(record = rec, onDismiss = { previewRecord = null })
    }
}

@Composable
private fun ExportVideoPreviewDialog(record: ExportRecord, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val player = remember(record.filePath) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(File(record.filePath))))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = StudioCard,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(record.projectTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Close preview", tint = TextPrimary)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                this.player = player
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
