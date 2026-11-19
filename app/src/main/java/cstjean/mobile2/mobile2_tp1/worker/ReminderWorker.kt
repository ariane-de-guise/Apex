package cstjean.mobile2.mobile2_tp1.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cstjean.mobile2.mobile2_tp1.MyApplication
import cstjean.mobile2.mobile2_tp1.notification.NotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

/**
 * Tâche périodique qui affiche un rappel pour chaque séance qui débute dans
 * l'heure qui suit. Le rappel est marqué comme envoyé seulement si la
 * notification a réellement été affichée.
 */
class ReminderWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    /**
     * Recherche les séances à rappeler, affiche leur notification et enregistre
     * dans Room que leur rappel a été envoyé.
     *
     * @return Le résultat de l'exécution de la tâche.
     */
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val repository = (applicationContext as MyApplication).repository
            val notificationHelper = NotificationHelper(applicationContext)
            val now = LocalDateTime.now()
            repository.loadSessionsToRemind(now, now.plusHours(1)).forEach { session ->
                if (notificationHelper.showReminder(session)) {
                    repository.markReminderSent(session.id)
                }
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Échec de la vérification des rappels", e)
            Result.failure()
        }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "ReminderUnique"
        private const val TAG = "ReminderWorker"
    }
}
