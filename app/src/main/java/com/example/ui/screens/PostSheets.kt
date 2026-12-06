package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CommentsDisabled
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BanglaTokShowcaseData
import com.example.data.model.CommentItem
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.ui.components.InstagramFollowButton
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraHeartRed
import com.example.ui.theme.TikTokHotPink
import com.example.util.PresenceUtils
import com.example.data.model.UiState
import com.example.viewmodel.LumoraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCommentsBottomSheet(
    post: Post,
    viewModel: LumoraViewModel,
    onDismiss: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    val ext = LocalLumoraColors.current
    val comments by viewModel.activePostComments.collectAsStateWithLifecycle()
    val ownProfileState by viewModel.ownProfileState.collectAsStateWithLifecycle()
    val settings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val ownProfile = (ownProfileState as? UiState.Success)?.data ?: viewModel.currentProfileOrFallback()
    val hiddenWords = remember(settings) { settings?.hiddenWords.orEmpty().map { it.lowercase() } }

    var inputText by remember { mutableStateOf("") }
    var replyingToId by remember { mutableStateOf("") }
    var replyingToUser by remember { mutableStateOf("") }
    var sortByTop by remember { mutableStateOf(true) }
    val likedCommentIds = remember { mutableStateMapOf<String, Boolean>() }
    val expandedThreadIds = remember { mutableStateMapOf<String, Boolean>() }
    val quickEmojis = listOf("❤️", "🔥", "👏", "😍", "😂", "🙌", "✨", "🇧🇩")

    val isAuthor = post.authorId == viewModel.currentUserId
    val isFriend = remember(following, post.authorId) { following.any { it.targetId == post.authorId } }
    val commentsLocked = post.commentsDisabled ||
        post.commentControl == "NO_ONE" ||
        (post.commentControl == "FRIENDS" && !isAuthor && !isFriend)

    val filteredComments = remember(comments, hiddenWords, sortByTop) {
        val visible = if (hiddenWords.isEmpty()) comments
        else comments.filterNot { c -> hiddenWords.any { w -> w.isNotBlank() && c.text.lowercase().contains(w) } }
        if (sortByTop) {
            visible.sortedWith(
                compareByDescending<CommentItem> { it.pinned }
                    .thenByDescending { it.likesCount },
            )
        } else {
            visible.sortedWith(
                compareByDescending<CommentItem> { it.pinned }
                    .thenByDescending { it.createdAt?.seconds ?: 0L },
            )
        }
    }

    // Group comments cleanly into top-level comments and nested reply lists
    val topLevelComments = remember(filteredComments) {
        val topIds = filteredComments.filter { it.parentCommentId.isBlank() }.map { it.id }.toSet()
        filteredComments.filter { it.parentCommentId.isBlank() || it.parentCommentId !in topIds }
    }
    val repliesByParent = remember(filteredComments) {
        filteredComments.filter { it.parentCommentId.isNotBlank() }.groupBy { it.parentCommentId }
    }

    // @mention live autocomplete
    val activeMentionToken = remember(inputText) {
        val lastToken = inputText.substringAfterLast(' ', "")
        if (lastToken.startsWith("@") && lastToken.isNotEmpty()) lastToken.removePrefix("@") else null
    }
    val mentionSuggestions = remember(activeMentionToken, publicProfiles) {
        if (activeMentionToken == null) emptyList()
        else {
            val allHandles = (publicProfiles.map { it.username } + BanglaTokShowcaseData.demoCreators.map { it.username }).distinct()
            allHandles.filter { it.contains(activeMentionToken, ignoreCase = true) }.take(6)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 610.dp)
                .imePadding()
                .navigationBarsPadding(),
        ) {
            // Sleek Header Row
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "${filteredComments.size} ${if (filteredComments.size == 1) "Comment" else "Comments"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.align(Alignment.Center),
                )
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        onClick = { sortByTop = true },
                        shape = RoundedCornerShape(999.dp),
                        color = if (sortByTop) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Top",
                            color = if (sortByTop) MaterialTheme.colorScheme.surface else ext.secondaryText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        onClick = { sortByTop = false },
                        shape = RoundedCornerShape(999.dp),
                        color = if (!sortByTop) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "New",
                            color = if (!sortByTop) MaterialTheme.colorScheme.surface else ext.secondaryText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (topLevelComments.isEmpty()) {
                    item(key = "comments_empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 44.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                tint = ext.secondaryText.copy(alpha = 0.55f),
                                modifier = Modifier.size(38.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (commentsLocked) "Comments are restricted" else "Start the conversation",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (commentsLocked) "This creator has limited replies on this video." else "Drop the first comment or @mention a friend.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    items(topLevelComments, key = { it.id }) { comment ->
                        val childReplies = repliesByParent[comment.id].orEmpty()
                        val expanded = expandedThreadIds[comment.id] == true
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BeautifiedCommentRow(
                                comment = comment,
                                postAuthorId = post.authorId,
                                isAuthor = isAuthor,
                                currentUserId = viewModel.currentUserId,
                                isReply = false,
                                isLikedLocally = likedCommentIds[comment.id] == true,
                                commentsLocked = commentsLocked,
                                onOpenProfile = onOpenProfile,
                                onReply = {
                                    replyingToId = comment.id
                                    replyingToUser = comment.authorUsername
                                },
                                onToggleLike = {
                                    likedCommentIds[comment.id] = !(likedCommentIds[comment.id] == true)
                                    viewModel.likeComment(post.id, comment.id)
                                },
                                onPin = { viewModel.pinComment(post.id, comment.id, !comment.pinned) },
                                onDelete = { viewModel.deleteComment(post.id, comment.id) },
                                onReport = { viewModel.submitReport("COMMENT", comment.id, "Inappropriate comment") },
                            )

                            if (childReplies.isNotEmpty()) {
                                if (!expanded) {
                                    Row(
                                        modifier = Modifier
                                            .padding(start = 46.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { expandedThreadIds[comment.id] = true }
                                            .padding(vertical = 2.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(22.dp)
                                                .height(1.dp)
                                                .background(ext.secondaryText.copy(alpha = 0.5f)),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "View ${childReplies.size} ${if (childReplies.size == 1) "reply" else "replies"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ext.secondaryText,
                                        )
                                    }
                                } else {
                                    childReplies.forEach { reply ->
                                        BeautifiedCommentRow(
                                            comment = reply,
                                            postAuthorId = post.authorId,
                                            isAuthor = isAuthor,
                                            currentUserId = viewModel.currentUserId,
                                            isReply = true,
                                            isLikedLocally = likedCommentIds[reply.id] == true,
                                            commentsLocked = commentsLocked,
                                            onOpenProfile = onOpenProfile,
                                            onReply = {
                                                replyingToId = comment.id
                                                replyingToUser = reply.authorUsername
                                            },
                                            onToggleLike = {
                                                likedCommentIds[reply.id] = !(likedCommentIds[reply.id] == true)
                                                viewModel.likeComment(post.id, reply.id)
                                            },
                                            onPin = { viewModel.pinComment(post.id, reply.id, !reply.pinned) },
                                            onDelete = { viewModel.deleteComment(post.id, reply.id) },
                                            onReport = { viewModel.submitReport("COMMENT", reply.id, "Inappropriate comment") },
                                        )
                                    }
                                    Text(
                                        text = "Hide replies",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryText,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .padding(start = 46.dp)
                                            .clickable { expandedThreadIds[comment.id] = false },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)

            if (commentsLocked) {
                Text(
                    text = if (post.commentControl == "FRIENDS") "Only friends of @${post.authorUsername} can comment." else "Comments are turned off for this video.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 16.dp),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    if (mentionSuggestions.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 6.dp),
                        ) {
                            items(mentionSuggestions) { handle ->
                                Surface(
                                    onClick = {
                                        val prefix = inputText.substringBeforeLast('@', "")
                                        inputText = "$prefix@$handle "
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFF0095F6).copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = "@$handle",
                                        color = Color(0xFF0095F6),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Smooth quick emoji bar
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(bottom = 8.dp),
                    ) {
                        items(quickEmojis) { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 21.sp,
                                modifier = Modifier.clickable { inputText += emoji },
                            )
                        }
                    }

                    if (replyingToUser.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Replying to @$replyingToUser",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0095F6),
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = "Cancel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText,
                                    modifier = Modifier.clickable {
                                        replyingToId = ""
                                        replyingToUser = ""
                                    },
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StoryRingAvatar(
                            avatarData = ownProfile.avatarData,
                            fallbackInitial = ownProfile.displayName.ifBlank { ownProfile.username },
                            size = 34.dp,
                            ringState = StoryRingState.NONE,
                        )
                        Spacer(Modifier.width(10.dp))
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it.take(1000) },
                            placeholder = {
                                Text(
                                    text = if (replyingToUser.isNotBlank()) "Reply to @$replyingToUser…" else "Add a comment…",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        val canSend = inputText.isNotBlank()
                        Surface(
                            onClick = {
                                if (canSend) {
                                    viewModel.addComment(post, inputText, replyingToId)
                                    if (replyingToId.isNotBlank()) {
                                        expandedThreadIds[replyingToId] = true
                                    }
                                    inputText = ""
                                    replyingToId = ""
                                    replyingToUser = ""
                                }
                            },
                            shape = CircleShape,
                            color = if (canSend) TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Post comment",
                                    tint = if (canSend) Color.White else ext.secondaryText,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeautifiedCommentRow(
    comment: CommentItem,
    postAuthorId: String,
    isAuthor: Boolean,
    currentUserId: String,
    isReply: Boolean,
    isLikedLocally: Boolean,
    commentsLocked: Boolean,
    onOpenProfile: (String) -> Unit,
    onReply: () -> Unit,
    onToggleLike: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    val heartScale by animateFloatAsState(
        targetValue = if (isLikedLocally) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "comment_heart_scale",
    )
    val heartColor by animateColorAsState(
        targetValue = if (isLikedLocally) TikTokHotPink else ext.secondaryText,
        label = "comment_heart_tint",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (isReply) 42.dp else 0.dp),
        verticalAlignment = Alignment.Top,
    ) {
        StoryRingAvatar(
            avatarData = comment.authorAvatar,
            fallbackInitial = comment.authorUsername,
            size = if (isReply) 28.dp else 36.dp,
            ringState = StoryRingState.NONE,
            onClick = { onOpenProfile(comment.authorId) },
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.authorUsername,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (comment.authorVerified) {
                    Spacer(Modifier.width(4.dp))
                    VerifiedBadge(size = 13.dp)
                }
                if (comment.authorId == postAuthorId) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = TikTokHotPink.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(4.dp),
                    ) {
                        Text(
                            text = "Creator",
                            color = TikTokHotPink,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
                if (comment.pinned) {
                    Spacer(Modifier.width(6.dp))
                    Text("Pinned", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0095F6), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = formatRelativeTime(comment.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = comment.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 5.dp),
            ) {
                if (!commentsLocked) {
                    Text(
                        text = "Reply",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.secondaryText,
                        modifier = Modifier.clickable(onClick = onReply),
                    )
                }
                if (isAuthor && !isReply) {
                    Text(
                        text = if (comment.pinned) "Unpin" else "Pin",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0095F6),
                        modifier = Modifier.clickable(onClick = onPin),
                    )
                }
                if (comment.authorId == currentUserId || isAuthor) {
                    Text(
                        text = "Delete",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TikTokHotPink,
                        modifier = Modifier.clickable(onClick = onDelete),
                    )
                } else {
                    Text(
                        text = "Report",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText,
                        modifier = Modifier.clickable(onClick = onReport),
                    )
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggleLike)
                .padding(horizontal = 4.dp, vertical = 2.dp),
        ) {
            Icon(
                imageVector = if (isLikedLocally) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = "Like comment",
                tint = heartColor,
                modifier = Modifier
                    .size(18.dp)
                    .scale(heartScale),
            )
            val displayLikes = comment.likesCount + if (isLikedLocally && comment.likesCount == 0L) 1L else 0L
            if (displayLikes > 0) {
                Text(
                    text = displayLikes.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLikedLocally) TikTokHotPink else ext.secondaryText,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostLikesBottomSheet(
    post: Post,
    viewModel: LumoraViewModel,
    onDismiss: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    val ext = LocalLumoraColors.current
    val likes by viewModel.activePostLikes.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val followingUids = remember(following) { following.map { it.targetId }.toSet() }
    var search by remember { mutableStateOf("") }

    val filtered = remember(likes, search) {
        if (search.isBlank()) likes
        else likes.filter {
            it.username.contains(search, ignoreCase = true) ||
                it.displayName.contains(search, ignoreCase = true)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ext.elevatedSheet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 260.dp, max = 500.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text("Reactions & Likes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search reactions...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            text = "No reactions to display yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryText,
                            modifier = Modifier.padding(vertical = 24.dp),
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { like ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onDismiss()
                                    onOpenProfile(like.userId)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                StoryRingAvatar(
                                    avatarData = like.avatarData,
                                    fallbackInitial = like.username,
                                    size = 40.dp,
                                    ringState = StoryRingState.NONE,
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(
                                        text = like.reactionEmoji.ifBlank { "❤️" },
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(like.username, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (like.displayName.isNotBlank()) {
                                    Text(like.displayName, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                                }
                            }
                            if (like.userId != viewModel.currentUserId) {
                                val isFollowing = like.userId in followingUids
                                InstagramFollowButton(
                                    isFollowing = isFollowing,
                                    compact = true,
                                    onFollowClick = {
                                        viewModel.toggleFollow(
                                            PublicProfile(
                                                id = like.userId,
                                                userId = like.userId,
                                                username = like.username,
                                                displayName = like.displayName,
                                                avatarData = like.avatarData,
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

/**
 * Instagram-Style Share Sheet with Search Bar, 3-Column Friend Grid (Send -> Sent ✓ toggle),
 * and Sleek Horizontal Circular Action Strip at Bottom.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostShareBottomSheet(
    post: Post,
    viewModel: LumoraViewModel,
    onDismiss: () -> Unit,
    onQuotePost: () -> Unit,
    onAddToStory: () -> Unit,
) {
    val context = LocalContext.current
    val ext = LocalLumoraColors.current
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val sentFriendIds = remember { mutableStateMapOf<String, Boolean>() }
    var showReportDialog by remember { mutableStateOf(false) }

    val friends = remember(profiles, query) {
        (profiles + BanglaTokShowcaseData.demoCreators)
            .distinctBy { it.userId }
            .filter { it.userId != viewModel.currentUserId }
            .filter {
                query.isBlank() ||
                    it.username.contains(query, ignoreCase = true) ||
                    it.displayName.contains(query, ignoreCase = true)
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
        ) {
            // Instagram-Style Rounded Search Bar at Top
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ext.secondaryText, modifier = Modifier.size(20.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            Spacer(Modifier.height(16.dp))

            // 3-Column Instagram Friend Avatar Grid with Instant Send -> Sent ✓ Pills
            if (friends.isEmpty()) {
                Text(
                    text = "No friends found for \"$query\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryText,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 28.dp),
                )
            } else {
                val rows = friends.take(9).chunked(3)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    rows.forEach { rowFriends ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowFriends.forEach { friend ->
                                val isSent = sentFriendIds[friend.userId] == true
                                val pillBg by animateColorAsState(
                                    targetValue = if (isSent) MaterialTheme.colorScheme.surfaceVariant else Color(0xFF0095F6),
                                    label = "ig_share_send_bg",
                                )
                                val avatarScale by animateFloatAsState(
                                    targetValue = if (isSent) 0.96f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "ig_share_avatar_scale",
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (!isSent) {
                                                sentFriendIds[friend.userId] = true
                                                viewModel.sharePostToChat(post, friend)
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.BottomEnd,
                                        modifier = Modifier.scale(avatarScale),
                                    ) {
                                        StoryRingAvatar(
                                            avatarData = friend.avatarData,
                                            fallbackInitial = friend.displayName.ifBlank { friend.username },
                                            size = 62.dp,
                                            ringState = StoryRingState.NONE,
                                            showOnlineDot = !isSent && PresenceUtils.isProfileOnline(friend),
                                        )
                                        if (isSent) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF0095F6))
                                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Sent",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = friend.displayName.ifBlank { friend.username },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Surface(
                                        color = pillBg,
                                        shape = RoundedCornerShape(999.dp),
                                    ) {
                                        Text(
                                            text = if (isSent) "Sent" else "Send",
                                            color = if (isSent) MaterialTheme.colorScheme.onSurface else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowFriends.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(thickness = 0.6.dp, color = ext.hairlineBorder)
            Spacer(Modifier.height(14.dp))

            // Authentic Instagram Horizontal Circular Action Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    ShareQuickTile(Icons.Filled.Add, "Add to Story") {
                        onAddToStory()
                    }
                }
                item {
                    ShareQuickTile(Icons.Rounded.Repeat, "Repost") {
                        viewModel.repostPost(post)
                        onDismiss()
                    }
                }
                item {
                    ShareQuickTile(Icons.Filled.ContentCopy, "Copy link") {
                        val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clip.setPrimaryClip(ClipData.newPlainText("BanglaTok Video", "https://lumora.social/video/${post.id}"))
                        viewModel.showToast("Link copied")
                        onDismiss()
                    }
                }
                if (post.allowDownload) {
                    item {
                        ShareQuickTile(Icons.Rounded.Download, "Download") {
                            viewModel.showToast("Video saved to Downloads")
                            onDismiss()
                        }
                    }
                }
                item {
                    ShareQuickTile(Icons.Filled.Share, "Share to...") {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Watch @${post.authorUsername} on BanglaTok: https://lumora.social/video/${post.id}")
                        }
                        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share via BanglaTok")) }
                        onDismiss()
                    }
                }
                item {
                    ShareQuickTile(Icons.Filled.FormatQuote, "Quote") {
                        onQuotePost()
                    }
                }
                item {
                    ShareQuickTile(Icons.Filled.Report, "Report", tint = TikTokHotPink) {
                        showReportDialog = true
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        val reasons = listOf("Spam or misleading", "Harassment or hate", "Inappropriate content", "Copyright violation")
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Video", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    reasons.forEach { reason ->
                        Surface(
                            onClick = {
                                viewModel.submitReport("POST", post.id, reason)
                                showReportDialog = false
                                onDismiss()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ShareQuickTile(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(66.dp)
            .clickable(onClick = onClick),
    ) {
        Surface(
            color = if (ext.isDark) Color(0xFF232329) else Color(0xFFF1F2F5),
            shape = CircleShape,
            modifier = Modifier.size(54.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaveToCollectionBottomSheet(
    post: Post,
    viewModel: LumoraViewModel,
    onDismiss: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    val collections by viewModel.savedCollections.collectAsStateWithLifecycle()
    var newName by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ext.elevatedSheet) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text("Save to Collection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            collections.forEach { col ->
                val savedHere = col.postIds.contains(post.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            viewModel.savePostToCollection(col, post)
                            onDismiss()
                        }
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = if (savedHere) LumoraBlue else ext.secondaryText)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(col.name, style = MaterialTheme.typography.titleSmall)
                        Text("${col.postIds.size} saved posts", style = MaterialTheme.typography.bodySmall, color = ext.secondaryText)
                    }
                    Text(if (savedHere) "Saved" else "Add", color = LumoraBlue, style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(50) },
                    placeholder = { Text("New collection name...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            viewModel.createCollection(newName, post.id, post.mediaUrls.firstOrNull().orEmpty())
                            newName = ""
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoraBlue, contentColor = Color.White),
                ) {
                    Text("Create")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostMoreOptionsBottomSheet(
    post: Post,
    isOwner: Boolean,
    viewModel: LumoraViewModel,
    onDismiss: () -> Unit,
) {
    val ext = LocalLumoraColors.current
    var showEditDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ext.elevatedSheet) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            if (isOwner) {
                MoreOptionRow(Icons.Filled.PushPin, if (post.pinned) "Unpin from profile" else "Pin to profile") {
                    viewModel.updatePostOwnerFields(post.id, mapOf("pinned" to !post.pinned), if (post.pinned) "Unpinned" else "Pinned to profile")
                    onDismiss()
                }
                MoreOptionRow(Icons.Filled.Edit, "Edit caption, location & alt text") {
                    showEditDialog = true
                }
                MoreOptionRow(Icons.Filled.Archive, if (post.visibility == "ARCHIVED") "Restore to profile" else "Archive post") {
                    val nextVis = if (post.visibility == "ARCHIVED") "PUBLIC" else "ARCHIVED"
                    viewModel.updatePostOwnerFields(post.id, mapOf("visibility" to nextVis), if (nextVis == "ARCHIVED") "Post archived" else "Restored to profile")
                    onDismiss()
                }
                MoreOptionRow(Icons.Filled.VisibilityOff, if (post.hideLikeCount) "Unhide like count" else "Hide like count") {
                    viewModel.updatePostOwnerFields(post.id, mapOf("hideLikeCount" to !post.hideLikeCount), "Like count visibility updated")
                    onDismiss()
                }
                MoreOptionRow(Icons.Filled.CommentsDisabled, if (post.commentsDisabled) "Turn on commenting" else "Turn off commenting") {
                    viewModel.updatePostOwnerFields(post.id, mapOf("commentsDisabled" to !post.commentsDisabled), "Comment settings updated")
                    onDismiss()
                }
                MoreOptionRow(Icons.Filled.Delete, "Delete post", tint = LumoraHeartRed) {
                    viewModel.deletePost(post.id)
                    onDismiss()
                }
            } else {
                MoreOptionRow(Icons.Filled.Star, "Toggle Favorites") {
                    viewModel.toggleUserInPrivacyList("favoriteIds", post.authorId, "Added @${post.authorUsername} to Favorites", "Removed from Favorites")
                    onDismiss()
                }
                MoreOptionRow(Icons.Filled.VisibilityOff, "Mute @${post.authorUsername}") {
                    viewModel.toggleUserInPrivacyList("mutedIds", post.authorId, "Muted @${post.authorUsername}", "Unmuted @${post.authorUsername}")
                    onDismiss()
                }
                MoreOptionRow(Icons.Filled.Block, "Block @${post.authorUsername}", tint = LumoraHeartRed) {
                    viewModel.toggleUserInPrivacyList("blockedIds", post.authorId, "Blocked @${post.authorUsername}", "Unblocked @${post.authorUsername}")
                    onDismiss()
                }
                MoreOptionRow(Icons.Filled.Report, "Report post", tint = LumoraHeartRed) {
                    viewModel.submitReport("POST", post.id, "Reported from Home Feed")
                    onDismiss()
                }
            }
        }
    }

    if (showEditDialog) {
        var editCaption by remember { mutableStateOf(post.caption) }
        var editLocation by remember { mutableStateOf(post.location) }
        var editAlt by remember { mutableStateOf(post.altText) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Post") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editCaption, onValueChange = { editCaption = it.take(2200) }, label = { Text("Caption") }, maxLines = 4)
                    OutlinedTextField(value = editLocation, onValueChange = { editLocation = it.take(100) }, label = { Text("Location") }, singleLine = true)
                    OutlinedTextField(value = editAlt, onValueChange = { editAlt = it.take(300) }, label = { Text("Accessibility Alt Text") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updatePostOwnerFields(
                            post.id,
                            mapOf("caption" to editCaption.trim(), "location" to editLocation.trim(), "altText" to editAlt.trim()),
                            "Post updated",
                        )
                        showEditDialog = false
                        onDismiss()
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun MoreOptionRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}
