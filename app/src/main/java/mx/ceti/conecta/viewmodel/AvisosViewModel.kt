package mx.ceti.conecta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.ceti.conecta.data.Aviso
import mx.ceti.conecta.data.Repositorio

class AvisosViewModel : ViewModel() {

    private val _avisos = MutableStateFlow<List<Aviso>>(emptyList())
    val avisos: StateFlow<List<Aviso>> = _avisos.asStateFlow()

    private val _avisoSeleccionado = MutableStateFlow<Aviso?>(null)
    val avisoSeleccionado: StateFlow<Aviso?> =
        _avisoSeleccionado.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        observarAvisos()
    }

    fun observarAvisos() {

        viewModelScope.launch {
            _cargando.value = true

            try {
                Repositorio.escucharAvisos().collect { lista ->
                    _avisos.value = lista
                    _cargando.value = false
                }

            } catch (e: Exception) {
                _error.value = e.message
                _cargando.value = false
            }
        }
    }

    fun cargarAvisos() {

        viewModelScope.launch {
            try {
                _cargando.value = true
                _avisos.value = Repositorio.obtenerAvisos()
                _error.value = null

            } catch (e: Exception) {
                _error.value = e.message

            } finally {
                _cargando.value = false
            }
        }
    }

    fun cargarAviso(id: String) {

        viewModelScope.launch {
            try {
                _avisoSeleccionado.value = Repositorio.obtenerAviso(id)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun publicarAviso(
        aviso: Aviso,
        resultado: (Boolean) -> Unit
    ) {

        viewModelScope.launch {
            try {
                Repositorio.publicarAviso(aviso)
                resultado(true)

            } catch (e: Exception) {
                _error.value = e.message
                resultado(false)
            }
        }
    }

    fun actualizarAviso(
        aviso: Aviso,
        resultado: (Boolean) -> Unit
    ) {

        viewModelScope.launch {
            try {
                Repositorio.actualizarAviso(aviso)
                resultado(true)

            } catch (e: Exception) {
                _error.value = e.message
                resultado(false)
            }
        }
    }

    fun eliminarAviso(
        id: String,
        resultado: (Boolean) -> Unit
    ) {

        viewModelScope.launch {
            try {
                Repositorio.eliminarAviso(id)
                resultado(true)

            } catch (e: Exception) {
                _error.value = e.message
                resultado(false)
            }
        }
    }
}