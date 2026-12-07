package mx.ceti.conecta.notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import mx.ceti.conecta.MainActivity
import mx.ceti.conecta.R

/**
 * Notificaciones de la aplicación. Hay tres canales:
 *  - avisos: cuando se publica un aviso nuevo (con sonido propio, recurso multimedia de audio)
 *  - reportes: cuando alguien reporta un objeto perdido o encontrado
 *  - recordatorios: alarmas que el usuario programa desde el detalle de un aviso
 */
object Notificaciones {
    const val CANAL_AVISOS = "avisos"
    const val CANAL_REPORTES = "reportes"
    const val CANAL_RECORDATORIOS = "recordatorios"

    /** Datos extra que lleva la notificación para abrir directamente el detalle. */
    const val EXTRA_AVISO_ID = "avisoId"
    const val EXTRA_REPORTE_ID = "reporteId"

    fun crearCanales(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val sonido = Uri.parse(
            "${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.notificacion}"
        )
        val atributosAudio = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val avisos = NotificationChannel(
            CANAL_AVISOS, context.getString(R.string.canal_avisos), NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.canal_avisos_desc)
            setSound(sonido, atributosAudio)
        }
        val reportes = NotificationChannel(
            CANAL_REPORTES, context.getString(R.string.canal_reportes), NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.canal_reportes_desc) }
        val recordatorios = NotificationChannel(
            CANAL_RECORDATORIOS, context.getString(R.string.canal_recordatorios), NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.canal_recordatorios_desc)
            setSound(sonido, atributosAudio)
        }
        manager.createNotificationChannels(listOf(avisos, reportes, recordatorios))
    }

    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** Muestra una notificación; al tocarla abre la app en el aviso o reporte indicado. */
    fun mostrar(
        context: Context,
        canal: String,
        titulo: String,
        texto: String,
        avisoId: String? = null,
        reporteId: String? = null
    ) {
        if (!tienePermiso(context)) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            avisoId?.let { putExtra(EXTRA_AVISO_ID, it) }
            reporteId?.let { putExtra(EXTRA_REPORTE_ID, it) }
        }
        val idNotificacion = (avisoId ?: reporteId ?: titulo).hashCode() + canal.hashCode()
        val pendiente = PendingIntent.getActivity(
            context, idNotificacion, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notificacion = NotificationCompat.Builder(context, canal)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(ContextCompat.getColor(context, R.color.azul_institucional))
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendiente)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(idNotificacion, notificacion)
        } catch (_: SecurityException) {
            // El usuario retiró el permiso de notificaciones
        }
    }
}
