package com.example.autotrack.data.repository

import com.example.autotrack.data.database.dao.MaintenanceDao
import com.example.autotrack.data.entity.Maintenance
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MaintenanceRepositoryTest {

    private val maintenanceDao: MaintenanceDao = mockk(relaxed = true)
    private lateinit var maintenanceRepository: MaintenanceRepository

    private val testMaintenance = Maintenance(
        id = 1,
        carId = 1,
        title = "Brake Replacement",
        description = "Front brake pads",
        date = 1700000000000L,
        cost = 250.0,
        odometer = 40000
    )

    @Before
    fun setUp() {
        maintenanceRepository = MaintenanceRepository(maintenanceDao)
    }

    @Test
    fun getMaintenanceForCar_delegatesToMaintenanceDao() {
        runTest {
            every { maintenanceDao.getMaintenanceForCar(1) } returns flowOf(listOf(testMaintenance))

            val result = maintenanceRepository.getMaintenanceForCar(1).first()

            assertEquals(listOf(testMaintenance), result)
            verify { maintenanceDao.getMaintenanceForCar(1) }
        }
    }

    @Test
    fun getMaintenanceById_delegatesToMaintenanceDao() {
        runTest {
            coEvery { maintenanceDao.getMaintenanceById(1) } returns testMaintenance

            val result = maintenanceRepository.getMaintenanceById(1)

            assertEquals(testMaintenance, result)
            coVerify { maintenanceDao.getMaintenanceById(1) }
        }
    }

    @Test
    fun insertMaintenance_delegatesToMaintenanceDao() {
        runTest {
            maintenanceRepository.insertMaintenance(testMaintenance)

            coVerify { maintenanceDao.insertMaintenance(testMaintenance) }
        }
    }

    @Test
    fun updateMaintenance_delegatesToMaintenanceDao() {
        runTest {
            maintenanceRepository.updateMaintenance(testMaintenance)

            coVerify { maintenanceDao.updateMaintenance(testMaintenance) }
        }
    }

    @Test
    fun deleteMaintenance_delegatesToMaintenanceDao() {
        runTest {
            maintenanceRepository.deleteMaintenance(testMaintenance)

            coVerify { maintenanceDao.deleteMaintenance(testMaintenance) }
        }
    }
}
