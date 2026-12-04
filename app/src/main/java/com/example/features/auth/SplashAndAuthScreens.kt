package com.example.features.auth

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GarageCard
import com.example.ui.components.GarageLogoMark
import com.example.ui.components.PillStyle
import com.example.ui.components.StatusPill
import com.example.ui.theme.GarageBackground
import com.example.ui.theme.GarageBorder
import com.example.ui.theme.GarageElectricBlue
import com.example.ui.theme.GarageError
import com.example.ui.theme.GarageIndigo
import com.example.ui.theme.GarageMonoNumericStyle
import com.example.ui.theme.GarageNavy
import com.example.ui.theme.GarageRedBorder
import com.example.ui.theme.GarageSoftBlue
import com.example.ui.theme.GarageSoftOrange
import com.example.ui.theme.GarageSoftRed
import com.example.ui.theme.GarageSunsetOrange
import com.example.ui.theme.GarageSurface
import com.example.ui.theme.GarageSurfaceLow
import com.example.ui.theme.GarageTextPrimary
import com.example.ui.theme.GarageTextSecondary

@Composable
fun GarageSplashScreen(
    businessName: String,
    address: String
) {
    var targetProgress by remember { mutableFloatStateOf(0.18f) }
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 950),
        label = "splash_progress"
    )
    LaunchedEffect(Unit) {
        targetProgress = 0.88f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GarageSoftBlue, GarageSurface, GarageSoftOrange.copy(alpha = 0.55f))
                )
            )
            .drawBehind {
                if (size.width > 0f && size.height > 0f) {
                    val r1 = (size.width * 0.55f).coerceAtLeast(1f)
                    val r2 = (size.width * 0.50f).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GarageElectricBlue.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.18f),
                            radius = r1
                        ),
                        radius = r1,
                        center = Offset(size.width * 0.85f, size.height * 0.18f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GarageSunsetOrange.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(size.width * 0.15f, size.height * 0.80f),
                            radius = r2
                        ),
                        radius = r2,
                        center = Offset(size.width * 0.15f, size.height * 0.80f)
                    )
                }
            }
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("splash_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = GarageSurface,
                border = BorderStroke(1.dp, GarageBorder)
            ) {
                Text(
                    text = "v2.4",
                    style = GarageMonoNumericStyle.copy(fontSize = 12.sp),
                    color = GarageNavy,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            StatusPill(
                text = "Offline Ready",
                style = PillStyle.SUCCESS,
                showDot = true
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GarageLogoMark(size = 90.dp, showStatusDot = true)
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "GarageOS",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                ),
                color = GarageNavy
            )
            Spacer(modifier = Modifier.height(6.dp))
            StatusPill(text = businessName, style = PillStyle.INFO)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Motorcycle & Scooter Workshop\nManagement",
                style = MaterialTheme.typography.bodyMedium,
                color = GarageTextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(26.dp))
            Box(
                modifier = Modifier
                    .width(176.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(GarageSurfaceLow)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(GarageElectricBlue, GarageSunsetOrange))
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val footerSubtitle = if (address.isNotBlank()) {
                "$address · Two-Wheeler Service"
            } else {
                "Two-Wheeler Service & Billing"
            }
            Text(
                text = footerSubtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = GarageNavy
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Authorized Workshop Suite",
                style = MaterialTheme.typography.labelSmall,
                color = GarageTextSecondary
            )
        }
    }
}

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val isLockedOut = uiState.lockoutSecondsRemaining > 0
    val inputsEnabled = !uiState.isAuthenticating && !isLockedOut

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GarageSoftBlue.copy(alpha = 0.75f), GarageBackground, GarageSurface)
                )
            )
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .testTag("login_screen"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GarageLogoMark(size = 68.dp, showStatusDot = true)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "GarageOS",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = GarageNavy
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = uiState.settings.businessName,
                style = MaterialTheme.typography.bodyMedium,
                color = GarageTextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            StatusPill(
                text = "Authorized Gmail Access Only",
                style = PillStyle.VIOLET,
                showDot = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            GarageCard(
                accentStripeColor = GarageElectricBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Workshop Sign In",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GarageNavy
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sign in with the authorized workshop Gmail and password.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GarageTextSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Gmail Address",
                    style = MaterialTheme.typography.labelLarge,
                    color = GarageTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = uiState.emailInput,
                    onValueChange = onEmailChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                    enabled = inputsEnabled,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Enter authorized Gmail",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GarageTextSecondary.copy(alpha = 0.7f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = "Gmail address",
                            tint = GarageElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    isError = uiState.authError != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GarageSurface,
                        unfocusedContainerColor = GarageSurface,
                        focusedBorderColor = GarageElectricBlue,
                        unfocusedBorderColor = GarageBorder,
                        errorBorderColor = GarageError,
                        focusedTextColor = GarageTextPrimary,
                        unfocusedTextColor = GarageTextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Password",
                    style = MaterialTheme.typography.labelLarge,
                    color = GarageTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = uiState.passwordInput,
                    onValueChange = onPasswordChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                    enabled = inputsEnabled,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Enter workshop password",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GarageTextSecondary.copy(alpha = 0.7f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Password",
                            tint = GarageElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.testTag("toggle_password_visibility")
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = GarageTextSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onSubmit()
                        }
                    ),
                    isError = uiState.authError != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GarageSurface,
                        unfocusedContainerColor = GarageSurface,
                        focusedBorderColor = GarageElectricBlue,
                        unfocusedBorderColor = GarageBorder,
                        errorBorderColor = GarageError,
                        focusedTextColor = GarageTextPrimary,
                        unfocusedTextColor = GarageTextPrimary
                    )
                )

                if (uiState.authError != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GarageSoftRed,
                        border = BorderStroke(1.dp, GarageRedBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = "Authentication error",
                                tint = GarageError,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = uiState.authError,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = GarageError
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                val buttonBrush = if (inputsEnabled) {
                    Brush.horizontalGradient(listOf(GarageIndigo, GarageElectricBlue))
                } else {
                    Brush.horizontalGradient(
                        listOf(GarageTextSecondary.copy(alpha = 0.45f), GarageTextSecondary.copy(alpha = 0.45f))
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(buttonBrush)
                        .clickable(enabled = inputsEnabled) {
                            focusManager.clearFocus()
                            onSubmit()
                        }
                        .testTag("login_submit_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.isAuthenticating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isLockedOut) "Locked (${uiState.lockoutSecondsRemaining}s)" else "Sign In",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = GarageTextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Protected local database · Authorized owner only",
                    style = MaterialTheme.typography.labelSmall,
                    color = GarageTextSecondary
                )
            }
        }
    }
}
