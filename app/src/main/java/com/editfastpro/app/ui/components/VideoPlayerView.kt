package com.editfastpro.app.ui.components

import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandPink
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs

/**
 * مشغل فيديو حقيقي باستخدام Media3 / ExoPlayer.
 * يدعم تشغيل روابط HTTP/HTTPS المحلية وروابط content:// مع مزامنة Play/Pause
 * والسرعة ومستوى الصوت وزمن الفيديو الفعلي مع شريط التقدم (Timeline).
 */
@OptIn(UnstableApi::class)
@Composable
fun EditFastVideoPlayer(
    videoUrl: String,
    isPlaying: Boolean,
    currentTimeMs: Long,
    playbackSpeed: Float,
    volume: Float,
    onPositionChanged: (Long) -> Unit,
    onDurationReady: (Long) -> Unit,
    onIsPlayingChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanedUrl = remember(videoUrl) { videoUrl.trim() }

    if (cleanedUrl.isBlank()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircleOutline,
                    contentDescription = null,
                    tint = BrandCyan.copy(alpha = 0.7f),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "لا يوجد رابط فيديو متاح حالياً لهذا المشروع",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var retryCounter by remember { mutableIntStateOf(0) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ALL
            playWhenReady = false
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playbackError = null
                    val dur = exoPlayer.duration
                    if (dur != C.TIME_UNSET && dur > 0L) {
                        onDurationReady(dur)
                    }
                }
            }

            override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                onIsPlayingChanged(isPlayingNow)
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playbackError = "تعذر تشغيل الفيديو من السيرفر (${error.errorCodeName})"
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Load or reload media item safely when URL or retry changes
    LaunchedEffect(cleanedUrl, retryCounter) {
        playbackError = null
        isBuffering = true
        runCatching {
            val uri = Uri.parse(cleanedUrl)
            exoPlayer.setMediaItem(MediaItem.fromUri(uri))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = isPlaying
        }.onFailure { err ->
            isBuffering = false
            playbackError = "رابط الفيديو غير صالح: ${err.localizedMessage ?: cleanedUrl}"
        }
    }

    // Sync play/pause state
    LaunchedEffect(isPlaying) {
        if (exoPlayer.playWhenReady != isPlaying) {
            exoPlayer.playWhenReady = isPlaying
        }
    }

    // Sync playback speed
    LaunchedEffect(playbackSpeed) {
        val safeSpeed = playbackSpeed.coerceIn(0.25f, 3.0f)
        exoPlayer.playbackParameters = PlaybackParameters(safeSpeed)
    }

    // Sync audio volume
    LaunchedEffect(volume) {
        exoPlayer.volume = volume.coerceIn(0f, 1.5f)
    }

    // Sync external timeline seek (only seek when difference > 700ms to prevent loop jitter)
    LaunchedEffect(currentTimeMs) {
        val playerPos = exoPlayer.currentPosition.coerceAtLeast(0L)
        if (abs(currentTimeMs - playerPos) > 700L && exoPlayer.playbackState == Player.STATE_READY) {
            exoPlayer.seekTo(currentTimeMs)
        }
    }

    // Poll ExoPlayer real position while playing and report back to ViewModel/Timeline
    LaunchedEffect(exoPlayer, isPlaying) {
        while (isActive) {
            if (exoPlayer.playbackState == Player.STATE_READY && exoPlayer.isPlaying) {
                onPositionChanged(exoPlayer.currentPosition.coerceAtLeast(0L))
            }
            delay(150L)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = exoPlayer
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                if (view.player != exoPlayer) {
                    view.player = exoPlayer
                }
            }
        )

        if (isBuffering && playbackError == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BrandCyan, strokeWidth = 3.dp)
            }
        }

        if (playbackError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = BrandPink,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = playbackError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    TextButton(onClick = { retryCounter++ }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = BrandCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " إعادة المحاولة",
                            color = BrandCyan,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
