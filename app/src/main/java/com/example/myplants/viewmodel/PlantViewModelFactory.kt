
package com.example.myplants.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myplants.data.PlantRepository

class PlantViewModelFactory(
    private val repository: PlantRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(PlantViewModel::class.java)) {
            return PlantViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
