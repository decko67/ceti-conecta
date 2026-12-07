package mx.ceti.conecta.ui.pantallas

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import mx.ceti.conecta.data.Usuario
import mx.ceti.conecta.ui.componentes.Cargando
import mx.ceti.conecta.ui.componentes.Etiqueta
import mx.ceti.conecta.ui.componentes.EtiquetaTipo
import mx.ceti.conecta.ui.componentes.EstadoVacio
import mx.ceti.conecta.ui.componentes.FilaDato
import mx.ceti.conecta.ui.componentes.FotoObjeto
import mx.ceti.conecta.ui.theme.GrisClaro
import mx.ceti.conecta.ui.theme.GrisOscuro
import mx.ceti.conecta.ui.theme.RojoError
import mx.ceti.conecta.ui.theme.TurquesaClaro
import mx.ceti.conecta.util.Fechas
import mx.ceti.conecta.util.Ubicacion
import mx.ceti.conecta.viewmodel.ReportesViewModel

/**
 * Detalle de un reporte (RF-06, RF-07, RF-08, RF-11, RF-12): foto, lugar, fecha, ubicación en el mapa
 * y medio de contacto. El autor o un administrador puede marcarlo como recuperado, editarlo o borrarlo.
 */
@Composable
fun DetalleReporteScreen(
    reporteId: String,
    usuario: Usuario?,
    reportesVM: ReportesViewModel,
    mostrarMensaje: (String) -> Unit,
    editar: (String) -> Unit,
    regresar: () -> Unit
) {
    val todos by reportesVM.reportes.collectAsStateWithLifecycle()
    val mios by reportesVM.misReportes.collectAsStateWithLifecycle()
    val reporte = todos?.firstOrNull { it.id == reporteId } ?: mios?.firstOrNull { it.id == reporteId }
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    var dialogoEliminar by rememberSaveable { mutableStateOf(false) }

    if (todos == null) { Cargando(); return }
    if (reporte == null) {
        EstadoVacio(Icons.Default.SearchOff, "Reporte no disponible", "Es posible que haya sido eliminado.")
        return
    }
    val esAutorOAdmin = usuario != null && (usuario.esAdmin() || reporte.autorCorreo == usuario.correo)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        FotoObjeto(reporte.fotoBase64, Modifier.fillMaxWidth().height(240.dp), esquina = 20.dp)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EtiquetaTipo(reporte)
            if (reporte.estaRecuperado()) Etiqueta("Recuperado", GrisClaro, GrisOscuro, Icons.Default.CheckCircle)
        }
        Spacer(Modifier.height(8.dp))
        Text(reporte.nombreObjeto, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (reporte.descripcion.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(reporte.descripcion, style = MaterialTheme.typography.bodyLarge)
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        if (reporte.categoria.isNotEmpty()) FilaDato(Icons.Default.Category, "Categoría", reporte.categoria)
        FilaDato(Icons.Default.Place, if (reporte.esPerdido()) "Lugar donde se perdió" else "Lugar donde se encontró", reporte.lugar)
        FilaDato(Icons.Default.CalendarMonth, "Fecha aproximada", Fechas.larga(reporte.fechaEvento))
        val latitud = reporte.latitud
        val longitud = reporte.longitud
        if (latitud != null && longitud != null) {
            FilaDato(Icons.Default.MyLocation, "Ubicación GPS", Ubicacion.formatear(latitud, longitud)) {
                TextButton(onClick = {
                    Ubicacion.abrirEnMapa(context, latitud, longitud, reporte.nombreObjeto)
                }) { Icon(Icons.Default.Map, null); Spacer(Modifier.width(4.dp)); Text("Mapa") }
            }
        }
        FilaDato(Icons.Default.Person, "Reportado por", reporte.autorNombre)

        // Medio de contacto institucional (RF-11)
        Spacer(Modifier.height(8.dp))
        Card(colors = CardDefaults.cardColors(containerColor = TurquesaClaro), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Row {
                    Icon(Icons.Default.ContactMail, null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Contacto", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(reporte.contacto.ifEmpty { reporte.autorCorreo })
                val correo = reporte.contacto.takeIf { it.contains("@") } ?: reporte.autorCorreo
                if (correo.isNotEmpty() && reporte.autorCorreo != usuario?.correo) {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$correo"))
                                .putExtra(Intent.EXTRA_SUBJECT, "CETI Conecta: ${reporte.nombreObjeto}")
                            try { context.startActivity(intent) } catch (_: Exception) { mostrarMensaje("No hay app de correo instalada") }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) { Text("Enviar correo institucional") }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row {
            Icon(Icons.Default.Info, null, Modifier.padding(top = 2.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            Text(
                "Los objetos de valor deben entregarse en Servicios Escolares. No compartas datos personales sensibles.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Acciones del autor o administrador (RF-12)
        if (esAutorOAdmin) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    alcance.launch {
                        val recuperar = !reporte.estaRecuperado()
                        reportesVM.cambiarEstado(reporte.id, recuperar)
                            .onSuccess { mostrarMensaje(if (recuperar) "Marcado como recuperado" else "Reporte reactivado") }
                            .onFailure { mostrarMensaje("Error: ${it.localizedMessage}") }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(if (reporte.estaRecuperado()) Icons.Default.Replay else Icons.Default.CheckCircle, null)
                Spacer(Modifier.width(8.dp))
                Text(if (reporte.estaRecuperado()) "Volver a publicar" else "Marcar como recuperado")
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { editar(reporte.id) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Edit, null); Spacer(Modifier.width(6.dp)); Text("Editar")
                }
                OutlinedButton(
                    onClick = { dialogoEliminar = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RojoError)
                ) { Icon(Icons.Default.Delete, null); Spacer(Modifier.width(6.dp)); Text("Eliminar") }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (dialogoEliminar) {
        AlertDialog(
            onDismissRequest = { dialogoEliminar = false },
            title = { Text("¿Eliminar reporte?") },
            text = { Text("El reporte \"${reporte.nombreObjeto}\" se borrará definitivamente.") },
            confirmButton = {
                TextButton(onClick = {
                    dialogoEliminar = false
                    alcance.launch {
                        reportesVM.eliminar(reporte.id)
                            .onSuccess { mostrarMensaje("Reporte eliminado"); regresar() }
                            .onFailure { mostrarMensaje("No se pudo eliminar: ${it.localizedMessage}") }
                    }
                }) { Text("Eliminar", color = RojoError) }
            },
            dismissButton = { TextButton(onClick = { dialogoEliminar = false }) { Text("Cancelar") } }
        )
    }
}
