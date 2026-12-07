package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        CategoryEntity::class,
        DepartmentEntity::class,
        EquipmentEntity::class,
        EquipmentLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun departmentDao(): DepartmentDao
    abstract fun equipmentDao(): EquipmentDao
    abstract fun equipmentLogDao(): EquipmentLogDao

    companion object {
        const val DATABASE_NAME = "equipvault_inventory.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): AppDatabase {
            val callbackScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                appContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        callbackScope.launch {
                            INSTANCE?.let { database ->
                                if (database.categoryDao().countAll() == 0) {
                                    database.categoryDao().insertAll(SeedData.defaultCategories)
                                }
                                if (database.departmentDao().countAll() == 0) {
                                    database.departmentDao().insertAll(SeedData.defaultDepartments)
                                }
                            }
                        }
                    }
                })
                .build()
        }
    }
}
