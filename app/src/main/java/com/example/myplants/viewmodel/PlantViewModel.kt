
package com.example.myplants.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantRepository
import kotlinx.coroutines.launch

class PlantViewModel(
    private val repository: PlantRepository
) : ViewModel() {

    val allPlants: LiveData<List<Plant>> =
        repository.allPlants

    fun getPlantById(id: Int): LiveData<Plant?> {
        return repository.getPlantById(id)
    }

    fun insertPlant(plant: Plant) {
        viewModelScope.launch {
            repository.insertPlant(plant)
        }
    }

    fun updatePlant(plant: Plant) {
        viewModelScope.launch {
            repository.updatePlant(plant)
        }
    }

    fun deletePlant(plant: Plant) {
        viewModelScope.launch {
            repository.deletePlant(plant)
        }
    }

    fun waterPlant(plant: Plant) {
        updatePlant(
            plant.copy(
                lastWatered = System.currentTimeMillis()
            )
        )
    }

    fun fertilizePlant(plant: Plant) {
        updatePlant(
            plant.copy(
                lastFertilized = System.currentTimeMillis()
            )
        )
    }

    suspend fun savePlant(plant: Plant) {
        repository.insertPlant(plant)
    }

    suspend fun savePlantChanges(plant: Plant) {
        repository.updatePlant(plant)
    }

    suspend fun removePlant(plant: Plant) {
        repository.deletePlant(plant)
    }

    suspend fun savePlantPhoto(
        plantId: Int,
        imagePath: String
    ): Int {
        return repository.updatePlantPhoto(plantId, imagePath)
    }

}
