package cstjean.mobile2.mobile2_tp1.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import cstjean.mobile2.mobile2_tp1.MyApplication
import cstjean.mobile2.mobile2_tp1.notification.NotificationHelper
import cstjean.mobile2.mobile2_tp1.repository.FusedLocationRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest

/**
 * Service au premier plan qui effectue le suivi GPS d'une séance : il cumule la
 * distance et la durée, et les affiche dans une notification persistante.
 * L'action [ACTION_STOP] arrête le suivi et enregistre son résultat.
 */
class TrackingService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private var timerJob: Job? = null
    private var locationJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopTrackingAndSelf()
            return START_NOT_STICKY
        }

        val sessionId = intent?.getIntExtra(EXTRA_SESSION_ID, -1) ?: -1
        if (sessionId == -1) {
            // Le suivi n'est démarré que par une action de l'utilisateur : sans séance, on s'arrête
            stopSelf()
            return START_NOT_STICKY
        }
        FusedLocationRepository.startTracking(sessionId)
        startForegroundServiceNotification()
        startLocationUpdates()
        startTimer()

        return START_NOT_STICKY
    }

    /** Démarre le service au premier plan avec la notification persistante du suivi. */
    private fun startForegroundServiceNotification() {
        val notificationHelper = NotificationHelper(this)
        val notification = notificationHelper.createTrackingNotification(0, 0.0)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    /** Collecte les nouvelles positions GPS et actualise l'état et la notification du suivi. */
    private fun startLocationUpdates() {
        val locationRepository = (application as MyApplication).locationRepository
        locationJob?.cancel()
        locationJob = serviceScope.launch {
            locationRepository.positions().collectLatest { location ->
                FusedLocationRepository.onLocationReceived(location)
                updateNotification()
            }
        }
    }

    /**
     * Actualise chaque seconde la durée du suivi et sa notification. La durée est
     * calculée à partir de l'horloge [SystemClock.elapsedRealtime] (qui continue
     * pendant la veille) plutôt qu'en comptant les itérations, qui peuvent dériver.
     */
    private fun startTimer() {
        timerJob?.cancel()
        val startTime = SystemClock.elapsedRealtime()
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                val seconds = (SystemClock.elapsedRealtime() - startTime) / 1000L
                FusedLocationRepository.updateTick(seconds)
                updateNotification()
            }
        }
    }

    /** Actualise la notification à partir de l'état courant du suivi. */
    private fun updateNotification() {
        val state = FusedLocationRepository.state.value
        val notificationHelper = NotificationHelper(this)
        notificationHelper.updateTrackingNotification(
            NOTIFICATION_ID,
            state.elapsedSeconds,
            state.distanceMeters
        )
    }

    /**
     * Arrête les mises à jour de position et le chronomètre, enregistre la durée et
     * la distance dans Room, puis arrête le service au premier plan. Le résultat est
     * enregistré ici pour que l'arrêt fonctionne autant depuis la fiche que depuis
     * le bouton « Arrêter » de la notification.
     */
    private fun stopTrackingAndSelf() {
        locationJob?.cancel()
        timerJob?.cancel()
        val result = FusedLocationRepository.stopTracking()
        val sessionId = result.sessionId
        serviceScope.launch {
            if (result.isTracking && sessionId != null) {
                (application as MyApplication).repository.updateTrackingResult(
                    sessionId,
                    result.distanceMeters,
                    result.elapsedSeconds
                )
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "cstjean.mobile2.mobile2_tp1.ACTION_STOP_TRACKING"
        const val EXTRA_SESSION_ID = "EXTRA_SESSION_ID"
        const val NOTIFICATION_ID = 2001
    }
}