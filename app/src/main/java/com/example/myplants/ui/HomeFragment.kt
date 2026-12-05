package com.example.myplants.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.myplants.R
import com.example.myplants.data.PlantDatabase
import com.example.myplants.data.PlantRepository
import com.example.myplants.viewmodel.PlantViewModel
import com.example.myplants.viewmodel.PlantViewModelFactory

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var viewModel: PlantViewModel

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val database = PlantDatabase.getDatabase(
            requireContext()
        )

        val repository = PlantRepository(database.plantDao())
        val factory = PlantViewModelFactory(repository)

        viewModel = ViewModelProvider(
            requireActivity(),
            factory
        )[PlantViewModel::class.java]

        val textPlantCount =
            view.findViewById<TextView>(R.id.textPlantCount)

        val textCollectionMessage =
            view.findViewById<TextView>(R.id.textCollectionMessage)

        viewModel.allPlants.observe(viewLifecycleOwner) { plants ->

            textPlantCount.text = resources.getQuantityString(
                R.plurals.plant_count,
                plants.size,
                plants.size
            )

            textCollectionMessage.setText(
                if (plants.isEmpty()) {
                    R.string.home_empty_collection
                } else {
                    R.string.home_collection_message
                }
            )
        }

        view.findViewById<View>(R.id.buttonViewPlants)
            .setOnClickListener {
                findNavController().navigate(
                    R.id.action_homeFragment_to_plantsFragment
                )
            }
        view.findViewById<View>(R.id.buttonAddPlant).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addPlantFragment)
        }
    }
}
