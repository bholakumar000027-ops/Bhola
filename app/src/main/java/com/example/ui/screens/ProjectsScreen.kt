package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TemplateItem
import com.example.data.model.VideoProject
import com.example.ui.components.EmptyStudioCard
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.components.StudioBadge
import com.example.ui.components.drawableResForName
import com.example.ui.components.formatTimecode
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProjectsScreen(
    projects: List<VideoProject>,
    templates: List<TemplateItem>,
    initialFilter: String = "All",
    onCreateNew: () -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onRenameProject: (VideoProject, String) -> Unit,
    onDuplicateProject: (VideoProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onExportProject: (VideoProject) -> Unit,
    onUseTemplate: (TemplateItem) -> Unit
) {
    var selectedFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var renameTarget by remember { mutableStateOf<VideoProject?>(null) }
    var renameText by remember { mutableStateOf("") }

    val filters = listOf("All", "Drafts", "Exported", "Templates")
    val filteredProjects = when (selectedFilter) {
        "Drafts" -> projects.filter { it.status == "Draft" }
        "Exported" -> projects.filter { it.status == "Exported" }
        else -> projects
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Projects & Templates", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text("${projects.size} saved locally on device", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
                GradientActionButton(
                    text = "New",
                    icon = Icons.Rounded.Add,
                    onClick = onCreateNew,
                    modifier = Modifier.testTag("projects_create_btn")
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { label ->
                    val selected = selectedFilter == label
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = label },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandViolet.copy(alpha = 0.25f),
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

        if (selectedFilter == "Templates") {
            items(templates, key = { it.id }) { tpl ->
                Surface(
                    onClick = { onUseTemplate(tpl) },
                    shape = RoundedCornerShape(18.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudioAsyncImage(
                            model = drawableResForName(tpl.drawableName),
                            fallbackDrawable = drawableResForName(tpl.drawableName),
                            contentDescription = tpl.title,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StudioBadge(text = tpl.aspectRatio.label, tint = BrandCyan)
                                StudioBadge(text = "${tpl.durationSec}s", tint = BrandViolet)
                                if (tpl.isProBadge) StudioBadge(text = "PRO", tint = BrandMagenta)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(tpl.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(tpl.tagline, style = MaterialTheme.typography.bodyMedium, color = TextMuted, maxLines = 2)
                        }
                        Icon(Icons.Rounded.Style, contentDescription = "Use template", tint = BrandCyan)
                    }
                }
            }
        } else if (filteredProjects.isEmpty()) {
            item {
                EmptyStudioCard(
                    title = "No ${selectedFilter.lowercase()} projects",
                    subtitle = "Start from scratch or launch a curated starter template to edit real clips.",
                    actionLabel = "Create Project",
                    onAction = onCreateNew,
                    icon = Icons.Rounded.MovieFilter
                )
            }
        } else {
            items(filteredProjects, key = { it.id }) { project ->
                var menuExpanded by remember { mutableStateOf(false) }
                Surface(
                    onClick = { onOpenProject(project) },
                    shape = RoundedCornerShape(18.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val thumb = project.clips.firstOrNull()?.uri?.takeIf { it.isNotBlank() }
                            ?: drawableResForName(project.thumbnailDrawable)
                        StudioAsyncImage(
                            model = thumb,
                            fallbackDrawable = drawableResForName(project.thumbnailDrawable),
                            contentDescription = project.title,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StudioBadge(
                                    text = project.status,
                                    tint = if (project.status == "Exported") StatusSuccess else BrandViolet
                                )
                                StudioBadge(text = project.aspectRatio.label, tint = BrandCyan)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatTimecode(project.totalDurationMs)} • ${project.clips.size} clips • ${project.audioTracks.size} audio • v${project.version}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Project actions", tint = TextMuted)
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Open in Editor") },
                                    leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenProject(project)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Rename") },
                                    leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null) },
                                    onClick = {
                                        menuExpanded = false
                                        renameText = project.title
                                        renameTarget = project
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Duplicate") },
                                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onDuplicateProject(project)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Export MP4") },
                                    leadingIcon = { Icon(Icons.Rounded.FileDownload, null) },
                                    onClick = {
                                        menuExpanded = false
                                        onExportProject(project)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete", color = StatusError) },
                                    leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = StatusError) },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteProject(project.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Project") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Project title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRenameProject(target, renameText)
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }
}
