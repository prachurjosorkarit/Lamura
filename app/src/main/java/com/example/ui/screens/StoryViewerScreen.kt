package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaCodecUtil
import com.example.data.model.StoryItem
import com.example.ui.components.AnimatedAudioWaveBars
import com.example.ui.components.RotatingNeonAvatar
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TikTokHotPink
import com.example.ui.theme.parseHexColorSafe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StoryViewerScreen(
    story: StoryItem,
    currentUid: String,
    onVotePoll: (String) -> Unit,
    onSubmitSlider: (Int) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    val accent = parseHexColorSafe(story.accentHex, BanglaTokPurple)
    val decoded = remember(story.mediaData) { MediaCodecUtil.decodeDataUri(story.mediaData) }
    var progress by remember(story.id) { mutableFloatStateOf(0f) }
    var sliderVal by remember(story.id, story.sliderScores[currentUid]) {
        mutableFloatStateOf((story.sliderScores[currentUid]?.toFloat() ?: 70f))
    }

    LaunchedEffect(story.id) {
        for (step in 1..100) {
            delay(85)
            progress = step / 100f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.6f), ObsidianBg))),
    ) {
        if (decoded != null) {
            Image(
                bitmap = decoded,
                contentDescription = story.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = AuroraCyan,
                trackColor = Color.White.copy(alpha = 0.28f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RotatingNeonAvatar(name = story.authorName, avatarData = story.authorAvatar, size = 42.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(story.authorName, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (story.musicTitle.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AnimatedAudioWaveBars(color = AuroraCyan)
                            Text(story.musicTitle, color = AuroraCyan, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("story_close_button")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close story", tint = Color.White)
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = story.caption,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )

            Spacer(Modifier.height(16.dp))

            // Interactive Story Poll Sticker
            if (story.pollQuestion.isNotBlank() && story.pollOptionA.isNotBlank() && story.pollOptionB.isNotBlank()) {
                val totalVotes = story.pollVotes.size.coerceAtLeast(1)
                val votesA = story.pollVotes.values.count { it == "A" }
                val votesB = story.pollVotes.values.count { it == "B" }
                val myVote = story.pollVotes[currentUid]

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(story.pollQuestion, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StoryPollChip(
                                text = story.pollOptionA,
                                pct = if (story.pollVotes.isEmpty()) null else (votesA * 100 / totalVotes),
                                selected = myVote == "A",
                                onClick = { onVotePoll("A") },
                                modifier = Modifier.weight(1f),
                            )
                            StoryPollChip(
                                text = story.pollOptionB,
                                pct = if (story.pollVotes.isEmpty()) null else (votesB * 100 / totalVotes),
                                selected = myVote == "B",
                                onClick = { onVotePoll("B") },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Interactive Emoji Reaction Slider Sticker
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Black.copy(alpha = 0.58f),
                border = BorderStroke(1.dp, TikTokHotPink.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    val avg = if (story.sliderScores.isEmpty()) sliderVal.toInt()
                    else story.sliderScores.values.average().toInt()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${story.sliderEmoji} Vibe Meter", color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                        Text("Avg $avg%", color = AuroraCyan, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = sliderVal,
                        onValueChange = { sliderVal = it },
                        onValueChangeFinished = { onSubmitSlider(sliderVal.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(thumbColor = TikTokHotPink, activeTrackColor = AuroraCyan),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryPollChip(
    text: String,
    pct: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) TikTokHotPink else Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.3f)),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            if (pct != null) {
                Text("$pct%", color = AuroraCyan, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStorySheet(
    onDismiss: () -> Unit,
    onPublish: (caption: String, mediaData: String, musicTitle: String, pollQ: String, optA: String, optB: String, emoji: String, accentHex: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current

    var caption by remember { mutableStateOf("") }
    var mediaData by remember { mutableStateOf("") }
    var musicTitle by remember { mutableStateOf("Dhaka Midnight Lo-Fi") }
    var pollQ by remember { mutableStateOf("Chai or Coffee tonight?") }
    var optA by remember { mutableStateOf("চা ☕") }
    var optB by remember { mutableStateOf("কফি 🧋") }
    var sliderEmoji by remember { mutableStateOf("🔥") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                mediaData = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressImageToDataUri(context, uri, maxDimension = 860, quality = 74, maxBytes = 420_000).orEmpty()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ext.elevatedSheet,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (strings.isBangla) "ইন্টারঅ্যাক্টিভ স্টোরি তৈরি করুন" else "Create Interactive Story",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            OutlinedButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.fillMaxWidth().testTag("story_pick_photo_button"),
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (mediaData.isBlank()) "Pick Story Photo (Optional)" else "Photo Selected ✓")
            }
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it.take(260) },
                label = { Text(if (strings.isBangla) "স্টোরি ক্যাপশন" else "Story Caption") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = musicTitle,
                onValueChange = { musicTitle = it.take(80) },
                leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null) },
                label = { Text("Music Badge") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = pollQ,
                onValueChange = { pollQ = it.take(120) },
                label = { Text("Poll Sticker Question (Optional)") },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = optA, onValueChange = { optA = it.take(40) }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = optB, onValueChange = { optB = it.take(40) }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Emoji Slider:", style = MaterialTheme.typography.labelLarge)
                listOf("🔥", "❤️", "😍", "⚡", "🎉").forEach { emoji ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sliderEmoji == emoji) TikTokHotPink.copy(alpha = 0.25f) else Color.Transparent,
                        border = BorderStroke(1.dp, if (sliderEmoji == emoji) TikTokHotPink else ext.hairlineBorder),
                        modifier = Modifier.clickable { sliderEmoji = emoji },
                    ) {
                        Text(emoji, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
            Button(
                onClick = {
                    onPublish(
                        caption.ifBlank { "Neon vibes on BanglaTok ✨" },
                        mediaData,
                        musicTitle,
                        pollQ,
                        optA,
                        optB,
                        sliderEmoji,
                        "#7C3AED",
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("publish_story_button"),
            ) {
                Text(if (strings.isBangla) "স্টোরি শেয়ার করুন" else "Share Story", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
