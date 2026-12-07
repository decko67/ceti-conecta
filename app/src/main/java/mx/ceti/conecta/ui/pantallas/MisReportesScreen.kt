package mx.ceti.conecta.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import mx.ceti.conecta.ui.componentes.BotonIcono
import mx.ceti.conecta.ui.componentes.Cargando
import mx.ceti.conecta.ui.componentes.EstadoVacio
import mx.ceti.conecta.ui.componentes.TarjetaReporte
import mx.ceti.conecta.ui.theme.RojoError
import mx.ceti.conecta.ui.theme.Turquesa
import mx.ceti.conecta.viewmodel.ReportesViewModel

/** Reportes creados por el usuario: editar, marcar como recuperado o borrar (RF-12). */
@Composable
fun MisReportesScreen(
    reportesVM: ReportesViewModel,
    mostrarMensaje: (String) -> Unit,
    abrirReporte: (String) -> Unit,
    editar: (String) -> Unit
) {
    val mios by reportesVM.misReportes.collectAsStateWithLifecycle()
    val alcance = rememberCoroutineScope()
    var porEliminar by rememberSaveable { mutableStateOf<String?>(null) }

    val lista = mios
    when {
        lista == null -> Cargando()
        lista.isEmpty() -> EstadoVacio(
            Icons.Default.Inventory2, "Aún no tienes reportes",
            "Cuando reportes un objeto perdido o encontrado aparecerá aquí."
        )
        else -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val activos = lista.count { !it.estaRecuperado() }
                Text(
                    "$activos activo(s) · ${lista.size - activos} recuperado(s)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(lista, key = { it.id }) { r ->
                TarjetaReporte(r, onClick = { abrirReporte(r.id) }) {
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.End) {
                        BotonIcono(Icons.Default.Edit, "Editar") { editar(r.id) }
                        BotonIcono(
                            if (r.estaRecuperado()) Icons.Default.Replay else Icons.Default.CheckCircle,
                            if (r.estaRecuperado()) "Volver a publicar" else "Marcar como recuperado",
                            tint = Turquesa
                        ) {
                            alcance.launch {
                                reportesVM.cambiarEstado(r.id, !r.estaRecuperado())
                                    .onSuccess { mostrarMensaje(if (r.estaRecuperado()) "Reporte reactivado" else "Marcado como recuperado") }
                                    .onFailure { mostrarMensaje("Error: ${it.localizedMessage}") }
                            }
                        }
                        BotonIcono(Icons.Default.Delete, "Eliminar", tint = RojoError) { porEliminar = r.id }
                    }
                }
            }
        }
    }

    porEliminar?.let { id ->
        val nombre = lista?.firstOrNull { it.id == id }?.nombreObjeto.orEmpty()
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar reporte?") },
            text = { Text("\"$nombre\" se borrará definitivamente.") },
            confirmButton = {
                TextButton(onClick = {
                    porEliminar = null
                    alcance.launch {
                        reportesVM.eliminar(id)
                            .onSuccess { mostrarMensaje("Reporte eliminado") }
                            .onFailure { mostrarMensaje("No se pudo eliminar: ${it.localizedMessage}") }
                    }
                }) { Text("Eliminar", color = RojoError) }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}
