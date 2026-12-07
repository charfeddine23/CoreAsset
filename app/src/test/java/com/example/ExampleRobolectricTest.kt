package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.auth.LocalGuestAuthRepository
import com.example.data.auth.SessionState
import com.example.data.local.AppDatabase
import com.example.data.local.CategoryIconKey
import com.example.data.local.EquipmentStatus
import com.example.data.repository.InventoryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var repository: InventoryRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = InventoryRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read app name string from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("CoreAsset", appName)
    }

    @Test
    fun `seed data populates 9 categories and Non assigne department`() = runTest {
        repository.ensureSeedData()
        val categories = repository.categoriesFlow.first()
        val departments = repository.departmentsFlow.first()

        assertEquals(9, categories.size)
        assertTrue(categories.any { it.name == "UNITE CENTRAL" })
        assertTrue(categories.any { it.name == "Ecran" })
        assertTrue(categories.any { it.name == "IMPRIMANT" })
        assertTrue(departments.any { it.name == "Non assigné" })
    }

    @Test
    fun `duplicate serial number is rejected and category with equipment cannot be deleted`() = runTest {
        repository.ensureSeedData()
        val categories = repository.categoriesFlow.first()
        val catId = categories.first().id
        val dept = repository.addDepartment("المالية", "Floor 2", "Ahmed", "guest_local").getOrThrow()

        val created = repository.addEquipment(
            categoryId = catId,
            departmentId = dept.id,
            typeOrModel = "Dell OptiPlex 7090",
            serialNumber = "SN-9001",
            status = EquipmentStatus.OPERATIONAL,
            notes = "16GB RAM",
            ownerScope = "guest_local"
        )
        assertTrue(created.isSuccess)

        val duplicate = repository.addEquipment(
            categoryId = catId,
            departmentId = dept.id,
            typeOrModel = "HP ProDesk",
            serialNumber = "sn-9001",
            status = EquipmentStatus.STOCK,
            notes = "",
            ownerScope = "guest_local"
        )
        assertTrue(duplicate.isFailure)

        val deleteCat = repository.deleteCategory(catId)
        assertTrue(deleteCat.isFailure)

        val customCat = repository.addCategory(
            name = "راوتر",
            englishName = "Router",
            iconKey = CategoryIconKey.ROUTER,
            colorHex = 0xFF6C5CE7L,
            ownerScope = "guest_local"
        ).getOrThrow()
        assertTrue(repository.deleteCategory(customCat.id).isSuccess)
    }

    @Test
    fun `moving department and exporting json records log and preserves data`() = runTest {
        repository.ensureSeedData()
        val catId = repository.categoriesFlow.first().first().id
        val deptA = repository.addDepartment("Dept A", "", "", "guest_local").getOrThrow()
        val deptB = repository.addDepartment("Dept B", "", "", "guest_local").getOrThrow()

        val equip = repository.addEquipment(
            categoryId = catId,
            departmentId = deptA.id,
            typeOrModel = "HP LaserJet",
            serialNumber = "HP-101",
            status = EquipmentStatus.OPERATIONAL,
            notes = "",
            ownerScope = "guest_local"
        ).getOrThrow()

        assertTrue(repository.moveEquipmentToDepartment(equip.id, deptB.id, "Relocated", "guest_local").isSuccess)
        val logs = repository.observeLogsForEquipment(equip.id).first()
        assertEquals(2, logs.size)

        val json = repository.exportInventoryToJson()
        assertTrue(json.contains("HP-101"))
        assertTrue(json.contains("Dept B"))
    }

    @Test
    fun `guest mode and local registration work offline`() = runTest {
        val authRepo = LocalGuestAuthRepository(context)
        val guest = authRepo.continueAsGuest().getOrThrow()
        assertTrue(guest is SessionState.Guest)

        val registered = authRepo.register("Charfeddine Ka", "charf@example.com", "secret123", "IT").getOrThrow()
        assertTrue(registered is SessionState.Authenticated)
        assertEquals("Charfeddine Ka", (registered as SessionState.Authenticated).displayName)

        authRepo.signOut()
        val signedIn = authRepo.signIn("charf@example.com", "secret123").getOrThrow()
        assertTrue(signedIn is SessionState.Authenticated)
    }
}
