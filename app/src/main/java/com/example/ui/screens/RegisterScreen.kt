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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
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
fun RegisterScreen(
    uiState: AuthUiState,
    isUpgradingGuest: Boolean = false,
    onBack: () -> Unit,
    onRegister: (name: String, email: String, password: String, departmentNote: String) -> Unit,
    onNavigateToSignIn: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onClearError: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var departmentNote by remember { mutableStateOf("") }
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
                        .testTag("register_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = EquipColors.TextInk
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (isUpgradingGuest) "ربط حساب الضيف • Link Account" else "إنشاء حساب جديد",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EquipColors.TextInk,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isUpgradingGuest) {
                        "احتفظ بكافة بياناتك المحلية واربطها بحساب خاص بك"
                    } else {
                        "Create an offline-ready technician profile"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = EquipColors.TextMuted
                )

                Spacer(modifier = Modifier.height(20.dp))

                GlassmorphicCard(
                    cornerRadius = dimensionResource(R.dimen.card_radius_large),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(cardPad),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        EquipRoundedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                if (uiState.errorMessage != null) onClearError()
                            },
                            label = "الاسم الكامل • Full Name",
                            placeholder = "Charfeddine Ka",
                            leadingIcon = Icons.Rounded.Person,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.testTag("register_name_input")
                        )

                        EquipRoundedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                if (uiState.errorMessage != null) onClearError()
                            },
                            label = "البريد الإلكتروني • Email",
                            placeholder = "tech@company.com",
                            leadingIcon = Icons.Rounded.Email,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.testTag("register_email_input")
                        )

                        EquipRoundedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                if (uiState.errorMessage != null) onClearError()
                            },
                            label = "كلمة المرور • Password (6+ chars)",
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
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.testTag("register_password_input")
                        )

                        EquipRoundedTextField(
                            value = departmentNote,
                            onValueChange = { departmentNote = it },
                            label = "القسم أو الدور الوظيفي (اختياري) • Role / Dept",
                            placeholder = "IT Support / Maintenance",
                            leadingIcon = Icons.Rounded.Badge,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            modifier = Modifier.testTag("register_role_input")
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
                            text = if (uiState.isSubmitting) "جاري الإنشاء..." else "إنشاء الحساب • Create Account",
                            enabled = !uiState.isSubmitting,
                            icon = Icons.Rounded.PersonAdd,
                            onClick = { onRegister(name, email, password, departmentNote) },
                            modifier = Modifier.testTag("register_submit_button")
                        )
                    }
                }

                if (!isUpgradingGuest) {
                    Spacer(modifier = Modifier.height(16.dp))
                    EquipSecondaryPillButton(
                        text = "دخول كضيف • Continue as Guest",
                        icon = Icons.Rounded.PersonOutline,
                        onClick = onContinueAsGuest,
                        modifier = Modifier.testTag("register_guest_button")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "لديك حساب بالفعل؟",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EquipColors.TextMuted
                        )
                        TextButton(onClick = onNavigateToSignIn) {
                            Text(
                                text = "تسجيل الدخول • Sign In",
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
}
