package app.mydart.training

import android.app.Application
import app.mydart.training.data.AppDatabase
import app.mydart.training.data.ProfileRepository
import app.mydart.training.data.RoomProfileRepository
import app.mydart.training.data.RoomTrainingRepository
import app.mydart.training.data.TrainingRepository

/**
 * Hält die Datenbank für die gesamte Laufzeit der App.
 * Bewusst ohne Injektions-Bibliothek: Bei dieser Größe genügen zwei Zeilen von Hand.
 */
class MyDartApplication : Application() {
    private val database by lazy { AppDatabase.create(this) }

    val profileRepository: ProfileRepository by lazy { RoomProfileRepository(database.profileDao()) }

    val trainingRepository: TrainingRepository by lazy { RoomTrainingRepository(database.trainingDao()) }
}
