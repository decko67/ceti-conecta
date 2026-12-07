package mx.ceti.conecta.notificaciones

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Notificaciones push con Firebase Cloud Messaging.
 * Todos los usuarios se suscriben al tema "avisos" al iniciar sesión, así que desde la consola de
 * Firebase (Messaging -> Nueva campaña -> Tema "avisos") se puede enviar un aviso a todos los teléfonos.
 * La app usa temas (topics), así que no necesita guardar el token de cada teléfono.
 * Si la app está cerrada, Android muestra la notificación solo; si está abierta, llega aquí.
 */
class CetiMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(mensaje: RemoteMessage) {
        val titulo = mensaje.notification?.title ?: mensaje.data["titulo"] ?: "CETI Conecta"
        val texto = mensaje.notification?.body ?: mensaje.data["texto"] ?: ""
        Notificaciones.mostrar(
            this,
            Notificaciones.CANAL_AVISOS,
            titulo,
            texto,
            avisoId = mensaje.data["avisoId"]
        )
    }

    companion object {
        const val TEMA_AVISOS = "avisos"
    }
}
