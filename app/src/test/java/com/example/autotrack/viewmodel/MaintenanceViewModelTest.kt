package com.example.autotrack.viewmodel

import android.app.Application
import com.example.autotrack.data.database.dao.CarDao
import com.example.autotrack.data.database.dao.FuelRecordDao
import com.example.autotrack.data.database.dao.MaintenanceDao
import com.example.autotrack.data.entity.Car
import com.example.autotrack.data.entity.Maintenance
import com.example.autotrack.data.entity.Reminder
import com.example.autotrack.data.repository.MaintenanceRepository
import com.example.autotrack.data.repository.ReminderRepository
import com.example.autotrack.datastore.PreferencesManager
import com.example.autotrack.util.MainDispatcherRule
import com.example.autotrack.util.ReminderScheduler
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MaintenanceViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val alarmManager: android.app.AlarmManager = mockk(relaxed = true)
    private val maintenanceRepository: MaintenanceRepository = mockk(relaxed = true)
    private val reminderRepository: ReminderRepository = mockk(relaxed = true)
    private val preferencesManager: PreferencesManager = mockk(relaxed = true)
    private val carDao: CarDao = mockk(relaxed = true)
    private val fuelRecordDao: FuelRecordDao = mockk(relaxed = true)
    private val maintenanceDao: MaintenanceDao = mockk(relaxed = true)

    private val selectedCarIdFlow = MutableStateFlow<Int?>(null)
    private lateinit var viewModel: MaintenanceViewModel

    private val testCar = Car(id = 1, make = "Mercedes", model = "C-Class", year = 2019, licensePlate = "M-9999", mileage = 40000)
    private val testMaintenance = Maintenance(id = 1, carId = 1, title = "Oil Change", description = "Synthetic oil", date = 1700000000000L, cost = 120.0, odometer = 45000)
    private val testReminder = Reminder(id = 1, carId = 1, title = "Tire Rotation", dueDate = 1710000000000L, dueMileage = 50000, isCompleted = false)

    @Before
    fun setUp() {
        mockkObject(ReminderScheduler)
        every { ReminderScheduler.scheduleReminder(any(), any(), any(), any()) } just runs
        every { ReminderScheduler.cancelReminder(any(), any()) } just runs

        every { application.getSystemService(android.content.Context.ALARM_SERVICE) } returns alarmManager
        every { preferencesManager.selectedCarId } returns selectedCarIdFlow

        viewModel = MaintenanceViewModel(
            application = application,
            maintenanceRepository = maintenanceRepository,
            reminderRepository = reminderRepository,
            preferencesManager = preferencesManager,
            carDao = carDao,
            fuelRecordDao = fuelRecordDao,
            maintenanceDao = maintenanceDao,
        )
    }

    @After
    fun tearDown() {
        unmockkObject(ReminderScheduler)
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
    fun maintenanceRecords_whenCarIdSelected_emitsRecordsForCar() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.maintenanceRecords.collect {} }
            every { maintenanceRepository.getMaintenanceForCar(1) } returns flowOf(listOf(testMaintenance))

            selectedCarIdFlow.value = 1

            assertEquals(listOf(testMaintenance), viewModel.maintenanceRecords.value)
        }
    }

    @Test
    fun maintenanceRecords_whenCarIdIsNull_emitsEmptyList() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.maintenanceRecords.collect {} }
            selectedCarIdFlow.value = null

            assertEquals(emptyList<Maintenance>(), viewModel.maintenanceRecords.value)
        }
    }

    @Test
    fun reminders_whenCarIdSelected_emitsRemindersForCar() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.reminders.collect {} }
            every { reminderRepository.getRemindersForCar(1) } returns flowOf(listOf(testReminder))

            selectedCarIdFlow.value = 1

            assertEquals(listOf(testReminder), viewModel.reminders.value)
        }
    }

    @Test
    fun reminders_whenCarIdIsNull_emitsEmptyList() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.reminders.collect {} }
            selectedCarIdFlow.value = null

            assertEquals(emptyList<Reminder>(), viewModel.reminders.value)
        }
    }

    @Test
    fun getMaintenanceById_returnsRecordFromRepository() {
        runTest {
            coEvery { maintenanceRepository.getMaintenanceById(1) } returns testMaintenance

            val result = viewModel.getMaintenanceById(1)

            assertEquals(testMaintenance, result)
        }
    }

    @Test
    fun getReminderById_returnsReminderFromRepository() {
        runTest {
            coEvery { reminderRepository.getReminderById(1) } returns testReminder

            val result = viewModel.getReminderById(1)

            assertEquals(testReminder, result)
        }
    }

    @Test
    fun addMaintenance_insertsRecord_updatesCarMileageWhenHigher_andCallsOnComplete() {
        runTest {
            coEvery { carDao.getCarById(1) } returns testCar
            coEvery { fuelRecordDao.getFuelRecordsList(1) } returns emptyList()
            coEvery { maintenanceDao.getMaintenanceList(1) } returns listOf(testMaintenance)

            var onCompleteCalled = false
            viewModel.addMaintenance(testMaintenance) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { maintenanceRepository.insertMaintenance(testMaintenance) }
            coVerify { carDao.updateCar(match { it.mileage == 45000 }) }
        }
    }

    @Test
    fun addMaintenance_doesNotUpdateCarMileageWhenLower_andCallsOnComplete() {
        runTest {
            val carWithHigherMileage = testCar.copy(mileage = 50000)
            coEvery { carDao.getCarById(1) } returns carWithHigherMileage
            coEvery { fuelRecordDao.getFuelRecordsList(1) } returns emptyList()
            coEvery { maintenanceDao.getMaintenanceList(1) } returns listOf(testMaintenance)

            var onCompleteCalled = false
            viewModel.addMaintenance(testMaintenance) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { maintenanceRepository.insertMaintenance(testMaintenance) }
            coVerify(exactly = 0) { carDao.updateCar(any()) }
        }
    }

    @Test
    fun updateMaintenance_updatesRecord_andCallsOnComplete() {
        runTest {
            coEvery { carDao.getCarById(1) } returns testCar

            var onCompleteCalled = false
            viewModel.updateMaintenance(testMaintenance) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { maintenanceRepository.updateMaintenance(testMaintenance) }
        }
    }

    @Test
    fun deleteMaintenance_deletesRecord_andCallsOnComplete() {
        runTest {
            var onCompleteCalled = false
            viewModel.deleteMaintenance(testMaintenance) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { maintenanceRepository.deleteMaintenance(testMaintenance) }
        }
    }

    @Test
    fun addReminder_insertsReminder_schedulesReminder_andCallsOnComplete() {
        runTest {
            var onCompleteCalled = false
            viewModel.addReminder(testReminder) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { reminderRepository.insertReminder(testReminder) }
            verify { ReminderScheduler.scheduleReminder(any(), testReminder.hashCode(), testReminder.title, testReminder.dueDate) }
        }
    }

    @Test
    fun updateReminder_updatesReminder_schedulesReminder_andCallsOnComplete() {
        runTest {
            var onCompleteCalled = false
            viewModel.updateReminder(testReminder) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { reminderRepository.updateReminder(testReminder) }
            verify { ReminderScheduler.scheduleReminder(any(), testReminder.hashCode(), testReminder.title, testReminder.dueDate) }
        }
    }

    @Test
    fun deleteReminder_deletesReminder_cancelsReminder_andCallsOnComplete() {
        runTest {
            var onCompleteCalled = false
            viewModel.deleteReminder(testReminder) {
                onCompleteCalled = true
            }

            assertTrue(onCompleteCalled)
            coVerify { reminderRepository.deleteReminder(testReminder) }
            verify { ReminderScheduler.cancelReminder(any(), testReminder.hashCode()) }
        }
    }
}
