package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.data.model.AiTextUiState
import com.example.data.model.BanglaTokCatalog
import com.example.data.model.MediaFilterPreset
import com.example.ui.components.colorFilterForPreset
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BanglaTokPurple
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TikTokHotPink
import com.example.ui.theme.rememberBanglaTokHaptic
import com.example.viewmodel.LumoraViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CreateStudioScreen(
    viewModel: LumoraViewModel,
    onPublished: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current
    val strings = LocalAppStrings.current
    val haptic = rememberBanglaTokHaptic()

    val aiCaptionState by viewModel.aiCaptionState.collectAsState()
    val pendingSound by viewModel.pendingSoundForCreate.collectAsState()
    val pendingChallenge by viewModel.pendingChallengeForCreate.collectAsState()
    val pendingDraft by viewModel.pendingDraftForCreate.collectAsState()

    var caption by remember { mutableStateOf("") }
    var aiTopic by remember { mutableStateOf("") }
    var mediaData by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(MediaFilterPreset.ORIGINAL) }
    var stickerText by remember { mutableStateOf("") }
    var selectedSoundId by remember { mutableStateOf(BanglaTokCatalog.sounds.first().id) }
    var selectedSoundTitle by remember { mutableStateOf(BanglaTokCatalog.sounds.first().title) }
    var selectedChallengeTag by remember { mutableStateOf("") }
    var selectedAccentHex by remember { mutableStateOf("#FF2D78") }

    LaunchedEffect(pendingSound, pendingChallenge, pendingDraft) {
        pendingSound?.let { (id, title) ->
            selectedSoundId = id
            selectedSoundTitle = title
        }
        pendingChallenge?.let { tag ->
            selectedChallengeTag = tag
            if (caption.isBlank()) caption = "$tag "
        }
        pendingDraft?.let { d ->
            caption = d.caption
            mediaData = d.mediaData
            selectedFilter = MediaFilterPreset.fromId(d.filterPreset)
            stickerText = d.stickerText
            selectedSoundId = d.soundId
            selectedSoundTitle = d.soundTitle
            selectedChallengeTag = d.challengeTag
        }
        if (pendingSound != null || pendingChallenge != null || pendingDraft != null) {
            viewModel.consumePendingCreateParams()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val compressed = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressImageToDataUri(context, uri, maxDimension = 900, quality = 76, maxBytes = 460_000)
                }
                if (compressed != null) mediaData = compressed
            }
        }
    }

    val decodedPreview = remember(mediaData) { MediaCodecUtil.decodeDataUri(mediaData) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = if (strings.isBangla) "ক্রিয়েট স্টুডিও প্রো" else "Create Studio Pro",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
        )

        // Live 9:16 Style Preview Card with Filter Matrix & Bangla Text Sticker
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(TikTokHotPink.copy(alpha = 0.45f), BanglaTokPurple.copy(alpha = 0.55f), ObsidianBg)))
                .border(1.2.dp, ext.hairlineBorder, RoundedCornerShape(24.dp))
                .clickable {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                .testTag("create_media_preview_card"),
            contentAlignment = Alignment.Center,
        ) {
            if (decodedPreview != null) {
                Image(
                    bitmap = decodedPreview,
                    contentDescription = "Selected preview",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilterForPreset(selectedFilter),
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (strings.isBangla) "গ্যালারি থেকে ছবি নির্বাচন করুন" else "Tap to pick media from gallery",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = if (strings.isBangla) "অথবা টেক্সট কার্ড রিল তৈরি করুন" else "Or create an ambient neon card reel",
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            if (stickerText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TikTokHotPink.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                ) {
                    Text(
                        text = stickerText,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = AuroraCyan, modifier = Modifier.size(14.dp))
                    Text(selectedSoundTitle, color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Color Filter Presets
        Text(if (strings.isBangla) "কালার ফিল্টার প্রিসেট" else "Color Filter Presets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MediaFilterPreset.entries, key = { it.id }) { preset ->
                val active = selectedFilter == preset
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (active) ext.accentPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clickable {
                            haptic.tap()
                            selectedFilter = preset
                        }
                        .testTag("filter_chip_${preset.id}"),
                ) {
                    Text(
                        text = if (strings.isBangla) preset.labelBn else preset.labelEn,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Stylish Bangla Text Sticker Overlay
        OutlinedTextField(
            value = stickerText,
            onValueChange = { stickerText = it.take(80) },
            label = { Text(if (strings.isBangla) "বাংলা স্টিকার টেক্সট ওভারলে" else "Bangla Text Sticker Overlay") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("create_sticker_input"),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("ঢাকার রাত ✨", "ভাইরাল ভাইবস 🔥", "ভালোবাসা ❤️", "চায়ের আড্ডা ☕", "BanglaTok Star ⭐")) { quick ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = BanglaTokPurple.copy(alpha = 0.22f),
                    border = BorderStroke(0.8.dp, BanglaTokPurple.copy(alpha = 0.55f)),
                    modifier = Modifier.clickable { stickerText = quick },
                ) {
                    Text(quick, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        }

        // Sound & Challenge Picker
        Text(if (strings.isBangla) "সাউন্ড সিলেক্ট করুন" else "Select Sound", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BanglaTokCatalog.sounds, key = { it.id }) { sound ->
                val active = selectedSoundId == sound.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) AuroraCyan.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) AuroraCyan else ext.hairlineBorder),
                    modifier = Modifier.clickable {
                        selectedSoundId = sound.id
                        selectedSoundTitle = sound.title
                        selectedAccentHex = sound.accentHex
                    },
                ) {
                    Text("🎵 ${sound.title}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
        }

        // Gemini AI Viral Caption & Hashtag Studio (Firebase AI Logic)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BanglaTokPurple.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, AuroraCyan.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AuroraCyan)
                    Text(
                        text = if (strings.isBangla) "BanglaTok Gemini AI ক্যাপশন স্টুডিও" else "BanglaTok Gemini AI Caption Studio",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                OutlinedTextField(
                    value = aiTopic,
                    onValueChange = { aiTopic = it.take(140) },
                    placeholder = { Text(if (strings.isBangla) "আপনার ভিডিওর বিষয় লিখুন (যেমন: বৃষ্টির সন্ধ্যায় চা)..." else "Describe your clip idea (e.g. Dhaka sunset rain)...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ai_topic_input"),
                )
                Button(
                    onClick = {
                        haptic.tap()
                        viewModel.generateAiCaption(
                            topic = aiTopic.ifBlank { caption },
                            filterLabel = selectedFilter.labelEn,
                            soundTitle = selectedSoundTitle,
                        )
                    },
                    enabled = aiCaptionState !is AiTextUiState.Loading && aiCaptionState !is AiTextUiState.Streaming,
                    colors = ButtonDefaults.buttonColors(containerColor = BanglaTokPurple),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("generate_ai_caption_button"),
                ) {
                    if (aiCaptionState is AiTextUiState.Loading || aiCaptionState is AiTextUiState.Streaming) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(strings.aiCaptionBtn, fontWeight = FontWeight.Bold)
                }

                when (val state = aiCaptionState) {
                    is AiTextUiState.Streaming -> {
                        Text(state.text, style = MaterialTheme.typography.bodySmall, color = AuroraCyan)
                    }
                    is AiTextUiState.Success -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(state.text, style = MaterialTheme.typography.bodySmall)
                                Button(
                                    onClick = {
                                        caption = state.text
                                        viewModel.resetAiCaptionState()
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                                    modifier = Modifier.testTag("apply_ai_caption_button"),
                                ) {
                                    Text(if (strings.isBangla) "ক্যাপশনে বসান" else "Apply to Caption", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    is AiTextUiState.Error -> {
                        Text(state.message, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF8A80))
                    }
                    else -> Unit
                }
            }
        }

        // Caption Input
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it.take(1200) },
            label = { Text(if (strings.isBangla) "ক্যাপশন ও হ্যাশট্যাগ" else "Caption & Hashtags") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth().testTag("create_caption_input"),
        )

        // Action Row: Save Draft + Publish Now
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    haptic.tap()
                    viewModel.saveDraft(
                        caption = caption,
                        mediaData = mediaData,
                        filterPreset = selectedFilter.id,
                        stickerText = stickerText,
                        soundId = selectedSoundId,
                        soundTitle = selectedSoundTitle,
                        challengeTag = selectedChallengeTag,
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(50.dp).testTag("save_draft_button"),
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.saveDraft, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = {
                    haptic.success()
                    viewModel.publishPost(
                        caption = caption,
                        mediaData = mediaData,
                        mediaType = if (mediaData.isNotBlank()) "PHOTO" else "CARD",
                        filterPreset = selectedFilter.id,
                        stickerText = stickerText,
                        soundId = selectedSoundId,
                        soundTitle = selectedSoundTitle,
                        challengeTag = selectedChallengeTag,
                        accentHex = selectedAccentHex,
                        onPublished = {
                            caption = ""
                            mediaData = ""
                            stickerText = ""
                            selectedChallengeTag = ""
                            onPublished()
                        },
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ext.accentPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(50.dp).testTag("publish_post_button"),
            ) {
                Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.publishNow, fontWeight = FontWeight.Bold)
            }
        }
    }
}
