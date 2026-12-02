package cstjean.mobile2.mobile2_tp1.util

import android.content.Context
import android.text.format.DateUtils
import androidx.core.os.ConfigurationCompat
import cstjean.mobile2.mobile2_tp1.R
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Formate les dates, les heures, les distances, les durées et les nombres
 * selon la langue et la région de l'appareil. Aucun format n'est « hard-coded ».
 */
object FormatUtils {
    /** Pays qui utilisent le système impérial pour les distances. */
    private val MILES_COUNTRIES = setOf("US", "LR", "MM")
    private const val METERS_PER_KM = 1000.0
    private const val METERS_PER_MILE = 1609.344

    /**
     * Obtient la locale courante d'un contexte (langue de l'application).
     *
     * @param context Contexte dont on lit la configuration.
     * @return La première locale de la configuration, ou la locale par défaut.
     */
    fun locale(context: Context): Locale =
        ConfigurationCompat.getLocales(context.resources.configuration)[0] ?: Locale.getDefault()

    /**
     * Formate une distance en kilomètres, ou en miles pour les régions qui les utilisent.
     *
     * @param context Contexte utilisé pour lire l'unité traduite.
     * @param distanceMeters Distance en mètres.
     * @param locale Locale utilisée pour le séparateur décimal et l'unité.
     * @return La distance formatée (ex. : « 3,50 km » (fr) · « 2.17 mi » (en-US)).
     */
    fun formatDistance(context: Context, distanceMeters: Double, locale: Locale = locale(context)): String {
        // La conversion en miles pour les États-Unis s'effectue par le code
        val useMiles = locale.country in MILES_COUNTRIES
        val value = distanceMeters / if (useMiles) METERS_PER_MILE else METERS_PER_KM
        val number = NumberFormat.getNumberInstance(locale)
            .apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }
            .format(value)
        return context.getString(if (useMiles) R.string.txt_distance_mi else R.string.txt_distance_km, number)
    }

    /**
     * Formate une durée sous la forme MM:SS ou H:MM:SS.
     *
     * @param durationSeconds Durée en secondes.
     * @return La durée formatée (ex. : « 42:07 » ou « 1:05:30 »).
     */
    fun formatDuration(durationSeconds: Long): String = DateUtils.formatElapsedTime(durationSeconds)

    /**
     * Formate un nombre décimal selon la locale (ex. : « 62,5 » (fr) · « 62.5 » (en)).
     *
     * @param number Nombre à formater.
     * @param locale Locale utilisée pour le séparateur décimal.
     * @return Le nombre formaté.
     */
    fun formatNumber(number: Double, locale: Locale): String =
        NumberFormat.getNumberInstance(locale).format(number)

    /**
     * Formate une date et une heure selon la locale (date moyenne, heure courte).
     *
     * @param dateTime Date et heure à formater.
     * @param locale Locale utilisée pour le format.
     * @return La date et l'heure formatées.
     */
    fun formatDateTime(dateTime: LocalDateTime, locale: Locale): String {
        val formatter = DateTimeFormatter
            .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale)
        return dateTime.format(formatter)
    }

    /**
     * Formate seulement l'heure selon la locale (format court).
     *
     * @param dateTime Date et heure dont on affiche l'heure.
     * @param locale Locale utilisée pour le format.
     * @return L'heure formatée (ex. : « 18 h 30 » (fr-CA) · « 6:30 PM » (en-US)).
     */
    fun formatTime(dateTime: LocalDateTime, locale: Locale): String {
        val formatter = DateTimeFormatter
            .ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(locale)
        return dateTime.format(formatter)
    }
}
