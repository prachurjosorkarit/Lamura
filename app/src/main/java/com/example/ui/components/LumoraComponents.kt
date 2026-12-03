package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MediaCodecUtil
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCoral
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraGoldSpark
import com.example.ui.theme.AuroraGradientColors
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.CloseFriendsBrush
import com.example.ui.theme.LiveRingBrush
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraGreen
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.SeenRingGray
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Lumora Liquid Glass Prism emblem matching the launcher & splash icon.
 */
@Composable
fun LumoraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val shape = RoundedCornerShape(percent = 24)
    Image(
        painter = painterResource(id = R.drawable.lumora_l_logo_1796293575427),
        contentDescription = "Lumora emblem",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .shadow(elevation = 10.dp, shape = shape, clip = false)
            .clip(shape)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.42f),
                        AuroraCyan.copy(alpha = 0.35f),
                        AuroraMagenta.copy(alpha = 0.35f),
                    ),
                ),
                shape = shape,
            ),
    )
}

/**
 * Custom vector "Lumora" wordmark drawn exclusively with Compose Paths (never system Text).
 */
@Composable
fun LumoraWordmark(
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    color: Color = MaterialTheme.colorScheme.onBackground,
) {
    val width = height * 4.25f
    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .semantics { contentDescription = "Lumora wordmark" },
    ) {
        val sx = size.width / 170f
        val sy = size.height / 40f
        val stroke = Stroke(width = 3.1f * sy, cap = StrokeCap.Round, join = StrokeJoin.Round)

        fun pt(x: Float, y: Float) = Offset(x * sx, y * sy)

        // 'L' with subtle aurora flair
        val lPath = Path().apply {
            moveTo(10f * sx, 8f * sy)
            cubicTo(9f * sx, 19f * sy, 8f * sx, 28f * sy, 10f * sx, 32f * sy)
            lineTo(24f * sx, 32f * sy)
        }
        drawPath(lPath, color = color, style = stroke)

        // 'u'
        val uPath = Path().apply {
            moveTo(32f * sx, 16f * sy)
            lineTo(32f * sx, 26f * sy)
            cubicTo(32f * sx, 33f * sy, 46f * sx, 33f * sy, 46f * sx, 26f * sy)
            lineTo(46f * sx, 16f * sy)
            lineTo(46f * sx, 32f * sy)
        }
        drawPath(uPath, color = color, style = stroke)

        // 'm'
        val mPath = Path().apply {
            moveTo(56f * sx, 32f * sy)
            lineTo(56f * sx, 16f * sy)
            cubicTo(56f * sx, 14f * sy, 68f * sx, 14f * sy, 68f * sx, 21f * sy)
            lineTo(68f * sx, 32f * sy)
            moveTo(68f * sx, 20f * sy)
            cubicTo(68f * sx, 14f * sy, 80f * sx, 14f * sy, 80f * sx, 21f * sy)
            lineTo(80f * sx, 32f * sy)
        }
        drawPath(mPath, color = color, style = stroke)

        // 'o' with subtle inner aurora accent
        drawOval(
            color = color,
            topLeft = pt(89f, 16f),
            size = Size(16f * sx, 16f * sy),
            style = stroke,
        )

        // 'r'
        val rPath = Path().apply {
            moveTo(114f * sx, 32f * sy)
            lineTo(114f * sx, 16f * sy)
            moveTo(114f * sx, 22f * sy)
            cubicTo(115f * sx, 16f * sy, 122f * sx, 15f * sy, 126f * sx, 17f * sy)
        }
        drawPath(rPath, color = color, style = stroke)

        // 'a'
        val aPath = Path().apply {
            moveTo(147f * sx, 16f * sy)
            lineTo(147f * sx, 32f * sy)
        }
        drawOval(
            color = color,
            topLeft = pt(132f, 16f),
            size = Size(15f * sx, 16f * sy),
            style = stroke,
        )
        drawPath(aPath, color = color, style = stroke)

        // Signature golden Aurora spark accent dot at top right
        drawCircle(
            brush = AuroraBrush,
            radius = 3.2f * sy,
            center = pt(158f, 12f),
        )
    }
}

enum class StoryRingState {
    NONE,
    UNSEEN,
    CLOSE_FRIENDS,
    SEEN,
    LIVE,
}

@Composable
fun StoryRingAvatar(
    avatarData: String,
    fallbackInitial: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    ringState: StoryRingState = StoryRingState.UNSEEN,
    showOnlineDot: Boolean = false,
    showAddBadge: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val infinite = rememberInfiniteTransition(label = "live_pulse")
    val livePulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    val ringWidth = if (size >= 60.dp) 2.75.dp else 2.dp
    val ringScale = if (ringState == StoryRingState.LIVE) livePulse else 1f
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .size(size + if (ringState != StoryRingState.NONE) 8.dp else 0.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (ringState != StoryRingState.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(ringScale)
                    .clip(CircleShape)
                    .then(
                        when (ringState) {
                            StoryRingState.UNSEEN -> Modifier.border(ringWidth, AuroraBrush, CircleShape)
                            StoryRingState.CLOSE_FRIENDS -> Modifier.border(ringWidth, CloseFriendsBrush, CircleShape)
                            StoryRingState.LIVE -> Modifier.border(ringWidth, LiveRingBrush, CircleShape)
                            StoryRingState.SEEN -> Modifier.border(1.5.dp, SeenRingGray, CircleShape)
                            StoryRingState.NONE -> Modifier
                        },
                    ),
            )
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(bgColor)
                .padding(2.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            AuroraIndigo.copy(alpha = 0.25f),
                            AuroraMagenta.copy(alpha = 0.25f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            val decoded = remember(avatarData) { MediaCodecUtil.decodeDataUri(avatarData) }
            when {
                decoded != null -> Image(
                    bitmap = decoded,
                    contentDescription = "$fallbackInitial avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                avatarData.startsWith("http") -> AsyncImage(
                    model = avatarData,
                    contentDescription = "$fallbackInitial avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> Text(
                    text = fallbackInitial.take(1).uppercase().ifBlank { "L" },
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = (size.value * 0.36f).sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        if (ringState == StoryRingState.LIVE) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 2.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(LumoraHeartRed)
                    .border(1.5.dp, bgColor, RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "LIVE",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        } else if (showAddBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(LumoraBlue)
                    .border(2.dp, bgColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("+", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        } else if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(LumoraGreen)
                    .border(2.dp, bgColor, CircleShape),
            )
        }
    }
}

/**
 * Original Lumora Crystal Aurora Prism Seal — faceted 8-point iridescent starlight seal
 * with a crisp geometric spark check inside (distinctive Lumora identity).
 */
@Composable
fun VerifiedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 17.dp,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Verified Lumora Prism Seal" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.49f
        val innerR = w * 0.35f
        val points = 8

        val sealPath = Path().apply {
            for (i in 0 until points * 2) {
                val angle = Math.toRadians((i * 360.0 / (points * 2)) - 90.0)
                val r = if (i % 2 == 0) outerR else innerR
                val px = cx + (r * cos(angle)).toFloat()
                val py = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }

        drawPath(
            path = sealPath,
            brush = Brush.linearGradient(
                colors = listOf(AuroraCyan, AuroraIndigo, AuroraMagenta),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
        )
        drawPath(
            path = sealPath,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = w * 0.055f, join = StrokeJoin.Round),
        )

        val checkPath = Path().apply {
            moveTo(w * 0.31f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.66f)
            lineTo(w * 0.71f, h * 0.36f)
        }
        drawPath(
            path = checkPath,
            color = Color.White,
            style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/**
 * Exclusive Lumora Admin Royal Obsidian & Molten Gold Hex-Crown Seal.
 */
@Composable
fun AdminBadge(
    modifier: Modifier = Modifier,
    size: Dp = 19.dp,
) {
    val goldStart = Color(0xFFFFE082)
    val goldMid = Color(0xFFFFB300)
    val goldEnd = Color(0xFFFF6D00)
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Lumora Royal Admin Shield" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.48f

        val hexPath = Path().apply {
            for (i in 0 until 6) {
                val angle = Math.toRadians(i * 60.0 - 90.0)
                val px = cx + (r * cos(angle)).toFloat()
                val py = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }

        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1A1424), Color(0xFF0A0912)),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
        )
        drawPath(
            path = hexPath,
            brush = Brush.linearGradient(
                colors = listOf(goldStart, goldMid, goldEnd),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
            style = Stroke(width = w * 0.11f, join = StrokeJoin.Round),
        )

        // 3-peak Royal Crown inside the obsidian hex shield
        val crownPath = Path().apply {
            moveTo(w * 0.27f, h * 0.65f)
            lineTo(w * 0.24f, h * 0.40f)
            lineTo(w * 0.40f, h * 0.51f)
            lineTo(w * 0.50f, h * 0.31f)
            lineTo(w * 0.60f, h * 0.51f)
            lineTo(w * 0.76f, h * 0.40f)
            lineTo(w * 0.73f, h * 0.65f)
            close()
        }
        drawPath(
            path = crownPath,
            brush = Brush.linearGradient(
                colors = listOf(goldStart, goldMid, goldEnd),
                start = Offset(0f, h * 0.3f),
                end = Offset(w, h * 0.7f),
            ),
        )
    }
}

/**
 * Compact Royal Obsidian & Gold "ADMIN" Glass Pill for Admin profiles & posts.
 */
@Composable
fun AdminCrownPill(
    label: String = "ADMIN",
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1E172A), Color(0xFF100C18)),
                ),
            )
            .border(
                width = 0.9.dp,
                brush = Brush.linearGradient(listOf(Color(0xFFFFE082), Color(0xFFFF8F00))),
                shape = RoundedCornerShape(999.dp),
            )
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = null,
            tint = Color(0xFFFFCA28),
            modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = label,
            color = Color(0xFFFFE082),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.7.sp,
        )
    }
}

@Composable
fun DoubleTapHeartBurst(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (visible) 1.15f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "heart_burst_scale",
    )
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(380)),
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = LumoraHeartRed,
            modifier = Modifier
                .size(96.dp)
                .scale(scale),
        )
    }
}

@Composable
fun LumoraMediaSurface(
    mediaUrl: String,
    filterName: String = "Normal",
    contentDescription: String = "Lumora post media",
    modifier: Modifier = Modifier,
    brightness: Float = 0f,
    contrast: Float = 1f,
    saturation: Float = 1f,
    warmth: Float = 0f,
) {
    val colorFilter = remember(filterName, brightness, contrast, saturation, warmth) {
        MediaCodecUtil.buildColorFilter(filterName, brightness, contrast, saturation, warmth)
    }
    val decoded = remember(mediaUrl) { MediaCodecUtil.decodeDataUri(mediaUrl) }
    val isCloudVideo = remember(mediaUrl) {
        mediaUrl.startsWith("lumora-video://") ||
            mediaUrl.contains("/api/videos/") ||
            mediaUrl.endsWith(".mp4", ignoreCase = true) ||
            mediaUrl.endsWith(".webm", ignoreCase = true)
    }

    when {
        decoded != null -> Image(
            bitmap = decoded,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier = modifier,
        )
        isCloudVideo -> {
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF070B1A),
                            Color(0xFF1A1236),
                            Color(0xFF0D2137),
                        ),
                    ),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.2.dp, AuroraBrush, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play cloud video",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = AuroraCyan,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "CLOUD MOTION VIDEO",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                        )
                    }
                }
            }
        }
        mediaUrl.startsWith("http") || mediaUrl.startsWith("content://") -> AsyncImage(
            model = mediaUrl,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier = modifier,
        )
        else -> {
            // Rich generative aurora gradient canvas for text/audio cards or gradient media tokens
            val gradient = remember(mediaUrl) { gradientForToken(mediaUrl) }
            Box(
                modifier = modifier.background(gradient),
                contentAlignment = Alignment.Center,
            ) {
                LumoraLogoMark(size = 54.dp)
            }
        }
    }
}

fun gradientForToken(token: String): Brush {
    val palettes = listOf(
        listOf(AuroraCyan, AuroraIndigo, AuroraMagenta),
        listOf(AuroraIndigo, AuroraMagenta, AuroraCoral),
        listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF9333EA)),
        listOf(Color(0xFF065F46), Color(0xFF0EA5E9), Color(0xFF6366F1)),
        listOf(Color(0xFF831843), Color(0xFFDB2777), Color(0xFFFB7185)),
        listOf(Color(0xFF1E293B), Color(0xFF0284C7), Color(0xFF38BDF8)),
    )
    val index = abs(token.hashCode()) % palettes.size
    return Brush.linearGradient(palettes[index])
}

@Composable
fun MediaCarousel(
    mediaUrls: List<String>,
    filterName: String,
    taggedUsers: List<String>,
    aspectRatio: String,
    onDoubleTapLike: () -> Unit,
    onTagClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = if (mediaUrls.isEmpty()) listOf("aurora_card") else mediaUrls
    val pagerState = rememberPagerState(pageCount = { items.size })
    var showHeartBurst by remember { mutableStateOf(false) }
    var showTags by remember { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(700)
            showHeartBurst = false
        }
    }

    val ratio = when (aspectRatio) {
        "4:5" -> 0.8f
        "16:9" -> 16f / 9f
        else -> 1f
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            showHeartBurst = true
                            onDoubleTapLike()
                        },
                        onTap = {
                            if (taggedUsers.isNotEmpty()) {
                                showTags = !showTags
                            }
                        },
                    )
                },
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                LumoraMediaSurface(
                    mediaUrl = items[page],
                    filterName = filterName,
                    contentDescription = "Post media ${page + 1} of ${items.size}",
                    modifier = Modifier.fillMaxSize(),
                )
            }

            if (items.size > 1) {
                Surface(
                    color = Color.Black.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1}/${items.size}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            if (taggedUsers.isNotEmpty()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .size(28.dp)
                        .clickable { showTags = !showTags },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Show tagged people",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showTags && taggedUsers.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp),
                ) {
                    taggedUsers.take(4).forEach { tagUser ->
                        Surface(
                            color = Color.Black.copy(alpha = 0.82f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable { onTagClick(tagUser) },
                        ) {
                            Text(
                                text = "@$tagUser",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            DoubleTapHeartBurst(
                visible = showHeartBurst,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(items.size) { index ->
                    val active = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.5.dp)
                            .size(if (active) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (active) LumoraBlue else SeenRingGray.copy(alpha = 0.6f)),
                    )
                }
            }
        }
    }
}

/**
 * iOS-inspired Liquid Glass translucent container with specular top sheen and refractive aurora edge.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    elevation: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    val isDark = LocalLumoraColors.current.isDark
    val glassBase = if (isDark) Color(0xCC16161A) else Color(0xCCF7F8FC)
    val topSheen = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.72f)
    val bottomSheen = if (isDark) Color.White.copy(alpha = 0.03f) else Color.White.copy(alpha = 0.18f)
    val borderBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                Color.White.copy(alpha = 0.34f),
                AuroraCyan.copy(alpha = 0.24f),
                AuroraMagenta.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.10f),
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.92f),
                AuroraCyan.copy(alpha = 0.28f),
                AuroraIndigo.copy(alpha = 0.22f),
                Color.Black.copy(alpha = 0.08f),
            )
        },
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = AuroraIndigo.copy(alpha = if (isDark) 0.35f else 0.14f),
                spotColor = AuroraMagenta.copy(alpha = if (isDark) 0.25f else 0.10f),
            )
            .clip(shape)
            .background(glassBase)
            .background(
                Brush.verticalGradient(
                    colors = listOf(topSheen, Color.Transparent, bottomSheen),
                ),
            )
            .border(width = 1.dp, brush = borderBrush, shape = shape),
    ) {
        content()
    }
}

/**
 * Animated Aurora Jewel orbital loading indicator with breathing pulse and smooth rotating ring.
 */
@Composable
fun LumoraAuroraLoader(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    label: String? = null,
) {
    val infinite = rememberInfiniteTransition(label = "aurora_loader")
    val rotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "aurora_spin",
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "aurora_pulse",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(rotation),
            ) {
                val strokeWidth = this.size.width * 0.075f
                val inset = strokeWidth / 2f
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            AuroraCyan,
                            AuroraIndigo,
                            AuroraMagenta,
                            AuroraCoral,
                            AuroraGoldSpark,
                        ),
                    ),
                    startAngle = 0f,
                    sweepAngle = 300f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(this.size.width - strokeWidth, this.size.height - strokeWidth),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
            LumoraLogoMark(
                size = size * 0.56f,
                modifier = Modifier.scale(pulse),
            )
        }
        if (!label.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = LocalLumoraColors.current.secondaryText,
            )
        }
    }
}

@Composable
fun LumoraShimmerPostCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "liquid_shimmer")
    val shift by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_shift",
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            base.copy(alpha = 0.35f),
            base.copy(alpha = 0.85f),
            AuroraCyan.copy(alpha = 0.14f),
            base.copy(alpha = 0.35f),
        ),
        start = Offset(shift, 0f),
        end = Offset(shift + 320f, 240f),
    )

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(shimmerBrush))
            Spacer(Modifier.width(10.dp))
            Column {
                Box(Modifier.width(128.dp).height(12.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
                Spacer(Modifier.height(6.dp))
                Box(Modifier.width(78.dp).height(10.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(shimmerBrush),
        )
    }
}

enum class LumoraTab(val route: String, val label: String) {
    HOME("home", "Pulse"),
    EXPLORE("explore", "Prism"),
    CREATE("create", "Spark"),
    REELS("reels", "Motion"),
    PROFILE("profile", "Orbit"),
}

/**
 * Original Lumora Long-Press & Move Draggable Liquid Glass Navigation Dock.
 * - Tap any item for instant spring-animated navigation.
 * - Long-press anywhere on the dock and drag/move smoothly to glide the refractive
 *   glass lens across tabs with live magnetic dock motion and floating label preview!
 */
@Composable
fun LumoraBottomNavBar(
    currentTab: LumoraTab,
    userAvatar: String,
    userInitial: String,
    hasUnreadBadge: Boolean,
    onSelectTab: (LumoraTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalLumoraColors.current
    val isDark = ext.isDark
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val tabs = LumoraTab.entries

    var dockWidthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var hoveredIndex by remember(currentTab) { mutableIntStateOf(tabs.indexOf(currentTab).coerceAtLeast(0)) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val activeIndex = if (isDragging) hoveredIndex else tabs.indexOf(currentTab).coerceAtLeast(0)

    val animatedDockScale by animateFloatAsState(
        targetValue = if (isDragging) 1.055f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dock_drag_scale",
    )
    val animatedFloatX by animateFloatAsState(
        targetValue = if (isDragging) dragOffsetX else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "dock_float_x",
    )
    val animatedFloatY by animateFloatAsState(
        targetValue = if (isDragging) (dragOffsetY - 14f) else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "dock_float_y",
    )
    val animatedLensFraction by animateFloatAsState(
        targetValue = activeIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dock_lens_slide",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Floating Liquid Glass Label Pill shown while long-pressing & moving across tabs
        AnimatedVisibility(
            visible = isDragging,
            enter = fadeIn(tween(140)),
            exit = fadeOut(tween(140)),
        ) {
            Surface(
                color = if (isDark) Color(0xEE14182B) else Color(0xF2FFFFFF),
                shape = RoundedCornerShape(999.dp),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .border(1.dp, AuroraBrush, RoundedCornerShape(999.dp)),
            ) {
                Text(
                    text = tabs.getOrElse(activeIndex) { currentTab }.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .offset { IntOffset(animatedFloatX.roundToInt(), animatedFloatY.roundToInt()) }
                .graphicsLayer {
                    scaleX = animatedDockScale
                    scaleY = animatedDockScale
                }
                .onSizeChanged { dockWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(tabs) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { startOffset ->
                            isDragging = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val slotW = dockWidthPx / tabs.size
                            hoveredIndex = (startOffset.x / slotW).toInt().coerceIn(0, tabs.lastIndex)
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val slotW = dockWidthPx / tabs.size
                            val newIdx = (change.position.x / slotW).toInt().coerceIn(0, tabs.lastIndex)
                            if (newIdx != hoveredIndex) {
                                hoveredIndex = newIdx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            dragOffsetX = (dragOffsetX + dragAmount.x * 0.22f).coerceIn(-36f, 36f)
                            dragOffsetY = (dragOffsetY + dragAmount.y * 0.35f).coerceIn(-52f, 18f)
                        },
                        onDragEnd = {
                            val targetTab = tabs.getOrElse(hoveredIndex) { currentTab }
                            isDragging = false
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                            onSelectTab(targetTab)
                        },
                        onDragCancel = {
                            isDragging = false
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                        },
                    )
                },
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(34.dp),
                elevation = if (isDragging) 24.dp else 14.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isDragging) {
                            Modifier.border(1.4.dp, AuroraBrush, RoundedCornerShape(34.dp))
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    // Sliding refractive liquid-glass lens indicator behind the active/hovered tab
                    val innerWidthPx = (dockWidthPx - with(density) { 16.dp.toPx() }).coerceAtLeast(1f)
                    val slotWidthDp = with(density) { (innerWidthPx / tabs.size).toDp() }
                    val lensOffsetPx = (innerWidthPx / tabs.size) * animatedLensFraction

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(lensOffsetPx.roundToInt(), 0) }
                            .width(slotWidthDp)
                            .height(52.dp)
                            .padding(horizontal = 3.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                if (isDragging) {
                                    Brush.linearGradient(
                                        listOf(
                                            AuroraCyan.copy(alpha = 0.28f),
                                            AuroraIndigo.copy(alpha = 0.28f),
                                            AuroraMagenta.copy(alpha = 0.24f),
                                        ),
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(
                                            if (isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.08f),
                                            if (isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.03f),
                                        ),
                                    )
                                },
                            )
                            .border(
                                width = 0.9.dp,
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (isDark) 0.42f else 0.85f),
                                        Color.White.copy(alpha = 0.06f),
                                    ),
                                ),
                                shape = RoundedCornerShape(26.dp),
                            ),
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            val selected = idx == activeIndex
                            val iconScale by animateFloatAsState(
                                targetValue = when {
                                    isDragging && selected -> 1.24f
                                    selected -> 1.12f
                                    else -> 0.96f
                                },
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                                label = "tab_scale_${tab.route}",
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .testTag("nav_tab_${tab.route}")
                                    .clickable { onSelectTab(tab) },
                                contentAlignment = Alignment.Center,
                            ) {
                                when (tab) {
                                    LumoraTab.CREATE -> {
                                        // Original elevated Aurora Spark Prism Orb
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .scale(iconScale)
                                                .clip(CircleShape)
                                                .background(AuroraBrush)
                                                .border(1.2.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = tab.label,
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                    LumoraTab.PROFILE -> {
                                        Box(
                                            contentAlignment = Alignment.TopEnd,
                                            modifier = Modifier.scale(iconScale),
                                        ) {
                                            StoryRingAvatar(
                                                avatarData = userAvatar,
                                                fallbackInitial = userInitial,
                                                size = 28.dp,
                                                ringState = if (selected) StoryRingState.UNSEEN else StoryRingState.NONE,
                                            )
                                            if (hasUnreadBadge) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(LumoraHeartRed),
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        val icon = when (tab) {
                                            LumoraTab.HOME -> if (selected) Icons.Rounded.AutoAwesomeMosaic else Icons.Outlined.AutoAwesomeMosaic
                                            LumoraTab.EXPLORE -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
                                            LumoraTab.REELS -> if (selected) Icons.Rounded.SlowMotionVideo else Icons.Rounded.PlayCircleOutline
                                            else -> Icons.Rounded.AutoAwesome
                                        }
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = tab.label,
                                            tint = if (selected) MaterialTheme.colorScheme.onBackground else ext.secondaryText,
                                            modifier = Modifier
                                                .size(25.dp)
                                                .scale(iconScale),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatCompactCount(count: Long): String = when {
    count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
    count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
    else -> count.toString()
}

fun formatRelativeTime(timestamp: Timestamp?): String {
    if (timestamp == null) return "Just now"
    val diffSec = ((System.currentTimeMillis() - timestamp.toDate().time) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 60 -> "${diffSec}s"
        diffSec < 3600 -> "${diffSec / 60}m"
        diffSec < 86400 -> "${diffSec / 3600}h"
        diffSec < 604800 -> "${diffSec / 86400}d"
        else -> "${diffSec / 604800}w"
    }
}
