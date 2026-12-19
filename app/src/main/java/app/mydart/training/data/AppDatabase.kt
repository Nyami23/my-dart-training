package app.mydart.training.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Die lokale Datenbank. Version 1 enthält nur das Profil.
 *
 * Schemaänderungen immer mit einer Migration lösen, nie mit Neuaufbau: Daten müssen Updates
 * überleben (docs/TECHNICAL_SPECIFICATION.md). Das Schema wird nach app/schemas exportiert.
 */
@Database(entities = [Profile::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao

    companion object {
        private const val FILE_NAME = "mydart.db"

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, FILE_NAME).build()
    }
}
