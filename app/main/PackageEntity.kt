package com.rastreamento.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packages")
data class PackageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val carrier: String,
    val description: String,
    val status: String = "Cadastrado",
    val lastUpdate: Long = System.currentTimeMillis(),
    val delivered: Boolean = false,
    val source: String = "manual"
)