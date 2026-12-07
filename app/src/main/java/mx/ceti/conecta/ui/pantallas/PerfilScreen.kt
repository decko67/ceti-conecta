package mx.ceti.conecta.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.ceti.conecta.data.Usuario
import mx.ceti.conecta.viewmodel.SesionViewModel
import mx.ceti.conecta.viewmodel.ReportesViewModel

@Composable
fun PerfilScreen(
    usuario: Usuario?,
    sesionVM: SesionViewModel,
    reportesVM: ReportesViewModel,
    mostrarMensaje: (String) -> Unit
) {
    var editar by remember {
        mutableStateOf(false)
    }

    var nombre by remember(usuario) {
        mutableStateOf(usuario?.nombre.orEmpty())
    }

    var matricula by remember(usuario) {
        mutableStateOf(usuario?.matricula.orEmpty())
    }

    if (usuario == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Foto de perfil",
            modifier = Modifier.size(110.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = usuario.nombre,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = usuario.correo,
            style = MaterialTheme.typography.bodyMedium
        )

        AssistChip(
            onClick = {},
            label = {
                Text(usuario.rol.uppercase())
            }
        )

        HorizontalDivider()

        Text(
            text = "Información personal",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.Start)
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            enabled = editar,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = matricula,
            onValueChange = { matricula = it },
            label = { Text("Matrícula") },
            enabled = editar,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = usuario.correo,
            onValueChange = {},
            label = { Text("Correo institucional") },
            enabled = false,
            modifier = Modifier.fillMaxWidth()
        )

        if (editar) {
            Button(
                onClick = {
                    if (nombre.isBlank()) {
                        mostrarMensaje("El nombre no puede estar vacío")
                        return@Button
                    }

                    sesionVM.actualizarPerfil(
                        usuario.copy(
                            nombre = nombre.trim(),
                            matricula = matricula.trim()
                        )
                    )

                    editar = false
                    mostrarMensaje("Perfil actualizado")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios")
            }

            OutlinedButton(
                onClick = {
                    nombre = usuario.nombre
                    matricula = usuario.matricula
                    editar = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        } else {
            Button(
                onClick = {
                    editar = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Editar perfil")
            }
        }

        HorizontalDivider()

        OutlinedButton(
            onClick = {
                sesionVM.cerrarSesion()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Cerrar sesión")
        }
    }
}