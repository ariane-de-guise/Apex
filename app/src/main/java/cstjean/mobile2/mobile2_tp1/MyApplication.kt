package cstjean.mobile2.mobile2_tp1

import android.app.Application
import cstjean.mobile2.mobile2_tp1.database.AppDatabase
import cstjean.mobile2.mobile2_tp1.network.RetrofitInstance
import cstjean.mobile2.mobile2_tp1.repository.RoomSessionRepository

/**
 * Classe Application lancée au démarrage. Rend disponibles la base de données
 * Room, le service MoveBase et le repository pour toute l'application.
 */
class MyApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val moveBaseApiService by lazy { RetrofitInstance.api }
    val repository by lazy { RoomSessionRepository(database, moveBaseApiService) }
}
