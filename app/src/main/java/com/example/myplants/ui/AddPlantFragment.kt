package com.example.myplants.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myplants.R
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantDatabase
import com.example.myplants.data.PlantRepository
import com.example.myplants.viewmodel.PlantViewModel
import com.example.myplants.viewmodel.PlantViewModelFactory
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class AddPlantFragment : Fragment(R.layout.fragment_add_plant) {

    private lateinit var viewModel: PlantViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val database = PlantDatabase.getDatabase(requireContext())
        val repository = PlantRepository(database.plantDao())
        val factory = PlantViewModelFactory(repository)

        viewModel = ViewModelProvider(
            requireActivity(),
            factory
        )[PlantViewModel::class.java]

        val editPlantName =
            view.findViewById<TextInputEditText>(R.id.editPlantName)

        val editSpecies =
            view.findViewById<TextInputEditText>(R.id.editSpecies)

        val editLocation =
            view.findViewById<TextInputEditText>(R.id.editLocation)

        val editWateringInterval =
            view.findViewById<TextInputEditText>(R.id.editWateringInterval)

        val editFertilizingInterval =
            view.findViewById<TextInputEditText>(R.id.editFertilizingInterval)

        val editSunlight =
            view.findViewById<TextInputEditText>(R.id.editSunlight)

        val editNotes =
            view.findViewById<TextInputEditText>(R.id.editNotes)

        val layoutPlantName =
            view.findViewById<TextInputLayout>(R.id.layoutPlantName)

        val layoutWateringInterval =
            view.findViewById<TextInputLayout>(R.id.layoutWateringInterval)

        val layoutFertilizingInterval =
            view.findViewById<TextInputLayout>(R.id.layoutFertilizingInterval)

        val buttonSave =
            view.findViewById<View>(R.id.buttonSavePlant)

        val buttonCancel =
            view.findViewById<View>(R.id.buttonCancel)

        buttonSave.setOnClickListener {

            layoutPlantName.error = null
            layoutWateringInterval.error = null
            layoutFertilizingInterval.error = null

            val name = editPlantName.text.toString().trim()

            val wateringInterval =
                editWateringInterval.text.toString().trim().toIntOrNull()

            val fertilizingInterval =
                editFertilizingInterval.text.toString().trim().toIntOrNull()

            if (name.isBlank()) {
                layoutPlantName.error =
                    getString(R.string.error_plant_name)
                editPlantName.requestFocus()
                return@setOnClickListener
            }

            if (wateringInterval == null || wateringInterval <= 0) {
                layoutWateringInterval.error =
                    getString(R.string.error_plant_interval)
                editWateringInterval.requestFocus()
                return@setOnClickListener
            }

            if (fertilizingInterval == null || fertilizingInterval <= 0) {
                layoutFertilizingInterval.error =
                    getString(R.string.error_plant_interval)
                editFertilizingInterval.requestFocus()
                return@setOnClickListener
            }

            val plant = Plant(
                name = name,
                species = editSpecies.text.toString().trim(),
                location = editLocation.text.toString().trim(),
                wateringInterval = wateringInterval,
                fertilizingInterval = fertilizingInterval,
                sunlight = editSunlight.text.toString().trim(),
                notes = editNotes.text.toString().trim()
            )

            buttonSave.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    viewModel.savePlant(plant)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    buttonSave.isEnabled = true

                    Toast.makeText(
                        requireContext(),
                        R.string.error_plant_save,
                        Toast.LENGTH_SHORT
                    ).show()

                    return@launch
                }

                findNavController().popBackStack()
            }
        }

        buttonCancel.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
