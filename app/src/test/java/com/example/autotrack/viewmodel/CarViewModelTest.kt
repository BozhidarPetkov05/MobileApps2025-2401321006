package com.example.autotrack.viewmodel

import android.app.Application
import com.example.autotrack.data.entity.Car
import com.example.autotrack.data.repository.CarRepository
import com.example.autotrack.datastore.PreferencesManager
import com.example.autotrack.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CarViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val carRepository: CarRepository = mockk(relaxed = true)
    private val preferencesManager: PreferencesManager = mockk(relaxed = true)

    private val carsFlow = MutableStateFlow<List<Car>>(emptyList())
    private val selectedCarIdFlow = MutableStateFlow<Int?>(null)

    private lateinit var viewModel: CarViewModel

    private val testCar1 = Car(id = 1, make = "Toyota", model = "Corolla", year = 2020, licensePlate = "ABC-123", mileage = 50000)
    private val testCar2 = Car(id = 2, make = "Honda", model = "Civic", year = 2022, licensePlate = "XYZ-789", mileage = 20000)

    @Before
    fun setUp() {
        every { carRepository.allCars } returns carsFlow
        every { preferencesManager.selectedCarId } returns selectedCarIdFlow

        viewModel = CarViewModel(
            application = application,
            carRepository = carRepository,
            preferencesManager = preferencesManager,
        )
    }

    @Test
    fun cars_emitsListFromRepository() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.cars.collect {} }
            carsFlow.value = listOf(testCar1, testCar2)

            assertEquals(listOf(testCar1, testCar2), viewModel.cars.value)
        }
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
    fun selectedCar_returnsMatchingCarForSelectedId() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.selectedCar.collect {} }
            carsFlow.value = listOf(testCar1, testCar2)
            selectedCarIdFlow.value = 2

            assertEquals(testCar2, viewModel.selectedCar.value)
        }
    }

    @Test
    fun selectedCar_returnsFirstCar_whenSelectedCarIdNotFound() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.selectedCar.collect {} }
            carsFlow.value = listOf(testCar1, testCar2)
            selectedCarIdFlow.value = 999

            assertEquals(testCar1, viewModel.selectedCar.value)
        }
    }

    @Test
    fun selectedCar_returnsNull_whenCarsListIsEmpty() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.selectedCar.collect {} }
            carsFlow.value = emptyList()
            selectedCarIdFlow.value = 1

            assertNull(viewModel.selectedCar.value)
        }
    }

    @Test
    fun selectCar_savesSelectedCarIdInPreferences() {
        runTest {
            viewModel.selectCar(2)

            coVerify { preferencesManager.saveSelectedCarId(2) }
        }
    }

    @Test
    fun addCar_insertsCar_andSelectsItIfNoCarSelected() {
        runTest {
            selectedCarIdFlow.value = null
            coEvery { carRepository.insertCar(testCar1) } returns 1L

            var callbackId = -1L
            viewModel.addCar(testCar1) { id ->
                callbackId = id
            }

            assertEquals(1L, callbackId)
            coVerify { carRepository.insertCar(testCar1) }
            coVerify { preferencesManager.saveSelectedCarId(1) }
        }
    }

    @Test
    fun addCar_insertsCar_andDoesNotSelectItIfCarAlreadySelected() {
        runTest {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.selectedCarId.collect {} }
            selectedCarIdFlow.value = 5
            coEvery { carRepository.insertCar(testCar2) } returns 2L

            var callbackId = -1L
            viewModel.addCar(testCar2) { id ->
                callbackId = id
            }

            assertEquals(2L, callbackId)
            coVerify { carRepository.insertCar(testCar2) }
            coVerify(exactly = 0) { preferencesManager.saveSelectedCarId(any()) }
        }
    }

    @Test
    fun updateCar_callsRepositoryUpdateCar() {
        runTest {
            viewModel.updateCar(testCar1)

            coVerify { carRepository.updateCar(testCar1) }
        }
    }

    @Test
    fun deleteCar_callsRepositoryDeleteCar() {
        runTest {
            viewModel.deleteCar(testCar1)

            coVerify { carRepository.deleteCar(testCar1) }
        }
    }
}
