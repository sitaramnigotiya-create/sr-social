package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AuthErrorText
import com.example.ui.theme.BrandAccentGradient
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SrCoral
import com.example.ui.theme.SrRose
import com.example.ui.theme.SrViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onLogin: (email: String, password: String) -> Unit,
    onSignUp: (fullName: String, username: String, email: String, password: String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isSignUpMode by rememberSaveable { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("auth_screen"),
    ) {
        // Subtle ambient brand glow matching SR Social obsidian aesthetic
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            SrRose.copy(alpha = 0.16f),
                            SrViolet.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        radius = 900f,
                    )
                ),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            // Brand Emblem & Wordmark
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.5.dp, BrandAccentGradient, RoundedCornerShape(22.dp))
                    .background(ObsidianSurface),
            ) {
                Image(
                    painter = painterResource(R.drawable.img_launcher_sr),
                    contentDescription = "SR Social logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SR",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        brush = BrandAccentGradient,
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Social",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = TextPrimary,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isSignUpMode) {
                    "Create your creator account"
                } else {
                    "Sign in to see photos, reels & stories"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(28.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ObsidianSurface.copy(alpha = 0.94f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianOutline, RoundedCornerShape(24.dp)),
            ) {
                AnimatedContent(
                    targetState = isSignUpMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "auth_mode_transition",
                ) { signUp ->
                    if (signUp) {
                        SignUpForm(
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onSubmit = onSignUp,
                            onFieldEdited = onClearError,
                        )
                    } else {
                        LoginForm(
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onSubmit = onLogin,
                            onFieldEdited = onClearError,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Mode switcher footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isLoading) {
                        onClearError()
                        isSignUpMode = !isSignUpMode
                    }
                    .padding(vertical = 12.dp)
                    .testTag("auth_mode_switch_button"),
            ) {
                Text(
                    text = if (isSignUpMode) "Already have an account? " else "Don't have an account? ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Text(
                    text = if (isSignUpMode) "Log In" else "Sign Up",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = SrCoral,
                )
            }
        }
    }
}

@Composable
private fun LoginForm(
    isLoading: Boolean,
    errorMessage: String?,
    onSubmit: (email: String, password: String) -> Unit,
    onFieldEdited: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("login_form"),
    ) {
        Text(
            text = "Welcome back",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                onFieldEdited()
            },
            label = { Text("Email") },
            placeholder = { Text("you@example.com", color = TextMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    tint = TextMuted,
                )
            },
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = srFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_email_field"),
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                onFieldEdited()
            },
            label = { Text("Password") },
            placeholder = { Text("Enter your password", color = TextMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = TextMuted,
                )
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = TextSecondary,
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmit(email, password)
                }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = srFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_field"),
        )

        if (!errorMessage.isNullOrBlank()) {
            AuthErrorBanner(message = errorMessage)
        }

        Spacer(modifier = Modifier.height(2.dp))

        AuthGradientButton(
            text = "Log In",
            isLoading = isLoading,
            onClick = {
                focusManager.clearFocus()
                onSubmit(email, password)
            },
            testTag = "login_submit_button",
        )
    }
}

@Composable
private fun SignUpForm(
    isLoading: Boolean,
    errorMessage: String?,
    onSubmit: (fullName: String, username: String, email: String, password: String) -> Unit,
    onFieldEdited: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var fullName by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("signup_form"),
    ) {
        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                onFieldEdited()
            },
            label = { Text("Full Name") },
            placeholder = { Text("Your full name", color = TextMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = TextMuted,
                )
            },
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = srFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_fullname_field"),
        )

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it.removePrefix("@")
                onFieldEdited()
            },
            label = { Text("Username") },
            placeholder = { Text("sr.creator", color = TextMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.AlternateEmail,
                    contentDescription = null,
                    tint = TextMuted,
                )
            },
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = srFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_username_field"),
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                onFieldEdited()
            },
            label = { Text("Email") },
            placeholder = { Text("you@example.com", color = TextMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    tint = TextMuted,
                )
            },
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = srFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_email_field"),
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                onFieldEdited()
            },
            label = { Text("Password") },
            placeholder = { Text("At least 6 characters", color = TextMuted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = TextMuted,
                )
            },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = TextSecondary,
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            enabled = !isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmit(fullName, username, email, password)
                }
            ),
            shape = RoundedCornerShape(14.dp),
            colors = srFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("signup_password_field"),
        )

        if (!errorMessage.isNullOrBlank()) {
            AuthErrorBanner(message = errorMessage)
        }

        Spacer(modifier = Modifier.height(2.dp))

        AuthGradientButton(
            text = "Create Account",
            isLoading = isLoading,
            onClick = {
                focusManager.clearFocus()
                onSubmit(fullName, username, email, password)
            },
            testTag = "signup_submit_button",
        )
    }
}

@Composable
private fun AuthErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SrRose.copy(alpha = 0.14f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SrRose.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .testTag("auth_error_banner"),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = AuthErrorText,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun AuthGradientButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isLoading) {
                    Brush.linearGradient(
                        listOf(SrRose.copy(alpha = 0.55f), SrCoral.copy(alpha = 0.55f))
                    )
                } else {
                    BrandAccentGradient
                }
            )
            .clickable(enabled = !isLoading, onClick = onClick)
            .testTag(testTag),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp),
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
            )
        }
    }
}
