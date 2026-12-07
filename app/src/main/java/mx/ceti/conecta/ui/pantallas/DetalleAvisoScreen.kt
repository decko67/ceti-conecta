package mx.ceti.conecta.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.ceti.conecta.data.Usuario
import mx.ceti.conecta.viewmodel.AvisosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleAvisoScreen(
    id: String,
    usuario: Usuario?,
    avisosVM: AvisosViewModel,
    mostrarMensaje: (String) -> Unit,
    editar: () -> Unit,
    regresar: () -> Unit
) {
    val aviso by avisosVM.avisoSeleccionado.collectAsState()

    var mostrarConfirmacion by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(id) {
        avisosVM.obtenerAviso(id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del aviso") },
                navigationIcon = {
                    IconButton(onClick = regresar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                }
            )
        }
    ) { padding ->

        if (aviso == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val actual = aviso!!

            val puedeEditar = usuario?.esAdmin() == true ||
                    usuario?.correo == actual.autorCorreo

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                if (actual.importante) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null
                            )
                            Text("Este aviso está marcado como importante")
                        }
                    }
                }

                Text(
                    text = actual.titulo,
                    style = MaterialTheme.typography.headlineMedium
                )

                AssistChip(
                    onClick = {},
                    label = { Text(actual.categoriaNombre) }
                )

                HorizontalDivider()

                Text(
                    text = "Descripción",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = actual.descripcion,
                    style = MaterialTheme.typography.bodyLarge
                )

                HorizontalDivider()

                Text(
                    text = "Publicado por",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = actual.autorNombre,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = actual.autorCorreo,
                    style = MaterialTheme.typography.bodySmall
                )

                if (puedeEditar) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = editar,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Editar aviso")
                    }

                    OutlinedButton(
                        onClick = {
                            mostrarConfirmacion = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar aviso")
                    }
                }
            }
        }
    }

    if (mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacion = false
            },
            title = {
                Text("Eliminar aviso")
            },
            text = {
                Text("¿Estás seguro de que deseas eliminar este aviso?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        avisosVM.eliminarAviso(id)
                        mostrarConfirmacion = false
                        mostrarMensaje("Aviso eliminado")
                        regresar()
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacion = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}