package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.VideoSettings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StudioAsyncImage
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandGradient
import com.example.ui.theme.BrandMagenta
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.StudioBackground
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.82f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow)) }
        launch { alpha.animateTo(1f) }
        delay(1200L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground)
    ) {
        StudioAsyncImage(
            model = R.drawable.img_hero_studio,
            fallbackDrawable = R.drawable.img_hero_studio,
            contentDescription = "Studio splash backdrop",
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.38f),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            StudioBackground.copy(alpha = 0.4f),
                            StudioBackground.copy(alpha = 0.85f),
                            StudioBackground
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BrandLogoMark(sizeDp = 96)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "AI VIDEO EDITOR",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create Videos. Bring Ideas to Life.",
                style = MaterialTheme.typography.bodyLarge,
                color = BrandCyan,
                textAlign = TextAlign.Center
            )
        }
    }
}

private data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val imageRes: Int,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val pages = remember {
        listOf(
            OnboardingPage(
                title = "Edit Multi-Track Like a Pro",
                subtitle = "Import clips with zero-permission Photo Picker, trim, split, color grade, add transitions, text, and export real MP4s via Media3.",
                imageRes = R.drawable.img_template_cinema,
                icon = Icons.Rounded.VideoSettings,
                accent = BrandViolet
            ),
            OnboardingPage(
                title = "Voiceover, Captions & Reels",
                subtitle = "Synthesize real English & Hindi WAV narration, author timestamped SRT subtitles, and build 9:16 vertical Reels & slideshows in minutes.",
                imageRes = R.drawable.img_template_fashion,
                icon = Icons.Rounded.GraphicEq,
                accent = BrandMagenta
            ),
            OnboardingPage(
                title = "AI-Ready Creative Studio",
                subtitle = "Draft storyboards, prompt enhancements, and structured edit plans locally. Enable Firebase AI Logic anytime for live Gemini generation.",
                imageRes = R.drawable.img_template_travel,
                icon = Icons.Rounded.AutoAwesome,
                accent = BrandCyan
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandLogoMark(sizeDp = 32)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "AI VIDEO EDITOR",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("onboarding_skip_button")
                ) {
                    Text("Skip", color = TextMuted)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        color = StudioCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                    ) {
                        Box {
                            StudioAsyncImage(
                                model = page.imageRes,
                                fallbackDrawable = page.imageRes,
                                contentDescription = page.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, StudioBackground.copy(alpha = 0.8f))
                                        )
                                    )
                            )
                            Surface(
                                shape = CircleShape,
                                color = page.accent.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, page.accent),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(18.dp)
                                    .size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = page.icon,
                                        contentDescription = null,
                                        tint = page.accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = page.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) BrandGradient
                                    else Brush.horizontalGradient(listOf(StudioBorder, StudioBorder))
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
                val isLast = pagerState.currentPage == pages.lastIndex
                GradientActionButton(
                    text = if (isLast) "Enter Studio" else "Next",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_next_button"),
                    onClick = {
                        if (isLast) onComplete()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                )
            }
        }
    }
}
