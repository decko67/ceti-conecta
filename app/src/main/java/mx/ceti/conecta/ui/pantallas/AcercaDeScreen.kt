package mx.ceti.conecta.ui.pantallas

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import mx.ceti.conecta.R
import mx.ceti.conecta.ui.theme.AzulClaro
import mx.ceti.conecta.ui.theme.Turquesa

/**
 * Acerca de: RECURSO MULTIMEDIA (video). Reproduce un video de presentación guardado en res/raw
 * con VideoView y controles de reproducción (MediaController). También describe la problemática,
 * los beneficios y el equipo de desarrollo.
 */
@Composable
fun AcercaDeScreen() {
    val context = LocalContext.current
    var iniciado by remember { mutableStateOf(false) }
    val videoView = remember {
        VideoView(context).apply {
            setVideoURI(Uri.parse("android.resource://${context.packageName}/${R.raw.presentacion}"))
            val controles = MediaController(context)
            controles.setAnchorView(this)
            setMediaController(controles)
            setOnPreparedListener { it.isLooping = false; seekTo(1) } // muestra el primer cuadro
        }
    }
    DisposableEffect(Unit) { onDispose { videoView.stopPlayback() } }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_logo), null, Modifier.size(56.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("CETI Conecta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Versión 1.0 · Desarrollo para Dispositivos Móviles II", style = MaterialTheme.typography.bodySmall)
            }
        }

        // Video de presentación
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(factory = { videoView }, modifier = Modifier.fillMaxSize())
            if (!iniciado) {
                FilledIconButton(
                    onClick = { iniciado = true; videoView.start() },
                    modifier = Modifier.size(64.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Turquesa)
                ) { Icon(Icons.Default.PlayArrow, "Reproducir video", Modifier.size(36.dp)) }
            }
        }
        Text("Video de presentación de la aplicación", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Seccion("Problemática") {
            Text(
                "Los avisos escolares y los reportes de objetos perdidos se comparten de forma verbal, en carteles " +
                    "o en grupos de mensajería, por lo que se dispersan y no llegan a toda la comunidad del CETI."
            )
        }
        Seccion("Beneficios") {
            listOf(
                "Un solo lugar para consultar los avisos del plantel.",
                "Reportes de objetos con foto, lugar, fecha y ubicación GPS.",
                "Búsqueda y filtros para encontrar una pertenencia rápidamente.",
                "Notificaciones de nuevos avisos y recordatorios de eventos.",
                "Acceso seguro sólo con cuentas institucionales @ceti.mx."
            ).forEach { beneficio ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Icon(Icons.Default.CheckCircle, null, Modifier.size(18.dp), tint = Turquesa)
                    Spacer(Modifier.width(8.dp))
                    Text(beneficio)
                }
            }
        }
        Seccion("Equipo de desarrollo") {
            listOf(
                "Diego Arturo Aguilar Moreno",
                "Derek Castellanos Rojo",
                "Diego Martínez Hernández",
                "Johan Zaid Pérez Bocanegra"
            ).forEach { nombre ->
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(32.dp).background(AzulClaro, CircleShape), contentAlignment = Alignment.Center) {
                        Text(nombre.first().toString(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(nombre)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Docente: Luis Manuel López Hernández · CETI Guadalajara",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Column {
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        contenido()
    }
}
