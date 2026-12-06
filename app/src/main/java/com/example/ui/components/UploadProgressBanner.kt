package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaCodecUtil
import com.example.data.model.UploadTaskState
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed

/**
 * Instagram-style top live upload progress banner with thumbnail preview,
 * smooth animated electric-blue-to-neon-cyan progress track, live % readout,
 * completion checkmark, and failure dismissal.
 */
@Composable
fun LumoraUploadProgressBanner(
    state: UploadTaskState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visible = state !is UploadTaskState.Idle
    val ext = LocalLumoraColors.current

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)) + fadeIn(tween(180)),
        exit = shrinkVertically(tween(240)) + fadeOut(tween(200)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("upload_progress_banner"),
    ) {
        val rawPercent = when (state) {
            is UploadTaskState.InProgress -> state.progress.coerceIn(0, 100)
            is UploadTaskState.Success -> 100
            else -> 0
        }
        val animatedPercent by animateIntAsState(
            targetValue = rawPercent,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            label = "uploadPercentInt",
        )
        val animatedFraction by animateFloatAsState(
            targetValue = rawPercent / 100f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            label = "uploadProgressFraction",
        )

        val previewData = (state as? UploadTaskState.InProgress)?.previewData.orEmpty()
        val decodedThumb = remember(previewData) { MediaCodecUtil.decodeDataUri(previewData) }

        val accentBrush = when (state) {
            is UploadTaskState.Success -> Brush.horizontalGradient(listOf(LumoraGreen, Color(0xFF00E5FF)))
            is UploadTaskState.Failed -> Brush.horizontalGradient(listOf(LumoraHeartRed, Color(0xFFFF7A59)))
            else -> Brush.horizontalGradient(listOf(Color(0xFF003BCE), Color(0xFF0066FF), Color(0xFF00E5FF)))
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (ext.isDark) Color(0xEB101422) else Color(0xF5FFFFFF),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .border(
                    width = 1.dp,
                    brush = accentBrush,
                    shape = RoundedCornerShape(18.dp),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Preview thumbnail or status orb
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF003BCE), Color(0xFF00E5FF))),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (decodedThumb != null) {
                            Image(
                                bitmap = decodedThumb,
                                contentDescription = "Uploading media preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            LumoraDualToneIcon(
                                type = when (state) {
                                    is UploadTaskState.Success -> LumoraIconType.CHECK
                                    is UploadTaskState.Failed -> LumoraIconType.CLOSE
                                    else -> LumoraIconType.SPARKLE
                                },
                                contentDescription = null,
                                size = 20.dp,
                                selected = true,
                                tint = Color.White,
                                activeTint = Color.White,
                                secondaryTint = Color.White,
                            )
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        val titleText = when (state) {
                            is UploadTaskState.InProgress -> state.stageLabel
                            is UploadTaskState.Success -> state.message
                            is UploadTaskState.Failed -> "Upload failed"
                            UploadTaskState.Idle -> ""
                        }
                        val subText = when (state) {
                            is UploadTaskState.InProgress -> "Posting ${state.modeLabel} to BanglaTok"
                            is UploadTaskState.Success -> "Live on your For You feed now"
                            is UploadTaskState.Failed -> state.error
                            UploadTaskState.Idle -> ""
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = subText,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    when (state) {
                        is UploadTaskState.InProgress -> {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF0066FF).copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "$animatedPercent%",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF00E5FF),
                                    letterSpacing = 0.4.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        is UploadTaskState.Success -> {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(LumoraGreen.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                LumoraDualToneIcon(
                                    type = LumoraIconType.CHECK,
                                    contentDescription = "Posted",
                                    size = 18.dp,
                                    selected = true,
                                    activeTint = LumoraGreen,
                                    secondaryTint = LumoraGreen,
                                )
                            }
                        }
                        is UploadTaskState.Failed -> {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(32.dp),
                            ) {
                                LumoraDualToneIcon(
                                    type = LumoraIconType.CLOSE,
                                    contentDescription = "Dismiss upload error",
                                    size = 18.dp,
                                    tint = LumoraHeartRed,
                                )
                            }
                        }
                        UploadTaskState.Idle -> Unit
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Smooth animated progress track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedFraction.coerceIn(0.04f, 1f))
                            .clip(RoundedCornerShape(999.dp))
                            .background(accentBrush),
                    )
                }
            }
        }
    }
}
