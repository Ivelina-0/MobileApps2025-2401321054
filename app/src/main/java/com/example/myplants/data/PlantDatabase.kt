
package com.example.myplants.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Plant::class],
    version = 1,
    exportSchema = false,
)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao

    companion object {
        @Volatile
        private var databaseInstance: PlantDatabase? = null

        fun getDatabase(context: Context): PlantDatabase =
            databaseInstance ?: synchronized(this) {
                val instance =
                    Room
                        .databaseBuilder(
                            context.applicationContext,
                            PlantDatabase::class.java,
                            "my_plants_database",
                        ).build()

                databaseInstance = instance
                instance
            }
    }
}
