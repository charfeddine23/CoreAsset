package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.auth.LocalGuestAuthRepository
import com.example.data.auth.SessionManager
import com.example.data.auth.SessionState
import com.example.data.local.AppDatabase
import com.example.data.repository.InventoryRepository
import com.example.ui.components.EquipBottomNavBar
import com.example.ui.components.EquipNavigationRail
import com.example.ui.components.MainNavTab
import com.example.ui.screens.AddCategoryDialog
import com.example.ui.screens.AddDepartmentDialog
import com.example.ui.screens.AddEquipmentSheet
import com.example.ui.screens.AuthEntryScreen
import com.example.ui.screens.CategoryEquipmentScreen
import com.example.ui.screens.DepartmentsFilterScreen
import com.example.ui.screens.EquipmentDetailSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileAndBackupScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SignInScreen
import com.example.ui.theme.AdaptiveWidthClass
import com.example.ui.theme.EquipColors
import com.example.ui.theme.EquipVaultTheme
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.InventoryViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object AppRoutes {
    const val AUTH_ENTRY = "auth_entry"
    const val SIGN_IN = "sign_in"
    const val REGISTER = "register"
    const val LINK_GUEST = "link_guest"
    const val MAIN_SHELL = "main_shell"
    const val CATEGORY_DETAIL = "category_detail/{categoryId}"

    fun categoryDetail(categoryId: Long): String = "category_detail/$categoryId"
}

class MainActivity : ComponentActivity() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val inventoryRepository = InventoryRepository(database)
        val authRepository = LocalGuestAuthRepository(applicationContext)
        val sessionManager = SessionManager(authRepository, appScope)

        setContent {
            EquipVaultTheme {
                EquipVaultApp(
                    sessionManager = sessionManager,
                    inventoryRepository = inventoryRepository,
                    onExportUri = { uri, jsonContent ->
                        contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(jsonContent.toByteArray(Charsets.UTF_8))
                        }
                    },
                    onReadTextUri = { uri ->
                        contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        }
                    },
                    onOpenStreamUri = { uri ->
                        contentResolver.openInputStream(uri)
                    }
                )
            }
        }
    }
}

@Composable
private fun EquipVaultApp(
    sessionManager: SessionManager,
    inventoryRepository: InventoryRepository,
    onExportUri: (Uri, String) -> Unit,
    onReadTextUri: (Uri) -> String?,
    onOpenStreamUri: (Uri) -> java.io.InputStream?
) {
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(sessionManager, inventoryRepository)
    )
    val inventoryViewModel: InventoryViewModel = viewModel(
        factory = InventoryViewModel.Factory(inventoryRepository, sessionManager)
    )

    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (sessionState is SessionState.Loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(EquipColors.CanvasBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EquipColors.VioletPrimary)
        }
        return
    }

    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(MainNavTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val categories by inventoryViewModel.categories.collectAsStateWithLifecycle()
    val departments by inventoryViewModel.departments.collectAsStateWithLifecycle()
    val allEquipment by inventoryViewModel.allEquipment.collectAsStateWithLifecycle()
    val filteredEquipment by inventoryViewModel.filteredEquipment.collectAsStateWithLifecycle()
    val homeEquipment by inventoryViewModel.homeCategoryEquipment.collectAsStateWithLifecycle()
    val recentLogs by inventoryViewModel.recentLogs.collectAsStateWithLifecycle()
    val filterState by inventoryViewModel.filterState.collectAsStateWithLifecycle()
    val modalState by inventoryViewModel.modalState.collectAsStateWithLifecycle()
    val selectedDetail by inventoryViewModel.selectedEquipmentDetail.collectAsStateWithLifecycle()
    val selectedDetailLogs by inventoryViewModel.selectedEquipmentLogs.collectAsStateWithLifecycle()

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                runCatching {
                    val json = inventoryViewModel.exportJsonBackup()
                    onExportUri(uri, json)
                }.onSuccess {
                    snackbarHostState.showSnackbar("تم تصدير النسخة الاحتياطية بنجاح • JSON Exported")
                }.onFailure { err ->
                    snackbarHostState.showSnackbar("فشل التصدير: ${err.message}")
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                val content = onReadTextUri(uri)
                if (!content.isNullOrBlank()) {
                    inventoryViewModel.importJsonBackup(content)
                }
            }
        }
    }

    val importXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch(Dispatchers.IO) {
                val stream = onOpenStreamUri(uri)
                if (stream != null) {
                    stream.use { inventoryViewModel.importXlsxWorkbook(it) }
                }
            }
        }
    }

    LaunchedEffect(modalState.feedbackMessage) {
        val msg = modalState.feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            inventoryViewModel.clearFeedback()
        }
    }

    LaunchedEffect(sessionState.isSignedInOrGuest) {
        val currentRoute = navController.currentDestination?.route
        if (sessionState.isSignedInOrGuest) {
            if (currentRoute == null ||
                currentRoute == AppRoutes.AUTH_ENTRY ||
                currentRoute == AppRoutes.SIGN_IN ||
                currentRoute == AppRoutes.REGISTER ||
                currentRoute == AppRoutes.LINK_GUEST
            ) {
                navController.navigate(AppRoutes.MAIN_SHELL) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            if (currentRoute != AppRoutes.AUTH_ENTRY &&
                currentRoute != AppRoutes.SIGN_IN &&
                currentRoute != AppRoutes.REGISTER
            ) {
                navController.navigate(AppRoutes.AUTH_ENTRY) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val startDestination = if (sessionState.isSignedInOrGuest) {
        AppRoutes.MAIN_SHELL
    } else {
        AppRoutes.AUTH_ENTRY
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(AppRoutes.AUTH_ENTRY) {
                AuthEntryScreen(
                    onNavigateToSignIn = { navController.navigate(AppRoutes.SIGN_IN) },
                    onNavigateToRegister = { navController.navigate(AppRoutes.REGISTER) },
                    onContinueAsGuest = { authViewModel.continueAsGuest() }
                )
            }

            composable(AppRoutes.SIGN_IN) {
                SignInScreen(
                    uiState = authUiState,
                    onBack = { navController.popBackStack() },
                    onSignIn = { id, pass -> authViewModel.signIn(id, pass) },
                    onNavigateToRegister = { navController.navigate(AppRoutes.REGISTER) },
                    onContinueAsGuest = { authViewModel.continueAsGuest() },
                    onClearError = { authViewModel.clearError() }
                )
            }

            composable(AppRoutes.REGISTER) {
                RegisterScreen(
                    uiState = authUiState,
                    isUpgradingGuest = false,
                    onBack = { navController.popBackStack() },
                    onRegister = { name, email, pass, dept ->
                        authViewModel.register(name, email, pass, dept)
                    },
                    onNavigateToSignIn = { navController.navigate(AppRoutes.SIGN_IN) },
                    onContinueAsGuest = { authViewModel.continueAsGuest() },
                    onClearError = { authViewModel.clearError() }
                )
            }

            composable(AppRoutes.LINK_GUEST) {
                RegisterScreen(
                    uiState = authUiState,
                    isUpgradingGuest = true,
                    onBack = { navController.popBackStack() },
                    onRegister = { name, email, pass, dept ->
                        authViewModel.register(name, email, pass, dept)
                    },
                    onNavigateToSignIn = {},
                    onContinueAsGuest = { navController.popBackStack() },
                    onClearError = { authViewModel.clearError() }
                )
            }

            composable(AppRoutes.MAIN_SHELL) {
                if (selectedTab != MainNavTab.HOME) {
                    BackHandler {
                        selectedTab = MainNavTab.HOME
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val widthClass = AdaptiveWidthClass.fromWidth(maxWidth)
                    val useNavRail = widthClass != AdaptiveWidthClass.COMPACT

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail) {
                            EquipNavigationRail(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it },
                                onAddClick = {
                                    inventoryViewModel.openAddEquipmentSheet(
                                        preselectedCategoryId = filterState.selectedCategoryId,
                                        preselectedDepartmentId = filterState.selectedDepartmentId
                                    )
                                }
                            )
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f),
                            containerColor = EquipColors.CanvasBg,
                            contentWindowInsets = WindowInsets.statusBars,
                            snackbarHost = {
                                SnackbarHost(hostState = snackbarHostState) { data ->
                                    Snackbar(
                                        snackbarData = data,
                                        shape = RoundedCornerShape(16.dp),
                                        containerColor = EquipColors.TextInk,
                                        contentColor = Color.White
                                    )
                                }
                            },
                            bottomBar = {
                                if (!useNavRail) {
                                    EquipBottomNavBar(
                                        selectedTab = selectedTab,
                                        onSelectTab = { selectedTab = it },
                                        onAddClick = {
                                            inventoryViewModel.openAddEquipmentSheet(
                                                preselectedCategoryId = filterState.selectedCategoryId,
                                                preselectedDepartmentId = filterState.selectedDepartmentId
                                            )
                                        }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (selectedTab) {
                                    MainNavTab.HOME -> {
                                        HomeScreen(
                                            sessionState = sessionState,
                                            categories = categories,
                                            departments = departments,
                                            allEquipment = allEquipment,
                                            filteredEquipment = homeEquipment,
                                            filterState = filterState,
                                            onSearchQueryChange = inventoryViewModel::updateSearchQuery,
                                            onSelectCategoryFilter = inventoryViewModel::selectCategoryFilter,
                                            onSelectStatusFilter = inventoryViewModel::selectStatusFilter,
                                            onOpenCategoryScreen = { catId ->
                                                navController.navigate(AppRoutes.categoryDetail(catId))
                                            },
                                            onOpenDepartmentsTab = { selectedTab = MainNavTab.DEPARTMENTS },
                                            onOpenProfileTab = { selectedTab = MainNavTab.PROFILE },
                                            onOpenAddEquipment = { inventoryViewModel.openAddEquipmentSheet() },
                                            onOpenAddCategory = { inventoryViewModel.openAddCategoryDialog() },
                                            onOpenEquipmentDetail = inventoryViewModel::openEquipmentDetail
                                        )
                                    }

                                    MainNavTab.DEPARTMENTS -> {
                                        DepartmentsFilterScreen(
                                            departments = departments,
                                            categories = categories,
                                            filteredEquipment = filteredEquipment,
                                            filterState = filterState,
                                            onSelectDepartment = inventoryViewModel::selectDepartmentFilter,
                                            onSelectCategory = inventoryViewModel::selectCategoryFilter,
                                            onSelectStatus = inventoryViewModel::selectStatusFilter,
                                            onSearchQueryChange = inventoryViewModel::updateSearchQuery,
                                            onClearAllFilters = inventoryViewModel::clearAllFilters,
                                            onOpenAddDepartment = inventoryViewModel::openAddDepartmentDialog,
                                            onDeleteDepartment = inventoryViewModel::deleteDepartment,
                                            onOpenAddEquipmentForDepartment = { deptId ->
                                                inventoryViewModel.openAddEquipmentSheet(preselectedDepartmentId = deptId)
                                            },
                                            onOpenEquipmentDetail = inventoryViewModel::openEquipmentDetail
                                        )
                                    }

                                    MainNavTab.CATEGORIES -> {
                                        CategoryEquipmentScreen(
                                            categories = categories,
                                            allEquipment = allEquipment,
                                            selectedCategoryId = filterState.selectedCategoryId,
                                            onSelectCategory = inventoryViewModel::selectCategoryFilter,
                                            onOpenAddCategory = inventoryViewModel::openAddCategoryDialog,
                                            onDeleteCategory = inventoryViewModel::deleteCategory,
                                            onOpenAddEquipmentInCategory = { catId ->
                                                inventoryViewModel.openAddEquipmentSheet(preselectedCategoryId = catId)
                                            },
                                            onOpenEquipmentDetail = inventoryViewModel::openEquipmentDetail
                                        )
                                    }

                                    MainNavTab.PROFILE -> {
                                        ProfileAndBackupScreen(
                                            sessionState = sessionState,
                                            totalCategories = categories.size,
                                            totalDepartments = departments.size,
                                            totalEquipment = allEquipment.size,
                                            recentLogs = recentLogs,
                                            onLinkGuestAccount = { navController.navigate(AppRoutes.LINK_GUEST) },
                                            onSignOut = { authViewModel.signOut() },
                                            onExportJsonClick = {
                                                exportJsonLauncher.launch("coreasset_backup_${System.currentTimeMillis()}.json")
                                            },
                                            onImportJsonClick = {
                                                importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                                            },
                                            onImportXlsxClick = {
                                                importXlsxLauncher.launch(
                                                    arrayOf(
                                                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                                        "application/octet-stream",
                                                        "*/*"
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            composable(
                route = AppRoutes.CATEGORY_DETAIL,
                arguments = listOf(navArgument("categoryId") { type = NavType.LongType })
            ) { backStackEntry ->
                val initialCategoryId = backStackEntry.arguments?.getLong("categoryId")
                var activeCatId by remember(initialCategoryId) { mutableStateOf(initialCategoryId) }

                Scaffold(
                    containerColor = EquipColors.CanvasBg,
                    contentWindowInsets = WindowInsets.statusBars,
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                shape = RoundedCornerShape(16.dp),
                                containerColor = EquipColors.TextInk,
                                contentColor = Color.White
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        CategoryEquipmentScreen(
                            categories = categories,
                            allEquipment = allEquipment,
                            selectedCategoryId = activeCatId,
                            onSelectCategory = { activeCatId = it },
                            onBack = { navController.popBackStack() },
                            onOpenAddCategory = inventoryViewModel::openAddCategoryDialog,
                            onDeleteCategory = inventoryViewModel::deleteCategory,
                            onOpenAddEquipmentInCategory = { catId ->
                                inventoryViewModel.openAddEquipmentSheet(preselectedCategoryId = catId)
                            },
                            onOpenEquipmentDetail = inventoryViewModel::openEquipmentDetail
                        )
                    }
                }
            }
        }

        // Global Modals / Sheets
        if (modalState.showAddEquipmentSheet) {
            AddEquipmentSheet(
                categories = categories,
                departments = departments,
                editingEquipment = modalState.editingEquipment,
                preselectedCategoryId = modalState.preselectedCategoryId,
                preselectedDepartmentId = modalState.preselectedDepartmentId,
                onDismiss = inventoryViewModel::closeAddEquipmentSheet,
                onOpenQuickAddDepartment = inventoryViewModel::openAddDepartmentDialog,
                onSave = inventoryViewModel::saveEquipment
            )
        }

        if (modalState.showAddDepartmentDialog) {
            AddDepartmentDialog(
                onDismiss = inventoryViewModel::closeAddDepartmentDialog,
                onSave = { name, location, contact ->
                    inventoryViewModel.addDepartment(name, location, contact)
                }
            )
        }

        if (modalState.showAddCategoryDialog) {
            AddCategoryDialog(
                onDismiss = inventoryViewModel::closeAddCategoryDialog,
                onSave = inventoryViewModel::addCategory
            )
        }

        val detail = selectedDetail
        if (detail != null) {
            EquipmentDetailSheet(
                details = detail,
                departments = departments,
                logs = selectedDetailLogs,
                onDismiss = inventoryViewModel::closeEquipmentDetail,
                onUpdateStatus = { newStatus ->
                    inventoryViewModel.updateStatus(detail.equipment.id, newStatus)
                },
                onMoveDepartment = { targetDeptId ->
                    inventoryViewModel.moveDepartment(detail.equipment.id, targetDeptId)
                },
                onEditClick = {
                    inventoryViewModel.closeEquipmentDetail()
                    inventoryViewModel.openEditEquipmentSheet(detail.equipment)
                },
                onDeleteClick = {
                    inventoryViewModel.deleteEquipment(detail.equipment.id)
                }
            )
        }
    }
}
