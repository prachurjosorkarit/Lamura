package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.MediaCodecUtil
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ==================== COVER PRESETS, THEMES & AVATAR FRAMES ====================

enum class LumoraCoverPreset(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int?,
    val previewColors: List<Color>,
) {
    AURORA_GLASS(
        id = "AURORA_GLASS",
        label = "Aurora Glass",
        drawableRes = R.drawable.img_cover_aurora_glass_1796392825804,
        previewColors = listOf(Color(0xFF06B6D4), Color(0xFF6366F1), Color(0xFFEC4899)),
    ),
    COSMIC_NEBULA(
        id = "COSMIC_NEBULA",
        label = "Cosmic Nebula",
        drawableRes = R.drawable.img_cover_cosmic_nebula_1796392826346,
        previewColors = listOf(Color(0xFF311068), Color(0xFF9333EA), Color(0xFFF43F5E)),
    ),
    OCEAN_LIQUID(
        id = "OCEAN_LIQUID",
        label = "Ocean Liquid",
        drawableRes = R.drawable.img_cover_ocean_liquid_1796392826940,
        previewColors = listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF2DD4BF)),
    ),
    GOLDEN_DUSK(
        id = "GOLDEN_DUSK",
        label = "Golden Dusk",
        drawableRes = R.drawable.img_cover_golden_dusk_1796392827833,
        previewColors = listOf(Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFFFBBF24)),
    ),
    NEON_MESH(
        id = "NEON_MESH",
        label = "Neon Mesh",
        drawableRes = null,
        previewColors = listOf(Color(0xFF0F172A), Color(0xFF06B6D4), Color(0xFFD946EF)),
    ),
    MIDNIGHT_CARBON(
        id = "MIDNIGHT_CARBON",
        label = "Midnight Silk",
        drawableRes = null,
        previewColors = listOf(Color(0xFF090D16), Color(0xFF1E293B), Color(0xFF64748B)),
    );

    companion object {
        fun fromId(id: String): LumoraCoverPreset =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AURORA_GLASS
    }
}

enum class ProfileThemePalette(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
) {
    AURORA("Aurora", "Aurora", AuroraCyan, AuroraIndigo, AuroraMagenta),
    MESSENGER("Messenger", "Messenger", Color(0xFF00B2FF), Color(0xFF006AFF), Color(0xFF9B51E0)),
    MIDNIGHT("Midnight", "Midnight", Color(0xFF60A5FA), Color(0xFF4F46E5), Color(0xFF94A3B8)),
    SUNSET("Sunset", "Sunset", Color(0xFFFF7A59), Color(0xFFEC4899), Color(0xFFF59E0B)),
    EMERALD("Emerald", "Emerald", Color(0xFF2DD4BF), Color(0xFF10B981), Color(0xFF0EA5E9)),
    ROSE("Rose", "Rose", Color(0xFFFB7185), Color(0xFFE879F9), Color(0xFFFDA4AF));

    val gradientColors: List<Color>
        get() = listOf(primary, secondary, tertiary)

    val brush: Brush
        get() = Brush.linearGradient(gradientColors)

    companion object {
        fun fromId(id: String): ProfileThemePalette =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AURORA
    }
}

enum class LumoraAvatarFrameStyle(val id: String, val label: String) {
    NONE("None", "Clean"),
    AURORA_HALO("AuroraHalo", "Aurora Halo"),
    NEON_PULSE("NeonPulse", "Neon Pulse"),
    LIQUID_PRISM("LiquidPrism", "Liquid Prism"),
    SOLAR_GOLD("SolarGold", "Solar Gold"),
    CYBER_GLITCH("CyberGlitch", "Cyber Arc");

    companion object {
        fun fromId(id: String): LumoraAvatarFrameStyle =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AURORA_HALO
    }
}

// ==================== COVER ARTWORK RENDERER ====================

@Composable
fun CoverArtworkCanvas(
    coverPhotoData: String,
    coverPreset: String,
    theme: ProfileThemePalette,
    blurDp: Float,
    scrimAlpha: Float,
    modifier: Modifier = Modifier,
    animateProcedural: Boolean = true,
) {
    val preset = remember(coverPreset) { LumoraCoverPreset.fromId(coverPreset) }
    val decodedCustom = remember(coverPhotoData) {
        if (coverPhotoData.startsWith("data:image/")) MediaCodecUtil.decodeDataUri(coverPhotoData) else null
    }
    val infiniteTransition = rememberInfiniteTransition(label = "cover_aura")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cover_phase",
    )
    val safeBlur = blurDp.coerceIn(0f, 20f)
    val safeScrim = scrimAlpha.coerceIn(0f, 0.85f)

    Box(modifier = modifier.background(Color(0xFF0B1020))) {
        val artworkModifier = if (safeBlur > 0.4f) {
            Modifier
                .fillMaxSize()
                .blur(radius = safeBlur.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
        } else {
            Modifier.fillMaxSize()
        }

        when {
            decodedCustom != null -> {
                Image(
                    bitmap = decodedCustom,
                    contentDescription = "Profile cover photo",
                    contentScale = ContentScale.Crop,
                    modifier = artworkModifier,
                )
            }
            coverPhotoData.isNotBlank() && (coverPhotoData.startsWith("http") || coverPhotoData.startsWith("content://")) -> {
                LumoraMediaSurface(
                    mediaUrl = coverPhotoData,
                    contentDescription = "Profile cover photo",
                    modifier = artworkModifier,
                )
            }
            preset.drawableRes != null -> {
                Image(
                    painter = painterResource(id = preset.drawableRes),
                    contentDescription = "Cover preset ${preset.label}",
                    contentScale = ContentScale.Crop,
                    modifier = artworkModifier,
                )
            }
            preset == LumoraCoverPreset.NEON_MESH -> {
                Canvas(modifier = artworkModifier) {
                    val t = if (animateProcedural) phase else 0.7f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF090D1E), Color(0xFF131B36), Color(0xFF1F1238)),
                        ),
                    )
                    val orb1 = Offset(size.width * (0.25f + 0.16f * cos(t)), size.height * (0.35f + 0.18f * sin(t)))
                    val orb2 = Offset(size.width * (0.76f + 0.14f * sin(t * 0.9f)), size.height * (0.55f + 0.16f * cos(t)))
                    val orb3 = Offset(size.width * (0.5f + 0.18f * cos(t + 2f)), size.height * (0.78f + 0.1f * sin(t)))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(theme.primary.copy(alpha = 0.72f), Color.Transparent),
                            center = orb1,
                            radius = size.maxDimension * 0.56f,
                        ),
                        radius = size.maxDimension * 0.56f,
                        center = orb1,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(theme.tertiary.copy(alpha = 0.68f), Color.Transparent),
                            center = orb2,
                            radius = size.maxDimension * 0.52f,
                        ),
                        radius = size.maxDimension * 0.52f,
                        center = orb2,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(theme.secondary.copy(alpha = 0.58f), Color.Transparent),
                            center = orb3,
                            radius = size.maxDimension * 0.48f,
                        ),
                        radius = size.maxDimension * 0.48f,
                        center = orb3,
                    )
                }
            }
            else -> {
                Canvas(modifier = artworkModifier) {
                    val t = if (animateProcedural) phase else 0.4f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF070A12), Color(0xFF141C2B), Color(0xFF0D1424)),
                        ),
                    )
                    val sweepCenter = Offset(size.width * (0.5f + 0.25f * cos(t)), size.height * 0.4f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(theme.primary.copy(alpha = 0.24f), Color.Transparent),
                            center = sweepCenter,
                            radius = size.maxDimension * 0.65f,
                        ),
                        radius = size.maxDimension * 0.65f,
                        center = sweepCenter,
                    )
                    val step = size.width / 12f
                    for (i in -4..16) {
                        val x = i * step + (cos(t) * 10f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.045f),
                            start = Offset(x, 0f),
                            end = Offset(x - size.height * 0.45f, size.height),
                            strokeWidth = 1.6f,
                        )
                    }
                }
            }
        }

        // Animated liquid glass aura light wash
        Canvas(modifier = Modifier.fillMaxSize()) {
            val auraCenter = Offset(
                x = size.width * (0.5f + 0.24f * cos(phase)),
                y = size.height * (0.85f + 0.08f * sin(phase)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.primary.copy(alpha = 0.26f),
                        theme.secondary.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = auraCenter,
                    radius = size.width * 0.72f,
                ),
                radius = size.width * 0.72f,
                center = auraCenter,
            )
        }

        // Top readability scrim (status bar + floating header) + configurable atmospheric bottom scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.42f),
                        0.32f to Color.Black.copy(alpha = safeScrim * 0.35f),
                        0.72f to Color.Black.copy(alpha = safeScrim * 0.72f),
                        1.0f to Color.Black.copy(alpha = (safeScrim + 0.18f).coerceAtMost(0.9f)),
                    ),
                ),
        )
    }
}

// ==================== PARALLAX LIQUID GLASS COVER HERO ====================

@Composable
fun ParallaxCoverHeroCanvas(
    coverPhotoData: String,
    coverPreset: String,
    coverBlurLevel: Long,
    coverScrimAlpha: Long,
    theme: ProfileThemePalette,
    scrollOffsetPx: Float,
    isOwner: Boolean,
    onOpenLightbox: () -> Unit,
    onOpenCoverStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preset = remember(coverPreset) { LumoraCoverPreset.fromId(coverPreset) }
    val clampedScroll = scrollOffsetPx.coerceIn(0f, 520f)
    val parallaxScale = 1f + (clampedScroll / 2600f).coerceIn(0f, 0.16f)
    val bottomShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(bottomShape)
            .testTag("profile_cover_hero")
            .clickable { onOpenLightbox() },
    ) {
        CoverArtworkCanvas(
            coverPhotoData = coverPhotoData,
            coverPreset = coverPreset,
            theme = theme,
            blurDp = coverBlurLevel.toFloat(),
            scrimAlpha = (coverScrimAlpha.coerceIn(0L, 80L) / 100f),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = clampedScroll * 0.45f
                    scaleX = parallaxScale
                    scaleY = parallaxScale
                },
        )

        // Glowing Liquid Glass bottom rim border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.25.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.08f),
                            theme.primary.copy(alpha = 0.55f),
                            theme.tertiary.copy(alpha = 0.55f),
                        ),
                    ),
                    shape = bottomShape,
                ),
        )

        // Subtle bottom-left atmosphere tag (positioned above the Identity Card overlap)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 58.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.36f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (coverPhotoData.isNotBlank()) "Custom Cover" else preset.label,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Owner Floating "Edit Cover" Liquid Glass Pill
        if (isOwner) {
            Surface(
                color = Color.Black.copy(alpha = 0.44f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 56.dp)
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.42f), theme.primary.copy(alpha = 0.6f))),
                        shape = RoundedCornerShape(50),
                    )
                    .clip(RoundedCornerShape(50))
                    .testTag("edit_cover_pill_btn")
                    .clickable { onOpenCoverStudio() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = "Edit cover photo",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Edit Cover",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// ==================== ZOOMABLE COVER PHOTO LIGHTBOX ====================

@Composable
fun CoverPhotoLightboxDialog(
    coverPhotoData: String,
    coverPreset: String,
    coverBlurLevel: Long,
    coverScrimAlpha: Long,
    theme: ProfileThemePalette,
    username: String,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onOpenCoverStudio: () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.96f))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (scale > 1.2f) {
                                scale = 1f
                                offsetX = 0f
                                offsetY = 0f
                            } else {
                                scale = 2.4f
                            }
                        },
                    )
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val next = (scale * zoom).coerceIn(1f, 4f)
                        scale = next
                        if (next > 1f) {
                            offsetX = (offsetX + pan.x).coerceIn(-600f, 600f)
                            offsetY = (offsetY + pan.y).coerceIn(-400f, 400f)
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(340.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offsetX
                        translationY = offsetY
                    },
            ) {
                CoverArtworkCanvas(
                    coverPhotoData = coverPhotoData,
                    coverPreset = coverPreset,
                    theme = theme,
                    blurDp = coverBlurLevel.toFloat(),
                    scrimAlpha = (coverScrimAlpha.coerceIn(0L, 80L) / 100f),
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .testTag("cover_lightbox_close_btn"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close cover preview", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "@$username Cover",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                    Text(
                        text = "Pinch or double-tap to zoom",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                    )
                }
                if (isOwner) {
                    Surface(
                        color = theme.primary.copy(alpha = 0.26f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, theme.primary.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                onDismiss()
                                onOpenCoverStudio()
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Text("Cover Studio", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==================== ANIMATED AVATAR FRAMES ====================

@Composable
fun AnimatedProfileAvatarFrame(
    avatarData: String,
    fallbackInitial: String,
    frameStyleId: String,
    theme: ProfileThemePalette,
    size: Dp = 88.dp,
    ringState: StoryRingState = StoryRingState.NONE,
    showAddBadge: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val style = remember(frameStyleId) { LumoraAvatarFrameStyle.fromId(frameStyleId) }
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_frame")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "frame_rotation",
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "frame_pulse",
    )

    val outerSize = size + 16.dp
    Box(
        modifier = modifier.size(outerSize),
        contentAlignment = Alignment.Center,
    ) {
        if (style != LumoraAvatarFrameStyle.NONE) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (style == LumoraAvatarFrameStyle.AURORA_HALO ||
                            style == LumoraAvatarFrameStyle.LIQUID_PRISM ||
                            style == LumoraAvatarFrameStyle.SOLAR_GOLD ||
                            style == LumoraAvatarFrameStyle.CYBER_GLITCH
                        ) {
                            rotationZ = rotation
                        }
                    },
            ) {
                val strokeWidth = 3.2.dp.toPx()
                val inset = strokeWidth + 2.dp.toPx()
                val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)
                val topLeft = Offset(inset, inset)

                when (style) {
                    LumoraAvatarFrameStyle.AURORA_HALO -> {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(theme.primary, theme.secondary, theme.tertiary, theme.primary),
                            ),
                            radius = (this.size.minDimension / 2f) - inset,
                            style = Stroke(width = strokeWidth * 1.15f),
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(theme.primary.copy(alpha = 0.25f * pulse), Color.Transparent),
                            ),
                            radius = this.size.minDimension / 2f,
                        )
                    }
                    LumoraAvatarFrameStyle.NEON_PULSE -> {
                        drawCircle(
                            color = theme.primary.copy(alpha = 0.34f * pulse),
                            radius = (this.size.minDimension / 2f) - 1.dp.toPx(),
                            style = Stroke(width = 5.dp.toPx()),
                        )
                        drawCircle(
                            brush = Brush.linearGradient(listOf(theme.primary, theme.tertiary)),
                            radius = (this.size.minDimension / 2f) - inset,
                            style = Stroke(width = strokeWidth),
                        )
                    }
                    LumoraAvatarFrameStyle.LIQUID_PRISM -> {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFF472B6), Color(0xFF34D399), Color(0xFF38BDF8)),
                            ),
                            startAngle = 0f,
                            sweepAngle = 295f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth * 1.25f, cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = Color.White.copy(alpha = 0.85f),
                            startAngle = 310f,
                            sweepAngle = 32f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                    LumoraAvatarFrameStyle.SOLAR_GOLD -> {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFFFEF08A), Color(0xFFFDE047)),
                            ),
                            radius = (this.size.minDimension / 2f) - inset,
                            style = Stroke(width = strokeWidth * 1.2f),
                        )
                        // Orbiting golden spark
                        val r = (this.size.minDimension / 2f) - inset
                        drawCircle(
                            color = Color(0xFFFFFBEB),
                            radius = 3.5.dp.toPx(),
                            center = Offset(center.x + r, center.y),
                        )
                    }
                    LumoraAvatarFrameStyle.CYBER_GLITCH -> {
                        val segments = listOf(0f to 72f, 92f to 68f, 180f to 74f, 272f to 66f)
                        segments.forEachIndexed { idx, (start, sweep) ->
                            drawArc(
                                color = if (idx % 2 == 0) theme.primary else theme.tertiary,
                                startAngle = start,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth * 1.15f, cap = StrokeCap.Butt),
                            )
                        }
                    }
                    LumoraAvatarFrameStyle.NONE -> Unit
                }
            }
        }

        StoryRingAvatar(
            avatarData = avatarData,
            fallbackInitial = fallbackInitial,
            size = size,
            ringState = if (style == LumoraAvatarFrameStyle.NONE) ringState else StoryRingState.NONE,
            showAddBadge = showAddBadge,
            onClick = onClick,
        )
    }
}

// ==================== LIVE MOOD TAG & COMPOSER ====================

@Composable
fun ProfileMoodChip(
    emoji: String,
    label: String,
    theme: ProfileThemePalette,
    isOwner: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasMood = emoji.isNotBlank() || label.isNotBlank()
    if (!hasMood && !isOwner) return

    Surface(
        color = if (hasMood) theme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        shape = RoundedCornerShape(50),
        modifier = modifier
            .border(
                width = 0.9.dp,
                color = if (hasMood) theme.primary.copy(alpha = 0.45f) else LocalLumoraColors.current.hairlineBorder,
                shape = RoundedCornerShape(50),
            )
            .clip(RoundedCornerShape(50))
            .testTag("profile_mood_chip")
            .clickable(enabled = isOwner) { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = if (hasMood) emoji.ifBlank { "✨" } else "➕",
                fontSize = 12.sp,
            )
            Text(
                text = if (hasMood) label.ifBlank { "Vibing" } else "Set Mood",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (hasMood) MaterialTheme.colorScheme.onSurface else LocalLumoraColors.current.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val curatedMoodPresets = listOf(
    "✨" to "Creating",
    "🎧" to "Vibing",
    "☕" to "Chill Mode",
    "🚀" to "Building",
    "🌙" to "Night Owl",
    "🔥" to "Locked In",
    "🎨" to "Designing",
    "📸" to "Shooting",
    "✈️" to "Exploring",
    "💫" to "Grateful",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileMoodComposerDialog(
    initialEmoji: String,
    initialLabel: String,
    theme: ProfileThemePalette,
    onDismiss: () -> Unit,
    onSave: (emoji: String, label: String) -> Unit,
) {
    var emoji by remember { mutableStateOf(initialEmoji.ifBlank { "✨" }) }
    var label by remember { mutableStateOf(initialLabel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(emoji.ifBlank { "✨" }, fontSize = 20.sp)
                Text("Live Mood Tag", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    "Pick a quick vibe or customize your own status pill.",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalLumoraColors.current.secondaryText,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    curatedMoodPresets.forEach { (presetEmoji, presetLabel) ->
                        FilterChip(
                            selected = emoji == presetEmoji && label == presetLabel,
                            onClick = {
                                emoji = presetEmoji
                                label = presetLabel
                            },
                            label = { Text("$presetEmoji $presetLabel", fontSize = 12.sp) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = emoji,
                        onValueChange = { emoji = it.take(4) },
                        label = { Text("Emoji") },
                        singleLine = true,
                        modifier = Modifier.width(82.dp),
                    )
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it.take(28) },
                        label = { Text("Mood status") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(emoji.trim(), label.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = theme.secondary),
            ) {
                Text("Save Mood", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = { onSave("", "") }) {
                Text("Clear")
            }
        },
    )
}

// ==================== PROFILE MUSIC ANTHEM BAR & EDITOR ====================

@Composable
fun ProfileMusicAnthemBar(
    title: String,
    artist: String,
    theme: ProfileThemePalette,
    isOwner: Boolean,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasAnthem = title.isNotBlank()
    if (!hasAnthem && !isOwner) return

    var isPlaying by remember(title, artist) { mutableStateOf(false) }
    val infiniteTransition = rememberInfiniteTransition(label = "anthem_anim")
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "disc_rotation",
    )
    val eqPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "eq_phase",
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(
                    listOf(
                        theme.primary.copy(alpha = if (isPlaying) 0.72f else 0.32f),
                        theme.tertiary.copy(alpha = if (isPlaying) 0.65f else 0.22f),
                    ),
                ),
                shape = RoundedCornerShape(18.dp),
            )
            .clip(RoundedCornerShape(18.dp))
            .testTag("profile_music_anthem_bar")
            .clickable {
                if (hasAnthem) isPlaying = !isPlaying else if (isOwner) onEditClick()
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Rotating vinyl disc
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        rotationZ = if (isPlaying) discRotation else 0f
                    }
                    .clip(CircleShape)
                    .background(theme.brush)
                    .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0E1322)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = if (hasAnthem) title else "Add your Profile Anthem",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (hasAnthem) {
                        "${artist.ifBlank { "BanglaTok Audio" }} · ${if (isPlaying) "Playing visualizer" else "Profile Anthem"}"
                    } else {
                        "Pin your signature track with live equalizer"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalLumoraColors.current.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (hasAnthem) {
                // 5-bar animated Canvas equalizer
                Canvas(
                    modifier = Modifier
                        .width(28.dp)
                        .height(18.dp)
                        .padding(end = 6.dp),
                ) {
                    val barCount = 5
                    val gap = 2.dp.toPx()
                    val barW = (size.width - gap * (barCount - 1)) / barCount
                    for (i in 0 until barCount) {
                        val norm = if (isPlaying) {
                            (0.28f + 0.72f * ((sin(eqPhase + i * 1.15f) + 1f) / 2f))
                        } else {
                            listOf(0.35f, 0.65f, 0.45f, 0.78f, 0.38f)[i]
                        }
                        val barH = size.height * norm
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(theme.primary, theme.tertiary)),
                            topLeft = Offset(i * (barW + gap), size.height - barH),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(3f, 3f),
                        )
                    }
                }

                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(theme.primary.copy(alpha = 0.2f))
                        .testTag("anthem_play_toggle_btn"),
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause anthem" else "Play anthem",
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if (isOwner) {
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("anthem_edit_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit profile anthem",
                        tint = LocalLumoraColors.current.secondaryText,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }
}

private val curatedAnthemPresets = listOf(
    "Midnight Aurora" to "BanglaTok Studio",
    "Neon Horizon" to "Synthwave Collective",
    "Ocean Glass" to "Deep Drift",
    "Starlight Drive" to "Velvet Echo",
    "Golden Hour Flow" to "Lo-Fi Clouds",
    "Electric Pulse" to "Pulse Lab",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAnthemEditorDialog(
    initialTitle: String,
    initialArtist: String,
    theme: ProfileThemePalette,
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String) -> Unit,
) {
    var title by remember { mutableStateOf(initialTitle) }
    var artist by remember { mutableStateOf(initialArtist) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = theme.primary)
                Text("Profile Music Anthem", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(64) },
                    label = { Text("Track title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it.take(64) },
                    label = { Text("Artist") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "Or choose a studio anthem:",
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalLumoraColors.current.secondaryText,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    curatedAnthemPresets.forEach { (presetTitle, presetArtist) ->
                        FilterChip(
                            selected = title == presetTitle && artist == presetArtist,
                            onClick = {
                                title = presetTitle
                                artist = presetArtist
                            },
                            label = { Text("🎵 $presetTitle", fontSize = 12.sp) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title.trim(), artist.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = theme.secondary),
            ) {
                Text("Save Anthem", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = { onSave("", "") }) {
                Text("Remove")
            }
        },
    )
}
