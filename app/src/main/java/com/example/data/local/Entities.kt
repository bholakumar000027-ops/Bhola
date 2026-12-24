package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val status: String,
    val aspectRatioName: String,
    val totalDurationMs: Long,
    val thumbnailDrawable: String,
    val payloadJson: String,
    val version: Int,
    val updatedAtMs: Long
)

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey val id: String,
    val typeName: String,
    val title: String,
    val detail: String,
    val statusName: String,
    val progressPercent: Int,
    val outputRef: String?,
    val errorMessage: String?,
    val createdAtMs: Long
)

@Entity(tableName = "exports")
data class ExportEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val projectTitle: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val resolutionLabel: String,
    val codecLabel: String,
    val fps: Int,
    val durationMs: Long,
    val createdAtMs: Long
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val userName: String,
    val planTier: String,
    val creditsRemaining: Int,
    val onboardingCompleted: Boolean,
    val liteEditingMode: Boolean,
    val autosaveEnabled: Boolean,
    val defaultResolutionName: String,
    val defaultCodecName: String,
    val defaultFps: Int
)
