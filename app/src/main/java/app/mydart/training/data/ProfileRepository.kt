package app.mydart.training.data

import kotlinx.coroutines.flow.Flow

/**
 * Zugriff auf das Hauptprofil. Als Schnittstelle, damit ViewModels ohne Datenbank testbar sind.
 */
interface ProfileRepository {
    /** Null bedeutet: noch kein Profil angelegt, die Ersteinrichtung steht aus. */
    val profile: Flow<Profile?>

    suspend fun save(profile: Profile)
}

class RoomProfileRepository(private val dao: ProfileDao) : ProfileRepository {
    override val profile: Flow<Profile?> = dao.observe()

    override suspend fun save(profile: Profile) = dao.save(profile)
}
