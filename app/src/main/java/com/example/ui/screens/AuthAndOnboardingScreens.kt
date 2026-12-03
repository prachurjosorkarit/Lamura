package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.MediaCodecUtil
import com.example.data.attemptAutoSignIn
import com.example.data.model.AccountType
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.LumoraLogoMark
import com.example.ui.components.LumoraWordmark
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

@Composable
fun LumoraAuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val ext = LocalLumoraColors.current

    var isLoading by remember { mutableStateOf(false) }
    var isAutoChecking by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle atmospheric Aurora glow behind the Aurora Jewel mark
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.radialGradient(
                        listOf(
                            AuroraIndigo.copy(alpha = 0.22f),
                            AuroraMagenta.copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            LumoraLogoMark(size = 84.dp)
            Spacer(Modifier.height(20.dp))
            LumoraWordmark(height = 38.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Share Your Light. Connect Everyone.",
                style = MaterialTheme.typography.titleMedium,
                color = ext.secondaryText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(32.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ext.hairlineBorder, RoundedCornerShape(20.dp)),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AuthFeatureRow("Photos, Carousels, 24h Stories & Vertical Reels")
                    AuthFeatureRow("Real-time Direct Messages, Notes & Live Rooms")
                    AuthFeatureRow("Broadcast Channels, Communities & Creator Insights")
                }
            }

            Spacer(Modifier.height(28.dp))

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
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
                },
                enabled = !isLoading && !isAutoChecking,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LumoraBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button"),
            ) {
                if (isLoading || isAutoChecking) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(if (isAutoChecking) "Checking session..." else "Signing in...")
                } else {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "Secured by Firebase Auth & Cloud Firestore\n© 2026 Lumora · Prachurjo Sorkar Porosh",
                style = MaterialTheme.typography.bodySmall,
                color = ext.secondaryText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AuthFeatureRow(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = AuroraCyan,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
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
        (authUser?.displayName ?: authUser?.email?.substringBefore("@") ?: "lumora_user")
            .lowercase()
            .replace(Regex("[^a-z0-9_.]"), "")
            .take(24)
            .ifBlank { "lumora_creator" }
    }

    var username by remember { mutableStateOf(suggestedHandle) }
    var displayName by remember { mutableStateOf(authUser?.displayName ?: "Lumora Creator") }
    var pronouns by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("Sharing my light on Lumora ✨") }
    var category by remember { mutableStateOf("Digital Creator") }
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
        LumoraLogoMark(size = 52.dp)
        Spacer(Modifier.height(12.dp))
        Text("Set up your Lumora profile", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Customize how you appear across Feed, Stories, Reels, and DMs.",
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
                    text = "Launch Lumora",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
