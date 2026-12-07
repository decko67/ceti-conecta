@file:OptIn(ExperimentalMaterial3Api::class)

package mx.ceti.conecta.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import mx.ceti.conecta.data.Aviso
import mx.ceti.conecta.data.Reporte
import mx.ceti.conecta.ui.theme.Amarillo
import mx.ceti.conecta.ui.theme.AmarilloClaro
import mx.ceti.conecta.ui.theme.AzulClaro
import mx.ceti.conecta.ui.theme.AzulInstitucional
import mx.ceti.conecta.ui.theme.GrisClaro
import mx.ceti.conecta.ui.theme.GrisOscuro
import mx.ceti.conecta.ui.theme.Turquesa
import mx.ceti.conecta.ui.theme.TurquesaClaro
import mx.ceti.conecta.util.Fechas
import mx.ceti.conecta.util.Imagenes
import java.util.Date

/** Etiqueta pequeña de color (categoría, prioridad, tipo de reporte, estado). */
@Composable
fun Etiqueta(texto: String, fondo: Color = AzulClaro, colorTexto: Color = AzulInstitucional, icono: ImageVector? = null) {
    Row(
        modifier = Modifier
            .background(fondo, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            Icon(icono, null, Modifier.size(14.dp), tint = colorTexto)
            Spacer(Modifier.width(4.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelMedium, color = colorTexto, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun EtiquetaTipo(reporte: Reporte) {
    if (reporte.esPerdido()) Etiqueta("Perdido", AmarilloClaro, GrisOscuro)
    else Etiqueta("Encontrado", TurquesaClaro, Turquesa)
}

@Composable
fun EtiquetaImportante() = Etiqueta("Importante", Amarillo, GrisOscuro, Icons.Default.PriorityHigh)

/** Tarjeta de un aviso en la lista de Inicio (título, categoría, fecha y prioridad). */
@Composable
fun TarjetaAviso(aviso: Aviso, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            // Franja lateral: amarilla si es importante, azul si es normal
            Box(
                Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(if (aviso.esImportante()) Amarillo else AzulInstitucional)
            )
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Etiqueta(aviso.categoria.ifEmpty { "General" })
                    if (aviso.esImportante()) EtiquetaImportante()
                }
                Text(
                    aviso.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, null, Modifier.size(16.dp), tint = Turquesa)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        Fechas.corta(aviso.fechaInicio ?: aviso.fechaPublicacion),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (aviso.areaResponsable.isNotEmpty()) {
                        Text(
                            "  ·  ${aviso.areaResponsable}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/** Tarjeta de un reporte de objeto (miniatura, nombre, lugar, fecha y tipo). */
@Composable
fun TarjetaReporte(reporte: Reporte, onClick: () -> Unit, acciones: (@Composable () -> Unit)? = null) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                FotoObjeto(reporte.fotoBase64, Modifier.size(76.dp), esquina = 12.dp)
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EtiquetaTipo(reporte)
                        if (reporte.estaRecuperado()) Etiqueta("Recuperado", GrisClaro, GrisOscuro)
                    }
                    Text(
                        reporte.nombreObjeto,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Place, null, Modifier.size(14.dp), tint = Turquesa)
                        Text(
                            " ${reporte.lugar} · ${Fechas.corta(reporte.fechaEvento)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            acciones?.invoke()
        }
    }
}

/** Muestra la foto guardada en Base64 o un ícono si el reporte no tiene foto. */
@Composable
fun FotoObjeto(base64: String, modifier: Modifier = Modifier, esquina: Dp = 16.dp) {
    val imagen = remember(base64) { if (base64.isNotEmpty()) Imagenes.desdeBase64(base64) else null }
    Box(
        modifier
            .clip(RoundedCornerShape(esquina))
            .background(GrisClaro),
        contentAlignment = Alignment.Center
    ) {
        if (imagen != null) {
            Image(imagen, "Fotografía del objeto", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Icon(Icons.Default.Image, "Sin fotografía", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Mensaje centrado para listas vacías. */
@Composable
fun EstadoVacio(icono: ImageVector, titulo: String, detalle: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(72.dp)
                .background(AzulClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icono, null, Modifier.size(36.dp), tint = AzulInstitucional) }
        Spacer(Modifier.height(12.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            detalle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun Cargando() {
    Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Turquesa)
    }
}

/** Campo de texto de sólo lectura que abre un calendario (DatePicker) para elegir la fecha. */
@Composable
fun CampoFecha(
    etiqueta: String,
    fecha: Date?,
    onFecha: (Date?) -> Unit,
    modifier: Modifier = Modifier,
    permitirBorrar: Boolean = false
) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = fecha?.let { Fechas.corta(it) } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            leadingIcon = { Icon(Icons.Default.CalendarMonth, null) },
            trailingIcon = if (permitirBorrar && fecha != null) {
                { TextButton(onClick = { onFecha(null) }) { Text("Quitar") } }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )
        // Capa transparente encima del campo para abrir el calendario al tocarlo
        Box(
            Modifier
                .matchParentSize()
                .padding(end = if (permitirBorrar && fecha != null) 72.dp else 0.dp)
                .clickable { abierto = true }
        )
    }
    if (abierto) {
        val estado = rememberDatePickerState(initialSelectedDateMillis = Fechas.haciaSelectorUtc(fecha ?: Date()))
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { onFecha(Fechas.desdeSelectorUtc(it)) }
                    abierto = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { abierto = false }) { Text("Cancelar") } }
        ) { DatePicker(state = estado) }
    }
}

/** Lista desplegable (ExposedDropdownMenu) para elegir una opción, por ejemplo la categoría. */
@Composable
fun SelectorDesplegable(
    etiqueta: String,
    opciones: List<String>,
    seleccion: String,
    onSeleccion: (String) -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null
) {
    var expandido by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }, modifier = modifier) {
        OutlinedTextField(
            value = seleccion,
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            leadingIcon = icono?.let { { Icon(it, null) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onSeleccion(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

/** Fila de información con ícono, título pequeño y valor (pantallas de detalle). */
@Composable
fun FilaDato(icono: ImageVector, titulo: String, valor: String, accion: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(40.dp)
                .background(TurquesaClaro, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icono, null, tint = Turquesa, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.bodyLarge)
        }
        accion?.invoke()
    }
}

/** Botón de ícono con descripción, para las barras de acciones. */
@Composable
fun BotonIcono(icono: ImageVector, descripcion: String, tint: Color = AzulInstitucional, onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(icono, descripcion, tint = tint) }
}
