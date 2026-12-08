package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.PlatformConfig
import com.example.ui.theme.LocalLumoraColors

/**
 * Google Play Policy compliant In-App Update sheet.
 * Compares BuildConfig.VERSION_CODE against live Firestore PlatformConfig
 * and hands off to the trusted browser/release page via Intent.ACTION_VIEW
 * (strictly zero DCL / silent APK downloading).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanglaTokUpdateAvailableSheet(
    platformConfig: PlatformConfig,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val ext = LocalLumoraColors.current
    val forceUpdate = platformConfig.forceUpdate
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !forceUpdate },
    )

    ModalBottomSheet(
        onDismissRequest = { if (!forceUpdate) onDismiss() },
        sheetState = sheetState,
        containerColor = if (ext.isDark) Color(0xFF10111D) else Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BanglaTokFramelessLogo(
                size = 64.dp,
                onDarkSurface = ext.isDark,
                animated = true,
                glowing = true,
            )
            Spacer(Modifier.height(10.dp))

            Surface(
                color = Color(0xFFA855F7).copy(alpha = 0.14f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(0.9.dp, Color(0xFFA855F7).copy(alpha = 0.4f)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NewReleases,
                        contentDescription = null,
                        tint = Color(0xFFA855F7),
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (forceUpdate) "REQUIRED UPDATE" else "NEW UPDATE AVAILABLE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFA855F7),
                        letterSpacing = 0.8.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "BanglaTok v${platformConfig.latestVersionName.ifBlank { platformConfig.latestVersionCode.toString() }}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Installed: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})  →  New: Build ${platformConfig.latestVersionCode}",
                style = MaterialTheme.typography.labelMedium,
                color = ext.secondaryText,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (ext.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF3F4F8),
                border = BorderStroke(0.8.dp, ext.hairlineBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "What's New",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = platformConfig.updateNotes.ifBlank {
                            "Performance boosts, smoother Messenger chat, updated design, and important security improvements."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText,
                        lineHeight = 20.sp,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            val downloadUrl = platformConfig.updateDownloadUrl.trim()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFA855F7), Color(0xFF3987FF)))),
            ) {
                Button(
                    onClick = {
                        val safeUrl = if (downloadUrl.startsWith("http://") || downloadUrl.startsWith("https://")) {
                            downloadUrl
                        } else {
                            "https://play.google.com/store/apps/details?id=${context.packageName}"
                        }
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                        }
                        if (!forceUpdate) onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("update_now_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Update Now",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                }
            }

            if (!forceUpdate) {
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("update_later_button"),
                ) {
                    Text(
                        text = "Maybe Later",
                        color = ext.secondaryText,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
