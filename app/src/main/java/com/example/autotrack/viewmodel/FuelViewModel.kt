package com.example.autotrack.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.autotrack.data.database.AppDatabase
import com.example.autotrack.data.entity.FuelRecord
import com.example.autotrack.data.repository.FuelRepository
import com.example.autotrack.datastore.PreferencesManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FuelViewModel @JvmOverloads constructor(
    application: Application,
    private val fuelRepository: FuelRepository = FuelRepository(AppDatabase.getDatabase(application).fuelRecordDao()),
    private val preferencesManager: PreferencesManager = PreferencesManager(application),
    private val carDao: com.example.autotrack.data.database.dao.CarDao = AppDatabase.getDatabase(application).carDao(),
    private val fuelRecordDao: com.example.autotrack.data.database.dao.FuelRecordDao = AppDatabase.getDatabase(application).fuelRecordDao(),
    private val maintenanceDao: com.example.autotrack.data.database.dao.MaintenanceDao = AppDatabase.getDatabase(application).maintenanceDao()
) : AndroidViewModel(application) {

    val selectedCarId: StateFlow<Int?> = preferencesManager.selectedCarId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val fuelRecords: StateFlow<List<FuelRecord>> = selectedCarId
        .flatMapLatest { carId ->
            if (carId != null && carId > 0) {
                fuelRepository.getFuelRecordsForCar(carId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getFuelRecordById(id: Int): FuelRecord? {
        return fuelRepository.getFuelRecordById(id)
    }

    private suspend fun updateCarMileageIfNeeded(carId: Int) {
        val car = carDao.getCarById(carId) ?: return
        val fuelRecordsList = fuelRecordDao.getFuelRecordsList(carId)
        val maintenanceRecords = maintenanceDao.getMaintenanceList(carId)

        val maxFuelOdom = fuelRecordsList.maxOfOrNull { it.odometer } ?: 0
        val maxMaintOdom = maintenanceRecords.maxOfOrNull { it.odometer } ?: 0
        val highestOdom = maxOf(car.mileage, maxFuelOdom, maxMaintOdom)

        if (highestOdom > car.mileage) {
            val updatedCar = car.copy(mileage = highestOdom)
            carDao.updateCar(updatedCar)
        }
    }

    fun addFuelRecord(fuelRecord: FuelRecord, onComplete: () -> Unit) {
        viewModelScope.launch {
            fuelRepository.insertFuelRecord(fuelRecord)
            updateCarMileageIfNeeded(fuelRecord.carId)
            onComplete()
        }
    }

    fun updateFuelRecord(fuelRecord: FuelRecord, onComplete: () -> Unit) {
        viewModelScope.launch {
            fuelRepository.updateFuelRecord(fuelRecord)
            updateCarMileageIfNeeded(fuelRecord.carId)
            onComplete()
        }
    }

    fun deleteFuelRecord(fuelRecord: FuelRecord, onComplete: () -> Unit) {
        viewModelScope.launch {
            fuelRepository.deleteFuelRecord(fuelRecord)
            onComplete()
        }
    }
}
