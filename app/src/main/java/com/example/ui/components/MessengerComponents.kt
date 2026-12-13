package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMotion
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.People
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.LocalMessengerColors
import com.example.ui.theme.LocalMessengerStrings
import com.example.ui.theme.MessengerActiveGreen
import com.example.ui.theme.MessengerAmber
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MessengerCoral
import com.example.ui.theme.MessengerCyan
import com.example.ui.theme.MessengerPink
import com.example.ui.theme.MessengerViolet
import com.example.ui.theme.rememberMessengerHaptic
import com.google.firebase.Timestamp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MessengerNavTab { CHATS, CALLS, STORIES, PEOPLE }

enum class MessengerChatTheme(
    val id: String,
    val label: String,
    val accent: Color,
    val outgoingBrush: Brush,
    private val darkBackdrop: List<Color>,
    private val lightBackdrop: List<Color>,
) {
    MESSENGER_BLUE(
        id = "Messenger Blue",
        label = "Messenger Blue",
        accent = MessengerBlue,
        outgoingBrush = Brush.linearGradient(listOf(MessengerBlue, MessengerViolet)),
        darkBackdrop = listOf(Color(0xFF0A1224), Color(0xFF070912)),
        lightBackdrop = listOf(Color(0xFFF3F7FF), Color(0xFFF8F9FD)),
    ),
    LOVE_BERRY(
        id = "Love Berry",
        label = "Love Berry",
        accent = MessengerPink,
        outgoingBrush = Brush.linearGradient(listOf(MessengerViolet, MessengerPink)),
        darkBackdrop = listOf(Color(0xFF1F0C24), Color(0xFF0B0712)),
        lightBackdrop = listOf(Color(0xFFFFF2F7), Color(0xFFF8F2FF)),
    ),
    OCEAN_BREEZE(
        id = "Ocean Breeze",
        label = "Ocean Breeze",
        accent = MessengerCyan,
        outgoingBrush = Brush.linearGradient(listOf(Color(0xFF0284C7), MessengerCyan)),
        darkBackdrop = listOf(Color(0xFF071B2A), Color(0xFF060B14)),
        lightBackdrop = listOf(Color(0xFFECFEFF), Color(0xFFF0F9FF)),
    ),
    EMERALD_GLOW(
        id = "Emerald Glow",
        label = "Emerald Glow",
        accent = Color(0xFF10B981),
        outgoingBrush = Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF34D399))),
        darkBackdrop = listOf(Color(0xFF071E18), Color(0xFF060E0D)),
        lightBackdrop = listOf(Color(0xFFECFDF5), Color(0xFFF0FDF4)),
    ),
    SUNSET_AMBER(
        id = "Sunset Amber",
        label = "Sunset Amber",
        accent = MessengerAmber,
        outgoingBrush = Brush.linearGradient(listOf(Color(0xFFEA580C), MessengerAmber)),
        darkBackdrop = listOf(Color(0xFF241307), Color(0xFF0D0806)),
        lightBackdrop = listOf(Color(0xFFFFF7ED), Color(0xFFFFFBEB)),
    );

    fun chatBackdropBrush(isDark: Boolean): Brush =
        Brush.verticalGradient(if (isDark) darkBackdrop else lightBackdrop)
}

fun resolveMessengerTheme(name: String): MessengerChatTheme =
    MessengerChatTheme.entries.firstOrNull {
        it.id.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true)
    } ?: MessengerChatTheme.MESSENGER_BLUE

fun formatRelativeTime(ts: Timestamp?): String {
    if (ts == null) return "Now"
    val diffMs = (System.currentTimeMillis() - ts.toDate().time).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    return when {
        mins < 1 -> "Now"
        mins < 60 -> "${mins}m"
        mins < 1440 -> SimpleDateFormat("h:mm a", Locale.US).format(ts.toDate())
        else -> SimpleDateFormat("MMM d", Locale.US).format(ts.toDate())
    }
}

fun formatCallDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

/**
 * Minimal fast spring pop-in PS Messenger Splash Overlay.
 */
@Composable
fun MessengerSplashOverlay(onFinished: () -> Unit) {
    var popped by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        popped = true
        delay(900)
        visible = false
        delay(220)
        onFinished()
    }

    val scale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.65f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "messengerSplashScale",
    )

    val infinite = rememberInfiniteTransition(label = "messengerSplashShimmer")
    val shimmerX by infinite.animateFloat(
        initialValue = -200f,
        targetValue = 380f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX",
    )

    AnimatedVisibility(visible = visible, enter = fadeIn(tween(140)), exit = fadeOut(tween(220))) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(listOf(Color(0xFF111B3A), Color(0xFF0B1020)), radius = 900f),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(scale)) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.6.dp,
                            brush = Brush.linearGradient(listOf(MessengerBlue, MessengerViolet, MessengerPink)),
                            shape = RoundedCornerShape(28.dp),
                        ),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_messenger_icon_1797099335750),
                        contentDescription = "PS Messenger logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.28f), Color.Transparent),
                                start = Offset(shimmerX, 0f),
                                end = Offset(shimmerX + 90f, size.height),
                            ),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "PS Messenger",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

/**
 * iOS Liquid Glass Floating Navigation Dock with specular rim highlight,
 * translucent glass capsule body, glowing active liquid lens pill, and safe navigationBar insets.
 */
@Composable
fun IosLiquidGlassNavigationDock(
    selectedTab: MessengerNavTab,
    unreadChatsCount: Int,
    missedCallsCount: Int,
    activeStoriesCount: Int,
    onSelectTab: (MessengerNavTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalMessengerColors.current
    val strings = LocalMessengerStrings.current
    val haptic = rememberMessengerHaptic()

    val dockBorderBrush = Brush.verticalGradient(
        colors = listOf(
            ext.liquidDockHighlight,
            if (ext.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.07f),
            if (ext.isDark) MessengerBlue.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.65f),
        ),
    )

    val dockBackdropBrush = Brush.verticalGradient(
        colors = if (ext.isDark) {
            listOf(Color(0xD91B2136), Color(0xE80E1220))
        } else {
            listOf(Color(0xEBFFFFFF), Color(0xDCF2F5FC))
        },
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 22.dp,
                    shape = RoundedCornerShape(34.dp),
                    ambientColor = MessengerBlue.copy(alpha = 0.24f),
                    spotColor = Color.Black.copy(alpha = 0.45f),
                )
                .clip(RoundedCornerShape(34.dp))
                .background(dockBackdropBrush)
                .border(1.2.dp, dockBorderBrush, RoundedCornerShape(34.dp))
                .padding(horizontal = 8.dp, vertical = 7.dp),
        ) {
            // Subtle iOS Liquid Glass specular top sheen
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(0.75f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = if (ext.isDark) 0.40f else 0.90f), Color.Transparent),
                        ),
                    ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidDockTabItem(
                    label = strings.chats,
                    selected = selectedTab == MessengerNavTab.CHATS,
                    activeIcon = Icons.Rounded.ChatBubble,
                    inactiveIcon = Icons.Outlined.ChatBubbleOutline,
                    badgeCount = unreadChatsCount,
                    testTag = "dock_tab_chats",
                    onClick = { haptic.tap(); onSelectTab(MessengerNavTab.CHATS) },
                    modifier = Modifier.weight(1f),
                )
                LiquidDockTabItem(
                    label = strings.calls,
                    selected = selectedTab == MessengerNavTab.CALLS,
                    activeIcon = Icons.Rounded.Call,
                    inactiveIcon = Icons.Outlined.Call,
                    badgeCount = missedCallsCount,
                    testTag = "dock_tab_calls",
                    onClick = { haptic.tap(); onSelectTab(MessengerNavTab.CALLS) },
                    modifier = Modifier.weight(1f),
                )
                LiquidDockTabItem(
                    label = strings.stories,
                    selected = selectedTab == MessengerNavTab.STORIES,
                    activeIcon = Icons.Rounded.AutoAwesomeMotion,
                    inactiveIcon = Icons.Outlined.AutoAwesomeMotion,
                    badgeCount = activeStoriesCount,
                    testTag = "dock_tab_stories",
                    onClick = { haptic.tap(); onSelectTab(MessengerNavTab.STORIES) },
                    modifier = Modifier.weight(1f),
                )
                LiquidDockTabItem(
                    label = strings.people,
                    selected = selectedTab == MessengerNavTab.PEOPLE,
                    activeIcon = Icons.Rounded.People,
                    inactiveIcon = Icons.Outlined.PeopleOutline,
                    badgeCount = 0,
                    testTag = "dock_tab_people",
                    onClick = { haptic.tap(); onSelectTab(MessengerNavTab.PEOPLE) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LiquidDockTabItem(
    label: String,
    selected: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalMessengerColors.current
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "dockItemScale",
    )
    val contentTint by animateColorAsState(
        targetValue = if (selected) ext.accentPrimary else ext.secondaryText,
        animationSpec = tween(220),
        label = "dockTint",
    )

    val lensBrush = Brush.verticalGradient(
        colors = if (ext.isDark) {
            listOf(ext.accentPrimary.copy(alpha = 0.26f), ext.accentSecondary.copy(alpha = 0.14f))
        } else {
            listOf(ext.accentPrimary.copy(alpha = 0.16f), ext.accentPrimary.copy(alpha = 0.08f))
        },
    )

    Box(
        modifier = modifier
            .height(54.dp)
            .scale(scale)
            .clip(RoundedCornerShape(26.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(lensBrush)
                        .border(
                            0.9.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (ext.isDark) 0.30f else 0.85f),
                                    ext.accentPrimary.copy(alpha = 0.35f),
                                ),
                            ),
                            RoundedCornerShape(26.dp),
                        )
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = if (selected) activeIcon else inactiveIcon,
                    contentDescription = label,
                    tint = contentTint,
                    modifier = Modifier.size(23.dp),
                )
                if (badgeCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MessengerCoral,
                        border = BorderStroke(1.5.dp, if (ext.isDark) Color(0xFF121626) else Color.White),
                        modifier = Modifier.offset(x = 8.dp, y = (-5).dp),
                    ) {
                        Text(
                            text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Messenger Avatar with live green Active Now indicator, optional Story Ring, or Group badge.
 */
@Composable
fun MessengerAvatar(
    name: String,
    avatarData: String,
    size: Dp = 52.dp,
    isOnline: Boolean = false,
    hasUnreadStory: Boolean = false,
    isGroup: Boolean = false,
    groupEmoji: String = "👥",
    modifier: Modifier = Modifier,
) {
    val ext = LocalMessengerColors.current
    val decoded = remember(avatarData) { MediaCodecUtil.decodeDataUri(avatarData) }
    val ringBrush = Brush.sweepGradient(listOf(MessengerBlue, MessengerViolet, MessengerPink, MessengerBlue))
    val avatarGradient = remember(name) {
        val palettes = listOf(
            listOf(MessengerBlue, MessengerViolet),
            listOf(MessengerViolet, MessengerPink),
            listOf(Color(0xFF0EA5E9), MessengerCyan),
            listOf(Color(0xFF059669), Color(0xFF34D399)),
            listOf(Color(0xFFEA580C), MessengerAmber),
        )
        palettes[kotlin.math.abs(name.hashCode()) % palettes.size]
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (hasUnreadStory) {
                        Modifier
                            .border(2.4.dp, ringBrush, CircleShape)
                            .padding(3.5.dp)
                    } else {
                        Modifier
                    },
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(avatarGradient)),
            contentAlignment = Alignment.Center,
        ) {
            if (isGroup) {
                Text(text = groupEmoji.ifBlank { "👥" }, fontSize = (size.value * 0.42f).sp)
            } else if (decoded != null) {
                Image(
                    bitmap = decoded,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = name.trim().take(1).uppercase().ifBlank { "M" },
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.40f).sp,
                )
            }
        }

        if (isOnline && !isGroup) {
            val dotSize = (size.value * 0.27f).coerceIn(11f, 16f).dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(MessengerActiveGreen)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
            )
        }
    }
}
