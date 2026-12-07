package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Scanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryIconKey
import com.example.data.local.CategorySummary
import com.example.data.local.EquipmentDetails
import com.example.data.local.EquipmentStatus
import com.example.ui.theme.EquipColors
import com.example.ui.theme.backgroundColor
import com.example.ui.theme.foregroundColor
import kotlin.math.max

fun categoryIconForKey(key: String): ImageVector = when (CategoryIconKey.fromKey(key)) {
    CategoryIconKey.COMPUTER -> Icons.Rounded.Computer
    CategoryIconKey.MONITOR -> Icons.Rounded.DesktopWindows
    CategoryIconKey.PRINTER -> Icons.Rounded.Print
    CategoryIconKey.SCANNER -> Icons.Rounded.Scanner
    CategoryIconKey.LAPTOP -> Icons.Rounded.LaptopMac
    CategoryIconKey.SERVER -> Icons.Rounded.Dns
    CategoryIconKey.ROUTER -> Icons.Rounded.Router
    CategoryIconKey.STORAGE -> Icons.Rounded.Storage
    CategoryIconKey.DEVICE_OTHER -> Icons.Rounded.DevicesOther
}

/**
 * Resolution-independent Aurora Ambient Canvas using DrawScope size proportions,
 * keeping soft violet and indigo glows balanced across small phones and large tablets.
 */
@Composable
fun AuroraBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EquipColors.CanvasBg)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseRadius = max(w, h) * 0.52f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EquipColors.AuroraViolet, Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.08f),
                    radius = baseRadius * 0.72f
                ),
                radius = baseRadius * 0.72f,
                center = Offset(w * 0.88f, h * 0.08f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EquipColors.AuroraIndigo, Color.Transparent),
                    center = Offset(w * 0.10f, h * 0.34f),
                    radius = baseRadius * 0.65f
                ),
                radius = baseRadius * 0.65f,
                center = Offset(w * 0.10f, h * 0.34f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EquipColors.AuroraLavender, Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.86f),
                    radius = baseRadius * 0.68f
                ),
                radius = baseRadius * 0.68f,
                center = Offset(w * 0.78f, h * 0.86f)
            )
        }
        content()
    }
}

/**
 * Translucent glassmorphic card container with crisp hairline gradient border.
 */
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = dimensionResource(R.dimen.card_radius),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = EquipColors.GlassSurface,
            border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
            shadowElevation = 2.dp,
            modifier = modifier,
            content = content
        )
    } else {
        Surface(
            shape = shape,
            color = EquipColors.GlassSurface,
            border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
            shadowElevation = 2.dp,
            modifier = modifier,
            content = content
        )
    }
}

@Composable
fun EquipPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val buttonHeight = dimensionResource(R.dimen.button_height)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContainerColor = EquipColors.VioletPrimary.copy(alpha = 0.35f),
            disabledContentColor = Color.White.copy(alpha = 0.8f)
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(buttonHeight)
            .clip(CircleShape)
            .background(
                brush = if (enabled) EquipColors.PrimaryGradient else Brush.linearGradient(
                    listOf(
                        EquipColors.VioletPrimary.copy(alpha = 0.4f),
                        EquipColors.VioletDeep.copy(alpha = 0.4f)
                    )
                )
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EquipSecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val buttonHeight = dimensionResource(R.dimen.button_height)
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(1.2.dp, EquipColors.VioletPrimary.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = EquipColors.GlassSurface,
            contentColor = EquipColors.VioletDeep
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(buttonHeight)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EquipRoundedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val inputRadius = dimensionResource(R.dimen.input_radius)
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = EquipColors.TextInk,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                if (placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = EquipColors.TextMuted
                    )
                }
            },
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = EquipColors.VioletPrimary
                    )
                }
            },
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            maxLines = maxLines,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(inputRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = EquipColors.InputFill,
                focusedBorderColor = EquipColors.VioletPrimary,
                unfocusedBorderColor = EquipColors.CardBorder,
                errorBorderColor = EquipColors.BrokenFg,
                focusedTextColor = EquipColors.TextInk,
                unfocusedTextColor = EquipColors.TextInk,
                cursorColor = EquipColors.VioletPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun EquipTopHeader(
    title: String,
    subtitle: String? = null,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    leadingBadgeIcon: ImageVector? = null,
    onLeadingClick: (() -> Unit)? = null,
    onSearchClick: (() -> Unit)? = null,
    onFilterClick: (() -> Unit)? = null,
    trailingExtra: (@Composable () -> Unit)? = null
) {
    val horizontalPad = dimensionResource(R.dimen.screen_horizontal_padding)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPad, vertical = 8.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton && onBackClick != null) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = EquipColors.GlassSurface,
                        border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("header_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = EquipColors.TextInk
                            )
                        }
                    }
                } else if (leadingBadgeIcon != null) {
                    Surface(
                        onClick = { onLeadingClick?.invoke() },
                        shape = CircleShape,
                        color = EquipColors.SoftVioletChip,
                        border = BorderStroke(1.dp, EquipColors.GlassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("header_menu_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = leadingBadgeIcon,
                                contentDescription = "Menu",
                                tint = EquipColors.VioletDeep
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    trailingExtra?.invoke()
                    if (onSearchClick != null) {
                        Surface(
                            onClick = onSearchClick,
                            shape = CircleShape,
                            color = EquipColors.GlassSurface,
                            border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("header_search_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = EquipColors.TextInk
                                )
                            }
                        }
                    }
                    if (onFilterClick != null) {
                        Surface(
                            onClick = onFilterClick,
                            shape = CircleShape,
                            color = EquipColors.GlassSurface,
                            border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("header_filter_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Filter",
                                    tint = EquipColors.VioletPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = EquipColors.TextInk,
            fontWeight = FontWeight.Bold
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = EquipColors.TextMuted
            )
        }
    }
}

@Composable
fun FeaturedGradientCategoryCard(
    summary: CategorySummary,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = false
) {
    val total = summary.totalCount.coerceAtLeast(0)
    val operational = summary.operationalCount.coerceAtLeast(0)
    val progress = if (total == 0) 0f else (operational.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val cardAccent = Color(summary.category.colorHex)
    val cardWidth = dimensionResource(R.dimen.category_card_width)
    val cardRadius = dimensionResource(R.dimen.card_radius_large)
    val cardPad = dimensionResource(R.dimen.card_padding)

    val cardBrush = if (isSelected) {
        EquipColors.HeroCardGradient
    } else {
        Brush.linearGradient(
            colors = listOf(
                cardAccent,
                cardAccent.copy(alpha = 0.86f),
                EquipColors.VioletDeep
            )
        )
    }

    Box(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier.width(cardWidth))
            .clip(RoundedCornerShape(cardRadius))
            .background(cardBrush)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.28f),
                shape = RoundedCornerShape(cardRadius)
            )
            .clickable(onClick = onClick)
            .padding(cardPad)
            .testTag("category_card_${summary.category.id}")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIconForKey(summary.category.iconKey),
                        contentDescription = summary.category.name,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = "$total جهاز",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = summary.category.name,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (summary.category.englishName.isNotBlank()) {
                Text(
                    text = summary.category.englishName,
                    style = MaterialTheme.typography.labelMedium,
                    color = EquipColors.TextOnVioletMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "عامل • Operational",
                    style = MaterialTheme.typography.labelSmall,
                    color = EquipColors.TextOnVioletMuted
                )
                Text(
                    text = "$operational / $total",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}

@Composable
fun CapsuleFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val chipHeight = dimensionResource(R.dimen.chip_height)
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) EquipColors.VioletPrimary else EquipColors.GlassSurface,
        border = if (selected) null else BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
        modifier = modifier.height(chipHeight)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) Color.White else EquipColors.VioletPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else EquipColors.TextInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusBadgeChip(
    status: EquipmentStatus,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = status.backgroundColor(),
        modifier = modifier
    ) {
        Text(
            text = "${status.labelAr} • ${status.labelFr}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = status.foregroundColor(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun EquipmentItemCard(
    details: EquipmentDetails,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = details.equipment
    val catAccent = Color(details.category.colorHex)
    val cardRadius = dimensionResource(R.dimen.card_radius)
    val cardPad = dimensionResource(R.dimen.card_padding)
    val iconBox = dimensionResource(R.dimen.icon_box_size)

    GlassmorphicCard(
        onClick = onClick,
        cornerRadius = cardRadius,
        modifier = modifier
            .fillMaxWidth()
            .testTag("equipment_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(cardPad)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(iconBox)
                            .clip(RoundedCornerShape(16.dp))
                            .background(catAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIconForKey(details.category.iconKey),
                            contentDescription = details.category.name,
                            tint = catAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.typeOrModel,
                            style = MaterialTheme.typography.titleMedium,
                            color = EquipColors.TextInk,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${details.category.name} • ${details.department.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EquipColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgeChip(status = item.status)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EquipColors.SoftLilacSurface
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCodeScanner,
                            contentDescription = null,
                            tint = EquipColors.VioletPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "SN: ${item.displaySerialNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EquipColors.TextInk,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (item.notes.isNotBlank()) {
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = EquipColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .weight(1f, fill = false)
                    )
                }
            }
        }
    }
}

enum class MainNavTab(val label: String) {
    HOME("الرئيسية"),
    DEPARTMENTS("الأقسام"),
    CATEGORIES("الفئات"),
    PROFILE("الحساب")
}

@Composable
fun EquipBottomNavBar(
    selectedTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fabSize = dimensionResource(R.dimen.fab_size)
    // Keep bottom navigation bar fixed left-to-right across all UI states
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(
            color = EquipColors.GlassHighlight,
            shadowElevation = 12.dp,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTabItem(
                    label = MainNavTab.HOME.label,
                    selected = selectedTab == MainNavTab.HOME,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_home",
                    onClick = { onSelectTab(MainNavTab.HOME) }
                )

                NavTabItem(
                    label = MainNavTab.DEPARTMENTS.label,
                    selected = selectedTab == MainNavTab.DEPARTMENTS,
                    selectedIcon = Icons.Rounded.Apartment,
                    unselectedIcon = Icons.Outlined.Apartment,
                    testTag = "nav_departments",
                    onClick = { onSelectTab(MainNavTab.DEPARTMENTS) }
                )

                // Prominent centered violet '+' button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(y = (-6).dp)
                        .size(fabSize)
                        .shadow(10.dp, CircleShape, ambientColor = EquipColors.VioletPrimary, spotColor = EquipColors.VioletDeep)
                        .clip(CircleShape)
                        .background(EquipColors.PrimaryGradient)
                        .clickable(onClick = onAddClick)
                        .testTag("nav_add_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add equipment",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                NavTabItem(
                    label = MainNavTab.CATEGORIES.label,
                    selected = selectedTab == MainNavTab.CATEGORIES,
                    selectedIcon = Icons.Rounded.Category,
                    unselectedIcon = Icons.Outlined.Category,
                    testTag = "nav_categories",
                    onClick = { onSelectTab(MainNavTab.CATEGORIES) }
                )

                NavTabItem(
                    label = MainNavTab.PROFILE.label,
                    selected = selectedTab == MainNavTab.PROFILE,
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    testTag = "nav_profile",
                    onClick = { onSelectTab(MainNavTab.PROFILE) }
                )
            }
        }
    }
}

/**
 * Adaptive Navigation Rail for Medium & Expanded screens (tablets / foldables).
 */
@Composable
fun EquipNavigationRail(
    selectedTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val railWidth = dimensionResource(R.dimen.nav_rail_width)
    val fabSize = dimensionResource(R.dimen.fab_size)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Surface(
            color = EquipColors.GlassHighlight,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
            modifier = modifier
                .width(railWidth)
                .fillMaxHeight()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(vertical = 18.dp, horizontal = 8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(fabSize)
                        .shadow(8.dp, RoundedCornerShape(18.dp), ambientColor = EquipColors.VioletPrimary)
                        .clip(RoundedCornerShape(18.dp))
                        .background(EquipColors.PrimaryGradient)
                        .clickable(onClick = onAddClick)
                        .testTag("rail_add_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add equipment",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                NavTabItem(
                    label = MainNavTab.HOME.label,
                    selected = selectedTab == MainNavTab.HOME,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "rail_home",
                    isRail = true,
                    onClick = { onSelectTab(MainNavTab.HOME) }
                )
                NavTabItem(
                    label = MainNavTab.DEPARTMENTS.label,
                    selected = selectedTab == MainNavTab.DEPARTMENTS,
                    selectedIcon = Icons.Rounded.Apartment,
                    unselectedIcon = Icons.Outlined.Apartment,
                    testTag = "rail_departments",
                    isRail = true,
                    onClick = { onSelectTab(MainNavTab.DEPARTMENTS) }
                )
                NavTabItem(
                    label = MainNavTab.CATEGORIES.label,
                    selected = selectedTab == MainNavTab.CATEGORIES,
                    selectedIcon = Icons.Rounded.Category,
                    unselectedIcon = Icons.Outlined.Category,
                    testTag = "rail_categories",
                    isRail = true,
                    onClick = { onSelectTab(MainNavTab.CATEGORIES) }
                )
                NavTabItem(
                    label = MainNavTab.PROFILE.label,
                    selected = selectedTab == MainNavTab.PROFILE,
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    testTag = "rail_profile",
                    isRail = true,
                    onClick = { onSelectTab(MainNavTab.PROFILE) }
                )
            }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    isRail: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .then(if (isRail) Modifier.fillMaxWidth() else Modifier)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected && isRail) EquipColors.SoftVioletChip else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (isRail) 10.dp else 6.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) EquipColors.VioletPrimary else EquipColors.TextMuted,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) EquipColors.VioletPrimary else EquipColors.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
