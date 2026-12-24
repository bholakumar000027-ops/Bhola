package com.example.data.local

import com.example.data.model.AspectRatioPreset
import com.example.data.model.AudioTrackClip
import com.example.data.model.CaptionStyle
import com.example.data.model.ClipType
import com.example.data.model.ExportResolution
import com.example.data.model.ExportSettings
import com.example.data.model.FilterPreset
import com.example.data.model.MediaClip
import com.example.data.model.SubtitleItem
import com.example.data.model.TextAnimation
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoCodec
import com.example.data.model.VideoEffects
import com.example.data.model.VideoProject
import org.json.JSONArray
import org.json.JSONObject

object ProjectSerializer {
    fun toJson(project: VideoProject): String {
        val root = JSONObject()
        root.put("id", project.id)
        root.put("title", project.title)
        root.put("version", project.version)
        root.put("aspectRatio", project.aspectRatio.name)
        root.put("fps", project.fps)
        root.put("captionStyle", project.captionStyle.name)
        root.put("status", project.status)
        root.put("thumbnailDrawable", project.thumbnailDrawable)
        root.put("updatedAtMs", project.updatedAtMs)

        val effects = JSONObject().apply {
            put("preset", project.effects.preset.name)
            put("brightness", project.effects.brightness.toDouble())
            put("contrast", project.effects.contrast.toDouble())
            put("saturation", project.effects.saturation.toDouble())
            put("vignette", project.effects.vignette.toDouble())
            put("glow", project.effects.glow.toDouble())
            put("sharpen", project.effects.sharpen.toDouble())
            put("blur", project.effects.blur.toDouble())
        }
        root.put("effects", effects)

        val exportObj = JSONObject().apply {
            put("resolution", project.exportSettings.resolution.name)
            put("codec", project.exportSettings.codec.name)
            put("fps", project.exportSettings.fps)
            put("bitrateMbps", project.exportSettings.bitrateMbps)
            put("burnInCaptions", project.exportSettings.burnInCaptions)
        }
        root.put("exportSettings", exportObj)

        val clipsArr = JSONArray()
        project.clips.forEach { clip ->
            clipsArr.put(
                JSONObject().apply {
                    put("id", clip.id)
                    put("name", clip.name)
                    put("uri", clip.uri)
                    put("type", clip.type.name)
                    put("sourceDurationMs", clip.sourceDurationMs)
                    put("trimStartMs", clip.trimStartMs)
                    put("trimEndMs", clip.trimEndMs)
                    put("speed", clip.speed.toDouble())
                    put("volume", clip.volume.toDouble())
                    put("isMuted", clip.isMuted)
                    put("isReversed", clip.isReversed)
                    put("isFreezeFrame", clip.isFreezeFrame)
                    put("rotationDegrees", clip.rotationDegrees)
                    put("cropScale", clip.cropScale.toDouble())
                    put("kenBurnsEnabled", clip.kenBurnsEnabled)
                    put("transitionAfter", clip.transitionAfter.name)
                    if (clip.fallbackDrawableName != null) {
                        put("fallbackDrawableName", clip.fallbackDrawableName)
                    }
                }
            )
        }
        root.put("clips", clipsArr)

        val audioArr = JSONArray()
        project.audioTracks.forEach { audio ->
            audioArr.put(
                JSONObject().apply {
                    put("id", audio.id)
                    put("name", audio.name)
                    put("uri", audio.uri)
                    put("startMs", audio.startMs)
                    put("durationMs", audio.durationMs)
                    put("volume", audio.volume.toDouble())
                    put("fadeInMs", audio.fadeInMs)
                    put("fadeOutMs", audio.fadeOutMs)
                    put("isVoiceover", audio.isVoiceover)
                    put("isSyntheticVoice", audio.isSyntheticVoice)
                }
            )
        }
        root.put("audioTracks", audioArr)

        val textArr = JSONArray()
        project.textOverlays.forEach { text ->
            textArr.put(
                JSONObject().apply {
                    put("id", text.id)
                    put("text", text.text)
                    put("startMs", text.startMs)
                    put("durationMs", text.durationMs)
                    put("fontSizeSp", text.fontSizeSp.toDouble())
                    put("colorHex", text.colorHex)
                    put("hasBackground", text.hasBackground)
                    put("hasOutline", text.hasOutline)
                    put("hasShadow", text.hasShadow)
                    put("positionX", text.positionX.toDouble())
                    put("positionY", text.positionY.toDouble())
                    put("animation", text.animation.name)
                }
            )
        }
        root.put("textOverlays", textArr)

        val subsArr = JSONArray()
        project.subtitles.forEach { sub ->
            subsArr.put(
                JSONObject().apply {
                    put("id", sub.id)
                    put("startMs", sub.startMs)
                    put("endMs", sub.endMs)
                    put("text", sub.text)
                    put("language", sub.language)
                }
            )
        }
        root.put("subtitles", subsArr)
        return root.toString()
    }

    fun fromJson(json: String): VideoProject {
        val root = JSONObject(json)
        val effectsObj = root.optJSONObject("effects")
        val effects = if (effectsObj != null) {
            VideoEffects(
                preset = enumOrDefault(effectsObj.optString("preset"), FilterPreset.ORIGINAL),
                brightness = effectsObj.optDouble("brightness", 0.0).toFloat(),
                contrast = effectsObj.optDouble("contrast", 1.0).toFloat(),
                saturation = effectsObj.optDouble("saturation", 1.0).toFloat(),
                vignette = effectsObj.optDouble("vignette", 0.0).toFloat(),
                glow = effectsObj.optDouble("glow", 0.0).toFloat(),
                sharpen = effectsObj.optDouble("sharpen", 0.0).toFloat(),
                blur = effectsObj.optDouble("blur", 0.0).toFloat()
            )
        } else VideoEffects()

        val exportObj = root.optJSONObject("exportSettings")
        val exportSettings = if (exportObj != null) {
            ExportSettings(
                resolution = enumOrDefault(exportObj.optString("resolution"), ExportResolution.FHD_1080),
                codec = enumOrDefault(exportObj.optString("codec"), VideoCodec.H264),
                fps = exportObj.optInt("fps", 30),
                bitrateMbps = exportObj.optInt("bitrateMbps", 10),
                burnInCaptions = exportObj.optBoolean("burnInCaptions", true)
            )
        } else ExportSettings()

        val clips = mutableListOf<MediaClip>()
        val clipsArr = root.optJSONArray("clips") ?: JSONArray()
        for (i in 0 until clipsArr.length()) {
            val obj = clipsArr.getJSONObject(i)
            clips.add(
                MediaClip(
                    id = obj.optString("id"),
                    name = obj.optString("name", "Clip ${i + 1}"),
                    uri = obj.optString("uri"),
                    type = enumOrDefault(obj.optString("type"), ClipType.IMAGE),
                    sourceDurationMs = obj.optLong("sourceDurationMs", 5000L),
                    trimStartMs = obj.optLong("trimStartMs", 0L),
                    trimEndMs = obj.optLong("trimEndMs", 5000L),
                    speed = obj.optDouble("speed", 1.0).toFloat(),
                    volume = obj.optDouble("volume", 1.0).toFloat(),
                    isMuted = obj.optBoolean("isMuted", false),
                    isReversed = obj.optBoolean("isReversed", false),
                    isFreezeFrame = obj.optBoolean("isFreezeFrame", false),
                    rotationDegrees = obj.optInt("rotationDegrees", 0),
                    cropScale = obj.optDouble("cropScale", 1.0).toFloat(),
                    kenBurnsEnabled = obj.optBoolean("kenBurnsEnabled", false),
                    transitionAfter = enumOrDefault(obj.optString("transitionAfter"), TransitionType.NONE),
                    fallbackDrawableName = if (obj.has("fallbackDrawableName")) obj.optString("fallbackDrawableName") else null
                )
            )
        }

        val audioTracks = mutableListOf<AudioTrackClip>()
        val audioArr = root.optJSONArray("audioTracks") ?: JSONArray()
        for (i in 0 until audioArr.length()) {
            val obj = audioArr.getJSONObject(i)
            audioTracks.add(
                AudioTrackClip(
                    id = obj.optString("id"),
                    name = obj.optString("name", "Audio ${i + 1}"),
                    uri = obj.optString("uri"),
                    startMs = obj.optLong("startMs", 0L),
                    durationMs = obj.optLong("durationMs", 5000L),
                    volume = obj.optDouble("volume", 0.85).toFloat(),
                    fadeInMs = obj.optLong("fadeInMs", 400L),
                    fadeOutMs = obj.optLong("fadeOutMs", 600L),
                    isVoiceover = obj.optBoolean("isVoiceover", false),
                    isSyntheticVoice = obj.optBoolean("isSyntheticVoice", false)
                )
            )
        }

        val overlays = mutableListOf<TextOverlay>()
        val textArr = root.optJSONArray("textOverlays") ?: JSONArray()
        for (i in 0 until textArr.length()) {
            val obj = textArr.getJSONObject(i)
            overlays.add(
                TextOverlay(
                    id = obj.optString("id"),
                    text = obj.optString("text"),
                    startMs = obj.optLong("startMs", 0L),
                    durationMs = obj.optLong("durationMs", 3000L),
                    fontSizeSp = obj.optDouble("fontSizeSp", 26.0).toFloat(),
                    colorHex = obj.optLong("colorHex", 0xFFFFFFFF),
                    hasBackground = obj.optBoolean("hasBackground", true),
                    hasOutline = obj.optBoolean("hasOutline", true),
                    hasShadow = obj.optBoolean("hasShadow", true),
                    positionX = obj.optDouble("positionX", 0.5).toFloat(),
                    positionY = obj.optDouble("positionY", 0.22).toFloat(),
                    animation = enumOrDefault(obj.optString("animation"), TextAnimation.FADE_IN)
                )
            )
        }

        val subs = mutableListOf<SubtitleItem>()
        val subsArr = root.optJSONArray("subtitles") ?: JSONArray()
        for (i in 0 until subsArr.length()) {
            val obj = subsArr.getJSONObject(i)
            subs.add(
                SubtitleItem(
                    id = obj.optString("id"),
                    startMs = obj.optLong("startMs", 0L),
                    endMs = obj.optLong("endMs", 2500L),
                    text = obj.optString("text"),
                    language = obj.optString("language", "English")
                )
            )
        }

        return VideoProject(
            id = root.optString("id"),
            title = root.optString("title", "Untitled Project"),
            version = root.optInt("version", 1),
            aspectRatio = enumOrDefault(root.optString("aspectRatio"), AspectRatioPreset.PORTRAIT_9_16),
            fps = root.optInt("fps", 30),
            clips = clips,
            audioTracks = audioTracks,
            textOverlays = overlays,
            subtitles = subs,
            captionStyle = enumOrDefault(root.optString("captionStyle"), CaptionStyle.CLEAN_DARK),
            effects = effects,
            exportSettings = exportSettings,
            status = root.optString("status", "Draft"),
            thumbnailDrawable = root.optString("thumbnailDrawable", "img_template_cinema"),
            updatedAtMs = root.optLong("updatedAtMs", System.currentTimeMillis())
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, default: T): T {
        return enumValues<T>().firstOrNull { it.name == raw } ?: default
    }
}
