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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.example.data.model.ExportResolution
import com.example.data.model.StudioSettings
import com.example.data.model.VideoCodec
import com.example.ui.components.StudioBadge
import com.example.ui.components.formatFileSize
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: StudioSettings,
    storageBytes: Long,
    onBack: () -> Unit,
    onUpdateSettings: ((StudioSettings) -> StudioSettings) -> Unit,
    onClearCache: () -> Unit
) {
    var nameDraft by remember(settings.userName) { mutableStateOf(settings.userName) }
    var showSetupGuide by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = TextPrimary)
                }
                Text("Profile & Settings", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            }
        }

        // Local Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp).clip(CircleShape).background(BrandViolet.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Person, null, tint = BrandViolet, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(settings.userName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            StudioBadge("LOCAL STUDIO MODE", tint = StatusWarning, icon = Icons.Rounded.CloudOff)
                        }
                    }
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Creator display name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onUpdateSettings { it.copy(userName = nameDraft.trim().ifBlank { "Local Creator" }) } },
                        modifier = Modifier.height(48.dp)
                    ) { Text("Save Profile Name") }
                    Text(
                        "Cloud Sync, Google Sign-In, Firebase Storage, and live Gemini/Veo AI require enabling Firebase & backend providers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }

        // Subscription & Credits Overview
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = BrandMagenta)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Plan & Credits Ledger", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        StudioBadge("${settings.creditsRemaining} CR", tint = BrandCyan)
                    }
                    Text("Current Tier: ${settings.planTier} (Local preview — no billing active)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(12.dp), color = StudioBackground, border = BorderStroke(1.dp, StudioBorder), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("FREE", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                                Text("On-device editor, TTS, SRT, 720p/1080p MP4 export", color = TextMuted, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = StudioBackground, border = BorderStroke(1.dp, BrandViolet), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("PRO (Cloud)", color = BrandMagenta, style = MaterialTheme.typography.titleMedium)
                                Text("Higher Veo limits, cloud render & premium templates", color = TextMuted, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Performance & Low-End Device Optimization
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Speed, null, tint = BrandCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Performance & Defaults", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lite Editing Mode", color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text("Reduces preview blur/motion for smooth low-end device performance", color = TextMuted, style = MaterialTheme.typography.labelMedium)
                        }
                        Switch(
                            checked = settings.liteEditingMode,
                            onCheckedChange = { on -> onUpdateSettings { it.copy(liteEditingMode = on) } }
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Timeline Autosave", color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.autosaveEnabled,
                            onCheckedChange = { on -> onUpdateSettings { it.copy(autosaveEnabled = on) } }
                        )
                    }
                    Text("Default Export Resolution", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ExportResolution.HD_720, ExportResolution.FHD_1080).forEach { res ->
                            FilterChip(
                                selected = settings.defaultResolution == res,
                                onClick = { onUpdateSettings { it.copy(defaultResolution = res) } },
                                label = { Text(res.label) },
                                modifier = Modifier.height(44.dp)
                            )
                        }
                    }
                    Text("Default Codec", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VideoCodec.entries.forEach { c ->
                            FilterChip(
                                selected = settings.defaultCodec == c,
                                onClick = { onUpdateSettings { it.copy(defaultCodec = c) } },
                                label = { Text(c.label) },
                                modifier = Modifier.height(44.dp)
                            )
                        }
                    }
                }
            }
        }

        // Storage & Architecture Guide
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = StudioCard,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("App Storage: ${formatFileSize(storageBytes)}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    OutlinedButton(onClick = onClearCache, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Rounded.CleaningServices, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear Temporary Cache")
                    }
                    OutlinedButton(onClick = { showSetupGuide = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Rounded.Security, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cloud & Provider Setup Guide")
                    }
                }
            }
        }
    }

    if (showSetupGuide) {
        AlertDialog(
            onDismissRequest = { showSetupGuide = false },
            title = { Text("Cloud & AI Provider Notes") },
            text = {
                Text(
                    "• On-Device Working Now: Room project persistence, Photo Picker media import, Media3 ExoPlayer preview, Media3 Transformer MP4 export (H.264/H.265), Gallery saving, FileProvider sharing, Android TTS .WAV voiceovers, and .SRT caption export.\n\n" +
                        "• Requires Firebase Setup: Live Gemini prompt/EDL/script generation (via Firebase AI Logic + App Check), Google Sign-In, and cross-device Firestore sync.\n\n" +
                        "• Requires Cloud Provider: Text-to-Video (Veo), Image-to-Video animation, AI background removal, upscaling, and cloud rendering queue."
                )
            },
            confirmButton = {
                TextButton(onClick = { showSetupGuide = false }) { Text("Got It") }
            }
        )
    }
}
