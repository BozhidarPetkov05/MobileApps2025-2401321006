package com.example.autotrack.viewmodel

import android.app.Application
import com.example.autotrack.data.database.dao.CarDao
import com.example.autotrack.data.database.dao.FuelRecordDao
import com.example.autotrack.data.database.dao.MaintenanceDao
import com.example.autotrack.data.entity.Car
import com.example.autotrack.data.entity.FuelRecord
import com.example.autotrack.data.repository.FuelRepository
import com.example.autotrack.datastore.PreferencesManager
import com.example.autotrack.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FuelViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val fuelRepository: FuelRepository = mockk(relaxed = true)
    private val preferencesManager: PreferencesManager = mockk(relaxed = true)
    private val carDao: CarDao = mockk(relaxed = true)
    private val fuelRecordDao: FuelRecordDao = mockk(relaxed = true)
    private val maintenanceDao: MaintenanceDao = mockk(relaxed = true)

    private val selectedCarIdFlow = MutableStateFlow<Int?>(null)
    private lateinit var viewModel: FuelViewModel

    private val testFuelRecord = FuelRecord(
        id = 1,
        carId = 1,
        date = 1700000000000L,
        liters = 45.0,
        fuelType = "Gasoline",
        price = 90.0,
        odometer = 12000,
    )
    private val testCar = Car(id = 1, make = "Ford", model = "Focus", year = 2018, licensePlate = "K-1234", mileage = 10000)

    @Before
    fun setUp() {
        every { preferencesManager.selectedCarId } returns selectedCarIdFlow

        viewModel = FuelViewModel(
            application = application,
            fuelRepository = fuelRepository,
            preferencesManager = preferencesManager,
            carDao = carDao,
            fuelRecordDao = fuelRecordDao,
            maintenanceDao = maintenanceDao,
        )
    }

    @Test
    fun selectedCarId_emitsFromPreferencesManager() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.selectedCarId.collect {} }
            selectedCarIdFlow.value = 1

            assertEquals(1, viewModel.selectedCarId.value)
        }
    }

    @Test
    fun fuelRecords_whenCarIdSelected_emitsRecordsForCar() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.fuelRecords.collect {} }
            every { fuelRepository.getFuelRecordsForCar(1) } returns flowOf(listOf(testFuelRecord))

            selectedCarIdFlow.value = 1

            assertEquals(listOf(testFuelRecord), viewModel.fuelRecords.value)
        }
    }

    @Test
    fun fuelRecords_whenCarIdIsNull_emitsEmptyList() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.fuelRecords.collect {} }
            selectedCarIdFlow.value = null

            assertEquals(emptyList<FuelRecord>(), viewModel.fuelRecords.value)
        }
    }

    @Test
    fun getFuelRecordById_returnsRecordFromRepository() {
        runTest {
            coEvery { fuelRepository.getFuelRecordById(1) } returns testFuelRecord

            val result = viewModel.getFuelRecordById(1)

            assertEquals(testFuelRecord, result)
        }
    }

    @Test
    fun addFuelRecord_insertsRecord_updatesCarMileageWhenHigher_andCallsOnComplete() {
        runTest {
            coEvery { carDao.getCarById(1) } returns testCar
            coEvery { fuelRecordDao.getFuelRecordsList(1) } returns listOf(testFuelRecord)
            coEvery { maintenanceDao.getMaintenanceList(1) } returns emptyList()

            var onCompleteCalled = false
            viewModel.addFuelRecord(testFuelRecord) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { fuelRepository.insertFuelRecord(testFuelRecord) }
            coVerify { carDao.updateCar(match { it.mileage == 12000 }) }
        }
    }

    @Test
    fun addFuelRecord_doesNotUpdateCarMileageWhenLower_andCallsOnComplete() {
        runTest {
            val carWithHigherMileage = testCar.copy(mileage = 15000)
            coEvery { carDao.getCarById(1) } returns carWithHigherMileage
            coEvery { fuelRecordDao.getFuelRecordsList(1) } returns listOf(testFuelRecord)
            coEvery { maintenanceDao.getMaintenanceList(1) } returns emptyList()

            var onCompleteCalled = false
            viewModel.addFuelRecord(testFuelRecord) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { fuelRepository.insertFuelRecord(testFuelRecord) }
            coVerify(exactly = 0) { carDao.updateCar(any()) }
        }
    }

    @Test
    fun updateFuelRecord_updatesRecord_andCallsOnComplete() {
        runTest {
            coEvery { carDao.getCarById(1) } returns testCar

            var onCompleteCalled = false
            viewModel.updateFuelRecord(testFuelRecord) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { fuelRepository.updateFuelRecord(testFuelRecord) }
        }
    }

    @Test
    fun deleteFuelRecord_deletesRecord_andCallsOnComplete() {
        runTest {
            var onCompleteCalled = false
            viewModel.deleteFuelRecord(testFuelRecord) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { fuelRepository.deleteFuelRecord(testFuelRecord) }
        }
    }
}
