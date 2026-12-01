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
 * @param sensor Capteur à écouter.
 * @param samplingPeriod Fréquence d'échantillonnage (constante `SENSOR_DELAY_*`).
 * @return Un [Flow] émettant une copie des valeurs à chaque changement.
 */
fun SensorManager.sensorValues(
    sensor: Sensor,
    samplingPeriod: Int = SensorManager.SENSOR_DELAY_GAME
): Flow<FloatArray> = callbackFlow {
    val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            trySend(event.values.clone())
        }

        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
    }
    registerListener(listener, sensor, samplingPeriod)
    awaitClose { unregisterListener(listener) }
}

/**
 * Émet un événement chaque fois que l'appareil est secoué. Si l'appareil n'a
 * pas d'accéléromètre, le flux se termine aussitôt, sans erreur.
 *
 * @param samplingPeriod Fréquence d'échantillonnage (constante `SENSOR_DELAY_*`).
 * @param thresholdG Force minimale (en multiples de la gravité) pour compter une secousse.
 * @param minIntervalMs Délai minimal entre deux secousses, pour éviter les répétitions.
 * @return Un [Flow] émettant une valeur à chaque secousse détectée.
 */
fun SensorManager.shakes(
    samplingPeriod: Int = SensorManager.SENSOR_DELAY_GAME,
    thresholdG: Float = 2.5f,
    minIntervalMs: Long = 1000L
): Flow<Unit> = flow {
    // Seuil de 2,5 g : au repos, l'accéléromètre mesure environ 1 g (la gravité) et les
    // gestes ordinaires (marcher, poser le téléphone) restent sous 2 g. Il faut donc un
    // mouvement vif et volontaire pour le dépasser, sans exiger une secousse violente.
    // Le délai minimal (1 s) évite de compter plusieurs fois les pics d'une même secousse.
    val accelerometer = getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return@flow
    var lastShakeTime = 0L

    sensorValues(accelerometer, samplingPeriod).collect { v ->
        val force = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]) / SensorManager.GRAVITY_EARTH
        val now = SystemClock.elapsedRealtime()
        if (force > thresholdG && now - lastShakeTime > minIntervalMs) {
            lastShakeTime = now
            emit(Unit)
        }
    }
}