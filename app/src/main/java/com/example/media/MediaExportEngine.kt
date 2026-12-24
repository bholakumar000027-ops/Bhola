package com.example.media

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.content.FileProvider
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Contrast
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbAdjustment
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.TextOverlay as Media3TextOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.example.data.model.ClipType
import com.example.data.model.ExportRecord
import com.example.data.model.ExportSettings
import com.example.data.model.SubtitleItem
import com.example.data.model.VideoCodec
import com.example.data.model.VideoProject
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.util.Locale

private const val TAG = "MediaExportEngine"

@OptIn(UnstableApi::class)
class MediaExportEngine(private val context: Context) {

    private var activeTransformer: Transformer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var progressRunnable: Runnable? = null

    fun inspectMediaDurationMs(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 5000L
        } catch (e: Exception) {
            Log.w(TAG, "Unable to read duration for $uri: ${e.message}")
            5000L
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun startExport(
        project: VideoProject,
        settings: ExportSettings,
        onProgress: (Int, String) -> Unit,
        onCompleted: (ExportRecord) -> Unit,
        onError: (String) -> Unit
    ) {
        cancelExport()
        if (project.clips.isEmpty()) {
            onError("Add at least one video or photo clip to the timeline before exporting.")
            return
        }

        mainHandler.post {
            try {
                val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
                val safeTitle = project.title.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "video" }.take(32)
                val outFile = File(exportDir, "${safeTitle}_${System.currentTimeMillis()}.mp4")
                if (outFile.exists()) outFile.delete()

                val videoEffects = buildVideoEffects(project, settings)

                val editedItems = project.clips.map { clip ->
                    val mediaUri = Uri.parse(clip.uri)
                    val baseBuilder = MediaItem.Builder().setUri(mediaUri)

                    if (clip.type == ClipType.VIDEO) {
                        val clipping = MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                            .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 300L))
                            .build()
                        baseBuilder.setClippingConfiguration(clipping)
                    } else {
                        // Image clip requires explicit duration for Media3 Transformer
                        baseBuilder.setImageDurationMs(clip.effectiveDurationMs.coerceAtLeast(1000L))
                    }

                    val clipVideoEffects = mutableListOf<Effect>()
                    if (clip.rotationDegrees != 0 || clip.cropScale != 1f) {
                        clipVideoEffects.add(
                            ScaleAndRotateTransformation.Builder()
                                .setRotationDegrees(clip.rotationDegrees.toFloat())
                                .setScale(clip.cropScale, clip.cropScale)
                                .build()
                        )
                    }
                    val audioProcessors = mutableListOf<AudioProcessor>()
                    if (clip.type == ClipType.VIDEO && !clip.isMuted && kotlin.math.abs(clip.speed - 1f) > 0.05f) {
                        val sonic = SonicAudioProcessor().apply {
                            setSpeed(clip.speed.coerceIn(0.25f, 4f))
                        }
                        audioProcessors.add(sonic)
                    }

                    val itemBuilder = EditedMediaItem.Builder(baseBuilder.build())
                        .setRemoveAudio(clip.isMuted || clip.type == ClipType.IMAGE)
                        .setEffects(Effects(audioProcessors, clipVideoEffects))
                    if (clip.type == ClipType.IMAGE) {
                        itemBuilder.setDurationUs(clip.effectiveDurationMs.coerceAtLeast(1000L) * 1000L)
                        itemBuilder.setFrameRate(settings.fps.coerceIn(24, 60))
                    }
                    itemBuilder.build()
                }

                val videoSequence = EditedMediaItemSequence.Builder(editedItems).build()
                val sequences = mutableListOf(videoSequence)

                val validAudio = project.audioTracks.firstOrNull { track ->
                    track.uri.isNotBlank() && runCatching {
                        val u = Uri.parse(track.uri)
                        if (u.scheme == "file") File(u.path ?: "").exists() else true
                    }.getOrDefault(false)
                }
                if (validAudio != null) {
                    val audioItem = EditedMediaItem.Builder(MediaItem.fromUri(Uri.parse(validAudio.uri)))
                        .setRemoveVideo(true)
                        .build()
                    val audioSeq = EditedMediaItemSequence.Builder(listOf(audioItem))
                        .setIsLooping(true)
                        .build()
                    sequences.add(audioSeq)
                }

                val compositionEffects = Effects(emptyList(), videoEffects)
                val composition = Composition.Builder(sequences)
                    .setEffects(compositionEffects)
                    .build()

                val videoMime = if (settings.codec == VideoCodec.H265) MimeTypes.VIDEO_H265 else MimeTypes.VIDEO_H264

                val transformer = Transformer.Builder(context)
                    .setVideoMimeType(videoMime)
                    .setAudioMimeType(MimeTypes.AUDIO_AAC)
                    .addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: Composition, result: ExportResult) {
                            stopProgressPolling()
                            activeTransformer = null
                            // Strictly verify actual output file exists and has non-zero bytes
                            if (outFile.exists() && outFile.length() > 0L) {
                                onCompleted(
                                    ExportRecord(
                                        projectId = project.id,
                                        projectTitle = project.title,
                                        filePath = outFile.absolutePath,
                                        fileSizeBytes = outFile.length(),
                                        resolutionLabel = settings.resolution.label,
                                        codecLabel = settings.codec.label,
                                        fps = settings.fps,
                                        durationMs = result.durationMs.takeIf { it > 0L } ?: project.totalDurationMs
                                    )
                                )
                            } else {
                                onError("Export finished without producing a verified MP4 file.")
                            }
                        }

                        override fun onError(
                            composition: Composition,
                            result: ExportResult,
                            exception: ExportException
                        ) {
                            stopProgressPolling()
                            activeTransformer = null
                            runCatching { outFile.delete() }
                            Log.e(TAG, "Media3 export failed", exception)
                            onError(exception.localizedMessage ?: "Hardware encoder rejected export settings. Try 720p H.264.")
                        }
                    })
                    .build()

                activeTransformer = transformer
                onProgress(5, "Initializing Media3 encoder…")
                transformer.start(composition, outFile.absolutePath)

                val holder = ProgressHolder()
                val poller = object : Runnable {
                    override fun run() {
                        val t = activeTransformer ?: return
                        val state = t.getProgress(holder)
                        when (state) {
                            Transformer.PROGRESS_STATE_AVAILABLE -> {
                                val pct = holder.progress.coerceIn(0, 99)
                                onProgress(pct, "Rendering frames… $pct%")
                            }
                            Transformer.PROGRESS_STATE_WAITING_FOR_AVAILABILITY -> {
                                onProgress(10, "Preparing media tracks…")
                            }
                        }
                        if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                            mainHandler.postDelayed(this, 350L)
                        }
                    }
                }
                progressRunnable = poller
                mainHandler.postDelayed(poller, 350L)
            } catch (e: Exception) {
                Log.e(TAG, "Export setup error", e)
                activeTransformer = null
                onError(e.localizedMessage ?: "Failed to start export pipeline.")
            }
        }
    }

    fun cancelExport() {
        mainHandler.post {
            stopProgressPolling()
            runCatching { activeTransformer?.cancel() }
            activeTransformer = null
        }
    }

    private fun stopProgressPolling() {
        progressRunnable?.let { mainHandler.removeCallbacks(it) }
        progressRunnable = null
    }

    private fun buildVideoEffects(project: VideoProject, settings: ExportSettings): List<Effect> {
        val effects = mutableListOf<Effect>()
        val targetShort = settings.resolution.shortSide
        val (outW, outH) = if (project.aspectRatio.ratio < 1f) {
            targetShort to (targetShort / project.aspectRatio.ratio).toInt()
        } else {
            (targetShort * project.aspectRatio.ratio).toInt() to targetShort
        }
        // Keep even dimensions required by H.264/H.265 encoders
        val evenW = if (outW % 2 == 0) outW else outW + 1
        val evenH = if (outH % 2 == 0) outH else outH + 1
        effects.add(Presentation.createForWidthAndHeight(evenW, evenH, Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP))

        val fx = project.effects
        if (kotlin.math.abs(fx.contrast - 1f) > 0.02f) {
            effects.add(Contrast((fx.contrast - 1f).coerceIn(-0.8f, 0.9f)))
        }
        if (kotlin.math.abs(fx.brightness) > 0.02f) {
            val scale = (1f + fx.brightness).coerceIn(0.3f, 2f)
            effects.add(RgbAdjustment.Builder().setRedScale(scale).setGreenScale(scale).setBlueScale(scale).build())
        }
        if (kotlin.math.abs(fx.saturation - 1f) > 0.03f) {
            val satDelta = ((fx.saturation - 1f) * 100f).coerceIn(-100f, 100f)
            effects.add(HslAdjustment.Builder().adjustSaturation(satDelta).build())
        }

        val firstOverlay = project.textOverlays.firstOrNull()?.text?.takeIf { it.isNotBlank() }
        if (firstOverlay != null) {
            val span = SpannableString(firstOverlay).apply {
                setSpan(ForegroundColorSpan(Color.WHITE), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            val textOverlay = Media3TextOverlay.createStaticTextOverlay(span)
            effects.add(OverlayEffect(listOf<androidx.media3.effect.TextureOverlay>(textOverlay)))
        }
        return effects
    }

    suspend fun saveVideoToGallery(record: ExportRecord): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val source = File(record.filePath)
            require(source.exists() && source.length() > 0L) { "Exported video file not found." }
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, source.name)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AI Video Editor")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Could not create MediaStore entry.")
            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(source).use { inp -> inp.copyTo(out) }
            } ?: throw IllegalStateException("Could not write to gallery output stream.")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            Result.success(uri)
        } catch (e: Exception) {
            Log.e(TAG, "Gallery save failed", e)
            Result.failure(e)
        }
    }

    fun shareVideo(record: ExportRecord) {
        val file = File(record.filePath)
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share Video").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    suspend fun exportAndShareSrt(projectTitle: String, subtitles: List<SubtitleItem>): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                require(subtitles.isNotEmpty()) { "Add at least one subtitle line before exporting SRT." }
                val dir = File(context.filesDir, "exports").apply { mkdirs() }
                val safe = projectTitle.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "captions" }.take(28)
                val file = File(dir, "${safe}_${System.currentTimeMillis()}.srt")
                val srt = buildString {
                    subtitles.sortedBy { it.startMs }.forEachIndexed { idx, item ->
                        appendLine(idx + 1)
                        appendLine("${formatSrtTime(item.startMs)} --> ${formatSrtTime(item.endMs)}")
                        appendLine(item.text.trim())
                        appendLine()
                    }
                }
                file.writeText(srt, Charsets.UTF_8)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(share, "Share SRT Captions").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                Result.success(file)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun formatSrtTime(ms: Long): String {
        val totalMs = ms.coerceAtLeast(0L)
        val h = totalMs / 3_600_000L
        val m = (totalMs % 3_600_000L) / 60_000L
        val s = (totalMs % 60_000L) / 1000L
        val milli = totalMs % 1000L
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", h, m, s, milli)
    }
}
