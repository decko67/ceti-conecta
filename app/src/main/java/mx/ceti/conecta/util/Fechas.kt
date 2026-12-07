package mx.ceti.conecta.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Utilidades para mostrar y convertir fechas. */
object Fechas {
    private val localeMx: Locale = Locale.forLanguageTag("es-MX")

    fun corta(fecha: Date?): String =
        fecha?.let { SimpleDateFormat("d MMM yyyy", localeMx).format(it) } ?: "Sin fecha"

    fun larga(fecha: Date?): String =
        fecha?.let { SimpleDateFormat("EEEE d 'de' MMMM 'de' yyyy", localeMx).format(it) } ?: "Sin fecha"

    fun conHora(fecha: Date?): String =
        fecha?.let { SimpleDateFormat("d MMM yyyy, HH:mm", localeMx).format(it) } ?: "Sin fecha"

    /**
     * El DatePicker de Material 3 trabaja con milisegundos en UTC a medianoche.
     * Se convierte a una fecha local a las 12:00 para que no se recorra un día por la zona horaria.
     */
    fun desdeSelectorUtc(millisUtc: Long): Date {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millisUtc }
        return Calendar.getInstance().apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 12, 0)
        }.time
    }

    /** Operación inversa: fecha local -> milisegundos UTC a medianoche para el DatePicker. */
    fun haciaSelectorUtc(fecha: Date): Long {
        val local = Calendar.getInstance().apply { time = fecha }
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
    }

    /** Devuelve la fecha indicada a la hora dada (por ejemplo, 7:00 del día del evento). */
    fun aLaHora(fecha: Date, hora: Int, diasAntes: Int = 0): Long =
        Calendar.getInstance().apply {
            time = fecha
            add(Calendar.DAY_OF_MONTH, -diasAntes)
            set(Calendar.HOUR_OF_DAY, hora)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun hoy(): Date = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 0) }.time
}
