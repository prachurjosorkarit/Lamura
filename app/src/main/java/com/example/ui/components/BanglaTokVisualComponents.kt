package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MediaCodecUtil
import com.example.data.model.CreatorLevel
import com.example.data.model.MediaFilterPreset
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokBlue
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TabularCounterStyle
import com.example.ui.theme.TikTokHotPink
import com.example.ui.theme.rememberBanglaTokHaptic
import kotlinx.coroutines.delay

enum class BanglaTokNavTab { HOME, EXPLORE, CREATE, INBOX, PROFILE }

/**
 * Minimal fast spring pop-in Splash Screen with live neon shimmer.
 */
@Composable
fun BanglaTokSplashOverlay(
    onFinished: () -> Unit,
) {
    var poppedIn by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        poppedIn = true
        delay(1050)
        visible = false
        delay(240)
        onFinished()
    }

    val logoScale by animateFloatAsState(
        targetValue = if (poppedIn) 1f else 0.62f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "splashScale",
    )

    val infinite = rememberInfiniteTransition(label = "splashShimmer")
    val shimmerX by infinite.animateFloat(
        initialValue = -220f,
        targetValue = 420f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(240)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1A1035), ObsidianBg),
                        radius = 900f,
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(logoScale),
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(TikTokHotPink, BanglaTokPurple, AuroraCyan)),
                            shape = RoundedCornerShape(28.dp),
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.banglatok_v3_launcher_icon_1797085942263),
                        contentDescription = "BanglaTok logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent),
                                start = Offset(shimmerX, 0f),
                                end = Offset(shimmerX + 95f, size.height),
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "BanglaTok",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Create · Share · Enjoy · v4.0",
                    style = MaterialTheme.typography.labelMedium,
                    color = AuroraCyan.copy(alpha = 0.9f),
                )
            }
        }
    }
}

/**
 * Floating Frosted-Glass Navigation Dock with animated neon glow & safe navigation bar insets.
 */
@Composable
fun FloatingGlassNavigationDock(
    selectedTab: BanglaTokNavTab,
    unreadChatsCount: Int,
    onSelectTab: (BanglaTokNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current
    val haptic = rememberBanglaTokHaptic()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ext.glassSurface,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        ext.accentPrimary.copy(alpha = 0.45f),
                        ext.hairlineBorder,
                        ext.accentSecondary.copy(alpha = 0.45f),
                    ),
                ),
            ),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DockNavItem(
                    label = strings.home,
                    selected = selectedTab == BanglaTokNavTab.HOME,
                    activeIcon = Icons.Rounded.Home,
                    inactiveIcon = Icons.Outlined.Home,
                    tag = "nav_home_tab",
                    onClick = {
                        haptic.tap()
                        onSelectTab(BanglaTokNavTab.HOME)
                    },
                    modifier = Modifier.weight(1f),
                )
                DockNavItem(
                    label = strings.explore,
                    selected = selectedTab == BanglaTokNavTab.EXPLORE,
                    activeIcon = Icons.Rounded.Explore,
                    inactiveIcon = Icons.Outlined.Explore,
                    tag = "nav_explore_tab",
                    onClick = {
                        haptic.tap()
                        onSelectTab(BanglaTokNavTab.EXPLORE)
                    },
                    modifier = Modifier.weight(1f),
                )

                // Glowing Neon Center Create Button
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ext.accentPrimary, BanglaTokPurple, ext.accentSecondary),
                            ),
                        )
                        .border(1.2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .clickable {
                            haptic.success()
                            onSelectTab(BanglaTokNavTab.CREATE)
                        }
                        .testTag("nav_create_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.create,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }

                DockNavItem(
                    label = strings.inbox,
                    selected = selectedTab == BanglaTokNavTab.INBOX,
                    activeIcon = Icons.Rounded.Mail,
                    inactiveIcon = Icons.Outlined.MailOutline,
                    badgeCount = unreadChatsCount,
                    tag = "nav_inbox_tab",
                    onClick = {
                        haptic.tap()
                        onSelectTab(BanglaTokNavTab.INBOX)
                    },
                    modifier = Modifier.weight(1f),
                )
                DockNavItem(
                    label = strings.profile,
                    selected = selectedTab == BanglaTokNavTab.PROFILE,
                    activeIcon = Icons.Rounded.Person,
                    inactiveIcon = Icons.Outlined.PersonOutline,
                    tag = "nav_profile_tab",
                    onClick = {
                        haptic.tap()
                        onSelectTab(BanglaTokNavTab.PROFILE)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DockNavItem(
    label: String,
    selected: Boolean,
    activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalLumoraColors.current
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dockScale",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) ext.accentPrimary.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .scale(scale)
            .testTag(tag),
    ) {
        Box {
            Icon(
                imageVector = if (selected) activeIcon else inactiveIcon,
                contentDescription = label,
                tint = if (selected) ext.accentPrimary else ext.secondaryText,
                modifier = Modifier.size(22.dp),
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TikTokHotPink),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onSurface else ext.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Rotating Neon Story Ring Avatar used on Home Feed, Stories, and Profile Highlights.
 */
@Composable
fun RotatingNeonAvatar(
    name: String,
    avatarData: String,
    size: Dp = 62.dp,
    hasActiveStory: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "ringSpin")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "ringAngle",
    )
    val decoded = remember(avatarData) { MediaCodecUtil.decodeDataUri(avatarData) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        if (hasActiveStory) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(angle)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            listOf(TikTokHotPink, BanglaTokPurple, AuroraCyan, TikTokHotPink),
                        ),
                    ),
            )
        }
        Box(
            modifier = Modifier
                .size(if (hasActiveStory) size - 5.dp else size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(2.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(BanglaTokPurple, BanglaTokBlue))),
            contentAlignment = Alignment.Center,
        ) {
            if (decoded != null) {
                Image(
                    bitmap = decoded,
                    contentDescription = "$name avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = name.trim().take(1).uppercase().ifBlank { "B" },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.36f).sp,
                )
            }
        }
    }
}

/**
 * Animated Neon Double-Tap Heart Burst overlay.
 */
@Composable
fun DoubleTapNeonHeartBurst(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(120)),
        exit = scaleOut(tween(240)) + fadeOut(tween(240)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(TikTokHotPink.copy(alpha = 0.20f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = TikTokHotPink,
                modifier = Modifier.size(72.dp),
            )
        }
    }
}

/**
 * Animated Audio Wave Equalizer shown next to playing sound on reels and voice bio.
 */
@Composable
fun AnimatedAudioWaveBars(
    color: Color = AuroraCyan,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val bar1 by infinite.animateFloat(0.25f, 1f, infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b1")
    val bar2 by infinite.animateFloat(0.95f, 0.30f, infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b2")
    val bar3 by infinite.animateFloat(0.35f, 0.90f, infiniteRepeatable(tween(370, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b3")
    val bar4 by infinite.animateFloat(0.85f, 0.20f, infiniteRepeatable(tween(480, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b4")

    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(bar1, bar2, bar3, bar4).forEach { level ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((4 + (level * 12)).dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color),
            )
        }
    }
}

/**
 * Shimmer Skeleton Loader card for Feed / Explore loading states.
 */
@Composable
fun BanglaTokShimmerCard(
    height: Dp = 180.dp,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "shimmerCard")
    val offset by infinite.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "shimmerOffset",
    )
    val base = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(base.copy(alpha = 0.55f), base.copy(alpha = 0.95f), base.copy(alpha = 0.55f)),
                    start = Offset(offset, 0f),
                    end = Offset(offset + 260f, 180f),
                ),
            ),
    )
}

/**
 * Live ColorFilter helper for Create Studio & Feed Filter Presets.
 */
fun colorFilterForPreset(preset: MediaFilterPreset): ColorFilter? = when (preset) {
    MediaFilterPreset.ORIGINAL -> null
    MediaFilterPreset.BW -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    MediaFilterPreset.CINEMA -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.08f, 0f, 0f, 0f, -8f,
                0f, 1.04f, 0f, 0f, -4f,
                0f, 0f, 1.18f, 0f, 8f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
    MediaFilterPreset.NEON -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.25f, 0f, 0.12f, 0f, 6f,
                0f, 1.05f, 0.10f, 0f, 0f,
                0.15f, 0f, 1.32f, 0f, 12f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
    MediaFilterPreset.WARM -> ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.18f, 0.06f, 0f, 0f, 12f,
                0f, 1.06f, 0f, 0f, 4f,
                0f, 0f, 0.86f, 0f, -6f,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
}

/**
 * Creator Level Badge Pill + Visual Analytics Bar Chart.
 */
@Composable
fun CreatorLevelBadgePill(
    score: Int,
    modifier: Modifier = Modifier,
) {
    val isBangla = LocalAppStrings.current.isBangla
    val level = CreatorLevel.forScore(score)
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = BanglaTokPurple.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(level.badgeEmoji, fontSize = 13.sp)
            Text(
                text = if (isBangla) level.labelBn else level.labelEn,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun CreatorAnalyticsMiniChart(
    bars: List<Pair<String, Int>>,
    modifier: Modifier = Modifier,
) {
    val ext = LocalLumoraColors.current
    val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(0.8.dp, ext.hairlineBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (LocalAppStrings.current.isBangla) "ক্রিয়েটর অ্যানালিটিক্স" else "Creator Analytics",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom,
            ) {
                bars.forEach { (label, value) ->
                    val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0.14f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = value.toString(),
                            style = TabularCounterStyle.copy(fontSize = 11.sp),
                            color = ext.accentSecondary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height((54 * ratio).dp)
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(
                                    Brush.verticalGradient(listOf(ext.accentPrimary, BanglaTokPurple)),
                                ),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
