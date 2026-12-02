package cstjean.mobile2.mobile2_tp1

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.gms.location.LocationServices
import cstjean.mobile2.mobile2_tp1.auth.SecureStorage
import cstjean.mobile2.mobile2_tp1.database.AppDatabase
import cstjean.mobile2.mobile2_tp1.network.RetrofitInstance
import cstjean.mobile2.mobile2_tp1.notification.NotificationHelper
import cstjean.mobile2.mobile2_tp1.repository.FusedLocationRepository
import cstjean.mobile2.mobile2_tp1.repository.RoomSessionRepository
import cstjean.mobile2.mobile2_tp1.util.LockManager
import cstjean.mobile2.mobile2_tp1.worker.ReminderWorker
import java.util.concurrent.TimeUnit

/**
 * Classe Application lancée au démarrage. Rend disponibles la base de données
 * Room, le service MoveBase, le repository des séances et celui de la localisation
 * pour toute l'application. Au démarrage, elle initialise le stockage sécurisé et le
 * verrouillage, crée le canal des rappels et planifie leur vérification.
 */
class MyApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val moveBaseApiService by lazy { RetrofitInstance.api }
    val repository by lazy { RoomSessionRepository(database, moveBaseApiService, this) }

    val locationRepository: FusedLocationRepository by lazy {
        FusedLocationRepository(LocationServices.getFusedLocationProviderClient(this))
    }

    override fun onCreate() {
        super.onCreate()
        SecureStorage.initialize(this)
        // Lit le paramètre « Verrouiller l'application » conservé localement
        LockManager.initialize()
        NotificationHelper(this).createReminderChannel()
        scheduleReminders()
    }

    /**
     * Planifie la vérification des rappels toutes les heures.
     * KEEP : si la tâche existe déjà, on la conserve (pas de doublon).
     */
    private fun scheduleReminders() {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.HOURS).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            ReminderWorker.UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
