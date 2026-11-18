package cstjean.mobile2.mobile2_tp1.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import cstjean.mobile2.mobile2_tp1.R
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.ui.navigation.DEEP_LINK_SESSION
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Centralise la création des canaux et l'affichage des notifications de l'application.
 *
 * @property context Contexte utilisé pour accéder au service de notifications.
 */
class NotificationHelper(private val context: Context) {
    private val notificationManager = context.getSystemService(NotificationManager::class.java)

    /** Crée le canal « Rappels » utilisé pour les rappels de séances. */
    fun createReminderChannel() {
        createChannel(
            CHANNEL_REMINDER_ID,
            context.getString(R.string.notification_channel_reminder_name),
            context.getString(R.string.notification_channel_reminder_description),
            // HIGH : un rappel doit être vu à temps, il s'affiche donc par-dessus l'écran actif.
            NotificationManager.IMPORTANCE_HIGH
        )
    }

    /**
     * Crée un canal de notification à partir des informations fournies.
     *
     * @param channelId Identifiant unique du canal.
     * @param channelName Nom du canal affiché à l'utilisateur.
     * @param channelDescription Description du canal affichée à l'utilisateur.
     * @param importance Niveau d'importance du canal.
     */
    fun createChannel(channelId: String, channelName: String, channelDescription: String, importance: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                NotificationChannel(channelId, channelName, importance).apply {
                    description = channelDescription
                }
            )
        }
    }

    /**
     * Affiche le rappel d'une séance. Toucher la notification ouvre la fiche
     * détaillée de la séance grâce au lien profond.
     *
     * @param session Séance à rappeler.
     * @return Vrai si la notification a été affichée, faux si les notifications sont désactivées.
     */
    fun showReminder(session: Session): Boolean {
        val link = Intent(
            Intent.ACTION_VIEW,
            "$DEEP_LINK_SESSION/${session.id}".toUri()
        )
        // TaskStackBuilder reconstruit la pile de navigation pour que le bouton Retour se comporte normalement
        val openSession = TaskStackBuilder.create(context).run {
            addNextIntentWithParentStack(link)
            getPendingIntent(
                session.id,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val time = session.scheduledAt
            ?.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
            .orEmpty()
        val text = context.getString(
            R.string.notification_reminder_text,
            session.type.display,
            time,
            session.place
        )
        return notify(
            session.id,
            NotificationCompat.Builder(context, CHANNEL_REMINDER_ID)
                .setSmallIcon(R.drawable.ic_reminder_notification)
                .setContentTitle(session.title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(openSession)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
        )
    }

    /**
     * Affiche la notification seulement si l'application a le droit d'en afficher
     * et que son canal n'a pas été désactivé par l'utilisateur.
     *
     * @param id Identifiant de la notification.
     * @param notification Notification à afficher.
     * @return Vrai si la notification a été affichée.
     */
    private fun notify(id: Int, notification: Notification): Boolean {
        if (!notificationManager.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            notificationManager.getNotificationChannel(notification.channelId)?.importance ==
            NotificationManager.IMPORTANCE_NONE
        ) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return false

        notificationManager.notify(id, notification)
        return true
    }

    companion object {
        const val CHANNEL_REMINDER_ID = "reminder_channel"
    }
}
