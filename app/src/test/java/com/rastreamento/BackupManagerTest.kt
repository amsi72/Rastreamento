package com.rastreamento

import com.rastreamento.backup.BackupManager
import com.rastreamento.data.PackageEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {

    @Test
    fun roundTrip_preservesPackagesAndShipmentId() {
        val original = listOf(
            PackageEntity(
                id = 1L,
                code = "BR123456789BR",
                shipmentId = "42001234567",
                description = "Pedido ML",
                carrier = "Mercado Livre",
                lastStatus = "shipped",
                updatedAt = 1700000000000L
            )
        )

        val json = BackupManager.toJson(original)
        val restored = BackupManager.fromJson(json)

        assertTrue(restored.isSuccess)
        assertEquals(original, restored.getOrThrow())
    }

    @Test
    fun fromJson_blankReturnsEmptyList() {
        val result = BackupManager.fromJson("   ")
        assertTrue(result.isSuccess)
        assertTrue(result.getOrThrow().isEmpty())
    }

    @Test
    fun fromJson_invalidReturnsFailure() {
        val result = BackupManager.fromJson("{invalid-json")
        assertTrue(result.isFailure)
    }
}
