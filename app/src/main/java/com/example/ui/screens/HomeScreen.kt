package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.auth.SessionState
import com.example.data.local.CategorySummary
import com.example.data.local.DepartmentSummary
import com.example.data.local.EquipmentDetails
import com.example.data.local.EquipmentStatus
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.CapsuleFilterChip
import com.example.ui.components.EquipPrimaryPillButton
import com.example.ui.components.EquipTopHeader
import com.example.ui.components.EquipmentItemCard
import com.example.ui.components.FeaturedGradientCategoryCard
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.AdaptiveWidthClass
import com.example.ui.theme.EquipColors
import com.example.ui.viewmodel.InventoryFilterState

@Composable
fun HomeScreen(
    sessionState: SessionState,
    categories: List<CategorySummary>,
    departments: List<DepartmentSummary>,
    allEquipment: List<EquipmentDetails>,
    filteredEquipment: List<EquipmentDetails>,
    filterState: InventoryFilterState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategoryFilter: (Long?) -> Unit,
    onSelectStatusFilter: (EquipmentStatus?) -> Unit,
    onOpenCategoryScreen: (Long) -> Unit,
    onOpenDepartmentsTab: () -> Unit,
    onOpenProfileTab: () -> Unit,
    onOpenAddEquipment: () -> Unit,
    onOpenAddCategory: () -> Unit,
    onOpenEquipmentDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSearchBar by remember { mutableStateOf(false) }

    val horizontalPad = dimensionResource(R.dimen.screen_horizontal_padding)
    val sectionSpacing = dimensionResource(R.dimen.section_spacing)
    val gridSpacing = dimensionResource(R.dimen.grid_spacing)
    val bottomPad = dimensionResource(R.dimen.bottom_list_padding)

    val totalCount = allEquipment.size
    val operationalCount = allEquipment.count { it.equipment.status == EquipmentStatus.OPERATIONAL }
    val issueCount = allEquipment.count {
        it.equipment.status == EquipmentStatus.BROKEN ||
            it.equipment.status == EquipmentStatus.MAINTENANCE ||
            it.equipment.status == EquipmentStatus.OUT_OF_SERVICE
    }

    val greetingTitle = when (sessionState) {
        is SessionState.Authenticated -> "أهلاً، ${sessionState.displayName}"
        is SessionState.Guest -> "مرحباً بك (وضع الضيف)"
        else -> "لوحة المخزون"
    }

    AuroraBackdrop(modifier = modifier) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthClass = AdaptiveWidthClass.fromWidth(maxWidth)
            val isNarrowPhone = maxWidth < 360.dp
            val equipmentColumns = when (widthClass) {
                AdaptiveWidthClass.COMPACT -> 1
                AdaptiveWidthClass.MEDIUM -> 2
                AdaptiveWidthClass.EXPANDED -> 3
            }
            val categoryGridColumns = when (widthClass) {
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
                        title = greetingTitle,
                        subtitle = "متابعة الأجهزة، الفئات، والأقسام دون اتصال • Offline WAL DB",
                        leadingBadgeIcon = Icons.Rounded.Menu,
                        onLeadingClick = onOpenProfileTab,
                        onSearchClick = { showSearchBar = !showSearchBar },
                        onFilterClick = onOpenDepartmentsTab,
                        trailingExtra = {
                            if (sessionState.isGuestMode) {
                                Surface(
                                    onClick = onOpenProfileTab,
                                    shape = CircleShape,
                                    color = EquipColors.SoftVioletChip,
                                    border = BorderStroke(1.dp, EquipColors.GlassCardBorderBrush),
                                    modifier = Modifier.testTag("home_guest_badge")
                                ) {
                                    Text(
                                        text = "Guest",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EquipColors.VioletDeep,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    )
                }

                item {
                    AnimatedVisibility(visible = showSearchBar || filterState.searchQuery.isNotEmpty()) {
                        OutlinedTextField(
                            value = filterState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = "ابحث بالموديل أو الرقم التسلسلي أو القسم...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EquipColors.TextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = EquipColors.VioletPrimary
                                )
                            },
                            trailingIcon = {
                                if (filterState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = EquipColors.TextMuted
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.input_radius)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = EquipColors.GlassSurface,
                                focusedBorderColor = EquipColors.VioletPrimary,
                                unfocusedBorderColor = EquipColors.CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad)
                                .testTag("home_search_input")
                        )
                    }
                }

                // Adaptive Dashboard Metrics Grid (rearranges cleanly from 2x2 narrow -> 3 col phone -> 4 col tablet)
                item {
                    val metricItems = buildList {
                        add(
                            DashboardMetric(
                                title = "إجمالي الأجهزة",
                                value = totalCount.toString(),
                                icon = Icons.Rounded.Inventory2,
                                accent = EquipColors.VioletPrimary,
                                bg = EquipColors.SoftVioletChip
                            )
                        )
                        add(
                            DashboardMetric(
                                title = "عامل",
                                value = operationalCount.toString(),
                                icon = Icons.Rounded.VerifiedUser,
                                accent = EquipColors.OperationalFg,
                                bg = EquipColors.OperationalBg
                            )
                        )
                        add(
                            DashboardMetric(
                                title = "صيانة / عطل",
                                value = issueCount.toString(),
                                icon = Icons.Rounded.WarningAmber,
                                accent = EquipColors.MaintenanceFg,
                                bg = EquipColors.MaintenanceBg
                            )
                        )
                        if (widthClass != AdaptiveWidthClass.COMPACT || isNarrowPhone) {
                            add(
                                DashboardMetric(
                                    title = "الأقسام",
                                    value = departments.size.toString(),
                                    icon = Icons.Rounded.Apartment,
                                    accent = EquipColors.RoyalBlueAccent,
                                    bg = EquipColors.StockBg
                                )
                            )
                        }
                    }

                    val metricCols = when {
                        isNarrowPhone -> 2
                        widthClass == AdaptiveWidthClass.COMPACT -> 3
                        else -> 4
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(gridSpacing),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad)
                    ) {
                        metricItems.chunked(metricCols).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                            ) {
                                rowItems.forEach { metric ->
                                    MetricStatCard(
                                        metric = metric,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(metricCols - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Featured Gradient Category Cards (Carousel on phones, Multi-column Grid on tablets)
                item {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الفئات • Categories",
                                style = MaterialTheme.typography.titleLarge,
                                color = EquipColors.TextInk,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = onOpenAddCategory,
                                modifier = Modifier.testTag("home_add_category_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = EquipColors.VioletPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "فئة جديدة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EquipColors.VioletPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (categoryGridColumns == 1) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = horizontalPad),
                                horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                            ) {
                                items(categories, key = { it.category.id }) { summary ->
                                    FeaturedGradientCategoryCard(
                                        summary = summary,
                                        isSelected = filterState.selectedCategoryId == summary.category.id,
                                        onClick = { onOpenCategoryScreen(summary.category.id) }
                                    )
                                }
                            }
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(gridSpacing),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = horizontalPad)
                            ) {
                                categories.chunked(categoryGridColumns).forEach { rowCats ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                                    ) {
                                        rowCats.forEach { summary ->
                                            FeaturedGradientCategoryCard(
                                                summary = summary,
                                                isSelected = filterState.selectedCategoryId == summary.category.id,
                                                fillWidth = true,
                                                onClick = { onOpenCategoryScreen(summary.category.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(categoryGridColumns - rowCats.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Departments Quick Banner
                item {
                    GlassmorphicCard(
                        onClick = onOpenDepartmentsTab,
                        cornerRadius = dimensionResource(R.dimen.card_radius),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPad)
                            .testTag("home_departments_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(dimensionResource(R.dimen.card_padding)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(dimensionResource(R.dimen.icon_box_size))
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(EquipColors.SoftVioletChip),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Apartment,
                                        contentDescription = null,
                                        tint = EquipColors.VioletPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "الأقسام والفلترة • Departments",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EquipColors.TextInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (departments.isEmpty()) {
                                            "أضف قسماً لتنظيم الأجهزة • Tap to add departments"
                                        } else {
                                            "${departments.size} أقسام مسجلة • تصفية حسب القسم والحالة"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EquipColors.TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = CircleShape,
                                color = EquipColors.VioletPrimary
                            ) {
                                Text(
                                    text = "فتح",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Category + Status Filter Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الأجهزة المسجلة • Equipment",
                                style = MaterialTheme.typography.titleLarge,
                                color = EquipColors.TextInk,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${filteredEquipment.size} عنصر",
                                style = MaterialTheme.typography.labelLarge,
                                color = EquipColors.VioletPrimary
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = horizontalPad),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                CapsuleFilterChip(
                                    label = "الكل • All",
                                    selected = filterState.selectedCategoryId == null && filterState.selectedStatus == null,
                                    onClick = {
                                        onSelectCategoryFilter(null)
                                        onSelectStatusFilter(null)
                                    }
                                )
                            }
                            items(categories, key = { "chip_${it.category.id}" }) { catSummary ->
                                CapsuleFilterChip(
                                    label = catSummary.category.name,
                                    selected = filterState.selectedCategoryId == catSummary.category.id,
                                    onClick = {
                                        val next = if (filterState.selectedCategoryId == catSummary.category.id) null else catSummary.category.id
                                        onSelectCategoryFilter(next)
                                    }
                                )
                            }
                            items(EquipmentStatus.entries, key = { "status_${it.name}" }) { status ->
                                CapsuleFilterChip(
                                    label = status.labelAr,
                                    selected = filterState.selectedStatus == status,
                                    onClick = {
                                        val next = if (filterState.selectedStatus == status) null else status
                                        onSelectStatusFilter(next)
                                    }
                                )
                            }
                        }
                    }
                }

                if (filteredEquipment.isEmpty()) {
                    item {
                        EmptyInventoryCard(
                            hasAnyEquipment = allEquipment.isNotEmpty(),
                            onAddEquipment = onOpenAddEquipment,
                            onResetFilters = {
                                onSelectCategoryFilter(null)
                                onSelectStatusFilter(null)
                                onSearchQueryChange("")
                            },
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }
                } else {
                    val equipmentRows = filteredEquipment.chunked(equipmentColumns)
                    items(equipmentRows, key = { row -> row.joinToString("_") { it.equipment.id.toString() } }) { rowItems ->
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
                            repeat(equipmentColumns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class DashboardMetric(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val accent: Color,
    val bg: Color
)

@Composable
private fun MetricStatCard(
    metric: DashboardMetric,
    modifier: Modifier = Modifier
) {
    val iconSmall = dimensionResource(R.dimen.icon_box_small)
    val cardPad = dimensionResource(R.dimen.card_padding)
    GlassmorphicCard(
        cornerRadius = dimensionResource(R.dimen.card_radius),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(cardPad),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(iconSmall)
                    .clip(RoundedCornerShape(10.dp))
                    .background(metric.bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = metric.icon,
                    contentDescription = null,
                    tint = metric.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = metric.value,
                style = MaterialTheme.typography.headlineSmall,
                color = EquipColors.TextInk,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = metric.title,
                style = MaterialTheme.typography.labelSmall,
                color = EquipColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyInventoryCard(
    hasAnyEquipment: Boolean,
    onAddEquipment: () -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emptyHeight = dimensionResource(R.dimen.empty_image_height)
    val cardPad = dimensionResource(R.dimen.card_padding_large)
    GlassmorphicCard(
        cornerRadius = dimensionResource(R.dimen.card_radius_large),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(cardPad)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_inventory),
                contentDescription = "Empty inventory",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(emptyHeight)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (hasAnyEquipment) "لا توجد أجهزة مطابقة للفلتر" else "لا توجد أجهزة مسجلة بعد",
                style = MaterialTheme.typography.titleMedium,
                color = EquipColors.TextInk,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasAnyEquipment) {
                    "جرّب تغيير الفئة أو الحالة أو مسح نص البحث."
                } else {
                    "اضغط على زر (+) لإضافة أول جهاز وربطه بالقسم، أو استورد ملف Excel من صفحة الحساب."
                },
                style = MaterialTheme.typography.bodySmall,
                color = EquipColors.TextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            if (hasAnyEquipment) {
                EquipPrimaryPillButton(
                    text = "عرض كل الأجهزة • Reset Filters",
                    onClick = onResetFilters
                )
            } else {
                EquipPrimaryPillButton(
                    text = "إضافة جهاز جديد • Add Equipment",
                    icon = Icons.Rounded.Add,
                    onClick = onAddEquipment,
                    modifier = Modifier.testTag("empty_add_equipment_btn")
                )
            }
        }
    }
}
