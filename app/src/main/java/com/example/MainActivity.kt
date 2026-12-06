package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PlantEntity
import com.example.domain.DateUtils
import com.example.domain.PlantStatusCode
import com.example.domain.PlantStatusEvaluator
import com.example.ui.AppTab
import com.example.ui.KebunViewModel
import com.example.ui.WeatherUiState
import com.example.ui.components.AccessibilityTopBar
import com.example.ui.components.ProfileHeader
import com.example.ui.components.UndoFeedbackBanner
import com.example.ui.components.UrgentTasksBanner
import com.example.ui.components.WeatherAdviceBanner
import com.example.ui.modals.AdminNoteDialog
import com.example.ui.modals.HealthCheckDialog
import com.example.ui.modals.PlantDetailDialog
import com.example.ui.modals.PlantFormDialog
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PlantsScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.theme.KebunTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KebunApp()
        }
    }
}

@Composable
fun KebunApp(viewModel: KebunViewModel = viewModel()) {
    val context = LocalContext.current
    val users by viewModel.users.collectAsStateWithLifecycle()
    val plants by viewModel.plants.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val accessibility by viewModel.accessibility.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val filterStatus by viewModel.filterStatus.collectAsStateWithLifecycle()
    val filterMemberId by viewModel.filterMemberId.collectAsStateWithLifecycle()
    val undoBanner by viewModel.undoBanner.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    var showPlantForm by remember { mutableStateOf(false) }
    var editingPlant by remember { mutableStateOf<PlantEntity?>(null) }
    var checkingPlant by remember { mutableStateOf<PlantEntity?>(null) }
    var adminNotePlant by remember { mutableStateOf<PlantEntity?>(null) }
    var detailPlant by remember { mutableStateOf<PlantEntity?>(null) }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val csv = viewModel.buildCsvReport()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(csv.toByteArray(Charsets.UTF_8))
            }
        }
    }

    KebunTheme(
        fontScaleLevel = accessibility.fontScaleLevel,
        highContrast = accessibility.highContrast
    ) {
        val user = currentUser
        if (user == null) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                LoginScreen(
                    users = users,
                    highContrast = accessibility.highContrast,
                    authError = authError,
                    onDemoLogin = { viewModel.loginWithUser(it) },
                    onPinLogin = { name, pin -> viewModel.loginWithPin(name, pin) },
                    onRegister = { name, pin, role -> viewModel.registerUser(name, pin, role) },
                    onClearError = { viewModel.clearAuthError() },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        } else {
            if (activeTab != AppTab.PLANTS) {
                BackHandler {
                    viewModel.setActiveTab(AppTab.PLANTS)
                }
            }

            val urgentTasks = remember(plants) {
                plants.mapNotNull { p ->
                    val st = PlantStatusEvaluator.evaluate(p)
                    if (st.code == PlantStatusCode.RED || st.waterDiff == 0 || st.fertDiff == 0) {
                        p to st
                    } else null
                }
            }

            val weatherAdvice = (weatherState as? WeatherUiState.Success)?.advice

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 840.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.navigationBars,
                    topBar = {
                        Column {
                            AccessibilityTopBar(
                                accessibility = accessibility,
                                onDecreaseFont = { viewModel.decreaseFontScale() },
                                onIncreaseFont = { viewModel.increaseFontScale() },
                                onToggleContrast = { viewModel.toggleHighContrast() },
                                onToggleReduceMotion = { viewModel.toggleReduceMotion() }
                            )
                            ProfileHeader(
                                user = user,
                                locationName = settings.locationName,
                                highContrast = accessibility.highContrast,
                                onSwitchAccount = { viewModel.logout() }
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                NavigationBarItem(
                                    selected = activeTab == AppTab.PLANTS,
                                    onClick = { viewModel.setActiveTab(AppTab.PLANTS) },
                                    icon = { Icon(Icons.Default.Spa, contentDescription = "Tanaman") },
                                    label = { Text("Tanaman", fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag("nav_plants")
                                )
                                NavigationBarItem(
                                    selected = activeTab == AppTab.WEATHER,
                                    onClick = { viewModel.setActiveTab(AppTab.WEATHER) },
                                    icon = { Icon(Icons.Default.Cloud, contentDescription = "Cuaca") },
                                    label = { Text("Cuaca", fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag("nav_weather")
                                )
                                NavigationBarItem(
                                    selected = activeTab == AppTab.GUIDE,
                                    onClick = { viewModel.setActiveTab(AppTab.GUIDE) },
                                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Panduan") },
                                    label = { Text("Panduan", fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.testTag("nav_guide")
                                )
                                if (user.role == "admin") {
                                    NavigationBarItem(
                                        selected = activeTab == AppTab.ADMIN,
                                        onClick = { viewModel.setActiveTab(AppTab.ADMIN) },
                                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Pendamping") },
                                        label = { Text("Pendamping", fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.testTag("nav_admin")
                                    )
                                } else {
                                    NavigationBarItem(
                                        selected = false,
                                        onClick = {
                                            editingPlant = null
                                            showPlantForm = true
                                        },
                                        icon = { Icon(Icons.Default.Add, contentDescription = "Tambah Tanaman") },
                                        label = { Text("Tambah", fontWeight = FontWeight.Bold) },
                                        modifier = Modifier.testTag("nav_add_plant")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useNavRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    NavigationRailItem(
                                        selected = activeTab == AppTab.PLANTS,
                                        onClick = { viewModel.setActiveTab(AppTab.PLANTS) },
                                        icon = { Icon(Icons.Default.Spa, contentDescription = "Tanaman") },
                                        label = { Text("Tanaman", fontWeight = FontWeight.Bold) }
                                    )
                                    NavigationRailItem(
                                        selected = activeTab == AppTab.WEATHER,
                                        onClick = { viewModel.setActiveTab(AppTab.WEATHER) },
                                        icon = { Icon(Icons.Default.Cloud, contentDescription = "Cuaca") },
                                        label = { Text("Cuaca", fontWeight = FontWeight.Bold) }
                                    )
                                    NavigationRailItem(
                                        selected = activeTab == AppTab.GUIDE,
                                        onClick = { viewModel.setActiveTab(AppTab.GUIDE) },
                                        icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Panduan") },
                                        label = { Text("Panduan", fontWeight = FontWeight.Bold) }
                                    )
                                    if (user.role == "admin") {
                                        NavigationRailItem(
                                            selected = activeTab == AppTab.ADMIN,
                                            onClick = { viewModel.setActiveTab(AppTab.ADMIN) },
                                            icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Pendamping") },
                                            label = { Text("Pendamping", fontWeight = FontWeight.Bold) }
                                        )
                                    } else {
                                        NavigationRailItem(
                                            selected = false,
                                            onClick = {
                                                editingPlant = null
                                                showPlantForm = true
                                            },
                                            icon = { Icon(Icons.Default.Add, contentDescription = "Tambah Tanaman") },
                                            label = { Text("Tambah", fontWeight = FontWeight.Bold) }
                                        )
                                    }
                                }
                            }

                            Box(
                                contentAlignment = Alignment.TopCenter,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier
                                        .widthIn(max = 960.dp)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(16.dp)
                                ) {
                                    UrgentTasksBanner(
                                        urgentTasks = urgentTasks,
                                        highContrast = accessibility.highContrast,
                                        reduceMotion = accessibility.reduceMotion
                                    )

                                    if (weatherAdvice != null) {
                                        WeatherAdviceBanner(
                                            advice = weatherAdvice,
                                            highContrast = accessibility.highContrast,
                                            onOpenWeather = { viewModel.setActiveTab(AppTab.WEATHER) }
                                        )
                                    }

                                    when (activeTab) {
                                        AppTab.PLANTS -> {
                                            PlantsScreen(
                                                allPlants = plants,
                                                currentUser = user,
                                                filterStatus = filterStatus,
                                                weatherAdvice = weatherAdvice,
                                                highContrast = accessibility.highContrast,
                                                onSelectFilter = { viewModel.setFilterStatus(it) },
                                                onAddPlant = {
                                                    editingPlant = null
                                                    showPlantForm = true
                                                },
                                                onEditPlant = {
                                                    editingPlant = it
                                                    showPlantForm = true
                                                },
                                                onWaterPlant = { plant, decision ->
                                                    viewModel.performQuickAction(plant, "WATER", decision)
                                                },
                                                onDelayWater = { plant ->
                                                    viewModel.performQuickAction(plant, "DELAY_WATER")
                                                },
                                                onFertilizePlant = { plant ->
                                                    viewModel.performQuickAction(plant, "FERTILIZE")
                                                },
                                                onCheckHealth = { checkingPlant = it },
                                                onViewHistory = { detailPlant = it }
                                            )
                                        }

                                        AppTab.WEATHER -> {
                                            WeatherScreen(
                                                settings = settings,
                                                weatherState = weatherState,
                                                highContrast = accessibility.highContrast,
                                                onRefresh = { viewModel.refreshWeather() }
                                            )
                                        }

                                        AppTab.GUIDE -> {
                                            GuideScreen(highContrast = accessibility.highContrast)
                                        }

                                        AppTab.ADMIN -> {
                                            if (user.role == "admin") {
                                                AdminScreen(
                                                    plants = plants,
                                                    users = users,
                                                    settings = settings,
                                                    filterMemberId = filterMemberId,
                                                    highContrast = accessibility.highContrast,
                                                    onSelectMemberFilter = { viewModel.setFilterMemberId(it) },
                                                    onExportCsv = {
                                                        val filename = "Laporan_Monitoring_Tanaman_${DateUtils.getTodayWita()}.csv"
                                                        csvLauncher.launch(filename)
                                                    },
                                                    onSaveLocation = { locName, lat, lon ->
                                                        viewModel.updateLocationSettings(locName, lat, lon)
                                                    },
                                                    onSendNote = { adminNotePlant = it },
                                                    onEditPlant = {
                                                        editingPlant = it
                                                        showPlantForm = true
                                                    },
                                                    onDeletePlant = { viewModel.deletePlant(it) }
                                                )
                                            } else {
                                                viewModel.setActiveTab(AppTab.PLANTS)
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(72.dp))
                                }
                            }
                        }

                        UndoFeedbackBanner(
                            banner = undoBanner,
                            onUndo = { viewModel.triggerUndo() },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                        )
                    }
                }
            }

            if (showPlantForm) {
                PlantFormDialog(
                    plant = editingPlant,
                    currentUser = user,
                    users = users,
                    highContrast = accessibility.highContrast,
                    onDismiss = { showPlantForm = false },
                    onSave = { name, commodity, ownerId, waterInt, fertInt, photoUri ->
                        viewModel.savePlant(editingPlant, name, commodity, ownerId, waterInt, fertInt, photoUri)
                        showPlantForm = false
                    }
                )
            }

            val currentCheck = checkingPlant
            if (currentCheck != null) {
                HealthCheckDialog(
                    plant = currentCheck,
                    highContrast = accessibility.highContrast,
                    onDismiss = { checkingPlant = null },
                    onSave = { pest, weed, disease, status, photoUri ->
                        viewModel.saveHealthCheck(currentCheck, pest, weed, disease, status, photoUri)
                        checkingPlant = null
                    }
                )
            }

            val currentNote = adminNotePlant
            if (currentNote != null) {
                AdminNoteDialog(
                    plant = currentNote,
                    highContrast = accessibility.highContrast,
                    onDismiss = { adminNotePlant = null },
                    onSend = { note ->
                        viewModel.saveAdminNote(currentNote, note)
                        adminNotePlant = null
                    }
                )
            }

            val currentDetail = detailPlant
            if (currentDetail != null) {
                PlantDetailDialog(
                    plant = currentDetail,
                    logs = logs,
                    onDismiss = { detailPlant = null }
                )
            }
        }
    }
}
