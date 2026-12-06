package com.example.myplants

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantDao
import com.example.myplants.data.PlantRepository
import com.example.myplants.viewmodel.PlantViewModel
import com.example.myplants.viewmodel.PlantViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlantViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var dao: FakePlantDao
    private lateinit var repository: PlantRepository
    private lateinit var viewModel: PlantViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())

        dao = FakePlantDao()
        repository = PlantRepository(dao)
        viewModel = PlantViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialCollectionIsEmpty() {
        assertTrue(
            viewModel.allPlants.value
                .orEmpty()
                .isEmpty(),
        )
    }

    @Test
    fun savePlantAddsNewPlant() =
        runTest {
            val plant =
                Plant(
                    name = "Monstera",
                    species = "Monstera deliciosa",
                    location = "Bedroom",
                )

            viewModel.savePlant(plant)

            val plants = viewModel.allPlants.value.orEmpty()

            assertEquals(1, plants.size)
            assertEquals("Monstera", plants.first().name)
            assertEquals("Bedroom", plants.first().location)
        }

    @Test
    fun getPlantByIdReturnsCorrectPlant() =
        runTest {
            viewModel.savePlant(
                Plant(id = 1, name = "Monstera"),
            )

            viewModel.savePlant(
                Plant(id = 2, name = "Aloe Vera"),
            )

            val result = viewModel.getPlantById(2).value

            assertEquals("Aloe Vera", result?.name)
        }

    @Test
    fun unknownPlantReturnsNull() {
        assertNull(viewModel.getPlantById(999).value)
    }

    @Test
    fun updatePlantPreservesItsId() =
        runTest {
            val plant =
                Plant(
                    id = 1,
                    name = "Monstera",
                    location = "Living room",
                    wateringInterval = 7,
                )

            viewModel.savePlant(plant)

            val updatedPlant =
                plant.copy(
                    location = "Bedroom",
                    wateringInterval = 5,
                )

            viewModel.savePlantChanges(updatedPlant)

            val plants = viewModel.allPlants.value.orEmpty()

            assertEquals(1, plants.size)
            assertEquals(1, plants.first().id)
            assertEquals("Bedroom", plants.first().location)
            assertEquals(5, plants.first().wateringInterval)
        }

    @Test
    fun removePlantDeletesExistingPlant() =
        runTest {
            val plant = Plant(id = 1, name = "Cactus")

            viewModel.savePlant(plant)
            viewModel.removePlant(plant)

            assertTrue(
                viewModel.allPlants.value
                    .orEmpty()
                    .isEmpty(),
            )
        }

    @Test
    fun savePhotoUpdatesCorrectPlant() =
        runTest {
            viewModel.savePlant(
                Plant(id = 1, name = "Monstera"),
            )

            val updated =
                viewModel.savePlantPhoto(
                    1,
                    "monstera.jpg",
                )

            assertEquals(1, updated)
            assertEquals(
                "monstera.jpg",
                viewModel.getPlantById(1).value?.imagePath,
            )
        }

    @Test
    fun photoForMissingPlantReturnsZero() =
        runTest {
            val updated =
                viewModel.savePlantPhoto(
                    999,
                    "missing.jpg",
                )

            assertEquals(0, updated)
        }

    @Test
    fun changingPhotoPreservesOtherInformation() =
        runTest {
            val plant =
                Plant(
                    id = 1,
                    name = "Monstera",
                    location = "Bedroom",
                    wateringInterval = 5,
                    imagePath = "old.jpg",
                )

            viewModel.savePlant(plant)
            viewModel.savePlantPhoto(1, "new.jpg")

            val result = viewModel.getPlantById(1).value

            assertEquals("new.jpg", result?.imagePath)
            assertEquals("Monstera", result?.name)
            assertEquals("Bedroom", result?.location)
            assertEquals(5, result?.wateringInterval)
        }

    @Test
    fun wateringDateIsPreservedAfterEditing() =
        runTest {
            val plant =
                Plant(
                    id = 1,
                    name = "Monstera",
                    lastWatered = 100000L,
                    lastFertilized = 200000L,
                )

            viewModel.savePlant(plant)

            viewModel.savePlantChanges(
                plant.copy(name = "My Monstera"),
            )

            val result = viewModel.getPlantById(1).value

            assertEquals(100000L, result?.lastWatered)
            assertEquals(200000L, result?.lastFertilized)
        }

    @Test
    fun viewModelFactoryCreatesPlantViewModel() {
        val factory = PlantViewModelFactory(repository)

        val result =
            factory.create(
                PlantViewModel::class.java,
            )

        assertNotNull(result)
        assertTrue(
            result.allPlants.value
                .orEmpty()
                .isEmpty(),
        )
    }

    @Test
    fun insertPlantThroughViewModel() =
        runTest {
            viewModel.insertPlant(
                Plant(id = 1, name = "Rose"),
            )

            advanceUntilIdle()

            assertEquals(
                "Rose",
                viewModel.allPlants.value
                    .orEmpty()
                    .first()
                    .name,
            )
        }

    @Test
    fun updatePlantThroughViewModel() =
        runTest {
            val plant = Plant(id = 1, name = "Rose")

            viewModel.savePlant(plant)

            viewModel.updatePlant(
                plant.copy(location = "Garden"),
            )

            advanceUntilIdle()

            assertEquals(
                "Garden",
                viewModel.getPlantById(1).value?.location,
            )
        }

    @Test
    fun deletePlantThroughViewModel() =
        runTest {
            val plant = Plant(id = 1, name = "Rose")

            viewModel.savePlant(plant)
            viewModel.deletePlant(plant)

            advanceUntilIdle()

            assertTrue(
                viewModel.allPlants.value
                    .orEmpty()
                    .isEmpty(),
            )
        }

    private class FakePlantDao : PlantDao {
        private val plants = mutableListOf<Plant>()

        private val allPlants =
            MutableLiveData<List<Plant>>(emptyList())

        override fun getAllPlants(): LiveData<List<Plant>> = allPlants

        override fun getPlantById(id: Int): LiveData<Plant?> =
            MutableLiveData(
                plants.find { it.id == id },
            )

        override suspend fun insertPlant(plant: Plant): Long {
            val id =
                if (plant.id == 0) {
                    (plants.maxOfOrNull { it.id } ?: 0) + 1
                } else {
                    plant.id
                }

            plants.add(plant.copy(id = id))
            publish()

            return id.toLong()
        }

        override suspend fun updatePlant(plant: Plant) {
            val index =
                plants.indexOfFirst {
                    it.id == plant.id
                }

            if (index >= 0) {
                plants[index] = plant
                publish()
            }
        }

        override suspend fun deletePlant(plant: Plant) {
            plants.removeAll {
                it.id == plant.id
            }

            publish()
        }

        override suspend fun updatePlantPhoto(
            plantId: Int,
            imagePath: String,
        ): Int {
            val index =
                plants.indexOfFirst {
                    it.id == plantId
                }

            if (index < 0) {
                return 0
            }

            plants[index] =
                plants[index].copy(
                    imagePath = imagePath,
                )

            publish()

            return 1
        }

        private fun publish() {
            allPlants.value = plants.sortedBy { it.name }
        }
    }
}
