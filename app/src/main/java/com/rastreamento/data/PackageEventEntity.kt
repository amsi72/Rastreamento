package com.rastreamento.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "package_events",
    foreignKeys = [
        ForeignKey(
            entity = PackageEntity::class,
            parentColumns = ["id"],
            childColumns = ["packageId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("packageId")]
)
data class PackageEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val packageId: Long,
    val timestamp: Long,
    val status: String,
    val description: String
)
