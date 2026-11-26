package cstjean.mobile2.mobile2_tp1.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlin.math.sqrt

/**
 * Émet les valeurs brutes d'un capteur. L'écouteur est inscrit au début de la
 * collecte et désinscrit automatiquement quand la collecte est annulée.
 *
 * @param capteur Capteur à écouter.
 * @param delai Fréquence d'échantillonnage (constante `SENSOR_DELAY_*`).
 * @return Un [Flow] émettant une copie des valeurs à chaque changement.
 */
fun SensorManager.valeurs(
    capteur: Sensor,
    delai: Int = SensorManager.SENSOR_DELAY_GAME
): Flow<FloatArray> = callbackFlow {
    val ecouteur = object : SensorEventListener {
        override fun onSensorChanged(evenement: SensorEvent) {
            trySend(evenement.values.clone())
        }

        override fun onAccuracyChanged(capteur: Sensor, precision: Int) {}
    }
    registerListener(ecouteur, capteur, delai)
    awaitClose { unregisterListener(ecouteur) }
}

/**
 * Émet un événement chaque fois que l'appareil est secoué. Si l'appareil n'a
 * pas d'accéléromètre, le flux se termine aussitôt, sans erreur.
 *
 * @param delai Fréquence d'échantillonnage (constante `SENSOR_DELAY_*`).
 * @param seuilG Force minimale (en multiples de la gravité) pour compter une secousse.
 * @param delaiMs Délai minimal entre deux secousses, pour éviter les répétitions.
 * @return Un [Flow] émettant une valeur à chaque secousse détectée.
 */
fun SensorManager.secousses(
    delai: Int = SensorManager.SENSOR_DELAY_GAME,
    seuilG: Float = 2.5f,
    delaiMs: Long = 1000L
): Flow<Unit> = flow {
    val accelerometre = getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return@flow
    var derniere = 0L

    valeurs(accelerometre, delai).collect { v ->
        val force = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]) / SensorManager.GRAVITY_EARTH
        val maintenant = SystemClock.elapsedRealtime()
        if (force > seuilG && maintenant - derniere > delaiMs) {
            derniere = maintenant
            emit(Unit)
        }
    }
}