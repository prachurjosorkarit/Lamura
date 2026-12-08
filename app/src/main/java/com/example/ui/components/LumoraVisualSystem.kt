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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ==================== 1. SLEEK SOFT-FILLED DUAL-TONE CUSTOM SVG ICON PACK ====================

enum class LumoraIconType {
    HOME,
    EXPLORE,
    CREATE,
    REELS,
    PROFILE,
    HEART,
    COMMENT,
    REPOST,
    SHARE,
    BOOKMARK,
    MESSAGES,
    NOTIFICATIONS,
    AUDIO_CALL,
    VIDEO_CALL,
    END_CALL,
    MIC,
    MIC_OFF,
    CAMERA,
    CAMERA_FLIP,
    POLL,
    SETTINGS,
    ADMIN_CROWN,
    ADMIN_SHIELD,
    BOOST_BOLT,
    BOOST,
    SHIELD,
    SEARCH,
    SEND,
    PLAY,
    PAUSE,
    SPEED,
    VOLUME_ON,
    VOLUME_OFF,
    QUOTE,
    SPARKLE,
    PLUS,
    CHECK,
    CLOSE,
    MORE,
}

@Composable
fun LumoraDualToneIcon(
    type: LumoraIconType,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    selected: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    inactiveTint: Color? = null,
    activeTint: Color = Color(0xFF00E5FF),
    secondaryTint: Color = Color(0xFF0066FF),
    filledStyle: Boolean = false,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "dualToneIconScale",
    )

    val resolvedInactive = inactiveTint ?: tint
    val isFilled = selected || filledStyle
    val effectiveColor = if (selected) activeTint else resolvedInactive
    val fillBrush = if (selected) {
        Brush.linearGradient(listOf(activeTint, activeTint.copy(alpha = 0.90f)))
    } else if (filledStyle) {
        Brush.linearGradient(listOf(resolvedInactive, resolvedInactive.copy(alpha = 0.92f)))
    } else {
        Brush.linearGradient(listOf(resolvedInactive.copy(alpha = 0.08f), resolvedInactive.copy(alpha = 0.03f)))
    }
    val strokeBrush = Brush.linearGradient(listOf(effectiveColor, effectiveColor))

    Canvas(
        modifier = modifier
            .size(size)
            .scale(scale)
            .semantics {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val sw = (w * 0.082f).coerceIn(1.7f, 4.8f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (type) {
            LumoraIconType.HOME -> drawHomeIcon(w, h, fillBrush, strokeBrush, stroke, selected, activeTint)
            LumoraIconType.EXPLORE -> drawExploreIcon(w, h, fillBrush, strokeBrush, stroke, selected)
            LumoraIconType.CREATE -> drawCreateIcon(w, h, fillBrush, strokeBrush, stroke, selected)
            LumoraIconType.REELS -> drawReelsIcon(w, h, fillBrush, strokeBrush, stroke, selected)
            LumoraIconType.PROFILE -> drawProfileIcon(w, h, fillBrush, strokeBrush, stroke, selected)
            LumoraIconType.HEART -> drawHeartIcon(w, h, fillBrush, strokeBrush, stroke, selected, isFilled, effectiveColor)
            LumoraIconType.COMMENT -> drawCommentIcon(w, h, fillBrush, strokeBrush, stroke, isFilled, effectiveColor)
            LumoraIconType.REPOST -> drawRepostIcon(w, h, strokeBrush, stroke, isFilled)
            LumoraIconType.SHARE -> drawShareIcon(w, h, fillBrush, strokeBrush, stroke, isFilled)
            LumoraIconType.BOOKMARK -> drawBookmarkIcon(w, h, fillBrush, strokeBrush, stroke, isFilled)
            LumoraIconType.MESSAGES -> drawMessagesIcon(w, h, fillBrush, strokeBrush, stroke, selected, activeTint)
            LumoraIconType.NOTIFICATIONS -> drawBellIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.AUDIO_CALL -> drawPhoneIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.VIDEO_CALL -> drawVideoCallIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.END_CALL -> drawEndCallIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.MIC -> drawMicIcon(w, h, fillBrush, strokeBrush, stroke, muted = false)
            LumoraIconType.MIC_OFF -> drawMicIcon(w, h, fillBrush, strokeBrush, stroke, muted = true)
            LumoraIconType.CAMERA -> drawCameraIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.CAMERA_FLIP -> drawRepostIcon(w, h, strokeBrush, stroke, isFilled = false)
            LumoraIconType.POLL -> drawPollIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.SETTINGS -> drawSettingsIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.ADMIN_CROWN -> drawCrownIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.ADMIN_SHIELD -> drawShieldIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.BOOST_BOLT, LumoraIconType.BOOST -> drawBoltIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.SHIELD -> drawShieldIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.SEARCH -> drawSearchIcon(w, h, strokeBrush, stroke, effectiveColor)
            LumoraIconType.SEND -> drawSendPlaneIcon(w, h, fillBrush, strokeBrush, stroke, selected)
            LumoraIconType.PLAY -> drawPlayIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.PAUSE -> drawPauseIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.SPEED -> drawSpeedIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.VOLUME_ON -> drawVolumeIcon(w, h, fillBrush, strokeBrush, stroke, muted = false)
            LumoraIconType.VOLUME_OFF -> drawVolumeIcon(w, h, fillBrush, strokeBrush, stroke, muted = true)
            LumoraIconType.QUOTE -> drawQuoteIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.SPARKLE -> drawSparkleIcon(w, h, fillBrush, strokeBrush, stroke)
            LumoraIconType.PLUS -> drawPlusIcon(w, h, strokeBrush, stroke)
            LumoraIconType.CHECK -> drawCheckIcon(w, h, strokeBrush, stroke)
            LumoraIconType.CLOSE -> drawCloseIcon(w, h, strokeBrush, stroke)
            LumoraIconType.MORE -> drawMoreIcon(w, h, effectiveColor)
        }
    }
}

private fun DrawScope.drawHomeIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    selected: Boolean,
    activeTint: Color,
) {
    val house = Path().apply {
        moveTo(w * 0.15f, h * 0.46f)
        quadraticTo(w * 0.15f, h * 0.40f, w * 0.21f, h * 0.35f)
        lineTo(w * 0.44f, h * 0.17f)
        quadraticTo(w * 0.50f, h * 0.12f, w * 0.56f, h * 0.17f)
        lineTo(w * 0.79f, h * 0.35f)
        quadraticTo(w * 0.85f, h * 0.40f, w * 0.85f, h * 0.46f)
        lineTo(w * 0.85f, h * 0.79f)
        quadraticTo(w * 0.85f, h * 0.88f, w * 0.76f, h * 0.88f)
        lineTo(w * 0.24f, h * 0.88f)
        quadraticTo(w * 0.15f, h * 0.88f, w * 0.15f, h * 0.79f)
        close()
    }
    if (selected) {
        drawPath(house, brush = fill, style = Fill)
        val cutoutColor = if (activeTint.red + activeTint.green + activeTint.blue > 1.8f) Color(0xFF0E1015) else Color.White
        drawRoundRect(
            color = cutoutColor,
            topLeft = Offset(w * 0.41f, h * 0.58f),
            size = Size(w * 0.18f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
    } else {
        drawPath(house, brush = strokeBrush, style = stroke)
        drawLine(
            brush = strokeBrush,
            start = Offset(w * 0.41f, h * 0.72f),
            end = Offset(w * 0.59f, h * 0.72f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawExploreIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    selected: Boolean,
) {
    // Sleek SF-Symbol style compass/discover lens
    val c = Offset(w * 0.5f, h * 0.5f)
    val r = w * 0.37f
    if (selected) {
        drawCircle(brush = fill, radius = r, center = c)
        val needle = Path().apply {
            moveTo(w * 0.65f, h * 0.35f)
            lineTo(w * 0.56f, h * 0.56f)
            lineTo(w * 0.35f, h * 0.65f)
            lineTo(w * 0.44f, h * 0.44f)
            close()
        }
        drawPath(needle, color = Color.White, style = Fill)
    } else {
        drawCircle(brush = strokeBrush, radius = r, center = c, style = stroke)
        val needle = Path().apply {
            moveTo(w * 0.64f, h * 0.36f)
            lineTo(w * 0.55f, h * 0.55f)
            lineTo(w * 0.36f, h * 0.64f)
            lineTo(w * 0.45f, h * 0.45f)
            close()
        }
        drawPath(needle, brush = strokeBrush, style = stroke)
    }
}

private fun DrawScope.drawCreateIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke, selected: Boolean) {
    val pad = w * 0.14f
    val cr = CornerRadius(w * 0.24f, w * 0.24f)
    drawRoundRect(brush = fill, topLeft = Offset(pad, pad), size = Size(w - pad * 2, h - pad * 2), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(pad, pad), size = Size(w - pad * 2, h - pad * 2), cornerRadius = cr, style = stroke)
    val plusBrush = if (selected) Brush.linearGradient(listOf(Color.White, Color.White)) else strokeBrush
    drawLine(plusBrush, Offset(w * 0.5f, h * 0.33f), Offset(w * 0.5f, h * 0.67f), stroke.width, StrokeCap.Round)
    drawLine(plusBrush, Offset(w * 0.33f, h * 0.5f), Offset(w * 0.67f, h * 0.5f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawReelsIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke, selected: Boolean) {
    val pad = w * 0.14f
    val cr = CornerRadius(w * 0.22f, w * 0.22f)
    drawRoundRect(brush = fill, topLeft = Offset(pad, pad), size = Size(w - pad * 2, h - pad * 2), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(pad, pad), size = Size(w - pad * 2, h - pad * 2), cornerRadius = cr, style = stroke)
    drawLine(strokeBrush, Offset(pad, h * 0.34f), Offset(w - pad, h * 0.34f), stroke.width * 0.9f, StrokeCap.Round)
    val play = Path().apply {
        moveTo(w * 0.43f, h * 0.46f)
        lineTo(w * 0.65f, h * 0.59f)
        lineTo(w * 0.43f, h * 0.72f)
        close()
    }
    val playBrush = if (selected) Brush.linearGradient(listOf(Color.White, Color.White)) else strokeBrush
    drawPath(play, brush = playBrush, style = Fill)
}

private fun DrawScope.drawProfileIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    selected: Boolean,
) {
    val body = Path().apply {
        moveTo(w * 0.18f, h * 0.84f)
        cubicTo(w * 0.18f, h * 0.60f, w * 0.34f, h * 0.57f, w * 0.50f, h * 0.57f)
        cubicTo(w * 0.66f, h * 0.57f, w * 0.82f, h * 0.60f, w * 0.82f, h * 0.84f)
        quadraticTo(w * 0.82f, h * 0.88f, w * 0.76f, h * 0.88f)
        lineTo(w * 0.24f, h * 0.88f)
        quadraticTo(w * 0.18f, h * 0.88f, w * 0.18f, h * 0.84f)
        close()
    }
    if (selected) {
        drawCircle(brush = fill, radius = w * 0.175f, center = Offset(w * 0.5f, h * 0.31f))
        drawPath(body, brush = fill, style = Fill)
    } else {
        drawCircle(brush = strokeBrush, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.31f), style = stroke)
        drawPath(body, brush = strokeBrush, style = stroke)
    }
}

private fun DrawScope.drawHeartIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    selected: Boolean,
    isFilled: Boolean,
    effectiveColor: Color,
) {
    // Crisp iOS SF-Symbol heart.fill rounded silhouette
    val heart = Path().apply {
        moveTo(w * 0.50f, h * 0.87f)
        cubicTo(w * 0.48f, h * 0.87f, w * 0.11f, h * 0.64f, w * 0.11f, h * 0.37f)
        cubicTo(w * 0.11f, h * 0.20f, w * 0.24f, h * 0.12f, w * 0.36f, h * 0.14f)
        cubicTo(w * 0.43f, h * 0.15f, w * 0.48f, h * 0.21f, w * 0.50f, h * 0.26f)
        cubicTo(w * 0.52f, h * 0.21f, w * 0.57f, h * 0.15f, w * 0.64f, h * 0.14f)
        cubicTo(w * 0.76f, h * 0.12f, w * 0.89f, h * 0.20f, w * 0.89f, h * 0.37f)
        cubicTo(w * 0.89f, h * 0.64f, w * 0.52f, h * 0.87f, w * 0.50f, h * 0.87f)
        close()
    }
    if (selected) {
        drawPath(
            heart,
            brush = Brush.linearGradient(listOf(Color(0xFFFF4D73), effectiveColor, Color(0xFFE11D48))),
            style = Fill,
        )
        // Subtle Apple-style upper lobe specular sheen
        drawOval(
            color = Color.White.copy(alpha = 0.24f),
            topLeft = Offset(w * 0.20f, h * 0.22f),
            size = Size(w * 0.16f, h * 0.10f),
        )
    } else if (isFilled) {
        drawPath(heart, brush = fill, style = Fill)
    } else {
        drawPath(heart, brush = strokeBrush, style = stroke)
    }
}

private fun DrawScope.drawCommentIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    isFilled: Boolean,
    effectiveColor: Color,
) {
    // Crisp iOS SF-Symbol ellipsis.bubble.fill rounded speech bubble
    val bubble = Path().apply {
        moveTo(w * 0.50f, h * 0.13f)
        cubicTo(w * 0.76f, h * 0.13f, w * 0.90f, h * 0.28f, w * 0.90f, h * 0.48f)
        cubicTo(w * 0.90f, h * 0.68f, w * 0.75f, h * 0.82f, w * 0.50f, h * 0.82f)
        cubicTo(w * 0.43f, h * 0.82f, w * 0.37f, h * 0.81f, w * 0.31f, h * 0.79f)
        quadraticTo(w * 0.23f, h * 0.86f, w * 0.14f, h * 0.87f)
        quadraticTo(w * 0.18f, h * 0.80f, w * 0.20f, h * 0.72f)
        cubicTo(w * 0.13f, h * 0.65f, w * 0.10f, h * 0.57f, w * 0.10f, h * 0.48f)
        cubicTo(w * 0.10f, h * 0.28f, w * 0.25f, h * 0.13f, w * 0.50f, h * 0.13f)
        close()
    }
    if (isFilled) {
        drawPath(bubble, brush = fill, style = Fill)
        val dotColor = if (effectiveColor.red + effectiveColor.green + effectiveColor.blue > 1.8f) Color(0xFF14161D) else Color.White
        drawCircle(color = dotColor, radius = w * 0.052f, center = Offset(w * 0.34f, h * 0.48f))
        drawCircle(color = dotColor, radius = w * 0.052f, center = Offset(w * 0.50f, h * 0.48f))
        drawCircle(color = dotColor, radius = w * 0.052f, center = Offset(w * 0.66f, h * 0.48f))
    } else {
        drawPath(bubble, brush = strokeBrush, style = stroke)
        drawCircle(brush = strokeBrush, radius = w * 0.044f, center = Offset(w * 0.35f, h * 0.48f))
        drawCircle(brush = strokeBrush, radius = w * 0.044f, center = Offset(w * 0.50f, h * 0.48f))
        drawCircle(brush = strokeBrush, radius = w * 0.044f, center = Offset(w * 0.65f, h * 0.48f))
    }
}

private fun DrawScope.drawRepostIcon(
    w: Float,
    h: Float,
    strokeBrush: Brush,
    stroke: Stroke,
    isFilled: Boolean,
) {
    // Crisp iOS SF-Symbol arrow.2.squarepath heavy rounded double-loop with solid arrowheads
    val loopStroke = Stroke(
        width = if (isFilled) stroke.width * 1.32f else stroke.width * 1.08f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    )
    val topArc = Path().apply {
        moveTo(w * 0.20f, h * 0.46f)
        lineTo(w * 0.20f, h * 0.34f)
        cubicTo(w * 0.20f, h * 0.24f, w * 0.27f, h * 0.21f, w * 0.36f, h * 0.21f)
        lineTo(w * 0.72f, h * 0.21f)
    }
    drawPath(topArc, brush = strokeBrush, style = loopStroke)

    val topHead = Path().apply {
        moveTo(w * 0.68f, h * 0.10f)
        lineTo(w * 0.87f, h * 0.21f)
        lineTo(w * 0.68f, h * 0.32f)
        quadraticTo(w * 0.71f, h * 0.21f, w * 0.68f, h * 0.10f)
        close()
    }
    drawPath(topHead, brush = strokeBrush, style = Fill)

    val botArc = Path().apply {
        moveTo(w * 0.80f, h * 0.54f)
        lineTo(w * 0.80f, h * 0.66f)
        cubicTo(w * 0.80f, h * 0.76f, w * 0.73f, h * 0.79f, w * 0.64f, h * 0.79f)
        lineTo(w * 0.28f, h * 0.79f)
    }
    drawPath(botArc, brush = strokeBrush, style = loopStroke)

    val botHead = Path().apply {
        moveTo(w * 0.32f, h * 0.68f)
        lineTo(w * 0.13f, h * 0.79f)
        lineTo(w * 0.32f, h * 0.90f)
        quadraticTo(w * 0.29f, h * 0.79f, w * 0.32f, h * 0.68f)
        close()
    }
    drawPath(botHead, brush = strokeBrush, style = Fill)
}

private fun DrawScope.drawShareIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    isFilled: Boolean,
) {
    // Crisp iOS SF-Symbol arrowshape.turn.up.right.fill curved forward-share arrow
    val arrow = Path().apply {
        moveTo(w * 0.53f, h * 0.17f)
        quadraticTo(w * 0.53f, h * 0.13f, w * 0.58f, h * 0.16f)
        lineTo(w * 0.87f, h * 0.42f)
        quadraticTo(w * 0.91f, h * 0.45f, w * 0.87f, h * 0.49f)
        lineTo(w * 0.58f, h * 0.74f)
        quadraticTo(w * 0.53f, h * 0.77f, w * 0.53f, h * 0.73f)
        lineTo(w * 0.53f, h * 0.58f)
        cubicTo(w * 0.33f, h * 0.58f, w * 0.22f, h * 0.66f, w * 0.15f, h * 0.82f)
        quadraticTo(w * 0.12f, h * 0.86f, w * 0.11f, h * 0.80f)
        cubicTo(w * 0.11f, h * 0.50f, w * 0.27f, h * 0.34f, w * 0.53f, h * 0.33f)
        close()
    }
    if (isFilled) {
        drawPath(arrow, brush = fill, style = Fill)
    } else {
        drawPath(arrow, brush = strokeBrush, style = stroke)
    }
}

private fun DrawScope.drawSendPlaneIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    selected: Boolean,
) {
    val p = Path().apply {
        moveTo(w * 0.87f, h * 0.15f)
        lineTo(w * 0.13f, h * 0.43f)
        lineTo(w * 0.46f, h * 0.55f)
        lineTo(w * 0.58f, h * 0.87f)
        close()
    }
    if (selected) {
        drawPath(p, brush = fill, style = Fill)
    } else {
        drawPath(p, brush = strokeBrush, style = stroke)
        drawLine(strokeBrush, Offset(w * 0.84f, h * 0.18f), Offset(w * 0.46f, h * 0.55f), stroke.width, StrokeCap.Round)
    }
}

private fun DrawScope.drawBookmarkIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke, isFilled: Boolean) {
    // Crisp iOS SF-Symbol bookmark.fill rounded ribbon
    val p = Path().apply {
        moveTo(w * 0.22f, h * 0.21f)
        quadraticTo(w * 0.22f, h * 0.13f, w * 0.30f, h * 0.13f)
        lineTo(w * 0.70f, h * 0.13f)
        quadraticTo(w * 0.78f, h * 0.13f, w * 0.78f, h * 0.21f)
        lineTo(w * 0.78f, h * 0.83f)
        quadraticTo(w * 0.78f, h * 0.88f, w * 0.73f, h * 0.85f)
        lineTo(w * 0.50f, h * 0.69f)
        lineTo(w * 0.27f, h * 0.85f)
        quadraticTo(w * 0.22f, h * 0.88f, w * 0.22f, h * 0.83f)
        close()
    }
    if (isFilled) {
        drawPath(p, brush = fill, style = Fill)
    } else {
        drawPath(p, brush = strokeBrush, style = stroke)
    }
}

private fun DrawScope.drawMessagesIcon(
    w: Float,
    h: Float,
    fill: Brush,
    strokeBrush: Brush,
    stroke: Stroke,
    selected: Boolean,
    activeTint: Color,
) {
    val bubble = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        cubicTo(w * 0.75f, h * 0.14f, w * 0.87f, h * 0.29f, w * 0.87f, h * 0.48f)
        cubicTo(w * 0.87f, h * 0.67f, w * 0.72f, h * 0.82f, w * 0.49f, h * 0.82f)
        lineTo(w * 0.34f, h * 0.82f)
        lineTo(w * 0.17f, h * 0.89f)
        lineTo(w * 0.22f, h * 0.71f)
        cubicTo(w * 0.16f, h * 0.64f, w * 0.13f, h * 0.57f, w * 0.13f, h * 0.48f)
        cubicTo(w * 0.13f, h * 0.29f, w * 0.26f, h * 0.14f, w * 0.50f, h * 0.14f)
        close()
    }
    val boltColor = if (selected && activeTint.red + activeTint.green + activeTint.blue < 1.8f) Color.White else Color(0xFF0E1015)
    val bolt = Path().apply {
        moveTo(w * 0.33f, h * 0.54f)
        lineTo(w * 0.46f, h * 0.41f)
        lineTo(w * 0.54f, h * 0.50f)
        lineTo(w * 0.67f, h * 0.38f)
    }
    if (selected) {
        drawPath(bubble, brush = fill, style = Fill)
        drawPath(bolt, color = boltColor, style = stroke)
    } else {
        drawPath(bubble, brush = strokeBrush, style = stroke)
        drawPath(bolt, brush = strokeBrush, style = stroke)
    }
}

private fun DrawScope.drawBellIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.16f)
        cubicTo(w * 0.68f, h * 0.16f, w * 0.75f, h * 0.30f, w * 0.75f, h * 0.48f)
        lineTo(w * 0.82f, h * 0.70f)
        lineTo(w * 0.18f, h * 0.70f)
        lineTo(w * 0.25f, h * 0.48f)
        cubicTo(w * 0.25f, h * 0.30f, w * 0.32f, h * 0.16f, w * 0.50f, h * 0.16f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
    drawArc(
        brush = strokeBrush,
        startAngle = 10f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(w * 0.41f, h * 0.70f),
        size = Size(w * 0.18f, h * 0.14f),
        style = stroke,
    )
}

private fun DrawScope.drawPhoneIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.26f, h * 0.18f)
        lineTo(w * 0.40f, h * 0.20f)
        lineTo(w * 0.44f, h * 0.36f)
        lineTo(w * 0.35f, h * 0.45f)
        quadraticTo(w * 0.42f, h * 0.58f, w * 0.55f, h * 0.65f)
        lineTo(w * 0.64f, h * 0.56f)
        lineTo(w * 0.80f, h * 0.60f)
        lineTo(w * 0.82f, h * 0.74f)
        quadraticTo(w * 0.82f, h * 0.84f, w * 0.70f, h * 0.83f)
        cubicTo(w * 0.38f, h * 0.79f, w * 0.21f, h * 0.62f, w * 0.17f, h * 0.30f)
        quadraticTo(w * 0.16f, h * 0.18f, w * 0.26f, h * 0.18f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawVideoCallIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val cr = CornerRadius(w * 0.14f, w * 0.14f)
    drawRoundRect(brush = fill, topLeft = Offset(w * 0.12f, h * 0.26f), size = Size(w * 0.52f, h * 0.48f), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(w * 0.12f, h * 0.26f), size = Size(w * 0.52f, h * 0.48f), cornerRadius = cr, style = stroke)
    val lens = Path().apply {
        moveTo(w * 0.64f, h * 0.42f)
        lineTo(w * 0.88f, h * 0.28f)
        lineTo(w * 0.88f, h * 0.72f)
        lineTo(w * 0.64f, h * 0.58f)
        close()
    }
    drawPath(lens, brush = fill, style = Fill)
    drawPath(lens, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawMicIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke, muted: Boolean) {
    val cr = CornerRadius(w * 0.15f, w * 0.15f)
    drawRoundRect(brush = fill, topLeft = Offset(w * 0.36f, h * 0.14f), size = Size(w * 0.28f, h * 0.44f), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(w * 0.36f, h * 0.14f), size = Size(w * 0.28f, h * 0.44f), cornerRadius = cr, style = stroke)
    drawArc(
        brush = strokeBrush,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.24f, h * 0.30f),
        size = Size(w * 0.52f, h * 0.40f),
        style = stroke,
    )
    drawLine(strokeBrush, Offset(w * 0.50f, h * 0.70f), Offset(w * 0.50f, h * 0.86f), stroke.width, StrokeCap.Round)
    drawLine(strokeBrush, Offset(w * 0.36f, h * 0.86f), Offset(w * 0.64f, h * 0.86f), stroke.width, StrokeCap.Round)
    if (muted) {
        drawLine(Color(0xFFFF4D6D), Offset(w * 0.18f, h * 0.18f), Offset(w * 0.82f, h * 0.82f), stroke.width * 1.1f, StrokeCap.Round)
    }
}

private fun DrawScope.drawCameraIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val cr = CornerRadius(w * 0.16f, w * 0.16f)
    drawRoundRect(brush = fill, topLeft = Offset(w * 0.14f, h * 0.28f), size = Size(w * 0.72f, h * 0.54f), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(w * 0.14f, h * 0.28f), size = Size(w * 0.72f, h * 0.54f), cornerRadius = cr, style = stroke)
    drawCircle(brush = strokeBrush, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.55f), style = stroke)
}

private fun DrawScope.drawPollIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val cr = CornerRadius(w * 0.08f, w * 0.08f)
    drawRoundRect(brush = fill, topLeft = Offset(w * 0.16f, h * 0.20f), size = Size(w * 0.68f, h * 0.16f), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(w * 0.16f, h * 0.20f), size = Size(w * 0.68f, h * 0.16f), cornerRadius = cr, style = stroke)
    drawRoundRect(brush = fill, topLeft = Offset(w * 0.16f, h * 0.44f), size = Size(w * 0.48f, h * 0.16f), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(w * 0.16f, h * 0.44f), size = Size(w * 0.48f, h * 0.16f), cornerRadius = cr, style = stroke)
    drawRoundRect(brush = fill, topLeft = Offset(w * 0.16f, h * 0.68f), size = Size(w * 0.58f, h * 0.16f), cornerRadius = cr)
    drawRoundRect(brush = strokeBrush, topLeft = Offset(w * 0.16f, h * 0.68f), size = Size(w * 0.58f, h * 0.16f), cornerRadius = cr, style = stroke)
}

private fun DrawScope.drawSettingsIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val c = Offset(w * 0.5f, h * 0.5f)
    drawCircle(brush = fill, radius = w * 0.34f, center = c)
    drawCircle(brush = strokeBrush, radius = w * 0.34f, center = c, style = stroke)
    drawCircle(brush = strokeBrush, radius = w * 0.14f, center = c, style = stroke)
}

private fun DrawScope.drawCrownIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.15f, h * 0.74f)
        lineTo(w * 0.22f, h * 0.32f)
        lineTo(w * 0.40f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.60f, h * 0.50f)
        lineTo(w * 0.78f, h * 0.32f)
        lineTo(w * 0.85f, h * 0.74f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawBoltIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.56f, h * 0.12f)
        lineTo(w * 0.22f, h * 0.54f)
        lineTo(w * 0.49f, h * 0.54f)
        lineTo(w * 0.44f, h * 0.88f)
        lineTo(w * 0.78f, h * 0.46f)
        lineTo(w * 0.51f, h * 0.46f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawEndCallIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.14f, h * 0.56f)
        cubicTo(w * 0.28f, h * 0.36f, w * 0.72f, h * 0.36f, w * 0.86f, h * 0.56f)
        lineTo(w * 0.76f, h * 0.68f)
        lineTo(w * 0.64f, h * 0.58f)
        cubicTo(w * 0.55f, h * 0.52f, w * 0.45f, h * 0.52f, w * 0.36f, h * 0.58f)
        lineTo(w * 0.24f, h * 0.68f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawShieldIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        lineTo(w * 0.82f, h * 0.26f)
        lineTo(w * 0.82f, h * 0.52f)
        cubicTo(w * 0.82f, h * 0.72f, w * 0.66f, h * 0.83f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.34f, h * 0.83f, w * 0.18f, h * 0.72f, w * 0.18f, h * 0.52f)
        lineTo(w * 0.18f, h * 0.26f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawSearchIcon(
    w: Float,
    h: Float,
    strokeBrush: Brush,
    stroke: Stroke,
    effectiveColor: Color,
) {
    // Crisp iOS SF-Symbol magnifyingglass heavy rounded vector with soft glass glint
    val c = Offset(w * 0.43f, h * 0.43f)
    val r = w * 0.29f
    val ringStroke = Stroke(width = stroke.width * 1.30f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // Soft translucent glass tint inside the lens
    drawCircle(color = effectiveColor.copy(alpha = 0.14f), radius = r * 0.86f, center = c)
    // Bold crisp circular lens ring
    drawCircle(brush = strokeBrush, radius = r, center = c, style = ringStroke)
    // Subtle inner specular lens arc (top-left)
    drawArc(
        color = effectiveColor.copy(alpha = 0.45f),
        startAngle = 205f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(c.x - r * 0.62f, c.y - r * 0.62f),
        size = Size(r * 1.24f, r * 1.24f),
        style = Stroke(width = stroke.width * 0.62f, cap = StrokeCap.Round),
    )
    // Heavy rounded angled handle
    drawLine(
        brush = strokeBrush,
        start = Offset(w * 0.66f, h * 0.66f),
        end = Offset(w * 0.86f, h * 0.86f),
        strokeWidth = stroke.width * 1.55f,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawPlayIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.28f, h * 0.18f)
        lineTo(w * 0.80f, h * 0.50f)
        lineTo(w * 0.28f, h * 0.82f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawPauseIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val cr = CornerRadius(w * 0.08f, w * 0.08f)
    drawRoundRect(fill, Offset(w * 0.24f, h * 0.20f), Size(w * 0.18f, h * 0.60f), cr)
    drawRoundRect(strokeBrush, Offset(w * 0.24f, h * 0.20f), Size(w * 0.18f, h * 0.60f), cr, style = stroke)
    drawRoundRect(fill, Offset(w * 0.58f, h * 0.20f), Size(w * 0.18f, h * 0.60f), cr)
    drawRoundRect(strokeBrush, Offset(w * 0.58f, h * 0.20f), Size(w * 0.18f, h * 0.60f), cr, style = stroke)
}

private fun DrawScope.drawSpeedIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    drawArc(
        brush = fill,
        startAngle = 160f,
        sweepAngle = 220f,
        useCenter = true,
        topLeft = Offset(w * 0.14f, h * 0.22f),
        size = Size(w * 0.72f, h * 0.72f),
    )
    drawArc(
        brush = strokeBrush,
        startAngle = 160f,
        sweepAngle = 220f,
        useCenter = false,
        topLeft = Offset(w * 0.14f, h * 0.22f),
        size = Size(w * 0.72f, h * 0.72f),
        style = stroke,
    )
    drawLine(strokeBrush, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.68f, h * 0.40f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawVolumeIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke, muted: Boolean) {
    val p = Path().apply {
        moveTo(w * 0.16f, h * 0.38f)
        lineTo(w * 0.34f, h * 0.38f)
        lineTo(w * 0.54f, h * 0.22f)
        lineTo(w * 0.54f, h * 0.78f)
        lineTo(w * 0.34f, h * 0.62f)
        lineTo(w * 0.16f, h * 0.62f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
    if (muted) {
        drawLine(Color(0xFFFF4D6D), Offset(w * 0.66f, h * 0.36f), Offset(w * 0.86f, h * 0.64f), stroke.width, StrokeCap.Round)
        drawLine(Color(0xFFFF4D6D), Offset(w * 0.86f, h * 0.36f), Offset(w * 0.66f, h * 0.64f), stroke.width, StrokeCap.Round)
    } else {
        drawArc(strokeBrush, -40f, 80f, false, Offset(w * 0.58f, h * 0.32f), Size(w * 0.24f, h * 0.36f), style = stroke)
    }
}

private fun DrawScope.drawQuoteIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val cr = CornerRadius(w * 0.10f, w * 0.10f)
    drawRoundRect(fill, Offset(w * 0.16f, h * 0.26f), Size(w * 0.28f, h * 0.30f), cr)
    drawRoundRect(strokeBrush, Offset(w * 0.16f, h * 0.26f), Size(w * 0.28f, h * 0.30f), cr, style = stroke)
    drawRoundRect(fill, Offset(w * 0.56f, h * 0.26f), Size(w * 0.28f, h * 0.30f), cr)
    drawRoundRect(strokeBrush, Offset(w * 0.56f, h * 0.26f), Size(w * 0.28f, h * 0.30f), cr, style = stroke)
    drawLine(strokeBrush, Offset(w * 0.42f, h * 0.56f), Offset(w * 0.30f, h * 0.74f), stroke.width, StrokeCap.Round)
    drawLine(strokeBrush, Offset(w * 0.82f, h * 0.56f), Offset(w * 0.70f, h * 0.74f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawSparkleIcon(w: Float, h: Float, fill: Brush, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        quadraticTo(w * 0.52f, h * 0.48f, w * 0.88f, h * 0.50f)
        quadraticTo(w * 0.52f, h * 0.52f, w * 0.50f, h * 0.88f)
        quadraticTo(w * 0.48f, h * 0.52f, w * 0.12f, h * 0.50f)
        quadraticTo(w * 0.48f, h * 0.48f, w * 0.50f, h * 0.12f)
        close()
    }
    drawPath(p, brush = fill, style = Fill)
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawPlusIcon(w: Float, h: Float, strokeBrush: Brush, stroke: Stroke) {
    drawLine(strokeBrush, Offset(w * 0.5f, h * 0.20f), Offset(w * 0.5f, h * 0.80f), stroke.width, StrokeCap.Round)
    drawLine(strokeBrush, Offset(w * 0.20f, h * 0.5f), Offset(w * 0.80f, h * 0.5f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawCheckIcon(w: Float, h: Float, strokeBrush: Brush, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.20f, h * 0.52f)
        lineTo(w * 0.42f, h * 0.74f)
        lineTo(w * 0.82f, h * 0.28f)
    }
    drawPath(p, brush = strokeBrush, style = stroke)
}

private fun DrawScope.drawCloseIcon(w: Float, h: Float, strokeBrush: Brush, stroke: Stroke) {
    drawLine(strokeBrush, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), stroke.width, StrokeCap.Round)
    drawLine(strokeBrush, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawMoreIcon(w: Float, h: Float, color: Color) {
    drawCircle(color = color, radius = w * 0.08f, center = Offset(w * 0.24f, h * 0.5f))
    drawCircle(color = color, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.5f))
    drawCircle(color = color, radius = w * 0.08f, center = Offset(w * 0.76f, h * 0.5f))
}

// ==================== 2. JEWEL-CRAFTED LUMORA VERIFIED BADGE & ADMIN CROWN SHIELD ====================

/**
 * Signature Animated BanglaTok Official Verified Badge:
 * - Precision 12-petal scalloped rosette seal with rotating Electric Blue (#3987FF) ->
 *   Sky Cyan (#25F4EE) -> Neon Purple (#A855F7) jewel gradient.
 * - Soft breathing ambient aura ring + continuous diagonal diamond light-sheen sweep.
 * - Crisp pure-white high-contrast checkmark that stays razor-sharp from 12dp to 28dp.
 */
@Composable
fun LumoraJewelVerifiedBadge(
    modifier: Modifier = Modifier,
    size: Dp = 17.dp,
    shimmer: Boolean = true,
    onDarkMedia: Boolean = false,
) {
    val isDarkSurface = onDarkMedia || LocalLumoraColors.current.isDark
    val infinite = if (shimmer) rememberInfiniteTransition(label = "bt_verified_badge_anim") else null

    val sheenPhase = infinite?.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "verified_sheen_sweep",
    )?.value ?: 0.35f

    val gradientAngle = infinite?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "verified_grad_orbit",
    )?.value ?: 45f

    val haloPulse = infinite?.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "verified_halo_pulse",
    )?.value ?: 1f

    val badgeBreath = infinite?.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "verified_scale_breath",
    )?.value ?: 1f

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                if (shimmer) {
                    scaleX = badgeBreath
                    scaleY = badgeBreath
                }
            }
            .semantics { contentDescription = "Verified BanglaTok Creator" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = w * 0.48f
        val innerR = w * 0.385f

        // 1. Soft breathing luminous outer aura
        val auraAlpha = if (isDarkSurface) 0.36f else 0.24f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF3987FF).copy(alpha = auraAlpha),
                    Color(0xFFA855F7).copy(alpha = auraAlpha * 0.55f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = outerR * 1.24f * haloPulse,
            ),
            radius = outerR * 1.24f * haloPulse,
            center = Offset(cx, cy),
        )

        // 2. Sculpted 12-petal official scalloped verified rosette silhouette
        val petals = 12
        val sealPath = Path().apply {
            val totalSteps = petals * 2
            for (i in 0..totalSteps) {
                val angle = (i * PI / petals).toFloat() - (PI / 2.0).toFloat()
                val r = if (i % 2 == 0) outerR else innerR
                val px = cx + r * cos(angle)
                val py = cy + r * sin(angle)
                if (i == 0) {
                    moveTo(px, py)
                } else {
                    val prevAngle = ((i - 1) * PI / petals).toFloat() - (PI / 2.0).toFloat()
                    val midAngle = (prevAngle + angle) / 2f
                    val ctrlR = (outerR + innerR) * 0.515f
                    val ctrlX = cx + ctrlR * cos(midAngle)
                    val ctrlY = cy + ctrlR * sin(midAngle)
                    quadraticTo(ctrlX, ctrlY, px, py)
                }
            }
            close()
        }

        // Orbiting jewel gradient endpoints
        val rad = Math.toRadians(gradientAngle.toDouble())
        val dx = (cos(rad) * outerR).toFloat()
        val dy = (sin(rad) * outerR).toFloat()
        val jewelBrush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF25F4EE),
                Color(0xFF3987FF),
                Color(0xFFA855F7),
            ),
            start = Offset(cx - dx, cy - dy),
            end = Offset(cx + dx, cy + dy),
        )

        drawPath(path = sealPath, brush = jewelBrush, style = Fill)

        // Subtle inner glossy dome highlight for 3D jewel depth
        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.36f),
                    Color.Transparent,
                ),
                startY = cy - outerR * 0.85f,
                endY = cy + outerR * 0.15f,
            ),
            radius = innerR * 0.88f,
            center = Offset(cx, cy - outerR * 0.08f),
        )

        // Crisp hairline rim
        drawPath(
            path = sealPath,
            color = Color.White.copy(alpha = if (isDarkSurface) 0.42f else 0.55f),
            style = Stroke(width = (w * 0.045f).coerceIn(0.65f, 1.3f)),
        )

        // 3. Continuous diagonal diamond sheen sweep across the seal
        if (shimmer && sheenPhase in -0.1f..1.2f) {
            val glintX = w * sheenPhase
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.58f),
                        Color.Transparent,
                    ),
                    start = Offset(glintX - w * 0.18f, h * 0.16f),
                    end = Offset(glintX + w * 0.18f, h * 0.84f),
                ),
                start = Offset(glintX + w * 0.10f, h * 0.18f),
                end = Offset(glintX - w * 0.14f, h * 0.82f),
                strokeWidth = (w * 0.14f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round,
            )
        }

        // 4. Crisp pure-white high-contrast checkmark
        val check = Path().apply {
            moveTo(w * 0.30f, h * 0.51f)
            lineTo(w * 0.44f, h * 0.655f)
            lineTo(w * 0.71f, h * 0.355f)
        }
        drawPath(
            path = check,
            color = Color.Black.copy(alpha = 0.18f),
            style = Stroke(
                width = (w * 0.155f).coerceAtLeast(2.0f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
        drawPath(
            path = check,
            color = Color.White,
            style = Stroke(
                width = (w * 0.132f).coerceAtLeast(1.85f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

/**
 * Animated Molten-Gold Hexagonal Admin Crown Shield badge with subtle gleam sweep.
 */
@Composable
fun LumoraAdminCrownShield(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    val infinite = rememberInfiniteTransition(label = "bt_admin_shield_anim")
    val gleam by infinite.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "admin_gleam",
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "BanglaTok Admin" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.06f)
            lineTo(w * 0.90f, h * 0.22f)
            lineTo(w * 0.90f, h * 0.54f)
            cubicTo(w * 0.90f, h * 0.76f, w * 0.70f, h * 0.88f, w * 0.50f, h * 0.95f)
            cubicTo(w * 0.30f, h * 0.88f, w * 0.10f, h * 0.76f, w * 0.10f, h * 0.54f)
            lineTo(w * 0.10f, h * 0.22f)
            close()
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFCA28).copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.58f,
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.5f, h * 0.5f),
        )
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFF1A8), Color(0xFFFFB300), Color(0xFFD97706)),
            ),
        )
        if (gleam in 0f..1.1f) {
            val gx = w * gleam
            drawLine(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.65f), Color.Transparent),
                ),
                start = Offset(gx + w * 0.08f, h * 0.16f),
                end = Offset(gx - w * 0.12f, h * 0.82f),
                strokeWidth = (w * 0.12f).coerceAtLeast(1.5f),
                cap = StrokeCap.Round,
            )
        }
        drawPath(
            path = shield,
            color = Color.White.copy(alpha = 0.62f),
            style = Stroke(width = (w * 0.055f).coerceAtLeast(0.9f)),
        )
        val crown = Path().apply {
            moveTo(w * 0.26f, h * 0.66f)
            lineTo(w * 0.30f, h * 0.38f)
            lineTo(w * 0.43f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.30f)
            lineTo(w * 0.57f, h * 0.50f)
            lineTo(w * 0.70f, h * 0.38f)
            lineTo(w * 0.74f, h * 0.66f)
            close()
        }
        drawPath(path = crown, color = Color(0xFF1A1204), style = Fill)
    }
}

// ==================== 3. GLOSSY iOS-STYLE EMOJI SYSTEM ====================

data class IosEmojiCategory(
    val title: String,
    val icon: String,
    val emojis: List<String>,
)

object LumoraEmojiLibrary {
    val quickReactions = listOf("❤️", "🔥", "😍", "😂", "😮", "👏")

    val categories = listOf(
        IosEmojiCategory(
            title = "Top",
            icon = "🔥",
            emojis = listOf("❤️", "🔥", "😍", "😂", "🥹", "😮", "👏", "🙌", "💯", "✨", "⚡", "👑", "🚀", "💎", "🎉", "🫶"),
        ),
        IosEmojiCategory(
            title = "Smileys",
            icon = "😊",
            emojis = listOf("😀", "😄", "😁", "🤣", "😊", "😇", "🥰", "😘", "😎", "🤩", "🥳", "😏", "😌", "🤯", "🥺", "😭", "😤", "🤔", "🤫", "🫡"),
        ),
        IosEmojiCategory(
            title = "Hearts",
            icon = "💖",
            emojis = listOf("❤️", "🩷", "🧡", "💛", "💚", "🩵", "💙", "💜", "🖤", "🤍", "❤️‍🔥", "💖", "💘", "💝", "🫶", "💞"),
        ),
        IosEmojiCategory(
            title = "Vibes",
            icon = "✨",
            emojis = listOf("✨", "🌟", "💫", "⚡", "🔥", "🌈", "🌙", "☀️", "🎵", "🎧", "🎬", "📸", "🎮", "🏆", "🥇", "💎"),
        ),
        IosEmojiCategory(
            title = "Gestures",
            icon = "🙌",
            emojis = listOf("👍", "👎", "👏", "🙌", "🤝", "🙏", "✌️", "🤞", "🤟", "🤘", "👌", "🤙", "💪", "🫶", "👀", "💅"),
        ),
    )
}

/**
 * Renders an emoji inside a glossy 3D-styled iOS glass capsule with radial top specular highlight
 * and spring-pop selection feedback.
 */
@Composable
fun GlossyEmojiPill(
    emoji: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "glossyEmojiScale",
    )
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .shadow(if (selected) 8.dp else 3.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = if (selected) {
                        listOf(Color(0xFF00E5FF).copy(alpha = 0.36f), Color(0xFF0066FF).copy(alpha = 0.22f), Color(0xFF0B1120))
                    } else {
                        listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f), Color(0xFF0E1322).copy(alpha = 0.72f))
                    },
                    center = Offset(size.value * 0.65f, size.value * 0.45f),
                ),
            )
            .border(
                width = if (selected) 1.3.dp else 0.8.dp,
                brush = Brush.linearGradient(
                    if (selected) {
                        listOf(Color(0xFF00E5FF), Color(0xFF0066FF))
                    } else {
                        listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f))
                    },
                ),
                shape = CircleShape,
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle glossy upper crescent highlight
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                ),
                topLeft = Offset(this.size.width * 0.16f, this.size.height * 0.08f),
                size = Size(this.size.width * 0.68f, this.size.height * 0.34f),
            )
        }
        Text(
            text = emoji,
            fontSize = (size.value * 0.50f).sp,
        )
    }
}

/**
 * Floating iOS-style glossy multi-emoji reaction tray.
 */
@Composable
fun GlossyIosReactionBar(
    selectedEmoji: String?,
    onSelectEmoji: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLumoraColors.current
    Surface(
        modifier = modifier.shadow(14.dp, RoundedCornerShape(999.dp)),
        shape = RoundedCornerShape(999.dp),
        color = palette.elevatedSheet.copy(alpha = 0.95f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.35f), Color(0xFF00E5FF).copy(alpha = 0.28f))),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LumoraEmojiLibrary.quickReactions.forEach { emoji ->
                GlossyEmojiPill(
                    emoji = emoji,
                    size = 38.dp,
                    selected = selectedEmoji == emoji,
                    onClick = { onSelectEmoji(emoji) },
                )
            }
        }
    }
}

/**
 * Smooth glossy emoji pop burst overlay for double-tap likes & reel reactions.
 */
@Composable
fun GlossyEmojiBurstOverlay(
    emoji: String,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(
            initialScale = 0.35f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        ) + fadeIn(tween(120)),
        exit = scaleOut(targetScale = 1.45f, animationSpec = tween(240)) + fadeOut(tween(220)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .size(106.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF00E5FF).copy(alpha = 0.34f),
                            Color(0xFF0066FF).copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            GlossyEmojiPill(emoji = emoji, size = 76.dp, selected = true)
        }
    }
}

/**
 * Categorized glossy iOS-style Emoji Picker Sheet for Messages, Comments, Moods & Captions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IosStyleEmojiPickerSheet(
    onSelectEmoji: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Choose Emoji",
) {
    var selectedCategoryIdx by remember { mutableIntStateOf(0) }
    val activeCategory = LumoraEmojiLibrary.categories[selectedCategoryIdx]

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LumoraEmojiLibrary.categories.indices.toList()) { idx ->
                    val cat = LumoraEmojiLibrary.categories[idx]
                    val isSel = idx == selectedCategoryIdx
                    Surface(
                        onClick = { selectedCategoryIdx = idx },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSel) Color(0xFF0066FF).copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSel) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.12f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(cat.icon, fontSize = 15.sp)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = cat.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) Color(0xFF00E5FF) else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(activeCategory.emojis) { emoji ->
                    Box(contentAlignment = Alignment.Center) {
                        GlossyEmojiPill(
                            emoji = emoji,
                            size = 46.dp,
                            onClick = {
                                onSelectEmoji(emoji)
                                onDismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}
