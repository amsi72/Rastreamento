package com.rastreamento

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rastreamento.data.AppDatabase
import com.rastreamento.data.PackageEntity
import com.rastreamento.data.PackageRepository
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PackageRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: PackageRepository

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = PackageRepository(db.packageDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertAndRetrievePackage() = runTest {
        val id = repository.addPackage(
            PackageEntity(
                code = "AA111222333BR",
                shipmentId = "99887766",
                description = "Teste"
            )
        )
        val loaded = repository.getPackageById(id)
        assertNotNull(loaded)
        assertEquals("99887766", loaded?.shipmentId)
        assertEquals(1, repository.getAllPackages().size)
    }
}
