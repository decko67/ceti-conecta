@file:OptIn(ExperimentalMaterial3Api::class)

package mx.ceti.conecta

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import mx.ceti.conecta.data.Repositorio
import mx.ceti.conecta.data.Repositorio.aReporte
import mx.ceti.conecta.data.Repositorio.comoAviso
import mx.ceti.conecta.data.Usuario
import mx.ceti.conecta.notificaciones.Notificaciones
import mx.ceti.conecta.ui.pantallas.AcercaDeScreen
import mx.ceti.conecta.ui.pantallas.AdminUsuariosScreen
import mx.ceti.conecta.ui.pantallas.DetalleAvisoScreen
import mx.ceti.conecta.ui.pantallas.DetalleReporteScreen
import mx.ceti.conecta.ui.pantallas.InicioScreen
import mx.ceti.conecta.ui.pantallas.MisReportesScreen
import mx.ceti.conecta.ui.pantallas.ObjetosScreen
import mx.ceti.conecta.ui.pantallas.PerfilScreen
import mx.ceti.conecta.ui.pantallas.PublicarAvisoScreen
import mx.ceti.conecta.ui.pantallas.ReportarObjetoScreen
import mx.ceti.conecta.ui.theme.AzulClaro
import mx.ceti.conecta.ui.theme.AzulInstitucional
import mx.ceti.conecta.ui.theme.CetiConectaTheme
import mx.ceti.conecta.ui.theme.Turquesa
import mx.ceti.conecta.viewmodel.AvisosViewModel
import mx.ceti.conecta.viewmodel.ReportesViewModel
import mx.ceti.conecta.viewmodel.SesionViewModel

/** Rutas de navegación entre pantallas. */
object Rutas {
    const val INICIO = "inicio"
    const val OBJETOS = "objetos"
    const val REPORTAR = "reportar"
    const val MIS_REPORTES = "mis_reportes"
    const val AVISO = "aviso"
    const val PUBLICAR_AVISO = "publicar_aviso"
    const val REPORTE = "reporte"
    const val PERFIL = "perfil"
    const val ADMIN = "admin"
    const val ACERCA = "acerca"
}

/** Opciones de la barra inferior (menú por pestañas). */
private data class OpcionMenu(val ruta: String, val titulo: String, val icono: ImageVector)

private val opcionesBarra = listOf(
    OpcionMenu(Rutas.INICIO, "Inicio", Icons.Default.Home),
    OpcionMenu(Rutas.OBJETOS, "Objetos", Icons.Default.Search),
    OpcionMenu(Rutas.REPORTAR, "Reportar", Icons.Default.AddCircle),
    OpcionMenu(Rutas.MIS_REPORTES, "Mis reportes", Icons.AutoMirrored.Filled.ListAlt)
)

/**
 * ACTIVITY 2: aplicación principal.
 * Navegación con menú lateral (ModalNavigationDrawer) + barra inferior de 4 opciones.
 */
class MainActivity : ComponentActivity() {

    /** Detalle que se debe abrir al tocar una notificación. */
    private var destinoNotificacion by mutableStateOf<String?>(null)

    private val permisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos blancos en la barra de estado porque el encabezado es azul
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))

        // Protección: si no hay sesión institucional válida, regresa al ingreso
        val actual = FirebaseAuth.getInstance().currentUser
        if (actual == null || !LoginActivity.esCorreoInstitucional(actual.email)) {
            cerrarSesion()
            return
        }

        // Android 13+: pedir permiso para mostrar notificaciones
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !Notificaciones.tienePermiso(this)) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        leerDestino(intent)
        escucharPublicacionesNuevas(actual.email.orEmpty().lowercase())

        setContent {
            CetiConectaTheme {
                AppPrincipal(
                    destinoNotificacion = destinoNotificacion,
                    destinoAtendido = { destinoNotificacion = null },
                    onCerrarSesion = { cerrarSesion() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        leerDestino(intent)
    }

    private fun leerDestino(intent: Intent?) {
        intent?.getStringExtra(Notificaciones.EXTRA_AVISO_ID)?.let { destinoNotificacion = "${Rutas.AVISO}/$it" }
        intent?.getStringExtra(Notificaciones.EXTRA_REPORTE_ID)?.let { destinoNotificacion = "${Rutas.REPORTE}/$it" }
    }

    /**
     * NOTIFICACIONES en tiempo real: mientras la app está abierta (o en segundo plano),
     * cada aviso o reporte nuevo que publique otra persona genera una notificación.
     */
    private fun escucharPublicacionesNuevas(miCorreo: String) {
        lifecycleScope.launch {
            Repositorio.escucharNuevos("avisos").catch { }.collect { doc ->
                val aviso = doc.comoAviso()
                if (aviso.autorCorreo != miCorreo) {
                    Notificaciones.mostrar(
                        this@MainActivity, Notificaciones.CANAL_AVISOS,
                        (if (aviso.esImportante()) "⚠ Aviso importante: " else "Nuevo aviso: ") + aviso.titulo,
                        aviso.descripcion, avisoId = aviso.id
                    )
                }
            }
        }
        lifecycleScope.launch {
            Repositorio.escucharNuevos("reportes").catch { }.collect { doc ->
                val reporte = doc.aReporte()
                if (reporte.autorCorreo != miCorreo) {
                    Notificaciones.mostrar(
                        this@MainActivity, Notificaciones.CANAL_REPORTES,
                        (if (reporte.esPerdido()) "Se perdió: " else "Se encontró: ") + reporte.nombreObjeto,
                        "Lugar: ${reporte.lugar}", reporteId = reporte.id
                    )
                }
            }
        }
    }

    private fun cerrarSesion() {
        FirebaseAuth.getInstance().signOut()
        lifecycleScope.launch {
            try {
                CredentialManager.create(this@MainActivity).clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) { }
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finish()
        }
    }
}

@Composable
private fun AppPrincipal(
    destinoNotificacion: String?,
    destinoAtendido: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    // ViewModels compartidos por todas las pantallas
    val sesionVM: SesionViewModel = viewModel()
    val avisosVM: AvisosViewModel = viewModel()
    val reportesVM: ReportesViewModel = viewModel()
    val usuario by sesionVM.usuario.collectAsStateWithLifecycle()

    val nav = rememberNavController()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val alcance = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val mostrarMensaje: (String) -> Unit = { texto -> alcance.launch { snackbar.showSnackbar(texto) } }
    var confirmarSalida by remember { mutableStateOf(false) }

    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route.orEmpty().substringBefore("/").substringBefore("?")
    val esPrincipal = opcionesBarra.any { it.ruta == rutaActual } && entrada?.arguments?.getString("id") == null

    // Al tocar una notificación se abre el detalle correspondiente
    LaunchedEffect(destinoNotificacion) {
        destinoNotificacion?.let { nav.navigate(it); destinoAtendido() }
    }

    ModalNavigationDrawer(
        drawerState = drawer,
        gesturesEnabled = esPrincipal,
        drawerContent = {
            MenuLateral(usuario, rutaActual, drawer, alcance, nav, onSalir = { confirmarSalida = true })
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(tituloDe(rutaActual, entrada?.arguments?.getString("id") != null), fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        if (esPrincipal) {
                            IconButton(onClick = { alcance.launch { drawer.open() } }) { Icon(Icons.Default.Menu, "Abrir menú") }
                        } else {
                            IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar") }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AzulInstitucional,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            bottomBar = {
                if (esPrincipal) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        opcionesBarra.forEach { opcion ->
                            NavigationBarItem(
                                selected = rutaActual == opcion.ruta,
                                onClick = { irA(nav, opcion.ruta) },
                                icon = { Icon(opcion.icono, null) },
                                label = { Text(opcion.titulo) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AzulInstitucional,
                                    selectedTextColor = AzulInstitucional,
                                    indicatorColor = AzulClaro
                                )
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { relleno ->
            NavHost(nav, startDestination = Rutas.INICIO, modifier = Modifier.padding(relleno)) {
                composable(Rutas.INICIO) {
                    InicioScreen(
                        usuario, avisosVM, reportesVM, mostrarMensaje,
                        abrirAviso = { nav.navigate("${Rutas.AVISO}/$it") },
                        abrirReporte = { nav.navigate("${Rutas.REPORTE}/$it") },
                        publicarAviso = { nav.navigate(Rutas.PUBLICAR_AVISO) }
                    )
                }
                composable(Rutas.OBJETOS) {
                    ObjetosScreen(
                        reportesVM, mostrarMensaje,
                        abrirReporte = { nav.navigate("${Rutas.REPORTE}/$it") },
                        reportar = { nav.navigate(Rutas.REPORTAR) }
                    )
                }
                composable(
                    "${Rutas.REPORTAR}?id={id}",
                    arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
                ) { e ->
                    val id = e.arguments?.getString("id")
                    ReportarObjetoScreen(
                        id, usuario, reportesVM, avisosVM, mostrarMensaje,
                        // Al editar regresa a la pantalla anterior; al crear muestra "Mis reportes"
                        terminar = { if (id != null) nav.popBackStack() else irA(nav, Rutas.MIS_REPORTES) }
                    )
                }
                composable(Rutas.MIS_REPORTES) {
                    MisReportesScreen(
                        reportesVM, mostrarMensaje,
                        abrirReporte = { nav.navigate("${Rutas.REPORTE}/$it") },
                        editar = { nav.navigate("${Rutas.REPORTAR}?id=$it") }
                    )
                }
                composable("${Rutas.AVISO}/{id}") { e ->
                    DetalleAvisoScreen(
                        e.arguments?.getString("id").orEmpty(), usuario, avisosVM, mostrarMensaje,
                        editar = { nav.navigate("${Rutas.PUBLICAR_AVISO}?id=$it") },
                        regresar = { nav.popBackStack() }
                    )
                }
                composable(
                    "${Rutas.PUBLICAR_AVISO}?id={id}",
                    arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
                ) { e ->
                    PublicarAvisoScreen(e.arguments?.getString("id"), usuario, avisosVM, mostrarMensaje, terminar = { nav.popBackStack() })
                }
                composable("${Rutas.REPORTE}/{id}") { e ->
                    DetalleReporteScreen(
                        e.arguments?.getString("id").orEmpty(), usuario, reportesVM, mostrarMensaje,
                        editar = { nav.navigate("${Rutas.REPORTAR}?id=$it") },
                        regresar = { nav.popBackStack() }
                    )
                }
                composable(Rutas.PERFIL) { PerfilScreen(usuario, sesionVM, reportesVM, mostrarMensaje) }
                composable(Rutas.ADMIN) { AdminUsuariosScreen(usuario, sesionVM, mostrarMensaje) }
                composable(Rutas.ACERCA) { AcercaDeScreen() }
            }
        }
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Quieres salir de tu cuenta institucional?") },
            confirmButton = { TextButton(onClick = { confirmarSalida = false; onCerrarSesion() }) { Text("Salir") } },
            dismissButton = { TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") } }
        )
    }
}

/** Menú lateral: datos del usuario y acceso a todas las secciones. */
@Composable
private fun MenuLateral(
    usuario: Usuario?,
    rutaActual: String,
    drawer: DrawerState,
    alcance: CoroutineScope,
    nav: NavHostController,
    onSalir: () -> Unit
) {
    ModalDrawerSheet {
        Column(
            Modifier
                .fillMaxWidth()
                .background(AzulInstitucional)
                .padding(20.dp)
        ) {
            Image(painterResource(R.drawable.ic_logo), null, Modifier.size(56.dp))
            Spacer(Modifier.height(12.dp))
            Text(usuario?.nombre ?: "Cargando...", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            Text(usuario?.correo.orEmpty(), color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.bodySmall)
            Text(
                (usuario?.rol ?: "").replaceFirstChar { it.uppercase() },
                color = Turquesa,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .background(MaterialTheme.colorScheme.onPrimary, MaterialTheme.shapes.small)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.height(8.dp))

        @Composable
        fun Opcion(titulo: String, icono: ImageVector, ruta: String) {
            NavigationDrawerItem(
                label = { Text(titulo) },
                icon = { Icon(icono, null) },
                selected = rutaActual == ruta,
                onClick = {
                    alcance.launch { drawer.close() }
                    irA(nav, ruta)
                },
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        Opcion("Inicio", Icons.Default.Home, Rutas.INICIO)
        Opcion("Objetos perdidos y encontrados", Icons.Default.Inventory2, Rutas.OBJETOS)
        Opcion("Reportar objeto", Icons.Default.AddCircle, Rutas.REPORTAR)
        Opcion("Mis reportes", Icons.AutoMirrored.Filled.ListAlt, Rutas.MIS_REPORTES)
        if (usuario?.puedePublicar() == true) Opcion("Publicar aviso", Icons.Default.Campaign, Rutas.PUBLICAR_AVISO)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        Opcion("Mi perfil", Icons.Default.Person, Rutas.PERFIL)
        if (usuario?.esAdmin() == true) Opcion("Administrar usuarios", Icons.Default.AdminPanelSettings, Rutas.ADMIN)
        Opcion("Acerca de (video)", Icons.Default.Info, Rutas.ACERCA)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        NavigationDrawerItem(
            label = { Text("Cerrar sesión") },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, null) },
            selected = false,
            onClick = { alcance.launch { drawer.close() }; onSalir() },
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

/** Navega a una sección principal sin apilar pantallas repetidas. */
private fun irA(nav: NavHostController, ruta: String) {
    nav.navigate(ruta) {
        popUpTo(Rutas.INICIO) { saveState = ruta != Rutas.REPORTAR }
        launchSingleTop = true
        restoreState = ruta != Rutas.REPORTAR
    }
}

private fun tituloDe(ruta: String, editando: Boolean) = when (ruta) {
    Rutas.INICIO -> "CETI Conecta"
    Rutas.OBJETOS -> "Objetos perdidos y encontrados"
    Rutas.REPORTAR -> if (editando) "Editar reporte" else "Reportar objeto"
    Rutas.MIS_REPORTES -> "Mis reportes"
    Rutas.AVISO -> "Detalle del aviso"
    Rutas.PUBLICAR_AVISO -> if (editando) "Editar aviso" else "Publicar aviso"
    Rutas.REPORTE -> "Detalle del reporte"
    Rutas.PERFIL -> "Mi perfil"
    Rutas.ADMIN -> "Administrar usuarios"
    Rutas.ACERCA -> "Acerca de"
    else -> "CETI Conecta"
}
