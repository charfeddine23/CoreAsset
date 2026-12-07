package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.EquipPrimaryPillButton
import com.example.ui.components.EquipRoundedTextField
import com.example.ui.components.EquipSecondaryPillButton
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.EquipColors
import com.example.ui.viewmodel.AuthUiState

@Composable
fun SignInScreen(
    uiState: AuthUiState,
    onBack: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onClearError: () -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val horizontalPad = dimensionResource(R.dimen.screen_horizontal_padding)
    val verticalPad = dimensionResource(R.dimen.screen_vertical_padding)
    val maxFormWidth = dimensionResource(R.dimen.max_form_width)
    val cardPad = dimensionResource(R.dimen.card_padding_large)

    AuroraBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = maxFormWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPad, vertical = verticalPad)
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = EquipColors.GlassSurface,
                    border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("signin_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = EquipColors.TextInk
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "مرحباً بعودتك",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EquipColors.TextInk,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sign in to your local CoreAsset profile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EquipColors.TextMuted
                )

                Spacer(modifier = Modifier.height(24.dp))

                GlassmorphicCard(
                    cornerRadius = dimensionResource(R.dimen.card_radius_large),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(cardPad),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        EquipRoundedTextField(
                            value = identifier,
                            onValueChange = {
                                identifier = it
                                if (uiState.errorMessage != null) onClearError()
                            },
                            label = "البريد الإلكتروني أو اسم المستخدم • Email / Username",
                            placeholder = "name@company.com",
                            leadingIcon = Icons.Rounded.Email,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.testTag("signin_identifier_input")
                        )

                        EquipRoundedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                if (uiState.errorMessage != null) onClearError()
                            },
                            label = "كلمة المرور • Password",
                            placeholder = "••••••••",
                            leadingIcon = Icons.Rounded.Lock,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password",
                                        tint = EquipColors.TextMuted
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.testTag("signin_password_input")
                        )

                        if (!uiState.errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = EquipColors.BrokenBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EquipColors.BrokenFg,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        EquipPrimaryPillButton(
                            text = if (uiState.isSubmitting) "جاري الدخول..." else "تسجيل الدخول • Sign In",
                            enabled = !uiState.isSubmitting,
                            icon = Icons.AutoMirrored.Rounded.Login,
                            onClick = { onSignIn(identifier, password) },
                            modifier = Modifier.testTag("signin_submit_button")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                EquipSecondaryPillButton(
                    text = "دخول كضيف • Continue as Guest",
                    icon = Icons.Rounded.PersonOutline,
                    onClick = onContinueAsGuest,
                    modifier = Modifier.testTag("signin_guest_button")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ليس لديك حساب؟",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EquipColors.TextMuted
                    )
                    TextButton(
                        onClick = onNavigateToRegister,
                        modifier = Modifier.testTag("signin_to_register_link")
                    ) {
                        Text(
                            text = "إنشاء حساب • Register",
                            style = MaterialTheme.typography.labelLarge,
                            color = EquipColors.VioletPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
