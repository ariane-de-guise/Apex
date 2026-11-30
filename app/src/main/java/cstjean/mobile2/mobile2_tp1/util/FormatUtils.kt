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
    private val PAYS_MILES = setOf("US", "LR", "MM")
    private const val METRES_PAR_KM = 1000.0
    private const val METRES_PAR_MILE = 1609.344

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
        val enMiles = locale.country in PAYS_MILES
        val valeur = distanceMeters / if (enMiles) METRES_PAR_MILE else METRES_PAR_KM
        val nombre = NumberFormat.getNumberInstance(locale)
            .apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }
            .format(valeur)
        return context.getString(if (enMiles) R.string.txt_distance_mi else R.string.txt_distance_km, nombre)
    }

    /**
     * Formate une durée sous la forme MM:SS ou H:MM:SS.
     *
     * @param dureeSecondes Durée en secondes.
     * @return La durée formatée (ex. : « 42:07 » ou « 1:05:30 »).
     */
    fun formatDuration(dureeSecondes: Long): String = DateUtils.formatElapsedTime(dureeSecondes)

    /**
     * Formate un nombre décimal selon la locale (ex. : « 62,5 » (fr) · « 62.5 » (en)).
     *
     * @param nombre Nombre à formater.
     * @param locale Locale utilisée pour le séparateur décimal.
     * @return Le nombre formaté.
     */
    fun formatNumber(nombre: Double, locale: Locale): String =
        NumberFormat.getNumberInstance(locale).format(nombre)

    /**
     * Formate une date et une heure selon la locale (date moyenne, heure courte).
     *
     * @param dateHeure Date et heure à formater.
     * @param locale Locale utilisée pour le format.
     * @return La date et l'heure formatées.
     */
    fun formatDateTime(dateHeure: LocalDateTime, locale: Locale): String {
        val formateur = DateTimeFormatter
            .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale)
        return dateHeure.format(formateur)
    }

    /**
     * Formate seulement l'heure selon la locale (format court).
     *
     * @param dateHeure Date et heure dont on affiche l'heure.
     * @param locale Locale utilisée pour le format.
     * @return L'heure formatée (ex. : « 18 h 30 » (fr-CA) · « 6:30 PM » (en-US)).
     */
    fun formatTime(dateHeure: LocalDateTime, locale: Locale): String {
        val formateur = DateTimeFormatter
            .ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(locale)
        return dateHeure.format(formateur)
    }
}
