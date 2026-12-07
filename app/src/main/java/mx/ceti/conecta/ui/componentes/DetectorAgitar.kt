package mx.ceti.conecta.ui.componentes

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

/**
 * SENSOR DE MOVIMIENTO (acelerómetro).
 * Mientras la pantalla está visible, escucha el acelerómetro; si el teléfono se agita
 * con fuerza (más de 2.5 veces la gravedad), vibra y ejecuta [onAgitar]
 * (en Inicio y Objetos se usa para sincronizar la lista con el servidor).
 */
@Composable
fun DetectorAgitar(onAgitar: () -> Unit) {
    val context = LocalContext.current
    val accion = rememberUpdatedState(onAgitar)

    DisposableEffect(Unit) {
        val sensores = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var ultimaVez = 0L

        val oyente = object : SensorEventListener {
            override fun onSensorChanged(evento: SensorEvent) {
                val (x, y, z) = evento.values
                // Fuerza total medida en "g" (1 g = gravedad en reposo)
                val fuerzaG = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                val ahora = System.currentTimeMillis()
                if (fuerzaG > 2.5f && ahora - ultimaVez > 1500) {
                    ultimaVez = ahora
                    vibrar(context)
                    accion.value()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, precision: Int) = Unit
        }

        if (acelerometro != null) {
            sensores.registerListener(oyente, acelerometro, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensores.unregisterListener(oyente) }
    }
}

private fun vibrar(context: Context) {
    val vibrador: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    vibrador.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
}
