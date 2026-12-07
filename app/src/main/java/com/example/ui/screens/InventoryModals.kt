package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CategoryIconKey
import com.example.data.local.CategorySummary
import com.example.data.local.DepartmentSummary
import com.example.data.local.EquipmentDetails
import com.example.data.local.EquipmentEntity
import com.example.data.local.EquipmentLogEntity
import com.example.data.local.EquipmentStatus
import com.example.ui.components.CapsuleFilterChip
import com.example.ui.components.EquipPrimaryPillButton
import com.example.ui.components.EquipRoundedTextField
import com.example.ui.components.StatusBadgeChip
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.EquipColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEquipmentSheet(
    categories: List<CategorySummary>,
    departments: List<DepartmentSummary>,
    editingEquipment: EquipmentEntity?,
    preselectedCategoryId: Long?,
    preselectedDepartmentId: Long?,
    onDismiss: () -> Unit,
    onOpenQuickAddDepartment: () -> Unit,
    onSave: (
        editingId: Long?,
        categoryId: Long,
        departmentId: Long,
        typeOrModel: String,
        serialNumber: String,
        status: EquipmentStatus,
        notes: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val modalMaxWidth = androidx.compose.ui.res.dimensionResource(com.example.R.dimen.modal_max_width)

    var selectedCategoryId by remember(editingEquipment, preselectedCategoryId, categories) {
        mutableLongStateOf(
            editingEquipment?.categoryId
                ?: preselectedCategoryId
                ?: categories.firstOrNull()?.category?.id
                ?: 0L
        )
    }
    var selectedDepartmentId by remember(editingEquipment, preselectedDepartmentId, departments) {
        mutableLongStateOf(
            editingEquipment?.departmentId
                ?: preselectedDepartmentId
                ?: departments.firstOrNull()?.department?.id
                ?: 0L
        )
    }
    var typeOrModel by remember(editingEquipment) {
        mutableStateOf(editingEquipment?.typeOrModel.orEmpty())
    }
    var serialNumber by remember(editingEquipment) {
        mutableStateOf(editingEquipment?.displaySerialNumber.orEmpty())
    }
    var status by remember(editingEquipment) {
        mutableStateOf(editingEquipment?.status ?: EquipmentStatus.OPERATIONAL)
    }
    var notes by remember(editingEquipment) {
        mutableStateOf(editingEquipment?.notes.orEmpty())
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = modalMaxWidth,
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            // Signature violet-topped creation header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EquipColors.HeroCardGradient)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (editingEquipment == null) "إضافة جهاز جديد" else "تعديل بيانات الجهاز",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (editingEquipment == null) "Add Equipment to Inventory" else "Update Equipment Record",
                            style = MaterialTheme.typography.bodySmall,
                            color = EquipColors.TextOnVioletMuted
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Category Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "الفئة • Category *",
                        style = MaterialTheme.typography.labelLarge,
                        color = EquipColors.TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories, key = { it.category.id }) { summary ->
                            CapsuleFilterChip(
                                label = summary.category.name,
                                selected = selectedCategoryId == summary.category.id,
                                leadingIcon = categoryIconForKey(summary.category.iconKey),
                                onClick = { selectedCategoryId = summary.category.id }
                            )
                        }
                    }
                }

                // Type / Model / Designation
                EquipRoundedTextField(
                    value = typeOrModel,
                    onValueChange = {
                        typeOrModel = it
                        validationError = null
                    },
                    label = "النوع / الموديل • Type / Designation *",
                    placeholder = "HP LaserJet Pro / Dell OptiPlex 7090",
                    leadingIcon = Icons.Rounded.Devices,
                    modifier = Modifier.testTag("add_equip_model_input")
                )

                // Serial Number
                EquipRoundedTextField(
                    value = serialNumber,
                    onValueChange = {
                        serialNumber = it
                        validationError = null
                    },
                    label = "الرقم التسلسلي • Serial Number (N° de série) *",
                    placeholder = "SN-2026-00412",
                    leadingIcon = Icons.Rounded.QrCodeScanner,
                    modifier = Modifier.testTag("add_equip_serial_input")
                )

                // Department Selector + Inline New Department Button
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "القسم / المستفيد • Department *",
                            style = MaterialTheme.typography.labelLarge,
                            color = EquipColors.TextInk,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = onOpenQuickAddDepartment,
                            modifier = Modifier.testTag("sheet_quick_add_dept_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = EquipColors.VioletPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "قسم جديد",
                                style = MaterialTheme.typography.labelLarge,
                                color = EquipColors.VioletPrimary
                            )
                        }
                    }

                    if (departments.isEmpty()) {
                        Surface(
                            onClick = onOpenQuickAddDepartment,
                            shape = RoundedCornerShape(14.dp),
                            color = EquipColors.SoftVioletChip,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "لا توجد أقسام — اضغط هنا لإضافة قسم • Tap to add department",
                                style = MaterialTheme.typography.bodySmall,
                                color = EquipColors.VioletDeep,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(departments, key = { it.department.id }) { summary ->
                                CapsuleFilterChip(
                                    label = summary.department.name,
                                    selected = selectedDepartmentId == summary.department.id,
                                    leadingIcon = Icons.Rounded.Apartment,
                                    onClick = { selectedDepartmentId = summary.department.id }
                                )
                            }
                        }
                    }
                }

                // Status Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "الحالة • Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = EquipColors.TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EquipmentStatus.entries, key = { it.name }) { itemStatus ->
                            CapsuleFilterChip(
                                label = "${itemStatus.labelAr} • ${itemStatus.labelFr}",
                                selected = status == itemStatus,
                                onClick = { status = itemStatus }
                            )
                        }
                    }
                }

                // Optional Notes
                EquipRoundedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "ملاحظات ومواصفات (اختياري) • Notes / Specs",
                    placeholder = "RAM 16GB, SSD 512GB...",
                    leadingIcon = Icons.Rounded.Notes,
                    singleLine = false,
                    modifier = Modifier.testTag("add_equip_notes_input")
                )

                if (!validationError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EquipColors.BrokenBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = EquipColors.BrokenFg,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                EquipPrimaryPillButton(
                    text = if (editingEquipment == null) "حفظ الجهاز • Save Equipment" else "تحديث البيانات • Update",
                    icon = Icons.Rounded.Save,
                    onClick = {
                        when {
                            selectedCategoryId <= 0L -> validationError = "يرجى اختيار الفئة • Select a category"
                            typeOrModel.isBlank() -> validationError = "النوع / الموديل مطلوب • Model is required"
                            serialNumber.isBlank() -> validationError = "الرقم التسلسلي مطلوب • Serial Number is required"
                            selectedDepartmentId <= 0L -> validationError = "يرجى اختيار أو إنشاء قسم • Select a department"
                            else -> onSave(
                                editingEquipment?.id,
                                selectedCategoryId,
                                selectedDepartmentId,
                                typeOrModel,
                                serialNumber,
                                status,
                                notes
                            )
                        }
                    },
                    modifier = Modifier.testTag("save_equipment_btn")
                )
            }
        }
    }
}

@Composable
fun AddDepartmentDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, locationOrFloor: String, responsibleContact: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column {
                Text(
                    text = "إضافة قسم جديد",
                    style = MaterialTheme.typography.titleLarge,
                    color = EquipColors.TextInk,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add Department / Beneficiary",
                    style = MaterialTheme.typography.bodySmall,
                    color = EquipColors.TextMuted
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EquipRoundedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = "اسم القسم • Department Name *",
                    placeholder = "المالية / IT / Direction...",
                    leadingIcon = Icons.Rounded.Apartment,
                    modifier = Modifier.testTag("dialog_dept_name_input")
                )
                EquipRoundedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = "الموقع أو الطابق (اختياري) • Location / Floor",
                    placeholder = "الطابق 2 • 2nd Floor",
                    leadingIcon = Icons.Rounded.LocationOn
                )
                EquipRoundedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = "المسؤول (اختياري) • Contact",
                    placeholder = "اسم المسؤول أو الهاتف",
                    leadingIcon = Icons.Rounded.Person
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = EquipColors.BrokenFg
                    )
                }
            }
        },
        confirmButton = {
            EquipPrimaryPillButton(
                text = "حفظ القسم • Save",
                icon = Icons.Rounded.Save,
                onClick = {
                    if (name.isBlank()) {
                        errorText = "اسم القسم مطلوب • Department name is required"
                    } else {
                        onSave(name, location, contact)
                    }
                },
                modifier = Modifier.testTag("dialog_dept_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = EquipColors.TextMuted)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, englishName: String, iconKey: CategoryIconKey, colorHex: Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var englishName by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf(CategoryIconKey.DEVICE_OTHER) }
    val colorChoices = listOf(
        0xFF6C5CE7L,
        0xFF4F46E5L,
        0xFF0EA5E9L,
        0xFF10B981L,
        0xFFF59E0BL,
        0xFFF43F5EL
    )
    var selectedColor by remember { mutableLongStateOf(colorChoices.first()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(26.dp),
        title = {
            Column {
                Text(
                    text = "إضافة فئة جديدة",
                    style = MaterialTheme.typography.titleLarge,
                    color = EquipColors.TextInk,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add Custom Equipment Category",
                    style = MaterialTheme.typography.bodySmall,
                    color = EquipColors.TextMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EquipRoundedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorText = null
                    },
                    label = "اسم الفئة • Category Name *",
                    placeholder = "مثال: راوتر، خادم، لوحي...",
                    modifier = Modifier.testTag("dialog_cat_name_input")
                )
                EquipRoundedTextField(
                    value = englishName,
                    onValueChange = { englishName = it },
                    label = "وصف إضافي (اختياري) • Subtitle",
                    placeholder = "Router / Switch / Tablet"
                )
                Text(
                    text = "الأيقونة • Icon",
                    style = MaterialTheme.typography.labelLarge,
                    color = EquipColors.TextInk
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryIconKey.entries.forEach { key ->
                        val active = selectedIcon == key
                        Surface(
                            onClick = { selectedIcon = key },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) EquipColors.VioletPrimary else EquipColors.SoftLilacSurface,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = categoryIconForKey(key.key),
                                    contentDescription = key.labelEn,
                                    tint = if (active) Color.White else EquipColors.VioletDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "اللون • Accent Color",
                    style = MaterialTheme.typography.labelLarge,
                    color = EquipColors.TextInk
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colorChoices.forEach { hex ->
                        val active = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .then(
                                    if (active) Modifier.border(3.dp, EquipColors.TextInk, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }

                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = EquipColors.BrokenFg
                    )
                }
            }
        },
        confirmButton = {
            EquipPrimaryPillButton(
                text = "حفظ الفئة • Save",
                icon = Icons.Rounded.Save,
                onClick = {
                    if (name.isBlank()) {
                        errorText = "اسم الفئة مطلوب • Category name is required"
                    } else {
                        onSave(name, englishName, selectedIcon, selectedColor)
                    }
                },
                modifier = Modifier.testTag("dialog_cat_save_btn")
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = EquipColors.TextMuted)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDetailSheet(
    details: EquipmentDetails,
    departments: List<DepartmentSummary>,
    logs: List<EquipmentLogEntity>,
    onDismiss: () -> Unit,
    onUpdateStatus: (EquipmentStatus) -> Unit,
    onMoveDepartment: (Long) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val modalMaxWidth = androidx.compose.ui.res.dimensionResource(com.example.R.dimen.modal_max_width)
    val item = details.equipment
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = modalMaxWidth,
        containerColor = Color.White,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EquipColors.HeroCardGradient)
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.typeOrModel,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "SN: ${item.displaySerialNumber} • ${details.category.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EquipColors.TextOnVioletMuted
                        )
                    }
                    Row {
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "القسم الحالي: ${details.department.name}",
                        style = MaterialTheme.typography.titleSmall,
                        color = EquipColors.TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    StatusBadgeChip(status = item.status)
                }

                if (item.notes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EquipColors.SoftLilacSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = EquipColors.TextInk,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Change Status Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "تغيير الحالة • Change Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = EquipColors.TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EquipmentStatus.entries, key = { it.name }) { statusOption ->
                            CapsuleFilterChip(
                                label = "${statusOption.labelAr} • ${statusOption.labelFr}",
                                selected = item.status == statusOption,
                                onClick = { onUpdateStatus(statusOption) }
                            )
                        }
                    }
                }

                // Transfer Department Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "نقل إلى قسم آخر • Move Department",
                        style = MaterialTheme.typography.labelLarge,
                        color = EquipColors.TextInk,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(departments, key = { it.department.id }) { deptSummary ->
                            CapsuleFilterChip(
                                label = deptSummary.department.name,
                                selected = item.departmentId == deptSummary.department.id,
                                leadingIcon = Icons.Rounded.Apartment,
                                onClick = { onMoveDepartment(deptSummary.department.id) }
                            )
                        }
                    }
                }

                // Audit Log Timeline
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = EquipColors.VioletPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "سجل الجهاز (${logs.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = EquipColors.TextInk,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    logs.forEach { log ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EquipColors.CanvasBg,
                            border = BorderStroke(1.dp, EquipColors.CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${log.actionType.labelAr} • ${log.actionType.labelEn}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EquipColors.TextInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = buildString {
                                            if (log.fromValue.isNotBlank()) append("${log.fromValue} → ")
                                            append(log.toValue)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EquipColors.TextMuted
                                    )
                                }
                                Text(
                                    text = dateFormatter.format(Date(log.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EquipColors.VioletPrimary
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDeleteClick,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, EquipColors.BrokenFg.copy(alpha = 0.4f)),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = EquipColors.BrokenFg
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "حذف الجهاز • Delete Equipment",
                        color = EquipColors.BrokenFg,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
