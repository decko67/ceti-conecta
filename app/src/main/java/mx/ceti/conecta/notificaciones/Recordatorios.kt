package mx.ceti.conecta.notificaciones

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Alarmas: el usuario puede pedir que se le recuerde un aviso (por ejemplo, un examen o evento).
 * AlarmManager despierta a RecordatorioReceiver a la hora indicada, aunque la app esté cerrada.
 */
object Recordatorios {
    private const val EXTRA_TITULO = "titulo"
    private const val EXTRA_TEXTO = "texto"

    fun programar(context: Context, avisoId: String, titulo: String, texto: String, cuandoMillis: Long) {
        val alarmas = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, RecordatorioReceiver::class.java).apply {
            putExtra(Notificaciones.EXTRA_AVISO_ID, avisoId)
            putExtra(EXTRA_TITULO, titulo)
            putExtra(EXTRA_TEXTO, texto)
        }
        val pendiente = PendingIntent.getBroadcast(
            context, avisoId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val exactaPermitida = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmas.canScheduleExactAlarms()
        if (exactaPermitida) {
            alarmas.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuandoMillis, pendiente)
        } else {
            // Android 12+ sin permiso de alarmas exactas: el sistema puede retrasarla unos minutos
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuandoMillis, pendiente)
        }
    }

    fun cancelar(context: Context, avisoId: String) {
        val pendiente = PendingIntent.getBroadcast(
            context, avisoId.hashCode(), Intent(context, RecordatorioReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        context.getSystemService(AlarmManager::class.java).cancel(pendiente)
    }

    internal fun mostrarDesde(context: Context, intent: Intent) {
        Notificaciones.mostrar(
            context,
            Notificaciones.CANAL_RECORDATORIOS,
            titulo = "Recordatorio: " + intent.getStringExtra(EXTRA_TITULO).orEmpty(),
            texto = intent.getStringExtra(EXTRA_TEXTO).orEmpty(),
            avisoId = intent.getStringExtra(Notificaciones.EXTRA_AVISO_ID)
        )
    }
}

/** Se ejecuta cuando suena la alarma y muestra la notificación del recordatorio. */
class RecordatorioReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Recordatorios.mostrarDesde(context, intent)
    }
}
