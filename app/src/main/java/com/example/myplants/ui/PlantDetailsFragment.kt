package com.example.myplants.ui

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.UUID

class PlantDetailsFragment : Fragment(R.layout.fragment_plant_details) {
    private lateinit var viewModel: PlantViewModel

    private var currentPlant: Plant? = null

    private var pendingPhotoName: String? = null

    private val takePictureLauncher =
        registerForActivityResult(
            ActivityResultContracts.TakePicture(),
        ) { success ->

            val photoName = pendingPhotoName

            pendingPhotoName = null

            if (photoName != null) {

                val file =
                    File(
                        File(requireContext().filesDir, "plant_images"),
                        photoName,
                    )

                if (success && file.exists() && file.length() > 0) {

                    val plantId = requireArguments().getInt("plantId")
                    val oldPhotoName = currentPlant?.imagePath

                    viewLifecycleOwner.lifecycleScope.launch {
                        try {

                            val updated =
                                viewModel.savePlantPhoto(
                                    plantId,
                                    photoName,
                                )

                            if (updated > 0) {

                                if (oldPhotoName != null &&
                                    oldPhotoName != photoName
                                ) {
                                    File(file.parentFile, oldPhotoName).delete()
                                }

                                Toast
                                    .makeText(
                                        requireContext(),
                                        R.string.plant_photo_saved,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                            } else {
                                file.delete()

                                Toast
                                    .makeText(
                                        requireContext(),
                                        R.string.error_plant_photo,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                            }
                        } catch (exception: CancellationException) {
                            throw exception
                        } catch (exception: Exception) {

                            android.util.Log.e(
                                "PlantDetails",
                                "Photo save failed",
                                exception,
                            )

                            Toast
                                .makeText(
                                    requireContext(),
                                    R.string.error_plant_photo,
                                    Toast.LENGTH_SHORT,
                                ).show()
                        }
                    }
                } else {
                    file.delete()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pendingPhotoName =
            savedInstanceState?.getString("pendingPhotoName")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putString("pendingPhotoName", pendingPhotoName)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        view
            .findViewById<View>(R.id.buttonTakePhoto)
            .setOnClickListener {
                openCamera()
            }

        val database = PlantDatabase.getDatabase(requireContext())
        val repository = PlantRepository(database.plantDao())
        val factory = PlantViewModelFactory(repository)

        viewModel =
            ViewModelProvider(
                requireActivity(),
                factory,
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

        view
            .findViewById<View>(R.id.buttonDetailsBack)
            .setOnClickListener {
                findNavController().popBackStack()
            }

        view
            .findViewById<View>(R.id.buttonEditPlant)
            .setOnClickListener {
                currentPlant?.let { plant ->

                    val arguments =
                        Bundle().apply {
                            putInt("plantId", plant.id)
                        }

                    findNavController().navigate(
                        R.id.action_plantDetailsFragment_to_addPlantFragment,
                        arguments,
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
                            plant.name,
                        ),
                    ).setNegativeButton(android.R.string.cancel, null)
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

                                Toast
                                    .makeText(
                                        requireContext(),
                                        R.string.error_plant_delete,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                            }
                        }
                    }.show()
            }
        }

        val buttonWatered =
            view.findViewById<View>(R.id.buttonMarkWatered)

        val buttonFertilized =
            view.findViewById<View>(R.id.buttonMarkFertilized)

        fun recordCare(isWatering: Boolean) {
            val plant = currentPlant ?: return

            val updatedPlant =
                if (isWatering) {
                    plant.copy(
                        lastWatered = System.currentTimeMillis(),
                    )
                } else {
                    plant.copy(
                        lastFertilized = System.currentTimeMillis(),
                    )
                }

            buttonWatered.isEnabled = false
            buttonFertilized.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    viewModel.savePlantChanges(updatedPlant)

                    currentPlant = updatedPlant
                    displayPlant(view, updatedPlant)

                    val message =
                        if (isWatering) {
                            R.string.details_watered_success
                        } else {
                            R.string.details_fertilized_success
                        }

                    Toast
                        .makeText(
                            requireContext(),
                            message,
                            Toast.LENGTH_SHORT,
                        ).show()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    android.util.Log.e(
                        "PlantDetails",
                        "Care update failed",
                        exception,
                    )

                    Toast
                        .makeText(
                            requireContext(),
                            R.string.error_plant_care,
                            Toast.LENGTH_SHORT,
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

    private fun displayPlant(
        view: View,
        plant: Plant,
    ) {
        showPlantPhoto(view, plant)

        val notSpecified = getString(R.string.details_not_specified)

        view.findViewById<TextView>(R.id.textDetailsName).text =
            plant.name

        view.findViewById<TextView>(R.id.textDetailsSpecies).text =
            plant.species.ifBlank { notSpecified }

        view.findViewById<TextView>(R.id.textDetailsLocation).text =
            getString(
                R.string.details_location_format,
                plant.location.ifBlank { notSpecified },
            )

        view.findViewById<TextView>(R.id.textDetailsSunlight).text =
            getString(
                R.string.details_sunlight_format,
                plant.sunlight.ifBlank { notSpecified },
            )

        view.findViewById<TextView>(R.id.textDetailsCondition).text =
            getString(
                R.string.details_condition_format,
                plant.condition,
            )

        view.findViewById<TextView>(R.id.textDetailsAcquired).text =
            getString(
                R.string.details_acquired_format,
                formatDate(plant.acquisitionDate),
            )

        view.findViewById<TextView>(R.id.textDetailsWatering).text =
            resources.getQuantityString(
                R.plurals.plant_watering_interval,
                plant.wateringInterval,
                plant.wateringInterval,
            )

        view.findViewById<TextView>(R.id.textLastWatered).text =
            getString(
                R.string.details_last_watered,
                formatDate(plant.lastWatered),
            )

        view.findViewById<TextView>(R.id.textNextWatering).text =
            getString(
                R.string.details_next_watering,
                formatDate(
                    calculateNextDate(
                        plant.lastWatered,
                        plant.wateringInterval,
                    ),
                ),
            )

        view.findViewById<TextView>(R.id.textDetailsFertilizing).text =
            resources.getQuantityString(
                R.plurals.plant_fertilizing_interval,
                plant.fertilizingInterval,
                plant.fertilizingInterval,
            )

        val lastFertilizedText =
            plant.lastFertilized?.let {
                formatDate(it)
            } ?: getString(R.string.details_not_recorded)

        view.findViewById<TextView>(R.id.textLastFertilized).text =
            getString(
                R.string.details_last_fertilized,
                lastFertilizedText,
            )

        view.findViewById<TextView>(R.id.textNextFertilizing).text =
            getString(
                R.string.details_next_fertilizing,
                formatDate(
                    calculateNextDate(
                        plant.lastFertilized ?: plant.acquisitionDate,
                        plant.fertilizingInterval,
                    ),
                ),
            )

        view.findViewById<TextView>(R.id.textDetailsNotes).text =
            plant.notes.ifBlank {
                getString(R.string.details_no_notes)
            }
    }

    private fun formatDate(timestamp: Long): String =
        DateFormat
            .getDateInstance(DateFormat.MEDIUM)
            .format(Date(timestamp))

    private fun calculateNextDate(
        timestamp: Long,
        days: Int,
    ): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return calendar.timeInMillis
    }

    private fun openCamera() {
        if (currentPlant == null) return

        try {
            val directory =
                File(
                    requireContext().filesDir,
                    "plant_images",
                )

            if (!directory.exists()) {
                directory.mkdirs()
            }

            val photoName = "plant_${UUID.randomUUID()}.jpg"

            val photoFile = File(directory, photoName)

            photoFile.createNewFile()

            pendingPhotoName = photoName

            val photoUri =
                FileProvider.getUriForFile(
                    requireContext(),
                    "${requireContext().packageName}.fileprovider",
                    photoFile,
                )

            takePictureLauncher.launch(photoUri)
        } catch (exception: Exception) {
            pendingPhotoName?.let { name ->
                File(
                    File(requireContext().filesDir, "plant_images"),
                    name,
                ).delete()
            }

            pendingPhotoName = null

            android.util.Log.e(
                "PlantDetails",
                "Camera failed",
                exception,
            )

            Toast
                .makeText(
                    requireContext(),
                    R.string.error_camera_unavailable,
                    Toast.LENGTH_SHORT,
                ).show()
        }
    }

    private fun showPlantPhoto(
        view: View,
        plant: Plant,
    ) {
        val imageView =
            view.findViewById<ImageView>(R.id.imagePlantPhoto)

        val buttonPhoto =
            view.findViewById<MaterialButton>(R.id.buttonTakePhoto)

        val photoName = plant.imagePath

        if (!photoName.isNullOrBlank()) {
            val photoFile =
                File(
                    File(requireContext().filesDir, "plant_images"),
                    photoName,
                )

            if (photoFile.exists()) {
                val options =
                    BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }

                BitmapFactory.decodeFile(
                    photoFile.absolutePath,
                    options,
                )

                var sampleSize = 1

                while (
                    options.outWidth / sampleSize > 1600 ||
                    options.outHeight / sampleSize > 1600
                ) {
                    sampleSize *= 2
                }

                options.inSampleSize = sampleSize
                options.inJustDecodeBounds = false

                val bitmap =
                    BitmapFactory.decodeFile(
                        photoFile.absolutePath,
                        options,
                    )

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                    imageView.visibility = View.VISIBLE
                    buttonPhoto.setText(R.string.plant_change_photo)
                    return
                }
            }
        }

        imageView.setImageDrawable(null)
        imageView.visibility = View.GONE
        buttonPhoto.setText(R.string.plant_take_photo)
    }
}
