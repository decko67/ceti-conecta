package mx.ceti.conecta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import mx.ceti.conecta.data.Repositorio
import mx.ceti.conecta.data.Reporte

/** Estado y acciones de los reportes de objetos perdidos y encontrados. */
class ReportesViewModel : ViewModel() {

    private val correo = Repositorio.correoActual()

    /** Todos los reportes; null mientras se hace la primera carga. */
    val reportes: StateFlow<List<Reporte>?> = Repositorio.escucharReportes()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Sólo los reportes creados por el usuario actual. */
    val misReportes: StateFlow<List<Reporte>?> = Repositorio.escucharMisReportes(correo)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun buscar(id: String): Reporte? =
        reportes.value?.firstOrNull { it.id == id } ?: misReportes.value?.firstOrNull { it.id == id }

    /**
     * Búsqueda por nombre o palabra clave (RF-09) y filtro por tipo (RF-10).
     * Firestore no tiene búsqueda de texto completo, así que se filtra en el teléfono.
     */
    fun filtrar(lista: List<Reporte>, texto: String, tipo: String?): List<Reporte> {
        val clave = texto.trim().lowercase()
        return lista.filter { r ->
            !r.estaRecuperado() &&
                (tipo == null || r.tipo == tipo) &&
                (clave.isEmpty() || listOf(r.nombreObjeto, r.descripcion, r.lugar, r.categoria)
                    .any { it.lowercase().contains(clave) })
        }
    }

    suspend fun guardar(reporte: Reporte) = runCatching { Repositorio.guardarReporte(reporte) }

    suspend fun cambiarEstado(id: String, recuperado: Boolean) =
        runCatching { Repositorio.cambiarEstadoReporte(id, recuperado) }

    suspend fun eliminar(id: String) = runCatching { Repositorio.eliminarReporte(id) }

    suspend fun sincronizar() = runCatching { Repositorio.sincronizar("reportes") }
}
