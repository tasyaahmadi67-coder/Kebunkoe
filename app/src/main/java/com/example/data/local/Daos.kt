package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupUserDao {
    @Query("SELECT * FROM group_users")
    fun observeUsers(): Flow<List<GroupUserEntity>>

    @Query("SELECT COUNT(*) FROM group_users")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<GroupUserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: GroupUserEntity)
}

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants")
    fun observePlants(): Flow<List<PlantEntity>>

    @Query("SELECT COUNT(*) FROM plants")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(plants: List<PlantEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(plant: PlantEntity)

    @Query("DELETE FROM plants WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun observeLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLogEntity)

    @Query("DELETE FROM activity_logs WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface LocationSettingsDao {
    @Query("SELECT * FROM location_settings WHERE id = 1")
    fun observeSettings(): Flow<LocationSettingsEntity?>

    @Query("SELECT COUNT(*) FROM location_settings")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: LocationSettingsEntity)
}
