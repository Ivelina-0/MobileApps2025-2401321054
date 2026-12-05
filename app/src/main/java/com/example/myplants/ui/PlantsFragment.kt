package com.example.myplants.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myplants.R

class PlantsFragment : Fragment(R.layout.fragment_plants) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.buttonAddNewPlant)
            .setOnClickListener {
                findNavController().navigate(
                    R.id.action_plantsFragment_to_addPlantFragment
                )
            }
    }
}
