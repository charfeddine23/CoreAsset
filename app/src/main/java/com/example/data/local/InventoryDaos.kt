package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY isDefault DESC, createdAt ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT c.*,
            COUNT(e.id) AS totalCount,
            SUM(CASE WHEN e.status = 'OPERATIONAL' THEN 1 ELSE 0 END) AS operationalCount,
            SUM(CASE WHEN e.status = 'MAINTENANCE' THEN 1 ELSE 0 END) AS maintenanceCount,
            SUM(CASE WHEN e.status = 'BROKEN' THEN 1 ELSE 0 END) AS brokenCount
        FROM categories c
        LEFT JOIN equipment e ON e.categoryId = c.id
        GROUP BY c.id
        ORDER BY c.isDefault DESC, c.createdAt ASC
        """
    )
    fun observeCategorySummaries(): Flow<List<CategorySummary>>

    @Query("SELECT * FROM categories ORDER BY isDefault DESC, createdAt ASC")
    suspend fun getAllSnapshot(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CategoryEntity?

    @Query("SELECT * FROM categories WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun getByName(name: String): CategoryEntity?

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countAll(): Int

    @Query("SELECT COUNT(*) FROM equipment WHERE categoryId = :categoryId")
    suspend fun getEquipmentCountForCategory(categoryId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(categories: List<CategoryEntity>): List<Long>

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface DepartmentDao {
    @Query("SELECT * FROM departments ORDER BY name ASC")
    fun observeAll(): Flow<List<DepartmentEntity>>

    @Query(
        """
        SELECT d.*,
            COUNT(e.id) AS totalCount,
            SUM(CASE WHEN e.status = 'OPERATIONAL' THEN 1 ELSE 0 END) AS operationalCount,
            SUM(CASE WHEN e.status = 'MAINTENANCE' THEN 1 ELSE 0 END) AS maintenanceCount,
            SUM(CASE WHEN e.status = 'BROKEN' THEN 1 ELSE 0 END) AS brokenCount,
            SUM(CASE WHEN e.status = 'STOCK' THEN 1 ELSE 0 END) AS stockCount,
            SUM(CASE WHEN e.status = 'OUT_OF_SERVICE' THEN 1 ELSE 0 END) AS outOfServiceCount
        FROM departments d
        LEFT JOIN equipment e ON e.departmentId = d.id
        GROUP BY d.id
        ORDER BY d.name ASC
        """
    )
    fun observeDepartmentSummaries(): Flow<List<DepartmentSummary>>

    @Query("SELECT * FROM departments ORDER BY name ASC")
    suspend fun getAllSnapshot(): List<DepartmentEntity>

    @Query("SELECT * FROM departments WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DepartmentEntity?

    @Query("SELECT * FROM departments WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun getByName(name: String): DepartmentEntity?

    @Query("SELECT COUNT(*) FROM departments")
    suspend fun countAll(): Int

    @Query("SELECT COUNT(*) FROM equipment WHERE departmentId = :departmentId")
    suspend fun getEquipmentCountForDepartment(departmentId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(department: DepartmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(departments: List<DepartmentEntity>): List<Long>

    @Update
    suspend fun update(department: DepartmentEntity)

    @Query("DELETE FROM departments WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface EquipmentDao {
    @Transaction
    @Query("SELECT * FROM equipment ORDER BY updatedAt DESC")
    fun observeAllEquipmentDetails(): Flow<List<EquipmentDetails>>

    @Transaction
    @Query(
        """
        SELECT * FROM equipment
        WHERE (:departmentId IS NULL OR departmentId = :departmentId)
          AND (:categoryId IS NULL OR categoryId = :categoryId)
          AND (:status IS NULL OR status = :status)
          AND (
              :query = ''
              OR LOWER(typeOrModel) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(serialNumber) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(displaySerialNumber) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(notes) LIKE '%' || LOWER(:query) || '%'
          )
        ORDER BY updatedAt DESC
        """
    )
    fun observeFilteredEquipment(
        departmentId: Long?,
        categoryId: Long?,
        status: EquipmentStatus?,
        query: String
    ): Flow<List<EquipmentDetails>>

    @Query("SELECT * FROM equipment ORDER BY createdAt ASC")
    suspend fun getAllSnapshot(): List<EquipmentEntity>

    @Query("SELECT * FROM equipment WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): EquipmentEntity?

    @Transaction
    @Query("SELECT * FROM equipment WHERE id = :id LIMIT 1")
    fun observeDetailsById(id: Long): Flow<EquipmentDetails?>

    @Query(
        """
        SELECT * FROM equipment
        WHERE LOWER(TRIM(serialNumber)) = LOWER(TRIM(:serialNumber))
           OR LOWER(TRIM(displaySerialNumber)) = LOWER(TRIM(:serialNumber))
        LIMIT 1
        """
    )
    suspend fun getBySerialNumber(serialNumber: String): EquipmentEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(equipment: EquipmentEntity): Long

    @Update
    suspend fun update(equipment: EquipmentEntity)

    @Query("DELETE FROM equipment WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE equipment SET ownerScope = :newOwnerScope WHERE ownerScope = :oldOwnerScope")
    suspend fun migrateOwnerScope(oldOwnerScope: String, newOwnerScope: String)
}

@Dao
interface EquipmentLogDao {
    @Query("SELECT * FROM equipment_logs WHERE equipmentId = :equipmentId ORDER BY timestamp DESC")
    fun observeLogsForEquipment(equipmentId: Long): Flow<List<EquipmentLogEntity>>

    @Query("SELECT * FROM equipment_logs ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentLogs(limit: Int = 50): Flow<List<EquipmentLogEntity>>

    @Query("SELECT * FROM equipment_logs ORDER BY timestamp ASC")
    suspend fun getAllSnapshot(): List<EquipmentLogEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(log: EquipmentLogEntity): Long
}
