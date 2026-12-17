package com.rastreamento.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PackageRepository(private val dao: PackageDao) {

    fun observePackages(): Flow<List<PackageEntity>> = dao.observeAll()

    suspend fun getAllPackages(): List<PackageEntity> = withContext(Dispatchers.IO) {
        dao.getAll()
    }

    suspend fun getPackageById(id: Long): PackageEntity? = withContext(Dispatchers.IO) {
        dao.getById(id)
    }

    suspend fun addPackage(entity: PackageEntity): Long = withContext(Dispatchers.IO) {
        dao.insert(entity)
    }

    suspend fun importPackages(entities: List<PackageEntity>) = withContext(Dispatchers.IO) {
        dao.insertAll(entities)
    }

    suspend fun updatePackage(entity: PackageEntity) = withContext(Dispatchers.IO) {
        dao.update(entity)
    }

    suspend fun deletePackage(entity: PackageEntity) = withContext(Dispatchers.IO) {
        dao.delete(entity)
    }

    fun observeEvents(packageId: Long): Flow<List<PackageEventEntity>> =
        dao.observeEvents(packageId)

    suspend fun replaceEvents(packageId: Long, events: List<PackageEventEntity>) =
        withContext(Dispatchers.IO) {
            dao.deleteEventsForPackage(packageId)
            dao.insertEvents(events)
        }
}
