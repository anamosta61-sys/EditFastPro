package com.editfastpro.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.editfastpro.app.data.model.CaptionSegmentDto
import com.editfastpro.app.data.model.MotionLayerDto
import com.editfastpro.app.ui.theme.BorderSubtle
import com.editfastpro.app.ui.theme.BrandCyan
import com.editfastpro.app.ui.theme.BrandViolet
import com.editfastpro.app.ui.theme.CaptionTrackColor
import com.editfastpro.app.ui.theme.MotionTrackColor
import com.editfastpro.app.ui.theme.SurfaceElevated
import com.editfastpro.app.ui.theme.TextMuted
import com.editfastpro.app.ui.theme.TextPrimary
import com.editfastpro.app.ui.theme.TextSecondary
import com.editfastpro.app.ui.theme.VideoTrackColor

@Composable
fun VideoTimeline(
    durationMs: Long,
    currentTimeMs: Long,
    trimStartMs: Long,
    trimEndMs: Long,
    captions: List<CaptionSegmentDto>,
    motionLayers: List<MotionLayerDto>,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeDuration = durationMs.coerceAtLeast(1000L).toFloat()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "التايم لاين متعدد الطبقات",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = "${formatTimeMs(currentTimeMs)} / ${formatTimeMs(durationMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrandCyan
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Track 1: Video Trim Strip
            TimelineTrackRow(label = "فيديو", dotColor = VideoTrackColor) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF141826))
                ) {
                    val startFrac = (trimStartMs / safeDuration).coerceIn(0f, 1f)
                    val endFrac = (trimEndMs / safeDuration).coerceIn(startFrac, 1f)
                    val widthFrac = (endFrac - startFrac).coerceAtLeast(0.05f)

                    Box(
                        modifier = Modifier
                            .offset(x = maxWidth * startFrac)
                            .width(maxWidth * widthFrac)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(8.dp))
                            .background(VideoTrackColor.copy(alpha = 0.65f))
                    )
                    PlayheadLine(fraction = (currentTimeMs / safeDuration).coerceIn(0f, 1f), maxWidth = maxWidth)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Track 2: Arabic Captions Track
            TimelineTrackRow(label = "كابشن", dotColor = CaptionTrackColor) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF141826))
                ) {
                    captions.forEach { seg ->
                        val startFrac = (seg.startMs / safeDuration).coerceIn(0f, 1f)
                        val endFrac = (seg.endMs / safeDuration).coerceIn(startFrac, 1f)
                        Box(
                            modifier = Modifier
                                .offset(x = maxWidth * startFrac)
                                .width((maxWidth * (endFrac - startFrac)).coerceAtLeast(8.dp))
                                .fillMaxHeight()
                                .padding(vertical = 2.dp, horizontal = 1.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(CaptionTrackColor.copy(alpha = 0.85f))
                        )
                    }
                    PlayheadLine(fraction = (currentTimeMs / safeDuration).coerceIn(0f, 1f), maxWidth = maxWidth)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Track 3: Arabic Motion Track
            TimelineTrackRow(label = "موشن", dotColor = MotionTrackColor) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF141826))
                ) {
                    motionLayers.forEach { layer ->
                        val startFrac = (layer.startMs / safeDuration).coerceIn(0f, 1f)
                        val endFrac = (layer.endMs / safeDuration).coerceIn(startFrac, 1f)
                        Box(
                            modifier = Modifier
                                .offset(x = maxWidth * startFrac)
                                .width((maxWidth * (endFrac - startFrac)).coerceAtLeast(8.dp))
                                .fillMaxHeight()
                                .padding(vertical = 2.dp, horizontal = 1.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(MotionTrackColor.copy(alpha = 0.8f))
                        )
                    }
                    PlayheadLine(fraction = (currentTimeMs / safeDuration).coerceIn(0f, 1f), maxWidth = maxWidth)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Slider(
                value = currentTimeMs.toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..safeDuration,
                colors = SliderDefaults.colors(
                    thumbColor = BrandCyan,
                    activeTrackColor = BrandViolet,
                    inactiveTrackColor = BorderSubtle
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("00:00", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                    "القص: ${formatTimeMs(trimStartMs)} - ${formatTimeMs(trimEndMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Text(formatTimeMs(durationMs), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

@Composable
private fun TimelineTrackRow(
    label: String,
    dotColor: Color,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.width(58.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
private fun PlayheadLine(
    fraction: Float,
    maxWidth: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .offset(x = maxWidth * fraction)
            .width(2.dp)
            .fillMaxHeight()
            .background(Color.White)
    )
}
