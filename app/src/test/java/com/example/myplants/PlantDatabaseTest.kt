package com.example.myplants

import androidx.room.Room
import com.example.myplants.data.Plant
import com.example.myplants.data.PlantDao
import com.example.myplants.data.PlantDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlantDatabaseTest {
    private lateinit var database: PlantDatabase
    private lateinit var dao: PlantDao

    @Before
    fun setup() {
        database =
            Room
                .inMemoryDatabaseBuilder(
                    RuntimeEnvironment.getApplication(),
                    PlantDatabase::class.java,
                ).allowMainThreadQueries()
                .build()

        dao = database.plantDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertPlantIntoDatabase() =
        runBlocking {
            val id =
                dao.insertPlant(
                    Plant(
                        name = "Monstera",
                        location = "Bedroom",
                    ),
                )

            assertTrue(id > 0)

            database.openHelper.readableDatabase
                .query(
                    "SELECT name, location FROM plants WHERE id = ?",
                    arrayOf<Any>(id),
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("Monstera", cursor.getString(0))
                    assertEquals("Bedroom", cursor.getString(1))
                }
        }

    @Test
    fun updateExistingPlant() =
        runBlocking {
            val plant =
                Plant(
                    name = "Rose",
                    location = "Garden",
                )

            val id = dao.insertPlant(plant).toInt()

            dao.updatePlant(
                plant.copy(
                    id = id,
                    location = "Balcony",
                    wateringInterval = 5,
                ),
            )

            database.openHelper.readableDatabase
                .query(
                    "SELECT location, wateringInterval FROM plants WHERE id = ?",
                    arrayOf<Any>(id),
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("Balcony", cursor.getString(0))
                    assertEquals(5, cursor.getInt(1))
                }
        }

    @Test
    fun deletePlantFromDatabase() =
        runBlocking {
            val plant = Plant(name = "Cactus")

            val id = dao.insertPlant(plant).toInt()

            dao.deletePlant(plant.copy(id = id))

            database.openHelper.readableDatabase
                .query(
                    "SELECT COUNT(*) FROM plants",
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
        }

    @Test
    fun updatePlantPhotoInDatabase() =
        runBlocking {
            val id =
                dao
                    .insertPlant(
                        Plant(name = "Orchid"),
                    ).toInt()

            val updated =
                dao.updatePlantPhoto(
                    id,
                    "orchid.jpg",
                )

            assertEquals(1, updated)

            database.openHelper.readableDatabase
                .query(
                    "SELECT imagePath FROM plants WHERE id = ?",
                    arrayOf<Any>(id),
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("orchid.jpg", cursor.getString(0))
                }
        }

    @Test
    fun updatePhotoForMissingPlant() =
        runBlocking {
            val updated =
                dao.updatePlantPhoto(
                    999,
                    "missing.jpg",
                )

            assertEquals(0, updated)
        }
}
