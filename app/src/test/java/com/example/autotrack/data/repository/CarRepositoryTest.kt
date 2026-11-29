package com.example.autotrack.data.repository

import com.example.autotrack.data.database.dao.CarDao
import com.example.autotrack.data.entity.Car
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CarRepositoryTest {

    private val carDao: CarDao = mockk(relaxed = true)
    private val carsFlow = MutableStateFlow<List<Car>>(emptyList())
    private lateinit var carRepository: CarRepository

    private val testCar1 = Car(id = 1, make = "Toyota", model = "Camry", year = 2021, licensePlate = "ABC-123", mileage = 25000)
    private val testCar2 = Car(id = 2, make = "Honda", model = "Accord", year = 2022, licensePlate = "XYZ-789", mileage = 15000)

    @Before
    fun setUp() {
        every { carDao.getAllCars() } returns carsFlow
        carRepository = CarRepository(carDao)
    }

    @Test
    fun allCars_delegatesToCarDaoGetAllCars() {
        runTest {
            carsFlow.value = listOf(testCar1, testCar2)

            val cars = carRepository.allCars.first()

            assertEquals(listOf(testCar1, testCar2), cars)
            verify { carDao.getAllCars() }
        }
    }

    @Test
    fun getCarById_delegatesToCarDaoGetCarById() {
        runTest {
            coEvery { carDao.getCarById(1) } returns testCar1

            val car = carRepository.getCarById(1)

            assertEquals(testCar1, car)
            coVerify { carDao.getCarById(1) }
        }
    }

    @Test
    fun insertCar_delegatesToCarDaoInsertCar() {
        runTest {
            coEvery { carDao.insertCar(testCar1) } returns 10L

            val id = carRepository.insertCar(testCar1)

            assertEquals(10L, id)
            coVerify { carDao.insertCar(testCar1) }
        }
    }

    @Test
    fun updateCar_delegatesToCarDaoUpdateCar() {
        runTest {
            carRepository.updateCar(testCar1)

            coVerify { carDao.updateCar(testCar1) }
        }
    }

    @Test
    fun deleteCar_delegatesToCarDaoDeleteCar() {
        runTest {
            carRepository.deleteCar(testCar1)

            coVerify { carDao.deleteCar(testCar1) }
        }
    }
}
