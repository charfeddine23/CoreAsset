package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val englishName: String = "",
    val iconKey: String = CategoryIconKey.DEVICE_OTHER.key,
    val colorHex: Long = 0xFF6C5CE7L,
    val isDefault: Boolean = false,
    val ownerScope: String = "guest_local",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "departments")
data class DepartmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val locationOrFloor: String = "",
    val responsibleContact: String = "",
    val ownerScope: String = "guest_local",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "equipment",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["departmentId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["serialNumber"], unique = true),
        Index(value = ["categoryId"]),
        Index(value = ["departmentId"]),
        Index(value = ["status"])
    ]
)
data class EquipmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val categoryId: Long,
    val departmentId: Long,
    val typeOrModel: String,
    val serialNumber: String,
    val displaySerialNumber: String = serialNumber,
    val status: EquipmentStatus = EquipmentStatus.OPERATIONAL,
    val notes: String = "",
    val ownerScope: String = "guest_local",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "equipment_logs",
    foreignKeys = [
        ForeignKey(
            entity = EquipmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["equipmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["equipmentId"])]
)
data class EquipmentLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val equipmentId: Long,
    val actionType: EquipmentActionType,
    val fromValue: String = "",
    val toValue: String = "",
    val note: String = "",
    val actorScope: String = "guest_local",
    val timestamp: Long = System.currentTimeMillis()
)

data class EquipmentDetails(
    @Embedded val equipment: EquipmentEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity,
    @Relation(
        parentColumn = "departmentId",
        entityColumn = "id"
    )
    val department: DepartmentEntity
)

data class CategorySummary(
    @Embedded val category: CategoryEntity,
    val totalCount: Int,
    val operationalCount: Int,
    val maintenanceCount: Int,
    val brokenCount: Int
)

data class DepartmentSummary(
    @Embedded val department: DepartmentEntity,
    val totalCount: Int,
    val operationalCount: Int,
    val maintenanceCount: Int,
    val brokenCount: Int,
    val stockCount: Int,
    val outOfServiceCount: Int
)
