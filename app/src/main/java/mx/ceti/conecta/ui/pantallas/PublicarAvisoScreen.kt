package mx.ceti.conecta.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import mx.ceti.conecta.data.Aviso
import mx.ceti.conecta.data.Usuario
import mx.ceti.conecta.viewmodel.AvisosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicarAvisoScreen(
    id: String?,
    usuario: Usuario?,
    avisosVM: AvisosViewModel,
    mostrarMensaje: (String) -> Unit,
    terminar: () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("General") }
    var importante by remember { mutableStateOf(false) }
    var menuCategorias by remember { mutableStateOf(false) }

    val categorias = listOf(
        "General",
        "Académico",
        "Eventos",
        "Deportivo",
        "Cultural",
        "Administrativo"
    )

    val avisoSeleccionado by avisosVM.avisoSeleccionado.collectAsState()

    LaunchedEffect(id) {
        if (!id.isNullOrBlank()) {
            avisosVM.obtenerAviso(id)
        }
    }

    LaunchedEffect(avisoSeleccionado) {
        if (!id.isNullOrBlank() && avisoSeleccionado != null) {
            titulo = avisoSeleccionado!!.titulo
            descripcion = avisoSeleccionado!!.descripcion
            categoria = avisoSeleccionado!!.categoriaNombre
            importante = avisoSeleccionado!!.importante
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (id.isNullOrBlank()) "Publicar aviso" else "Editar aviso")
                },
                navigationIcon = {
                    IconButton(onClick = terminar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Información del aviso",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
                placeholder = { Text("Escribe el título del aviso") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                placeholder = { Text("Describe los detalles del aviso") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 150.dp),
                minLines = 5
            )

            ExposedDropdownMenuBox(
                expanded = menuCategorias,
                onExpandedChange = {
                    menuCategorias = !menuCategorias
                }
            ) {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = menuCategorias
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuCategorias,
                    onDismissRequest = {
                        menuCategorias = false
                    }
                ) {
                    categorias.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                categoria = opcion
                                menuCategorias = false
                            }
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Aviso importante",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Destacar este aviso para los estudiantes",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Switch(
                        checked = importante,
                        onCheckedChange = { importante = it }
                    )
                }
            }

            Button(
                onClick = {
                    if (titulo.isBlank() || descripcion.isBlank()) {
                        mostrarMensaje("Completa el título y la descripción")
                        return@Button
                    }

                    if (usuario == null) {
                        mostrarMensaje("No se pudo identificar al usuario")
                        return@Button
                    }

                    val aviso = Aviso(
                        id = id.orEmpty(),
                        titulo = titulo.trim(),
                        descripcion = descripcion.trim(),
                        categoriaNombre = categoria,
                        autorId = usuario.correo,
                        autorCorreo = usuario.correo,
                        autorNombre = usuario.nombre,
                        importante = importante,
                        estado = "publicado"
                    )

                    avisosVM.guardarAviso(aviso)
                    mostrarMensaje(
                        if (id.isNullOrBlank()) {
                            "Aviso publicado correctamente"
                        } else {
                            "Aviso actualizado correctamente"
                        }
                    )
                    terminar()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (id.isNullOrBlank()) "Publicar aviso" else "Guardar cambios")
            }

            OutlinedButton(
                onClick = terminar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}