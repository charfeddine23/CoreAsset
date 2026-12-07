package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.CategorySummary
import com.example.data.local.EquipmentDetails
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.CapsuleFilterChip
import com.example.ui.components.EquipTopHeader
import com.example.ui.components.EquipmentItemCard
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.AdaptiveWidthClass
import com.example.ui.theme.EquipColors

@Composable
fun CategoryEquipmentScreen(
    categories: List<CategorySummary>,
    allEquipment: List<EquipmentDetails>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit,
    onBack: (() -> Unit)? = null,
    onOpenAddCategory: () -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onOpenAddEquipmentInCategory: (Long?) -> Unit,
    onOpenEquipmentDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCategory = categories.firstOrNull { it.category.id == selectedCategoryId }
    val visibleEquipment = if (selectedCategoryId == null) {
        allEquipment
    } else {
        allEquipment.filter { it.equipment.categoryId == selectedCategoryId }
    }

    val horizontalPad = dimensionResource(R.dimen.screen_horizontal_padding)
    val sectionSpacing = dimensionResource(R.dimen.section_spacing)
    val gridSpacing = dimensionResource(R.dimen.grid_spacing)
    val bottomPad = dimensionResource(R.dimen.bottom_list_padding)

    AuroraBackdrop(modifier = modifier) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthClass = AdaptiveWidthClass.fromWidth(maxWidth)
            val columns = when (widthClass) {
                AdaptiveWidthClass.COMPACT -> 1
                AdaptiveWidthClass.MEDIUM -> 2
                AdaptiveWidthClass.EXPANDED -> 3
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomPad),
                verticalArrangement = Arrangement.spacedBy(sectionSpacing)
            ) {
                item {
                    EquipTopHeader(
                        title = activeCategory?.category?.name ?: "فئات الأجهزة",
                        subtitle = activeCategory?.let {
                            "${it.category.englishName} • ${it.totalCount} جهاز (${it.operationalCount} عامل)"
                        } ?: "Categories • الفئات الافتراضية والمخصصة",
                        showBackButton = onBack != null,
                        onBackClick = onBack,
                        leadingBadgeIcon = if (onBack == null) Icons.Rounded.Category else null,
                        trailingExtra = {
                            Surface(
                                onClick = onOpenAddCategory,
                                shape = CircleShape,
                                color = EquipColors.VioletPrimary,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("cat_add_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add category",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "فئة جديدة",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    )
                }

                // Category Selection Pills
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = horizontalPad),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            CapsuleFilterChip(
                                label = "جميع الفئات • All",
                                selected = selectedCategoryId == null,
                                onClick = { onSelectCategory(null) }
                            )
                        }
                        items(categories, key = { "cat_pill_${it.category.id}" }) { summary ->
                            CapsuleFilterChip(
                                label = "${summary.category.name} (${summary.totalCount})",
                                selected = selectedCategoryId == summary.category.id,
                                leadingIcon = categoryIconForKey(summary.category.iconKey),
                                onClick = {
                                    val next = if (selectedCategoryId == summary.category.id) null else summary.category.id
                                    onSelectCategory(next)
                                }
                            )
                        }
                    }
                }

                // Manage Categories Adaptive Grid
                if (selectedCategoryId == null) {
                    val catRows = categories.chunked(columns)
                    items(catRows, key = { row -> "cat_row_" + row.joinToString("_") { it.category.id.toString() } }) { rowCats ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad),
                            horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                        ) {
                            rowCats.forEach { summary ->
                                CategoryManageCard(
                                    summary = summary,
                                    onSelect = { onSelectCategory(summary.category.id) },
                                    onDelete = { onDeleteCategory(summary.category) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowCats.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Equipment in Selected Category Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activeCategory != null) {
                                "أجهزة ${activeCategory.category.name} (${visibleEquipment.size})"
                            } else {
                                "كل الأجهزة (${visibleEquipment.size})"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = EquipColors.TextInk,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            onClick = { onOpenAddEquipmentInCategory(selectedCategoryId) },
                            shape = CircleShape,
                            color = EquipColors.SoftVioletChip
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = EquipColors.VioletDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "إضافة جهاز",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EquipColors.VioletDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (visibleEquipment.isEmpty()) {
                    item {
                        EmptyInventoryCard(
                            hasAnyEquipment = false,
                            onAddEquipment = { onOpenAddEquipmentInCategory(selectedCategoryId) },
                            onResetFilters = { onSelectCategory(null) },
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }
                } else {
                    val equipRows = visibleEquipment.chunked(columns)
                    items(equipRows, key = { row -> "cat_equip_" + row.joinToString("_") { it.equipment.id.toString() } }) { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad),
                            horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                        ) {
                            rowItems.forEach { details ->
                                EquipmentItemCard(
                                    details = details,
                                    onClick = { onOpenEquipmentDetail(details.equipment.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryManageCard(
    summary: CategorySummary,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cat = summary.category
    val accent = Color(cat.colorHex)
    val cardPad = dimensionResource(R.dimen.card_padding)
    val iconBox = dimensionResource(R.dimen.icon_box_size)

    GlassmorphicCard(
        onClick = onSelect,
        cornerRadius = dimensionResource(R.dimen.card_radius),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(cardPad),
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
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIconForKey(cat.iconKey),
                        contentDescription = cat.name,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cat.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = EquipColors.TextInk,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (cat.isDefault) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = CircleShape,
                                color = EquipColors.SoftVioletChip
                            ) {
                                Text(
                                    text = "افتراضي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EquipColors.VioletDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${cat.englishName.ifBlank { "Custom" }} • ${summary.totalCount} أجهزة (${summary.operationalCount} عامل)",
                        style = MaterialTheme.typography.bodySmall,
                        color = EquipColors.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!cat.isDefault) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete category",
                        tint = if (summary.totalCount == 0) EquipColors.BrokenFg else EquipColors.TextMuted
                    )
                }
            }
        }
    }
}
