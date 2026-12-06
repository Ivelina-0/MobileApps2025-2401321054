package com.example.myplants.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.myplants.R
import com.example.myplants.data.Plant

class PlantAdapter(
    private val onPlantClick: (Plant) -> Unit,
) : ListAdapter<Plant, PlantAdapter.PlantViewHolder>(PlantDiffCallback()) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): PlantViewHolder {
        val view =
            LayoutInflater
                .from(parent.context)
                .inflate(R.layout.item_plant, parent, false)

        return PlantViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: PlantViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    inner class PlantViewHolder(
        itemView: View,
    ) : RecyclerView.ViewHolder(itemView) {
        private val textName =
            itemView.findViewById<TextView>(R.id.textPlantName)

        private val textSpecies =
            itemView.findViewById<TextView>(R.id.textPlantSpecies)

        private val textLocation =
            itemView.findViewById<TextView>(R.id.textPlantLocation)

        private val textWatering =
            itemView.findViewById<TextView>(R.id.textPlantWatering)

        private val textFertilizing =
            itemView.findViewById<TextView>(R.id.textPlantFertilizing)

        fun bind(plant: Plant) {
            val context = itemView.context
            val resources = context.resources

            textName.text = plant.name

            textSpecies.text =
                plant.species.ifBlank {
                    context.getString(R.string.plant_unknown_species)
                }

            textLocation.text =
                plant.location.ifBlank {
                    context.getString(R.string.plant_unknown_location)
                }

            textWatering.text =
                resources.getQuantityString(
                    R.plurals.plant_watering_interval,
                    plant.wateringInterval,
                    plant.wateringInterval,
                )

            textFertilizing.text =
                resources.getQuantityString(
                    R.plurals.plant_fertilizing_interval,
                    plant.fertilizingInterval,
                    plant.fertilizingInterval,
                )

            itemView.setOnClickListener {
                onPlantClick(plant)
            }
        }
    }

    class PlantDiffCallback : DiffUtil.ItemCallback<Plant>() {
        override fun areItemsTheSame(
            oldItem: Plant,
            newItem: Plant,
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: Plant,
            newItem: Plant,
        ): Boolean = oldItem == newItem
    }
}
