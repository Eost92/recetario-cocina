package com.eost92.recetario.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.eost92.recetario.data.model.Receta

/**
 * Base de datos Room. Singleton para toda la app.
 */
@Database(
    entities = [Receta::class],
    version = 1,
    exportSchema = false
)
abstract class RecetaDatabase : RoomDatabase() {

    abstract fun recetaDao(): RecetaDao

    companion object {
        @Volatile
        private var INSTANCE: RecetaDatabase? = null

        fun getDatabase(context: Context): RecetaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RecetaDatabase::class.java,
                    "recetario_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}