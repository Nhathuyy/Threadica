package com.example.ui.components

import android.net.Uri
import android.widget.VideoView
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.contracts.AppLanguage
import com.example.i18n.ThreadicaStrings
import com.example.ui.theme.CodeMetaStyle

/**
 * Renders either an actual Android VideoView (when a playable videoUrl is provided and loads cleanly)
 * or an interactive Ken-Burns Video Showcase Reel fallback for offline/demo cards with duration > 0.
 */
@Composable
fun DiscoveryVideoMediaLayer(
    @DrawableRes fallbackImageRes: Int,
    imageAlt: String,
    videoUrl: String?,
    durationSec: Int,
    sourceLabel: String?,
    isPlaying: Boolean,
    isMuted: Boolean,
    modifier: Modifier = Modifier
) {
    var nativeVideoFailed by remember(videoUrl) { mutableStateOf(videoUrl.isNullOrBlank()) }
    var nativeVideoReady by remember(videoUrl) { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "videoReel")
    val reelProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (durationSec.coerceIn(6, 30) * 1000), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "videoTimeline"
    )
    val motionScale by transition.animateFloat(
        initialValue = 1.03f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "videoZoom"
    )
    val motionPanX by transition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "videoPan"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Fallback animated motion reel (always underneath so there's never a black frame)
        Image(
            painter = painterResource(id = fallbackImageRes),
            contentDescription = imageAlt,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (isPlaying) {
                        scaleX = motionScale
                        scaleY = motionScale
                        translationX = motionPanX
                    }
                }
        )

        // Attempt native VideoView when videoUrl is provided
        if (!videoUrl.isNullOrBlank() && !nativeVideoFailed) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.parse(videoUrl))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            val vol = if (isMuted) 0f else 1f
                            mp.setVolume(vol, vol)
                            nativeVideoReady = true
                            if (isPlaying) start()
                        }
                        setOnErrorListener { _, _, _ ->
                            nativeVideoFailed = true
                            true
                        }
                    }
                },
                update = { vv ->
                    if (nativeVideoReady) {
                        if (isPlaying && !vv.isPlaying) vv.start()
                        else if (!isPlaying && vv.isPlaying) vv.pause()
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Subtle live progress bar at the bottom edge of video viewport
        if (isPlaying || nativeVideoReady) {
            LinearProgressIndicator(
                progress = { if (isPlaying) reelProgress else 0.35f },
                color = Color(0xFFFF4458),
                trackColor = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.5.dp)
            )
        }
    }
}

@Composable
fun DiscoveryVideoControlsPill(
    durationSec: Int,
    sourceLabel: String?,
    isPlaying: Boolean,
    isMuted: Boolean,
    lang: AppLanguage,
    onTogglePlay: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = sourceLabel ?: ThreadicaStrings.t(lang, "Video mẫu", "Video")
    val formattedDuration = "0:${durationSec.toString().padStart(2, '0')}"

    Surface(
        color = Color(0xCC111318),
        contentColor = Color.White,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(0.9.dp, Color(0xFFFF4458).copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF4458))
                    .clickable(onClick = onTogglePlay)
                    .testTag("discovery_video_play_toggle")
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = ThreadicaStrings.t(lang, "Phát / Tạm dừng video", "Play / Pause video"),
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            Icon(
                imageVector = Icons.Filled.Videocam,
                contentDescription = null,
                tint = Color(0xFFFF8A96),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "$label • $formattedDuration",
                style = CodeMetaStyle,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable(onClick = onToggleMute)
                    .testTag("discovery_video_mute_toggle")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                    contentDescription = ThreadicaStrings.t(lang, "Bật / Tắt tiếng", "Mute / Unmute"),
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
