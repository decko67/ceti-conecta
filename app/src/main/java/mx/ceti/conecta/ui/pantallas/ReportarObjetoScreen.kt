@file:OptIn(ExperimentalMaterial3Api::class)

package mx.ceti.conecta.ui.pantallas

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mx.ceti.conecta.data.Categoria
import mx.ceti.conecta.data.Reporte
import mx.ceti.conecta.data.Usuario
import mx.ceti.conecta.ui.componentes.CampoFecha
import mx.ceti.conecta.ui.componentes.FotoObjeto
import mx.ceti.conecta.ui.componentes.SelectorDesplegable
import mx.ceti.conecta.ui.theme.AmarilloClaro
import mx.ceti.conecta.ui.theme.GrisOscuro
import mx.ceti.conecta.ui.theme.RojoError
import mx.ceti.conecta.ui.theme.TurquesaClaro
import mx.ceti.conecta.util.Fechas
import mx.ceti.conecta.util.Imagenes
import mx.ceti.conecta.util.Ubicacion
import mx.ceti.conecta.viewmodel.AvisosViewModel
import mx.ceti.conecta.viewmodel.ReportesViewModel
import java.util.Date

/**
 * Registrar o modificar un reporte de objeto (RF-04 a RF-08).
 * Usa la CÁMARA (o la galería) para la foto y el GPS para guardar la ubicación.
 */
@Composable
fun ReportarObjetoScreen(
    reporteId: String?,
    usuario: Usuario?,
    reportesVM: ReportesViewModel,
    avisosVM: AvisosViewModel,
    mostrarMensaje: (String) -> Unit,
    terminar: () -> Unit
) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    val categorias by avisosVM.categorias.collectAsStateWithLifecycle()
    val nombresCategorias = categorias.filter { it.tipo == Categoria.TIPO_OBJETO }.map { it.nombre }
    val existente = remember(reporteId) { reporteId?.let { reportesVM.buscar(it) } }

    var tipo by remember { mutableStateOf(Reporte.TIPO_PERDIDO) }
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var lugar by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf<Date?>(Fechas.hoy()) }
    var foto by remember { mutableStateOf("") }
    var latitud by remember { mutableStateOf<Double?>(null) }
    var longitud by remember { mutableStateOf<Double?>(null) }
    var contacto by remember { mutableStateOf(usuario?.correo.orEmpty()) }
    var aceptaPrivacidad by remember { mutableStateOf(false) }
    var intento by remember { mutableStateOf(false) }
    var procesandoFoto by remember { mutableStateOf(false) }
    var buscandoGps by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }

    LaunchedEffect(existente) {
        existente?.let {
            tipo = it.tipo; nombre = it.nombreObjeto; categoria = it.categoria; descripcion = it.descripcion
            lugar = it.lugar; fecha = it.fechaEvento; foto = it.fotoBase64; latitud = it.latitud
            longitud = it.longitud; contacto = it.contacto; aceptaPrivacidad = true
        }
    }

    // Comprime la imagen elegida fuera del hilo principal
    fun procesarImagen(uri: Uri) {
        procesandoFoto = true
        alcance.launch {
            val resultado = withContext(Dispatchers.IO) { runCatching { Imagenes.comprimirABase64(context, uri) }.getOrNull() }
            if (resultado != null) foto = resultado else mostrarMensaje("No se pudo leer la imagen")
            procesandoFoto = false
        }
    }

    // CÁMARA: la app de cámara guarda la foto en un archivo temporal compartido con FileProvider
    var uriCamara by remember { mutableStateOf<Uri?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val uri = uriCamara
        if (exito && uri != null) procesarImagen(uri)
    }
    // GALERÍA: selector de fotos del sistema
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) procesarImagen(uri)
    }

    // GPS: pide permiso de ubicación y obtiene las coordenadas actuales
    fun obtenerUbicacion() {
        buscandoGps = true
        alcance.launch {
            val coordenadas = Ubicacion.obtenerActual(context)
            if (coordenadas != null) {
                latitud = coordenadas.first; longitud = coordenadas.second
                mostrarMensaje("Ubicación agregada")
            } else {
                mostrarMensaje("No se pudo obtener la ubicación. Activa el GPS e inténtalo de nuevo.")
            }
            buscandoGps = false
        }
    }
    val permisoUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { resultado ->
        if (resultado.values.any { it }) obtenerUbicacion() else mostrarMensaje("Se necesita el permiso de ubicación")
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            if (existente == null) "¿Perdiste o encontraste algo?" else "Modificar reporte",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Tipo de reporte: perdido o encontrado
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf(Reporte.TIPO_PERDIDO to "Lo perdí", Reporte.TIPO_ENCONTRADO to "Lo encontré").forEachIndexed { i, (valor, texto) ->
                SegmentedButton(
                    selected = tipo == valor,
                    onClick = { tipo = valor },
                    shape = SegmentedButtonDefaults.itemShape(i, 2)
                ) { Text(texto) }
            }
        }

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it.take(80) },
            label = { Text("Nombre del objeto *") },
            placeholder = { Text("Ej. credencial, llaves, termo") },
            leadingIcon = { Icon(Icons.Default.Inventory2, null) },
            isError = intento && nombre.isBlank(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        SelectorDesplegable("Categoría", nombresCategorias, categoria, { categoria = it }, Modifier.fillMaxWidth(), Icons.Default.Category)
        OutlinedTextField(
            value = descripcion, onValueChange = { descripcion = it.take(500) },
            label = { Text("Descripción") },
            placeholder = { Text("Color, marca, señas particulares...") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = lugar, onValueChange = { lugar = it.take(80) },
            label = { Text(if (tipo == Reporte.TIPO_PERDIDO) "¿Dónde lo perdiste? *" else "¿Dónde lo encontraste? *") },
            placeholder = { Text("Ej. cafetería, edificio C, laboratorio L-101") },
            leadingIcon = { Icon(Icons.Default.Place, null) },
            isError = intento && lugar.isBlank(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        CampoFecha("Fecha aproximada *", fecha, { fecha = it }, Modifier.fillMaxWidth())

        // ---------------- Localización GPS
        Card(colors = CardDefaults.cardColors(containerColor = TurquesaClaro), shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (latitud != null) Icons.Default.MyLocation else Icons.Default.LocationOff, null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Ubicación GPS (opcional)", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (latitud != null && longitud != null) Ubicacion.formatear(latitud!!, longitud!!) else "Agrega el punto exacto en el plantel",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                when {
                    buscandoGps -> CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    latitud != null -> TextButton(onClick = { latitud = null; longitud = null }) { Text("Quitar") }
                    else -> TextButton(onClick = {
                        if (Ubicacion.tienePermiso(context)) obtenerUbicacion() else permisoUbicacion.launch(Ubicacion.permisos)
                    }) { Text("Usar mi ubicación") }
                }
            }
        }

        // ---------------- Fotografía (cámara o galería)
        Text("Fotografía (opcional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        if (foto.isNotEmpty() || procesandoFoto) {
            Box {
                FotoObjeto(foto, Modifier.fillMaxWidth().height(200.dp))
                if (procesandoFoto) CircularProgressIndicator(Modifier.align(Alignment.Center))
                if (foto.isNotEmpty()) {
                    FilledIconButton(
                        onClick = { foto = "" },
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = RojoError)
                    ) { Icon(Icons.Default.Close, "Quitar foto") }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val uri = Imagenes.crearUriTemporal(context)
                    uriCamara = uri
                    camara.launch(uri)
                },
                modifier = Modifier.weight(1f)
            ) { Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.width(6.dp)); Text("Cámara") }
            OutlinedButton(
                onClick = { galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.weight(1f)
            ) { Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(6.dp)); Text("Galería") }
        }

        OutlinedTextField(
            value = contacto, onValueChange = { contacto = it.take(120) },
            label = { Text("Medio de contacto") },
            supportingText = { Text("Tu correo institucional o \"Acudir a Servicios Escolares\"") },
            leadingIcon = { Icon(Icons.Default.ContactMail, null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Recordatorio de privacidad
        Card(colors = CardDefaults.cardColors(containerColor = AmarilloClaro), shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PrivacyTip, null, tint = GrisOscuro)
                Spacer(Modifier.width(8.dp))
                Text(
                    "No publiques datos personales sensibles (números de cuenta, domicilios, fotos de documentos completos).",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Checkbox(checked = aceptaPrivacidad, onCheckedChange = { aceptaPrivacidad = it })
            }
        }
        if (intento && !aceptaPrivacidad) {
            Text("Confirma que tu reporte no incluye datos sensibles", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                intento = true
                if (nombre.isBlank() || lugar.isBlank() || fecha == null || !aceptaPrivacidad || usuario == null) {
                    mostrarMensaje("Revisa los campos obligatorios")
                    return@Button
                }
                guardando = true
                val reporte = (existente ?: Reporte(autorNombre = usuario.nombre, autorCorreo = usuario.correo)).copy(
                    tipo = tipo,
                    nombreObjeto = nombre.trim(),
                    categoria = categoria,
                    descripcion = descripcion.trim(),
                    lugar = lugar.trim(),
                    fechaEvento = fecha,
                    fotoBase64 = foto,
                    latitud = latitud,
                    longitud = longitud,
                    contacto = contacto.trim()
                )
                alcance.launch {
                    reportesVM.guardar(reporte)
                        .onSuccess {
                            mostrarMensaje(if (existente == null) "Reporte publicado" else "Reporte actualizado")
                            terminar()
                        }
                        .onFailure { mostrarMensaje("No se pudo guardar: ${it.localizedMessage}") }
                    guardando = false
                }
            },
            enabled = !guardando && !procesandoFoto,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (guardando) CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
            else {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text(if (existente == null) "Publicar reporte" else "Guardar cambios")
            }
        }
    }
}
