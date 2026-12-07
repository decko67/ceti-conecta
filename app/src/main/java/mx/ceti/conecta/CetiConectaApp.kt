package mx.ceti.conecta

import android.app.Application
import mx.ceti.conecta.notificaciones.Notificaciones

/** Clase de aplicación: prepara los canales de notificación al arrancar. */
class CetiConectaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanales(this)
    }
}
