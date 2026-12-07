package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.local.CategorySummary
import com.example.data.local.DepartmentSummary
import com.example.data.local.EquipmentDetails
import com.example.data.local.EquipmentStatus
import com.example.ui.components.AuroraBackdrop
import com.example.ui.components.CapsuleFilterChip
import com.example.ui.components.EquipPrimaryPillButton
import com.example.ui.components.EquipTopHeader
import com.example.ui.components.EquipmentItemCard
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.AdaptiveWidthClass
import com.example.ui.theme.EquipColors
import com.example.ui.viewmodel.InventoryFilterState

@Composable
fun DepartmentsFilterScreen(
    departments: List<DepartmentSummary>,
    categories: List<CategorySummary>,
    filteredEquipment: List<EquipmentDetails>,
    filterState: InventoryFilterState,
    onSelectDepartment: (Long?) -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onSelectStatus: (EquipmentStatus?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onClearAllFilters: () -> Unit,
    onOpenAddDepartment: () -> Unit,
    onDeleteDepartment: (Long, String) -> Unit,
    onOpenAddEquipmentForDepartment: (Long?) -> Unit,
    onOpenEquipmentDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPad = dimensionResource(R.dimen.screen_horizontal_padding)
    val sectionSpacing = dimensionResource(R.dimen.section_spacing)
    val gridSpacing = dimensionResource(R.dimen.grid_spacing)
    val bottomPad = dimensionResource(R.dimen.bottom_list_padding)

    AuroraBackdrop(modifier = modifier) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthClass = AdaptiveWidthClass.fromWidth(maxWidth)

            if (widthClass == AdaptiveWidthClass.EXPANDED) {
                // Canonical List-Detail split pane for Expanded tablets (>= 840dp)
                Column(modifier = Modifier.fillMaxSize()) {
                    DepartmentsScreenHeader(
                        onOpenAddDepartment = onOpenAddDepartment
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = horizontalPad),
                        horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                    ) {
                        // Left Pane: Departments List
                        LazyColumn(
                            modifier = Modifier
                                .weight(0.38f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(bottom = bottomPad),
                            verticalArrangement = Arrangement.spacedBy(gridSpacing)
                        ) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "الأقسام (${departments.size})",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = EquipColors.TextInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (filterState.selectedDepartmentId != null) {
                                        TextButton(onClick = { onSelectDepartment(null) }) {
                                            Text("عرض الكل", color = EquipColors.VioletPrimary)
                                        }
                                    }
                                }
                            }
                            if (departments.isEmpty()) {
                                item { EmptyDepartmentsCard(onOpenAddDepartment = onOpenAddDepartment) }
                            } else {
                                items(departments, key = { it.department.id }) { summary ->
                                    val isSelected = filterState.selectedDepartmentId == summary.department.id
                                    DepartmentOverviewCard(
                                        summary = summary,
                                        isSelected = isSelected,
                                        fillWidth = true,
                                        onClick = {
                                            onSelectDepartment(if (isSelected) null else summary.department.id)
                                        },
                                        onDelete = {
                                            onDeleteDepartment(summary.department.id, summary.department.name)
                                        }
                                    )
                                }
                            }
                        }

                        // Right Pane: Search, Filters & Equipment Grid
                        LazyColumn(
                            modifier = Modifier
                                .weight(0.62f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(bottom = bottomPad),
                            verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                        ) {
                            item {
                                DepartmentSearchField(
                                    query = filterState.searchQuery,
                                    onSearchQueryChange = onSearchQueryChange
                                )
                            }
                            item {
                                CombinedFilterChipsBlock(
                                    categories = categories,
                                    filterState = filterState,
                                    onSelectCategory = onSelectCategory,
                                    onSelectStatus = onSelectStatus,
                                    onClearAllFilters = onClearAllFilters
                                )
                            }
                            item {
                                FilteredResultsHeader(
                                    count = filteredEquipment.size,
                                    onAddClick = { onOpenAddEquipmentForDepartment(filterState.selectedDepartmentId) }
                                )
                            }
                            if (filteredEquipment.isEmpty()) {
                                item {
                                    EmptyInventoryCard(
                                        hasAnyEquipment = departments.any { it.totalCount > 0 },
                                        onAddEquipment = { onOpenAddEquipmentForDepartment(filterState.selectedDepartmentId) },
                                        onResetFilters = onClearAllFilters
                                    )
                                }
                            } else {
                                val rows = filteredEquipment.chunked(2)
                                items(rows, key = { r -> "exp_dept_eq_" + r.joinToString("_") { it.equipment.id.toString() } }) { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                                    ) {
                                        rowItems.forEach { details ->
                                            EquipmentItemCard(
                                                details = details,
                                                onClick = { onOpenEquipmentDetail(details.equipment.id) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Compact (1 col + carousel) and Medium (2-col grid) layout
                val columns = if (widthClass == AdaptiveWidthClass.MEDIUM) 2 else 1
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = bottomPad),
                    verticalArrangement = Arrangement.spacedBy(sectionSpacing)
                ) {
                    item {
                        DepartmentsScreenHeader(onOpenAddDepartment = onOpenAddDepartment)
                    }

                    item {
                        DepartmentSearchField(
                            query = filterState.searchQuery,
                            onSearchQueryChange = onSearchQueryChange,
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الأقسام (${departments.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = EquipColors.TextInk,
                                fontWeight = FontWeight.Bold
                            )
                            if (filterState.selectedDepartmentId != null ||
                                filterState.selectedCategoryId != null ||
                                filterState.selectedStatus != null ||
                                filterState.searchQuery.isNotEmpty()
                            ) {
                                TextButton(onClick = onClearAllFilters) {
                                    Text(
                                        text = "مسح الفلاتر",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EquipColors.VioletPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (departments.isEmpty()) {
                        item {
                            EmptyDepartmentsCard(
                                onOpenAddDepartment = onOpenAddDepartment,
                                modifier = Modifier.padding(horizontal = horizontalPad)
                            )
                        }
                    } else if (columns == 1) {
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = horizontalPad),
                                horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                            ) {
                                items(departments, key = { it.department.id }) { summary ->
                                    val isSelected = filterState.selectedDepartmentId == summary.department.id
                                    DepartmentOverviewCard(
                                        summary = summary,
                                        isSelected = isSelected,
                                        onClick = {
                                            onSelectDepartment(if (isSelected) null else summary.department.id)
                                        },
                                        onDelete = {
                                            onDeleteDepartment(summary.department.id, summary.department.name)
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        val deptRows = departments.chunked(2)
                        items(deptRows, key = { r -> "med_dept_" + r.joinToString("_") { it.department.id.toString() } }) { rowDepts ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = horizontalPad),
                                horizontalArrangement = Arrangement.spacedBy(gridSpacing)
                            ) {
                                rowDepts.forEach { summary ->
                                    val isSelected = filterState.selectedDepartmentId == summary.department.id
                                    DepartmentOverviewCard(
                                        summary = summary,
                                        isSelected = isSelected,
                                        fillWidth = true,
                                        onClick = {
                                            onSelectDepartment(if (isSelected) null else summary.department.id)
                                        },
                                        onDelete = {
                                            onDeleteDepartment(summary.department.id, summary.department.name)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowDepts.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item {
                        CombinedFilterChipsBlock(
                            categories = categories,
                            filterState = filterState,
                            onSelectCategory = onSelectCategory,
                            onSelectStatus = onSelectStatus,
                            onClearAllFilters = onClearAllFilters,
                            horizontalPad = horizontalPad
                        )
                    }

                    item {
                        FilteredResultsHeader(
                            count = filteredEquipment.size,
                            onAddClick = { onOpenAddEquipmentForDepartment(filterState.selectedDepartmentId) },
                            modifier = Modifier.padding(horizontal = horizontalPad)
                        )
                    }

                    if (filteredEquipment.isEmpty()) {
                        item {
                            EmptyInventoryCard(
                                hasAnyEquipment = departments.any { it.totalCount > 0 },
                                onAddEquipment = { onOpenAddEquipmentForDepartment(filterState.selectedDepartmentId) },
                                onResetFilters = onClearAllFilters,
                                modifier = Modifier.padding(horizontal = horizontalPad)
                            )
                        }
                    } else {
                        val equipRows = filteredEquipment.chunked(columns)
                        items(equipRows, key = { r -> "filtered_" + r.joinToString("_") { it.equipment.id.toString() } }) { rowItems ->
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
}

@Composable
private fun DepartmentsScreenHeader(
    onOpenAddDepartment: () -> Unit
) {
    EquipTopHeader(
        title = "الأقسام والفلترة",
        subtitle = "Departments Filter • البحث والتصفية حسب القسم والفئة والحالة",
        leadingBadgeIcon = Icons.Rounded.Apartment,
        trailingExtra = {
            Surface(
                onClick = onOpenAddDepartment,
                shape = CircleShape,
                color = EquipColors.VioletPrimary,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("dept_add_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add department",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "قسم جديد",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    )
}

@Composable
private fun DepartmentSearchField(
    query: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onSearchQueryChange,
        placeholder = {
            Text(
                text = "بحث فوري بالموديل أو الرقم التسلسلي (SN)...",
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
            if (query.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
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
        modifier = modifier
            .fillMaxWidth()
            .testTag("dept_search_input")
    )
}

@Composable
private fun CombinedFilterChipsBlock(
    categories: List<CategorySummary>,
    filterState: InventoryFilterState,
    onSelectCategory: (Long?) -> Unit,
    onSelectStatus: (EquipmentStatus?) -> Unit,
    onClearAllFilters: () -> Unit,
    horizontalPad: androidx.compose.ui.unit.Dp = 0.dp
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPad),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الفئة • Category",
                    style = MaterialTheme.typography.titleSmall,
                    color = EquipColors.TextInk,
                    fontWeight = FontWeight.Bold
                )
                if (horizontalPad == 0.dp && (filterState.selectedCategoryId != null || filterState.selectedStatus != null)) {
                    TextButton(onClick = onClearAllFilters) {
                        Text("مسح الفلاتر", color = EquipColors.VioletPrimary)
                    }
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontalPad),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CapsuleFilterChip(
                        label = "الكل • All",
                        selected = filterState.selectedCategoryId == null,
                        onClick = { onSelectCategory(null) }
                    )
                }
                items(categories, key = { "dept_cat_${it.category.id}" }) { cat ->
                    CapsuleFilterChip(
                        label = cat.category.name,
                        selected = filterState.selectedCategoryId == cat.category.id,
                        onClick = {
                            val next = if (filterState.selectedCategoryId == cat.category.id) null else cat.category.id
                            onSelectCategory(next)
                        }
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "الحالة • Status",
                style = MaterialTheme.typography.titleSmall,
                color = EquipColors.TextInk,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = horizontalPad)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontalPad),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CapsuleFilterChip(
                        label = "كل الحالات",
                        selected = filterState.selectedStatus == null,
                        onClick = { onSelectStatus(null) }
                    )
                }
                items(EquipmentStatus.entries, key = { "dept_status_${it.name}" }) { status ->
                    CapsuleFilterChip(
                        label = "${status.labelAr} • ${status.labelFr}",
                        selected = filterState.selectedStatus == status,
                        onClick = {
                            val next = if (filterState.selectedStatus == status) null else status
                            onSelectStatus(next)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilteredResultsHeader(
    count: Int,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "النتائج ($count)",
            style = MaterialTheme.typography.titleLarge,
            color = EquipColors.TextInk,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onAddClick) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = EquipColors.VioletPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "إضافة جهاز",
                style = MaterialTheme.typography.labelLarge,
                color = EquipColors.VioletPrimary
            )
        }
    }
}

@Composable
private fun EmptyDepartmentsCard(
    onOpenAddDepartment: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassmorphicCard(
        cornerRadius = dimensionResource(R.dimen.card_radius),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding_large)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "لم يتم إنشاء أي قسم بعد",
                style = MaterialTheme.typography.titleMedium,
                color = EquipColors.TextInk,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "أضف قسماً يدوياً (مثل: الإدارة، المالية، الدعم الفني) لبدء توزيع الأجهزة.",
                style = MaterialTheme.typography.bodySmall,
                color = EquipColors.TextMuted
            )
            Spacer(modifier = Modifier.height(14.dp))
            EquipPrimaryPillButton(
                text = "إضافة أول قسم • Add Department",
                icon = Icons.Rounded.Add,
                onClick = onOpenAddDepartment
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DepartmentOverviewCard(
    summary: DepartmentSummary,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = false
) {
    val dept = summary.department
    val deptWidth = dimensionResource(R.dimen.department_card_width)
    val cardRadius = dimensionResource(R.dimen.card_radius)
    val cardPad = dimensionResource(R.dimen.card_padding)

    val containerColor = if (isSelected) EquipColors.VioletPrimary else EquipColors.GlassSurface
    val primaryText = if (isSelected) Color.White else EquipColors.TextInk
    val mutedText = if (isSelected) EquipColors.TextOnVioletMuted else EquipColors.TextMuted

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cardRadius),
        color = containerColor,
        border = BorderStroke(
            width = 1.dp,
            brush = if (isSelected) {
                androidx.compose.ui.graphics.SolidColor(EquipColors.VioletDeep)
            } else {
                EquipColors.GlassCardBorderBrush
            }
        ),
        shadowElevation = if (isSelected) 6.dp else 2.dp,
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier.width(deptWidth))
            .testTag("department_card_${dept.id}")
    ) {
        Column(modifier = Modifier.padding(cardPad)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) Color.White.copy(alpha = 0.2f) else EquipColors.SoftVioletChip
                ) {
                    Text(
                        text = "${summary.totalCount} جهاز",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) Color.White else EquipColors.VioletDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (summary.totalCount == 0) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete department",
                            tint = if (isSelected) Color.White else EquipColors.BrokenFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = dept.name,
                style = MaterialTheme.typography.titleMedium,
                color = primaryText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (dept.locationOrFloor.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = mutedText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = dept.locationOrFloor,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (dept.responsibleContact.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = mutedText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = dept.responsibleContact,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MiniCountBadge(
                    label = "عامل ${summary.operationalCount}",
                    fg = if (isSelected) Color.White else EquipColors.OperationalFg,
                    bg = if (isSelected) Color.White.copy(alpha = 0.18f) else EquipColors.OperationalBg
                )
                MiniCountBadge(
                    label = "صيانة ${summary.maintenanceCount}",
                    fg = if (isSelected) Color.White else EquipColors.MaintenanceFg,
                    bg = if (isSelected) Color.White.copy(alpha = 0.18f) else EquipColors.MaintenanceBg
                )
                MiniCountBadge(
                    label = "معطل ${summary.brokenCount}",
                    fg = if (isSelected) Color.White else EquipColors.BrokenFg,
                    bg = if (isSelected) Color.White.copy(alpha = 0.18f) else EquipColors.BrokenBg
                )
            }
        }
    }
}

@Composable
private fun MiniCountBadge(
    label: String,
    fg: Color,
    bg: Color
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
