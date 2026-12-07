package mx.ceti.conecta.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.ceti.conecta.data.Usuario
import mx.ceti.conecta.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsuariosScreen(
    usuario: Usuario?,
    sesionVM: SesionViewModel,
    mostrarMensaje: (String) -> Unit
) {
    val usuarios by sesionVM.usuarios.collectAsState()
    val cargando by sesionVM.cargando.collectAsState()

    var usuarioSeleccionado by remember {
        mutableStateOf<Usuario?>(null)
    }

    var mostrarRoles by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        sesionVM.cargarUsuarios()
    }

    if (usuario?.esAdmin() != true) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No tienes permisos para acceder a esta sección")
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Administración de usuarios")
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Usuarios registrados",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Total: ${usuarios.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Icon(
                    imageVector = Icons.Default.ManageAccounts,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (cargando) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (usuarios.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay usuarios registrados")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = usuarios,
                        key = { it.correo }
                    ) { usuarioItem ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = usuarioItem.nombre,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = usuarioItem.correo,
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AssistChip(
                                        onClick = {},
                                        label = {
                                            Text(usuarioItem.rol.uppercase())
                                        }
                                    )

                                    Text(
                                        text = if (usuarioItem.activo) {
                                            "Activo"
                                        } else {
                                            "Inactivo"
                                        },
                                        color = if (usuarioItem.activo) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }

                                if (usuarioItem.correo != usuario.correo) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                usuarioSeleccionado = usuarioItem
                                                mostrarRoles = true
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Cambiar rol")
                                        }

                                        Button(
                                            onClick = {
                                                sesionVM.cambiarEstadoUsuario(
                                                    usuarioItem.correo,
                                                    !usuarioItem.activo
                                                )

                                                mostrarMensaje(
                                                    if (usuarioItem.activo) {
                                                        "Usuario desactivado"
                                                    } else {
                                                        "Usuario activado"
                                                    }
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                if (usuarioItem.activo) {
                                                    "Desactivar"
                                                } else {
                                                    "Activar"
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarRoles && usuarioSeleccionado != null) {
        val seleccionado = usuarioSeleccionado!!

        AlertDialog(
            onDismissRequest = {
                mostrarRoles = false
                usuarioSeleccionado = null
            },
            title = {
                Text("Cambiar rol")
            },
            text = {
                Column {
                    Text("Selecciona el nuevo rol para ${seleccionado.nombre}")

                    Spacer(modifier = Modifier.height(12.dp))

                    listOf(
                        "alumno",
                        "docente",
                        "moderador",
                        "admin"
                    ).forEach { rol ->
                        TextButton(
                            onClick = {
                                sesionVM.cambiarRol(
                                    seleccionado.correo,
                                    rol
                                )

                                mostrarMensaje("Rol actualizado a $rol")

                                mostrarRoles = false
                                usuarioSeleccionado = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(rol.uppercase())
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarRoles = false
                        usuarioSeleccionado = null
                    }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}