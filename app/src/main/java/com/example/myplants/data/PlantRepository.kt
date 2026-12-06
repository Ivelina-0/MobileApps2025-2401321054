
package com.example.myplants.data

import androidx.lifecycle.LiveData

class PlantRepository(
    private val plantDao: PlantDao,
) {
    val allPlants: LiveData<List<Plant>> =
        plantDao.getAllPlants()

    fun getPlantById(id: Int): LiveData<Plant?> = plantDao.getPlantById(id)

    suspend fun insertPlant(plant: Plant): Long = plantDao.insertPlant(plant)

    suspend fun updatePlant(plant: Plant) {
        plantDao.updatePlant(plant)
    }

    suspend fun deletePlant(plant: Plant) {
        plantDao.deletePlant(plant)
    }

    suspend fun updatePlantPhoto(
        plantId: Int,
        imagePath: String,
    ): Int = plantDao.updatePlantPhoto(plantId, imagePath)
}
