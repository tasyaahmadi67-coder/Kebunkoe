package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KebunRepository
import com.example.data.local.AccessibilityPreferences
import com.example.data.local.AccessibilityState
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AppDatabase
import com.example.data.local.FontScaleLevel
import com.example.data.local.GroupUserEntity
import com.example.data.local.LocationSettingsEntity
import com.example.data.local.PlantEntity
import com.example.data.remote.OpenMeteoResponse
import com.example.data.remote.OpenMeteoService
import com.example.domain.CsvExporter
import com.example.domain.DateUtils
import com.example.domain.ImageStorageHelper
import com.example.domain.PlantStatusCode
import com.example.domain.PlantStatusEvaluator
import com.example.domain.VibrationHelper
import com.example.domain.WeatherAdvice
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val data: OpenMeteoResponse, val advice: WeatherAdvice?) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

data class UndoBannerState(
    val message: String,
    val canUndo: Boolean,
    val onUndo: suspend () -> Unit
)

enum class AppTab { PLANTS, WEATHER, GUIDE, ADMIN }

enum class StatusFilter(val label: String) {
    ALL("Semua"),
    RED("❗ Mendesak"),
    YELLOW("⚠ Hari Ini/Besok"),
    GREEN("✔ Aman")
}

class KebunViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = KebunRepository(db, OpenMeteoService.create())
    private val prefs = AccessibilityPreferences(application)

    val users: StateFlow<List<GroupUserEntity>> = repository.users
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plants: StateFlow<List<PlantEntity>> = repository.plants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<ActivityLogEntity>> = repository.logs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<LocationSettingsEntity> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocationSettingsEntity())

    val accessibility: StateFlow<AccessibilityState> = prefs.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AccessibilityState())

    val currentUser: StateFlow<GroupUserEntity?> = combine(users, accessibility) { list, acc ->
        list.find { it.id == acc.loggedInUserId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.PLANTS)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _filterStatus = MutableStateFlow(StatusFilter.ALL)
    val filterStatus: StateFlow<StatusFilter> = _filterStatus.asStateFlow()

    private val _filterMemberId = MutableStateFlow("ALL")
    val filterMemberId: StateFlow<String> = _filterMemberId.asStateFlow()

    private val _undoBanner = MutableStateFlow<UndoBannerState?>(null)
    val undoBanner: StateFlow<UndoBannerState?> = _undoBanner.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private var undoTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            settings
                .distinctUntilChanged { a, b -> a.lat == b.lat && a.lon == b.lon }
                .collect { loc ->
                    loadWeather(loc.lat, loc.lon)
                }
        }
    }

    fun refreshWeather() {
        val loc = settings.value
        viewModelScope.launch {
            loadWeather(loc.lat, loc.lon)
        }
    }

    private suspend fun loadWeather(lat: Double, lon: Double) {
        _weatherState.value = WeatherUiState.Loading
        try {
            val response = repository.fetchWeather(lat, lon)
            val advice = PlantStatusEvaluator.evaluateWeatherAdvice(response)
            _weatherState.value = WeatherUiState.Success(response, advice)
        } catch (e: Exception) {
            _weatherState.value = WeatherUiState.Error(
                "Tidak dapat memuat cuaca saat ini. Periksa koneksi internet Anda."
            )
        }
    }

    fun setActiveTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun setFilterStatus(filter: StatusFilter) {
        _filterStatus.value = filter
    }

    fun setFilterMemberId(memberId: String) {
        _filterMemberId.value = memberId
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun loginWithUser(user: GroupUserEntity) {
        viewModelScope.launch {
            prefs.setLoggedInUserId(user.id)
            _activeTab.value = if (user.role == "admin") AppTab.ADMIN else AppTab.PLANTS
            _authError.value = null
            VibrationHelper.vibrate(getApplication(), longArrayOf(0, 100))
        }
    }

    fun loginWithPin(name: String, pin: String) {
        val cleanName = name.trim()
        val found = users.value.find {
            it.name.contains(cleanName, ignoreCase = true) && it.pin == pin.trim()
        }
        if (found != null) {
            loginWithUser(found)
        } else {
            _authError.value = "Nama atau PIN salah. Coba cek lagi."
            VibrationHelper.vibrate(getApplication(), longArrayOf(0, 200, 100, 200))
        }
    }

    fun registerUser(name: String, pin: String, role: String) {
        val cleanName = name.trim()
        val cleanPin = pin.trim()
        if (cleanName.isEmpty() || cleanPin.length < 4) {
            _authError.value = "Isi nama dan PIN 4 angka."
            VibrationHelper.vibrate(getApplication(), longArrayOf(0, 200, 100, 200))
            return
        }
        val roleLabel = if (role == "admin") "Pendamping" else "Anggota"
        val avatar = if (role == "admin") "👨‍🌾" else "👩‍🌾"
        val newUser = GroupUserEntity(
            id = "user-${System.currentTimeMillis()}",
            name = "$cleanName ($roleLabel)",
            role = role,
            pin = cleanPin,
            avatar = avatar
        )
        viewModelScope.launch {
            repository.insertUser(newUser)
            loginWithUser(newUser)
        }
    }

    fun logout() {
        viewModelScope.launch {
            prefs.setLoggedInUserId(null)
            _authError.value = null
        }
    }

    fun decreaseFontScale() {
        val current = accessibility.value.fontScaleLevel
        val next = when (current) {
            FontScaleLevel.XLARGE -> FontScaleLevel.LARGE
            FontScaleLevel.LARGE -> FontScaleLevel.NORMAL
            FontScaleLevel.NORMAL -> FontScaleLevel.NORMAL
        }
        viewModelScope.launch { prefs.setFontScale(next) }
    }

    fun increaseFontScale() {
        val current = accessibility.value.fontScaleLevel
        val next = when (current) {
            FontScaleLevel.NORMAL -> FontScaleLevel.LARGE
            FontScaleLevel.LARGE -> FontScaleLevel.XLARGE
            FontScaleLevel.XLARGE -> FontScaleLevel.XLARGE
        }
        viewModelScope.launch { prefs.setFontScale(next) }
    }

    fun toggleHighContrast() {
        viewModelScope.launch {
            prefs.setHighContrast(!accessibility.value.highContrast)
        }
    }

    fun toggleReduceMotion() {
        viewModelScope.launch {
            prefs.setReduceMotion(!accessibility.value.reduceMotion)
        }
    }

    fun performQuickAction(plant: PlantEntity, actionType: String, weatherDecision: String? = null) {
        val user = currentUser.value ?: return
        val today = DateUtils.getTodayWita()
        val previousPlant = plant

        val updatedPlant: PlantEntity
        val actionLabel: String

        when (actionType) {
            "WATER" -> {
                updatedPlant = plant.copy(lastWatered = today)
                actionLabel = if (weatherDecision == "TETAP_SIRAM") {
                    "Sudah Disiram (Tetap siram walau cuaca hujan/panas)"
                } else {
                    "Sudah Disiram"
                }
            }
            "DELAY_WATER" -> {
                val shifted = DateUtils.addDays(plant.lastWatered, 1)
                updatedPlant = plant.copy(lastWatered = shifted)
                actionLabel = "Tunda Siram (Saran Cuaca)"
            }
            "FERTILIZE" -> {
                updatedPlant = plant.copy(lastFertilized = today)
                actionLabel = "Sudah Dipupuk"
            }
            else -> return
        }

        val logId = "log-${System.currentTimeMillis()}"
        val newLog = ActivityLogEntity(
            id = logId,
            plantId = plant.id,
            plantName = plant.name,
            userId = user.id,
            userName = user.name,
            action = actionLabel,
            date = today,
            timestamp = System.currentTimeMillis()
        )

        viewModelScope.launch {
            repository.upsertPlant(updatedPlant)
            repository.insertLog(newLog)
            showFeedback(
                message = "✔ Tersimpan: $actionLabel (${plant.name})",
                canUndo = true,
                onUndo = {
                    repository.upsertPlant(previousPlant)
                    repository.deleteLog(logId)
                    VibrationHelper.vibrate(getApplication(), longArrayOf(0, 80))
                }
            )
        }
    }

    fun savePlant(
        existingPlant: PlantEntity?,
        name: String,
        commodity: String,
        ownerId: String,
        waterInterval: Int,
        fertilizeInterval: Int,
        pickedPhotoUri: Uri?
    ) {
        val user = currentUser.value ?: return
        val today = DateUtils.getTodayWita()
        val owner = users.value.find { it.id == ownerId } ?: user

        viewModelScope.launch {
            val savedPath = if (pickedPhotoUri != null) {
                ImageStorageHelper.saveCompressedPhoto(getApplication(), pickedPhotoUri)
                    ?: existingPlant?.photoUri.orEmpty()
            } else {
                existingPlant?.photoUri.orEmpty()
            }

            val target = if (existingPlant != null) {
                existingPlant.copy(
                    name = name.trim(),
                    commodity = commodity,
                    ownerId = owner.id,
                    ownerName = owner.name,
                    waterInterval = waterInterval.coerceIn(1, 30),
                    fertilizeInterval = fertilizeInterval.coerceIn(1, 90),
                    photoUri = savedPath
                )
            } else {
                PlantEntity(
                    id = "plant-${System.currentTimeMillis()}",
                    name = name.trim(),
                    commodity = commodity,
                    ownerId = owner.id,
                    ownerName = owner.name,
                    waterInterval = waterInterval.coerceIn(1, 30),
                    lastWatered = today,
                    fertilizeInterval = fertilizeInterval.coerceIn(1, 90),
                    lastFertilized = today,
                    photoUri = savedPath,
                    healthStatus = "Sembuh",
                    healthUpdatedAt = today
                )
            }

            repository.upsertPlant(target)
            val msg = if (existingPlant != null) {
                "✔ Perubahan ${target.name} tersimpan"
            } else {
                "✔ Tanaman baru ${target.name} ditambahkan"
            }
            showFeedback(msg, canUndo = false, onUndo = {})
        }
    }

    fun saveHealthCheck(
        plant: PlantEntity,
        pestLevel: String,
        weedLevel: String,
        diseaseLevel: String,
        status: String,
        pickedPhotoUri: Uri?
    ) {
        val user = currentUser.value ?: return
        val today = DateUtils.getTodayWita()
        val isHealthy = pestLevel == "Tidak ada" && weedLevel == "Tidak ada" && diseaseLevel == "Tidak ada"
        val finalStatus = if (isHealthy) "Sembuh" else status

        viewModelScope.launch {
            val savedPhoto = if (pickedPhotoUri != null) {
                ImageStorageHelper.saveCompressedPhoto(getApplication(), pickedPhotoUri)
                    ?: plant.healthPhotoUri
            } else {
                plant.healthPhotoUri
            }

            repository.upsertPlant(
                plant.copy(
                    pestLevel = pestLevel,
                    weedLevel = weedLevel,
                    diseaseLevel = diseaseLevel,
                    healthPhotoUri = savedPhoto,
                    healthStatus = finalStatus,
                    healthUpdatedAt = today
                )
            )
            repository.insertLog(
                ActivityLogEntity(
                    id = "log-${System.currentTimeMillis()}",
                    plantId = plant.id,
                    plantName = plant.name,
                    userId = user.id,
                    userName = user.name,
                    action = "Cek Kesehatan ($finalStatus): Hama $pestLevel, Gulma $weedLevel, Penyakit $diseaseLevel",
                    date = today,
                    timestamp = System.currentTimeMillis()
                )
            )
            showFeedback("✔ Laporan kesehatan ${plant.name} tersimpan", canUndo = false, onUndo = {})
        }
    }

    fun saveAdminNote(plant: PlantEntity, note: String) {
        viewModelScope.launch {
            repository.upsertPlant(plant.copy(adminNote = note.trim()))
            showFeedback("✔ Pesan instruksi terkirim ke kartu anggota", canUndo = false, onUndo = {})
        }
    }

    fun deletePlant(plant: PlantEntity) {
        viewModelScope.launch {
            repository.deletePlant(plant.id)
            showFeedback("🗑 Tanaman ${plant.name} dihapus", canUndo = true, onUndo = {
                repository.upsertPlant(plant)
            })
        }
    }

    fun updateLocationSettings(locationName: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            repository.updateSettings(
                LocationSettingsEntity(
                    id = 1,
                    lat = lat,
                    lon = lon,
                    locationName = locationName.trim()
                )
            )
            showFeedback("✔ Lokasi cuaca kelompok diperbarui", canUndo = false, onUndo = {})
        }
    }

    fun buildCsvReport(): String {
        return CsvExporter.buildCsvContent(logs.value, plants.value)
    }

    fun triggerUndo() {
        val banner = _undoBanner.value ?: return
        undoTimerJob?.cancel()
        _undoBanner.value = null
        viewModelScope.launch {
            banner.onUndo()
        }
    }

    fun dismissBanner() {
        undoTimerJob?.cancel()
        _undoBanner.value = null
    }

    private fun showFeedback(message: String, canUndo: Boolean, onUndo: suspend () -> Unit) {
        VibrationHelper.vibrate(getApplication(), longArrayOf(0, 120, 60, 120))
        undoTimerJob?.cancel()
        _undoBanner.value = UndoBannerState(message, canUndo, onUndo)
        undoTimerJob = viewModelScope.launch {
            delay(10_000L)
            _undoBanner.value = null
        }
    }
}
