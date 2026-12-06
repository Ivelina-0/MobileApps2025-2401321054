
package com.example.myplants.data

import androidx.lifecycle.LiveData

class PlantRepository(private val plantDao: PlantDao) {

    val allPlants: LiveData<List<Plant>> =
        plantDao.getAllPlants()

    fun getPlantById(id: Int): LiveData<Plant?> {
        return plantDao.getPlantById(id)
    }

    suspend fun insertPlant(plant: Plant): Long {
        return plantDao.insertPlant(plant)
    }

    suspend fun updatePlant(plant: Plant) {
        plantDao.updatePlant(plant)
    }

    suspend fun deletePlant(plant: Plant) {
        plantDao.deletePlant(plant)
    }

    suspend fun updatePlantPhoto(
        plantId: Int,
        imagePath: String
    ): Int {
        return plantDao.updatePlantPhoto(plantId, imagePath)
    }

}
