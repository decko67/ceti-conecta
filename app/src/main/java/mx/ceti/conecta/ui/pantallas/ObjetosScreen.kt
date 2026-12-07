package mx.ceti.conecta.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import mx.ceti.conecta.data.Reporte
import mx.ceti.conecta.ui.componentes.Cargando
import mx.ceti.conecta.ui.componentes.DetectorAgitar
import mx.ceti.conecta.ui.componentes.EstadoVacio
import mx.ceti.conecta.ui.componentes.TarjetaReporte
import mx.ceti.conecta.viewmodel.ReportesViewModel

/** Objetos perdidos y encontrados: búsqueda por palabra clave (RF-09) y filtros por tipo (RF-10). */
@Composable
fun ObjetosScreen(
    reportesVM: ReportesViewModel,
    mostrarMensaje: (String) -> Unit,
    abrirReporte: (String) -> Unit,
    reportar: () -> Unit
) {
    val reportes by reportesVM.reportes.collectAsStateWithLifecycle()
    var busqueda by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()

    DetectorAgitar {
        alcance.launch {
            mostrarMensaje(
                reportesVM.sincronizar().fold(
                    onSuccess = { "Reportes sincronizados ($it en total)" },
                    onFailure = { "Sin conexión: se muestran los datos guardados" }
                )
            )
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("Buscar por nombre, lugar o palabra clave") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) IconButton(onClick = { busqueda = "" }) { Icon(Icons.Default.Close, "Borrar búsqueda") }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(null to "Todos", Reporte.TIPO_PERDIDO to "Perdidos", Reporte.TIPO_ENCONTRADO to "Encontrados")
                    .forEach { (tipo, texto) ->
                        FilterChip(selected = filtro == tipo, onClick = { filtro = tipo }, label = { Text(texto) })
                    }
            }

            val lista = reportes
            if (lista == null) {
                Cargando()
            } else {
                val resultados = reportesVM.filtrar(lista, busqueda, filtro)
                if (resultados.isEmpty()) {
                    EstadoVacio(
                        Icons.Default.SearchOff,
                        "Sin resultados",
                        if (busqueda.isBlank()) "No hay reportes activos." else "No encontramos objetos que coincidan con \"$busqueda\"."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                "${resultados.size} reporte(s)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(resultados, key = { it.id }) { r -> TarjetaReporte(r, onClick = { abrirReporte(r.id) }) }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = reportar,
            icon = { Icon(Icons.Default.Add, null) },
            text = { Text("Reportar") },
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}
