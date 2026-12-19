package app.mydart.training.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    /** Liefert null, solange die Ersteinrichtung noch nicht abgeschlossen ist. */
    @Query("SELECT * FROM profile WHERE id = ${Profile.SINGLE_PROFILE_ID}")
    fun observe(): Flow<Profile?>

    @Upsert
    suspend fun save(profile: Profile)
}
