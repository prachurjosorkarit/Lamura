package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Post
import com.example.data.model.PublicProfile
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.LumoraHeartRed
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
    val settings by viewModel.privateSettings.collectAsStateWithLifecycle()
    val publicProfiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val following by viewModel.following.collectAsStateWithLifecycle()
    val hiddenWords = remember(settings) { settings?.hiddenWords.orEmpty().map { it.lowercase() } }

    var inputText by remember { mutableStateOf("") }
    var replyingToId by remember { mutableStateOf("") }
    var replyingToUser by remember { mutableStateOf("") }
    var sortByTop by remember { mutableStateOf(true) }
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
                compareByDescending<com.example.data.model.CommentItem> { it.pinned }
                    .thenByDescending { it.likesCount },
            )
        } else {
            visible.sortedWith(
                compareByDescending<com.example.data.model.CommentItem> { it.pinned }
                    .thenByDescending { it.createdAt?.seconds ?: 0L },
            )
        }
    }

    // @mention live autocomplete
    val activeMentionToken = remember(inputText) {
        val lastToken = inputText.substringAfterLast(' ', "")
        if (lastToken.startsWith("@") && lastToken.length >= 1) lastToken.removePrefix("@") else null
    }
    val mentionSuggestions = remember(activeMentionToken, publicProfiles) {
        if (activeMentionToken == null) emptyList()
        else {
            val allHandles = (publicProfiles.map { it.username } + com.example.data.BanglaTokShowcaseData.demoCreators.map { it.username }).distinct()
            allHandles.filter { it.contains(activeMentionToken, ignoreCase = true) }.take(6)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 340.dp, max = 580.dp)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Comments (${filteredComments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { sortByTop = true },
                        shape = RoundedCornerShape(999.dp),
                        color = if (sortByTop) com.example.ui.theme.TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Top",
                            color = if (sortByTop) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                    Surface(
                        onClick = { sortByTop = false },
                        shape = RoundedCornerShape(999.dp),
                        color = if (!sortByTop) com.example.ui.theme.TikTokHotPink else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Newest",
                            color = if (!sortByTop) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = ext.hairlineBorder)

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                if (filteredComments.isEmpty()) {
                    item {
                        Text(
                            text = if (commentsLocked) "Comments are restricted for this video." else "No comments yet. Be the first to reply!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryText,
                            modifier = Modifier.padding(vertical = 28.dp),
                        )
                    }
                } else {
                    items(filteredComments, key = { it.id }) { comment ->
                        val isReply = comment.parentCommentId.isNotBlank()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = if (isReply) 34.dp else 0.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            StoryRingAvatar(
                                avatarData = comment.authorAvatar,
                                fallbackInitial = comment.authorUsername,
                                size = if (isReply) 28.dp else 34.dp,
                                ringState = StoryRingState.NONE,
                                onClick = { onOpenProfile(comment.authorId) },
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = comment.authorUsername,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (comment.authorVerified) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedBadge(size = 12.dp)
                                    }
                                    if (comment.pinned) {
                                        Spacer(Modifier.width(6.dp))
                                        Text("Pinned", style = MaterialTheme.typography.labelSmall, color = LumoraBlue)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = formatRelativeTime(comment.createdAt),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.secondaryText,
                                    )
                                }
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.padding(top = 4.dp),
                                ) {
                                    if (!commentsLocked) {
                                        Text(
                                            text = "Reply",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                            modifier = Modifier.clickable {
                                                replyingToId = comment.id
                                                replyingToUser = comment.authorUsername
                                            },
                                        )
                                    }
                                    if (isAuthor) {
                                        Text(
                                            text = if (comment.pinned) "Unpin" else "Pin",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LumoraBlue,
                                            modifier = Modifier.clickable {
                                                viewModel.pinComment(post.id, comment.id, !comment.pinned)
                                            },
                                        )
                                    }
                                    if (comment.authorId == viewModel.currentUserId || isAuthor) {
                                        Text(
                                            text = "Delete",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LumoraHeartRed,
                                            modifier = Modifier.clickable {
                                                viewModel.deleteComment(post.id, comment.id)
                                            },
                                        )
                                    } else {
                                        Text(
                                            text = "Report",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryText,
                                            modifier = Modifier.clickable {
                                                viewModel.submitReport("COMMENT", comment.id, "Inappropriate comment")
                                            },
                                        )
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(
                                    onClick = { viewModel.likeComment(post.id, comment.id) },
                                    modifier = Modifier.size(30.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like comment",
                                        tint = ext.secondaryText,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                if (comment.likesCount > 0) {
                                    Text(
                                        text = comment.likesCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.secondaryText,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (commentsLocked) {
                Text(
                    text = if (post.commentControl == "FRIENDS") "Only friends of @${post.authorUsername} can comment." else "Comments are turned off for this video.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryText,
                    modifier = Modifier.padding(vertical = 14.dp),
                )
            } else {
                // @mention live autocomplete strip
                if (mentionSuggestions.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 4.dp),
                    ) {
                        items(mentionSuggestions) { handle ->
                            Surface(
                                onClick = {
                                    val prefix = inputText.substringBeforeLast('@', "")
                                    inputText = "$prefix@$handle "
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = com.example.ui.theme.AuroraCyan.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = "@$handle",
                                    color = com.example.ui.theme.AuroraCyan,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }

                // Quick emoji reaction bar
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 6.dp),
                ) {
                    items(quickEmojis) { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 20.sp,
                            modifier = Modifier.clickable { inputText += emoji },
                        )
                    }
                }

                if (replyingToUser.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Replying to @$replyingToUser", style = MaterialTheme.typography.labelSmall, color = LumoraBlue)
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryText,
                            modifier = Modifier.clickable {
                                replyingToId = ""
                                replyingToUser = ""
                            },
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it.take(1000) },
                        placeholder = { Text("Add a comment or @mention…") },
                        singleLine = true,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                viewModel.addComment(post, inputText, replyingToId)
                                inputText = ""
                                replyingToId = ""
                                replyingToUser = ""
                            }
                        },
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Post comment", tint = com.example.ui.theme.TikTokHotPink)
                    }
                }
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
                                Button(
                                    onClick = {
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
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowing) MaterialTheme.colorScheme.surfaceVariant else LumoraBlue,
                                        contentColor = if (isFollowing) MaterialTheme.colorScheme.onBackground else Color.White,
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                ) {
                                    Text(if (isFollowing) "Following" else "Follow", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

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

    val friends = remember(profiles, query) {
        profiles.filter { it.userId != viewModel.currentUserId }
            .filter { query.isBlank() || it.username.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ext.elevatedSheet) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Text("Share", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search friends to send via DM...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))

            if (friends.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(friends.take(12), key = { it.userId }) { friend ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(68.dp)
                                .clickable {
                                    viewModel.sharePostToChat(post, friend)
                                    onDismiss()
                                },
                        ) {
                            StoryRingAvatar(
                                avatarData = friend.avatarData,
                                fallbackInitial = friend.username,
                                size = 50.dp,
                                ringState = StoryRingState.NONE,
                                showOnlineDot = friend.onlineStatus,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(friend.username, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            HorizontalDivider(color = ext.hairlineBorder)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                ShareQuickTile(Icons.Filled.Add, "Add to Story", onAddToStory)
                ShareQuickTile(Icons.Filled.FormatQuote, "Quote", onQuotePost)
                ShareQuickTile(Icons.Filled.ContentCopy, "Copy Link") {
                    val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clip.setPrimaryClip(ClipData.newPlainText("Lumora Post", "https://lumora.social/p/${post.id}"))
                    viewModel.showToast("Link copied to clipboard")
                    onDismiss()
                }
                ShareQuickTile(Icons.Filled.Share, "Share via") {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Check out @${post.authorUsername} on Lumora: https://lumora.social/p/${post.id}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via Lumora"))
                    onDismiss()
                }
                ShareQuickTile(Icons.Filled.QrCode2, "QR Code") {
                    viewModel.showToast("QR Link: lumora://post/${post.id}")
                    onDismiss()
                }
            }
        }
    }
}

@Composable
private fun ShareQuickTile(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(4.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(999.dp),
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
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
