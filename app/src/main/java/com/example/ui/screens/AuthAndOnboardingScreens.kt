package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AuthHelper
import com.example.ui.theme.MessengerBlue
import com.example.ui.theme.MessengerCyan
import com.example.ui.theme.MessengerPink
import com.example.ui.theme.MessengerViolet
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun MessengerAuthScreen(
    isBangla: Boolean,
    onToggleLanguage: (Boolean) -> Unit,
    onSignedIn: (FirebaseUser) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0D1730), Color(0xFF080A12), Color(0xFF160B24)),
                ),
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        TextButton(
            onClick = { onToggleLanguage(!isBangla) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .testTag("auth_language_toggle"),
        ) {
            Icon(Icons.Rounded.Translate, contentDescription = null, tint = MessengerCyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isBangla) "English" else "বাংলা",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Column(
            modifier = Modifier.widthIn(max = 400.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(listOf(MessengerBlue, MessengerViolet, MessengerPink)),
                        shape = RoundedCornerShape(30.dp),
                    ),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_messenger_icon_1797099335750),
                    contentDescription = stringResource(R.string.cd_messenger_logo),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(Modifier.height(22.dp))
            Text(
                text = "PS Messenger",
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 30.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isBangla) {
                    "রিয়েল-টাইম চ্যাট, গ্রুপ মেসেজিং, HD অডিও ও ভিডিও কল, ভয়েস নোট, স্টোরি এবং iOS লিকুইড গ্লাস অভিজ্ঞতা।"
                } else {
                    "Real-time chats, group messaging, HD audio & video calls, voice notes, stories & synced gallery wallpapers."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB5BFD6),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.07f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = MessengerCyan)
                    Text(
                        text = if (isBangla) {
                            "লাইভ অডিও ও ভিডিও কল, ভ্যানিশ মোড, পোলস, কাস্টম ওয়ালপেপার এবং Gemini AI স্মার্ট রিপ্লাই।"
                        } else {
                            "Live Audio & Video Calls, Vanish Mode, Polls, Synced Wallpapers & Gemini AI Smart Replies."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    if (isLoading) return@Button
                    errorText = null
                    isLoading = true
                    scope.launch {
                        val res = AuthHelper.signInWithGoogle(context)
                        isLoading = false
                        res.onSuccess(onSignedIn).onFailure {
                            errorText = it.localizedMessage ?: "Sign-in failed. Please try again."
                        }
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MessengerBlue, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_sign_in_button"),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isBangla) "Google দিয়ে সাইন ইন করুন" else stringResource(R.string.sign_in_with_google),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (errorText != null) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFF8A80),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
