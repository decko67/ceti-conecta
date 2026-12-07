package mx.ceti.conecta.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Manejo de la fotografía del objeto (RF-08).
 * La foto se reduce y comprime en JPEG, y se guarda como texto Base64 dentro del documento
 * de Firestore. Así no se necesita Firebase Storage (que requiere un plan de pago).
 */
object Imagenes {
    private const val LADO_MAXIMO = 800
    private const val TAMANO_MAXIMO = 400_000 // caracteres Base64 (~300 KB); Firestore admite 1 MB por documento

    /** Crea un archivo temporal y su Uri para que la app de cámara guarde ahí la foto. */
    fun crearUriTemporal(context: Context): Uri {
        val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
        val archivo = File.createTempFile("objeto_", ".jpg", carpeta)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
    }

    /** Lee la imagen, la escala, corrige su orientación y la devuelve en Base64. */
    fun comprimirABase64(context: Context, uri: Uri): String? {
        val resolver = context.contentResolver
        // 1) Leer sólo el tamaño para calcular cuánto reducir
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        if (limites.outWidth <= 0) return null
        var muestreo = 1
        while (limites.outWidth / (muestreo * 2) >= LADO_MAXIMO && limites.outHeight / (muestreo * 2) >= LADO_MAXIMO) {
            muestreo *= 2
        }
        // 2) Decodificar reducida
        val opciones = BitmapFactory.Options().apply { inSampleSize = muestreo }
        var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) } ?: return null

        // 3) Escalar al tamaño final y girar según los datos EXIF de la cámara
        val escala = LADO_MAXIMO.toFloat() / maxOf(bitmap.width, bitmap.height)
        val matriz = Matrix()
        if (escala < 1f) matriz.postScale(escala, escala)
        val rotacion = resolver.openInputStream(uri)?.use { rotacionExif(ExifInterface(it)) } ?: 0
        if (rotacion != 0) matriz.postRotate(rotacion.toFloat())
        if (!matriz.isIdentity) {
            bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
        }

        // 4) Comprimir bajando la calidad hasta que quepa en el documento
        var calidad = 75
        var texto: String
        do {
            val salida = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
            texto = Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
            calidad -= 15
        } while (texto.length > TAMANO_MAXIMO && calidad > 15)
        return texto
    }

    fun desdeBase64(texto: String): ImageBitmap? = try {
        val bytes = Base64.decode(texto, Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun rotacionExif(exif: ExifInterface): Int =
        when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
}
