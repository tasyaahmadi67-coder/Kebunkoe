package com.example.data

import com.example.data.local.ActivityLogDao
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AppDatabase
import com.example.data.local.GroupUserDao
import com.example.data.local.GroupUserEntity
import com.example.data.local.LocationSettingsDao
import com.example.data.local.LocationSettingsEntity
import com.example.data.local.PlantDao
import com.example.data.local.PlantEntity
import com.example.data.remote.OpenMeteoResponse
import com.example.data.remote.OpenMeteoService
import com.example.domain.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class KebunRepository(
    db: AppDatabase,
    private val weatherService: OpenMeteoService
) {
    private val userDao: GroupUserDao = db.groupUserDao()
    private val plantDao: PlantDao = db.plantDao()
    private val logDao: ActivityLogDao = db.activityLogDao()
    private val settingsDao: LocationSettingsDao = db.locationSettingsDao()

    val users: Flow<List<GroupUserEntity>> = userDao.observeUsers()
    val plants: Flow<List<PlantEntity>> = plantDao.observePlants()
    val logs: Flow<List<ActivityLogEntity>> = logDao.observeLogs()
    val settings: Flow<LocationSettingsEntity> = settingsDao.observeSettings().map {
        it ?: LocationSettingsEntity()
    }

    suspend fun ensureSeeded() {
        if (userDao.count() == 0) {
            userDao.insertAll(
                listOf(
                    GroupUserEntity("admin-1", "Budi (Pendamping)", "admin", "1234", "👨‍🌾"),
                    GroupUserEntity("member-1", "Siti (Anggota)", "member", "1111", "👩‍🌾"),
                    GroupUserEntity("member-2", "Rian (Anggota)", "member", "2222", "🧑‍🌾")
                )
            )
        }
        if (plantDao.count() == 0) {
            val today = DateUtils.getTodayWita()
            plantDao.insertAll(
                listOf(
                    PlantEntity(
                        id = "plant-demo-1",
                        name = "Cabai Rawit Blok A",
                        commodity = "Cabai",
                        ownerId = "member-1",
                        ownerName = "Siti (Anggota)",
                        waterInterval = 2,
                        lastWatered = DateUtils.addDays(today, -3),
                        fertilizeInterval = 14,
                        lastFertilized = DateUtils.addDays(today, -5),
                        adminNote = "Cek daun bawah, semprot pestisida nabati besok pagi.",
                        pestLevel = "Ringan",
                        weedLevel = "Tidak ada",
                        diseaseLevel = "Tidak ada",
                        healthStatus = "Aktif",
                        healthUpdatedAt = today
                    ),
                    PlantEntity(
                        id = "plant-demo-2",
                        name = "Tomat Cherry Polybag",
                        commodity = "Tomat",
                        ownerId = "member-2",
                        ownerName = "Rian (Anggota)",
                        waterInterval = 2,
                        lastWatered = DateUtils.addDays(today, -2),
                        fertilizeInterval = 10,
                        lastFertilized = DateUtils.addDays(today, -2),
                        adminNote = "Bagus, pertahankan jadwal siram pagi.",
                        pestLevel = "Tidak ada",
                        weedLevel = "Ringan",
                        diseaseLevel = "Tidak ada",
                        healthStatus = "Ditangani",
                        healthUpdatedAt = today
                    ),
                    PlantEntity(
                        id = "plant-demo-3",
                        name = "Sawi Hijau Bedengan 2",
                        commodity = "Sayur Daun",
                        ownerId = "member-1",
                        ownerName = "Siti (Anggota)",
                        waterInterval = 1,
                        lastWatered = today,
                        fertilizeInterval = 7,
                        lastFertilized = DateUtils.addDays(today, -1),
                        adminNote = "",
                        pestLevel = "Tidak ada",
                        weedLevel = "Tidak ada",
                        diseaseLevel = "Tidak ada",
                        healthStatus = "Sembuh",
                        healthUpdatedAt = today
                    )
                )
            )
        }
        if (settingsDao.count() == 0) {
            settingsDao.upsert(LocationSettingsEntity())
        }
    }

    suspend fun insertUser(user: GroupUserEntity) = userDao.insert(user)

    suspend fun upsertPlant(plant: PlantEntity) = plantDao.upsert(plant)

    suspend fun deletePlant(id: String) = plantDao.deleteById(id)

    suspend fun insertLog(log: ActivityLogEntity) = logDao.insert(log)

    suspend fun deleteLog(id: String) = logDao.deleteById(id)

    suspend fun updateSettings(settings: LocationSettingsEntity) = settingsDao.upsert(settings)

    suspend fun fetchWeather(lat: Double, lon: Double): OpenMeteoResponse {
        return weatherService.getForecast(latitude = lat, longitude = lon)
    }
}
