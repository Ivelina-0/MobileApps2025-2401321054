package com.example.myplants.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.myplants.R
import com.example.myplants.data.CareSchedule
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantDatabase
import com.example.myplants.data.PlantRepository
import com.example.myplants.viewmodel.PlantViewModel
import com.example.myplants.viewmodel.PlantViewModelFactory
import java.text.DateFormat
import java.util.Date

class HomeFragment : Fragment(R.layout.fragment_home) {
    private lateinit var viewModel: PlantViewModel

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

        val textPlantCount =
            view.findViewById<TextView>(R.id.textPlantCount)

        val textCollectionMessage =
            view.findViewById<TextView>(R.id.textCollectionMessage)

        viewModel.allPlants.observe(viewLifecycleOwner) { plants ->

            textPlantCount.text =
                resources.getQuantityString(
                    R.plurals.plant_count,
                    plants.size,
                    plants.size,
                )

            textCollectionMessage.setText(
                if (plants.isEmpty()) {
                    R.string.home_empty_collection
                } else {
                    R.string.home_collection_message
                },
            )

            updateCareSummary(view, plants)
        }

        view
            .findViewById<View>(R.id.buttonViewPlants)
            .setOnClickListener {
                findNavController().navigate(
                    R.id.action_homeFragment_to_plantsFragment,
                )
            }

        view
            .findViewById<View>(R.id.buttonAddPlant)
            .setOnClickListener {
                findNavController().navigate(
                    R.id.action_homeFragment_to_addPlantFragment,
                )
            }
    }

    override fun onResume() {
        super.onResume()

        val currentView = view ?: return

        if (::viewModel.isInitialized) {
            viewModel.allPlants.value?.let { plants ->
                updateCareSummary(currentView, plants)
            }
        }
    }

    private fun updateCareSummary(
        view: View,
        plants: List<Plant>,
    ) {
        val textCareSummary =
            view.findViewById<TextView>(R.id.textCareSummary)

        val summary = CareSchedule.summarize(plants)

        val careMessage =
            if (
                summary.wateringDue == 0 &&
                summary.fertilizingDue == 0
            ) {
                getString(R.string.home_no_care_today)
            } else {
                getString(
                    R.string.home_care_due,
                    summary.wateringDue,
                    summary.fertilizingDue,
                )
            }

        val nextCareMessage =
            summary.nextUpcoming?.let {
                val formattedDate =
                    DateFormat
                        .getDateInstance(DateFormat.MEDIUM)
                        .format(Date(it))

                getString(
                    R.string.home_next_care,
                    formattedDate,
                )
            }

        textCareSummary.text =
            if (nextCareMessage != null) {
                "$careMessage\n$nextCareMessage"
            } else {
                careMessage
            }
    }
}
