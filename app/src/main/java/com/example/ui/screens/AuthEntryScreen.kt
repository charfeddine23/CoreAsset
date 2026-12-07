package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.EquipPrimaryPillButton
import com.example.ui.components.EquipSecondaryPillButton
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.AdaptiveWidthClass
import com.example.ui.theme.EquipColors

@Composable
fun AuthEntryScreen(
    onNavigateToSignIn: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val horizontalPad = dimensionResource(R.dimen.screen_horizontal_padding)
    val verticalPad = dimensionResource(R.dimen.screen_vertical_padding)
    val heroHeight = dimensionResource(R.dimen.hero_image_height)
    val cardRadius = dimensionResource(R.dimen.card_radius_large)
    val buttonHeight = dimensionResource(R.dimen.button_height)

    AuroraBackdrop {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            val widthClass = AdaptiveWidthClass.fromWidth(maxWidth)
            val isWide = widthClass != AdaptiveWidthClass.COMPACT

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp)
                        .padding(horizontal = horizontalPad, vertical = verticalPad),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        OfflineBadge()
                        Spacer(modifier = Modifier.height(16.dp))
                        GlassmorphicCard(
                            cornerRadius = cardRadius,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_auth_hero),
                                contentDescription = "IT Equipment Inventory",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(heroHeight)
                                    .clip(RoundedCornerShape(cardRadius))
                            )
                        }
                    }

                    GlassmorphicCard(
                        cornerRadius = cardRadius,
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_large))
                        ) {
                            AuthEntryActionsBlock(
                                buttonHeight = buttonHeight,
                                onNavigateToSignIn = onNavigateToSignIn,
                                onNavigateToRegister = onNavigateToRegister,
                                onContinueAsGuest = onContinueAsGuest
                            )
                        }
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = dimensionResource(R.dimen.max_form_width))
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = horizontalPad, vertical = verticalPad)
                ) {
                    OfflineBadge()
                    Spacer(modifier = Modifier.height(16.dp))
                    GlassmorphicCard(
                        cornerRadius = cardRadius,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_auth_hero),
                            contentDescription = "IT Equipment Inventory",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(heroHeight)
                                .clip(RoundedCornerShape(cardRadius))
                        )
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                    AuthEntryActionsBlock(
                        buttonHeight = buttonHeight,
                        onNavigateToSignIn = onNavigateToSignIn,
                        onNavigateToRegister = onNavigateToRegister,
                        onContinueAsGuest = onContinueAsGuest
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineBadge() {
    Surface(
        shape = CircleShape,
        color = EquipColors.SoftVioletChip,
        border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.OfflineBolt,
                contentDescription = null,
                tint = EquipColors.VioletPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "يعمل دون إنترنت • Offline-First Room",
                style = MaterialTheme.typography.labelMedium,
                color = EquipColors.VioletDeep,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun AuthEntryActionsBlock(
    buttonHeight: androidx.compose.ui.unit.Dp,
    onNavigateToSignIn: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    Text(
        text = "إدارة الأجهزة والأقسام",
        style = MaterialTheme.typography.headlineMedium,
        color = EquipColors.TextInk,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "CoreAsset Inventory",
        style = MaterialTheme.typography.titleMedium,
        color = EquipColors.VioletPrimary,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = "تتبّع الحواسيب، الشاشات، الطابعات، والماسحات الضوئية حسب القسم والحالة والرقم التسلسلي بسرعة وبدون الحاجة للإنترنت.",
        style = MaterialTheme.typography.bodyMedium,
        color = EquipColors.TextMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 4.dp)
    )

    Spacer(modifier = Modifier.height(24.dp))

    EquipPrimaryPillButton(
        text = "تسجيل الدخول • Sign In",
        icon = Icons.AutoMirrored.Rounded.Login,
        onClick = onNavigateToSignIn,
        modifier = Modifier.testTag("entry_sign_in_button")
    )

    Spacer(modifier = Modifier.height(12.dp))

    EquipSecondaryPillButton(
        text = "إنشاء حساب جديد • Register",
        icon = Icons.Rounded.PersonAdd,
        onClick = onNavigateToRegister,
        modifier = Modifier.testTag("entry_register_button")
    )

    Spacer(modifier = Modifier.height(12.dp))

    Surface(
        onClick = onContinueAsGuest,
        shape = CircleShape,
        color = EquipColors.GlassSurface,
        border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
        modifier = Modifier
            .fillMaxWidth()
            .height(buttonHeight)
            .testTag("entry_guest_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PersonOutline,
                contentDescription = null,
                tint = EquipColors.TextInk,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "دخول كضيف • Continue as Guest",
                style = MaterialTheme.typography.titleSmall,
                color = EquipColors.TextInk,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    TextButton(onClick = onContinueAsGuest) {
        Text(
            text = "Developed by Charfeddine Ka",
            style = MaterialTheme.typography.labelMedium,
            color = EquipColors.TextMuted
        )
    }
}
