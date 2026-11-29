package com.example.autotrack.viewmodel

import android.app.Application
import com.example.autotrack.data.entity.Car
import com.example.autotrack.data.repository.CarRepository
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GarageViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mockk(relaxed = true)
    private val carRepository: CarRepository = mockk(relaxed = true)

    private val carsFlow = MutableStateFlow<List<Car>>(emptyList())
    private lateinit var viewModel: GarageViewModel

    private val testCar1 = Car(id = 1, make = "BMW", model = "3 Series", year = 2021, licensePlate = "B-1234", mileage = 30000)
    private val testCar2 = Car(id = 2, make = "Audi", model = "A4", year = 2023, licensePlate = "A-5678", mileage = 15000)

    @Before
    fun setUp() {
        every { carRepository.allCars } returns carsFlow

        viewModel = GarageViewModel(
            application = application,
            carRepository = carRepository,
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
    fun getCarById_returnsCarFromRepository() {
        runTest {
            coEvery { carRepository.getCarById(1) } returns testCar1

            val result = viewModel.getCarById(1)

            assertEquals(testCar1, result)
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
