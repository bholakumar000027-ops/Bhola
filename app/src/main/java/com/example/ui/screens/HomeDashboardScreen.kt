package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ExportRecord
import com.example.data.model.StudioSettings
import com.example.data.model.TemplateItem
import com.example.data.model.VideoProject
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioSectionHeader
import com.example.ui.components.drawableResForName
import com.example.ui.components.formatFileSize
import com.example.ui.components.formatTimecode
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class StudioToolTarget {
    TEXT_TO_VIDEO, IMAGE_TO_VIDEO, VIDEO_EDITOR, REELS_MAKER, SLIDESHOW, VOICEOVER, ENHANCE, TEMPLATES
}

@Composable
fun HomeDashboardScreen(
    projects: List<VideoProject>,
    exports: List<ExportRecord>,
    templates: List<TemplateItem>,
    settings: StudioSettings,
    storageBytes: Long,
    onCreateNewProject: () -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onSelectTemplate: (TemplateItem) -> Unit,
    onNavigateTool: (StudioToolTarget) -> Unit,
    onOpenProjectsTab: () -> Unit,
    onOpenExportsTab: () -> Unit,
    onOpenSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Branded Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandLogoMark(sizeDp = 40)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AI VIDEO EDITOR",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Create Videos. Bring Ideas to Life.",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandCyan
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioBadge(
                        text = "${settings.creditsRemaining} CR",
                        tint = BrandViolet,
                        icon = Icons.Rounded.AutoAwesome
                    )
                    Surface(
                        onClick = onOpenSettings,
                        shape = CircleShape,
                        color = StudioCard,
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Profile and settings",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, StudioBorder),
                color = StudioCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    StudioAsyncImage(
                        model = R.drawable.img_hero_studio,
                        fallbackDrawable = R.drawable.img_hero_studio,
                        contentDescription = "AI Video Editor Studio hero banner",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        StudioBackground.copy(alpha = 0.94f),
                                        StudioBackground.copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StudioBadge(text = settings.planTier, tint = BrandMagenta)
                            StudioBadge(text = "MEDIA3 ENGINE", tint = StatusSuccess)
                        }
                        Column {
                            Text(
                                text = "Craft Cinema\nFrom Your Pocket",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Multi-track edits, TTS voiceovers, captions & real MP4 export.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 2
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GradientActionButton(
                                text = "New Project",
                                icon = Icons.Rounded.Add,
                                onClick = onCreateNewProject,
                                modifier = Modifier.testTag("home_new_project_btn")
                            )
                            Surface(
                                onClick = { onNavigateTool(StudioToolTarget.VIDEO_EDITOR) },
                                shape = RoundedCornerShape(14.dp),
                                color = StudioCardElevated.copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, StudioBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_open_editor_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.MovieCreation, null, tint = BrandCyan, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Editor", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Concise Firebase AI notice
        item {
            AiNoticeBanner()
        }

        // Quick Create Tools Grid
        item {
            StudioSectionHeader(title = "Creative Tools")
            Spacer(modifier = Modifier.height(12.dp))
            val tools = listOf(
                Triple("Text to Video", Icons.Rounded.TextFields, StudioToolTarget.TEXT_TO_VIDEO) to BrandViolet,
                Triple("Image to Video", Icons.Rounded.Image, StudioToolTarget.IMAGE_TO_VIDEO) to BrandCyan,
                Triple("AI Reels Maker", Icons.Rounded.Smartphone, StudioToolTarget.REELS_MAKER) to BrandMagenta,
                Triple("Slideshow", Icons.Rounded.Collections, StudioToolTarget.SLIDESHOW) to Color(0xFF38BDF8),
                Triple("Voiceover", Icons.Rounded.GraphicEq, StudioToolTarget.VOICEOVER) to Color(0xFF34D399),
                Triple("BG & Enhance", Icons.Rounded.AutoFixHigh, StudioToolTarget.ENHANCE) to Color(0xFFF59E0B),
                Triple("Captions / SRT", Icons.Rounded.ClosedCaption, StudioToolTarget.VIDEO_EDITOR) to Color(0xFFA78BFA),
                Triple("Templates", Icons.Rounded.Style, StudioToolTarget.TEMPLATES) to Color(0xFFF472B6)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tools.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (info, accent) ->
                            val (label, icon, target) = info
                            Surface(
                                onClick = { onNavigateTool(target) },
                                shape = RoundedCornerShape(16.dp),
                                color = StudioCard,
                                border = BorderStroke(1.dp, StudioBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Storage & Export Metrics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storage, null, tint = BrandCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Local Storage", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatFileSize(storageBytes),
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFont),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val ratio = (storageBytes / (250f * 1024f * 1024f)).coerceIn(0.03f, 1f)
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = BrandCyan,
                            trackColor = StudioBorder
                        )
                    }
                }
                Surface(
                    onClick = onOpenExportsTab,
                    shape = RoundedCornerShape(18.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DownloadDone, null, tint = StatusSuccess, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Exports", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${exports.size} MP4",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFont),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${projects.count { it.status == "Draft" }} drafts saved",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Recent Projects
        item {
            StudioSectionHeader(
                title = "Recent Projects",
                actionLabel = "See All",
                onAction = onOpenProjectsTab
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (projects.isEmpty()) {
                Text(
                    text = "No projects yet. Create a new project or pick a template below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(projects.take(6), key = { it.id }) { project ->
                        Surface(
                            onClick = { onOpenProject(project) },
                            shape = RoundedCornerShape(18.dp),
                            color = StudioCard,
                            border = BorderStroke(1.dp, StudioBorder),
                            modifier = Modifier.width(210.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                ) {
                                    val thumbModel = project.clips.firstOrNull()?.uri?.takeIf { it.isNotBlank() }
                                        ?: drawableResForName(project.thumbnailDrawable)
                                    StudioAsyncImage(
                                        model = thumbModel,
                                        fallbackDrawable = drawableResForName(project.thumbnailDrawable),
                                        contentDescription = project.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, StudioBackground.copy(alpha = 0.72f))
                                                )
                                            )
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = StudioBackground.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.PlayArrow, null, tint = TextPrimary)
                                        }
                                    }
                                    StudioBadge(
                                        text = project.aspectRatio.label,
                                        tint = BrandCyan,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                    )
                                    StudioBadge(
                                        text = formatTimecode(project.totalDurationMs),
                                        tint = TextPrimary,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                    )
                                }
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${project.status} • ${project.clips.size} clips • ${project.effects.preset.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Featured Templates
        item {
            StudioSectionHeader(
                title = "Starter Templates",
                actionLabel = "Gallery",
                onAction = { onNavigateTool(StudioToolTarget.TEMPLATES) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(templates, key = { it.id }) { tpl ->
                    Surface(
                        onClick = { onSelectTemplate(tpl) },
                        shape = RoundedCornerShape(18.dp),
                        color = StudioCard,
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.width(176.dp)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            ) {
                                StudioAsyncImage(
                                    model = drawableResForName(tpl.drawableName),
                                    fallbackDrawable = drawableResForName(tpl.drawableName),
                                    contentDescription = tpl.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (tpl.isProBadge) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandAccentGradient)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("PRO", style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                                StudioBadge(
                                    text = tpl.aspectRatio.label,
                                    tint = BrandViolet,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(8.dp)
                                )
                            }
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = tpl.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${tpl.category} • ${tpl.durationSec}s",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
