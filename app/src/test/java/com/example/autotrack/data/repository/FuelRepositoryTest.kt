package com.example.autotrack.data.repository

import com.example.autotrack.data.database.dao.FuelRecordDao
import com.example.autotrack.data.entity.FuelRecord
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

class FuelRepositoryTest {

    private val fuelRecordDao: FuelRecordDao = mockk(relaxed = true)
    private lateinit var fuelRepository: FuelRepository

    private val testFuelRecord = FuelRecord(
        id = 1,
        carId = 1,
        date = 1700000000000L,
        liters = 50.0,
        fuelType = "Diesel",
        price = 100.0,
        odometer = 30000
    )

    @Before
    fun setUp() {
        fuelRepository = FuelRepository(fuelRecordDao)
    }

    @Test
    fun getFuelRecordsForCar_delegatesToFuelRecordDao() {
        runTest {
            every { fuelRecordDao.getFuelRecordsForCar(1) } returns flowOf(listOf(testFuelRecord))

            val records = fuelRepository.getFuelRecordsForCar(1).first()

            assertEquals(listOf(testFuelRecord), records)
            verify { fuelRecordDao.getFuelRecordsForCar(1) }
        }
    }

    @Test
    fun getFuelRecordById_delegatesToFuelRecordDao() {
        runTest {
            coEvery { fuelRecordDao.getFuelRecordById(1) } returns testFuelRecord

            val result = fuelRepository.getFuelRecordById(1)

            assertEquals(testFuelRecord, result)
            coVerify { fuelRecordDao.getFuelRecordById(1) }
        }
    }

    @Test
    fun insertFuelRecord_delegatesToFuelRecordDao() {
        runTest {
            fuelRepository.insertFuelRecord(testFuelRecord)

            coVerify { fuelRecordDao.insertFuelRecord(testFuelRecord) }
        }
    }

    @Test
    fun updateFuelRecord_delegatesToFuelRecordDao() {
        runTest {
            fuelRepository.updateFuelRecord(testFuelRecord)

            coVerify { fuelRecordDao.updateFuelRecord(testFuelRecord) }
        }
    }

    @Test
    fun deleteFuelRecord_delegatesToFuelRecordDao() {
        runTest {
            fuelRepository.deleteFuelRecord(testFuelRecord)

            coVerify { fuelRecordDao.deleteFuelRecord(testFuelRecord) }
        }
    }
}
