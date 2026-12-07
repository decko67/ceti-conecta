package mx.ceti.conecta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.ceti.conecta.data.Repositorio
import mx.ceti.conecta.data.Usuario

class SesionViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    private val _usuarios = MutableStateFlow<List<Usuario>>(emptyList())
    val usuarios: StateFlow<List<Usuario>> = _usuarios.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var listenerUsuario: ListenerRegistration? = null

    init {
        cargarSesion()
    }

    private fun cargarSesion() {

        val actual = auth.currentUser ?: return

        val correo = actual.email?.lowercase() ?: return

        listenerUsuario = Repositorio.escucharUsuario(correo) {
            _usuario.value = it
        }

        viewModelScope.launch {
            try {
                Repositorio.registrarUsuarioSiNoExiste(actual)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun actualizarPerfil(
        nombre: String,
        matricula: String,
        fotoUrl: String,
        resultado: (Boolean) -> Unit
    ) {

        val correo = auth.currentUser?.email ?: return

        viewModelScope.launch {
            try {
                Repositorio.actualizarPerfil(
                    correo,
                    nombre,
                    matricula,
                    fotoUrl
                )

                resultado(true)

            } catch (e: Exception) {
                _error.value = e.message
                resultado(false)
            }
        }
    }

    fun cargarUsuarios() {

        viewModelScope.launch {
            _cargando.value = true

            try {
                _usuarios.value = Repositorio.obtenerUsuarios()
                _error.value = null

            } catch (e: Exception) {
                _error.value = e.message

            } finally {
                _cargando.value = false
            }
        }
    }

    fun cambiarRol(
        correo: String,
        rol: String,
        resultado: (Boolean) -> Unit
    ) {

        viewModelScope.launch {
            try {
                Repositorio.cambiarRolUsuario(correo, rol)
                cargarUsuarios()
                resultado(true)

            } catch (e: Exception) {
                _error.value = e.message
                resultado(false)
            }
        }
    }

    fun cambiarEstado(
        correo: String,
        activo: Boolean,
        resultado: (Boolean) -> Unit
    ) {

        viewModelScope.launch {
            try {
                Repositorio.cambiarEstadoUsuario(correo, activo)
                cargarUsuarios()
                resultado(true)

            } catch (e: Exception) {
                _error.value = e.message
                resultado(false)
            }
        }
    }

    override fun onCleared() {
        listenerUsuario?.remove()
        super.onCleared()
    }
}