package com.example.myplants

import com.example.myplants.data.CareSchedule
import com.example.myplants.data.Plant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class CareScheduleTest {
    private fun date(
        year: Int,
        month: Int,
        day: Int,
    ): Long =
        Calendar
            .getInstance()
            .apply {
                clear()
                set(year, month - 1, day, 0, 0, 0)
            }.timeInMillis

    @Test
    fun emptyCollectionHasNoCareTasks() {
        val result =
            CareSchedule.summarize(
                emptyList(),
                date(2026, 12, 6),
            )

        assertEquals(0, result.wateringDue)
        assertEquals(0, result.fertilizingDue)
        assertNull(result.nextUpcoming)
    }

    @Test
    fun nextWateringDateIsCalculatedCorrectly() {
        val result =
            CareSchedule.nextDate(
                date(2026, 12, 5),
                5,
            )

        assertEquals(date(2026, 12, 10), result)
    }

    @Test
    fun wateringDueTodayIsCounted() {
        val plant =
            Plant(
                name = "Monstera",
                acquisitionDate = date(2026, 12, 1),
                lastWatered = date(2026, 12, 1),
                wateringInterval = 5,
            )

        val result =
            CareSchedule.summarize(
                listOf(plant),
                date(2026, 12, 6),
            )

        assertEquals(1, result.wateringDue)
        assertEquals(0, result.fertilizingDue)
    }

    @Test
    fun overdueWateringIsCounted() {
        val plant =
            Plant(
                name = "Aloe Vera",
                acquisitionDate = date(2026, 12, 1),
                lastWatered = date(2026, 12, 1),
                wateringInterval = 3,
            )

        val result =
            CareSchedule.summarize(
                listOf(plant),
                date(2026, 12, 6),
            )

        assertEquals(1, result.wateringDue)
    }

    @Test
    fun futureWateringIsNotCountedAsDue() {
        val plant =
            Plant(
                name = "Orchid",
                acquisitionDate = date(2026, 12, 5),
                lastWatered = date(2026, 12, 5),
                wateringInterval = 7,
            )

        val result =
            CareSchedule.summarize(
                listOf(plant),
                date(2026, 12, 6),
            )

        assertEquals(0, result.wateringDue)
        assertEquals(
            date(2026, 12, 12),
            result.nextUpcoming,
        )
    }

    @Test
    fun fertilizingDueTodayIsCounted() {
        val plant =
            Plant(
                name = "Rose",
                acquisitionDate = date(2026, 12, 1),
                lastWatered = date(2026, 12, 5),
                wateringInterval = 7,
                lastFertilized = date(2026, 12, 1),
                fertilizingInterval = 5,
            )

        val result =
            CareSchedule.summarize(
                listOf(plant),
                date(2026, 12, 6),
            )

        assertEquals(1, result.fertilizingDue)
        assertEquals(0, result.wateringDue)
    }

    @Test
    fun firstFertilizingUsesAcquisitionDate() {
        val plant =
            Plant(
                name = "Cactus",
                acquisitionDate = date(2026, 12, 1),
                lastWatered = date(2026, 12, 5),
                wateringInterval = 14,
                lastFertilized = null,
                fertilizingInterval = 5,
            )

        val result =
            CareSchedule.summarize(
                listOf(plant),
                date(2026, 12, 6),
            )

        assertEquals(1, result.fertilizingDue)
    }

    @Test
    fun nextDateWorksAcrossYears() {
        val result =
            CareSchedule.nextDate(
                date(2026, 12, 25),
                10,
            )

        assertEquals(date(2027, 1, 4), result)
    }
}
