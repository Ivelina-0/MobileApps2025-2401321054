package com.example.myplants.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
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
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

class AddPlantFragment : Fragment(R.layout.fragment_add_plant) {
    private lateinit var viewModel: PlantViewModel
    private var currentPlant: Plant? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        val database = PlantDatabase.getDatabase(requireContext())
        val repository = PlantRepository(database.plantDao())
        val factory = PlantViewModelFactory(repository)

        viewModel =
            ViewModelProvider(
                requireActivity(),
                factory,
            )[PlantViewModel::class.java]

        val plantId = arguments?.getInt("plantId", -1) ?: -1
        val isEditMode = plantId != -1

        currentPlant = null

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
            view.findViewById<MaterialButton>(R.id.buttonSavePlant)

        val buttonCancel =
            view.findViewById<MaterialButton>(R.id.buttonCancel)

        if (isEditMode) {
            view
                .findViewById<TextView>(R.id.textFormTitle)
                .setText(R.string.edit_plant_title)

            view
                .findViewById<TextView>(R.id.textFormSubtitle)
                .setText(R.string.edit_plant_subtitle)

            buttonSave.setText(R.string.edit_plant_save)
            buttonSave.isEnabled = false

            var formLoaded = savedInstanceState != null

            viewModel
                .getPlantById(plantId)
                .observe(viewLifecycleOwner) { plant ->

                    if (plant != null) {
                        currentPlant = plant

                        if (!formLoaded) {
                            editPlantName.setText(plant.name)
                            editSpecies.setText(plant.species)
                            editLocation.setText(plant.location)

                            editWateringInterval.setText(
                                String.format(Locale.ROOT, "%d", plant.wateringInterval),
                            )

                            editFertilizingInterval.setText(
                                String.format(Locale.ROOT, "%d", plant.fertilizingInterval),
                            )

                            editSunlight.setText(plant.sunlight)
                            editNotes.setText(plant.notes)

                            formLoaded = true
                        }

                        buttonSave.isEnabled = true
                    } else {
                        findNavController().popBackStack()
                    }
                }
        }

        buttonSave.setOnClickListener {
            layoutPlantName.error = null
            layoutWateringInterval.error = null
            layoutFertilizingInterval.error = null

            val name = editPlantName.text.toString().trim()

            val wateringInterval =
                editWateringInterval.text
                    .toString()
                    .trim()
                    .toIntOrNull()

            val fertilizingInterval =
                editFertilizingInterval.text
                    .toString()
                    .trim()
                    .toIntOrNull()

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

            val existingPlant = currentPlant

            if (isEditMode && existingPlant == null) {
                return@setOnClickListener
            }

            val plant =
                (existingPlant ?: Plant(name = name)).copy(
                    name = name,
                    species = editSpecies.text.toString().trim(),
                    location = editLocation.text.toString().trim(),
                    wateringInterval = wateringInterval,
                    fertilizingInterval = fertilizingInterval,
                    sunlight = editSunlight.text.toString().trim(),
                    notes = editNotes.text.toString().trim(),
                )

            buttonSave.isEnabled = false
            buttonCancel.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    if (isEditMode) {
                        viewModel.savePlantChanges(plant)
                    } else {
                        viewModel.savePlant(plant)
                    }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    buttonSave.isEnabled = true
                    buttonCancel.isEnabled = true

                    val message =
                        if (isEditMode) {
                            R.string.error_plant_update
                        } else {
                            R.string.error_plant_save
                        }

                    Toast
                        .makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_SHORT,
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
