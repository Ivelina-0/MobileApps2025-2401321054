package com.example.myplants.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.myplants.R
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantDatabase
import com.example.myplants.data.PlantRepository
import com.example.myplants.viewmodel.PlantViewModel
import com.example.myplants.viewmodel.PlantViewModelFactory
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PlantDetailsFragment : Fragment(R.layout.fragment_plant_details) {

    private lateinit var viewModel: PlantViewModel

    private var currentPlant: Plant? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val database = PlantDatabase.getDatabase(requireContext())
        val repository = PlantRepository(database.plantDao())
        val factory = PlantViewModelFactory(repository)

        viewModel = ViewModelProvider(
            requireActivity(),
            factory
        )[PlantViewModel::class.java]

        val plantId = requireArguments().getInt("plantId")

        viewModel.getPlantById(plantId).observe(viewLifecycleOwner) { plant ->
            currentPlant = plant

            if (plant != null) {
                displayPlant(view, plant)
            } else {
                findNavController().popBackStack()
            }
        }

        view.findViewById<View>(R.id.buttonDetailsBack)
            .setOnClickListener {
                findNavController().popBackStack()
            }


        view.findViewById<View>(R.id.buttonEditPlant)
            .setOnClickListener {
                currentPlant?.let { plant ->

                    val arguments = Bundle().apply {
                        putInt("plantId", plant.id)
                    }

                    findNavController().navigate(
                        R.id.action_plantDetailsFragment_to_addPlantFragment,
                        arguments
                    )
                }
            }


        val buttonDelete =
            view.findViewById<View>(R.id.buttonDeletePlant)

        buttonDelete.setOnClickListener {
            currentPlant?.let { plant ->

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.details_delete_title)
                    .setMessage(
                        getString(
                            R.string.details_delete_message,
                            plant.name
                        )
                    )
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.details_delete_confirm) { _, _ ->

                        buttonDelete.isEnabled = false

                        viewLifecycleOwner.lifecycleScope.launch {
                            try {
                                viewModel.removePlant(plant)

                                if (findNavController().currentDestination?.id ==
                                    R.id.plantDetailsFragment
                                ) {
                                    findNavController().popBackStack()
                                }

                            } catch (exception: CancellationException) {
                                throw exception

                            } catch (exception: Exception) {
                                android.util.Log.e("PlantDetails", "Delete failed", exception)
                                buttonDelete.isEnabled = true

                                Toast.makeText(
                                    requireContext(),
                                    R.string.error_plant_delete,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    .show()
            }
        }


        val buttonWatered =
            view.findViewById<View>(R.id.buttonMarkWatered)

        val buttonFertilized =
            view.findViewById<View>(R.id.buttonMarkFertilized)

        fun recordCare(isWatering: Boolean) {

            val plant = currentPlant ?: return

            val updatedPlant = if (isWatering) {
                plant.copy(
                    lastWatered = System.currentTimeMillis()
                )
            } else {
                plant.copy(
                    lastFertilized = System.currentTimeMillis()
                )
            }

            buttonWatered.isEnabled = false
            buttonFertilized.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    viewModel.savePlantChanges(updatedPlant)

                    currentPlant = updatedPlant
                    displayPlant(view, updatedPlant)

                    val message = if (isWatering) {
                        R.string.details_watered_success
                    } else {
                        R.string.details_fertilized_success
                    }

                    Toast.makeText(
                        requireContext(),
                        message,
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (exception: CancellationException) {
                    throw exception

                } catch (exception: Exception) {

                    android.util.Log.e(
                        "PlantDetails",
                        "Care update failed",
                        exception
                    )

                    Toast.makeText(
                        requireContext(),
                        R.string.error_plant_care,
                        Toast.LENGTH_SHORT
                    ).show()

                } finally {
                    buttonWatered.isEnabled = true
                    buttonFertilized.isEnabled = true
                }
            }
        }

        buttonWatered.setOnClickListener {
            recordCare(true)
        }

        buttonFertilized.setOnClickListener {
            recordCare(false)
        }

    }

    private fun displayPlant(view: View, plant: Plant) {

        val notSpecified = getString(R.string.details_not_specified)

        view.findViewById<TextView>(R.id.textDetailsName).text =
            plant.name

        view.findViewById<TextView>(R.id.textDetailsSpecies).text =
            plant.species.ifBlank { notSpecified }

        view.findViewById<TextView>(R.id.textDetailsLocation).text =
            getString(
                R.string.details_location_format,
                plant.location.ifBlank { notSpecified }
            )

        view.findViewById<TextView>(R.id.textDetailsSunlight).text =
            getString(
                R.string.details_sunlight_format,
                plant.sunlight.ifBlank { notSpecified }
            )

        view.findViewById<TextView>(R.id.textDetailsCondition).text =
            getString(
                R.string.details_condition_format,
                plant.condition
            )

        view.findViewById<TextView>(R.id.textDetailsAcquired).text =
            getString(
                R.string.details_acquired_format,
                formatDate(plant.acquisitionDate)
            )

        view.findViewById<TextView>(R.id.textDetailsWatering).text =
            resources.getQuantityString(
                R.plurals.plant_watering_interval,
                plant.wateringInterval,
                plant.wateringInterval
            )

        view.findViewById<TextView>(R.id.textLastWatered).text =
            getString(
                R.string.details_last_watered,
                formatDate(plant.lastWatered)
            )

        view.findViewById<TextView>(R.id.textNextWatering).text =
            getString(
                R.string.details_next_watering,
                formatDate(
                    calculateNextDate(
                        plant.lastWatered,
                        plant.wateringInterval
                    )
                )
            )

        view.findViewById<TextView>(R.id.textDetailsFertilizing).text =
            resources.getQuantityString(
                R.plurals.plant_fertilizing_interval,
                plant.fertilizingInterval,
                plant.fertilizingInterval
            )

        val lastFertilizedText = plant.lastFertilized?.let {
            formatDate(it)
        } ?: getString(R.string.details_not_recorded)

        view.findViewById<TextView>(R.id.textLastFertilized).text =
            getString(
                R.string.details_last_fertilized,
                lastFertilizedText
            )

        view.findViewById<TextView>(R.id.textNextFertilizing).text =
            getString(
                R.string.details_next_fertilizing,
                formatDate(
                    calculateNextDate(
                        plant.lastFertilized ?: plant.acquisitionDate,
                        plant.fertilizingInterval
                    )
                )
            )

        view.findViewById<TextView>(R.id.textDetailsNotes).text =
            plant.notes.ifBlank {
                getString(R.string.details_no_notes)
            }
    }

    private fun formatDate(timestamp: Long): String {
        return DateFormat.getDateInstance(DateFormat.MEDIUM)
            .format(Date(timestamp))
    }

    private fun calculateNextDate(timestamp: Long, days: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return calendar.timeInMillis
    }
}
