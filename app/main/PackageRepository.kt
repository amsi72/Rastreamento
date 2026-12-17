package com.rastreamento.data

import kotlinx.coroutines.flow.Flow

class PackageRepository(private val dao: PackageDao) {
    fun observeAll(): Flow<List<PackageEntity>> = dao.observeAll()
    suspend fun getAll(): List<PackageEntity> = dao.getAll()
    suspend fun add(pkg: PackageEntity) = dao.insert(pkg)
    suspend fun update(pkg: PackageEntity) = dao.update(pkg)
    suspend fun remove(pkg: PackageEntity) = dao.delete(pkg)
    suspend fun clearAll() = dao.clear()
}