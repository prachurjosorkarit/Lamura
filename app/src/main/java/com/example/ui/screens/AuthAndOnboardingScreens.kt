package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.MediaCodecUtil
import com.example.data.ThemePreferences
import com.example.data.attemptAutoSignIn
import com.example.data.model.AccountType
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.BanglaTokBannerLogo
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LumoraAuroraLoader
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraPrimaryBrandLogo
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.AuroraIndigo
import com.example.ui.theme.AuroraMagenta
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LumoraAuthScreen(
    themePrefs: ThemePreferences,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val knownAccounts by themePrefs.knownAccounts.collectAsStateWithLifecycle(initialValue = emptyList())

    var isLoading by remember { mutableStateOf(false) }
    var isAutoChecking by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val motion = rememberInfiniteTransition(label = "auth_3d_float")
    val floatY by motion.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cosmos_float_y",
    )
    val cosmosScale by motion.animateFloat(
        initialValue = 1.02f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cosmos_scale",
    )

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isAutoChecking = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isAutoChecking = false
            },
            scope = scope,
        )
    }

    fun launchGoogleAuth(clearStateFirst: Boolean) {
        errorMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            clearBeforeSignIn = clearStateFirst,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Subtle ambient BanglaTok cyan/magenta radial glow behind exact logo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF001424),
                            0.35f to Color.Black,
                            0.72f to Color(0xFF140014),
                            1.0f to Color.Black,
                        ),
                    ),
                ),
        )

        AnimatedContent(
            targetState = isAutoChecking,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "auth_content_transition",
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) { checking ->
            if (checking) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LumoraPrimaryBrandLogo(size = 188.dp)
                        Spacer(Modifier.height(14.dp))
                        CircularProgressIndicator(
                            color = AuroraCyan,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(14.dp))

                    // Exact uploaded dark square BanglaTok logo (100% unchanged)
                    LumoraPrimaryBrandLogo(
                        size = 180.dp,
                        modifier = Modifier.graphicsLayer {
                            translationY = floatY * 0.45f
                            scaleX = cosmosScale * 0.96f
                            scaleY = cosmosScale * 0.96f
                        },
                    )

                    Spacer(Modifier.height(14.dp))

                    // Exact uploaded horizontal BanglaTok banner logo in crisp white card (100% unchanged)
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .fillMaxWidth(0.86f),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            BanglaTokBannerLogo(height = 54.dp)
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    // Bottom Frosted Liquid Glass Portal Card
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(30.dp),
                        elevation = 20.dp,
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xAA080B14))
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Create. Share. Enjoy.",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Full-screen 9:16 vertical videos, Duets, Stitches, Effects, Live & Real-Time Chat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.74f),
                                textAlign = TextAlign.Center,
                            )

                            Spacer(Modifier.height(14.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AuthConceptChip("For You 9:16", Icons.Rounded.AutoAwesome, AuroraCyan)
                                AuthConceptChip("Duet & Stitch", Icons.Rounded.CloudDone, AuroraMagenta)
                                AuthConceptChip("Go LIVE", Icons.Rounded.Bolt, Color(0xFFFFD166))
                            }

                            if (knownAccounts.isNotEmpty()) {
                                Spacer(Modifier.height(16.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .border(0.7.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Quick switch account",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                    )
                                    knownAccounts.take(3).forEach { acct ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White.copy(alpha = 0.08f))
                                                .clickable(enabled = !isLoading) { launchGoogleAuth(clearStateFirst = true) }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(AuroraBrush),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AccountCircle,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                            Spacer(Modifier.width(9.dp))
                                            Text(
                                                text = acct,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Text(
                                                text = "Switch",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AuroraCyan,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))

                            if (errorMessage != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                ) {
                                    Text(
                                        text = errorMessage!!,
                                        color = Color(0xFFFFB4AB),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }

                            // Luminous Aurora Gradient Primary CTA
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(AuroraBrush)
                                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                                    .testTag("google_sign_in_button")
                                    .clickable(enabled = !isLoading) { launchGoogleAuth(clearStateFirst = false) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isLoading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = "Connecting...",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = "Continue with Google",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = { launchGoogleAuth(clearStateFirst = true) },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("add_another_account_button"),
                            ) {
                                Icon(Icons.Rounded.SwitchAccount, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Use another Google account",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Firebase Auth · Cloud Video Streaming\n© 2026 BanglaTok · Prachurjo Sorkar Porosh",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.52f),
                                textAlign = TextAlign.Center,
                                lineHeight = 15.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthConceptChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(0.7.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun LumoraOnboardingScreen(
    existingUsernames: List<String>,
    isSaving: Boolean,
    onCompleteOnboarding: (
        username: String,
        displayName: String,
        pronouns: String,
        bio: String,
        category: String,
        websiteUrl: String,
        avatarData: String,
        accountType: String,
        privateAccount: Boolean,
    ) -> Unit,
) {
    val authUser = Firebase.auth.currentUser
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ext = LocalLumoraColors.current

    val suggestedHandle = remember(authUser) {
        (authUser?.displayName ?: authUser?.email?.substringBefore("@") ?: "banglatok_user")
            .lowercase()
            .replace(Regex("[^a-z0-9_.]"), "")
            .take(24)
            .ifBlank { "banglatok_creator" }
    }

    var username by remember { mutableStateOf(suggestedHandle) }
    var displayName by remember { mutableStateOf(authUser?.displayName ?: "BanglaTok Creator") }
    var pronouns by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("Creating short videos on BanglaTok 🎬") }
    var category by remember { mutableStateOf("Video Creator") }
    var websiteUrl by remember { mutableStateOf("") }
    var avatarData by remember { mutableStateOf(authUser?.photoUrl?.toString().orEmpty()) }
    var accountType by remember { mutableStateOf(AccountType.CREATOR) }
    var privateAccount by remember { mutableStateOf(false) }

    val cleanHandle = username.trim().lowercase().replace(Regex("[^a-z0-9_.]"), "")
    val handleTaken = existingUsernames.any { it.equals(cleanHandle, ignoreCase = true) }
    val canSubmit = cleanHandle.length >= 3 && displayName.isNotBlank() && !handleTaken && !isSaving

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val compressed = withContext(Dispatchers.IO) {
                    MediaCodecUtil.compressUriToDataUri(context, uri, maxDimension = 360, quality = 70)
                }
                if (compressed != null) avatarData = compressed
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 4.dp,
        ) {
            Box(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                BanglaTokBannerLogo(height = 46.dp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Set up your BanglaTok profile", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Customize how creators and viewers find you on BanglaTok.",
            style = MaterialTheme.typography.bodyMedium,
            color = ext.secondaryText,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(22.dp))

        Box(contentAlignment = Alignment.BottomEnd) {
            StoryRingAvatar(
                avatarData = avatarData,
                fallbackInitial = displayName.ifBlank { username },
                size = 86.dp,
                ringState = StoryRingState.UNSEEN,
                onClick = {
                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            )
            Surface(
                color = LumoraBlue,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .size(30.dp)
                    .clickable {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = "Pick avatar photo", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it.take(30) },
            label = { Text("Username") },
            prefix = { Text("@") },
            supportingText = {
                Text(
                    when {
                        cleanHandle.length < 3 -> "Minimum 3 characters"
                        handleTaken -> "Username already taken"
                        else -> "@$cleanHandle is available"
                    },
                    color = if (handleTaken || cleanHandle.length < 3) MaterialTheme.colorScheme.error else ext.closeFriendsGreen,
                )
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("onboarding_username_input"),
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it.take(64) },
            label = { Text("Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("onboarding_display_name_input"),
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = pronouns,
            onValueChange = { pronouns = it.take(32) },
            label = { Text("Pronouns (optional)") },
            placeholder = { Text("e.g., he/him, she/her, they/them") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it.take(220) },
            label = { Text("Bio") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(14.dp))

        Text(
            "Account Type",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AccountType.entries.forEach { type ->
                FilterChip(
                    selected = accountType == type,
                    onClick = { accountType = type },
                    label = { Text(type.label) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (accountType != AccountType.PERSONAL) {
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = category,
                onValueChange = { category = it.take(48) },
                label = { Text("Category Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ext.hairlineBorder, RoundedCornerShape(14.dp)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = ext.secondaryText)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Private Account", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Approve follow requests before people see your posts",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryText,
                    )
                }
                Switch(checked = privateAccount, onCheckedChange = { privateAccount = it })
            }
        }

        Spacer(Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (canSubmit) AuroraBrush else Brush.linearGradient(listOf(ext.hairlineBorder, ext.hairlineBorder)))
                .testTag("onboarding_complete_button")
                .clickable(enabled = canSubmit) {
                    onCompleteOnboarding(
                        cleanHandle,
                        displayName.trim(),
                        pronouns.trim(),
                        bio.trim(),
                        if (accountType == AccountType.PERSONAL) "" else category.trim(),
                        websiteUrl.trim(),
                        avatarData,
                        accountType.name,
                        privateAccount,
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            if (isSaving) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Text(
                    text = "Launch BanglaTok",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
