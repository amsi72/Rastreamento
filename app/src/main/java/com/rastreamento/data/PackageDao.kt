package com.rastreamento.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PackageDao {
    @Query("SELECT * FROM packages ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PackageEntity>>

    @Query("SELECT * FROM packages ORDER BY updatedAt DESC")
    suspend fun getAll(): List<PackageEntity>

    @Query("SELECT * FROM packages WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PackageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PackageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<PackageEntity>)

    @Update
    suspend fun update(entity: PackageEntity)

    @Delete
    suspend fun delete(entity: PackageEntity)

    @Query("SELECT * FROM package_events WHERE packageId = :packageId ORDER BY timestamp DESC")
    fun observeEvents(packageId: Long): Flow<List<PackageEventEntity>>

    @Query("SELECT * FROM package_events WHERE packageId = :packageId ORDER BY timestamp DESC")
    suspend fun getEvents(packageId: Long): List<PackageEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<PackageEventEntity>)

    @Query("DELETE FROM package_events WHERE packageId = :packageId")
    suspend fun deleteEventsForPackage(packageId: Long)
}
