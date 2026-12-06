package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "group_users")
data class GroupUserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String, // "admin" or "member"
    val pin: String,
    val avatar: String
)

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val commodity: String, // "Cabai", "Tomat", "Sayur Daun", "Terong", "Lainnya"
    val ownerId: String,
    val ownerName: String,
    val waterInterval: Int,
    val lastWatered: String, // YYYY-MM-DD (WITA)
    val fertilizeInterval: Int,
    val lastFertilized: String, // YYYY-MM-DD (WITA)
    val adminNote: String = "",
    val photoUri: String = "",
    val pestLevel: String = "Tidak ada",
    val weedLevel: String = "Tidak ada",
    val diseaseLevel: String = "Tidak ada",
    val healthPhotoUri: String = "",
    val healthStatus: String = "Sembuh", // "Aktif", "Ditangani", "Sembuh"
    val healthUpdatedAt: String = ""
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey val id: String,
    val plantId: String,
    val plantName: String,
    val userId: String,
    val userName: String,
    val action: String,
    val date: String, // YYYY-MM-DD (WITA)
    val timestamp: Long
)

@Entity(tableName = "location_settings")
data class LocationSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val lat: Double = -3.46,
    val lon: Double = 114.81,
    val locationName: String = "Banjarbaru, Kalimantan Selatan"
)
