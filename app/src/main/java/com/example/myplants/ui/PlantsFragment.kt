package com.example.myplants.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myplants.R
import com.example.myplants.data.PlantDatabase
import com.example.myplants.data.PlantRepository
import com.example.myplants.viewmodel.PlantViewModel
import com.example.myplants.viewmodel.PlantViewModelFactory

class PlantsFragment : Fragment(R.layout.fragment_plants) {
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

        val recyclerPlants =
            view.findViewById<RecyclerView>(R.id.recyclerPlants)

        val textEmptyPlants =
            view.findViewById<View>(R.id.textEmptyPlants)

        val adapter =
            PlantAdapter { plant ->

                val arguments =
                    Bundle().apply {
                        putInt("plantId", plant.id)
                    }

                findNavController().navigate(
                    R.id.action_plantsFragment_to_plantDetailsFragment,
                    arguments,
                )
            }

        recyclerPlants.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerPlants.adapter = adapter

        viewModel.allPlants.observe(viewLifecycleOwner) { plants ->

            adapter.submitList(plants)

            recyclerPlants.visibility =
                if (plants.isEmpty()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }

            textEmptyPlants.visibility =
                if (plants.isEmpty()) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }

        view
            .findViewById<View>(R.id.buttonPlantsBack)
            .setOnClickListener {
                findNavController().popBackStack()
            }

        view
            .findViewById<View>(R.id.buttonAddNewPlant)
            .setOnClickListener {
                findNavController().navigate(
                    R.id.action_plantsFragment_to_addPlantFragment,
                )
            }
    }

    override fun onDestroyView() {
        view
            ?.findViewById<RecyclerView>(R.id.recyclerPlants)
            ?.adapter = null

        super.onDestroyView()
    }
}
