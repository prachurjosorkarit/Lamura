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
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
 * Original "Aurora Jewel" Lumora vector emblem drawn with Jetpack Compose Canvas.
 */
@Composable
fun LumoraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Lumora Aurora Jewel emblem" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val corner = w * 0.26f

        // Rounded squircle with diagonal Aurora gradient
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = AuroraGradientColors,
                start = Offset(0f, 0f),
                end = Offset(w, h),
            ),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(corner, corner),
        )

        // Open white orbital ring with upper-right gap
        val ringInset = w * 0.21f
        val ringSize = w - ringInset * 2f
        drawArc(
            color = Color.White,
            startAngle = 0f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(ringInset, ringInset),
            size = Size(ringSize, ringSize),
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round),
        )

        // Crisp white 4-point star centered
        val cx = w * 0.5f
        val cy = h * 0.5f
        val rOuter = w * 0.20f
        val rCtrl = w * 0.032f
        val starPath = Path().apply {
            moveTo(cx, cy - rOuter)
            cubicTo(cx + rCtrl, cy - rCtrl, cx + rCtrl, cy - rCtrl, cx + rOuter, cy)
            cubicTo(cx + rCtrl, cy + rCtrl, cx + rCtrl, cy + rCtrl, cx, cy + rOuter)
            cubicTo(cx - rCtrl, cy + rCtrl, cx - rCtrl, cy + rCtrl, cx - rOuter, cy)
            cubicTo(cx - rCtrl, cy - rCtrl, cx - rCtrl, cy - rCtrl, cx, cy - rOuter)
            close()
        }
        drawPath(path = starPath, color = Color.White)

        // Golden spark dot sitting in the upper-right gap
        drawCircle(
            color = AuroraGoldSpark,
            radius = w * 0.064f,
            center = Offset(w * 0.72f, h * 0.28f),
        )
    }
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

@Composable
fun VerifiedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(LumoraBlue)
            .semantics { contentDescription = "Verified Lumora account" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.68f),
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

    when {
        decoded != null -> Image(
            bitmap = decoded,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier = modifier,
        )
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
    HOME("home", "Home"),
    EXPLORE("explore", "Search"),
    CREATE("create", "Create"),
    REELS("reels", "Reels"),
    PROFILE("profile", "Profile"),
}

/**
 * Floating iOS Liquid Glass Capsule Bottom Navigation Bar with spring-animated active glass pill.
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            elevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LumoraTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.14f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "tab_scale_${tab.route}",
                    )
                    val pillColor by animateColorAsState(
                        targetValue = when {
                            selected && isDark -> Color.White.copy(alpha = 0.16f)
                            selected && !isDark -> Color.Black.copy(alpha = 0.08f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(220),
                        label = "tab_pill_${tab.route}",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .padding(horizontal = 3.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillColor)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        width = 0.8.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = if (isDark) 0.36f else 0.85f),
                                                Color.White.copy(alpha = 0.05f),
                                            ),
                                        ),
                                        shape = RoundedCornerShape(24.dp),
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .testTag("nav_tab_${tab.route}")
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (tab == LumoraTab.PROFILE) {
                            Box(
                                contentAlignment = Alignment.TopEnd,
                                modifier = Modifier.scale(iconScale),
                            ) {
                                StoryRingAvatar(
                                    avatarData = userAvatar,
                                    fallbackInitial = userInitial,
                                    size = 26.dp,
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
                        } else {
                            val icon = when (tab) {
                                LumoraTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                LumoraTab.EXPLORE -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                                LumoraTab.CREATE -> if (selected) Icons.Filled.AddBox else Icons.Outlined.AddBox
                                LumoraTab.REELS -> if (selected) Icons.Filled.Movie else Icons.Outlined.Movie
                                LumoraTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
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
