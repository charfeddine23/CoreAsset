package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.CategoryEntity
import com.example.data.local.CategoryIconKey
import com.example.data.local.CategorySummary
import com.example.data.local.DepartmentEntity
import com.example.data.local.DepartmentSummary
import com.example.data.local.EquipmentActionType
import com.example.data.local.EquipmentDetails
import com.example.data.local.EquipmentEntity
import com.example.data.local.EquipmentLogEntity
import com.example.data.local.EquipmentStatus
import com.example.data.local.SeedData
import com.example.data.local.XlsxInventoryImporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream

data class ImportSummary(
    val categoriesImported: Int,
    val departmentsImported: Int,
    val equipmentImported: Int
)

class InventoryRepository(
    private val database: AppDatabase
) {
    private val categoryDao = database.categoryDao()
    private val departmentDao = database.departmentDao()
    private val equipmentDao = database.equipmentDao()
    private val logDao = database.equipmentLogDao()

    val categoriesFlow: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val categorySummariesFlow: Flow<List<CategorySummary>> = categoryDao.observeCategorySummaries()
    val departmentsFlow: Flow<List<DepartmentEntity>> = departmentDao.observeAll()
    val departmentSummariesFlow: Flow<List<DepartmentSummary>> = departmentDao.observeDepartmentSummaries()
    val allEquipmentFlow: Flow<List<EquipmentDetails>> = equipmentDao.observeAllEquipmentDetails()
    val recentLogsFlow: Flow<List<EquipmentLogEntity>> = logDao.observeRecentLogs(50)

    fun observeFilteredEquipment(
        departmentId: Long?,
        categoryId: Long?,
        status: EquipmentStatus?,
        query: String
    ): Flow<List<EquipmentDetails>> = equipmentDao.observeFilteredEquipment(
        departmentId = departmentId,
        categoryId = categoryId,
        status = status,
        query = query.trim()
    )

    fun observeEquipmentDetails(equipmentId: Long): Flow<EquipmentDetails?> =
        equipmentDao.observeDetailsById(equipmentId)

    fun observeLogsForEquipment(equipmentId: Long): Flow<List<EquipmentLogEntity>> =
        logDao.observeLogsForEquipment(equipmentId)

    suspend fun ensureSeedData() = withContext(Dispatchers.IO) {
        if (categoryDao.countAll() == 0) {
            categoryDao.insertAll(SeedData.defaultCategories)
        }
        if (departmentDao.countAll() == 0) {
            departmentDao.insertAll(SeedData.defaultDepartments)
        }
    }

    suspend fun addCategory(
        name: String,
        englishName: String,
        iconKey: CategoryIconKey,
        colorHex: Long,
        ownerScope: String
    ): Result<CategoryEntity> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("اسم الفئة مطلوب • Category name is required"))
        }
        val existing = categoryDao.getByName(cleanName)
        if (existing != null) {
            return@withContext Result.failure(IllegalArgumentException("هذه الفئة موجودة مسبقاً • Category already exists"))
        }
        val entity = CategoryEntity(
            name = cleanName,
            englishName = englishName.trim(),
            iconKey = iconKey.key,
            colorHex = colorHex,
            isDefault = false,
            ownerScope = ownerScope
        )
        val id = categoryDao.insert(entity)
        Result.success(entity.copy(id = id))
    }

    suspend fun deleteCategory(categoryId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val count = categoryDao.getEquipmentCountForCategory(categoryId)
        if (count > 0) {
            return@withContext Result.failure(
                IllegalStateException("لا يمكن حذف فئة تحتوي على $count أجهزة • Cannot delete category owning $count item(s)")
            )
        }
        categoryDao.deleteById(categoryId)
        Result.success(Unit)
    }

    suspend fun addDepartment(
        name: String,
        locationOrFloor: String,
        responsibleContact: String,
        ownerScope: String
    ): Result<DepartmentEntity> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("اسم القسم مطلوب • Department name is required"))
        }
        val existing = departmentDao.getByName(cleanName)
        if (existing != null) {
            return@withContext Result.failure(IllegalArgumentException("هذا القسم موجود مسبقاً • Department already exists"))
        }
        val entity = DepartmentEntity(
            name = cleanName,
            locationOrFloor = locationOrFloor.trim(),
            responsibleContact = responsibleContact.trim(),
            ownerScope = ownerScope
        )
        val id = departmentDao.insert(entity)
        Result.success(entity.copy(id = id))
    }

    suspend fun deleteDepartment(departmentId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        val count = departmentDao.getEquipmentCountForDepartment(departmentId)
        if (count > 0) {
            return@withContext Result.failure(
                IllegalStateException("لا يمكن حذف قسم يحتوي على $count أجهزة • Cannot delete department owning $count item(s)")
            )
        }
        departmentDao.deleteById(departmentId)
        Result.success(Unit)
    }

    suspend fun addEquipment(
        categoryId: Long,
        departmentId: Long,
        typeOrModel: String,
        serialNumber: String,
        status: EquipmentStatus,
        notes: String,
        ownerScope: String
    ): Result<EquipmentEntity> = withContext(Dispatchers.IO) {
        val cleanModel = typeOrModel.trim()
        val cleanSerial = serialNumber.trim()
        if (cleanModel.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("النوع / الموديل مطلوب • Type / Model is required"))
        }
        if (cleanSerial.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("الرقم التسلسلي مطلوب • Serial Number is required"))
        }
        val existingSerial = equipmentDao.getBySerialNumber(cleanSerial)
        if (existingSerial != null) {
            return@withContext Result.failure(
                IllegalArgumentException("الرقم التسلسلي مسجل مسبقاً (${existingSerial.typeOrModel}) • Duplicate Serial Number")
            )
        }
        val category = categoryDao.getById(categoryId)
            ?: return@withContext Result.failure(IllegalArgumentException("الفئة غير صالحة • Invalid category"))
        val department = departmentDao.getById(departmentId)
            ?: return@withContext Result.failure(IllegalArgumentException("القسم غير صالح • Invalid department"))

        val now = System.currentTimeMillis()
        val inserted = database.withTransaction {
            val entity = EquipmentEntity(
                categoryId = category.id,
                departmentId = department.id,
                typeOrModel = cleanModel,
                serialNumber = cleanSerial,
                displaySerialNumber = cleanSerial,
                status = status,
                notes = notes.trim(),
                ownerScope = ownerScope,
                createdAt = now,
                updatedAt = now
            )
            val id = equipmentDao.insert(entity)
            logDao.insert(
                EquipmentLogEntity(
                    equipmentId = id,
                    actionType = EquipmentActionType.CREATED,
                    fromValue = "",
                    toValue = "${department.name} • ${status.bilingualLabel()}",
                    note = "SN: $cleanSerial",
                    actorScope = ownerScope,
                    timestamp = now
                )
            )
            entity.copy(id = id)
        }
        Result.success(inserted)
    }

    suspend fun updateEquipmentStatus(
        equipmentId: Long,
        newStatus: EquipmentStatus,
        note: String = "",
        actorScope: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val existing = equipmentDao.getById(equipmentId)
            ?: return@withContext Result.failure(IllegalArgumentException("الجهاز غير موجود • Equipment not found"))
        if (existing.status == newStatus && note.isBlank()) {
            return@withContext Result.success(Unit)
        }
        val now = System.currentTimeMillis()
        database.withTransaction {
            equipmentDao.update(
                existing.copy(
                    status = newStatus,
                    updatedAt = now
                )
            )
            logDao.insert(
                EquipmentLogEntity(
                    equipmentId = existing.id,
                    actionType = EquipmentActionType.STATUS_CHANGED,
                    fromValue = existing.status.bilingualLabel(),
                    toValue = newStatus.bilingualLabel(),
                    note = note.trim(),
                    actorScope = actorScope,
                    timestamp = now
                )
            )
        }
        Result.success(Unit)
    }

    suspend fun moveEquipmentToDepartment(
        equipmentId: Long,
        targetDepartmentId: Long,
        note: String = "",
        actorScope: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val existing = equipmentDao.getById(equipmentId)
            ?: return@withContext Result.failure(IllegalArgumentException("الجهاز غير موجود • Equipment not found"))
        if (existing.departmentId == targetDepartmentId) {
            return@withContext Result.success(Unit)
        }
        val fromDept = departmentDao.getById(existing.departmentId)?.name ?: "#${existing.departmentId}"
        val toDept = departmentDao.getById(targetDepartmentId)?.name
            ?: return@withContext Result.failure(IllegalArgumentException("القسم الهدف غير موجود • Target department not found"))

        val now = System.currentTimeMillis()
        database.withTransaction {
            equipmentDao.update(
                existing.copy(
                    departmentId = targetDepartmentId,
                    updatedAt = now
                )
            )
            logDao.insert(
                EquipmentLogEntity(
                    equipmentId = existing.id,
                    actionType = EquipmentActionType.MOVED_DEPARTMENT,
                    fromValue = fromDept,
                    toValue = toDept,
                    note = note.trim(),
                    actorScope = actorScope,
                    timestamp = now
                )
            )
        }
        Result.success(Unit)
    }

    suspend fun updateEquipmentDetails(
        equipmentId: Long,
        categoryId: Long,
        departmentId: Long,
        typeOrModel: String,
        serialNumber: String,
        status: EquipmentStatus,
        notes: String,
        actorScope: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val existing = equipmentDao.getById(equipmentId)
            ?: return@withContext Result.failure(IllegalArgumentException("الجهاز غير موجود • Equipment not found"))
        val cleanModel = typeOrModel.trim()
        val cleanSerial = serialNumber.trim()
        if (cleanModel.isBlank() || cleanSerial.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("الموديل والرقم التسلسلي مطلوبان • Model and Serial Number are required"))
        }
        val conflict = equipmentDao.getBySerialNumber(cleanSerial)
        if (conflict != null && conflict.id != equipmentId) {
            return@withContext Result.failure(IllegalArgumentException("الرقم التسلسلي مستخدم لجهاز آخر • Duplicate Serial Number"))
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            if (existing.status != status) {
                logDao.insert(
                    EquipmentLogEntity(
                        equipmentId = existing.id,
                        actionType = EquipmentActionType.STATUS_CHANGED,
                        fromValue = existing.status.bilingualLabel(),
                        toValue = status.bilingualLabel(),
                        note = notes.trim(),
                        actorScope = actorScope,
                        timestamp = now
                    )
                )
            }
            if (existing.departmentId != departmentId) {
                val fromName = departmentDao.getById(existing.departmentId)?.name ?: ""
                val toName = departmentDao.getById(departmentId)?.name ?: ""
                logDao.insert(
                    EquipmentLogEntity(
                        equipmentId = existing.id,
                        actionType = EquipmentActionType.MOVED_DEPARTMENT,
                        fromValue = fromName,
                        toValue = toName,
                        note = notes.trim(),
                        actorScope = actorScope,
                        timestamp = now
                    )
                )
            }
            if (existing.status == status && existing.departmentId == departmentId) {
                logDao.insert(
                    EquipmentLogEntity(
                        equipmentId = existing.id,
                        actionType = EquipmentActionType.UPDATED,
                        fromValue = existing.typeOrModel,
                        toValue = cleanModel,
                        note = notes.trim(),
                        actorScope = actorScope,
                        timestamp = now
                    )
                )
            }
            equipmentDao.update(
                existing.copy(
                    categoryId = categoryId,
                    departmentId = departmentId,
                    typeOrModel = cleanModel,
                    serialNumber = cleanSerial,
                    displaySerialNumber = cleanSerial,
                    status = status,
                    notes = notes.trim(),
                    updatedAt = now
                )
            )
        }
        Result.success(Unit)
    }

    suspend fun deleteEquipment(equipmentId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        equipmentDao.deleteById(equipmentId)
        Result.success(Unit)
    }

    suspend fun migrateGuestScopeToUser(newOwnerScope: String) = withContext(Dispatchers.IO) {
        equipmentDao.migrateOwnerScope("guest_local", newOwnerScope)
    }

    suspend fun importFromXlsx(
        inputStream: InputStream,
        ownerScope: String
    ): Result<ImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val rows = XlsxInventoryImporter.parseXlsx(inputStream)
            require(rows.isNotEmpty()) { "لم يتم العثور على صفوف صالحة في الملف • No rows found in XLSX" }

            var categoriesAdded = 0
            var departmentsAdded = 0
            var equipmentAdded = 0

            database.withTransaction {
                ensureSeedData()

                for (row in rows) {
                    val existingCategory = categoryDao.getByName(row.categoryName)
                    val categoryId = if (existingCategory != null) {
                        existingCategory.id
                    } else {
                        categoriesAdded++
                        categoryDao.insert(
                            CategoryEntity(
                                name = row.categoryName,
                                englishName = "",
                                iconKey = CategoryIconKey.DEVICE_OTHER.key,
                                colorHex = 0xFF6C5CE7L,
                                isDefault = false,
                                ownerScope = ownerScope
                            )
                        )
                    }

                    val existingDept = departmentDao.getByName(row.beneficiary)
                    val departmentId = if (existingDept != null) {
                        existingDept.id
                    } else {
                        departmentsAdded++
                        departmentDao.insert(
                            DepartmentEntity(
                                name = row.beneficiary,
                                ownerScope = ownerScope
                            )
                        )
                    }

                    if (equipmentDao.getBySerialNumber(row.uniqueSerialKey) == null) {
                        val newEquipId = equipmentDao.insert(
                            EquipmentEntity(
                                categoryId = categoryId,
                                departmentId = departmentId,
                                typeOrModel = row.designation,
                                serialNumber = row.uniqueSerialKey,
                                displaySerialNumber = row.rawSerialNumber,
                                status = row.status,
                                ownerScope = ownerScope
                            )
                        )
                        logDao.insert(
                            EquipmentLogEntity(
                                equipmentId = newEquipId,
                                actionType = EquipmentActionType.CREATED,
                                fromValue = "",
                                toValue = "${row.beneficiary} • ${row.status.bilingualLabel()}",
                                note = "Imported XLSX • SN: ${row.rawSerialNumber}",
                                actorScope = ownerScope
                            )
                        )
                        equipmentAdded++
                    }
                }
            }

            ImportSummary(
                categoriesImported = categoriesAdded,
                departmentsImported = departmentsAdded,
                equipmentImported = equipmentAdded
            )
        }
    }

    suspend fun exportInventoryToJson(): String = withContext(Dispatchers.IO) {
        val categories = categoryDao.getAllSnapshot()
        val departments = departmentDao.getAllSnapshot()
        val equipment = equipmentDao.getAllSnapshot()
        val logs = logDao.getAllSnapshot()

        val root = JSONObject().apply {
            put("app", "CoreAsset")
            put("schemaVersion", 1)
            put("exportedAt", System.currentTimeMillis())

            put("categories", JSONArray().apply {
                categories.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("englishName", c.englishName)
                        put("iconKey", c.iconKey)
                        put("colorHex", c.colorHex)
                        put("isDefault", c.isDefault)
                        put("ownerScope", c.ownerScope)
                        put("createdAt", c.createdAt)
                    })
                }
            })

            put("departments", JSONArray().apply {
                departments.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id)
                        put("name", d.name)
                        put("locationOrFloor", d.locationOrFloor)
                        put("responsibleContact", d.responsibleContact)
                        put("ownerScope", d.ownerScope)
                        put("createdAt", d.createdAt)
                    })
                }
            })

            put("equipment", JSONArray().apply {
                equipment.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("categoryId", e.categoryId)
                        put("departmentId", e.departmentId)
                        put("typeOrModel", e.typeOrModel)
                        put("serialNumber", e.serialNumber)
                        put("displaySerialNumber", e.displaySerialNumber)
                        put("status", e.status.name)
                        put("notes", e.notes)
                        put("ownerScope", e.ownerScope)
                        put("createdAt", e.createdAt)
                        put("updatedAt", e.updatedAt)
                    })
                }
            })

            put("logs", JSONArray().apply {
                logs.forEach { l ->
                    put(JSONObject().apply {
                        put("equipmentId", l.equipmentId)
                        put("actionType", l.actionType.name)
                        put("fromValue", l.fromValue)
                        put("toValue", l.toValue)
                        put("note", l.note)
                        put("actorScope", l.actorScope)
                        put("timestamp", l.timestamp)
                    })
                }
            })
        }
        root.toString(2)
    }

    suspend fun importInventoryFromJson(
        jsonString: String,
        ownerScope: String
    ): Result<ImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonString)
            val catArray = root.optJSONArray("categories") ?: JSONArray()
            val deptArray = root.optJSONArray("departments") ?: JSONArray()
            val equipArray = root.optJSONArray("equipment") ?: JSONArray()

            var categoriesAdded = 0
            var departmentsAdded = 0
            var equipmentAdded = 0

            database.withTransaction {
                if (categoryDao.countAll() == 0) {
                    categoryDao.insertAll(SeedData.defaultCategories)
                }

                val categoryIdMap = mutableMapOf<Long, Long>()
                for (i in 0 until catArray.length()) {
                    val obj = catArray.getJSONObject(i)
                    val oldId = obj.getLong("id")
                    val name = obj.getString("name").trim()
                    val existing = categoryDao.getByName(name)
                    if (existing != null) {
                        categoryIdMap[oldId] = existing.id
                    } else {
                        val newId = categoryDao.insert(
                            CategoryEntity(
                                name = name,
                                englishName = obj.optString("englishName", ""),
                                iconKey = obj.optString("iconKey", CategoryIconKey.DEVICE_OTHER.key),
                                colorHex = obj.optLong("colorHex", 0xFF6C5CE7L),
                                isDefault = obj.optBoolean("isDefault", false),
                                ownerScope = obj.optString("ownerScope", ownerScope),
                                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                        categoryIdMap[oldId] = newId
                        categoriesAdded++
                    }
                }

                val deptIdMap = mutableMapOf<Long, Long>()
                for (i in 0 until deptArray.length()) {
                    val obj = deptArray.getJSONObject(i)
                    val oldId = obj.getLong("id")
                    val name = obj.getString("name").trim()
                    val existing = departmentDao.getByName(name)
                    if (existing != null) {
                        deptIdMap[oldId] = existing.id
                    } else {
                        val newId = departmentDao.insert(
                            DepartmentEntity(
                                name = name,
                                locationOrFloor = obj.optString("locationOrFloor", ""),
                                responsibleContact = obj.optString("responsibleContact", ""),
                                ownerScope = obj.optString("ownerScope", ownerScope),
                                createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                            )
                        )
                        deptIdMap[oldId] = newId
                        departmentsAdded++
                    }
                }

                val fallbackCategory = categoryDao.getAllSnapshot().firstOrNull()
                for (i in 0 until equipArray.length()) {
                    val obj = equipArray.getJSONObject(i)
                    val serial = obj.getString("serialNumber").trim()
                    if (serial.isBlank() || equipmentDao.getBySerialNumber(serial) != null) {
                        continue
                    }
                    val displaySerial = obj.optString("displaySerialNumber", serial).ifBlank { serial }
                    val mappedCatId = categoryIdMap[obj.getLong("categoryId")] ?: fallbackCategory?.id ?: continue
                    val mappedDeptId = deptIdMap[obj.getLong("departmentId")] ?: continue
                    val status = EquipmentStatus.entries.firstOrNull {
                        it.name == obj.optString("status")
                    } ?: EquipmentStatus.OPERATIONAL

                    val newEquipId = equipmentDao.insert(
                        EquipmentEntity(
                            categoryId = mappedCatId,
                            departmentId = mappedDeptId,
                            typeOrModel = obj.getString("typeOrModel").trim(),
                            serialNumber = serial,
                            displaySerialNumber = displaySerial,
                            status = status,
                            notes = obj.optString("notes", ""),
                            ownerScope = obj.optString("ownerScope", ownerScope),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                    logDao.insert(
                        EquipmentLogEntity(
                            equipmentId = newEquipId,
                            actionType = EquipmentActionType.CREATED,
                            fromValue = "",
                            toValue = "Imported JSON",
                            note = "SN: $displaySerial",
                            actorScope = ownerScope,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    equipmentAdded++
                }
            }

            ImportSummary(
                categoriesImported = categoriesAdded,
                departmentsImported = departmentsAdded,
                equipmentImported = equipmentAdded
            )
        }
    }
}
