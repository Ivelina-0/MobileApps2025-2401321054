
package com.example.myplants.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val species: String = "",
    val location: String = "",
    val acquisitionDate: Long = System.currentTimeMillis(),
    val wateringInterval: Int = 7,
    val lastWatered: Long = System.currentTimeMillis(),
    val fertilizingInterval: Int = 30,
    val lastFertilized: Long? = null,
    val sunlight: String = "",
    val condition: String = "Healthy",
    val notes: String = "",
    val imagePath: String? = null,
)
