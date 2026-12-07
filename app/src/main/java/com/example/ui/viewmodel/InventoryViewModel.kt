package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.auth.SessionManager
import com.example.data.local.CategoryEntity
import com.example.data.local.CategoryIconKey
import com.example.data.local.CategorySummary
import com.example.data.local.DepartmentSummary
import com.example.data.local.EquipmentDetails
import com.example.data.local.EquipmentEntity
import com.example.data.local.EquipmentLogEntity
import com.example.data.local.EquipmentStatus
import com.example.data.repository.InventoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InventoryFilterState(
    val selectedDepartmentId: Long? = null,
    val selectedCategoryId: Long? = null,
    val selectedStatus: EquipmentStatus? = null,
    val searchQuery: String = ""
)

data class InventoryModalState(
    val showAddEquipmentSheet: Boolean = false,
    val editingEquipment: EquipmentEntity? = null,
    val preselectedCategoryId: Long? = null,
    val preselectedDepartmentId: Long? = null,
    val showAddDepartmentDialog: Boolean = false,
    val showAddCategoryDialog: Boolean = false,
    val selectedEquipmentDetailId: Long? = null,
    val feedbackMessage: String? = null,
    val isErrorFeedback: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModel(
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _filterState = MutableStateFlow(InventoryFilterState())
    val filterState: StateFlow<InventoryFilterState> = _filterState.asStateFlow()

    private val _modalState = MutableStateFlow(InventoryModalState())
    val modalState: StateFlow<InventoryModalState> = _modalState.asStateFlow()

    val categories: StateFlow<List<CategorySummary>> = repository.categorySummariesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val departments: StateFlow<List<DepartmentSummary>> = repository.departmentSummariesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEquipment: StateFlow<List<EquipmentDetails>> = repository.allEquipmentFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<EquipmentLogEntity>> = repository.recentLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredEquipment: StateFlow<List<EquipmentDetails>> = _filterState
        .flatMapLatest { filter ->
            repository.observeFilteredEquipment(
                departmentId = filter.selectedDepartmentId,
                categoryId = filter.selectedCategoryId,
                status = filter.selectedStatus,
                query = filter.searchQuery
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedEquipmentDetail: StateFlow<EquipmentDetails?> = _modalState
        .flatMapLatest { modal ->
            val id = modal.selectedEquipmentDetailId
            if (id == null) flowOf(null) else repository.observeEquipmentDetails(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedEquipmentLogs: StateFlow<List<EquipmentLogEntity>> = _modalState
        .flatMapLatest { modal ->
            val id = modal.selectedEquipmentDetailId
            if (id == null) flowOf(emptyList()) else repository.observeLogsForEquipment(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homeCategoryEquipment: StateFlow<List<EquipmentDetails>> = combine(
        allEquipment,
        _filterState
    ) { items, filter ->
        items.filter { item ->
            val matchesCategory = filter.selectedCategoryId == null || item.equipment.categoryId == filter.selectedCategoryId
            val matchesStatus = filter.selectedStatus == null || item.equipment.status == filter.selectedStatus
            val q = filter.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.equipment.typeOrModel.contains(q, ignoreCase = true) ||
                item.equipment.serialNumber.contains(q, ignoreCase = true) ||
                item.department.name.contains(q, ignoreCase = true)
            matchesCategory && matchesStatus && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
        }
    }

    fun selectDepartmentFilter(departmentId: Long?) {
        _filterState.update { it.copy(selectedDepartmentId = departmentId) }
    }

    fun selectCategoryFilter(categoryId: Long?) {
        _filterState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun selectStatusFilter(status: EquipmentStatus?) {
        _filterState.update { it.copy(selectedStatus = status) }
    }

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(searchQuery = query) }
    }

    fun clearAllFilters() {
        _filterState.value = InventoryFilterState()
    }

    fun openAddEquipmentSheet(
        preselectedCategoryId: Long? = null,
        preselectedDepartmentId: Long? = null
    ) {
        _modalState.update {
            it.copy(
                showAddEquipmentSheet = true,
                editingEquipment = null,
                preselectedCategoryId = preselectedCategoryId,
                preselectedDepartmentId = preselectedDepartmentId
            )
        }
    }

    fun openEditEquipmentSheet(equipment: EquipmentEntity) {
        _modalState.update {
            it.copy(
                showAddEquipmentSheet = true,
                editingEquipment = equipment,
                preselectedCategoryId = equipment.categoryId,
                preselectedDepartmentId = equipment.departmentId
            )
        }
    }

    fun closeAddEquipmentSheet() {
        _modalState.update {
            it.copy(
                showAddEquipmentSheet = false,
                editingEquipment = null
            )
        }
    }

    fun openAddDepartmentDialog() {
        _modalState.update { it.copy(showAddDepartmentDialog = true) }
    }

    fun closeAddDepartmentDialog() {
        _modalState.update { it.copy(showAddDepartmentDialog = false) }
    }

    fun openAddCategoryDialog() {
        _modalState.update { it.copy(showAddCategoryDialog = true) }
    }

    fun closeAddCategoryDialog() {
        _modalState.update { it.copy(showAddCategoryDialog = false) }
    }

    fun openEquipmentDetail(equipmentId: Long) {
        _modalState.update { it.copy(selectedEquipmentDetailId = equipmentId) }
    }

    fun closeEquipmentDetail() {
        _modalState.update { it.copy(selectedEquipmentDetailId = null) }
    }

    fun clearFeedback() {
        _modalState.update { it.copy(feedbackMessage = null, isErrorFeedback = false) }
    }

    fun addCategory(
        name: String,
        englishName: String,
        iconKey: CategoryIconKey,
        colorHex: Long
    ) {
        viewModelScope.launch {
            val ownerScope = sessionManager.sessionState.value.activeOwnerScope
            val result = repository.addCategory(name, englishName, iconKey, colorHex, ownerScope)
            result.fold(
                onSuccess = {
                    _modalState.update { it.copy(showAddCategoryDialog = false) }
                    showSuccess("تمت إضافة الفئة ($name) • Category added")
                },
                onFailure = { err ->
                    showError(err.message ?: "تعذر إضافة الفئة")
                }
            )
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            val result = repository.deleteCategory(category.id)
            result.fold(
                onSuccess = {
                    if (_filterState.value.selectedCategoryId == category.id) {
                        selectCategoryFilter(null)
                    }
                    showSuccess("تم حذف الفئة (${category.name}) • Category deleted")
                },
                onFailure = { err ->
                    showError(err.message ?: "تعذر حذف الفئة")
                }
            )
        }
    }

    fun addDepartment(
        name: String,
        locationOrFloor: String,
        responsibleContact: String,
        onCreated: ((Long) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val ownerScope = sessionManager.sessionState.value.activeOwnerScope
            val result = repository.addDepartment(name, locationOrFloor, responsibleContact, ownerScope)
            result.fold(
                onSuccess = { dept ->
                    _modalState.update { it.copy(showAddDepartmentDialog = false) }
                    showSuccess("تمت إضافة القسم (${dept.name}) • Department added")
                    onCreated?.invoke(dept.id)
                },
                onFailure = { err ->
                    showError(err.message ?: "تعذر إضافة القسم")
                }
            )
        }
    }

    fun deleteDepartment(departmentId: Long, name: String) {
        viewModelScope.launch {
            val result = repository.deleteDepartment(departmentId)
            result.fold(
                onSuccess = {
                    if (_filterState.value.selectedDepartmentId == departmentId) {
                        selectDepartmentFilter(null)
                    }
                    showSuccess("تم حذف القسم ($name) • Department deleted")
                },
                onFailure = { err ->
                    showError(err.message ?: "تعذر حذف القسم")
                }
            )
        }
    }

    fun saveEquipment(
        editingId: Long?,
        categoryId: Long,
        departmentId: Long,
        typeOrModel: String,
        serialNumber: String,
        status: EquipmentStatus,
        notes: String
    ) {
        viewModelScope.launch {
            val ownerScope = sessionManager.sessionState.value.activeOwnerScope
            val result = if (editingId == null) {
                repository.addEquipment(
                    categoryId = categoryId,
                    departmentId = departmentId,
                    typeOrModel = typeOrModel,
                    serialNumber = serialNumber,
                    status = status,
                    notes = notes,
                    ownerScope = ownerScope
                ).map { Unit }
            } else {
                repository.updateEquipmentDetails(
                    equipmentId = editingId,
                    categoryId = categoryId,
                    departmentId = departmentId,
                    typeOrModel = typeOrModel,
                    serialNumber = serialNumber,
                    status = status,
                    notes = notes,
                    actorScope = ownerScope
                )
            }
            result.fold(
                onSuccess = {
                    closeAddEquipmentSheet()
                    showSuccess(
                        if (editingId == null) "تم حفظ الجهاز بنجاح • Equipment saved"
                        else "تم تحديث بيانات الجهاز • Equipment updated"
                    )
                },
                onFailure = { err ->
                    showError(err.message ?: "تعذر حفظ الجهاز")
                }
            )
        }
    }

    fun updateStatus(equipmentId: Long, newStatus: EquipmentStatus, note: String = "") {
        viewModelScope.launch {
            val actor = sessionManager.sessionState.value.activeOwnerScope
            repository.updateEquipmentStatus(equipmentId, newStatus, note, actor).fold(
                onSuccess = { showSuccess("تم تحديث الحالة إلى ${newStatus.labelAr} • Status updated") },
                onFailure = { err -> showError(err.message ?: "تعذر تحديث الحالة") }
            )
        }
    }

    fun moveDepartment(equipmentId: Long, targetDepartmentId: Long, note: String = "") {
        viewModelScope.launch {
            val actor = sessionManager.sessionState.value.activeOwnerScope
            repository.moveEquipmentToDepartment(equipmentId, targetDepartmentId, note, actor).fold(
                onSuccess = { showSuccess("تم نقل الجهاز بنجاح • Department updated") },
                onFailure = { err -> showError(err.message ?: "تعذر نقل الجهاز") }
            )
        }
    }

    fun deleteEquipment(equipmentId: Long) {
        viewModelScope.launch {
            repository.deleteEquipment(equipmentId).fold(
                onSuccess = {
                    closeEquipmentDetail()
                    showSuccess("تم حذف الجهاز • Equipment deleted")
                },
                onFailure = { err -> showError(err.message ?: "تعذر حذف الجهاز") }
            )
        }
    }

    suspend fun exportJsonBackup(): String = repository.exportInventoryToJson()

    fun importJsonBackup(jsonContent: String) {
        viewModelScope.launch {
            val ownerScope = sessionManager.sessionState.value.activeOwnerScope
            repository.importInventoryFromJson(jsonContent, ownerScope).fold(
                onSuccess = { summary ->
                    showSuccess(
                        "تم الاستيراد: ${summary.equipmentImported} جهاز، ${summary.departmentsImported} قسم • Imported successfully"
                    )
                },
                onFailure = { err ->
                    showError("ملف غير صالح • Invalid backup file: ${err.message}")
                }
            )
        }
    }

    fun importXlsxWorkbook(inputStream: java.io.InputStream) {
        viewModelScope.launch {
            val ownerScope = sessionManager.sessionState.value.activeOwnerScope
            repository.importFromXlsx(inputStream, ownerScope).fold(
                onSuccess = { summary ->
                    showSuccess(
                        "تم استيراد Excel: ${summary.equipmentImported} جهاز، ${summary.departmentsImported} مستفيد • XLSX Imported"
                    )
                },
                onFailure = { err ->
                    showError("تعذر قراءة ملف Excel • XLSX Import failed: ${err.message}")
                }
            )
        }
    }

    private fun showSuccess(msg: String) {
        _modalState.update { it.copy(feedbackMessage = msg, isErrorFeedback = false) }
    }

    private fun showError(msg: String) {
        _modalState.update { it.copy(feedbackMessage = msg, isErrorFeedback = true) }
    }

    class Factory(
        private val repository: InventoryRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return InventoryViewModel(repository, sessionManager) as T
        }
    }
}
