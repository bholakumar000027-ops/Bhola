package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.R
import com.example.data.local.ExportEntity
import com.example.data.local.JobEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.ProjectSerializer
import com.example.data.local.SettingsEntity
import com.example.data.local.StudioDao
import com.example.data.model.AspectRatioPreset
import com.example.data.model.BackgroundJob
import com.example.data.model.ClipType
import com.example.data.model.ExportRecord
import com.example.data.model.ExportResolution
import com.example.data.model.FilterPreset
import com.example.data.model.JobStatus
import com.example.data.model.JobType
import com.example.data.model.MediaClip
import com.example.data.model.StudioSettings
import com.example.data.model.SubtitleItem
import com.example.data.model.TemplateItem
import com.example.data.model.TextAnimation
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoCodec
import com.example.data.model.VideoEffects
import com.example.data.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ProjectRepository(
    private val context: Context,
    private val dao: StudioDao
) {
    val projects: Flow<List<VideoProject>> = dao.observeProjects().map { list ->
        list.mapNotNull { entity ->
            runCatching { ProjectSerializer.fromJson(entity.payloadJson) }.getOrNull()
        }
    }

    val jobs: Flow<List<BackgroundJob>> = dao.observeJobs().map { list ->
        list.map { it.toDomain() }
    }

    val exports: Flow<List<ExportRecord>> = dao.observeExports().map { list ->
        list.map { it.toDomain() }
    }

    val settings: Flow<StudioSettings> = dao.observeSettings().map { entity ->
        entity?.toDomain() ?: StudioSettings()
    }

    val starterTemplates: List<TemplateItem> = listOf(
        TemplateItem(
            id = "tpl_neon_cinema",
            title = "Neon Cinema Reel",
            category = "Cinematic",
            aspectRatio = AspectRatioPreset.PORTRAIT_9_16,
            durationSec = 9,
            filterPreset = FilterPreset.NEON_CYBER,
            drawableName = "img_template_cinema",
            isProBadge = false,
            tagline = "Anamorphic rain & violet glow vertical reel",
            starterOverlay = "MIDNIGHT CITY"
        ),
        TemplateItem(
            id = "tpl_alpine_travel",
            title = "Alpine Travel Montage",
            category = "Travel",
            aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
            durationSec = 12,
            filterPreset = FilterPreset.GOLDEN_HOUR,
            drawableName = "img_template_travel",
            isProBadge = false,
            tagline = "Sweeping peaks & warm documentary pacing",
            starterOverlay = "ABOVE THE CLOUDS"
        ),
        TemplateItem(
            id = "tpl_fashion_drop",
            title = "Editorial Fashion Drop",
            category = "Fashion",
            aspectRatio = AspectRatioPreset.PORTRAIT_9_16,
            durationSec = 8,
            filterPreset = FilterPreset.CINEMATIC,
            drawableName = "img_template_fashion",
            isProBadge = true,
            tagline = "High-contrast magenta & cyan rim look",
            starterOverlay = "NEW COLLECTION"
        ),
        TemplateItem(
            id = "tpl_promo_square",
            title = "Studio Promo Cut",
            category = "Commercial",
            aspectRatio = AspectRatioPreset.SQUARE_1_1,
            durationSec = 10,
            filterPreset = FilterPreset.VIVID_POP,
            drawableName = "img_hero_studio",
            isProBadge = false,
            tagline = "Crisp square teaser ready for social feeds",
            starterOverlay = "CREATE IDEAS"
        ),
        TemplateItem(
            id = "tpl_hindi_story",
            title = "Hindi Story Voiceover",
            category = "Story",
            aspectRatio = AspectRatioPreset.PORTRAIT_9_16,
            durationSec = 10,
            filterPreset = FilterPreset.SOFT_DREAM,
            drawableName = "img_template_travel",
            isProBadge = false,
            tagline = "Vertical narrative layout with caption track",
            starterOverlay = "कहानी शुरू"
        )
    )

    suspend fun seedInitialProjectsIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.countProjects() == 0) {
            val cinemaUri = materializeDrawableAsFile("img_template_cinema").toString()
            val travelUri = materializeDrawableAsFile("img_template_travel").toString()
            val fashionUri = materializeDrawableAsFile("img_template_fashion").toString()

            val project1 = VideoProject(
                title = "Neon Tokyo Teaser",
                aspectRatio = AspectRatioPreset.PORTRAIT_9_16,
                clips = listOf(
                    MediaClip(
                        name = "Rainy Boulevard",
                        uri = cinemaUri,
                        type = ClipType.IMAGE,
                        sourceDurationMs = 4500L,
                        trimEndMs = 4500L,
                        kenBurnsEnabled = true,
                        transitionAfter = TransitionType.DISSOLVE,
                        fallbackDrawableName = "img_template_cinema"
                    ),
                    MediaClip(
                        name = "Editorial Silhouette",
                        uri = fashionUri,
                        type = ClipType.IMAGE,
                        sourceDurationMs = 4000L,
                        trimEndMs = 4000L,
                        kenBurnsEnabled = true,
                        transitionAfter = TransitionType.FADE,
                        fallbackDrawableName = "img_template_fashion"
                    )
                ),
                textOverlays = listOf(
                    TextOverlay(
                        text = "AFTER MIDNIGHT",
                        startMs = 200L,
                        durationMs = 3500L,
                        fontSizeSp = 28f,
                        animation = TextAnimation.FADE_IN
                    )
                ),
                subtitles = listOf(
                    SubtitleItem(startMs = 0L, endMs = 4200L, text = "Every light tells a story after dark."),
                    SubtitleItem(startMs = 4400L, endMs = 8200L, text = "Edited on-device with AI Video Editor.")
                ),
                effects = VideoEffects(
                    preset = FilterPreset.NEON_CYBER,
                    brightness = FilterPreset.NEON_CYBER.brightness,
                    contrast = FilterPreset.NEON_CYBER.contrast,
                    saturation = FilterPreset.NEON_CYBER.saturation,
                    vignette = FilterPreset.NEON_CYBER.vignette,
                    glow = FilterPreset.NEON_CYBER.glow
                ),
                status = "Draft",
                thumbnailDrawable = "img_template_cinema"
            )

            val project2 = VideoProject(
                title = "Alpine Summit Reel",
                aspectRatio = AspectRatioPreset.LANDSCAPE_16_9,
                clips = listOf(
                    MediaClip(
                        name = "Golden Peaks",
                        uri = travelUri,
                        type = ClipType.IMAGE,
                        sourceDurationMs = 5000L,
                        trimEndMs = 5000L,
                        kenBurnsEnabled = true,
                        transitionAfter = TransitionType.CROSSFADE,
                        fallbackDrawableName = "img_template_travel"
                    )
                ),
                textOverlays = listOf(
                    TextOverlay(
                        text = "ABOVE THE CLOUDS",
                        startMs = 300L,
                        durationMs = 4000L,
                        fontSizeSp = 26f,
                        positionY = 0.25f
                    )
                ),
                effects = VideoEffects(
                    preset = FilterPreset.GOLDEN_HOUR,
                    brightness = FilterPreset.GOLDEN_HOUR.brightness,
                    contrast = FilterPreset.GOLDEN_HOUR.contrast,
                    saturation = FilterPreset.GOLDEN_HOUR.saturation,
                    vignette = FilterPreset.GOLDEN_HOUR.vignette
                ),
                status = "Draft",
                thumbnailDrawable = "img_template_travel"
            )

            saveProject(project1)
            saveProject(project2)
        }
        if (dao.getSettings() == null) {
            dao.upsertSettings(StudioSettings().toEntity())
        }
    }

    suspend fun materializeDrawableAsFile(drawableName: String): Uri = withContext(Dispatchers.IO) {
        val mediaDir = File(context.filesDir, "media").apply { mkdirs() }
        val target = File(mediaDir, "$drawableName.jpg")
        if (!target.exists() || target.length() == 0L) {
            val resId = when (drawableName) {
                "img_template_travel" -> R.drawable.img_template_travel
                "img_template_fashion" -> R.drawable.img_template_fashion
                "img_hero_studio" -> R.drawable.img_hero_studio
                else -> R.drawable.img_template_cinema
            }
            val bitmap = BitmapFactory.decodeResource(context.resources, resId)
            FileOutputStream(target).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            bitmap.recycle()
        }
        Uri.fromFile(target)
    }

    suspend fun createProjectFromTemplate(template: TemplateItem): VideoProject = withContext(Dispatchers.IO) {
        val primaryUri = materializeDrawableAsFile(template.drawableName).toString()
        val secondaryDrawable = when (template.drawableName) {
            "img_template_cinema" -> "img_template_fashion"
            "img_template_travel" -> "img_hero_studio"
            else -> "img_template_cinema"
        }
        val secondaryUri = materializeDrawableAsFile(secondaryDrawable).toString()
        val halfMs = (template.durationSec * 1000L) / 2L

        val project = VideoProject(
            title = template.title,
            aspectRatio = template.aspectRatio,
            clips = listOf(
                MediaClip(
                    name = "${template.category} Scene 1",
                    uri = primaryUri,
                    type = ClipType.IMAGE,
                    sourceDurationMs = halfMs,
                    trimEndMs = halfMs,
                    kenBurnsEnabled = true,
                    transitionAfter = TransitionType.DISSOLVE,
                    fallbackDrawableName = template.drawableName
                ),
                MediaClip(
                    name = "${template.category} Scene 2",
                    uri = secondaryUri,
                    type = ClipType.IMAGE,
                    sourceDurationMs = halfMs,
                    trimEndMs = halfMs,
                    kenBurnsEnabled = true,
                    transitionAfter = TransitionType.FADE,
                    fallbackDrawableName = secondaryDrawable
                )
            ),
            textOverlays = listOf(
                TextOverlay(
                    text = template.starterOverlay,
                    startMs = 200L,
                    durationMs = 3500L,
                    fontSizeSp = 28f,
                    animation = TextAnimation.POP
                )
            ),
            effects = VideoEffects(
                preset = template.filterPreset,
                brightness = template.filterPreset.brightness,
                contrast = template.filterPreset.contrast,
                saturation = template.filterPreset.saturation,
                vignette = template.filterPreset.vignette,
                glow = template.filterPreset.glow,
                sharpen = template.filterPreset.sharpen,
                blur = template.filterPreset.blur
            ),
            thumbnailDrawable = template.drawableName
        )
        saveProject(project)
        project
    }

    suspend fun saveProject(project: VideoProject) = withContext(Dispatchers.IO) {
        val updated = project.copy(updatedAtMs = System.currentTimeMillis())
        dao.upsertProject(
            ProjectEntity(
                id = updated.id,
                title = updated.title,
                status = updated.status,
                aspectRatioName = updated.aspectRatio.name,
                totalDurationMs = updated.totalDurationMs,
                thumbnailDrawable = updated.thumbnailDrawable,
                payloadJson = ProjectSerializer.toJson(updated),
                version = updated.version,
                updatedAtMs = updated.updatedAtMs
            )
        )
    }

    suspend fun duplicateProject(project: VideoProject): VideoProject {
        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            title = "${project.title} (Copy)",
            status = "Draft",
            updatedAtMs = System.currentTimeMillis()
        )
        saveProject(copy)
        return copy
    }

    suspend fun deleteProject(projectId: String) = withContext(Dispatchers.IO) {
        dao.deleteProjectById(projectId)
    }

    suspend fun saveJob(job: BackgroundJob) = withContext(Dispatchers.IO) {
        dao.upsertJob(job.toEntity())
    }

    suspend fun deleteJob(jobId: String) = withContext(Dispatchers.IO) {
        dao.deleteJobById(jobId)
    }

    suspend fun saveExportRecord(record: ExportRecord) = withContext(Dispatchers.IO) {
        dao.upsertExport(record.toEntity())
    }

    suspend fun deleteExportRecord(record: ExportRecord) = withContext(Dispatchers.IO) {
        runCatching { File(record.filePath).delete() }
        dao.deleteExportById(record.id)
    }

    suspend fun saveSettings(settings: StudioSettings) = withContext(Dispatchers.IO) {
        dao.upsertSettings(settings.toEntity())
    }

    suspend fun computeStorageBytes(): Long = withContext(Dispatchers.IO) {
        val dirs = listOf(
            File(context.filesDir, "exports"),
            File(context.filesDir, "audio"),
            File(context.filesDir, "media"),
            context.cacheDir
        )
        dirs.sumOf { dir ->
            if (!dir.exists()) 0L
            else dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
    }

    suspend fun clearTempCache(): Long = withContext(Dispatchers.IO) {
        var cleared = 0L
        context.cacheDir.walkTopDown().filter { it.isFile }.forEach { file ->
            val len = file.length()
            if (file.delete()) cleared += len
        }
        cleared
    }

    private fun JobEntity.toDomain() = BackgroundJob(
        id = id,
        type = enumValues<JobType>().firstOrNull { it.name == typeName } ?: JobType.TEXT_TO_VIDEO,
        title = title,
        detail = detail,
        status = enumValues<JobStatus>().firstOrNull { it.name == statusName } ?: JobStatus.FAILED,
        progressPercent = progressPercent,
        outputRef = outputRef,
        errorMessage = errorMessage,
        createdAtMs = createdAtMs
    )

    private fun BackgroundJob.toEntity() = JobEntity(
        id = id,
        typeName = type.name,
        title = title,
        detail = detail,
        statusName = status.name,
        progressPercent = progressPercent,
        outputRef = outputRef,
        errorMessage = errorMessage,
        createdAtMs = createdAtMs
    )

    private fun ExportEntity.toDomain() = ExportRecord(
        id = id,
        projectId = projectId,
        projectTitle = projectTitle,
        filePath = filePath,
        fileSizeBytes = fileSizeBytes,
        resolutionLabel = resolutionLabel,
        codecLabel = codecLabel,
        fps = fps,
        durationMs = durationMs,
        createdAtMs = createdAtMs
    )

    private fun ExportRecord.toEntity() = ExportEntity(
        id = id,
        projectId = projectId,
        projectTitle = projectTitle,
        filePath = filePath,
        fileSizeBytes = fileSizeBytes,
        resolutionLabel = resolutionLabel,
        codecLabel = codecLabel,
        fps = fps,
        durationMs = durationMs,
        createdAtMs = createdAtMs
    )

    private fun SettingsEntity.toDomain() = StudioSettings(
        userName = userName,
        planTier = planTier,
        creditsRemaining = creditsRemaining,
        onboardingCompleted = onboardingCompleted,
        liteEditingMode = liteEditingMode,
        autosaveEnabled = autosaveEnabled,
        defaultResolution = enumValues<ExportResolution>().firstOrNull { it.name == defaultResolutionName } ?: ExportResolution.FHD_1080,
        defaultCodec = enumValues<VideoCodec>().firstOrNull { it.name == defaultCodecName } ?: VideoCodec.H264,
        defaultFps = defaultFps
    )

    private fun StudioSettings.toEntity() = SettingsEntity(
        id = 1,
        userName = userName,
        planTier = planTier,
        creditsRemaining = creditsRemaining,
        onboardingCompleted = onboardingCompleted,
        liteEditingMode = liteEditingMode,
        autosaveEnabled = autosaveEnabled,
        defaultResolutionName = defaultResolution.name,
        defaultCodecName = defaultCodec.name,
        defaultFps = defaultFps
    )
}
