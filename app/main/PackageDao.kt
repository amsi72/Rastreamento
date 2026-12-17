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
    @Query("SELECT * FROM packages ORDER BY lastUpdate DESC")
    fun observeAll(): Flow<List<PackageEntity>>

    @Query("SELECT * FROM packages")
    suspend fun getAll(): List<PackageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pkg: PackageEntity): Long

    @Update
    suspend fun update(pkg: PackageEntity)

    @Delete
    suspend fun delete(pkg: PackageEntity)

    @Query("DELETE FROM packages")
    suspend fun clear()
}