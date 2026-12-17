package com.rastreamento.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packages")
data class PackageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String,
    val shipmentId: String? = null,
    val description: String = "",
    val carrier: String = "Correios",
    val lastStatus: String = "Aguardando atualização",
    val updatedAt: Long = System.currentTimeMillis()
)
