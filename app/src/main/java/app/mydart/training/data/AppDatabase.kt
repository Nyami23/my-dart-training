package app.mydart.training.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Die lokale Datenbank.
 *
 * Version 1: nur das Profil. Version 2 (ab 0.4.0): Trainingseinheiten, Aufnahmen, einzelne Darts
 * und Favoriten.
 *
 * Schemaänderungen immer mit einer Migration lösen, nie mit Neuaufbau: Daten müssen Updates
 * überleben (docs/TECHNICAL_SPECIFICATION.md). Das Schema wird nach app/schemas exportiert.
 */
@Database(
    entities = [Profile::class, TrainingSession::class, TrainingVisit::class, VisitDart::class, GameFavorite::class],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao

    abstract fun trainingDao(): TrainingDao

    companion object {
        private const val FILE_NAME = "mydart.db"

        /**
         * Legt die Tabellen für das Training an. Das Profil bleibt unberührt, deshalb genügt
         * reines Anlegen ohne Datenumbau.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `training_session` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `gameId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `startedAt` INTEGER NOT NULL,
                        `finishedAt` INTEGER,
                        `playedMillis` INTEGER NOT NULL,
                        `result_value` INTEGER,
                        `result_unit` TEXT,
                        `darts_thrown` INTEGER NOT NULL,
                        `set_target` INTEGER,
                        `set_plannedDarts` INTEGER,
                        `set_plannedVisits` INTEGER,
                        `set_startRest` INTEGER,
                        `set_finishRule` TEXT,
                        `set_timeLimitSeconds` INTEGER,
                        `set_extras` TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `training_visit` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `session_id` INTEGER NOT NULL,
                        `position` INTEGER NOT NULL,
                        `targets` TEXT NOT NULL,
                        `input_kind` TEXT NOT NULL,
                        `darts_thrown` INTEGER NOT NULL,
                        `darts_counted` INTEGER NOT NULL,
                        `visit_value` INTEGER NOT NULL,
                        `rest_before` INTEGER,
                        `rest_after` INTEGER,
                        `bust` INTEGER NOT NULL,
                        `double_attempts` INTEGER NOT NULL,
                        FOREIGN KEY(`session_id`) REFERENCES `training_session`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_training_visit_session_id` ON `training_visit` (`session_id`)",
                )
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `visit_dart` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `visit_id` INTEGER NOT NULL,
                        `position` INTEGER NOT NULL,
                        `target_segment` INTEGER,
                        `target_multiplier` INTEGER,
                        `category` TEXT NOT NULL,
                        `hit_segment` INTEGER,
                        `hit_multiplier` INTEGER,
                        FOREIGN KEY(`visit_id`) REFERENCES `training_visit`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                connection.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_visit_dart_visit_id` ON `visit_dart` (`visit_id`)",
                )
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `game_favorite` (
                        `gameId` TEXT NOT NULL,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`gameId`)
                    )
                    """.trimIndent(),
                )
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, FILE_NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
