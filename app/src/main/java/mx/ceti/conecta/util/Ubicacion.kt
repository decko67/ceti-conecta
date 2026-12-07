package mx.ceti.conecta.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

/**
 * Localización: obtiene las coordenadas GPS donde se perdió o encontró un objeto
 * y permite abrirlas en la aplicación de mapas del teléfono.
 */
object Ubicacion {

    val permisos = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    fun tienePermiso(context: Context) = permisos.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    /** Devuelve (latitud, longitud) o null si no se pudo obtener. */
    @SuppressLint("MissingPermission") // el permiso se revisa al inicio de la función
    suspend fun obtenerActual(context: Context): Pair<Double, Double>? {
        if (!tienePermiso(context)) return null
        val cliente = LocationServices.getFusedLocationProviderClient(context)
        return try {
            val ubicacion = cliente.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).await() ?: cliente.lastLocation.await()
            ubicacion?.let { it.latitude to it.longitude }
        } catch (_: Exception) {
            null
        }
    }

    /** Abre Google Maps (o la app de mapas instalada) con un marcador en las coordenadas. */
    fun abrirEnMapa(context: Context, latitud: Double, longitud: Double, etiqueta: String) {
        val uri = Uri.parse("geo:$latitud,$longitud?q=$latitud,$longitud(${Uri.encode(etiqueta)})")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            // Sin app de mapas: abrir en el navegador
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=$latitud,$longitud"))
            )
        }
    }

    fun formatear(latitud: Double, longitud: Double) = "%.5f, %.5f".format(latitud, longitud)
}
