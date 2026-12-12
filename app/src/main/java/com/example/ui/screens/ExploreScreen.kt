package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.model.BanglaTokCatalog
import com.example.ui.components.AnimatedAudioWaveBars
import com.example.ui.components.CreatorLevelBadgePill
import com.example.ui.components.RotatingNeonAvatar
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.TabularCounterStyle
import com.example.ui.theme.TikTokHotPink
import com.example.ui.theme.parseHexColorSafe
import com.example.viewmodel.LumoraViewModel

@Composable
fun ExploreScreen(
    viewModel: LumoraViewModel,
    onUseSound: (String, String) -> Unit,
    onJoinChallenge: (String) -> Unit,
) {
    val posts by viewModel.posts.collectAsState()
    val users by viewModel.users.collectAsState()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current

    var searchQuery by remember { mutableStateOf("") }

    val filteredPosts = remember(posts, searchQuery) {
        if (searchQuery.isBlank()) posts
        else posts.filter {
            it.caption.contains(searchQuery, ignoreCase = true) ||
                it.soundTitle.contains(searchQuery, ignoreCase = true) ||
                it.challengeTag.contains(searchQuery, ignoreCase = true) ||
                it.authorName.contains(searchQuery, ignoreCase = true)
        }
    }

    val leaderboard = remember(users, posts) {
        users.map { u ->
            val myPosts = posts.filter { it.authorUid == u.uid }
            val score = myPosts.sumOf { it.likesCount * 3 + it.commentsCount * 2 + 5 } + u.totalLikes
            u to score
        }.sortedByDescending { it.second }.take(6)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "explore_search") {
            Text(strings.explore, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.take(60) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AuroraCyan) },
                placeholder = { Text(if (strings.isBangla) "সাউন্ড, হ্যাশট্যাগ বা ক্রিয়েটর খুঁজুন..." else "Search sounds, challenges, creators...") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("explore_search_input"),
            )
        }

        // Weekly Hashtag Challenges Carousel
        item(key = "weekly_challenges") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = TikTokHotPink)
                Text(strings.challenges, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(BanglaTokCatalog.weeklyChallenges, key = { it.id }) { ch ->
                    val accent = parseHexColorSafe(ch.accentHex, TikTokHotPink)
                    val entriesCount = posts.count { it.challengeTag.equals(ch.tag, ignoreCase = true) }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                        modifier = Modifier.width(256.dp),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(ch.tag, color = accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                Text("🏆 ${ch.rewardBadge}", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                            }
                            Text(if (strings.isBangla) ch.titleBn else ch.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(if (strings.isBangla) ch.subtitleBn else ch.subtitleEn, style = MaterialTheme.typography.bodySmall, color = ext.secondaryText, maxLines = 2)
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("$entriesCount entries", style = TabularCounterStyle.copy(fontSize = 11.sp), color = ext.secondaryText, modifier = Modifier.weight(1f))
                                Button(
                                    onClick = { onJoinChallenge(ch.tag) },
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("join_challenge_${ch.id}"),
                                ) {
                                    Text(if (strings.isBangla) "অংশ নিন" else "Join", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Trending Sound & Audio Discovery
        item(key = "trending_sounds") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = AuroraCyan)
                Text(strings.sounds, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(BanglaTokCatalog.sounds, key = { it.id }) { sound ->
                    val accent = parseHexColorSafe(sound.accentHex, AuroraCyan)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onUseSound(sound.id, sound.title) }
                            .testTag("sound_card_${sound.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(accent, BanglaTokPurple))),
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedAudioWaveBars(color = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sound.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${sound.artist} · ${sound.durationLabel}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryText, maxLines = 1)
                                Text(strings.useSound, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Creator Leaderboard
        if (leaderboard.isNotEmpty()) {
            item(key = "leaderboard_section") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = AmberGold)
                    Text(strings.leaderboard, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    leaderboard.forEachIndexed { idx, (creator, score) ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.9.dp, if (idx == 0) AmberGold.copy(alpha = 0.55f) else ext.hairlineBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = TabularCounterStyle.copy(fontSize = 15.sp),
                                    color = if (idx == 0) AmberGold else AuroraCyan,
                                    modifier = Modifier.width(28.dp),
                                )
                                RotatingNeonAvatar(name = creator.displayName, avatarData = creator.avatarData, size = 40.dp, hasActiveStory = idx == 0)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(creator.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                    CreatorLevelBadgePill(score = score)
                                }
                                Text("$score pts", style = TabularCounterStyle, color = ext.accentPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Magazine / Masonry Discovery Grid
        if (filteredPosts.isNotEmpty()) {
            item(key = "masonry_title") {
                Text(
                    text = if (strings.isBangla) "ট্রেন্ডিং ডিসকভারি গ্রিড" else "Trending Magazine Grid",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            val pairs = filteredPosts.chunked(2)
            itemsIndexed(pairs, key = { idx, _ -> "grid_$idx" }) { rowIdx, rowPosts ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowPosts.forEachIndexed { colIdx, post ->
                        val cardHeight = if ((rowIdx + colIdx) % 2 == 0) 210.dp else 172.dp
                        val accent = parseHexColorSafe(post.accentHex, TikTokHotPink)
                        val bmp = remember(post.mediaData) { MediaCodecUtil.decodeDataUri(post.mediaData) }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = accent.copy(alpha = 0.22f),
                            border = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(cardHeight),
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (bmp != null) {
                                    Image(bitmap = bmp, contentDescription = post.caption, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))),
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp),
                                ) {
                                    Text(post.caption, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("@${post.authorName} · ❤️ ${post.likesCount}", color = AuroraCyan, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                    }
                    if (rowPosts.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
