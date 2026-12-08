package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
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
 * Signature Frameless BanglaTok Sculpted Kinetic "B" Play Crest.
 * Zero background box or square frame — adapts crisp ink automatically to Light (#0B0C14)
 * and Dark (#FFFFFF) surfaces, with subtle chromatic Cyan/Purple optical depth on dark/glowing
 * surfaces, continuous diagonal diamond shimmer when animated, and a pulsing signal spark.
 */
@Composable
fun BanglaTokFramelessLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    onDarkSurface: Boolean = false,
    animated: Boolean = false,
    glowing: Boolean = false,
    tintOverride: Color? = null,
) {
    val isDark = onDarkSurface || LocalLumoraColors.current.isDark
    val inkColor = tintOverride ?: if (isDark) Color.White else Color(0xFF0B0C14)

    val motion = if (animated || glowing) rememberInfiniteTransition(label = "bt_crest_anim") else null
    val breathScale = motion?.animateFloat(
        initialValue = 0.965f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bt_crest_breath",
    )?.value ?: 1f

    val glowPulse = motion?.animateFloat(
        initialValue = 0.56f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bt_crest_glow",
    )?.value ?: 0.78f

    val shimmerShift = motion?.animateFloat(
        initialValue = -0.45f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bt_crest_shimmer",
    )?.value ?: -1f

    val sparkPulse = motion?.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bt_crest_spark",
    )?.value ?: 1f

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                if (animated) {
                    scaleX = breathScale
                    scaleY = breathScale
                }
            }
            .semantics { contentDescription = "BanglaTok logo" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val s = minOf(w, h) / 100f
        val ox = (w - 100f * s) / 2f
        val oy = (h - 100f * s) / 2f

        fun x(v: Float) = ox + v * s
        fun y(v: Float) = oy + v * s

        // Frameless radial atmospheric Neon Purple + Electric Blue bloom (zero box)
        if (glowing) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA855F7).copy(alpha = 0.42f * glowPulse),
                        Color(0xFF3987FF).copy(alpha = 0.22f * glowPulse),
                        Color.Transparent,
                    ),
                    center = Offset(x(46f), y(44f)),
                    radius = 66f * s,
                ),
                radius = 66f * s,
                center = Offset(x(46f), y(44f)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF25F4EE).copy(alpha = 0.24f * glowPulse),
                        Color(0xFF3987FF).copy(alpha = 0.28f * glowPulse),
                        Color.Transparent,
                    ),
                    center = Offset(x(64f), y(64f)),
                    radius = 52f * s,
                ),
                radius = 52f * s,
                center = Offset(x(64f), y(64f)),
            )
        }

        val ribbonStroke = Stroke(
            width = 11.2f * s,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        fun buildBOutline(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
            moveTo(x(26.5f + dx), y(15.5f + dy))
            lineTo(x(26.5f + dx), y(84.5f + dy))
            lineTo(x(54.5f + dx), y(84.5f + dy))
            cubicTo(x(75f + dx), y(84.5f + dy), x(83f + dx), y(73.5f + dy), x(83f + dx), y(62f + dy))
            cubicTo(x(83f + dx), y(53f + dy), x(75.5f + dx), y(47f + dy), x(65f + dx), y(46.2f + dy))
            cubicTo(x(74f + dx), y(44.2f + dy), x(79f + dx), y(37.8f + dy), x(79f + dx), y(30.2f + dy))
            cubicTo(x(79f + dx), y(20.5f + dy), x(70.5f + dx), y(15.5f + dy), x(53.5f + dx), y(15.5f + dy))
            close()
        }

        val bOutline = buildBOutline()

        // Signature subtle chromatic parallax edge (electric cyan left-up / neon purple right-down)
        if (tintOverride == null && (isDark || glowing)) {
            val offsetAmt = if (glowing) 2.2f else 1.4f
            drawPath(
                path = buildBOutline(dx = -offsetAmt, dy = -offsetAmt * 0.6f),
                color = Color(0xFF25F4EE).copy(alpha = if (glowing) 0.42f * glowPulse else 0.24f),
                style = ribbonStroke,
            )
            drawPath(
                path = buildBOutline(dx = offsetAmt, dy = offsetAmt * 0.7f),
                color = Color(0xFFA855F7).copy(alpha = if (glowing) 0.46f * glowPulse else 0.26f),
                style = ribbonStroke,
            )
        }

        // Dynamic sweeping specular shimmer brush when animated
        val crestBrush = if (animated && tintOverride == null) {
            val sheenPeak = if (isDark) Color(0xFFDCEBFF) else Color(0xFF3987FF)
            val startX = x(shimmerShift * 100f - 30f)
            val endX = x(shimmerShift * 100f + 30f)
            Brush.linearGradient(
                colors = listOf(inkColor, sheenPeak, inkColor),
                start = Offset(startX, y(10f)),
                end = Offset(endX, y(90f)),
            )
        } else {
            Brush.linearGradient(listOf(inkColor, inkColor))
        }

        // Crisp sculpted primary B ribbon
        drawPath(path = bOutline, brush = crestBrush, style = ribbonStroke)

        // Precision tapered center divider waist
        val waistPath = Path().apply {
            moveTo(x(26.5f), y(46.8f))
            lineTo(x(57.5f), y(46.8f))
        }
        drawPath(
            path = waistPath,
            brush = crestBrush,
            style = Stroke(width = 7.2f * s, cap = StrokeCap.Round),
        )

        // Signature inner rounded Play Triangle nestled cleanly in the lower counter
        val playTriangle = Path().apply {
            moveTo(x(42.5f), y(56.2f))
            lineTo(x(63.2f), y(65.5f))
            lineTo(x(42.5f), y(74.8f))
            close()
        }
        val playBrush = if (tintOverride == null) {
            Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color.White, Color(0xFFD6E6FF))
                } else {
                    listOf(Color(0xFF0B0C14), Color(0xFF282C44))
                },
            )
        } else {
            crestBrush
        }
        drawPath(path = playTriangle, brush = playBrush)
        drawPath(
            path = playTriangle,
            brush = playBrush,
            style = Stroke(width = 3.2f * s, join = StrokeJoin.Round, cap = StrokeCap.Round),
        )

        // Upper-chamber kinetic brand jewel spark dot
        val sparkCenter = Offset(x(47.2f), y(31.2f))
        if (tintOverride == null) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA855F7).copy(alpha = 0.45f * glowPulse),
                        Color.Transparent,
                    ),
                    center = sparkCenter,
                    radius = 10f * s * sparkPulse,
                ),
                radius = 10f * s * sparkPulse,
                center = sparkCenter,
            )
        }
        drawCircle(
            brush = if (tintOverride == null) {
                Brush.linearGradient(listOf(Color(0xFF25F4EE), Color(0xFF3987FF), Color(0xFFA855F7)))
            } else {
                crestBrush
            },
            radius = 4.9f * s * (if (animated) (0.94f + 0.08f * sparkPulse) else 1f),
            center = sparkCenter,
        )
    }
}

/**
 * Frameless theme-adaptive BanglaTok logo mark (zero white box or square background).
 */
@Composable
fun LumoraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    onDarkSurface: Boolean = false,
    animated: Boolean = false,
    glowing: Boolean = false,
) {
    BanglaTokFramelessLogo(
        modifier = modifier,
        size = size,
        onDarkSurface = onDarkSurface,
        animated = animated,
        glowing = glowing,
    )
}

/**
 * Hero frameless animated BanglaTok brand logo for Splash, Auth, and showcase headers.
 */
@Composable
fun LumoraPrimaryBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    onDarkSurface: Boolean = false,
    animated: Boolean = true,
    glowing: Boolean = true,
) {
    BanglaTokFramelessLogo(
        modifier = modifier,
        size = size,
        onDarkSurface = onDarkSurface,
        animated = animated,
        glowing = glowing,
    )
}

/**
 * Precision Sora-styled typographic BanglaTok wordmark with signature Electric Blue -> Neon Purple
 * accent on "Tok" and a subtly pulsing radiant spark dot.
 */
@Composable
fun BanglaTokBannerLogo(
    modifier: Modifier = Modifier,
    height: Dp = 36.dp,
    onDarkSurface: Boolean = false,
) {
    val isDark = onDarkSurface || LocalLumoraColors.current.isDark
    val fontSize = (height.value * 0.72f).coerceIn(18f, 36f).sp
    val primaryColor = if (isDark) Color.White else Color(0xFF0B0C14)
    val tokBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color(0xFF93C5FD), Color(0xFF3987FF), Color(0xFFA855F7))
        } else {
            listOf(Color(0xFF2563EB), Color(0xFF7C3AED))
        },
    )
    val sparkAnim = rememberInfiniteTransition(label = "bt_wordmark_spark")
    val dotScale by sparkAnim.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wordmark_dot_scale",
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Bangla",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.9).sp,
            ),
            color = primaryColor,
        )
        Text(
            text = "Tok",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.9).sp,
                brush = tokBrush,
            ),
        )
        Spacer(Modifier.width(3.dp))
        Box(
            modifier = Modifier
                .offset(y = (-6).dp)
                .scale(dotScale)
                .size((height.value * 0.20f).coerceIn(5.5f, 9.5f).dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF25F4EE), Color(0xFF3987FF), Color(0xFFA855F7))),
                ),
        )
    }
}

/**
 * Legacy compatibility alias — delegates cleanly to BanglaTokBannerLogo (zero legacy branding).
 */
@Composable
fun LumoraWordmark(
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
    color: Color = MaterialTheme.colorScheme.onBackground,
) {
    val isDarkSurface = color.red > 0.7f && color.green > 0.7f && color.blue > 0.7f
    BanglaTokBannerLogo(
        modifier = modifier,
        height = height,
        onDarkSurface = isDarkSurface,
    )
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
                    text = fallbackInitial.take(1).uppercase().ifBlank { "B" },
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
 * Animated BanglaTok Official Verified Badge:
 * 12-petal scalloped rosette with orbiting Cyan -> Electric Blue -> Neon Purple gradient,
 * diagonal diamond light-sheen sweep, and soft breathing aura.
 */
@Composable
fun VerifiedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 17.dp,
    onDarkMedia: Boolean = false,
    animated: Boolean = true,
) {
    LumoraJewelVerifiedBadge(
        modifier = modifier,
        size = size,
        shimmer = animated,
        onDarkMedia = onDarkMedia,
    )
}

/**
 * Exclusive Lumora Admin Royal Obsidian & Molten Gold Hex-Crown Seal.
 */
@Composable
fun AdminBadge(
    modifier: Modifier = Modifier,
    size: Dp = 19.dp,
) {
    LumoraAdminCrownShield(
        modifier = modifier,
        size = size,
    )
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
    contentDescription: String = "BanglaTok media",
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
                LumoraLogoMark(size = 54.dp, onDarkSurface = true, animated = false)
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
 * Signature BanglaTok Brand Loading Animation:
 * Combines a breathing BanglaTok logo crest with expanding dual-color sonar pulse rings
 * and BanglaTok's iconic 3D counter-orbiting Cyan (#25F4EE) + Hot-Pink (#FE2C55) fusion orbs.
 */
@Composable
fun LumoraAuroraLoader(
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    label: String? = null,
) {
    BanglaTokBrandLoader(
        modifier = modifier,
        size = size,
        label = label,
        showLogo = true,
    )
}

@Composable
fun BanglaTokBrandLoader(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    label: String? = null,
    showLogo: Boolean = true,
) {
    val infinite = rememberInfiniteTransition(label = "banglatok_brand_loader")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bt_orbit_angle",
    )
    val sonarPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bt_sonar",
    )
    val logoBreath by infinite.animateFloat(
        initialValue = 0.93f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(820, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bt_logo_breath",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (showLogo) {
            Box(
                modifier = Modifier.size(size),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = this.size.width / 2f
                    val cy = this.size.height / 2f
                    val maxR = this.size.minDimension / 2f

                    // Expanding dual-tone sonar ripple rings
                    val r1 = maxR * (0.45f + 0.52f * sonarPhase)
                    val a1 = (1f - sonarPhase).coerceIn(0f, 1f) * 0.45f
                    drawCircle(
                        color = Color(0xFF25F4EE).copy(alpha = a1),
                        radius = r1,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                    val secondPhase = (sonarPhase + 0.5f) % 1f
                    val r2 = maxR * (0.45f + 0.52f * secondPhase)
                    val a2 = (1f - secondPhase).coerceIn(0f, 1f) * 0.42f
                    drawCircle(
                        color = Color(0xFFFE2C55).copy(alpha = a2),
                        radius = r2,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // Counter-rotating kinetic Cyan + Hot-Pink energy arcs around crest
                    val strokeW = (this.size.width * 0.068f).coerceAtLeast(2.6.dp.toPx())
                    val inset = strokeW * 1.4f
                    val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, Color(0xFF25F4EE), Color.White.copy(alpha = 0.9f), Color.Transparent),
                        ),
                        startAngle = orbitAngle,
                        sweepAngle = 128f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, Color(0xFFFE2C55), Color(0xFFFF6B8B), Color.Transparent),
                        ),
                        startAngle = orbitAngle + 180f,
                        sweepAngle = 128f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                }

                // Breathing frameless BanglaTok logo crest at the core
                LumoraLogoMark(
                    size = size * 0.56f,
                    animated = true,
                    glowing = true,
                    modifier = Modifier.scale(logoBreath),
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        // Iconic BanglaTok 3D dual-orb Cyan + Hot-Pink crossing kinetic pulse
        BanglaTokInlineLoader(
            dotSize = if (showLogo) 9.dp else 8.dp,
            travelWidth = if (showLogo) 34.dp else 28.dp,
        )

        if (!label.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = LocalLumoraColors.current.secondaryText,
            )
        }
    }
}

/**
 * Compact signature BanglaTok kinetic dual-orb loader (Cyan #25F4EE & Hot-Pink #FE2C55)
 * with 3D orbital depth scaling and luminous center crossing fusion glow.
 * Replaces generic Material CircularProgressIndicator spinners across buttons, uploads & feeds.
 */
@Composable
fun BanglaTokInlineLoader(
    modifier: Modifier = Modifier,
    dotSize: Dp = 8.dp,
    travelWidth: Dp = 28.dp,
) {
    val infinite = rememberInfiniteTransition(label = "bt_inline_loader")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * kotlin.math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(920, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bt_orb_phase",
    )

    Canvas(
        modifier = modifier
            .width(travelWidth + dotSize * 1.4f)
            .height(dotSize * 1.65f),
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = dotSize.toPx() / 2f
        val amp = (size.width - dotSize.toPx() * 1.4f) / 2f

        val cosP = kotlin.math.cos(phase.toDouble()).toFloat()
        val sinP = kotlin.math.sin(phase.toDouble()).toFloat()

        // Cyan orb orbits left <-> right; Pink orb orbits in exact opposite 3D phase
        val cyanX = cx - amp * cosP
        val pinkX = cx + amp * cosP
        val cyanScale = 1f + 0.24f * sinP
        val pinkScale = 1f - 0.24f * sinP

        val cyanR = baseR * cyanScale
        val pinkR = baseR * pinkScale
        val cyanColor = Color(0xFF25F4EE)
        val pinkColor = Color(0xFFFE2C55)

        // Draw back orb first, then front orb for authentic 3D depth crossing
        if (sinP >= 0f) {
            drawCircle(color = pinkColor.copy(alpha = 0.26f), radius = pinkR * 1.55f, center = Offset(pinkX, cy))
            drawCircle(color = pinkColor, radius = pinkR, center = Offset(pinkX, cy))
            drawCircle(color = cyanColor.copy(alpha = 0.30f), radius = cyanR * 1.55f, center = Offset(cyanX, cy))
            drawCircle(color = cyanColor, radius = cyanR, center = Offset(cyanX, cy))
        } else {
            drawCircle(color = cyanColor.copy(alpha = 0.26f), radius = cyanR * 1.55f, center = Offset(cyanX, cy))
            drawCircle(color = cyanColor, radius = cyanR, center = Offset(cyanX, cy))
            drawCircle(color = pinkColor.copy(alpha = 0.30f), radius = pinkR * 1.55f, center = Offset(pinkX, cy))
            drawCircle(color = pinkColor, radius = pinkR, center = Offset(pinkX, cy))
        }

        // Luminous fusion flare when the two orbs intersect at center
        val overlap = (1f - kotlin.math.abs(cosP) / 0.38f).coerceIn(0f, 1f)
        if (overlap > 0f) {
            drawCircle(
                color = Color.White.copy(alpha = overlap * 0.92f),
                radius = baseR * (0.55f + 0.35f * overlap),
                center = Offset(cx, cy),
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
    DISCOVER("discover", "Discover"),
    CREATE("create", "Create"),
    INBOX("inbox", "Inbox"),
    PROFILE("profile", "Profile"),
}

/**
 * Authentic iOS-Style Pure White Frosted Floating Glass Navigation Bar.
 * Features a spring-animated floating pill indicator that smoothly slides on tap
 * AND lifts + tracks horizontally in real time during long-press drag gestures with haptics.
 */
@Composable
fun LumoraBottomNavBar(
    currentTab: LumoraTab,
    userAvatar: String,
    userInitial: String,
    hasUnreadBadge: Boolean,
    unreadCount: Int = 0,
    onSelectTab: (LumoraTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val tabs = LumoraTab.entries

    var dockWidthPx by remember { mutableFloatStateOf(1f) }
    var isDraggingPill by remember { mutableStateOf(false) }
    var dragFingerX by remember { mutableFloatStateOf(0f) }
    var hoveredIndex by remember(currentTab) { mutableIntStateOf(tabs.indexOf(currentTab).coerceAtLeast(0)) }

    val activeIndex = if (isDraggingPill) hoveredIndex else tabs.indexOf(currentTab).coerceAtLeast(0)
    val slotWidthPx = (dockWidthPx / tabs.size).coerceAtLeast(1f)
    val targetIndicatorX = if (isDraggingPill) {
        (dragFingerX - slotWidthPx / 2f).coerceIn(0f, (dockWidthPx - slotWidthPx).coerceAtLeast(0f))
    } else {
        activeIndex * slotWidthPx
    }

    val animatedPillX by animateFloatAsState(
        targetValue = targetIndicatorX,
        animationSpec = if (isDraggingPill) {
            spring(dampingRatio = 0.68f, stiffness = 480f)
        } else {
            spring(dampingRatio = 0.62f, stiffness = 360f)
        },
        label = "ios_pill_x",
    )
    // Velocity-aware liquid squash-and-stretch factor while pill glides between tabs
    val travelRatio = (kotlin.math.abs(targetIndicatorX - animatedPillX) / slotWidthPx).coerceIn(0f, 1.35f)
    val liquidScaleX by animateFloatAsState(
        targetValue = (if (isDraggingPill) 1.12f else 1f) + travelRatio * 0.20f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "ios_pill_stretch_x",
    )
    val liquidScaleY by animateFloatAsState(
        targetValue = (if (isDraggingPill) 1.04f else 1f) - travelRatio * 0.08f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "ios_pill_stretch_y",
    )
    val orbRotation by animateFloatAsState(
        targetValue = if (activeIndex == tabs.indexOf(LumoraTab.CREATE)) 45f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "upload_orb_rotation",
    )

    val isDarkDock = LocalLumoraColors.current.isDark || currentTab == LumoraTab.HOME
    val activeInk = if (isDarkDock) Color.White else Color(0xFF0B0C14)
    val inactiveInk = if (isDarkDock) Color(0xFF9399B2) else Color(0xFF6B7085)

    val dockGradient = if (isDarkDock) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xEB151726),
                Color(0xF20C0D16),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFAFFFFFF),
                Color(0xF2F3F5FA),
            ),
        )
    }
    val dockBorderBrush = if (isDarkDock) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.22f),
                Color(0xFFA855F7).copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.06f),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White, Color(0xFFDDE1EC)),
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Finger-tracking floating frosted glass tooltip pill during long-press drag scrub
        AnimatedVisibility(
            visible = isDraggingPill,
            enter = fadeIn(tween(110)) + androidx.compose.animation.scaleIn(initialScale = 0.82f, animationSpec = spring(dampingRatio = 0.68f, stiffness = 460f)),
            exit = fadeOut(tween(110)) + androidx.compose.animation.scaleOut(targetScale = 0.82f, animationSpec = tween(110)),
        ) {
            val normalizedCenter = ((animatedPillX + slotWidthPx / 2f) - dockWidthPx / 2f)
                .coerceIn(-dockWidthPx * 0.34f, dockWidthPx * 0.34f)
            val tooltipOffsetDp = with(density) { normalizedCenter.toDp() }
            Surface(
                color = if (isDarkDock) Color(0xF2151726) else Color(0xFAFFFFFF),
                shape = RoundedCornerShape(999.dp),
                shadowElevation = 14.dp,
                border = BorderStroke(
                    1.dp,
                    if (isDarkDock) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.08f),
                ),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .offset(x = tooltipOffsetDp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFFA855F7), Color(0xFF3987FF))),
                            ),
                    )
                    Text(
                        text = tabs.getOrElse(activeIndex) { currentTab }.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = activeInk,
                    )
                }
            }
        }

        // Theme-Adaptive Frosted Liquid-Glass Floating Capsule Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 22.dp,
                    shape = RoundedCornerShape(34.dp),
                    ambientColor = if (isDarkDock) Color(0xFF3987FF).copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.18f),
                    spotColor = if (isDarkDock) Color(0xFFA855F7).copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.22f),
                )
                .clip(RoundedCornerShape(34.dp))
                .background(dockGradient)
                .border(
                    width = 1.dp,
                    brush = dockBorderBrush,
                    shape = RoundedCornerShape(34.dp),
                )
                .padding(horizontal = 6.dp, vertical = 5.dp)
                .onSizeChanged { dockWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(tabs) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { startOffset ->
                            isDraggingPill = true
                            dragFingerX = startOffset.x
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val slotW = dockWidthPx / tabs.size
                            hoveredIndex = (startOffset.x / slotW).toInt().coerceIn(0, tabs.lastIndex)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            dragFingerX = change.position.x
                            val slotW = dockWidthPx / tabs.size
                            val newIdx = (change.position.x / slotW).toInt().coerceIn(0, tabs.lastIndex)
                            if (newIdx != hoveredIndex) {
                                hoveredIndex = newIdx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            val targetTab = tabs.getOrElse(hoveredIndex) { currentTab }
                            isDraggingPill = false
                            onSelectTab(targetTab)
                        },
                        onDragCancel = {
                            isDraggingPill = false
                        },
                    )
                },
        ) {
            // Velocity-Stretched Liquid-Glass Pill Indicator with glossy top specular glint
            val slotWidthDp = with(density) { slotWidthPx.toDp() }
            val offsetXDp = with(density) { animatedPillX.toDp() }
            Box(
                modifier = Modifier
                    .offset(x = offsetXDp)
                    .width(slotWidthDp)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = liquidScaleX
                        scaleY = liquidScaleY
                    }
                    .padding(horizontal = 2.dp, vertical = 1.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            when {
                                isDraggingPill && isDarkDock -> listOf(
                                    Color(0xFFA855F7).copy(alpha = 0.28f),
                                    Color(0xFF3987FF).copy(alpha = 0.20f),
                                )
                                isDraggingPill -> listOf(
                                    Color(0xFFA855F7).copy(alpha = 0.16f),
                                    Color(0xFF3987FF).copy(alpha = 0.12f),
                                )
                                isDarkDock -> listOf(
                                    Color.White.copy(alpha = 0.13f),
                                    Color.White.copy(alpha = 0.06f),
                                )
                                else -> listOf(
                                    Color(0xFF0B0C14).copy(alpha = 0.055f),
                                    Color(0xFF0B0C14).copy(alpha = 0.095f),
                                )
                            },
                        ),
                    )
                    .border(
                        width = if (isDraggingPill) 1.15.dp else 0.75.dp,
                        brush = Brush.verticalGradient(
                            if (isDarkDock) {
                                listOf(
                                    Color.White.copy(alpha = 0.30f),
                                    if (isDraggingPill) Color(0xFFA855F7).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f),
                                )
                            } else {
                                listOf(
                                    Color.White.copy(alpha = 0.95f),
                                    if (isDraggingPill) Color(0xFF3987FF).copy(alpha = 0.32f) else Color.Black.copy(alpha = 0.06f),
                                )
                            },
                        ),
                        shape = RoundedCornerShape(26.dp),
                    ),
            ) {
                // Glossy top specular crescent inside moving pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(2.5.dp)
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = if (isDarkDock) 0.36f else 0.80f)),
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val selected = idx == activeIndex
                    val itemScale by animateFloatAsState(
                        targetValue = when {
                            isDraggingPill && selected -> 1.16f
                            selected -> 1.07f
                            else -> 0.95f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "ios_tab_scale_${tab.route}",
                    )
                    val itemLiftY by animateDpAsState(
                        targetValue = when {
                            isDraggingPill && selected -> (-3.5).dp
                            selected -> (-2).dp
                            else -> 0.dp
                        },
                        animationSpec = spring(
                            dampingRatio = 0.65f,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "ios_tab_lift_${tab.route}",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .testTag("nav_tab_${tab.route}")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelectTab(tab) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (tab == LumoraTab.CREATE) {
                            // Signature BanglaTok Neon Purple -> Electric Blue Glowing Circular Plus Orb
                            Box(
                                modifier = Modifier
                                    .offset(y = itemLiftY)
                                    .scale(itemScale)
                                    .size(48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                // Soft ambient luminous halo
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFFA855F7).copy(alpha = if (selected) 0.48f else 0.32f),
                                                    Color(0xFF3987FF).copy(alpha = 0.14f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ),
                                )
                                // Glossy gradient circular orb
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = CircleShape,
                                            ambientColor = Color(0xFF3987FF).copy(alpha = 0.45f),
                                            spotColor = Color(0xFFA855F7).copy(alpha = 0.55f),
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFA855F7),
                                                    Color(0xFF3987FF),
                                                ),
                                            ),
                                        )
                                        .border(
                                            width = 1.2.dp,
                                            brush = Brush.verticalGradient(
                                                listOf(Color.White.copy(alpha = 0.72f), Color(0xFF3987FF).copy(alpha = 0.35f)),
                                            ),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    LumoraDualToneIcon(
                                        type = LumoraIconType.PLUS,
                                        contentDescription = "Create",
                                        size = 19.dp,
                                        selected = true,
                                        tint = Color.White,
                                        activeTint = Color.White,
                                        secondaryTint = Color.White,
                                        modifier = Modifier.graphicsLayer { rotationZ = orbRotation },
                                    )
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .offset(y = itemLiftY)
                                    .scale(itemScale),
                            ) {
                                Box(contentAlignment = Alignment.TopEnd) {
                                    when (tab) {
                                        LumoraTab.PROFILE -> {
                                            if (userAvatar.isNotBlank()) {
                                                StoryRingAvatar(
                                                    avatarData = userAvatar,
                                                    fallbackInitial = userInitial,
                                                    size = 24.dp,
                                                    ringState = if (selected) StoryRingState.UNSEEN else StoryRingState.NONE,
                                                )
                                            } else {
                                                LumoraDualToneIcon(
                                                    type = LumoraIconType.PROFILE,
                                                    contentDescription = tab.label,
                                                    size = 23.dp,
                                                    selected = selected,
                                                    tint = inactiveInk,
                                                    activeTint = activeInk,
                                                )
                                            }
                                        }
                                        LumoraTab.INBOX -> {
                                            LumoraDualToneIcon(
                                                type = LumoraIconType.MESSAGES,
                                                contentDescription = tab.label,
                                                size = 23.dp,
                                                selected = selected,
                                                tint = inactiveInk,
                                                activeTint = activeInk,
                                            )
                                            if (hasUnreadBadge || unreadCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .offset(x = 6.dp, y = (-4).dp)
                                                        .clip(RoundedCornerShape(999.dp))
                                                        .background(Color(0xFFFE2C55))
                                                        .border(
                                                            1.2.dp,
                                                            if (isDarkDock) Color(0xFF10111A) else Color.White,
                                                            RoundedCornerShape(999.dp),
                                                        )
                                                        .padding(horizontal = if (unreadCount > 0) 4.dp else 0.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (unreadCount > 0) {
                                                        Text(
                                                            text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                                            color = Color.White,
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                        )
                                                    } else {
                                                        Spacer(Modifier.size(8.dp))
                                                    }
                                                }
                                            }
                                        }
                                        else -> {
                                            val iconType = when (tab) {
                                                LumoraTab.HOME -> LumoraIconType.HOME
                                                LumoraTab.DISCOVER -> LumoraIconType.EXPLORE
                                                else -> LumoraIconType.HOME
                                            }
                                            LumoraDualToneIcon(
                                                type = iconType,
                                                contentDescription = tab.label,
                                                size = 23.dp,
                                                selected = selected,
                                                tint = inactiveInk,
                                                activeTint = activeInk,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = tab.label,
                                    color = if (selected) activeInk else inactiveInk,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Instagram-style Follow Button with spring feedback, Follow / Follow Back / Requested / Following ▾ states,
 * and optional dropdown management sheet (Close Friends, Mute, Restrict, Unfollow).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstagramFollowButton(
    isFollowing: Boolean,
    isFollowedByPeer: Boolean = false,
    isRequested: Boolean = false,
    username: String = "",
    isCloseFriend: Boolean = false,
    isMuted: Boolean = false,
    isRestricted: Boolean = false,
    compact: Boolean = false,
    onFollowClick: () -> Unit,
    onUnfollowClick: () -> Unit = onFollowClick,
    onToggleCloseFriend: (() -> Unit)? = null,
    onToggleMute: (() -> Unit)? = null,
    onToggleRestrict: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val ext = LocalLumoraColors.current
    var showManageSheet by remember { mutableStateOf(false) }

    val label = when {
        isFollowing -> "Following"
        isRequested -> "Requested"
        isFollowedByPeer -> "Follow Back"
        else -> "Follow"
    }
    val igBlue = Color(0xFF0095F6)
    val bgColor = when {
        isFollowing || isRequested -> if (ext.isDark) Color(0xFF262629) else Color(0xFFEFEFEF)
        else -> igBlue
    }
    val contentColor = when {
        isFollowing || isRequested -> MaterialTheme.colorScheme.onSurface
        else -> Color.White
    }

    val scale by animateFloatAsState(
        targetValue = if (isFollowing) 1f else 1.01f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "ig_follow_scale",
    )

    Surface(
        onClick = {
            if (isFollowing && (onToggleCloseFriend != null || onToggleMute != null || onToggleRestrict != null)) {
                showManageSheet = true
            } else if (isFollowing) {
                onUnfollowClick()
            } else {
                onFollowClick()
            }
        },
        shape = RoundedCornerShape(if (compact) 8.dp else 10.dp),
        color = bgColor,
        modifier = modifier
            .scale(scale)
            .height(if (compact) 34.dp else 38.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 14.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                color = contentColor,
                style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            if (isFollowing && (onToggleCloseFriend != null || onToggleMute != null || onToggleRestrict != null)) {
                Spacer(Modifier.width(3.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Manage following",
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }

    if (showManageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showManageSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = if (username.isNotBlank()) "@$username" else "Following Options",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = 8.dp),
                )
                HorizontalDivider(color = ext.hairlineBorder)
                onToggleCloseFriend?.let { toggle ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                toggle()
                                showManageSheet = false
                            }
                            .padding(vertical = 13.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (isCloseFriend) "Remove from Close Friends" else "Add to Close Friends",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        Icon(
                            imageVector = Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = if (isCloseFriend) LumoraGreen else ext.secondaryText,
                        )
                    }
                }
                onToggleMute?.let { toggle ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                toggle()
                                showManageSheet = false
                            }
                            .padding(vertical = 13.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (isMuted) "Unmute videos & stories" else "Mute",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        Icon(
                            imageVector = Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = if (isMuted) Color(0xFFFE2C55) else ext.secondaryText,
                        )
                    }
                }
                onToggleRestrict?.let { toggle ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                toggle()
                                showManageSheet = false
                            }
                            .padding(vertical = 13.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (isRestricted) "Unrestrict" else "Restrict",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = if (isRestricted) Color(0xFFFE2C55) else ext.secondaryText,
                        )
                    }
                }
                HorizontalDivider(color = ext.hairlineBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onUnfollowClick()
                            showManageSheet = false
                        }
                        .padding(vertical = 14.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Unfollow",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFE2C55),
                    )
                    Icon(
                        imageVector = Icons.Rounded.PersonRemove,
                        contentDescription = null,
                        tint = Color(0xFFFE2C55),
                    )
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

/**
 * Custom BanglaTok Pull-to-Refresh wrapper with a floating animated frameless B crest indicator.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanglaTokPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorTopPadding: Dp = 12.dp,
    onDarkSurface: Boolean = false,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    val isDark = onDarkSurface || LocalLumoraColors.current.isDark

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = state,
        modifier = modifier,
        indicator = {
            val fraction = state.distanceFraction.coerceIn(0f, 1.5f)
            val showIndicator = isRefreshing || fraction > 0.06f
            if (showIndicator) {
                val spinTransition = rememberInfiniteTransition(label = "bt_ptr_spin")
                val spinAngle by spinTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1050, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                    label = "bt_ptr_angle",
                )
                val pullOffsetY = ((fraction.coerceAtMost(1.25f) * 56f) + indicatorTopPadding.value).dp
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = if (isRefreshing) indicatorTopPadding + 14.dp else pullOffsetY - 40.dp)
                        .size(46.dp)
                        .graphicsLayer {
                            val sc = if (isRefreshing) 1f else (0.55f + 0.45f * fraction.coerceAtMost(1f))
                            scaleX = sc
                            scaleY = sc
                            alpha = if (isRefreshing) 1f else (fraction * 1.4f).coerceIn(0f, 1f)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 2.4.dp.toPx()
                        val inset = strokeW
                        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                        drawCircle(
                            color = if (isDark) Color(0xCC121220) else Color(0xE6FFFFFF),
                            radius = size.minDimension / 2f,
                        )
                        if (isRefreshing) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(Color.Transparent, Color(0xFFA855F7), Color(0xFF3987FF), Color.Transparent),
                                ),
                                startAngle = spinAngle,
                                sweepAngle = 210f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        } else {
                            drawArc(
                                brush = Brush.linearGradient(listOf(Color(0xFFA855F7), Color(0xFF3987FF))),
                                startAngle = -90f,
                                sweepAngle = (fraction.coerceAtMost(1f) * 320f),
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }
                    }
                    BanglaTokFramelessLogo(
                        size = 24.dp,
                        onDarkSurface = isDark,
                        animated = isRefreshing,
                        glowing = isRefreshing,
                    )
                }
            }
        },
        content = content,
    )
}

