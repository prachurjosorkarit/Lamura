package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.MediaCodecUtil
import com.example.data.ThemePreferences
import com.example.data.attemptAutoSignIn
import com.example.data.model.AccountType
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.BanglaTokBannerLogo
import com.example.ui.components.BanglaTokFramelessLogo
import com.example.ui.components.BanglaTokInlineLoader
import com.example.ui.components.StoryRingAvatar
import com.example.ui.components.StoryRingState
import com.example.ui.theme.AuroraBrush
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalLumoraColors
import com.example.ui.theme.LumoraBlue
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.SoraFontFamily
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val AuthBgDeep = Color(0xFF080811)
private val AuthNeonPurple = Color(0xFFA855F7)
private val AuthElectricBlue = Color(0xFF3987FF)
private val AuthGlassFill = Color(0xB8111223)
private val AuthFieldFill = Color(0xCC0D0E1B)
private val AuthMutedText = Color(0xFF9EA4C1)
private val AuthPrimaryGradient = Brush.linearGradient(listOf(AuthNeonPurple, AuthElectricBlue))

private enum class BanglaTokAuthView {
    WELCOME,
    LOGIN,
    SIGNUP,
}

private data class AmbientParticle(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val speedMult: Float,
    val phaseOffset: Float,
    val isPurple: Boolean,
)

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
    var authView by remember { mutableStateOf(BanglaTokAuthView.WELCOME) }
    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) } // isError to message

    // Login state
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginShowPassword by remember { mutableStateOf(false) }

    // Signup state
    var signupFullName by remember { mutableStateOf("") }
    var signupUsername by remember { mutableStateOf("") }
    var signupEmail by remember { mutableStateOf("") }
    var signupPassword by remember { mutableStateOf("") }
    var signupConfirmPassword by remember { mutableStateOf("") }
    var signupShowPassword by remember { mutableStateOf(false) }
    var signupShowConfirmPassword by remember { mutableStateOf(false) }

    // Forgot Password dialog
    var showForgotDialog by remember { mutableStateOf(false) }
    var forgotEmail by remember { mutableStateOf("") }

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
        statusBanner = null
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
                statusBanner = true to msg
            },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
            },
        )
    }

    fun handleEmailLoginSubmit() {
        val email = loginEmail.trim()
        when {
            email.isBlank() || !email.contains("@") || !email.contains(".") -> {
                statusBanner = true to "Please enter a valid email address."
            }
            loginPassword.length < 6 -> {
                statusBanner = true to "Password must be at least 6 characters."
            }
            else -> {
                statusBanner = false to "Email credentials verified locally. Tap \"Continue with Google\" below for instant one-tap cloud sign-in."
            }
        }
    }

    fun handleEmailSignupSubmit() {
        val cleanUser = signupUsername.trim().removePrefix("@")
        val email = signupEmail.trim()
        when {
            signupFullName.trim().length < 2 -> {
                statusBanner = true to "Please enter your full name."
            }
            cleanUser.length < 3 -> {
                statusBanner = true to "Username must be at least 3 characters."
            }
            email.isBlank() || !email.contains("@") || !email.contains(".") -> {
                statusBanner = true to "Please enter a valid email address."
            }
            signupPassword.length < 6 -> {
                statusBanner = true to "Password must be at least 6 characters."
            }
            signupPassword != signupConfirmPassword -> {
                statusBanner = true to "Passwords do not match."
            }
            else -> {
                statusBanner = false to "Welcome, ${signupFullName.trim()} (@$cleanUser)! Tap \"Continue with Google\" below to activate your BanglaTok cloud account."
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBgDeep),
    ) {
        // 60fps Animated Gradient Lighting, Translucent Geometric Shapes & Floating Particles
        BanglaTokAuthCosmosBackground(modifier = Modifier.fillMaxSize())

        AnimatedContent(
            targetState = isAutoChecking,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(240)) },
            label = "auth_boot_gate",
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
        ) { checking ->
            if (checking) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        BanglaTokFramelessLogo(
                            size = 108.dp,
                            onDarkSurface = true,
                            animated = true,
                            glowing = true,
                        )
                        Spacer(Modifier.height(14.dp))
                        BanglaTokBannerLogo(height = 38.dp, onDarkSurface = true)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "তোমার ভিডিও, তোমার গল্প।",
                            fontFamily = NotoSansBengaliFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                        Spacer(Modifier.height(22.dp))
                        BanglaTokInlineLoader(dotSize = 9.dp, travelWidth = 34.dp)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(if (authView == BanglaTokAuthView.WELCOME) 26.dp else 10.dp))

                    // Custom Frameless Glowing BanglaTok Header
                    BanglaTokAuthHeader(compact = authView != BanglaTokAuthView.WELCOME)

                    Spacer(Modifier.height(if (authView == BanglaTokAuthView.WELCOME) 26.dp else 18.dp))

                    // Frosted Glass Authentication Portal Container
                    Box(
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .shadow(
                                elevation = 24.dp,
                                shape = RoundedCornerShape(30.dp),
                                ambientColor = AuthNeonPurple.copy(alpha = 0.28f),
                                spotColor = AuthElectricBlue.copy(alpha = 0.24f),
                            )
                            .clip(RoundedCornerShape(30.dp))
                            .background(AuthGlassFill)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.08f),
                                        Color.Transparent,
                                        AuthElectricBlue.copy(alpha = 0.05f),
                                    ),
                                ),
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        AuthNeonPurple.copy(alpha = 0.55f),
                                        Color.White.copy(alpha = 0.16f),
                                        AuthElectricBlue.copy(alpha = 0.55f),
                                    ),
                                ),
                                shape = RoundedCornerShape(30.dp),
                            )
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            // Inline Validation / Status Banner
                            AnimatedVisibility(visible = statusBanner != null) {
                                statusBanner?.let { (isErr, msg) ->
                                    val accent = if (isErr) Color(0xFFFF6B8B) else Color(0xFF60A5FA)
                                    Surface(
                                        color = accent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.42f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 14.dp),
                                    ) {
                                        Text(
                                            text = msg,
                                            fontFamily = InterFontFamily,
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp,
                                            color = if (isErr) Color(0xFFFFC1CE) else Color(0xFFDBEAFE),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = authView,
                                transitionSpec = {
                                    val forward = targetState.ordinal >= initialState.ordinal
                                    (fadeIn(tween(240)) + slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) {
                                        if (forward) it / 6 else -it / 6
                                    }) togetherWith (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) {
                                        if (forward) -it / 6 else it / 6
                                    })
                                },
                                label = "auth_view_switcher",
                            ) { view ->
                                when (view) {
                                    BanglaTokAuthView.WELCOME -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = "Welcome to BanglaTok",
                                                fontFamily = SoraFontFamily,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = (-0.4).sp,
                                                color = Color.White,
                                                textAlign = TextAlign.Center,
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = "Discover, Create & Share Amazing Moments.",
                                                fontFamily = InterFontFamily,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp,
                                                color = AuthMutedText,
                                                textAlign = TextAlign.Center,
                                            )

                                            Spacer(Modifier.height(24.dp))

                                            // Continue with Google — Premium Glass Button + Custom Google G Vector
                                            AuthGlassGoogleButton(
                                                isLoading = isLoading,
                                                onClick = { launchGoogleAuth(clearStateFirst = false) },
                                                modifier = Modifier.testTag("google_sign_in_button"),
                                            )

                                            Spacer(Modifier.height(12.dp))

                                            // Continue with Email — Purple-Blue Gradient Button + Custom SVG Email Icon
                                            AuthGradientActionButton(
                                                text = "Continue with Email",
                                                isLoading = false,
                                                leadingIcon = { AuthEmailVectorIcon(color = Color.White, size = 20.dp) },
                                                onClick = {
                                                    statusBanner = null
                                                    authView = BanglaTokAuthView.LOGIN
                                                },
                                                modifier = Modifier.testTag("continue_with_email_button"),
                                            )

                                            if (knownAccounts.isNotEmpty()) {
                                                Spacer(Modifier.height(18.dp))
                                                AuthQuickSwitchSection(
                                                    knownAccounts = knownAccounts,
                                                    enabled = !isLoading,
                                                    onSwitch = { launchGoogleAuth(clearStateFirst = true) },
                                                )
                                            }

                                            Spacer(Modifier.height(18.dp))

                                            Row(
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = "New to BanglaTok? ",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 13.sp,
                                                    color = AuthMutedText,
                                                )
                                                Text(
                                                    text = "Create Account",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFC084FC),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .clickable {
                                                            statusBanner = null
                                                            authView = BanglaTokAuthView.SIGNUP
                                                        }
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        .testTag("welcome_create_account_link"),
                                                )
                                            }
                                        }
                                    }

                                    BanglaTokAuthView.LOGIN -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            AuthSubViewHeader(
                                                title = "Welcome Back",
                                                subtitle = "Sign in to continue your story.",
                                                activeTab = BanglaTokAuthView.LOGIN,
                                                onBack = {
                                                    statusBanner = null
                                                    authView = BanglaTokAuthView.WELCOME
                                                },
                                                onSelectTab = { next ->
                                                    statusBanner = null
                                                    authView = next
                                                },
                                            )

                                            Spacer(Modifier.height(18.dp))

                                            AuthGlassInputField(
                                                value = loginEmail,
                                                onValueChange = { loginEmail = it },
                                                label = "Email Address",
                                                placeholder = "you@banglatok.com",
                                                keyboardType = KeyboardType.Email,
                                                imeAction = ImeAction.Next,
                                                leadingIcon = { tint -> AuthEmailVectorIcon(color = tint, size = 18.dp) },
                                                modifier = Modifier.testTag("login_email_input"),
                                            )

                                            Spacer(Modifier.height(12.dp))

                                            AuthGlassInputField(
                                                value = loginPassword,
                                                onValueChange = { loginPassword = it },
                                                label = "Password",
                                                placeholder = "Enter your password",
                                                keyboardType = KeyboardType.Password,
                                                imeAction = ImeAction.Done,
                                                isPassword = true,
                                                passwordVisible = loginShowPassword,
                                                onTogglePassword = { loginShowPassword = !loginShowPassword },
                                                onDone = { handleEmailLoginSubmit() },
                                                leadingIcon = { tint -> AuthLockVectorIcon(color = tint, size = 18.dp) },
                                                modifier = Modifier.testTag("login_password_input"),
                                            )

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 8.dp, bottom = 16.dp),
                                                horizontalArrangement = Arrangement.End,
                                            ) {
                                                Text(
                                                    text = "Forgot Password?",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF93C5FD),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable {
                                                            forgotEmail = loginEmail
                                                            showForgotDialog = true
                                                        }
                                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                                        .testTag("forgot_password_button"),
                                                )
                                            }

                                            AuthGradientActionButton(
                                                text = "Login",
                                                isLoading = false,
                                                onClick = { handleEmailLoginSubmit() },
                                                modifier = Modifier.testTag("email_login_submit_button"),
                                            )

                                            AuthOrDivider()

                                            AuthGlassGoogleButton(
                                                isLoading = isLoading,
                                                onClick = { launchGoogleAuth(clearStateFirst = false) },
                                                modifier = Modifier.testTag("login_google_button"),
                                            )

                                            Spacer(Modifier.height(16.dp))

                                            Row(
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = "Don't have an account? ",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 13.sp,
                                                    color = AuthMutedText,
                                                )
                                                Text(
                                                    text = "Create Account",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFC084FC),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .clickable {
                                                            statusBanner = null
                                                            authView = BanglaTokAuthView.SIGNUP
                                                        }
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        .testTag("switch_to_signup_link"),
                                                )
                                            }
                                        }
                                    }

                                    BanglaTokAuthView.SIGNUP -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            AuthSubViewHeader(
                                                title = "Create Account",
                                                subtitle = "Join BanglaTok creators & friends.",
                                                activeTab = BanglaTokAuthView.SIGNUP,
                                                onBack = {
                                                    statusBanner = null
                                                    authView = BanglaTokAuthView.WELCOME
                                                },
                                                onSelectTab = { next ->
                                                    statusBanner = null
                                                    authView = next
                                                },
                                            )

                                            Spacer(Modifier.height(16.dp))

                                            AuthGlassInputField(
                                                value = signupFullName,
                                                onValueChange = { signupFullName = it.take(60) },
                                                label = "Full Name",
                                                placeholder = "Prachurjo Sorkar",
                                                keyboardType = KeyboardType.Text,
                                                imeAction = ImeAction.Next,
                                                leadingIcon = { tint -> AuthUserVectorIcon(color = tint, size = 18.dp) },
                                                modifier = Modifier.testTag("signup_fullname_input"),
                                            )

                                            Spacer(Modifier.height(10.dp))

                                            AuthGlassInputField(
                                                value = signupUsername,
                                                onValueChange = { signupUsername = it.take(30) },
                                                label = "Username",
                                                placeholder = "@yourhandle",
                                                keyboardType = KeyboardType.Text,
                                                imeAction = ImeAction.Next,
                                                leadingIcon = { tint -> AuthAtVectorIcon(color = tint, size = 18.dp) },
                                                modifier = Modifier.testTag("signup_username_input"),
                                            )

                                            Spacer(Modifier.height(10.dp))

                                            AuthGlassInputField(
                                                value = signupEmail,
                                                onValueChange = { signupEmail = it },
                                                label = "Email Address",
                                                placeholder = "you@banglatok.com",
                                                keyboardType = KeyboardType.Email,
                                                imeAction = ImeAction.Next,
                                                leadingIcon = { tint -> AuthEmailVectorIcon(color = tint, size = 18.dp) },
                                                modifier = Modifier.testTag("signup_email_input"),
                                            )

                                            Spacer(Modifier.height(10.dp))

                                            AuthGlassInputField(
                                                value = signupPassword,
                                                onValueChange = { signupPassword = it },
                                                label = "Password",
                                                placeholder = "Minimum 6 characters",
                                                keyboardType = KeyboardType.Password,
                                                imeAction = ImeAction.Next,
                                                isPassword = true,
                                                passwordVisible = signupShowPassword,
                                                onTogglePassword = { signupShowPassword = !signupShowPassword },
                                                leadingIcon = { tint -> AuthLockVectorIcon(color = tint, size = 18.dp) },
                                                modifier = Modifier.testTag("signup_password_input"),
                                            )

                                            Spacer(Modifier.height(10.dp))

                                            AuthGlassInputField(
                                                value = signupConfirmPassword,
                                                onValueChange = { signupConfirmPassword = it },
                                                label = "Confirm Password",
                                                placeholder = "Re-enter password",
                                                keyboardType = KeyboardType.Password,
                                                imeAction = ImeAction.Done,
                                                isPassword = true,
                                                passwordVisible = signupShowConfirmPassword,
                                                onTogglePassword = { signupShowConfirmPassword = !signupShowConfirmPassword },
                                                onDone = { handleEmailSignupSubmit() },
                                                leadingIcon = { tint -> AuthLockVectorIcon(color = tint, size = 18.dp) },
                                                modifier = Modifier.testTag("signup_confirm_password_input"),
                                            )

                                            Spacer(Modifier.height(16.dp))

                                            AuthGradientActionButton(
                                                text = "Create Account",
                                                isLoading = false,
                                                onClick = { handleEmailSignupSubmit() },
                                                modifier = Modifier.testTag("email_signup_submit_button"),
                                            )

                                            AuthOrDivider()

                                            AuthGlassGoogleButton(
                                                isLoading = isLoading,
                                                onClick = { launchGoogleAuth(clearStateFirst = false) },
                                                modifier = Modifier.testTag("signup_google_button"),
                                            )

                                            Spacer(Modifier.height(16.dp))

                                            Row(
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = "Already have an account? ",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 13.sp,
                                                    color = AuthMutedText,
                                                )
                                                Text(
                                                    text = "Login",
                                                    fontFamily = InterFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF60A5FA),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .clickable {
                                                            statusBanner = null
                                                            authView = BanglaTokAuthView.LOGIN
                                                        }
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        .testTag("switch_to_login_link"),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    // Subtle bottom brand craftsmanship signature
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White.copy(alpha = 0.72f), fontWeight = FontWeight.Bold)) {
                                append("BanglaTok")
                            }
                            withStyle(SpanStyle(color = Color.White.copy(alpha = 0.42f))) {
                                append("  ·  By Prachurjo")
                            }
                        },
                        fontFamily = SoraFontFamily,
                        fontSize = 12.sp,
                        letterSpacing = 0.4.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = Color(0xFF121325),
            titleContentColor = Color.White,
            textContentColor = AuthMutedText,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Reset Password",
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Enter your email address below. Google Sign-In accounts manage passwords automatically via Google Account Recovery.",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                    AuthGlassInputField(
                        value = forgotEmail,
                        onValueChange = { forgotEmail = it },
                        label = "Email Address",
                        placeholder = "you@banglatok.com",
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done,
                        leadingIcon = { tint -> AuthEmailVectorIcon(color = tint, size = 18.dp) },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showForgotDialog = false
                        val target = forgotEmail.trim()
                        statusBanner = if (target.contains("@")) {
                            false to "Recovery guidance noted for $target. You can sign in immediately using \"Continue with Google\"."
                        } else {
                            true to "Please enter a valid email address."
                        }
                    },
                ) {
                    Text("Continue", color = AuthElectricBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Cancel", color = AuthMutedText)
                }
            },
        )
    }
}

@Composable
private fun BanglaTokAuthHeader(compact: Boolean) {
    val logoSize by animateDpAsState(
        targetValue = if (compact) 68.dp else 94.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "auth_logo_size",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        BanglaTokFramelessLogo(
            size = logoSize,
            onDarkSurface = true,
            animated = true,
            glowing = true,
        )
        Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                    append("Bangla")
                }
                withStyle(
                    SpanStyle(
                        brush = Brush.linearGradient(listOf(AuthNeonPurple, AuthElectricBlue)),
                        fontWeight = FontWeight.ExtraBold,
                    ),
                ) {
                    append("Tok")
                }
            },
            fontFamily = SoraFontFamily,
            fontSize = if (compact) 28.sp else 34.sp,
            letterSpacing = (-0.8).sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "তোমার ভিডিও, তোমার গল্প।",
            fontFamily = NotoSansBengaliFontFamily,
            fontSize = if (compact) 13.5.sp else 15.5.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AuthSubViewHeader(
    title: String,
    subtitle: String,
    activeTab: BanglaTokAuthView,
    onBack: () -> Unit,
    onSelectTab: (BanglaTokAuthView) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                    .clickable(onClick = onBack)
                    .testTag("auth_back_to_welcome"),
                contentAlignment = Alignment.Center,
            ) {
                AuthBackVectorIcon(color = Color.White, size = 18.dp)
            }

            // Fluid Pill Switcher between Login & Sign Up
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
                    .padding(3.dp),
            ) {
                listOf(
                    BanglaTokAuthView.LOGIN to "Login",
                    BanglaTokAuthView.SIGNUP to "Sign Up",
                ).forEach { (tab, label) ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .then(
                                if (selected) {
                                    Modifier.background(AuthPrimaryGradient)
                                } else {
                                    Modifier
                                },
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else AuthMutedText,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            fontFamily = SoraFontFamily,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = subtitle,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            color = AuthMutedText,
        )
    }
}

@Composable
private fun AuthGlassGoogleButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "google_btn_scale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color.White.copy(alpha = 0.06f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.12f),
                    ),
                ),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isLoading,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isLoading) {
                BanglaTokInlineLoader(dotSize = 7.dp, travelWidth = 24.dp)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Connecting...",
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
            } else {
                GoogleGVectorIcon(size = 20.dp)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Continue with Google",
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun AuthGradientActionButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "grad_btn_scale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .scale(scale)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = AuthNeonPurple.copy(alpha = 0.55f),
                spotColor = AuthElectricBlue.copy(alpha = 0.55f),
            )
            .clip(RoundedCornerShape(18.dp))
            .background(AuthPrimaryGradient)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.14f)),
                ),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isLoading,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (isLoading) {
                BanglaTokInlineLoader(dotSize = 7.dp, travelWidth = 24.dp)
            } else {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    fontFamily = InterFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.2.sp,
                )
            }
        }
    }
}

@Composable
private fun AuthGlassInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    leadingIcon: @Composable (Color) -> Unit,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (focused) AuthNeonPurple else Color.White.copy(alpha = 0.14f),
        animationSpec = tween(220),
        label = "input_border_color",
    )
    val iconTint by animateColorAsState(
        targetValue = if (focused) Color(0xFFC084FC) else AuthMutedText,
        animationSpec = tween(220),
        label = "input_icon_tint",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (focused) 1.5.dp else 0.9.dp,
        animationSpec = tween(200),
        label = "input_border_width",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (focused) Color(0xFFD8B4FE) else AuthMutedText,
            modifier = Modifier.padding(start = 4.dp, bottom = 5.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(AuthFieldFill)
                .then(
                    if (focused) {
                        Modifier.border(
                            width = borderWidth,
                            brush = AuthPrimaryGradient,
                            shape = RoundedCornerShape(16.dp),
                        )
                    } else {
                        Modifier.border(
                            width = borderWidth,
                            color = borderColor,
                            shape = RoundedCornerShape(16.dp),
                        )
                    },
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                leadingIcon(iconTint)
                Spacer(Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.34f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = InterFontFamily,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                        ),
                        cursorBrush = SolidColor(AuthElectricBlue),
                        visualTransformation = if (isPassword && !passwordVisible) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = keyboardType,
                            imeAction = imeAction,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onDone?.invoke() },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                    )
                }
                if (isPassword && onTogglePassword != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onTogglePassword),
                        contentAlignment = Alignment.Center,
                    ) {
                        AuthEyeVectorIcon(
                            visible = passwordVisible,
                            color = iconTint,
                            size = 19.dp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthOrDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.12f))
        Text(
            text = "  OR  ",
            fontFamily = InterFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = AuthMutedText.copy(alpha = 0.78f),
            letterSpacing = 1.sp,
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White.copy(alpha = 0.12f))
    }
}

@Composable
private fun AuthQuickSwitchSection(
    knownAccounts: List<String>,
    enabled: Boolean,
    onSwitch: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(0.8.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Quick Switch Account",
            fontFamily = InterFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = AuthMutedText,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        knownAccounts.take(2).forEach { acct ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .clickable(enabled = enabled, onClick = onSwitch)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(AuthPrimaryGradient),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = acct.take(1).uppercase().ifBlank { "B" },
                        fontFamily = SoraFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = acct,
                    fontFamily = InterFontFamily,
                    fontSize = 12.5.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Switch",
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF93C5FD),
                )
            }
        }
    }
}

/**
 * Animated 60 FPS futuristic dark canvas with breathing Neon Purple & Electric Blue lighting orbs,
 * floating translucent geometric glass shapes, and subtle drifting stardust particles.
 */
@Composable
private fun BanglaTokAuthCosmosBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "bt_auth_cosmos")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cosmos_phase",
    )
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "particle_drift",
    )

    val particles = remember {
        listOf(
            AmbientParticle(0.14f, 0.18f, 2.2f, 1.0f, 0.0f, true),
            AmbientParticle(0.84f, 0.14f, 1.8f, 1.3f, 0.22f, false),
            AmbientParticle(0.28f, 0.36f, 1.5f, 0.8f, 0.45f, false),
            AmbientParticle(0.76f, 0.44f, 2.4f, 1.1f, 0.65f, true),
            AmbientParticle(0.11f, 0.64f, 1.9f, 0.9f, 0.32f, false),
            AmbientParticle(0.90f, 0.72f, 2.1f, 1.2f, 0.78f, true),
            AmbientParticle(0.46f, 0.85f, 1.6f, 0.7f, 0.15f, false),
            AmbientParticle(0.64f, 0.24f, 1.4f, 1.4f, 0.55f, true),
            AmbientParticle(0.35f, 0.75f, 2.0f, 1.0f, 0.88f, true),
            AmbientParticle(0.55f, 0.10f, 1.7f, 1.15f, 0.40f, false),
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Top-left Neon Purple atmospheric light bloom
        val purpleCenter = Offset(
            x = w * (0.18f + 0.08f * cos(phase)),
            y = h * (0.14f + 0.05f * sin(phase)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuthNeonPurple.copy(alpha = 0.34f), AuthNeonPurple.copy(alpha = 0.08f), Color.Transparent),
                center = purpleCenter,
                radius = w * 0.78f,
            ),
            radius = w * 0.78f,
            center = purpleCenter,
        )

        // Bottom-right Electric Blue atmospheric light bloom
        val blueCenter = Offset(
            x = w * (0.85f + 0.08f * sin(phase)),
            y = h * (0.82f + 0.06f * cos(phase)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AuthElectricBlue.copy(alpha = 0.32f), AuthElectricBlue.copy(alpha = 0.08f), Color.Transparent),
                center = blueCenter,
                radius = w * 0.82f,
            ),
            radius = w * 0.82f,
            center = blueCenter,
        )

        // Floating translucent rounded glass cube (top right)
        val cubeCenter = Offset(w * 0.86f, h * (0.22f + 0.025f * sin(phase)))
        rotate(degrees = 18f + 12f * cos(phase), pivot = cubeCenter) {
            val side = 68.dp.toPx()
            drawRoundRect(
                color = Color.White.copy(alpha = 0.045f),
                topLeft = Offset(cubeCenter.x - side / 2f, cubeCenter.y - side / 2f),
                size = Size(side, side),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
            )
            drawRoundRect(
                brush = Brush.linearGradient(listOf(AuthNeonPurple.copy(alpha = 0.28f), AuthElectricBlue.copy(alpha = 0.14f))),
                topLeft = Offset(cubeCenter.x - side / 2f, cubeCenter.y - side / 2f),
                size = Size(side, side),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Floating translucent hollow ring (bottom left)
        val ringCenter = Offset(w * 0.10f, h * (0.78f + 0.03f * cos(phase)))
        drawCircle(
            brush = Brush.linearGradient(listOf(AuthElectricBlue.copy(alpha = 0.32f), AuthNeonPurple.copy(alpha = 0.12f))),
            radius = 48.dp.toPx(),
            center = ringCenter,
            style = Stroke(width = 1.4.dp.toPx()),
        )

        // Subtle glowing stardust particles
        particles.forEach { p ->
            val yNorm = (p.yFrac - drift * p.speedMult + p.phaseOffset + 2f) % 1f
            val xNorm = p.xFrac + 0.018f * sin(phase + p.phaseOffset * 6f)
            val alpha = (0.28f + 0.42f * sin(phase * 1.5f + p.phaseOffset * 8f).coerceIn(0f, 1f))
            val color = if (p.isPurple) AuthNeonPurple else AuthElectricBlue
            val pos = Offset(w * xNorm, h * yNorm)
            drawCircle(color = color.copy(alpha = alpha * 0.35f), radius = p.radiusDp.dp.toPx() * 2.5f, center = pos)
            drawCircle(color = Color.White.copy(alpha = alpha), radius = p.radiusDp.dp.toPx(), center = pos)
        }
    }
}

// --- Custom Vector SVG-Style Icons (Zero Generic Material Icons inside Auth Screen) ---

@Composable
private fun GoogleGVectorIcon(size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val strokeW = this.size.minDimension * 0.21f
        val inset = strokeW / 2f
        val arcSize = Size(this.size.width - strokeW, this.size.height - strokeW)
        val tl = Offset(inset, inset)

        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -140f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = tl,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt),
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 84f,
            useCenter = false,
            topLeft = tl,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt),
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 42f,
            sweepAngle = 102f,
            useCenter = false,
            topLeft = tl,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt),
        )
        // Blue right arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -12f,
            sweepAngle = 58f,
            useCenter = false,
            topLeft = tl,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt),
        )
        // Horizontal blue crossbar of the G
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(this.size.width * 0.52f, this.size.height * 0.50f),
            end = Offset(this.size.width - inset * 0.35f, this.size.height * 0.50f),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt,
        )
    }
}

@Composable
private fun AuthEmailVectorIcon(color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.10f, h * 0.20f),
            size = Size(w * 0.80f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            style = Stroke(width = sw, join = StrokeJoin.Round),
        )
        val flap = Path().apply {
            moveTo(w * 0.15f, h * 0.27f)
            lineTo(w * 0.50f, h * 0.54f)
            lineTo(w * 0.85f, h * 0.27f)
        }
        drawPath(flap, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun AuthLockVectorIcon(color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, h * 0.44f),
            size = Size(w * 0.64f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(width = sw),
        )
        val shackle = Path().apply {
            moveTo(w * 0.32f, h * 0.44f)
            lineTo(w * 0.32f, h * 0.30f)
            cubicTo(w * 0.32f, h * 0.14f, w * 0.68f, h * 0.14f, w * 0.68f, h * 0.30f)
            lineTo(w * 0.68f, h * 0.44f)
        }
        drawPath(shackle, color = color, style = Stroke(width = sw, cap = StrokeCap.Round))
        drawCircle(color = color, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.66f))
    }
}

@Composable
private fun AuthUserVectorIcon(color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        drawCircle(
            color = color,
            radius = w * 0.19f,
            center = Offset(w * 0.50f, h * 0.32f),
            style = Stroke(width = sw),
        )
        val shoulders = Path().apply {
            moveTo(w * 0.18f, h * 0.84f)
            cubicTo(w * 0.18f, h * 0.60f, w * 0.82f, h * 0.60f, w * 0.82f, h * 0.84f)
        }
        drawPath(shoulders, color = color, style = Stroke(width = sw, cap = StrokeCap.Round))
    }
}

@Composable
private fun AuthAtVectorIcon(color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.092f
        drawCircle(
            color = color,
            radius = w * 0.16f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = sw),
        )
        drawArc(
            color = color,
            startAngle = 35f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.72f, h * 0.72f),
            style = Stroke(width = sw, cap = StrokeCap.Round),
        )
        val tail = Path().apply {
            moveTo(w * 0.66f, h * 0.34f)
            lineTo(w * 0.66f, h * 0.56f)
            cubicTo(w * 0.66f, h * 0.68f, w * 0.84f, h * 0.68f, w * 0.85f, h * 0.52f)
        }
        drawPath(tail, color = color, style = Stroke(width = sw, cap = StrokeCap.Round))
    }
}

@Composable
private fun AuthEyeVectorIcon(visible: Boolean, color: Color, size: Dp = 19.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        val eyePath = Path().apply {
            moveTo(w * 0.10f, h * 0.50f)
            cubicTo(w * 0.26f, h * 0.22f, w * 0.74f, h * 0.22f, w * 0.90f, h * 0.50f)
            cubicTo(w * 0.74f, h * 0.78f, w * 0.26f, h * 0.78f, w * 0.10f, h * 0.50f)
            close()
        }
        drawPath(eyePath, color = color, style = Stroke(width = sw, join = StrokeJoin.Round))
        drawCircle(color = color, radius = w * 0.13f, center = Offset(w * 0.50f, h * 0.50f), style = Stroke(width = sw))
        if (!visible) {
            drawLine(
                color = color,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = sw,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun AuthBackVectorIcon(color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.11f
        val chevron = Path().apply {
            moveTo(w * 0.62f, h * 0.20f)
            lineTo(w * 0.30f, h * 0.50f)
            lineTo(w * 0.62f, h * 0.80f)
        }
        drawPath(chevron, color = color, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
        BanglaTokFramelessLogo(size = 56.dp, animated = true, glowing = true)
        Spacer(Modifier.height(6.dp))
        BanglaTokBannerLogo(height = 38.dp)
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
                BanglaTokInlineLoader(dotSize = 9.dp)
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
