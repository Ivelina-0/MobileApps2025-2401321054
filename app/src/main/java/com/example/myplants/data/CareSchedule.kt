package com.example.myplants.data

import java.util.Calendar

object CareSchedule {
    data class Summary(
        val wateringDue: Int,
        val fertilizingDue: Int,
        val nextUpcoming: Long?,
    )

    fun nextDate(
        timestamp: Long,
        days: Int,
    ): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return calendar.timeInMillis
    }

    private fun startOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp

        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        return calendar.timeInMillis
    }

    fun summarize(
        plants: List<Plant>,
        now: Long = System.currentTimeMillis(),
    ): Summary {
        val today = startOfDay(now)

        var wateringDue = 0
        var fertilizingDue = 0

        val upcomingDates = mutableListOf<Long>()

        for (plant in plants) {
            val wateringDate =
                startOfDay(
                    nextDate(
                        plant.lastWatered,
                        plant.wateringInterval,
                    ),
                )

            val fertilizingDate =
                startOfDay(
                    nextDate(
                        plant.lastFertilized ?: plant.acquisitionDate,
                        plant.fertilizingInterval,
                    ),
                )

            if (wateringDate <= today) {
                wateringDue++
            } else {
                upcomingDates.add(wateringDate)
            }

            if (fertilizingDate <= today) {
                fertilizingDue++
            } else {
                upcomingDates.add(fertilizingDate)
            }
        }

        return Summary(
            wateringDue = wateringDue,
            fertilizingDue = fertilizingDue,
            nextUpcoming = upcomingDates.minOrNull(),
        )
    }
}
