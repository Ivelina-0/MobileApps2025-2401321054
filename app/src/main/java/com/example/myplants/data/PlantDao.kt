
package com.example.myplants.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query

@Dao
interface PlantDao {

    @Insert
    suspend fun insertPlant(plant: Plant): Long

    @Query("SELECT * FROM plants ORDER BY name ASC")
    fun getAllPlants(): LiveData<List<Plant>>

    @Query("SELECT * FROM plants WHERE id = :id")
    fun getPlantById(id: Int): LiveData<Plant?>

    @Update
    suspend fun updatePlant(plant: Plant)

    @Delete
    suspend fun deletePlant(plant: Plant)

    @Query("UPDATE plants SET imagePath = :imagePath WHERE id = :plantId")
    suspend fun updatePlantPhoto(
        plantId: Int,
        imagePath: String
    ): Int

}
